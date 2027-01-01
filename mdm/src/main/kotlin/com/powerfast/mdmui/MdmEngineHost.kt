package com.powerfast.mdmui

import com.powerfast.mdm.MdmDownloads
import com.powerfast.mdm.MdmProxyRoute
import com.powerfast.mdm.MdmSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** How often the list is read. */
object MdmPolling {
    const val ACTIVE_MS = 1_000L
    const val IDLE_MS = 10_000L

    /**
     * Null: do not read. About once a second while a screen watches the list or a download is active (the
     * keep-alive and its notification need the count and the speed). With nobody watching and nothing active
     * the list is still read every [idleMs], so a download the engine starts by itself (a queue, a schedule,
     * a restored list) is noticed and gets its foreground service.
     */
    fun intervalMs(running: Boolean, observers: Int, active: Int, activeMs: Long = ACTIVE_MS, idleMs: Long = IDLE_MS): Long? = when {
        !running -> null
        observers > 0 || active > 0 -> activeMs
        else -> idleMs
    }
}

/**
 * Owns the engine's lifetime and the polled list. No UI and no Android classes: the folders, the native port
 * and the client are given. Every socket call and both native calls run on [io].
 *
 * With [settings] the app's proxy (SOCKS5), global speed limit and the remote-control switch are the engine's:
 * it reads its settings only when it starts, so when one of them really changed it is stopped, its settings
 * file is rewritten, and it is started again with what was transferring started again. Without [settings]
 * nothing is written and a proxy of any kind holds the engine stopped.
 * [gate] applies the app's network rule (see [MdmNetworkGate]).
 */
class MdmEngineHost(
    private val core: MdmEngineCore,
    private val downloads: MdmDownloads,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val activeMs: Long = MdmPolling.ACTIVE_MS,
    private val idleMs: Long = MdmPolling.IDLE_MS,
    private val settings: MdmSettingsPort? = null,
    private val gate: MdmNetworkGate = MdmNetworkGate(),
    /** Each list as it is read (collecting [snapshot] instead would count as a screen and keep the fast poll). */
    private val onList: (MdmSnapshot) -> Unit = {},
) {
    val state: StateFlow<MdmEngineState> get() = core.state
    val folders: MdmFolders get() = core.folders

    private val holdState = MutableStateFlow(MdmHold.DISABLED)
    val hold: StateFlow<MdmHold> get() = holdState

    // Returned as it is (not wrapped), so its subscriptionCount counts the screens that collect it.
    private val snapshotState = MutableStateFlow<MdmSnapshot?>(null)

    /** The engine's list; null while the engine is not running or was not read yet. Polled only while collected or active. */
    val snapshot: StateFlow<MdmSnapshot?> get() = snapshotState

    private val activeState = MutableStateFlow(0)

    /** Downloads that are transferring now (see [MdmRows.activeCount]); 0 when the engine is not running. */
    val activeCount: StateFlow<Int> get() = activeState

    private val errorState = MutableStateFlow<String?>(null)

    /** The last failure of a start or of a read of the list; null after the next success. */
    val lastError: StateFlow<String?> get() = errorState

    private val settingsErrorState = MutableStateFlow<String?>(null)

    /** Why the engine's settings could not be changed the last time; null once they were. Never a login. */
    val settingsError: StateFlow<String?> get() = settingsErrorState

    private val proxiedState = MutableStateFlow(false)

    /** A SOCKS5 proxy of the app is the engine's route. */
    val proxied: StateFlow<Boolean> get() = proxiedState

    private val networkBlockedState = MutableStateFlow(false)

    /** The app's network rule does not allow the current network: what transfers is paused (see [MdmNetworkGate]). */
    val networkBlocked: StateFlow<Boolean> get() = networkBlockedState

    private val lifetime = Mutex()
    @Volatile private var enabled = false

    /** Null: not known yet. */
    @Volatile private var route: MdmProxyRoute? = null
    @Volatile private var speedLimit: Long? = null
    @Volatile private var remoteControl = false
    @Volatile private var networkAllowed = true

    /** What a settings restart stopped and has not started again yet. Touched only under [lifetime]. */
    private var pending = MdmResume()

    init {
        scope.launch(io) {
            combine(core.state, snapshotState.subscriptionCount, activeState) { s, observers, active ->
                MdmPolling.intervalMs(s == MdmEngineState.Running, observers, active, activeMs, idleMs)
            }.distinctUntilChanged().collectLatest { interval ->
                if (interval == null) {
                    snapshotState.value = null
                    activeState.value = 0
                    return@collectLatest
                }
                while (true) {
                    readOnce()
                    delay(interval)
                }
            }
        }
    }

    /** The user's switch. Starts or stops the engine as [MdmPolicy.hold] says. */
    fun setEnabled(on: Boolean) {
        enabled = on
        apply()
    }

    /** Settings.proxy, at registration and on every change. [route] null: not known yet. */
    fun setProxyRoute(route: MdmProxyRoute?) {
        this.route = route
        proxiedState.value = route is MdmProxyRoute.Socks5 && settings != null
        apply()
    }

    /** As [setProxyRoute], for a proxy known only by its kind: [MdmProxy.SET] and [MdmProxy.SOCKS5] both hold the engine. */
    fun setProxy(known: MdmProxy) = setProxyRoute(
        when (known) {
            MdmProxy.UNKNOWN -> null
            MdmProxy.NONE -> MdmProxyRoute.Direct
            MdmProxy.SET, MdmProxy.SOCKS5 -> MdmProxyRoute.Unsupported(MdmProxyRoute.Why.INVALID)
        },
    )

    /** Settings.globalSpeedLimitBytesPerSecond; null or 0: no limit. */
    fun setSpeedLimit(bytesPerSecond: Long?) {
        val next = bytesPerSecond?.takeIf { it > 0 }
        if (next == speedLimit) return
        speedLimit = next
        apply()
    }

    /** The Devices tab's switch: the engine's remote control (pairing, Send to device) on the local network. */
    fun setRemoteControl(on: Boolean) {
        if (on == remoteControl) return
        remoteControl = on
        apply()
    }

    /** Whether the app's network rule allows the current network (see [MdmWanted.networkAllowed]). */
    fun setNetworkAllowed(allowed: Boolean) {
        if (allowed == networkAllowed) return
        networkAllowed = allowed
        networkBlockedState.value = !allowed
        scope.launch(io) { readOnce() }
    }

    /** Starts again after a failure (the screen's "try again"). */
    fun retry() = apply()

    /** Finds out whether this build carries the engine, without starting it (loads the library). */
    fun checkIncluded() {
        scope.launch(io) { lifetime.withLock { core.checkIncluded() } }
    }

    private fun policyHold(route: MdmProxyRoute?): MdmHold = MdmPolicy.hold(enabled, MdmPolicy.proxyOfRoute(route), canSet = settings != null)

    private fun apply() {
        // What the policy says shows at once; a hold for settings that could not be written stays until settled.
        val now = policyHold(route)
        if (now != MdmHold.NONE || holdState.value != MdmHold.PROXY_NOT_APPLIED) holdState.value = now
        scope.launch(io) { lifetime.withLock { settle() } }
    }

    /** Under [lifetime]. Reads the wishes again: the last request decides, whatever order the jobs run in. */
    private fun settle() {
        val route = this.route
        val held = policyHold(route)
        if (held != MdmHold.NONE || route == null) {
            holdState.value = held
            core.stop()
            return
        }
        val port = settings
        if (port != null) {
            val want = MdmWanted.settings(route, speedLimit, remoteControl)
            val applied = try {
                port.isApplied(want)
            } catch (_: Exception) {
                false
            }
            if (!applied) {
                // Stopped first: with a new proxy nothing may go on over the old route while the list is looked at.
                val resume = if (core.state.value == MdmEngineState.Running) MdmResume.of(snapshotState.value) else MdmResume()
                pending += resume
                val problem = if (!core.stopConfirmed()) {
                    "The engine did not stop, so its settings were not changed."
                } else {
                    try {
                        port.apply(want)
                        null
                    } catch (e: Exception) {
                        e.message ?: e.javaClass.simpleName
                    }
                }
                settingsErrorState.value = problem
                if (problem != null && route is MdmProxyRoute.Socks5) {
                    // Fail closed: never started with a route other than the proxy the user set.
                    holdState.value = MdmHold.PROXY_NOT_APPLIED
                    return
                }
            } else {
                settingsErrorState.value = null
            }
        }
        holdState.value = MdmHold.NONE
        val s = core.start()
        if (s is MdmEngineState.Failed) errorState.value = "${s.reason.name}${s.detail?.let { ": $it" } ?: ""}" else if (s == MdmEngineState.Running) errorState.value = null
        if (s == MdmEngineState.Running) startPending()
    }

    /** Starts again what a settings restart stopped; while the network rule forbids it, the gate keeps it for later. */
    private fun startPending() {
        val resume = pending
        if (resume.isEmpty) return
        pending = MdmResume()
        if (!networkAllowed) {
            gate.remember(resume)
            return
        }
        try {
            resume.queues.forEach { downloads.startQueue(it) }
            if (resume.ids.isNotEmpty()) downloads.start(resume.ids)
        } catch (e: Exception) {
            errorState.value = e.message ?: e.javaClass.simpleName
        }
        readOnce()
    }

    /**
     * Runs one or more calls of the engine's API on [io] and reads the list again afterwards.
     * A failure comes back in the Result (its message is the engine's own words or the client's).
     */
    suspend fun <T> call(block: (MdmDownloads) -> T): Result<T> = withContext(io) {
        val r = try {
            if (core.state.value != MdmEngineState.Running) Result.failure(IllegalStateException("The engine is not running."))
            else Result.success(block(downloads))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
        if (r.isSuccess) readOnce()
        r
    }

    /**
     * Stops every queue and pauses every download that transfers; returns what was stopped, for [resume]. What the
     * network rule holds is taken along, so it does not start by itself when Wi-Fi returns.
     */
    suspend fun pauseAll(): MdmResume = withContext(io) {
        synchronized(reading) {
            val held = gate.take()
            if (core.state.value != MdmEngineState.Running) return@synchronized held
            try {
                val running = MdmResume.of(downloads.snapshot())
                running.queues.forEach { downloads.stopQueue(it) }
                if (running.ids.isNotEmpty()) downloads.pause(running.ids)
                held + running
            } catch (e: Exception) {
                errorState.value = e.message ?: e.javaClass.simpleName
                held
            }
        }
    }.also { refresh() }

    /** Starts again what [pauseAll] stopped: now, or when the engine runs and the network rule allows it. Kept over a restart. */
    suspend fun resume(what: MdmResume) {
        gate.remember(what)
        refresh()
    }

    /** Starts every paused download of the list. */
    suspend fun startAll() {
        val paused = withContext(io) {
            if (core.state.value != MdmEngineState.Running) emptyList()
            else downloads.snapshot().downloads.filter { it.state == com.powerfast.model.DownloadState.PAUSED && it.id >= 0 }.map { it.id }
        }
        resume(MdmResume(ids = paused))
    }

    /** Reads the list now (also done by the poll). */
    suspend fun refresh() = withContext(io) { readOnce() }

    /** One read at a time: the network rule acts on the list just read, not on one another read has already acted on. */
    private val reading = Any()

    private fun readOnce(): Unit = synchronized(reading) {
        if (core.state.value != MdmEngineState.Running) return
        try {
            val s = downloads.snapshot()
            // The engine may have been stopped while the answer was on its way.
            if (core.state.value != MdmEngineState.Running) return
            snapshotState.value = s
            activeState.value = MdmRows.activeCount(s)
            onList(s)
            if (enforceNetwork(s)) {
                val after = downloads.snapshot()
                if (core.state.value != MdmEngineState.Running) return
                snapshotState.value = after
                activeState.value = MdmRows.activeCount(after)
            }
            errorState.value = null
        } catch (e: Exception) {
            errorState.value = e.message ?: e.javaClass.simpleName
        }
    }

    /** Carries out what [gate] says for the list just read. True when the engine was asked for something. */
    private fun enforceNetwork(s: MdmSnapshot): Boolean {
        val plan = gate.plan(networkAllowed, s)
        if (plan.isEmpty) return false
        plan.stopQueues.forEach { downloads.stopQueue(it) }
        if (plan.pause.isNotEmpty()) downloads.pause(plan.pause)
        plan.startQueues.forEach { downloads.startQueue(it) }
        if (plan.resume.isNotEmpty()) downloads.start(plan.resume)
        gate.commit(plan)
        return true
    }
}
