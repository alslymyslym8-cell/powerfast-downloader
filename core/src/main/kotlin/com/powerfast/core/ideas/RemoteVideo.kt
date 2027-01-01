package com.powerfast.core.ideas

import com.powerfast.core.unique.Mp4Clip
import com.powerfast.core.unique.RangeReader
import com.powerfast.core.unique.Speech
import java.io.EOFException
import java.io.IOException

/** Many small parts of a far file with few requests: the smallest holes between them are fetched along. */
object Gather {
    /** At most [maxRequests] ranges that cover all of [wants] (sorted by place). */
    fun ranges(wants: List<Mp4Clip.Piece>, maxRequests: Int): List<Mp4Clip.Piece> {
        require(maxRequests > 0)
        if (wants.isEmpty()) return emptyList()
        val holes = (1 until wants.size).map { i -> i to (wants[i].from - (wants[i - 1].from + wants[i - 1].length)) }
        require(holes.all { it.second >= 0 }) { "parts must be sorted" }
        val keep = holes.filter { it.second > FREE_HOLE }.sortedByDescending { it.second }.take(maxRequests - 1).mapTo(HashSet()) { it.first }
        val out = ArrayList<Mp4Clip.Piece>()
        var from = wants[0].from
        for (i in 1..wants.size) if (i == wants.size || i in keep) {
            out += Mp4Clip.Piece(from, wants[i - 1].from + wants[i - 1].length - from)
            if (i < wants.size) from = wants[i].from
        }
        return out
    }

    /** Hands every wanted part to [take] in order. Returns the bytes that came over the network. */
    fun fetch(r: RangeReader, wants: List<Mp4Clip.Piece>, maxRequests: Int, shouldStop: () -> Boolean = { false }, onBytes: (Long) -> Unit = {}, take: (Int, ByteArray) -> Unit): Long {
        var k = 0
        var total = 0L
        for (g in ranges(wants, maxRequests)) {
            r.open(g.from, g.length).use { s ->
                var at = g.from
                fun read(n: Long, into: ByteArray?) {
                    val b = into ?: ByteArray(minOf(n, 64L * 1024).toInt())
                    var done = 0L
                    while (done < n) {
                        if (shouldStop()) throw IOException("stopped")
                        val x = if (into != null) s.read(b, done.toInt(), (n - done).toInt()) else s.read(b, 0, minOf(n - done, b.size.toLong()).toInt())
                        if (x < 0) throw EOFException("end of data at ${at + done}")
                        done += x; total += x
                        onBytes(total)
                    }
                    at += n
                }
                while (k < wants.size && wants[k].from + wants[k].length <= g.from + g.length) {
                    val w = wants[k]
                    if (w.from > at) read(w.from - at, null)
                    val b = ByteArray(w.length.toInt())
                    if (b.isNotEmpty()) read(w.length, b)
                    take(k++, b)
                }
            }
        }
        return total
    }

    private const val FREE_HOLE = 8L * 1024
}

/**
 * Ideas 2, 6 and 7: looks into a video on a site through its index. Single pictures, the sound alone and the
 * subtitles are fetched by their exact places; the rest of the film is never asked for.
 */
object RemoteVideo {
    /** One full picture of the film: [bytes] is what it costs. */
    data class Still(val sample: Int, val timeMs: Long, val bytes: Long)

    /** [count] pictures spread over the whole film, each the nearest full picture to its place; fewer in a short film. */
    fun stills(m: Mp4Clip.Movie, count: Int): List<Still> {
        val all = keys(m)
        // The middle of each of [count] equal parts: never the black first or last picture.
        return (0 until count).map { i -> val at = m.durationMs * (2 * i + 1) / (2 * count); all.minBy { kotlin.math.abs(it.timeMs - at) } }.distinct()
    }

    /** One full picture about every [everyMs], for slides. */
    fun slides(m: Mp4Clip.Movie, everyMs: Long): List<Still> {
        val out = ArrayList<Still>()
        for (k in keys(m)) if (out.isEmpty() || k.timeMs - out.last().timeMs >= everyMs * 9 / 10) out += k
        return out
    }

    private fun keys(m: Mp4Clip.Movie): List<Still> {
        val t = m.picture ?: throw IOException("there is no picture in this file")
        return (0 until t.count).filter { t.sync == null || t.sync[it] }.map { Still(it, (t.pts(it) * 1000 / t.timescale).coerceAtLeast(0), t.size[it]) }
            .ifEmpty { throw IOException("the film has no full pictures to show") }
    }

    /** A tiny MP4 with only this picture in it, so that any decoder can open it. */
    fun stillFile(m: Mp4Clip.Movie, s: Still): Mp4Clip.Plan = Mp4Clip.build(m, listOf(Mp4Clip.Cut(m.picture!!, s.sample, s.sample)), s.timeMs, 0)

    fun fetchStills(r: RangeReader, m: Mp4Clip.Movie, stills: List<Still>, maxRequests: Int = stills.size, shouldStop: () -> Boolean = { false }, onBytes: (Long) -> Unit = {}, take: (Still, ByteArray) -> Unit): Long {
        val plans = stills.map { it to stillFile(m, it) }.sortedBy { it.second.pieces.single().from }
        return Gather.fetch(r, plans.map { it.second.pieces.single() }, maxOf(1, maxRequests), shouldStop, onBytes) { i, b -> take(plans[i].first, plans[i].second.head + b) }
    }

    fun hasSound(m: Mp4Clip.Movie) = m.sound != null

    /** The sound track alone as an M4A file: the head, then exactly the sound's own bytes. */
    fun soundFile(m: Mp4Clip.Movie): Mp4Clip.Plan {
        val t = m.sound ?: throw IOException("there is no sound in this file")
        return Mp4Clip.build(m, listOf(Mp4Clip.Cut(t, 0, t.count - 1)), 0, 0)
    }

    // ---- lecture mode: what it costs, before anything is fetched ----

    class Lecture(val slides: List<Still>, val sound: Mp4Clip.Plan, val networkBytes: Long, val fullBytes: Long) {
        /** Not worth it when the whole film is nearly as small. */
        val worth: Boolean get() = networkBytes < fullBytes * 6 / 10
    }

    fun lecture(r: RangeReader, m: Mp4Clip.Movie, everyMs: Long): Lecture {
        val slides = slides(m, everyMs)
        val sound = soundFile(m)
        val cost = Gather.ranges(sound.pieces, SOUND_REQUESTS).sumOf { it.length } + slides.sumOf { it.bytes } + m.indexBytes
        return Lecture(slides, sound, cost, r.size)
    }

    const val SOUND_REQUESTS = 400

    /**
     * Whether a slide differs from the one before it. Both are small grey pictures of the same size. A moving speaker
     * or a mouse pointer changes few places; a new slide changes many.
     */
    fun slideChanged(before: IntArray?, now: IntArray): Boolean {
        if (before == null || before.size != now.size) return true
        return now.indices.count { kotlin.math.abs(now[it] - before[it]) > 24 } > now.size * 4 / 100
    }

    // ---- subtitles inside the file ----

    fun subtitleTracks(m: Mp4Clip.Movie): Int = m.tracks.count { it.kind == "text" || it.kind == "sbtl" }

    fun subtitles(r: RangeReader, m: Mp4Clip.Movie, track: Int = 0, maxRequests: Int = 120, shouldStop: () -> Boolean = { false }, onBytes: (Long) -> Unit = {}): List<Speech.Line> {
        val t = m.tracks.filter { it.kind == "text" || it.kind == "sbtl" }.getOrNull(track) ?: throw IOException("there are no subtitles in this file")
        // An empty line of a text track only ends the one before it.
        val order = (0 until t.count).filter { t.size[it] > 2 }.sortedBy { t.offset[it] }
        if (order.sumOf { t.size[it] } > 16L shl 20) throw IOException("the subtitles are too large")
        val lines = ArrayList<Speech.Line>()
        Gather.fetch(r, order.map { Mp4Clip.Piece(t.offset[it], t.size[it]) }, maxRequests, shouldStop, onBytes) { k, b ->
            val i = order[k]
            val n = ((b[0].toInt() and 255) shl 8) or (b[1].toInt() and 255)
            val from = t.pts(i) * 1000 / t.timescale
            val to = (if (i + 1 < t.count) t.dts[i + 1] - t.shift else t.pts(i) + 3 * t.timescale) * 1000 / t.timescale
            val raw = b.copyOfRange(2, minOf(b.size, 2 + n))
            val text = if (raw.size > 1 && raw[0] == 0xFE.toByte() && raw[1] == 0xFF.toByte()) String(raw, 2, raw.size - 2, Charsets.UTF_16BE) else String(raw, Charsets.UTF_8)
            if (text.isNotBlank()) lines += Speech.Line(text.trim(), maxOf(0, from), to)
        }
        return lines.sortedBy { it.fromMs }
    }
}

/** Idea 6: finds the minute in which something is said. */
object FindMinute {
    private val TIME = Regex("(?:(\\d{1,3}):)?(\\d{1,2}):(\\d{2})[,.](\\d{1,3})\\s*-->\\s*(?:(\\d{1,3}):)?(\\d{1,2}):(\\d{2})[,.](\\d{1,3})")

    /** SRT and WebVTT. */
    fun parse(text: String): List<Speech.Line> {
        val out = ArrayList<Speech.Line>()
        var from = -1L; var to = 0L
        val now = ArrayList<String>()
        fun end() {
            val t = now.joinToString(" ").replace(Regex("<[^>]*>|\\{\\\\[^}]*\\}"), "").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">").replace("&nbsp;", " ").trim()
            if (from >= 0 && t.isNotEmpty()) out += Speech.Line(t, from, to)
            from = -1; now.clear()
        }
        for (raw in text.removePrefix("\uFEFF").lineSequence()) {
            val l = raw.trim()
            val m = TIME.find(l)
            if (m != null) {
                // The number of the next line, when no empty line came before it.
                if (from >= 0 && now.lastOrNull()?.all { it.isDigit() } == true) now.removeAt(now.size - 1)
                end()
                fun ms(k: Int): Long { val g = m.groupValues; return (((g[k].toLongOrNull() ?: 0) * 60 + g[k + 1].toLong()) * 60 + g[k + 2].toLong()) * 1000 + g[k + 3].padEnd(3, '0').toLong() }
                from = ms(1); to = ms(5)
            } else if (l.isEmpty()) end() else if (from >= 0) now += l
        }
        end()
        return out.sortedBy { it.fromMs }
    }

    /** Lines in which [phrase] is said, also when it runs over into the next line. */
    fun find(lines: List<Speech.Line>, phrase: String): List<Speech.Line> {
        val words = lines.flatMap { l -> l.text.split(Regex("\\s+")).filter { Speech.fold(it).isNotEmpty() }.map { Speech.Word(it, l.fromMs, l.toMs) } }
        return Speech.find(words, phrase).distinctBy { it.fromMs }
    }

    /** From a few seconds before the words to a good while after them. */
    fun window(l: Speech.Line, durationMs: Long, beforeMs: Long = 10_000, afterMs: Long = 50_000): LongRange =
        maxOf(0, l.fromMs - beforeMs)..minOf(maxOf(durationMs, l.toMs), l.toMs + afterMs)

    /** Where sites usually keep the subtitles of a video file. */
    fun guesses(videoUrl: String, languages: List<String>): List<String> {
        val query = videoUrl.indexOf('?').let { if (it < 0) "" else videoUrl.substring(it) }
        val path = videoUrl.substringBefore('#').substringBefore('?')
        val dot = path.lastIndexOf('.').takeIf { it > path.lastIndexOf('/') } ?: return emptyList()
        val base = path.substring(0, dot)
        return (listOf("") + languages.distinct().map { ".$it" }).flatMap { l -> listOf("$base$l.srt$query", "$base$l.vtt$query") }
    }
}
