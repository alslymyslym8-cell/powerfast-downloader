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

/**
 * App-private store: `<id>.resume` (libtorrent fast-resume blob) and `<id>.meta` ([TorrentRecord]) per torrent.
 * Every write is atomic: write a temp file, fsync, rename (Database_Design §4.4 "atomic replace"), so a kill -9 in
 * the middle leaves the previous complete version (FR-048 A-0354).
 */
class TorrentStore(private val dir: File) {
    init {
        dir.mkdirs()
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
        atomicWrite(metaFile(r.id), r.encode().toByteArray(Charsets.UTF_8))
    }

    fun readResume(id: String): ByteArray? = resumeFile(id).takeIf { it.isFile }?.readBytes()

    fun readRecord(id: String): TorrentRecord? =
        metaFile(id).takeIf { it.isFile }?.let { runCatching { TorrentRecord.decode(it.readText()) }.getOrNull() }

    /** Ids that have resume data, oldest first (restore order = add order). */
    fun ids(): List<String> = (dir.listFiles { f -> f.name.endsWith(".resume") } ?: emptyArray())
        .map { it.name.removeSuffix(".resume") }
        .filter(::idOk)
        .sortedBy { readRecord(it)?.addedAtMillis ?: Long.MAX_VALUE }

    fun delete(id: String) {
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
