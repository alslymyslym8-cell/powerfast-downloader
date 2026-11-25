package com.powerfast.innovations.share

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.common.Json
import com.powerfast.innovations.common.list
import com.powerfast.innovations.common.long
import com.powerfast.innovations.common.str
import java.io.File

/**
 * N-029 / FR-322 — sneakernet shopping list. The queue is exported as a small request file; a friend or a shop
 * fetches the files (same app, or any computer with the attached page); the files come back on a card or flash
 * drive and are imported with size/hash checks. Import spends 0 mobile bytes: it only reads local files.
 * Cookies, tokens and passwords are never written to the list.
 */
object ShoppingList {
    const val FORMAT = "powerfast-shopping-list-1"
    data class Request(val id: String, val url: String, val fileName: String, val bytes: Long?, val sha256: String?, val note: String? = null)
    data class ListFile(val createdAtMs: Long, val owner: String?, val requests: List<Request>)

    fun export(l: ListFile): String = Json.write(linkedMapOf("format" to FORMAT, "created_at_ms" to l.createdAtMs, "owner" to l.owner, "requests" to l.requests.map {
        linkedMapOf("id" to it.id, "url" to it.url, "name" to it.fileName, "bytes" to it.bytes, "sha256" to it.sha256, "note" to it.note) }))

    fun parse(json: String): ListFile? = runCatching {
        val o = Json.obj(json); if (o["format"] != FORMAT) return null
        @Suppress("UNCHECKED_CAST") val rs = o.list("requests").map { it as Map<String, Any?> }.map { Request(it.str("id")!!, it.str("url")!!, it.str("name")!!, it.long("bytes"), it.str("sha256"), it.str("note")) }
        ListFile(o.long("created_at_ms") ?: 0, o.str("owner"), rs)
    }.getOrNull()

    /** A self-contained page for any computer: the links, names and sizes, no script, nothing fetched automatically. */
    fun helperPage(l: ListFile): String { val sb = StringBuilder("<!doctype html><html lang=\"ar\" dir=\"rtl\"><head><meta charset=\"utf-8\"><title>PowerFast — قائمة الطلبات</title></head><body><h1>قائمة الطلبات / Shopping list</h1><p>نزّل كل ملف بالاسم المكتوب وضعه في مجلد واحد مع هذا الملف. / Download each file under the given name into one folder next to this file.</p><ol>")
        for (r in l.requests) sb.append("<li><a href=\"").append(ShareServer.esc(r.url)).append("\" download=\"").append(ShareServer.esc(r.fileName)).append("\"><bdi>").append(ShareServer.esc(r.fileName)).append("</bdi></a>")
            .append(r.bytes?.let { " — $it bytes" } ?: "").append(r.sha256?.let { "<br><small dir=\"ltr\">SHA-256 $it</small>" } ?: "").append("</li>")
        return sb.append("</ol></body></html>").toString() }

    enum class Outcome { VERIFIED_HASH, ACCEPTED_SIZE_ONLY, ACCEPTED_UNCHECKED, SIZE_MISMATCH, HASH_MISMATCH, MISSING }
    data class ImportLine(val request: Request, val file: File?, val outcome: Outcome) { val closed: Boolean get() = outcome == Outcome.VERIFIED_HASH || outcome == Outcome.ACCEPTED_SIZE_ONLY || outcome == Outcome.ACCEPTED_UNCHECKED }
    data class ImportReport(val lines: List<ImportLine>, val mobileBytesUsed: Long = 0) { val closed: Int get() = lines.count { it.closed }; val open: List<Request> get() = lines.filter { !it.closed }.map { it.request } }

    /** Matches returned files in [folder] to the requests by name (case-insensitive) and checks them. Never executes or opens them. */
    fun import(l: ListFile, folder: File): ImportReport {
        val files = folder.listFiles()?.filter { it.isFile }?.associateBy { it.name.lowercase() } ?: emptyMap()
        return ImportReport(l.requests.map { r ->
            val f = files[r.fileName.lowercase()] ?: return@map ImportLine(r, null, Outcome.MISSING)
            when {
                r.bytes != null && f.length() != r.bytes -> ImportLine(r, f, Outcome.SIZE_MISMATCH)
                r.sha256 != null -> ImportLine(r, f, if (Hashes.sameDigest(Hashes.sha256Hex(f), r.sha256)) Outcome.VERIFIED_HASH else Outcome.HASH_MISMATCH)
                r.bytes != null -> ImportLine(r, f, Outcome.ACCEPTED_SIZE_ONLY)
                else -> ImportLine(r, f, Outcome.ACCEPTED_UNCHECKED)
            } })
    }
}

/**
 * N-073 / FR-378 — one-step hand-off of an unfinished download: state + partial data + block ledger, so no byte
 * is fetched twice. The package is a manifest (JSON) next to the partial file; for a computer the same state is
 * exported as an aria2 input line (a form common tools understand; they re-validate with their own checks).
 */
object HandOff {
    const val FORMAT = "powerfast-handoff-1"
    data class Segment(val start: Long, val endInclusive: Long, val committed: Long)
    data class Package(val url: String, val mirrors: List<String>, val fileName: String, val totalBytes: Long?, val etag: String?, val lastModified: String?, val expectedSha256: String?,
        val segments: List<Segment>, val blockSize: Int, /** SHA-256 of each fully committed block of the partial file, by block index. */ val blockHashes: Map<Long, String>, val partialSha256Prefix: String?)

    fun committedBytes(p: Package) = p.segments.sumOf { it.committed }

    /** Hashes of every block that lies entirely inside committed data. */
    fun blockHashes(partial: File, segments: List<Segment>, blockSize: Int): Map<Long, String> {
        val out = LinkedHashMap<Long, String>(); val buf = ByteArray(blockSize)
        java.io.RandomAccessFile(partial, "r").use { raf -> for (s in segments) {
            var b = (s.start + blockSize - 1) / blockSize; val committedEnd = s.start + s.committed
            while ((b + 1) * blockSize <= committedEnd && (b + 1) * blockSize <= raf.length()) { raf.seek(b * blockSize); raf.readFully(buf); out[b] = Hashes.sha256Hex(buf); b++ } } }
        return out
    }
    fun toJson(p: Package): String = Json.write(linkedMapOf("format" to FORMAT, "url" to com.powerfast.innovations.trust.Provenance.redact(p.url), "mirrors" to p.mirrors.map { com.powerfast.innovations.trust.Provenance.redact(it) }, "name" to p.fileName, "total" to p.totalBytes, "etag" to p.etag,
        "last_modified" to p.lastModified, "sha256" to p.expectedSha256, "block_size" to p.blockSize, "segments" to p.segments.map { listOf(it.start, it.endInclusive, it.committed) },
        "blocks" to p.blockHashes.mapKeys { it.key.toString() }, "prefix_sha256" to p.partialSha256Prefix))
    fun parse(json: String): Package? = runCatching {
        val o = Json.obj(json); if (o["format"] != FORMAT) return null
        @Suppress("UNCHECKED_CAST") Package(o.str("url")!!, o.list("mirrors").map { it.toString() }, o.str("name")!!, o.long("total"), o.str("etag"), o.str("last_modified"), o.str("sha256"),
            o.list("segments").map { val l = it as List<Number>; Segment(l[0].toLong(), l[1].toLong(), l[2].toLong()) }, o.long("block_size")!!.toInt(),
            (o["blocks"] as Map<String, String>).mapKeys { it.key.toLong() }, o.str("prefix_sha256"))
    }.getOrNull()

    data class Accepted(val segments: List<Segment>, val keptBytes: Long, val droppedBytes: Long, val damagedBlocks: List<Long>)
    /**
     * Receiving side: every block is re-hashed; a segment keeps only the bytes before its first damaged or
     * unproven block, so resumed data is always proven and only damaged tails are fetched again.
     */
    fun accept(p: Package, partial: File): Accepted {
        val actual = blockHashes(partial, p.segments, p.blockSize); val damaged = ArrayList<Long>(); val out = ArrayList<Segment>(); val bs = p.blockSize.toLong()
        for (s in p.segments) { var good = 0L
            var pos = s.start; val end = s.start + s.committed
            // leading bytes up to the first block boundary are covered only if the block containing them is fully committed from an earlier segment; keep it simple: start at the boundary
            val first = (s.start + bs - 1) / bs
            if (first * bs != s.start) { out += s.copy(committed = 0); continue }
            var b = first
            while ((b + 1) * bs <= end) { val want = p.blockHashes[b]; val have = actual[b]
                if (want == null || have == null || !Hashes.sameDigest(want, have)) { if (want != null) damaged += b; break }
                good += bs; pos += bs; b++ }
            out += s.copy(committed = good) }
        val kept = out.sumOf { it.committed }
        return Accepted(out, kept, committedBytes(p) - kept, damaged)
    }
    /** aria2 input-file entry for a computer: URL(s) on one line, options indented. */
    fun aria2Input(p: Package): String = buildString { append((listOf(p.url) + p.mirrors).joinToString("\t")).append('\n'); append("  out=").append(p.fileName.replace('\n', ' ')).append('\n'); append("  continue=true\n")
        if (p.expectedSha256 != null) append("  checksum=sha-256=").append(p.expectedSha256).append('\n') }
}
