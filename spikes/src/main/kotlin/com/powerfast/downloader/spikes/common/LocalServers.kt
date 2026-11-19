package com.powerfast.downloader.spikes.common

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.Closeable
import java.io.DataInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * Loopback HTTP/1.1 server with deterministic content (port of the :core test fixture FaultServer,
 * features cut to what the device spikes need): Range/206, strong ETag, If-Range, per-connection rate.
 * Path: /f/{id}/{size}?rate={bytes per second}
 */
class LocalContentServer(private val seed: Long = 42, port: Int = 0) : Closeable {
    private val ss = ServerSocket().apply {
        reuseAddress = true
        bind(java.net.InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 64)
    }
    private val open = ConcurrentHashMap.newKeySet<Socket>()
    @Volatile private var closed = false
    val connections = AtomicLong()
    val bytesSent = AtomicLong()

    init {
        Thread({
            while (!closed) {
                try {
                    val s = ss.accept()
                    connections.incrementAndGet()
                    open += s
                    Thread({ handle(s) }, "content-conn").apply { isDaemon = true }.start()
                } catch (_: IOException) {
                    if (closed) return@Thread
                }
            }
        }, "content-accept").apply { isDaemon = true }.start()
    }

    val port: Int get() = ss.localPort

    fun url(id: String, size: Long, rate: Long = 0): String =
        "http://127.0.0.1:$port/f/$id/$size" + if (rate > 0) "?rate=$rate" else ""

    override fun close() {
        closed = true
        try { ss.close() } catch (_: IOException) { }
        open.forEach { try { it.close() } catch (_: IOException) { } }
    }

    private fun handle(s: Socket) {
        try {
            s.use {
                s.tcpNoDelay = true
                val inp = BufferedInputStream(s.getInputStream())
                val out = BufferedOutputStream(s.getOutputStream(), 65536)
                while (!closed) {
                    val line = readLine(inp) ?: return
                    if (line.isEmpty()) return
                    val headers = HashMap<String, String>()
                    while (true) {
                        val h = readLine(inp) ?: break
                        if (h.isEmpty()) break
                        val c = h.indexOf(':')
                        if (c > 0) headers[h.substring(0, c).trim().lowercase()] = h.substring(c + 1).trim()
                    }
                    val target = line.split(" ")[1]
                    val path = target.substringBefore('?')
                    val query = target.substringAfter('?', "")
                    val rate = query.split('&').firstOrNull { it.startsWith("rate=") }?.substringAfter('=')?.toLongOrNull() ?: 0L
                    val seg = path.split('/')
                    if (seg.size < 4 || seg[1] != "f") {
                        out.write("HTTP/1.1 404 X\r\nContent-Length: 0\r\n\r\n".toByteArray(StandardCharsets.ISO_8859_1)); out.flush(); continue
                    }
                    val size = seg[3].toLong()
                    val etag = "\"v1-$size\""
                    var start = 0L
                    var end = size - 1
                    var partial = false
                    val range = headers["range"]
                    val ifRange = headers["if-range"]
                    if (range != null && (ifRange == null || ifRange == etag)) {
                        val r = range.removePrefix("bytes=")
                        start = r.substringBefore('-').toLong()
                        r.substringAfter('-').takeIf { it.isNotEmpty() }?.let { end = minOf(it.toLong(), size - 1) }
                        if (start >= size) {
                            out.write("HTTP/1.1 416 X\r\nContent-Range: bytes */$size\r\nContent-Length: 0\r\n\r\n".toByteArray(StandardCharsets.ISO_8859_1)); out.flush(); continue
                        }
                        partial = true
                    }
                    val len = end - start + 1
                    val hdr = StringBuilder()
                    hdr.append(if (partial) "HTTP/1.1 206 Partial Content\r\n" else "HTTP/1.1 200 OK\r\n")
                    hdr.append("Content-Type: application/octet-stream\r\nAccept-Ranges: bytes\r\nETag: $etag\r\n")
                    if (partial) hdr.append("Content-Range: bytes $start-$end/$size\r\n")
                    hdr.append("Content-Length: $len\r\n\r\n")
                    out.write(hdr.toString().toByteArray(StandardCharsets.ISO_8859_1))
                    val buf = ByteArray(16384)
                    var sent = 0L
                    val t0 = System.nanoTime()
                    while (sent < len) {
                        val n = minOf(buf.size.toLong(), len - sent).toInt()
                        fill(seed, buf, n, start + sent)
                        out.write(buf, 0, n)
                        sent += n
                        bytesSent.addAndGet(n.toLong())
                        if (rate > 0) {
                            val should = sent * 1e9 / rate
                            val el = System.nanoTime() - t0
                            if (should > el + 2e6) { out.flush(); Thread.sleep(((should - el) / 1e6).toLong()) }
                        }
                    }
                    out.flush()
                }
            }
        } catch (_: Exception) {
            // connection end
        } finally {
            open -= s
        }
    }

    companion object {
        private fun mix(x: Long): Long {
            var z = x
            z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
            z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
            return z xor (z ushr 31)
        }

        /** Same generator as the :core FaultServer fixture (version 1). */
        fun fill(seed: Long, buf: ByteArray, len: Int, off: Long) {
            val salt = seed * -0x61c8864680b583ebL + 1L * -0x2e4ab5cd2e6d12fdL
            var i = 0
            while (i < len) {
                val p = off + i
                val w = mix((p ushr 3) xor salt)
                val b = (p and 7).toInt()
                val n = minOf(8 - b, len - i)
                for (k in 0 until n) buf[i + k] = (w ushr ((b + k) * 8)).toByte()
                i += n
            }
        }

        fun expectedSha256(seed: Long, size: Long): String {
            val md = MessageDigest.getInstance("SHA-256")
            val buf = ByteArray(1 shl 16)
            var off = 0L
            while (off < size) {
                val n = minOf(buf.size.toLong(), size - off).toInt()
                fill(seed, buf, n, off)
                md.update(buf, 0, n)
                off += n
            }
            return md.digest().joinToString("") { "%02x".format(it) }
        }

        fun sha256(input: InputStream): String {
            val md = MessageDigest.getInstance("SHA-256")
            val buf = ByteArray(1 shl 16)
            input.use { s ->
                while (true) {
                    val n = s.read(buf)
                    if (n < 0) break
                    md.update(buf, 0, n)
                }
            }
            return md.digest().joinToString("") { "%02x".format(it) }
        }

        fun sha256(f: File): String = sha256(f.inputStream())

        private fun readLine(inp: InputStream): String? {
            val sb = StringBuilder()
            while (true) {
                val c = inp.read()
                if (c == -1) return if (sb.isEmpty()) null else sb.toString()
                if (c == '\n'.code) {
                    if (sb.isNotEmpty() && sb[sb.length - 1] == '\r') sb.setLength(sb.length - 1)
                    return sb.toString()
                }
                sb.append(c.toChar())
            }
        }
    }
}

/** Loopback SOCKS5 server with username/password that counts connections (S16 device part, OT-2/OT-3 on device). */
class LocalSocks5Server(private val user: String?, private val pass: String?) : Closeable {
    private val ss = ServerSocket(0, 64, InetAddress.getByName("127.0.0.1"))
    @Volatile private var closed = false
    private val open = ConcurrentHashMap.newKeySet<Socket>()
    val accepted = AtomicLong()
    val authOk = AtomicLong()
    val authFail = AtomicLong()
    val upstream = AtomicLong()
    val ipRequests = AtomicLong()
    val bytesDown = AtomicLong()
    val destinations: MutableSet<String> = ConcurrentHashMap.newKeySet()

    init {
        Thread({
            while (!closed) {
                try {
                    val s = ss.accept()
                    accepted.incrementAndGet()
                    open += s
                    Thread({ handle(s) }, "socks-conn").apply { isDaemon = true }.start()
                } catch (_: IOException) {
                    if (closed) return@Thread
                }
            }
        }, "socks-accept").apply { isDaemon = true }.start()
    }

    val port: Int get() = ss.localPort

    override fun close() {
        closed = true
        try { ss.close() } catch (_: IOException) { }
        open.forEach { try { it.close() } catch (_: IOException) { } }
    }

    private fun handle(c: Socket) {
        try {
            c.use {
                val inp = DataInputStream(c.getInputStream())
                val out = c.getOutputStream()
                if (inp.read() != 5) return
                val methods = ByteArray(inp.read()).also { inp.readFully(it) }
                val want = if (user != null) 2 else 0
                if (methods.none { it.toInt() == want }) { out.write(byteArrayOf(5, 0xFF.toByte())); return }
                out.write(byteArrayOf(5, want.toByte()))
                if (want == 2) {
                    inp.read()
                    val u = String(ByteArray(inp.read()).also { inp.readFully(it) }, StandardCharsets.UTF_8)
                    val p = String(ByteArray(inp.read()).also { inp.readFully(it) }, StandardCharsets.UTF_8)
                    if (u != user || p != pass) { authFail.incrementAndGet(); out.write(byteArrayOf(1, 1)); return }
                    authOk.incrementAndGet()
                    out.write(byteArrayOf(1, 0))
                }
                inp.read()
                val cmd = inp.read()
                inp.read()
                val host = when (inp.read()) {
                    1 -> { ipRequests.incrementAndGet(); InetAddress.getByAddress(ByteArray(4).also { inp.readFully(it) }).hostAddress }
                    3 -> String(ByteArray(inp.read()).also { inp.readFully(it) }, StandardCharsets.UTF_8)
                    else -> { ipRequests.incrementAndGet(); InetAddress.getByAddress(ByteArray(16).also { inp.readFully(it) }).hostAddress }
                } ?: return
                val port = inp.readUnsignedShort()
                destinations += "$host:$port"
                if (cmd != 1) { out.write(byteArrayOf(5, 7, 0, 1, 0, 0, 0, 0, 0, 0)); return }
                val t = try {
                    Socket(if (host == "localhost") "127.0.0.1" else host, port).also { upstream.incrementAndGet() }
                } catch (_: IOException) {
                    out.write(byteArrayOf(5, 5, 0, 1, 0, 0, 0, 0, 0, 0)); return
                }
                open += t
                out.write(byteArrayOf(5, 0, 0, 1, 127, 0, 0, 1, 0, 0))
                out.flush()
                Thread({ pipe(c, t, false) }, "socks-up").apply { isDaemon = true }.start()
                pipe(t, c, true)
                t.close()
            }
        } catch (_: IOException) {
            // end
        } finally {
            open -= c
        }
    }

    private fun pipe(from: Socket, to: Socket, count: Boolean) {
        try {
            val i = from.getInputStream()
            val o: OutputStream = to.getOutputStream()
            val b = ByteArray(65536)
            while (true) {
                val n = i.read(b)
                if (n <= 0) break
                o.write(b, 0, n)
                if (count) bytesDown.addAndGet(n.toLong())
            }
            to.shutdownOutput()
        } catch (_: IOException) {
            // end
        }
    }
}
