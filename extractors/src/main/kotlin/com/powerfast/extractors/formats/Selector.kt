package com.powerfast.extractors.formats

import com.powerfast.extractors.FormatKind
import com.powerfast.extractors.MediaFormat

class SelectorException(message: String) : Exception(message)

/** The formats one alternative selected: one muxed file, or a video and an audio to merge, or several files. */
data class Selected(val formats: List<MediaFormat>) {
    val needsMerge: Boolean get() = formats.size > 1
}

/**
 * Format selection expressions (B-0298), a subset of the well-known syntax:
 *
 *   expr     := alt ('/' alt)*            first alternative that matches wins
 *   alt      := term ('+' term)*          all terms must match; results are merged
 *   term     := name filter*              name: b best, w worst, bv bestvideo, ba bestaudio, wv, wa,
 *                                         "bv*" (video, may carry audio), all, or a literal format id
 *   filter   := '[' key op value ']'      keys: height width fps br size ext vcodec acodec lang kind
 *                                         ops: = != < <= > >= ^= (starts with) *= (contains)
 *
 * "Best" means first in the order given by [FormatSort]. A filter on a missing value fails unless the
 * operator is followed by '?', e.g. [height<=?720].
 */
object FormatSelector {
    fun select(expression: String, formats: List<MediaFormat>, sort: FormatSort = FormatSort.parse(FormatSort.DEFAULT)): Selected? {
        val sorted = sort.sort(formats)
        for (alt in splitTop(expression.trim(), '/')) {
            val picked = ArrayList<MediaFormat>()
            var ok = true
            for (term in splitTop(alt, '+')) {
                val r = term(term.trim(), sorted)
                if (r.isEmpty()) { ok = false; break }
                picked += r
            }
            if (ok && picked.isNotEmpty()) return Selected(picked.distinctBy { it.id })
        }
        return null
    }

    /** All alternatives that would match, for "check formats before download" (B-0302). */
    fun candidates(expression: String, formats: List<MediaFormat>, sort: FormatSort = FormatSort.parse(FormatSort.DEFAULT)): List<Selected> =
        splitTop(expression.trim(), '/').mapNotNull { select(it, formats, sort) }

    private fun splitTop(s: String, sep: Char): List<String> {
        val out = ArrayList<String>(); var depth = 0; var start = 0
        for ((i, c) in s.withIndex()) {
            if (c == '[') depth++ else if (c == ']') depth-- else if (c == sep && depth == 0) { out += s.substring(start, i); start = i + 1 }
        }
        if (depth != 0) throw SelectorException("unbalanced [ ]")
        out += s.substring(start)
        if (out.any { it.isBlank() }) throw SelectorException("empty alternative in '$s'")
        return out
    }

    private val FILTER = Regex("\\[\\s*([a-z]+)\\s*(<=|>=|!=|\\^=|\\*=|=|<|>)(\\?)?\\s*([^\\]]{1,60})\\]")

    private fun term(t: String, sorted: List<MediaFormat>): List<MediaFormat> {
        val nameEnd = t.indexOf('[').let { if (it < 0) t.length else it }
        val name = t.substring(0, nameEnd).trim()
        var rest = t.substring(nameEnd)
        var pool = sorted
        while (rest.isNotEmpty()) {
            val m = FILTER.matchAt(rest, 0) ?: throw SelectorException("bad filter in '$t'")
            val (key, op, lenient, value) = m.destructured
            pool = pool.filter { filter(it, key, op, lenient.isNotEmpty(), value.trim()) }
            rest = rest.substring(m.range.last + 1).trim()
        }
        val video = pool.filter { it.kind == FormatKind.VIDEO }
        val audio = pool.filter { it.kind == FormatKind.AUDIO }
        val muxed = pool.filter { it.kind == FormatKind.MUXED || it.kind == FormatKind.MANIFEST_HLS || it.kind == FormatKind.MANIFEST_DASH }
        return when (name) {
            "b", "best" -> listOfNotNull(muxed.firstOrNull())
            "w", "worst" -> listOfNotNull(muxed.lastOrNull())
            "bv", "bestvideo" -> listOfNotNull(video.firstOrNull())
            "wv", "worstvideo" -> listOfNotNull(video.lastOrNull())
            "bv*" -> listOfNotNull(pool.firstOrNull { it.kind == FormatKind.VIDEO || it in muxed })
            "wv*" -> listOfNotNull(pool.lastOrNull { it.kind == FormatKind.VIDEO || it in muxed })
            "ba", "bestaudio" -> listOfNotNull(audio.firstOrNull())
            "wa", "worstaudio" -> listOfNotNull(audio.lastOrNull())
            "all" -> pool
            "" -> throw SelectorException("missing format name in '$t'")
            else -> pool.filter { it.id == name }
        }
    }

    private fun filter(f: MediaFormat, key: String, op: String, lenient: Boolean, value: String): Boolean {
        val num: Double? = when (key) {
            "height" -> f.height?.toDouble(); "width" -> f.width?.toDouble(); "fps" -> f.fps
            "br", "tbr" -> f.bitrateKbps?.toDouble(); "size", "filesize" -> f.sizeBytes?.toDouble()
            else -> null
        }
        if (key in setOf("height", "width", "fps", "br", "tbr", "size", "filesize")) {
            val v = parseNumber(value) ?: throw SelectorException("'$value' is not a number")
            val x = num ?: return lenient
            return when (op) { "=" -> x == v; "!=" -> x != v; "<" -> x < v; "<=" -> x <= v; ">" -> x > v; ">=" -> x >= v; else -> throw SelectorException("operator $op needs text") }
        }
        val s: String? = when (key) {
            "ext" -> f.ext; "vcodec" -> f.vcodec; "acodec" -> f.acodec; "lang", "language" -> f.language
            "kind" -> f.kind.name.lowercase(); "id", "format_id" -> f.id; "note" -> f.note
            else -> throw SelectorException("unknown filter key '$key'")
        }
        val x = s?.lowercase() ?: return lenient || op == "!="
        val v = value.lowercase().trim('"', '\'')
        return when (op) {
            "=" -> if (key == "lang" || key == "language") FormatFilter.langMatches(x, v) else x == v
            "!=" -> x != v; "^=" -> x.startsWith(v); "*=" -> x.contains(v)
            else -> throw SelectorException("operator $op needs a number")
        }
    }

    private fun parseNumber(v: String): Double? {
        val t = v.trim().lowercase()
        val mult = when { t.endsWith("k") -> 1e3; t.endsWith("m") -> 1e6; t.endsWith("g") -> 1e9; else -> 1.0 }
        return (if (mult == 1.0) t else t.dropLast(1)).toDoubleOrNull()?.times(mult)
    }
}

/** Variants offered per media link (B-0314) and the one-tap shortcuts (B-0306): what each would download. */
object Variants {
    data class Variant(val preset: Preset, val selected: Selected, val label: String, val totalBytes: Long?)

    fun of(formats: List<MediaFormat>, support: DeviceSupport? = null): List<Variant> {
        val usable = if (support == null) formats else formats.filter { support.supports(it) }
        return Preset.entries.mapNotNull { p ->
            val s = try { FormatSelector.select(p.expression, usable, FormatSort.parse(p.sort)) } catch (e: SelectorException) { null } ?: return@mapNotNull null
            if (p == Preset.AUDIO_ONLY && s.formats.none { it.kind == FormatKind.AUDIO }) return@mapNotNull null
            if (p == Preset.VIDEO_ONLY_MUTE && s.formats.none { it.kind == FormatKind.VIDEO }) return@mapNotNull null
            val v = s.formats.firstOrNull { it.hasVideo }
            val label = listOfNotNull(v?.let { CodecInfo.resolutionLabel(it.width, it.height) }, s.formats.joinToString("+") { it.ext ?: "?" }).joinToString(" ")
            Variant(p, s, label, if (s.formats.all { it.sizeBytes != null }) s.formats.sumOf { it.sizeBytes!! } else null)
        }.distinctBy { it.selected.formats.map { f -> f.id } to (it.preset == Preset.AUDIO_ONLY) }
    }
}
