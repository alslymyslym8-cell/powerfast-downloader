package com.powerfast.downloads.host

import android.app.job.JobParameters
import android.app.job.JobService
import android.os.Build
import com.powerfast.downloads.Downloads
import com.powerfast.downloads.notify.Notifier

/**
 * Android 14+ user-initiated data transfer job (ADR-005 preferred host where allowed): scheduled by
 * [HostManager.request] while the app is visible, with the queue's estimated network bytes. It shows the same
 * service notification (required within seconds of the start) and is treated as a foreground-class host, so a
 * regular job or the dataSync service never runs beside it. Stopped by the user from the Task Manager → not
 * rescheduled; stopped by the system → the engines checkpoint and the job asks to be rescheduled.
 */
class UserInitiatedJobService : JobService() {
    private inner class UidtHost(val params: JobParameters) : HostManager.Host {
        @Volatile var finished = false
        override val isForegroundService: Boolean get() = true

        override fun release() {
            if (finished) return
            finished = true
            Downloads.runtime(this@UserInitiatedJobService).hosts.detach(this)
            jobFinished(params, false)
        }
    }

    private val running = HashMap<Int, UidtHost>()

    override fun onStartJob(params: JobParameters): Boolean {
        val rt = Downloads.runtime(this)
        if (Build.VERSION.SDK_INT < 34) return false
        if (rt.hosts.hasForegroundService) {
            rt.kick()
            return false
        }
        try {
            setNotification(params, Notifier.FOREGROUND_ID, rt.notifier.foreground(rt.activeCount(), 0), JOB_END_NOTIFICATION_POLICY_REMOVE)
        } catch (e: Exception) {
            return false
        }
        rt.notifier.clearContinueNotice()
        val h = UidtHost(params)
        synchronized(running) { running[params.jobId] = h }
        rt.hosts.attach(h)
        rt.events.info(null, "HOST_UIDT", "user-initiated job started")
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        val h = synchronized(running) { running.remove(params.jobId) } ?: return false
        if (h.finished) return false
        h.finished = true
        val rt = Downloads.runtime(this)
        rt.hosts.detach(h)
        val byUser = Build.VERSION.SDK_INT >= 31 && params.stopReason == JobParameters.STOP_REASON_USER
        rt.events.info(null, "HOST_UIDT_STOP", "reason=${if (Build.VERSION.SDK_INT >= 31) params.stopReason else -1}")
        return !byUser && rt.hasUnfinishedWork()
    }
}
