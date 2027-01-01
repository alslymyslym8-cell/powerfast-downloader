package com.powerfast.core.unique

import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.zip.CRC32

/** R08: reads PAR2 files (version 2.0 of the format) and rebuilds missing blocks of the files they protect. */
class Par2 {
    class Protected(val id: String, val name: String, val size: Long, val md5: ByteArray, val md5Start: ByteArray) { var crcs: IntArray? = null; var md5s: Array<ByteArray>? = null }

    private val MAGIC = byteArrayOf('P'.code.toByte(), 'A'.code.toByte(), 'R'.code.toByte(), '2'.code.toByte(), 0, 'P'.code.toByte(), 'K'.code.toByte(), 'T'.code.toByte())
    private var set: String? = null
    private var order: List<String> = emptyList()
    private val byId = HashMap<String, Protected>()
    private val recovery = java.util.TreeMap<Int, ByteArray>()
    var slice = 0
        private set
    val files: List<Protected> get() = order.mapNotNull { byId[it] }
    val ready: Boolean get() = slice > 0 && order.isNotEmpty() && order.all { byId[it]?.crcs != null }
    val recoveryBlocks: Int get() = recovery.size
    fun sliceCount(f: Protected) = ((f.size + slice - 1) / slice).toInt()

    /** Takes every whole packet of a .par2 file; damaged packets are skipped. */
    fun add(b: ByteArray) {
        var p = 0
        while (p + 64 <= b.size) {
            if (!(0 until 8).all { b[p + it] == MAGIC[it] }) { p++; continue }
            val bb = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN)
            val n = bb.getLong(p + 8)
            if (n < 64 || n % 4 != 0L || p + n > b.size) { p++; continue }
            val end = p + n.toInt()
            val md = MessageDigest.getInstance("MD5").apply { update(b, p + 32, end - p - 32) }.digest()
            if (!md.contentEquals(b.copyOfRange(p + 16, p + 32))) { p++; continue }
            val s = hex(b, p + 32)
            if (set == null) set = s
            if (s == set) packet(String(b, p + 48, 16, Charsets.ISO_8859_1).trimEnd('\u0000'), b, p + 64, end, bb)
            p = end
        }
    }

    private fun packet(type: String, b: ByteArray, p: Int, end: Int, bb: ByteBuffer) {
        when (type.substringAfter("PAR 2.0\u0000", "")) {
            "Main" -> {
                val sl = bb.getLong(p)
                if (sl !in 4..(64L shl 20) || sl % 4 != 0L) throw IOException("unsupported PAR2 block size")
                slice = sl.toInt()
                order = (0 until bb.getInt(p + 8)).map { hex(b, p + 12 + 16 * it) }
            }
            "FileDesc" -> {
                val id = hex(b, p)
                val name = String(b, p + 56, end - p - 56, Charsets.UTF_8).trimEnd('\u0000')
                val old = byId[id]
                if (old == null || old.name.isEmpty()) byId[id] = Protected(id, name, bb.getLong(p + 48), b.copyOfRange(p + 16, p + 32), b.copyOfRange(p + 32, p + 48)).also { it.crcs = old?.crcs; it.md5s = old?.md5s }
            }
            "IFSC" -> {
                val id = hex(b, p)
                val n = (end - p - 16) / 20
                val f = byId.getOrPut(id) { Protected(id, "", 0, ByteArray(0), ByteArray(0)) }
                f.md5s = Array(n) { b.copyOfRange(p + 16 + it * 20, p + 32 + it * 20) }
                f.crcs = IntArray(n) { bb.getInt(p + 32 + it * 20) }
            }
            "RecvSlic" -> if (slice == 0 || end - p - 4 == slice) recovery[bb.getInt(p)] = b.copyOfRange(p + 4, end)
        }
    }

    fun good(f: Protected, index: Int, data: ByteArray): Boolean {
        val c = CRC32().apply { update(data) }.value.toInt()
        return c == f.crcs!![index] && MessageDigest.getInstance("MD5").digest(data).contentEquals(f.md5s!![index])
    }

    /**
     * Rebuilds the blocks [missing] (numbers over all files in [files] order). [read] gives every other block, filled up
     * with zeros to [slice] bytes; [write] gets each rebuilt one.
     */
    fun repair(missing: List<Int>, read: (Int) -> ByteArray, write: (Int, ByteArray) -> Unit, stopped: () -> Boolean = { false }) {
        val n = missing.size
        if (n == 0) return
        val rows = recovery.entries.filter { it.value.size == slice }.take(n)
        if (rows.size < n) throw IOException("$n blocks are missing and there are only ${recovery.size} to repair with")
        val total = files.sumOf { sliceCount(it) }
        val base = bases(total)
        // What the recovery blocks hold, without the blocks that are here.
        val out = Array(n) { rows[it].value.copyOf() }
        val gone = missing.toHashSet()
        for (i in 0 until total) {
            if (i in gone) continue
            if (stopped()) throw IOException("stopped")
            val d = read(i)
            for (r in 0 until n) mulAdd(out[r], d, pow(base[i], rows[r].key))
        }
        // Gauss-Jordan on the small matrix of the missing blocks.
        val m = Array(n) { r -> IntArray(n) { c -> pow(base[missing[c]], rows[r].key) } }
        for (c in 0 until n) {
            val p = (c until n).firstOrNull { m[it][c] != 0 } ?: throw IOException("these repair blocks cannot be combined")
            if (p != c) { m[p] = m[c].also { m[c] = m[p] }; out[p] = out[c].also { out[c] = out[p] } }
            val inv = div(1, m[c][c])
            for (k in 0 until n) m[c][k] = mul(m[c][k], inv)
            scale(out[c], inv)
            for (r in 0 until n) {
                if (r == c || m[r][c] == 0) continue
                val f = m[r][c]
                for (k in 0 until n) m[r][k] = m[r][k] xor mul(f, m[c][k])
                mulAdd(out[r], out[c], f)
            }
        }
        for (r in 0 until n) write(missing[r], out[r])
    }

    private fun bases(n: Int): IntArray {
        val o = IntArray(n)
        var e = 0
        for (i in 0 until n) {
            while (true) { e++; if (e % 3 != 0 && e % 5 != 0 && e % 17 != 0 && e % 257 != 0) break }
            if (e >= 65535) throw IOException("too many blocks")
            o[i] = EXP[e]
        }
        return o
    }

    companion object {
        // The numbers modulo x^16 + x^12 + x^3 + x + 1.
        private val EXP = IntArray(65535 * 2)
        private val LOG = IntArray(65536)

        init {
            var v = 1
            for (i in 0 until 65535) { EXP[i] = v; EXP[i + 65535] = v; LOG[v] = i; v = v shl 1; if (v and 0x10000 != 0) v = v xor 0x1100B }
        }

        private fun mul(a: Int, b: Int) = if (a == 0 || b == 0) 0 else EXP[LOG[a] + LOG[b]]
        private fun div(a: Int, b: Int) = if (a == 0) 0 else EXP[LOG[a] + 65535 - LOG[b]]
        private fun pow(a: Int, e: Int) = if (e == 0) 1 else EXP[((LOG[a].toLong() * e) % 65535).toInt()]

        private fun tables(f: Int) = Pair(IntArray(256) { mul(f, it) }, IntArray(256) { mul(f, it shl 8) })

        private fun mulAdd(to: ByteArray, d: ByteArray, f: Int) {
            if (f == 0) return
            val (lo, hi) = tables(f)
            var i = 0
            while (i < to.size) {
                val v = lo[d[i].toInt() and 255] xor hi[d[i + 1].toInt() and 255]
                to[i] = (to[i].toInt() xor v).toByte(); to[i + 1] = (to[i + 1].toInt() xor (v shr 8)).toByte()
                i += 2
            }
        }

        private fun scale(d: ByteArray, f: Int) {
            val (lo, hi) = tables(f)
            var i = 0
            while (i < d.size) { val v = lo[d[i].toInt() and 255] xor hi[d[i + 1].toInt() and 255]; d[i] = v.toByte(); d[i + 1] = (v shr 8).toByte(); i += 2 }
        }

        private fun hex(b: ByteArray, p: Int) = (0 until 16).joinToString("") { "%02x".format(b[p + it]) }
    }
}
