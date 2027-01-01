package com.powerfast.media.core.subtitle

import kotlin.math.roundToLong

/** MicroDVD (frame-based) and SAMI (HTML-like, millisecond `Start` attributes) readers. */
internal object FrameAndSami {
    private val MDVD = Regex("^\\{(\\d+)\\}\\{(\\d*)\\}(.*)$")
    private val MDVD_STYLE = Regex("\\{([a-zA-Z]):([^}]*)\\}")

    /**
     * `{start}{end}text`, `|` separates lines, `{y:i}` / `{y:b}` / `{y:u}` style a line. A first
     * line `{1}{1}23.976` states the frame rate. Without one, [fallbackFps] or 23.976 is used and the
     * result says so, because the timing is then a guess.
     */
    fun parseMicroDvd(text: String, fallbackFps: Double?): SubtitleDocument {
        val lines = text.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
        var fps: Double? = null
        val raw = ArrayList<Triple<Long, Long?, String>>()
        var bad = 0
        var styled = false
        for ((i, line) in lines.withIndex()) {
            val m = MDVD.matchEntire(line)
            if (m == null) { bad++; continue }
            val start = m.groupValues[1].toLong()
            val end = m.groupValues[2].toLongOrNull()
            val body = m.groupValues[3]
            if (i == 0 && start <= 1 && (end ?: 0) <= 1) {
                val stated = body.trim().replace(',', '.').toDoubleOrNull()
                if (stated != null && stated in 1.0..300.0) { fps = stated; continue }
            }
            raw += Triple(start, end, body)
        }
        val notes = ArrayList<String>()
        val rate = fps ?: fallbackFps?.takeIf { it > 0 } ?: 23.976.also { notes += "the file states no frame rate: 23.976 fps was assumed; pass the video's frame rate if the timing is off" }
        val cues = raw.mapIndexedNotNull { i, (startF, endF, body) ->
            val start = (startF * 1000 / rate).roundToLong()
            // an empty end frame lasts until the next cue, at most 5 s
            val end = endF?.let { (it * 1000 / rate).roundToLong() } ?: raw.getOrNull(i + 1)?.let { minOf((it.first * 1000 / rate).roundToLong(), start + 5000) } ?: (start + 5000)
            val text = body.split('|').joinToString("\n") { part ->
                var t = part
                var open = ""
                var close = ""
                MDVD_STYLE.findAll(part).forEach { s ->
                    if (s.groupValues[1].lowercase() == "y") {
                        val v = s.groupValues[2].lowercase()
                        if ('i' in v) { open += "<i>"; close = "</i>$close" }
                        if ('b' in v) { open += "<b>"; close = "</b>$close" }
                        if ('u' in v) { open += "<u>"; close = "</u>$close" }
                    } else styled = true
                }
                t = MDVD_STYLE.replace(t, "").trim()
                if (t.startsWith("/")) { t = t.removePrefix("/").trim(); open = "<i>$open"; close = "$close</i>" }
                if (t.isEmpty()) "" else open + t + close
            }
            Cue(start, end, Subtitles.tidy(text))
        }
        if (styled) notes += "colour, font and position codes were dropped"
        if (bad > 0) notes += "$bad line(s) that are not MicroDVD were skipped"
        if (cues.isEmpty()) notes += "no cue found"
        return SubtitleDocument(SubtitleFormat.MICRODVD, Subtitles.sorted(cues), mapOf("frameRate" to rate.toString()), notes)
    }

    private val SYNC = Regex("<sync\\b([^>]*)>", RegexOption.IGNORE_CASE)
    private val START = Regex("start\\s*=\\s*[\"']?(\\d+)", RegexOption.IGNORE_CASE)
    private val P_CLASS = Regex("<p\\b[^>]*class\\s*=\\s*[\"']?([\\w-]+)", RegexOption.IGNORE_CASE)
    private val BR = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)
    private val LANG_CLASS = Regex("\\.([\\w-]+)\\s*\\{[^}]*lang\\s*:\\s*([\\w-]+)", RegexOption.IGNORE_CASE)

    /**
     * SAMI: each `<SYNC Start=ms>` starts a cue that ends at the next SYNC; a SYNC holding only
     * `&nbsp;` clears the screen. With several language classes, the first class is kept and the
     * others are listed in the notes (a cue list has one language).
     */
    fun parseSami(text: String): SubtitleDocument {
        val meta = LinkedHashMap<String, String>()
        val langs = LANG_CLASS.findAll(text).map { it.groupValues[1].lowercase() to it.groupValues[2] }.toList()
        Regex("<title>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(text)?.groupValues?.get(1)?.trim()?.takeIf { it.isNotEmpty() }?.let { meta["title"] = it }
        val syncs = SYNC.findAll(text).toList()
        val blocks = ArrayList<Pair<Long, List<Pair<String?, String>>>>()
        for ((i, s) in syncs.withIndex()) {
            val start = START.find(s.groupValues[1])?.groupValues?.get(1)?.toLongOrNull() ?: continue
            val bodyEnd = syncs.getOrNull(i + 1)?.range?.first ?: text.lastIndexOf("</body", ignoreCase = true).takeIf { it > s.range.last } ?: text.length
            val body = text.substring(s.range.last + 1, bodyEnd)
            // split by <P>; each paragraph may carry a language class
            val parts = ArrayList<Pair<String?, String>>()
            val ps = Regex("<p\\b[^>]*>", RegexOption.IGNORE_CASE).findAll(body).toList()
            if (ps.isEmpty()) parts += null to body else for ((k, p) in ps.withIndex()) {
                val cls = P_CLASS.find(p.value)?.groupValues?.get(1)?.lowercase()
                parts += cls to body.substring(p.range.last + 1, ps.getOrNull(k + 1)?.range?.first ?: body.length)
            }
            blocks += start to parts
        }
        val classes = blocks.flatMap { b -> b.second.mapNotNull { it.first } }.distinct()
        val keep = classes.firstOrNull()
        val notes = ArrayList<String>()
        if (classes.size > 1) notes += "several language classes (${classes.joinToString()}); only '$keep' was kept"
        langs.firstOrNull { it.first == keep }?.let { meta["language"] = it.second }
        val ordered = blocks.sortedBy { it.first }
        val cues = ArrayList<Cue>()
        for ((i, b) in ordered.withIndex()) {
            val html = b.second.filter { keep == null || it.first == null || it.first == keep }.joinToString("\n") { it.second }
            val withBreaks = BR.replace(html.replace(Regex("\\s+"), " "), "\n")
            val (simple, _) = Subtitles.keepSimpleTags(Regex("</?(p|sync|body|sami)\\b[^>]*>", RegexOption.IGNORE_CASE).replace(withBreaks, ""))
            val t = Subtitles.tidy(Subtitles.decodeEntities(simple).replace('\u00A0', ' '))
            if (t.isEmpty()) continue
            val next = ordered.getOrNull(i + 1)?.first
            cues += Cue(b.first, if (next != null && next > b.first) next else b.first + 5000, t)
        }
        if (cues.isEmpty()) notes += "no cue found"
        return SubtitleDocument(SubtitleFormat.SAMI, Subtitles.sorted(cues), meta, notes)
    }
}
