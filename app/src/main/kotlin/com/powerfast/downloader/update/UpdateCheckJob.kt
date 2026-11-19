package com.powerfast.downloader.update

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import kotlinx.coroutines.*

class UpdateCheckJob : JobService() {
    private var job: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        job = CoroutineScope(Dispatchers.Main).launch {
            try { checkRelease(this@UpdateCheckJob) }
            catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { /* Keep the previous valid manifest and try at the next scheduled check. */ }
            jobFinished(params, false)
        }
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean {
        job?.cancel()
        return false
    }

    companion object {
        fun enable(context: Context, enabled: Boolean): Boolean {
            val scheduler = context.getSystemService(JobScheduler::class.java)
            if (enabled) {
                val spec = JobInfo.Builder(0x504655, ComponentName(context, UpdateCheckJob::class.java))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED)
                    .setPeriodic(86400000L).setPersisted(true).build()
                if (scheduler.schedule(spec) != JobScheduler.RESULT_SUCCESS) return false
            } else scheduler.cancel(0x504655)
            context.updatePrefs.edit().putBoolean("enabled", enabled).apply()
            return true
        }
    }
}
