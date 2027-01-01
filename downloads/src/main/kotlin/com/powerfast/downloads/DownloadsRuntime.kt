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
    /**
     * Audit ENGINE-13 (ANDROID-3): main.db is checked (quick_check), opened and migrated on first use, never in the
     * constructor: the runtime is created on the main thread (Application.onCreate, receivers, services). [start]
     * touches it first on the scheduler thread; every other caller waits for that open (synchronized lazy).
     */
    private val opened by lazy {
        // A full phone is waited for (with a notice): the download list must not be replaced by an empty one for that.
        DownloadsDatabase.openWithRecovery(
            context,
            waiting = com.powerfast.downloads.db.OpenWait(
                freeBytes = { runCatching { android.os.StatFs(context.filesDir.path).availableBytes }.getOrDefault(-1) },
                onFull = { runCatching { notifier.storageFullNotice() } },
            ),
        )
    }
    val db: DownloadsDatabase get() = opened.first
    /** AR-10: what the start-up database check found (corrupt main.db moved aside, queue rebuilt). */
    val openReport: DownloadsDatabase.OpenReport get() = opened.second
    @Volatile var recoveryNote: String? = null
        private set
    val dao: com.powerfast.downloads.db.TaskDao by lazy { db.tasks() }
    val settingsDao: com.powerfast.downloads.db.SettingsDao by lazy { db.settings() }
    val events: EventLog by lazy { EventLog(db.events()) }
    val alarms = Alarms(context)
    val sources = SourceSwitcher(this)
    val overrides = OverrideStore(context)

    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val brain = Executors.newSingleThreadExecutor { r -> Thread(r, "pf-scheduler").apply { isDaemon = true } }.asCoroutineDispatcher()

    /** Guards read-modify-write of task rows against each other and against journal commits. */
    val dbLock = Any()

    // ---- R1a team B: options store, power state, kill forensics ----
    val extras = com.powerfast.downloads.r1ab.ExtrasStore(context)
    val power = com.powerfast.downloads.r1ab.PowerMonitor(context) { kick() }
    val forensics = com.powerfast.downloads.r1ab.KillForensics(context, extras)
    /** Unique features: learned sites, second network path, idle and polite speed, keep in sync. */
    val unique = com.powerfast.downloads.unique.UniqueRuntime(this)
    val ideas = com.powerfast.downloads.ideas.Ideas(this)
    /** Jobs on parts of files: pick from a remote ZIP, repair, update, clip. */
    val files = com.powerfast.downloads.unique.FileTools(this)
    val extrasApi: com.powerfast.model.DownloadsExtrasApi by lazy { com.powerfast.downloads.r1ab.ExtrasApiImpl(this) }

    private val baseHttp: OkHttpClient = OkHttpClient.Builder().followRedirects(true).followSslRedirects(true).build()
    @Volatile private var tlsHttp: Pair<String, OkHttpClient>? = null

    /** The shared client with the minimum TLS version of the options (A-0261); TLS 1.0/1.1 are never offered. */
    val http: OkHttpClient
        get() {
            val min = com.powerfast.core.r1ab.TlsChoice.normalize(extras.now().minTls)
            tlsHttp?.let { (m, c) -> if (m == min) return c }
            val versions = com.powerfast.core.r1ab.TlsChoice.versions(min).map { okhttp3.TlsVersion.forJavaName(it) }.toTypedArray()
            val spec = okhttp3.ConnectionSpec.Builder(okhttp3.ConnectionSpec.MODERN_TLS).tlsVersions(*versions).build()
            val c = baseHttp.newBuilder().connectionSpecs(listOf(spec, okhttp3.ConnectionSpec.CLEARTEXT)).build()
            tlsHttp = min to c
            return c
        }

    /** A-0027: the per-host profile for [url], if any. */
    fun hostProfile(url: String): com.powerfast.model.HostProfile? =
        com.powerfast.core.r1ab.HostMatch.first(url, extras.now().hostProfiles) { it.pattern }

    /** The task's own speed limit, else the limit of its host profile (A-0027). */
    fun effectiveTaskLimit(t: TaskEntity?): Long? = t?.speedLimit ?: t?.let { hostProfile(it.url)?.speedLimitBytesPerSecond }

    /** B-0541: the readable form of a server-given name when the option is on (the extension never changes). */
    fun pretty(name: String): String =
        if (extras.now().beautifyNames) FileNames.sanitize(com.powerfast.core.r1ab.NameBeautifier.beautify(name)) else name

    /** File-system type where partial files are written, from /proc/mounts (A-0091); null if unknown. */
    fun workingFsType(): String? = try {
        com.powerfast.core.r1ab.Fat32.fsTypeFor(publisher.tempDir().canonicalPath, java.io.File("/proc/mounts").readText())
    } catch (e: Exception) {
        null
    }
    val globalLimiter = RateLimiter(0)
    val live = LiveProgress()
    val notifier = Notifier(context)
    val publisher = Publisher(context)
    val scheduler = Scheduler(this, scope, brain)
    /** Counts the changes of the default network, for hosted engines that follow the network rule ([Downloads.networkChanges]). */
    val networkChanges = kotlinx.coroutines.flow.MutableStateFlow(0L)
    val network = NetworkMonitor(context) { scheduler.kick(); networkChanges.value += 1 }
    val hosts = HostManager(
        context,
        onAttached = { scheduler.kick(); worksAttached() },
        onAllDetached = { scheduler.stopAll(TaskRunner.Stop.HOST_LOST); worksReleased(); scheduler.kick() },
    )
    val sharedTransport: Transport by lazy { SettingsTransport(this) }

    /** Other engines hosted by the service (torrent; R1b). */
    val works = CopyOnWriteArrayList<HostedWork>()

    /** Hosted-work callbacks in the order they happened (attach / release / proxy; MODULES-03). */
    private val workCalls by lazy { SerialRunner(scope) }

    fun registerWork(work: HostedWork) {
        if (!works.addIfAbsent(work)) return
        // The proxy is delivered first, so a hosted engine never starts before it knows the route (ADR-019).
        workCalls.submit { work.onProxy(settingsNow().proxy) }
        workCalls.submit { if (hosts.ready) work.onHostAttached() }
        scope.launch { work.needsHost.collect { scheduler.kick() } }
    }

    fun worksNeedHost(): Boolean = works.any { it.needsHost.value }

    /** What the hosted engines wait for; the scheduler plans a wake-up of the app for it. */
    fun worksWait(): NetworkWait = NetworkWait.of(works.map { runCatching { it.networkWait() }.getOrDefault(NetworkWait.NONE) })

    private fun worksAttached() {
        for (w in works) workCalls.submit { w.onHostAttached() }
    }

    private fun worksReleased() {
        for (w in works) workCalls.submit { w.onHostReleased() }
    }

    /** Settings changed: proxy to hosted work (ADR-019); the budget follows on the next tick. */
    fun onSettingsChanged(old: Settings, next: Settings) {
        if (old.proxy != next.proxy) for (w in works) workCalls.submit { w.onProxy(next.proxy) }
    }

    /**
     * ADR-017 budget for hosted work: the whole global limit while no HTTP transfer runs, half of it otherwise
     * (the HTTP transfers share the other half through [globalLimiter]). Null = no limit.
     */
    private fun hostedBudget(): Long? {
        val limit = unique.globalLimit(cachedSettings?.globalSpeedLimitBytesPerSecond ?: 0).takeIf { it > 0 } ?: return null
        return if (activeCount() > 0) (limit / 2).coerceAtLeast(1024) else limit
    }
    val api: DownloadsApi by lazy { DownloadsApiImpl(this) }

    /** Secret headers that could not be encrypted (Keystore unusable): kept in memory only, never on disk. */
    val memorySecrets = ConcurrentHashMap<Long, Map<String, String>>()

    @Volatile private var cachedSettings: Settings? = null

    fun start() {
        hosts.estimateBytes = { estimateRemainingBytes() }
        scope.launch(brain) {
            notifier.ensureChannels()
            if (openReport.corrupt) rebuildFromSnapshot()
            runCatching { notifier.clearStorageFullNotice() }
            ensureSettings()
            recoverAfterProcessStart()
            events.info(null, "START", "sdk=${android.os.Build.VERSION.SDK_INT} tasks=${dao.count()}")
            startSnapshots()
            network.start()
            power.start()
            unique.start()
            runCatching { files.cleanUp() }
            runCatching { dao.all().map { it.id }.toSet().let { extras.prune(it); ideas.pruneGhosts(it); ideas.pruneOld(it) } }
            scheduler.start()
            scheduler.kick()
        }
        scope.launch {
            var n = 0
            while (true) {
                delay(1_000)
                runCatching { tickNotifications() }
                runCatching { unique.tick() }
                runCatching { ideas.tick() }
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

    private fun estimateRemainingBytes(): Long = try {
        com.powerfast.core.engine.TransferEstimate.remainingBytes(
            dao.inStates(com.powerfast.downloads.engine.Scheduler.WORK_STATES).map { it.totalBytes to it.doneBytes },
            unknownGuess = 0,
        )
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

    /** The task's network route with none of its headers, cookies or login. */
    fun plainTransport(t: TaskEntity?): com.powerfast.core.transport.Transport {
        val s = settingsNow()
        val route = com.powerfast.core.net.ProxyChooser.route(t?.proxyName, s.proxy, s.proxies.map { com.powerfast.core.net.NamedProxy(it.name, it.spec) })
        return com.powerfast.core.transport.OkHttpTransport(http, route)
    }

    /** Transport for [t] fetching [url] with the task's route; secret headers only to the task's primary host. */
    fun transportFor(t: TaskEntity, url: String = t.url, extraHeaders: Map<String, String> = emptyMap(), includeTaskSecrets: Boolean = true): com.powerfast.core.transport.Transport {
        unique.nearby.transportFor(url)?.let { return it }
        val s = settingsNow()
        val route = com.powerfast.core.net.ProxyChooser.route(t.proxyName, s.proxy, s.proxies.map { com.powerfast.core.net.NamedProxy(it.name, it.spec) })
        val base = com.powerfast.core.transport.OkHttpTransport(http, route)
        return com.powerfast.core.transport.DecoratingTransport(base, headersFor(t, url, includeTaskSecrets) + extraHeaders)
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
        globalLimiter.bytesPerSecond = unique.globalLimit(s.globalSpeedLimitBytesPerSecond ?: 0)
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
        val s = Mapping.settingsFrom(e, ProxySecret.plain(e?.proxyCipher, memoryProxy) { SecretBox.decrypt(it) }, SecretBox.decrypt(e?.proxiesCipher) ?: memoryProxies)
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
        settingsDao.put(Mapping.entityFrom(s, ProxySecret.stored(s.proxy, cipher), listCipher))
        cachedSettings = s
    }

    /**
     * Request headers of [t]. Cookie/Authorization go only to the host of the task's primary source: a mirror on
     * another host never receives the user's login (credentials stay with the site they belong to).
     */
    fun headersFor(t: TaskEntity, url: String = t.url, includeTaskSecrets: Boolean = true): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        // A-0268/A-0027: host profile, else the global choice, else the app's own value; the task's own header wins.
        val profile = hostProfile(url)
        out["User-Agent"] = com.powerfast.core.r1ab.UserAgents.resolve(profile?.userAgent ?: extras.now().userAgent, DEFAULT_USER_AGENT)
        val user = profile?.username
        val pass = profile?.password
        if (user != null && pass != null) out["Authorization"] = com.powerfast.core.r1ab.HostMatch.basic(user, pass)
        out.putAll(Mapping.fromJson(t.headersJson))
        val primary = runCatching { dao.sources(t.id).firstOrNull { it.mirrorRank == 0 }?.url }.getOrNull() ?: t.url
        val sameHost = com.powerfast.core.util.UrlKey.host(primary) == com.powerfast.core.util.UrlKey.host(url)
        if (sameHost && includeTaskSecrets) {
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
        return pretty(FileNames.sanitize(FileNames.withExtension(FileNames.sanitize(raw), publisher.extensionFor(mime))))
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
        runCatching { com.powerfast.downloads.r1ac.R1acRuntimeHooks.tick(this, ids) }
        if (hosts.hasForegroundService) {
            // r1b: torrents and stream jobs count too (HostedWork.activeCount / bytesPerSecond).
            var hostedActive = 0
            var hostedSpeed = 0L
            for (w in works) {
                hostedActive += runCatching { w.activeCount() }.getOrDefault(0).coerceAtLeast(0)
                hostedSpeed += runCatching { w.bytesPerSecond() }.getOrDefault(0L).coerceAtLeast(0L)
            }
            notifier.updateForeground(ids.size + hostedActive, live.totalSpeed() + hostedSpeed, com.powerfast.downloads.r1ac.R1acRuntimeHooks.stats(this, ids))
        }
        if (ids.isEmpty()) return
        for (id in ids) {
            val t = dao.get(id) ?: continue
            val e = live.get(id) ?: continue
            val state = Mapping.enumOr(t.state, DownloadState.RUNNING)
            if (state.name !in com.powerfast.downloads.engine.Scheduler.RUNNING_STATES) continue
            notifier.progress(t, state, e.downloaded(), e.bps)
            // Audit ENGINE-9: the runner may have ended (and cancelled its notification) while this one was built;
            // an ongoing notification posted after that would stay forever.
            if (live.get(id) !== e) notifier.cancelProgress(id)
        }
    }

    companion object {
        const val SPACE_WATCH_SECONDS = 15
        const val DEFAULT_USER_AGENT = "PowerFastDownloader/0.1 (Android)"
    }
}
