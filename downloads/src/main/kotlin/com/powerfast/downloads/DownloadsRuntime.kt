package com.powerfast.downloads

import android.content.Context
import com.powerfast.core.engine.RateLimiter
import com.powerfast.core.util.FileNames
import com.powerfast.downloads.db.DownloadsDatabase
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.downloads.engine.Alarms
import com.powerfast.downloads.engine.EventLog
import com.powerfast.downloads.engine.LiveProgress
import com.powerfast.downloads.engine.SourceSwitcher
import com.powerfast.downloads.ops.Backup
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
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
    private val opened = DownloadsDatabase.openWithRecovery(context)
    val db: DownloadsDatabase = opened.first
    /** AR-10: what the start-up database check found (corrupt main.db moved aside, queue rebuilt). */
    val openReport: DownloadsDatabase.OpenReport = opened.second
    @Volatile var recoveryNote: String? = null
        private set
    val dao = db.tasks()
    val settingsDao = db.settings()
    val events = EventLog(db.events())
    val alarms = Alarms(context)
    val sources = SourceSwitcher(this)
    val extras = ExtraSettings(context)
    val overrides = OverrideStore(context)
    val usage = UsageStore(context)
    val power = PowerMonitor(context) { scheduler.kick() }

    /** Bytes received since the last tick (HTTP downloads and streams), for the byte accounting. */
    val wireBytes = java.util.concurrent.atomic.AtomicLong()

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
        hosts.estimateBytes = { estimateRemainingBytes() }
        notifier.showFinished = { cachedSettings?.notifyFinished != false }
        notifier.showFailed = { cachedSettings?.notifyFailed != false }
        scope.launch(brain) {
            notifier.ensureChannels()
            if (openReport.corrupt) rebuildFromSnapshot()
            ensureSettings()
            recoverAfterProcessStart()
            events.info(null, "START", "sdk=${android.os.Build.VERSION.SDK_INT} tasks=${dao.count()}")
            startSnapshots()
            network.start()
            power.start()
            runCatching { clearOldFinished() }
            scheduler.start()
            scheduler.kick()
        }
        scope.launch {
            var n = 0
            while (true) {
                delay(1_000)
                runCatching { tickNotifications() }
                runCatching { tickUsage(n) }
                // Low-space watch (StatFs) and window/portal re-checks while there is work: a cheap periodic kick.
                if (++n % SPACE_WATCH_SECONDS == 0 && (activeCount() > 0 || spaceWatch)) scheduler.kick()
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

    /** AR-10: queue snapshot, rewritten (atomically, at most once a second) when the queue's shape changes. Started after recovery. */
    private fun startSnapshots() {
        scope.launch {
            dao.observeAll().combine(dao.observeSources()) { t, s -> Backup.snapshotOf(t, s) }
                .distinctUntilChanged()
                .collectLatest { snap ->
                    delay(1_000)
                    runCatching { Backup.write(context.filesDir, snap, System.currentTimeMillis()) }
                        .onFailure { events.warn(null, "SNAPSHOT_FAILED", it.message) }
                }
        }
    }

    /** Set by the scheduler while a task is paused for low space (the watch keeps running without a transfer). */
    @Volatile var spaceWatch = false

    /** Free bytes where partial files are written (StatFs); -1 if unknown. */
    fun freeSpace(): Long = try {
        android.os.StatFs(publisher.tempDir().path).availableBytes
    } catch (e: Exception) {
        -1
    }

    /** C-0307: finished entries older than the setting leave the list (their files stay). */
    fun clearOldFinished(): Int {
        val days = settingsNow().clearFinishedAfterDays
        if (days <= 0) return 0
        val before = System.currentTimeMillis() - days * 86_400_000L
        var n = 0
        synchronized(dbLock) {
            for (t in dao.inStates(listOf(DownloadState.COMPLETED.name))) {
                if ((t.completedAt ?: Long.MAX_VALUE) < before) {
                    dao.deleteSegments(t.id)
                    dao.delete(t.id)
                    n++
                }
            }
        }
        if (n > 0) events.info(null, "AUTO_CLEARED", "finished entries removed: $n")
        return n
    }

    private fun tickUsage(n: Int) {
        val bytes = wireBytes.getAndSet(0)
        if (bytes > 0) usage.add(bytes, metered = !network.state.unmetered)
        if (n % SPACE_WATCH_SECONDS == 0) usage.flush()
    }

    /** HTTP queue plus hosted work (torrents, streams). */
    private fun estimateRemainingBytes(): Long = try {
        com.powerfast.core.engine.TransferEstimate.remainingBytes(
            dao.inStates(com.powerfast.downloads.engine.Scheduler.WORK_STATES).map { it.totalBytes to it.doneBytes },
            unknownGuess = 0,
        ) + works.sumOf { w -> runCatching { w.remainingBytes() }.getOrDefault(0L).coerceAtLeast(0L) }
    } catch (e: Exception) {
        0
    }

    private fun rebuildFromSnapshot() {
        val snap = Backup.read(context.filesDir)
        val note = if (snap == null) {
            "main.db was unreadable (${openReport.reason}); moved to ${openReport.movedTo}; no queue snapshot to rebuild from"
        } else {
            val r = synchronized(dbLock) { if (dao.count() == 0) Backup.rebuild(dao, snap, System.currentTimeMillis()) else Backup.Rebuilt(0, 0) }
            "main.db was unreadable (${openReport.reason}); moved to ${openReport.movedTo}; ${r.tasks} tasks rebuilt from the queue snapshot " +
                "(unfinished ones restart from zero; logins must be entered again)"
        }
        recoveryNote = note
        events.error(null, "DB_RECOVERED", note)
    }

    /** Transport for [t] fetching [url] with the task's route; secret headers only to the task's primary host. */
    fun transportFor(t: TaskEntity, url: String = t.url, extraHeaders: Map<String, String> = emptyMap()): com.powerfast.core.transport.Transport {
        val s = settingsNow()
        val route = com.powerfast.core.net.ProxyChooser.route(t.proxyName, s.proxy, s.proxies.map { com.powerfast.core.net.NamedProxy(it.name, it.spec) })
        val base = com.powerfast.core.transport.OkHttpTransport(http, route)
        return com.powerfast.core.transport.DecoratingTransport(base, headersFor(t, url) + extraHeaders)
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
        val s = extras.apply(Mapping.settingsFrom(e, SecretBox.decrypt(e?.proxyCipher) ?: memoryProxy, SecretBox.decrypt(e?.proxiesCipher) ?: memoryProxies))
        cachedSettings = s
        return s
    }

    fun settingsNow(): Settings = cachedSettings ?: loadSettings()

    @Volatile var memoryProxy: String? = null
    @Volatile var memoryProxies: String? = null

    fun saveSettings(s: Settings) {
        val cipher = s.proxy?.let { SecretBox.encrypt(it) }
        memoryProxy = if (s.proxy != null && cipher == null) s.proxy else null
        val list = Mapping.proxiesJson(s.proxies)
        val listCipher = list?.let { SecretBox.encrypt(it) }
        memoryProxies = if (list != null && listCipher == null) list else null
        settingsDao.put(Mapping.entityFrom(s, cipher, listCipher))
        cachedSettings = s
        extras.save(s)
    }

    /**
     * Request headers of [t]. Cookie/Authorization go only to the host of the task's primary source: a mirror on
     * another host never receives the user's login (credentials stay with the site they belong to).
     */
    fun headersFor(t: TaskEntity, url: String = t.url): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        out["User-Agent"] = settingsNow().userAgent ?: DEFAULT_USER_AGENT
        out.putAll(Mapping.fromJson(t.headersJson))
        val primary = runCatching { dao.sources(t.id).firstOrNull { it.mirrorRank == 0 }?.url }.getOrNull() ?: t.url
        val sameHost = com.powerfast.core.util.UrlKey.host(primary) == com.powerfast.core.util.UrlKey.host(url)
        if (sameHost) {
            out.putAll(Mapping.fromJson(SecretBox.decrypt(t.secretHeaders)))
            memorySecrets[t.id]?.let { out.putAll(it) }
        }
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
        if (hosts.hasForegroundService) {
            val hostedCount = works.sumOf { w -> runCatching { w.activeCount() }.getOrDefault(0) }
            val hostedSpeed = works.sumOf { w -> runCatching { w.bytesPerSecond() }.getOrDefault(0L) }
            notifier.updateForeground(ids.size + hostedCount, live.totalSpeed() + hostedSpeed)
        }
        if (ids.isEmpty() || cachedSettings?.notifyProgress == false) return
        for (id in ids) {
            val t = dao.get(id) ?: continue
            val e = live.get(id) ?: continue
            val state = Mapping.enumOr(t.state, DownloadState.RUNNING)
            if (state == DownloadState.PAUSED || state == DownloadState.CANCELLED) continue
            notifier.progress(t, state, e.downloaded(), e.bps)
        }
    }

    companion object {
        const val SPACE_WATCH_SECONDS = 15
        const val DEFAULT_USER_AGENT = "PowerFastDownloader/0.1 (Android)"
    }
}
