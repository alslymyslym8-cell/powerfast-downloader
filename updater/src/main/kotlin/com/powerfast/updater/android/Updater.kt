package com.powerfast.updater.android

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.powerfast.updater.ApkDownloader
import com.powerfast.updater.CheckPolicy
import com.powerfast.updater.FallbackManifestSource
import com.powerfast.updater.GitHubReleases
import com.powerfast.updater.GitHubReleasesSource
import com.powerfast.updater.HeaderProvider
import com.powerfast.updater.HttpFetcher
import com.powerfast.updater.HttpManifestSource
import com.powerfast.updater.ManifestSource
import com.powerfast.updater.R
import com.powerfast.updater.ResumingHttpDownloader
import com.powerfast.updater.UpdateApi
import com.powerfast.updater.UpdateController
import com.powerfast.updater.UpdateError
import com.powerfast.updater.UpdateRelease
import com.powerfast.updater.UpdateState
import com.powerfast.updater.UrlConnectionFetcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

/**
 * Everything the app decides. Nothing here has a built-in address or token: the app passes its public
 * manifest location(s). Give at least one of [manifestUrls], [gitHubReleasesApiUrl] or [source].
 */
data class UpdaterConfig(
    /** Fixed https manifest URLs, own domain first, then mirrors. */
    val manifestUrls: List<String> = emptyList(),
    /** For example `GitHubReleases.latestReleaseApiUrl(owner, repo)`; tried after [manifestUrls]. */
    val gitHubReleasesApiUrl: String? = null,
    val manifestAssetName: String = GitHubReleases.DEFAULT_MANIFEST_ASSET,
    val allowPrerelease: Boolean = false,
    /** A ready source; replaces the two above when set. */
    val source: ManifestSource? = null,
    /** Official download page for the fallback screens (FR-302, ADR-015 item 9). */
    val downloadPageUrl: String? = null,
    /** The app's download engine (DownloadsApi adapter). Null: the built-in resumable HTTPS downloader. */
    val downloader: ApkDownloader? = null,
    /** HTTP stack for manifests and the built-in downloader (for the user's proxy). Null: platform HTTPS. */
    val fetcher: HttpFetcher? = null,
    /** Runtime-supplied request headers (never hard-coded, never logged). */
    val headerProvider: HeaderProvider = HeaderProvider.NONE,
    /** See [SessionApkInstaller]. False always forces the system dialog. */
    val unattendedWhenAllowed: Boolean = true,
    val checkIntervalMs: Long = CheckPolicy.DEFAULT_INTERVAL_MS,
    /** JobScheduler ids are per app; change it if it collides. */
    val jobId: Int = 915_015,
    /** Small icon for the two notifications; 0 uses a platform icon. */
    val notificationIcon: Int = 0,
)

/** Process-wide entry point. Call [init] in Application.onCreate. */
object Updater {
    /** Extra on the launcher intent of the notifications: the app should open the update sheet. */
    const val EXTRA_SHOW_UPDATE = "com.powerfast.updater.SHOW_UPDATE"

    @Volatile private var api: UpdateApi? = null
    @Volatile internal var config: UpdaterConfig = UpdaterConfig()
        private set

    /** The system confirmation screen of a running install, when the system asked for one. */
    @Volatile var pendingUserAction: Intent? = null
        internal set

    /** Outlives screens, so a download continues when the sheet is closed. */
    val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var downloadJob: Job? = null

    @Synchronized
    fun init(context: Context, config: UpdaterConfig): UpdateApi {
        api?.let { return it }
        val app = context.applicationContext
        val fetcher = config.fetcher ?: UrlConnectionFetcher()
        val source = config.source ?: run {
            val sources = ArrayList<ManifestSource>()
            if (config.manifestUrls.isNotEmpty()) sources.add(HttpManifestSource(config.manifestUrls, fetcher, config.headerProvider))
            config.gitHubReleasesApiUrl?.let {
                sources.add(GitHubReleasesSource(it, config.manifestAssetName, config.allowPrerelease, fetcher, config.headerProvider))
            }
            require(sources.isNotEmpty()) { "UpdaterConfig needs a manifest source" }
            FallbackManifestSource(sources)
        }
        val controller = UpdateController(
            source = source,
            downloader = config.downloader ?: ResumingHttpDownloader(fetcher),
            installer = SessionApkInstaller(app, config.unattendedWhenAllowed),
            platform = AndroidPlatform(app),
            store = SharedPrefsStore(app),
            updatesDir = File(app.filesDir, "updates"),
            downloadPageUrl = config.downloadPageUrl,
            checkIntervalMs = config.checkIntervalMs,
        )
        this.config = config
        api = controller
        scope.launch(Dispatchers.IO) { controller.cleanUp() }
        syncSchedule(app)
        return controller
    }

    fun peek(): UpdateApi? = api

    fun get(): UpdateApi = api ?: error("Updater.init was not called")

    /** Apply the user's settings to the periodic job. Call after changing autoCheckEnabled / wifiOnly. */
    fun syncSchedule(context: Context) {
        val a = api ?: return
        UpdateScheduler.sync(context.applicationContext, a.settings.autoCheckEnabled, a.settings.wifiOnly, config)
    }

    fun checkNow() {
        val a = api ?: return
        scope.launch { a.checkNow(manual = true) }
    }

    /** Starts (or resumes) the download in [scope]; [cancelDownload] stops it and keeps the partial file. */
    @Synchronized
    fun startDownload(allowMetered: Boolean) {
        val a = api ?: return
        if (downloadJob?.isActive == true) return
        downloadJob = scope.launch {
            try { a.download(allowMetered) } catch (e: CancellationException) { throw e }
        }
    }

    @Synchronized
    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
    }

    /** User action only. */
    fun install() {
        val a = api ?: return
        scope.launch { a.install() }
    }
}

internal object UpdateScheduler {
    fun sync(context: Context, enabled: Boolean, wifiOnly: Boolean, config: UpdaterConfig) {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        if (!enabled) {
            scheduler.cancel(config.jobId)
            return
        }
        val network = if (wifiOnly) JobInfo.NETWORK_TYPE_UNMETERED else JobInfo.NETWORK_TYPE_ANY
        val existing = scheduler.getPendingJob(config.jobId)
        if (existing != null && existing.networkType == network && existing.intervalMillis == config.checkIntervalMs) return
        val job = JobInfo.Builder(config.jobId, ComponentName(context, UpdateCheckJobService::class.java))
            .setRequiredNetworkType(network)
            .setPeriodic(config.checkIntervalMs)
            .build()
        try {
            scheduler.schedule(job)
        } catch (e: RuntimeException) {
            // Scheduling is best effort; "check now" always works.
        }
    }
}

/**
 * Periodic check. Checks only; never downloads and never installs. The job is not persisted across
 * reboots (no RECEIVE_BOOT_COMPLETED); [Updater.init] schedules it again at app start.
 */
class UpdateCheckJobService : JobService() {
    private var running: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        val api = Updater.peek() ?: return false
        running = Updater.scope.launch {
            try {
                val release = when (val s = api.checkIfDue()) {
                    is UpdateState.Available -> s.release
                    is UpdateState.ReadyToInstall -> s.release
                    else -> null
                }
                if (release != null) UpdateNotifier.updateAvailable(applicationContext, release)
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        running?.cancel()
        return false
    }
}

internal object UpdateNotifier {
    private const val CHANNEL = "powerfast_updates"
    private const val ID_AVAILABLE = 915_016
    private const val ID_REFUSED = 915_017

    /** One notification per version. */
    fun updateAvailable(context: Context, release: UpdateRelease) {
        val prefs = context.getSharedPreferences("powerfast_updater_notify", Context.MODE_PRIVATE)
        if (prefs.getLong("notified", 0) == release.versionCode) return
        if (post(context, ID_AVAILABLE, context.getString(R.string.upd_notify_available_title), context.getString(R.string.upd_notify_available_text, release.versionName))) {
            prefs.edit().putLong("notified", release.versionCode).apply()
        }
    }

    /** One notification (same id every time) with the reason code; it opens the app's update screen. */
    fun installRefused(context: Context, error: UpdateError) {
        post(context, ID_REFUSED, context.getString(R.string.upd_notify_refused_title), context.getString(R.string.upd_notify_refused_text, error.name))
    }

    private fun post(context: Context, id: Int, title: String, text: String): Boolean {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return false
        if (!nm.areNotificationsEnabled()) return false
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.upd_notify_channel), NotificationManager.IMPORTANCE_DEFAULT),
        )
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.putExtra(Updater.EXTRA_SHOW_UPDATE, true)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val content = launch?.let {
            PendingIntent.getActivity(context, id, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val icon = Updater.config.notificationIcon.takeIf { it != 0 } ?: android.R.drawable.stat_sys_download_done
        val n = Notification.Builder(context, CHANNEL)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .apply { if (content != null) setContentIntent(content) }
            .build()
        return try {
            nm.notify(id, n)
            true
        } catch (e: SecurityException) {
            false
        }
    }
}
