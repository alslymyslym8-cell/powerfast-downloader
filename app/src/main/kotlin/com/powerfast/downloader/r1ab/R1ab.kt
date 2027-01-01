package com.powerfast.downloader.r1ab

import android.app.Activity
import android.app.Application
import android.app.DownloadManager
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import com.powerfast.core.r1ab.AdmIntentList
import com.powerfast.core.r1ab.FolderNames
import com.powerfast.core.r1ab.LinkLines
import com.powerfast.core.r1ab.SafeOpen
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.MainActivity
import com.powerfast.downloader.R
import com.powerfast.downloads.Downloads
import com.powerfast.model.AddRequest
import com.powerfast.model.CompletionAction
import com.powerfast.model.CompletionEvent
import com.powerfast.model.DownloadsExtrasApi
import com.powerfast.model.DuplicateLinkException
import com.powerfast.model.EngineOptions
import java.util.Collections
import java.util.WeakHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** What an incoming intent asks to add (B-0001/B-0002 shares, A-0506 intent API, A-0208 link-list files). */
data class CapturePayload(
    val entries: List<AdmIntentList.Entry> = emptyList(),
    val magnets: List<String> = emptyList(),
    /** Text files to read through the content resolver (no storage permission needed). */
    val files: List<Uri> = emptyList(),
    val folder: String? = null,
    val headers: Map<String, String> = emptyMap(),
) {
    val isEmpty: Boolean get() = entries.isEmpty() && magnets.isEmpty() && files.isEmpty()

    /** Needs the batch screen: several links, a file, names, a folder or headers. */
    val isRich: Boolean
        get() = entries.size + magnets.size > 1 || files.isNotEmpty() || folder != null || headers.isNotEmpty() || entries.any { it.fileName != null }
}

/** Team-B glue in the main process: options, capture rules, completion actions, link-handler switch. */
object R1ab {
    const val EXTRA_ROUTE = "r1ab_route"
    const val EXTRA_ID = "r1ab_id"
    const val EXTRA_TEXT = "r1ab_text"
    const val EXTRA_PAGE = "r1ab_page"
    const val EXTRA_HELP_TOPIC = "r1ab_help_topic"
    /** Set on intents the app sends to itself for a clipboard offer: never quick-added. */
    const val EXTRA_NO_QUICK = "r1ab_no_quick"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_BATCH = "batch"
    const val ROUTE_TOOLS = "tools"
    const val ROUTE_HELP = "help"
    const val ROUTE_FORENSICS = "forensics"
    const val ROUTE_SMART = "smart"
    const val ROUTE_LOOKS = "looks"
    const val ROUTE_NEARBY = "nearby"
    const val ROUTE_LAB = "lab"
    const val ROUTE_IDEAS = "ideas"
    const val ROUTE_HOME_PHONE = "homePhone"
    private const val LINK_HANDLER_ALIAS = "com.powerfast.downloader.LinkHandler"

    @Volatile private var app: Application? = null
    private val activities: MutableSet<Activity> = Collections.newSetFromMap(WeakHashMap())
    private var resumedCount = 0
    private var lastClipOffered: String? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    fun extras(context: Context): DownloadsExtrasApi = Downloads.extras(context.applicationContext)

    fun options(context: Context): EngineOptions = extras(context).options.value

    /** Main process only, once, from Application.onCreate. */
    fun init(application: Application) {
        if (app != null) return
        app = application
        val api = extras(application)
        application.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) { activities += activity }
            override fun onActivityDestroyed(activity: Activity) { activities -= activity }
            override fun onActivityResumed(activity: Activity) {
                resumedCount++
                if (activity is MainActivity) offerClipboard(activity)
            }
            override fun onActivityPaused(activity: Activity) { resumedCount = (resumedCount - 1).coerceAtLeast(0) }
            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
        })
        // D-118: the digit style is Team C's Appearance setting only. A team-B "١٢٣" choice made before is carried over
        // once into it (when Team C's setting was never set), then team B's option is reset.
        scope.launch {
            // Waits until the stored options say "arabic" (never, for most users); StateFlow may start with defaults.
            api.options.map { it.numerals }.first { it == "arabic" }
            run {
                val p = com.powerfast.downloads.r1ac.R1acStore.prefs(application)
                if (!p.contains(com.powerfast.downloader.r1ac.K.NUMERALS)) {
                    p.edit().putString(com.powerfast.downloader.r1ac.K.NUMERALS, com.powerfast.downloads.r1ac.Numerals.ARABIC_INDIC).apply()
                }
                runCatching { api.updateOptions { it.copy(numerals = "latin") } }
            }
        }
        // D-118: team B's "catalogue by type" switch is carried over once into Team C's cataloguing, then reset.
        scope.launch {
            api.options.map { it.catalogByType }.first { it }
            val p = com.powerfast.downloads.r1ac.R1acStore.prefs(application)
            if (!p.contains(com.powerfast.downloads.r1ac.R1acStore.K_CATALOGUING)) {
                p.edit().putBoolean(com.powerfast.downloads.r1ac.R1acStore.K_CATALOGUING, true).apply()
            }
            runCatching { api.updateOptions { it.copy(catalogByType = false) } }
        }
        scope.launch { api.completions.collect { e -> runCatching { onCompletion(application, e) } } }
        scope.launch { api.scheduledStops.collect { if (api.options.value.closeAfterScheduledStop) exitApp() } }
        scope.launch {
            api.options.map { it.linkHandlerEnabled }.distinctUntilChanged().collect { on -> runCatching { applyLinkHandler(application, on) } }
        }
    }

    // ---- intents to the team-B screens ----

    fun screenIntent(context: Context, route: String): Intent =
        Intent(context, R1abActivity::class.java).putExtra(EXTRA_ROUTE, route)

    fun toolsIntent(context: Context, id: Long): Intent = screenIntent(context, ROUTE_TOOLS).putExtra(EXTRA_ID, id)

    fun batchIntent(context: Context, text: String? = null, pageUrl: String? = null): Intent =
        screenIntent(context, ROUTE_BATCH).putExtra(EXTRA_TEXT, text).putExtra(EXTRA_PAGE, pageUrl)

    fun helpIntent(context: Context, topic: String? = null): Intent = screenIntent(context, ROUTE_HELP).putExtra(EXTRA_HELP_TOPIC, topic)

    fun open(context: Context, intent: Intent) {
        runCatching { context.startActivity(if (context is Activity) intent else intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    /** B-0022 / B-0098 / A-0142: opens a page in the built-in browser (http/https only). */
    fun openInBrowser(context: Context, url: String) {
        if (!LinkLines.validHttp(url)) return
        runCatching {
            context.startActivity(com.powerfast.browser.BrowserDeps.openIntent(context, url).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { toast(context, context.getString(R.string.r1ab_browser_failed)) }
    }

    fun toast(context: Context, text: String) = Toast.makeText(context, text, Toast.LENGTH_LONG).show()

    // ---- capture (B1) ----

    /** Everything an intent asks to add, or null when it carries nothing for the download engine. */
    fun parse(intent: Intent?): CapturePayload? {
        intent ?: return null
        val entries = ArrayList<AdmIntentList.Entry>()
        val magnets = ArrayList<String>()
        val files = ArrayList<Uri>()
        fun text(t: CharSequence?) {
            if (t.isNullOrBlank()) return
            for (line in LinkLines.parse(t.toString())) {
                when (line.kind) {
                    LinkLines.Kind.HTTP -> LinkLines.allUrls(line.text).forEach { entries += AdmIntentList.Entry(it, null) }
                    LinkLines.Kind.MAGNET -> line.url?.let { magnets += it }
                    LinkLines.Kind.INVALID -> Unit
                }
            }
        }
        fun file(u: Uri?) {
            val scheme = u?.scheme?.lowercase() ?: return
            if (scheme == "content" || scheme == "file") files += u
        }
        // A-0506: ADM-compatible list ("<line>" between links, "<info>" before a name).
        entries += AdmIntentList.parse(runCatching { intent.getStringExtra(AdmIntentList.EXTRA_LIST) }.getOrNull())
        when (intent.action) {
            Intent.ACTION_SEND -> {
                text(intent.getCharSequenceExtra(Intent.EXTRA_TEXT))
                @Suppress("DEPRECATION")
                file(runCatching { intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM) }.getOrNull())
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                runCatching { intent.getCharSequenceArrayListExtra(Intent.EXTRA_TEXT) }.getOrNull()?.forEach { text(it) }
                if (entries.isEmpty() && magnets.isEmpty()) text(runCatching { intent.getCharSequenceExtra(Intent.EXTRA_TEXT) }.getOrNull())
                @Suppress("DEPRECATION")
                runCatching { intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM) }.getOrNull()?.forEach { file(it) }
            }
            Intent.ACTION_VIEW, com.powerfast.downloader.capture.Capture.ACTION_ADD -> {
                val data = intent.data
                when (data?.scheme?.lowercase()) {
                    "http", "https" -> if (entries.none { it.url == data.toString() }) entries += AdmIntentList.Entry(data.toString(), null)
                    "content", "file" -> file(data)
                    else -> Unit
                }
                text(runCatching { intent.getCharSequenceExtra(Intent.EXTRA_TEXT) }.getOrNull())
            }
            else -> return null
        }
        var list = entries.distinctBy { it.url to it.fileName }
        val name = runCatching { intent.getStringExtra(AdmIntentList.EXTRA_FILENAME) }.getOrNull()?.takeIf { it.isNotBlank() }
        if (name != null && list.size == 1 && list[0].fileName == null) list = listOf(list[0].copy(fileName = name))
        val headers = LinkedHashMap<String, String>()
        runCatching { intent.getBundleExtra(AdmIntentList.EXTRA_HEADERS) }.getOrNull()?.let { b ->
            for (k in b.keySet()) {
                val v = runCatching { b.getString(k) }.getOrNull() ?: continue
                if (com.powerfast.core.r1ab.HeaderLines.validName(k) && v.none { it == '\r' || it == '\n' }) headers[k] = v
            }
        }
        val folder = runCatching { intent.getStringExtra(AdmIntentList.EXTRA_PATH) }.getOrNull()?.let { folderFromPath(it) }
        val payload = CapturePayload(list, magnets.distinct(), files.distinct(), folder, headers)
        return if (payload.isEmpty) null else payload
    }

    /** An absolute ADM-style path becomes a sub-folder of Download/PowerFast (the app never writes elsewhere). */
    fun folderFromPath(path: String): String? {
        val p = path.replace('\\', '/').trimEnd('/')
        val marker = "/Download/PowerFast/"
        val sub = if (p.contains(marker)) p.substringAfter(marker) else p.substringAfterLast('/')
        return FolderNames.clean(sub).takeIf { it.isNotEmpty() && !it.equals("Download", true) && !it.equals("PowerFast", true) }
    }

    /**
     * Called by MainActivity before its own capture. True = handled here: a rich request opens the batch screen
     * (the user sees and confirms the add, NFR-SAF-04); a single link is added at once when quick auto-add is on.
     */
    fun intercept(activity: Activity, intent: Intent?): Boolean {
        intent ?: return false
        if (intent.getBooleanExtra(EXTRA_NO_QUICK, false)) return false
        if (intent.action != Intent.ACTION_SEND && intent.action != Intent.ACTION_VIEW && intent.action != com.powerfast.downloader.capture.Capture.ACTION_ADD) return false
        val payload = parse(intent) ?: return false
        if (payload.isRich) {
            // Torrent files and single magnets keep their own path (IncomingCapture).
            if (payload.entries.isEmpty() && payload.magnets.size <= 1 && payload.files.all { (it.path ?: "").lowercase().endsWith(".torrent") || intent.type == "application/x-bittorrent" }) return false
            val forward = Intent(intent).setClass(activity, R1abActivity::class.java).putExtra(EXTRA_ROUTE, ROUTE_BATCH)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            forward.setPackage(null)
            runCatching { activity.startActivity(forward) }
            return true
        }
        val o = options(activity)
        val single = payload.entries.singleOrNull() ?: return false
        if (!(o.quickAdd || o.autoAddIntercepted) || intent.action == com.powerfast.downloader.capture.Capture.ACTION_ADD) return false
        if (com.powerfast.downloader.integration.StreamHandoff.isManifest(single.url, null)) return false
        quickAdd(activity.applicationContext, single.url)
        return true
    }

    /** B-0067: adds with the default settings, no editor; the result is shown (and announced by TalkBack) as a toast. */
    fun quickAdd(context: Context, url: String) {
        scope.launch {
            val result = runCatching { extras(context).add(AddRequest(url = url), com.powerfast.model.TaskOptions()) }
            val e = result.exceptionOrNull()
            toast(
                context,
                when {
                    e == null -> context.getString(R.string.r1ab_quick_added, url.substringBefore('?').substringAfterLast('/').ifBlank { url })
                    e is DuplicateLinkException -> context.getString(R.string.r1ab_quick_duplicate)
                    else -> context.getString(R.string.add_failed, e.message ?: e.javaClass.simpleName)
                },
            )
        }
    }

    /**
     * B-0029 in the platform-compliant form: Android 10+ lets an app read the clipboard only while it has focus, so
     * a newly copied link is offered when the app comes to the front (never read in the background).
     */
    private fun offerClipboard(activity: Activity) {
        val o = options(activity)
        if (!o.clipboardWatch) return
        val view = activity.window?.decorView ?: return
        view.postDelayed({
            if (activity.isFinishing || !activity.hasWindowFocus()) return@postDelayed
            val url = runCatching {
                val cm = activity.getSystemService(ClipboardManager::class.java)
                val clip = cm?.primaryClip
                if (clip == null || clip.itemCount == 0) null else clip.getItemAt(0).coerceToText(activity)?.let { LinkLines.allUrls(it).firstOrNull() }
            }.getOrNull() ?: return@postDelayed
            if (url == lastClipOffered) return@postDelayed
            lastClipOffered = url
            scope.launch {
                val known = runCatching { AppGraphBridge.hasUrl(url) }.getOrDefault(false)
                if (known || activity.isFinishing) return@launch
                runCatching {
                    activity.startActivity(
                        Intent(activity, MainActivity::class.java).setAction(Intent.ACTION_VIEW).setData(Uri.parse(url)).putExtra(EXTRA_NO_QUICK, true),
                    )
                }
            }
        }, 400)
    }

    // ---- link handler switch (B-0015) ----

    private fun applyLinkHandler(context: Context, enabled: Boolean) {
        val pm = context.packageManager
        val component = ComponentName(context.packageName, LINK_HANDLER_ALIAS)
        val wanted = if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        val current = pm.getComponentEnabledSetting(component)
        val isOn = current != PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        if (isOn != enabled) pm.setComponentEnabledSetting(component, wanted, PackageManager.DONT_KILL_APP)
    }

    // ---- completion actions (B-0640, B-0642, B-0653, B-0654) ----

    private fun onCompletion(context: Context, e: CompletionEvent) {
        val o = options(context)
        if (o.soundOnComplete) {
            runCatching { RingtoneManager.getRingtone(context, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))?.play() }
        }
        // Android allows starting a screen only while the app is in front; otherwise the completion notification stays.
        if (resumedCount > 0) {
            when (e.action) {
                CompletionAction.OPEN_FILE -> if (e.uri != null && SafeOpen.autoOpenAllowed(e.fileName, e.mimeType)) openFile(context, e.uri!!, e.mimeType)
                CompletionAction.OPEN_FOLDER -> openDownloadsFolder(context)
                else -> Unit
            }
        }
        if (o.exitWhenAllDone && e.queueEmpty) exitApp()
    }

    /** Opens a finished file in a viewer. Never used for files that can run code (see [SafeOpen]). */
    fun openFile(context: Context, uri: String, mime: String?) {
        if (!uri.startsWith("content://")) return
        val view = Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uri), mime ?: "*/*")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(view) }.onFailure { toast(context, context.getString(R.string.no_app_to_open)) }
    }

    fun openDownloadsFolder(context: Context) {
        runCatching { context.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { toast(context, context.getString(R.string.no_app_to_open)) }
    }

    /**
     * B-0587: hands a finished APK to the system installer. The system asks the user to confirm; nothing installs
     * silently. Without "install unknown apps" for this app the system shows its own screen to grant it.
     */
    fun installApk(context: Context, uri: String): Boolean {
        if (!uri.startsWith("content://")) return false
        val install = Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uri), "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(install) }.isSuccess
    }

    fun canInstallPackages(context: Context): Boolean = runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)

    fun openInstallPermission(context: Context) {
        runCatching {
            context.startActivity(
                Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    /** B-0642 / ADM-0303: closes the app's screens; the download service has already ended (no work is left). */
    fun exitApp() {
        for (a in activities.toList()) runCatching { a.finishAndRemoveTask() }
    }
}

/** Reads the download list for capture decisions without tying this file to a ViewModel. */
internal object AppGraphBridge {
    suspend fun hasUrl(url: String): Boolean {
        val list = kotlinx.coroutines.withTimeoutOrNull(2_000) { AppGraph.api.downloads.first() } ?: return false
        return list.any { it.url == url }
    }
}
