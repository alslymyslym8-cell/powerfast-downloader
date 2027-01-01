package com.powerfast.core.unique

import com.google.zxing.common.reedsolomon.GenericGF
import com.google.zxing.common.reedsolomon.ReedSolomonDecoder
import com.google.zxing.common.reedsolomon.ReedSolomonEncoder
import com.google.zxing.common.reedsolomon.ReedSolomonException
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * X13: up to 200 bytes as a short sound between two phones. Three bytes at a time are six tones out of 96 pitches;
 * error correction repairs about a tenth of the bytes, and a checksum refuses everything else.
 */
object SoundCode {
    const val RATE = 44_100
    private const val FFT = 2048
    private const val SYMBOL = 4096
    private const val HOP = 512
    private const val FIRST = 90 // 90 * 21.5 Hz = 1.9 kHz
    private const val GROUPS = 6
    private const val MAX = 200
    private val MARK = intArrayOf(0, 15, 0, 15, 0, 15)
    private val MARK2 = intArrayOf(15, 0, 15, 0, 15, 0)

    private fun parity(n: Int) = (n / 5).coerceIn(6, 40) and 1.inv()

    /** [length, length xor 0xA5, ~length] then data + crc16 + parity. */
    private fun frame(data: ByteArray): ByteArray {
        require(data.size in 1..MAX)
        val body = data + crc(data)
        val p = parity(body.size)
        val v = IntArray(body.size + p) { if (it < body.size) body[it].toInt() and 255 else 0 }
        ReedSolomonEncoder(GenericGF.QR_CODE_FIELD_256).encode(v, p)
        val n = data.size
        return byteArrayOf(n.toByte(), (n xor 0xA5).toByte(), n.inv().toByte()) + v.map { it.toByte() }
    }

    fun encode(data: ByteArray): ShortArray {
        val f = frame(data).let { it.copyOf((it.size + 2) / 3 * 3) }
        val symbols = listOf(MARK, MARK2, MARK, MARK2) + f.toList().chunked(3).map { c -> IntArray(GROUPS) { g -> val b = c[g / 2].toInt() and 255; if (g % 2 == 0) b shr 4 else b and 15 } }
        val quiet = RATE / 5
        val out = ShortArray(quiet * 2 + symbols.size * SYMBOL)
        symbols.forEachIndexed { s, t ->
            for (i in 0 until SYMBOL) {
                var v = 0.0
                for (g in 0 until GROUPS) v += sin(2 * PI * (FIRST + g * 16 + t[g]) * i / FFT + g * 1.3)
                val edge = minOf(1.0, minOf(i, SYMBOL - 1 - i) / 256.0)
                out[quiet + s * SYMBOL + i] = (v / GROUPS * edge * 30_000).toInt().toShort()
            }
        }
        return out
    }

    /** Feed microphone samples; [onData] gets each message once. */
    class Listener(private val onData: (ByteArray) -> Unit) {
        private val buf = ShortArray(RATE * 2)
        private var fill = 0
        private val tones = ArrayList<IntArray?>()
        private var base = 0L // number of hops dropped from [tones]
        private var skipTo = 0L

        fun feed(samples: ShortArray, count: Int = samples.size) {
            var at = 0
            while (at < count) {
                val n = minOf(count - at, buf.size - fill)
                samples.copyInto(buf, fill, at, at + n)
                fill += n; at += n
                var p = 0
                while (p + FFT <= fill) { tones += read(buf, p); p += HOP }
                buf.copyInto(buf, 0, p, fill)
                fill -= p
                scan()
            }
        }

        private fun scan() {
            val step = SYMBOL / HOP
            var i = maxOf(0L, skipTo - base).toInt()
            while (i + step * 7 <= tones.size) {
                // The start: two different marks, twice. The middle of each symbol is read, where no edge disturbs it.
                if (near(i, MARK) && near(i + step, MARK2) && near(i + 2 * step, MARK) && near(i + 3 * step, MARK2)) {
                    // Try the nearby offsets too and keep the first that passes the checksum.
                    for (d in intArrayOf(1, 2, 0, 3)) when (val r = message(i + d + 4 * step, step)) {
                        is ByteArray -> { onData(r); skipTo = base + i + d + 4 * step; i = tones.size; break }
                        WAIT -> { trim(i); return }
                    }
                }
                i++
            }
            trim(minOf(i, maxOf(0, tones.size - step * 7)))
        }

        private fun trim(i: Int) { if (i > 64) { tones.subList(0, i).clear(); base += i } }

        private fun near(i: Int, mark: IntArray): Boolean { val t = tones[i] ?: return false; return mark.indices.count { kotlin.math.abs(t[it] - mark[it]) <= 0 } >= 5 }

        private fun message(at: Int, step: Int): Any? {
            fun bytes(s: Int): IntArray? { val t = tones.getOrNull(at + s * step) ?: return null; return IntArray(3) { (t[it * 2] shl 4) or t[it * 2 + 1] } }
            if (at >= tones.size) return WAIT
            val h = bytes(0) ?: return null
            val n = listOf(h[0], h[1] xor 0xA5, h[2].inv() and 255).groupingBy { it }.eachCount().maxByOrNull { it.value }?.takeIf { it.value >= 2 }?.key ?: return null
            if (n !in 1..MAX) return null
            val total = n + 2 + parity(n + 2)
            val symbols = (total + 2) / 3
            if (at + symbols * step >= tones.size) return WAIT
            val v = IntArray(symbols * 3)
            for (s in 0 until symbols) bytes(s + 1)?.copyInto(v, s * 3)
            val block = v.copyOf(total)
            try { ReedSolomonDecoder(GenericGF.QR_CODE_FIELD_256).decode(block, parity(n + 2)) } catch (e: ReedSolomonException) { return null }
            val d = ByteArray(n) { block[it].toByte() }
            val c = crc(d)
            return if (c[0] == block[n].toByte() && c[1] == block[n + 1].toByte()) d else null
        }
    }

    private val WAIT = Any()

    /** The loudest pitch of each group, or null when there is no clear sound. */
    private fun read(b: ShortArray, at: Int): IntArray? {
        val re = DoubleArray(FFT); val im = DoubleArray(FFT)
        for (i in 0 until FFT) re[i] = b[at + i] * (0.5 - 0.5 * cos(2 * PI * i / FFT))
        fft(re, im)
        var all = 0.0; var top = 0.0
        val out = IntArray(GROUPS) { g ->
            var best = 0; var power = -1.0
            for (k in 0 until 16) { val x = FIRST + g * 16 + k; val p = re[x] * re[x] + im[x] * im[x]; all += p; if (p > power) { power = p; best = k } }
            top += power
            best
        }
        return if (top > all * 0.25 && top > 1e6) out else null
    }

    internal fun fft(re: DoubleArray, im: DoubleArray) {
        val n = re.size
        var j = 0
        for (i in 1 until n) { var bit = n shr 1; while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }; j = j or bit; if (i < j) { val t = re[i]; re[i] = re[j]; re[j] = t; val u = im[i]; im[i] = im[j]; im[j] = u } }
        var len = 2
        while (len <= n) {
            val a = -2 * PI / len; val half = len / 2
            for (k in 0 until half) {
                val c = cos(a * k); val s = sin(a * k)
                var i = k
                while (i < n) { val x = re[i + half] * c - im[i + half] * s; val y = re[i + half] * s + im[i + half] * c; re[i + half] = re[i] - x; im[i + half] = im[i] - y; re[i] += x; im[i] += y; i += len }
            }
            len *= 2
        }
    }

    private fun crc(b: ByteArray): ByteArray { var c = 0xFFFF; for (x in b) { c = c xor ((x.toInt() and 255) shl 8); repeat(8) { c = if (c and 0x8000 != 0) (c shl 1) xor 0x1021 else c shl 1 }; c = c and 0xFFFF }; return byteArrayOf((c shr 8).toByte(), c.toByte()) }
}
