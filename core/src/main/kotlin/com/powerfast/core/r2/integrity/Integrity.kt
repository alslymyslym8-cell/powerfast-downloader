package com.powerfast.core.r2.integrity

import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.util.Base64

object Hex {
    fun of(b: ByteArray): String {
        val sb = StringBuilder(b.size * 2)
        for (x in b) {
            val v = x.toInt() and 0xff
            sb.append("0123456789abcdef"[v ushr 4]).append("0123456789abcdef"[v and 15])
        }
        return sb.toString()
    }

    fun parse(s: String): ByteArray? {
        val t = s.trim()
        if (t.length % 2 != 0 || t.any { Character.digit(it, 16) < 0 }) return null
        return ByteArray(t.length / 2) { ((Character.digit(t[it * 2], 16) shl 4) or Character.digit(t[it * 2 + 1], 16)).toByte() }
    }
}

/** Digest algorithm names as users and headers write them, mapped to JCA names. Weak ones are marked. */
object Algorithms {
    private val MAP = linkedMapOf(
        "sha-512" to "SHA-512", "sha512" to "SHA-512",
        "sha-384" to "SHA-384", "sha384" to "SHA-384",
        "sha-256" to "SHA-256", "sha256" to "SHA-256",
        "sha-1" to "SHA-1", "sha1" to "SHA-1", "sha" to "SHA-1",
        "md5" to "MD5",
    )
    private val STRENGTH = listOf("SHA-512", "SHA-384", "SHA-256", "SHA-1", "MD5")

    fun jca(name: String): String? = MAP[name.trim().lowercase()]

    fun strength(jca: String): Int = STRENGTH.size - STRENGTH.indexOf(jca).let { if (it < 0) STRENGTH.size else it }

    fun weak(jca: String): Boolean = jca == "MD5" || jca == "SHA-1"
}

/**
 * A-0097 piece-level integrity check and repair: a file with a list of piece hashes (Metalink `<pieces>`,
 * a torrent-like list, or our own) is checked piece by piece; only bad pieces are fetched again.
 */
object PieceCheck {
    data class PieceHashes(val algorithm: String, val pieceLength: Long, val hashes: List<String>) {
        init {
            require(pieceLength > 0) { "piece length must be positive" }
        }
    }

    data class Report(val pieceCount: Int, val badPieces: List<Int>, val checkedBytes: Long) {
        val ok: Boolean get() = badPieces.isEmpty()
    }

    data class ByteRange(val start: Long, val end: Long)

    fun compute(file: File, algorithm: String, pieceLength: Long, shouldStop: () -> Boolean = { false }): PieceHashes {
        val jca = Algorithms.jca(algorithm) ?: throw IllegalArgumentException("unknown digest: $algorithm")
        val out = ArrayList<String>()
        RandomAccessFile(file, "r").use { raf ->
            val size = raf.length()
            val buf = ByteArray(256 * 1024)
            var pos = 0L
            while (pos < size && !shouldStop()) {
                out += Hex.of(digestRange(raf, jca, pos, minOf(size, pos + pieceLength), buf))
                pos += pieceLength
            }
        }
        return PieceHashes(jca, pieceLength, out)
    }

    /**
     * Checks pieces of [file] against [expected]. Only pieces in [onlyPieces] are read when given (pieces
     * the journal says are complete). A piece beyond the file end counts as bad.
     */
    fun verify(file: File, expected: PieceHashes, onlyPieces: Set<Int>? = null, shouldStop: () -> Boolean = { false }): Report {
        val jca = Algorithms.jca(expected.algorithm) ?: expected.algorithm
        val bad = ArrayList<Int>()
        var checked = 0L
        RandomAccessFile(file, "r").use { raf ->
            val size = raf.length()
            val buf = ByteArray(256 * 1024)
            for (i in expected.hashes.indices) {
                if (shouldStop()) break
                if (onlyPieces != null && i !in onlyPieces) continue
                val start = i * expected.pieceLength
                if (start >= size) {
                    bad += i
                    continue
                }
                val end = minOf(size, start + expected.pieceLength)
                val h = Hex.of(digestRange(raf, jca, start, end, buf))
                checked += end - start
                if (!h.equals(expected.hashes[i].trim(), ignoreCase = true)) bad += i
            }
        }
        return Report(expected.hashes.size, bad, checked)
    }

    /** Repair plan: adjacent bad pieces are merged into byte ranges, clipped to [fileSize]. */
    fun repairRanges(badPieces: List<Int>, pieceLength: Long, fileSize: Long): List<ByteRange> {
        val out = ArrayList<ByteRange>()
        for (p in badPieces.distinct().sorted()) {
            val start = p * pieceLength
            if (start >= fileSize) continue
            val end = minOf(fileSize, start + pieceLength)
            val last = out.lastOrNull()
            if (last != null && last.end == start) out[out.size - 1] = ByteRange(last.start, end) else out += ByteRange(start, end)
        }
        return out
    }

    private fun digestRange(raf: RandomAccessFile, jca: String, start: Long, end: Long, buf: ByteArray): ByteArray {
        val md = MessageDigest.getInstance(jca)
        raf.seek(start)
        var left = end - start
        while (left > 0) {
            val n = raf.read(buf, 0, minOf(buf.size.toLong(), left).toInt())
            if (n < 0) break
            md.update(buf, 0, n)
            left -= n
        }
        return md.digest()
    }
}

/**
 * A-0098 real-time chunk checksum: bytes that arrive in file order are hashed as they are written, so a
 * single-stream download needs no second pass. Out-of-order bytes make the digest unusable ([valid] false)
 * and the caller falls back to a full pass.
 */
class StreamingChecksum(algorithm: String) {
    private val jca = Algorithms.jca(algorithm) ?: throw IllegalArgumentException("unknown digest: $algorithm")
    private val md = MessageDigest.getInstance(jca)
    var position: Long = 0
        private set
    var valid: Boolean = true
        private set

    fun update(offset: Long, data: ByteArray, off: Int, len: Int) {
        if (!valid) return
        if (offset != position) {
            valid = false
            return
        }
        md.update(data, off, len)
        position += len
    }

    /** Hex digest, or null if bytes did not arrive in order. Call once. */
    fun finish(): String? = if (valid) Hex.of(md.digest()) else null
}

/** A-0099 hash-check-only mode: verify an existing file against a checksum without downloading anything. */
object HashCheckOnly {
    enum class Outcome { MATCH, MISMATCH, FILE_MISSING, BAD_CHECKSUM_SPEC }

    data class Result(val outcome: Outcome, val actual: String?, val weakAlgorithm: Boolean = false)

    /** [spec] is "<algo>:<hex>" (or "<algo>=<hex>"). */
    fun check(file: File, spec: String, shouldStop: () -> Boolean = { false }): Result {
        val sep = spec.indexOfFirst { it == ':' || it == '=' }
        if (sep <= 0) return Result(Outcome.BAD_CHECKSUM_SPEC, null)
        val jca = Algorithms.jca(spec.substring(0, sep)) ?: return Result(Outcome.BAD_CHECKSUM_SPEC, null)
        val want = Hex.parse(spec.substring(sep + 1)) ?: return Result(Outcome.BAD_CHECKSUM_SPEC, null)
        if (!file.isFile) return Result(Outcome.FILE_MISSING, null)
        val md = MessageDigest.getInstance(jca)
        file.inputStream().use { s ->
            val buf = ByteArray(256 * 1024)
            while (!shouldStop()) {
                val n = s.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        val got = md.digest()
        return Result(if (MessageDigest.isEqual(got, want)) Outcome.MATCH else Outcome.MISMATCH, Hex.of(got), Algorithms.weak(jca))
    }
}

/**
 * A-0100 Want-Digest control (RFC 3230; RFC 9530 Want-Repr-Digest / Repr-Digest): the request header we send
 * and the parser for the server's answer. A server digest is advice for verification, never trusted over a
 * checksum the user gave.
 */
object DigestHeaders {
    enum class Mode { OFF, LEGACY, RFC9530, BOTH }

    data class ServerDigest(val algorithm: String, val hex: String)

    fun requestHeaders(mode: Mode): Map<String, String> = when (mode) {
        Mode.OFF -> emptyMap()
        Mode.LEGACY -> mapOf("Want-Digest" to "SHA-512;q=1, SHA-256;q=0.9, SHA;q=0.3, MD5;q=0.1")
        Mode.RFC9530 -> mapOf("Want-Repr-Digest" to "sha-512=10, sha-256=9")
        Mode.BOTH -> requestHeaders(Mode.LEGACY) + requestHeaders(Mode.RFC9530)
    }

    /** Parses `Digest: SHA-256=base64, MD5=base64` (RFC 3230). */
    fun parseLegacy(value: String?): List<ServerDigest> {
        if (value.isNullOrBlank()) return emptyList()
        return value.split(',').mapNotNull { part ->
            val i = part.indexOf('=')
            if (i <= 0) return@mapNotNull null
            val jca = Algorithms.jca(part.substring(0, i)) ?: return@mapNotNull null
            decode(part.substring(i + 1).trim())?.let { ServerDigest(jca, Hex.of(it)) }
        }
    }

    /** Parses `Repr-Digest: sha-256=:base64:, sha-512=:base64:` (RFC 9530 structured field byte sequences). */
    fun parseRfc9530(value: String?): List<ServerDigest> {
        if (value.isNullOrBlank()) return emptyList()
        return value.split(',').mapNotNull { part ->
            val i = part.indexOf('=')
            if (i <= 0) return@mapNotNull null
            val jca = Algorithms.jca(part.substring(0, i)) ?: return@mapNotNull null
            val v = part.substring(i + 1).trim().substringBefore(';').trim()
            if (v.length < 2 || !v.startsWith(":") || !v.endsWith(":")) return@mapNotNull null
            decode(v.substring(1, v.length - 1))?.let { ServerDigest(jca, Hex.of(it)) }
        }
    }

    /** The strongest digest a response offers for the whole representation; null if none. */
    fun strongest(headers: Map<String, String?>): ServerDigest? {
        fun h(name: String) = headers.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value
        val all = parseRfc9530(h("Repr-Digest")) + parseLegacy(h("Digest"))
        return all.maxByOrNull { Algorithms.strength(it.algorithm) }
    }

    private fun decode(b64: String): ByteArray? = try {
        Base64.getDecoder().decode(b64.trim())
    } catch (_: IllegalArgumentException) {
        null
    }
}

/** A-0101 error handler against corrupt files: what happens when a finished file fails its check. */
object CorruptionPolicy {
    enum class Action { REPAIR_PIECES, REDOWNLOAD_FROM_MIRROR, REDOWNLOAD, KEEP_AND_FLAG, FAIL }

    data class Input(
        val hasPieceHashes: Boolean,
        val badPieceFraction: Double?,
        val mirrorsLeft: Int,
        val autoRepairsDone: Int,
        val maxAutoRepairs: Int = 2,
        /** The user asked to keep files that fail the check (they are renamed with a ".corrupt" mark, never opened automatically). */
        val keepCorrupt: Boolean = false,
    )

    fun decide(i: Input): Action = when {
        i.autoRepairsDone >= i.maxAutoRepairs -> if (i.keepCorrupt) Action.KEEP_AND_FLAG else Action.FAIL
        i.hasPieceHashes && i.badPieceFraction != null && i.badPieceFraction < 0.5 -> Action.REPAIR_PIECES
        i.mirrorsLeft > 0 -> Action.REDOWNLOAD_FROM_MIRROR
        else -> Action.REDOWNLOAD
    }

    fun flaggedName(name: String): String = "$name.corrupt"
}
