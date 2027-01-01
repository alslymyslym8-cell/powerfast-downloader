package com.powerfast.media.core

import java.io.Closeable
import java.io.File
import java.io.RandomAccessFile

/** Random-access bytes. The inspectors read small ranges only; they never load a whole file. */
interface ByteSource : Closeable {
    /** Total size in bytes, or -1 when unknown. */
    val size: Long

    /** Reads up to [length] bytes at [position]; returns the count read, or -1 at the end. */
    fun read(position: Long, buffer: ByteArray, offset: Int, length: Int): Int

    override fun close() {}
}

class ByteArraySource(private val data: ByteArray) : ByteSource {
    override val size: Long get() = data.size.toLong()
    override fun read(position: Long, buffer: ByteArray, offset: Int, length: Int): Int {
        if (position < 0 || position >= data.size) return -1
        val n = minOf(length.toLong(), data.size - position).toInt()
        System.arraycopy(data, position.toInt(), buffer, offset, n)
        return n
    }
}

class FileSource(file: File) : ByteSource {
    private val raf = RandomAccessFile(file, "r")
    override val size: Long = raf.length()

    @Synchronized
    override fun read(position: Long, buffer: ByteArray, offset: Int, length: Int): Int {
        if (position < 0 || position >= size) return -1
        raf.seek(position)
        return raf.read(buffer, offset, length)
    }

    override fun close() = raf.close()
}

/** Thrown inside a parser when a structure is cut short or inconsistent; turned into a warning, never propagated. */
internal class MalformedMedia(message: String) : RuntimeException(message)

/** Reads exactly [length] bytes at [position], or fewer when the source ends. Never more than [cap]. */
internal fun ByteSource.readAt(position: Long, length: Int, cap: Int = 8 shl 20): ByteArray {
    val want = length.coerceIn(0, cap)
    val out = ByteArray(want)
    var got = 0
    while (got < want) {
        val n = read(position + got, out, got, want - got)
        if (n <= 0) break
        got += n
    }
    return if (got == want) out else out.copyOf(got)
}

/** Big-endian by default cursor over a byte array; out-of-range reads throw [MalformedMedia]. */
internal class Buf(val a: ByteArray, var p: Int = 0, val end: Int = a.size) {
    val remaining: Int get() = end - p
    private fun need(n: Int) { if (n < 0 || p + n > end) throw MalformedMedia("structure cut short at offset $p (+$n of $end)") }
    fun u8(): Int { need(1); return a[p++].toInt() and 0xFF }
    fun u16(): Int = (u8() shl 8) or u8()
    fun u24(): Int = (u8() shl 16) or (u8() shl 8) or u8()
    fun u32(): Long = (u16().toLong() shl 16) or u16().toLong()
    fun u64(): Long = (u32() shl 32) or u32()
    fun u16le(): Int = u8() or (u8() shl 8)
    fun u32le(): Long { val lo = u16le().toLong(); return lo or (u16le().toLong() shl 16) }
    fun u64le(): Long { val lo = u32le(); return lo or (u32le() shl 32) }
    fun i32(): Int = u32().toInt()
    fun i32le(): Int = u32le().toInt()
    fun skip(n: Int) { need(n); p += n }
    fun bytes(n: Int): ByteArray { need(n); val o = a.copyOfRange(p, p + n); p += n; return o }
    fun ascii(n: Int): String { need(n); val s = String(a, p, n, Charsets.ISO_8859_1); p += n; return s }
    fun utf8(n: Int): String { need(n); val s = String(a, p, n, Charsets.UTF_8); p += n; return s }
    fun sub(n: Int): Buf { need(n); val b = Buf(a, p, p + n); p += n; return b }
}

/** MSB-first bit reader. */
internal class Bits(private val a: ByteArray, private var bit: Int = 0) {
    fun read(n: Int): Long {
        var v = 0L
        repeat(n) {
            val byte = bit ushr 3
            if (byte >= a.size) throw MalformedMedia("bit field cut short")
            v = (v shl 1) or ((a[byte].toInt() ushr (7 - (bit and 7))) and 1).toLong()
            bit++
        }
        return v
    }
    fun int(n: Int): Int = read(n).toInt()
    fun skip(n: Int) { bit += n }
}

internal fun ByteArray.hex(): String = joinToString("") { "%02x".format(it.toInt() and 0xFF) }

internal fun ByteArray.startsWithAscii(s: String, at: Int = 0): Boolean {
    if (at < 0 || at + s.length > size) return false
    for (i in s.indices) if (this[at + i] != s[i].code.toByte()) return false
    return true
}

/** Drops NULs and control characters, trims, and returns null for an empty result. */
internal fun String.cleanTag(): String? = filter { it == '\n' || it >= ' ' }.trim().takeIf { it.isNotEmpty() }

/** Language as written; null for empty and "und". */
internal fun String.cleanLanguage(): String? = trim().trim('\u0000').lowercase().takeIf { it.isNotEmpty() && it != "und" && it != "unk" }
