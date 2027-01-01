package com.powerfast.core.unique

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * Turns many neighbouring reads into one request: a read that starts a little after the last one continues on the same
 * answer. A broken connection is opened again where it stopped.
 */
class ForwardReader(private val from: RangeReader, private val tries: Int = 5, private val pauseMs: Long = 1_000) : RangeReader, AutoCloseable {
    override val size: Long get() = from.size
    private var open: InputStream? = null
    private var at = 0L

    override fun open(from: Long, length: Long): InputStream {
        require(from >= 0 && length >= 0 && from + length <= size) { "range $from+$length outside $size" }
        if (open == null || from < at || from - at > GAP) { close(); at = from }
        while (at < from) if (take(ByteArray(minOf(8192L, from - at).toInt()), 0, minOf(8192L, from - at).toInt()) < 0) throw IOException("end of data at $at")
        return object : InputStream() {
            private var left = length
            override fun read(): Int { val b = ByteArray(1); return if (read(b, 0, 1) < 0) -1 else b[0].toInt() and 0xFF }
            override fun read(b: ByteArray, off: Int, len: Int): Int {
                if (len == 0) return 0
                if (left <= 0) return -1
                val n = take(b, off, minOf(len.toLong(), left).toInt())
                if (n > 0) left -= n
                return n
            }
        }
    }

    private fun take(b: ByteArray, off: Int, len: Int): Int {
        var failed = 0
        while (true) {
            try {
                if (at >= size) return -1
                val s = open ?: from.open(at, size - at).also { open = it }
                val n = s.read(b, off, len)
                if (n > 0) { at += n; return n }
                throw IOException("the connection ended early")
            } catch (e: IOException) {
                close()
                if (++failed >= tries) throw e
                Thread.sleep(pauseMs * failed)
            }
        }
    }

    override fun close() {
        open?.let { runCatching { it.close() } }
        open = null
    }

    private companion object {
        const val GAP = 256L * 1024
    }
}

/** One file of a TAR archive. */
data class TarItem(val name: String, val size: Long, val isFile: Boolean)

/** X17: reads a TAR archive (ustar, GNU long names, pax) from a stream, one file after another, without keeping it. */
class TarStream(private val input: InputStream) {
    private var left = 0L
    private var pad = 0L

    /** The next entry, or null at the end. What was not read of the last one is skipped. */
    fun next(): TarItem? {
        skip(left + pad)
        left = 0; pad = 0
        var longName: String? = null
        var longSize: Long? = null
        while (true) {
            val h = ByteArray(512)
            if (!fill(h)) return null
            if (h.all { it.toInt() == 0 }) return null
            val sum = octal(h, 148, 8)
            val real = h.indices.sumOf { i -> if (i in 148..155) 32L else (h[i].toLong() and 0xFF) }
            if (sum != real) throw IOException("damaged TAR archive")
            val size = octal(h, 124, 12)
            val type = h[156].toInt().toChar()
            if (type == 'L' || type == 'x' || type == 'g') {
                if (size > 1 shl 20) throw IOException("damaged TAR archive")
                val d = ByteArray(size.toInt())
                if (!fill(d)) throw IOException("the TAR archive ends early")
                skip(-size and 511)
                if (type == 'L') longName = text(d, 0, d.size)
                if (type == 'x') pax(d).let { p -> p["path"]?.let { longName = it }; p["size"]?.toLongOrNull()?.let { longSize = it } }
                continue
            }
            val prefix = if (text(h, 257, 5) == "ustar" && h[262].toInt() == 0) text(h, 345, 155) else ""
            val name = longName ?: text(h, 0, 100).let { if (prefix.isEmpty()) it else "$prefix/$it" }
            val file = type == '0' || type == '\u0000' || type == '7'
            val n = longSize ?: size
            if (n < 0) throw IOException("damaged TAR archive")
            left = if (type in "123456") 0 else n
            pad = -left and 511
            return TarItem(name, if (file) n else 0, file && !name.endsWith("/"))
        }
    }

    fun copyTo(out: OutputStream, onBytes: (Int) -> Unit = {}) {
        val b = ByteArray(64 * 1024)
        while (left > 0) {
            val n = input.read(b, 0, minOf(b.size.toLong(), left).toInt())
            if (n < 0) throw IOException("the TAR archive ends early")
            left -= n
            out.write(b, 0, n)
            onBytes(n)
        }
    }

    private fun fill(b: ByteArray): Boolean {
        var n = 0
        while (n < b.size) {
            val k = input.read(b, n, b.size - n)
            if (k < 0) { if (n == 0) return false; throw IOException("the TAR archive ends early") }
            n += k
        }
        return true
    }

    private fun skip(count: Long) {
        var n = count
        val b = ByteArray(8192)
        while (n > 0) { val k = input.read(b, 0, minOf(n, 8192L).toInt()); if (k < 0) throw IOException("the TAR archive ends early"); n -= k }
    }

    private companion object {
        fun text(b: ByteArray, at: Int, len: Int): String {
            var e = at
            while (e < at + len && b[e].toInt() != 0) e++
            return String(b, at, e - at, Charsets.UTF_8)
        }

        fun octal(b: ByteArray, at: Int, len: Int): Long {
            // GNU base-256 for sizes over 8 GB.
            if (b[at].toInt() and 0x80 != 0) { var v = (b[at].toLong() and 0x7F); for (i in at + 1 until at + len) v = (v shl 8) or (b[i].toLong() and 0xFF); return v }
            return text(b, at, len).trim().ifEmpty { "0" }.toLongOrNull(8) ?: throw IOException("damaged TAR archive")
        }

        fun pax(d: ByteArray): Map<String, String> {
            val out = HashMap<String, String>()
            var p = 0
            while (p < d.size) {
                var e = p
                while (e < d.size && d[e].toInt() != ' '.code) e++
                val len = String(d, p, e - p, Charsets.US_ASCII).toIntOrNull() ?: break
                if (len <= 0 || p + len > d.size || p + len - 1 < e + 1) break
                val kv = String(d, e + 1, p + len - e - 2, Charsets.UTF_8)
                out[kv.substringBefore('=')] = kv.substringAfter('=', "")
                p += len
            }
            return out
        }
    }
}
