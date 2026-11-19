package com.powerfast.model

import kotlinx.coroutines.flow.Flow

/** Stable text codes (Database_Design §2: enumerations stored as short text codes). */
enum class DownloadState { QUEUED, PROBING, RUNNING, PAUSED, WAITING_NETWORK, WAITING_WIFI, SCHEDULED, RETRYING, VERIFYING, COMPLETED, FAILED, CANCELLED }

/** Why a task stopped; shown by the error explainer (ErrorExplainer artboard). */
enum class FailureKind { NETWORK, HTTP, LINK_EXPIRED, NO_SPACE, STORAGE_DENIED, CHECKSUM_MISMATCH, SIZE_CHANGED, PROXY_FAILED_CLOSED, CANCELLED_BY_USER, UNKNOWN,
    /** A login/portal web page came back instead of the file (API §2.1a). Added in R1a increment 1. */
    CAPTIVE_PORTAL }

enum class NetworkRule { ANY, WIFI_ONLY, UNMETERED_ONLY }

/** Why a task waits or was paused by the engine (added in R1a increment 2; shown by the "Why?" card). */
enum class WaitReason {
    /** WAITING_NETWORK: a sign-in page answered instead of the file; resumes when the network validates. */
    CAPTIVE_PORTAL,
    /** PAUSED by the engine: free space under the threshold; resumes when space returns. */
    LOW_SPACE,
    /** SCHEDULED: outside the daily download window. */
    OUTSIDE_WINDOW,
    /** QUEUED: the per-host limit of simultaneous downloads is reached. */
    HOST_LIMIT,
}

/** Duplicate-link and file-exists policy (A-0136, A-0148). */
enum class ConflictPolicy { ASK, RENAME, OVERWRITE, SKIP }

/** A proxy-manager entry (A-0248). [spec] may hold credentials; it is stored encrypted and never exported. */
data class NamedProxy(val name: String, val spec: String)

/** Per-server connection exception (A-0026, C-0338): at most [maxConnections] per download from hosts matching [pattern]. */
data class HostRule(
    val pattern: String,
    val maxConnections: Int,
    val speedBytesPerSecond: Long? = null,
    val userAgent: String? = null,
    /** Android Keystore ciphertext. Never exported or used as a request header directly. */
    val credentialCipher: String? = null,
)

/** Result of [DownloadsApi.importLinks]. */
data class ImportResult(val added: Int, val duplicatesSkipped: Int, val rejectedLines: Int, val errors: List<String> = emptyList())

/** A link refresh or mirror was refused because it does not serve the same file (never resumed blindly). */
class LinkMismatchException(message: String) : IllegalStateException(message)

/** [DownloadsApi.add] with policy SKIP found the link already in the list. */
class DuplicateLinkException(val existingId: Long) : IllegalStateException("link already in the list")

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
    /** Added in R1a increment 2 (defaulted, keep new fields last). */
    val waitReason: WaitReason? = null,
    /** Mirror URLs besides [url] (rank order). */
    val mirrors: List<String> = emptyList(),
    /** Proxy-manager entry chosen for this task; null = default proxy setting, "direct" = no proxy. */
    val proxyName: String? = null,
)

data class ProbeResult(
    val finalUrl: String,
    val fileName: String,
    val mimeType: String?,
    val totalBytes: Long?,
    val resumable: Boolean,
    val error: String?,
    /** Discovery engine summary (D-105; added in R1a increment 2, defaulted): best candidate, e.g. "ZIP archive (zip)". */
    val detectedType: String? = null,
    /** Directive §22 status of DOWNLOAD for this resource, e.g. "Fully Supported", "Detection Only". */
    val supportStatus: String? = null,
    /** Identification conflicts, e.g. "HTML_INSTEAD_OF_FILE: …" (a login page or captive portal). */
    val conflicts: List<String> = emptyList(),
    /** Why the resource will not be downloaded (Refused / NotAvailable), when it will not. */
    val blockedReason: String? = null,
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
    /** Added in R1a increment 2. */
    val mirrors: List<String> = emptyList(),
    val proxyName: String? = null,
    /** Duplicate-link policy for this add; null = the setting (an interactive ASK has already asked). */
    val onDuplicate: ConflictPolicy? = null,
)

/** Upper bound for the R1a 1/4/16/32-part transfer profiles. */
const val MAX_DOWNLOAD_CONNECTIONS = 32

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
    // Added in R1a increment 2 (defaulted).
    val duplicatePolicy: ConflictPolicy = ConflictPolicy.ASK,
    val fileExistsPolicy: ConflictPolicy = ConflictPolicy.RENAME,
    /** A-0513: at most this many downloads at once from one host; 0 = no limit. */
    val maxDownloadsPerHost: Int = 0,
    val hostRules: List<HostRule> = emptyList(),
    /** Proxy manager (A-0248); [proxy] stays the default route. */
    val proxies: List<NamedProxy> = emptyList(),
    /** Pause downloads when free space falls under this (API §2.2 LOW_SPACE). */
    val lowSpaceThresholdBytes: Long = 200L shl 20,
    /** Use exact system alarms for scheduled starts when Android allows (B-0591). */
    val exactAlarms: Boolean = true,
    /** Daily download window "HH:MM-HH:MM" (B-0596); null = always. */
    val dailyWindow: String? = null,
    val checkpointSeconds: Int = 2,
    /** Null uses the default time budget. Zero disables retries. */
    val maxRetries: Int? = null,
    /** When set, require Wi-Fi for tasks larger than this many bytes. */
    val wifiAboveBytes: Long? = null,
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
    /** Adds or updates a per-host profile. Keeping credentials never requires revealing the old password. */
    suspend fun saveHostRule(rule: HostRule, username: String?, password: String?, removeCredential: Boolean): Unit =
        throw UnsupportedOperationException("saveHostRule")

    suspend fun updateSettings(transform: (Settings) -> Settings)
    /** Content URI or file path the UI can open with ACTION_VIEW; null until completed. */
    suspend fun openTarget(id: Long): String?

    // ---- R1a increment 2 (default implementations keep older fakes compiling) ----

    /** Link refresh (A-0142/A-0143): replaces an expired link only if it serves the same file (same length and validator, or verified bytes). */
    suspend fun refreshLink(id: Long, newUrl: String, headers: Map<String, String> = emptyMap()): Unit =
        throw UnsupportedOperationException("refreshLink")

    /** Adds a user mirror for failover (Directive §9.2). */
    suspend fun addMirror(id: Long, url: String): Unit = throw UnsupportedOperationException("addMirror")

    suspend fun removeMirror(id: Long, url: String): Unit = throw UnsupportedOperationException("removeMirror")

    /** Imports a text / CSV list of links or a PowerFast JSON export (AR-08, B-0117). Duplicates follow the policy (ASK = skip). */
    suspend fun importLinks(text: String): ImportResult = throw UnsupportedOperationException("importLinks")

    /** Raw bytes variant: UTF-8 with windows-1251 fallback (ADM-0552). */
    suspend fun importLinks(bytes: ByteArray): ImportResult = throw UnsupportedOperationException("importLinks")

    /** Queue + settings as JSON (AR-08). Secrets are never included (no password-encrypted export yet, CR-1). */
    suspend fun exportJson(): String = throw UnsupportedOperationException("exportJson")

    /** Plain list of links, one per line (B-0120). */
    suspend fun exportLinks(): String = throw UnsupportedOperationException("exportLinks")

    /** Diagnostic report (AR-09): recent redacted events + device info, JSON, no secrets. */
    suspend fun diagnosticReport(): String = throw UnsupportedOperationException("diagnosticReport")
}
