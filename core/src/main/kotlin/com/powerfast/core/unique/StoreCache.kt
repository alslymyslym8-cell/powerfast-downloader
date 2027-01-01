package com.powerfast.core.unique

import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import java.io.File
import java.io.IOException
import java.net.InetAddress
import java.net.Socket
import java.net.URI
import java.security.MessageDigest

/**
 * R32: the phone as a cache for consoles and PCs at home. They use it as their proxy; large files over http, which is
 * how game stores send updates, are kept in pieces, so the second device gets them at the speed of the Wi-Fi.
 * https passes through unread.
 */
class StoreCache(
    private val dir: File,
    private val limitBytes: () -> Long,
    private val transport: Transport,
    private val connect: (String, Int) -> Socket,
    private val onBytes: (fromCache: Boolean, n: Long) -> Unit,
    private val test: Boolean = false,
) : NearbyServer(64) {
    private class Info(val size: Long, val tag: String, val type: String)

    override fun allowed(a: InetAddress) = super.allowed(a) || (test && a.isLoopbackAddress)
    private val locks = Array(64) { Any() }

    override fun serve(r: Request, s: Socket) {
        if (r.method == "CONNECT") return tunnel(r, s)
        val u = runCatching { URI(r.target) }.getOrNull()
        if (u?.scheme != "http" || u.host == null || r.method !in setOf("GET", "HEAD")) return answer(s, "501 Not Implemented")
        if (!public(u.host)) return answer(s, "403 Forbidden")
        // Private answers are never kept.
        val plain = r.method == "GET" && r.header("Cookie") == null && r.header("Authorization") == null
        val m = r.header("Range")?.let { Regex("^bytes=(\\d+)-(\\d*)$").find(it.trim()) }
        if (!plain || (r.header("Range") != null && m == null)) return pass(r, s)
        val folder = File(dir, key(u))
        val info = info(folder) ?: first(r, folder) ?: return pass(r, s)
        val from = m?.groupValues?.get(1)?.toLong() ?: 0
        val to = m?.groupValues?.get(2)?.toLongOrNull()?.coerceAtMost(info.size - 1) ?: (info.size - 1)
        if (from >= info.size || to < from) return answer(s, "416 Range Not Satisfiable", listOf("Content-Range: bytes */${info.size}"))
        val head = listOf("Content-Type: ${info.type}", "Accept-Ranges: bytes", "Content-Length: ${to - from + 1}") + (if (info.tag.startsWith("\"")) listOf("ETag: ${info.tag}") else emptyList())
        // The first piece is fetched before the answer starts, so a problem can still be told to the device.
        var piece = try { piece(r, folder, info, from / PIECE) } catch (e: IOException) { return pass(r, s) }
        if (m != null) answer(s, "206 Partial Content", head + "Content-Range: bytes $from-$to/${info.size}") else answer(s, "200 OK", head)
        var at = from
        while (at <= to) {
            val n = at / PIECE
            if (n != from / PIECE) piece = piece(r, folder, info, n)
            val a = (at % PIECE).toInt()
            val len = minOf(piece.size - a, (to - at + 1).coerceAtMost(PIECE).toInt())
            s.getOutputStream().write(piece, a, len)
            at += len
        }
        folder.setLastModified(System.currentTimeMillis())
    }

    /** The address of the file without the parts that change for every download. */
    private fun key(u: URI): String = MessageDigest.getInstance("SHA-256").digest("${u.host.lowercase()}${u.rawPath}".toByteArray()).take(16).joinToString("") { "%02x".format(it) }

    private fun info(f: File): Info? = File(f, "info").takeIf { it.exists() }?.readLines()?.takeIf { it.size == 3 }?.let { Info(it[0].toLong(), it[1], it[2]) }

    private fun ask(r: Request, from: Long?, to: Long?): TransportResponse =
        transport.newCall(TransportRequest(r.target, from, to, headers = r.headers.filter { it.first.lowercase() in KEEP }.toMap())).execute()

    private fun first(r: Request, f: File): Info? = synchronized(locks[(f.name.hashCode() and 63)]) {
        info(f)?.let { return it }
        ask(r, 0, 0).use { a ->
            val size = a.header("Content-Range")?.substringAfterLast('/')?.toLongOrNull() ?: return null
            val control = a.header("Cache-Control").orEmpty()
            if (a.code != 206 || size < LEAST || "no-store" in control || "private" in control) return null
            val i = Info(size, a.header("ETag") ?: a.header("Last-Modified") ?: "-", a.header("Content-Type") ?: "application/octet-stream")
            f.mkdirs()
            File(f, "info").writeText("${i.size}\n${i.tag}\n${i.type}")
            i
        }
    }

    private fun piece(r: Request, f: File, i: Info, n: Long): ByteArray = synchronized(locks[((f.name.hashCode() * 31 + n.toInt()) and 63)]) {
        val p = File(f, "$n")
        val want = minOf(PIECE, i.size - n * PIECE).toInt()
        if (p.length() == want.toLong()) return p.readBytes().also { onBytes(true, it.size.toLong()) }
        val b = ask(r, n * PIECE, n * PIECE + want - 1).use { a ->
            val tag = a.header("ETag") ?: a.header("Last-Modified") ?: "-"
            if (a.code != 206 || tag != i.tag) { f.deleteRecursively(); throw IOException("the file changed on the site") }
            val b = ByteArray(want)
            var k = 0
            while (k < want) { val x = a.body.read(b, k, want - k); if (x < 0) throw IOException("the answer is too short"); k += x }
            b
        }
        onBytes(false, b.size.toLong())
        room(b.size.toLong(), f)
        val t = File(f, "$n.part")
        if (f.exists()) { t.writeBytes(b); t.renameTo(p) }
        b
    }

    private var used = -1L

    @Synchronized
    private fun room(add: Long, keep: File) {
        if (used < 0) used = size(dir)
        used += add
        while (used > limitBytes()) {
            val old = dir.listFiles()?.filter { it != keep }?.minByOrNull { it.lastModified() } ?: break
            used -= size(old)
            old.deleteRecursively()
        }
    }

    private fun size(f: File): Long = f.walkBottomUp().filter { it.isFile }.sumOf { it.length() }

    private fun pass(r: Request, s: Socket) {
        val u = URI(r.target)
        connect(u.host, if (u.port > 0) u.port else 80).use { o ->
            track(o)
            val path = u.rawPath.ifEmpty { "/" } + (u.rawQuery?.let { "?$it" } ?: "")
            o.getOutputStream().write(("${r.method} $path HTTP/1.1\r\n" + r.headers.filter { !it.first.startsWith("Proxy-", true) && !it.first.equals("Connection", true) }.joinToString("") { "${it.first}: ${it.second}\r\n" } + "Connection: close\r\n\r\n").toByteArray(Charsets.ISO_8859_1))
            o.soTimeout = 60_000
            val head = head(o.getInputStream())
            s.getOutputStream().write(head)
            // Some servers keep the line open although they were asked to close it.
            val length = Regex("(?im)^content-length:\\s*(\\d+)").find(String(head, Charsets.ISO_8859_1))?.groupValues?.get(1)?.toLong()
            if (r.method != "HEAD") copy(o.getInputStream(), s.getOutputStream(), length ?: Long.MAX_VALUE)
            untrack(o)
        }
    }

    private fun head(i: java.io.InputStream): ByteArray {
        val b = java.io.ByteArrayOutputStream()
        var last = 0
        while (last != 0x0D0A0D0A) {
            val c = i.read()
            if (c < 0 || b.size() > 64 * 1024) throw IOException("no answer")
            b.write(c)
            last = (last shl 8) or c
        }
        return b.toByteArray()
    }

    private fun copy(i: java.io.InputStream, o: java.io.OutputStream, most: Long) {
        val b = ByteArray(32 * 1024)
        var left = most
        while (left > 0) { val n = i.read(b, 0, minOf(left, b.size.toLong()).toInt()); if (n < 0) return; o.write(b, 0, n); left -= n }
    }

    private fun tunnel(r: Request, s: Socket) {
        val u = runCatching { URI("http://${r.target}") }.getOrNull()
        val host = u?.host ?: return answer(s, "400 Bad Request")
        if (u.port != 443 && u.port < 1024 || !public(host)) return answer(s, "403 Forbidden")
        connect(host, u.port).use { o ->
            track(o)
            s.soTimeout = 0
            s.getOutputStream().write("HTTP/1.1 200 OK\r\n\r\n".toByteArray())
            spawn { runCatching { s.getInputStream().copyTo(o.getOutputStream()) }; runCatching { o.close() } }
            runCatching { o.getInputStream().copyTo(s.getOutputStream()) }
            untrack(o)
        }
    }

    private fun public(host: String): Boolean = test || runCatching { InetAddress.getAllByName(host.trim('[', ']')).none { it.isSiteLocalAddress || it.isLoopbackAddress || it.isLinkLocalAddress || it.isAnyLocalAddress || it.isMulticastAddress } }.getOrDefault(false)

    companion object {
        const val PIECE = 1L shl 20
        const val LEAST = 1L shl 20
        const val PORT = 8899
        private val KEEP = setOf("user-agent", "accept", "host")
    }
}
