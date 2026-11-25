package com.powerfast.feeds.torrent

import com.powerfast.r3.common.Hex
import com.powerfast.r3.common.Urls
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.security.MessageDigest

class TorrentFormatException(message: String) : IOException(message)

/** Limits against malformed or hostile `.torrent` files (S-0053). */
data class TorrentLimits(
    val maxFileBytes: Int = 32 shl 20,
    val maxDepth: Int = 32,
    val maxNodes: Int = 2_000_000,
    val maxFiles: Int = 100_000,
    val maxPathSegments: Int = 32,
    val maxPieceLength: Long = 256L shl 20,
    val maxTrackers: Int = 500,
)

/** Bencode values: Long, ByteArray, List<Any>, Map<String, Any> (keys kept in file order). */
object Bencode {
    class Decoded(val value: Any, /** Raw bytes of the top-level "info" value, for the info-hash. */ val infoBytes: ByteArray?)

    fun decode(data: ByteArray, limits: TorrentLimits = TorrentLimits()): Decoded {
        if (data.size > limits.maxFileBytes) throw TorrentFormatException("torrent file larger than ${limits.maxFileBytes / (1 shl 20)} MiB")
        val p = Parser(data, limits)
        val v = p.value(0, true)
        if (p.i != data.size) throw TorrentFormatException("data after the end of the torrent file")
        return Decoded(v, p.infoRange?.let { data.copyOfRange(it.first, it.last + 1) })
    }

    private class Parser(val d: ByteArray, val limits: TorrentLimits) {
        var i = 0
        var nodes = 0
        var infoRange: IntRange? = null

        fun bad(why: String): Nothing = throw TorrentFormatException("not a valid torrent file: $why")

        fun integer(end: Char): Long {
            val start = i
            if (i < d.size && d[i].toInt().toChar() == '-') i++
            while (i < d.size && d[i].toInt().toChar() in '0'..'9') i++
            if (i >= d.size || d[i].toInt().toChar() != end) bad("bad number")
            val text = String(d, start, i - start, Charsets.US_ASCII)
            if (text.isEmpty() || text == "-" || text.length > 19 || (text.length > 1 && text.startsWith("0")) || text.startsWith("-0")) bad("bad number")
            i++
            return text.toLongOrNull() ?: bad("number out of range")
        }

        fun bytes(): ByteArray {
            val len = integer(':')
            if (len < 0 || len > d.size - i) bad("string runs past the end")
            val out = d.copyOfRange(i, i + len.toInt())
            i += len.toInt()
            return out
        }

        fun value(depth: Int, top: Boolean = false): Any {
            if (depth > limits.maxDepth) bad("nested too deep")
            if (++nodes > limits.maxNodes) bad("too many elements")
            if (i >= d.size) bad("unexpected end")
            return when (val c = d[i].toInt().toChar()) {
                'i' -> { i++; integer('e') }
                'l' -> { i++; val l = ArrayList<Any>(); while (true) { if (i >= d.size) bad("unexpected end"); if (d[i].toInt().toChar() == 'e') { i++; break }; l += value(depth + 1) }; l }
                'd' -> {
                    i++
                    val m = LinkedHashMap<String, Any>()
                    while (true) {
                        if (i >= d.size) bad("unexpected end")
                        if (d[i].toInt().toChar() == 'e') { i++; break }
                        if (d[i].toInt().toChar() !in '0'..'9') bad("dictionary key is not a string")
                        val key = String(bytes(), Charsets.UTF_8)
                        if (m.containsKey(key)) bad("duplicate key")
                        val start = i
                        m[key] = value(depth + 1)
                        if (top && depth == 0 && key == "info") infoRange = start until i
                    }
                    m
                }
                else -> if (c in '0'..'9') bytes() else bad("unexpected byte")
            }
        }
    }

    /** Unsigned lexicographic order (Arrays.compareUnsigned needs Android API 33). */
    private fun compareBytes(a: ByteArray, b: ByteArray): Int {
        for (i in 0 until minOf(a.size, b.size)) { val d = (a[i].toInt() and 0xff) - (b[i].toInt() and 0xff); if (d != 0) return d }
        return a.size - b.size
    }

    fun encode(v: Any): ByteArray = ByteArrayOutputStream().also { write(it, v) }.toByteArray()

    private fun write(out: ByteArrayOutputStream, v: Any) {
        when (v) {
            is Long -> out.write("i${v}e".toByteArray(Charsets.US_ASCII))
            is Int -> out.write("i${v}e".toByteArray(Charsets.US_ASCII))
            is ByteArray -> { out.write("${v.size}:".toByteArray(Charsets.US_ASCII)); out.write(v) }
            is String -> write(out, v.toByteArray(Charsets.UTF_8))
            is List<*> -> { out.write('l'.code); v.forEach { write(out, it!!) }; out.write('e'.code) }
            is Map<*, *> -> {
                out.write('d'.code)
                // Keys sorted as raw byte strings, as the specification requires.
                val entries = v.entries.map { (it.key as String).toByteArray(Charsets.UTF_8) to it.value!! }.sortedWith { a, b -> compareBytes(a.first, b.first) }
                for ((k, x) in entries) { write(out, k); write(out, x) }
                out.write('e'.code)
            }
            else -> throw IllegalArgumentException("cannot bencode ${v.javaClass.simpleName}")
        }
    }
}

data class TorrentFileEntry(val path: List<String>, val length: Long) { val displayPath: String get() = path.joinToString("/") }

data class TorrentInfo(
    val name: String,
    val infoHashV1: String,
    val files: List<TorrentFileEntry>,
    val pieceLength: Long,
    val pieceCount: Int,
    val trackers: List<List<String>>,
    val webSeeds: List<String>,
    val isPrivate: Boolean,
    val comment: String = "",
    val createdBy: String = "",
    val creationDateSeconds: Long = 0,
    val warnings: List<String> = emptyList(),
) {
    val totalBytes: Long get() = files.sumOf { it.length }
    fun magnet(): String = "magnet:?xt=urn:btih:$infoHashV1&dn=${Urls.percentEncode(name)}" + trackers.flatten().distinct().take(10).joinToString("") { "&tr=" + Urls.percentEncode(it) }
}

/** Reads and checks a v1 `.torrent` before it is handed to the engine (S-0053): sizes, counts and paths are validated, nothing is trusted. */
object TorrentReader {
    private fun safeSegment(raw: ByteArray): String {
        val s = String(raw, Charsets.UTF_8)
        if (s.isEmpty() || s == "." || s == ".." || s.any { it == '/' || it == '\\' || it == '\u0000' || it < ' ' } || (s.length == 2 && s[1] == ':')) throw TorrentFormatException("unsafe file path in the torrent")
        if (raw.size > 255) throw TorrentFormatException("file name too long in the torrent")
        return s
    }

    private fun str(v: Any?): String = (v as? ByteArray)?.let { String(it, Charsets.UTF_8) } ?: ""

    private fun acceptableTracker(u: String): Boolean = u.length <= 2048 && Urls.scheme(u) in setOf("http", "https", "udp", "ws", "wss")

    @Suppress("UNCHECKED_CAST")
    fun read(data: ByteArray, limits: TorrentLimits = TorrentLimits()): TorrentInfo {
        val decoded = Bencode.decode(data, limits)
        val root = decoded.value as? Map<String, Any> ?: throw TorrentFormatException("not a valid torrent file: no dictionary")
        val info = root["info"] as? Map<String, Any> ?: throw TorrentFormatException("not a valid torrent file: no info")
        val warnings = ArrayList<String>()
        val name = safeSegment(info["name"] as? ByteArray ?: throw TorrentFormatException("torrent has no name"))
        val pieceLength = info["piece length"] as? Long ?: throw TorrentFormatException("torrent has no piece length")
        if (pieceLength < 1024 || pieceLength > limits.maxPieceLength) throw TorrentFormatException("piece length out of range")
        val pieces = info["pieces"] as? ByteArray
        if (pieces == null) { if (info["meta version"] == 2L) throw TorrentFormatException("v2-only torrents are not read by this checker") else throw TorrentFormatException("torrent has no piece hashes") }
        if (pieces.isEmpty() || pieces.size % 20 != 0) throw TorrentFormatException("piece hashes are damaged")
        val files = ArrayList<TorrentFileEntry>()
        val list = info["files"] as? List<Any>
        if (list != null) {
            if (list.size > limits.maxFiles) throw TorrentFormatException("torrent lists ${list.size} files (limit ${limits.maxFiles})")
            val seen = HashSet<String>()
            for (f in list) {
                val m = f as? Map<String, Any> ?: throw TorrentFormatException("bad file entry")
                val len = m["length"] as? Long ?: throw TorrentFormatException("file without a length")
                if (len < 0) throw TorrentFormatException("negative file length")
                val segs = (m["path"] as? List<Any>)?.map { safeSegment(it as? ByteArray ?: throw TorrentFormatException("bad path")) } ?: throw TorrentFormatException("file without a path")
                if (segs.isEmpty() || segs.size > limits.maxPathSegments) throw TorrentFormatException("bad path depth")
                if ((m["attr"] as? ByteArray)?.let { String(it).contains('l') } == true) { warnings += "symbolic link entry ignored: ${segs.joinToString("/")}"; continue }
                if (!seen.add(segs.joinToString("/").lowercase())) throw TorrentFormatException("two files share one path")
                files += TorrentFileEntry(segs, len)
            }
        } else {
            val len = info["length"] as? Long ?: throw TorrentFormatException("torrent has neither files nor a length")
            if (len < 0) throw TorrentFormatException("negative file length")
            files += TorrentFileEntry(listOf(name), len)
        }
        var total = 0L
        for (f in files) { total = try { Math.addExact(total, f.length) } catch (_: ArithmeticException) { throw TorrentFormatException("total size overflows") } }
        val allBytes = if (list != null) (list.sumOf { ((it as Map<String, Any>)["length"] as? Long) ?: 0L }) else total
        val expectedPieces = if (allBytes == 0L) 0L else (allBytes + pieceLength - 1) / pieceLength
        if (expectedPieces != (pieces.size / 20).toLong() && !(allBytes == 0L && pieces.size == 20)) throw TorrentFormatException("piece count does not match the declared size")
        val tiers = ArrayList<List<String>>()
        (root["announce-list"] as? List<Any>)?.forEach { tier -> (tier as? List<Any>)?.map { str(it) }?.filter { acceptableTracker(it) }?.takeIf { it.isNotEmpty() }?.let { tiers += it } }
        str(root["announce"]).takeIf { acceptableTracker(it) && tiers.none { t -> it in t } }?.let { tiers.add(0, listOf(it)) }
        if (tiers.sumOf { it.size } > limits.maxTrackers) { warnings += "tracker list cut to ${limits.maxTrackers}"; while (tiers.sumOf { it.size } > limits.maxTrackers) tiers.removeAt(tiers.size - 1) }
        val seeds = when (val u = root["url-list"]) { is ByteArray -> listOf(str(u)); is List<*> -> u.map { str(it) }; else -> emptyList() }.filter { Urls.isHttp(it) }.take(100)
        val hash = Hex.encode(MessageDigest.getInstance("SHA-1").digest(decoded.infoBytes ?: throw TorrentFormatException("no info")))
        return TorrentInfo(name, hash, files, pieceLength, pieces.size / 20, tiers, seeds, info["private"] == 1L, str(root["comment"]).take(2000), str(root["created by"]).take(200), root["creation date"] as? Long ?: 0, warnings)
    }
}

/** Torrent creation (A-0386): v1 metainfo from a file or folder, with trackers, web seeds (A-0302) and the private flag. */
object TorrentCreator {
    data class Options(val trackers: List<List<String>> = emptyList(), val webSeeds: List<String> = emptyList(), val isPrivate: Boolean = false, val comment: String = "",
                       val pieceLength: Long = 0, val createdBy: String = "PowerFast Downloader", val creationDateSeconds: Long = 0, val source: String = "")

    /** Piece size giving roughly 1000–2000 pieces, between 16 KiB and 16 MiB (power of two). */
    fun autoPieceLength(totalBytes: Long): Long {
        var p = 16L * 1024
        while (p < 16L * 1024 * 1024 && totalBytes / p > 2000) p *= 2
        return p
    }

    private fun listFiles(root: File): List<Pair<List<String>, File>> {
        val out = ArrayList<Pair<List<String>, File>>()
        fun walk(dir: File, prefix: List<String>, depth: Int) {
            if (depth > 32) return
            for (f in (dir.listFiles() ?: emptyArray()).sortedBy { it.name }) {
                if (java.nio.file.Files.isSymbolicLink(f.toPath()) || f.name.endsWith(".pfpart")) continue
                if (f.isDirectory) walk(f, prefix + f.name, depth + 1) else if (f.isFile) out += (prefix + f.name) to f
            }
        }
        walk(root, emptyList(), 0)
        return out
    }

    fun create(source: File, options: Options = Options(), progress: (done: Long, total: Long) -> Boolean = { _, _ -> true }): ByteArray {
        val files = if (source.isDirectory) listFiles(source) else listOf(listOf(source.name) to source)
        if (files.isEmpty()) throw IOException("nothing to share: the folder has no files")
        val total = files.sumOf { it.second.length() }
        val pieceLength = if (options.pieceLength > 0) options.pieceLength else autoPieceLength(total)
        require(pieceLength >= 16 * 1024 && pieceLength <= 64L * 1024 * 1024 && java.lang.Long.bitCount(pieceLength) == 1) { "piece length must be a power of two between 16 KiB and 64 MiB" }
        val sha = MessageDigest.getInstance("SHA-1")
        val pieces = ByteArrayOutputStream()
        val buf = ByteArray(64 * 1024)
        var inPiece = 0L
        var done = 0L
        for ((_, f) in files) f.inputStream().use { input ->
            while (true) {
                val n = input.read(buf, 0, minOf(buf.size.toLong(), pieceLength - inPiece).toInt())
                if (n < 0) break
                sha.update(buf, 0, n)
                inPiece += n; done += n
                if (inPiece == pieceLength) { pieces.write(sha.digest()); inPiece = 0 }
                if (!progress(done, total)) throw IOException("cancelled")
            }
        }
        if (inPiece > 0 || total == 0L) pieces.write(sha.digest())
        val info = LinkedHashMap<String, Any>()
        info["name"] = source.name
        info["piece length"] = pieceLength
        info["pieces"] = pieces.toByteArray()
        if (source.isDirectory) info["files"] = files.map { (path, f) -> mapOf("length" to f.length(), "path" to path) } else info["length"] = total
        if (options.isPrivate) info["private"] = 1L
        if (options.source.isNotEmpty()) info["source"] = options.source
        val root = LinkedHashMap<String, Any>()
        root["info"] = info
        val tiers = options.trackers.map { t -> t.filter { Urls.scheme(it) in setOf("http", "https", "udp", "ws", "wss") } }.filter { it.isNotEmpty() }
        tiers.firstOrNull()?.firstOrNull()?.let { root["announce"] = it }
        if (tiers.sumOf { it.size } > 1) root["announce-list"] = tiers
        options.webSeeds.filter { Urls.isHttp(it) }.takeIf { it.isNotEmpty() }?.let { root["url-list"] = it }
        if (options.comment.isNotEmpty()) root["comment"] = options.comment
        if (options.createdBy.isNotEmpty()) root["created by"] = options.createdBy
        if (options.creationDateSeconds > 0) root["creation date"] = options.creationDateSeconds
        return Bencode.encode(root)
    }
}

/** Magnet file-index selection (A-0298, BEP 53): `so=0,2,4-6` names the files to download. */
object MagnetSelect {
    const val MAX_INDEX = 1_000_000

    /** Indices named by the magnet's `so` parameter, or null when it has none or it is malformed. */
    fun fileIndices(magnet: String): List<Int>? {
        val so = magnet.substringAfter('?', "").split('&').firstOrNull { it.startsWith("so=", true) }?.substring(3)?.let { Urls.percentDecode(it) } ?: return null
        val out = java.util.TreeSet<Int>()
        for (part in so.split(',')) {
            val p = part.trim()
            if (p.isEmpty()) return null
            val a = p.substringBefore('-').toIntOrNull() ?: return null
            val b = if (p.contains('-')) p.substringAfter('-').toIntOrNull() ?: return null else a
            if (a < 0 || b < a || b > MAX_INDEX || b - a > 100_000) return null
            for (i in a..b) out += i
            if (out.size > 100_000) return null
        }
        return out.toList()
    }

    fun format(indices: Collection<Int>): String {
        val s = indices.filter { it >= 0 }.distinct().sorted()
        val parts = ArrayList<String>()
        var i = 0
        while (i < s.size) { var j = i; while (j + 1 < s.size && s[j + 1] == s[j] + 1) j++; parts += if (j == i) "${s[i]}" else "${s[i]}-${s[j]}"; i = j + 1 }
        return parts.joinToString(",")
    }

    /** File priorities for a torrent with [fileCount] files: selected files download, the rest are skipped. Out-of-range indices are ignored. */
    fun selection(indices: List<Int>, fileCount: Int): BooleanArray = BooleanArray(fileCount) { it in indices }

    /**
     * Magnet file-selection window with a time-out (S-0106): once metadata arrives the user has [timeoutSeconds]
     * to choose; with no choice everything downloads.
     */
    fun afterTimeout(userChoice: BooleanArray?, fileCount: Int, waitedSeconds: Int, timeoutSeconds: Int): BooleanArray? =
        userChoice ?: if (waitedSeconds >= timeoutSeconds) BooleanArray(fileCount) { true } else null
}
