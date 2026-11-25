package com.powerfast.core.journal

import com.powerfast.core.util.Json
import com.powerfast.core.util.Json.bool
import com.powerfast.core.util.Json.int
import com.powerfast.core.util.Json.list
import com.powerfast.core.util.Json.long
import com.powerfast.core.util.Json.str
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption

/** One task in the queue snapshot. No secrets: Cookie/Authorization never enter the snapshot. */
data class SnapshotTask(
    val publicId: String,
    val url: String,
    val displayName: String,
    val nameFromUser: Boolean,
    val state: String,
    val queuePosition: Int,
    val networkPolicy: String,
    val maxConnections: Int,
    val destinationLabel: String,
    val createdAt: Long,
    val speedLimit: Long? = null,
    val expectedHash: String? = null,
    val scheduledAt: Long? = null,
    val headersJson: String? = null,
    val proxyName: String? = null,
    val mirrors: List<String> = emptyList(),
    val totalBytes: Long? = null,
    val destinationRef: String? = null,
    val completedAt: Long? = null,
)

/**
 * Queue snapshot file (AR-10 backup/recovery): a small JSON copy of the queue, replaced atomically (write a
 * temporary file, fsync, rename) whenever the queue changes. If main.db cannot be opened (corruption), the
 * database is moved aside and the queue is rebuilt from this file; byte progress restarts because the
 * segment journal lived in the lost database (never resume without a journal).
 */
object QueueSnapshot {
    const val FORMAT = "powerfast-queue"
    const val VERSION = 1

    fun encode(tasks: List<SnapshotTask>, savedAtMillis: Long): String = Json.stringify(
        linkedMapOf(
            "format" to FORMAT,
            "version" to VERSION,
            "savedAt" to savedAtMillis,
            "tasks" to tasks.map { t ->
                linkedMapOf(
                    "publicId" to t.publicId, "url" to t.url, "displayName" to t.displayName, "nameFromUser" to t.nameFromUser,
                    "state" to t.state, "queuePosition" to t.queuePosition, "networkPolicy" to t.networkPolicy,
                    "maxConnections" to t.maxConnections, "destinationLabel" to t.destinationLabel, "createdAt" to t.createdAt,
                    "speedLimit" to t.speedLimit, "expectedHash" to t.expectedHash, "scheduledAt" to t.scheduledAt,
                    "headersJson" to t.headersJson, "proxyName" to t.proxyName, "mirrors" to t.mirrors, "totalBytes" to t.totalBytes,
                    "destinationRef" to t.destinationRef, "completedAt" to t.completedAt,
                )
            },
        ),
    )

    /** @throws IllegalArgumentException if [text] is not a snapshot in a known version. */
    fun decode(text: String): List<SnapshotTask> {
        val doc = Json.parseObject(text)
        require(doc.str("format") == FORMAT) { "not a queue snapshot" }
        require((doc.int("version") ?: 0) in 1..VERSION) { "unsupported snapshot version" }
        return doc.list("tasks").orEmpty().mapNotNull { e ->
            @Suppress("UNCHECKED_CAST")
            val m = e as? Map<String, Any?> ?: return@mapNotNull null
            SnapshotTask(
                publicId = m.str("publicId") ?: return@mapNotNull null,
                url = m.str("url") ?: return@mapNotNull null,
                displayName = m.str("displayName") ?: "download",
                nameFromUser = m.bool("nameFromUser") ?: false,
                state = m.str("state") ?: "QUEUED",
                queuePosition = m.int("queuePosition") ?: 0,
                networkPolicy = m.str("networkPolicy") ?: "ANY",
                maxConnections = m.int("maxConnections") ?: 8,
                destinationLabel = m.str("destinationLabel") ?: "Download/PowerFast",
                createdAt = m.long("createdAt") ?: 0,
                speedLimit = m.long("speedLimit"),
                expectedHash = m.str("expectedHash"),
                scheduledAt = m.long("scheduledAt"),
                headersJson = m.str("headersJson"),
                proxyName = m.str("proxyName"),
                mirrors = m.list("mirrors").orEmpty().filterIsInstance<String>(),
                totalBytes = m.long("totalBytes"),
                destinationRef = m.str("destinationRef"),
                completedAt = m.long("completedAt"),
            )
        }
    }

    /** Atomic replace: temp file → fsync → rename → directory fsync (best effort). */
    fun write(file: File, text: String) {
        val dir = file.absoluteFile.parentFile
        dir.mkdirs()
        val tmp = File(dir, file.name + ".tmp")
        FileOutputStream(tmp).use { out ->
            out.write(text.toByteArray(Charsets.UTF_8))
            out.fd.sync()
        }
        if (!tmp.renameTo(file)) {
            file.delete()
            if (!tmp.renameTo(file)) throw IOException("cannot replace $file")
        }
        try {
            FileChannel.open(dir.toPath(), StandardOpenOption.READ).use { it.force(true) }
        } catch (_: IOException) {
        } catch (_: UnsupportedOperationException) {
        }
    }

    /** The snapshot in [file], or null if missing or unreadable. */
    fun read(file: File): List<SnapshotTask>? {
        if (!file.isFile) return null
        return try {
            decode(file.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            null
        }
    }
}
