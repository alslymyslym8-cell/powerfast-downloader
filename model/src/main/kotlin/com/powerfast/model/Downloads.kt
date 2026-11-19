package com.powerfast.model

import kotlinx.coroutines.flow.Flow

/** Stable text codes (Database_Design §2: enumerations stored as short text codes). */
enum class DownloadState { QUEUED, PROBING, RUNNING, PAUSED, WAITING_NETWORK, WAITING_WIFI, SCHEDULED, RETRYING, VERIFYING, COMPLETED, FAILED, CANCELLED }

/** Why a task stopped; shown by the error explainer (ErrorExplainer artboard). */
enum class FailureKind { NETWORK, HTTP, LINK_EXPIRED, NO_SPACE, STORAGE_DENIED, CHECKSUM_MISMATCH, SIZE_CHANGED, PROXY_FAILED_CLOSED, CANCELLED_BY_USER, UNKNOWN,
    /** A login/portal web page came back instead of the file (API §2.1a). Added in R1a increment 1. */
    CAPTIVE_PORTAL }

enum class NetworkRule { ANY, WIFI_ONLY, UNMETERED_ONLY }

data class SegmentView(val index: Int, val start: Long, val end: Long, val committed: Long)

data class DownloadItem(
    val id: Long,
    val url: String,
    val fileName: String,
    val mimeType: String?,
    val totalBytes: Long?,          // null = unknown length
    val downloadedBytes: Long,
    val bytesPerSecond: Long,
    val etaSeconds: Long?,
    val state: DownloadState,
    val failure: FailureKind?,
    val failureDetail: String?,
    val resumable: Boolean,
    val connections: Int,
    val segments: List<SegmentView>,
    val queuePosition: Int,
    val networkRule: NetworkRule,
    val destinationLabel: String,   // human path, e.g. "Download/PowerFast"
    val createdAtMillis: Long,
    val completedAtMillis: Long?,
    val checksum: String?,          // "<algo>:<hex>", algo sha256|sha512|sha1|md5, when the user gave one
    val checksumVerified: Boolean?,
    /** Planned start for SCHEDULED tasks (added in R1a increment 1; defaulted, keep new fields last). */
    val scheduledAtMillis: Long? = null,
)

data class ProbeResult(
    val finalUrl: String,
    val fileName: String,
    val mimeType: String?,
    val totalBytes: Long?,
    val resumable: Boolean,
    val error: String?,
)

data class AddRequest(
    val url: String,
    val fileName: String? = null,
    val headers: Map<String, String> = emptyMap(), // Referer, Cookie, User-Agent, Authorization
    val connections: Int? = null,                  // null = setting default
    val networkRule: NetworkRule? = null,
    val startPaused: Boolean = false,
    val scheduledAtMillis: Long? = null,
    val checksum: String? = null,
    val speedLimitBytesPerSecond: Long? = null,
)

data class Settings(
    val defaultConnections: Int = 8,          // S1 Tab S7+: ≤ 8 writers on FUSE
    val maxParallelDownloads: Int = 3,
    val networkRule: NetworkRule = NetworkRule.ANY,
    val globalSpeedLimitBytesPerSecond: Long? = null,
    val autoRetry: Boolean = true,
    val retryBudgetMinutes: Int = 34,         // ADM-level persistence (API §2.1c)
    val clipboardOnOpen: Boolean = true,
    val language: String = "system",          // "system" | "ar" | "en"
    val theme: String = "system",             // "system" | "light" | "dark"
    val dynamicColor: Boolean = true,
    val proxy: String? = null,                // "socks5://host:port" or "http://host:port"; fail-closed (ADR-019)
    val destinationLabel: String = "Download/PowerFast",
)

/** Everything the UI may ask of the download service. Implemented in :downloads. */
interface DownloadsApi {
    val downloads: Flow<List<DownloadItem>>
    val settings: Flow<Settings>
    suspend fun probe(url: String, headers: Map<String, String> = emptyMap()): ProbeResult
    suspend fun add(request: AddRequest): Long
    suspend fun pause(id: Long)
    suspend fun resume(id: Long)
    suspend fun retry(id: Long)
    suspend fun cancel(id: Long)
    suspend fun delete(id: Long, deleteFile: Boolean)
    suspend fun move(id: Long, toPosition: Int)
    suspend fun pauseAll()
    suspend fun resumeAll()
    suspend fun updateSettings(transform: (Settings) -> Settings)
    /** Content URI or file path the UI can open with ACTION_VIEW; null until completed. */
    suspend fun openTarget(id: Long): String?
}
