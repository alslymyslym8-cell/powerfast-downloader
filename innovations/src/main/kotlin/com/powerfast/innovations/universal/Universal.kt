package com.powerfast.innovations.universal

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.datacost.costMicro

/** N-046 — universal identifier box: recognise things that are not URLs and route them to the right resolver. */
object IdentifierBox {
    enum class Kind { URL, MAGNET, INFO_HASH_V1, INFO_HASH_V2, DOI, ARXIV, ISBN, IPFS_CID, IPNS_NAME, REPO_RELEASE, MODEL_HUB, APP_PACKAGE, ED2K, UNKNOWN }
    /** [target] is what the resolver receives (a canonical URL or identifier); [resolver] names the module that owns it. */
    data class Routed(val kind: Kind, val canonical: String, val target: String?, val resolver: String)

    private val B32 = Regex("(?i)^[a-z2-7]{32}$")
    fun route(input: String): Routed {
        val s = input.trim()
        fun r(k: Kind, c: String, t: String?, res: String) = Routed(k, c, t, res)
        if (s.matches(Regex("(?i)^(https?|ftp|ftps|sftp)://\\S+$"))) {
            Regex("(?i)^https?://(?:dx\\.)?doi\\.org/(10\\.\\d{4,9}/\\S+)$").find(s)?.let { return r(Kind.DOI, it.groupValues[1], "https://doi.org/" + it.groupValues[1], "discovery") }
            return r(Kind.URL, s, s, "downloads") }
        if (s.startsWith("magnet:?", true)) return r(Kind.MAGNET, s, s, "torrent")
        if (s.startsWith("ed2k://", true)) return r(Kind.ED2K, s, null, "unsupported")
        if (s.startsWith("ipfs://", true)) return route(s.substring(7).substringBefore('/')).let { if (it.kind == Kind.IPFS_CID) it.copy(canonical = s) else r(Kind.UNKNOWN, s, null, "none") }
        if (s.startsWith("ipns://", true)) return r(Kind.IPNS_NAME, s, s, "ipfs")
        if (s.matches(Regex("(?i)^[0-9a-f]{40}$")) || B32.matches(s)) return r(Kind.INFO_HASH_V1, s.lowercase(), "magnet:?xt=urn:btih:" + s.lowercase(), "torrent")
        if (s.matches(Regex("(?i)^(1220)?[0-9a-f]{64}$"))) return r(Kind.INFO_HASH_V2, s.lowercase().removePrefix("1220").let { if (it.length == 64) it else s.lowercase() }, "magnet:?xt=urn:btmh:1220" + s.lowercase().takeLast(64), "torrent")
        Regex("(?i)^(?:doi:\\s*)?(10\\.\\d{4,9}/\\S+)$").find(s)?.let { return r(Kind.DOI, it.groupValues[1], "https://doi.org/" + it.groupValues[1], "discovery") }
        Regex("(?i)^(?:arxiv:\\s*)?(\\d{4}\\.\\d{4,5}(?:v\\d+)?)$").find(s)?.let { return r(Kind.ARXIV, it.groupValues[1], "https://arxiv.org/pdf/" + it.groupValues[1], "downloads") }
        if (Ipfs.parseCid(s) != null) return r(Kind.IPFS_CID, s, "ipfs://$s", "ipfs")
        val isbn = s.removePrefix("ISBN").removePrefix("isbn").trim(' ', ':').replace("-", "").replace(" ", "")
        if (validIsbn(isbn)) return r(Kind.ISBN, isbn, null, "catalogue")
        Regex("(?i)^(?:hf:|huggingface:)([\\w.-]+/[\\w.-]+)$").find(s)?.let { return r(Kind.MODEL_HUB, it.groupValues[1], "https://huggingface.co/" + it.groupValues[1], "repository") }
        Regex("(?i)^(?:gh:|github:)?([\\w.-]+/[\\w.-]+)$").find(s)?.takeIf { !s.contains("..") }?.let { return r(Kind.REPO_RELEASE, it.groupValues[1], "https://github.com/" + it.groupValues[1] + "/releases", "repository") }
        if (s.matches(Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*){2,}$"))) return r(Kind.APP_PACKAGE, s, null, "app-repository")
        return r(Kind.UNKNOWN, s, null, "none")
    }
    fun validIsbn(d: String): Boolean = when (d.length) {
        13 -> d.all { it.isDigit() } && (d.startsWith("978") || d.startsWith("979")) && d.mapIndexed { i, c -> (c - '0') * (if (i % 2 == 0) 1 else 3) }.sum() % 10 == 0
        10 -> d.take(9).all { it.isDigit() } && (d[9].isDigit() || d[9] == 'X' || d[9] == 'x') && d.mapIndexed { i, c -> (if (c == 'X' || c == 'x') 10 else c - '0') * (10 - i) }.sum() % 11 == 0
        else -> false }
}

/** N-056 — verified multi-gateway IPFS retrieval: every block is checked against its CID locally, so no gateway is trusted. */
object Ipfs {
    data class Cid(val version: Int, val codec: Long, val hashCode: Long, val digest: ByteArray)
    private const val B32 = "abcdefghijklmnopqrstuvwxyz234567"; private const val B58 = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz"
    private fun b32(s: String): ByteArray? { var bits = 0; var acc = 0; val out = java.io.ByteArrayOutputStream()
        for (c in s.lowercase()) { val v = B32.indexOf(c); if (v < 0) return null; acc = (acc shl 5) or v; bits += 5; if (bits >= 8) { bits -= 8; out.write((acc shr bits) and 255) } }
        return out.toByteArray() }
    private fun b58(s: String): ByteArray? { var n = java.math.BigInteger.ZERO; for (c in s) { val v = B58.indexOf(c); if (v < 0) return null; n = n.multiply(java.math.BigInteger.valueOf(58)).add(java.math.BigInteger.valueOf(v.toLong())) }
        val raw = n.toByteArray().let { if (it.size > 1 && it[0] == 0.toByte()) it.copyOfRange(1, it.size) else it }; return ByteArray(s.takeWhile { it == '1' }.length) + raw }
    private fun varint(b: ByteArray, pos: IntArray): Long? { var r = 0L; var shift = 0; while (pos[0] < b.size && shift < 63) { val x = b[pos[0]++].toInt() and 255; r = r or ((x and 127).toLong() shl shift); if (x and 128 == 0) return r; shift += 7 }; return null }

    /** CIDv0 (Qm…, base58, dag-pb + sha2-256) and CIDv1 in base32 (b…). Only sha2-256 digests are accepted for verification. */
    fun parseCid(s: String): Cid? {
        if (s.length == 46 && s.startsWith("Qm")) { val b = b58(s) ?: return null; return if (b.size == 34 && b[0] == 0x12.toByte() && b[1] == 0x20.toByte()) Cid(0, 0x70, 0x12, b.copyOfRange(2, 34)) else null }
        if (s.length < 20 || (s[0] != 'b' && s[0] != 'B')) return null
        val b = b32(s.substring(1)) ?: return null; val pos = intArrayOf(0)
        val ver = varint(b, pos) ?: return null; val codec = varint(b, pos) ?: return null; val h = varint(b, pos) ?: return null; val len = varint(b, pos) ?: return null
        if (ver != 1L || len <= 0 || pos[0] + len > b.size) return null
        return Cid(1, codec, h, b.copyOfRange(pos[0], pos[0] + len.toInt()))
    }
    /** True only when [block] hashes to the CID's digest (sha2-256). Anything else is refused, never "probably fine". */
    fun verifyBlock(cid: Cid, block: ByteArray): Boolean = cid.hashCode == 0x12L && java.security.MessageDigest.isEqual(Hashes.sha256(block), cid.digest)
    fun blockUrl(gateway: String, cid: String): String = gateway.trimEnd('/') + "/ipfs/" + cid + "?format=raw"

    data class Fetched(val block: ByteArray?, val goodGateway: String?, val liars: List<String>, val failed: List<String>)
    /** Asks gateways in turn until one returns a block that verifies; a gateway serving a wrong block is recorded as a liar. */
    fun fetchVerified(cidText: String, gateways: List<String>, get: (String) -> ByteArray?): Fetched {
        val cid = parseCid(cidText) ?: return Fetched(null, null, emptyList(), gateways); val liars = ArrayList<String>(); val failed = ArrayList<String>()
        for (g in gateways) { val b = runCatching { get(blockUrl(g, cidText)) }.getOrNull(); if (b == null) { failed += g; continue }; if (verifyBlock(cid, b)) return Fetched(b, g, liars, failed); liars += g }
        return Fetched(null, null, liars, failed)
    }
}

/** N-055 — open directory and remote folder browser: parse auto-index pages (Apache, nginx, lighttpd, IIS-like) into entries. */
object OpenDirectory {
    data class Entry(val name: String, val url: String, val directory: Boolean, val bytes: Long?)
    private val A = Regex("(?is)<a\\s[^>]*href\\s*=\\s*(\"([^\"]*)\"|'([^']*)'|([^\\s>]+))[^>]*>(.*?)</a>([^<\\n\\r]*)")
    private val SIZE = Regex("(?i)(?:^|\\s)(\\d+(?:\\.\\d+)?)\\s*([KMGT]i?B?|B|bytes)?\\s*$")

    fun looksLikeIndex(html: String): Boolean = Regex("(?i)<title>\\s*(Index of|Directory listing|\\[To Parent Directory\\])").containsMatchIn(html) || Regex("(?i)<h1>\\s*Index of").containsMatchIn(html)

    fun parse(html: String, baseUrl: String): List<Entry> {
        val base = if (baseUrl.endsWith("/")) baseUrl else baseUrl.substringBeforeLast('/') + "/"; val out = LinkedHashMap<String, Entry>()
        for (m in A.findAll(html)) { val href = (m.groupValues[2].ifEmpty { m.groupValues[3].ifEmpty { m.groupValues[4] } }).replace("&amp;", "&"); val tail = m.groupValues[6]
            if (href.isEmpty() || href.startsWith("?") || href.startsWith("#") || href.startsWith("/") || href.startsWith("..") || href.contains("://") || href.startsWith("mailto:", true) || href.startsWith("javascript:", true)) continue
            val clean = href.substringBefore('?').substringBefore('#'); if (clean.trimEnd('/').contains('/')) continue // only direct children
            val name = runCatching { java.net.URLDecoder.decode(clean.trimEnd('/').replace("+", "%2B"), "UTF-8") }.getOrDefault(clean.trimEnd('/')); if (name.isEmpty() || name == "." || name == "..") continue
            val dir = clean.endsWith("/")
            val bytes = if (dir) null else SIZE.find(tail.trim())?.let { s -> val v = s.groupValues[1].toDouble(); val u = s.groupValues[2].uppercase()
                Math.round(v * when { u.startsWith("K") -> 1024.0; u.startsWith("M") -> 1048576.0; u.startsWith("G") -> 1073741824.0; u.startsWith("T") -> 1099511627776.0; else -> 1.0 }) }
            out.putIfAbsent(name, Entry(name, base + clean, dir, bytes)) }
        return out.values.toList()
    }
    data class FolderCost(val files: Int, val knownBytes: Long, val unknown: Int, val costMicro: Long)
    /** Size and cost of a selection before it is downloaded; sizes rounded by the index ("1.2M") make this an estimate. */
    fun cost(entries: List<Entry>, microPerMb: Long): FolderCost { val files = entries.filter { !it.directory }; val known = files.sumOf { it.bytes ?: 0 }; return FolderCost(files.size, known, files.count { it.bytes == null }, costMicro(known, microPerMb)) }
    /** Local relative path that preserves the folder structure; refuses traversal. */
    fun localPath(rootUrl: String, fileUrl: String): String? { if (!fileUrl.startsWith(rootUrl)) return null
        val rel = runCatching { java.net.URLDecoder.decode(fileUrl.substring(rootUrl.length).replace("+", "%2B"), "UTF-8") }.getOrNull() ?: return null
        return com.powerfast.innovations.datacost.RemoteZip.safePath(rel) }
}

/** N-054 — survey-first site grab with a budget. */
object SiteSurvey {
    data class Sample(val url: String, val bytes: Long?, val type: String /* text | image | media | other */)
    data class Estimate(val files: Int, val bytes: Long, val byType: Map<String, Long>, val costMicro: Long, val sampled: Int)
    /** Scales a light sample (HEAD requests on a subset of discovered links) to the number of links found. */
    fun estimate(discoveredLinks: Int, sample: List<Sample>, microPerMb: Long): Estimate {
        val known = sample.filter { it.bytes != null }; if (known.isEmpty()) return Estimate(discoveredLinks, 0, emptyMap(), 0, 0)
        val scale = discoveredLinks.toDouble() / known.size; val byType = known.groupBy { it.type }.mapValues { e -> Math.round(e.value.sumOf { it.bytes!! } * scale) }
        val total = byType.values.sum(); return Estimate(discoveredLinks, total, byType, costMicro(total, microPerMb), known.size) }

    /** The crawl cap: stops within one file of the cap; text first, images later when asked. */
    class Crawl(private val capBytes: Long, private val textFirst: Boolean = true) {
        var spent = 0L; private set; var stopped = false; private set
        fun order(items: List<Sample>): List<Sample> = if (textFirst) items.sortedBy { when (it.type) { "text" -> 0; "other" -> 1; "image" -> 2; else -> 3 } } else items
        /** Call before each file; false = stop the crawl. A file of unknown size is allowed while the cap is not reached. */
        fun mayFetch(nextBytes: Long?): Boolean { if (stopped) return false; if (spent >= capBytes || (nextBytes != null && spent + nextBytes > capBytes)) { stopped = spent >= capBytes || nextBytes == null; return false }; return true }
        fun onFetched(bytes: Long) { spent += bytes; if (spent >= capBytes) stopped = true }
    }
}

/** N-053 — watch any source within a budget: per-subscription data cap, retention, checks only in cheap windows. */
class Subscriptions {
    data class Sub(val id: String, val url: String, val kind: String /* rss | release-page | open-directory | catalogue */, val capBytesPerPeriod: Long, val keepLatest: Int, val checkOnlyInWindow: String?, val periodDays: Int = 30)
    data class Item(val key: String, val url: String, val bytes: Long?, val publishedMs: Long)
    private class State { val seen = LinkedHashSet<String>(); var spent = 0L; var periodStartMs = 0L; val kept = ArrayDeque<String>() }
    private val subs = LinkedHashMap<String, Sub>(); private val state = HashMap<String, State>()
    fun put(s: Sub, nowMs: Long) { subs[s.id] = s; state.getOrPut(s.id) { State().also { it.periodStartMs = nowMs } } }
    fun spent(id: String) = state[id]?.spent ?: 0

    fun mayCheck(id: String, openWindow: String?): Boolean { val s = subs[id] ?: return false; return s.checkOnlyInWindow == null || s.checkOnlyInWindow == openWindow }
    data class Decision(val fetch: List<Item>, val skippedOverCap: List<Item>, val expire: List<String>)
    /** New items oldest first while they fit the cap (never exceeded: an item of unknown size is taken only when the cap is untouched by it being the single allowance check). Returns also what retention removes. */
    fun onFeed(id: String, items: List<Item>, nowMs: Long, openWindow: String?): Decision {
        val s = subs[id] ?: return Decision(emptyList(), emptyList(), emptyList()); val st = state[id]!!
        if (!mayCheck(id, openWindow)) return Decision(emptyList(), emptyList(), emptyList())
        if (nowMs - st.periodStartMs >= s.periodDays * 86_400_000L) { st.periodStartMs = nowMs; st.spent = 0 }
        val fetch = ArrayList<Item>(); val over = ArrayList<Item>(); val expire = ArrayList<String>()
        for (i in items.filter { it.key !in st.seen }.sortedBy { it.publishedMs }) {
            val b = i.bytes; if (b == null || st.spent + b > s.capBytesPerPeriod) { over += i; continue }
            st.seen += i.key; st.spent += b; fetch += i; st.kept.addLast(i.key); while (st.kept.size > s.keepLatest) expire += st.kept.removeFirst() }
        return Decision(fetch, over, expire)
    }
}

/** N-049 — offline knowledge packs catalogue, Arabic-first: editions with size and cost, update detection, reader hand-over. */
object KnowledgePacks {
    data class Edition(val packId: String, val title: String, val language: String, val flavour: String /* maxi | nopic | mini */, val date: String /* yyyy-MM */, val bytes: Long, val url: String, val sha256: String?, val reader: String /* zim | map | epub | pdf */)
    data class Line(val edition: Edition, val costMicro: Long)
    /** Arabic editions first, then by pack, smallest flavour first. */
    fun list(catalogue: List<Edition>, microPerMb: Long, preferLanguage: String = "ar"): List<Line> =
        catalogue.sortedWith(compareBy<Edition>({ if (it.language == preferLanguage) 0 else 1 }, { it.packId }, { it.bytes })).map { Line(it, costMicro(it.bytes, microPerMb)) }
    data class Installed(val packId: String, val language: String, val flavour: String, val date: String)
    /** A newer edition of the same pack, language and flavour. */
    fun updates(installed: List<Installed>, catalogue: List<Edition>): List<Pair<Installed, Edition>> = installed.mapNotNull { i ->
        catalogue.filter { it.packId == i.packId && it.language == i.language && it.flavour == i.flavour && it.date > i.date }.maxByOrNull { it.date }?.let { i to it } }
    /** MIME type handed to the reader app with ACTION_VIEW (Kiwix for ZIM, a maps app, a book reader). The app never opens these itself. */
    fun readerMime(reader: String): String = when (reader) { "zim" -> "application/x-zim"; "epub" -> "application/epub+zip"; "pdf" -> "application/pdf"; "map" -> "application/octet-stream"; else -> "application/octet-stream" }
}

/** N-057 — large-file passport for firmware and disk images: FAT32 pre-flight, split with a manifest, verified rejoin. */
object LargeFilePassport {
    const val FAT32_MAX: Long = 4L * 1024 * 1024 * 1024 - 1
    enum class Preflight { OK, NEEDS_SPLIT_FAT32, NOT_ENOUGH_SPACE }
    fun preflight(bytes: Long, fileSystem: String, freeBytes: Long): Preflight = when { bytes > freeBytes -> Preflight.NOT_ENOUGH_SPACE; bytes > FAT32_MAX && fileSystem.lowercase() in setOf("vfat", "fat32", "msdos", "fat") -> Preflight.NEEDS_SPLIT_FAT32; else -> Preflight.OK }

    data class Part(val name: String, val bytes: Long, val sha256: String)
    data class Manifest(val name: String, val bytes: Long, val sha256: String, val parts: List<Part>) {
        fun toJson() = com.powerfast.innovations.common.Json.write(linkedMapOf("format" to "powerfast-split-1", "name" to name, "bytes" to bytes, "sha256" to sha256, "parts" to parts.map { linkedMapOf("name" to it.name, "bytes" to it.bytes, "sha256" to it.sha256) })) }
    fun parse(json: String): Manifest? = runCatching { val o = com.powerfast.innovations.common.Json.obj(json); if (o["format"] != "powerfast-split-1") return null
        @Suppress("UNCHECKED_CAST") Manifest(o["name"] as String, (o["bytes"] as Number).toLong(), o["sha256"] as String, (o["parts"] as List<Map<String, Any?>>).map { Part(it["name"] as String, (it["bytes"] as Number).toLong(), it["sha256"] as String) }) }.getOrNull()

    /** Splits [source] into parts of at most [partBytes] inside [dir] (names `<name>.001`…), hashing in the same pass. */
    fun split(source: java.io.File, dir: java.io.File, partBytes: Long = FAT32_MAX): Manifest {
        require(partBytes > 0); dir.mkdirs(); val whole = java.security.MessageDigest.getInstance("SHA-256"); val parts = ArrayList<Part>(); val buf = ByteArray(1 shl 16)
        source.inputStream().buffered().use { inp -> var idx = 1; var eof = false
            while (!eof) { val pf = java.io.File(dir, "${source.name}.${idx.toString().padStart(3, '0')}"); val md = java.security.MessageDigest.getInstance("SHA-256"); var written = 0L
                pf.outputStream().buffered().use { out -> while (written < partBytes) { val n = inp.read(buf, 0, minOf(buf.size.toLong(), partBytes - written).toInt()); if (n < 0) { eof = true; break }; out.write(buf, 0, n); md.update(buf, 0, n); whole.update(buf, 0, n); written += n } }
                if (written == 0L) { pf.delete(); break }; parts += Part(pf.name, written, Hashes.hex(md.digest())); idx++ } }
        return Manifest(source.name, source.length(), Hashes.hex(whole.digest()), parts)
    }
    sealed class Rejoin { data class Ok(val file: java.io.File) : Rejoin(); data class Failed(val reason: String, val badParts: List<String>) : Rejoin() }
    /** Rejoins on the target device; every part and the whole file must match the manifest (and the vendor's [publishedSha256] when given). */
    fun rejoin(m: Manifest, dir: java.io.File, target: java.io.File, publishedSha256: String? = null): Rejoin {
        if (publishedSha256 != null && !Hashes.sameDigest(publishedSha256, m.sha256)) return Rejoin.Failed("manifest hash differs from the vendor's published checksum", emptyList())
        val bad = m.parts.filter { p -> val f = java.io.File(dir, p.name); !f.isFile || f.length() != p.bytes || !Hashes.sameDigest(Hashes.sha256Hex(f), p.sha256) }.map { it.name }
        if (bad.isNotEmpty()) return Rejoin.Failed("parts missing or damaged", bad)
        val tmp = java.io.File(target.path + ".pfpart"); val md = java.security.MessageDigest.getInstance("SHA-256")
        tmp.outputStream().buffered().use { out -> val buf = ByteArray(1 shl 16); for (p in m.parts) java.io.File(dir, p.name).inputStream().use { i -> while (true) { val n = i.read(buf); if (n < 0) break; out.write(buf, 0, n); md.update(buf, 0, n) } } }
        if (!Hashes.sameDigest(Hashes.hex(md.digest()), m.sha256)) { tmp.delete(); return Rejoin.Failed("rejoined file hash differs", emptyList()) }
        if (target.exists()) target.delete(); return if (tmp.renameTo(target)) Rejoin.Ok(target) else Rejoin.Failed("cannot rename", emptyList())
    }
}

/** N-047 — model and dataset repository mode: per-file selection with published hashes and alternative endpoints. */
object RepositoryMode {
    data class RepoFile(val path: String, val bytes: Long, val sha256: String?, val lfs: Boolean)
    /** Parses a hub tree listing (JSON array of {type,path,size,lfs:{oid,size}}), the public metadata format of model hubs. */
    fun parseTree(json: String): List<RepoFile> = runCatching { (com.powerfast.innovations.common.Json.parse(json) as List<*>).mapNotNull { x -> @Suppress("UNCHECKED_CAST") val m = x as? Map<String, Any?> ?: return@mapNotNull null
        if (m["type"] != "file") return@mapNotNull null; @Suppress("UNCHECKED_CAST") val lfs = m["lfs"] as? Map<String, Any?>
        RepoFile(m["path"] as String, ((lfs?.get("size") ?: m["size"]) as Number).toLong(), (lfs?.get("oid") as? String)?.removePrefix("sha256:"), lfs != null) } }.getOrDefault(emptyList())
    fun fileUrl(endpoint: String, repo: String, revision: String, path: String): String = endpoint.trimEnd('/') + "/" + repo + "/resolve/" + revision + "/" + path.split('/').joinToString("/") { java.net.URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
    /** Primary endpoint then the alternatives (mirrors the user configured), as a mirror list for the download engine. */
    fun sources(endpoints: List<String>, repo: String, revision: String, f: RepoFile): List<String> = endpoints.map { fileUrl(it, repo, revision, f.path) }
    fun selection(files: List<RepoFile>, globs: List<String>): List<RepoFile> { val res = globs.map { Regex("^" + Regex.escape(it).replace("*", "\\E.*\\Q").replace("?", "\\E.\\Q") + "$", RegexOption.IGNORE_CASE) }; return files.filter { f -> res.any { it.matches(f.path) } } }
    fun verify(f: RepoFile, actualSha256: String): Boolean? = f.sha256?.let { Hashes.sameDigest(it, actualSha256) }
}

/** N-036 — "what is this file?" card built from ≤64 KB: true type, redirect chain, age, archive contents, first text lines. */
object FileCard {
    data class Card(val trueType: String, val declaredType: String?, val typeMatches: Boolean?, val finalHost: String?, val redirectHosts: List<String>, val ageDays: Long?, val archiveEntries: List<String>, val textPreview: String?, val warnings: List<String>, val probeBytes: Int)
    const val MAX_PROBE = 64 * 1024

    /** Type from the first bytes (a compact set; the full registry lives in :discovery, which the app passes in as [discoveredType] when it has it). */
    fun sniff(head: ByteArray): String { fun at(off: Int, vararg v: Int) = head.size >= off + v.size && v.indices.all { (head[off + it].toInt() and 255) == v[it] }
        fun ascii(off: Int, s: String) = head.size >= off + s.length && s.indices.all { head[off + it] == s[it].code.toByte() }
        return when { ascii(0, "%PDF-") -> "pdf"; at(0, 0x50, 0x4B, 3, 4) -> "zip"; ascii(0, "Rar!") -> "rar"; at(0, 0x37, 0x7A, 0xBC, 0xAF) -> "7z"; at(0, 0x1F, 0x8B) -> "gz"; ascii(4, "ftyp") -> "mp4"; at(0, 0x1A, 0x45, 0xDF, 0xA3) -> "mkv"
            ascii(0, "ID3") || at(0, 0xFF, 0xFB) -> "mp3"; at(0, 0xFF, 0xD8, 0xFF) -> "jpg"; at(0, 0x89, 0x50, 0x4E, 0x47) -> "png"; ascii(0, "GIF8") -> "gif"; ascii(0, "MZ") -> "exe"; at(0, 0x7F, 0x45, 0x4C, 0x46) -> "elf"
            ascii(0, "d8:announce") || ascii(0, "d4:info") -> "torrent"; ascii(0, "ZIM\u0004") -> "zim"; ascii(0, "#!") -> "script"
            String(head, 0, minOf(head.size, 512), Charsets.ISO_8859_1).trimStart().lowercase().let { it.startsWith("<!doctype html") || it.startsWith("<html") } -> "html"
            head.isNotEmpty() && looksText(head) -> "text"; else -> "unknown" } }
    private fun looksText(b: ByteArray): Boolean { val n = minOf(b.size, 2048); var bad = 0; for (i in 0 until n) { val c = b[i].toInt() and 255; if (c < 9 || (c in 14..31)) bad++ }; return bad * 50 < n }

    fun build(head: ByteArray, declaredMime: String?, fileName: String?, redirectChain: List<String>, lastModifiedMs: Long?, nowMs: Long, archiveEntries: List<String> = emptyList(), discoveredType: String? = null): Card {
        val probe = head.copyOf(minOf(head.size, MAX_PROBE)); val t = discoveredType ?: sniff(probe); val warnings = ArrayList<String>()
        val ext = fileName?.substringAfterLast('.', "")?.lowercase()?.takeIf { it.isNotEmpty() }
        val same = when { ext == null -> null; t == "unknown" -> null; else -> t == ext || setOf(t, ext) in setOf(setOf("zip", "apk"), setOf("zip", "epub"), setOf("zip", "docx"), setOf("zip", "jar"), setOf("jpg", "jpeg"), setOf("mp4", "m4a"), setOf("mp4", "mov"), setOf("mp4", "m4v"), setOf("mkv", "webm"), setOf("text", "txt"), setOf("text", "csv"), setOf("text", "srt"), setOf("gz", "tgz"), setOf("html", "htm")) }
        if (same == false) warnings += "type_differs_from_name"
        if (t in setOf("exe", "elf", "script")) warnings += "executable_content"
        if (t == "html" && ext != null && ext !in setOf("html", "htm")) warnings += "web_page_instead_of_file"
        val hosts = redirectChain.mapNotNull { Regex("^[a-z]+://([^/:?#]+)", RegexOption.IGNORE_CASE).find(it)?.groupValues?.get(1)?.lowercase() }
        if (hosts.distinct().size > 3) warnings += "many_redirects"
        if (redirectChain.any { it.startsWith("http://", true) }) warnings += "plain_http_hop"
        val preview = if (t == "text") String(probe, 0, minOf(probe.size, 600), Charsets.UTF_8).lines().filter { it.isNotBlank() }.take(3).joinToString("\n").filterNot { it in '\u202A'..'\u202E' } else null
        return Card(t, declaredMime, same, hosts.lastOrNull(), hosts.distinct(), lastModifiedMs?.let { ((nowMs - it) / 86_400_000L).coerceAtLeast(0) }, archiveEntries.take(50), preview, warnings, probe.size)
    }
}

/** N-045 — declarative resolver packs: pure data that says how a site link becomes file links. No code, no cookies unless declared, own data cap. */
object ResolverPack {
    data class Rule(val match: Regex, val template: String)
    data class Pack(val id: String, val version: Int, val hosts: Set<String>, val needsCookies: Boolean, val capBytes: Long, val rules: List<Rule>)
    class PackException(m: String) : IllegalArgumentException(m)

    /** {"format":"powerfast-resolver-1","id","version","hosts":[..],"needs_cookies":false,"cap_bytes":N,"rules":[{"match":"regex","url":"https://…/$1"}]} */
    fun parse(json: String): Pack { val o = try { com.powerfast.innovations.common.Json.obj(json) } catch (e: Exception) { throw PackException("not a resolver pack") }
        if (o["format"] != "powerfast-resolver-1") throw PackException("unknown format")
        val hosts = (o["hosts"] as? List<*>)?.map { it.toString().lowercase() }?.toSet() ?: throw PackException("hosts missing"); if (hosts.isEmpty() || hosts.any { it == "*" || !it.contains('.') }) throw PackException("hosts must be named")
        @Suppress("UNCHECKED_CAST") val rules = (o["rules"] as? List<Map<String, Any?>> ?: throw PackException("rules missing")).map { r -> val p = r["match"] as? String ?: throw PackException("rule without match")
            if (p.length > 300 || Regex("\\([^)]*[+*][^)]*\\)[+*{]").containsMatchIn(p)) throw PackException("pattern too complex") // nested quantifiers: refused (no catastrophic backtracking)
            val t = r["url"] as? String ?: throw PackException("rule without url"); if (!t.startsWith("https://")) throw PackException("templates must be https")
            Rule(try { Regex(p) } catch (e: Exception) { throw PackException("bad pattern") }, t) }
        return Pack(o["id"] as? String ?: throw PackException("id missing"), (o["version"] as? Number)?.toInt() ?: throw PackException("version missing"), hosts, o["needs_cookies"] == true, (o["cap_bytes"] as? Number)?.toLong() ?: 1_000_000, rules) }

    private fun host(u: String) = Regex("^https?://([^/:?#]+)", RegexOption.IGNORE_CASE).find(u)?.groupValues?.get(1)?.lowercase()
    private fun declared(p: Pack, h: String?) = h != null && p.hosts.any { h == it || h.endsWith(".$it") }
    /** Test-run before activation: resolves [pageUrl] to file links. Links are produced only for declared hosts; nothing is fetched here. */
    fun resolve(p: Pack, pageUrl: String): List<String> { if (!declared(p, host(pageUrl))) return emptyList()
        return p.rules.mapNotNull { r -> val m = r.match.find(pageUrl) ?: return@mapNotNull null; var out = r.template
            for (i in m.groupValues.indices.reversed()) out = out.replace("$" + i, java.net.URLEncoder.encode(m.groupValues[i], "UTF-8"))
            out.takeIf { declared(p, host(it)) } }.distinct() }
}
