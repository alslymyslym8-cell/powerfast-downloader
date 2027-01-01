package com.powerfast.core.unique

import java.io.BufferedInputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.GZIPInputStream

/**
 * R27: the part that reads an archive of a stranger, apart from the part that writes files. [run] works in a process
 * without any rights (Android isolatedProcess); everything it says goes through [Checked] on the trusted side.
 */
object Unpacker {
    enum class Kind { ZIP, TAR, TAR_GZ }

    interface Sink {
        fun begin(name: String, size: Long)
        fun data(b: ByteArray, off: Int, len: Int)
        fun end()
    }

    fun kindOf(fileName: String): Kind = fileName.lowercase().let { if (it.endsWith(".tar.gz") || it.endsWith(".tgz")) Kind.TAR_GZ else if (it.endsWith(".tar")) Kind.TAR else Kind.ZIP }

    fun run(kind: Kind, reader: RangeReader, sink: Sink) {
        val out = object : OutputStream() {
            override fun write(b: Int) = sink.data(byteArrayOf(b.toByte()), 0, 1)
            override fun write(b: ByteArray, off: Int, len: Int) { if (len > 0) sink.data(b, off, len) }
        }
        if (kind == Kind.ZIP) {
            val list = ZipList.read(reader)
            val all = list.items.filter { !it.isFolder }.sortedBy { it.headerAt }
            all.firstOrNull { !it.readable }?.let { throw IOException("${it.name.take(80)} is encrypted or packed in an unsupported way") }
            for (e in all) { sink.begin(e.name, e.size); RemoteZip.extract(reader, list, e, out) { }; sink.end() }
        } else {
            val raw = reader.open(0, reader.size)
            val tar = TarStream(if (kind == Kind.TAR_GZ) GZIPInputStream(raw, 64 * 1024) else BufferedInputStream(raw, 64 * 1024))
            while (true) {
                val e = tar.next() ?: break
                if (e.isFile) { sink.begin(e.name, e.size); tar.copyTo(out); sink.end() }
            }
        }
    }

    /** The trusted side: a name must stay in the folder, and no more bytes may come than were announced. */
    class Checked(private val open: (path: String, size: Long) -> OutputStream, private val done: (path: String) -> Unit, private val maxFiles: Int = 200_000) : Sink, AutoCloseable {
        private var out: OutputStream? = null
        private var path = ""
        private var left = 0L
        var files = 0; private set

        override fun begin(name: String, size: Long) {
            if (out != null) throw IOException("the unpacker mixed two files")
            if (size < 0) throw IOException("a file in the archive has no size")
            if (files >= maxFiles) throw IOException("the archive has too many files")
            path = RemoteZip.safePath(name) ?: throw IOException("unsafe name in the archive: ${name.take(80)}")
            left = size
            out = open(path, size)
        }

        override fun data(b: ByteArray, off: Int, len: Int) {
            val o = out ?: throw IOException("data without a file")
            if (len > left) throw IOException("${path.take(80)} is larger than the archive says")
            left -= len
            o.write(b, off, len)
        }

        override fun end() {
            val o = out ?: throw IOException("the end of no file")
            out = null
            o.close()
            if (left != 0L) throw IOException("${path.take(80)} is smaller than the archive says")
            done(path)
            files++
        }

        override fun close() { out?.close(); out = null }
    }

    /** A reader for the process without rights: every piece is asked for from the trusted side. */
    class Asked(override val size: Long, private val piece: (at: Long, length: Int) -> ByteArray) : RangeReader {
        override fun open(from: Long, length: Long): InputStream {
            if (from < 0 || length < 0 || from + length > size) throw IOException("outside the file")
            return object : InputStream() {
                private var at = from
                private val end = from + length
                private var b = ByteArray(0)
                private var p = 0
                private fun fill(): Boolean {
                    if (p < b.size) return true
                    if (at >= end) return false
                    b = piece(at, minOf(PIECE.toLong(), end - at).toInt())
                    if (b.isEmpty()) throw IOException("the file ended early")
                    at += b.size; p = 0
                    return true
                }
                override fun read(): Int = if (fill()) b[p++].toInt() and 0xFF else -1
                override fun read(t: ByteArray, off: Int, len: Int): Int {
                    if (len == 0) return 0
                    if (!fill()) return -1
                    val n = minOf(len, b.size - p)
                    System.arraycopy(b, p, t, off, n); p += n
                    return n
                }
            }
        }
    }

    /** The size of one message between the two processes; Android allows about 1 MB for all of them together. */
    const val PIECE = 128 * 1024
}
