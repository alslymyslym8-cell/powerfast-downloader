package com.powerfast.sources

import com.powerfast.plugins.net.SourceException
import com.powerfast.plugins.net.Urls
import com.powerfast.plugins.net.Xml
import com.powerfast.plugins.net.attrOrNull
import com.powerfast.plugins.net.child
import com.powerfast.plugins.net.children
import com.powerfast.plugins.net.descendants
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.Base64
import java.util.zip.CRC32

/** thunder:// links (A-0188): Base64 of "AA" + URL + "ZZ". Decoding only; the inner URL is then handled like any pasted link. */
object ThunderLink {
    fun decode(link: String): String? {
        if (!link.startsWith("thunder://", ignoreCase = true)) return null
        val raw = try { Base64.getDecoder().decode(link.substring(10).trim().trimEnd('/')) } catch (e: IllegalArgumentException) { return null }
        val s = String(raw, Charsets.UTF_8)
        if (!s.startsWith("AA") || !s.endsWith("ZZ") || s.length < 5) return null
        val url = s.substring(2, s.length - 2)
        return url.takeIf { Urls.scheme(it) in setOf("http", "https", "ftp", "ed2k", "magnet") }
    }
}

data class Ed2kFile(val name: String, val sizeBytes: Long, val md4Hex: String, val aichRoot: String?, val sources: List<String>)

/** ed2k file links (A-0185): parsing and validation only; there is no eDonkey transfer engine in this build. */
object Ed2kLink {
    fun parse(link: String): Ed2kFile? {
        if (!link.startsWith("ed2k://|file|", ignoreCase = true)) return null
        val p = link.substring("ed2k://|".length).split('|')
        if (p.size < 4) return null
        val size = p[2].toLongOrNull()?.takeIf { it >= 0 } ?: return null
        val hash = p[3].lowercase().takeIf { it.matches(Regex("^[0-9a-f]{32}$")) } ?: return null
        val rest = p.drop(4)
        return Ed2kFile(Urls.decode(p[1]), size, hash, rest.firstOrNull { it.startsWith("h=") }?.substring(2), rest.firstOrNull { it.startsWith("sources,") }?.substring(8)?.split(',')?.filter { it.isNotEmpty() } ?: emptyList())
    }
}

/** A content identifier, decoded far enough to verify a raw block. */
data class Cid(val version: Int, val codec: Long, val hashCode: Long, val digest: ByteArray) {
    val isRaw: Boolean get() = codec == 0x55L
    val isSha256: Boolean get() = hashCode == 0x12L && digest.size == 32
    override fun equals(other: Any?): Boolean = other is Cid && other.version == version && other.codec == codec && other.hashCode == hashCode && other.digest.contentEquals(digest)
    override fun hashCode(): Int = digest.contentHashCode()
}

/**
 * IPFS through an HTTP gateway (A-0198), IPNS names (A-0201) and the trustless check that is possible
 * without an IPLD decoder (A-0199, partial): a block fetched with `?format=raw` must hash to its CID.
 * Whole-file verification of multi-block (dag-pb) content needs a CAR/UnixFS reader, which is not here.
 */
object Ipfs {
    private const val B32 = "abcdefghijklmnopqrstuvwxyz234567"
    private const val B58 = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz"

    data class Ref(val ipns: Boolean, val root: String, val path: String)

    /** ipfs://CID/path, ipns://name/path, /ipfs/CID/path and gateway URLs (path and subdomain style). */
    fun parse(input: String): Ref? {
        val s = input.trim()
        Regex("^(ipfs|ipns)://([^/?#]+)(/[^?#]*)?", RegexOption.IGNORE_CASE).find(s)?.let { return ref(it.groupValues[1].lowercase() == "ipns", it.groupValues[2], it.groupValues[3]) }
        Regex("^(?:https?://[^/]+)?/(ipfs|ipns)/([^/?#]+)(/[^?#]*)?").find(s)?.let { return ref(it.groupValues[1] == "ipns", it.groupValues[2], it.groupValues[3]) }
        Regex("^https?://([a-z0-9.-]+)\\.(ipfs|ipns)\\.[^/]+(/[^?#]*)?", RegexOption.IGNORE_CASE).find(s)?.let { return ref(it.groupValues[2].lowercase() == "ipns", it.groupValues[1], it.groupValues[3]) }
        return null
    }

    private fun ref(ipns: Boolean, root: String, path: String): Ref? {
        if (!ipns && decodeCid(root) == null) return null
        if (ipns && !root.matches(Regex("^[A-Za-z0-9._-]{1,253}$"))) return null
        if (path.split('/').any { it == ".." }) return null
        return Ref(ipns, root, path)
    }

    fun gatewayUrl(ref: Ref, gateway: String = "https://ipfs.io", raw: Boolean = false): String {
        require(gateway.startsWith("https://")) { "gateway must be https" }
        val u = gateway.trimEnd('/') + (if (ref.ipns) "/ipns/" else "/ipfs/") + ref.root + ref.path
        return if (raw) "$u?format=raw" else u
    }

    fun decodeCid(cid: String): Cid? = try {
        when {
            cid.length == 46 && cid.startsWith("Qm") -> { val b = base58(cid); if (b.size == 34 && b[0] == 0x12.toByte() && b[1] == 0x20.toByte()) Cid(0, 0x70, 0x12, b.copyOfRange(2, 34)) else null }
            cid.startsWith("b") && cid.length in 10..200 -> {
                val b = base32(cid.substring(1))
                var pos = 0
                fun varint(): Long { var r = 0L; var shift = 0; while (true) { val x = b[pos++].toInt() and 0xff; r = r or ((x and 0x7f).toLong() shl shift); if (x and 0x80 == 0) return r; shift += 7; if (shift > 56) throw IllegalArgumentException() } }
                val version = varint(); val codec = varint(); val hash = varint(); val len = varint().toInt()
                if (version != 1L || pos + len != b.size) null else Cid(1, codec, hash, b.copyOfRange(pos, pos + len))
            }
            else -> null
        }
    } catch (e: Exception) { null }

    /** True when [block] is the raw block [cid] names. False for anything that cannot be checked here. */
    fun verifyRawBlock(cid: String, block: ByteArray): Boolean {
        val c = decodeCid(cid) ?: return false
        if (!c.isSha256) return false
        return MessageDigest.isEqual(MessageDigest.getInstance("SHA-256").digest(block), c.digest)
    }

    /** CIDv1 (base32, raw codec, sha2-256) of [block]: what a gateway must return for a single-block file added with raw leaves. */
    fun rawCidOf(block: ByteArray): String {
        val d = MessageDigest.getInstance("SHA-256").digest(block)
        return "b" + base32Encode(byteArrayOf(1, 0x55, 0x12, 0x20) + d)
    }

    private fun base32(s: String): ByteArray {
        val out = ByteArrayOutputStream(); var buf = 0; var bits = 0
        for (ch in s.lowercase()) { val v = B32.indexOf(ch); if (v < 0) throw IllegalArgumentException(); buf = (buf shl 5) or v; bits += 5; if (bits >= 8) { bits -= 8; out.write((buf shr bits) and 0xff) } }
        return out.toByteArray()
    }
    private fun base32Encode(b: ByteArray): String = buildString {
        var buf = 0; var bits = 0
        for (x in b) { buf = (buf shl 8) or (x.toInt() and 0xff); bits += 8; while (bits >= 5) { bits -= 5; append(B32[(buf shr bits) and 31]) } }
        if (bits > 0) append(B32[(buf shl (5 - bits)) and 31])
    }
    private fun base58(s: String): ByteArray {
        var n = java.math.BigInteger.ZERO
        for (ch in s) { val v = B58.indexOf(ch); if (v < 0) throw IllegalArgumentException(); n = n.multiply(java.math.BigInteger.valueOf(58)).add(java.math.BigInteger.valueOf(v.toLong())) }
        val raw = n.toByteArray().let { if (it.size > 1 && it[0] == 0.toByte()) it.copyOfRange(1, it.size) else it }
        return ByteArray(s.takeWhile { it == '1' }.length) + raw
    }
}

data class GopherItem(val type: Char, val display: String, val selector: String, val host: String, val port: Int) {
    val url: String get() = "gopher://$host${if (port == 70) "" else ":$port"}/$type$selector"
    val isDownloadable: Boolean get() = type in "0459gIs;dhp"
}

/** Gopher (RFC 1436, A-0205): URL → request line, and menu parsing. The app sends the request over a plain TCP socket through its proxy rules. */
object Gopher {
    data class Request(val host: String, val port: Int, val type: Char, val line: String)

    fun request(url: String): Request? {
        val m = Regex("^gopher://([A-Za-z0-9.-]+)(?::(\\d{1,5}))?(?:/(.)?(.*))?$").find(url.trim()) ?: return null
        val port = m.groupValues[2].toIntOrNull() ?: 70
        if (port !in 1..65535) return null
        val selector = Urls.decode(m.groupValues[4])
        // CR, LF and TAB would let a link smuggle a second request line.
        if (selector.any { it == '\r' || it == '\n' || it == '\u0000' }) return null
        return Request(m.groupValues[1].lowercase(), port, m.groupValues[3].firstOrNull() ?: '1', selector.replace("\t", "%09") + "\r\n")
    }

    fun parseMenu(text: String): List<GopherItem> = text.lineSequence().takeWhile { it.trimEnd('\r') != "." }.mapNotNull { raw ->
        val line = raw.trimEnd('\r')
        if (line.isEmpty()) return@mapNotNull null
        val f = line.substring(1).split('\t')
        if (f.size < 4) return@mapNotNull null
        if (line[0] == 'i' || line[0] == '3') return@mapNotNull GopherItem(line[0], f[0], "", "", 0)
        val port = f[3].trim().toIntOrNull()?.takeIf { it in 1..65535 } ?: return@mapNotNull null
        if (!f[2].matches(Regex("^[A-Za-z0-9.-]{1,253}$"))) return@mapNotNull null
        GopherItem(line[0], f[0], f[1], f[2].lowercase(), port)
    }.toList()
}

data class GeminiHeader(val status: Int, val meta: String) {
    val isSuccess: Boolean get() = status in 20..29
    val isRedirect: Boolean get() = status in 30..39
    val needsInput: Boolean get() = status in 10..19
    val needsClientCertificate: Boolean get() = status in 60..69
}

/**
 * Gemini (A-0204): response header and gemtext link parsing only. No transport is built: Gemini
 * servers normally use self-signed certificates accepted on first use, and this product does not
 * relax certificate validation (team rule: TLS validation is never disabled).
 */
object Gemini {
    fun header(line: String): GeminiHeader? {
        val l = line.trimEnd('\r', '\n')
        if (l.length < 2 || l.length > 1027 || !l[0].isDigit() || !l[1].isDigit()) return null
        if (l.length > 2 && l[2] != ' ') return null
        return GeminiHeader(l.substring(0, 2).toInt(), if (l.length > 3) l.substring(3) else "")
    }

    /** "=> URL label" lines outside preformatted blocks, resolved against [baseUrl]. */
    fun links(gemtext: String, baseUrl: String): List<Pair<String, String?>> {
        var pre = false
        val out = ArrayList<Pair<String, String?>>()
        for (line in gemtext.lineSequence()) {
            if (line.startsWith("```")) { pre = !pre; continue }
            if (pre || !line.startsWith("=>")) continue
            val parts = line.substring(2).trim().split(Regex("\\s+"), limit = 2)
            if (parts[0].isEmpty()) continue
            // java.net.URI resolves unknown schemes like any hierarchical URI.
            val url = Urls.resolve(baseUrl, parts[0]) ?: continue
            out += url to parts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
        }
        return out
    }
}

data class NzbSegment(val number: Int, val bytes: Long, val messageId: String)
data class NzbFile(val subject: String, val poster: String?, val date: Long?, val groups: List<String>, val segments: List<NzbSegment>) {
    val totalBytes: Long get() = segments.sumOf { it.bytes }
    /** File name as posters conventionally quote it in the subject. */
    val fileName: String? get() = Regex("\"([^\"]{1,255})\"").find(subject)?.groupValues?.get(1)?.substringAfterLast('/')?.substringAfterLast('\\')?.takeIf { it != "." && it != ".." }
    fun missingSegments(): List<Int> { val have = segments.map { it.number }.toSet(); val max = have.maxOrNull() ?: 0; return (1..max).filter { it !in have } }
}
data class Nzb(val meta: Map<String, String>, val files: List<NzbFile>) { val totalBytes: Long get() = files.sumOf { it.totalBytes } }

/** NZB files (A-0194): the list of Usenet articles that make up each file. */
object NzbParser {
    fun parse(xml: ByteArray): Nzb {
        // NZB files conventionally carry a DOCTYPE; it is cut out before the strict XML reader sees the document.
        var text = String(xml, Charsets.UTF_8)
        text = Regex("<!DOCTYPE[^>\\[]{0,500}>", RegexOption.IGNORE_CASE).replaceFirst(text, "")
        val root = Xml.parse(text)
        if (root.tagName.substringAfter(':') != "nzb") throw SourceException("nzb-invalid", "not an NZB document")
        val meta = root.child("head")?.children("meta").orEmpty().mapNotNull { m -> m.attrOrNull("type")?.let { it to (m.textContent?.trim() ?: "") } }.toMap()
        val files = root.children("file").map { f ->
            val segs = f.child("segments")?.children("segment").orEmpty().mapNotNull { s ->
                val id = s.textContent?.trim()?.takeIf { it.isNotEmpty() && it.length <= 250 && it.none { c -> c.isWhitespace() || c == '<' || c == '>' } } ?: return@mapNotNull null
                NzbSegment(s.attrOrNull("number")?.toIntOrNull() ?: return@mapNotNull null, s.attrOrNull("bytes")?.toLongOrNull() ?: 0, id)
            }.sortedBy { it.number }
            NzbFile(f.attrOrNull("subject") ?: "", f.attrOrNull("poster"), f.attrOrNull("date")?.toLongOrNull(), f.child("groups")?.children("group").orEmpty().mapNotNull { it.textContent?.trim() }, segs)
        }
        return Nzb(meta, files)
    }
}

data class YencPart(val name: String?, val totalSize: Long?, val part: Int?, val begin: Long?, val end: Long?, val data: ByteArray, val crcOk: Boolean?)

/** yEnc and uuencode decoding (A-0195). */
object Yenc {
    private fun attrs(line: String): Map<String, String> {
        val out = HashMap<String, String>()
        val nameAt = line.indexOf(" name=")
        val head = if (nameAt >= 0) line.substring(0, nameAt) else line
        if (nameAt >= 0) out["name"] = line.substring(nameAt + 6).trim()
        Regex("(\\w+)=(\\S+)").findAll(head).forEach { out[it.groupValues[1]] = it.groupValues[2] }
        return out
    }

    /** Decodes one article body. Throws when the framing is missing or the decoded size disagrees with =yend. */
    fun decode(article: ByteArray): YencPart {
        val lines = splitLines(article)
        val bi = lines.indexOfFirst { startsWith(it, "=ybegin ") }
        if (bi < 0) throw SourceException("yenc-invalid", "no =ybegin line")
        val begin = attrs(String(lines[bi], Charsets.ISO_8859_1))
        var i = bi + 1
        var part: Map<String, String> = emptyMap()
        if (i < lines.size && startsWith(lines[i], "=ypart ")) { part = attrs(String(lines[i], Charsets.ISO_8859_1)); i++ }
        val out = ByteArrayOutputStream()
        var end: Map<String, String>? = null
        while (i < lines.size) {
            val l = lines[i++]
            if (startsWith(l, "=yend")) { end = attrs(String(l, Charsets.ISO_8859_1)); break }
            var j = 0
            // NNTP dot-stuffing: a leading ".." stands for ".".
            if (l.size >= 2 && l[0] == '.'.code.toByte() && l[1] == '.'.code.toByte()) j = 1
            while (j < l.size) {
                var b = l[j++].toInt() and 0xff
                if (b == '='.code) { if (j >= l.size) break; b = ((l[j++].toInt() and 0xff) - 64) and 0xff }
                out.write((b - 42) and 0xff)
            }
        }
        if (end == null) throw SourceException("yenc-invalid", "no =yend line")
        val data = out.toByteArray()
        end["size"]?.toLongOrNull()?.let { if (it != data.size.toLong()) throw SourceException("yenc-size", "decoded ${data.size} bytes, the article says $it") }
        val expected = (end["pcrc32"] ?: end["crc32"])?.toLongOrNull(16)
        val crc = CRC32().also { it.update(data) }.value
        return YencPart(begin["name"], begin["size"]?.toLongOrNull(), (part.isNotEmpty()).let { begin["part"]?.toIntOrNull() }, part["begin"]?.toLongOrNull(), part["end"]?.toLongOrNull(), data, expected?.let { it == crc })
    }

    fun encode(data: ByteArray, name: String, lineLength: Int = 128): ByteArray {
        val out = ByteArrayOutputStream()
        out.write("=ybegin line=$lineLength size=${data.size} name=$name\r\n".toByteArray(Charsets.ISO_8859_1))
        var col = 0
        for (x in data) {
            val b = ((x.toInt() and 0xff) + 42) and 0xff
            val critical = b == 0 || b == 10 || b == 13 || b == '='.code || (col == 0 && (b == '.'.code || b == 9 || b == 32))
            if (critical) { out.write('='.code); out.write((b + 64) and 0xff); col += 2 } else { out.write(b); col++ }
            if (col >= lineLength) { out.write(13); out.write(10); col = 0 }
        }
        if (col > 0) { out.write(13); out.write(10) }
        out.write("=yend size=${data.size} crc32=%08x\r\n".format(CRC32().also { it.update(data) }.value).toByteArray(Charsets.ISO_8859_1))
        return out.toByteArray()
    }

    /** Classic uuencode ("begin 644 name" … "end"). */
    fun uudecode(text: String): Pair<String, ByteArray> {
        val lines = text.lines()
        val bi = lines.indexOfFirst { it.startsWith("begin ") }
        if (bi < 0) throw SourceException("uu-invalid", "no begin line")
        val name = lines[bi].split(' ', limit = 3).getOrNull(2)?.trim() ?: ""
        val out = ByteArrayOutputStream()
        for (l in lines.drop(bi + 1)) {
            if (l == "end") return name to out.toByteArray()
            if (l.isEmpty()) continue
            val n = (l[0].code - 32) and 63
            if (n == 0) continue
            val vals = l.drop(1).map { (it.code - 32) and 63 }
            var written = 0; var k = 0
            while (written < n && k + 1 < vals.size) {
                val a = vals[k]; val b = vals[k + 1]; val c = vals.getOrElse(k + 2) { 0 }; val d = vals.getOrElse(k + 3) { 0 }
                val triple = intArrayOf((a shl 2) or (b shr 4), ((b and 15) shl 4) or (c shr 2), ((c and 3) shl 6) or d)
                for (t in triple) if (written < n) { out.write(t and 0xff); written++ }
                k += 4
            }
        }
        throw SourceException("uu-invalid", "no end line")
    }

    private fun startsWith(line: ByteArray, prefix: String): Boolean = line.size >= prefix.length && prefix.indices.all { line[it] == prefix[it].code.toByte() }
    private fun splitLines(b: ByteArray): List<ByteArray> {
        val out = ArrayList<ByteArray>(); var start = 0
        for (i in b.indices) if (b[i] == 10.toByte()) { val end = if (i > start && b[i - 1] == 13.toByte()) i - 1 else i; out += b.copyOfRange(start, end); start = i + 1 }
        if (start < b.size) out += b.copyOfRange(start, b.size)
        return out
    }
}
