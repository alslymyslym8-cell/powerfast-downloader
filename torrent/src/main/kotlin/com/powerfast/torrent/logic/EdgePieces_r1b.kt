package com.powerfast.torrent.logic

/**
 * First/last-piece priority for "play while downloading" (A-0347): a player needs the start of a media file
 * and its end (the index of MP4 / MKV files is often at the end) before the middle. With sequential download
 * on, the pieces that hold the first and the last [EDGE_BYTES] of every selected file get top priority.
 */
object EdgePieces {
    /** How much of each end is wanted first (at least one piece is always taken). */
    const val EDGE_BYTES = 2L * 1024 * 1024

    /** Files smaller than this are not worth it: sequential order gets them quickly anyway. */
    const val MIN_FILE_BYTES = 8L * 1024 * 1024

    /**
     * Piece indices (ascending, distinct) that cover the first and last [edgeBytes] of a file that starts at
     * [fileOffset] in the torrent and is [fileSize] bytes long. Empty for bad input or small files.
     */
    fun forFile(
        fileOffset: Long,
        fileSize: Long,
        pieceLength: Int,
        pieceCount: Int,
        edgeBytes: Long = EDGE_BYTES,
        minFileBytes: Long = MIN_FILE_BYTES,
    ): List<Int> {
        if (fileOffset < 0 || fileSize <= 0 || pieceLength <= 0 || pieceCount <= 0 || edgeBytes <= 0) return emptyList()
        if (fileSize < minFileBytes) return emptyList()
        val last = pieceCount - 1
        fun piece(byte: Long): Int = (byte / pieceLength).coerceIn(0L, last.toLong()).toInt()
        val edge = minOf(edgeBytes, fileSize)
        val firstFrom = piece(fileOffset)
        val firstTo = piece(fileOffset + edge - 1)
        val lastFrom = piece(fileOffset + fileSize - edge)
        val lastTo = piece(fileOffset + fileSize - 1)
        val out = LinkedHashSet<Int>()
        for (p in firstFrom..firstTo) out += p
        for (p in lastFrom..lastTo) out += p
        return out.sorted()
    }

    /** One file of a torrent as the engine sees it. */
    data class FileSpan(val offset: Long, val size: Long, val wanted: Boolean)

    /** Union over every wanted file; capped at [maxPieces] so a torrent of many files does not lose its order. */
    fun forTorrent(files: List<FileSpan>, pieceLength: Int, pieceCount: Int, maxPieces: Int = 4096): List<Int> {
        val out = LinkedHashSet<Int>()
        for (f in files) {
            if (!f.wanted) continue
            for (p in forFile(f.offset, f.size, pieceLength, pieceCount)) {
                if (out.size >= maxPieces) return out.sorted()
                out += p
            }
        }
        return out.sorted()
    }
}
