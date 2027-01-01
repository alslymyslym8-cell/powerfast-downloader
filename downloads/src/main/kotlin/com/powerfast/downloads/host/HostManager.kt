package com.powerfast.downloads.host

import android.app.ActivityManager
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.core.content.ContextCompat

/**
 * Execution hosts (ADR-005). The engine runs only while a host keeps the process alive:
 *  - the dataSync foreground service ([DownloadsService]) — the normal host;
 *  - a JobScheduler job ([DownloadsJobService]) — fallback when a foreground start is not allowed
 *    (background start on Android 12+, after BOOT_COMPLETED on Android 15+, after the Android 15
 *    dataSync time limit) and the wake-up path when tasks wait for a network or a time.
 * A job never runs alongside the service for the same work: a job that starts while the service is
 * attached ends at once.
 */
internal class HostManager(private val context: Context, private val onAttached: () -> Unit, private val onAllDetached: () -> Unit) {
    interface Host {
        val isForegroundService: Boolean

        /** Called when there is no more work: the host ends itself. */
        fun release()
    }

    private val hosts = LinkedHashSet<Host>()

    /** Set by the Android 15 dataSync timeout; cleared when the app is in the foreground again. */
    @Volatile private var fgsBlocked = false
    @Volatile private var fgsRequestedAt = 0L

    /** Remaining bytes of the queue, for the user-initiated job's estimate (set by the runtime). */
    @Volatile var estimateBytes: () -> Long = { 0L }

    /** False after the system refused a user-initiated job (e.g. the app was not visible); FGS is used then. */
    @Volatile private var uidtRefused = false

    /**
     * Jobs that were asked for and have not started. A job that just said it is finished is still listed by the system
     * for a moment; taking it for one that is on its way left a download that started right then waiting for ever.
     */
    private val asked = java.util.Collections.synchronizedSet(HashSet<Int>())

    val ready: Boolean get() = synchronized(hosts) { hosts.isNotEmpty() }
    val hasForegroundService: Boolean get() = synchronized(hosts) { hosts.any { it.isForegroundService } }

    fun attach(h: Host) {
        synchronized(hosts) { hosts += h }
        asked.clear()
        if (h.isForegroundService) fgsRequestedAt = 0
        onAttached()
    }

    fun detach(h: Host) {
        val empty = synchronized(hosts) {
            hosts -= h
            hosts.isEmpty()
        }
        if (empty) onAllDetached()
    }

    fun releaseAll() {
        val all = synchronized(hosts) { hosts.toList() }
        all.forEach { runCatching { it.release() } }
    }

    /** Asks for a host. [fromBoot]: a BOOT_COMPLETED start, which may not start a dataSync service on Android 15+. */
    fun request(fromBoot: Boolean) {
        if (hasForegroundService) return
        val now = SystemClock.elapsedRealtime()
        if (fgsRequestedAt != 0L && now - fgsRequestedAt < START_MS) return // a start is already on its way
        val visible = appInForeground()
        if (fgsBlocked && visible) fgsBlocked = false
        // Android 14+: a user-initiated data transfer job is the preferred long-running host (ADR-005); it may only
        // be scheduled while the app is visible. Otherwise (or if refused) the dataSync service path below is used.
        if (Build.VERSION.SDK_INT >= 34 && !fromBoot && visible && !uidtRefused) {
            if (scheduleUserInitiated()) {
                fgsRequestedAt = now
                return
            }
        }
        if (visible) uidtRefused = false
        val fgsPossible = !fgsBlocked && !(fromBoot && Build.VERSION.SDK_INT >= 35)
        if (fgsPossible) {
            try {
                val intent = Intent(context, DownloadsService::class.java)
                // A visible app can start normally on older Android versions, then promote
                // immediately in the service. A slow main thread otherwise trips Oreo's watchdog.
                if (visible && Build.VERSION.SDK_INT in 26..30) {
                    try {
                        checkNotNull(context.startService(intent))
                    } catch (_: IllegalStateException) {
                        // Visibility changed between the foreground check and the binder call.
                        ContextCompat.startForegroundService(context, intent)
                    }
                } else {
                    ContextCompat.startForegroundService(context, intent)
                }
                fgsRequestedAt = now
                return
            } catch (e: Exception) {
                // ForegroundServiceStartNotAllowedException (Android 12+, app in background) or IllegalStateException.
            }
        }
        if (!ready) scheduleJob(JOB_RUN, unmeteredOnly = false, delayMs = null)
    }

    private fun scheduleUserInitiated(): Boolean {
        if (Build.VERSION.SDK_INT < 34) return false
        return try {
            val js = context.getSystemService(JobScheduler::class.java)
            if (JOB_UIDT in asked && js.getPendingJob(JOB_UIDT) != null) return true
            val info = JobInfo.Builder(JOB_UIDT, ComponentName(context, UserInitiatedJobService::class.java))
                .setUserInitiated(true)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setEstimatedNetworkBytes(estimateBytes().coerceAtLeast(0), 0)
                .build()
            val ok = js.schedule(info) == JobScheduler.RESULT_SUCCESS
            if (ok) asked += JOB_UIDT else uidtRefused = true
            ok
        } catch (e: Exception) {
            // Not visible, permission missing or quota: fall back to the dataSync service.
            uidtRefused = true
            false
        }
    }

    /** The service could not enter the foreground (e.g. a restricted start): fall back to a job. */
    fun onForegroundStartFailed() {
        fgsRequestedAt = 0
        fgsBlocked = true
        scheduleJob(JOB_RUN, unmeteredOnly = false, delayMs = null)
    }

    /** Android 15 dataSync limit reached: no new service until the app is in the foreground again. */
    fun onForegroundTimeout(h: Host) {
        fgsBlocked = true
        fgsRequestedAt = 0
        detach(h)
        scheduleJob(JOB_RUN, unmeteredOnly = false, delayMs = null)
    }

    /** A persisted wake-up for tasks that wait for a network or a start time (survives reboot). */
    fun scheduleWake(unmeteredOnly: Boolean, delayMs: Long?) = scheduleJob(JOB_WAKE, unmeteredOnly, delayMs)

    fun cancelWake() {
        runCatching { context.getSystemService(JobScheduler::class.java).cancel(JOB_WAKE) }
    }

    /** The wake-up of torrents and streams that wait for a network; null = none is needed. */
    fun worksWake(plan: com.powerfast.downloads.engine.WakePlan?) {
        if (plan != null) scheduleJob(JOB_WORKS, plan.unmeteredOnly, plan.delayMs)
        else runCatching { context.getSystemService(JobScheduler::class.java).let { if (it.getPendingJob(JOB_WORKS) != null && !ready) it.cancel(JOB_WORKS) } }
    }

    private val lastWake = HashMap<Int, Pair<Boolean, Long?>>()

    private fun scheduleJob(jobId: Int, unmeteredOnly: Boolean, delayMs: Long?) {
        try {
            val js = context.getSystemService(JobScheduler::class.java)
            val pending = js.getPendingJob(jobId)
            if (jobId == JOB_RUN && (pending != null && jobId in asked || ready)) return // one run job at a time; rescheduling would stop it
            if (jobId == JOB_WAKE || jobId == JOB_WORKS) {
                // Avoid excessive scheduling: same constraint and about the same time as the pending wake → keep it.
                val at = delayMs?.let { (System.currentTimeMillis() + it) / 30_000 }
                val key = unmeteredOnly to at
                if (pending != null && key == lastWake[jobId]) return
                lastWake[jobId] = key
            }
            val b = JobInfo.Builder(jobId, ComponentName(context, DownloadsJobService::class.java))
                .setRequiredNetworkType(if (unmeteredOnly) JobInfo.NETWORK_TYPE_UNMETERED else JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
            if (delayMs != null && delayMs > 0) b.setMinimumLatency(delayMs)
            if (js.schedule(b.build()) == JobScheduler.RESULT_SUCCESS && jobId == JOB_RUN) asked += jobId
        } catch (e: Exception) {
            // JobScheduler refused (quota or a misconfigured manifest): the next app start recovers the queue.
        }
    }

    private fun appInForeground(): Boolean = try {
        val info = ActivityManager.RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(info)
        info.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND ||
            info.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE
    } catch (e: Exception) {
        false
    }

    companion object {
        /** After this time without a host it is asked for again. */
        const val START_MS = 10_000L
        const val JOB_RUN = 0x5046_0001
        const val JOB_WAKE = 0x5046_0002
        const val JOB_UIDT = 0x5046_0003
        const val JOB_WORKS = 0x5046_0004
    }
}
