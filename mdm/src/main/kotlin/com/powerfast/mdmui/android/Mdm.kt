package com.powerfast.mdmui.android

import android.content.Context
import android.content.SharedPreferences
import com.powerfast.mdm.MdmClient
import com.powerfast.mdm.MdmDownloads
import com.powerfast.mdmengine.MdmNative
import com.powerfast.mdmui.MdmEngineCore
import com.powerfast.mdmui.MdmEngineHost
import com.powerfast.mdmui.MdmFolders
import com.powerfast.mdmui.MdmNativePort
import com.powerfast.mdmui.MdmPageGate
import com.powerfast.mdmui.MdmPageVerdict
import com.powerfast.mdmui.MdmPolicy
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

    @Volatile private var instance: MdmEngineHost? = null
    private var prefs: SharedPreferences? = null
    private val enabledState = MutableStateFlow(false)

    /** Null until [init] (and always in the ":browser" process). */
    val host: MdmEngineHost? get() = instance

    val enabled: StateFlow<Boolean> get() = enabledState

    /**
     * The app's classification of an address before it goes to the engine; set by :app. Until then nothing is
     * classified, so a video look-up is refused (see [com.powerfast.mdmui.MdmGate]).
     */
    @Volatile var pageGate: MdmPageGate = MdmPageGate { MdmPageVerdict.Unknown("no gate") }

    /** [settings]: the SharedPreferences the app keeps its other settings in. */
    @Synchronized
    fun init(context: Context, settings: SharedPreferences): MdmEngineHost {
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
        val host = MdmEngineHost(core, MdmDownloads(client), CoroutineScope(SupervisorJob() + Dispatchers.Default))
        prefs = settings
        instance = host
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

    /** Settings.proxy of the app, from the downloads runtime (at registration and on every change). */
    fun onProxy(proxy: String?) {
        instance?.setProxy(MdmPolicy.proxyOf(proxy))
    }

    /**
     * Data: files/mdm-data. Cache: cache/mdm. Downloads: the app's own external folder Download/PowerFast-MDM
     * (needs no permission on any Android version; removed with the app), or files/mdm-downloads when the
     * device has no external storage mounted. The engine writes with plain file paths, so the app's MediaStore
     * publisher (public Download/PowerFast) cannot be its destination.
     */
    fun folders(context: Context): MdmFolders {
        val external = runCatching { context.getExternalFilesDir(null) }.getOrNull()
        val downloads = if (external != null) File(external, "Download/PowerFast-MDM") else File(context.filesDir, "mdm-downloads")
        return MdmFolders(data = File(context.filesDir, "mdm-data"), downloads = downloads, cache = File(context.cacheDir, "mdm"))
    }
}
