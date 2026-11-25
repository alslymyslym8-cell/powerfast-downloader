package com.powerfast.downloader.r2b

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.ConnectivityManager
import com.powerfast.downloader.AppGraph
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.parity.category.CategoryRules
import com.powerfast.parity.capture.CaptureRule
import com.powerfast.parity.capture.CaptureRules
import com.powerfast.parity.capture.SavedLinks
import com.powerfast.parity.capture.SiteOptOut
import com.powerfast.parity.listing.Entry
import com.powerfast.parity.listing.HistoryCleanup
import com.powerfast.parity.naming.NameTemplate
import com.powerfast.parity.notify.NotifyPrefs
import com.powerfast.parity.schedule.ScheduledAction
import com.powerfast.parity.schedule.Scheduler
import com.powerfast.parity.stats.TransferStats
import com.powerfast.parity.tools.SpeedModes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.ZoneId

/**
 * Team R2b (R2 Android-market parity) settings that live in :app: one SharedPreferences file of small text
 * values. The rules themselves are in :parity (pure JVM, tested there). No secrets are stored here.
 */
class R2bStore(context: Context) {
    private val p: SharedPreferences = context.applicationContext.getSharedPreferences("pf_r2b", Context.MODE_PRIVATE)

    private fun text(key: String): String? = p.getString(key, null)
    private fun put(key: String, value: String?) = p.edit().putString(key, value).apply()
    private fun flag(key: String, def: Boolean) = p.getBoolean(key, def)
    private fun put(key: String, value: Boolean) = p.edit().putBoolean(key, value).apply()

    var nameTemplate: String
        get() = text("nameTemplate") ?: NameTemplate.DEFAULT
        set(v) = put("nameTemplate", v)
    var folderTemplate: String
        get() = text("folderTemplate") ?: ""
        set(v) = put("folderTemplate", v)
    var asciiNames: Boolean
        get() = flag("asciiNames", false)
        set(v) = put("asciiNames", v)
    var useCategoryFolder: Boolean
        get() = flag("useCategoryFolder", true)
        set(v) = put("useCategoryFolder", v)
    var categories: CategoryRules
        get() = text("categories")?.let { CategoryRules.decode(it, useCategoryFolder) } ?: CategoryRules(CategoryRules.defaults, useCategoryFolder)
        set(v) = put("categories", v.encode())
    var notify: NotifyPrefs
        get() = NotifyPrefs.decode(text("notify"))
        set(v) = put("notify", v.encode())
    var speedModes: SpeedModes
        get() = SpeedModes.decode(text("speedModes"))
        set(v) = put("speedModes", v.encode())
    var scheduleText: String
        get() = text("schedule") ?: ""
        set(v) = put("schedule", v)
    var scheduleDisabled: Boolean
        get() = flag("scheduleDisabled", false)
        set(v) = put("scheduleDisabled", v)
    val scheduler: Scheduler get() = Scheduler.decode(scheduleText, scheduleDisabled)
    var scheduleLastCheck: Long
        get() = p.getLong("scheduleLastCheck", 0)
        set(v) = p.edit().putLong("scheduleLastCheck", v).apply()
    var stats: TransferStats
        get() = TransferStats.decode(text("stats"))
        set(v) = put("stats", v.encode())
    var captureExtensions: String
        get() = text("captureExtensions") ?: CaptureRules.defaultExtensions.joinToString(" ")
        set(v) = put("captureExtensions", v)
    var captureRegexRules: String   // one "name<TAB>regex" per line
        get() = text("captureRules") ?: ""
        set(v) = put("captureRules", v)
    val captureRules: CaptureRules
        get() = CaptureRules(captureExtensions.split(' ', ',', '\n'), captureRegexRules.lines().mapNotNull { l ->
            val i = l.indexOf('\t'); if (i <= 0) null else CaptureRule(l.substring(0, i), l.substring(i + 1))
        })
    var optOut: SiteOptOut
        get() = SiteOptOut.decode(text("optOut") ?: "")
        set(v) = put("optOut", v.encode())
    var savedLinks: SavedLinks
        get() = SavedLinks.decode(text("savedLinks") ?: "")
        set(v) = put("savedLinks", v.encode())
    /** B-0644 / C-0309: remove finished entries from the list after this many minutes; -1 = never. */
    var autoRemoveMinutes: Int
        get() = p.getInt("autoRemoveMinutes", -1)
        set(v) = p.edit().putInt("autoRemoveMinutes", v).apply()
    /** ODM-1351: opt-in state broadcasts for automation apps. */
    var stateBroadcasts: Boolean
        get() = flag("stateBroadcasts", false)
        set(v) = put("stateBroadcasts", v)
    var showHiddenFiles: Boolean
        get() = flag("showHiddenFiles", false)
        set(v) = put("showHiddenFiles", v)
    var lastBackupMillis: Long
        get() = p.getLong("lastBackup", 0)
        set(v) = p.edit().putLong("lastBackup", v).apply()

    /** Sections for a backup (C-0346): everything in this store that is not a counter. */
    fun exportSection(id: String): String? = when (id) {
        "categories" -> categories.encode()
        "naming" -> listOf(nameTemplate, folderTemplate, if (asciiNames) "1" else "0", if (useCategoryFolder) "1" else "0").joinToString("\n")
        "capture" -> captureExtensions + "\n--rules--\n" + captureRegexRules + "\n--optout--\n" + optOut.encode()
        "notifications" -> notify.encode()
        "schedule" -> scheduleText
        "saved_links" -> savedLinks.encode()
        else -> null
    }

    fun importSection(id: String, text: String) {
        when (id) {
            "categories" -> categories = CategoryRules.decode(text, useCategoryFolder)
            "naming" -> text.split('\n').let { l -> nameTemplate = l.getOrElse(0) { NameTemplate.DEFAULT }; folderTemplate = l.getOrElse(1) { "" }; asciiNames = l.getOrNull(2) == "1"; useCategoryFolder = l.getOrNull(3) != "0" }
            "capture" -> {
                captureExtensions = text.substringBefore("\n--rules--\n")
                captureRegexRules = text.substringAfter("\n--rules--\n", "").substringBefore("\n--optout--\n")
                optOut = SiteOptOut.decode(text.substringAfter("\n--optout--\n", ""))
            }
            "notifications" -> notify = NotifyPrefs.decode(text)
            "schedule" -> scheduleText = Scheduler.decode(text).encode()
            "saved_links" -> savedLinks = SavedLinks.decode(text)
        }
    }
}

fun DownloadItem.toEntry(): Entry = Entry(id, fileName, url, mimeType, totalBytes, downloadedBytes, bytesPerSecond, etaSeconds, state.name, createdAtMillis, completedAtMillis, queuePosition)

/**
 * Started once from the Application (main process). Watches the download list to keep transfer statistics
 * (C-0413), send opt-in state broadcasts (ODM-1351) and remove finished entries automatically (B-0644), and
 * keeps the weekly scheduler alarm set (B-0594, B-0606).
 */
object R2b {
    const val ACTION_STATE = "com.powerfast.downloader.action.DOWNLOAD_STATE"
    const val ACTION_SCHEDULE = "com.powerfast.downloader.r2b.SCHEDULE"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile private var started = false
    lateinit var store: R2bStore
        private set

    fun storeOf(context: Context): R2bStore { if (!this::store.isInitialized) store = R2bStore(context); return store }

    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        val s = storeOf(app)
        scope.launch { runCatching { watch(app, s) } }
        runCatching { ScheduleAlarm.arm(app, s) }
    }

    private suspend fun watch(app: Context, s: R2bStore) {
        val lastBytes = HashMap<Long, Long>()
        val lastState = HashMap<Long, DownloadState>()
        var first = true
        var pendingDown = 0L; var pendingDone = 0; var pendingFail = 0; var lastFlush = System.currentTimeMillis()
        AppGraph.api.downloads.collect { list ->
            val now = System.currentTimeMillis()
            for (d in list) {
                val before = lastBytes.put(d.id, d.downloadedBytes)
                val stateBefore = lastState.put(d.id, d.state)
                if (first) continue
                if (before != null && d.downloadedBytes > before) pendingDown += d.downloadedBytes - before
                if (stateBefore != d.state) {
                    if (d.state == DownloadState.COMPLETED) pendingDone++
                    if (d.state == DownloadState.FAILED) pendingFail++
                    if (s.stateBroadcasts) broadcast(app, d)
                }
            }
            lastBytes.keys.retainAll(list.map { it.id }.toSet()); lastState.keys.retainAll(lastBytes.keys)
            first = false
            if ((pendingDown > 0 || pendingDone > 0 || pendingFail > 0) && now - lastFlush > 15_000) {
                val metered = runCatching { app.getSystemService(ConnectivityManager::class.java).isActiveNetworkMetered }.getOrDefault(false)
                s.stats = s.stats.record(now, downloaded = pendingDown, metered = if (metered) pendingDown else 0, completed = pendingDone, failed = pendingFail, activeSeconds = (now - lastFlush) / 1000)
                pendingDown = 0; pendingDone = 0; pendingFail = 0; lastFlush = now
            } else if (pendingDown == 0L && pendingDone == 0 && pendingFail == 0) lastFlush = now
            val minutes = s.autoRemoveMinutes
            if (minutes >= 0) for (id in HistoryCleanup.autoRemove(list.map { it.toEntry() }, minutes * 60_000L, now)) runCatching { AppGraph.api.delete(id, false) }
        }
    }

    /** Only the id, state and progress are sent: never the link, the name or any header. */
    private fun broadcast(app: Context, d: DownloadItem) {
        runCatching {
            app.sendBroadcast(Intent(ACTION_STATE).putExtra("id", d.id).putExtra("state", d.state.name)
                .putExtra("downloaded_bytes", d.downloadedBytes).putExtra("total_bytes", d.totalBytes ?: -1L))
        }
    }

    /** Applies the speed mode to the engine's global limit (C-0342, C-0344, FDM-0238). */
    fun applySpeedModes(modes: SpeedModes) {
        store.speedModes = modes
        scope.launch { runCatching { AppGraph.api.updateSettings { it.copy(globalSpeedLimitBytesPerSecond = modes.effectiveBytesPerSecond) } } }
    }

    internal fun runScheduled(app: Context) {
        val s = storeOf(app)
        val now = System.currentTimeMillis()
        val last = s.scheduleLastCheck.takeIf { it in 1..now } ?: (now - 60_000)
        val unmetered = runCatching { !app.getSystemService(ConnectivityManager::class.java).isActiveNetworkMetered }.getOrDefault(false)
        val actions = s.scheduler.effective(last, now, ZoneId.systemDefault(), unmetered)
        s.scheduleLastCheck = now
        val action = actions[null]
        if (action != null) scope.launch {
            runCatching {
                AppGraph.api.settings.first()
                when (action) {
                    ScheduledAction.START, ScheduledAction.UNPAUSE -> AppGraph.api.resumeAll()
                    ScheduledAction.STOP, ScheduledAction.PAUSE -> AppGraph.api.pauseAll()
                }
            }
        }
        runCatching { ScheduleAlarm.arm(app, s) }
    }
}

/** One alarm for the next scheduler rule. Inexact-while-idle is enough: rules are minute-level. */
object ScheduleAlarm {
    private fun pending(context: Context): PendingIntent =
        PendingIntent.getBroadcast(context, 7201, Intent(context, ScheduleReceiver::class.java).setAction(R2b.ACTION_SCHEDULE), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    fun arm(context: Context, s: R2bStore) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val next = s.scheduler.next(System.currentTimeMillis(), ZoneId.systemDefault())
        if (next == null) { am.cancel(pending(context)); return }
        if (s.scheduleLastCheck == 0L) s.scheduleLastCheck = System.currentTimeMillis()
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.atMillis, pending(context))
    }
}

class ScheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Our own alarm, or a reboot / time change that needs the alarm set again.
        runCatching { R2b.runScheduled(context.applicationContext) }
    }
}
