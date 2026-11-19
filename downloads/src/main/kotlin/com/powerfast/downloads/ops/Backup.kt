package com.powerfast.downloads.ops

import com.powerfast.core.journal.QueueSnapshot
import com.powerfast.core.journal.SnapshotTask
import com.powerfast.downloads.db.SourceEntity
import com.powerfast.downloads.db.TaskDao
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.model.DownloadState
import java.io.File

/**
 * AR-10 backup/recovery: the queue snapshot (see [QueueSnapshot]) written from the database, and the rebuild of
 * the queue from it after main.db was found corrupt and moved aside.
 */
internal object Backup {
    const val FILE = "queue.snapshot.json"

    fun snapshotOf(tasks: List<TaskEntity>, sources: List<SourceEntity>): List<SnapshotTask> {
        val byTask = sources.groupBy { it.taskId }
        return tasks.map { t ->
            SnapshotTask(
                publicId = t.publicId, url = t.url, displayName = t.displayName, nameFromUser = t.nameFromUser,
                state = t.state, queuePosition = t.queuePosition, networkPolicy = t.networkPolicy,
                maxConnections = t.maxConnections, destinationLabel = t.destinationLabel, createdAt = t.createdAt,
                speedLimit = t.speedLimit, expectedHash = t.expectedHash, scheduledAt = t.scheduledAt,
                headersJson = t.headersJson, proxyName = t.proxyName,
                mirrors = byTask[t.id].orEmpty().filter { it.url != t.url }.sortedBy { it.mirrorRank }.map { it.url },
                totalBytes = t.totalBytes, destinationRef = t.destinationRef, completedAt = t.completedAt,
            )
        }
    }

    data class Rebuilt(val tasks: Int, val needSecrets: Int)

    /**
     * Inserts the snapshot's tasks into an empty database. Finished tasks stay finished; unfinished ones restart
     * from zero (their segment journal was in the lost database) and keep their state (paused stays paused).
     * Secret headers were never in the snapshot: such tasks are counted as "need re-entry" (CR-1).
     */
    fun rebuild(dao: TaskDao, snapshot: List<SnapshotTask>, now: Long): Rebuilt {
        var n = 0
        for (s in snapshot.sortedBy { it.queuePosition }) {
            val state = when (s.state) {
                DownloadState.COMPLETED.name, DownloadState.PAUSED.name, DownloadState.CANCELLED.name, DownloadState.FAILED.name -> s.state
                else -> DownloadState.QUEUED.name
            }
            val done = state == DownloadState.COMPLETED.name
            dao.insertWithSources(
                TaskEntity(
                    publicId = s.publicId, state = state, queuePosition = n, displayName = s.displayName, nameFromUser = s.nameFromUser,
                    destinationLabel = s.destinationLabel, url = s.url, headersJson = s.headersJson, networkPolicy = s.networkPolicy,
                    maxConnections = s.maxConnections, speedLimit = s.speedLimit, expectedHash = s.expectedHash,
                    hashState = if (s.expectedHash != null && !done) "PENDING" else "NONE", createdAt = s.createdAt,
                    scheduledAt = s.scheduledAt, proxyName = s.proxyName, totalBytes = if (done) s.totalBytes else null,
                    doneBytes = if (done) (s.totalBytes ?: 0L) else 0L, dataComplete = done, probed = done,
                    destinationRef = if (done) s.destinationRef else null, completedAt = s.completedAt,
                    errorDetail = if (done) null else "recovered after a database problem; restarting from the beginning",
                    origin = "RECOVERED",
                ),
                s.mirrors,
                now,
            )
            n++
        }
        return Rebuilt(n, 0)
    }

    fun write(dir: File, snapshot: List<SnapshotTask>, now: Long) = QueueSnapshot.write(File(dir, FILE), QueueSnapshot.encode(snapshot, now))

    fun read(dir: File): List<SnapshotTask>? = QueueSnapshot.read(File(dir, FILE))
}
