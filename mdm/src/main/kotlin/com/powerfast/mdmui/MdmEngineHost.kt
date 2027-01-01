package com.powerfast.mdmui

import com.powerfast.mdm.MdmDownloads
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
 */
class MdmEngineHost(
    private val core: MdmEngineCore,
    private val downloads: MdmDownloads,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val activeMs: Long = MdmPolling.ACTIVE_MS,
    private val idleMs: Long = MdmPolling.IDLE_MS,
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

    private val lifetime = Mutex()
    @Volatile private var enabled = false
    @Volatile private var proxy = MdmProxy.UNKNOWN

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

    /** Settings.proxy, at registration and on every change. */
    fun setProxy(known: MdmProxy) {
        proxy = known
        apply()
    }

    /** Starts again after a failure (the screen's "try again"). */
    fun retry() = apply()

    /** Finds out whether this build carries the engine, without starting it (loads the library). */
    fun checkIncluded() {
        scope.launch(io) { lifetime.withLock { core.checkIncluded() } }
    }

    private fun apply() {
        holdState.value = MdmPolicy.hold(enabled, proxy)
        scope.launch(io) {
            lifetime.withLock {
                // Read again inside the lock: the last request decides, whatever order the jobs run in.
                val held = MdmPolicy.hold(enabled, proxy)
                holdState.value = held
                if (held == MdmHold.NONE) {
                    val s = core.start()
                    if (s is MdmEngineState.Failed) errorState.value = "${s.reason.name}${s.detail?.let { ": $it" } ?: ""}" else if (s == MdmEngineState.Running) errorState.value = null
                } else {
                    core.stop()
                }
            }
        }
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

    /** Reads the list now (also done by the poll). */
    suspend fun refresh() = withContext(io) { readOnce() }

    private fun readOnce() {
        if (core.state.value != MdmEngineState.Running) return
        try {
            val s = downloads.snapshot()
            // The engine may have been stopped while the answer was on its way.
            if (core.state.value != MdmEngineState.Running) return
            snapshotState.value = s
            activeState.value = MdmRows.activeCount(s)
            errorState.value = null
        } catch (e: Exception) {
            errorState.value = e.message ?: e.javaClass.simpleName
        }
    }
}
