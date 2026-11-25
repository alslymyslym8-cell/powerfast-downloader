package com.powerfast.media.core.subtitle

internal object SrtVtt {
    private val TIMING = Regex("^\\s*(?:(\\d{1,4}):)?(\\d{1,2}):(\\d{1,2})(?:[.,](\\d{1,3}))?\\s*-->\\s*(?:(\\d{1,4}):)?(\\d{1,2}):(\\d{1,2})(?:[.,](\\d{1,3}))?(.*)$")
    private val ASS_OVERRIDE = Regex("\\{\\\\[^}]*\\}")

    private fun ms(h: String, m: String, s: String, f: String): Long =
        (if (h.isEmpty()) 0 else h.toLong()) * 3_600_000 + m.toLong() * 60_000 + s.toLong() * 1000 + f.padEnd(3, '0').toLong()

    private fun blocks(text: String): List<List<String>> {
        val out = ArrayList<List<String>>()
        var cur = ArrayList<String>()
        for (line in text.split('\n')) {
            if (line.isBlank()) { if (cur.isNotEmpty()) { out += cur; cur = ArrayList() } } else cur += line
        }
        if (cur.isNotEmpty()) out += cur
        return out
    }

    fun parseSrt(text: String): SubtitleDocument {
        val cues = ArrayList<Cue>()
        var styling = false
        var skipped = 0
        // A blank line inside a cue would split it: text blocks without a timing line are appended to the previous cue.
        for (b in blocks(text)) {
            val ti = b.indexOfFirst { TIMING.matches(it) }
            if (ti < 0 || ti > 1) {
                if (cues.isNotEmpty() && ti < 0 && !b.all { l -> l.trim().all { it.isDigit() } }) {
                    val last = cues.removeAt(cues.size - 1)
                    val (t, d) = clean(b.joinToString("\n")); styling = styling || d
                    cues += last.copy(text = Subtitles.tidy(last.text + "\n" + t))
                } else skipped++
                continue
            }
            val m = TIMING.matchEntire(b[ti])!!.groupValues
            val (t, d) = clean(b.drop(ti + 1).joinToString("\n"))
            styling = styling || d || m[9].isNotBlank()
            cues += Cue(ms(m[1], m[2], m[3], m[4]), ms(m[5], m[6], m[7], m[8]), Subtitles.tidy(t))
        }
        return SubtitleDocument(SubtitleFormat.SRT, Subtitles.sorted(cues), notes = notes(styling, skipped, cues.size))
    }

    private fun clean(raw: String): Pair<String, Boolean> {
        val noAss = ASS_OVERRIDE.replace(raw, "")
        val (t, dropped) = Subtitles.keepSimpleTags(noAss)
        return t to (dropped || noAss.length != raw.length)
    }

    private fun notes(styling: Boolean, skipped: Int, total: Int) = listOfNotNull(
        "positioning, colour or font styling was dropped".takeIf { styling },
        "$skipped block(s) without a timing line were skipped".takeIf { skipped > 0 },
        "no cue found".takeIf { total == 0 },
    )

    fun parseVtt(text: String): SubtitleDocument {
        val cues = ArrayList<Cue>()
        var styling = false
        val meta = LinkedHashMap<String, String>()
        val all = blocks(text)
        for ((i, b) in all.withIndex()) {
            val first = b[0]
            if (i == 0 && first.startsWith("WEBVTT")) {
                b.drop(1).forEach { l -> val c = l.indexOf(':'); if (c > 0 && !l.contains("-->")) meta[l.substring(0, c).trim()] = l.substring(c + 1).trim() }
                if (b.none { it.contains("-->") }) continue
            }
            if (first.startsWith("NOTE") || first.startsWith("STYLE") || first.startsWith("REGION")) { if (!first.startsWith("NOTE")) styling = true; continue }
            val ti = b.indexOfFirst { TIMING.matches(it) }
            if (ti < 0) continue
            val m = TIMING.matchEntire(b[ti])!!.groupValues
            if (m[9].isNotBlank()) styling = true
            val raw = b.drop(ti + 1).joinToString("\n")
            val (t, dropped) = Subtitles.keepSimpleTags(raw)
            styling = styling || dropped
            cues += Cue(ms(m[1], m[2], m[3], m[4]), ms(m[5], m[6], m[7], m[8]), Subtitles.tidy(Subtitles.decodeEntities(t)))
        }
        return SubtitleDocument(SubtitleFormat.WEBVTT, Subtitles.sorted(cues), meta, notes(styling, 0, cues.size))
    }

    private fun time(ms: Long, sep: Char): String {
        val t = ms.coerceAtLeast(0)
        return "%02d:%02d:%02d%c%03d".format(t / 3_600_000, t / 60_000 % 60, t / 1000 % 60, sep, t % 1000)
    }

    fun writeSrt(doc: SubtitleDocument): String = buildString {
        doc.cues.forEachIndexed { i, c ->
            append(i + 1).append('\n').append(time(c.startMs, ',')).append(" --> ").append(time(c.endMs, ',')).append('\n').append(c.text).append("\n\n")
        }
    }

    /** WebVTT text: '&' and '<' are escaped, except the i/b/u tags; "-->" cannot appear in cue text. */
    private fun vttText(s: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val m = Subtitles.KEPT_TAG.find(s, i)
            val stop = if (m != null) m.range.first else s.length
            sb.append(s.substring(i, stop).replace("&", "&amp;").replace("<", "&lt;").replace("-->", "--&gt;"))
            if (m == null) break
            sb.append(m.value)
            i = m.range.last + 1
        }
        return sb.toString()
    }

    fun writeVtt(doc: SubtitleDocument): String = buildString {
        append("WEBVTT\n\n")
        for (c in doc.cues) append(time(c.startMs, '.')).append(" --> ").append(time(c.endMs, '.')).append('\n').append(vttText(c.text)).append("\n\n")
    }
}
