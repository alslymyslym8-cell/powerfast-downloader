package com.powerfast.extractors.subtitles

import com.powerfast.extractors.SubtitleTrack
import com.powerfast.extractors.formats.FormatFilter

data class Cue(val startMs: Long, val endMs: Long, val text: String)

class SubtitleException(message: String) : Exception(message)

/** SubRip and WebVTT reading and writing, and conversion between them (B-0353). */
object SubtitleConverter {
    private val TIME = Regex("(?:(\\d{1,3}):)?(\\d{1,2}):(\\d{2})[.,](\\d{1,3})")
    private val TAG = Regex("</?(?:c|v|lang|ruby|rt)(?:[ .][^>]*)?>|<\\d{2}:\\d{2}(?::\\d{2})?\\.\\d{3}>")

    private fun ms(m: MatchResult): Long {
        val (h, mi, s, f) = m.destructured
        return (h.toLongOrNull() ?: 0) * 3_600_000 + mi.toLong() * 60_000 + s.toLong() * 1000 + f.padEnd(3, '0').toLong()
    }

    fun detect(text: String): String? {
        val t = text.trimStart('\uFEFF', ' ', '\n', '\r')
        return when {
            t.startsWith("WEBVTT") -> "vtt"
            Regex("^\\d+\\s*\\r?\\n\\d{1,2}:\\d{2}:\\d{2},\\d{1,3} -->").containsMatchIn(t) || Regex("^\\d{1,2}:\\d{2}:\\d{2},\\d{1,3} -->").containsMatchIn(t) -> "srt"
            else -> null
        }
    }

    fun parse(text: String): List<Cue> {
        val format = detect(text) ?: throw SubtitleException("not SubRip or WebVTT")
        val blocks = text.replace("\r\n", "\n").replace('\r', '\n').trimStart('\uFEFF').split(Regex("\n{2,}"))
        val cues = ArrayList<Cue>()
        for (b in blocks) {
            val lines = b.trim('\n').split('\n')
            val ti = lines.indexOfFirst { it.contains("-->") }
            if (ti < 0) continue
            if (format == "vtt" && lines[0].startsWith("NOTE")) continue
            val times = TIME.findAll(lines[ti]).toList()
            if (times.size < 2) continue
            val body = lines.drop(ti + 1).joinToString("\n").let { if (format == "vtt") TAG.replace(it, "") else it }.trim()
            if (body.isEmpty()) continue
            val start = ms(times[0]); val end = ms(times[1])
            if (end < start) continue
            cues += Cue(start, end, body)
        }
        return cues
    }

    private fun stamp(ms: Long, sep: Char): String = "%02d:%02d:%02d%c%03d".format(ms / 3_600_000, ms / 60_000 % 60, ms / 1000 % 60, sep, ms % 1000)

    fun toSrt(cues: List<Cue>): String = cues.mapIndexed { i, c -> "${i + 1}\n${stamp(c.startMs, ',')} --> ${stamp(c.endMs, ',')}\n${c.text}\n" }.joinToString("\n")
    fun toVtt(cues: List<Cue>): String = "WEBVTT\n\n" + cues.joinToString("\n") { c -> "${stamp(c.startMs, '.')} --> ${stamp(c.endMs, '.')}\n${c.text.replace("-->", "->")}\n" }

    fun convert(text: String, to: String): String {
        val cues = parse(text)
        return when (to.lowercase()) { "srt" -> toSrt(cues); "vtt" -> toVtt(cues); else -> throw SubtitleException("unsupported target '$to'") }
    }

    /** Shifts and drops cues for a cut plan (used when segments are removed, B-0421). */
    fun shift(cues: List<Cue>, keep: List<Pair<Long, Long>>): List<Cue> {
        val out = ArrayList<Cue>()
        var offset = 0L
        for ((ks, ke) in keep) {
            for (c in cues) {
                val s = maxOf(c.startMs, ks); val e = minOf(c.endMs, ke)
                if (e > s) out += Cue(s - ks + offset, e - ks + offset, c.text)
            }
            offset += ke - ks
        }
        return out
    }
}

/** Picks subtitle tracks for a language list (B-0350): manual tracks before automatic ones, list order kept. */
object SubtitleSelector {
    fun select(tracks: List<SubtitleTrack>, languages: List<String>, allowAutomatic: Boolean = true, preferFormats: List<String> = listOf("vtt", "srt")): List<SubtitleTrack> {
        if (languages.any { it == "all" || it == "*" }) return tracks.filter { allowAutomatic || !it.automatic }
        return languages.mapNotNull { lang ->
            tracks.filter { it.language != null && FormatFilter.langMatches(it.language, lang) && (allowAutomatic || !it.automatic) }
                .sortedWith(compareBy<SubtitleTrack> { it.automatic }.thenBy { t -> preferFormats.indexOf(t.format?.lowercase()).let { if (it < 0) 99 else it } })
                .firstOrNull()
        }.distinctBy { it.url }
    }

    fun languages(tracks: List<SubtitleTrack>): List<String> = tracks.mapNotNull { it.language }.distinct()
}
