package com.powerfast.torrent.logic

/**
 * X01: two torrents often hold the same file. A piece one of them needs can then be read from the part the other one
 * has already checked. Files are matched by exact size; the piece hash decides if they really are the same file.
 */
object SwarmMerge {
    const val MIN_SIZE = 4L * 1024 * 1024

    class FileSpan(val index: Int, val offset: Long, val size: Long)
    class Torrent(val id: String, val pieceLength: Int, val totalSize: Long, val files: List<FileSpan>, val have: (Int) -> Boolean) {
        val pieces: Int get() = ((totalSize + pieceLength - 1) / pieceLength).toInt()
    }

    /** Read [length] bytes at [fileOffset] of file [file] in torrent [from] and give them to [to] as piece [piece]. */
    data class Move(val to: String, val piece: Int, val from: String, val file: Int, val fileOffset: Long, val length: Int)

    /**
     * At most [max] pieces. [refused] holds "to/file/from/file" pairs that turned out to be different files.
     * Only whole pieces inside one file are moved; pieces across file borders come from the swarm.
     */
    fun plan(all: List<Torrent>, refused: Set<String>, max: Int): List<Move> {
        val out = ArrayList<Move>()
        val bySize = all.flatMap { t -> t.files.filter { it.size >= MIN_SIZE }.map { t to it } }.groupBy { it.second.size }.filterValues { l -> l.map { it.first.id }.distinct().size > 1 }
        val planned = HashSet<Pair<String, Int>>()
        for (group in bySize.values) for ((t, f) in group) for ((s, g) in group) {
            if (s.id == t.id || pair(t.id, f.index, s.id, g.index) in refused) continue
            val first = ((f.offset + t.pieceLength - 1) / t.pieceLength).toInt()
            var p = first
            while (p < t.pieces) {
                val start = p.toLong() * t.pieceLength
                val len = minOf(t.pieceLength.toLong(), t.totalSize - start)
                if (start + len > f.offset + f.size) break
                if (!t.have(p) && (t.id to p) !in planned) {
                    val at = start - f.offset
                    val a = (g.offset + at) / s.pieceLength
                    val b = (g.offset + at + len - 1) / s.pieceLength
                    if ((a..b).all { s.have(it.toInt()) }) {
                        out += Move(t.id, p, s.id, g.index, at, len.toInt())
                        planned += t.id to p
                        if (out.size >= max) return out
                    }
                }
                p++
            }
        }
        return out
    }

    fun pair(to: String, file: Int, from: String, other: Int) = "$to/$file/$from/$other"
}

/** X04: the files another torrent app left in a folder, matched to the files of a torrent. */
object AdoptFiles {
    class Found(val path: String, val size: Long)

    private val UNFINISHED = listOf(".!qb", ".!ut", ".!bt", ".part", ".bt!", ".aria2part", ".!tr", ".downloading")

    /** torrent file index to index in [found]. Same path first, then a unique same name; never a file that is too large. */
    fun match(files: List<Pair<String, Long>>, found: List<Found>): Map<Int, Int> {
        fun clean(p: String): String { val l = p.replace('\\', '/').trim('/').lowercase(); return UNFINISHED.firstOrNull { l.endsWith(it) }?.let { l.dropLast(it.length) } ?: l }
        val have = found.map { clean(it.path) }
        val used = HashSet<Int>()
        val out = LinkedHashMap<Int, Int>()
        for (pass in 0..1) files.forEachIndexed { i, (path, size) ->
            if (i in out) return@forEachIndexed
            val want = clean(path)
            val fits = found.indices.filter { k ->
                k !in used && found[k].size in 1..size && if (pass == 0) have[k] == want || have[k].endsWith("/$want") || want.endsWith("/${have[k]}") else have[k].substringAfterLast('/') == want.substringAfterLast('/')
            }
            val k = if (pass == 0) fits.maxByOrNull { found[it].size } else fits.singleOrNull()
            if (k != null) { out[i] = k; used += k }
        }
        return out
    }
}
