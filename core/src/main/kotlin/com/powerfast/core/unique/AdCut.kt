package com.powerfast.core.unique

import java.io.IOException
import java.util.zip.CRC32

/**
 * X11: adverts that a podcast server inserts are different in every copy of an episode. Two MP3 copies are compared
 * frame by frame; what both contain is the episode. Nothing is decoded, so the sound is not changed.
 */
object AdCut {
    class Frame(val at: Int, val size: Int, val ms: Double, val hash: Long)
    class Cut(val fromMs: Long, val toMs: Long)
    class Result(val keep: List<Frame>, val cuts: List<Cut>, val totalMs: Long)

    private const val RUN = 30
    private val RATE1 = intArrayOf(0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320)
    private val RATE2 = intArrayOf(0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160)
    private val HZ = intArrayOf(44100, 48000, 32000)

    /** Size and length in ms of the layer 3 frame at [p], or null. */
    private fun head(b: ByteArray, p: Int): Pair<Int, Double>? {
        if (p + 4 > b.size || b[p].toInt() and 255 != 0xFF || b[p + 1].toInt() and 0xE0 != 0xE0) return null
        val v = b[p + 1].toInt() shr 3 and 3
        if (v == 1 || b[p + 1].toInt() shr 1 and 3 != 1) return null
        val br = b[p + 2].toInt() shr 4 and 15
        val sr = b[p + 2].toInt() shr 2 and 3
        if (br == 0 || br == 15 || sr == 3) return null
        val hz = HZ[sr] shr (when (v) { 3 -> 0; 2 -> 1; else -> 2 })
        val samples = if (v == 3) 1152 else 576
        val size = samples / 8 * (if (v == 3) RATE1 else RATE2)[br] * 1000 / hz + (b[p + 2].toInt() shr 1 and 1)
        return size to samples * 1000.0 / hz
    }

    fun frames(b: ByteArray): List<Frame> {
        var p = 0
        if (b.size > 10 && b[0] == 'I'.code.toByte() && b[1] == 'D'.code.toByte() && b[2] == '3'.code.toByte()) p = 10 + (6..9).fold(0) { a, i -> (a shl 7) or (b[i].toInt() and 127) }
        val out = ArrayList<Frame>()
        while (p + 4 < b.size) {
            val h = head(b, p)
            // The next frame must follow too; a single match can be chance.
            if (h == null || (p + h.first + 4 < b.size && head(b, p + h.first) == null && out.isEmpty())) { p++; continue }
            if (p + h.first > b.size) break
            val info = out.isEmpty() && String(b, p, minOf(h.first, 200), Charsets.ISO_8859_1).let { "Xing" in it || "Info" in it || "VBRI" in it }
            if (!info) out += Frame(p, h.first, h.second, CRC32().apply { update(b, p, h.first) }.value shl 16 or h.first.toLong())
            p += h.first
        }
        return out
    }

    fun compare(a: List<Frame>, b: List<Frame>): Result {
        if (a.size < RUN || b.size < RUN) throw IOException("this is not an MP3 episode")
        val at = HashMap<Long, MutableList<Int>>()
        b.forEachIndexed { i, f -> at.getOrPut(f.hash) { ArrayList(1) }.let { if (it.size < 50) it += i } }
        fun run(i: Int, j: Int): Boolean {
            if (i + RUN > a.size || j + RUN > b.size) return false
            val seen = HashSet<Long>()
            for (k in 0 until RUN) { if (a[i + k].hash != b[j + k].hash) return false; seen += a[i + k].hash }
            return seen.size > RUN / 3 // silence repeats one frame and proves nothing
        }
        val keep = ArrayList<Frame>(a.size)
        val cuts = ArrayList<Cut>()
        var i = 0; var j = 0
        var ms = 0.0; var cutFrom = -1.0
        while (i < a.size) {
            if (cutFrom < 0 && j < b.size && a[i].hash == b[j].hash && (i > 0 || run(0, 0))) { keep += a[i]; ms += a[i].ms; i++; j++; continue }
            val next = at[a[i].hash]?.firstOrNull { it >= j && run(i, it) }
            if (next != null) {
                if (cutFrom >= 0) cuts += Cut(cutFrom.toLong(), ms.toLong())
                cutFrom = -1.0
                j = next
                keep += a[i]; ms += a[i].ms; i++; j++
            } else {
                if (cutFrom < 0) cutFrom = ms
                ms += a[i].ms; i++
            }
        }
        if (cutFrom >= 0) cuts += Cut(cutFrom.toLong(), ms.toLong())
        if (keep.size < a.size / 2) throw IOException("the two copies are different throughout, so adverts cannot be told apart")
        return Result(keep, cuts.filter { it.toMs - it.fromMs >= 1000 }, ms.toLong())
    }
}
