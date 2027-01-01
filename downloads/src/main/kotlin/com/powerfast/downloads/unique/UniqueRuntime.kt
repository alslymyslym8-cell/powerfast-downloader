package com.powerfast.downloads.unique

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.powerfast.core.engine.Probe
import com.powerfast.core.engine.RateLimiter
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.unique.DataCap
import com.powerfast.core.unique.DeadLinkRescue
import com.powerfast.core.unique.HostMemory
import com.powerfast.core.unique.IdleBoost
import com.powerfast.core.unique.Lane
import com.powerfast.core.unique.LaneTransport
import com.powerfast.core.unique.LatencyGovernor
import com.powerfast.core.unique.SpeedDiagnosis
import com.powerfast.core.unique.SyncCheck
import com.powerfast.core.util.UrlKey
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.downloads.engine.TaskRunner
import com.powerfast.model.ArchivedCopy
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import com.powerfast.model.RescueRefusedException
import com.powerfast.model.SlowReason
import com.powerfast.model.UniqueOptions
import com.powerfast.model.UpdateState
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.time.YearMonth
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.launch

/** Android side of the unique features (docs/UNIQUE_FEATURES.md); every rule itself is pure code in :core `unique`. */
internal class UniqueRuntime(private val rt: DownloadsRuntime) {
    private val prefs = rt.context.getSharedPreferences("pf_unique", Context.MODE_PRIVATE)
    private val memory = HostMemory().apply { load(prefs.getString(KEY_HOSTS, null)) }
    val dataCap = DataCap(0, prefs.getString(KEY_MONTH, "").orEmpty(), prefs.getLong(KEY_USED, 0)) { YearMonth.now().toString() }
    private val mobile = MobilePath(rt.context) { rt.http }

    // ---- learned sites (R04, R05, R07) ----

    fun connectionsFor(url: String, allowed: Int, o: UniqueOptions): Int {
        val host = UrlKey.host(url)
        return if (!o.learnSites || host == null) allowed else memory.connections(host, allowed)
    }

    fun knownSpeed(url: String): Long =
        if (!rt.extras.now().unique.learnSites) 0 else UrlKey.host(url)?.let { memory.bestSpeed(it) } ?: 0

    fun refused(url: String, active: Int) {
        memory.refused(UrlKey.host(url) ?: return, active)
        saveHosts()
    }

    /** Only a long enough run of the only running download says something about the site. */
    fun measured(url: String, connections: Int, bytes: Long, millis: Long) {
        if (millis < 5_000 || bytes < 4L shl 20 || rt.activeCount() > 1) return
        memory.measured(UrlKey.host(url) ?: return, connections, bytes * 1000 / millis)
        saveHosts()
    }

    fun forgetSites() {
        memory.clear()
        saveHosts()
    }

    private fun saveHosts() = prefs.edit().putString(KEY_HOSTS, memory.toJson()).apply()

    // ---- two networks (R02, R34, X18) ----

    val nearby = NearbyLinks(rt, mobile)
    private val laneSpeeds = java.util.concurrent.ConcurrentHashMap<String, Long>()

    class Lanes(val transport: Transport, val extraConnections: Int, val mobile: Boolean)

    /** Lanes for [t], or null when the download uses only [base]. [endLanes] must follow when [Lanes.mobile] is set. */
    fun lanesFor(t: TaskEntity, base: Transport, route: ProxyRoute, o: UniqueOptions): Lanes? {
        dataCap.limitBytes = if (o.bonding) o.bondingMonthlyCapBytes else 0
        // A file from a phone next to this one never goes through a proxy.
        nearby.transportFor(t.url)?.let { return Lanes(it, 0, false) }
        val host = UrlKey.host(t.url)
        // Fail closed: a download with a proxy never uses another path.
        if (host == null || route !is ProxyRoute.Direct) return null
        val lanes = ArrayList<Lane>()
        // A Wi-Fi-only download never touches this phone's mobile network.
        val withMobile = o.bonding && t.networkPolicy == NetworkRule.ANY.name && dataCap.allows(LaneTransport.MIN_PIECE) && mobile.suitable()
        if (withMobile) {
            mobile.hold()
            lanes += Lane(MOBILE, maxCalls = MOBILE_CONNECTIONS, budget = { dataCap.left() }) { if (dataCap.allows()) mobile.transport() else null }
        }
        // X27: mobile data lent by phones nearby. The amount is counted and limited by the lender.
        nearby.lanesFor(t.url).forEach { (name, tr) -> lanes += Lane(name, maxCalls = MOBILE_CONNECTIONS) { tr } }
        val extra = lanes.size * MOBILE_CONNECTIONS
        // X19: the other servers behind the same name.
        if (o.allServers) ServerLanes.find(host, rt.http).forEach { (name, tr) -> lanes += Lane(name) { tr } }
        if (lanes.isEmpty()) return null
        val transport = LaneTransport(
            listOf(Lane(WIFI) { base }) + lanes,
            speedOf = { if (it == WIFI || it == MOBILE) memory.pathSpeed(host, it) else laneSpeeds["$host $it"] },
            onBytes = { lane, n -> if (lane == MOBILE) dataCap.add(n.toLong()) },
            onSpeed = { lane, v ->
                if (lane == WIFI || lane == MOBILE) memory.measuredPath(host, lane, v)
                else { if (laneSpeeds.size > 500) laneSpeeds.clear(); laneSpeeds.merge("$host $lane", v) { a, b -> (a * 2 + b) / 3 } }
            },
        )
        return Lanes(transport, extra, withMobile)
    }

    fun endLanes() {
        mobile.release()
        saveCap()
        saveHosts()
    }

    fun mobileLeft(): Boolean = rt.extras.now().unique.bondingMonthlyCapBytes > dataCap.usedBytes()

    private var unsaved = 0L
    fun mobileUsed(bytes: Long) {
        dataCap.add(bytes)
        unsaved += bytes
        if (unsaved > 4L shl 20) { unsaved = 0; saveCap() }
    }

    private fun saveCap() = prefs.edit().putString(KEY_MONTH, dataCap.monthKey()).putLong(KEY_USED, dataCap.usedBytes()).apply()

    /** [t] under the app's speed limits, for work that does not run as a normal download. */
    fun limited(t: Transport): Transport = com.powerfast.core.transport.DecoratingTransport(t, emptyMap(), listOf(rt.globalLimiter, politeLimiter))

    // ---- idle and polite speed (R36, X16) ----

    val politeLimiter = RateLimiter(0)
    private val governor = LatencyGovernor()
    private val sampling = AtomicBoolean()
    @Volatile private var delayMs: Long? = null
    @Volatile private var screenOn = true
    @Volatile private var screenOffAt = 0L
    private var ticks = 0L

    fun start() {
        screenOn = runCatching { rt.context.getSystemService(PowerManager::class.java).isInteractive }.getOrDefault(true)
        screenOffAt = SystemClock.elapsedRealtime()
        try {
            ContextCompat.registerReceiver(
                rt.context,
                object : BroadcastReceiver() {
                    override fun onReceive(c: Context?, intent: Intent?) {
                        screenOn = intent?.action == Intent.ACTION_SCREEN_ON
                        if (!screenOn) screenOffAt = SystemClock.elapsedRealtime()
                        applyGlobalLimit()
                    }
                },
                IntentFilter(Intent.ACTION_SCREEN_ON).apply { addAction(Intent.ACTION_SCREEN_OFF) },
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        } catch (e: RuntimeException) {
            // without the signal the configured limit simply stays
        }
    }

    /** The global limit that applies now: [configured], or none while the phone is idle and the user allowed it. */
    fun globalLimit(configured: Long): Long =
        rt.ideas.brake.limit(IdleBoost.limit(configured, rt.extras.now().unique.fullSpeedWhenIdle, screenOn, SystemClock.elapsedRealtime() - screenOffAt))

    internal fun applyGlobalLimit() {
        val want = globalLimit(rt.settingsNow().globalSpeedLimitBytesPerSecond ?: 0)
        if (rt.globalLimiter.bytesPerSecond != want) rt.globalLimiter.bytesPerSecond = want
    }

    /** Once a second. */
    fun tick() {
        ticks++
        applyGlobalLimit()
        val o = rt.extras.now().unique
        // Turning the mode off or lowering the cap also applies to downloads that are already running.
        dataCap.limitBytes = if (o.bonding) o.bondingMonthlyCapBytes else 0
        val active = rt.live.activeIds()
        if (active.isNotEmpty() && o.bonding && ticks % 10 == 0L) saveCap()
        if (!o.politeSpeed || active.isEmpty()) {
            if (politeLimiter.bytesPerSecond != 0L) politeLimiter.bytesPerSecond = 0
            governor.reset()
            delayMs = null
        } else if (ticks % 2 == 0L && sampling.compareAndSet(false, true)) {
            rt.scope.launch {
                try {
                    delayMs = sampleDelay(active.first())
                    val want = governor.update(rt.live.totalSpeed(), delayMs)
                    if (politeLimiter.bytesPerSecond != want) politeLimiter.bytesPerSecond = want
                } finally {
                    sampling.set(false)
                }
            }
        }
        if (ticks % SYNC_TICKS == 30L) rt.scope.launch { runCatching { syncDue() } }
    }

    /**
     * Time to open a connection to the server the download already uses; no other server is ever contacted. Not
     * possible through a proxy (and never around it): the speed then stays as it is.
     */
    private fun sampleDelay(id: Long): Long? {
        val t = rt.dao.get(id) ?: return null
        val s = rt.settingsNow()
        if (!s.proxy.isNullOrBlank() || !t.proxyName.isNullOrBlank()) return null
        val u = runCatching { java.net.URI(t.finalUrl ?: t.url) }.getOrNull() ?: return null
        val host = u.host ?: return null
        val port = if (u.port > 0) u.port else if (u.scheme.equals("http", true)) 80 else 443
        return try {
            val address = InetSocketAddress(java.net.InetAddress.getByName(host), port)
            val from = System.nanoTime()
            Socket().use { it.connect(address, 2_000) }
            (System.nanoTime() - from) / 1_000_000
        } catch (e: java.net.SocketTimeoutException) {
            2_000
        } catch (e: IOException) {
            null
        }
    }

    // ---- why is it slow (R11) ----

    fun whySlow(id: Long): List<SlowReason> {
        val t = rt.dao.get(id) ?: return emptyList()
        val runner = rt.scheduler.runner(id)
        val live = rt.live.get(id)
        val cm = rt.context.getSystemService(ConnectivityManager::class.java)
        val kbps = runCatching { cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }?.linkDownstreamBandwidthKbps }.getOrNull() ?: 0
        val host = UrlKey.host(t.url)
        return SpeedDiagnosis.explain(
            SpeedDiagnosis.Input(
                running = runner != null && live != null,
                networkOk = rt.network.state.connected,
                speed = live?.bps ?: 0,
                globalLimit = rt.globalLimiter.bytesPerSecond,
                taskLimit = rt.effectiveTaskLimit(t) ?: 0,
                politeLimit = politeLimiter.bytesPerSecond,
                connectionsWanted = t.maxConnections,
                connectionsUsed = runner?.usedConnections ?: 0,
                learnedCap = host?.let { memory.cap(it) },
                refusals = runner?.refusals ?: 0,
                resumable = t.resumable,
                trickle = runner?.trickle ?: false,
                totalSpeed = rt.live.totalSpeed(),
                runningCount = rt.live.activeIds().size,
                linkEstimate = kbps.toLong() * 1000 / 8,
                delayMs = delayMs,
                bestFromHost = host?.let { memory.bestSpeed(it) } ?: 0,
            ),
        ).map { SlowReason(it.cause.name, it.value, it.canFix) }
    }

    // ---- dead links (G02, R13) ----

    fun archivedCopies(id: Long): List<ArchivedCopy> {
        val t = rt.dao.get(id) ?: throw IllegalArgumentException("no such download")
        DeadLinkRescue.refusal(t.url)?.let { throw RescueRefusedException(it.name) }
        // The archive gets the link and nothing else: no cookies, referer or user name of the download.
        val body = fetchText(rt.plainTransport(t), DeadLinkRescue.lookupUrl(t.url), "archive.org", MAX_ANSWER)
        val page = !TaskRunner.expectsBinary(t.displayName, t.mimeType)
        return DeadLinkRescue.parse(body, page).map { ArchivedCopy(it.url, it.date) }
    }

    internal fun fetchText(transport: Transport, url: String, who: String, max: Int): String =
        transport.newCall(TransportRequest(url, headers = mapOf("User-Agent" to DownloadsRuntime.DEFAULT_USER_AGENT))).execute().use { r ->
            if (r.code !in 200..299) throw IOException("$who answered HTTP ${r.code}")
            val out = java.io.ByteArrayOutputStream()
            val buf = ByteArray(8192)
            while (true) {
                val n = r.body.read(buf)
                if (n < 0) break
                out.write(buf, 0, n)
                if (out.size() > max) throw IOException("the answer of $who is too long")
            }
            out.toString("UTF-8")
        }

    // ---- release files (R25) ----

    fun releaseFiles(page: String, abis: List<String>): List<com.powerfast.model.ReleaseFile> {
        val api = com.powerfast.core.unique.ReleasePicker.apiUrl(page) ?: throw IllegalArgumentException("not a release page")
        val assets = org.json.JSONObject(fetchText(rt.plainTransport(null), api, "the site", 4 shl 20)).optJSONArray("assets") ?: return emptyList()
        val all = (0 until assets.length()).map { assets.getJSONObject(it) }
            .map { com.powerfast.model.ReleaseFile(it.optString("name"), it.optString("browser_download_url"), it.optLong("size")) }
            .filter { it.url.startsWith("https://") }.associateBy { it.name }
        return com.powerfast.core.unique.ReleasePicker.rank(all.keys.toList(), abis).mapNotNull { all[it] }
    }

    // ---- keep in sync (X06) ----

    fun checkForUpdate(id: Long): UpdateState {
        val t = rt.dao.get(id) ?: return UpdateState.UNKNOWN
        if (t.state != DownloadState.COMPLETED.name) return UpdateState.UNKNOWN
        val rec = rt.extras.task(id)
        val p = Probe(rt.transportFor(t)).probe(t.url)
        val result = SyncCheck.decide(
            rec.syncTag ?: t.validator, t.totalBytes, p.code, tagOf(p.headers), p.totalSize.takeIf { it > 0 },
            TaskRunner.isHtml(p.contentType) && TaskRunner.expectsBinary(t.displayName, t.mimeType),
        )
        rt.extras.putTask(id) { it.copy(syncCheckedAt = System.currentTimeMillis(), syncSame = if (result == SyncCheck.Result.SAME) it.syncSame + 1 else 0) }
        rt.events.info(id, "SYNC_CHECK", result.name)
        return UpdateState.valueOf(result.name)
    }

    /** Files the user wants kept in sync; a changed one is downloaded again, the old copy follows the file-exists rule. */
    private suspend fun syncDue() {
        if (!rt.network.state.connected || !rt.network.state.unmetered) return
        val now = System.currentTimeMillis()
        for (t in rt.dao.inStates(listOf(DownloadState.COMPLETED.name))) {
            val r = rt.extras.task(t.id)
            if (!r.keepInSync || SyncCheck.nextCheckAt(maxOf(r.syncCheckedAt, t.completedAt ?: 0), r.syncSame) > now) continue
            val result = try {
                checkForUpdate(t.id)
            } catch (e: IOException) {
                rt.events.warn(t.id, "SYNC_FAILED", e.message)
                continue
            }
            if (result == UpdateState.CHANGED) {
                rt.extras.putTask(t.id) { it.copy(hashes = emptyMap()) }
                rt.api.redownload(t.id)
            }
        }
    }

    companion object {
        const val WIFI = "wifi"
        const val MOBILE = "mobile"
        const val MOBILE_CONNECTIONS = 2
        private const val KEY_HOSTS = "hosts"
        private const val KEY_MONTH = "month"
        private const val KEY_USED = "used"
        private const val SYNC_TICKS = 3_600L
        private const val MAX_ANSWER = 256 * 1024

        /** ETag (weak ones too) or Last-Modified: enough to see that a file changed, never used to resume. */
        fun tagOf(headers: Map<String, List<String>>): String? {
            fun h(name: String) = headers.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value?.firstOrNull()?.trim()?.takeIf { it.isNotEmpty() }
            return h("ETag") ?: h("Last-Modified")
        }
    }
}
