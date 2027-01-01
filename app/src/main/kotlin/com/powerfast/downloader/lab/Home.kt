package com.powerfast.downloader.lab

import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.unique.FleetPlan
import com.powerfast.core.unique.FleetServer
import com.powerfast.core.unique.FleetWire
import com.powerfast.core.unique.Sealed
import com.powerfast.core.unique.StoreCache
import com.powerfast.core.unique.Ticket
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.nearby.Nearby
import com.powerfast.downloads.DownloadsShared
import com.powerfast.protocols.CancelSignal
import com.powerfast.protocols.RemoteTarget
import com.powerfast.protocols.ftp.FtpDirectCopy
import com.powerfast.streams.android.StreamJobState
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** R32: the phone keeps game updates for consoles and PCs at home. */
object ConsoleCache {
    data class State(val addresses: List<String>, val port: Int, val saved: Long, val fetched: Long)

    private val _state = MutableStateFlow<State?>(null)
    val state: StateFlow<State?> = _state
    private var server: StoreCache? = null
    private val dir get() = File(Lab.app.getExternalFilesDir(null) ?: Lab.app.filesDir, "console-cache")
    val limitGb: Long get() = Lab.get("cache_gb").toLongOrNull() ?: 20

    fun used(): Long = dir.walkBottomUp().filter { it.isFile }.sumOf { it.length() }

    @Synchronized
    fun start() {
        if (server != null) return
        val hosts = DownloadsShared.nearby(Lab.app).localAddresses().ifEmpty { throw IOException("wifi") }
        dir.mkdirs()
        val s = StoreCache(dir, { minOf(limitGb shl 30, used() + dir.usableSpace - (1L shl 30)) }, Lab.transport, { h, p -> Socket().apply { connect(InetSocketAddress(h, p), 15_000) } }, { hit, n ->
            _state.update { it?.let { s -> if (hit) s.copy(saved = s.saved + n) else s.copy(fetched = s.fetched + n) } }
        })
        val port = try { s.start(StoreCache.PORT) } catch (e: IOException) { s.close(); throw e }
        server = s
        _state.value = State(hosts, port, 0, 0)
        Lab.hold(this)
    }

    @Synchronized
    fun stop() { server?.close(); server = null; _state.value = null; Lab.release(this) }
    fun clear() { stop(); dir.deleteRecursively() }
}

/** X09: several phones record live streams together; the work of a phone that goes silent moves to another. */
object Team {
    data class State(val leading: Boolean, val ticket: Ticket, val rooms: List<FleetPlan.State> = emptyList(), val members: List<FleetPlan.Member> = emptyList(), val own: Set<String> = emptySet(), val error: String? = null)

    private val _state = MutableStateFlow<State?>(null)
    val state: StateFlow<State?> = _state
    private var server: FleetServer? = null
    private var plan: FleetPlan? = null
    private var loop: Job? = null
    private val jobs = HashMap<String, Long>()
    private val failed = HashMap<String, Long>()
    private val name = "${Nearby.phoneName} ${Ticket.newCode(4)}"

    fun lead() {
        leave()
        val hosts = DownloadsShared.nearby(Lab.app).localAddresses().ifEmpty { throw IOException("wifi") }
        val code = Ticket.newCode()
        val p = FleetPlan()
        Lab.list("team").forEach { m -> p.add(FleetPlan.Room(m["url"].toString(), m["label"]?.toString().orEmpty())) }
        val s = FleetServer(code, p)
        val t = Ticket(Ticket.Kind.TEAM, Nearby.phoneName, hosts, s.start(), code)
        server = s; plan = p
        begin(State(true, t))
    }

    fun join(t: Ticket) { leave(); begin(State(false, t)) }

    fun addRoom(url: String, label: String) { val p = plan ?: return; if (!url.startsWith("http")) throw IOException("this is not a web address"); p.add(FleetPlan.Room(url.trim(), label.trim())); saveRooms(p) }
    fun removeRoom(url: String) { plan?.let { it.remove(url); saveRooms(it) } }
    private fun saveRooms(p: FleetPlan) { Lab.putList("team", p.rooms().map { mapOf("url" to it.url, "label" to it.label) }); show() }
    private fun show() { val p = plan ?: return; _state.update { it?.copy(rooms = p.state(), members = p.members()) } }

    val slots: Int get() = Lab.get("team_slots").toIntOrNull() ?: 2
    val labels: Set<String> get() = Lab.get("team_labels").split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    private fun begin(s: State) {
        _state.value = s
        Lab.hold(this)
        loop = Lab.scope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                failed.entries.removeAll { now - it.value > 60_000 }
                // A recording that ended by itself (the stream is over or broke) is reported as failed, so another phone may try.
                val live = AppGraph.streams.entries.value.associate { it.job.id to it.job.state }
                jobs.entries.removeAll { (u, id) -> val st = live[id]; val over = st == null || st == StreamJobState.COMPLETED || st == StreamJobState.FAILED || st == StreamJobState.CANCELLED; if (over) failed[u] = now; over }
                val orders = try {
                    val p = plan
                    val o = if (p != null) p.report(name, slots, labels, jobs.keys.toSet(), failed.keys.toSet()).toSet() else ask(s.ticket)
                    _state.update { it?.copy(error = null) }
                    o
                } catch (e: IOException) {
                    _state.update { it?.copy(error = e.message) }
                    null // without the leader, everything that runs goes on
                }
                if (orders != null) {
                    for (u in jobs.keys.toList()) if (u !in orders) jobs.remove(u)?.let { AppGraph.streams.pause(it) } // ends a recording and keeps it
                    for (u in orders) if (u !in jobs && u !in failed) try { jobs[u] = record(u) } catch (e: CancellationException) { throw e } catch (e: Exception) { failed[u] = now }
                }
                _state.update { it?.copy(own = jobs.keys.toSet()) }
                show()
                delay(FleetPlan.REPORT_MS)
            }
        }
    }

    private fun ask(t: Ticket): Set<String> {
        val r = FleetWire.report(t.code, name, slots, labels, jobs.keys.toSet(), failed.keys.toSet())
        var last: IOException? = null
        for (h in t.hosts) try {
            // The other phone is in this network, so the proxy of the app does not apply.
            return DownloadsShared.nearby(Lab.app).direct().newCall(TransportRequest("${t.root(h)}/fleet", post = r.bytes)).execute().use { a ->
                if (a.code != 200) throw IOException("HTTP ${a.code}")
                FleetWire.orders(t.code, r, a.body.readBytes())
            }
        } catch (e: IOException) { last = e }
        throw last ?: IOException("unreachable")
    }

    private suspend fun record(url: String): Long {
        val p = AppGraph.streams.probe(url, emptyMap())
        val m = p.manifest?.takeIf { p.refusal == null || it.live } ?: throw IOException(p.refusal?.reason?.name ?: "no stream")
        if (!m.live || m.clipVariant == null) throw IOException("not live")
        return AppGraph.streams.engine.startLiveClip(m, "live-${java.net.URI(url).host}-${System.currentTimeMillis()}", null)
    }

    fun leave() {
        loop?.cancel(); loop = null
        server?.close(); server = null; plan = null
        val own = jobs.values.toList(); jobs.clear(); failed.clear()
        if (own.isNotEmpty()) Lab.scope.launch { own.forEach { AppGraph.streams.pause(it) } }
        if (_state.value != null) Lab.release(this)
        _state.value = null
    }
}

/** X15: from one FTP server straight to another. */
object FtpCopy {
    data class State(val done: Long = 0, val total: Long = -1, val running: Boolean = true, val error: String? = null)

    private val _state = MutableStateFlow<State?>(null)
    val state: StateFlow<State?> = _state
    private var cancel: CancelSignal? = null

    fun start(from: String, to: String) {
        if (_state.value?.running == true) return
        val a = RemoteTarget.parse(from.trim())
        val b = RemoteTarget.parse(to.trim()).let { if (it.path.endsWith("/")) it.withPath(it.path + (a.fileName ?: throw IOException("the first address has no file name"))) else it }
        val c = CancelSignal()
        cancel = c
        _state.value = State()
        Lab.hold(c)
        Lab.scope.launch {
            try {
                val route = com.powerfast.core.net.ProxySpec.parse(AppGraph.api.settings.first().proxy)
                val n = FtpDirectCopy(route).copy(a, b, c) { d, t -> _state.update { it?.copy(done = d, total = t) } }
                _state.value = State(n, n, false)
            } catch (e: Exception) {
                _state.value = State(running = false, error = e.message ?: e.javaClass.simpleName)
            } finally {
                Lab.release(c)
            }
        }
    }

    fun stop() { cancel?.cancel() }
}
