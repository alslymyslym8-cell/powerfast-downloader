package com.powerfast.innovations.reliability

/**
 * N-010 — usable-early download order: fetch first the regions that make an incomplete file usable
 * (ZIP central directory at the tail, MP4 `moov` when it sits at the end, PDF cross-reference table at the tail).
 */
object UsableEarly {
    data class Range(val start: Long, val endInclusive: Long) { val length: Long get() = endInclusive - start + 1 }
    enum class Kind { ZIP, MP4, PDF, OTHER }

    fun kindOf(fileName: String, head: ByteArray): Kind = when {
        head.size >= 4 && head[0] == 'P'.code.toByte() && head[1] == 'K'.code.toByte() -> Kind.ZIP
        head.size >= 8 && String(head, 4, 4, Charsets.ISO_8859_1) == "ftyp" -> Kind.MP4
        head.size >= 5 && String(head, 0, 5, Charsets.ISO_8859_1) == "%PDF-" -> Kind.PDF
        else -> when (fileName.substringAfterLast('.', "").lowercase()) { "zip", "apk", "epub", "jar" -> Kind.ZIP; "mp4", "m4v", "mov", "m4a" -> Kind.MP4; "pdf" -> Kind.PDF; else -> Kind.OTHER }
    }

    /** Walks top-level MP4 boxes in [head] (file offset 0). Returns the offset of `moov` if seen, or of the first box beyond [head]. */
    data class Mp4Scan(val moovOffset: Long?, val moovSize: Long?, val nextBoxOffset: Long)
    fun scanMp4(head: ByteArray): Mp4Scan {
        var off = 0L
        while (off + 8 <= head.size) {
            val i = off.toInt()
            var size = u32(head, i); val type = String(head, i + 4, 4, Charsets.ISO_8859_1)
            if (size == 1L) { if (i + 16 > head.size) break; size = (u32(head, i + 8) shl 32) or u32(head, i + 12) }
            if (type == "moov") return Mp4Scan(off, size, off + size)
            if (size < 8) break
            off += size
        }
        return Mp4Scan(null, null, off)
    }
    private fun u32(b: ByteArray, i: Int): Long = ((b[i].toLong() and 255) shl 24) or ((b[i + 1].toLong() and 255) shl 16) or ((b[i + 2].toLong() and 255) shl 8) or (b[i + 3].toLong() and 255)

    /**
     * Ordered fetch plan covering the whole file exactly once: index region(s) first, then the rest in order
     * (so a half-complete MP4 plays its first half and completed ZIP entries extract early).
     */
    fun plan(kind: Kind, totalBytes: Long, head: ByteArray = ByteArray(0), tailProbe: Long = 256 * 1024): List<Range> {
        if (totalBytes <= 0) return emptyList()
        val first = ArrayList<Range>()
        when (kind) {
            Kind.ZIP, Kind.PDF -> first += Range((totalBytes - tailProbe).coerceAtLeast(0), totalBytes - 1)
            Kind.MP4 -> {
                val s = scanMp4(head)
                if (s.moovOffset == null && s.nextBoxOffset in 1 until totalBytes) first += Range(s.nextBoxOffset, totalBytes - 1).let { r -> if (r.length > 64L * 1024 * 1024) Range(totalBytes - tailProbe, totalBytes - 1) else r }
            }
            Kind.OTHER -> Unit
        }
        val out = ArrayList(first); var pos = 0L
        for (r in first.sortedBy { it.start }) { if (r.start > pos) out += Range(pos, r.start - 1); pos = maxOf(pos, r.endInclusive + 1) }
        if (pos < totalBytes) out += Range(pos, totalBytes - 1)
        return out
    }

    /** ZIP entries whose whole local record lies inside completed ranges can be extracted before the download ends. */
    fun <T> extractable(entries: List<Pair<T, Range>>, completed: List<Range>): List<T> =
        entries.filter { (_, r) -> completed.any { it.start <= r.start && it.endInclusive >= r.endInclusive } }.map { it.first }
}
