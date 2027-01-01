package com.powerfast.core.unique

import com.powerfast.core.util.Json
import java.util.Base64
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * R18: the fingerprint of a song, in the format that AcoustID understands. Port of the algorithm of Chromaprint
 * (MIT part, Copyright (C) 2010-2016 Lukas Lalinsky), without its FFmpeg code.
 */
object SoundPrint {
    const val RATE = 11_025
    const val SECONDS = 120
    private const val FRAME = 4096
    private const val STEP = FRAME / 3
    private const val WIDEST = 16
    private val SMOOTH = doubleArrayOf(0.25, 0.75, 1.0, 0.75, 0.25)
    private val GRAY = intArrayOf(0, 1, 3, 2)

    private class C(val type: Int, val y: Int, val h: Int, val w: Int, val a: Double, val b: Double, val c: Double)

    private val RULES = arrayOf(
        C(0, 4, 3, 15, 1.98215, 2.35817, 2.63523), C(4, 4, 6, 15, -1.03809, -0.651211, -0.282167),
        C(1, 0, 4, 16, -0.298702, 0.119262, 0.558497), C(3, 8, 2, 12, -0.105439, 0.0153946, 0.135898),
        C(3, 4, 4, 8, -0.142891, 0.0258736, 0.200632), C(4, 0, 3, 5, -0.826319, -0.590612, -0.368214),
        C(1, 2, 2, 9, -0.557409, -0.233035, 0.0534525), C(2, 7, 3, 4, -0.0646826, 0.00620476, 0.0784847),
        C(2, 6, 2, 16, -0.192387, -0.029699, 0.215855), C(2, 1, 3, 2, -0.0397818, -0.00568076, 0.0292026),
        C(5, 10, 1, 15, -0.53823, -0.369934, -0.190235), C(3, 6, 2, 10, -0.124877, 0.0296483, 0.139239),
        C(2, 1, 1, 14, -0.101475, 0.0225617, 0.231971), C(3, 5, 6, 4, -0.0799915, -0.00729616, 0.063262),
        C(1, 9, 2, 12, -0.272556, 0.019424, 0.302559), C(3, 4, 2, 14, -0.164292, -0.0321188, 0.0846339),
    )

    /** Any sound as mono at [RATE]; only the first two minutes count. */
    fun prepare(pcm: ShortArray, rate: Int, channels: Int): ShortArray {
        val frames = minOf(pcm.size / channels, rate * SECONDS)
        val mono = DoubleArray(frames) { i -> var s = 0; for (c in 0 until channels) s += pcm[i * channels + c]; s.toDouble() / channels }
        if (rate == RATE) return ShortArray(frames) { mono[it].toInt().toShort() }
        val ratio = rate.toDouble() / RATE
        val cut = 0.8 * minOf(1.0, 1 / ratio)
        val half = (16 * maxOf(1.0, ratio)).toInt()
        return ShortArray((frames / ratio).toInt()) { n ->
            val at = n * ratio
            val mid = at.toInt()
            var v = 0.0; var sum = 0.0
            for (k in maxOf(0, mid - half) .. minOf(frames - 1, mid + half)) {
                val d = k - at
                val x = PI * d * cut
                val w = (if (x == 0.0) 1.0 else sin(x) / x) * (0.5 + 0.5 * cos(PI * d / (half + 1)))
                v += mono[k] * w; sum += w
            }
            (v / sum).coerceIn(-32768.0, 32767.0).toInt().toShort()
        }
    }

    fun raw(mono: ShortArray): IntArray {
        val rows = ArrayList<DoubleArray>()
        val window = DoubleArray(FRAME) { (0.54 - 0.46 * cos(2 * PI * it / (FRAME - 1))) / 32767 }
        fun index(f: Int) = Math.round(FRAME.toDouble() * f / RATE).toInt()
        val from = maxOf(1, index(28)); val to = minOf(FRAME / 2, index(3520))
        val note = IntArray(to) { i -> if (i < from) 0 else { val o = ln(i.toDouble() * RATE / FRAME / 27.5) / ln(2.0); (12 * (o - floor(o))).toInt() } }
        val re = DoubleArray(FRAME); val im = DoubleArray(FRAME)
        var p = 0
        while (p + FRAME <= mono.size) {
            for (i in 0 until FRAME) { re[i] = mono[p + i] * window[i]; im[i] = 0.0 }
            SoundCode.fft(re, im)
            val r = DoubleArray(12)
            for (i in from until to) r[note[i]] += re[i] * re[i] + im[i] * im[i]
            rows += r
            p += STEP
        }
        // Sums over time and pitch make every rule one small subtraction.
        val sums = ArrayList<DoubleArray>().apply { add(DoubleArray(13)) }
        for (i in 0..rows.size - SMOOTH.size) {
            val v = DoubleArray(12) { n -> SMOOTH.indices.sumOf { rows[i + it][n] * SMOOTH[it] } }
            val size = sqrt(v.sumOf { it * it })
            val last = sums.last()
            val next = DoubleArray(13)
            var line = 0.0
            for (n in 0 until 12) { line += if (size < 0.01) 0.0 else v[n] / size; next[n + 1] = last[n + 1] + line }
            sums += next
        }
        val count = sums.size - 1 - WIDEST + 1
        if (count <= 0) return IntArray(0)
        fun area(x1: Int, y1: Int, x2: Int, y2: Int) = sums[x2][y2] - sums[x1][y2] - sums[x2][y1] + sums[x1][y1]
        return IntArray(count) { x ->
            var bits = 0
            for (c in RULES) {
                val y = c.y; val w = c.w; val h = c.h
                val (a, b) = when (c.type) {
                    0 -> area(x, y, x + w, y + h) to 0.0
                    1 -> area(x, y + h / 2, x + w, y + h) to area(x, y, x + w, y + h / 2)
                    2 -> area(x + w / 2, y, x + w, y + h) to area(x, y, x + w / 2, y + h)
                    3 -> (area(x, y + h / 2, x + w / 2, y + h) + area(x + w / 2, y, x + w, y + h / 2)) to (area(x, y, x + w / 2, y + h / 2) + area(x + w / 2, y + h / 2, x + w, y + h))
                    4 -> area(x, y + h / 3, x + w, y + 2 * (h / 3)) to (area(x, y, x + w, y + h / 3) + area(x, y + 2 * (h / 3), x + w, y + h))
                    else -> area(x + w / 3, y, x + 2 * (w / 3), y + h) to (area(x, y, x + w / 3, y + h) + area(x + 2 * (w / 3), y, x + w, y + h))
                }
                val v = ln((1 + a) / (1 + b))
                bits = (bits shl 2) or GRAY[if (v < c.b) (if (v < c.a) 0 else 1) else if (v < c.c) 2 else 3]
            }
            bits
        }
    }

    /** The short text that the service takes. */
    fun text(raw: IntArray): String {
        val small = ArrayList<Int>(); val large = ArrayList<Int>()
        for (i in raw.indices) {
            var x = if (i == 0) raw[0] else raw[i] xor raw[i - 1]
            var bit = 1; var last = 0
            while (x != 0) { if (x and 1 != 0) { val v = bit - last; if (v >= 7) { small += 7; large += v - 7 } else small += v; last = bit }; x = x ushr 1; bit++ }
            small += 0
        }
        fun pack(l: List<Int>, width: Int): ByteArray { val o = ByteArray((l.size * width + 7) / 8); l.forEachIndexed { i, v -> for (b in 0 until width) if (v shr b and 1 != 0) { val k = i * width + b; o[k / 8] = (o[k / 8].toInt() or (1 shl k % 8)).toByte() } }; return o }
        val head = byteArrayOf(1, (raw.size shr 16).toByte(), (raw.size shr 8).toByte(), raw.size.toByte())
        return Base64.getUrlEncoder().withoutPadding().encodeToString(head + pack(small, 3) + pack(large, 5))
    }

    fun lookupForm(key: String, seconds: Int, print: String): String =
        "client=${java.net.URLEncoder.encode(key, "UTF-8")}&format=json&meta=recordings+releasegroups+compress&duration=$seconds&fingerprint=$print"

    data class Song(val title: String, val artist: String, val album: String?, val percent: Int)

    /** Best answers first. A problem reported by the service is thrown as its own words. */
    fun songs(json: String): List<Song> {
        val o = Json.parseObject(json)
        if (o["status"] != "ok") throw java.io.IOException(((o["error"] as? Map<*, *>)?.get("message") ?: "the service refused").toString())
        return (o["results"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().flatMap { r ->
            val score = ((r["score"] as? Number)?.toDouble() ?: 0.0) * 100
            (r["recordings"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().mapNotNull { x ->
                val title = x["title"] as? String ?: return@mapNotNull null
                val artist = (x["artists"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().joinToString("") { "${it["name"]}${it["joinphrase"] ?: ""}" }
                val album = (x["releasegroups"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().let { g -> g.firstOrNull { it["type"] == "Album" && it["secondarytypes"] == null } ?: g.firstOrNull() }?.get("title") as? String
                Song(title, artist, album, score.toInt())
            }
        }.distinctBy { it.title.lowercase() to it.artist.lowercase() }.sortedByDescending { it.percent }.take(5)
    }

    /** A new ID3v2.4 tag for an MP3 file, to be written in front of the sound. */
    fun id3(s: Song): ByteArray {
        fun frame(id: String, v: String): ByteArray { val b = byteArrayOf(3) + v.toByteArray(); return id.toByteArray() + sync(b.size) + byteArrayOf(0, 0) + b }
        val f = frame("TIT2", s.title) + frame("TPE1", s.artist) + (s.album?.let { frame("TALB", it) } ?: ByteArray(0))
        return "ID3".toByteArray() + byteArrayOf(4, 0, 0) + sync(f.size) + f
    }

    private fun sync(n: Int) = ByteArray(4) { (n shr (21 - 7 * it) and 127).toByte() }

    /** Length of the ID3v2 tag at the beginning of an MP3 file whose first ten bytes are [b]. */
    fun tagSize(b: ByteArray): Int = if (b.size >= 10 && b[0] == 'I'.code.toByte() && b[1] == 'D'.code.toByte() && b[2] == '3'.code.toByte()) 10 + (6..9).fold(0) { a, i -> (a shl 7) or (b[i].toInt() and 127) } + (if (b[5].toInt() and 16 != 0) 10 else 0) else 0
}
