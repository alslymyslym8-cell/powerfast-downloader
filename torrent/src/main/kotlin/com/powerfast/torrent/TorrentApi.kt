package com.powerfast.torrent

import com.powerfast.model.NetworkRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/*
 * R1b torrent contract (D-104; FR-046…FR-053). The UI and the downloads service talk to the torrent engine only
 * through these types. Implemented by [com.powerfast.torrent.engine.TorrentEngine] on libtorrent4j (ADR-007).
 * Byte rates are bytes per second; null limits mean "no limit".
 */

/** Where a torrent comes from (A-0293, A-0294). */
sealed interface TorrentSource {
    /** A `magnet:?xt=urn:btih:…` or `urn:btmh:…` link (BEP 9 / BEP 52). */
    data class Magnet(val uri: String) : TorrentSource

    /** The raw bytes of a .torrent file (file picker, share sheet, URL already fetched by the HTTP engine). */
    class TorrentBytes(val bytes: ByteArray, val displayName: String? = null) : TorrentSource

    /** A `content://` or `file://` URI of a .torrent file; read through the ContentResolver. */
    data class ContentUri(val uri: String) : TorrentSource
}

/** User-facing file priority (A-0343). Mapped to libtorrent 0…7 by [com.powerfast.torrent.logic.PriorityMapping]. */
enum class FilePriority { SKIP, LOW, NORMAL, HIGH }

/** Torrent-wide state shown in the list and details. */
enum class TorrentState {
    FETCHING_METADATA, CHECKING, QUEUED, DOWNLOADING, PAUSED, SEEDING, COMPLETED, WAITING_NETWORK, ERROR
}

enum class TorrentErrorKind {
    /** Settings > Torrent > "Download torrents" is off (ADM-0204). */
    DISABLED,
    /** The configured proxy cannot carry every torrent connection; the engine refuses to start (ADR-019, SR-7). */
    PROXY_UNSUPPORTED,
    /** Waiting for an allowed network ("only on Wi-Fi", bound network gone). */
    NETWORK_RULE,
    METADATA_TIMEOUT,
    INVALID_TORRENT,
    DUPLICATE,
    STORAGE,
    ENGINE,
    NOT_STARTED,
}

data class TorrentError(val kind: TorrentErrorKind, val detail: String? = null)

/** Thrown by [TorrentApi] calls that cannot be done; [error] carries the reason shown to the user. */
class TorrentException(val error: TorrentError) : Exception(error.detail ?: error.kind.name)

data class TorrentFileInfo(
    val index: Int,
    /** Sanitised relative path inside the torrent folder (System_Architecture §9.5; TC-01148). */
    val path: String,
    /** Path exactly as written in the torrent, for display in the Info tab only. */
    val originalPath: String,
    val size: Long,
    val priority: FilePriority,
    val doneBytes: Long,
)

/** Everything shown in the add dialog and the Info tab (FR-051 rows). */
data class TorrentMetadata(
    val infoHashV1: String?,
    val infoHashV2: String?,
    val name: String,
    val totalSize: Long,
    val pieceLength: Int,
    val pieceCount: Int,
    val files: List<TorrentFileInfo>,
    val trackers: List<String>,
    val webSeeds: List<String>,
    val comment: String?,
    val createdBy: String?,
    val creationDateSeconds: Long?,
    val isPrivate: Boolean,
) {
    val isV2: Boolean get() = infoHashV2 != null
    val isHybrid: Boolean get() = infoHashV1 != null && infoHashV2 != null
}

/** Per-torrent seeding scope (A-0380). Null fields fall back to [TorrentSettings]. */
data class SeedingOverride(
    val seed: Boolean? = null,
    val ratioLimit: Double? = null,
    val timeLimitMinutes: Int? = null,
    val action: SeedLimitAction? = null,
)

enum class SeedLimitAction { STOP, REMOVE, REMOVE_WITH_DATA }

data class AddTorrentOptions(
    /** Priority per file index; files not in the map get NORMAL. Null = every file NORMAL. */
    val filePriorities: Map<Int, FilePriority>? = null,
    val sequential: Boolean? = null,       // null = Settings default
    val startPaused: Boolean = false,
    val seeding: SeedingOverride? = null,
    val downloadLimit: Long? = null,
    val uploadLimit: Long? = null,
)

data class TorrentItem(
    /** Stable id: v1 info-hash hex, or the truncated v2 hash for v2-only torrents (libtorrent "best" hash). */
    val id: String,
    val name: String,
    val state: TorrentState,
    val progress: Float,
    val totalWanted: Long,
    val doneBytes: Long,
    val downloadRate: Long,
    val uploadRate: Long,
    val uploadedBytes: Long,
    val downloadedBytes: Long,
    val ratio: Double,
    val seedingSeconds: Long,
    val peers: Int,
    val seeds: Int,
    val etaSeconds: Long?,
    val sequential: Boolean,
    val error: TorrentError?,
    val destinationLabel: String,
    val addedAtMillis: Long,
    val completedAtMillis: Long?,
    val downloadLimit: Long?,
    val uploadLimit: Long?,
    val queuePosition: Int,
    val hasMetadata: Boolean,
    val availability: Float,
    val publishedUris: List<String>,
)

enum class PeerTransport { TCP, UTP, OTHER }

data class PeerView(
    val address: String,
    val client: String,
    val downloadRate: Long,
    val uploadRate: Long,
    val progress: Float,
    val transport: PeerTransport,
    val encrypted: Boolean,
)

data class TrackerView(
    val url: String,
    val tier: Int,
    val working: Boolean,
    val updating: Boolean,
    val fails: Int,
    val message: String?,
)

/** Piece map (ADM-0149): [cells] is the downsampled completion (0…1) of at most [com.powerfast.torrent.logic.PieceMap.MAX_CELLS] cells. */
data class PiecesView(
    val pieceCount: Int,
    val pieceLength: Int,
    val havePieces: Int,
    val cells: List<Float>,
)

enum class EncryptionMode { PREFER, REQUIRE, DISABLE }

/** Settings > Torrent (FR-050, FR-052; SettingsTorrent artboards 1-3, R1b rows only). */
data class TorrentSettings(
    val enabled: Boolean = true,                    // ADM-0204
    val sequentialByDefault: Boolean = false,       // A-0347
    val addDefaultTrackers: Boolean = true,         // A-0316
    val defaultTrackers: List<String> = emptyList(),
    val watchFolderEnabled: Boolean = false,        // A-0363
    val watchFolderUri: String? = null,
    val removeAddedTorrentFiles: Boolean = true,    // ADM-0216
    val seedingEnabled: Boolean = true,             // A-0380
    val maxActiveSeeds: Int = 5,
    val seedRatioLimit: Double? = 2.0,              // A-0381
    val seedTimeLimitMinutes: Int? = 60,            // A-0382
    val seedLimitAction: SeedLimitAction = SeedLimitAction.STOP,
    /** Mobile-data default: a finished torrent does not upload on a metered network. */
    val stopSeedingOnMeteredNetwork: Boolean = true,
    val downloadLimit: Long? = null,                // A-0374
    val uploadLimit: Long? = null,                  // A-0374
    val seedingUploadLimit: Long? = null,           // A-0375
    val maxConnections: Int = 210,                  // A-0338
    val maxConnectionsPerTorrent: Int = 70,
    val uploadSlotsPerTorrent: Int = 4,
    val maxActiveDownloads: Int = 3,                // A-0370
    val dht: Boolean = true,                        // A-0306
    val lsd: Boolean = true,                        // A-0310
    val pex: Boolean = true,
    val utp: Boolean = true,                        // A-0326
    val portMapping: Boolean = true,                // A-0328
    val incomingConnections: Boolean = true,        // ADM-0226
    val randomPort: Boolean = true,                 // A-0329
    val listenPort: Int = 37000,
    val anonymousMode: Boolean = false,             // A-0334
    val encryption: EncryptionMode = EncryptionMode.PREFER, // A-0327
    val networkRule: NetworkRule = NetworkRule.ANY,
    /** Bind libtorrent to the interface of the allowed network ("only on this network"; bypasses a VPN, warned). */
    val bindToNetwork: Boolean = false,
    /** X01: torrents that hold the same file give each other the pieces they have. */
    val mergeSwarms: Boolean = true,
    /** X23: block peers by the user's own rules ([com.powerfast.torrent.logic.PeerRules]). */
    val peerRulesOn: Boolean = false,
    val peerRules: String = com.powerfast.torrent.logic.PeerRules.DEFAULT,
    val peerBlockHours: Int = 24,
    /** R35: connect to peers over Wi-Fi and mobile data at the same time. */
    val bothNetworks: Boolean = false,
    /** R21: build a search index of the torrent network while charging on an unmetered network. */
    val dhtIndex: Boolean = false,
    /** R20: torrents whose tracker is inside I2P go through the I2P app on this phone (its SAM port); 0 = off. */
    val i2pPort: Int = 0,
)

/** R21: a torrent found in the network; its magnet link needs only [hash]. */
data class IndexedTorrent(val hash: String, val name: String, val size: Long, val files: Int, val seenAtMillis: Long) {
    val magnet: String get() = "magnet:?xt=urn:btih:$hash&dn=" + java.net.URLEncoder.encode(name, "UTF-8")
}

/** R35: lets the app count and cap the mobile data that torrents use beside Wi-Fi. */
interface MobileBudget {
    /** False when the monthly amount is used up. */
    fun allowed(): Boolean
    fun used(bytes: Long)
}

enum class EngineState { STOPPED, STARTING, RUNNING, WAITING_NETWORK, REFUSED, DISABLED }

data class EngineStatus(
    val state: EngineState,
    val error: TorrentError? = null,
    val listenPort: Int? = null,
    val dhtNodes: Long = 0,
    val downloadRate: Long = 0,
    val uploadRate: Long = 0,
    val libtorrentVersion: String? = null,
    /** ADM-0226: why the listening socket could not be opened (null when it is open or not wanted). Added by r1b. */
    val listenError: String? = null,
    /** ADM-0226: false when incoming connections are off (setting, or a proxy is in use). Added by r1b. */
    val incomingWanted: Boolean = true,
)

/** Everything the UI may ask of the torrent engine. */
interface TorrentApi {
    val torrents: Flow<List<TorrentItem>>
    val settings: Flow<TorrentSettings>
    val status: StateFlow<EngineStatus>

    /** Reads a .torrent (bytes or URI) without adding it; for magnets fetches metadata from peers (A-0294). */
    suspend fun inspect(source: TorrentSource, metadataTimeoutSeconds: Int = 60): TorrentMetadata

    /** Adds a torrent; returns its id. A magnet without metadata starts in FETCHING_METADATA. */
    suspend fun add(source: TorrentSource, options: AddTorrentOptions = AddTorrentOptions()): String

    suspend fun setFilePriorities(id: String, priorities: Map<Int, FilePriority>)
    suspend fun setSequential(id: String, sequential: Boolean)
    suspend fun pause(id: String)
    suspend fun resume(id: String)
    suspend fun remove(id: String, deleteData: Boolean)
    suspend fun pauseAll()
    suspend fun resumeAll()
    suspend fun forceRecheck(id: String)            // A-0352
    suspend fun announce(id: String)                // A-0322
    suspend fun setLimits(id: String, downloadLimit: Long?, uploadLimit: Long?)
    suspend fun setSeeding(id: String, override: SeedingOverride?)

    fun files(id: String): Flow<List<TorrentFileInfo>>
    fun peers(id: String): Flow<List<PeerView>>
    fun trackers(id: String): Flow<List<TrackerView>>
    fun pieces(id: String): Flow<PiecesView?>
    fun metadata(id: String): Flow<TorrentMetadata?>

    suspend fun updateSettings(transform: (TorrentSettings) -> TorrentSettings)

    /** Content URI or path of the published folder/file; null until completed and published. */
    suspend fun openTarget(id: String): String?

    // ---- added by r1b (defaults keep other implementations compiling) ----

    /** Site profiles for torrents (A-0391), in match order. */
    val siteProfiles: Flow<List<com.powerfast.torrent.logic.TorrentSiteProfile>>
        get() = kotlinx.coroutines.flow.flowOf(emptyList())

    suspend fun setSiteProfiles(profiles: List<com.powerfast.torrent.logic.TorrentSiteProfile>) {}

    /** R34: a normal web address that serves the same file; peers and the web server then feed one download. */
    suspend fun addWebSource(id: String, url: String) {}

    /** X04: copies matching files of another torrent app from [treeUri] and checks them. Returns how many were found. */
    suspend fun adoptFiles(id: String, treeUri: String): Int = 0

    suspend fun searchIndex(text: String, limit: Int = 100): List<IndexedTorrent> = emptyList()
    suspend fun indexSize(): Long = 0
    suspend fun clearIndex() {}

    /** X23: blocked addresses with the rule that fitted. */
    suspend fun blockedPeers(): Map<String, String> = emptyMap()
    suspend fun unblockPeers() {}
}

/**
 * Where finished torrent files are published (r1b). The default is [com.powerfast.torrent.android.TorrentPublisher];
 * the app passes one backed by the shared Publisher of the downloads module so that torrents and HTTP downloads
 * land in Download/PowerFast by the same rules.
 */
interface TorrentFilePublisher {
    /** One file: [source] on disk (kept: libtorrent seeds from it), [relativePath] already sanitised. */
    data class Item(val source: java.io.File, val relativePath: String)

    /** Returns one URI per item, in order. Throws java.io.IOException when a file cannot be published. */
    fun publish(items: List<Item>): List<String>

    /** Deletes published copies (remove with data). Errors are ignored. */
    fun unpublish(uris: List<String>)
}

/**
 * Hooks for the downloads service (lead integration). The session lives in the main process; the foreground
 * service calls [start] when it comes up and [stop] before it ends.
 */
interface TorrentEngineControl {
    /** Starts the session and restores every torrent from its resume data. Safe to call twice. */
    suspend fun start()

    /** Saves resume data for every torrent and destroys the session. Blocks up to a few seconds. */
    suspend fun stop()

    /** Journal tick (ADR-004): save resume data of torrents that changed since the last save. */
    suspend fun checkpoint()

    /** ADR-017: torrent share of the global budget, re-computed by the limiter every few hundred ms. */
    fun applyRateBudget(downloadBytesPerSecond: Long?, uploadBytesPerSecond: Long?)

    /** Settings.proxy of the app (ADR-019). Fail-closed: an unsupported proxy stops the session with REFUSED. */
    suspend fun setProxy(proxy: String?)

    /** True while any torrent downloads or seeds, so the host keeps the foreground service. */
    val hasActiveWork: StateFlow<Boolean>
}
