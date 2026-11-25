package com.powerfast.innovations

import com.powerfast.innovations.share.Qr
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class QrTest {
    @Test fun reedSolomonMatchesThePublishedExample() {
        // ISO 18004 / common tutorial vector: "HELLO WORLD" 1-M data codewords and their 10 EC codewords.
        val data = intArrayOf(32, 91, 11, 120, 209, 114, 220, 77, 67, 64, 236, 17, 236, 17, 236, 17).map { it.toByte() }.toByteArray()
        assertEquals(listOf(196, 35, 39, 119, 235, 215, 231, 226, 93, 23), Qr.reedSolomon(data, 10).map { it.toInt() and 255 })
    }
    @Test fun formatBitsMatchTheStandardTable() {
        assertEquals("101010000010010", Qr.formatBits(0, true).toString(2).padStart(15, '0')); assertEquals("111011111000100", Qr.formatBits(0, false).toString(2).padStart(15, '0'))
        assertEquals("100000011001110", Qr.formatBits(5, true).toString(2).padStart(15, '0')); assertEquals("110100101110110", Qr.formatBits(7, false).toString(2).padStart(15, '0'))
    }
    @Test fun dataCodewordsArePaddedPerSpec() {
        val d = Qr.dataCodewords("ab".toByteArray(), 1, true); assertEquals(16, d.size)
        assertEquals(listOf(0x40, 0x26, 0x16, 0x20, 0xEC, 0x11, 0xEC, 0x11), d.take(8).map { it.toInt() and 255 })
        assertEquals(14, Qr.dataCapacityBytes(1, true)); assertEquals(17, Qr.dataCapacityBytes(1, false)); assertEquals(180, Qr.dataCapacityBytes(9, true)); assertEquals(230, Qr.dataCapacityBytes(9, false))
    }

    /** An independent reader of the matrix: format info → unmask → zigzag → de-interleave → byte mode. */
    private fun decode(c: Qr.Code): String {
        val size = c.size; val m = c.modules
        var fmt = 0; val pos = (0..5).map { 8 to it } + listOf(8 to 7, 8 to 8, 7 to 8) + (9 until 15).map { (14 - it) to 8 }
        for ((i, p) in pos.withIndex()) if (m[p.second][p.first]) fmt = fmt or (1 shl i)
        fmt = fmt xor 0x5412; val mask = (fmt ushr 10) and 7; val levelM = (fmt ushr 13) == 0
        assertEquals(c.mask, mask); assertEquals(c.levelM, levelM)
        val version = (size - 17) / 4; val fn = Array(size) { BooleanArray(size) }
        for (i in 0 until size) { fn[6][i] = true; fn[i][6] = true }
        for (y in 0..8) for (x in 0..8) fn[y][x] = true; for (y in 0..8) for (x in size - 8 until size) fn[y][x] = true; for (y in size - 8 until size) for (x in 0..8) fn[y][x] = true
        val al = when (version) { 1 -> listOf(); 2 -> listOf(6, 18); 3 -> listOf(6, 22); 4 -> listOf(6, 26); 5 -> listOf(6, 30); 6 -> listOf(6, 34); 7 -> listOf(6, 22, 38); 8 -> listOf(6, 24, 42); else -> listOf(6, 26, 46) }
        for (ay in al) for (ax in al) { if ((ax == 6 && ay == 6) || (ax == 6 && ay == al.last()) || (ax == al.last() && ay == 6)) continue; for (dy in -2..2) for (dx in -2..2) fn[ay + dy][ax + dx] = true }
        if (version >= 7) for (i in 0 until 6) for (j in 0 until 3) { fn[i][size - 11 + j] = true; fn[size - 11 + j][i] = true }
        val bits = ArrayList<Boolean>(); var right = size - 1; var up = true
        while (right >= 1) { if (right == 6) right = 5
            for (v in 0 until size) { val y = if (up) size - 1 - v else v; for (j in 0..1) { val x = right - j; if (!fn[y][x]) bits += m[y][x] xor Qr.maskBit(mask, x, y) } }
            up = !up; right -= 2 }
        val total = bits.size / 8; val cw = IntArray(total) { i -> (0..7).fold(0) { a, b -> (a shl 1) or (if (bits[i * 8 + b]) 1 else 0) } }
        val blocks = (if (levelM) intArrayOf(0, 1, 1, 1, 2, 2, 4, 4, 4, 5) else intArrayOf(0, 1, 1, 1, 1, 1, 2, 2, 2, 2))[version]; val ec = (if (levelM) intArrayOf(0, 10, 16, 26, 18, 24, 16, 18, 22, 22) else intArrayOf(0, 7, 10, 15, 20, 26, 18, 20, 24, 30))[version]
        val dataLen = total - blocks * ec; val short = dataLen / blocks; val long = dataLen % blocks
        val parts = Array(blocks) { ArrayList<Int>() }; var k = 0
        for (i in 0..short) for (b in 0 until blocks) { val len = short + if (b >= blocks - long) 1 else 0; if (i < len) parts[b] += cw[k++] }
        // check the error-correction codewords of every block too
        val ecs = Array(blocks) { IntArray(ec) }; for (i in 0 until ec) for (b in 0 until blocks) ecs[b][i] = cw[k++]
        for (b in 0 until blocks) assertEquals(Qr.reedSolomon(parts[b].map { it.toByte() }.toByteArray(), ec).map { it.toInt() and 255 }, ecs[b].toList())
        val data = parts.flatMap { it }; var bit = 0
        fun take(n: Int): Int { var v = 0; repeat(n) { v = (v shl 1) or ((data[bit ushr 3] ushr (7 - (bit and 7))) and 1); bit++ }; return v }
        assertEquals(4, take(4)); val n = take(8); return String(ByteArray(n) { take(8).toByte() }, Charsets.UTF_8)
    }

    @Test fun everyVersionAndMaskRoundTrips() {
        for (len in listOf(1, 14, 15, 26, 42, 62, 84, 106, 122, 152, 180)) { val text = (0 until len).map { "abcdefghijklmnopqrstuvwxyz0123456789:/.-"[(it * 7 + len) % 40] }.joinToString("")
            for (mask in 0..7) assertEquals(text, decode(Qr.encode(text, true, mask)), "len $len mask $mask") ; assertEquals(text, decode(Qr.encode(text, false))) }
        val url = "http://192.168.49.1:38291/s/abcdefghjkmn/"; val c = Qr.encode(url); assertEquals(3, c.version); assertEquals(29, c.size); assertEquals(url, decode(c))
        assertEquals("رف أحمد", decode(Qr.encode("رف أحمد")))
    }
    @Test fun fixedPatternsAreInPlace() {
        val c = Qr.encode("x".repeat(110)); val m = c.modules; val s = c.size; assertEquals(7, c.version)
        for ((ox, oy) in listOf(0 to 0, s - 7 to 0, 0 to s - 7)) { for (i in 0..6) { assertTrue(m[oy][ox + i]); assertTrue(m[oy + 6][ox + i]); assertTrue(m[oy + i][ox]); assertTrue(m[oy + i][ox + 6]) }; assertTrue(m[oy + 3][ox + 3]); assertFalse(m[oy + 1][ox + 1]) }
        for (i in 8 until s - 8) { assertEquals(i % 2 == 0, m[6][i]); assertEquals(i % 2 == 0, m[i][6]) }
        assertTrue(m[s - 8][8]); assertTrue(m[22][22]); assertFalse(m[21][22])
        // version 7 information: 000111110010010100, least significant bit first at (size-11, 0)
        val bits = (0 until 18).fold(0) { a, i -> a or ((if (m[i / 3][s - 11 + i % 3]) 1 else 0) shl i) }; assertEquals("000111110010010100", bits.toString(2).padStart(18, '0'))
        assertThrows(Qr.TooLongException::class.java) { Qr.encode("y".repeat(181)) }; assertTrue(Qr.toText(Qr.encode("a")).lines().size >= 29)
    }
}
