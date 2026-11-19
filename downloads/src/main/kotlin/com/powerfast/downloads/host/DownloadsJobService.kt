package com.powerfast.downloads.host

import android.app.job.JobParameters
import android.app.job.JobService
import com.powerfast.downloads.Downloads

/**
 * JobScheduler host (ADR-005 second path, no WorkManager): runs the queue while the job lasts, and is the
 * wake-up for tasks waiting for a network or a start time. Stopped by the system → the engines checkpoint
 * and the job asks to be rescheduled.
 */
class DownloadsJobService : JobService() {
    private inner class JobHost(val params: JobParameters) : HostManager.Host {
        @Volatile var finished = false
        override val isForegroundService: Boolean get() = false

        override fun release() {
            if (finished) return
            finished = true
            Downloads.runtime(this@DownloadsJobService).hosts.detach(this)
            jobFinished(params, false)
        }
    }

    private val running = HashMap<Int, JobHost>()

    override fun onStartJob(params: JobParameters): Boolean {
        val rt = Downloads.runtime(this)
        if (rt.hosts.hasForegroundService) {
            rt.kick()
            return false // never a job and the service for the same work
        }
        val h = JobHost(params)
        synchronized(running) { running[params.jobId] = h }
        rt.hosts.attach(h)
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        val h = synchronized(running) { running.remove(params.jobId) } ?: return false
        if (h.finished) return false
        h.finished = true
        val rt = Downloads.runtime(this)
        rt.hosts.detach(h)
        return rt.hasUnfinishedWork()
    }
}
