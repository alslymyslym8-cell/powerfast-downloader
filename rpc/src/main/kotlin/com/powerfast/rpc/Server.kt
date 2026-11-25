package com.powerfast.rpc

import com.powerfast.r3.common.Json
import com.powerfast.r3.common.Secrets
import com.powerfast.r3.common.Urls
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.security.MessageDigest
import java.util.Base64
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.Semaphore
import javax.net.ServerSocketFactory

/**
 * Settings of the served API. Defaults are the safe ones: off the network (loopback only), a random secret,
 * no browser origins. Listening beyond loopback needs [allowLan], a secret, and TLS unless the user has
 * explicitly accepted plain HTTP (S-0029).
 */
data class RpcConfig(
    val port: Int = 6800,
    val secret: String = "",
    val allowLan: Boolean = false,
    val bindAddress: String = "127.0.0.1",
    /** Extra Host names accepted besides loopback names and the bind address (DNS-rebinding defence, S-0061). */
    val allowedHosts: List<String> = emptyList(),
    /** Exact origins (scheme://host[:port]) of web UIs allowed to call the API (A-0480). Empty = none; "*" is never honoured. */
    val allowedOrigins: List<String> = emptyList(),
    val maxRequestBytes: Int = 2 shl 20,
    val tls: Boolean = false,
    val plainHttpOnLanAccepted: Boolean = false,
    /** S-0062: after this many wrong secrets from one address it is refused for [banMinutes]. */
    val maxAuthFailures: Int = 5,
    val banMinutes: Int = 15,
    val enableRest: Boolean = true,
    val enableMcp: Boolean = false,
    val maxConnections: Int = 16,
    val idleTimeoutMillis: Int = 30_000,
) {
    /** Reasons the server must not start; stable codes for the UI. */
    fun problems(): List<String> = buildList {
        if (port !in 1024..65535) add("port_out_of_range")
        if (secret.length < 16) add("secret_too_short")
        val loopback = bindAddress == "127.0.0.1" || bindAddress == "::1" || bindAddress == "localhost"
        if (!loopback && !allowLan) add("lan_not_enabled")
        if (!loopback && allowLan && !tls && !plainHttpOnLanAccepted) add("plain_http_on_lan_needs_opt_in")
        if (allowedOrigins.any { it == "*" || it == "null" || !(it.startsWith("http://") || it.startsWith("https://")) }) add("origin_not_exact")
    }

    val isLoopbackOnly: Boolean get() = bindAddress == "127.0.0.1" || bindAddress == "::1" || bindAddress == "localhost"

    override fun toString(): String = "RpcConfig(port=$port, bind=$bindAddress, allowLan=$allowLan, tls=$tls, secret=<hidden>)"

    companion object {
        /** S-0022: a fresh random secret from a cryptographic source. */
        fun newSecret(): String = Secrets.randomToken(24)
        /** Masked form for a settings field: first and last two characters only. */
        fun mask(secret: String): String = if (secret.length < 8) "•".repeat(secret.length) else secret.take(2) + "•".repeat(secret.length - 4) + secret.takeLast(2)
    }
}

/** Login-failure ban (S-0062). Addresses are kept in memory only. */
class AuthGuard(private val maxFailures: Int, private val banMillis: Long, private val clock: () -> Long = System::currentTimeMillis) {
    private class Entry(var failures: Int = 0, var bannedUntil: Long = 0, var last: Long = 0)
    private val entries = HashMap<String, Entry>()

    @Synchronized fun isBanned(address: String): Boolean = (entries[address]?.bannedUntil ?: 0) > clock()

    @Synchronized fun failure(address: String) {
        val now = clock()
        if (entries.size > 10_000) entries.entries.removeIf { it.value.bannedUntil < now && now - it.value.last > banMillis }
        val e = entries.getOrPut(address) { Entry() }
        if (now - e.last > banMillis) e.failures = 0
        e.failures++; e.last = now
        if (e.failures >= maxFailures) { e.bannedUntil = now + banMillis; e.failures = 0 }
    }

    @Synchronized fun success(address: String) { entries[address]?.let { if (it.bannedUntil <= clock()) entries.remove(address) } }
}

class HttpExchange(val method: String, val target: String, val headers: Map<String, String>, val body: ByteArray, val remote: String) {
    val path: String get() = target.substringBefore('?')
    val query: Map<String, String> get() = target.substringAfter('?', "").split('&').filter { it.contains('=') }.associate { Urls.percentDecode(it.substringBefore('=')) to Urls.percentDecode(it.substringAfter('=').replace('+', ' ')) }
    fun header(name: String): String? = headers[name.lowercase()]
}

class HttpReply(val status: Int, val body: ByteArray = ByteArray(0), val contentType: String = "application/json", val headers: Map<String, String> = emptyMap()) {
    companion object {
        fun json(status: Int, value: Any?): HttpReply = HttpReply(status, Json.stringify(value).toByteArray(Charsets.UTF_8))
        fun error(status: Int, message: String): HttpReply = json(status, mapOf("error" to message))
    }
}

/**
 * Request routing and every security check, with no sockets (so it is fully testable):
 * Host allow-list, Origin allow-list, ban list, method rules (GET never changes state, S-0100), size limit,
 * token checks for JSON-RPC, REST (A-0484) and MCP (A-0485).
 */
class RpcRouter(private val config: RpcConfig, private val backend: RpcBackend, clock: () -> Long = System::currentTimeMillis) {
    val rpc = Aria2Rpc(backend, config.secret)
    val guard = AuthGuard(config.maxAuthFailures, config.banMinutes * 60_000L, clock)

    private val hardening = mapOf("X-Content-Type-Options" to "nosniff", "X-Frame-Options" to "DENY", "Content-Security-Policy" to "default-src 'none'; frame-ancestors 'none'",
        "Referrer-Policy" to "no-referrer", "Cache-Control" to "no-store")

    fun hostAllowed(hostHeader: String?): Boolean {
        val h = hostHeader?.trim()?.lowercase() ?: return false
        val name = if (h.startsWith("[")) h.substringBefore(']') + "]" else h.substringBefore(':')
        return name in setOf("localhost", "127.0.0.1", "[::1]") || name == config.bindAddress.lowercase() || config.allowedHosts.any { it.equals(name, true) }
    }

    private fun bearerOk(x: HttpExchange): Boolean {
        val a = x.header("authorization") ?: return false
        return a.startsWith("Bearer ", true) && Secrets.equal(a.substring(7).trim(), config.secret)
    }

    fun handle(x: HttpExchange): HttpReply {
        val origin = x.header("origin")
        val reply = route(x, origin)
        val h = LinkedHashMap(hardening)
        if (origin != null && origin in config.allowedOrigins) { h["Access-Control-Allow-Origin"] = origin; h["Vary"] = "Origin" }
        h.putAll(reply.headers)
        return HttpReply(reply.status, reply.body, reply.contentType, h)
    }

    private fun route(x: HttpExchange, origin: String?): HttpReply {
        if (!hostAllowed(x.header("host"))) return HttpReply.error(403, "host not allowed")
        if (origin != null && origin !in config.allowedOrigins) return HttpReply.error(403, "origin not allowed")
        if (guard.isBanned(x.remote)) return HttpReply.error(429, "too many failed attempts")
        if (x.method == "OPTIONS") {
            return HttpReply(204, headers = mapOf("Access-Control-Allow-Methods" to "POST, GET, DELETE, OPTIONS", "Access-Control-Allow-Headers" to "Content-Type, Authorization", "Access-Control-Max-Age" to "600"))
        }
        return when {
            x.path == "/jsonrpc" -> jsonRpc(x)
            x.path == "/mcp" && config.enableMcp -> authed(x) { Mcp(backend, rpc.gids).handle(x) }
            x.path.startsWith("/api/v1/") && config.enableRest -> authed(x) { rest(x) }
            else -> HttpReply.error(404, "not found")
        }
    }

    private fun authed(x: HttpExchange, block: () -> HttpReply): HttpReply {
        if (!bearerOk(x)) { guard.failure(x.remote); return HttpReply(401, Json.stringify(mapOf("error" to "unauthorized")).toByteArray(), headers = mapOf("WWW-Authenticate" to "Bearer")) }
        guard.success(x.remote)
        return block()
    }

    private fun jsonRpc(x: HttpExchange): HttpReply {
        val (text, readOnly) = when (x.method) {
            "POST" -> String(x.body, Charsets.UTF_8) to false
            "GET" -> {
                val q = x.query
                val method = q["method"] ?: return HttpReply.error(400, "method missing")
                val params = q["params"]?.let { try { String(Base64.getDecoder().decode(it.replace('-', '+').replace('_', '/')), Charsets.UTF_8) } catch (_: Exception) { return HttpReply.error(400, "params are not base64") } } ?: "[]"
                val parsed = try { Json.parse(params) } catch (_: Json.ParseException) { return HttpReply.error(400, "params are not JSON") }
                Json.stringify(linkedMapOf("jsonrpc" to "2.0", "id" to (q["id"] ?: "0"), "method" to method, "params" to parsed)) to true
            }
            else -> return HttpReply.error(405, "method not allowed")
        }
        val r = rpc.handle(text, readOnly)
        if (r.authFailed) guard.failure(x.remote) else guard.success(x.remote)
        return if (r.body == null) HttpReply(204) else HttpReply(200, r.body.toByteArray(Charsets.UTF_8), "application/json-rpc")
    }

    private fun view(d: RpcDownload): Map<String, Any?> = linkedMapOf("id" to rpc.gids.gidFor(d.id), "status" to d.status, "fileName" to d.fileName, "totalBytes" to d.totalLength,
        "downloadedBytes" to d.completedLength, "bytesPerSecond" to d.downloadSpeed, "folder" to d.dir, "error" to d.errorMessage)

    /** REST with a bearer token (A-0484). GET reads; POST and DELETE change state. */
    private fun rest(x: HttpExchange): HttpReply {
        val seg = x.path.removePrefix("/api/v1/").trimEnd('/').split('/')
        fun id(): Long? = seg.getOrNull(1)?.let { rpc.gids.idFor(it) }
        return when {
            seg[0] == "stats" && x.method == "GET" -> backend.stat().let { HttpReply.json(200, linkedMapOf("bytesPerSecond" to it.downloadSpeed, "active" to it.numActive, "waiting" to it.numWaiting, "stopped" to it.numStopped, "version" to backend.version)) }
            seg[0] != "downloads" -> HttpReply.error(404, "not found")
            seg.size == 1 && x.method == "GET" -> HttpReply.json(200, backend.list().filter { d -> x.query["status"]?.let { it == d.status } ?: true }.map { view(it) })
            seg.size == 1 && x.method == "POST" -> {
                val m = try { Json.parseObject(String(x.body, Charsets.UTF_8)) } catch (_: Json.ParseException) { return HttpReply.error(400, "body is not a JSON object") }
                val urls = ((m["urls"] as? List<*>)?.filterIsInstance<String>() ?: listOfNotNull(m["url"] as? String)).filter { AddOptions.acceptableUri(it) }
                if (urls.isEmpty()) return HttpReply.error(400, "no acceptable url")
                val opts = RpcAddOptions(AddOptions.safeName(m["fileName"] as? String), AddOptions.safeSubFolder(m["folder"] as? String), startPaused = m["paused"] == true,
                    connections = (m["connections"] as? Number)?.toInt()?.coerceIn(1, 32), checksum = m["checksum"] as? String)
                val newId = try { backend.add(urls, opts) } catch (e: Exception) { return HttpReply.error(409, e.message ?: "could not add") }
                HttpReply.json(201, mapOf("id" to rpc.gids.gidFor(newId)))
            }
            seg.size == 2 && x.method == "GET" -> id()?.let { backend.get(it) }?.let { HttpReply.json(200, view(it)) } ?: HttpReply.error(404, "no such download")
            seg.size == 2 && x.method == "DELETE" -> if (id()?.let { backend.remove(it) } == true) HttpReply(204) else HttpReply.error(404, "no such download")
            seg.size == 3 && x.method == "POST" && seg[2] in setOf("pause", "resume") -> {
                val i = id() ?: return HttpReply.error(404, "no such download")
                if (if (seg[2] == "pause") backend.pause(i) else backend.resume(i)) HttpReply(204) else HttpReply.error(409, "cannot ${seg[2]}")
            }
            x.method == "GET" || x.method == "POST" || x.method == "DELETE" -> HttpReply.error(404, "not found")
            else -> HttpReply.error(405, "method not allowed")
        }
    }
}

/**
 * Model Context Protocol endpoint for AI agents (A-0485): JSON-RPC over HTTP POST with tools to list, add,
 * pause and resume downloads. Off by default; same bearer token as REST. Tools cannot read files or run anything.
 */
internal class Mcp(private val backend: RpcBackend, private val gids: GidMap) {
    private fun tool(name: String, description: String, props: Map<String, Any?>, required: List<String>) =
        linkedMapOf("name" to name, "description" to description, "inputSchema" to linkedMapOf("type" to "object", "properties" to props, "required" to required))

    private val tools = listOf(
        tool("list_downloads", "List downloads with their status and progress.", emptyMap(), emptyList()),
        tool("add_download", "Add a download by URL (http, https, ftp or magnet).", mapOf("url" to mapOf("type" to "string"), "paused" to mapOf("type" to "boolean")), listOf("url")),
        tool("pause_download", "Pause one download.", mapOf("id" to mapOf("type" to "string")), listOf("id")),
        tool("resume_download", "Resume one download.", mapOf("id" to mapOf("type" to "string")), listOf("id")),
    )

    fun handle(x: HttpExchange): HttpReply {
        if (x.method != "POST") return HttpReply.error(405, "method not allowed")
        val m = try { Json.parseObject(String(x.body, Charsets.UTF_8)) } catch (_: Json.ParseException) { return HttpReply.json(200, err(null, -32700, "Parse error")) }
        val id = m["id"]
        if (!m.containsKey("id")) return HttpReply(202)
        @Suppress("UNCHECKED_CAST") val params = m["params"] as? Map<String, Any?> ?: emptyMap()
        val result: Any? = when (m["method"]) {
            "initialize" -> linkedMapOf("protocolVersion" to "2025-03-26", "capabilities" to mapOf("tools" to emptyMap<String, Any?>()), "serverInfo" to mapOf("name" to "PowerFast Downloader", "version" to backend.version))
            "ping" -> emptyMap<String, Any?>()
            "tools/list" -> mapOf("tools" to tools)
            "tools/call" -> {
                @Suppress("UNCHECKED_CAST") val args = params["arguments"] as? Map<String, Any?> ?: emptyMap()
                val text = try { callTool(params["name"] as? String, args) } catch (e: IllegalArgumentException) { return HttpReply.json(200, ok(id, linkedMapOf("content" to listOf(mapOf("type" to "text", "text" to (e.message ?: "error"))), "isError" to true))) }
                linkedMapOf("content" to listOf(mapOf("type" to "text", "text" to text)), "isError" to false)
            }
            else -> return HttpReply.json(200, err(id, -32601, "Method not found"))
        }
        return HttpReply.json(200, ok(id, result))
    }

    private fun callTool(name: String?, a: Map<String, Any?>): String = when (name) {
        "list_downloads" -> Json.stringify(backend.list().map { linkedMapOf("id" to gids.gidFor(it.id), "status" to it.status, "fileName" to it.fileName, "totalBytes" to it.totalLength, "downloadedBytes" to it.completedLength) })
        "add_download" -> {
            val url = (a["url"] as? String)?.takeIf { AddOptions.acceptableUri(it) } ?: throw IllegalArgumentException("url is missing or not acceptable")
            "added " + gids.gidFor(backend.add(listOf(url), RpcAddOptions(startPaused = a["paused"] == true)))
        }
        "pause_download", "resume_download" -> {
            val id = (a["id"] as? String)?.let { gids.idFor(it) } ?: throw IllegalArgumentException("unknown id")
            if (if (name == "pause_download") backend.pause(id) else backend.resume(id)) "ok" else throw IllegalArgumentException("not possible in the current state")
        }
        else -> throw IllegalArgumentException("unknown tool")
    }

    private fun ok(id: Any?, result: Any?) = linkedMapOf("jsonrpc" to "2.0", "id" to id, "result" to result)
    private fun err(id: Any?, code: Int, message: String) = linkedMapOf("jsonrpc" to "2.0", "id" to id, "error" to mapOf("code" to code, "message" to message))
}

/**
 * Minimal HTTP/1.1 + WebSocket server for the router. One request per connection (`Connection: close`),
 * bounded header and body sizes, bounded concurrent connections, read time-outs. For TLS pass an
 * SSLServerSocketFactory as [socketFactory].
 */
class RpcHttpServer(private val config: RpcConfig, backend: RpcBackend, private val socketFactory: ServerSocketFactory = ServerSocketFactory.getDefault()) {
    val router = RpcRouter(config, backend)
    private var server: ServerSocket? = null
    private val pool = Executors.newCachedThreadPool { r -> Thread(r, "pf-rpc").apply { isDaemon = true } }
    private val slots = Semaphore(config.maxConnections)
    private val webSockets = CopyOnWriteArrayList<OutputStream>()

    val port: Int get() = server?.localPort ?: -1
    val isRunning: Boolean get() = server?.isClosed == false

    /** Starts listening. Throws IllegalStateException naming the first configuration problem when the settings are unsafe. */
    @Synchronized fun start(portOverride: Int? = null) {
        config.problems().firstOrNull()?.let { throw IllegalStateException(it) }
        if (isRunning) return
        val s = socketFactory.createServerSocket()
        s.reuseAddress = true
        s.bind(InetSocketAddress(InetAddress.getByName(config.bindAddress), portOverride ?: config.port), 16)
        server = s
        pool.execute {
            while (!s.isClosed) {
                val c = try { s.accept() } catch (_: IOException) { break }
                if (!slots.tryAcquire()) { try { c.close() } catch (_: IOException) { }; continue }
                pool.execute { try { serve(c) } catch (_: Exception) { } finally { slots.release(); try { c.close() } catch (_: IOException) { } } }
            }
        }
    }

    @Synchronized fun stop() {
        try { server?.close() } catch (_: IOException) { }
        server = null
        webSockets.forEach { try { it.close() } catch (_: IOException) { } }
        webSockets.clear()
    }

    /** Pushes an aria2 notification (e.g. "aria2.onDownloadComplete") to connected WebSocket clients. */
    fun notify(event: String, id: Long) {
        val text = router.rpc.notification(event, id) ?: return
        for (out in webSockets) try { synchronized(out) { writeFrame(out, 1, text.toByteArray(Charsets.UTF_8)) } } catch (_: IOException) { webSockets.remove(out) }
    }

    private fun readLine(input: InputStream, limit: Int): String? {
        val sb = ByteArrayOutputStream()
        while (true) {
            val b = input.read()
            if (b < 0) return if (sb.size() == 0) null else String(sb.toByteArray(), Charsets.ISO_8859_1)
            if (b == '\n'.code) return String(sb.toByteArray(), Charsets.ISO_8859_1).trimEnd('\r')
            if (sb.size() >= limit) throw IOException("line too long")
            sb.write(b)
        }
    }

    private fun write(out: OutputStream, r: HttpReply) {
        val reason = mapOf(200 to "OK", 201 to "Created", 202 to "Accepted", 204 to "No Content", 400 to "Bad Request", 401 to "Unauthorized", 403 to "Forbidden", 404 to "Not Found",
            405 to "Method Not Allowed", 409 to "Conflict", 411 to "Length Required", 413 to "Payload Too Large", 429 to "Too Many Requests", 431 to "Request Header Fields Too Large")[r.status] ?: "Status"
        val sb = StringBuilder("HTTP/1.1 ${r.status} $reason\r\n")
        if (r.body.isNotEmpty()) sb.append("Content-Type: ${r.contentType}\r\n")
        sb.append("Content-Length: ${r.body.size}\r\nConnection: close\r\n")
        for ((k, v) in r.headers) sb.append(k).append(": ").append(v.replace("\r", "").replace("\n", "")).append("\r\n")
        sb.append("\r\n")
        out.write(sb.toString().toByteArray(Charsets.ISO_8859_1)); out.write(r.body); out.flush()
    }

    private fun serve(c: Socket) {
        c.soTimeout = config.idleTimeoutMillis
        val input = c.getInputStream().buffered()
        val out = c.getOutputStream()
        val remote = c.inetAddress?.hostAddress ?: "?"
        val requestLine = readLine(input, 8192) ?: return
        val parts = requestLine.split(' ')
        if (parts.size != 3 || !parts[2].startsWith("HTTP/1.")) { write(out, HttpReply.error(400, "bad request")); return }
        val headers = HashMap<String, String>()
        var headerBytes = 0
        while (true) {
            val line = readLine(input, 8192) ?: break
            if (line.isEmpty()) break
            headerBytes += line.length
            if (headerBytes > 32 * 1024 || headers.size > 100) { write(out, HttpReply.error(431, "headers too large")); return }
            val i = line.indexOf(':')
            if (i <= 0) { write(out, HttpReply.error(400, "bad header")); return }
            headers[line.substring(0, i).trim().lowercase()] = line.substring(i + 1).trim()
        }
        if (headers["transfer-encoding"] != null) { write(out, HttpReply.error(411, "send a Content-Length")); return }
        val length = headers["content-length"]?.let { it.toIntOrNull() ?: -1 } ?: 0
        if (length < 0) { write(out, HttpReply.error(400, "bad length")); return }
        if (length > config.maxRequestBytes) { write(out, HttpReply.error(413, "request larger than ${config.maxRequestBytes} bytes")); return }
        val body = ByteArray(length)
        var got = 0
        while (got < length) { val n = input.read(body, got, length - got); if (n < 0) return; got += n }
        val x = HttpExchange(parts[0].uppercase(), parts[1], headers, body, remote)
        if (x.path == "/jsonrpc" && x.method == "GET" && headers["upgrade"]?.equals("websocket", true) == true) { webSocket(x, input, out, c); return }
        write(out, router.handle(x))
    }

    // ---- WebSocket (RFC 6455), text frames only ----

    private fun writeFrame(out: OutputStream, opcode: Int, payload: ByteArray) {
        val h = ByteArrayOutputStream()
        h.write(0x80 or opcode)
        when {
            payload.size < 126 -> h.write(payload.size)
            payload.size < 65536 -> { h.write(126); h.write(payload.size shr 8); h.write(payload.size and 0xff) }
            else -> { h.write(127); for (i in 7 downTo 0) h.write(((payload.size.toLong() shr (8 * i)) and 0xff).toInt()) }
        }
        out.write(h.toByteArray()); out.write(payload); out.flush()
    }

    private fun webSocket(x: HttpExchange, input: InputStream, out: OutputStream, c: Socket) {
        val origin = x.header("origin")
        val key = x.header("sec-websocket-key")
        if (!router.hostAllowed(x.header("host")) || (origin != null && origin !in config.allowedOrigins) || router.guard.isBanned(x.remote) || key == null || x.header("sec-websocket-version") != "13") {
            write(out, HttpReply.error(403, "websocket refused")); return
        }
        val accept = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-1").digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").toByteArray(Charsets.ISO_8859_1)))
        out.write("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: $accept\r\n\r\n".toByteArray(Charsets.ISO_8859_1)); out.flush()
        c.soTimeout = 10 * 60_000
        webSockets += out
        try {
            val message = ByteArrayOutputStream()
            while (true) {
                val b0 = input.read(); val b1 = input.read()
                if (b0 < 0 || b1 < 0) return
                val fin = b0 and 0x80 != 0; val opcode = b0 and 0x0f
                if (b1 and 0x80 == 0) return // clients must mask
                var len = (b1 and 0x7f).toLong()
                if (len == 126L) len = ((input.read() shl 8) or input.read()).toLong() else if (len == 127L) { len = 0; repeat(8) { len = (len shl 8) or input.read().toLong() } }
                if (len < 0 || len + message.size() > config.maxRequestBytes) { synchronized(out) { writeFrame(out, 8, byteArrayOf(0x03, 0xf1.toByte())) }; return }
                val mask = ByteArray(4); var g = 0
                while (g < 4) { val n = input.read(mask, g, 4 - g); if (n < 0) return; g += n }
                val data = ByteArray(len.toInt()); g = 0
                while (g < data.size) { val n = input.read(data, g, data.size - g); if (n < 0) return; g += n }
                for (i in data.indices) data[i] = (data[i].toInt() xor mask[i % 4].toInt()).toByte()
                when (opcode) {
                    8 -> { synchronized(out) { writeFrame(out, 8, ByteArray(0)) }; return }
                    9 -> synchronized(out) { writeFrame(out, 10, data) }
                    10 -> {}
                    0, 1 -> {
                        message.write(data)
                        if (fin) {
                            val r = router.rpc.handle(String(message.toByteArray(), Charsets.UTF_8))
                            message.reset()
                            if (r.authFailed) { router.guard.failure(x.remote); if (router.guard.isBanned(x.remote)) return }
                            r.body?.let { synchronized(out) { writeFrame(out, 1, it.toByteArray(Charsets.UTF_8)) } }
                        }
                    }
                    else -> return
                }
            }
        } finally { webSockets.remove(out) }
    }
}

/** Pairing by QR code (FDM-0272): the text a QR code carries, and what the other side reads from it. Rendering the code is the UI's job. */
data class PairingInfo(val host: String, val port: Int, val secret: String, val tls: Boolean = false, val name: String = "") {
    fun encode(): String = "powerfast://pair?host=${Urls.percentEncode(host)}&port=$port&tls=${if (tls) 1 else 0}&name=${Urls.percentEncode(name)}&token=${Urls.percentEncode(secret)}"
    override fun toString(): String = "PairingInfo($host:$port, tls=$tls)"

    companion object {
        fun decode(text: String): PairingInfo? {
            if (!text.startsWith("powerfast://pair?")) return null
            val q = text.substringAfter('?').split('&').filter { it.contains('=') }.associate { it.substringBefore('=') to Urls.percentDecode(it.substringAfter('=')) }
            val port = q["port"]?.toIntOrNull()?.takeIf { it in 1..65535 } ?: return null
            val host = q["host"]?.takeIf { h -> h.isNotEmpty() && h.all { it.isLetterOrDigit() || it in ".-:[]" } } ?: return null
            val secret = q["token"]?.takeIf { it.length >= 16 } ?: return null
            return PairingInfo(host, port, secret, q["tls"] == "1", q["name"] ?: "")
        }
    }
}
