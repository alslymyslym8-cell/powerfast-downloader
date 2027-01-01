package com.powerfast.downloads.r1ac

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.powerfast.downloads.Downloads
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.engine.Scheduler
import com.powerfast.model.DownloadState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock

/** Intent actions of Team C: notification commands, the widget, the Quick Settings tile and other apps (FR-218, FR-222, FR-293). */
object R1acActions {
    const val START_ALL = "com.powerfast.downloader.action.START_ALL"
    const val STOP_ALL = "com.powerfast.downloader.action.PAUSE_ALL"
    const val EXIT = "com.powerfast.downloader.action.EXIT"

    /** Activity actions, handled by the launcher activity. */
    const val OPEN_ADD = "com.powerfast.downloader.action.ADD"
    const val OPEN_SETTINGS = "com.powerfast.downloader.action.SETTINGS"
    const val OPEN_BROWSER = "com.powerfast.downloader.action.BROWSER"
    const val OPEN_SCHEDULER = "com.powerfast.downloader.action.SCHEDULER"
}

/** What the app does around the service; set once by the application (the UI lives in :app). */
object R1acControl {
    /** Called after 'Exit' stopped every task: closes the screens and removes the app from Recents (C-0327). */
    @Volatile var onExit: (() -> Unit)? = null

    /** The other engines (torrents, streams, MDM); set once by the application. */
    @Volatile var others: OtherEngines? = null

    /** What Start all, Stop all and Exit ask of the engines that are not the HTTP queue. */
    interface OtherEngines {
        suspend fun anyActive(): Boolean
        suspend fun startAll()
        suspend fun stopAll()

        /** Pauses what runs and keeps a note of exactly that; returns when it is paused. */
        suspend fun exit()

        /** Goes on with what [exit] noted. */
        suspend fun resumeAfterExit()
    }

    /** One at a time: an app opened again while 'Exit' is still pausing resumes after it, not in the middle. */
    private val exitLock = kotlinx.coroutines.sync.Mutex()

    private const val K_EXIT_PAUSED = "x.exitPaused"

    suspend fun startAll(context: Context) {
        Downloads.api(context).resumeAll()
        runCatching { others?.startAll() }
    }

    suspend fun stopAll(context: Context) {
        runCatching { others?.stopAll() }
        Downloads.api(context).pauseAll()
    }

    /** True while any engine other than the HTTP queue transfers (the tile shows Stop all then). */
    suspend fun othersActive(): Boolean = runCatching { others?.anyActive() }.getOrNull() == true

    /**
     * 'Exit' (C-0138, C-0327): every running task stops through the pause path, which commits its journal;
     * the host (service or job) then ends because no work is left; notifications are cleared when chosen.
     * Tasks stopped here start again at the next launch ([resumeAfterExit]); tasks the user paused do not.
     */
    suspend fun exit(context: Context) = exitLock.withLock {
        val rt = Downloads.runtime(context)
        val stopped = rt.dao.inStates(Scheduler.WORK_STATES).map { it.id }
        val prefs = R1acStore.prefs(context)
        val noted = prefs.getString(K_EXIT_PAUSED, null)?.split(',')?.mapNotNull { it.toLongOrNull() }.orEmpty() // a second 'Exit' before the app was opened
        prefs.edit().putString(K_EXIT_PAUSED, (noted + stopped).distinct().joinToString(",")).commit()
        runCatching { kotlinx.coroutines.withTimeoutOrNull(8_000) { others?.exit() } }
        rt.api.pauseAll()
        var waited = 0
        while (rt.activeCount() > 0 && waited < 8_000) {
            delay(100)
            waited += 100
        }
        rt.events.info(null, "EXIT", "stopped=${stopped.size} waitedMs=$waited")
        if (rt.notifier.config().clearOnExit) rt.notifier.clearAll()
        runCatching { onExit?.invoke() }
        Unit
    }

    /** When the app is opened (also in a process that outlived 'Exit'): what 'Exit' stopped goes on. */
    suspend fun resumeAfterExit(context: Context) = exitLock.withLock {
        runCatching { others?.resumeAfterExit() }
        resumeQueue(context)
    }

    private suspend fun resumeQueue(context: Context) {
        val p = R1acStore.prefs(context)
        val ids = p.getString(K_EXIT_PAUSED, null)?.split(',')?.mapNotNull { it.toLongOrNull() }.orEmpty()
        if (ids.isEmpty()) return
        p.edit().remove(K_EXIT_PAUSED).apply()
        val api = Downloads.api(context)
        for (id in ids) runCatching { api.resume(id) }
    }

    /** Applies changed notification choices at once (new channels, old ones removed). */
    fun notificationSettingsChanged(context: Context) {
        runCatching { Downloads.runtime(context).notifier.ensureChannels() }
    }

    /** C-0151 "queued" and C-0198 "link caught" events, raised by the app. */
    fun notifyQueued(context: Context, id: Long, name: String) {
        runCatching { Downloads.runtime(context).notifier.queued(id, name) }
    }

    fun notifyIntercepted(context: Context, text: String) {
        runCatching { Downloads.runtime(context).notifier.intercepted(text) }
    }
}

/** Start all / Stop all / Exit from the service notification, the widget and the tile. Not exported. */
class R1acCommandReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        R1acCommands.run(context, intent.action, goAsync())
    }

    companion object {
        fun pending(context: Context, action: String): PendingIntent {
            val i = Intent(context, R1acCommandReceiver::class.java).setAction(action)
            return PendingIntent.getBroadcast(context, action.hashCode(), i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
    }
}

/**
 * C-0459: start-all and pause-all for other apps and `adb shell am broadcast`. Exported, so it only acts when
 * the user turned "Allow other apps to start and pause downloads" on; 'Exit' is never offered here.
 */
class ExternalControlReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!R1acStore.prefs(context).getBoolean(R1acStore.K_EXTERNAL_CONTROL, false)) return
        val action = intent.action
        if (action != R1acActions.START_ALL && action != R1acActions.STOP_ALL) return
        R1acCommands.run(context, action, goAsync())
    }
}

internal object R1acCommands {
    fun run(context: Context, action: String?, pending: BroadcastReceiver.PendingResult?) {
        val rt = Downloads.runtime(context)
        rt.scope.launch {
            try {
                when (action) {
                    R1acActions.START_ALL -> R1acControl.startAll(context)
                    R1acActions.STOP_ALL -> R1acControl.stopAll(context)
                    R1acActions.EXIT -> R1acControl.exit(context)
                }
            } catch (e: Exception) {
                rt.events.warn(null, "COMMAND_FAILED", "${action}: ${e.message}")
            } finally {
                pending?.finish()
            }
        }
    }
}

/** Hooks called from the runtime's one-second tick. */
internal object R1acRuntimeHooks {
    private var hadActive = false
    private var lastCompletedSeen = 0L
    private var lastCleanupCheck = 0L
    private var allDonePending = 0

    /** The statistics line of the service notification (C-0193) from the live progress of the running HTTP tasks. */
    fun stats(rt: DownloadsRuntime, ids: Set<Long>): String? {
        if (ids.isEmpty()) return null
        val c = rt.notifier.config()
        var done = 0L
        var total = 0L
        var known = true
        var earliest = Long.MAX_VALUE
        for (id in ids) {
            val e = rt.live.get(id) ?: continue
            done += e.downloaded()
            val t = e.total
            if (t != null && t > 0) total += t else known = false
            val started = rt.dao.get(id)?.startedAt
            if (started != null && started < earliest) earliest = started
        }
        val bps = rt.live.totalSpeed()
        val sizeTotal = if (known) total else 0L
        val values = mapOf(
            ServiceStat.PERCENT to NotifyRules.percent(done, sizeTotal)?.let { "$it%" },
            ServiceStat.DOWNLOADED to com.powerfast.downloads.notify.Notifier.size(done),
            ServiceStat.SIZE to if (known && total > 0) com.powerfast.downloads.notify.Notifier.size(total) else null,
            ServiceStat.SPEED to com.powerfast.downloads.notify.Notifier.speed(bps),
            ServiceStat.ELAPSED to if (earliest != Long.MAX_VALUE) NotifyRules.duration((System.currentTimeMillis() - earliest) / 1000) else null,
            ServiceStat.LEFT to NotifyRules.etaSeconds(done, sizeTotal, bps)?.let { NotifyRules.duration(it) },
        )
        return NotifyRules.statsLine(c.stats, values).ifBlank { null }
    }

    /** All-done event (C-0198) and the automatic clean-up of old finished entries (C-0307). */
    fun tick(rt: DownloadsRuntime, ids: Set<Long>) {
        if (ids.isNotEmpty()) {
            if (!hadActive) lastCompletedSeen = System.currentTimeMillis()
            hadActive = true
            allDonePending = 0
        } else if (hadActive) {
            // The queue may still hold waiting tasks: "all done" only when no work state is left.
            if (rt.dao.inStates(Scheduler.WORK_STATES).isEmpty()) {
                if (++allDonePending >= 2) {
                    hadActive = false
                    allDonePending = 0
                    val since = lastCompletedSeen
                    val finished = rt.dao.inStates(listOf(DownloadState.COMPLETED.name)).count { (it.completedAt ?: 0) > since }
                    lastCompletedSeen = System.currentTimeMillis()
                    if (finished > 0) rt.notifier.allDone(finished)
                }
            } else {
                allDonePending = 0
            }
        }
        val now = System.currentTimeMillis()
        if (now - lastCleanupCheck > CLEANUP_EVERY_MS) {
            lastCleanupCheck = now
            runCatching { R1acFileOps.autoCleanup(rt, now) }.onFailure { rt.events.warn(null, "CLEANUP_FAILED", it.message) }
        }
    }

    private const val CLEANUP_EVERY_MS = 30 * 60_000L
}
