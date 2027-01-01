package com.powerfast.core.unique

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.Semaphore

/** Small HTTP server for phones in the same network; every request needs the secret code. */
abstract class NearbyServer(private val maxClients: Int = 16) : AutoCloseable {
    private val server = ServerSocket()
    private val pool = Executors.newCachedThreadPool { r -> Thread(r, "pf-nearby").apply { isDaemon = true } }
    private val sockets = ConcurrentHashMap.newKeySet<Socket>()
    private val slots = Semaphore(maxClients)
    val port: Int get() = server.localPort

    fun start(port: Int = 0): Int {
        server.reuseAddress = true
        server.bind(InetSocketAddress(port))
        pool.execute {
            while (!server.isClosed) {
                val s = try { server.accept() } catch (e: IOException) { break }
                if (!allowed(s.inetAddress) || !slots.tryAcquire()) { runCatching { s.close() }; continue }
                sockets += s
                pool.execute {
                    try {
                        s.soTimeout = 30_000
                        s.tcpNoDelay = true
                        Request.read(s.getInputStream())?.let { serve(it, s) }
                    } catch (e: IOException) {
                    } finally {
                        runCatching { s.close() }
                        sockets -= s
                        slots.release()
                    }
                }
            }
        }
        return server.localPort
    }

    /** Only the local network may talk to this server. */
    protected open fun allowed(a: InetAddress): Boolean = a.isSiteLocalAddress || a.isLinkLocalAddress || (a is java.net.Inet6Address && a.address[0].toInt() and 0xFE == 0xFC)

    protected abstract fun serve(r: Request, s: Socket)

    protected fun track(s: Socket) { sockets += s }
    protected fun untrack(s: Socket) { sockets -= s; runCatching { s.close() } }
    protected fun spawn(f: () -> Unit) = pool.execute(f)

    protected fun answer(s: Socket, line: String, headers: List<String> = emptyList()) {
        s.getOutputStream().write(("HTTP/1.1 $line\r\n" + headers.joinToString("") { "$it\r\n" } + "Connection: close\r\n\r\n").toByteArray(Charsets.ISO_8859_1))
        s.getOutputStream().flush()
    }

    override fun close() {
        runCatching { server.close() }
        sockets.forEach { runCatching { it.close() } }
        pool.shutdown()
    }

    class Request(val method: String, val target: String, val headers: List<Pair<String, String>>, val rest: InputStream) {
        fun header(n: String) = headers.firstOrNull { it.first.equals(n, true) }?.second

        companion object {
            fun read(i: InputStream): Request? {
                // Byte by byte: what follows the head belongs to the tunnel.
                val b = java.io.ByteArrayOutputStream()
                var end = 0
                while (end < 4) {
                    val c = i.read()
                    if (c < 0) return null
                    b.write(c)
                    if (b.size() > 32 * 1024) throw IOException("request too long")
                    end = if (c == (if (end % 2 == 0) 13 else 10)) end + 1 else if (c == 13) 1 else 0
                }
                val l = b.toString("ISO-8859-1").split("\r\n")
                val f = l[0].split(' ')
                if (f.size != 3) return null
                return Request(f[0], f[1], l.drop(1).filter { ':' in it }.map { it.substringBefore(':').trim() to it.substringAfter(':').trim() }, i)
            }
        }
    }

    protected fun same(a: String, b: String) = java.security.MessageDigest.isEqual(a.toByteArray(), b.toByteArray())
}

/** Gives one file to a nearby phone; ranges are supported, so the receiver resumes and uses several connections. */
class FileShare(private val code: String, private val size: Long, private val local: Boolean = true, private val open: (from: Long) -> InputStream, private val onBytes: (Long) -> Unit = {}) : NearbyServer() {
    override fun allowed(a: InetAddress) = super.allowed(a) || (!local && a.isLoopbackAddress)

    private val sessions = java.util.Collections.synchronizedMap(object : LinkedHashMap<String, Sealed.Session>() { override fun removeEldestEntry(e: Map.Entry<String, Sealed.Session>) = size > 50 })
    private val door = Sealed.door(code)

    /** `POST /door/k` agrees on a key, `GET /door/s/session/first-last` gives locked pieces; nothing leaves this phone unlocked. */
    override fun serve(r: Request, s: Socket) {
        val p = r.target.removePrefix("/").split('/')
        if (!same(p[0], door)) return answer(s, "404 Not Found")
        if (r.method == "POST" && p.getOrNull(1) == "k") {
            val n = r.header("Content-Length")?.toIntOrNull()?.takeIf { it in 1..4096 } ?: return answer(s, "400 Bad Request")
            val b = ByteArray(n).also { java.io.DataInputStream(r.rest).readFully(it) }
            val (a, session) = Sealed.answer(code, b) ?: return answer(s, "403 Forbidden")
            sessions[session.id] = session
            answer(s, "200 OK", listOf("Content-Length: ${a.size}"))
            s.getOutputStream().write(a)
            return
        }
        if (r.method != "GET" || p.size != 4 || p[1] != "s") return answer(s, "404 Not Found")
        val session = sessions[p[2]] ?: return answer(s, "410 Gone")
        val m = Regex("^(\\d{1,12})-(\\d{1,12})$").find(p[3]) ?: return answer(s, "400 Bad Request")
        val first = m.groupValues[1].toLong(); val last = m.groupValues[2].toLong()
        val from = first * Sealed.CHUNK; val to = minOf((last + 1) * Sealed.CHUNK, size)
        if (from >= size || last < first) return answer(s, "416 Range Not Satisfiable")
        answer(s, "200 OK", listOf("Content-Length: ${to - from + ((to - from + Sealed.CHUNK - 1) / Sealed.CHUNK) * Sealed.TAG}"))
        open(from).use { i ->
            val b = ByteArray(Sealed.CHUNK)
            for (n in first..last) {
                val want = minOf(Sealed.CHUNK.toLong(), to - n * Sealed.CHUNK).toInt()
                if (want <= 0) break
                var k = 0
                while (k < want) { val x = i.read(b, k, want - k); if (x < 0) throw IOException("the file became shorter"); k += x }
                s.getOutputStream().write(session.lock(n, b, want))
                onBytes(want.toLong())
            }
        }
    }
}

/**
 * X27: this phone lends its mobile data to a phone in the same Wi-Fi as one more path of a download. It is a proxy
 * with a code and a budget. https stays encrypted from end to end, so the lender sees only the name of the site; it
 * never opens addresses inside its own networks.
 */
class DataLender(
    private val code: String,
    private val budget: () -> Long,
    private val resolve: (String) -> List<InetAddress>,
    private val connect: (InetSocketAddress) -> Socket,
    private val onBytes: (Long) -> Unit,
    private val test: Boolean = false,
) : NearbyServer() {
    override fun allowed(a: InetAddress) = super.allowed(a) || (test && a.isLoopbackAddress)

    override fun serve(r: Request, s: Socket) {
        val given = r.header("Proxy-Authorization")?.substringAfter("Basic ", "")?.let { runCatching { String(java.util.Base64.getDecoder().decode(it), Charsets.UTF_8) }.getOrNull() }
        if (given == null || !same(given, "$USER:$code")) return answer(s, "407 Proxy Authentication Required", listOf("Proxy-Authenticate: Basic realm=\"PowerFast\""))
        if (budget() <= 0) return answer(s, "503 Service Unavailable")
        val tunnel = r.method == "CONNECT"
        val uri = if (tunnel) java.net.URI("http://${r.target}") else runCatching { java.net.URI(r.target) }.getOrNull()
        val host = uri?.host?.trim('[', ']')
        if (uri == null || host == null || (!tunnel && (uri.scheme != "http" || r.method != "GET"))) return answer(s, "400 Bad Request")
        val port = if (uri.port > 0) uri.port else 80
        if (port != 80 && port != 443 && port < 1024) return answer(s, "403 Forbidden")
        val target = try { resolve(host) } catch (e: IOException) { return answer(s, "502 Bad Gateway") }
            .firstOrNull { test || !(it.isSiteLocalAddress || it.isLoopbackAddress || it.isLinkLocalAddress || it.isAnyLocalAddress || it.isMulticastAddress || (it.address.size == 16 && it.address[0].toInt() and 0xFE == 0xFC)) }
            ?: return answer(s, "403 Forbidden")
        val out = try { connect(InetSocketAddress(target, port)) } catch (e: IOException) { return answer(s, "502 Bad Gateway") }
        track(out)
        try {
            out.soTimeout = 60_000
            if (tunnel) {
                s.getOutputStream().write("HTTP/1.1 200 OK\r\n\r\n".toByteArray())
            } else {
                val path = (uri.rawPath.ifEmpty { "/" }) + (uri.rawQuery?.let { "?$it" } ?: "")
                val keep = r.headers.filter { (k, _) -> !k.startsWith("Proxy-", true) && !k.equals("Connection", true) }
                out.getOutputStream().write(("GET $path HTTP/1.1\r\n" + keep.joinToString("") { "${it.first}: ${it.second}\r\n" } + "Connection: close\r\n\r\n").toByteArray(Charsets.ISO_8859_1))
            }
            spawn { runCatching { pump(s.getInputStream(), out.getOutputStream()) }; runCatching { out.shutdownOutput() } }
            s.soTimeout = 120_000
            pump(out.getInputStream(), s.getOutputStream())
        } finally {
            untrack(out)
        }
    }

    private fun pump(i: InputStream, o: OutputStream) {
        val b = ByteArray(32 * 1024)
        while (budget() > 0) {
            val n = i.read(b)
            if (n < 0) return
            onBytes(n.toLong()) // spent once read, also if the other phone is gone
            o.write(b, 0, n)
            o.flush()
        }
        throw IOException("the lent amount is used up")
    }

    companion object {
        const val USER = "pf"
    }
}
