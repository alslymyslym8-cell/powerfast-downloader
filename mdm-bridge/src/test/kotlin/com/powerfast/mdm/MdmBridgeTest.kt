package com.powerfast.mdm

import com.powerfast.core.util.Json
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadState
import com.powerfast.model.FailureKind
import com.sun.net.httpserver.HttpServer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.random.Random

class MdmBridgeTest {

    /** An engine stand-in: answers each connection's one line with [answer] of what it was sent. */
    private fun fakeEngine(dir: File, token: String = "secret-token", answer: (Map<String, Any?>) -> String): ServerSocket {
        val server = ServerSocket(0, 8, InetAddress.getLoopbackAddress())
        File(dir, "ipc.json").writeText(Json.stringify(mapOf("port" to server.localPort, "token" to token)))
        thread(isDaemon = true) {
            while (!server.isClosed) {
                try {
                    server.accept().use { s ->
                        val line = s.getInputStream().bufferedReader().readLine() ?: return@use
                        s.getOutputStream().write((answer(Json.parseObject(line)) + "\n").toByteArray())
                    }
                } catch (_: Exception) {
                    return@thread
                }
            }
        }
        return server
    }

    @Test
    fun `sends the token and leaves out empty fields`(@TempDir dir: File) {
        var seen: Map<String, Any?> = emptyMap()
        fakeEngine(dir) { seen = it; "ok" }.use {
            MdmDownloads(MdmClient(dir)).add(AddRequest(url = "https://example.com/a.bin", headers = mapOf("Referer" to "https://example.com/", "Cookie" to "k=v")))
        }
        assertEquals("secret-token", seen["token"])
        assertEquals("https://example.com/a.bin", seen["url"])
        assertEquals("https://example.com/", seen["referer"])
        assertEquals("k=v", seen["cookies"])
        assertFalse(seen.containsKey("name"))
        assertFalse(seen.containsKey("category"))
    }

    @Test
    fun `turns the engine's refusals into errors without the token`(@TempDir dir: File) {
        fakeEngine(dir) { "denied" }.use {
            val e = assertThrows(MdmException::class.java) { MdmClient(dir).ask(mapOf("query" to "list")) }
            assertEquals("denied", e.code)
            assertFalse(e.message!!.contains("secret-token"))
        }
        fakeEngine(dir) { """{"error":"the API is off","code":"api-off"}""" }.use {
            val e = assertThrows(MdmException::class.java) { MdmClient(dir).ask(mapOf("query" to "list")) }
            assertEquals("api-off", e.code)
        }
    }

    @Test
    fun `says not running without an engine`(@TempDir dir: File) {
        assertFalse(MdmClient(dir).isRunning())
        assertEquals("not-running", assertThrows(MdmException::class.java) { MdmClient(dir).ask(emptyMap()) }.code)
        File(dir, "ipc.json").writeText("""{"port":1,"token":"t"}""")
        assertFalse(MdmClient(dir, timeoutMillis = 500).isRunning())
    }

    @Test
    fun `maps the engine's list onto the model`(@TempDir dir: File) {
        val list = """{"downloads":[
            {"id":1,"file":"a.bin","url":"https://e.com/a.bin","path":"/d/a.bin","status":"Downloading","size":100,"downloaded":40,"speed":10,"left":6},
            {"id":2,"file":"b.bin","url":"https://e.com/b.bin","path":"/d/b.bin","status":"Error","size":null,"downloaded":0,"speed":0,"error":"the server answered 404 Not Found"},
            {"id":3,"file":"c.bin","url":"https://e.com/c.bin","path":"/d/c.bin","status":"Complete","size":5,"downloaded":5,"speed":0,"finished":1700000000}
          ],"speed":10,"queues":[{"name":"Main download queue","running":true,"ids":[1]}],"categories":[{"key":"Video","name":"Video"}],"free":123}"""
            .replace("\n", "")
        fakeEngine(dir) { list }.use {
            val snap = MdmDownloads(MdmClient(dir)).snapshot()
            assertEquals(listOf(DownloadState.RUNNING, DownloadState.FAILED, DownloadState.COMPLETED), snap.downloads.map { it.state })
            assertEquals(6L, snap.downloads[0].etaSeconds)
            assertNull(snap.downloads[1].totalBytes)
            assertEquals(FailureKind.HTTP, snap.downloads[1].failure)
            assertEquals(1_700_000_000_000L, snap.downloads[2].completedAtMillis)
            assertEquals(MdmQueue("Main download queue", true, listOf(1L)), snap.queues.single())
            assertEquals(listOf("Video"), snap.categories)
            assertEquals(123L, snap.freeBytes)
        }
    }

    @Test
    fun `sends device and video commands in the engine's shape`(@TempDir dir: File) {
        val seen = mutableListOf<Map<String, Any?>>()
        fakeEngine(dir) { seen += it; """{"paired":[],"found":[],"sending":0,"state":"pending","token":"t1"}""" }.use {
            val api = MdmDownloads(MdmClient(dir))
            api.pairWith("192.168.1.20", "12345678")
            api.sendTo("phone", listOf(4L))
            assertEquals("pending", api.lookUpVideo("https://example.com/watch").state)
            api.pickVideo("t1", 2, subtitleCode = "ar")
        }
        assertEquals(mapOf("do" to "pair", "address" to "192.168.1.20", "code" to "12345678"), seen[0]["send_to"])
        assertEquals("send", (seen[1]["send_to"] as Map<*, *>)["do"])
        assertEquals("https://example.com/watch", (seen[2]["video_lookup"] as Map<*, *>)["address"])
        assertEquals("ar", (seen[3]["video_pick"] as Map<*, *>)["sub_lang"])
    }

    // ---- The engine's settings (downloads.json) ----

    @Test
    fun `reads the app's proxy as the engine can take it`() {
        assertEquals(MdmProxyRoute.Direct, MdmProxyRoute.of(null))
        assertEquals(MdmProxyRoute.Direct, MdmProxyRoute.of("  "))
        assertEquals(MdmProxyRoute.Socks5("10.0.0.2", 1080, "", ""), MdmProxyRoute.of("socks5://10.0.0.2"))
        assertEquals(MdmProxyRoute.Socks5("proxy.example", 9050, "ann", "p@ss"), MdmProxyRoute.of("socks5h://ann:p%40ss@proxy.example:9050"))
        assertEquals(MdmProxyRoute.Unsupported(MdmProxyRoute.Why.NOT_SOCKS5), MdmProxyRoute.of("http://10.0.0.2:8080"))
        assertEquals(MdmProxyRoute.Unsupported(MdmProxyRoute.Why.NOT_SOCKS5), MdmProxyRoute.of("socks4://10.0.0.2:1080"))
        assertEquals(MdmProxyRoute.Unsupported(MdmProxyRoute.Why.INVALID), MdmProxyRoute.of("https://10.0.0.2:8080"))
        assertEquals(MdmProxyRoute.Unsupported(MdmProxyRoute.Why.INVALID), MdmProxyRoute.of("not a proxy"))
        assertEquals(MdmProxyRoute.Unsupported(MdmProxyRoute.Why.LOGIN), MdmProxyRoute.of("socks5://ann:keychain%3Ax@10.0.0.2:1080"))
        assertEquals(MdmProxyRoute.Unsupported(MdmProxyRoute.Why.LOGIN), MdmProxyRoute.of("socks5://:secret@10.0.0.2:1080"))
        // The login never shows in a text made of the route.
        assertFalse(MdmProxyRoute.of("socks5://ann:hunter2@10.0.0.2:1080").toString().contains("hunter2"))
        assertFalse(MdmEngineSettings(MdmProxyRoute.of("socks5://ann:hunter2@10.0.0.2:1080")).toString().contains("hunter2"))
    }

    @Test
    fun `builds the engine's setting names and types`() {
        val direct = MdmEngineSettings().patch()
        assertEquals(MdmJson.Num("0"), direct["proxy_mode"])
        assertEquals(false, direct["torrent_proxy"])
        assertEquals(false, direct["global_limit_on"])
        assertEquals(false, direct["remote_on"])
        assertFalse(direct.containsKey("global_limit_kb"))
        assertFalse(direct.containsKey("proxy_host"))

        val p = MdmEngineSettings(MdmProxyRoute.of("socks5://ann:pw@10.0.0.2:1081"), speedLimitBytesPerSecond = 1_500_000, remoteControl = true).patch()
        assertEquals(MdmJson.Num("3"), p["proxy_mode"])
        assertEquals("socks5", p["proxy_kind"])
        assertEquals("10.0.0.2", p["proxy_host"])
        assertEquals("1081", p["proxy_port"]) // text in the engine
        assertEquals("ann", p["proxy_user"])
        assertEquals("pw", p["proxy_pass"])
        assertEquals(true, p["proxy_remote_dns"])
        assertEquals(true, p["torrent_proxy"])
        assertEquals(true, p["global_limit_on"])
        assertEquals(MdmJson.Num("1465"), p["global_limit_kb"]) // KB/s, rounded up
        assertEquals(false, p["global_only_active"])
        assertEquals(true, p["remote_on"])
        assertEquals(MdmJson.Num("1"), MdmEngineSettings(speedLimitBytesPerSecond = 1).patch()["global_limit_kb"])
        assertEquals(false, MdmEngineSettings(speedLimitBytesPerSecond = 0).patch()["global_limit_on"])
        assertThrows(MdmException::class.java) { MdmEngineSettings(MdmProxyRoute.of("http://10.0.0.2:8080")).patch() }
    }

    @Test
    fun `keeps every other value of the list file as it was`(@TempDir dir: File) {
        val original = javaClass.getResource("/engine-list.json")!!.readText()
        // Numbers a Long or a Double would not give back as they were.
        val odd = original.replaceFirst("{", """{"big":18446744073709551615,"fraction":0.10,"exp":1e3,"text":"a\u0000\"\\/ي",""")
        File(dir, "downloads.json").writeText(odd)
        val file = MdmSettingsFile(dir)
        val wanted = MdmEngineSettings(MdmProxyRoute.of("socks5://ann:pw@10.0.0.2:1081"), 2048 * 1024, remoteControl = false)
        assertFalse(file.isApplied(wanted))
        file.apply(wanted)
        assertTrue(file.isApplied(wanted))
        assertFalse(file.isApplied(wanted.copy(speedLimitBytesPerSecond = null)))
        assertFalse(file.isApplied(wanted.copy(proxy = MdmProxyRoute.of("socks5://ann:other@10.0.0.2:1081"))))

        val text = File(dir, "downloads.json").readText()
        assertTrue(text.contains("\"big\":18446744073709551615,\"fraction\":0.10,\"exp\":1e3,"), "numbers are written as they were read")
        @Suppress("UNCHECKED_CAST")
        val before = MdmJson.parse(odd) as Map<String, Any?>
        @Suppress("UNCHECKED_CAST")
        val after = MdmJson.parse(text) as Map<String, Any?>
        assertEquals(before.keys.toList(), after.keys.toList())
        assertEquals(before - "settings", after - "settings")
        val s0 = before["settings"] as Map<*, *>
        val s1 = after["settings"] as Map<*, *>
        val changed = wanted.patch().keys
        assertEquals(s0.keys.toList(), s1.keys.toList(), "no setting added or lost (the fixture has them all)")
        assertEquals(s0 - changed, s1 - changed)
        assertEquals(MdmJson.Num("3"), s1["proxy_mode"])
        assertEquals("1081", s1["proxy_port"])
        assertEquals(MdmJson.Num("2048"), s1["global_limit_kb"])
        // The core parser reads the result too (a second opinion that it is JSON).
        assertEquals(before.size, Json.parseObject(text).size)

        // Once the engine stored the password in its own form, the settings still count as applied.
        File(dir, "downloads.json").writeText(text.replace("\"proxy_pass\":\"pw\"", "\"proxy_pass\":\"keychain:1234\""))
        assertTrue(file.isApplied(wanted))
        // A value changed behind the mark (the engine started a new list) does not.
        File(dir, "downloads.json").writeText(text.replace("\"proxy_mode\":3", "\"proxy_mode\":1"))
        assertFalse(file.isApplied(wanted))
    }

    @Test
    fun `makes a first list file and never replaces one it cannot read`(@TempDir dir: File) {
        val file = MdmSettingsFile(File(dir, "data"))
        val wanted = MdmEngineSettings(speedLimitBytesPerSecond = 512 * 1024)
        assertFalse(file.isApplied(wanted))
        file.apply(wanted)
        assertTrue(file.isApplied(wanted))
        val made = Json.parseObject(File(dir, "data/downloads.json").readText())
        assertEquals(1L, made["next_id"])
        assertEquals(emptyList<Any?>(), made["items"])
        assertEquals(3L, made["version"])
        assertEquals(512L, (made["settings"] as Map<*, *>)["global_limit_kb"])

        for (broken in listOf("{\"next_id\":1,\"items\":[", "[]", "{\"settings\":{}}", "")) {
            val d = File(dir, "broken${broken.length}").apply { mkdirs() }
            File(d, "downloads.json").writeText(broken)
            val e = assertThrows(MdmException::class.java) { MdmSettingsFile(d).apply(wanted) }
            assertEquals("settings-not-written", e.code)
            assertEquals(broken, File(d, "downloads.json").readText(), "the unreadable file is left as it is")
            assertFalse(MdmSettingsFile(d).isApplied(wanted))
        }
    }

    /**
     * The real engine (MDM_ENGINE_BIN): it starts from a list file made here, keeps to the speed limit written
     * into it, and with a SOCKS5 proxy that does not answer it fails the download without ever reaching the server.
     */
    @Test
    fun `the real engine takes the settings file - limit and fail-closed proxy`(@TempDir dir: File) {
        val bin = System.getenv("MDM_ENGINE_BIN").orEmpty()
        assumeTrue(bin.isNotEmpty() && File(bin).canExecute(), "MDM_ENGINE_BIN is not set: live test skipped")
        val payload = Random(9).nextBytes(3 * 1024 * 1024)
        val hits = java.util.concurrent.atomic.AtomicInteger()
        val files = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
        files.createContext("/limited.bin") { ex ->
            hits.incrementAndGet()
            if (ex.requestMethod == "HEAD") {
                ex.responseHeaders.add("Content-Length", payload.size.toString())
                ex.sendResponseHeaders(200, -1)
            } else {
                ex.sendResponseHeaders(200, payload.size.toLong())
                runCatching { ex.responseBody.use { it.write(payload) } }
            }
            ex.close()
        }
        files.executor = java.util.concurrent.Executors.newCachedThreadPool()
        files.start()
        val data = File(dir, "data").apply { mkdirs() }
        val downloads = File(dir, "downloads").apply { mkdirs() }
        val settings = MdmSettingsFile(data)
        val client = MdmClient(data)
        val api = MdmDownloads(client)
        val url = "http://127.0.0.1:${files.address.port}/limited.bin"
        fun waitFor(what: String, tries: Int = 400, test: () -> Boolean) {
            repeat(tries) { if (test()) return; Thread.sleep(100) }
            throw AssertionError("timed out waiting for $what\n" + File(dir, "engine.log").readText().takeLast(2000))
        }
        fun run(block: () -> Unit) {
            val engine = ProcessBuilder(bin, "--headless", "--data", data.path, "--downloads", downloads.path)
                .apply { environment()["MDM_DATA_DIR"] = data.path; environment()["MDM_REMOTE"] = "off" }
                .redirectErrorStream(true).redirectOutput(File(dir, "engine.log")).start()
            try {
                waitFor("the engine") { client.isRunning() }
                client.turnApiOn()
                block()
            } finally {
                engine.destroy() // SIGTERM: the list is saved
                if (!engine.waitFor(15, TimeUnit.SECONDS)) engine.destroyForcibly()
                File(data, "ipc.json").delete()
            }
        }
        fun row() = api.snapshot().downloads.firstOrNull { it.url == url }
        fun asideFiles() = data.list().orEmpty().filter { it.contains("corrupt") }
        try {
            // 1. A first list file with a limit of 1 MiB/s: 3 MiB take about 3 s (unlimited: well under 1 s).
            val limited = MdmEngineSettings(speedLimitBytesPerSecond = 1024 * 1024)
            settings.apply(limited)
            run {
                val t0 = System.nanoTime()
                api.add(AddRequest(url = url))
                waitFor("the limited download") { row()?.state == DownloadState.COMPLETED }
                val seconds = (System.nanoTime() - t0) / 1e9
                assertTrue(seconds > 1.8, "3 MiB at 1 MiB/s took $seconds s")
                api.remove(listOf(row()!!.id))
            }
            assertTrue(asideFiles().isEmpty(), "the engine read the file made here as a list: ${asideFiles()}")
            assertTrue(settings.isApplied(limited), "still applied after the engine saved its list")

            // 2. The engine's own saved file, changed: a SOCKS5 proxy on a port where nothing listens.
            val dead = ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { it.localPort }
            val proxied = MdmEngineSettings(MdmProxyRoute.of("socks5://ann:pw@127.0.0.1:$dead"))
            settings.apply(proxied)
            val before = hits.get()
            run {
                api.add(AddRequest(url = url))
                waitFor("the failure", tries = 900) { row()?.state == DownloadState.FAILED }
                assertTrue(row()!!.failureDetail.orEmpty().let { "SOCKS" in it || "proxy" in it }, "the error names the proxy: ${row()!!.failureDetail} (server reached ${hits.get() - before} times)")
                assertEquals(before, hits.get(), "the server was never reached around the proxy")
            }
            assertTrue(asideFiles().isEmpty(), "the engine read the changed file as its list: ${asideFiles()}")
            assertTrue(settings.isApplied(proxied), "still applied after the engine saved the password its way")
        } finally {
            files.stop(0)
        }
    }

    /** The real engine (MDM_ENGINE_BIN = its program): a download with a pause and a resume, checked by SHA-256. */
    @Test
    fun `drives the real engine through a paused and resumed download`(@TempDir dir: File) {
        val bin = System.getenv("MDM_ENGINE_BIN").orEmpty()
        assumeTrue(bin.isNotEmpty() && File(bin).canExecute(), "MDM_ENGINE_BIN is not set: live test skipped")
        val payload = Random(7).nextBytes(24 * 1024 * 1024)
        val files = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
        files.createContext("/sample.bin") { ex ->
            val range = Regex("""bytes=(\d+)-(\d*)""").find(ex.requestHeaders.getFirst("Range").orEmpty())
            val start = range?.groupValues?.get(1)?.toInt() ?: 0
            val end = range?.groupValues?.get(2)?.takeIf { it.isNotEmpty() }?.toInt() ?: (payload.size - 1)
            ex.responseHeaders.add("Accept-Ranges", "bytes")
            ex.responseHeaders.add("ETag", "\"pf-test\"")
            if (range != null) ex.responseHeaders.add("Content-Range", "bytes $start-$end/${payload.size}")
            if (ex.requestMethod == "HEAD") {
                ex.responseHeaders.add("Content-Length", (end - start + 1).toString())
                ex.sendResponseHeaders(if (range != null) 206 else 200, -1)
                ex.close()
                return@createContext
            }
            ex.sendResponseHeaders(if (range != null) 206 else 200, (end - start + 1).toLong())
            try {
                ex.responseBody.use { out ->
                    var at = start
                    while (at <= end) { // slow, so that the pause lands mid-download
                        val next = minOf(at + 256 * 1024, end + 1)
                        out.write(payload, at, next - at)
                        out.flush()
                        at = next
                        Thread.sleep(15)
                    }
                }
            } catch (_: Exception) {
                // The engine dropped the connection (pause).
            }
        }
        files.executor = java.util.concurrent.Executors.newCachedThreadPool()
        files.start()
        val data = File(dir, "data").apply { mkdirs() }
        val downloads = File(dir, "downloads").apply { mkdirs() }
        val engine = ProcessBuilder(bin, "--headless", "--data", data.path, "--downloads", downloads.path)
            .apply { environment()["MDM_DATA_DIR"] = data.path; environment()["MDM_REMOTE"] = "off" }
            .redirectErrorStream(true).redirectOutput(File(dir, "engine.log")).start()
        try {
            val client = MdmClient(data)
            val api = MdmDownloads(client)
            val url = "http://127.0.0.1:${files.address.port}/sample.bin"
            fun waitFor(what: String, test: () -> Boolean) {
                repeat(300) { if (test()) return; Thread.sleep(100) }
                throw AssertionError("timed out waiting for $what\n" + File(dir, "engine.log").readText().takeLast(2000))
            }
            fun row() = api.snapshot().downloads.firstOrNull { it.url == url }
            waitFor("the engine") { client.isRunning() }
            client.turnApiOn()
            api.add(AddRequest(url = url))
            waitFor("the first megabyte") { (row()?.downloadedBytes ?: 0) > 1024 * 1024 }
            val id = row()!!.id
            api.pause(listOf(id))
            waitFor("the pause") { row()?.state == DownloadState.PAUSED }
            assertTrue(row()!!.downloadedBytes < payload.size, "the pause came before the end")
            api.start(listOf(id))
            waitFor("the end") { row()?.state == DownloadState.COMPLETED }
            fun sha(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }
            assertEquals(sha(payload), sha(File(row()!!.destinationLabel).readBytes()))
            assertTrue(api.devices().paired.isEmpty())
            api.remove(listOf(id))
            assertNull(row())
        } finally {
            engine.destroy()
            if (!engine.waitFor(10, TimeUnit.SECONDS)) engine.destroyForcibly()
            files.stop(0)
        }
    }

    @Test
    fun `the files of finished downloads are read and of others not`(@TempDir dir: File) {
        val list = """{"downloads":[
            {"id":1,"url":"https://x/a","file":"a","status":"Complete","path":"/d/a","finished":77},
            {"id":2,"url":"https://x/b","file":"b","status":"Complete","path":"/d/b","kind":"torrent"},
            {"id":3,"url":"https://x/c","file":"c","status":"Downloading","path":"/d/c"}]}""".replace("\n", "")
        val s = fakeEngine(dir) { list }.use { MdmDownloads(MdmClient(dir)).snapshot() }
        assertEquals(mapOf(1L to MdmFile("/d/a", null, 77), 2L to MdmFile("/d/b", "torrent", 0)), s.files)
    }
}
