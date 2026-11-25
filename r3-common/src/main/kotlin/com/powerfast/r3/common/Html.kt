package com.powerfast.r3.common

import java.net.URI

/** A link found in a page. [kind]: "a", "img", "script", "link", "media", "frame", "css", "meta", "form". */
data class HtmlLink(val url: String, val kind: String, val text: String = "", val rel: String = "", val attribute: String = "", val download: String? = null)

/**
 * Tolerant HTML scanner (no DOM, no script execution). Finds tags and attributes the way a browser's
 * tokenizer does for well-formed and sloppy markup alike; comments, scripts and styles are skipped.
 */
object Html {
    data class Tag(val name: String, val attrs: Map<String, String>, val start: Int, val end: Int, val closing: Boolean)

    private val ENTITIES = mapOf("amp" to "&", "lt" to "<", "gt" to ">", "quot" to "\"", "apos" to "'", "nbsp" to "\u00a0")
    private val ENTITY = Regex("&(#[xX]?[0-9a-fA-F]{1,7}|[a-zA-Z]{2,8});")

    fun decodeEntities(s: String): String {
        if (!s.contains('&')) return s
        return ENTITY.replace(s) { m ->
            val e = m.groupValues[1]
            if (e.startsWith("#")) {
                val code = if (e[1] == 'x' || e[1] == 'X') e.substring(2).toIntOrNull(16) else e.substring(1).toIntOrNull()
                if (code != null && code in 1..0x10FFFF && code !in 0xD800..0xDFFF) String(Character.toChars(code)) else m.value
            } else ENTITIES[e.lowercase()] ?: m.value
        }
    }

    fun tags(html: String): List<Tag> {
        val out = ArrayList<Tag>()
        var i = 0
        val n = html.length
        while (i < n) {
            val lt = html.indexOf('<', i)
            if (lt < 0 || lt + 1 >= n) break
            if (html.startsWith("<!--", lt)) { val e = html.indexOf("-->", lt + 4); i = if (e < 0) n else e + 3; continue }
            var p = lt + 1
            val closing = html[p] == '/'
            if (closing) p++
            val nameStart = p
            while (p < n && (html[p].isLetterOrDigit() || html[p] == '-' || html[p] == ':')) p++
            if (p == nameStart) { i = lt + 1; continue }
            val name = html.substring(nameStart, p).lowercase()
            val attrs = LinkedHashMap<String, String>()
            while (p < n && html[p] != '>') {
                while (p < n && (html[p].isWhitespace() || html[p] == '/')) p++
                if (p >= n || html[p] == '>') break
                val aStart = p
                while (p < n && !html[p].isWhitespace() && html[p] != '=' && html[p] != '>' && html[p] != '/') p++
                val aName = html.substring(aStart, p).lowercase()
                while (p < n && html[p].isWhitespace()) p++
                var value = ""
                if (p < n && html[p] == '=') {
                    p++
                    while (p < n && html[p].isWhitespace()) p++
                    if (p < n && (html[p] == '"' || html[p] == '\'')) {
                        val q = html[p]
                        val e = html.indexOf(q, p + 1).let { if (it < 0) n else it }
                        value = html.substring(p + 1, e); p = minOf(n, e + 1)
                    } else {
                        val vStart = p
                        while (p < n && !html[p].isWhitespace() && html[p] != '>') p++
                        value = html.substring(vStart, p)
                    }
                }
                if (aName.isNotEmpty() && aName !in attrs) attrs[aName] = decodeEntities(value)
                if (p == aStart) p++
            }
            val end = minOf(n, p + 1)
            out += Tag(name, attrs, lt, end, closing)
            i = end
            if (!closing && (name == "script" || name == "style")) {
                val close = html.indexOf("</$name", i, ignoreCase = true)
                i = if (close < 0) n else close
            }
        }
        return out
    }

    fun text(fragment: String): String = decodeEntities(fragment.replace(Regex("<[^>]*>"), " ")).replace(Regex("\\s+"), " ").trim()

    fun title(html: String): String? = Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(html)?.let { text(it.groupValues[1]) }?.takeIf { it.isNotEmpty() }

    fun resolve(base: String, ref: String): String? {
        val r = ref.trim()
        if (r.isEmpty() || r.startsWith("#")) return null
        val lower = r.lowercase()
        if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("mailto:") || lower.startsWith("tel:") || lower.startsWith("about:") || lower.startsWith("blob:")) return null
        return try {
            val cleaned = r.replace(" ", "%20").replace("\n", "").replace("\r", "").replace("\t", "").replace("\\", "/")
            val u = URI(base).resolve(cleaned)
            val scheme = u.scheme?.lowercase() ?: return null
            val authority = u.rawAuthority ?: return if (u.isOpaque) null else u.toString()
            buildString {
                append(scheme).append("://").append(authority)
                append(normalizePath(u.rawPath))
                if (u.rawQuery != null) append('?').append(u.rawQuery)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun normalizePath(rawPath: String?): String {
        val p = if (rawPath.isNullOrEmpty()) "/" else rawPath
        val out = ArrayList<String>()
        val segs = p.split('/')
        for ((idx, s) in segs.withIndex()) {
            when (s) {
                "." -> if (idx == segs.size - 1) out += ""
                ".." -> { if (out.size > 1) out.removeAt(out.size - 1); if (idx == segs.size - 1) out += "" }
                else -> out += s
            }
        }
        val joined = out.joinToString("/")
        return if (joined.startsWith("/")) joined else "/$joined"
    }

    private val CSS_URL = Regex("url\\(\\s*['\"]?([^'\")]+)['\"]?\\s*\\)", RegexOption.IGNORE_CASE)
    private val CSS_IMPORT = Regex("@import\\s+['\"]([^'\"]+)['\"]", RegexOption.IGNORE_CASE)

    fun cssUrls(css: String, base: String): List<String> =
        (CSS_URL.findAll(css).map { it.groupValues[1] } + CSS_IMPORT.findAll(css).map { it.groupValues[1] }).mapNotNull { resolve(base, it.trim()) }.distinct().toList()

    /** All links of a page, resolved against the page URL or its `<base href>`. Order of appearance, no duplicates per kind. */
    fun links(html: String, pageUrl: String): List<HtmlLink> {
        val tags = tags(html)
        var base = pageUrl
        tags.firstOrNull { it.name == "base" && !it.closing && it.attrs["href"] != null }?.let { resolve(pageUrl, it.attrs["href"]!!)?.let { b -> base = b } }
        val out = LinkedHashMap<String, HtmlLink>()
        fun add(ref: String?, kind: String, text: String = "", rel: String = "", attr: String = "", download: String? = null) {
            val u = resolve(base, ref ?: return) ?: return
            out.putIfAbsent("$kind $u", HtmlLink(u, kind, text, rel, attr, download))
        }
        for ((idx, t) in tags.withIndex()) {
            if (t.closing) continue
            val a = t.attrs
            when (t.name) {
                "a", "area" -> {
                    var label = a["title"] ?: ""
                    if (t.name == "a") {
                        val close = tags.drop(idx + 1).firstOrNull { it.name == "a" }
                        if (close != null && close.start >= t.end) text(html.substring(t.end, close.start)).takeIf { it.isNotEmpty() }?.let { label = it.take(300) }
                    }
                    add(a["href"], "a", label, a["rel"] ?: "", "href", a["download"])
                }
                "img" -> {
                    add(a["src"] ?: a["data-src"], "img", a["alt"] ?: "", attr = "src")
                    a["srcset"]?.split(',')?.forEach { add(it.trim().substringBefore(' '), "img", a["alt"] ?: "", attr = "srcset") }
                }
                "script" -> add(a["src"], "script", attr = "src")
                "link" -> add(a["href"], if ((a["rel"] ?: "").lowercase().contains("stylesheet")) "css" else "link", rel = a["rel"] ?: "", attr = "href")
                "iframe", "frame" -> add(a["src"], "frame", attr = "src")
                "video", "audio", "source", "track", "embed" -> { add(a["src"], "media", attr = "src"); add(a["poster"], "img", attr = "poster") }
                "object" -> add(a["data"], "media", attr = "data")
                "form" -> add(a["action"], "form", rel = (a["method"] ?: "get").lowercase(), attr = "action")
                "meta" -> if ((a["http-equiv"] ?: "").equals("refresh", true)) {
                    Regex("url\\s*=\\s*['\"]?([^'\"]+)", RegexOption.IGNORE_CASE).find(a["content"] ?: "")?.let { add(it.groupValues[1], "meta", attr = "content") }
                }
            }
            a["style"]?.let { s -> CSS_URL.findAll(s).forEach { add(it.groupValues[1], "img", attr = "style") } }
        }
        return out.values.toList()
    }
}
