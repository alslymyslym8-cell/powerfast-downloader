package com.powerfast.media.core.subtitle

internal object LrcSbv {
    private val STAMP = Regex("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?\\]")
    private val META = Regex("^\\[([A-Za-z#]+):(.*)\\]\\s*$")
    private val WORD_STAMP = Regex("<\\d{1,3}:\\d{1,2}(?:[.:]\\d{1,3})?>")
    private const val LAST_LINE_MS = 5000L

    fun parseLrc(text: String): SubtitleDocument {
        val meta = LinkedHashMap<String, String>()
        val starts = ArrayList<Pair<Long, String>>()
        for (raw in text.split('\n')) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            val stamps = ArrayList<Long>()
            var pos = 0
            while (true) {
                val m = STAMP.find(line, pos)
                if (m == null || m.range.first != pos) break
                val (mi, se, fr) = m.destructured
                val frac = when (fr.length) { 0 -> 0L; 1 -> fr.toLong() * 100; 2 -> fr.toLong() * 10; else -> fr.toLong() }
                stamps += mi.toLong() * 60_000 + se.toLong() * 1000 + frac
                pos = m.range.last + 1
            }
            if (stamps.isEmpty()) {
                META.matchEntire(line)?.let { meta[it.groupValues[1].lowercase()] = it.groupValues[2].trim() }
                continue
            }
            val lyric = WORD_STAMP.replace(line.substring(pos), "").trim()
            stamps.forEach { starts += it to lyric }
        }
        // [offset:+ms] moves the lyrics earlier by that many milliseconds
        val offset = meta["offset"]?.trim()?.removePrefix("+")?.toLongOrNull() ?: 0L
        val ordered = starts.map { (it.first - offset).coerceAtLeast(0) to it.second }.sortedBy { it.first }
        val cues = ArrayList<Cue>()
        for ((i, s) in ordered.withIndex()) {
            if (s.second.isEmpty()) continue // an empty line only ends the previous one
            val next = ordered.getOrNull(i + 1)?.first
            val end = if (next != null && next > s.first) next else s.first + LAST_LINE_MS
            cues += Cue(s.first, end, s.second)
        }
        return SubtitleDocument(SubtitleFormat.LRC, Subtitles.sorted(cues), meta - "offset", listOfNotNull("no timed line found".takeIf { cues.isEmpty() }))
    }

    private fun stamp(ms: Long): String {
        val cs = (ms.coerceAtLeast(0) + 5) / 10
        return "[%02d:%02d.%02d]".format(cs / 6000, cs / 100 % 60, cs % 100)
    }

    fun writeLrc(doc: SubtitleDocument): String = buildString {
        for (k in listOf("ti", "ar", "al", "by", "la")) doc.metadata[k]?.let { append('[').append(k).append(':').append(it).append("]\n") }
        doc.metadata["title"]?.takeIf { "ti" !in doc.metadata }?.let { append("[ti:").append(it).append("]\n") }
        for ((i, c) in doc.cues.withIndex()) {
            append(stamp(c.startMs)).append(Subtitles.stripAllTags(c.text).replace('\n', ' ')).append('\n')
            val next = doc.cues.getOrNull(i + 1)
            // an empty stamped line clears the lyric when there is a gap before the next one
            if (next == null || next.startMs - c.endMs > 1000) append(stamp(c.endMs)).append('\n')
        }
    }

    private val SBV_TIME = Regex("^(\\d{1,2}):(\\d{2}):(\\d{2})\\.(\\d{3}),(\\d{1,2}):(\\d{2}):(\\d{2})\\.(\\d{3})\\s*$")

    fun parseSbv(text: String): SubtitleDocument {
        val cues = ArrayList<Cue>()
        var start = -1L
        var end = -1L
        val body = ArrayList<String>()
        fun flush() { if (start >= 0) cues += Cue(start, end, Subtitles.tidy(Subtitles.keepSimpleTags(body.joinToString("\n").replace("[br]", "\n")).first)); start = -1; body.clear() }
        for (line in text.split('\n')) {
            val m = SBV_TIME.matchEntire(line.trim())
            if (m != null) {
                flush()
                val g = m.groupValues
                start = g[1].toLong() * 3_600_000 + g[2].toLong() * 60_000 + g[3].toLong() * 1000 + g[4].toLong()
                end = g[5].toLong() * 3_600_000 + g[6].toLong() * 60_000 + g[7].toLong() * 1000 + g[8].toLong()
            } else if (start >= 0) body += line
        }
        flush()
        return SubtitleDocument(SubtitleFormat.SBV, Subtitles.sorted(cues), notes = listOfNotNull("no cue found".takeIf { cues.isEmpty() }))
    }

    private fun sbvTime(ms: Long): String { val t = ms.coerceAtLeast(0); return "%d:%02d:%02d.%03d".format(t / 3_600_000, t / 60_000 % 60, t / 1000 % 60, t % 1000) }

    fun writeSbv(doc: SubtitleDocument): String = buildString {
        for (c in doc.cues) append(sbvTime(c.startMs)).append(',').append(sbvTime(c.endMs)).append('\n').append(Subtitles.stripAllTags(c.text)).append("\n\n")
    }
}
