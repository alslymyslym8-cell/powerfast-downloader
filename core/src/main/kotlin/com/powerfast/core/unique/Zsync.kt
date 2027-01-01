package com.powerfast.core.unique

import java.io.IOException
import java.security.MessageDigest

/**
 * R31, R03 for files that are not archives: a site that publishes `name.zsync` next to a file (Linux images, AppImages)
 * gives checksums of its blocks. Blocks found anywhere in the old copy are reused, the rest is fetched.
 * Format: the public zsync control file (text header, empty line, then weak sum and MD4 of every block).
 */
class Zsync private constructor(val size: Long, val blockSize: Int, val url: String?, val sha1: String?, private val inRow: Int, private val weakBytes: Int, private val strongBytes: Int, private val sums: ByteArray, private val sumsAt: Int) {
    private val blocks = ((size + blockSize - 1) / blockSize).toInt()
    private val step = weakBytes + strongBytes

    private fun weak(i: Int): Int { var v = 0; for (k in 0 until weakBytes) v = (v shl 8) or (sums[sumsAt + i * step + k].toInt() and 0xFF); return v }

    private fun strongFits(i: Int, block: ByteArray, from: Int): Boolean {
        val d = Md4.hash(block, from, blockSize)
        for (k in 0 until strongBytes) if (d[k] != sums[sumsAt + i * step + weakBytes + k]) return false
        return true
    }

    /** Where each part of the new file comes from. Reads [old] once from start to end. */
    fun plan(old: Blocks, shouldStop: () -> Boolean = { false }): ZipDelta.Plan {
        val found = LongArray(blocks) { -1 }
        val bits = 20
        val first = IntArray(1 shl bits) { -1 }
        val next = IntArray(blocks) { -1 }
        fun slot(w: Int) = (w * -0x61c88647) ushr (32 - bits)
        for (i in blocks - 1 downTo 0) { val s = slot(weak(i)); next[i] = first[s]; first[s] = i }
        val mask = if (weakBytes == 4) -1 else (1 shl (8 * weakBytes)) - 1
        val n = old.size
        // The window may reach past the end of the old file: a last block is padded with zeros.
        val buf = ByteArray(maxOf(4 * blockSize, 1 shl 20))
        var base = 0L
        var have = 0
        fun load(at: Long) {
            base = at; have = 0
            buf.fill(0)
            while (have < buf.size && at + have < n) { val k = old.read(at + have, buf, have, minOf((buf.size - have).toLong(), n - at - have).toInt()); if (k <= 0) break; have += k }
        }
        load(0)
        var pos = 0L
        var a = 0; var b = 0
        fun start() { a = 0; b = 0; val o = (pos - base).toInt(); for (i in 0 until blockSize) { val c = buf[o + i].toInt() and 0xFF; a += c; b += (blockSize - i) * c } }
        start()
        while (pos < n) {
            if (pos - base + 2L * blockSize + 1 > buf.size) { if (shouldStop()) throw IOException("stopped"); load(pos) }
            val o = (pos - base).toInt()
            val w = (((a and 0xFFFF) shl 16) or (b and 0xFFFF)) and mask
            var hit = false
            var i = first[slot(w)]
            while (i >= 0) {
                if (found[i] < 0 && weak(i) == w && (pos + blockSize <= n || i == blocks - 1) && strongFits(i, buf, o) &&
                    (inRow < 2 || i == blocks - 1 || (i > 0 && found[i - 1] == pos - blockSize) || strongFits(i + 1, buf, o + blockSize))
                ) { found[i] = pos; hit = true }
                i = next[i]
            }
            if (hit) {
                pos += blockSize
                if (pos >= n) break
                if (pos - base + 2L * blockSize + 1 > buf.size) load(pos)
                start()
            } else {
                val out = buf[o].toInt() and 0xFF
                val add = buf[o + blockSize].toInt() and 0xFF
                a += add - out
                b += a - blockSize * out
                pos++
            }
        }
        val parts = ArrayList<ZipDelta.Part>()
        for (i in 0 until blocks) {
            val at = i.toLong() * blockSize
            val len = minOf(blockSize.toLong(), size - at)
            val from = found[i].takeIf { it >= 0 && it + len <= n }
            val last = parts.lastOrNull()
            if (last != null && (if (from == null) last.oldAt == null else last.oldAt != null && last.oldAt + last.length == from)) parts[parts.size - 1] = last.copy(length = last.length + len)
            else parts += ZipDelta.Part(at, len, from)
        }
        return ZipDelta.Plan(parts, size)
    }

    companion object {
        fun parse(b: ByteArray): Zsync {
            var e = 0
            while (e + 1 < b.size && !(b[e].toInt() == 10 && b[e + 1].toInt() == 10)) e++
            if (e + 1 >= b.size || e > 64 * 1024) throw IOException("not a zsync file")
            val h = String(b, 0, e, Charsets.UTF_8).split('\n').associate { it.substringBefore(':').trim().lowercase() to it.substringAfter(':', "").trim() }
            if ("zsync" !in h) throw IOException("not a zsync file")
            val size = h["length"]?.toLongOrNull() ?: throw IOException("zsync file without a length")
            val bs = h["blocksize"]?.toIntOrNull() ?: 0
            val (row, weak, strong) = h["hash-lengths"]?.split(',')?.mapNotNull { it.trim().toIntOrNull() }?.takeIf { it.size == 3 } ?: listOf(1, 4, 16)
            if (size <= 0 || bs !in 256..1_048_576 || bs and (bs - 1) != 0 || row !in 1..2 || weak !in 1..4 || strong !in 3..16) throw IOException("unsupported zsync file")
            val blocks = (size + bs - 1) / bs
            if (e + 2 + blocks * (weak + strong) > b.size) throw IOException("the zsync file is incomplete")
            return Zsync(size, bs, h["url"], h["sha-1"]?.lowercase(), row, weak, strong, b, e + 2)
        }
    }
}

/** MD4, needed only to read zsync files. Not for security. */
internal object Md4 {
    fun hash(b: ByteArray, from: Int = 0, len: Int = b.size): ByteArray {
        val total = ((len + 8) / 64 + 1) * 64
        val m = b.copyOfRange(from, from + len).copyOf(total)
        m[len] = 0x80.toByte()
        val bitLen = len.toLong() * 8
        for (i in 0 until 8) m[total - 8 + i] = (bitLen ushr (8 * i)).toByte()
        var a = 0x67452301; var bb = -0x10325477; var c = -0x67452302; var d = 0x10325476
        val x = IntArray(16)
        for (p in 0 until total step 64) {
            for (i in 0 until 16) x[i] = Le.u32(m, p + i * 4).toInt()
            val a0 = a; val b0 = bb; val c0 = c; val d0 = d
            for (i in 0 until 48) {
                val f: Int; val k: Int; val s: Int
                when (i / 16) {
                    0 -> { f = (bb and c) or (bb.inv() and d); k = i; s = S[i % 4] }
                    1 -> { f = ((bb and c) or (bb and d) or (c and d)) + 0x5a827999; k = (i % 4) * 4 + (i % 16) / 4; s = S[4 + i % 4] }
                    else -> { f = (bb xor c xor d) + 0x6ed9eba1; k = R3[i % 16]; s = S[8 + i % 4] }
                }
                val t = Integer.rotateLeft(a + f + x[k], s)
                a = d; d = c; c = bb; bb = t
            }
            a += a0; bb += b0; c += c0; d += d0
        }
        val out = ByteArray(16)
        for ((i, v) in intArrayOf(a, bb, c, d).withIndex()) for (j in 0 until 4) out[i * 4 + j] = (v ushr (8 * j)).toByte()
        return out
    }

    private val S = intArrayOf(3, 7, 11, 19, 3, 5, 9, 13, 3, 9, 11, 15)
    private val R3 = intArrayOf(0, 8, 4, 12, 2, 10, 6, 14, 1, 9, 5, 13, 3, 11, 7, 15)
}

/** X21: the app's own update built from the installed APK; false = not worth it or not possible, so download it whole. */
object AppDelta {
    fun build(installed: Blocks, remote: RangeReader, target: Blocks, sha256: String, shouldStop: () -> Boolean = { false }, onProgress: (Long) -> Unit = {}): Boolean {
        val plan = ZipDelta.plan(installed, remote)
        if (plan.reused < plan.size / 10) return false
        ZipDelta.build(plan, installed, remote, target, shouldStop, onProgress)
        return target.size == plan.size && hash(target, "SHA-256").equals(sha256, ignoreCase = true)
    }

    fun hash(b: Blocks, algorithm: String): String {
        val d = MessageDigest.getInstance(algorithm)
        val buf = ByteArray(64 * 1024)
        var at = 0L
        while (at < b.size) { val n = b.read(at, buf, 0, minOf(buf.size.toLong(), b.size - at).toInt()); if (n <= 0) break; d.update(buf, 0, n); at += n }
        return d.digest().joinToString("") { "%02x".format(it) }
    }
}
