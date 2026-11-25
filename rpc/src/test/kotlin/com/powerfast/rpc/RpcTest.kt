package com.powerfast.rpc

import com.powerfast.r3.common.HttpRequest
import com.powerfast.r3.common.JdkHttpClient
import com.powerfast.r3.common.Json
import com.powerfast.r3.common.list
import com.powerfast.r3.common.obj
import com.powerfast.r3.common.str
import com.powerfast.rpc.client.Aria2Client
import com.powerfast.rpc.client.QBittorrentClient
import com.powerfast.rpc.client.RemoteClient
import com.powerfast.rpc.client.RemoteException
import com.powerfast.rpc.client.RemoteKind
import com.powerfast.rpc.client.RemoteTask
import com.powerfast.rpc.client.RemoteWatcher
import com.powerfast.rpc.client.ServerProfile
import com.powerfast.rpc.client.TransmissionClient
import org.junit.Assert.*
import org.junit.Test
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Base64

class RpcTest {
    private val secret = "0123456789abcdefSECRET"

    private class Fake : RpcBackend {
        val items = LinkedHashMap<Long, RpcDownload>()
        val added = ArrayList<Pair<List<String>, RpcAddOptions>>()
        var next = 1L
        var options = HashMap(mapOf("max-concurrent-downloads" to "3"))
        override val version = "0.3-test"
        override fun add(uris: List<String>, options: RpcAddOptions): Long {
            if (uris.first().contains("duplicate")) throw IllegalStateException("link already in the list")
            added += uris to options
            val id = next++
            items[id] = RpcDownload(id, if (options.startPaused) "paused" else "active", 1000, 100, 50, uris.first(), options.fileName ?: "f$id.bin", options.subFolder ?: "Download", 2)
            return id
        }
        override fun remove(id: Long) = items.remove(id) != null
        override fun pause(id: Long): Boolean { val d = items[id] ?: return false; items[id] = d.copy(status = "paused"); return true }
        override fun resume(id: Long): Boolean { val d = items[id] ?: return false; items[id] = d.copy(status = "active"); return true }
        override fun pauseAll() { items.replaceAll { _, d -> d.copy(status = "paused") } }
        override fun resumeAll() { items.replaceAll { _, d -> d.copy(status = "active") } }
        override fun get(id: Long) = items[id]
        override fun list() = items.values.toList()
        override fun stat() = RpcGlobalStat(items.values.sumOf { it.downloadSpeed }, items.values.count { it.status == "active" }, items.values.count { it.status == "paused" }, 0)
        override fun globalOptions() = options
        override fun changeGlobalOptions(options: Map<String, String>) { this.options.putAll(options) }
        override fun purgeStopped() { items.values.removeIf { it.status == "complete" } }
    }

    private fun call(rpc: Aria2Rpc, method: String, vararg params: Any?, token: String? = secret, id: Any? = "1"): Map<String, Any?> {
        val p = (if (token != null) listOf("token:$token") else emptyList()) + params.toList()
        return Json.parseObject(rpc.handle(Json.stringify(mapOf("jsonrpc" to "2.0", "id" to id, "method" to method, "params" to p))).body!!)
    }

    // ---- aria2 JSON-RPC ----
    @Test fun addTellPauseRemoveLifecycle() {
        val b = Fake(); val rpc = Aria2Rpc(b, secret)
        val gid = call(rpc, "aria2.addUri", listOf("https://h/a.iso", "https://m/a.iso"), mapOf("out" to "a.iso", "split" to "5"))["result"] as String
        assertEquals("0000000000000001", gid)
        assertEquals(listOf("https://h/a.iso", "https://m/a.iso"), b.added[0].first); assertEquals(5, b.added[0].second.connections)
        val st = call(rpc, "aria2.tellStatus", gid).obj("result")!!
        assertEquals("active", st["status"]); assertEquals("1000", st["totalLength"]); assertEquals("100", st["completedLength"])
        @Suppress("UNCHECKED_CAST") val file = (st.list("files")!![0] as Map<String, Any?>)
        assertEquals("Download/a.iso", file["path"])
        assertEquals(mapOf("gid" to gid, "status" to "active"), call(rpc, "aria2.tellStatus", gid, listOf("gid", "status"))["result"])
        assertEquals(gid, call(rpc, "aria2.pause", gid)["result"]); assertEquals("paused", b.items[1]!!.status)
        assertEquals(1, (call(rpc, "aria2.tellWaiting", 0, 10)["result"] as List<*>).size); assertEquals(0, (call(rpc, "aria2.tellActive")["result"] as List<*>).size)
        assertEquals("OK", call(rpc, "aria2.unpauseAll")["result"]); assertEquals("1", call(rpc, "aria2.getGlobalStat").obj("result")!!["numActive"])
        assertEquals(gid, call(rpc, "aria2.remove", gid)["result"]); assertNotNull(call(rpc, "aria2.tellStatus", gid)["error"])
        assertEquals("0.3-test", call(rpc, "aria2.getVersion").obj("result")!!["version"])
    }

    @Test fun everyCallNeedsTheSecret() {
        val b = Fake(); val rpc = Aria2Rpc(b, secret)
        for (token in listOf(null, "", "wrong", secret.dropLast(1), secret + "x")) {
            val r = rpc.handle(Json.stringify(mapOf("jsonrpc" to "2.0", "id" to 1, "method" to "aria2.addUri", "params" to (if (token == null) emptyList() else listOf("token:$token")) + listOf(listOf("http://h/x")))))
            assertTrue(r.authFailed); assertEquals("Unauthorized", Json.parseObject(r.body!!).obj("error")!!["message"])
        }
        assertTrue(b.added.isEmpty())
        assertTrue(rpc.handle("""{"jsonrpc":"2.0","id":1,"method":"aria2.tellActive","params":[["token:$secret"]]}""").authFailed)
        assertFalse(rpc.handle("""{"jsonrpc":"2.0","id":1,"method":"system.listMethods"}""").authFailed)
    }

    @Test fun dangerousMethodsAndOptionsDoNotExist() {
        val b = Fake(); val rpc = Aria2Rpc(b, secret)
        for (m in listOf("aria2.shutdown", "aria2.forceShutdown", "aria2.saveSession", "aria2.addTorrent", "aria2.changeOption", "aria2.changePosition", "system.exec")) {
            assertEquals(m, -32601L, call(rpc, m).obj("error")!!["code"])
        }
        call(rpc, "aria2.addUri", listOf("http://h/x"), mapOf("out" to "../../etc/cron.d/x", "dir" to "/data/data/other.app", "on-download-complete" to "/bin/sh", "header" to listOf("X-A: 1", "Bad\r\nInjected: 1", "Evil: a\r\nb"), "max-download-limit" to "10K"))
        val o = b.added[0].second
        assertEquals("x", o.fileName); assertNull(o.subFolder); assertEquals(mapOf("X-A" to "1"), o.headers); assertEquals(10240L, o.speedLimitBytesPerSecond)
        call(rpc, "aria2.addUri", listOf("http://h/y"), mapOf("dir" to "Movies/2026", "pause" to "true"))
        assertEquals("Movies/2026", b.added[1].second.subFolder); assertTrue(b.added[1].second.startPaused)
        for (bad in listOf("file:///etc/passwd", "javascript:1", "content://x", "intent://x")) assertNotNull(call(rpc, "aria2.addUri", listOf(bad))["error"])
        call(rpc, "aria2.changeGlobalOption", mapOf("max-concurrent-downloads" to "5", "dir" to "/x", "rpc-secret" to "new", "on-download-complete" to "x"))
        assertEquals(mapOf("max-concurrent-downloads" to "5"), b.options)
        assertEquals("link already in the list", call(rpc, "aria2.addUri", listOf("http://h/duplicate")).obj("error")!!["message"])
    }

    @Test fun callerChosenGid() {
        val b = Fake(); val rpc = Aria2Rpc(b, secret)
        val gid = "abcdef0123456789"
        assertEquals(gid, call(rpc, "aria2.addUri", listOf("http://h/x"), mapOf("gid" to gid.uppercase()))["result"])
        assertEquals(gid, call(rpc, "aria2.tellStatus", gid).obj("result")!!["gid"])
        assertNotNull(call(rpc, "aria2.addUri", listOf("http://h/y"), mapOf("gid" to gid))["error"]); assertNotNull(call(rpc, "aria2.addUri", listOf("http://h/y"), mapOf("gid" to "short"))["error"])
        assertEquals(1, b.added.size)
        assertNotNull("the numeric alias of a re-labelled download is not a second handle", call(rpc, "aria2.tellStatus", "0000000000000001")["error"])
        assertEquals("0000000000000002", call(rpc, "aria2.addUri", listOf("http://h/z"))["result"])
    }

    @Test fun batchMulticallNotificationsAndBadInput() {
        val b = Fake(); val rpc = Aria2Rpc(b, secret)
        val batch = Json.parse(rpc.handle("""[{"jsonrpc":"2.0","id":1,"method":"aria2.addUri","params":["token:$secret",["http://h/1"]]},{"jsonrpc":"2.0","method":"aria2.pauseAll","params":["token:$secret"]},{"jsonrpc":"2.0","id":2,"method":"nope"},7]""").body!!) as List<*>
        assertEquals(3, batch.size); assertEquals("paused", b.items[1]!!.status)
        val multi = call(rpc, "system.multicall", listOf(mapOf("methodName" to "aria2.getVersion", "params" to listOf("token:$secret")), mapOf("methodName" to "aria2.tellActive", "params" to listOf("token:bad")),
            mapOf("methodName" to "system.multicall", "params" to listOf(emptyList<Any>()))), token = null)["result"] as List<*>
        assertTrue(multi[0] is List<*>); assertEquals("Unauthorized", (multi[1] as Map<*, *>)["message"]); assertEquals("nested multicall", (multi[2] as Map<*, *>)["message"])
        assertNull(rpc.handle("""{"jsonrpc":"2.0","method":"aria2.unpauseAll","params":["token:$secret"]}""").body)
        assertEquals(-32700L, Json.parseObject(rpc.handle("{nope").body!!).obj("error")!!["code"]); assertEquals(-32600L, Json.parseObject(rpc.handle("[]").body!!).obj("error")!!["code"])
        assertEquals(-32600L, Json.parseObject(rpc.handle("[" + List(101) { "1" }.joinToString(",") + "]").body!!).obj("error")!!["code"])
        assertEquals("""{"jsonrpc":"2.0","method":"aria2.onDownloadComplete","params":[{"gid":"0000000000000001"}]}""", rpc.notification("aria2.onDownloadComplete", 1)); assertNull(rpc.notification("evil", 1))
        assertTrue((call(rpc, "system.listMethods", token = null)["result"] as List<*>).contains("aria2.addUri"))
    }

    // ---- router: every security rule, no sockets ----
    private fun config(change: (RpcConfig) -> RpcConfig = { it }) = change(RpcConfig(port = 6800, secret = secret, enableMcp = true))
    private fun x(method: String, target: String, body: String = "", headers: Map<String, String> = emptyMap(), remote: String = "127.0.0.1") =
        HttpExchange(method, target, (mapOf("host" to "127.0.0.1:6800") + headers.mapKeys { it.key.lowercase() }), body.toByteArray(), remote)
    private val bearer get() = mapOf("Authorization" to "Bearer $secret")
    private fun add(url: String) = """{"jsonrpc":"2.0","id":1,"method":"aria2.addUri","params":["token:$secret",["$url"]]}"""

    @Test fun configRefusesUnsafeSettings() {
        assertTrue(config().problems().isEmpty()); assertTrue(config().isLoopbackOnly)
        assertEquals(listOf("secret_too_short"), RpcConfig().problems()); assertEquals(listOf("port_out_of_range"), config { it.copy(port = 80) }.problems())
        assertEquals(listOf("lan_not_enabled"), config { it.copy(bindAddress = "0.0.0.0") }.problems())
        assertEquals(listOf("plain_http_on_lan_needs_opt_in"), config { it.copy(bindAddress = "0.0.0.0", allowLan = true) }.problems())
        assertTrue(config { it.copy(bindAddress = "0.0.0.0", allowLan = true, tls = true) }.problems().isEmpty()); assertTrue(config { it.copy(bindAddress = "0.0.0.0", allowLan = true, plainHttpOnLanAccepted = true) }.problems().isEmpty())
        assertEquals(listOf("origin_not_exact"), config { it.copy(allowedOrigins = listOf("*")) }.problems())
        assertFalse(config().toString().contains(secret)); assertEquals("01••••••••••••••••••ET", RpcConfig.mask(secret)); assertFalse(RpcConfig.mask("short").contains("s"))
        val s = RpcConfig.newSecret(); assertTrue(s.length >= 32); assertNotEquals(s, RpcConfig.newSecret())
        try { RpcHttpServer(RpcConfig(), Fake()).start(); fail("must not start without a secret") } catch (e: IllegalStateException) { assertEquals("secret_too_short", e.message) }
    }

    @Test fun refusesForeignHostsAndWebPageOrigins() {
        val b = Fake(); val r = RpcRouter(config(), b)
        assertEquals(200, r.handle(x("POST", "/jsonrpc", add("http://h/ok"))).status)
        // DNS rebinding: the request reaches loopback but names another host
        assertEquals(403, r.handle(x("POST", "/jsonrpc", add("http://h/1"), mapOf("Host" to "evil.example.com:6800"))).status)
        assertEquals(403, r.handle(HttpExchange("POST", "/jsonrpc", emptyMap(), add("http://h/1").toByteArray(), "127.0.0.1")).status)
        // a web page in the user's browser calling the local endpoint
        assertEquals(403, r.handle(x("POST", "/jsonrpc", add("http://h/2"), mapOf("Origin" to "https://evil.example.com"))).status)
        assertEquals(403, r.handle(x("POST", "/jsonrpc", add("http://h/2"), mapOf("Origin" to "null"))).status)
        assertEquals(403, r.handle(x("OPTIONS", "/jsonrpc", "", mapOf("Origin" to "https://evil.example.com"))).status)
        assertEquals(1, b.added.size)
        val allowed = RpcRouter(config { it.copy(allowedOrigins = listOf("https://ariang.test"), allowedHosts = listOf("phone.lan")) }, b)
        val ok = allowed.handle(x("POST", "/jsonrpc", add("http://h/3"), mapOf("Origin" to "https://ariang.test", "Host" to "phone.lan:6800")))
        assertEquals(200, ok.status); assertEquals("https://ariang.test", ok.headers["Access-Control-Allow-Origin"])
        assertEquals(204, allowed.handle(x("OPTIONS", "/jsonrpc", "", mapOf("Origin" to "https://ariang.test"))).status)
        assertNull(r.handle(x("POST", "/jsonrpc", add("http://h/4"))).headers["Access-Control-Allow-Origin"])
        assertTrue(r.hostAllowed("localhost")); assertTrue(r.hostAllowed("[::1]:6800")); assertFalse(r.hostAllowed("127.0.0.1.evil.com")); assertFalse(r.hostAllowed(null))
    }

    @Test fun getNeverChangesState() {
        val b = Fake(); val r = RpcRouter(config(), b)
        fun get(method: String, params: String) = r.handle(x("GET", "/jsonrpc?method=$method&id=7&params=" + Base64.getEncoder().encodeToString(params.toByteArray())))
        val refused = get("aria2.addUri", """["token:$secret",["http://h/x"]]""")
        assertEquals(200, refused.status); assertNotNull(Json.parseObject(String(refused.body))["error"]); assertTrue(b.added.isEmpty())
        assertNotNull(Json.parseObject(String(get("aria2.pauseAll", """["token:$secret"]""").body))["error"])
        val read = Json.parseObject(String(get("aria2.getGlobalStat", """["token:$secret"]""").body))
        assertEquals("7", read["id"]); assertNotNull(read["result"])
        assertEquals(400, r.handle(x("GET", "/jsonrpc?method=aria2.getVersion&params=%%%")).status); assertEquals(405, r.handle(x("PUT", "/jsonrpc")).status)
        assertEquals(405, r.handle(x("GET", "/mcp", "", bearer)).status)
    }

    @Test fun banAfterRepeatedWrongSecrets() {
        var now = 0L
        val b = Fake(); val r = RpcRouter(config { it.copy(maxAuthFailures = 3, banMinutes = 10) }, b) { now }
        val bad = """{"jsonrpc":"2.0","id":1,"method":"aria2.tellActive","params":["token:guess"]}"""
        repeat(3) { assertEquals(200, r.handle(x("POST", "/jsonrpc", bad, remote = "10.0.0.9")).status) }
        assertEquals(429, r.handle(x("POST", "/jsonrpc", add("http://h/x"), remote = "10.0.0.9")).status)
        assertEquals(200, r.handle(x("POST", "/jsonrpc", add("http://h/x"), remote = "10.0.0.8")).status)
        now += 10 * 60_000 + 1
        assertEquals(200, r.handle(x("POST", "/jsonrpc", add("http://h/y"), remote = "10.0.0.9")).status)
        repeat(3) { r.handle(x("GET", "/api/v1/downloads", "", mapOf("Authorization" to "Bearer nope"), remote = "10.0.0.7")) }
        assertEquals(429, r.handle(x("GET", "/api/v1/downloads", "", bearer, remote = "10.0.0.7")).status)
    }

    @Test fun restApiWithBearerToken() {
        val b = Fake(); val r = RpcRouter(config(), b)
        assertEquals(401, r.handle(x("GET", "/api/v1/downloads")).status); assertEquals(401, r.handle(x("GET", "/api/v1/downloads?token=$secret")).status)
        assertEquals("Bearer", r.handle(x("GET", "/api/v1/downloads")).headers["WWW-Authenticate"])
        val made = r.handle(x("POST", "/api/v1/downloads", """{"url":"https://h/a.zip","fileName":"../a.zip","folder":"../../x","paused":true}""", bearer))
        assertEquals(201, made.status)
        val id = Json.parseObject(String(made.body)).str("id")!!
        assertEquals("a.zip", b.added[0].second.fileName); assertNull(b.added[0].second.subFolder); assertTrue(b.added[0].second.startPaused)
        val list = Json.parse(String(r.handle(x("GET", "/api/v1/downloads?status=paused", "", bearer)).body)) as List<*>
        assertEquals(1, list.size); assertEquals(0, (Json.parse(String(r.handle(x("GET", "/api/v1/downloads?status=active", "", bearer)).body)) as List<*>).size)
        assertEquals(204, r.handle(x("POST", "/api/v1/downloads/$id/resume", "", bearer)).status); assertEquals("active", Json.parseObject(String(r.handle(x("GET", "/api/v1/downloads/$id", "", bearer)).body))["status"])
        assertEquals(1L, Json.parseObject(String(r.handle(x("GET", "/api/v1/stats", "", bearer)).body))["active"])
        assertEquals(400, r.handle(x("POST", "/api/v1/downloads", """{"url":"file:///etc/passwd"}""", bearer)).status); assertEquals(400, r.handle(x("POST", "/api/v1/downloads", "nope", bearer)).status)
        assertEquals(409, r.handle(x("POST", "/api/v1/downloads", """{"url":"http://h/duplicate"}""", bearer)).status)
        assertEquals(204, r.handle(x("DELETE", "/api/v1/downloads/$id", "", bearer)).status); assertEquals(404, r.handle(x("GET", "/api/v1/downloads/$id", "", bearer)).status)
        assertEquals(404, r.handle(x("GET", "/api/v1/secrets", "", bearer)).status); assertEquals(404, r.handle(x("GET", "/", "", bearer)).status)
        assertEquals(404, RpcRouter(config { it.copy(enableRest = false) }, b).handle(x("GET", "/api/v1/downloads", "", bearer)).status)
        val h = r.handle(x("GET", "/api/v1/stats", "", bearer)).headers
        assertEquals("DENY", h["X-Frame-Options"]); assertEquals("nosniff", h["X-Content-Type-Options"]); assertEquals("no-store", h["Cache-Control"])
    }

    @Test fun mcpEndpointForAgents() {
        val b = Fake(); val r = RpcRouter(config(), b)
        fun mcp(body: String, h: Map<String, String> = bearer) = r.handle(x("POST", "/mcp", body, h))
        assertEquals(401, mcp("""{"jsonrpc":"2.0","id":1,"method":"tools/list"}""", emptyMap()).status)
        assertEquals("PowerFast Downloader", Json.parseObject(String(mcp("""{"jsonrpc":"2.0","id":1,"method":"initialize","params":{}}""").body)).obj("result")!!.obj("serverInfo")!!["name"])
        assertEquals(202, mcp("""{"jsonrpc":"2.0","method":"notifications/initialized"}""").status)
        val tools = Json.parseObject(String(mcp("""{"jsonrpc":"2.0","id":2,"method":"tools/list"}""").body)).obj("result")!!.list("tools")!!
        assertEquals(listOf("list_downloads", "add_download", "pause_download", "resume_download"), tools.map { (it as Map<*, *>)["name"] })
        val added = Json.parseObject(String(mcp("""{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"add_download","arguments":{"url":"https://h/f.zip"}}}""").body)).obj("result")!!
        assertEquals(false, added["isError"]); assertEquals(1, b.added.size)
        val bad = Json.parseObject(String(mcp("""{"jsonrpc":"2.0","id":4,"method":"tools/call","params":{"name":"add_download","arguments":{"url":"file:///x"}}}""").body)).obj("result")!!
        assertEquals(true, bad["isError"])
        assertEquals(true, Json.parseObject(String(mcp("""{"jsonrpc":"2.0","id":5,"method":"tools/call","params":{"name":"run_shell","arguments":{}}}""").body)).obj("result")!!["isError"])
        assertNotNull(Json.parseObject(String(mcp("""{"jsonrpc":"2.0","id":6,"method":"resources/read"}""").body))["error"])
        assertEquals(404, RpcRouter(config { it.copy(enableMcp = false) }, b).handle(x("POST", "/mcp", "{}", bearer)).status)
    }

    // ---- real sockets ----
    private fun raw(port: Int, request: String): String = Socket("127.0.0.1", port).use { s -> s.soTimeout = 5000; s.getOutputStream().write(request.toByteArray(Charsets.ISO_8859_1)); s.getOutputStream().flush(); String(s.getInputStream().readBytes(), Charsets.ISO_8859_1) }

    @Test fun serverBindsLoopbackAndEnforcesLimits() {
        val b = Fake(); val server = RpcHttpServer(config { it.copy(maxRequestBytes = 2000) }, b)
        server.start(0)
        try {
            val port = server.port
            val body = add("http://h/sock")
            val ok = raw(port, "POST /jsonrpc HTTP/1.1\r\nHost: 127.0.0.1:$port\r\nContent-Length: ${body.length}\r\n\r\n$body")
            assertTrue(ok.startsWith("HTTP/1.1 200 OK")); assertTrue(ok.contains("0000000000000001")); assertTrue(ok.contains("X-Frame-Options: DENY"))
            assertTrue(raw(port, "POST /jsonrpc HTTP/1.1\r\nHost: 127.0.0.1\r\nContent-Length: 999999\r\n\r\n").startsWith("HTTP/1.1 413"))
            assertTrue(raw(port, "POST /jsonrpc HTTP/1.1\r\nHost: 127.0.0.1\r\nTransfer-Encoding: chunked\r\n\r\n5\r\nhello\r\n0\r\n\r\n").startsWith("HTTP/1.1 411"))
            assertTrue(raw(port, "POST /jsonrpc HTTP/1.1\r\nHost: evil.test\r\nContent-Length: ${body.length}\r\n\r\n$body").startsWith("HTTP/1.1 403"))
            assertTrue(raw(port, "GARBAGE\r\n\r\n").startsWith("HTTP/1.1 400")); assertTrue(raw(port, "GET / HTTP/1.1\r\nHost: localhost\r\n" + "X-Pad: ${"a".repeat(8000)}\r\n".repeat(6) + "\r\n").startsWith("HTTP/1.1 431"))
            assertEquals(1, b.added.size)
            // the listening socket is bound to loopback only
            val field = RpcHttpServer::class.java.getDeclaredField("server"); field.isAccessible = true
            assertTrue((field.get(server) as java.net.ServerSocket).inetAddress.isLoopbackAddress)
        } finally { server.stop() }
        assertFalse(server.isRunning)
    }

    @Test fun webSocketCallsAndNotifications() {
        val b = Fake(); val server = RpcHttpServer(config(), b)
        server.start(0)
        try {
            Socket("127.0.0.1", server.port).use { s ->
                s.soTimeout = 5000
                val out = s.getOutputStream(); val input = s.getInputStream()
                out.write("GET /jsonrpc HTTP/1.1\r\nHost: localhost:${server.port}\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\nSec-WebSocket-Version: 13\r\n\r\n".toByteArray()); out.flush()
                val head = StringBuilder()
                while (!head.endsWith("\r\n\r\n")) head.append(input.read().toChar())
                assertTrue(head.startsWith("HTTP/1.1 101")); assertTrue(head.contains("Sec-WebSocket-Accept: s3pPLMBiTxaQ9kYGzzhZRbK+xOo="))
                fun send(text: String) {
                    val p = text.toByteArray(); val mask = byteArrayOf(1, 2, 3, 4)
                    out.write(0x81); if (p.size < 126) out.write(0x80 or p.size) else { out.write(0x80 or 126); out.write(p.size shr 8); out.write(p.size and 0xff) }
                    out.write(mask); out.write(ByteArray(p.size) { (p[it].toInt() xor mask[it % 4].toInt()).toByte() }); out.flush()
                }
                fun read(): String {
                    assertEquals(0x81, input.read()); var len = input.read()
                    if (len == 126) len = (input.read() shl 8) or input.read()
                    return String(input.readNBytes(len))
                }
                send(add("http://h/ws"))
                assertEquals("0000000000000001", Json.parseObject(read())["result"])
                server.notify("aria2.onDownloadComplete", 1)
                assertEquals("aria2.onDownloadComplete", Json.parseObject(read())["method"])
            }
            val refused = raw(server.port, "GET /jsonrpc HTTP/1.1\r\nHost: localhost\r\nOrigin: https://evil.test\r\nUpgrade: websocket\r\nSec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==\r\nSec-WebSocket-Version: 13\r\n\r\n")
            assertTrue(refused.startsWith("HTTP/1.1 403"))
        } finally { server.stop() }
    }

    // ---- clients ----
    @Test fun aria2ClientAgainstOurOwnServer() {
        val b = Fake(); val server = RpcHttpServer(config(), b)
        server.start(0)
        try {
            val profile = ServerProfile("me", RemoteKind.ARIA2, "http://127.0.0.1:${server.port}", secret = secret, filesBaseUrl = "https://nas.lan/files/", filesRoot = "Download")
            val c = RemoteClient.create(profile, JdkHttpClient())
            val id = c.add("https://h/remote%20file.iso")!!
            assertEquals("0000000000000001", id)
            val t = c.list().single()
            assertEquals(RemoteTask.Status.ACTIVE, t.status); assertEquals(10, t.percent); assertEquals("f1.bin", t.name)
            c.pause(id); assertEquals(RemoteTask.Status.PAUSED, c.list().single().status); c.resume(id)
            assertEquals(RemoteStats0(50, 1, "0.3-test"), c.stats().let { RemoteStats0(it.downBytesPerSecond, it.active, it.version) })
            assertEquals("https://nas.lan/files/f1.bin", (c as Aria2Client).fileUrl(t))
            c.remove(id); assertTrue(c.list().isEmpty())
            try { RemoteClient.create(profile.copy(secret = "wrong-secret-wrong"), JdkHttpClient()).list(); fail() } catch (e: RemoteException) { assertTrue(e.authFailed) }
        } finally { server.stop() }
    }
    private data class RemoteStats0(val down: Long, val active: Int, val version: String)

    @Test fun profilesNeverExposeSecretsAndRefusePlainHttpToTheInternet() {
        val p = ServerProfile("NAS", RemoteKind.TRANSMISSION, "http://user:pw@nas.example.com:9091/?k=1", "admin", "hunter2-hunter2")
        assertFalse(p.toString().contains("hunter2")); assertFalse(p.toString().contains("pw@")); assertFalse(ServerProfile.listToJson(listOf(p)).contains("hunter2"))
        assertEquals("plain_http_needs_opt_in", p.problem()); assertNull(p.copy(allowPlainHttp = true).problem()); assertNull(p.copy(baseUrl = "http://192.168.1.4:9091").problem()); assertNull(p.copy(baseUrl = "https://nas.example.com").problem())
        assertEquals("address_invalid", p.copy(baseUrl = "ftp://x").problem())
        try { RemoteClient.create(p, JdkHttpClient()); fail() } catch (_: RemoteException) { }
        val back = ServerProfile.listFromJson(ServerProfile.listToJson(listOf(p.copy(autoConnect = true)))).single()
        assertEquals(p.copy(autoConnect = true, secret = ""), back); assertTrue(ServerProfile.listFromJson("garbage").isEmpty())
        assertNull(Aria2Client.fileUrl(p.copy(filesBaseUrl = "https://f/", filesRoot = "/dl"), "/other", "a")); assertNull(Aria2Client.fileUrl(p.copy(filesBaseUrl = "https://f/", filesRoot = "/dl"), "/dl", "../a"))
        assertEquals("https://f/sub/a%20b.mkv", Aria2Client.fileUrl(p.copy(filesBaseUrl = "https://f/", filesRoot = "/dl"), "/dl/sub", "a b.mkv"))
    }

    private fun httpServer(handler: (com.sun.net.httpserver.HttpExchange) -> Unit): com.sun.net.httpserver.HttpServer =
        com.sun.net.httpserver.HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply { createContext("/") { ex -> try { handler(ex) } finally { ex.close() } }; start() }
    private fun com.sun.net.httpserver.HttpExchange.reply(code: Int, text: String) { val b = text.toByteArray(); sendResponseHeaders(code, if (b.isEmpty()) -1 else b.size.toLong()); if (b.isNotEmpty()) responseBody.write(b) }

    @Test fun transmissionClientHandshakeAndCommands() {
        val calls = ArrayList<Map<String, Any?>>()
        val s = httpServer { ex ->
            if (ex.requestHeaders.getFirst("Authorization") != "Basic " + Base64.getEncoder().encodeToString("admin:pw".toByteArray())) { ex.reply(401, ""); return@httpServer }
            if (ex.requestHeaders.getFirst("X-Transmission-Session-Id") != "sess1") { ex.responseHeaders.add("X-Transmission-Session-Id", "sess1"); ex.reply(409, "<h1>409</h1>"); return@httpServer }
            val req = Json.parseObject(String(ex.requestBody.readBytes())); synchronized(calls) { calls += req }
            ex.reply(200, when (req["method"]) {
                "torrent-get" -> """{"result":"success","arguments":{"torrents":[{"id":3,"name":"Ubuntu","status":4,"sizeWhenDone":1000,"leftUntilDone":250,"rateDownload":77,"rateUpload":1,"downloadDir":"/dl","error":0,"errorString":""},{"id":4,"name":"Done","status":0,"sizeWhenDone":10,"leftUntilDone":0,"error":0},{"id":5,"name":"Bad","status":0,"sizeWhenDone":10,"leftUntilDone":5,"error":3,"errorString":"No data"}]}}"""
                "torrent-add" -> """{"result":"success","arguments":{"torrent-added":{"id":9,"name":"x","hashString":"h"}}}"""
                "session-stats" -> """{"result":"success","arguments":{"downloadSpeed":77,"uploadSpeed":1,"activeTorrentCount":1}}"""
                "session-get" -> """{"result":"success","arguments":{"version":"4.0.6"}}"""
                "bad" -> """{"result":"method name not recognized"}"""
                else -> """{"result":"success","arguments":{}}"""
            })
        }
        try {
            val c = TransmissionClient(ServerProfile("t", RemoteKind.TRANSMISSION, "http://127.0.0.1:${s.address.port}", "admin", "pw"), JdkHttpClient())
            val list = c.list()
            assertEquals(listOf(RemoteTask.Status.ACTIVE, RemoteTask.Status.COMPLETE, RemoteTask.Status.ERROR), list.map { it.status }); assertEquals(75, list[0].percent); assertEquals("No data", list[2].error)
            assertEquals("9", c.add("magnet:?xt=urn:btih:abc", paused = true, folder = "/dl/x"))
            c.pause("3"); c.resume("3"); c.remove("3", deleteData = true)
            assertEquals("4.0.6", c.stats().version)
            assertEquals(listOf("torrent-get", "torrent-add", "torrent-stop", "torrent-start", "torrent-remove", "session-stats", "session-get"), calls.map { it["method"] })
            assertEquals(mapOf("filename" to "magnet:?xt=urn:btih:abc", "paused" to true, "download-dir" to "/dl/x"), calls[1]["arguments"])
            assertEquals(mapOf("ids" to listOf(3L), "delete-local-data" to true), calls[4]["arguments"])
            try { TransmissionClient(ServerProfile("t", RemoteKind.TRANSMISSION, "http://127.0.0.1:${s.address.port}", "admin", "wrong"), JdkHttpClient()).list(); fail() } catch (e: RemoteException) { assertTrue(e.authFailed) }
        } finally { s.stop(0) }
    }

    @Test fun qBittorrentClientLoginAndCommands() {
        val seen = ArrayList<String>()
        var v5 = true
        val s = httpServer { ex ->
            val path = ex.requestURI.path; val body = String(ex.requestBody.readBytes())
            if (path == "/api/v2/auth/login") {
                if (body == "username=admin&password=p%40ss") { ex.responseHeaders.add("Set-Cookie", "SID=abc123; HttpOnly; path=/"); ex.reply(200, "Ok.") } else ex.reply(200, "Fails.")
                return@httpServer
            }
            if (ex.requestHeaders.getFirst("Cookie") != "SID=abc123") { ex.reply(403, "Forbidden"); return@httpServer }
            synchronized(seen) { seen += "$path $body" }
            when (path) {
                "/api/v2/torrents/info" -> ex.reply(200, """[{"hash":"aa","name":"Movie","state":"downloading","size":2000,"completed":500,"dlspeed":9,"upspeed":1,"save_path":"/dl"},{"hash":"bb","name":"Seed","state":"stalledUP","size":10,"completed":10},{"hash":"cc","name":"P","state":"stoppedDL","size":10,"progress":0.5}]""")
                "/api/v2/transfer/info" -> ex.reply(200, """{"dl_info_speed":9,"up_info_speed":1}""")
                "/api/v2/app/version" -> ex.reply(200, "v5.0.1")
                "/api/v2/torrents/stop", "/api/v2/torrents/start" -> if (v5) ex.reply(200, "") else ex.reply(404, "")
                else -> ex.reply(200, "Ok.")
            }
        }
        try {
            val c = QBittorrentClient(ServerProfile("q", RemoteKind.QBITTORRENT, "http://127.0.0.1:${s.address.port}/", "admin", "p@ss"), JdkHttpClient())
            val l = c.list()
            assertEquals(listOf(RemoteTask.Status.ACTIVE, RemoteTask.Status.SEEDING, RemoteTask.Status.PAUSED), l.map { it.status }); assertEquals(25, l[0].percent); assertEquals(5L, l[2].doneBytes)
            assertNull(c.add("magnet:?xt=urn:btih:abc&dn=a b")); c.pause("aa")
            v5 = false; c.resume("aa"); c.remove("aa")
            assertEquals("v5.0.1", c.stats().version)
            assertTrue(seen.contains("/api/v2/torrents/add urls=magnet%3A%3Fxt%3Durn%3Abtih%3Aabc%26dn%3Da%20b&paused=false&stopped=false"))
            assertTrue(seen.contains("/api/v2/torrents/stop hashes=aa")); assertTrue(seen.contains("/api/v2/torrents/resume hashes=aa")); assertTrue(seen.contains("/api/v2/torrents/delete hashes=aa&deleteFiles=false"))
            try { QBittorrentClient(ServerProfile("q", RemoteKind.QBITTORRENT, "http://127.0.0.1:${s.address.port}", "admin", "bad"), JdkHttpClient()).list(); fail() } catch (e: RemoteException) { assertTrue(e.authFailed) }
        } finally { s.stop(0) }
    }

    @Test fun watcherDiffPairingAndRemoteSessionActions() {
        fun t(id: String, st: RemoteTask.Status) = RemoteTask(id, id, st, 10, 5, 0)
        val changes = RemoteWatcher.diff(listOf(t("a", RemoteTask.Status.ACTIVE), t("b", RemoteTask.Status.ACTIVE), t("c", RemoteTask.Status.COMPLETE), t("gone", RemoteTask.Status.PAUSED)),
            listOf(t("a", RemoteTask.Status.SEEDING), t("b", RemoteTask.Status.ERROR), t("c", RemoteTask.Status.COMPLETE), t("new", RemoteTask.Status.WAITING)))
        assertEquals(listOf("a:COMPLETED", "b:FAILED", "new:ADDED", "gone:REMOVED"), changes.map { "${it.task.id}:${it.kind}" })
        assertEquals(listOf("pause", "remove"), RemoteWatcher.visibleActions(listOf("pause", "open_file", "remove", "extract_archive"), remoteSession = true))
        assertEquals(4, RemoteWatcher.visibleActions(listOf("pause", "open_file", "remove", "extract_archive"), remoteSession = false).size)
        val p = PairingInfo("192.168.1.20", 6800, secret, tls = true, name = "هاتفي")
        assertEquals(p, PairingInfo.decode(p.encode())); assertFalse(p.toString().contains(secret))
        for (bad in listOf("http://x", "powerfast://pair?host=h&port=0&token=$secret", "powerfast://pair?host=h&port=6800&token=short", "powerfast://pair?host=a%2Fb&port=6800&token=$secret")) assertNull(PairingInfo.decode(bad))
    }
}
