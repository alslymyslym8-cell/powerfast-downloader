package com.powerfast.downloader.integration

import android.content.Context
import android.os.SystemClock
import com.powerfast.downloads.DownloadsShared
import com.powerfast.downloads.HostedWork
import com.powerfast.downloads.NetworkWait
import com.powerfast.torrent.AddTorrentOptions
import com.powerfast.torrent.FilePriority
import com.powerfast.torrent.SeedingOverride
import com.powerfast.torrent.TorrentApi
import com.powerfast.torrent.TorrentMetadata
import com.powerfast.torrent.TorrentSource
import com.powerfast.torrent.engine.TorrentEngine
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicInteger

/**
 * The one [TorrentEngine] of the main process (ADR-007) and its adapter to the downloads host (D-104):
 *  - the downloads foreground service starts the session when it attaches and stops it when it goes away;
 *  - the service stays while the engine has active work (downloading, seeding, metadata, checking);
 *  - a user action, or torrents restored at app start, keep the host for [GRACE_MS] so the session can restore
 *    and the action can run before the engine reports active work;
 *  - journal tick → [TorrentEngine.checkpoint]; global speed limit → [TorrentEngine.applyRateBudget];
 *    Settings.proxy → [TorrentEngine.setProxy] (fail-closed in the engine, ADR-019).
 */
class TorrentWork(context: Context) : HostedWork {
    private val app = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    // r1b: finished files are published by the downloads module (same rules as HTTP downloads).
    val engine = TorrentEngine(app, publisherOverride = SharedTorrentPublisher(app), mobileBudget = object : com.powerfast.torrent.MobileBudget {
        override fun allowed() = com.powerfast.downloads.DownloadsShared.mobileAllowed(app)
        override fun used(bytes: Long) = com.powerfast.downloads.DownloadsShared.mobileUsed(app, bytes)
    })

    private val pinned = MutableStateFlow(false)
    @Volatile private var pinnedUntil = 0L
    private var pinTimer: Job? = null
    @Volatile private var hostAttached = false

    /**
     * Completed by the first [onProxy] (the downloads runtime delivers Settings.proxy right after registration).
     * Until then the session must not start: the engine's proxy is still unset, which would mean "direct" and
     * leak the device's address to peers, trackers and DHT before the user's proxy is applied (ADR-019, MODULES-01).
     */
    private val proxyKnown = CompletableDeferred<Unit>()

    /** UI calls in progress (a magnet's metadata fetch takes up to 60 s, longer than [GRACE_MS]; MODULES-04). */
    private val inFlight = AtomicInteger(0)

    override val needsHost: StateFlow<Boolean> =
        combine(engine.hasActiveWork, pinned) { active, pin -> active || pin }
            .stateIn(scope, SharingStarted.Eagerly, false)

    /** What the UI uses: every call first makes sure the session runs (see [ensureRunning]). */
    val api: TorrentApi = HostedTorrentApi()

    /** The last thing the engine said about its network rule was "not met". */
    @Volatile private var waiting = false

    init {
        // Torrents from an earlier run: give the session a chance to restore and resume them.
        scope.launch { if (engine.torrents.first().isNotEmpty()) ensureRunning() }
        // The engine stops when its network rule is not met and no host is left: remember it, so that the queue plans
        // a wake-up of the app, and start again by ourselves when the network is there (MODULES-09).
        scope.launch {
            engine.status.collect { s ->
                val next = TorrentWait.next(waiting, s.state)
                if (next != waiting) { waiting = next; DownloadsShared.kick(app) }
            }
        }
        scope.launch {
            com.powerfast.downloads.Downloads.networkChanges(app).collect {
                if (networkWait() == NetworkWait.NONE) return@collect
                if (com.powerfast.downloads.Downloads.networkSatisfies(app, engine.settings.first().networkRule)) ensureRunning()
            }
        }
        scope.launch { engine.torrents.collect { list -> activeTorrents = list.count { it.state in COUNTED } } }
    }

    /** Keeps the host for a while, asks the queue for it, and starts the session at once (start is idempotent). */
    suspend fun ensureRunning() {
        pin()
        DownloadsShared.kick(app)
        // Fail closed: without the proxy setting the session does not start; the call then reports NOT_STARTED.
        withTimeoutOrNull(PROXY_WAIT_MS) { proxyKnown.await() } ?: return
        engine.start()
    }

    private fun pin() {
        pinnedUntil = SystemClock.elapsedRealtime() + GRACE_MS
        pinned.value = true
        if (pinTimer?.isActive == true) return
        pinTimer = scope.launch {
            while (true) {
                val left = pinnedUntil - SystemClock.elapsedRealtime()
                when {
                    left > 0 -> delay(left)
                    // A call is still running (e.g. a magnet metadata fetch): keep the host until it ends.
                    inFlight.get() > 0 -> delay(1_000)
                    else -> break
                }
            }
            pinned.value = false
            // No host and nothing to do: do not leave a session running without the service.
            if (!hostAttached && !engine.hasActiveWork.value) runCatching { engine.stop() }
        }
    }

    override suspend fun onHostAttached() {
        hostAttached = true
        // Proxy not known (its delivery failed): stay stopped; the next proxy delivery or user action starts it.
        if (!proxyKnown.isCompleted) return
        if (networkWait() != NetworkWait.NONE) pin() // a wake-up for the network: keep this host until the session runs
        engine.start()
    }

    override suspend fun onHostReleased() {
        hostAttached = false
        // A pending user action keeps the session until its grace time ends (then the timer stops it).
        if (!pinned.value && inFlight.get() == 0) engine.stop()
    }

    override suspend fun checkpoint() {
        engine.checkpoint()
    }

    override fun applyRateBudget(downloadBytesPerSecond: Long?) {
        engine.applyRateBudget(downloadBytesPerSecond, null)
    }

    override suspend fun onProxy(proxy: String?) {
        engine.setProxy(proxy)
        proxyKnown.complete(Unit)
        if (hostAttached) engine.start() // a host that attached before the proxy was known
    }

    // r1b: torrents show in the foreground notification.
    @Volatile private var activeTorrents = 0

    override fun activeCount(): Int = activeTorrents

    override fun networkWait(): NetworkWait =
        if (waiting && engine.runnableIds().isNotEmpty()) NetworkWait.forRule(engine.networkRule) else NetworkWait.NONE

    override fun bytesPerSecond(): Long = if (activeTorrents > 0) engine.status.value.downloadRate else 0L

    private inner class HostedTorrentApi : TorrentApi by engine {
        private suspend fun <T> run(block: suspend () -> T): T {
            inFlight.incrementAndGet()
            try {
                ensureRunning()
                return block()
            } finally {
                inFlight.decrementAndGet()
                pin() // the grace time starts again when the call ends
            }
        }

        override suspend fun inspect(source: TorrentSource, metadataTimeoutSeconds: Int): TorrentMetadata =
            run { engine.inspect(source, metadataTimeoutSeconds) }

        override suspend fun add(source: TorrentSource, options: AddTorrentOptions): String = run { engine.add(source, options) }
        override suspend fun setFilePriorities(id: String, priorities: Map<Int, FilePriority>) = run { engine.setFilePriorities(id, priorities) }
        override suspend fun setSequential(id: String, sequential: Boolean) = run { engine.setSequential(id, sequential) }
        override suspend fun pause(id: String) = run { engine.pause(id) }
        override suspend fun resume(id: String) = run { engine.resume(id) }
        override suspend fun remove(id: String, deleteData: Boolean) = run { engine.remove(id, deleteData) }
        override suspend fun pauseAll() = run { engine.pauseAll() }
        override suspend fun resumeAll() = run { engine.resumeAll() }
        override suspend fun forceRecheck(id: String) = run { engine.forceRecheck(id) }
        override suspend fun announce(id: String) = run { engine.announce(id) }
        override suspend fun setLimits(id: String, downloadLimit: Long?, uploadLimit: Long?) = run { engine.setLimits(id, downloadLimit, uploadLimit) }
        override suspend fun setSeeding(id: String, override: SeedingOverride?) = run { engine.setSeeding(id, override) }
    }

    companion object {
        const val GRACE_MS = 45_000L
        const val PROXY_WAIT_MS = 10_000L

        /** States that count as a running transfer in the foreground notification. */
        val COUNTED = setOf(
            com.powerfast.torrent.TorrentState.DOWNLOADING, com.powerfast.torrent.TorrentState.SEEDING,
            com.powerfast.torrent.TorrentState.FETCHING_METADATA, com.powerfast.torrent.TorrentState.CHECKING,
        )
    }
}

/** Whether the torrents wait for a network (pure; JVM-tested). */
object TorrentWait {
    /** STOPPED and STARTING say nothing: the session is stopped when the host goes away while it still waits. */
    fun next(waiting: Boolean, state: com.powerfast.torrent.EngineState): Boolean = when (state) {
        com.powerfast.torrent.EngineState.WAITING_NETWORK -> true
        com.powerfast.torrent.EngineState.STOPPED, com.powerfast.torrent.EngineState.STARTING -> waiting
        else -> false
    }
}
