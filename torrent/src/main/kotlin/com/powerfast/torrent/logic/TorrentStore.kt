package com.powerfast.torrent.logic

import com.powerfast.torrent.SeedLimitAction
import com.powerfast.torrent.SeedingOverride
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URLDecoder
import java.net.URLEncoder

/** Our own per-torrent facts that libtorrent's resume data does not hold (Database_Design §4.7 torrent_meta subset). */
data class TorrentRecord(
    val id: String,
    val addedAtMillis: Long,
    val completedAtMillis: Long? = null,
    val savePath: String,
    val publishedUris: List<String> = emptyList(),
    /** File indices already published, so a later TORRENT_FINISHED (new files selected) publishes only the rest. */
    val publishedFiles: Set<Int> = emptySet(),
    val seeding: SeedingOverride? = null,
    val downloadLimit: Long? = null,
    val uploadLimit: Long? = null,
    val userPaused: Boolean = false,
    /** Set when a seeding rule stopped the torrent, so a restart does not resume it. */
    val stoppedBySeedRule: Boolean = false,
    val seedingSecondsBase: Long = 0,
    /** Info-tab facts read from the .torrent at add time (ADM-0160, ADM-0165, ADM-0166). */
    val comment: String? = null,
    val createdBy: String? = null,
    val creationDateSeconds: Long? = null,
) {
    fun encode(): String {
        val m = linkedMapOf(
            "v" to "1",
            "id" to id,
            "added" to addedAtMillis.toString(),
            "completed" to completedAtMillis?.toString(),
            "savePath" to savePath,
            "published" to publishedUris.joinToString("\n").ifEmpty { null },
            "publishedFiles" to publishedFiles.sorted().joinToString(",").ifEmpty { null },
            "seed" to seeding?.seed?.toString(),
            "seedRatio" to seeding?.ratioLimit?.toString(),
            "seedTime" to seeding?.timeLimitMinutes?.toString(),
            "seedAction" to seeding?.action?.name,
            "down" to downloadLimit?.toString(),
            "up" to uploadLimit?.toString(),
            "userPaused" to userPaused.toString(),
            "seedStopped" to stoppedBySeedRule.toString(),
            "seedBase" to seedingSecondsBase.toString(),
            "comment" to comment,
            "createdBy" to createdBy,
            "created" to creationDateSeconds?.toString(),
        )
        return m.entries.filter { it.value != null }.joinToString("\n") { "${it.key}=${enc(it.value!!)}" } + "\n"
    }

    companion object {
        fun decode(text: String): TorrentRecord {
            val m = text.lines().filter { '=' in it }.associate { it.substringBefore('=') to dec(it.substringAfter('=')) }
            val seed = SeedingOverride(
                seed = m["seed"]?.toBooleanStrictOrNull(),
                ratioLimit = m["seedRatio"]?.toDoubleOrNull(),
                timeLimitMinutes = m["seedTime"]?.toIntOrNull(),
                action = m["seedAction"]?.let { runCatching { SeedLimitAction.valueOf(it) }.getOrNull() },
            ).takeIf { it != SeedingOverride() }
            return TorrentRecord(
                id = requireNotNull(m["id"]) { "record without id" },
                addedAtMillis = m["added"]?.toLongOrNull() ?: 0L,
                completedAtMillis = m["completed"]?.toLongOrNull(),
                savePath = m["savePath"].orEmpty(),
                publishedUris = m["published"]?.split('\n')?.filter { it.isNotEmpty() }.orEmpty(),
                publishedFiles = m["publishedFiles"]?.split(',')?.mapNotNull { it.toIntOrNull() }?.toSet().orEmpty(),
                seeding = seed,
                downloadLimit = m["down"]?.toLongOrNull(),
                uploadLimit = m["up"]?.toLongOrNull(),
                userPaused = m["userPaused"] == "true",
                stoppedBySeedRule = m["seedStopped"] == "true",
                seedingSecondsBase = m["seedBase"]?.toLongOrNull() ?: 0L,
                comment = m["comment"],
                createdBy = m["createdBy"],
                creationDateSeconds = m["created"]?.toLongOrNull(),
            )
        }

        private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
        private fun dec(s: String) = URLDecoder.decode(s, "UTF-8")
    }
}

/** Where [TorrentRecord]s are kept when not in files (r1b: a Room table, see com.powerfast.torrent.data). */
interface TorrentRecordTable {
    fun upsert(record: TorrentRecord)
    fun delete(id: String)
    fun get(id: String): TorrentRecord?
    fun all(): List<TorrentRecord>
}

/**
 * App-private store: `<id>.resume` (libtorrent fast-resume blob) and `<id>.meta` ([TorrentRecord]) per torrent.
 * Every write is atomic: write a temp file, fsync, rename (Database_Design §4.4 "atomic replace"), so a kill -9 in
 * the middle leaves the previous complete version (FR-048 A-0354).
 */
class TorrentStore(private val dir: File, private val table: TorrentRecordTable? = null) {
    init {
        dir.mkdirs()
        if (table != null) importLegacyRecords(table)
    }

    /**
     * r1b: records moved from `<id>.meta` files to a table. Each old file is copied into the table once (unless
     * the table already has that torrent) and deleted only after the row is written; a failure keeps the file
     * for the next start. Returns how many records were imported.
     */
    private fun importLegacyRecords(table: TorrentRecordTable): Int {
        var imported = 0
        val files = dir.listFiles { f -> f.name.endsWith(".meta") } ?: return 0
        for (f in files) {
            val id = f.name.removeSuffix(".meta")
            if (!idOk(id)) continue
            try {
                if (table.get(id) == null) {
                    val rec = TorrentRecord.decode(f.readText())
                    if (rec.id != id) continue
                    table.upsert(rec)
                    imported++
                }
                f.delete()
            } catch (e: Exception) {
                // unreadable file or table error: leave the file where it is
            }
        }
        return imported
    }

    private fun idOk(id: String) = id.length in 40..64 && id.all { it in '0'..'9' || it in 'a'..'f' }

    fun resumeFile(id: String) = File(dir, "$id.resume")
    fun metaFile(id: String) = File(dir, "$id.meta")

    fun writeResume(id: String, data: ByteArray) {
        require(idOk(id)) { "bad id" }
        atomicWrite(resumeFile(id), data)
    }

    fun writeRecord(r: TorrentRecord) {
        require(idOk(r.id)) { "bad id" }
        if (table != null) {
            table.upsert(r)
            return
        }
        atomicWrite(metaFile(r.id), r.encode().toByteArray(Charsets.UTF_8))
    }

    fun readResume(id: String): ByteArray? = resumeFile(id).takeIf { it.isFile }?.readBytes()

    fun readRecord(id: String): TorrentRecord? {
        val t = table
        if (t != null) {
            val row = runCatching { t.get(id) }.getOrNull()
            if (row != null) return row
        }
        return metaFile(id).takeIf { it.isFile }?.let { runCatching { TorrentRecord.decode(it.readText()) }.getOrNull() }
    }

    /** Ids that have resume data, oldest first (restore order = add order). */
    fun ids(): List<String> = (dir.listFiles { f -> f.name.endsWith(".resume") } ?: emptyArray())
        .map { it.name.removeSuffix(".resume") }
        .filter(::idOk)
        .sortedBy { readRecord(it)?.addedAtMillis ?: Long.MAX_VALUE }

    fun delete(id: String) {
        runCatching { table?.delete(id) }
        resumeFile(id).delete()
        metaFile(id).delete()
    }

    /** Removes leftovers of interrupted atomic writes. */
    fun cleanTemp() {
        dir.listFiles { f -> f.name.endsWith(".tmp") }?.forEach { it.delete() }
    }

    companion object {
        fun atomicWrite(target: File, data: ByteArray) {
            val tmp = File(target.parentFile, target.name + ".tmp")
            FileOutputStream(tmp).use { out ->
                out.write(data)
                out.flush()
                out.fd.sync()
            }
            if (!tmp.renameTo(target)) {
                // renameTo over an existing file works on Android/Linux; this is the fallback for other JVMs.
                target.delete()
                if (!tmp.renameTo(target)) throw IOException("cannot replace ${target.name}")
            }
        }
    }
}
