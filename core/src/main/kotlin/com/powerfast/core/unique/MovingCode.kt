package com.powerfast.core.unique

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.NotFoundException
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.IOException
import java.util.zip.CRC32

/** QR codes as plain pictures of true and false. */
object Qr {
    class Code(val size: Int, private val bits: BooleanArray) { fun dark(x: Int, y: Int) = bits[y * size + x] }

    fun make(text: String): Code = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.L, EncodeHintType.MARGIN to 2, EncodeHintType.CHARACTER_SET to "ISO-8859-1"))
        .let { m -> Code(m.width, BooleanArray(m.width * m.height) { m[it % m.width, it / m.width] }) }

    /** Reads a code from the brightness plane of a camera picture. */
    fun readLuma(y: ByteArray, stride: Int, width: Int, height: Int): String? = read(com.google.zxing.PlanarYUVLuminanceSource(y, stride, height, 0, 0, width, height, false))

    internal fun read(source: LuminanceSource): String? = try {
        QRCodeReader().decode(BinaryBitmap(HybridBinarizer(source)), mapOf(DecodeHintType.TRY_HARDER to true, DecodeHintType.CHARACTER_SET to "ISO-8859-1")).text
    } catch (e: NotFoundException) { null } catch (e: ReaderException) { null }
}

/**
 * R19: a file as an endless row of QR codes. Every code after the first round is a mix of many parts, so it does not
 * matter which pictures the camera misses: about as many codes as the file has parts are enough.
 */
object MovingCode {
    const val PART = 600
    const val MAX_SIZE = 1 shl 20
    private const val MAGIC = "PFQ1"

    class Sender(name: String, private val file: ByteArray) {
        private val head = name.toByteArray().let { if (it.size > 120) name.take(40).toByteArray() else it }
        // The name travels inside the data.
        private val data = byteArrayOf(head.size.toByte()) + head + file
        private val crc = CRC32().apply { update(data) }.value
        val parts = (data.size + PART - 1) / PART

        init { require(file.size in 1..MAX_SIZE) { "only files up to 1 MB" } }

        /** The code number [n], from 0 without an end. */
        fun code(n: Int): String {
            val b = ByteArray(PART)
            for (p in mix(n, parts)) for (i in 0 until minOf(PART, data.size - p * PART)) b[i] = (b[i].toInt() xor data[p * PART + i].toInt()).toByte()
            val h = ByteArray(12)
            fun put(at: Int, v: Long) { for (i in 0 until 4) h[at + i] = (v ushr (24 - 8 * i)).toByte() }
            put(0, n.toLong()); put(4, data.size.toLong()); put(8, crc)
            return MAGIC + String(h + b, Charsets.ISO_8859_1)
        }
    }

    /** The parts inside code [n]: one of them in the first round, then a repeatable mix. */
    private fun mix(n: Int, parts: Int): IntArray {
        if (n < parts) return intArrayOf(n)
        val r = java.util.Random(n * 0x9E3779B97F4AL + parts)
        // Few parts in most codes keep the work small; some large mixes cover the last gaps.
        val want = if (r.nextInt(4) == 0) maxOf(1, parts / 2) else minOf(parts, 2 + r.nextInt(39))
        val s = HashSet<Int>()
        while (s.size < want) s += r.nextInt(parts)
        return s.toIntArray()
    }

    class Result(val name: String, val data: ByteArray)

    class Receiver {
        private var size = 0
        private var crc = 0L
        private var parts = 0
        private val seen = HashSet<Int>()
        private var rows = arrayOfNulls<Pair<java.util.BitSet, ByteArray>>(0)
        var known = 0
            private set
        val needed: Int get() = parts

        /** Takes what a camera read; returns the file when it is complete. Other QR codes are ignored. */
        fun add(text: String): Result? {
            if (!text.startsWith(MAGIC)) return null
            val b = text.substring(MAGIC.length).toByteArray(Charsets.ISO_8859_1)
            if (b.size != 12 + PART) return null
            fun get(at: Int) = (0 until 4).fold(0L) { v, i -> (v shl 8) or (b[at + i].toLong() and 255) }
            val n = get(0).toInt(); val s = get(4).toInt(); val c = get(8)
            if (n < 0 || s !in 1..MAX_SIZE + 200) return null
            if (s != size || c != crc) { size = s; crc = c; parts = (s + PART - 1) / PART; rows = arrayOfNulls(parts); seen.clear(); known = 0 }
            if (known == parts || !seen.add(n)) return null
            val set = java.util.BitSet(parts)
            mix(n, parts).forEach(set::set)
            val d = b.copyOfRange(12, b.size)
            // Gaussian elimination, one row at a time.
            var k = set.nextSetBit(0)
            while (k >= 0) {
                val r = rows[k]
                if (r == null) { rows[k] = set to d; known++; break }
                set.xor(r.first); xor(d, r.second)
                k = set.nextSetBit(k)
            }
            return if (known == parts) solve() else null
        }

        private fun solve(): Result {
            for (k in parts - 1 downTo 0) {
                val (s, d) = rows[k]!!
                var j = s.nextSetBit(k + 1)
                while (j >= 0) { xor(d, rows[j]!!.second); j = s.nextSetBit(j + 1) }
                s.clear(k + 1, maxOf(k + 1, parts))
            }
            val all = ByteArray(size)
            for (k in 0 until parts) rows[k]!!.second.copyInto(all, k * PART, 0, minOf(PART, size - k * PART))
            if (CRC32().apply { update(all) }.value != crc) { size = 0; throw IOException("the codes do not fit together") }
            val n = all[0].toInt() and 255
            return Result(String(all, 1, n, Charsets.UTF_8), all.copyOfRange(1 + n, all.size))
        }

        private fun xor(a: ByteArray, b: ByteArray) { for (i in a.indices) a[i] = (a[i].toInt() xor b[i].toInt()).toByte() }
    }
}
