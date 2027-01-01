package com.powerfast.mdmui.android

import android.content.Context
import android.content.SharedPreferences
import com.powerfast.mdm.MdmClient
import com.powerfast.mdm.MdmDownloads
import com.powerfast.mdm.MdmEngineSettings
import com.powerfast.mdm.MdmProxyRoute
import com.powerfast.mdm.MdmSettingsFile
import com.powerfast.mdmengine.MdmNative
import com.powerfast.mdmui.MdmEngineCore
import com.powerfast.mdmui.MdmEngineHost
import com.powerfast.mdmui.MdmExports
import com.powerfast.mdmui.MdmFolders
import com.powerfast.mdmui.MdmNativePort
import com.powerfast.mdmui.MdmNetworkGate
import com.powerfast.mdmui.MdmPageGate
import com.powerfast.mdmui.MdmPageVerdict
import com.powerfast.mdmui.MdmPublicFolder
import com.powerfast.mdmui.MdmSettingsPort
import com.powerfast.mdmui.MdmWanted
import com.powerfast.model.NetworkRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

/**
 * The MDM engine of the main process: one [MdmEngineHost], its folders and the user's on/off setting.
 * [init] is called once from the application (main process only); it starts nothing while the setting is off.
 */
object Mdm {
    /** Boolean in the app's settings file; absent = off. */
    const val KEY_ENABLED = "mdm.enabled"

    /** Boolean: the engine's remote control (pairing, Send to device) listens on the local network; absent = off. */
    const val KEY_REMOTE = "mdm.remote"

    @Volatile private var instance: MdmEngineHost? = null
    private var prefs: SharedPreferences? = null
    private val enabledState = MutableStateFlow(false)

    /** Null until [init] (and always in the ":browser" process). */
    val host: MdmEngineHost? get() = instance

    val enabled: StateFlow<Boolean> get() = enabledState

    private val remoteState = MutableStateFlow(false)

    /** The Devices tab's switch (the user's wish; the engine leaves it off while a proxy is set). */
    val remoteControl: StateFlow<Boolean> get() = remoteState

    /**
     * The app's classification of an address before it goes to the engine; set by :app. Until then nothing is
     * classified, so a video look-up is refused (see [com.powerfast.mdmui.MdmGate]).
     */
    @Volatile var pageGate: MdmPageGate = MdmPageGate { MdmPageVerdict.Unknown("no gate") }

    @Volatile private var exportsInstance: MdmExports? = null

    /** Finished downloads in the public folder; null until [init], or when the app gave no folder. */
    val exports: MdmExports? get() = exportsInstance

    /** Opens a public copy in another app; set by :app. */
    @Volatile var opener: ((Context, String) -> Unit)? = null

    /** [settings]: the SharedPreferences the app keeps its other settings in. [public]: where finished downloads go. */
    @Synchronized
    fun init(context: Context, settings: SharedPreferences, public: MdmPublicFolder? = null): MdmEngineHost {
        instance?.let { return it }
        val app = context.applicationContext
        val folders = folders(app)
        val client = MdmClient(folders.data)
        val core = MdmEngineCore(
            native = object : MdmNativePort {
                override val available: Boolean get() = MdmNative.available
                override fun start(dataDir: String, downloadsDir: String, cacheDir: String): Int = MdmNative.start(dataDir, downloadsDir, cacheDir)
                override fun stop() = MdmNative.stop()
            },
            folders = folders,
            isRunning = client::isRunning,
            turnApiOn = client::turnApiOn,
        )
        val exports = public?.let { target ->
            val list = app.getSharedPreferences("pf_mdm_exports", Context.MODE_PRIVATE)
            MdmExports(
                folders.downloads, target,
                load = { list.getString("list", null) },
                save = { list.edit().putString("list", it).commit() },
                // Send to device hands over the engine's own file.
                keepOriginals = { remoteState.value },
            ).also { it.start(CoroutineScope(SupervisorJob() + Dispatchers.IO)) }
        }
        exportsInstance = exports
        val file = MdmSettingsFile(folders.data)
        val host = MdmEngineHost(
            core,
            MdmDownloads(client),
            CoroutineScope(SupervisorJob() + Dispatchers.Default),
            settings = object : MdmSettingsPort {
                override fun isApplied(settings: MdmEngineSettings): Boolean = file.isApplied(settings)
                override fun apply(settings: MdmEngineSettings) = file.apply(settings)
            },
            gate = MdmNetworkGate(File(folders.data, "powerfast-network-hold.txt")),
            onList = { exports?.onList(it) },
        )
        prefs = settings
        instance = host
        val remote = settings.getBoolean(KEY_REMOTE, false)
        remoteState.value = remote
        host.setRemoteControl(remote)
        val on = settings.getBoolean(KEY_ENABLED, false)
        enabledState.value = on
        // Off (the default): nothing is loaded and nothing starts. On: the start waits for the proxy setting.
        if (on) host.setEnabled(true)
        return host
    }

    fun setEnabled(on: Boolean) {
        prefs?.edit()?.putBoolean(KEY_ENABLED, on)?.apply()
        enabledState.value = on
        instance?.setEnabled(on)
    }

    /**
     * Pairing and Send to device: the engine's remote control, which listens on the local network. Off by
     * default; the engine is restarted to take the change.
     */
    fun setRemoteControl(on: Boolean) {
        prefs?.edit()?.putBoolean(KEY_REMOTE, on)?.apply()
        remoteState.value = on
        instance?.setRemoteControl(on)
    }

    /**
     * Settings.proxy of the app, from the downloads runtime (at registration and on every change). A SOCKS5
     * proxy becomes the engine's own; any other kind holds the engine stopped. Never logged.
     */
    fun onProxy(proxy: String?) {
        instance?.setProxyRoute(MdmProxyRoute.of(proxy))
    }

    /** Settings.globalSpeedLimitBytesPerSecond of the app: one limit for all the engine's downloads together. */
    fun onSpeedLimit(bytesPerSecond: Long?) {
        instance?.setSpeedLimit(bytesPerSecond)
    }

    /** Settings.networkRule of the app and whether the app's network monitor says the current network satisfies it. */
    fun onNetwork(rule: NetworkRule, satisfied: Boolean) {
        instance?.setNetworkAllowed(MdmWanted.networkAllowed(rule, satisfied))
    }

    /**
     * Data: files/mdm-data. Cache: cache/mdm. Downloads: the app's own external folder Download/PowerFast-MDM
     * (needs no permission on any Android version; removed with the app, so [MdmExports] moves each finished
     * download to the public Download/PowerFast), or files/mdm-downloads when the
     * device has no external storage mounted. The engine writes with plain file paths, so the app's MediaStore
     * publisher (public Download/PowerFast) cannot be its destination.
     */
    fun folders(context: Context): MdmFolders {
        val external = runCatching { context.getExternalFilesDir(null) }.getOrNull()
        val downloads = if (external != null) File(external, "Download/PowerFast-MDM") else File(context.filesDir, "mdm-downloads")
        return MdmFolders(data = File(context.filesDir, "mdm-data"), downloads = downloads, cache = File(context.cacheDir, "mdm"))
    }
}
