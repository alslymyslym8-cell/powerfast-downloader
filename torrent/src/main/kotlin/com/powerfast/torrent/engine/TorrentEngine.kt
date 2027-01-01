package com.powerfast.torrent.engine

import android.content.Context
import android.net.Uri
import android.util.Log
import com.powerfast.torrent.AddTorrentOptions
import com.powerfast.torrent.EncryptionMode
import com.powerfast.torrent.EngineState
import com.powerfast.torrent.EngineStatus
import com.powerfast.torrent.FilePriority
import com.powerfast.torrent.PeerTransport
import com.powerfast.torrent.PeerView
import com.powerfast.torrent.PiecesView
import com.powerfast.torrent.SeedingOverride
import com.powerfast.torrent.TorrentApi
import com.powerfast.torrent.TorrentEngineControl
import com.powerfast.torrent.TorrentError
import com.powerfast.torrent.TorrentErrorKind
import com.powerfast.torrent.TorrentException
import com.powerfast.torrent.TorrentFileInfo
import com.powerfast.torrent.TorrentItem
import com.powerfast.torrent.TorrentMetadata
import com.powerfast.torrent.TorrentSettings
import com.powerfast.torrent.TorrentSource
import com.powerfast.torrent.TorrentState
import com.powerfast.torrent.TrackerView
import com.powerfast.torrent.android.NetworkWatcher
import com.powerfast.torrent.android.TorrentPublisher
import com.powerfast.torrent.android.WatchFolderScanner
import com.powerfast.torrent.logic.Eta
import com.powerfast.torrent.logic.MagnetLink
import com.powerfast.torrent.logic.NetworkDecision
import com.powerfast.torrent.logic.NetworkGate
import com.powerfast.torrent.logic.PieceMap
import com.powerfast.torrent.logic.PriorityMapping
import com.powerfast.torrent.logic.ProxyPlan
import com.powerfast.torrent.logic.SeedDecision
import com.powerfast.torrent.logic.SeedingInput
import com.powerfast.torrent.logic.SeedingRules
import com.powerfast.torrent.logic.SessionConfig
import com.powerfast.torrent.logic.SettingsCodec
import com.powerfast.torrent.logic.TorrentNames
import com.powerfast.torrent.logic.TorrentRecord
import com.powerfast.torrent.logic.TorrentStore
import com.powerfast.torrent.logic.TrackerRules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.libtorrent4j.AddTorrentParams
import org.libtorrent4j.AlertListener
import org.libtorrent4j.ErrorCode
import org.libtorrent4j.LibTorrent
import org.libtorrent4j.Priority
import org.libtorrent4j.SessionHandle
import org.libtorrent4j.SessionManager
import org.libtorrent4j.SessionParams
import org.libtorrent4j.SettingsPack
import org.libtorrent4j.TorrentFlags
import org.libtorrent4j.TorrentHandle
import org.libtorrent4j.TorrentInfo
import org.libtorrent4j.TorrentStatus
import org.libtorrent4j.Vectors
import org.libtorrent4j.alerts.Alert
import org.libtorrent4j.alerts.AlertType
import org.libtorrent4j.alerts.SaveResumeDataAlert
import org.libtorrent4j.alerts.TorrentAlert
import org.libtorrent4j.alerts.TorrentErrorAlert
import org.libtorrent4j.swig.error_code
import org.libtorrent4j.swig.libtorrent
import org.libtorrent4j.swig.load_torrent_limits
import org.libtorrent4j.swig.peer_info
import org.libtorrent4j.swig.settings_pack
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

private typealias BT = settings_pack.bool_types
private typealias IT = settings_pack.int_types
private typealias ST = settings_pack.string_types

/**
 * libtorrent session for PowerFast (ADR-007). One instance per process, in the main process; the downloads
 * service owns its lifetime through [TorrentEngineControl]. Every native call runs on one dedicated thread
 * ([lt]); alerts arrive on libtorrent4j's alert thread and only touch thread-safe state.
 */
class TorrentEngine(
    context: Context,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    /** r1b: publisher of finished files; null = the module's own [TorrentPublisher]. */
    publisherOverride: com.powerfast.torrent.TorrentFilePublisher? = null,
    /** R35: the app's monthly amount of mobile data beside Wi-Fi; null = the feature stays off. */
    private val mobileBudget: com.powerfast.torrent.MobileBudget? = null,
) : TorrentApi, TorrentEngineControl {

    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("pf_torrent_settings", Context.MODE_PRIVATE)
    private val settingsState = MutableStateFlow(SettingsCodec.decode(prefs.all.mapValues { it.value.toString() }))
    override val settings: Flow<TorrentSettings> = settingsState.asStateFlow()
    val networkRule: com.powerfast.model.NetworkRule get() = settingsState.value.networkRule

    // r1b: records live in Room (torrent.db); the file store stays the fallback if the database cannot be opened.
    private val store = TorrentStore(
        File(app.filesDir, "torrent"),
        runCatching { com.powerfast.torrent.data.RoomRecordTable.open(app) as com.powerfast.torrent.logic.TorrentRecordTable }
            .onFailure { Log.e("PfTorrent", "torrent.db unavailable, using files", it) }
            .getOrNull(),
    )
    private val saveRoot = File(app.getExternalFilesDir(null) ?: app.filesDir, "torrents")
    private val cacheDir = File(app.cacheDir, "torrent").apply { mkdirs() }
    private val network = NetworkWatcher(app)
    private val publisher: com.powerfast.torrent.TorrentFilePublisher = publisherOverride ?: TorrentPublisher(app)
    private val watcher = WatchFolderScanner(app, this)

    private val lt = Executors.newSingleThreadExecutor { r -> Thread(r, "pf-torrent").apply { isDaemon = true } }
        .asCoroutineDispatcher()

    @Volatile private var session: SessionManager? = null
    @Volatile private var config: SessionConfig? = null
    private val handles = ConcurrentHashMap<String, TorrentHandle>()
    private val records = ConcurrentHashMap<String, TorrentRecord>()
    private val errors = ConcurrentHashMap<String, TorrentError>()
    private val pendingPriorities = ConcurrentHashMap<String, Map<Int, FilePriority>>()
    private val inspected = ConcurrentHashMap<String, ByteArray>()
    private val meteredPaused = ConcurrentHashMap.newKeySet<String>()
    private val lastItems = ConcurrentHashMap<String, TorrentItem>()
    private val pendingSaves = AtomicInteger(0)
    private val unique = TorrentUnique()
    private val index by lazy { DhtIndex(app, scope, cacheDir) }
    @Volatile private var peerRules = com.powerfast.torrent.logic.PeerRules.parse("")
    private var ticks = 0L

    private val itemsState = MutableStateFlow<List<TorrentItem>>(emptyList())
    override val torrents: Flow<List<TorrentItem>> = itemsState.asStateFlow()
    private val statusState = MutableStateFlow(EngineStatus(EngineState.STOPPED))
    override val status: StateFlow<EngineStatus> = statusState.asStateFlow()
    private val activeState = MutableStateFlow(false)
    override val hasActiveWork: StateFlow<Boolean> = activeState.asStateFlow()

    private val sitePrefs = app.getSharedPreferences("pf_torrent_sites", Context.MODE_PRIVATE)
    private val siteProfilesState = MutableStateFlow(com.powerfast.torrent.logic.SiteProfiles.decode(sitePrefs.getString("profiles", null)))
    override val siteProfiles: Flow<List<com.powerfast.torrent.logic.TorrentSiteProfile>> = siteProfilesState.asStateFlow()

    override suspend fun setSiteProfiles(profiles: List<com.powerfast.torrent.logic.TorrentSiteProfile>) {
        val clean = profiles.mapNotNull { p ->
            val host = com.powerfast.torrent.logic.SiteProfiles.normalisePattern(p.hostPattern)
            if (host.isEmpty()) null else p.copy(hostPattern = host, name = p.name.ifBlank { host })
        }
        sitePrefs.edit().putString("profiles", com.powerfast.torrent.logic.SiteProfiles.encode(clean)).apply()
        siteProfilesState.value = clean
    }

    private val proxyState = MutableStateFlow<String?>(null)
    @Volatile private var budgetDown: Long? = null
    @Volatile private var budgetUp: Long? = null
    @Volatile private var wanted = false
    private var reconcileJob: Job? = null
    private var pollJob: Job? = null

    init {
        store.cleanTemp()
        store.ids().forEach { id -> store.readRecord(id)?.let { records[id] = it } }
        publishItems()
    }

    // ---------------------------------------------------------------- control hooks

    override suspend fun start() {
        wanted = true
        network.start()
        if (reconcileJob == null) {
            @OptIn(kotlinx.coroutines.FlowPreview::class)
            reconcileJob = scope.launch {
                combine(network.snapshot, settingsState, proxyState) { n, s, p -> Triple(n, s, p) }
                    .debounce(300)
                    .collect { withContext(lt) { reconcile() } }
            }
        }
        withContext(lt) { reconcile() }
        watcher.start()
    }

    override suspend fun stop() {
        wanted = false
        watcher.stop()
        reconcileJob?.cancel()
        reconcileJob = null
        withContext(lt) { stopSession(EngineState.STOPPED, null) }
        network.stop()
    }

    override suspend fun checkpoint() = withContext(lt) {
        for (th in handles.values) {
            runCatching { if (th.isValid && th.needSaveResumeData()) requestSave(th) }
        }
    }

    override fun applyRateBudget(downloadBytesPerSecond: Long?, uploadBytesPerSecond: Long?) {
        if (budgetDown == downloadBytesPerSecond && budgetUp == uploadBytesPerSecond) return
        budgetDown = downloadBytesPerSecond
        budgetUp = uploadBytesPerSecond
        scope.launch(lt) {
            val sm = session ?: return@launch
            val s = settingsState.value
            val sp = SettingsPack()
            sp.setInteger(IT.download_rate_limit.swigValue(), SessionConfig.rate(s.downloadLimit, budgetDown))
            sp.setInteger(IT.upload_rate_limit.swigValue(), SessionConfig.rate(s.uploadLimit, budgetUp))
            sm.applySettings(sp)
        }
    }

    override suspend fun setProxy(proxy: String?) {
        proxyState.value = proxy
        if (wanted) withContext(lt) { reconcile() }
    }

    // ---------------------------------------------------------------- session lifecycle (lt thread only)

    private fun reconcile() {
        val s = settingsState.value
        if (!wanted) return stopSession(EngineState.STOPPED, null)
        network.both(s.enabled && s.bothNetworks && mobileBudget?.allowed() == true)
        peerRules = if (s.peerRulesOn) runCatching { com.powerfast.torrent.logic.PeerRules.parse(s.peerRules) }.getOrDefault(peerRules) else com.powerfast.torrent.logic.PeerRules.parse("")
        if (!s.enabled) return stopSession(EngineState.DISABLED, TorrentError(TorrentErrorKind.DISABLED))
        val plan = ProxyPlan.from(proxyState.value)
        if (plan is ProxyPlan.Refused) {
            // ADR-019 SR-7: never connect directly when the proxy cannot be honoured.
            return stopSession(EngineState.REFUSED, TorrentError(TorrentErrorKind.PROXY_UNSUPPORTED, plan.reason))
        }
        val decision = NetworkGate.decide(s.networkRule, s.bindToNetwork, network.snapshot.value)
        if (decision is NetworkDecision.Blocked) {
            return stopSession(EngineState.WAITING_NETWORK, TorrentError(TorrentErrorKind.NETWORK_RULE, decision.reason.name))
        }
        val allowed = decision as NetworkDecision.Allowed
        val next = SessionConfig.build(s, plan, allowed, budgetDown, budgetUp)
        val current = config
        val sm = session
        if (sm == null) {
            startSession(next)
        } else if (current != next) {
            if (current == null || current.proxy != next.proxy || current.listenInterfaces != next.listenInterfaces ||
                current.outgoingInterfaces != next.outgoingInterfaces
            ) {
                // Proxy or binding changed: rebuild the session so no socket of the old route survives.
                stopSession(EngineState.STARTING, null)
                startSession(next)
            } else {
                val sp = SettingsPack()
                fill(sp, next)
                sm.applySettings(sp)
                config = next
                handles.values.forEach { applyPerTorrent(it, records[idOf(it)], keepRunState = true) }
            }
        }
    }

    private fun startSession(c: SessionConfig) {
        listenPortSeen = 0
        listenFailure = null
        statusState.value = EngineStatus(EngineState.STARTING)
        val sp = SettingsPack()
        fill(sp, c)
        val sm = SessionManager(false)
        sm.addListener(listener)
        try {
            sm.start(SessionParams(sp))
        } catch (t: Throwable) {
            Log.e(TAG, "session start failed", t)
            statusState.value = EngineStatus(EngineState.STOPPED, TorrentError(TorrentErrorKind.ENGINE, t.message))
            return
        }
        val mismatch = verify(sm.settings(), c)
        if (mismatch != null) {
            sm.stop()
            statusState.value = EngineStatus(EngineState.REFUSED,
                TorrentError(TorrentErrorKind.PROXY_UNSUPPORTED, "libtorrent did not accept $mismatch"))
            return
        }
        session = sm
        config = c
        if (unique.blocked.isNotEmpty()) unique.apply(sm)
        restoreAll(sm)
        statusState.value = EngineStatus(EngineState.RUNNING, libtorrentVersion = runCatching { LibTorrent.version() }.getOrNull())
        pollJob?.cancel()
        pollJob = scope.launch {
            while (isActive) {
                withContext(lt) { poll() }
                delay(1000)
            }
        }
    }

    private fun stopSession(state: EngineState, error: TorrentError?) {
        pollJob?.cancel()
        pollJob = null
        val sm = session
        if (sm != null) {
            pendingSaves.set(0)
            for (th in handles.values) runCatching { if (th.isValid) requestSave(th) }
            val deadline = System.currentTimeMillis() + 5000
            while (pendingSaves.get() > 0 && System.currentTimeMillis() < deadline) Thread.sleep(50)
            sm.removeListener(listener)
            runCatching { sm.stop() }
            session = null
            config = null
            handles.clear()
        }
        for ((id, item) in lastItems) {
            lastItems[id] = item.copy(
                state = if (state == EngineState.WAITING_NETWORK) TorrentState.WAITING_NETWORK else TorrentState.PAUSED,
                downloadRate = 0, uploadRate = 0, peers = 0, seeds = 0, etaSeconds = null,
            )
        }
        activeState.value = false
        statusState.value = EngineStatus(state, error)
        publishItems()
    }

    /** Copies [c] into a SettingsPack; every proxy-critical value is set explicitly, never left to defaults. */
    private fun fill(sp: SettingsPack, c: SessionConfig) {
        fun b(k: BT, v: Boolean) { sp.setBoolean(k.swigValue(), v) }
        fun i(k: IT, v: Int) { sp.setInteger(k.swigValue(), v) }
        fun s(k: ST, v: String) { sp.setString(k.swigValue(), v) }
        s(ST.listen_interfaces, c.listenInterfaces)
        s(ST.outgoing_interfaces, c.outgoingInterfaces)
        b(BT.enable_dht, c.enableDht)
        b(BT.enable_lsd, c.enableLsd)
        b(BT.enable_upnp, c.enableUpnp)
        b(BT.enable_natpmp, c.enableNatpmp)
        b(BT.enable_incoming_tcp, c.enableIncomingTcp)
        b(BT.enable_incoming_utp, c.enableIncomingUtp)
        b(BT.enable_outgoing_utp, c.enableOutgoingUtp)
        b(BT.enable_outgoing_tcp, c.enableOutgoingTcp)
        b(BT.anonymous_mode, c.anonymousMode)
        b(BT.validate_https_trackers, true)
        b(BT.ssrf_mitigation, true)
        b(BT.dont_count_slow_torrents, false) // A-0370: never more than K active downloads
        b(BT.prefer_rc4, false)
        val (policy, level) = when (c.encryption) {
            EncryptionMode.PREFER -> settings_pack.enc_policy.pe_enabled.swigValue() to settings_pack.enc_level.pe_both.swigValue()
            EncryptionMode.REQUIRE -> settings_pack.enc_policy.pe_forced.swigValue() to settings_pack.enc_level.pe_both.swigValue()
            EncryptionMode.DISABLE -> settings_pack.enc_policy.pe_disabled.swigValue() to settings_pack.enc_level.pe_both.swigValue()
        }
        i(IT.in_enc_policy, policy)
        i(IT.out_enc_policy, policy)
        i(IT.allowed_enc_level, level)
        i(IT.download_rate_limit, c.downloadRateLimit)
        i(IT.upload_rate_limit, c.uploadRateLimit)
        i(IT.active_downloads, c.activeDownloads)
        i(IT.active_seeds, c.activeSeeds)
        i(IT.active_limit, c.activeLimit)
        i(IT.connections_limit, c.connectionsLimit)
        i(IT.alert_queue_size, 4000)
        s(ST.user_agent, c.userAgent)
        // R20: peers of an I2P torrent are never mixed with ordinary ones, which would show this phone's address.
        b(BT.allow_i2p_mixed, false)
        i(IT.i2p_port, c.i2pPort)
        s(ST.i2p_hostname, if (c.i2pPort > 0) "127.0.0.1" else "")
        when (val p = c.proxy) {
            is ProxyPlan.Proxied -> {
                val auth = p.username != null
                val type = when (p.type) {
                    ProxyPlan.Proxied.Type.SOCKS5 -> if (auth) settings_pack.proxy_type_t.socks5_pw else settings_pack.proxy_type_t.socks5
                    ProxyPlan.Proxied.Type.HTTP -> if (auth) settings_pack.proxy_type_t.http_pw else settings_pack.proxy_type_t.http
                }
                i(IT.proxy_type, type.swigValue())
                s(ST.proxy_hostname, p.host)
                i(IT.proxy_port, p.port)
                s(ST.proxy_username, p.username ?: "")
                s(ST.proxy_password, p.password ?: "")
                b(BT.proxy_hostnames, true)
                b(BT.proxy_peer_connections, true)
                b(BT.proxy_tracker_connections, true)
            }
            else -> {
                i(IT.proxy_type, settings_pack.proxy_type_t.none.swigValue())
                s(ST.proxy_hostname, "")
                s(ST.proxy_username, "")
                s(ST.proxy_password, "")
            }
        }
    }

    /** Reads the live settings back; returns the first proxy-critical key that differs, or null. */
    private fun verify(live: SettingsPack, c: SessionConfig): String? {
        fun b(k: BT) = live.getBoolean(k.swigValue())
        val checks = mutableListOf(
            "enable_dht" to (b(BT.enable_dht) == c.enableDht),
            "enable_lsd" to (b(BT.enable_lsd) == c.enableLsd),
            "enable_upnp" to (b(BT.enable_upnp) == c.enableUpnp),
            "enable_natpmp" to (b(BT.enable_natpmp) == c.enableNatpmp),
            "enable_incoming_tcp" to (b(BT.enable_incoming_tcp) == c.enableIncomingTcp),
            "enable_incoming_utp" to (b(BT.enable_incoming_utp) == c.enableIncomingUtp),
            "enable_outgoing_utp" to (b(BT.enable_outgoing_utp) == c.enableOutgoingUtp),
            "allow_i2p_mixed" to !b(BT.allow_i2p_mixed),
        )
        val p = c.proxy
        if (p is ProxyPlan.Proxied) {
            checks += "proxy_hostname" to (live.getString(ST.proxy_hostname.swigValue()) == p.host)
            checks += "proxy_port" to (live.getInteger(IT.proxy_port.swigValue()) == p.port)
            checks += "proxy_type" to (live.getInteger(IT.proxy_type.swigValue()) != settings_pack.proxy_type_t.none.swigValue())
            checks += "proxy_peer_connections" to b(BT.proxy_peer_connections)
            checks += "proxy_tracker_connections" to b(BT.proxy_tracker_connections)
            checks += "proxy_hostnames" to b(BT.proxy_hostnames)
        }
        return checks.firstOrNull { !it.second }?.first
    }

    private fun restoreAll(sm: SessionManager) {
        val sh = SessionHandle(sm.swig())
        for (id in store.ids()) {
            val bytes = store.readResume(id) ?: continue
            try {
                val ec = error_code()
                val p = libtorrent.read_resume_data_ex(Vectors.bytes2byte_vector(bytes), ec)
                if (ec.value() != 0) {
                    errors[id] = TorrentError(TorrentErrorKind.ENGINE, "resume data unreadable: ${ec.message()}")
                    continue
                }
                val rec = records.getOrPut(id) { TorrentRecord(id, System.currentTimeMillis(), savePath = File(saveRoot, id).path) }
                val atp = AddTorrentParams(p)
                prepareForAdd(atp, rec)
                val err = ErrorCode(error_code())
                val th = sh.addTorrent(atp, err)
                if (err.isError || !th.isValid) {
                    errors[id] = TorrentError(TorrentErrorKind.ENGINE, err.message)
                    continue
                }
                handles[id] = th
                applyPerTorrent(th, rec, keepRunState = false)
            } catch (t: Throwable) {
                Log.e(TAG, "restore $id failed", t)
                errors[id] = TorrentError(TorrentErrorKind.ENGINE, t.message)
            }
        }
    }

    /** Every torrent is added paused and unmanaged, then fixed (web seeds, limits) and only then released. */
    private fun prepareForAdd(atp: AddTorrentParams, rec: TorrentRecord) {
        val c = config
        val proxied = c?.proxied == true
        val trackers = atp.trackers
        val tiers = atp.trackerTiers
        val i2p = TrackerRules.goesI2p(trackers, (c?.i2pPort ?: 0) > 0)
        val kept = trackers.indices.filter { i ->
            val u = trackers[i]
            TrackerRules.isSupported(u) && !(proxied && TrackerRules.isUdp(u)) && (!i2p || TrackerRules.isI2p(u))
        }
        if (kept.size != trackers.size) {
            atp.trackers = kept.map { trackers[it] }
            if (tiers.isNotEmpty()) atp.trackerTiers = kept.map { tiers.getOrElse(it) { 0 } }
        }
        if (c?.stripWebSeeds == true || i2p) atp.urlSeeds = emptyList()
        atp.savePath = rec.savePath
        var f = atp.flags
        f = f.or_(TorrentFlags.PAUSED)
        f = f.and_(TorrentFlags.AUTO_MANAGED.inv())
        f = if (c?.pexAllowed == false) f.or_(TorrentFlags.DISABLE_PEX) else f.and_(TorrentFlags.DISABLE_PEX.inv())
        // Set in every case, so that libtorrent never connects this torrent to ordinary peers.
        if (i2p) f = f.or_(org.libtorrent4j.TorrentFlags.I2P_TORRENT)
        atp.flags = f
    }

    /** Applies limits and the run state of [rec] to a handle. */
    private fun applyPerTorrent(th: TorrentHandle, rec: TorrentRecord?, keepRunState: Boolean) {
        if (!th.isValid) return
        val s = settingsState.value
        if (config?.stripWebSeeds == true) runCatching { th.urlSeeds().forEach { th.removeUrlSeed(it) } }
        th.setDownloadLimit(SessionConfig.rate(rec?.downloadLimit, null))
        th.setUploadLimit(SessionConfig.rate(rec?.uploadLimit, null))
        runCatching {
            th.swig().set_max_connections(s.maxConnectionsPerTorrent.coerceIn(2, 500))
            th.swig().set_max_uploads(s.uploadSlotsPerTorrent.coerceIn(1, 100))
        }
        if (keepRunState) return
        val run = rec != null && !rec.userPaused && !rec.stoppedBySeedRule
        if (run) {
            th.setFlags(TorrentFlags.AUTO_MANAGED)
            th.resume()
        } else {
            th.unsetFlags(TorrentFlags.AUTO_MANAGED)
            th.pause()
        }
    }

    private fun requestSave(th: TorrentHandle) {
        pendingSaves.incrementAndGet()
        th.saveResumeData(TorrentHandle.SAVE_INFO_DICT)
    }

    private fun idOf(th: TorrentHandle): String = th.infoHash().toHex()

    // ---------------------------------------------------------------- alerts (alert thread)

    @Volatile private var listenPortSeen = 0
    @Volatile private var listenFailure: String? = null

    private val listener = object : AlertListener {
        override fun types(): IntArray = intArrayOf(
            AlertType.METADATA_RECEIVED.swig(),
            AlertType.TORRENT_FINISHED.swig(),
            AlertType.SAVE_RESUME_DATA.swig(),
            AlertType.SAVE_RESUME_DATA_FAILED.swig(),
            AlertType.TORRENT_ERROR.swig(),
            AlertType.FILE_ERROR.swig(),
            AlertType.STATE_CHANGED.swig(),
            AlertType.TORRENT_PAUSED.swig(),
            AlertType.LISTEN_FAILED.swig(),
            AlertType.LISTEN_SUCCEEDED.swig(),
            AlertType.DHT_SAMPLE_INFOHASHES.swig(),
        )

        override fun alert(alert: Alert<*>) {
            try {
                when (alert.type()) {
                    AlertType.SAVE_RESUME_DATA -> {
                        pendingSaves.decrementAndGet()
                        val params = (alert as SaveResumeDataAlert).params()
                        val id = params.infoHashes.best.toHex()
                        if (records.containsKey(id)) store.writeResume(id, AddTorrentParams.writeResumeDataBuf(params))
                    }
                    AlertType.SAVE_RESUME_DATA_FAILED -> pendingSaves.decrementAndGet()
                    AlertType.METADATA_RECEIVED -> {
                        val th = (alert as TorrentAlert<*>).handle()
                        scope.launch(lt) { onMetadata(th) }
                    }
                    AlertType.TORRENT_FINISHED -> {
                        val th = (alert as TorrentAlert<*>).handle()
                        // Seeding off must upload 0 bytes after completion (A-0380): decide right away.
                        scope.launch(lt) { evaluateSeeding(idOf(th), th, immediate = true) }
                        scope.launch(Dispatchers.IO) { onFinished(idOf(th)) }
                    }
                    AlertType.TORRENT_ERROR -> {
                        val a = alert as TorrentErrorAlert
                        errors[idOf(a.handle())] = TorrentError(TorrentErrorKind.STORAGE, a.error().message)
                    }
                    AlertType.FILE_ERROR -> {
                        val th = (alert as TorrentAlert<*>).handle()
                        errors[idOf(th)] = TorrentError(TorrentErrorKind.STORAGE, alert.message())
                    }
                    AlertType.STATE_CHANGED, AlertType.TORRENT_PAUSED -> {
                        val th = (alert as TorrentAlert<*>).handle()
                        if (th.isValid && th.needSaveResumeData()) requestSave(th)
                    }
                    AlertType.LISTEN_FAILED -> {
                        Log.w(TAG, alert.message())
                        // ADM-0226: shown in Settings > Torrent unless another socket is already open.
                        if (listenPortSeen <= 0) listenFailure = alert.message()
                    }
                    AlertType.DHT_SAMPLE_INFOHASHES -> index.onAlert(alert as org.libtorrent4j.alerts.DhtSampleInfohashesAlert)
                    AlertType.LISTEN_SUCCEEDED -> {
                        val port = (alert as org.libtorrent4j.alerts.ListenSucceededAlert).port()
                        if (port > 0) {
                            listenPortSeen = port
                            listenFailure = null
                        }
                    }
                    else -> {}
                }
            } catch (t: Throwable) {
                Log.e(TAG, "alert ${alert.type()} failed", t)
            }
        }
    }

    private fun onMetadata(th: TorrentHandle) {
        if (!th.isValid) return
        val id = idOf(th)
        val ti = th.torrentFile() ?: return
        sanitiseNames(th, ti)
        pendingPriorities.remove(id)?.let { chosen ->
            th.prioritizeFiles(priorityArray(ti, chosen))
        }
        applyEdgePieces(th)
        requestSave(th)
    }

    /** Renames every file whose torrent path is not safe (TC-01148); libtorrent then writes only sanitised paths. */
    private fun sanitiseNames(th: TorrentHandle, ti: TorrentInfo) {
        val fs = ti.files()
        val raw = (0 until fs.numFiles()).map { fs.filePath(it) }
        val clean = TorrentNames.fileList(raw)
        for (i in raw.indices) {
            if (fs.padFileAt(i)) continue
            if (clean[i] != raw[i].replace('\\', '/')) th.renameFile(i, clean[i])
        }
    }

    /**
     * A-0347 "play while downloading": with sequential download on, the first and last pieces of every wanted
     * file get top priority ([com.powerfast.torrent.logic.EdgePieces]). lt thread only. Other piece priorities
     * are left to the file priorities.
     */
    private fun applyEdgePieces(th: TorrentHandle, sequential: Boolean? = null) {
        try {
            if (!th.isValid) return
            val ti = th.torrentFile() ?: return
            val seq = sequential ?: th.status(true).flags().and_(TorrentFlags.SEQUENTIAL_DOWNLOAD).non_zero()
            if (!seq) return
            val fs = ti.files()
            val prios = th.filePriorities()
            val spans = (0 until fs.numFiles()).map { i ->
                com.powerfast.torrent.logic.EdgePieces.FileSpan(
                    offset = fs.fileOffset(i),
                    size = fs.fileSize(i),
                    wanted = !fs.padFileAt(i) && prios.getOrNull(i) != Priority.IGNORE,
                )
            }
            val top = Priority.fromSwig(7)
            for (p in com.powerfast.torrent.logic.EdgePieces.forTorrent(spans, ti.pieceLength(), ti.numPieces())) {
                th.piecePriority(p, top)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "edge pieces failed", t)
        }
    }

    private fun priorityArray(ti: TorrentInfo, chosen: Map<Int, FilePriority>?): Array<Priority> {
        val v = PriorityMapping.vector(ti.numFiles(), chosen)
        val fs = ti.files()
        return Array(v.size) { i -> if (fs.padFileAt(i)) Priority.IGNORE else Priority.fromSwig(v[i]) }
    }

    /** One publish pass at a time (audit MODULES-05): see [publishFinished]. */
    private val publishLock = Mutex()

    /** Publishes newly completed files to Download/PowerFast (MediaStore on 29+). */
    private suspend fun onFinished(id: String) {
        publishLock.withLock { publishFinished(id) }
    }

    /**
     * Runs under [publishLock]: TORRENT_FINISHED arrives again on every session start (files checked) and after a
     * recheck, and remove-keeping-data publishes too; two passes at once both saw the same unpublished files and
     * published them twice ("name (2)"). The record is updated on the [lt] thread from the latest copy, so a
     * pause or limit change made during a long copy is not overwritten; each file is recorded as soon as it is
     * published, so a failure later in the list does not make the earlier files publish again.
     */
    private suspend fun publishFinished(id: String) {
        val items = withContext(lt) {
            val th = handles[id]?.takeIf { it.isValid } ?: return@withContext null
            val rec = records[id] ?: return@withContext null
            val ti = th.torrentFile() ?: return@withContext null
            val fs = ti.files()
            val progress = th.fileProgress()
            val prios = th.filePriorities()
            (0 until fs.numFiles()).filter { i ->
                !fs.padFileAt(i) && i !in rec.publishedFiles && prios.getOrNull(i) != Priority.IGNORE &&
                    progress.getOrNull(i) == fs.fileSize(i)
            }.map { i -> i to com.powerfast.torrent.TorrentFilePublisher.Item(File(th.savePath(), fs.filePath(i)), fs.filePath(i)) }
        } ?: return
        if (items.isEmpty()) return
        var failure: Throwable? = null
        for ((index, item) in items) {
            val uri = try {
                withContext(Dispatchers.IO) { publisher.publish(listOf(item)) }.single()
            } catch (t: Throwable) {
                Log.e(TAG, "publish $id failed", t)
                failure = t
                continue
            }
            val kept = withContext(lt) {
                val rec = records[id] ?: return@withContext false
                val updated = rec.copy(
                    completedAtMillis = rec.completedAtMillis ?: System.currentTimeMillis(),
                    publishedUris = rec.publishedUris + uri,
                    publishedFiles = rec.publishedFiles + index,
                )
                records[id] = updated
                store.writeRecord(updated)
                true
            }
            if (!kept) {
                // Removed (with its data) while the copy ran: do not leave an untracked copy behind.
                withContext(Dispatchers.IO) { publisher.unpublish(listOf(uri)) }
                return
            }
        }
        if (failure == null) errors.remove(id) else errors[id] = TorrentError(TorrentErrorKind.STORAGE, failure.message)
    }

    // ---------------------------------------------------------------- poll loop (lt thread)

    private fun poll() {
        val sm = session ?: return
        var active = false
        for ((id, th) in handles) {
            if (!th.isValid) continue
            try {
                val st = th.status(TorrentHandle.QUERY_DISTRIBUTED_COPIES)
                val item = toItem(id, th, st)
                lastItems[id] = item
                if (item.state == TorrentState.DOWNLOADING || item.state == TorrentState.SEEDING ||
                    item.state == TorrentState.FETCHING_METADATA || item.state == TorrentState.CHECKING
                ) active = true
                evaluateSeeding(id, th, immediate = false, st = st)
            } catch (t: Throwable) {
                Log.w(TAG, "status $id failed", t)
            }
        }
        activeState.value = active
        runCatching { uniqueTick(sm) }.onFailure { Log.w(TAG, "unique features failed", it) }
        val incoming = config?.enableIncomingTcp == true
        statusState.value = statusState.value.copy(
            downloadRate = sm.downloadRate(), uploadRate = sm.uploadRate(), dhtNodes = sm.dhtNodes(),
            listenPort = listenPortSeen.takeIf { it > 0 && incoming },
            listenError = listenFailure.takeIf { incoming },
            incomingWanted = incoming,
        )
        publishItems()
    }

    /** X01, X23, R35, R21: small steps next to the status poll. */
    private fun uniqueTick(sm: SessionManager) {
        val s = settingsState.value
        val n = ticks++
        if (s.mergeSwarms && n % 5 == 2L) unique.mergeSwarms(handles)
        if ((s.peerRulesOn || unique.blocked.isNotEmpty()) && n % 10 == 7L) unique.judgePeers(sm, handles, peerRules, System.currentTimeMillis(), s.peerBlockHours)
        if (s.bothNetworks && mobileBudget != null) {
            val own = network.mobileAddresses
            if (own.isNotEmpty()) {
                var bytes = 0L
                for (th in handles.values) {
                    if (!th.isValid) continue
                    val v = org.libtorrent4j.swig.peer_info_vector()
                    th.swig().get_peer_info(v)
                    for (p in v) if (p.local_endpoint().address().to_string() in own) bytes += p.down_speed.toLong() + p.up_speed
                }
                if (bytes > 0) mobileBudget.used(bytes)
            }
            if (!mobileBudget.allowed()) network.both(false)
        }
        if (s.dhtIndex && config?.enableDht == true && !network.snapshot.value.metered && charging()) index.tick(sm)
    }

    private fun charging(): Boolean = runCatching { app.getSystemService(android.os.BatteryManager::class.java).isCharging }.getOrDefault(false)

    override suspend fun addWebSource(id: String, url: String) = withContext(lt) {
        val u = url.trim()
        if (!Regex("^https?://[^\\s]+$", RegexOption.IGNORE_CASE).matches(u)) throw TorrentException(TorrentError(TorrentErrorKind.ENGINE, "not a web address"))
        // Behind a proxy web sources stay off, like those of the torrent itself (ADR-019).
        if (config?.stripWebSeeds == true) throw TorrentException(TorrentError(TorrentErrorKind.PROXY_UNSUPPORTED, "web sources are off behind a proxy"))
        val th = handle(id)
        th.addUrlSeed(u)
        requestSave(th)
    }

    override suspend fun adoptFiles(id: String, treeUri: String): Int {
        val files = withContext(lt) {
            val th = handle(id)
            val fs = th.torrentFile()?.files() ?: throw TorrentException(TorrentError(TorrentErrorKind.INVALID_TORRENT, "the file list is not known yet"))
            (0 until fs.numFiles()).filter { !fs.padFileAt(it) }.map { Triple(fs.filePath(it), fs.fileSize(it), File(th.savePath(), fs.filePath(it))) }
        }
        val wasPaused = records[id]?.userPaused == true
        return withContext(Dispatchers.IO) {
            val found = com.powerfast.torrent.android.TreeFiles.list(app, Uri.parse(treeUri))
            val match = com.powerfast.torrent.logic.AdoptFiles.match(files.map { it.first to it.second }, found.map { com.powerfast.torrent.logic.AdoptFiles.Found(it.path, it.size) })
            if (match.isEmpty()) return@withContext 0
            val need = match.values.sumOf { found[it].size }
            saveRoot.mkdirs()
            if (saveRoot.usableSpace < need + 64L * 1024 * 1024) throw TorrentException(TorrentError(TorrentErrorKind.STORAGE, "not enough free space to copy the files"))
            if (!wasPaused) pause(id)
            try {
                delay(1_000)
                for ((i, k) in match) {
                    val target = files[i].third
                    target.parentFile?.mkdirs()
                    app.contentResolver.openInputStream(found[k].uri)?.use { input -> java.io.FileOutputStream(target).use { input.copyTo(it, 256 * 1024) } }
                }
            } finally {
                forceRecheck(id)
                if (!wasPaused) resume(id)
            }
            match.size
        }
    }

    override suspend fun searchIndex(text: String, limit: Int) = withContext(Dispatchers.IO) { index.search(text, limit.coerceIn(1, 500)) }
    override suspend fun indexSize() = withContext(Dispatchers.IO) { index.count() }
    override suspend fun clearIndex() = withContext(Dispatchers.IO) { index.clear() }
    override suspend fun blockedPeers(): Map<String, String> = withContext(lt) { unique.blocked.mapValues { it.value.second } }
    override suspend fun unblockPeers() = withContext(lt) { unique.blocked.clear(); session?.let { unique.apply(it) }; Unit }

    private fun evaluateSeeding(id: String, th: TorrentHandle, immediate: Boolean, st: TorrentStatus? = null) {
        if (!th.isValid) return
        val status = st ?: th.status(true)
        val rec = records[id] ?: return
        if (rec.userPaused) return
        val s = settingsState.value
        val metered = network.snapshot.value.metered
        val decision = SeedingRules.evaluate(s, rec.seeding, SeedingInput(
            complete = status.isFinished,
            uploadedBytes = status.allTimeUpload(),
            downloadedBytes = status.allTimeDownload(),
            wantedBytes = status.totalWanted(),
            seedingSeconds = status.seedingDuration(),
            onMeteredNetwork = metered,
        ))
        when (decision) {
            SeedDecision.NotSeeding -> {}
            SeedDecision.KeepSeeding -> {
                if (meteredPaused.remove(id) && !rec.stoppedBySeedRule) {
                    th.setFlags(TorrentFlags.AUTO_MANAGED)
                    th.resume()
                }
                val seedCap = SessionConfig.rate(rec.uploadLimit, s.seedingUploadLimit)
                if (th.uploadLimit != seedCap) th.setUploadLimit(seedCap) // A-0375
            }
            is SeedDecision.Stop -> {
                if (decision.reason == SeedDecision.Reason.METERED_NETWORK) {
                    if (meteredPaused.add(id)) { th.unsetFlags(TorrentFlags.AUTO_MANAGED); th.pause() }
                } else if (!rec.stoppedBySeedRule) {
                    th.unsetFlags(TorrentFlags.AUTO_MANAGED)
                    th.pause()
                    val updated = rec.copy(stoppedBySeedRule = true)
                    records[id] = updated
                    store.writeRecord(updated)
                    requestSave(th)
                }
            }
            is SeedDecision.Remove -> {
                th.unsetFlags(TorrentFlags.AUTO_MANAGED)
                th.pause()
                scope.launch { remove(id, decision.deleteData) }
            }
        }
    }

    private fun toItem(id: String, th: TorrentHandle, st: TorrentStatus): TorrentItem {
        val rec = records[id]
        val paused = st.flags().and_(TorrentFlags.PAUSED).non_zero()
        val managed = st.flags().and_(TorrentFlags.AUTO_MANAGED).non_zero()
        val err = errors[id] ?: st.errorCode().takeIf { it.isError }?.let { TorrentError(TorrentErrorKind.ENGINE, it.message) }
        val stateName = st.state()
        val state = when {
            err != null -> TorrentState.ERROR
            paused && managed -> TorrentState.QUEUED
            paused && st.isFinished -> TorrentState.COMPLETED
            paused -> TorrentState.PAUSED
            stateName == TorrentStatus.State.CHECKING_FILES || stateName == TorrentStatus.State.CHECKING_RESUME_DATA -> TorrentState.CHECKING
            !st.hasMetadata() -> TorrentState.FETCHING_METADATA
            st.isFinished -> TorrentState.SEEDING
            else -> TorrentState.DOWNLOADING
        }
        val wanted = st.totalWanted()
        val done = st.totalWantedDone()
        val down = st.downloadPayloadRate().toLong()
        return TorrentItem(
            id = id,
            name = st.name().ifBlank { id },
            state = state,
            progress = st.progress(),
            totalWanted = wanted,
            doneBytes = done,
            downloadRate = down,
            uploadRate = st.uploadPayloadRate().toLong(),
            uploadedBytes = st.allTimeUpload(),
            downloadedBytes = st.allTimeDownload(),
            ratio = SeedingRules.ratio(st.allTimeUpload(), st.allTimeDownload(), wanted),
            seedingSeconds = st.seedingDuration(),
            peers = st.numPeers(),
            seeds = st.numSeeds(),
            etaSeconds = if (state == TorrentState.DOWNLOADING) Eta.seconds(wanted - done, down) else null,
            sequential = st.flags().and_(TorrentFlags.SEQUENTIAL_DOWNLOAD).non_zero(),
            error = err,
            destinationLabel = TorrentPublisher.LABEL,
            addedAtMillis = rec?.addedAtMillis ?: 0L,
            completedAtMillis = rec?.completedAtMillis,
            downloadLimit = rec?.downloadLimit,
            uploadLimit = rec?.uploadLimit,
            queuePosition = st.queuePosition(),
            hasMetadata = st.hasMetadata(),
            availability = st.distributedCopies(),
            publishedUris = rec?.publishedUris.orEmpty(),
        )
    }

    private fun publishItems() {
        val list = records.values.sortedBy { it.addedAtMillis }.map { rec ->
            lastItems[rec.id] ?: TorrentItem(
                id = rec.id, name = rec.id, state = if (errors[rec.id] != null) TorrentState.ERROR else TorrentState.PAUSED,
                progress = 0f, totalWanted = 0, doneBytes = 0, downloadRate = 0, uploadRate = 0, uploadedBytes = 0,
                downloadedBytes = 0, ratio = 0.0, seedingSeconds = 0, peers = 0, seeds = 0, etaSeconds = null,
                sequential = false, error = errors[rec.id], destinationLabel = TorrentPublisher.LABEL,
                addedAtMillis = rec.addedAtMillis, completedAtMillis = rec.completedAtMillis,
                downloadLimit = rec.downloadLimit, uploadLimit = rec.uploadLimit, queuePosition = -1,
                hasMetadata = false, availability = 0f, publishedUris = rec.publishedUris,
            )
        }
        itemsState.value = list
    }

    // ---------------------------------------------------------------- TorrentApi

    private fun requireSession(): SessionManager {
        if (!settingsState.value.enabled) throw TorrentException(TorrentError(TorrentErrorKind.DISABLED))
        return session ?: throw TorrentException(statusState.value.error ?: TorrentError(TorrentErrorKind.NOT_STARTED))
    }

    private fun handle(id: String): TorrentHandle =
        handles[id]?.takeIf { it.isValid } ?: throw TorrentException(TorrentError(TorrentErrorKind.NOT_STARTED, id))

    private fun readSource(source: TorrentSource): ByteArray = when (source) {
        is TorrentSource.TorrentBytes -> source.bytes
        is TorrentSource.ContentUri -> {
            val uri = Uri.parse(source.uri)
            // The URI may come from another app (VIEW / SEND): it must not make us read our own private files.
            if (isOwnPrivate(uri)) throw TorrentException(TorrentError(TorrentErrorKind.INVALID_TORRENT, "not a shared file"))
            app.contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "cannot open the file" }
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(64 * 1024)
                while (true) {
                    val n = input.read(buf)
                    if (n < 0) break
                    out.write(buf, 0, n)
                    if (out.size() > MAX_TORRENT_BYTES) throw TorrentException(TorrentError(TorrentErrorKind.INVALID_TORRENT, "file too large"))
                }
                out.toByteArray()
            }
        }
        is TorrentSource.Magnet -> error("magnet has no bytes")
    }

    /** file:// inside this app's data folders (another app pointing us at our own private files). */
    private fun isOwnPrivate(uri: Uri): Boolean {
        return when (uri.scheme?.lowercase()) {
            "file" -> {
                val path = uri.path ?: return true
                val canonical = try { File(path).canonicalPath } catch (e: java.io.IOException) { return true }
                val roots = listOfNotNull(app.applicationInfo.dataDir, app.filesDir.parent, app.applicationInfo.deviceProtectedDataDir)
                    .mapNotNull { r -> try { File(r).canonicalPath } catch (e: java.io.IOException) { null } }
                roots.any { canonical == it || canonical.startsWith(it + File.separator) }
            }
            // Our only provider (downloads) serves public Download/PowerFast files; opening one of those is fine.
            "content" -> uri.authority.isNullOrEmpty()
            else -> true
        }
    }

    /** Parses .torrent bytes through libtorrent (load_torrent_file keeps comment / created by / creation date). */
    private fun load(bytes: ByteArray): AddTorrentParams {
        if (bytes.isEmpty() || bytes.size > MAX_TORRENT_BYTES) throw TorrentException(TorrentError(TorrentErrorKind.INVALID_TORRENT, "size"))
        val f = File(cacheDir, "load-${System.nanoTime()}.torrent")
        try {
            f.writeBytes(bytes)
            val ec = error_code()
            val p = libtorrent.load_torrent_file(f.absolutePath, ec, load_torrent_limits())
            if (ec.value() != 0) throw TorrentException(TorrentError(TorrentErrorKind.INVALID_TORRENT, ec.message()))
            return AddTorrentParams(p)
        } finally {
            f.delete()
        }
    }

    private fun metadataOf(
        ti: TorrentInfo,
        trackers: List<String>,
        comment: String?,
        createdBy: String?,
        created: Long?,
        priorities: Array<Priority>?,
        progress: LongArray?,
    ): TorrentMetadata {
        val fs = ti.files()
        val raw = (0 until fs.numFiles()).map { fs.filePath(it) }
        val clean = TorrentNames.fileList(raw)
        val files = raw.indices.filter { !fs.padFileAt(it) }.map { i ->
            TorrentFileInfo(
                index = i, path = clean[i], originalPath = raw[i], size = fs.fileSize(i),
                priority = priorities?.getOrNull(i)?.let { PriorityMapping.fromLibtorrent(it.swig().toInt()) } ?: FilePriority.NORMAL,
                doneBytes = progress?.getOrNull(i) ?: 0L,
            )
        }
        val ih = ti.infoHashes()
        return TorrentMetadata(
            infoHashV1 = if (ih.hasV1()) ih.v1.toHex() else null,
            infoHashV2 = if (ih.hasV2()) ih.swig().getV2().to_hex() else null,
            name = ti.name(),
            totalSize = ti.totalSize(),
            pieceLength = ti.pieceLength(),
            pieceCount = ti.numPieces(),
            files = files,
            trackers = trackers,
            webSeeds = emptyList(),
            comment = comment?.takeIf { it.isNotBlank() },
            createdBy = createdBy?.takeIf { it.isNotBlank() },
            creationDateSeconds = created?.takeIf { it > 0 },
            isPrivate = ti.isPrivate,
        )
    }

    override suspend fun inspect(source: TorrentSource, metadataTimeoutSeconds: Int): TorrentMetadata {
        if (!settingsState.value.enabled) throw TorrentException(TorrentError(TorrentErrorKind.DISABLED))
        val bytes = when (source) {
            is TorrentSource.Magnet -> {
                val m = parseMagnet(source.uri)
                val sm = requireSession()
                val uri = filteredMagnet(m)
                val data = withContext(Dispatchers.IO) { sm.fetchMagnet(uri, metadataTimeoutSeconds, cacheDir) }
                    ?: throw TorrentException(TorrentError(TorrentErrorKind.METADATA_TIMEOUT, "no peers sent the metadata"))
                inspected[m.id] = data
                data
            }
            else -> withContext(Dispatchers.IO) { readSource(source) }
        }
        return withContext(lt) {
            val atp = load(bytes)
            val ti = atp.torrentInfo ?: throw TorrentException(TorrentError(TorrentErrorKind.INVALID_TORRENT))
            val trackers = (atp.trackers + ((source as? TorrentSource.Magnet)?.let { parseMagnet(it.uri).trackers } ?: emptyList()))
                .distinct().filter { TrackerRules.isSupported(it) }
            metadataOf(ti, trackers, atp.comment, atp.createdBy, atp.creationDate, null, null)
        }
    }

    private fun parseMagnet(uri: String): MagnetLink = try {
        MagnetLink.parse(uri)
    } catch (e: IllegalArgumentException) {
        throw TorrentException(TorrentError(TorrentErrorKind.INVALID_TORRENT, e.message))
    }

    private fun filteredMagnet(m: MagnetLink): String {
        val s = settingsState.value
        val proxied = config?.proxied == true
        val trackers = TrackerRules.prepare(m.trackers, s.defaultTrackers, s.addDefaultTrackers, proxied)
        return m.toUri(trackers, if (proxied) emptyList() else m.webSeeds)
    }

    override suspend fun add(source: TorrentSource, options: AddTorrentOptions): String = addWithProfile(source, options)

    private suspend fun addWithProfile(source: TorrentSource, userOptions: AddTorrentOptions): String {
        val bytes: ByteArray? = when (source) {
            is TorrentSource.Magnet -> inspected[parseMagnet(source.uri).id]
            else -> withContext(Dispatchers.IO) { readSource(source) }
        }
        return withContext(lt) {
            val sm = requireSession()
            val s = settingsState.value
            val proxied = config?.proxied == true
            val atp: AddTorrentParams
            val id: String
            var comment: String? = null
            var createdBy: String? = null
            var created: Long? = null
            var options = userOptions
            if (bytes != null) {
                atp = load(bytes)
                val ti = atp.torrentInfo ?: throw TorrentException(TorrentError(TorrentErrorKind.INVALID_TORRENT))
                id = ti.infoHashes().best.toHex()
                val magnetTrackers = (source as? TorrentSource.Magnet)?.let { parseMagnet(it.uri).trackers }.orEmpty()
                atp.trackers = TrackerRules.prepare(atp.trackers + magnetTrackers, s.defaultTrackers, s.addDefaultTrackers, proxied)
                atp.trackerTiers = emptyList()
                atp.filePriorities(priorityArray(ti, options.filePriorities))
                comment = atp.comment
                createdBy = atp.createdBy
                created = atp.creationDate
            } else {
                val m = parseMagnet((source as TorrentSource.Magnet).uri)
                id = m.id
                atp = AddTorrentParams.parseMagnetUri(filteredMagnet(m))
                if (atp.name.isNullOrBlank()) atp.name = m.displayName ?: id
                options.filePriorities?.let { pendingPriorities[id] = it }
            }
            if (records.containsKey(id) || handles.containsKey(id)) {
                throw TorrentException(TorrentError(TorrentErrorKind.DUPLICATE, id))
            }
            // A-0391: a site profile of one of the torrent's own trackers fills what the user left open.
            val ownTrackers = runCatching {
                atp.trackers + ((source as? TorrentSource.Magnet)?.let { parseMagnet(it.uri).trackers }.orEmpty())
            }.getOrDefault(emptyList())
            options = com.powerfast.torrent.logic.SiteProfiles.apply(
                com.powerfast.torrent.logic.SiteProfiles.find(siteProfilesState.value, ownTrackers), options,
            )
            val sequentialWanted = options.sequential ?: s.sequentialByDefault
            if (sequentialWanted) atp.flags = atp.flags.or_(TorrentFlags.SEQUENTIAL_DOWNLOAD)
            val rec = TorrentRecord(
                id = id,
                addedAtMillis = System.currentTimeMillis(),
                savePath = File(saveRoot, id).apply { mkdirs() }.path,
                seeding = options.seeding,
                downloadLimit = options.downloadLimit,
                uploadLimit = options.uploadLimit,
                userPaused = options.startPaused,
                comment = comment,
                createdBy = createdBy,
                creationDateSeconds = created,
            )
            prepareForAdd(atp, rec)
            val err = ErrorCode(error_code())
            val th = SessionHandle(sm.swig()).addTorrent(atp, err)
            if (err.isError || !th.isValid) throw TorrentException(TorrentError(TorrentErrorKind.ENGINE, err.message))
            records[id] = rec
            store.writeRecord(rec)
            handles[id] = th
            th.torrentFile()?.let { sanitiseNames(th, it) }
            applyEdgePieces(th, sequential = sequentialWanted)
            applyPerTorrent(th, rec, keepRunState = false)
            requestSave(th)
            inspected.remove(id)
            publishItems()
            id
        }
    }

    override suspend fun setFilePriorities(id: String, priorities: Map<Int, FilePriority>) = withContext(lt) {
        val th = handle(id)
        val ti = th.torrentFile()
        if (ti == null) {
            pendingPriorities[id] = (pendingPriorities[id] ?: emptyMap()) + priorities
            return@withContext
        }
        val current = th.filePriorities()
        val merged = current.indices.associateWith { PriorityMapping.fromLibtorrent(current[it].swig().toInt()) } + priorities
        th.prioritizeFiles(priorityArray(ti, merged)) // applies mid-download without a restart (A-0343)
        applyEdgePieces(th)
        requestSave(th)
    }

    override suspend fun setSequential(id: String, sequential: Boolean) = withContext(lt) {
        val th = handle(id)
        if (sequential) th.setFlags(TorrentFlags.SEQUENTIAL_DOWNLOAD) else th.unsetFlags(TorrentFlags.SEQUENTIAL_DOWNLOAD)
        if (sequential) applyEdgePieces(th, sequential = true)
        requestSave(th)
    }

    private fun updateRecord(id: String, f: (TorrentRecord) -> TorrentRecord): TorrentRecord? {
        val rec = records[id] ?: return null
        val n = f(rec)
        records[id] = n
        store.writeRecord(n)
        return n
    }

    override suspend fun pause(id: String) = withContext(lt) {
        val th = handle(id)
        updateRecord(id) { it.copy(userPaused = true) }
        th.unsetFlags(TorrentFlags.AUTO_MANAGED)
        th.pause()
        requestSave(th)
    }

    override suspend fun resume(id: String) = withContext(lt) {
        val th = handle(id)
        errors.remove(id)
        val rec = updateRecord(id) { r ->
            // Resuming a torrent that a seeding limit stopped means "keep seeding this one" (no limits).
            val seeding = if (r.stoppedBySeedRule) (r.seeding ?: SeedingOverride()).copy(seed = true, ratioLimit = -1.0, timeLimitMinutes = -1) else r.seeding
            r.copy(userPaused = false, stoppedBySeedRule = false, seeding = seeding)
        }
        applyPerTorrent(th, rec, keepRunState = false)
    }

    private val removing = ConcurrentHashMap.newKeySet<String>()

    override suspend fun remove(id: String, deleteData: Boolean) {
        val rec = records[id] ?: return
        if (!removing.add(id)) return
        try { removeInternal(id, rec, deleteData) } finally { removing.remove(id) }
    }

    private suspend fun removeInternal(id: String, rec: TorrentRecord, deleteData: Boolean) {
        withContext(lt) { handles[id]?.takeIf { it.isValid }?.let { it.unsetFlags(TorrentFlags.AUTO_MANAGED); it.pause() } }
        if (deleteData) {
            withContext(Dispatchers.IO) { publisher.unpublish(rec.publishedUris) }
        } else {
            onFinished(id) // keep the user's data: publish every complete file not yet published
        }
        withContext(lt) {
            val th = handles.remove(id)
            if (th != null && th.isValid) session?.remove(th, SessionHandle.DELETE_FILES)
            else File(rec.savePath).deleteRecursively()
            records.remove(id)
            lastItems.remove(id)
            errors.remove(id)
            store.delete(id)
            publishItems()
        }
    }

    /** Torrents that would run now if the session ran: not paused by the user and not stopped by a seeding rule. */
    fun runnableIds(): List<String> = records.values.filter { !it.userPaused && !it.stoppedBySeedRule }.map { it.id }

    /** Torrents the user (or [hold]) paused. */
    fun pausedIds(): List<String> = records.values.filter { it.userPaused }.map { it.id }

    /** Pauses [ids] also when the session is not running (then they stay paused when it starts). */
    suspend fun hold(ids: Collection<String>) = withContext(lt) {
        for (id in ids) {
            updateRecord(id) { it.copy(userPaused = true) } ?: continue
            val th = handles[id]?.takeIf { it.isValid } ?: continue
            runCatching {
                th.unsetFlags(TorrentFlags.AUTO_MANAGED)
                th.pause()
                requestSave(th)
            }
        }
    }

    /** Undoes [hold]. A torrent that a seeding rule stopped stays stopped. */
    suspend fun release(ids: Collection<String>) = withContext(lt) {
        for (id in ids) {
            val rec = updateRecord(id) { it.copy(userPaused = false) } ?: continue
            handles[id]?.takeIf { it.isValid }?.let { th -> runCatching { applyPerTorrent(th, rec, keepRunState = false) } }
        }
    }

    override suspend fun pauseAll() {
        handles.keys.toList().forEach { runCatching { pause(it) } }
    }

    override suspend fun resumeAll() {
        handles.keys.toList().forEach { runCatching { resume(it) } }
    }

    override suspend fun forceRecheck(id: String) = withContext(lt) { handle(id).forceRecheck() }

    override suspend fun announce(id: String) = withContext(lt) {
        val th = handle(id)
        th.forceReannounce(0, -1, TorrentHandle.IGNORE_MIN_INTERVAL)
        if (config?.enableDht == true) th.forceDHTAnnounce()
    }

    override suspend fun setLimits(id: String, downloadLimit: Long?, uploadLimit: Long?) = withContext(lt) {
        val rec = updateRecord(id) { it.copy(downloadLimit = downloadLimit, uploadLimit = uploadLimit) }
        handles[id]?.let { applyPerTorrent(it, rec, keepRunState = true) }
        Unit
    }

    override suspend fun setSeeding(id: String, override: SeedingOverride?) = withContext(lt) {
        val rec = updateRecord(id) { it.copy(seeding = override, stoppedBySeedRule = false) } ?: return@withContext
        handles[id]?.let { th -> if (!rec.userPaused) applyPerTorrent(th, rec, keepRunState = false) }
        Unit
    }

    private fun <T> every(block: () -> T): Flow<T> = flow {
        while (true) {
            emit(withContext(lt) { block() })
            delay(1000)
        }
    }

    override fun files(id: String): Flow<List<TorrentFileInfo>> = every {
        val th = handles[id]?.takeIf { it.isValid }
        val ti = th?.torrentFile()
        if (th == null || ti == null) emptyList() else {
            metadataOf(ti, emptyList(), null, null, null, th.filePriorities(), th.fileProgress()).files
        }
    }.flowOn(Dispatchers.Default)

    override fun peers(id: String): Flow<List<PeerView>> = every {
        handles[id]?.takeIf { it.isValid }?.peerInfo().orEmpty().map { p ->
            val f = p.flags()
            PeerView(
                address = p.ip(),
                client = p.client(),
                downloadRate = p.downSpeed().toLong(),
                uploadRate = p.upSpeed().toLong(),
                progress = p.progress(),
                transport = if ((f and peer_info.utp_socket.to_int()) != 0) PeerTransport.UTP else PeerTransport.TCP,
                encrypted = (f and (peer_info.rc4_encrypted.to_int() or peer_info.plaintext_encrypted.to_int())) != 0,
            )
        }
    }

    override fun trackers(id: String): Flow<List<TrackerView>> = every {
        handles[id]?.takeIf { it.isValid }?.trackers().orEmpty().map { a ->
            val eps = runCatching { a.endpoints() }.getOrDefault(emptyList())
            val infos = eps.flatMap { ep -> listOfNotNull(runCatching { ep.infohashV1() }.getOrNull(), runCatching { ep.infohashV2() }.getOrNull()) }
            TrackerView(
                url = a.url(),
                tier = a.tier(),
                working = infos.any { it.isWorking },
                updating = infos.any { it.updating() },
                fails = infos.maxOfOrNull { it.fails().toInt() } ?: 0,
                message = infos.mapNotNull { it.message()?.takeIf { m -> m.isNotBlank() } }.firstOrNull(),
            )
        }
    }

    override fun pieces(id: String): Flow<PiecesView?> = every {
        val th = handles[id]?.takeIf { it.isValid } ?: return@every null
        val ti = th.torrentFile() ?: return@every null
        val st = th.status(TorrentHandle.QUERY_PIECES)
        val bits = st.pieces()
        val n = ti.numPieces()
        var have = 0
        for (i in 0 until minOf(n, bits.size())) if (bits.getBit(i)) have++
        PiecesView(n, ti.pieceLength(), have, PieceMap.cells(n, { i -> i < bits.size() && bits.getBit(i) }))
    }

    override fun metadata(id: String): Flow<TorrentMetadata?> = every {
        val th = handles[id]?.takeIf { it.isValid } ?: return@every null
        val ti = th.torrentFile() ?: return@every null
        val rec = records[id]
        metadataOf(ti, th.trackers().map { it.url() }, rec?.comment, rec?.createdBy, rec?.creationDateSeconds,
            th.filePriorities(), th.fileProgress()).copy(webSeeds = th.urlSeeds())
    }

    override suspend fun updateSettings(transform: (TorrentSettings) -> TorrentSettings) {
        val next = transform(settingsState.value)
        prefs.edit().apply {
            clear()
            SettingsCodec.encode(next).forEach { (k, v) -> putString(k, v) }
        }.apply()
        settingsState.value = next
        if (wanted) withContext(lt) { reconcile() }
    }

    override suspend fun openTarget(id: String): String? = records[id]?.publishedUris?.firstOrNull()

    companion object {
        private const val TAG = "PfTorrent"
        const val MAX_TORRENT_BYTES = 32 * 1024 * 1024
    }
}
