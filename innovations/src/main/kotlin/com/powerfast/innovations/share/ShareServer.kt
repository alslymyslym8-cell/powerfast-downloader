package com.powerfast.innovations.share

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.common.Json
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

/**
 * N-028 / FR-321 — built-in offline sharing. A tiny HTTP/1.1 server on the local link: the receiver needs only
 * a browser. Every URL carries a random access code (from the QR); requests without it get 403. Files support
 * Range (resume after interruption), carry their SHA-256 (ETag, `X-Checksum-Sha256`, `.sha256` page) and their
 * provenance sidecar (N-061). Nothing but the offered files is reachable; there is no directory access.
 * Also the base of N-068 (household page), N-112 (neighbourhood mirror) and N-106 (phone-to-phone update).
 */
class ShareServer(private val bindAddress: InetAddress? = null, val accessCode: String = newCode(), private val shelfTitle: String = "PowerFast") : AutoCloseable {
    data class Offer(val id: String, val file: File, val displayName: String, val sha256: String, val mimeType: String = "application/octet-stream", val provenanceJson: String? = null, val kind: String = "file")
    /** Extra handlers for subclasses of the same server (household page): path after the code -> response. */
    data class Response(val status: Int, val contentType: String, val body: ByteArray, val headers: Map<String, String> = emptyMap())
    fun interface Handler { fun handle(method: String, path: String, query: Map<String, String>, body: ByteArray): Response? }

    private val offers = ConcurrentHashMap<String, Offer>()
    private var server: ServerSocket? = null
    private val pool = Executors.newCachedThreadPool { r -> Thread(r, "pf-share").apply { isDaemon = true } }
    private val failures = ConcurrentHashMap<String, Int>()
    val bytesSent = AtomicLong(0)
    @Volatile var handler: Handler? = null
    @Volatile var maxBodyBytes: Int = 64 * 1024

    val port: Int get() = server?.localPort ?: -1
    fun offer(file: File, displayName: String = file.name, provenanceJson: String? = null, mimeType: String = "application/octet-stream", kind: String = "file", sha256: String? = null): Offer {
        val o = Offer(Hashes.sha256Hex((displayName + file.length()).toByteArray()).take(12), file, displayName, sha256 ?: Hashes.sha256Hex(file), mimeType, provenanceJson, kind)
        offers[o.id] = o; return o
    }
    fun withdraw(id: String) { offers.remove(id) }
    fun offers(): List<Offer> = offers.values.sortedBy { it.displayName }
    fun url(host: String, path: String = ""): String = "http://$host:$port/s/$accessCode/$path"

    fun start(port: Int = 0): Int {
        val s = ServerSocket(port, 16, bindAddress); server = s
        pool.execute { while (!s.isClosed) { val c = try { s.accept() } catch (e: Exception) { break }; pool.execute { c.use { runCatching { serve(it) } } } } }
        return s.localPort
    }
    override fun close() { runCatching { server?.close() }; pool.shutdownNow() }

    private fun serve(c: Socket) {
        c.soTimeout = 30_000
        val inp = BufferedInputStream(c.getInputStream()); val out = c.getOutputStream(); val peer = c.inetAddress.hostAddress ?: "?"
        while (true) {
            val line = readLine(inp) ?: return; if (line.isEmpty()) continue
            val parts = line.split(' '); if (parts.size < 3) { send(out, 400, "text/plain", "bad request".toByteArray()); return }
            val headers = HashMap<String, String>()
            while (true) { val h = readLine(inp) ?: return; if (h.isEmpty()) break; val i = h.indexOf(':'); if (i > 0) headers[h.substring(0, i).trim().lowercase()] = h.substring(i + 1).trim(); if (headers.size > 64) return }
            val len = headers["content-length"]?.toIntOrNull() ?: 0
            if (len < 0 || len > maxBodyBytes) { send(out, 413, "text/plain", "too large".toByteArray()); return }
            val body = ByteArray(len); var got = 0; while (got < len) { val n = inp.read(body, got, len - got); if (n < 0) return; got += n }
            val method = parts[0]; val target = parts[1]; val rawPath = target.substringBefore('?')
            val query = target.substringAfter('?', "").split('&').filter { it.contains('=') }.associate { dec(it.substringBefore('=')) to dec(it.substringAfter('=')) }
            val seg = rawPath.split('/').filter { it.isNotEmpty() }
            if ((failures[peer] ?: 0) >= 20) { send(out, 429, "text/plain", "too many wrong codes".toByteArray()); return }
            if (seg.size < 2 || seg[0] != "s" || !java.security.MessageDigest.isEqual(seg[1].toByteArray(), accessCode.toByteArray())) {
                failures.merge(peer, 1) { a, b -> a + b }; send(out, 403, "text/plain; charset=utf-8", "403 — access code required / رمز الدخول مطلوب".toByteArray()); return }
            val rest = seg.drop(2).map { dec(it) }
            val keep = headers["connection"]?.lowercase() != "close"
            when {
                method != "GET" && method != "HEAD" && method != "POST" -> send(out, 405, "text/plain", "method".toByteArray())
                rest.isEmpty() && method != "POST" -> send(out, 200, "text/html; charset=utf-8", shelfHtml().toByteArray(), head = method == "HEAD")
                rest == listOf("shelf.json") -> send(out, 200, "application/json", shelfJson().toByteArray(), head = method == "HEAD")
                rest.size == 2 && rest[0] == "f" && method != "POST" -> file(out, rest[1], headers, method == "HEAD")
                else -> { val r = handler?.handle(method, rest.joinToString("/"), query, body)
                    if (r == null) send(out, 404, "text/plain", "not found".toByteArray()) else send(out, r.status, r.contentType, r.body, r.headers, method == "HEAD") }
            }
            if (!keep) return
        }
    }
    private fun dec(s: String) = runCatching { URLDecoder.decode(s, "UTF-8") }.getOrDefault(s)
    private fun readLine(i: InputStream): String? { val sb = StringBuilder(); while (true) { val b = i.read(); if (b < 0) return if (sb.isEmpty()) null else sb.toString(); if (b == '\n'.code) return sb.toString().trimEnd('\r'); sb.append(b.toChar()); if (sb.length > 8192) return null } }

    private fun file(out: OutputStream, name: String, headers: Map<String, String>, head: Boolean) {
        val id = name.substringBefore('.'); val suffix = name.substringAfter('.', "")
        val o = offers[id] ?: return send(out, 404, "text/plain", "not offered".toByteArray())
        if (suffix == "sha256") return send(out, 200, "text/plain", (o.sha256 + "  " + o.displayName + "\n").toByteArray(), head = head)
        if (suffix == "provenance.json") return if (o.provenanceJson == null) send(out, 404, "text/plain", "no record".toByteArray()) else send(out, 200, "application/json", o.provenanceJson.toByteArray(), head = head)
        val total = o.file.length(); var start = 0L; var end = total - 1; var status = 200
        val etag = "\"${o.sha256}\""
        val range = headers["range"]; val ifRange = headers["if-range"]
        if (range != null && (ifRange == null || ifRange == etag)) {
            val m = Regex("bytes=(\\d*)-(\\d*)").matchEntire(range.trim())
            if (m != null) { val a = m.groupValues[1]; val b = m.groupValues[2]
                if (a.isEmpty() && b.isNotEmpty()) { start = (total - b.toLong()).coerceAtLeast(0) } else if (a.isNotEmpty()) { start = a.toLong(); if (b.isNotEmpty()) end = minOf(b.toLong(), total - 1) }
                if (start >= total || start > end) { return send(out, 416, "text/plain", ByteArray(0), mapOf("Content-Range" to "bytes */$total")) }
                status = 206 } }
        val len = end - start + 1
        val h = StringBuilder("HTTP/1.1 $status ${if (status == 206) "Partial Content" else "OK"}\r\nContent-Type: ${o.mimeType}\r\nContent-Length: $len\r\nAccept-Ranges: bytes\r\nETag: $etag\r\nX-Checksum-Sha256: ${o.sha256}\r\n")
        h.append("Content-Disposition: attachment; filename*=UTF-8''").append(URLEncoder.encode(o.displayName, "UTF-8").replace("+", "%20")).append("\r\nX-Content-Type-Options: nosniff\r\nCache-Control: no-store\r\n")
        if (status == 206) h.append("Content-Range: bytes $start-$end/$total\r\n")
        h.append("\r\n"); out.write(h.toString().toByteArray(Charsets.ISO_8859_1))
        if (!head) RandomAccessFile(o.file, "r").use { raf -> raf.seek(start); val buf = ByteArray(64 * 1024); var left = len
            while (left > 0) { val n = raf.read(buf, 0, minOf(buf.size.toLong(), left).toInt()); if (n < 0) break; out.write(buf, 0, n); left -= n; bytesSent.addAndGet(n.toLong()) } }
        out.flush()
    }
    private fun send(out: OutputStream, status: Int, type: String, body: ByteArray, extra: Map<String, String> = emptyMap(), head: Boolean = false) {
        val sb = StringBuilder("HTTP/1.1 $status X\r\nContent-Type: $type\r\nContent-Length: ${body.size}\r\nX-Content-Type-Options: nosniff\r\nCache-Control: no-store\r\nContent-Security-Policy: default-src 'none'; style-src 'unsafe-inline'; form-action 'self'\r\n")
        for ((k, v) in extra) sb.append(k).append(": ").append(v.replace("\r", "").replace("\n", "")).append("\r\n")
        sb.append("\r\n"); out.write(sb.toString().toByteArray(Charsets.ISO_8859_1)); if (!head) out.write(body); out.flush()
    }
    private fun shelfJson(): String = Json.write(linkedMapOf("format" to "powerfast-shelf-1", "title" to shelfTitle, "items" to offers().map {
        linkedMapOf("id" to it.id, "name" to it.displayName, "size" to it.file.length(), "sha256" to it.sha256, "kind" to it.kind, "provenance" to (it.provenanceJson != null)) }))

    /** The shelf: an Arabic-first page (RTL) with English labels; file names are isolated and HTML-escaped. */
    private fun shelfHtml(): String { val sb = StringBuilder()
        sb.append("<!doctype html><html lang=\"ar\" dir=\"rtl\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>").append(esc(shelfTitle))
            .append("</title><style>body{font-family:sans-serif;margin:16px;background:#fafafa;color:#111}li{background:#fff;border:1px solid #ddd;border-radius:12px;padding:12px;margin:8px 0;list-style:none}a.b{display:inline-block;min-height:48px;line-height:48px;padding:0 20px;background:#0b57d0;color:#fff;border-radius:24px;text-decoration:none}small{color:#555;word-break:break-all}ul{padding:0}</style></head><body><h1>")
            .append(esc(shelfTitle)).append("</h1><p>الرف: الملفات المعروضة للمشاركة بدون إنترنت. يمكن إكمال التنزيل بعد الانقطاع. / Shelf: files offered offline; downloads can resume.</p><ul>")
        for (o in offers()) { sb.append("<li><bdi>").append(esc(o.displayName)).append("</bdi><br><small>").append(o.file.length()).append(" bytes · SHA-256: <span dir=\"ltr\">").append(o.sha256).append("</span></small><br><a class=\"b\" href=\"f/").append(o.id)
            .append("\" download>تنزيل / Download</a>"); if (o.provenanceJson != null) sb.append(" <a href=\"f/").append(o.id).append(".provenance.json\">المصدر / Origin</a>"); sb.append("</li>") }
        if (offers.isEmpty()) sb.append("<li>لا توجد ملفات معروضة الآن. / Nothing is offered now.</li>")
        return sb.append("</ul></body></html>").toString() }

    companion object {
        fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")
        private const val ALPHABET = "abcdefghjkmnpqrstuvwxyz23456789"
        /** 12 characters from a 31-letter alphabet ≈ 59 bits: short enough for a QR and a typed fallback. */
        fun newCode(length: Int = 12): String { val r = SecureRandom(); return buildString { repeat(length) { append(ALPHABET[r.nextInt(ALPHABET.length)]) } } }
    }
}

/** Receiver side for a PowerFast phone: resumable fetch with SHA-256 proof (the browser path needs no app). */
object ShareClient {
    sealed class Result { data class Verified(val file: File, val sha256: String, val bytesFetchedNow: Long) : Result(); data class Mismatch(val expected: String, val actual: String) : Result(); data class Failed(val reason: String) : Result() }
    data class ShelfItem(val id: String, val name: String, val size: Long, val sha256: String, val kind: String, val hasProvenance: Boolean)

    fun shelf(baseUrl: String): List<ShelfItem> { val c = open(baseUrl + "shelf.json", null)
        val o = Json.obj(c.inputStream.use { String(it.readBytes(), Charsets.UTF_8) })
        @Suppress("UNCHECKED_CAST") return (o["items"] as List<Map<String, Any?>>).map { ShelfItem(it["id"] as String, it["name"] as String, (it["size"] as Number).toLong(), it["sha256"] as String, it["kind"] as? String ?: "file", it["provenance"] == true) } }

    private fun open(url: String, range: String?, ifRange: String? = null): java.net.HttpURLConnection {
        val c = java.net.URL(url).openConnection(java.net.Proxy.NO_PROXY) as java.net.HttpURLConnection
        c.connectTimeout = 10_000; c.readTimeout = 30_000; c.instanceFollowRedirects = false
        if (range != null) c.setRequestProperty("Range", range); if (ifRange != null) c.setRequestProperty("If-Range", ifRange); return c }

    /**
     * Fetches item [item] into [target], continuing from `<target>.pfpart` when it exists. The file gets its final
     * name only after the SHA-256 equals the one on the shelf; a mismatch deletes the partial. [limitBytes] is a test hook that
     * simulates an interruption.
     */
    fun fetch(baseUrl: String, item: ShelfItem, target: File, limitBytes: Long = Long.MAX_VALUE): Result {
        val part = File(target.path + ".pfpart"); var have = if (part.exists()) part.length() else 0L
        if (have > item.size) { part.delete(); have = 0 }
        var fetched = 0L
        if (have < item.size) {
            val c = try { open(baseUrl + "f/" + item.id, if (have > 0) "bytes=$have-" else null, if (have > 0) "\"${item.sha256}\"" else null) } catch (e: Exception) { return Result.Failed(e.toString()) }
            try {
                val code = c.responseCode
                if (code == 200 && have > 0) { part.delete(); have = 0 } else if (code != 200 && code != 206) return Result.Failed("HTTP $code")
                java.io.FileOutputStream(part, have > 0).use { o -> c.inputStream.use { i -> val buf = ByteArray(64 * 1024)
                    while (fetched < limitBytes) { val n = i.read(buf, 0, minOf(buf.size.toLong(), limitBytes - fetched).toInt()); if (n < 0) break; o.write(buf, 0, n); fetched += n } } }
            } catch (e: Exception) { return Result.Failed(e.toString()) } finally { c.disconnect() }
        }
        if (part.length() < item.size) return Result.Failed("interrupted at ${part.length()} of ${item.size}")
        val actual = Hashes.sha256Hex(part)
        if (!Hashes.sameDigest(actual, item.sha256)) { part.delete(); return Result.Mismatch(item.sha256, actual) }
        if (target.exists()) target.delete()
        if (!part.renameTo(target)) return Result.Failed("cannot rename")
        return Result.Verified(target, actual, fetched)
    }
    fun provenance(baseUrl: String, item: ShelfItem): String? = if (!item.hasProvenance) null else runCatching { open(baseUrl + "f/" + item.id + ".provenance.json", null).inputStream.use { String(it.readBytes(), Charsets.UTF_8) } }.getOrNull()
}
