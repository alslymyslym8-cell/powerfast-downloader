package com.powerfast.core.unique

import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportRequest
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.IOException
import java.io.InputStream

/** Random access to a file that is somewhere else. Every call may be a request, so callers ask for few, large pieces. */
interface RangeReader {
    val size: Long

    /** The bytes [from, from + length); the caller closes the stream. */
    fun open(from: Long, length: Long): InputStream

    fun read(from: Long, length: Int): ByteArray = open(from, length.toLong()).use { s ->
        val out = ByteArray(length)
        var n = 0
        while (n < length) {
            val r = s.read(out, n, length - n)
            if (r < 0) throw EOFException("end of data at ${from + n}")
            n += r
        }
        out
    }
}

/** [RangeReader] over HTTP. [validator] goes out as If-Range, so two versions of a file are never mixed. */
class HttpRangeReader(
    private val transport: Transport,
    private val url: String,
    override val size: Long,
    private val validator: String?,
    /** Lets the caller stop a running request. */
    private val onCall: (com.powerfast.core.transport.TransportCall) -> Unit = {},
) : RangeReader {
    override fun open(from: Long, length: Long): InputStream {
        require(from >= 0 && length > 0 && from + length <= size) { "range $from+$length outside $size" }
        val call = transport.newCall(TransportRequest(url, from, from + length - 1, validator))
        onCall(call)
        val r = call.execute()
        val range = r.header("Content-Range")
        if (r.code != 206 || range?.startsWith("bytes $from-") != true) {
            r.close()
            throw IOException(if (r.code == 200) "the file on the site changed, or the site does not allow parts" else "HTTP ${r.code}")
        }
        return object : java.io.FilterInputStream(r.body) {
            override fun close() = r.close()
        }
    }
}

/** A local file or an open descriptor, readable and writable at any place. */
interface Blocks {
    val size: Long
    fun read(position: Long, into: ByteArray, offset: Int, length: Int): Int
    fun write(position: Long, from: ByteArray, offset: Int, length: Int)
}

class ChannelBlocks(private val channel: java.nio.channels.FileChannel) : Blocks {
    override val size: Long get() = channel.size()

    override fun read(position: Long, into: ByteArray, offset: Int, length: Int): Int = channel.read(java.nio.ByteBuffer.wrap(into, offset, length), position)

    override fun write(position: Long, from: ByteArray, offset: Int, length: Int) {
        val b = java.nio.ByteBuffer.wrap(from, offset, length)
        var p = position
        while (b.hasRemaining()) p += channel.write(b, p)
    }
}

internal fun Blocks.bytes(position: Long, length: Int): ByteArray {
    val out = ByteArray(length)
    var n = 0
    while (n < length) {
        val r = read(position + n, out, n, length - n)
        if (r < 0) throw EOFException("end of file at ${position + n}")
        n += r
    }
    return out
}

internal fun InputStream.copyInto(target: Blocks, at: Long, length: Long, onBytes: (Int) -> Unit = {}) {
    val buf = ByteArray(64 * 1024)
    var pos = at
    val end = at + length
    while (pos < end) {
        val n = read(buf, 0, minOf(buf.size.toLong(), end - pos).toInt())
        if (n < 0) throw EOFException("end of data at $pos")
        target.write(pos, buf, 0, n)
        pos += n
        onBytes(n)
    }
}

/** Little-endian reads for ZIP, big-endian for MP4. */
internal object Le {
    fun u16(b: ByteArray, o: Int): Int = (b[o].toInt() and 0xFF) or ((b[o + 1].toInt() and 0xFF) shl 8)
    fun u32(b: ByteArray, o: Int): Long = u16(b, o).toLong() or (u16(b, o + 2).toLong() shl 16)
    fun u64(b: ByteArray, o: Int): Long = u32(b, o) or (u32(b, o + 4) shl 32)
}

internal object Be {
    fun u32(b: ByteArray, o: Int): Long = ((b[o].toLong() and 0xFF) shl 24) or ((b[o + 1].toLong() and 0xFF) shl 16) or ((b[o + 2].toLong() and 0xFF) shl 8) or (b[o + 3].toLong() and 0xFF)
    fun u64(b: ByteArray, o: Int): Long = (u32(b, o) shl 32) or u32(b, o + 4)
    fun out() = ByteArrayOutputStream()
    fun ByteArrayOutputStream.p32(v: Long) { write((v ushr 24).toInt()); write((v ushr 16).toInt()); write((v ushr 8).toInt()); write(v.toInt()) }
    fun ByteArrayOutputStream.p64(v: Long) { p32(v ushr 32); p32(v and 0xFFFFFFFFL) }
}
