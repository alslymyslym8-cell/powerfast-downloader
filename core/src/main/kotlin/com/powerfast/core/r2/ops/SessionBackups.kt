package com.powerfast.core.r2.ops

import java.io.File
import java.io.IOException
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * A-0062 session list backups: timed copies of the queue snapshot ("session-YYYYMMDD-HHMMSS.json") are kept
 * next to the live one; the newest [keep] stay. The snapshot never holds secrets (see QueueSnapshot).
 */
object SessionBackups {
    private val STAMP: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").withZone(ZoneOffset.UTC)
    private val NAME = Regex("^session-(\\d{8}-\\d{6})\\.json$")

    fun name(nowMillis: Long): String = "session-" + STAMP.format(Instant.ofEpochMilli(nowMillis)) + ".json"

    fun isBackup(name: String): Boolean = NAME.matches(name)

    /** A backup is due when the list changed since the last one and the interval has passed. */
    fun due(lastBackupMillis: Long, nowMillis: Long, intervalMinutes: Int, changedSinceLast: Boolean): Boolean =
        changedSinceLast && intervalMinutes > 0 && nowMillis - lastBackupMillis >= intervalMinutes * 60_000L

    /** Names to delete so that only the newest [keep] backups stay (names sort by time). */
    fun toDelete(existing: Collection<String>, keep: Int): List<String> =
        existing.filter { isBackup(it) }.sortedDescending().drop(keep.coerceAtLeast(1))

    /** Writes [content] atomically as a new backup in [dir] and prunes old ones. Returns the new file. */
    @Throws(IOException::class)
    fun write(dir: File, content: String, nowMillis: Long, keep: Int = 5): File {
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("cannot create the backup folder")
        val target = File(dir, name(nowMillis))
        val tmp = File(dir, target.name + ".tmp")
        tmp.writeText(content, Charsets.UTF_8)
        if (!tmp.renameTo(target)) {
            tmp.delete()
            throw IOException("cannot store the backup")
        }
        for (n in toDelete(dir.list()?.toList() ?: emptyList(), keep)) File(dir, n).delete()
        return target
    }

    /** Newest backup that is not empty; used when the live snapshot is missing or unreadable. */
    fun newest(dir: File): File? =
        (dir.listFiles { f -> isBackup(f.name) && f.length() > 0 } ?: emptyArray()).maxByOrNull { it.name }
}

/** A-0053 allow overwrite / remove control file, A-0051 continue a partial file started by another tool. */
object ForeignPartial {
    enum class Decision { RESUME_FROM_END, START_OVER, FAIL_EXISTS, RENAME_NEW }

    data class Input(
        val existingBytes: Long,
        val remoteBytes: Long?,
        val rangeSupported: Boolean,
        /** We have our own journal for this file: normal resume path, not this rule. */
        val hasJournal: Boolean,
        /** A-0051 (`--continue`): treat an existing file without a journal as a partial download written in order. */
        val continuePartial: Boolean,
        /** A-0053 (`--allow-overwrite`). */
        val allowOverwrite: Boolean,
        val autoRename: Boolean = true,
    )

    fun decide(i: Input): Decision {
        if (i.hasJournal) return Decision.RESUME_FROM_END
        if (i.existingBytes <= 0) return Decision.START_OVER
        if (i.continuePartial && i.rangeSupported && i.remoteBytes != null && i.existingBytes < i.remoteBytes) return Decision.RESUME_FROM_END
        if (i.allowOverwrite) return Decision.START_OVER
        return if (i.autoRename) Decision.RENAME_NEW else Decision.FAIL_EXISTS
    }

    /**
     * A foreign partial has no block ledger, so its tail cannot be trusted blindly: the last [recheckBytes]
     * are fetched again and compared before the transfer continues (returns the offset to resume from).
     */
    fun resumeOffset(existingBytes: Long, recheckBytes: Long = 64L * 1024): Long = (existingBytes - recheckBytes).coerceAtLeast(0).let { it - (it % 4096) }

    /** A-0053: the journal ("control file") is removed when the user restarts from zero or overwrites. */
    fun removeControlFile(decision: Decision, userForcedRestart: Boolean): Boolean = userForcedRestart || decision == Decision.START_OVER
}
