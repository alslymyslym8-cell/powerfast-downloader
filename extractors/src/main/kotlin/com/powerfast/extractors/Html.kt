package com.powerfast.extractors

/** One start tag with its attributes; [text] is the raw content for script, title and a few text elements. */
class HtmlTag(val name: String, val attrs: Map<String, String>, val text: String?) {
    fun attr(n: String): String? = attrs[n]?.takeIf { it.isNotBlank() }
}

/**
 * Tolerant, dependency-free scanner for the handful of tags the generic extractors read.
 * It does not build a DOM and never executes scripts; script bodies are returned as text only.
 */
object HtmlScanner {
    const val MAX_HTML_CHARS = 4 shl 20
    private val RAW_TEXT = setOf("script", "style", "title", "textarea")

    fun scan(htmlIn: String): List<HtmlTag> {
        val html = if (htmlIn.length > MAX_HTML_CHARS) htmlIn.substring(0, MAX_HTML_CHARS) else htmlIn
        val out = ArrayList<HtmlTag>()
        var i = 0
        val n = html.length
        while (i < n) {
            val lt = html.indexOf('<', i)
            if (lt < 0 || lt + 1 >= n) break
            if (html.startsWith("<!--", lt)) { val e = html.indexOf("-->", lt + 4); i = if (e < 0) n else e + 3; continue }
            val c = html[lt + 1]
            if (!c.isLetter()) { i = lt + 1; continue }
            var j = lt + 1
            while (j < n && (html[j].isLetterOrDigit() || html[j] == '-' || html[j] == ':')) j++
            val name = html.substring(lt + 1, j).lowercase()
            val attrs = LinkedHashMap<String, String>()
            // attributes
            while (j < n && html[j] != '>') {
                while (j < n && (html[j].isWhitespace() || html[j] == '/')) j++
                if (j >= n || html[j] == '>') break
                val ks = j
                while (j < n && !html[j].isWhitespace() && html[j] != '=' && html[j] != '>' && html[j] != '/') j++
                val key = html.substring(ks, j).lowercase()
                while (j < n && html[j].isWhitespace()) j++
                var value = ""
                if (j < n && html[j] == '=') {
                    j++
                    while (j < n && html[j].isWhitespace()) j++
                    if (j < n && (html[j] == '"' || html[j] == '\'')) {
                        val q = html[j]
                        val e = html.indexOf(q, j + 1)
                        if (e < 0) { value = html.substring(j + 1); j = n } else { value = html.substring(j + 1, e); j = e + 1 }
                    } else {
                        val vs = j
                        while (j < n && !html[j].isWhitespace() && html[j] != '>') j++
                        value = html.substring(vs, j)
                    }
                }
                if (key.isNotEmpty() && key !in attrs) attrs[key] = decodeEntities(value)
                if (key.isEmpty()) j++
            }
            j = if (j < n) j + 1 else n
            var text: String? = null
            if (name in RAW_TEXT) {
                val close = indexOfIgnoreCase(html, "</$name", j)
                text = if (close < 0) html.substring(j) else html.substring(j, close)
                j = if (close < 0) n else close
            }
            out += HtmlTag(name, attrs, text)
            i = j
        }
        return out
    }

    private fun indexOfIgnoreCase(s: String, needle: String, from: Int): Int = s.indexOf(needle, from, ignoreCase = true)

    private val ENTITY = Regex("&(#x[0-9a-fA-F]{1,6}|#[0-9]{1,7}|[a-zA-Z]{2,8});")
    private val NAMED = mapOf("amp" to "&", "lt" to "<", "gt" to ">", "quot" to "\"", "apos" to "'", "nbsp" to " ")

    fun decodeEntities(s: String): String {
        if (!s.contains('&')) return s
        return ENTITY.replace(s) { m ->
            val e = m.groupValues[1]
            when {
                e.startsWith("#x") || e.startsWith("#X") -> codePoint(e.substring(2).toIntOrNull(16)) ?: m.value
                e.startsWith("#") -> codePoint(e.substring(1).toIntOrNull()) ?: m.value
                else -> NAMED[e.lowercase()] ?: m.value
            }
        }
    }

    private fun codePoint(cp: Int?): String? = if (cp == null || cp <= 0 || cp > 0x10FFFF || cp in 0xD800..0xDFFF) null else String(Character.toChars(cp))

    /** Text without tags, for short descriptions. */
    fun stripTags(s: String): String = decodeEntities(s.replace(Regex("<[^>]{0,2000}>"), " ")).replace(Regex("\\s+"), " ").trim()
}
