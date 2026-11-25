package com.powerfast.links

import com.powerfast.r3.common.Json
import com.powerfast.r3.common.int
import com.powerfast.r3.common.list
import com.powerfast.r3.common.long
import com.powerfast.r3.common.str
import com.powerfast.r3.common.strings

/**
 * Portable session file (A-0500), export / import of an unfinished download (A-0497), a saved category with
 * its downloads (S-0040) and the migration import (S-0026). The file describes tasks; it never carries
 * cookies, tokens or passwords. Imported tasks always arrive PAUSED and are never resumed on their own:
 * the engine re-validates the server copy (validator, length) before it trusts any partial data.
 */
data class SessionTask(
    val url: String,
    val fileName: String,
    val mirrors: List<String> = emptyList(),
    val folder: String? = null,
    val totalBytes: Long? = null,
    val downloadedBytes: Long = 0,
    /** ETag or Last-Modified seen when the partial data was written. */
    val validator: String? = null,
    /** Finished byte ranges [start, endExclusive) of the partial file, for a later verified resume. */
    val doneRanges: List<LongRange> = emptyList(),
    val checksum: String? = null,
    val category: String? = null,
    val state: String = "PAUSED",
    val referer: String? = null,
)

data class SessionFile(val tasks: List<SessionTask>, val category: String? = null, val createdAtMillis: Long = 0, val app: String = "PowerFast") {
    companion object {
        const val FORMAT = "powerfast-session"
        const val VERSION = 1
        const val MAX_TASKS = 100_000

        fun encode(s: SessionFile): String = Json.stringify(linkedMapOf(
            "format" to FORMAT, "version" to VERSION, "app" to s.app, "createdAt" to s.createdAtMillis, "category" to s.category,
            "tasks" to s.tasks.map { t ->
                linkedMapOf<String, Any?>("url" to t.url, "fileName" to t.fileName, "mirrors" to t.mirrors, "folder" to t.folder, "totalBytes" to t.totalBytes, "downloadedBytes" to t.downloadedBytes,
                    "validator" to t.validator, "doneRanges" to t.doneRanges.map { listOf(it.first, it.last + 1) }, "checksum" to t.checksum, "category" to t.category, "state" to t.state, "referer" to t.referer)
            }))

        class InvalidSessionException(message: String) : IllegalArgumentException(message)

        /** Reads a session. Every task comes back PAUSED; ranges that do not fit the declared size are dropped. */
        fun decode(text: String): SessionFile {
            val root = try { Json.parseObject(text) } catch (e: Json.ParseException) { throw InvalidSessionException("not a session file") }
            if (root.str("format") != FORMAT) throw InvalidSessionException("not a PowerFast session file")
            val version = root.int("version") ?: 0
            if (version < 1 || version > VERSION) throw InvalidSessionException("session file version $version is not supported")
            val raw = root.list("tasks") ?: emptyList()
            if (raw.size > MAX_TASKS) throw InvalidSessionException("too many tasks")
            val tasks = raw.mapNotNull { item ->
                @Suppress("UNCHECKED_CAST")
                val m = item as? Map<String, Any?> ?: return@mapNotNull null
                val url = m.str("url")?.takeIf { ForeignLists.acceptable(it) } ?: return@mapNotNull null
                val total = m.long("totalBytes")?.takeIf { it >= 0 }
                val ranges = (m.list("doneRanges") ?: emptyList()).mapNotNull { r ->
                    val p = (r as? List<*>)?.map { (it as? Number)?.toLong() } ?: return@mapNotNull null
                    val a = p.getOrNull(0) ?: return@mapNotNull null; val b = p.getOrNull(1) ?: return@mapNotNull null
                    if (a < 0 || b <= a || (total != null && b > total)) null else a until b
                }.sortedBy { it.first }
                val clean = ArrayList<LongRange>()
                for (r in ranges) if (clean.isEmpty() || r.first > clean.last().last) clean += r
                val done = clean.sumOf { it.last - it.first + 1 }
                // A name from a file is only a name: no folders, no parent references.
                val name = (m.str("fileName") ?: "").replace('\\', '/').substringAfterLast('/').takeIf { it.isNotBlank() && it != ".." && it != "." } ?: "download"
                SessionTask(url, name, m.strings("mirrors").filter { ForeignLists.acceptable(it) }, m.str("folder"), total, if (clean.isEmpty()) 0 else done, m.str("validator"), clean,
                    m.str("checksum"), m.str("category"), "PAUSED", m.str("referer"))
            }
            return SessionFile(tasks, root.str("category"), root.long("createdAt") ?: 0, root.str("app") ?: "")
        }
    }
}
