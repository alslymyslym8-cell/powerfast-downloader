package com.powerfast.innovations.datacost

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.util.zip.CRC32
import java.util.zip.Inflater
import java.util.zip.ZipInputStream

/**
 * N-025 — remote archive file picker: list a remote ZIP from its tail (central directory) and fetch one entry
 * with a single ranged request. N-023 — archive-aware delta. N-026 — streaming extraction.
 * Encrypted entries are listed but never opened here (no password handling, no circumvention).
 */
object RemoteZip {
    data class Entry(val name: String, val method: Int, val crc: Long, val compressedSize: Long, val size: Long, val localHeaderOffset: Long,
        val encrypted: Boolean, val directory: Boolean, /** Raw central record without the offset field: equal bytes = same entry. */ val identity: String)
    data class Listing(val entries: List<Entry>, val centralDirectoryOffset: Long, val centralDirectorySize: Long, val totalBytes: Long, val zip64: Boolean)
    data class Range(val start: Long, val endInclusive: Long) { val length: Long get() = endInclusive - start + 1 }

    const val TAIL_PROBE: Long = 64 * 1024

    private fun u16(b: ByteArray, i: Int) = (b[i].toInt() and 255) or ((b[i + 1].toInt() and 255) shl 8)
    private fun u32(b: ByteArray, i: Int) = u16(b, i).toLong() or (u16(b, i + 2).toLong() shl 16)
    private fun u64(b: ByteArray, i: Int) = u32(b, i) or (u32(b, i + 4) shl 32)

    sealed class Probe {
        data class Done(val listing: Listing) : Probe()
        /** The central directory starts before the probed tail: fetch this range (ends at the file end) and call again. */
        data class NeedMore(val range: Range) : Probe()
        data class NotZip(val reason: String) : Probe()
    }

    /** [tail] = the last bytes of the file, [totalBytes] = remote length. Cost ≤ central directory + 64 KB. */
    fun list(tail: ByteArray, totalBytes: Long): Probe {
        var eocd = -1
        for (i in tail.size - 22 downTo maxOf(0, tail.size - 22 - 65535)) if (u32(tail, i) == 0x06054b50L) { eocd = i; break }
        if (eocd < 0) return Probe.NotZip("no end-of-central-directory record in the last ${tail.size} bytes")
        var count = u16(tail, eocd + 10).toLong(); var cdSize = u32(tail, eocd + 12); var cdOff = u32(tail, eocd + 16); var zip64 = false
        if (count == 0xFFFFL || cdSize == 0xFFFFFFFFL || cdOff == 0xFFFFFFFFL) {
            val loc = eocd - 20
            if (loc < 0 || u32(tail, loc) != 0x07064b50L) return Probe.NotZip("ZIP64 locator missing")
            val z = u64(tail, loc + 8) - (totalBytes - tail.size)
            if (z < 0) return Probe.NeedMore(Range(u64(tail, loc + 8), totalBytes - 1))
            val zi = z.toInt(); if (zi + 56 > tail.size || u32(tail, zi) != 0x06064b50L) return Probe.NotZip("bad ZIP64 record")
            count = u64(tail, zi + 32); cdSize = u64(tail, zi + 40); cdOff = u64(tail, zi + 48); zip64 = true
        }
        if (cdOff < 0 || cdSize < 0 || cdOff + cdSize > totalBytes) return Probe.NotZip("central directory outside the file")
        val base = totalBytes - tail.size
        if (cdOff < base) return Probe.NeedMore(Range(cdOff, totalBytes - 1))
        var p = (cdOff - base).toInt(); val end = p + cdSize.toInt(); val out = ArrayList<Entry>()
        while (p + 46 <= end && out.size < count) {
            if (u32(tail, p) != 0x02014b50L) return Probe.NotZip("bad central record")
            val flags = u16(tail, p + 8); val method = u16(tail, p + 10); val crc = u32(tail, p + 16)
            var csize = u32(tail, p + 20); var size = u32(tail, p + 24); val n = u16(tail, p + 28); val m = u16(tail, p + 30); val k = u16(tail, p + 32); var off = u32(tail, p + 42)
            if (p + 46 + n + m + k > end) return Probe.NotZip("truncated central record")
            val name = String(tail, p + 46, n, if (flags and 0x800 != 0) Charsets.UTF_8 else charset(tail, p + 46, n))
            var x = p + 46 + n; val xEnd = x + m
            while (x + 4 <= xEnd) { val id = u16(tail, x); val len = u16(tail, x + 2)
                if (id == 1) { var q = x + 4
                    if (size == 0xFFFFFFFFL && q + 8 <= xEnd) { size = u64(tail, q); q += 8 }
                    if (csize == 0xFFFFFFFFL && q + 8 <= xEnd) { csize = u64(tail, q); q += 8 }
                    if (off == 0xFFFFFFFFL && q + 8 <= xEnd) { off = u64(tail, q) } }
                x += 4 + len }
            val idBytes = tail.copyOfRange(p, p + 42) + tail.copyOfRange(p + 46, p + 46 + n + m)
            out += Entry(name, method, crc, csize, size, off, flags and 1 != 0, name.endsWith("/"), com.powerfast.innovations.common.Hashes.sha256Hex(idBytes))
            p += 46 + n + m + k
        }
        return Probe.Done(Listing(out, cdOff, cdSize, totalBytes, zip64))
    }
    /** Names without the UTF-8 flag: valid UTF-8 is read as UTF-8 (Arabic names from common tools), else CP437-like Latin-1. */
    private fun charset(b: ByteArray, off: Int, len: Int) = try { Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(b, off, len)); Charsets.UTF_8 } catch (e: Exception) { Charsets.ISO_8859_1 }

    /** One ranged request covering the entry's local header and data: ends where the next record (or the directory) starts. */
    fun recordRange(l: Listing, e: Entry): Range {
        val next = l.entries.map { it.localHeaderOffset }.filter { it > e.localHeaderOffset }.minOrNull() ?: l.centralDirectoryOffset
        return Range(e.localHeaderOffset, next - 1)
    }
    fun cost(l: Listing, selected: List<Entry>): Long = selected.sumOf { recordRange(l, it).length }

    class EntryException(message: String) : IllegalStateException(message)

    /** Decodes the bytes of [recordRange] into the entry's content, checking size and CRC-32. */
    fun extract(e: Entry, record: ByteArray, out: OutputStream) {
        if (e.encrypted) throw EntryException("encrypted entry: not opened")
        if (record.size < 30 || u32(record, 0) != 0x04034b50L) throw EntryException("bad local header")
        val start = 30 + u16(record, 26) + u16(record, 28)
        if (start + e.compressedSize > record.size) throw EntryException("record shorter than the entry")
        val crc = CRC32(); var written = 0L
        when (e.method) {
            0 -> { out.write(record, start, e.compressedSize.toInt()); crc.update(record, start, e.compressedSize.toInt()); written = e.compressedSize }
            8 -> { val inf = Inflater(true); inf.setInput(record, start, e.compressedSize.toInt()); val buf = ByteArray(64 * 1024)
                try { while (!inf.finished()) { val n = inf.inflate(buf); if (n == 0 && (inf.needsInput() || inf.needsDictionary())) break
                    written += n; if (written > e.size) throw EntryException("entry larger than declared"); out.write(buf, 0, n); crc.update(buf, 0, n) } } finally { inf.end() } }
            else -> throw EntryException("compression method ${e.method} is not supported")
        }
        if (written != e.size) throw EntryException("size mismatch"); if (crc.value != e.crc) throw EntryException("CRC mismatch")
    }

    /** Safe relative path for an entry (no absolute paths, no "..", no drive letters); null = refuse. */
    fun safePath(name: String): String? {
        val parts = name.replace('\\', '/').split('/').filter { it.isNotEmpty() && it != "." }
        if (parts.isEmpty() || parts.any { it == ".." || it.contains(':') || it.any { c -> c < ' ' } } || name.startsWith("/")) return null
        return parts.joinToString("/")
    }
}

/** N-023 — archive-aware delta without server support. */
object ZipDelta {
    sealed class Step { abstract val remoteOffset: Long; abstract val length: Long
        data class CopyLocal(val localOffset: Long, override val remoteOffset: Long, override val length: Long) : Step()
        data class Fetch(override val remoteOffset: Long, override val length: Long) : Step() }
    data class Plan(val steps: List<Step>, val fetchBytes: Long, val reusedBytes: Long, val totalBytes: Long)

    /**
     * An entry is reused only when its central record is byte-identical (name, CRC, sizes, method, time, extra)
     * and its whole record has the same length in both files. Everything else (changed entries, gaps, the
     * directory) is fetched. The rebuilt file must still be verified against the remote hash by the caller.
     */
    fun plan(local: RemoteZip.Listing, remote: RemoteZip.Listing): Plan {
        val localBy = local.entries.groupBy { it.identity }
        val steps = ArrayList<Step>(); var pos = 0L
        for (e in remote.entries.sortedBy { it.localHeaderOffset }) {
            val r = RemoteZip.recordRange(remote, e)
            val le = localBy[e.identity]?.firstOrNull { RemoteZip.recordRange(local, it).length == r.length } ?: continue
            if (r.start < pos) continue
            if (r.start > pos) steps += Step.Fetch(pos, r.start - pos)
            steps += Step.CopyLocal(le.localHeaderOffset, r.start, r.length); pos = r.endInclusive + 1
        }
        if (pos < remote.totalBytes) steps += Step.Fetch(pos, remote.totalBytes - pos)
        val merged = ArrayList<Step>()
        for (s in steps) { val last = merged.lastOrNull()
            if (s is Step.Fetch && last is Step.Fetch) merged[merged.size - 1] = Step.Fetch(last.remoteOffset, last.length + s.length) else merged += s }
        return Plan(merged, merged.filterIsInstance<Step.Fetch>().sumOf { it.length }, merged.filterIsInstance<Step.CopyLocal>().sumOf { it.length }, remote.totalBytes)
    }

    /** Builds the new file; [fetch] returns exactly the requested remote range. Returns the SHA-256 of the result. */
    fun apply(plan: Plan, localFile: File, target: File, fetch: (offset: Long, length: Long) -> ByteArray): String {
        val md = java.security.MessageDigest.getInstance("SHA-256")
        RandomAccessFile(localFile, "r").use { src -> target.outputStream().buffered().use { out ->
            val buf = ByteArray(64 * 1024)
            for (s in plan.steps) when (s) {
                is Step.Fetch -> { val b = fetch(s.remoteOffset, s.length); check(b.size.toLong() == s.length) { "short range" }; out.write(b); md.update(b) }
                is Step.CopyLocal -> { src.seek(s.localOffset); var left = s.length
                    while (left > 0) { val n = src.read(buf, 0, minOf(buf.size.toLong(), left).toInt()); check(n > 0) { "local file truncated" }; out.write(buf, 0, n); md.update(buf, 0, n); left -= n } }
            } } }
        return com.powerfast.innovations.common.Hashes.hex(md.digest())
    }
}

/** N-026 — streaming extraction on low-storage phones: unpack while the archive arrives; resume after the last completed entry. */
object StreamingExtraction {
    sealed class Refusal(val reason: String) { object SolidRar : Refusal("RAR archives cannot be unpacked while downloading"); object SevenZip : Refusal("7z archives cannot be unpacked while downloading (index at the end / solid blocks)") }

    fun refusal(head: ByteArray): Refusal? = when {
        head.size >= 6 && head[0] == 'R'.code.toByte() && head[1] == 'a'.code.toByte() && head[2] == 'r'.code.toByte() && head[3] == '!'.code.toByte() -> Refusal.SolidRar
        head.size >= 6 && head[0] == '7'.code.toByte() && head[1] == 'z'.code.toByte() && head[2] == 0xBC.toByte() && head[3] == 0xAF.toByte() -> Refusal.SevenZip
        else -> null
    }

    data class Progress(val completedEntries: Int, val bytesWritten: Long, val skippedUnsafe: List<String>)

    /**
     * Unpacks [input] (a ZIP read front to back) into [destination]. [alreadyCompleted] entries are skipped
     * without writing (resume after a kill); [onEntryDone] is the journal hook (entry index is durable after it returns).
     * Entries with unsafe paths are skipped and reported; nothing is ever written outside [destination].
     */
    fun extract(input: InputStream, destination: File, alreadyCompleted: Int = 0, maxTotalBytes: Long = Long.MAX_VALUE, onEntryDone: (index: Int, name: String) -> Unit = { _, _ -> }): Progress {
        val root = destination.canonicalFile; root.mkdirs()
        var index = 0; var written = 0L; val skipped = ArrayList<String>(); val buf = ByteArray(64 * 1024)
        ZipInputStream(input).use { zin ->
            while (true) {
                val e = zin.nextEntry ?: break
                val rel = RemoteZip.safePath(e.name)
                if (index >= alreadyCompleted) {
                    if (rel == null) skipped += e.name
                    else { val f = File(root, rel)
                        if (!f.canonicalPath.startsWith(root.path + File.separator)) skipped += e.name
                        else if (e.isDirectory) f.mkdirs()
                        else { f.parentFile?.mkdirs(); val tmp = File(f.path + ".pfpart")
                            tmp.outputStream().use { o -> while (true) { val n = zin.read(buf); if (n < 0) break; written += n
                                if (written > maxTotalBytes) { o.close(); tmp.delete(); throw IllegalStateException("archive expands beyond the allowed size") }; o.write(buf, 0, n) } }
                            if (f.exists()) f.delete(); check(tmp.renameTo(f)) { "cannot finish ${f.name}" } } }
                    onEntryDone(index, e.name)
                }
                index++
            }
        }
        return Progress(index, written, skipped)
    }
    /** Peak storage estimate: the extracted content plus one entry in flight, never archive + content together. */
    fun peakBytes(extractedTotal: Long, largestEntry: Long): Long = extractedTotal + minOf(largestEntry, extractedTotal / 10 + 1)
    @Suppress("unused") private fun unused(o: ByteArrayOutputStream) = o
}
