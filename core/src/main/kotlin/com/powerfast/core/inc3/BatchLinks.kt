package com.powerfast.core.inc3

/**
 * Batch add (B-0063 multi-line entry, B-0110 pattern with a placeholder, B-0111 letter ranges).
 * Pure text work: nothing here touches the network.
 */
object BatchLinks {
    const val MAX_LINKS = 1000

    private val urlRegex = Regex("""https?://[^\s<>"'«»]+""", RegexOption.IGNORE_CASE)
    private val rangeRegex = Regex("""\[(\d+)-(\d+)(?::(\d+))?]|\[([a-zA-Z])-([a-zA-Z])]""")

    data class Extracted(val links: List<String>, val duplicates: Int, val truncated: Boolean)

    /** Every http(s) link in [text], in order, without repeats. Trailing punctuation of prose is dropped. */
    fun extract(text: CharSequence, max: Int = MAX_LINKS): Extracted {
        val seen = LinkedHashSet<String>()
        var dup = 0
        var truncated = false
        for (m in urlRegex.findAll(text)) {
            val u = m.value.trimEnd('.', ',', ';', ':', ')', ']', '}', '!', '?', '،')
            if (u.length < 10) continue
            if (seen.size >= max) { truncated = true; break }
            if (!seen.add(u)) dup++
        }
        return Extracted(seen.toList(), dup, truncated)
    }

    fun hasPattern(url: String): Boolean = rangeRegex.containsMatchIn(url) || url.contains('*')

    /**
     * Expands number ranges "[1-20]", padded ranges "[001-020]", stepped ranges "[0-100:10]" and letter
     * ranges "[a-f]". Several ranges multiply. Returns null when there is no range, when a range is
     * reversed, or when more than [max] links would result.
     */
    fun expandRanges(pattern: String, max: Int = MAX_LINKS): List<String>? {
        val m = rangeRegex.find(pattern) ?: return null
        val values = ArrayList<String>()
        if (m.groupValues[1].isNotEmpty()) {
            val a = m.groupValues[1]
            val b = m.groupValues[2]
            val from = a.toLongOrNull() ?: return null
            val to = b.toLongOrNull() ?: return null
            val step = m.groupValues[3].takeIf { it.isNotEmpty() }?.toLongOrNull() ?: 1L
            if (to < from || step <= 0) return null
            if ((to - from) / step + 1 > max) return null
            val width = if (a.length > 1 && a.startsWith("0")) a.length else 0
            var v = from
            while (v <= to) {
                values += if (width > 0) v.toString().padStart(width, '0') else v.toString()
                v += step
            }
        } else {
            val from = m.groupValues[4][0]
            val to = m.groupValues[5][0]
            if (to < from || from.isUpperCase() != to.isUpperCase()) return null
            var c = from
            while (c <= to) { values += c.toString(); c++ }
        }
        val head = pattern.substring(0, m.range.first)
        val tail = pattern.substring(m.range.last + 1)
        val out = ArrayList<String>()
        for (v in values) {
            val rest = expandRanges(tail, max)
            if (rest == null) {
                if (rangeRegex.containsMatchIn(tail)) return null
                out += head + v + tail
            } else {
                for (r in rest) out += head + v + r
            }
            if (out.size > max) return null
        }
        return out
    }

    /** ADM-style "*" placeholder: every "*" is replaced by the numbers [from]..[to] (zero-padded to [width]). */
    fun expandStar(pattern: String, from: Long, to: Long, step: Long = 1, width: Int = 0, max: Int = MAX_LINKS): List<String>? {
        if (!pattern.contains('*') || to < from || step <= 0) return null
        if ((to - from) / step + 1 > max) return null
        val out = ArrayList<String>()
        var v = from
        while (v <= to) {
            out += pattern.replace("*", if (width > 0) v.toString().padStart(width, '0') else v.toString())
            v += step
        }
        return out
    }
}
