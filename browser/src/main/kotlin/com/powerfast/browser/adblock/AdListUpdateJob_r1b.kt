package com.powerfast.browser.adblock

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.powerfast.browser.BrowserDeps
import com.powerfast.browser.data.BrowserSettings
import com.powerfast.browser.logic.AdListJobRules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Background update of the ad-block lists (B-0224, r1b): a periodic JobScheduler job in process ":browser"
 * (the lists and browser.db belong to that process). It runs about once a day on any network, and updates
 * only the sources that are due ([AdBlocker.updateIfDue]). The proxy rule is fail-closed (ADR-019): the job
 * asks the main process for Settings.proxy and does nothing when it cannot get an answer.
 */
class AdListUpdateJob : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var running: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        val prefs = BrowserSettings.get(this).current
        if (!AdListJobRules.wanted(prefs.adblockEnabled, prefs.adblockAutoUpdate)) {
            cancel(this)
            return false
        }
        running = scope.launch {
            var retry = false
            try {
                val api = BrowserDeps.downloads(applicationContext)
                // Null answer = the main process did not tell us the proxy setting: do not fetch directly.
                val settings = if (api == null) null else withTimeoutOrNull(SETTINGS_TIMEOUT_MS) { runCatching { api.settings.first() }.getOrNull() }
                when (AdListJobRules.decide(prefs.adblockEnabled, prefs.adblockAutoUpdate, settingsKnown = settings != null)) {
                    AdListJobRules.Decision.UPDATE -> AdBlocker.get(applicationContext).updateIfDue(BrowserDeps.listFetcher, settings?.proxy)
                    AdListJobRules.Decision.RETRY_LATER -> retry = true
                    AdListJobRules.Decision.SKIP -> {}
                }
            } catch (e: Exception) {
                retry = true
            } finally {
                jobFinished(params, retry)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        running?.cancel()
        return true
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val JOB_ID = 0x5046_0010
        private const val SETTINGS_TIMEOUT_MS = 10_000L

        /** Schedules the daily job when auto-update is on, cancels it when it is off. Safe to call often. */
        fun sync(context: Context) {
            val app = context.applicationContext
            val prefs = BrowserSettings.get(app).current
            if (!AdListJobRules.wanted(prefs.adblockEnabled, prefs.adblockAutoUpdate)) {
                cancel(app)
                return
            }
            try {
                val js = app.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
                if (js.allPendingJobs.any { it.id == JOB_ID }) return
                val info = JobInfo.Builder(JOB_ID, ComponentName(app, AdListUpdateJob::class.java))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(AdListJobRules.PERIOD_MS)
                    .setPersisted(true)
                    .build()
                js.schedule(info)
            } catch (e: Exception) {
                // No job scheduler or no boot permission: lists still update when the browser opens.
            }
        }

        fun cancel(context: Context) {
            try {
                (context.applicationContext.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler)?.cancel(JOB_ID)
            } catch (e: Exception) {
                // nothing to cancel
            }
        }
    }
}
