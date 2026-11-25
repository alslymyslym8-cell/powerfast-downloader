package com.powerfast.archive

import java.io.EOFException
import java.io.InputStream

data class TarEntry(val name: String, val size: Long, val type: Char, val linkName: String) {
    val isDirectory: Boolean get() = type == '5' || name.endsWith("/")
    val isFile: Boolean get() = type == '0' || type == '\u0000' || type == '7'
    /** Symbolic and hard links, devices and FIFOs are never created (S-0008). */
    val isLinkOrSpecial: Boolean get() = type in "123456".toSet() && type != '5'
}

/** Streaming TAR reader: ustar, GNU long names ('L'), pax 'path' and 'size' records. */
class TarReader(private val input: InputStream) {
    private var remaining = 0L
    private var padding = 0L
    private var longName: String? = null
    private var paxPath: String? = null
    private var paxSize: Long? = null

    private fun corrupt(why: String): Nothing = throw ArchiveSafetyException(ArchiveSafetyException.Reason.CORRUPT, "not a valid TAR file: $why")

    private fun readBlock(): ByteArray? {
        val b = ByteArray(512)
        var got = 0
        while (got < 512) {
            val n = input.read(b, got, 512 - got)
            if (n < 0) { if (got == 0) return null; throw EOFException("truncated TAR header") }
            got += n
        }
        return b
    }

    private fun skipFully(n: Long) {
        var left = n
        val buf = ByteArray(8192)
        while (left > 0) {
            val r = input.read(buf, 0, minOf(left, buf.size.toLong()).toInt())
            if (r < 0) throw EOFException("truncated TAR data")
            left -= r
        }
    }

    private fun field(b: ByteArray, off: Int, len: Int): String {
        var end = off
        while (end < off + len && b[end].toInt() != 0) end++
        return String(b, off, end - off, Charsets.UTF_8)
    }

    private fun number(b: ByteArray, off: Int, len: Int): Long {
        if (b[off].toInt() and 0x80 != 0) { // GNU base-256
            var v = 0L
            for (i in off + 1 until off + len) { if (v ushr 55 != 0L) corrupt("size out of range"); v = (v shl 8) or (b[i].toLong() and 0xff) }
            return v
        }
        val t = field(b, off, len).trim()
        if (t.isEmpty()) return 0
        return t.toLongOrNull(8) ?: corrupt("bad number")
    }

    /** The next entry, or null at the end. The previous entry's unread data is skipped. */
    fun next(): TarEntry? {
        skipFully(remaining + padding)
        remaining = 0; padding = 0
        while (true) {
            val h = readBlock() ?: return null
            if (h.all { it.toInt() == 0 }) return null
            var sum = 0L
            for (i in 0 until 512) sum += if (i in 148..155) 32 else (h[i].toInt() and 0xff)
            if (number(h, 148, 8) != sum) corrupt("header checksum")
            val size = number(h, 124, 12)
            if (size < 0) corrupt("negative size")
            val type = (h[156].toInt() and 0xff).toChar()
            val pad = (512 - size % 512) % 512
            when (type) {
                'L', 'K', 'x', 'g' -> {
                    if (size > 1 shl 20) corrupt("extension header too large")
                    val data = ByteArray(size.toInt())
                    var got = 0
                    while (got < data.size) { val n = input.read(data, got, data.size - got); if (n < 0) throw EOFException("truncated TAR"); got += n }
                    skipFully(pad)
                    when (type) {
                        'L' -> longName = String(data, Charsets.UTF_8).trimEnd('\u0000')
                        'x' -> parsePax(data)
                        else -> {}
                    }
                    continue
                }
            }
            var name = field(h, 0, 100)
            val magic = field(h, 257, 5)
            if (magic == "ustar") { val prefix = field(h, 345, 155); if (prefix.isNotEmpty()) name = "$prefix/$name" }
            name = paxPath ?: longName ?: name
            val realSize = paxSize ?: size
            longName = null; paxPath = null; paxSize = null
            val e = TarEntry(name, if (type == '0' || type == '\u0000' || type == '7') realSize else 0, type, field(h, 157, 100))
            remaining = if (e.isFile) realSize else 0
            padding = if (e.isFile) (512 - realSize % 512) % 512 else 0
            return e
        }
    }

    private fun parsePax(data: ByteArray) {
        var i = 0
        while (i < data.size) {
            var sp = i
            while (sp < data.size && data[sp].toInt() != ' '.code) sp++
            val len = String(data, i, sp - i, Charsets.US_ASCII).toIntOrNull() ?: return
            if (len <= 0 || i + len > data.size) return
            val rec = String(data, sp + 1, i + len - sp - 2, Charsets.UTF_8)
            val k = rec.substringBefore('='); val v = rec.substringAfter('=', "")
            if (k == "path") paxPath = v
            if (k == "size") paxSize = v.toLongOrNull()
            i += len
        }
    }

    /** Stream of the current file entry's data. */
    fun data(): InputStream = object : InputStream() {
        override fun read(): Int { val b = ByteArray(1); return if (read(b, 0, 1) < 0) -1 else b[0].toInt() and 0xff }
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (len == 0) return 0
            if (remaining <= 0) return -1
            val n = input.read(b, off, minOf(len.toLong(), remaining).toInt())
            if (n < 0) throw EOFException("truncated TAR data")
            remaining -= n
            return n
        }
    }
}
