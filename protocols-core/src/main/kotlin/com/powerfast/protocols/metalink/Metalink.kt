package com.powerfast.protocols.metalink

import com.powerfast.protocols.ProtocolViolationException
import com.powerfast.protocols.SafeNames
import com.powerfast.protocols.net.SafeXml
import org.w3c.dom.Element
import java.io.File
import java.io.RandomAccessFile
import java.net.URI
import java.security.MessageDigest

enum class MetalinkVersion { V3, V4 }

/** [algorithm] is a JCA name ("SHA-256"); [hex] is lower case. */
data class MetalinkHash(val algorithm: String, val hex: String) {
    /** The form `:core` `Checksums.parse` reads, e.g. "sha256:ab…". Null for algorithms `:core` does not verify. */
    val checksumSpec: String? get() = when (algorithm) {
        "SHA-512" -> "sha512:$hex"; "SHA-256" -> "sha256:$hex"; "SHA-1" -> "sha1:$hex"; "MD5" -> "md5:$hex"; else -> null
    }
}

/** Hashes of consecutive pieces of [length] bytes (the last piece may be shorter). */
data class MetalinkPieces(val algorithm: String, val length: Long, val hashes: List<String>)

data class MetalinkSource(
    val url: String,
    val scheme: String,
    /** 1 = best … 999999 = worst (RFC 5854 §4.2.16). Metalink 3 "preference" (100 = best) is converted. */
    val priority: Int,
    /** ISO 3166-1 alpha-2 country code of the mirror, lower case, if given. */
    val location: String?,
    val maxConnections: Int? = null,
)

/** A torrent (or other metadata file) that describes the same content. Listed, never fetched by this module. */
data class MetalinkMetaUrl(val url: String, val mediaType: String, val priority: Int, val name: String?)

data class MetalinkFile(
    /** Relative path, every segment checked: it cannot leave the download folder. */
    val name: String,
    /** -1 if not given. */
    val size: Long,
    val hashes: List<MetalinkHash>,
    val pieces: List<MetalinkPieces>,
    val sources: List<MetalinkSource>,
    val metaUrls: List<MetalinkMetaUrl>,
    val identity: String? = null,
    val version: String? = null,
    val description: String? = null,
    /** True if the file carries an OpenPGP signature element. It is NOT verified by this module. */
    val hasSignature: Boolean = false,
)

data class Metalink(
    val version: MetalinkVersion,
    val files: List<MetalinkFile>,
    /** Why entries were dropped (unsafe names, no usable source…). Never silently discarded. */
    val rejected: List<String>,
    val origin: String? = null,
    val dynamic: Boolean = false,
    val generator: String? = null,
)

/**
 * Parser for Metalink 4 (RFC 5854, namespace `urn:ietf:params:xml:ns:metalink`) and Metalink 3
 * (`http://www.metalinker.org/`). Pure JVM. Untrusted input: DOCTYPE refused, sizes bounded, file names
 * accepted only as safe relative paths (RFC 5854 §4.1.2.1: no "..", no absolute paths), malformed hashes
 * and URLs dropped with a reason.
 */
object MetalinkParser {
    const val NS4 = "urn:ietf:params:xml:ns:metalink"
    const val NS3 = "http://www.metalinker.org/"
    private const val MAX_FILES = 10_000
    private const val MAX_SOURCES = 1_000
    private const val MAX_PIECES = 4_000_000

    fun parse(bytes: ByteArray): Metalink {
        val root = SafeXml.parse(bytes).documentElement
        if (root.localName != "metalink") throw ProtocolViolationException("not a Metalink document")
        return when (root.namespaceURI) {
            NS4 -> parse4(root)
            NS3 -> parse3(root)
            else -> throw ProtocolViolationException("unknown Metalink namespace")
        }
    }

    private fun hashAlgorithm(type: String?): String? = when (type?.lowercase()?.replace("-", "")) {
        "sha512" -> "SHA-512"; "sha384" -> "SHA-384"; "sha256" -> "SHA-256"; "sha224" -> "SHA-224"; "sha1" -> "SHA-1"; "md5" -> "MD5"
        else -> null
    }

    private fun hexLength(algorithm: String): Int = when (algorithm) {
        "SHA-512" -> 128; "SHA-384" -> 96; "SHA-256" -> 64; "SHA-224" -> 56; "SHA-1" -> 40; else -> 32
    }

    private fun hash(type: String?, text: String?): MetalinkHash? {
        val alg = hashAlgorithm(type) ?: return null
        val hex = text?.trim()?.lowercase() ?: return null
        if (hex.length != hexLength(alg) || !hex.all { it in '0'..'9' || it in 'a'..'f' }) return null
        return MetalinkHash(alg, hex)
    }

    private fun source(url: String?, priority: Int, location: String?, maxConnections: Int?, rejected: MutableList<String>, file: String): MetalinkSource? {
        val u = url?.trim().orEmpty()
        val uri = try { URI(u) } catch (_: Exception) { null }
        val scheme = uri?.scheme?.lowercase()
        if (uri == null || scheme == null || uri.host.isNullOrBlank()) {
            rejected += "$file: a source URL is not a usable absolute URL"
            return null
        }
        return MetalinkSource(u, scheme, priority.coerceIn(1, 999_999), location?.trim()?.lowercase()?.takeIf { it.length == 2 }, maxConnections?.takeIf { it > 0 })
    }

    private fun pieces(e: Element, ns: String, size: Long, file: String, rejected: MutableList<String>): MetalinkPieces? {
        val alg = hashAlgorithm(e.getAttribute("type"))
        val length = e.getAttribute("length").toLongOrNull()
        if (alg == null || length == null || length <= 0) { rejected += "$file: piece hashes with an unknown type or length were ignored"; return null }
        val hashEls = SafeXml.children(e, ns, "hash")
        if (hashEls.size > MAX_PIECES) { rejected += "$file: too many piece hashes"; return null }
        // Metalink 3 numbers the pieces; Metalink 4 relies on document order.
        val ordered = if (hashEls.all { it.hasAttribute("piece") }) hashEls.sortedBy { it.getAttribute("piece").toIntOrNull() ?: Int.MAX_VALUE } else hashEls
        val hashes = ordered.map { hash(e.getAttribute("type"), it.textContent)?.hex }
        if (hashes.any { it == null }) { rejected += "$file: malformed piece hash; piece hashes ignored"; return null }
        if (size >= 0 && hashes.size.toLong() != (size + length - 1) / length) { rejected += "$file: number of piece hashes does not match the size; piece hashes ignored"; return null }
        return MetalinkPieces(alg, length, hashes.filterNotNull())
    }

    private fun safeName(raw: String?, rejected: MutableList<String>): String? {
        val name = raw?.trim().orEmpty()
        val safe = SafeNames.safeRelativePathOrNull(name)
        if (safe == null) rejected += "a file entry with an unsafe or empty name was dropped"
        return safe
    }

    private fun parse4(root: Element): Metalink {
        val rejected = ArrayList<String>()
        val files = ArrayList<MetalinkFile>()
        val fileEls = SafeXml.children(root, NS4, "file")
        if (fileEls.size > MAX_FILES) throw ProtocolViolationException("too many files in the Metalink")
        for (f in fileEls) {
            val name = safeName(f.getAttribute("name"), rejected) ?: continue
            val size = SafeXml.text(f, NS4, "size")?.toLongOrNull()?.takeIf { it >= 0 } ?: -1
            val hashes = SafeXml.children(f, NS4, "hash").mapNotNull { hash(it.getAttribute("type"), it.textContent) }
            val pieces = SafeXml.children(f, NS4, "pieces").mapNotNull { pieces(it, NS4, size, name, rejected) }
            val sources = SafeXml.children(f, NS4, "url").take(MAX_SOURCES).mapNotNull {
                source(it.textContent, it.getAttribute("priority").toIntOrNull() ?: 999_999, it.getAttribute("location").ifEmpty { null }, null, rejected, name)
            }
            val meta = SafeXml.children(f, NS4, "metaurl").take(MAX_SOURCES).mapNotNull {
                val u = it.textContent?.trim().orEmpty()
                val type = it.getAttribute("mediatype").trim().lowercase()
                if (u.isEmpty() || type.isEmpty()) null
                else MetalinkMetaUrl(u, type, (it.getAttribute("priority").toIntOrNull() ?: 999_999).coerceIn(1, 999_999), it.getAttribute("name").ifEmpty { null })
            }
            if (sources.isEmpty() && meta.isEmpty()) { rejected += "$name: no usable source"; continue }
            files += MetalinkFile(name, size, hashes, pieces, sources, meta, SafeXml.text(f, NS4, "identity"), SafeXml.text(f, NS4, "version"),
                SafeXml.text(f, NS4, "description"), SafeXml.child(f, NS4, "signature") != null)
        }
        val origin = SafeXml.child(root, NS4, "origin")
        return Metalink(MetalinkVersion.V4, files, rejected, origin?.textContent?.trim()?.takeIf { it.isNotEmpty() },
            origin?.getAttribute("dynamic") == "true", SafeXml.text(root, NS4, "generator"))
    }

    private fun parse3(root: Element): Metalink {
        val rejected = ArrayList<String>()
        val files = ArrayList<MetalinkFile>()
        val fileEls = SafeXml.child(root, NS3, "files")?.let { SafeXml.children(it, NS3, "file") }.orEmpty()
        if (fileEls.size > MAX_FILES) throw ProtocolViolationException("too many files in the Metalink")
        for (f in fileEls) {
            val name = safeName(f.getAttribute("name"), rejected) ?: continue
            val size = SafeXml.text(f, NS3, "size")?.toLongOrNull()?.takeIf { it >= 0 } ?: -1
            val verification = SafeXml.child(f, NS3, "verification")
            val hashes = verification?.let { v -> SafeXml.children(v, NS3, "hash").mapNotNull { hash(it.getAttribute("type"), it.textContent) } }.orEmpty()
            val pieces = verification?.let { v -> SafeXml.children(v, NS3, "pieces").mapNotNull { pieces(it, NS3, size, name, rejected) } }.orEmpty()
            val signed = verification?.let { SafeXml.child(it, NS3, "signature") } != null
            val resources = SafeXml.child(f, NS3, "resources")
            val maxConn = resources?.getAttribute("maxconnections")?.toIntOrNull()
            val sources = ArrayList<MetalinkSource>()
            val meta = ArrayList<MetalinkMetaUrl>()
            for (u in resources?.let { SafeXml.children(it, NS3, "url") }.orEmpty().take(MAX_SOURCES)) {
                // preference: 100 = best, 1 = worst → priority 1 = best.
                val pref = (u.getAttribute("preference").toIntOrNull() ?: 50).coerceIn(0, 100)
                val priority = 101 - pref
                val type = u.getAttribute("type").trim().lowercase()
                val text = u.textContent?.trim().orEmpty()
                if (type == "bittorrent") { if (text.isNotEmpty()) meta += MetalinkMetaUrl(text, "torrent", priority, null); continue }
                source(text, priority, u.getAttribute("location").ifEmpty { null }, u.getAttribute("maxconnections").toIntOrNull() ?: maxConn, rejected, name)?.let { sources += it }
            }
            if (sources.isEmpty() && meta.isEmpty()) { rejected += "$name: no usable source"; continue }
            files += MetalinkFile(name, size, hashes, pieces, sources, meta, SafeXml.text(f, NS3, "identity"), SafeXml.text(f, NS3, "version"),
                SafeXml.text(f, NS3, "description"), signed)
        }
        return Metalink(MetalinkVersion.V3, files, rejected, root.getAttribute("origin").ifEmpty { null }, root.getAttribute("type") == "dynamic",
            root.getAttribute("generator").ifEmpty { null })
    }
}

/**
 * The order in which the sources of one Metalink file are tried, and what the result is checked against.
 * Sources whose scheme no engine handles are listed in [skipped] with the reason. Order: priority (1 first);
 * among equals a mirror in [preferredLocation] first, then encrypted schemes before clear-text ones; the
 * document order breaks remaining ties.
 */
class MirrorPlan(
    val file: MetalinkFile,
    supportedSchemes: Set<String>,
    preferredLocation: String? = null,
) {
    val skipped: List<Pair<String, String>> = file.sources.filter { it.scheme !in supportedSchemes }.map { it.scheme to "no engine for scheme '${it.scheme}'" }

    val sources: List<MetalinkSource> = file.sources.filter { it.scheme in supportedSchemes }
        .sortedWith(compareBy<MetalinkSource> { it.priority }
            .thenBy { if (preferredLocation != null && it.location == preferredLocation.lowercase()) 0 else 1 }
            .thenBy { if (it.scheme in ENCRYPTED) 0 else 1 })

    /** The strongest whole-file hash `:core` can verify (SHA-512 > SHA-256 > SHA-1 > MD5), or null. */
    val bestHash: MetalinkHash? = STRENGTH.firstNotNullOfOrNull { alg -> file.hashes.firstOrNull { it.algorithm == alg } }

    /** "sha256:…" for `:core` `Checksums`, or null: without it the download cannot be called verified. */
    val checksumSpec: String? get() = bestHash?.checksumSpec

    /** True when the only whole-file hash is MD5 or SHA-1: it detects damage, not deliberate substitution. */
    val weakHashOnly: Boolean get() = bestHash != null && bestHash.algorithm in setOf("MD5", "SHA-1")

    val bestPieces: MetalinkPieces? = STRENGTH.firstNotNullOfOrNull { alg -> file.pieces.firstOrNull { it.algorithm == alg } }

    /** The next source to try after the ones in [failedUrls] failed, or null when all were tried. */
    fun next(failedUrls: Set<String>): MetalinkSource? = sources.firstOrNull { it.url !in failedUrls }

    companion object {
        private val STRENGTH = listOf("SHA-512", "SHA-384", "SHA-256", "SHA-224", "SHA-1", "MD5")
        private val ENCRYPTED = setOf("https", "ftps", "ftpes", "sftp", "scp", "davs", "webdavs")

        /** A plan per file of [metalink]. */
        fun of(metalink: Metalink, supportedSchemes: Set<String>, preferredLocation: String? = null): List<MirrorPlan> =
            metalink.files.map { MirrorPlan(it, supportedSchemes, preferredLocation) }
    }
}

/** Checks a local file against Metalink piece hashes and names the damaged byte ranges (to fetch only those again). */
object PieceVerifier {
    /** Indexes of pieces whose hash differs (or that are missing from a short file). Empty = every piece matches. */
    fun badPieces(file: File, pieces: MetalinkPieces, shouldStop: () -> Boolean = { false }): List<Int> {
        val bad = ArrayList<Int>()
        val md = MessageDigest.getInstance(pieces.algorithm)
        val buf = ByteArray(256 * 1024)
        RandomAccessFile(file, "r").use { raf ->
            for ((i, expected) in pieces.hashes.withIndex()) {
                if (shouldStop()) break
                val start = i * pieces.length
                if (start >= raf.length()) { bad += i; continue }
                raf.seek(start)
                var left = minOf(pieces.length, raf.length() - start)
                md.reset()
                while (left > 0) {
                    val n = raf.read(buf, 0, minOf(buf.size.toLong(), left).toInt())
                    if (n < 0) break
                    md.update(buf, 0, n)
                    left -= n
                }
                if (md.digest().joinToString("") { "%02x".format(it) } != expected) bad += i
            }
        }
        return bad
    }

    /** Byte range [start, endExclusive) of piece [index] in a file of [size] bytes. */
    fun range(pieces: MetalinkPieces, index: Int, size: Long): LongRange = (index * pieces.length) until minOf(size, (index + 1) * pieces.length)
}
