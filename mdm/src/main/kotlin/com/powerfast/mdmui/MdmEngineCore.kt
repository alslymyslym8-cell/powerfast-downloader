package com.powerfast.mdmui

import com.powerfast.mdm.MdmProxyRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

/** Why the engine is not running although it was asked to. */
enum class MdmFailure {
    /** A folder the engine needs could not be made or is not writable. */
    FOLDERS,

    /** The native library was found but its start call could not be made. */
    NATIVE,

    /** The engine's start call answered a number other than 0. */
    START_CODE,

    /** The engine started but did not answer on its socket in time. */
    TIMEOUT,

    /** The engine answers, but its automation API could not be turned on. */
    API,
}

sealed interface MdmEngineState {
    /** This build carries no engine library for the device's CPU. */
    data object NotIncluded : MdmEngineState
    data object Stopped : MdmEngineState
    data object Starting : MdmEngineState
    data object Running : MdmEngineState

    /** [detail] is for the screen's "last error" line: never a token, cookie or address. */
    data class Failed(val reason: MdmFailure, val detail: String? = null) : MdmEngineState
}

/**
 * What the app knows about Settings.proxy (the downloads runtime delivers it after registration).
 * [SOCKS5]: a SOCKS5 proxy, which the engine is given and keeps to (it fails rather than connect around it).
 * [SET]: any other proxy, or one that cannot be read: the engine cannot be trusted with it.
 */
enum class MdmProxy { UNKNOWN, NONE, SET, SOCKS5 }

/** Why the engine is held stopped, whatever it could do. */
enum class MdmHold {
    NONE,

    /** The user's setting is off (the default). */
    DISABLED,

    /** The proxy setting has not arrived yet: nothing starts before the route is known (ADR-019). */
    PROXY_UNKNOWN,

    /**
     * A proxy is set in the app that this engine cannot be given (not SOCKS5, or unreadable). It would
     * connect directly, so it stays stopped instead (fail closed, ADR-019).
     */
    PROXY_SET,

    /**
     * A SOCKS5 proxy is set, but it could not be written into the engine's settings (or the engine did not
     * stop for it). The engine stays stopped rather than start with another route (fail closed, ADR-019).
     */
    PROXY_NOT_APPLIED,
}

object MdmPolicy {
    /** [canSet]: the engine's settings can be written (a host without that cannot give it a proxy). */
    fun hold(enabled: Boolean, proxy: MdmProxy, canSet: Boolean = true): MdmHold = when {
        !enabled -> MdmHold.DISABLED
        proxy == MdmProxy.UNKNOWN -> MdmHold.PROXY_UNKNOWN
        proxy == MdmProxy.SET -> MdmHold.PROXY_SET
        proxy == MdmProxy.SOCKS5 && !canSet -> MdmHold.PROXY_SET
        else -> MdmHold.NONE
    }

    fun proxyOfRoute(route: MdmProxyRoute?): MdmProxy = when (route) {
        null -> MdmProxy.UNKNOWN
        MdmProxyRoute.Direct -> MdmProxy.NONE
        is MdmProxyRoute.Socks5 -> MdmProxy.SOCKS5
        is MdmProxyRoute.Unsupported -> MdmProxy.SET
    }

    fun proxyOf(setting: String?): MdmProxy = proxyOfRoute(MdmProxyRoute.of(setting))
}

/** The native side (com.powerfast.mdmengine.MdmNative), as an interface so the state machine runs on the JVM. */
interface MdmNativePort {
    val available: Boolean
    fun start(dataDir: String, downloadsDir: String, cacheDir: String): Int
    fun stop()
}

/** The folders the engine is started with. */
data class MdmFolders(val data: File, val downloads: File, val cache: File)

/**
 * The engine's lifetime as a state machine. [start] and [stop] block (folder work, the native calls, the
 * wait for the socket): call them from a background thread. They are serialised against each other.
 *
 * start: library there? → folders → native start (0 = started or already running) → wait until the engine
 * answers ([isRunning]) or [startTimeoutMs] passes → turn the automation API on once → Running.
 */
class MdmEngineCore(
    private val native: MdmNativePort,
    val folders: MdmFolders,
    private val isRunning: () -> Boolean,
    private val turnApiOn: () -> Unit,
    private val now: () -> Long = System::currentTimeMillis,
    private val sleep: (Long) -> Unit = { Thread.sleep(it) },
    private val startTimeoutMs: Long = 20_000,
    private val probeEveryMs: Long = 150,
    private val stopTimeoutMs: Long = 15_000,
) {
    /** The native start was called in this process: only then can an engine of ours still be saving its list. */
    @Volatile private var startedHere = false
    private val lock = Any()
    private val mutable = MutableStateFlow<MdmEngineState>(MdmEngineState.Stopped)
    val state: StateFlow<MdmEngineState> get() = mutable

    /** Loads the library if it was not tried yet and moves Stopped → NotIncluded when there is none. */
    fun checkIncluded(): Boolean = synchronized(lock) {
        val there = available()
        if (!there) mutable.value = MdmEngineState.NotIncluded
        there
    }

    fun start(): MdmEngineState = synchronized(lock) {
        if (!available()) return set(MdmEngineState.NotIncluded)
        if (mutable.value == MdmEngineState.Running) return MdmEngineState.Running
        val all = listOf(folders.data, folders.downloads, folders.cache)
        val bad = all.firstOrNull { !usable(it) }
        if (bad != null) return set(MdmEngineState.Failed(MdmFailure.FOLDERS, bad.name))
        set(MdmEngineState.Starting)
        val code = try {
            native.start(folders.data.absolutePath, folders.downloads.absolutePath, folders.cache.absolutePath)
        } catch (e: Throwable) {
            // UnsatisfiedLinkError (a library without this entry point) is an Error, not an Exception.
            if (e is VirtualMachineError || e is ThreadDeath) throw e
            return set(MdmEngineState.Failed(MdmFailure.NATIVE, e.javaClass.simpleName))
        }
        if (code != 0) return set(MdmEngineState.Failed(MdmFailure.START_CODE, code.toString()))
        startedHere = true
        val deadline = now() + startTimeoutMs
        while (!answers()) {
            if (now() >= deadline) {
                // Do not leave a half-started engine behind a state that says it is not there.
                runCatching { native.stop() }
                return set(MdmEngineState.Failed(MdmFailure.TIMEOUT, null))
            }
            sleep(probeEveryMs)
        }
        try {
            turnApiOn()
        } catch (e: Exception) {
            runCatching { native.stop() }
            return set(MdmEngineState.Failed(MdmFailure.API, e.message))
        }
        set(MdmEngineState.Running)
    }

    fun stop(): MdmEngineState = synchronized(lock) {
        when (mutable.value) {
            MdmEngineState.NotIncluded -> MdmEngineState.NotIncluded
            MdmEngineState.Stopped -> MdmEngineState.Stopped
            // A failed start may still have left native threads: ask it to stop in every other state.
            else -> {
                runCatching { native.stop() }
                set(MdmEngineState.Stopped)
            }
        }
    }

    /**
     * [stop], then waits until the engine has really ended: it deletes its `ipc.json` as the last thing, after
     * its list is saved (mdm-engine/README.md). True when it has (or never ran in this process), so that its
     * list file can be changed; false when it is still there after [stopTimeoutMs].
     */
    fun stopConfirmed(): Boolean = synchronized(lock) {
        stop()
        if (!startedHere) return true
        val endpoint = File(folders.data, "ipc.json")
        val deadline = now() + stopTimeoutMs
        while (endpoint.exists()) {
            if (now() >= deadline) return false
            sleep(probeEveryMs)
        }
        true
    }

    private fun available(): Boolean = try {
        native.available
    } catch (e: Throwable) {
        if (e is VirtualMachineError || e is ThreadDeath) throw e
        false
    }

    private fun answers(): Boolean = try {
        isRunning()
    } catch (_: Exception) {
        false
    }

    private fun usable(dir: File): Boolean = try {
        (dir.isDirectory || dir.mkdirs()) && dir.isDirectory && dir.canWrite()
    } catch (_: SecurityException) {
        false
    }

    private fun set(s: MdmEngineState): MdmEngineState {
        mutable.value = s
        return s
    }
}
