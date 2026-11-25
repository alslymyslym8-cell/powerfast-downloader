package com.powerfast.grabber

import com.powerfast.r3.common.Html
import com.powerfast.r3.common.Urls
import java.io.File

/** Maps URLs to safe relative paths under the project folder (B-0438, B-0439) and rewrites links for offline use (B-0440, R-0003). */
class MirrorPaths(private val layout: SaveLayout) {
    private val byUrl = HashMap<String, String>()
    private val taken = HashSet<String>()

    companion object {
        private val BAD = Regex("[\\u0000-\\u001f<>:\"|?*\\\\]")
        private val RESERVED = setOf("con", "prn", "aux", "nul") + (1..9).flatMap { listOf("com$it", "lpt$it") }

        fun safeSegment(raw: String): String {
            var s = BAD.replace(Urls.percentDecode(raw), "_").replace('/', '_').trim().trimEnd('.', ' ')
            if (s.isEmpty() || s == "." || s == "..") s = "_"
            if (s.substringBefore('.').lowercase() in RESERVED) s = "_$s"
            if (s.length > 100) { val ext = s.substringAfterLast('.', "").take(10); s = s.take(100 - ext.length - 1) + if (ext.isNotEmpty()) ".$ext" else "" }
            return s
        }

        private fun shortHash(s: String): String = Integer.toHexString(s.hashCode()).padStart(8, '0')

        /** Relative path from the folder of [fromPath] to [toPath]; both are '/'-separated paths under one root. */
        fun relative(fromPath: String, toPath: String): String {
            val from = fromPath.split('/').dropLast(1)
            val to = toPath.split('/')
            var i = 0
            while (i < from.size && i < to.size - 1 && from[i] == to[i]) i++
            return (List(from.size - i) { ".." } + to.drop(i)).joinToString("/") { seg -> if (seg == "..") seg else Urls.percentEncode(seg) }
        }
    }

    /** The path for [url] ('/'-separated, never absolute, never with ".."). Stable for a URL; distinct URLs never share a path. */
    @Synchronized fun pathFor(url: String, isHtml: Boolean): String {
        byUrl[url]?.let { return it }
        val u = Urls.parse(url)
        val host = safeSegment((u?.host ?: "site").lowercase() + (u?.port?.takeIf { it > 0 }?.let { "_$it" } ?: ""))
        val rawSegs = (u?.rawPath ?: "/").split('/').filter { it.isNotEmpty() }
        val endsWithSlash = (u?.rawPath ?: "/").endsWith("/") || rawSegs.isEmpty()
        var name = if (endsWithSlash) "index.html" else safeSegment(rawSegs.last())
        val q = u?.rawQuery
        if (q != null) { val dot = name.lastIndexOf('.'); name = if (dot > 0) name.substring(0, dot) + "_" + shortHash(q) + name.substring(dot) else name + "_" + shortHash(q) }
        if (isHtml && Urls.extension(name) !in setOf("html", "htm", "xhtml")) name += ".html"
        val dirs = (if (endsWithSlash) rawSegs else rawSegs.dropLast(1)).map { safeSegment(it) }
        var path = when (layout) {
            SaveLayout.KEEP_STRUCTURE -> (listOf(host) + dirs + name).joinToString("/")
            SaveLayout.BY_CATEGORY -> (if (isHtml) "Pages" else GrabberTemplates.categoryOf(Urls.extension(name))) + "/" + name
            SaveLayout.SINGLE_FOLDER -> name
        }
        if (path.lowercase() in taken) {
            val dot = path.lastIndexOf('.').takeIf { it > path.lastIndexOf('/') } ?: path.length
            var i = 2
            while ((path.substring(0, dot) + " ($i)" + path.substring(dot)).lowercase() in taken) i++
            path = path.substring(0, dot) + " ($i)" + path.substring(dot)
        }
        taken += path.lowercase()
        byUrl[url] = path
        return path
    }

    @Synchronized fun known(url: String): String? = byUrl[url]

    /** The file under [root]; throws if the mapped path would leave it (defence in depth). */
    fun fileFor(root: File, relativePath: String): File {
        val f = File(root, relativePath.replace('/', File.separatorChar)).canonicalFile
        val r = root.canonicalFile
        require(f.path.startsWith(r.path + File.separator)) { "path leaves the project folder" }
        return f
    }
}

object LinkConverter {
    private val ATTRS = setOf("href", "src", "poster", "data", "action")

    /**
     * Rewrites the links of a saved page: targets that were saved become relative local paths, all others
     * become absolute URLs so they still work from disk (wget `--convert-links` behaviour). A `<base>` tag is removed.
     */
    fun convert(html: String, pageUrl: String, pagePath: String, savedPaths: (String) -> String?): String {
        val tags = Html.tags(html)
        var base = pageUrl
        tags.firstOrNull { it.name == "base" && !it.closing && it.attrs["href"] != null }?.let { Html.resolve(pageUrl, it.attrs["href"]!!)?.let { b -> base = b } }
        val sb = StringBuilder()
        var pos = 0
        for (t in tags) {
            if (t.closing || t.start < pos) continue
            if (t.name == "base") { sb.append(html, pos, t.start); pos = t.end; continue }
            if (t.attrs.keys.none { it in ATTRS || it == "srcset" }) continue
            var tagText = html.substring(t.start, t.end)
            for ((k, v) in t.attrs) {
                if (k !in ATTRS || v.isBlank()) continue
                val abs = Html.resolve(base, v) ?: continue
                val frag = v.substringAfter('#', "").let { if (v.contains('#')) "#$it" else "" }
                val replacement = savedPaths(abs)?.let { MirrorPaths.relative(pagePath, it) + frag } ?: (abs + frag)
                tagText = replaceAttr(tagText, k, replacement)
            }
            sb.append(html, pos, t.start).append(tagText)
            pos = t.end
        }
        sb.append(html, pos, html.length)
        return sb.toString()
    }

    private fun replaceAttr(tag: String, attr: String, value: String): String {
        val re = Regex("(\\s${Regex.escape(attr)}\\s*=\\s*)(\"[^\"]*\"|'[^']*'|[^\\s>]+)", RegexOption.IGNORE_CASE)
        val escaped = value.replace("&", "&amp;").replace("\"", "&quot;")
        val m = re.find(tag) ?: return tag
        return tag.substring(0, m.range.first) + m.groupValues[1] + "\"" + escaped + "\"" + tag.substring(m.range.last + 1)
    }
}

/** Mirror update decision (B-0466, R-0008): fetch again only when the remote copy is newer or its size differs. */
object Timestamping {
    fun needsDownload(localExists: Boolean, localSize: Long, localModifiedMillis: Long, remoteSize: Long?, remoteModifiedMillis: Long?): Boolean {
        if (!localExists) return true
        if (remoteSize != null && remoteSize != localSize) return true
        if (remoteModifiedMillis != null) return remoteModifiedMillis > localModifiedMillis + 1000
        return remoteSize == null
    }

    private val RFC1123 = java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME

    fun parseHttpDate(s: String?): Long? {
        if (s == null) return null
        return try { java.time.ZonedDateTime.parse(s, RFC1123).toInstant().toEpochMilli() } catch (_: Exception) { null }
    }
    fun formatHttpDate(millis: Long): String = RFC1123.format(java.time.Instant.ofEpochMilli(millis).atZone(java.time.ZoneOffset.UTC)).replace("Z", "GMT").replace("+0000", "GMT")
}
