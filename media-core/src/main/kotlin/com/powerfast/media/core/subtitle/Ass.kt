package com.powerfast.media.core.subtitle

/** ASS / SSA reader: Dialogue lines to plain cues. Styles, positions, karaoke and drawings are dropped. */
internal object Ass {
    private val OVERRIDE = Regex("\\{([^}]*)\\}")
    private val ITALIC = Regex("\\\\i([01])(?![a-zA-Z0-9])")
    private val BOLD = Regex("\\\\b([01])(?![a-zA-Z0-9])")
    private val DRAWING = Regex("\\\\p([1-9])")

    private fun time(s: String): Long? {
        val m = Regex("^(\\d+):(\\d{1,2}):(\\d{1,2})[.:](\\d{1,3})$").matchEntire(s.trim()) ?: return null
        val (h, mi, se, f) = m.destructured
        val frac = if (f.length <= 2) f.padEnd(2, '0').toLong() * 10 else f.padEnd(3, '0').toLong()
        return h.toLong() * 3_600_000 + mi.toLong() * 60_000 + se.toLong() * 1000 + frac
    }

    fun parse(text: String, format: SubtitleFormat): SubtitleDocument {
        val meta = LinkedHashMap<String, String>()
        val cues = ArrayList<Cue>()
        var section = ""
        var fields = listOf("layer", "start", "end", "style", "name", "marginl", "marginr", "marginv", "effect", "text")
        if (format == SubtitleFormat.SSA) fields = listOf("marked", "start", "end", "style", "name", "marginl", "marginr", "marginv", "effect", "text")
        var drawings = 0
        var bad = 0
        var styled = false
        for (raw in text.split('\n')) {
            val line = raw.trim()
            if (line.startsWith("[") && line.endsWith("]")) { section = line.lowercase(); continue }
            if (line.isEmpty() || line.startsWith(";")) continue
            if (section == "[script info]") {
                val c = line.indexOf(':')
                if (c > 0) meta[line.substring(0, c).trim()] = line.substring(c + 1).trim()
                continue
            }
            if (section != "[events]") continue
            if (line.startsWith("Format:", true)) { fields = line.substring(7).split(',').map { it.trim().lowercase() }; continue }
            if (!line.startsWith("Dialogue:", true)) continue
            // The text is the last field and may contain commas.
            val parts = line.substring(9).trimStart().split(",", limit = fields.size)
            val si = fields.indexOf("start"); val ei = fields.indexOf("end"); val ti = fields.indexOf("text")
            if (parts.size < fields.size || si < 0 || ei < 0 || ti < 0) { bad++; continue }
            val start = time(parts[si]); val end = time(parts[ei])
            if (start == null || end == null) { bad++; continue }
            val body = parts[ti]
            if (DRAWING.containsMatchIn(body)) { drawings++; continue }
            if (OVERRIDE.containsMatchIn(body)) styled = true
            cues += Cue(start, end, Subtitles.tidy(plain(body)))
        }
        val notes = listOfNotNull(
            "styles, positions and effects were dropped (plain text with italic/bold only)".takeIf { styled || cues.isNotEmpty() },
            "$drawings drawing line(s) were skipped".takeIf { drawings > 0 },
            "$bad malformed Dialogue line(s) were skipped".takeIf { bad > 0 },
            "no cue found".takeIf { cues.isEmpty() },
        )
        return SubtitleDocument(format, Subtitles.sorted(cues), meta, notes)
    }

    private fun plain(body: String): String {
        var italic = false
        var bold = false
        val sb = StringBuilder()
        var i = 0
        for (m in OVERRIDE.findAll(body)) {
            sb.append(body, i, m.range.first)
            val block = m.groupValues[1]
            ITALIC.findAll(block).lastOrNull()?.let { val on = it.groupValues[1] == "1"; if (on != italic) { sb.append(if (on) "<i>" else "</i>"); italic = on } }
            BOLD.findAll(block).lastOrNull()?.let { val on = it.groupValues[1] == "1"; if (on != bold) { sb.append(if (on) "<b>" else "</b>"); bold = on } }
            i = m.range.last + 1
        }
        sb.append(body, i, body.length)
        if (bold) sb.append("</b>")
        if (italic) sb.append("</i>")
        return sb.toString().replace("\\N", "\n").replace("\\n", "\n").replace("\\h", " ")
    }
}
