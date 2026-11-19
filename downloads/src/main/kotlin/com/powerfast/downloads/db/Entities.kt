package com.powerfast.downloads.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * `task` (Database_Design §4.1), the R1a subset. Enumerations are stored as short text codes (§2).
 * The URL, validator and probe facts of the single R1a source are folded in here; the `source` table
 * (mirrors) comes with R1b. Secret headers (Cookie, Authorization) are stored only as AES-GCM ciphertext
 * under an Android Keystore key ([secretHeaders]); the other headers are plain JSON.
 */
@Entity(
    tableName = "task",
    indices = [
        Index(value = ["publicId"], unique = true),
        Index(value = ["state", "queuePosition"]),
        Index(value = ["completedAt"]),
    ],
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val publicId: String,
    val kind: String = "HTTP",
    val state: String,
    /** FailureKind code when FAILED; null otherwise. */
    val stateReason: String? = null,
    val errorDetail: String? = null,
    val queuePosition: Int,
    val priority: Int = 0,
    val displayName: String,
    /** True when the user chose the name; a probe never overrides it. */
    val nameFromUser: Boolean = false,
    /** Content URI (MediaStore / FileProvider) of the published file; null until completed. */
    val destinationRef: String? = null,
    val destinationLabel: String,
    val storageBackend: String = "MEDIASTORE",
    val url: String,
    val finalUrl: String? = null,
    val headersJson: String? = null,
    val secretHeaders: String? = null,
    val mimeType: String? = null,
    val totalBytes: Long? = null,
    val doneBytes: Long = 0,
    val resumable: Boolean = false,
    val probed: Boolean = false,
    /** Every byte is in the temp file (publishing may still be pending). */
    val dataComplete: Boolean = false,
    val validator: String? = null,
    val journalSeq: Long = 0,
    val journalComplete: Boolean = false,
    val networkPolicy: String,
    val maxConnections: Int,
    val speedLimit: Long? = null,
    val expectedHash: String? = null,
    /** NONE, PENDING, MATCH, MISMATCH */
    val hashState: String = "NONE",
    val createdAt: Long,
    val startedAt: Long? = null,
    val completedAt: Long? = null,
    val scheduledAt: Long? = null,
    val retryCount: Int = 0,
    val retryEpisodeStartedAt: Long? = null,
    val nextRetryAt: Long? = null,
    val origin: String = "USER",
)

/** `segment` (§4.3), the hot table; written in one transaction per checkpoint together with the task's journal fields. */
@Entity(
    tableName = "segment",
    foreignKeys = [ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["taskId", "idx"], unique = true)],
)
data class SegmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val idx: Int,
    val startOffset: Long,
    val endOffset: Long,
    val committedOffset: Long,
    /** CRC32 of the last committed 64 KiB (ADR-004 rule 5); -1 = none. */
    val tailCrc: Long,
    val updatedAt: Long,
)

/** One-row settings table (id = 1). The proxy may hold credentials and is stored encrypted. */
@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val defaultConnections: Int,
    val maxParallelDownloads: Int,
    val networkRule: String,
    val globalSpeedLimit: Long?,
    val autoRetry: Boolean,
    val retryBudgetMinutes: Int,
    val clipboardOnOpen: Boolean,
    val language: String,
    val theme: String,
    val dynamicColor: Boolean,
    @ColumnInfo(name = "proxyCipher") val proxyCipher: String?,
    val destinationLabel: String,
)
