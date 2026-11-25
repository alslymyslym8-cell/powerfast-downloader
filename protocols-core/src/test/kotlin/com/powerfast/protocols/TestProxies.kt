package com.powerfast.protocols

import java.io.Closeable
import java.io.DataInputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.Collections
import java.util.concurrent.CopyOnWriteArrayList

private fun pump(a: InputStream, b: OutputStream, onEnd: () -> Unit) {
    Thread({
        try {
            val buf = ByteArray(16 * 1024)
            while (true) { val n = a.read(buf); if (n < 0) break; b.write(buf, 0, n); b.flush() }
        } catch (_: Exception) {
        } finally { onEnd() }
    }, "test-proxy-pump").apply { isDaemon = true }.start()
}

/** Minimal SOCKS5 server (RFC 1928, CONNECT, optional user/password) that records every requested target. Test fixture. */
class TestSocks5Proxy(private val user: String? = null, private val password: String? = null) : Closeable {
    private val server = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
    private val open = CopyOnWriteArrayList<Closeable>()
    /** "host:port" of every CONNECT, as the client sent it (a name proves remote resolution). */
    val targets: MutableList<String> = Collections.synchronizedList(ArrayList())
    val port: Int get() = server.localPort

    init {
        Thread({
            while (!server.isClosed) {
                val s = try { server.accept() } catch (_: Exception) { break }
                open += s
                Thread({ runCatching { serve(s) }.onFailure { runCatching { s.close() } } }, "test-socks").apply { isDaemon = true }.start()
            }
        }, "test-socks-accept").apply { isDaemon = true }.start()
    }

    private fun serve(s: Socket) {
        val inp = DataInputStream(s.getInputStream())
        val out = s.getOutputStream()
        check(inp.readUnsignedByte() == 5)
        val methods = ByteArray(inp.readUnsignedByte()).also { inp.readFully(it) }
        val wanted = if (user != null) 2 else 0
        if (methods.none { it.toInt() == wanted }) { out.write(byteArrayOf(5, 0xFF.toByte())); s.close(); return }
        out.write(byteArrayOf(5, wanted.toByte())); out.flush()
        if (wanted == 2) {
            inp.readUnsignedByte()
            val u = ByteArray(inp.readUnsignedByte()).also { inp.readFully(it) }
            val p = ByteArray(inp.readUnsignedByte()).also { inp.readFully(it) }
            val ok = String(u) == user && String(p) == password
            out.write(byteArrayOf(1, if (ok) 0 else 1)); out.flush()
            if (!ok) { s.close(); return }
        }
        inp.readUnsignedByte(); inp.readUnsignedByte(); inp.readUnsignedByte()
        val host = when (inp.readUnsignedByte()) {
            3 -> String(ByteArray(inp.readUnsignedByte()).also { inp.readFully(it) }, StandardCharsets.UTF_8)
            1 -> InetAddress.getByAddress(ByteArray(4).also { inp.readFully(it) }).hostAddress
            else -> InetAddress.getByAddress(ByteArray(16).also { inp.readFully(it) }).hostAddress
        }
        val port = inp.readUnsignedShort()
        targets += "$host:$port"
        val up = try { Socket(host, port) } catch (_: Exception) {
            out.write(byteArrayOf(5, 5, 0, 1, 0, 0, 0, 0, 0, 0)); s.close(); return
        }
        open += up
        out.write(byteArrayOf(5, 0, 0, 1, 0, 0, 0, 0, 0, 0)); out.flush()
        pump(inp, up.getOutputStream()) { runCatching { up.close() }; runCatching { s.close() } }
        pump(up.getInputStream(), out) { runCatching { up.close() }; runCatching { s.close() } }
    }

    override fun close() {
        runCatching { server.close() }
        open.forEach { runCatching { it.close() } }
    }
}

/** Minimal HTTP proxy that only understands CONNECT and records the requested authorities. Test fixture. */
class TestHttpConnectProxy(private val refuseWith: Int = 0) : Closeable {
    private val server = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
    private val open = CopyOnWriteArrayList<Closeable>()
    val targets: MutableList<String> = Collections.synchronizedList(ArrayList())
    val port: Int get() = server.localPort

    init {
        Thread({
            while (!server.isClosed) {
                val s = try { server.accept() } catch (_: Exception) { break }
                open += s
                Thread({ runCatching { serve(s) }.onFailure { runCatching { s.close() } } }, "test-connect").apply { isDaemon = true }.start()
            }
        }, "test-connect-accept").apply { isDaemon = true }.start()
    }

    private fun serve(s: Socket) {
        val inp = s.getInputStream()
        val head = StringBuilder()
        while (!head.endsWith("\r\n\r\n")) { val b = inp.read(); if (b < 0) return; head.append(b.toChar()) }
        val first = head.lineSequence().first().split(' ')
        val out = s.getOutputStream()
        if (first[0] != "CONNECT") { out.write("HTTP/1.1 405 Method Not Allowed\r\n\r\n".toByteArray()); s.close(); return }
        targets += first[1]
        if (refuseWith != 0) { out.write("HTTP/1.1 $refuseWith Refused\r\n\r\n".toByteArray()); out.flush(); s.close(); return }
        val host = first[1].substringBeforeLast(':')
        val port = first[1].substringAfterLast(':').toInt()
        val up = Socket(host, port)
        open += up
        out.write("HTTP/1.1 200 Connection established\r\n\r\n".toByteArray()); out.flush()
        pump(inp, up.getOutputStream()) { runCatching { up.close() }; runCatching { s.close() } }
        pump(up.getInputStream(), out) { runCatching { up.close() }; runCatching { s.close() } }
    }

    override fun close() {
        runCatching { server.close() }
        open.forEach { runCatching { it.close() } }
    }
}
