package com.powerfast.discovery.util

import kotlin.math.ln

/** Small byte helpers used by the detectors. All reads are bounds-checked and return null when out of range. */
object Bytes {
    fun u8(b: ByteArray, at: Int): Int? = if (at in b.indices) b[at].toInt() and 0xFF else null

    fun u16le(b: ByteArray, at: Int): Int? = if (at >= 0 && at + 2 <= b.size) (b[at].toInt() and 0xFF) or ((b[at + 1].toInt() and 0xFF) shl 8) else null

    fun u16be(b: ByteArray, at: Int): Int? = if (at >= 0 && at + 2 <= b.size) ((b[at].toInt() and 0xFF) shl 8) or (b[at + 1].toInt() and 0xFF) else null

    fun u32le(b: ByteArray, at: Int): Long? = if (at >= 0 && at + 4 <= b.size) {
        (b[at].toLong() and 0xFF) or ((b[at + 1].toLong() and 0xFF) shl 8) or ((b[at + 2].toLong() and 0xFF) shl 16) or ((b[at + 3].toLong() and 0xFF) shl 24)
    } else {
        null
    }

    fun u32be(b: ByteArray, at: Int): Long? = if (at >= 0 && at + 4 <= b.size) {
        ((b[at].toLong() and 0xFF) shl 24) or ((b[at + 1].toLong() and 0xFF) shl 16) or ((b[at + 2].toLong() and 0xFF) shl 8) or (b[at + 3].toLong() and 0xFF)
    } else {
        null
    }

    fun ascii(b: ByteArray, at: Int, len: Int): String? =
        if (at >= 0 && at + len <= b.size) String(b, at, len, Charsets.ISO_8859_1) else null

    fun startsWith(b: ByteArray, prefix: ByteArray, at: Int = 0): Boolean {
        if (at < 0 || at + prefix.size > b.size) return false
        for (i in prefix.indices) if (b[at + i] != prefix[i]) return false
        return true
    }

    fun indexOf(b: ByteArray, needle: ByteArray, from: Int = 0, to: Int = b.size): Int {
        if (needle.isEmpty()) return from
        val last = minOf(to, b.size) - needle.size
        var i = maxOf(0, from)
        outer@ while (i <= last) {
            for (j in needle.indices) if (b[i + j] != needle[j]) { i++; continue@outer }
            return i
        }
        return -1
    }

    fun hex(b: ByteArray, from: Int = 0, len: Int = b.size, sep: String = " "): String {
        val end = minOf(b.size, from + len)
        val sb = StringBuilder()
        for (i in from until end) {
            if (i > from) sb.append(sep)
            val v = b[i].toInt() and 0xFF
            sb.append("0123456789abcdef"[v shr 4]).append("0123456789abcdef"[v and 15])
        }
        return sb.toString()
    }

    /** Shannon entropy in bits per byte (0..8); 0 for empty input. */
    fun entropy(b: ByteArray, len: Int = b.size): Double {
        val n = minOf(len, b.size)
        if (n == 0) return 0.0
        val counts = IntArray(256)
        for (i in 0 until n) counts[b[i].toInt() and 0xFF]++
        var h = 0.0
        for (c in counts) if (c > 0) {
            val p = c.toDouble() / n
            h -= p * (ln(p) / ln(2.0))
        }
        return h
    }

    /** Fraction of bytes that are printable ASCII, TAB, LF or CR. */
    fun printableRatio(b: ByteArray): Double {
        if (b.isEmpty()) return 0.0
        var p = 0
        for (x in b) {
            val v = x.toInt() and 0xFF
            if (v == 9 || v == 10 || v == 13 || v in 0x20..0x7E) p++
        }
        return p.toDouble() / b.size
    }

    fun nullRatio(b: ByteArray): Double = if (b.isEmpty()) 0.0 else b.count { it.toInt() == 0 }.toDouble() / b.size

    /** Printable ASCII runs of at least [minLen] characters, at most [max] of them, each cut to [maxLen]. */
    fun asciiStrings(b: ByteArray, minLen: Int = 4, max: Int = 24, maxLen: Int = 64): List<String> {
        val out = ArrayList<String>()
        val sb = StringBuilder()
        fun flush() {
            if (sb.length >= minLen && out.size < max) out += if (sb.length > maxLen) sb.substring(0, maxLen) + "…" else sb.toString()
            sb.setLength(0)
        }
        for (x in b) {
            val v = x.toInt() and 0xFF
            if (v in 0x20..0x7E) sb.append(v.toChar()) else flush()
            if (out.size >= max) break
        }
        flush()
        return out
    }

    fun fromHex(s: String): ByteArray {
        val h = s.replace(" ", "")
        require(h.length % 2 == 0) { "odd hex length" }
        return ByteArray(h.length / 2) { i -> h.substring(2 * i, 2 * i + 2).toInt(16).toByte() }
    }
}
