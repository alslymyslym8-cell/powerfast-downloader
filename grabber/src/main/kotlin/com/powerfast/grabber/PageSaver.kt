package com.powerfast.grabber

import com.powerfast.r3.common.Html
import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpRequest
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import java.util.Base64
import java.util.zip.GZIPOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** One fetched resource of a page snapshot. */
class Resource(val url: String, val contentType: String, val bytes: ByteArray, val httpCode: Int = 200, val headers: Map<String, String> = emptyMap())

class PageSnapshot(val url: String, val html: String, val resources: List<Resource>, val capturedAtMillis: Long, val skipped: List<String> = emptyList()) {
    val title: String get() = Html.title(html) ?: url
}

/**
 * Page saving (B-0471 single-file HTML, B-0476 MHTML, B-0477 WARC, B-0481 bundle). The snapshot is taken with
 * plain GET requests for the page and what it displays (images, style sheets and what they reference).
 * Scripts are not fetched or kept in the single-file form: a saved page is a document, not a program.
 */
object PageSaver {
    const val MAX_RESOURCES = 300
    const val MAX_RESOURCE_BYTES = 16 shl 20
    const val MAX_TOTAL_BYTES = 128L shl 20

    fun capture(pageUrl: String, http: HttpClient, headers: Map<String, String> = emptyMap(), clock: () -> Long = System::currentTimeMillis): PageSnapshot {
        val (html, finalUrl) = http.execute(HttpRequest(pageUrl, "GET", headers)).use { r ->
            if (r.code !in 200..299) throw IOException("HTTP ${r.code}")
            String(r.bytes(SiteGrabber.MAX_PAGE_BYTES), Charsets.UTF_8) to r.finalUrl
        }
        val wanted = LinkedHashSet<String>()
        for (l in Html.links(html, finalUrl)) if (l.kind == "img" || l.kind == "css") wanted += l.url
        val resources = ArrayList<Resource>()
        val skipped = ArrayList<String>()
        var total = 0L
        val queue = ArrayDeque(wanted)
        val seen = HashSet(wanted)
        while (queue.isNotEmpty()) {
            val u = queue.removeFirst()
            if (resources.size >= MAX_RESOURCES || total >= MAX_TOTAL_BYTES) { skipped += u; continue }
            try {
                http.execute(HttpRequest(u, "GET", headers.filterKeys { it.equals("User-Agent", true) } + ("Referer" to finalUrl))).use { r ->
                    if (r.code !in 200..299) { skipped += u; return@use }
                    val bytes = r.bytes(MAX_RESOURCE_BYTES)
                    total += bytes.size
                    val type = r.header("Content-Type")?.substringBefore(';')?.trim()?.lowercase() ?: guessType(u)
                    resources += Resource(u, type, bytes)
                    if (type == "text/css") for (c in Html.cssUrls(String(bytes, Charsets.UTF_8), u)) if (seen.add(c)) queue += c
                }
            } catch (_: IOException) { skipped += u }
        }
        return PageSnapshot(finalUrl, html, resources, clock(), skipped)
    }

    fun guessType(url: String): String = when (com.powerfast.r3.common.Urls.extension(url)) {
        "png" -> "image/png"; "jpg", "jpeg" -> "image/jpeg"; "gif" -> "image/gif"; "webp" -> "image/webp"; "svg" -> "image/svg+xml"; "css" -> "text/css"
        "woff" -> "font/woff"; "woff2" -> "font/woff2"; "ttf" -> "font/ttf"; "ico" -> "image/x-icon"; "avif" -> "image/avif"; else -> "application/octet-stream"
    }

    private fun dataUri(r: Resource): String = "data:${r.contentType};base64," + Base64.getEncoder().encodeToString(r.bytes)

    private fun inlineCss(css: String, cssUrl: String, byUrl: Map<String, Resource>, depth: Int = 0): String {
        if (depth > 3) return css
        var out = Regex("@import\\s+(?:url\\()?\\s*['\"]?([^'\")]+)['\"]?\\s*\\)?[^;]*;", RegexOption.IGNORE_CASE).replace(css) { m ->
            val abs = Html.resolve(cssUrl, m.groupValues[1].trim())
            byUrl[abs]?.let { inlineCss(String(it.bytes, Charsets.UTF_8), abs!!, byUrl, depth + 1) } ?: ""
        }
        out = Regex("url\\(\\s*['\"]?([^'\")]+)['\"]?\\s*\\)", RegexOption.IGNORE_CASE).replace(out) { m ->
            val ref = m.groupValues[1].trim()
            if (ref.startsWith("data:", true)) m.value else byUrl[Html.resolve(cssUrl, ref)]?.let { "url(\"${dataUri(it)}\")" } ?: "url(\"${Html.resolve(cssUrl, ref) ?: ref}\")"
        }
        return out
    }

    /** One self-contained .html: style sheets inlined, images as data: URIs, scripts and event handlers removed, links absolute. */
    fun singleFileHtml(s: PageSnapshot): String {
        val byUrl = s.resources.associateBy { it.url }
        val tags = Html.tags(s.html)
        val sb = StringBuilder()
        var pos = 0
        var skipUntilCloseScript = false
        for (t in tags) {
            if (t.start < pos) continue
            if (skipUntilCloseScript) { if (t.closing && t.name == "script") { pos = t.end; skipUntilCloseScript = false }; continue }
            sb.append(s.html, pos, t.start)
            pos = t.end
            if (t.name == "script") { if (!t.closing) skipUntilCloseScript = true; continue }
            if (t.closing) { sb.append(s.html, t.start, t.end); continue }
            if (t.name == "base") continue
            if (t.name == "link" && (t.attrs["rel"] ?: "").lowercase().contains("stylesheet")) {
                val abs = t.attrs["href"]?.let { Html.resolve(s.url, it) }
                val css = byUrl[abs]
                if (css != null) sb.append("<style>").append(inlineCss(String(css.bytes, Charsets.UTF_8), abs!!, byUrl).replace("</style", "<\\/style")).append("</style>")
                continue
            }
            if (t.name == "meta" && (t.attrs["http-equiv"] ?: "").equals("refresh", true)) continue
            sb.append('<').append(t.name)
            for ((k, v) in t.attrs) {
                if (k.startsWith("on") || k == "srcset" || k == "integrity" || k == "crossorigin") continue
                var value = v
                if (k in setOf("src", "href", "poster", "data", "action")) {
                    val abs = Html.resolve(s.url, v)
                    value = when {
                        abs == null -> if (v.trim().lowercase().startsWith("javascript:")) "#" else v
                        k != "href" && k != "action" && byUrl[abs] != null -> dataUri(byUrl[abs]!!)
                        else -> abs + (if (v.contains('#')) "#" + v.substringAfter('#') else "")
                    }
                }
                if (k == "style") value = inlineCss(v, s.url, byUrl)
                sb.append(' ').append(k).append("=\"").append(value.replace("&", "&amp;").replace("\"", "&quot;")).append('"')
            }
            sb.append('>')
        }
        if (!skipUntilCloseScript) sb.append(s.html, pos, s.html.length)
        val stamp = "<!-- Saved by PowerFast from ${s.url.replace("--", "- -")} at ${java.time.Instant.ofEpochMilli(s.capturedAtMillis)} -->\n"
        return stamp + sb.toString()
    }

    private fun crlf(sb: StringBuilder, line: String = "") { sb.append(line).append("\r\n") }

    private fun quotedPrintable(text: String): String {
        val sb = StringBuilder()
        var col = 0
        for (b in text.toByteArray(Charsets.UTF_8)) {
            val c = b.toInt() and 0xff
            val piece = when {
                c == '\n'.code -> { col = 0; "\r\n" }
                c == '\r'.code -> ""
                c == '='.code || c < 32 && c != 9 || c > 126 -> "=%02X".format(c)
                else -> c.toChar().toString()
            }
            if (piece != "\r\n" && col + piece.length > 75) { sb.append("=\r\n"); col = 0 }
            sb.append(piece)
            if (piece != "\r\n") col += piece.length
        }
        return sb.toString()
    }

    private fun headerSafe(s: String): String = s.replace(Regex("[\\r\\n]"), " ")

    /** MHTML (RFC 2557 multipart/related), readable by Chromium-family browsers. */
    fun mhtml(s: PageSnapshot): ByteArray {
        val boundary = "----=_PowerFast_" + java.lang.Long.toHexString(s.capturedAtMillis) + "_" + Integer.toHexString(s.url.hashCode())
        val sb = StringBuilder()
        crlf(sb, "From: <Saved by PowerFast>")
        crlf(sb, "Snapshot-Content-Location: ${headerSafe(s.url)}")
        crlf(sb, "Subject: =?utf-8?B?${Base64.getEncoder().encodeToString(s.title.toByteArray(Charsets.UTF_8))}?=")
        crlf(sb, "Date: " + java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME.format(java.time.Instant.ofEpochMilli(s.capturedAtMillis).atZone(java.time.ZoneOffset.UTC)))
        crlf(sb, "MIME-Version: 1.0")
        crlf(sb, "Content-Type: multipart/related; type=\"text/html\"; boundary=\"$boundary\"")
        crlf(sb)
        crlf(sb, "--$boundary")
        crlf(sb, "Content-Type: text/html; charset=utf-8"); crlf(sb, "Content-Transfer-Encoding: quoted-printable"); crlf(sb, "Content-Location: ${headerSafe(s.url)}"); crlf(sb)
        crlf(sb, quotedPrintable(s.html))
        for (r in s.resources) {
            crlf(sb, "--$boundary")
            crlf(sb, "Content-Type: ${headerSafe(r.contentType)}"); crlf(sb, "Content-Transfer-Encoding: base64"); crlf(sb, "Content-Location: ${headerSafe(r.url)}"); crlf(sb)
            crlf(sb, Base64.getMimeEncoder(76, "\r\n".toByteArray()).encodeToString(r.bytes))
        }
        crlf(sb, "--$boundary--")
        return sb.toString().toByteArray(Charsets.UTF_8)
    }

    private fun warcRecord(out: OutputStream, type: String, targetUri: String?, dateMillis: Long, contentType: String, block: ByteArray, id: String) {
        val h = StringBuilder()
        crlf(h, "WARC/1.1"); crlf(h, "WARC-Type: $type")
        if (targetUri != null) crlf(h, "WARC-Target-URI: ${headerSafe(targetUri)}")
        crlf(h, "WARC-Date: " + java.time.Instant.ofEpochMilli(dateMillis).truncatedTo(java.time.temporal.ChronoUnit.SECONDS))
        crlf(h, "WARC-Record-ID: <urn:uuid:$id>")
        crlf(h, "WARC-Block-Digest: sha1:" + java.security.MessageDigest.getInstance("SHA-1").digest(block).joinToString("") { "%02x".format(it) })
        crlf(h, "Content-Type: $contentType"); crlf(h, "Content-Length: ${block.size}"); crlf(h)
        out.write(h.toString().toByteArray(Charsets.UTF_8)); out.write(block); out.write("\r\n\r\n".toByteArray())
    }

    /**
     * WARC 1.1 (ISO 28500): a warcinfo record, then one `response` record per resource holding a rebuilt HTTP
     * response (status line, content type and length, body). With [gzip] each record is its own gzip member (.warc.gz).
     */
    fun warc(s: PageSnapshot, gzip: Boolean = false, uuid: () -> String = { java.util.UUID.randomUUID().toString() }): ByteArray {
        val all = ByteArrayOutputStream()
        fun record(type: String, uri: String?, ct: String, block: ByteArray) {
            if (gzip) { val g = GZIPOutputStream(all); warcRecord(g, type, uri, s.capturedAtMillis, ct, block, uuid()); g.finish() } else warcRecord(all, type, uri, s.capturedAtMillis, ct, block, uuid())
        }
        record("warcinfo", null, "application/warc-fields", "software: PowerFast Downloader\r\nformat: WARC File Format 1.1\r\n".toByteArray())
        fun response(url: String, type: String, body: ByteArray, code: Int) {
            val head = "HTTP/1.1 $code ${if (code == 200) "OK" else "Status"}\r\nContent-Type: ${headerSafe(type)}\r\nContent-Length: ${body.size}\r\n\r\n".toByteArray()
            record("response", url, "application/http;msgtype=response", head + body)
        }
        response(s.url, "text/html; charset=utf-8", s.html.toByteArray(Charsets.UTF_8), 200)
        for (r in s.resources) response(r.url, r.contentType, r.bytes, r.httpCode)
        return all.toByteArray()
    }

    /** Multi-format bundle (B-0481): one ZIP holding the chosen formats of the same capture plus a manifest. */
    fun bundle(s: PageSnapshot, formats: Set<String> = setOf("html", "mhtml", "warc")): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { z ->
            fun put(name: String, data: ByteArray) { z.putNextEntry(ZipEntry(name)); z.write(data); z.closeEntry() }
            val made = ArrayList<String>()
            if ("html" in formats) { put("page.html", singleFileHtml(s).toByteArray(Charsets.UTF_8)); made += "page.html" }
            if ("mhtml" in formats) { put("page.mhtml", mhtml(s)); made += "page.mhtml" }
            if ("warc" in formats) { put("page.warc", warc(s)); made += "page.warc" }
            put("manifest.json", com.powerfast.r3.common.Json.stringify(linkedMapOf("url" to s.url, "title" to s.title, "capturedAt" to s.capturedAtMillis, "files" to made,
                "resources" to s.resources.size, "skipped" to s.skipped.size)).toByteArray(Charsets.UTF_8))
        }
        return bos.toByteArray()
    }
}
