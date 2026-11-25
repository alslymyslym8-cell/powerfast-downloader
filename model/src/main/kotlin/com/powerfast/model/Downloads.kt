package com.powerfast.model

import kotlinx.coroutines.flow.Flow

/** Stable text codes (Database_Design §2: enumerations stored as short text codes). */
enum class DownloadState { QUEUED, PROBING, RUNNING, PAUSED, WAITING_NETWORK, WAITING_WIFI, SCHEDULED, RETRYING, VERIFYING, COMPLETED, FAILED, CANCELLED }

/** Why a task stopped; shown by the error explainer (ErrorExplainer artboard). */
enum class FailureKind { NETWORK, HTTP, LINK_EXPIRED, NO_SPACE, STORAGE_DENIED, CHECKSUM_MISMATCH, SIZE_CHANGED, PROXY_FAILED_CLOSED, CANCELLED_BY_USER, UNKNOWN,
    /** A login/portal web page came back instead of the file (API §2.1a). Added in R1a increment 1. */
    CAPTIVE_PORTAL,
    /** Discovery (D-105) found a resource this build has no engine for. Added in R1a increment 3. */
    UNSUPPORTED_RESOURCE,
    /** Discovery found DRM or another protection; the app does not circumvent it. Added in R1a increment 3. */
    PROTECTED }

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
    // ---- R1a increment 3 (additive) ----
    /** PAUSED by the engine: battery under the user's limit and not charging (B-0620). */
    LOW_BATTERY,
    /** PAUSED by the engine: "only while charging" is on and the device is not charging (B-0621). */
    NOT_CHARGING,
    /** WAITING_WIFI: the file is larger than the "wait for Wi-Fi above" size (A-0223). */
    LARGE_ON_METERED,
}

/** Duplicate-link and file-exists policy (A-0136, A-0148). */
enum class ConflictPolicy { ASK, RENAME, OVERWRITE, SKIP }

/** A proxy-manager entry (A-0248). [spec] may hold credentials; it is stored encrypted and never exported. */
data class NamedProxy(val name: String, val spec: String)

/** Per-server connection exception (A-0026, C-0338): at most [maxConnections] per download from hosts matching [pattern]. */
data class HostRule(val pattern: String, val maxConnections: Int)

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
    // ---- R1a increment 3 (defaulted, keep new fields last) ----
    val speedLimitBytesPerSecond: Long? = null,
    /** First time the transfer started (ADM-0162). */
    val startedAtMillis: Long? = null,
    /** The user chose "start now": the daily window and battery rules are ignored for this task until it stops. */
    val startNowOverride: Boolean = false,
    /** Non-secret request headers of the task (User-Agent, Referer, …). Cookies and Authorization are never listed. */
    val headers: Map<String, String> = emptyMap(),
)

/** Changes to an existing download (C-0088 edit, C-0297 rename, C-0299 folder). Null = leave as it is. */
data class EditRequest(
    val fileName: String? = null,
    val connections: Int? = null,
    /** 0 = remove the limit. */
    val speedLimitBytesPerSecond: Long? = null,
    val networkRule: NetworkRule? = null,
    /** "<algo>:<hex>"; "" = remove. */
    val checksum: String? = null,
    /** Replaces the non-secret headers; secret headers (Cookie, Authorization) given here replace the stored ones. */
    val headers: Map<String, String>? = null,
    /** Destination label, see [Settings.destinationLabel]. Not for completed downloads. */
    val destinationLabel: String? = null,
    /** "" = default route. */
    val proxyName: String? = null,
)

/** Bytes received (OD-1 byte accounting), split by network cost. */
data class DataUsage(
    val todayMetered: Long = 0,
    val todayUnmetered: Long = 0,
    val monthMetered: Long = 0,
    val monthUnmetered: Long = 0,
)

/** One line of the event log (LogViewer). Already redacted by the engine. */
data class LogLine(val atMillis: Long, val level: String, val taskId: Long?, val code: String, val message: String?)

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
    /** Added in R1a increment 3. Destination label for this download; null = the setting (and cataloguing by type). */
    val destinationLabel: String? = null,
    /** Put the download first in the queue (null = the setting [Settings.addToTop]). */
    val addToTop: Boolean? = null,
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
    // ---- Added in R1a increment 3 (defaulted; stored outside the Room settings row) ----
    /** C-0148: per-download progress notifications. The service notification is always shown. */
    val notifyProgress: Boolean = true,
    /** C-0151 */
    val notifyFinished: Boolean = true,
    val notifyFailed: Boolean = true,
    /** A-0223: files larger than this wait for an unmetered network; null = no such rule. */
    val wifiAboveBytes: Long? = null,
    /** A-0514: parallel downloads on metered networks; 0 = same as [maxParallelDownloads]. */
    val maxParallelOnMetered: Int = 0,
    /** Add sheet asks before starting a file larger than this on a metered network; 0 = never ask. */
    val meteredPromptBytes: Long = 100L shl 20,
    /** B-0620: pause when the battery is under this percent and not charging; 0 = off. */
    val pauseBelowBatteryPercent: Int = 0,
    /** B-0621 */
    val chargingOnly: Boolean = false,
    /** A-0268: User-Agent for downloads that do not set their own; null = the app default. */
    val userAgent: String? = null,
    /** C-0258 / B-0551: put each file in a sub-folder named after its category. */
    val catalogByType: Boolean = false,
    /** C-0260: custom categories, "Name=ext1,ext2" one per line. */
    val customCategories: String = "",
    /** C-0364 */
    val addToTop: Boolean = false,
    /** C-0363: false = new downloads are added paused. */
    val autoStart: Boolean = true,
    /** C-0307: remove finished entries (not the files) from the list after this many days; 0 = keep. */
    val clearFinishedAfterDays: Int = 0,
    /** C-0238: "western" (123) or "arabic" (١٢٣). */
    val numerals: String = "western",
    /** N-086: false = simple settings, true = expert settings. */
    val expertMode: Boolean = false,
    /** C-0250: recently used destination labels, newest first. */
    val recentFolders: List<String> = emptyList(),
    /** B-0541: tidy file names taken from links ("my_file" → "my file"). */
    val beautifyNames: Boolean = false,
    /** C-0333 */
    val keepScreenOn: Boolean = false,
    /** C-0322: continue unfinished downloads after the device restarts. */
    val resumeOnBoot: Boolean = true,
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

    // ---- R1a increment 3 (default implementations keep other implementations compiling) ----

    /** "Start now" (B-0596 override): starts a waiting task and ignores the daily window and battery rules for it. */
    suspend fun startNow(id: Long): Unit = resume(id)

    /** Edits a download that is not running (a running one is paused first and continues afterwards). */
    suspend fun edit(id: Long, change: EditRequest): Unit = throw UnsupportedOperationException("edit")

    /** Downloads the file again from zero (C-0085). A finished file on disk is kept; the new copy follows the file-exists policy. */
    suspend fun redownload(id: Long): Unit = retry(id)

    /** Removes finished entries from the list, never their files (C-0060). Returns how many were removed. */
    suspend fun clearFinished(): Int = throw UnsupportedOperationException("clearFinished")

    /** OD-1 byte accounting. */
    val dataUsage: Flow<DataUsage> get() = kotlinx.coroutines.flow.flowOf(DataUsage())

    suspend fun resetDataUsage(): Unit = Unit

    /** Queue + settings + secrets, encrypted with [password] (CR-1). Without a password secrets never leave the device. */
    suspend fun exportEncrypted(password: CharArray): String = throw UnsupportedOperationException("exportEncrypted")

    /** Imports a file made by [exportEncrypted]. Throws [WrongPasswordException] for a wrong password or a damaged file. */
    suspend fun importEncrypted(text: String, password: CharArray): ImportResult = throw UnsupportedOperationException("importEncrypted")

    /** Recent event-log lines, newest first (LogViewer). */
    suspend fun recentLog(limit: Int = 200): List<LogLine> = emptyList()

    /** False while the finished file is no longer where it was published (C-0122, C-0302). Null = not finished / unknown. */
    suspend fun fileExists(id: Long): Boolean? = null
}

class WrongPasswordException : IllegalArgumentException("wrong password or damaged file")
