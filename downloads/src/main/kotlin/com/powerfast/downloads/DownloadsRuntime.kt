package com.powerfast.downloads

import android.content.Context
import com.powerfast.core.engine.RateLimiter
import com.powerfast.core.util.FileNames
import com.powerfast.downloads.db.DownloadsDatabase
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.downloads.engine.LiveProgress
import com.powerfast.downloads.engine.Scheduler
import com.powerfast.downloads.engine.TaskRunner
import com.powerfast.downloads.host.HostManager
import com.powerfast.downloads.net.NetworkMonitor
import com.powerfast.downloads.notify.Notifier
import com.powerfast.downloads.storage.Publisher
import com.powerfast.model.DownloadState
import com.powerfast.model.DownloadsApi
import com.powerfast.model.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import com.powerfast.core.transport.Transport
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors

/**
 * Application-scoped service graph behind [Downloads.api]. Nothing here touches the database on the
 * caller's thread: start-up work (default settings, recovery after process death) runs on the scheduler thread.
 */
internal class DownloadsRuntime(val context: Context) {
    val db: DownloadsDatabase = DownloadsDatabase.open(context)
    val dao = db.tasks()
    val settingsDao = db.settings()

    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val brain = Executors.newSingleThreadExecutor { r -> Thread(r, "pf-scheduler").apply { isDaemon = true } }.asCoroutineDispatcher()

    /** Guards read-modify-write of task rows against each other and against journal commits. */
    val dbLock = Any()

    val http: OkHttpClient = OkHttpClient.Builder().followRedirects(true).followSslRedirects(true).build()
    val globalLimiter = RateLimiter(0)
    val live = LiveProgress()
    val notifier = Notifier(context)
    val publisher = Publisher(context)
    val scheduler = Scheduler(this, scope, brain)
    val network = NetworkMonitor(context) { scheduler.kick() }
    val hosts = HostManager(
        context,
        onAttached = { scheduler.kick(); worksAttached() },
        onAllDetached = { scheduler.stopAll(TaskRunner.Stop.HOST_LOST); worksReleased(); scheduler.kick() },
    )
    val sharedTransport: Transport by lazy { SettingsTransport(this) }

    /** Other engines hosted by the service (torrent; R1b). */
    val works = CopyOnWriteArrayList<HostedWork>()

    fun registerWork(work: HostedWork) {
        if (!works.addIfAbsent(work)) return
        scope.launch {
            runCatching { work.onProxy(settingsNow().proxy) }
            if (hosts.ready) runCatching { work.onHostAttached() }
        }
        scope.launch { work.needsHost.collect { scheduler.kick() } }
    }

    fun worksNeedHost(): Boolean = works.any { it.needsHost.value }

    private fun worksAttached() {
        for (w in works) scope.launch { runCatching { w.onHostAttached() } }
    }

    private fun worksReleased() {
        for (w in works) scope.launch { runCatching { w.onHostReleased() } }
    }

    /** Settings changed: proxy to hosted work (ADR-019); the budget follows on the next tick. */
    fun onSettingsChanged(old: Settings, next: Settings) {
        if (old.proxy != next.proxy) for (w in works) scope.launch { runCatching { w.onProxy(next.proxy) } }
    }

    /**
     * ADR-017 budget for hosted work: the whole global limit while no HTTP transfer runs, half of it otherwise
     * (the HTTP transfers share the other half through [globalLimiter]). Null = no limit.
     */
    private fun hostedBudget(): Long? {
        val limit = cachedSettings?.globalSpeedLimitBytesPerSecond?.takeIf { it > 0 } ?: return null
        return if (activeCount() > 0) (limit / 2).coerceAtLeast(1024) else limit
    }
    val api: DownloadsApi by lazy { DownloadsApiImpl(this) }

    /** Secret headers that could not be encrypted (Keystore unusable): kept in memory only, never on disk. */
    val memorySecrets = ConcurrentHashMap<Long, Map<String, String>>()

    @Volatile private var cachedSettings: Settings? = null

    fun start() {
        scope.launch(brain) {
            notifier.ensureChannels()
            ensureSettings()
            recoverAfterProcessStart()
            network.start()
            scheduler.start()
            scheduler.kick()
        }
        scope.launch {
            while (true) {
                delay(1_000)
                runCatching { tickNotifications() }
            }
        }
        // Hosted work (torrent): journal tick every 2 s while a host is attached, and the ADR-017 budget.
        scope.launch {
            while (true) {
                delay(Downloads.CHECKPOINT_MS)
                if (works.isEmpty()) continue
                val budget = hostedBudget()
                for (w in works) {
                    runCatching { w.applyRateBudget(budget) }
                    if (hosts.ready) runCatching { w.checkpoint() }
                }
            }
        }
    }

    fun kick() = scheduler.kick()

    fun activeCount(): Int = scheduler.activeCount()

    fun onBoot(fromBoot: Boolean) {
        scheduler.fromBoot = fromBoot
        scheduler.kick()
    }

    /** Updated by the scheduler on every pass; safe to read on the main thread (JobService.onStopJob). */
    @Volatile var unfinishedWork = true

    fun hasUnfinishedWork(): Boolean = unfinishedWork || worksNeedHost()

    private fun ensureSettings() {
        synchronized(dbLock) {
            if (settingsDao.get() == null) settingsDao.put(Mapping.entityFrom(Settings(), null))
        }
        val s = loadSettings()
        globalLimiter.bytesPerSecond = s.globalSpeedLimitBytesPerSecond ?: 0
    }

    /** A task that was running when the process died is queued again; its journal holds the resume point (A-0048). */
    private fun recoverAfterProcessStart() {
        synchronized(dbLock) {
            for (t in dao.inStates(com.powerfast.downloads.engine.Scheduler.RUNNING_STATES.toList())) {
                dao.update(t.copy(state = DownloadState.QUEUED.name))
            }
        }
    }

    fun loadSettings(): Settings {
        val e = settingsDao.get()
        val s = Mapping.settingsFrom(e, SecretBox.decrypt(e?.proxyCipher) ?: memoryProxy)
        cachedSettings = s
        return s
    }

    fun settingsNow(): Settings = cachedSettings ?: loadSettings()

    @Volatile var memoryProxy: String? = null

    fun saveSettings(s: Settings) {
        val cipher = s.proxy?.let { SecretBox.encrypt(it) }
        memoryProxy = if (s.proxy != null && cipher == null) s.proxy else null
        settingsDao.put(Mapping.entityFrom(s, cipher))
        cachedSettings = s
    }

    fun headersFor(t: TaskEntity): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        out["User-Agent"] = DEFAULT_USER_AGENT
        out.putAll(Mapping.fromJson(t.headersJson))
        out.putAll(Mapping.fromJson(SecretBox.decrypt(t.secretHeaders)))
        memorySecrets[t.id]?.let { out.putAll(it) }
        return out
    }

    /** Name from Content-Disposition, else the final URL, else the URL; sanitised; extension from MIME if missing. */
    fun resolveName(contentDisposition: String?, finalUrl: String?, url: String, mime: String?): String {
        val raw = FileNames.fromContentDisposition(contentDisposition)
            ?: finalUrl?.let { FileNames.fromUrl(it) }
            ?: FileNames.fromUrl(url)
        return FileNames.sanitize(FileNames.withExtension(FileNames.sanitize(raw), publisher.extensionFor(mime)))
    }

    fun mutate(id: Long, cond: (TaskEntity) -> Boolean = { true }, f: (TaskEntity) -> TaskEntity): TaskEntity? {
        synchronized(dbLock) {
            val cur = dao.get(id) ?: return null
            if (!cond(cur)) return null
            val next = f(cur)
            dao.update(next)
            scheduler.kick()
            return next
        }
    }

    fun mutateRunning(id: Long, f: (TaskEntity) -> TaskEntity): TaskEntity? =
        mutate(id, { it.state in com.powerfast.downloads.engine.Scheduler.RUNNING_STATES }, f)

    private fun tickNotifications() {
        live.tick()
        val ids = live.activeIds()
        if (hosts.hasForegroundService) notifier.updateForeground(ids.size, live.totalSpeed())
        if (ids.isEmpty()) return
        for (id in ids) {
            val t = dao.get(id) ?: continue
            val e = live.get(id) ?: continue
            val state = Mapping.enumOr(t.state, DownloadState.RUNNING)
            if (state == DownloadState.PAUSED || state == DownloadState.CANCELLED) continue
            notifier.progress(t, state, e.downloaded(), e.bps)
        }
    }

    companion object {
        const val DEFAULT_USER_AGENT = "PowerFastDownloader/0.1 (Android)"
    }
}
