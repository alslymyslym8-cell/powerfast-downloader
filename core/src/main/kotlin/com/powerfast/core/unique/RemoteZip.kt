package com.powerfast.core.unique

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.CRC32
import java.util.zip.Inflater
import java.util.zip.InflaterInputStream

/** One file inside a ZIP archive (also APK, JAR, EPUB, DOCX…), from the archive's own list at its end. */
data class ZipItem(
    val name: String,
    val method: Int,
    val crc: Long,
    val packedSize: Long,
    val size: Long,
    /** Where its local header starts. */
    val headerAt: Long,
    val encrypted: Boolean,
) {
    val isFolder: Boolean get() = name.endsWith("/")
    val readable: Boolean get() = !encrypted && (method == 0 || method == 8)
}

/** R29: the list of a ZIP read from its last bytes, so nothing else has to be downloaded. ZIP64 is supported. */
class ZipList(val items: List<ZipItem>, /** First byte after the last entry: the list itself starts here. */ val listAt: Long, val size: Long) {
    /** [start of this entry, start of the next entry or of the list): header, data and trailing descriptor. */
    private val ends: Map<Long, Long> = (items.map { it.headerAt }.distinct().sorted() + listAt).zipWithNext().toMap()

    fun endOf(item: ZipItem): Long = ends.getValue(item.headerAt)

    companion object {
        private const val EOCD = 0x06054b50L
        private const val CENTRAL = 0x02014b50L
        private const val LOCAL = 0x04034b50L
        private const val MAX_LIST = 64L shl 20

        fun read(r: RangeReader): ZipList {
            val tailLen = minOf(r.size, 64L * 1024 + 22 + 20).toInt()
            if (tailLen < 22) throw IOException("not a ZIP archive")
            val tailAt = r.size - tailLen
            val tail = r.read(tailAt, tailLen)
            var e = tailLen - 22
            while (e >= 0 && !(Le.u32(tail, e) == EOCD && e + 22 + Le.u16(tail, e + 20) <= tailLen)) e--
            if (e < 0) throw IOException("not a ZIP archive, or its end is missing")
            var count = Le.u16(tail, e + 10).toLong()
            var size = Le.u32(tail, e + 12)
            var at = Le.u32(tail, e + 16)
            if (count == 0xFFFFL || size == 0xFFFFFFFFL || at == 0xFFFFFFFFL) {
                if (e < 20 || Le.u32(tail, e - 20) != 0x07064b50L) throw IOException("damaged ZIP64 archive")
                val z = Le.u64(tail, e - 12)
                if (z < 0 || z + 56 > r.size) throw IOException("damaged ZIP64 archive")
                val h = if (z >= tailAt) tail.copyOfRange((z - tailAt).toInt(), (z - tailAt).toInt() + 56) else r.read(z, 56)
                if (Le.u32(h, 0) != 0x06064b50L) throw IOException("damaged ZIP64 archive")
                count = Le.u64(h, 32); size = Le.u64(h, 40); at = Le.u64(h, 48)
            }
            if (at < 0 || size < 0 || at + size > r.size) throw IOException("damaged archive list")
            if (size > MAX_LIST) throw IOException("the archive list is too large")
            if (count == 0L || size == 0L) return ZipList(emptyList(), at, r.size)
            val list = if (at >= tailAt) tail.copyOfRange((at - tailAt).toInt(), (at - tailAt + size).toInt()) else r.read(at, size.toInt())
            return ZipList(parse(list, at), at, r.size)
        }

        private fun parse(b: ByteArray, listAt: Long): List<ZipItem> {
            val out = ArrayList<ZipItem>()
            var p = 0
            while (p + 46 <= b.size && Le.u32(b, p) == CENTRAL) {
                val flags = Le.u16(b, p + 8)
                val n = Le.u16(b, p + 28); val x = Le.u16(b, p + 30); val c = Le.u16(b, p + 32)
                if (p + 46 + n + x + c > b.size) throw IOException("damaged archive list")
                var packed = Le.u32(b, p + 20); var size = Le.u32(b, p + 24); var at = Le.u32(b, p + 42)
                // ZIP64 extra field: only the values that did not fit, in this order.
                var q = p + 46 + n
                val qe = q + x
                while (q + 4 <= qe) {
                    val id = Le.u16(b, q); val len = Le.u16(b, q + 2)
                    if (id == 1) {
                        var v = q + 4
                        val ve = minOf(v + len, qe)
                        fun next(old: Long): Long = if (old == 0xFFFFFFFFL && v + 8 <= ve) Le.u64(b, v).also { v += 8 } else old
                        size = next(size); packed = next(packed); at = next(at)
                    }
                    q += 4 + len
                }
                if (at < 0 || packed < 0 || size < 0 || at + 30 > listAt || packed > listAt) throw IOException("damaged archive list")
                // Without the UTF-8 flag the encoding is unknown; UTF-8 is tried first, as most tools write it anyway.
                out += ZipItem(name(b.copyOfRange(p + 46, p + 46 + n), flags and 0x800 != 0), Le.u16(b, p + 10), Le.u32(b, p + 16), packed, size, at, flags and 1 != 0)
                p += 46 + n + x + c
            }
            return out
        }

        private fun name(b: ByteArray, utf8: Boolean): String {
            if (utf8) return String(b, Charsets.UTF_8)
            return try {
                Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(b)).toString()
            } catch (e: java.nio.charset.CharacterCodingException) {
                runCatching { String(b, charset("IBM437")) }.getOrElse { String(b, Charsets.ISO_8859_1) }
            }
        }

        /** Where the data of an entry starts, from its local header. */
        internal fun dataAt(header: ByteArray, item: ZipItem): Long {
            if (Le.u32(header, 0) != LOCAL) throw IOException("damaged entry: ${item.name}")
            return item.headerAt + 30 + Le.u16(header, 26) + Le.u16(header, 28)
        }
    }
}

object RemoteZip {
    /** Fetches only [item] and writes it unpacked to [out]. The checksum is verified; nothing wrong is ever accepted. */
    fun extract(r: RangeReader, list: ZipList, item: ZipItem, out: OutputStream, onBytes: (Int) -> Unit = {}) {
        if (item.encrypted) throw IOException("${item.name} is encrypted")
        if (!item.readable) throw IOException("${item.name} uses a compression this app cannot read (${item.method})")
        // One request for header and data together: the header is skipped once its real length is known.
        val span = list.endOf(item) - item.headerAt
        r.open(item.headerAt, span).use { s ->
            val head = ByteArray(30)
            fill(s, head)
            skip(s, ZipList.dataAt(head, item) - item.headerAt - 30)
            unpack(s, item, out, onBytes)
        }
    }

    internal fun unpack(s: InputStream, item: ZipItem, out: OutputStream?, onBytes: (Int) -> Unit = {}) {
        val packed = Limited(s, item.packedSize)
        val inflater = if (item.method == 8) Inflater(true) else null
        val crc = CRC32()
        var n = 0L
        try {
            val data = if (inflater != null) InflaterInputStream(packed, inflater, 32 * 1024) else packed
            val buf = ByteArray(64 * 1024)
            while (true) {
                val k = data.read(buf)
                if (k < 0) break
                n += k
                if (n > item.size) throw IOException("${item.name} is larger than the archive says")
                crc.update(buf, 0, k)
                out?.write(buf, 0, k)
                onBytes(k)
            }
        } finally {
            inflater?.end()
        }
        if (n != item.size || crc.value != item.crc) throw IOException("${item.name} is damaged")
    }

    /**
     * A safe relative path for an entry, or null for a folder or a path that tries to leave the target folder
     * ("../", absolute paths, drive letters).
     */
    fun safePath(name: String): String? {
        if (name.endsWith("/")) return null
        val parts = name.replace('\\', '/').split('/')
        if (parts.any { it.isEmpty() || it == "." || it == ".." || ':' in it || '\u0000' in it }) return null
        return parts.joinToString("/")
    }

    private fun fill(s: InputStream, b: ByteArray) {
        var n = 0
        while (n < b.size) {
            val k = s.read(b, n, b.size - n)
            if (k < 0) throw IOException("damaged archive")
            n += k
        }
    }

    private fun skip(s: InputStream, count: Long) {
        if (count < 0) throw IOException("damaged archive")
        val b = ByteArray(4096)
        var left = count
        while (left > 0) {
            val k = s.read(b, 0, minOf(left, b.size.toLong()).toInt())
            if (k < 0) throw IOException("damaged archive")
            left -= k
        }
    }

    internal class Limited(private val s: InputStream, private var left: Long) : InputStream() {
        override fun read(): Int = if (left <= 0) -1 else s.read().also { if (it >= 0) left-- }
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (left <= 0) return -1
            val n = s.read(b, off, minOf(len.toLong(), left).toInt())
            if (n > 0) left -= n
            return n
        }
    }
}

/** R01: finds the damaged files inside a finished archive and fetches only their bytes again. */
object ArchiveRepair {
    data class Report(val checked: Int, val damaged: List<String>, val fetchedBytes: Long, val stillDamaged: List<String>, /** Encrypted or unknown compression. */ val unchecked: Int)

    class BlocksReader(private val b: Blocks) : RangeReader {
        override val size: Long get() = b.size
        override fun open(from: Long, length: Long): InputStream = object : InputStream() {
            var p = from
            val end = from + length
            override fun read(): Int { val x = ByteArray(1); return if (read(x, 0, 1) < 0) -1 else x[0].toInt() and 0xFF }
            override fun read(x: ByteArray, off: Int, len: Int): Int {
                if (p >= end) return -1
                val n = b.read(p, x, off, minOf(len.toLong(), end - p).toInt())
                if (n > 0) p += n
                return n
            }
        }
    }

    fun damaged(file: Blocks, list: ZipList, shouldStop: () -> Boolean = { false }, onProgress: (Int, Int) -> Unit = { _, _ -> }): List<ZipItem> {
        val r = BlocksReader(file)
        val files = list.items.filter { it.readable && !it.isFolder }
        return files.filterIndexed { i, item ->
            if (shouldStop()) throw IOException("stopped")
            onProgress(i, files.size)
            try {
                r.open(item.headerAt, list.endOf(item) - item.headerAt).use { s ->
                    val head = ByteArray(30)
                    var n = 0
                    while (n < 30) { val k = s.read(head, n, 30 - n); if (k < 0) return@filterIndexed true; n += k }
                    var skip = ZipList.dataAt(head, item) - item.headerAt - 30
                    val b = ByteArray(4096)
                    while (skip > 0) { val k = s.read(b, 0, minOf(skip, 4096L).toInt()); if (k < 0) return@filterIndexed true; skip -= k }
                    RemoteZip.unpack(s, item, null)
                }
                false
            } catch (e: IOException) {
                true
            }
        }
    }

    /** [remote] must serve the same file: the caller compares length and validator first. */
    fun repair(file: Blocks, remote: RangeReader, shouldStop: () -> Boolean = { false }, onProgress: (Int, Int) -> Unit = { _, _ -> }): Report {
        if (file.size != remote.size) throw IOException("the file on the site has another size (${remote.size} instead of ${file.size})")
        // The list of the site is the reference: the local one may be the damaged part.
        val list = ZipList.read(remote)
        val bad = damaged(file, list, shouldStop, onProgress)
        var fetched = 0L
        fun fetch(from: Long, to: Long) {
            if (to <= from) return
            remote.open(from, to - from).use { it.copyInto(file, from, to - from) }
            fetched += to - from
        }
        // Neighbouring damaged files go into one request.
        val spans = ArrayList<LongArray>()
        for (i in bad.sortedBy { it.headerAt }) {
            val end = list.endOf(i)
            val last = spans.lastOrNull()
            if (last != null && i.headerAt <= last[1]) last[1] = maxOf(last[1], end) else spans += longArrayOf(i.headerAt, end)
        }
        for (s in spans) {
            if (shouldStop()) throw IOException("stopped")
            fetch(s[0], s[1])
        }
        val localList = runCatching { ZipList.read(BlocksReader(file)).items == list.items }.getOrDefault(false)
        if (!localList) fetch(list.listAt, remote.size)
        val files = list.items.filter { !it.isFolder }
        val still = if (bad.isEmpty()) emptyList() else {
            val again = damaged(file, ZipList(list.items, list.listAt, list.size), shouldStop)
            again.map { it.name }
        }
        return Report(files.count { it.readable }, bad.map { it.name } + if (localList) emptyList() else listOf("(list)"), fetched, still, files.count { !it.readable })
    }
}

/**
 * R03, R31, X21: a new version of a ZIP or APK built from the old copy. Files that did not change are copied from the
 * phone; only the rest is fetched. The server needs no support beyond byte ranges.
 */
object ZipDelta {
    /** A piece of the new file: from the old file at [oldAt], or from the site when [oldAt] is null. */
    data class Part(val at: Long, val length: Long, val oldAt: Long?)

    data class Plan(val parts: List<Part>, val size: Long) {
        val reused: Long get() = parts.filter { it.oldAt != null }.sumOf { it.length }
        val fetched: Long get() = size - reused
    }

    /** Smaller files are not worth a request of their own. */
    const val MIN_REUSE = 64L * 1024

    fun plan(old: Blocks, remote: RangeReader): Plan {
        val oldReader = ArchiveRepair.BlocksReader(old)
        val oldList = ZipList.read(oldReader)
        val newList = ZipList.read(remote)
        fun key(i: ZipItem) = listOf(i.crc, i.packedSize, i.size, i.method.toLong())
        val have = oldList.items.filter { it.packedSize >= MIN_REUSE }.associateBy(::key)
        val reuse = newList.items.filter { it.packedSize >= MIN_REUSE }.sortedBy { it.headerAt }.mapNotNull { n -> have[key(n)]?.let { n to it } }
        val parts = ArrayList<Part>()
        var at = 0L
        for ((n, o) in reuse) {
            if (n.headerAt < at) continue
            val newData = ZipList.dataAt(remote.read(n.headerAt, 30), n)
            val oldData = ZipList.dataAt(old.bytes(o.headerAt, 30), o)
            if (newData + n.packedSize > newList.endOf(n)) throw IOException("damaged entry: ${n.name}")
            if (newData > at) parts += Part(at, newData - at, null)
            parts += Part(newData, n.packedSize, oldData)
            at = newData + n.packedSize
        }
        if (at < remote.size) parts += Part(at, remote.size - at, null)
        return Plan(parts, remote.size)
    }

    /** Puts the new file together in [target] without checking it. */
    fun copy(plan: Plan, old: Blocks, remote: RangeReader, target: Blocks, shouldStop: () -> Boolean = { false }, onProgress: (Long) -> Unit = {}) {
        var done = 0L
        val oldReader = ArchiveRepair.BlocksReader(old)
        for (p in plan.parts) {
            val source = if (p.oldAt != null) oldReader.open(p.oldAt, p.length) else remote.open(p.at, p.length)
            source.use {
                it.copyInto(target, p.at, p.length) { n ->
                    if (shouldStop()) throw IOException("stopped")
                    done += n
                    onProgress(done)
                }
            }
        }
    }

    /** Builds the new file in [target] and checks every file in it; throws when anything does not fit. */
    fun build(plan: Plan, old: Blocks, remote: RangeReader, target: Blocks, shouldStop: () -> Boolean = { false }, onProgress: (Long) -> Unit = {}) {
        copy(plan, old, remote, target, shouldStop, onProgress)
        val list = ZipList.read(ArchiveRepair.BlocksReader(target))
        val bad = ArchiveRepair.damaged(target, list, shouldStop)
        if (bad.isNotEmpty()) throw IOException("the rebuilt file failed its check: ${bad.first().name}")
    }
}
