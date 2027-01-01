package com.powerfast.downloader.r1ac

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.BuildConfig
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloads.r1ac.AutoOpen
import com.powerfast.downloads.r1ac.ConnectionProfile
import com.powerfast.downloads.r1ac.FolderRef
import com.powerfast.downloads.r1ac.Numerals
import com.powerfast.downloads.r1ac.R1acControl
import com.powerfast.downloads.r1ac.R1acFileOps
import com.powerfast.downloads.r1ac.R1acStore
import com.powerfast.downloads.r1ac.SiteProfiles
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.DownloadsApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.ref.WeakReference

/** App-side keys of the Team C preferences (the file is [R1acStore.FILE]). */
object K {
    // appearance (FR-232…FR-236)
    const val INDIVIDUAL = "a.individual"
    const val ACCENT = "a.accent"
    const val TOOLBAR = "a.toolbar"
    const val TOOLBAR_TEXT = "a.toolbarText"
    const val BACKGROUND = "a.background"
    const val COLOURED_ICONS = "a.colouredIcons"
    const val NUMERALS = "a.numerals"
    const val MENU_TORRENTS = "a.menu.torrents"
    const val MENU_BROWSER = "a.menu.browser"
    const val HIDE_SIDE_MENU = "a.hideSideMenu"

    // behaviour (FR-259…FR-262)
    const val EXPERT = "u.expert"
    const val KEEP_SCREEN_ON = "u.keepScreenOn"
    const val EXIT_STOPS = "u.exitStops"
    const val EXIT_ON_DONE = "u.exitOnDone"
    const val AUTO_OPEN = "u.autoOpen"
    const val AUTO_START = "u.autoStart"
    const val ADD_TOP = "u.addTop"
    const val CLEARTEXT = "u.cleartext"
    const val CONN_PROFILES = "u.connProfiles"
    fun profile(type: String, field: String) = "u.prof.$type.$field"

    // widget and tiles (FR-222)
    const val WIDGET_DARK = "w.dark"
    const val WIDGET_ALPHA = "w.alpha"
    const val WIDGET_STATS = "w.stats"
    fun tile(n: Int) = "q.tile$n"

    // confirmations with "don't ask again" (C-0205)
    fun dontAsk(id: String) = "d.$id"

    // markers that are not settings
    const val FIRST_LAUNCH_SEEN = "x.firstLaunchSeen"
}

/** Bumped on every change of the Team C preferences so composables that read them recompose. */
object R1acLive {
    var tick by mutableIntStateOf(0)
        private set
    var numerals by mutableStateOf(Numerals.WESTERN)
        private set

    private var listener: SharedPreferences.OnSharedPreferenceChangeListener? = null

    fun start(context: Context) {
        val p = R1acStore.prefs(context)
        numerals = p.getString(K.NUMERALS, Numerals.WESTERN) ?: Numerals.WESTERN
        R1acNav.firstLaunchPending = !p.getBoolean(K.FIRST_LAUNCH_SEEN, false)
        val l = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            Handler(Looper.getMainLooper()).post {
                tick++
                if (key == null || key == K.NUMERALS) numerals = prefs.getString(K.NUMERALS, Numerals.WESTERN) ?: Numerals.WESTERN
            }
        }
        listener = l // SharedPreferences keeps listeners weakly
        p.registerOnSharedPreferenceChangeListener(l)
    }

    /** Digits in the user's numeral style (C-0238); used by Fmt. */
    fun digits(text: String): String = Numerals.convert(text, numerals)
}

/** One-shot requests from intents, notifications, the tile and menus to the Compose root. */
object R1acNav {
    var openSettings by mutableStateOf(false)
    var exitRequested by mutableStateOf(false)
    var pendingAdd by mutableStateOf<PendingAdd?>(null)
    var batch by mutableStateOf<List<String>?>(null)
    /**
     * Integration R1: the first-launch notice (FR-270) is still to be shown or open. The notification rationale and
     * the Android 8–9 storage request wait until it is closed, so the first-run dialogs come one after the other.
     * Set from the preferences in [R1acLive.start] (no state write during composition).
     */
    var firstLaunchPending by mutableStateOf(false)
}

/** An add request from another app (FR-293): shown in the add sheet, where the user confirms (NFR-SAF-04). */
data class PendingAdd(val url: String, val name: String?, val headers: Map<String, String>, val folder: FolderRef?, val nonce: Long = System.nanoTime())

/** What the add sheet chose besides the :model request: the folder and the per-task cataloguing switch (ADM-0113). */
object R1acAddState {
    var folder by mutableStateOf<FolderRef?>(null)
    var cataloguing by mutableStateOf<Boolean?>(null)
    var saveAsDefault by mutableStateOf(false)
    @Volatile var armed = false

    fun reset() {
        folder = null
        cataloguing = null
        saveAsDefault = false
        armed = true
    }

    fun disarm() { armed = false }
}

/** Team C start-up: the API decorator, exit, connection profiles, auto-open, crash notes and widgets. */
object R1acApp {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val activities = ArrayList<WeakReference<Activity>>()
    @Volatile var resumed = 0
        private set
    lateinit var app: Application
        private set

    fun init(application: Application, api: DownloadsApi): DownloadsApi {
        app = application
        R1acLive.start(application)
        CrashNotes.install(application)
        application.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(a: Activity, b: Bundle?) {
                synchronized(activities) { activities += WeakReference(a) }
                // Android often keeps the process after 'Exit': opening the app again must then resume too.
                if (R1acControl.others != null) scope.launch { runCatching { R1acControl.resumeAfterExit(application) } }
            }
            override fun onActivityDestroyed(a: Activity) { synchronized(activities) { activities.removeAll { it.get() == null || it.get() === a } } }
            override fun onActivityResumed(a: Activity) { resumed++ }
            override fun onActivityPaused(a: Activity) { resumed = (resumed - 1).coerceAtLeast(0) }
            override fun onActivityStarted(a: Activity) {}
            override fun onActivityStopped(a: Activity) {}
            override fun onActivitySaveInstanceState(a: Activity, b: Bundle) {}
        })
        R1acControl.onExit = {
            Handler(Looper.getMainLooper()).post {
                val list = synchronized(activities) { activities.mapNotNull { it.get() } }
                for (a in list) runCatching { a.finishAndRemoveTask() }
            }
        }
        val wrapped = R1acApi(application, api)
        scope.launch { runCatching { watch(application, wrapped) } }
        runCatching { ConnectionProfiles.start(application, wrapped, scope) }
        return wrapped
    }

    fun resumeAfterExit() { scope.launch { runCatching { R1acControl.resumeAfterExit(app) } } }

    /** Completions (auto-open, exit after finishing) and the widget, from the one download list flow. */
    private suspend fun watch(context: Context, api: DownloadsApi) {
        var known: Map<Long, DownloadState>? = null
        var hadActive = false
        var lastWidget = 0L
        api.downloads.collect { list ->
            val prefs = R1acStore.prefs(context)
            val previous = known
            if (previous != null) {
                val done = list.filter { it.state == DownloadState.COMPLETED && previous[it.id] != null && previous[it.id] != DownloadState.COMPLETED }
                if (done.isNotEmpty() && prefs.getBoolean(K.AUTO_OPEN, false) && resumed > 0) {
                    // C-0184: once, only while the app is in front, and only passive file types.
                    done.firstOrNull { AutoOpen.allowed(it.fileName, it.mimeType) }?.let { item -> openCompleted(context, api, item) }
                }
            }
            known = list.associate { it.id to it.state }
            val active = list.count { it.state in ACTIVE }
            if (active > 0) hadActive = true
            if (active == 0 && hadActive) {
                hadActive = false
                if (prefs.getBoolean(K.EXIT_ON_DONE, false)) exitWhenAllDone(context)
            }
            val now = android.os.SystemClock.elapsedRealtime()
            if (now - lastWidget >= 1_000) {
                lastWidget = now
                runCatching { com.powerfast.downloader.r1ac.widget.DownloadsWidget.update(context, list) }
                runCatching { com.powerfast.downloader.r1ac.widget.Tiles.requestUpdate(context) }
            }
        }
    }

    private var exitWait: kotlinx.coroutines.Job? = null

    /** The file downloads are done; torrents, streams and MDM may not be. 'Exit' would stop them, so it waits for them. */
    private fun exitWhenAllDone(context: Context) {
        exitWait?.cancel()
        exitWait = scope.launch {
            while ((R1acControl.others as? com.powerfast.downloader.integration.EngineControl)?.anyDownloading() == true) kotlinx.coroutines.delay(3_000)
            if (AppGraph.api.downloads.first().none { it.state in ACTIVE }) runCatching { R1acControl.exit(context) }
        }
    }

    private suspend fun openCompleted(context: Context, api: DownloadsApi, item: DownloadItem) {
        val target = runCatching { api.openTarget(item.id) }.getOrNull() ?: return
        withContext(Dispatchers.Main) { runCatching { Platform.openFile(context, target, item.mimeType) } }
    }

    val ACTIVE = setOf(
        DownloadState.QUEUED, DownloadState.PROBING, DownloadState.RUNNING, DownloadState.WAITING_NETWORK,
        DownloadState.WAITING_WIFI, DownloadState.RETRYING, DownloadState.VERIFYING,
    )
}

/**
 * Decorates the download service for the Team C rules that act when a download is added: plain-http switch
 * (C-0404), site profile (C-0336), per-download folder and cataloguing (C-0247, ADM-0113), top or bottom of the
 * list (C-0364), and the "queued" notification (C-0151). Everything else goes straight to the service.
 */
class R1acApi(private val context: Context, private val d: DownloadsApi) : DownloadsApi by d {
    override suspend fun add(request: AddRequest): Long {
        val prefs = R1acStore.prefs(context)
        if (!prefs.getBoolean(K.CLEARTEXT, true) && request.url.trim().startsWith("http://", ignoreCase = true)) {
            throw IllegalArgumentException(context.getString(R.string.r1ac_cleartext_blocked))
        }
        var r = request
        val site = SiteProfiles.find(R1acStore.siteProfiles(context), r.url)
        if (site != null) {
            val general = d.settings.first()
            val headers = LinkedHashMap<String, String>()
            site.userAgent?.let { headers["User-Agent"] = it }
            site.referer?.let { headers["Referer"] = it }
            for ((k, v) in r.headers) {
                headers.keys.firstOrNull { it.equals(k, ignoreCase = true) }?.let { headers.remove(it) }
                headers[k] = v
            }
            r = r.copy(
                connections = if (site.connections != null && (r.connections == null || r.connections == general.defaultConnections)) site.connections else r.connections,
                speedLimitBytesPerSecond = r.speedLimitBytesPerSecond ?: site.speedLimitKb?.let { it * 1024 },
                headers = headers,
                startPaused = r.startPaused || site.startPaused == true,
            )
        }
        val id = d.add(r)
        runCatching {
            val fromSheet = R1acAddState.armed
            val folder = (if (fromSheet) R1acAddState.folder else null) ?: site?.folder
            val cataloguing = if (fromSheet) R1acAddState.cataloguing else null
            if (fromSheet) {
                if (R1acAddState.saveAsDefault && R1acAddState.folder != null) Folders2.setDefault(context, d, R1acAddState.folder)
                R1acAddState.disarm()
            }
            if (!r.privateFolder && (folder != null || cataloguing != null)) R1acFileOps.setTaskStorage(context, id, folder, cataloguing)
            if (prefs.getBoolean(K.ADD_TOP, false)) d.move(id, 0)
            if (!r.startPaused) R1acControl.notifyQueued(context, id, if (r.privateFolder) context.getString(R.string.private_notification) else r.fileName ?: r.url.substringAfterLast('/').substringBefore('?').ifBlank { r.url })
        }
        return id
    }
}

/** Default-folder changes also update the label the list shows (Settings.destinationLabel). */
object Folders2 {
    suspend fun setDefault(context: Context, api: DownloadsApi, folder: FolderRef?) {
        R1acStore.setDefaultFolder(context, folder)
        val label = (folder ?: FolderRef.DEFAULT).label
        runCatching { api.updateSettings { it.copy(destinationLabel = label) } }
        if (folder != null) R1acStore.pushRecent(context, folder)
    }
}

/** C-0339: the mobile profile's values apply on cellular and the Wi-Fi profile's on Wi-Fi, without restarting tasks. */
object ConnectionProfiles {
    const val WIFI = "wifi"
    const val MOBILE = "mobile"
    @Volatile private var applied: String? = null

    fun read(context: Context, type: String): ConnectionProfile {
        val p = R1acStore.prefs(context)
        val d = if (type == MOBILE) ConnectionProfile(maxParallel = 2, connections = 4, speedLimitKb = 0) else ConnectionProfile()
        return ConnectionProfile(
            maxParallel = p.getInt(K.profile(type, "parallel"), d.maxParallel).coerceIn(1, 10),
            connections = p.getInt(K.profile(type, "connections"), d.connections).coerceIn(1, 16),
            speedLimitKb = p.getInt(K.profile(type, "limitKb"), d.speedLimitKb.toInt()).toLong().coerceAtLeast(0),
        )
    }

    fun start(context: Context, api: DownloadsApi, scope: CoroutineScope) {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return
        cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                val type = if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) MOBILE else WIFI
                scope.launch { apply(context, api, type, force = false) }
            }
        })
    }

    suspend fun apply(context: Context, api: DownloadsApi, type: String, force: Boolean) {
        if (!R1acStore.prefs(context).getBoolean(K.CONN_PROFILES, false)) {
            applied = null
            return
        }
        if (!force && applied == type) return
        applied = type
        val p = read(context, type)
        runCatching {
            api.updateSettings {
                it.copy(maxParallelDownloads = p.maxParallel, defaultConnections = p.connections, globalSpeedLimitBytesPerSecond = p.speedLimitKb.takeIf { kb -> kb > 0 }?.times(1024))
            }
        }
    }

    /** After the user edited a profile: apply it again if it is the active one. */
    suspend fun reapply(context: Context, api: DownloadsApi) {
        val type = applied ?: currentType(context)
        apply(context, api, type, force = true)
    }

    fun currentType(context: Context): String {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return WIFI
        val caps = runCatching { cm.getNetworkCapabilities(cm.activeNetwork) }.getOrNull()
        return if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true) MOBILE else WIFI
    }
}

/**
 * C-0435: when the app closes unexpectedly, a short note (time, version, device, stack trace; links and
 * credentials redacted) is kept in app storage. The next start offers to share it; nothing is sent by the app.
 */
object CrashNotes {
    private const val FILE = "r1ac_last_crash.txt"

    fun file(context: Context): File = File(context.filesDir, FILE)

    fun install(context: Context) {
        val app = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { file(app).writeText(describe(error, thread.name, System.currentTimeMillis())) }
            if (previous != null) previous.uncaughtException(thread, error) else android.os.Process.killProcess(android.os.Process.myPid())
        }
    }

    fun describe(error: Throwable, thread: String, now: Long): String {
        val sb = StringBuilder()
        sb.append("PowerFast Downloader ").append(BuildConfig.VERSION_NAME).append('\n')
        sb.append("time=").append(now).append(" thread=").append(thread).append('\n')
        sb.append("android=").append(android.os.Build.VERSION.SDK_INT).append(" device=").append(android.os.Build.MANUFACTURER).append(' ').append(android.os.Build.MODEL).append('\n')
        var e: Throwable? = error
        var depth = 0
        while (e != null && depth < 4) {
            sb.append(if (depth == 0) "" else "Caused by: ").append(e.javaClass.name).append(": ")
                .append(com.powerfast.core.util.Redactor.redact(e.message)).append('\n')
            for (frame in e.stackTrace.take(40)) sb.append("  at ").append(frame.toString()).append('\n')
            e = e.cause
            depth++
        }
        return sb.toString().take(20_000)
    }

    fun pending(context: Context): String? = runCatching { file(context).takeIf { it.isFile }?.readText() }.getOrNull()?.takeIf { it.isNotBlank() }

    fun clear(context: Context) { runCatching { file(context).delete() } }
}
