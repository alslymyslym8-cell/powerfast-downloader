package com.powerfast.model

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

// R1a team B contract (additive, D-110): engine, network, queue, capture and automation options that are not in
// [Settings], and the calls behind them. Implemented in :downloads (`Downloads.extras(context)`).

/** A-0016: SMART = dynamic splitting (slow parts are re-split); CLASSIC = fixed equal parts. */
enum class SplitMode { SMART, CLASSIC }

/** N-006: one connection, no stall kills, progress saved after every small piece. AUTO switches on under the threshold. */
enum class TrickleMode { OFF, AUTO, ON }

/** B-0640 / B-0653 / B-0654: what happens once when a download completes (never on failure). */
enum class CompletionAction { NONE, OPEN_FILE, OPEN_FOLDER, REMOVE_FROM_LIST }

/**
 * A-0027: values applied to every new request to hosts matching [pattern] ("example.com", "*.example.com").
 * [username]/[password] become a Basic Authorization header for that host only; they are stored encrypted and
 * never exported or logged.
 */
data class HostProfile(
    val pattern: String,
    val speedLimitBytesPerSecond: Long? = null,
    val userAgent: String? = null,
    val username: String? = null,
    val password: String? = null,
)

data class EngineOptions(
    // ---- engine (A1) ----
    val splitMode: SplitMode = SplitMode.SMART,
    /** A-0065: exact number of retries after a failure; 0 = none; -1 = only the time budget of [Settings.retryBudgetMinutes]. */
    val maxRetries: Int = -1,
    /** A-0085: reserve the whole file before the transfer (falls back to a free-space check with a margin). */
    val preallocate: Boolean = false,
    /** A-0050: journal checkpoint interval, seconds (1..30). */
    val checkpointSeconds: Int = 2,
    /** A-0078: a connection slower than this over the window is dropped and its range re-assigned; 0 = off. */
    val speedFloorBytesPerSecond: Long = 4096,
    val speedFloorWindowSeconds: Int = 10,
    /** A-0094: hash of every finished file: null, "md5", "sha1" or "sha256". */
    val autoHash: String? = null,
    /** A-0129: on mobile data a file larger than this is not downloaded; 0 = no limit. */
    val maxSizeOnMobileBytes: Long = 0,
    val trickle: TrickleMode = TrickleMode.AUTO,
    // ---- network (A3) ----
    /** A-0223: on mobile data a file larger than this waits for Wi-Fi; 0 = off. */
    val wifiAboveBytes: Long = 0,
    /** A-0268/A-0269/A-0271: null = the app's own value; "preset:<id>" (see core UserAgents) or a custom string. */
    val userAgent: String? = null,
    /** A-0261: "1.2" or "1.3". TLS 1.0 and 1.1 are never offered. */
    val minTls: String = "1.2",
    val hostProfiles: List<HostProfile> = emptyList(),
    // ---- queue (A6) ----
    /** A-0514: simultaneous downloads on mobile data; 0 = same as [Settings.maxParallelDownloads]. */
    val maxParallelOnMobile: Int = 0,
    /** A-0518: forced downloads that may run above the limit. */
    val forceExtraSlots: Int = 2,
    // ---- capture (B1) ----
    /** B-0015: the app is offered for http(s) file links. */
    val linkHandlerEnabled: Boolean = true,
    /** B-0067: captured links are added with the defaults, without the editor. */
    val quickAdd: Boolean = false,
    /** B-0632: downloads handed over from outside are added without asking (the built-in browser asks by itself). */
    val autoAddIntercepted: Boolean = false,
    /** B-0029: offer a link copied while the app is in front (Android 10+ forbids reading in the background). */
    val clipboardWatch: Boolean = true,
    // ---- names and folders (B1, B5) ----
    /** B-0541. */
    val beautifyNames: Boolean = false,
    /** B-0551: finished files go to a folder per type (Video, Music, …) under Download/PowerFast. */
    val catalogByType: Boolean = false,
    /** B-0069: default sub-folder under Download/PowerFast ("" = the folder itself). */
    val defaultFolder: String = "",
    /** B-0093: last used folders, newest first. */
    val recentFolders: List<String> = emptyList(),
    // ---- schedule and automation (B6) ----
    /** B-0595: ISO days (1 = Monday … 7 = Sunday) on which the daily window opens; empty = every day. */
    val windowDays: Set<Int> = emptySet(),
    /** ADM-0303: when the window closes and stops the downloads, the app closes too. */
    val closeAfterScheduledStop: Boolean = false,
    /** B-0620: pause under this battery percentage while not charging; 0 = off. */
    val pauseBelowBatteryPercent: Int = 0,
    /** B-0621. */
    val onlyWhenCharging: Boolean = false,
    /** B-0640: default action for every completed download. */
    val onComplete: CompletionAction = CompletionAction.NONE,
    /** B-0642: close the app when the last download completes. */
    val exitWhenAllDone: Boolean = false,
    val soundOnComplete: Boolean = false,
    // ---- interface (N-084, N-086) ----
    /** "latin" (123) or "arabic" (١٢٣). */
    val numerals: String = "latin",
    val expertMode: Boolean = false,
    /** Features found in only one or a few open-source downloaders (docs/UNIQUE_FEATURES.md). */
    val unique: UniqueOptions = UniqueOptions(),
)

/** Switches of the unique features. Everything that can cost money or change a limit the user set is off by default. */
data class UniqueOptions(
    /** R06: a backup connection for the slowest last piece (never on mobile data). */
    val hedgeTail: Boolean = true,
    /** R04, R05, R07: remember per site how many connections it accepts and which number is fastest. */
    val learnSites: Boolean = true,
    /** R28: fetch the end of the file right after its beginning. */
    val edgesFirst: Boolean = true,
    /** R36: no global speed limit while the screen is off. */
    val fullSpeedWhenIdle: Boolean = false,
    /** X16 / G03: slow down when the network delay grows. */
    val politeSpeed: Boolean = false,
    /** R02, X18: use Wi-Fi and mobile data together, up to [bondingMonthlyCapBytes] of mobile data per month (0 = never). */
    val bonding: Boolean = false,
    val bondingMonthlyCapBytes: Long = 1L shl 30,
    /** R15: look again at saved streams and download a better version when the site adds one. */
    val betterQuality: Boolean = false,
    /** X19: use all servers behind the name of a site at once. */
    val allServers: Boolean = false,
)

/** R11: one reason why a download is slow. [cause] is a code of core SpeedDiagnosis.Cause; [value] is its number. */
data class SlowReason(val cause: String, val value: Long, val canFix: Boolean)

/** G02 / R13: a copy of a dead link's file in the Internet Archive. */
data class ArchivedCopy(val url: String, val date: String)

/** R29: one file inside a remote ZIP; [usable] is false for encrypted files and unknown compression. */
data class RemoteFile(val index: Int, val name: String, val size: Long, val packedSize: Long, val usable: Boolean)

/** R25: an installable file of a release page, best for this phone first. */
data class ReleaseFile(val name: String, val url: String, val size: Long)

enum class FileJobKind { PICK, REPAIR, UPDATE, CLIP, UNPACK, JOIN }

/** R12: [blocks] = Bitcoin blocks that confirm the time; [waiting] = servers that will confirm it later. */
data class TimeProofState(val blocks: List<Long>, val waiting: Int)

/**
 * A running or finished job on parts of a file. [result] by kind: PICK = number of files; REPAIR =
 * "damaged/checked/bytes fetched"; UPDATE = "bytes fetched/size"; CLIP and JOIN = name of the
 * new file; UNPACK = number of files. [taskId] is 0 for JOIN.
 */
data class FileJob(
    val taskId: Long,
    val kind: FileJobKind,
    val done: Long = 0,
    val total: Long = 0,
    val finished: Boolean = false,
    val result: String? = null,
    val error: String? = null,
)

/** X06: what the site serves now, compared with a finished download. */
enum class UpdateState { SAME, CHANGED, GONE, UNKNOWN }

/** Why [DownloadsExtrasApi.archivedCopies] will not send a link to the archive: PRIVATE_LINK, LOCAL_ADDRESS or NOT_HTTP. */
class RescueRefusedException(val code: String) : IllegalStateException(code)

/** Per-download choices made in the add sheet (B-0069, B-0653, B-0098, A-0518). */
data class TaskOptions(
    /** Sub-folder under Download/PowerFast; null = the default (or the type folder when cataloguing is on). */
    val folder: String? = null,
    val onComplete: CompletionAction? = null,
    /** Page the link came from (B-0098 "open page URL", A-0142 refresh through the browser). */
    val pageUrl: String? = null,
    val force: Boolean = false,
)

/** A-0028: changes to an existing download; null = keep. A running download is paused, changed and queued again. */
data class TaskEdit(
    val fileName: String? = null,
    val connections: Int? = null,
    /** 0 removes the limit. */
    val speedLimitBytesPerSecond: Long? = null,
    val networkRule: NetworkRule? = null,
    /** "" = the default route. */
    val proxyName: String? = null,
    /** Replaces the non-secret headers; Cookie / Authorization given here replace the stored ones. */
    val headers: Map<String, String>? = null,
    val folder: String? = null,
    val onComplete: CompletionAction? = null,
)

data class TaskExtras(
    val id: Long,
    val folder: String? = null,
    val onComplete: CompletionAction? = null,
    val pageUrl: String? = null,
    val forced: Boolean = false,
    /** algorithm → hex of the finished file (A-0094, B-0502). */
    val hashes: Map<String, String> = emptyMap(),
    val speedLimitBytesPerSecond: Long? = null,
    /** Names of the request headers set for this download (values of secret headers are never returned). */
    val headers: Map<String, String> = emptyMap(),
    val trickle: Boolean = false,
    /** X06: the app checks the link by itself and downloads a new version when there is one. */
    val keepInSync: Boolean = false,
    val syncCheckedAtMillis: Long? = null,
)

data class CompletionEvent(
    val id: Long,
    val fileName: String,
    val mimeType: String?,
    val uri: String?,
    val action: CompletionAction,
    /** True when no other download is waiting or running. */
    val queueEmpty: Boolean,
)

/** One line of the survival self-test / kill-forensics report (N-008). [code] is stable; the UI maps it to text. */
data class ForensicLine(val code: String, val detail: String, val atMillis: Long = 0)

interface DownloadsExtrasApi {
    val options: StateFlow<EngineOptions>
    suspend fun updateOptions(transform: (EngineOptions) -> EngineOptions)

    /** [DownloadsApi.add] plus the per-download choices. */
    suspend fun add(request: AddRequest, options: TaskOptions): Long
    suspend fun edit(id: Long, edit: TaskEdit)
    suspend fun extras(id: Long): TaskExtras?

    /** A-0518: starts [id] above the limit of simultaneous downloads. */
    suspend fun forceStart(id: Long)

    /** A-0543 / A-0544. */
    suspend fun moveBy(id: Long, delta: Int)
    suspend fun moveToTop(id: Long)
    suspend fun moveToBottom(id: Long)

    /** B-0502: hash of a finished file; cancel the coroutine to stop. [onProgress] gets (bytes read, total or -1). */
    suspend fun hash(id: Long, algorithm: String, onProgress: (Long, Long) -> Unit = { _, _ -> }): String

    val completions: Flow<CompletionEvent>

    /** Emits when the daily window closed and stopped running downloads (ADM-0303). */
    val scheduledStops: Flow<Long>

    /** N-008: why the system stopped the app the last times (Android 11+), newest first. */
    suspend fun killReport(): List<ForensicLine>

    // ---- unique features (docs/UNIQUE_FEATURES.md); defaults keep other implementations compiling ----

    /** R11: the reasons why [id] is not faster, most important first. */
    suspend fun whySlow(id: Long): List<SlowReason> = emptyList()

    /** G02 / R13: asks archive.org for copies of the download's link. Only on the user's request. */
    suspend fun archivedCopies(id: Long): List<ArchivedCopy> = emptyList()

    /** X06: compares a finished download with what its link serves now. */
    suspend fun checkForUpdate(id: Long): UpdateState = UpdateState.UNKNOWN

    suspend fun setKeepInSync(id: Long, on: Boolean) {}

    /** R29: the files inside the ZIP behind the download's link; only the list is fetched. */
    suspend fun remoteFiles(id: Long): List<RemoteFile> = throw UnsupportedOperationException("remoteFiles")

    /** The one job on parts of files (pick, repair, update, clip); it runs in the service and survives the screen. */
    val fileJob: StateFlow<FileJob?> get() = NO_JOB
    suspend fun startPick(id: Long, indexes: Set<Int>) {}
    suspend fun startRepair(id: Long) {}
    suspend fun startUpdate(id: Long) {}
    suspend fun videoDurationMs(id: Long): Long = throw UnsupportedOperationException("videoDurationMs")
    suspend fun startClip(id: Long, startMs: Long, endMs: Long) {}
    /** X17: unpacks a ZIP or TAR from the site; the archive itself is never stored. */
    suspend fun startUnpack(id: Long) {}

    /** R23: joins the tiles of a zoomable picture (IIIF, DZI, Zoomify description at [url]) to one PNG. */
    suspend fun startJoin(url: String) {}

    /** R16: groups of finished downloads that look the same. */
    suspend fun lookAlikes(): List<List<Long>> = emptyList()

    /** R12: null = no proof yet. With [create] a proof is requested, or a waiting one completed. */
    suspend fun timeProof(id: Long, create: Boolean): TimeProofState? = null
    fun cancelFileJob() {}

    /** Removes the finished job from [fileJob]. */
    fun clearFileJob() {}

    /** R25: installable files of a GitHub or Codeberg release page that fit [abis]. */
    suspend fun releaseFiles(page: String, abis: List<String>): List<ReleaseFile> = throw UnsupportedOperationException("releaseFiles")

    /** R02: mobile data used this month by the Wi-Fi-and-mobile mode. */
    suspend fun bondingUsedBytes(): Long = 0

    /** R04, R05, R07: forgets everything learned about sites. */
    suspend fun forgetSites() {}

    /** N-008: marks the start of a survival self-test; the result is read by [killReport] on the next launch. */
    suspend fun selfTest(seconds: Int): ForensicLine
}

private val NO_JOB: StateFlow<FileJob?> = kotlinx.coroutines.flow.MutableStateFlow(null)
