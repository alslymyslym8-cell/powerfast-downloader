package com.powerfast.protocols.webdav

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import java.io.Closeable
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Base64
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLContext

/** In-process WebDAV server (JDK HttpServer) for the JVM tests: PROPFIND, ranged GET, Basic or Digest login. Test fixture. */
class TestDavServer(tls: SSLContext? = null) : Closeable {
    enum class Auth { NONE, BASIC, DIGEST_MD5, DIGEST_SHA256 }
    class Res(@Volatile var data: ByteArray, @Volatile var modified: Instant = Instant.parse("2026-01-02T03:04:05Z"))

    val files = ConcurrentHashMap<String, Res>()
    val collections: MutableSet<String> = ConcurrentHashMap.newKeySet<String>().apply { add("/") }
    @Volatile var auth = Auth.NONE
    @Volatile var user = "alice"
    @Volatile var password = "s3cret-Pa55"
    @Volatile var supportPropfind = true
    @Volatile var supportRange = true
    @Volatile var sendEtag = true
    /** Extra raw `<D:response>` elements appended to a listing (hostile hrefs). */
    @Volatile var extraResponses = ""
    @Volatile var throttleMsPerChunk = 0L
    val requests: MutableList<String> = Collections.synchronizedList(ArrayList())
    val authorizationHeaders: MutableList<String> = Collections.synchronizedList(ArrayList())
    val unauthorized = AtomicInteger()
    private val nonce = "nonce-" + System.nanoTime()
    private val pool = Executors.newCachedThreadPool { r -> Thread(r, "test-dav").apply { isDaemon = true } }

    private val server: HttpServer = if (tls != null) {
        HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 50).apply { httpsConfigurator = HttpsConfigurator(tls) }
    } else HttpServer.create(InetSocketAddress("127.0.0.1", 0), 50)
    val port: Int get() = server.address.port

    init {
        server.createContext("/") { ex -> try { handle(ex) } catch (_: Exception) { } finally { ex.close() } }
        server.executor = pool
        server.start()
    }

    fun put(path: String, data: ByteArray) {
        files[path] = Res(data)
        var d = path.substringBeforeLast('/')
        while (true) { collections += d.ifEmpty { "/" }; if (d.isEmpty()) break; d = d.substringBeforeLast('/') }
    }

    private fun md(alg: String, s: String) = MessageDigest.getInstance(alg).digest(s.toByteArray(StandardCharsets.UTF_8)).joinToString("") { "%02x".format(it) }

    private fun authorized(ex: HttpExchange): Boolean {
        val h = ex.requestHeaders.getFirst("Authorization")
        if (h != null) authorizationHeaders += h
        when (auth) {
            Auth.NONE -> return true
            Auth.BASIC -> if (h == "Basic " + Base64.getEncoder().encodeToString("$user:$password".toByteArray())) return true
            Auth.DIGEST_MD5, Auth.DIGEST_SHA256 -> if (h != null && h.startsWith("Digest ")) {
                val alg = if (auth == Auth.DIGEST_MD5) "MD5" else "SHA-256"
                val p = Regex("(\\w+)=(?:\"([^\"]*)\"|([^,\\s]+))").findAll(h.removePrefix("Digest ")).associate { it.groupValues[1] to (it.groupValues[2].ifEmpty { it.groupValues[3] }) }
                val ha1 = md(alg, "$user:test-realm:$password")
                val ha2 = md(alg, "${ex.requestMethod}:${p["uri"]}")
                val expected = md(alg, "$ha1:${p["nonce"]}:${p["nc"]}:${p["cnonce"]}:auth:$ha2")
                if (p["nonce"] == nonce && p["username"] == user && p["response"] == expected && p["uri"] == ex.requestURI.rawPath) return true
            }
        }
        unauthorized.incrementAndGet()
        when (auth) {
            Auth.BASIC -> ex.responseHeaders.add("WWW-Authenticate", "Basic realm=\"test-realm\", charset=\"UTF-8\"")
            Auth.DIGEST_MD5 -> ex.responseHeaders.add("WWW-Authenticate", "Digest realm=\"test-realm\", qop=\"auth, auth-int\", nonce=\"$nonce\", opaque=\"op, aque\"")
            Auth.DIGEST_SHA256 -> {
                ex.responseHeaders.add("WWW-Authenticate", "Digest realm=\"test-realm\", qop=\"auth\", algorithm=SHA-256, nonce=\"$nonce\"")
                ex.responseHeaders.add("WWW-Authenticate", "Basic realm=\"test-realm\"")
            }
            else -> {}
        }
        ex.sendResponseHeaders(401, -1)
        return false
    }

    private fun handle(ex: HttpExchange) {
        val path = java.net.URLDecoder.decode(ex.requestURI.rawPath.replace("+", "%2B"), "UTF-8")
        requests += "${ex.requestMethod} $path" + (ex.requestHeaders.getFirst("Range")?.let { " [$it]" } ?: "")
        ex.requestBody.readBytes()
        if (!authorized(ex)) return
        when (ex.requestMethod) {
            "PROPFIND" -> propfind(ex, path)
            "GET" -> get(ex, path)
            else -> ex.sendResponseHeaders(405, -1)
        }
    }

    private fun httpDate(i: Instant) = DateTimeFormatter.RFC_1123_DATE_TIME.format(i.atOffset(ZoneOffset.UTC))
    private fun etag(r: Res) = "\"" + md("MD5", r.data.size.toString() + r.modified + r.data.take(64)) + "\""
    private fun enc(p: String) = p.split('/').joinToString("/") { java.net.URLEncoder.encode(it, "UTF-8").replace("+", "%20") }

    private fun propfind(ex: HttpExchange, rawPath: String) {
        if (!supportPropfind) { ex.sendResponseHeaders(405, -1); return }
        val path = if (rawPath.length > 1) rawPath.trimEnd('/') else rawPath
        val depth = ex.requestHeaders.getFirst("Depth") ?: "0"
        val sb = StringBuilder("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<D:multistatus xmlns:D=\"DAV:\">")
        fun one(p: String) {
            val f = files[p]
            sb.append("<D:response><D:href>").append(enc(p)).append(if (f == null && p != "/") "/" else "").append("</D:href><D:propstat><D:prop>")
            if (f == null) sb.append("<D:resourcetype><D:collection/></D:resourcetype>")
            else sb.append("<D:resourcetype/><D:getcontentlength>${f.data.size}</D:getcontentlength><D:getlastmodified>${httpDate(f.modified)}</D:getlastmodified><D:getetag>${etag(f)}</D:getetag>")
            sb.append("</D:prop><D:status>HTTP/1.1 200 OK</D:status></D:propstat></D:response>")
        }
        when {
            files.containsKey(path) -> one(path)
            path in collections -> {
                one(path)
                if (depth != "0") {
                    val prefix = if (path == "/") "/" else "$path/"
                    (files.keys + collections).filter { it != path && it.startsWith(prefix) && !it.substring(prefix.length).contains('/') && it.length > prefix.length }.sorted().forEach { one(it) }
                    sb.append(extraResponses)
                }
            }
            else -> { ex.sendResponseHeaders(404, -1); return }
        }
        sb.append("</D:multistatus>")
        val body = sb.toString().toByteArray(StandardCharsets.UTF_8)
        ex.responseHeaders.add("Content-Type", "application/xml; charset=utf-8")
        ex.sendResponseHeaders(207, body.size.toLong())
        ex.responseBody.write(body)
    }

    private fun get(ex: HttpExchange, path: String) {
        val f = files[path] ?: run { ex.sendResponseHeaders(404, -1); return }
        val data = f.data
        if (sendEtag) ex.responseHeaders.add("ETag", etag(f))
        ex.responseHeaders.add("Last-Modified", httpDate(f.modified))
        ex.responseHeaders.add("Content-Type", "application/octet-stream")
        val range = ex.requestHeaders.getFirst("Range")?.takeIf { supportRange }
        var start = 0
        var end = data.size - 1
        if (range != null) {
            val m = Regex("bytes=(\\d+)-(\\d*)").find(range)!!
            start = m.groupValues[1].toInt()
            if (m.groupValues[2].isNotEmpty()) end = minOf(end, m.groupValues[2].toInt())
            if (start >= data.size) { ex.responseHeaders.add("Content-Range", "bytes */${data.size}"); ex.sendResponseHeaders(416, -1); return }
            ex.responseHeaders.add("Content-Range", "bytes $start-$end/${data.size}")
            ex.sendResponseHeaders(206, (end - start + 1).toLong())
        } else {
            if (data.isEmpty()) { ex.sendResponseHeaders(200, -1); return }
            ex.sendResponseHeaders(200, data.size.toLong())
        }
        var pos = start
        while (pos <= end) {
            val n = minOf(16 * 1024, end - pos + 1)
            ex.responseBody.write(data, pos, n)
            pos += n
            if (throttleMsPerChunk > 0) { ex.responseBody.flush(); Thread.sleep(throttleMsPerChunk) }
        }
    }

    override fun close() { server.stop(0); pool.shutdownNow() }
}
