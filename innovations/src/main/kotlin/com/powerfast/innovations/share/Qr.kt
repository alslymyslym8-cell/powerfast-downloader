package com.powerfast.innovations.share

/**
 * QR Code encoder (ISO/IEC 18004 model 2), byte mode, versions 1–9, error-correction levels L and M.
 * Pure Kotlin so the app needs no QR library and no Google Play Services. Enough for a share URL or a
 * settings passport (up to 180 bytes at level M, 230 at level L). The matrix is `modules[y][x]`, true = dark.
 */
object Qr {
    class Code(val version: Int, val size: Int, val modules: Array<BooleanArray>, val mask: Int, val levelM: Boolean)
    class TooLongException(val bytes: Int, val max: Int) : IllegalArgumentException("data of $bytes bytes does not fit (max $max)")

    // Per version 1..9: total codewords, then for M and L: EC codewords per block, blocks.
    private val TOTAL = intArrayOf(0, 26, 44, 70, 100, 134, 172, 196, 242, 292)
    private val EC_M = intArrayOf(0, 10, 16, 26, 18, 24, 16, 18, 22, 22); private val BLOCKS_M = intArrayOf(0, 1, 1, 1, 2, 2, 4, 4, 4, 5)
    private val EC_L = intArrayOf(0, 7, 10, 15, 20, 26, 18, 20, 24, 30); private val BLOCKS_L = intArrayOf(0, 1, 1, 1, 1, 1, 2, 2, 2, 2)
    private val ALIGN = arrayOf(intArrayOf(), intArrayOf(), intArrayOf(6, 18), intArrayOf(6, 22), intArrayOf(6, 26), intArrayOf(6, 30), intArrayOf(6, 34), intArrayOf(6, 22, 38), intArrayOf(6, 24, 42), intArrayOf(6, 26, 46))

    fun dataCapacityBytes(version: Int, levelM: Boolean): Int = TOTAL[version] - (if (levelM) EC_M[version] * BLOCKS_M[version] else EC_L[version] * BLOCKS_L[version]) - 2 // 4-bit mode + 8-bit count = 12 bits; terminator shares the padding

    fun encode(text: String, levelM: Boolean = true, forceMask: Int? = null): Code = encode(text.toByteArray(Charsets.UTF_8), levelM, forceMask)

    fun encode(data: ByteArray, levelM: Boolean = true, forceMask: Int? = null): Code {
        val version = (1..9).firstOrNull { dataCapacityBytes(it, levelM) >= data.size } ?: throw TooLongException(data.size, dataCapacityBytes(9, levelM))
        val codewords = interleave(dataCodewords(data, version, levelM), version, levelM)
        val size = version * 4 + 17; val m = Array(size) { BooleanArray(size) }; val fn = Array(size) { BooleanArray(size) }
        drawFunctionPatterns(m, fn, version, size)
        drawCodewords(m, fn, codewords, size)
        var best = forceMask ?: -1; var bestPenalty = Int.MAX_VALUE
        if (forceMask == null) for (k in 0..7) { applyMask(m, fn, k, size); drawFormat(m, fn, k, levelM, size); val p = penalty(m, size); if (p < bestPenalty) { bestPenalty = p; best = k }; applyMask(m, fn, k, size) }
        applyMask(m, fn, best, size); drawFormat(m, fn, best, levelM, size)
        return Code(version, size, m, best, levelM)
    }

    /** Data codewords: mode 0100, 8-bit length, the bytes, terminator, pad bytes 0xEC/0x11. */
    internal fun dataCodewords(data: ByteArray, version: Int, levelM: Boolean): ByteArray {
        val n = TOTAL[version] - (if (levelM) EC_M[version] * BLOCKS_M[version] else EC_L[version] * BLOCKS_L[version]); val out = ByteArray(n); var bit = 0
        fun put(value: Int, len: Int) { for (i in len - 1 downTo 0) { if ((value ushr i) and 1 != 0) out[bit ushr 3] = (out[bit ushr 3].toInt() or (0x80 ushr (bit and 7))).toByte(); bit++ } }
        put(4, 4); put(data.size, 8); for (b in data) put(b.toInt() and 255, 8)
        put(0, minOf(4, n * 8 - bit)); bit = (bit + 7) / 8 * 8
        var pad = 0xEC; while (bit < n * 8) { put(pad, 8); pad = pad xor (0xEC xor 0x11) }
        return out
    }

    // GF(256) with the QR polynomial 0x11D.
    private val EXP = IntArray(512); private val LOG = IntArray(256)
    init { var x = 1; for (i in 0 until 255) { EXP[i] = x; LOG[x] = i; x = x shl 1; if (x and 0x100 != 0) x = x xor 0x11D }; for (i in 255 until 512) EXP[i] = EXP[i - 255] }
    private fun mul(a: Int, b: Int) = if (a == 0 || b == 0) 0 else EXP[LOG[a] + LOG[b]]

    /** Reed–Solomon remainder of [data] for [ecLen] error-correction codewords. */
    internal fun reedSolomon(data: ByteArray, ecLen: Int): ByteArray {
        val gen = IntArray(ecLen); gen[ecLen - 1] = 1; var root = 1
        for (i in 0 until ecLen) { for (j in 0 until ecLen) { gen[j] = mul(gen[j], root); if (j + 1 < ecLen) gen[j] = gen[j] xor gen[j + 1] }; root = mul(root, 2) }
        val rem = IntArray(ecLen)
        for (b in data) { val factor = (b.toInt() and 255) xor rem[0]; System.arraycopy(rem, 1, rem, 0, ecLen - 1); rem[ecLen - 1] = 0; for (j in 0 until ecLen) rem[j] = rem[j] xor mul(gen[j], factor) }
        return ByteArray(ecLen) { rem[it].toByte() }
    }

    private fun interleave(data: ByteArray, version: Int, levelM: Boolean): ByteArray {
        val blocks = if (levelM) BLOCKS_M[version] else BLOCKS_L[version]; val ec = if (levelM) EC_M[version] else EC_L[version]
        val short = data.size / blocks; val longCount = data.size % blocks // the LAST [longCount] blocks have one more data codeword
        val parts = ArrayList<ByteArray>(); val ecs = ArrayList<ByteArray>(); var k = 0
        for (i in 0 until blocks) { val len = short + if (i >= blocks - longCount) 1 else 0; val d = data.copyOfRange(k, k + len); k += len; parts += d; ecs += reedSolomon(d, ec) }
        val out = java.io.ByteArrayOutputStream()
        for (i in 0..short) for (p in parts) if (i < p.size) out.write(p[i].toInt())
        for (i in 0 until ec) for (e in ecs) out.write(e[i].toInt())
        return out.toByteArray()
    }

    private fun set(m: Array<BooleanArray>, fn: Array<BooleanArray>, x: Int, y: Int, dark: Boolean) { m[y][x] = dark; fn[y][x] = true }

    private fun drawFunctionPatterns(m: Array<BooleanArray>, fn: Array<BooleanArray>, version: Int, size: Int) {
        for (i in 0 until size) { set(m, fn, 6, i, i % 2 == 0); set(m, fn, i, 6, i % 2 == 0) }             // timing
        for ((cx, cy) in listOf(3 to 3, size - 4 to 3, 3 to size - 4))                                     // finders with separators
            for (dy in -4..4) for (dx in -4..4) { val x = cx + dx; val y = cy + dy; if (x !in 0 until size || y !in 0 until size) continue
                val d = maxOf(Math.abs(dx), Math.abs(dy)); set(m, fn, x, y, d != 2 && d != 4) }
        val a = ALIGN[version]
        for (i in a.indices) for (j in a.indices) { if ((i == 0 && j == 0) || (i == 0 && j == a.size - 1) || (i == a.size - 1 && j == 0)) continue
            for (dy in -2..2) for (dx in -2..2) set(m, fn, a[i] + dx, a[j] + dy, maxOf(Math.abs(dx), Math.abs(dy)) != 1) }
        drawFormat(m, fn, 0, true, size)                                                                    // reserves the format area
        if (version >= 7) { var rem = version; for (i in 0 until 12) rem = (rem shl 1) xor ((rem ushr 11) * 0x1F25); val bits = (version shl 12) or rem
            for (i in 0 until 18) { val bit = (bits ushr i) and 1 != 0; val a2 = size - 11 + i % 3; val b = i / 3; set(m, fn, a2, b, bit); set(m, fn, b, a2, bit) } }
    }

    internal fun formatBits(mask: Int, levelM: Boolean): Int { val data = ((if (levelM) 0 else 1) shl 3) or mask; var rem = data
        for (i in 0 until 10) rem = (rem shl 1) xor ((rem ushr 9) * 0x537); return ((data shl 10) or rem) xor 0x5412 }

    private fun drawFormat(m: Array<BooleanArray>, fn: Array<BooleanArray>, mask: Int, levelM: Boolean, size: Int) {
        val bits = formatBits(mask, levelM); fun bit(i: Int) = (bits ushr i) and 1 != 0
        for (i in 0..5) set(m, fn, 8, i, bit(i)); set(m, fn, 8, 7, bit(6)); set(m, fn, 8, 8, bit(7)); set(m, fn, 7, 8, bit(8)); for (i in 9 until 15) set(m, fn, 14 - i, 8, bit(i))
        for (i in 0 until 8) set(m, fn, size - 1 - i, 8, bit(i)); for (i in 8 until 15) set(m, fn, 8, size - 15 + i, bit(i))
        set(m, fn, 8, size - 8, true)                                                                       // the dark module
    }

    private fun drawCodewords(m: Array<BooleanArray>, fn: Array<BooleanArray>, data: ByteArray, size: Int) {
        var i = 0; var right = size - 1
        while (right >= 1) { if (right == 6) right = 5
            for (vert in 0 until size) for (j in 0..1) { val x = right - j; val upward = ((right + 1) and 2) == 0; val y = if (upward) size - 1 - vert else vert
                if (!fn[y][x] && i < data.size * 8) { m[y][x] = ((data[i ushr 3].toInt() ushr (7 - (i and 7))) and 1) != 0; i++ } }
            right -= 2 }
        check(i == data.size * 8) { "codeword placement mismatch" }
    }

    internal fun maskBit(mask: Int, x: Int, y: Int): Boolean = when (mask) { 0 -> (x + y) % 2 == 0; 1 -> y % 2 == 0; 2 -> x % 3 == 0; 3 -> (x + y) % 3 == 0; 4 -> (x / 3 + y / 2) % 2 == 0; 5 -> x * y % 2 + x * y % 3 == 0; 6 -> (x * y % 2 + x * y % 3) % 2 == 0; else -> ((x + y) % 2 + x * y % 3) % 2 == 0 }
    private fun applyMask(m: Array<BooleanArray>, fn: Array<BooleanArray>, mask: Int, size: Int) { for (y in 0 until size) for (x in 0 until size) if (!fn[y][x] && maskBit(mask, x, y)) m[y][x] = !m[y][x] }

    private fun penalty(m: Array<BooleanArray>, size: Int): Int { var p = 0
        for (dir in 0..1) for (a in 0 until size) { var run = 0; var color = false; var hist = 0
            for (b in 0 until size) { val c = if (dir == 0) m[a][b] else m[b][a]; if (b > 0 && c == color) { run++; if (run == 5) p += 3 else if (run > 5) p++ } else { color = c; run = 1 }
                hist = ((hist shl 1) or (if (c) 1 else 0)) and 0x7FF; if (b >= 10 && (hist == 0x05D || hist == 0x5D0)) p += 40 } }
        for (y in 0 until size - 1) for (x in 0 until size - 1) { val c = m[y][x]; if (c == m[y][x + 1] && c == m[y + 1][x] && c == m[y + 1][x + 1]) p += 3 }
        var dark = 0; for (row in m) for (c in row) if (c) dark++
        val total = size * size; p += (Math.abs(dark * 20 - total * 10) + total - 1) / total * 10 - 10 + 10 * (if (Math.abs(dark * 20 - total * 10) % total == 0 && dark * 2 != total) 0 else 0)
        return p }

    /** Text rendering for tests and logs: two characters per module, with the 4-module quiet zone. */
    fun toText(c: Code): String = buildString { val q = 4; for (y in -q until c.size + q) { for (x in -q until c.size + q) append(if (y in 0 until c.size && x in 0 until c.size && c.modules[y][x]) "██" else "  "); append('\n') } }
}
