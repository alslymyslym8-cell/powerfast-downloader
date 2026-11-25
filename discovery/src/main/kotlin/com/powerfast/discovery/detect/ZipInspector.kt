package com.powerfast.discovery.detect

import com.powerfast.discovery.util.Bytes

data class ZipEntryInfo(
    val name: String,
    val encrypted: Boolean,
    val method: Int,
    val compressedSize: Long,
    val uncompressedSize: Long,
    val fromCentralDirectory: Boolean,
)

data class ZipListing(
    val entries: List<ZipEntryInfo>,
    /** Content of a stored `mimetype` first entry (ODF, EPUB, OpenRaster, Krita), if visible. */
    val mimetype: String?,
    /** True when the entry list comes from a complete central directory. */
    val complete: Boolean,
    val notes: List<String>,
) {
    val names: List<String> get() = entries.map { it.name }
    val anyEncrypted: Boolean get() = entries.any { it.encrypted }
    val anyAes: Boolean get() = entries.any { it.method == 99 }
}

/**
 * Reads ZIP entry names without decompressing anything: local file headers found in the head
 * bytes, and the central directory when the tail bytes contain it. Sizes are bounded by the input;
 * nothing is extracted (Directive §16: no extraction without limits; here: no extraction at all).
 */
object ZipInspector {
    private val LFH = byteArrayOf(0x50, 0x4B, 0x03, 0x04)
    private val CDH = byteArrayOf(0x50, 0x4B, 0x01, 0x02)
    private val EOCD = byteArrayOf(0x50, 0x4B, 0x05, 0x06)
    const val MAX_ENTRIES = 10_000

    fun looksLikeZip(head: ByteArray): Boolean = Bytes.startsWith(head, LFH) || Bytes.startsWith(head, EOCD) ||
        Bytes.startsWith(head, byteArrayOf(0x50, 0x4B, 0x07, 0x08))

    fun inspect(head: ByteArray, tail: ByteArray?): ZipListing? {
        val notes = ArrayList<String>()
        val central = tail?.let { central(it, notes) }
        val local = local(head, notes)
        if (central == null && local.first.isEmpty()) return null
        val entries = central ?: local.first
        return ZipListing(entries, local.second, central != null, notes)
    }

    /** Walks local file headers from offset 0 while they fit in [head]. Returns entries and the stored mimetype. */
    private fun local(head: ByteArray, notes: MutableList<String>): Pair<List<ZipEntryInfo>, String?> {
        val out = ArrayList<ZipEntryInfo>()
        var mimetype: String? = null
        var p = 0
        if (Bytes.startsWith(head, byteArrayOf(0x50, 0x4B, 0x07, 0x08))) p = 4
        while (out.size < MAX_ENTRIES && Bytes.startsWith(head, LFH, p)) {
            val flags = Bytes.u16le(head, p + 6) ?: break
            val method = Bytes.u16le(head, p + 8) ?: break
            val csize = Bytes.u32le(head, p + 18) ?: break
            val usize = Bytes.u32le(head, p + 22) ?: break
            val nlen = Bytes.u16le(head, p + 26) ?: break
            val xlen = Bytes.u16le(head, p + 28) ?: break
            val nameStart = p + 30
            if (nameStart + nlen > head.size) { notes += "local header name truncated"; break }
            val name = decodeName(head, nameStart, nlen, flags)
            out += ZipEntryInfo(name, flags and 1 != 0, method, csize, usize, false)
            val dataStart = nameStart + nlen + xlen
            if (out.size == 1 && name == "mimetype" && method == 0 && csize in 1..200 && dataStart + csize <= head.size) {
                mimetype = String(head, dataStart, csize.toInt(), Charsets.US_ASCII).trim()
            }
            if (flags and 8 != 0 && csize == 0L) { notes += "data descriptor: later local headers not reachable without decompression"; break }
            val next = dataStart.toLong() + csize
            if (next > Int.MAX_VALUE || next <= p) break
            p = next.toInt()
        }
        return out to mimetype
    }

    /** Parses the central directory if the tail holds it completely. */
    private fun central(tail: ByteArray, notes: MutableList<String>): List<ZipEntryInfo>? {
        // EOCD is at least 22 bytes from the end; the comment may be up to 65535 bytes.
        var e = tail.size - 22
        val stop = maxOf(0, tail.size - 22 - 65535)
        while (e >= stop) {
            if (Bytes.startsWith(tail, EOCD, e)) break
            e--
        }
        if (e < stop || e < 0) return null
        val total = Bytes.u16le(tail, e + 10) ?: return null
        val cdSize = Bytes.u32le(tail, e + 12) ?: return null
        if (cdSize == 0xFFFFFFFFL || total == 0xFFFF) { notes += "ZIP64 central directory not parsed"; return null }
        val cdStart = e - cdSize
        if (cdStart < 0) { notes += "central directory starts before the supplied tail bytes"; return null }
        val out = ArrayList<ZipEntryInfo>()
        var p = cdStart.toInt()
        while (p < e && out.size < MAX_ENTRIES) {
            if (!Bytes.startsWith(tail, CDH, p)) { notes += "central directory corrupt at entry ${out.size}"; return if (out.isEmpty()) null else out }
            val flags = Bytes.u16le(tail, p + 8) ?: break
            val method = Bytes.u16le(tail, p + 10) ?: break
            val csize = Bytes.u32le(tail, p + 20) ?: break
            val usize = Bytes.u32le(tail, p + 24) ?: break
            val nlen = Bytes.u16le(tail, p + 28) ?: break
            val xlen = Bytes.u16le(tail, p + 30) ?: break
            val clen = Bytes.u16le(tail, p + 32) ?: break
            if (p + 46 + nlen > tail.size) break
            out += ZipEntryInfo(decodeName(tail, p + 46, nlen, flags), flags and 1 != 0, method, csize, usize, true)
            p += 46 + nlen + xlen + clen
        }
        if (out.size != total) notes += "central directory lists ${out.size} of $total entries"
        return out
    }

    private fun decodeName(b: ByteArray, at: Int, len: Int, flags: Int): String =
        String(b, at, len, if (flags and 0x800 != 0) Charsets.UTF_8 else Charsets.ISO_8859_1)
}
