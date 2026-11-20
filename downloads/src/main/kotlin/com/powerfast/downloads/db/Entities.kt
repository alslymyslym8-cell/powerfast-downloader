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
    // ---- v2 (R1a increment 2) ----
    /** WaitReason code while waiting/paused by the engine (CAPTIVE_PORTAL, LOW_SPACE, OUTSIDE_WINDOW, HOST_LIMIT). */
    val waitReason: String? = null,
    /** Proxy-manager entry; null = default, "direct" = none. */
    val proxyName: String? = null,
    /** Block-ledger block size (Database_Design §4.4, N-004). */
    @ColumnInfo(defaultValue = "1048576") val blockSize: Long = 1L shl 20,
    /** Re-probes done after a length mismatch (X-6 defect 2: at most one). */
    @ColumnInfo(defaultValue = "0") val sizeRechecks: Int = 0,
    /** Network validation epoch when the captive-portal wait began, and the next re-check time. */
    @ColumnInfo(defaultValue = "0") val portalEpoch: Long = 0,
    val portalRecheckAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val portalAttempts: Int = 0,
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
    // ---- v2 (R1a increment 2) ----
    @ColumnInfo(defaultValue = "'ASK'") val duplicatePolicy: String = "ASK",
    @ColumnInfo(defaultValue = "'RENAME'") val fileExistsPolicy: String = "RENAME",
    @ColumnInfo(defaultValue = "0") val maxPerHost: Int = 0,
    val hostRulesJson: String? = null,
    /** Proxy-manager list (JSON), AES-GCM under the Keystore key like [proxyCipher]. */
    val proxiesCipher: String? = null,
    @ColumnInfo(defaultValue = "209715200") val lowSpaceBytes: Long = 200L shl 20,
    @ColumnInfo(defaultValue = "1") val exactAlarms: Boolean = true,
    val dailyWindow: String? = null,
    @ColumnInfo(defaultValue = "2") val checkpointSeconds: Int = 2,
    val maxRetries: Int? = null,
    val wifiAboveBytes: Long? = null,
    @ColumnInfo(defaultValue = "0") val requireCharging: Boolean = false,
    @ColumnInfo(defaultValue = "0") val lowBatteryPercent: Int = 0,
    val mobileParallelLimit: Int? = null,
)

/** `source` (Database_Design §4.2): every URL of a task; rank 0 = primary. The task row's url is the active one. */
@Entity(
    tableName = "source",
    foreignKeys = [ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["taskId", "mirrorRank"])],
)
data class SourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val url: String,
    val mirrorRank: Int,
    val validatorValue: String? = null,
    val contentLength: Long? = null,
    val failureCount: Int = 0,
    val lastStatus: Int? = null,
    val userAdded: Boolean = false,
    val createdAt: Long,
)

/** `block_hash` (Database_Design §4.4, N-004): CRC32 per block, written in the checkpoint transaction. */
@Entity(
    tableName = "block_hash",
    primaryKeys = ["taskId", "blockIndex"],
    foreignKeys = [ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)],
)
data class BlockHashEntity(
    val taskId: Long,
    val blockIndex: Long,
    val checksum: Long,
    val tickAt: Long,
    val seq: Long,
)

/** `event_log` (Database_Design §4.8, AR-09): capped ring of redacted diagnostics events. */
@Entity(tableName = "event_log", indices = [Index(value = ["time"])])
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val time: Long,
    val taskId: Long?,
    val level: String,
    val code: String,
    val message: String,
)
