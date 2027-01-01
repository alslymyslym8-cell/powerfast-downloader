package com.powerfast.downloader.nearby

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.net.wifi.WifiManager
import android.net.wifi.WifiNetworkSpecifier
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.powerfast.core.unique.FileShare
import com.powerfast.core.unique.Ticket
import com.powerfast.downloader.AppGraph
import com.powerfast.downloads.Downloads
import com.powerfast.downloads.DownloadsShared
import com.powerfast.downloads.HostedWork
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadState
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.FileInputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** A file this phone gives to a nearby phone. */
data class Offer(val ticket: Ticket, val uri: Uri, val sent: Long = 0)

/**
 * Direct transfers between phones (X13, X14, R19) and the service host for them: while a file is offered or mobile
 * data is lent, the downloads service keeps the app running and shows its notification.
 */
@SuppressLint("MissingPermission") // every caller asks for the permission first; a refusal arrives as SecurityException
object Nearby {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var app: Context
    private val _offer = MutableStateFlow<Offer?>(null)
    val offer: StateFlow<Offer?> = _offer
    private val needs = MutableStateFlow(false)
    private var share: FileShare? = null
    private var hotspot: WifiManager.LocalOnlyHotspotReservation? = null
    private var bluetooth: BluetoothServerSocket? = null
    private val joined = HashMap<String, ConnectivityManager.NetworkCallback>()
    private val links get() = DownloadsShared.nearby(app)
    private val SERVICE: UUID = UUID.fromString("6f1d7c0e-52a4-4b0b-9a63-7f0c5d3b9e21")

    fun init(context: Context) {
        app = context.applicationContext
        Downloads.register(app, object : HostedWork {
            override val needsHost: StateFlow<Boolean> = needs
            override suspend fun onHostAttached() = Unit
            override suspend fun onHostReleased() = Unit
            override suspend fun checkpoint() = Unit
            override fun applyRateBudget(downloadBytesPerSecond: Long?) = Unit
            override suspend fun onProxy(proxy: String?) = Unit
        })
        scope.launch { combine(_offer, links.lending) { a, b -> a != null || b != null }.collect { needs.value = it } }
    }

    val phoneName: String get() = Build.MODEL ?: "Android"

    // ---- sending ----

    /** Opens the file at [position]; content providers give a descriptor that can be positioned. */
    private fun open(uri: Uri, position: Long): java.io.InputStream {
        val fd = app.contentResolver.openFileDescriptor(uri, "r") ?: throw IOException("cannot open the file")
        return object : ParcelFileDescriptor.AutoCloseInputStream(fd) {}.also { (it as FileInputStream).channel.position(position) }
    }

    fun nameAndSize(uri: Uri): Pair<String, Long> {
        var name = uri.lastPathSegment?.substringAfterLast('/') ?: "file"
        var size = -1L
        if (uri.scheme == "content") {
            app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) { c.getString(0)?.let { name = it }; if (!c.isNull(1)) size = c.getLong(1) }
            }
        }
        if (size < 0) size = app.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize } ?: -1
        if (size <= 0) throw IOException("the size of the file is unknown")
        return name to size
    }

    /** Offers [uri] in the current Wi-Fi, or over a hotspot of this phone when [ownHotspot] is set. */
    suspend fun offer(uri: Uri, ownHotspot: Boolean): Offer = withContext(Dispatchers.IO) {
        stopOffer()
        val (name, size) = nameAndSize(uri)
        val wifi = if (ownHotspot) startHotspot() else null
        try {
            // The interface of a new hotspot gets its address a moment later.
            var hosts = links.localAddresses()
            if (ownHotspot) for (i in 0 until 20) { if (hosts.isNotEmpty() && i > 3) break; delay(250); hosts = links.localAddresses() }
            if (hosts.isEmpty()) throw IOException("wifi")
            val code = Ticket.newCode()
            val sent = AtomicLong()
            val s = FileShare(code, size, open = { from -> open(uri, from) }, onBytes = { n ->
                val v = sent.addAndGet(n)
                _offer.value?.let { o -> if (v - o.sent > 256 * 1024 || v >= size) _offer.value = o.copy(sent = v) }
            })
            share = s
            Offer(Ticket(Ticket.Kind.FILE, name, hosts, s.start(), code, size, wifi), uri).also { _offer.value = it }
        } catch (e: Exception) {
            stopOffer()
            throw e
        }
    }

    fun stopOffer() {
        stopBluetooth()
        share?.close(); share = null
        hotspot?.close(); hotspot = null
        _offer.value = null
    }

    private suspend fun startHotspot(): Ticket.Wifi = withTimeoutOrNull(20_000) {
        suspendCancellableCoroutine { c ->
            val wm = app.getSystemService(WifiManager::class.java)
            wm.startLocalOnlyHotspot(object : WifiManager.LocalOnlyHotspotCallback() {
                override fun onStarted(r: WifiManager.LocalOnlyHotspotReservation) {
                    hotspot = r
                    @Suppress("DEPRECATION")
                    val w = if (Build.VERSION.SDK_INT >= 30) {
                        r.softApConfiguration.let { Ticket.Wifi(if (Build.VERSION.SDK_INT >= 33) it.wifiSsid?.toString()?.trim('"').orEmpty() else it.ssid.orEmpty(), it.passphrase.orEmpty()) }
                    } else {
                        r.wifiConfiguration.let { Ticket.Wifi(it?.SSID.orEmpty(), it?.preSharedKey.orEmpty()) }
                    }
                    if (c.isActive) c.resume(Result.success(w)) else r.close()
                }

                override fun onStopped() { hotspot = null; if (_offer.value?.ticket?.wifi != null) stopOffer() }
                override fun onFailed(reason: Int) { if (c.isActive) c.resume(Result.failure(IOException("hotspot error $reason"))) }
            }, Handler(Looper.getMainLooper()))
        }
    }?.getOrThrow() ?: throw IOException("hotspot timeout")

    // ---- the ticket over Bluetooth (X14) ----

    fun pairedPhones(): List<BluetoothDevice> = app.getSystemService(BluetoothManager::class.java)?.adapter?.takeIf { it.isEnabled }?.bondedDevices?.sortedBy { it.name.orEmpty() }.orEmpty()

    fun nameOf(d: BluetoothDevice): String = d.name ?: d.address

    /** Gives the ticket to every paired phone that asks, until [stopBluetooth] or the end of the offer. */
    fun giveOverBluetooth(t: Ticket) {
        stopBluetooth()
        val adapter = app.getSystemService(BluetoothManager::class.java)?.adapter?.takeIf { it.isEnabled } ?: throw IOException("bluetooth")
        val server = adapter.listenUsingRfcommWithServiceRecord("PowerFast", SERVICE)
        bluetooth = server
        scope.launch {
            while (true) {
                val s = try { server.accept() } catch (e: IOException) { break }
                try {
                    val b = t.toBytes()
                    DataOutputStream(s.outputStream).run { writeShort(b.size); write(b); flush() }
                    withTimeoutOrNull(5_000) { withContext(Dispatchers.IO) { runCatching { s.inputStream.read() } } }
                } catch (e: IOException) {
                    // The other phone went away; the next one may ask.
                } finally {
                    runCatching { s.close() }
                }
            }
        }
    }

    fun stopBluetooth() { runCatching { bluetooth?.close() }; bluetooth = null }

    suspend fun askOverBluetooth(d: BluetoothDevice): Ticket = withContext(Dispatchers.IO) {
        val s: BluetoothSocket = d.createRfcommSocketToServiceRecord(SERVICE)
        val guard = scope.launch { delay(20_000); runCatching { s.close() } }
        try {
            s.connect()
            val i = DataInputStream(s.inputStream)
            val n = i.readUnsignedShort()
            if (n > 2_000) throw IOException("unknown answer")
            val b = ByteArray(n)
            i.readFully(b)
            s.outputStream.write(1)
            Ticket.fromBytes(b)
        } finally {
            guard.cancel()
            runCatching { s.close() }
        }
    }

    // ---- receiving ----

    /** Joins the hotspot when there is one, finds the address that answers, and adds a normal download. Returns its id. */
    suspend fun receive(t: Ticket): Long = withContext(Dispatchers.IO) {
        require(t.kind == Ticket.Kind.FILE)
        val wifi = t.wifi
        val net = if (wifi != null && Build.VERSION.SDK_INT >= 29) join(wifi) else null
        try {
            val host = t.hosts.firstOrNull { answers(t, it, net?.first) } ?: throw IOException("unreachable")
            if (net != null) links.route(host, net.first)
            val id = AppGraph.api.add(AddRequest(url = t.url(host), fileName = t.name, onDuplicate = com.powerfast.model.ConflictPolicy.RENAME))
            if (net != null) {
                joined[host] = net.second
                // The phone leaves the hotspot when the file is complete or the download was removed.
                scope.launch {
                    AppGraph.api.downloads.first { l -> l.firstOrNull { it.id == id }.let { it == null || it.state == DownloadState.COMPLETED } }
                    links.route(host, null)
                    joined.remove(host)?.let(::leave)
                }
            }
            id
        } catch (e: Exception) {
            net?.second?.let(::leave)
            throw e
        }
    }

    private fun leave(cb: ConnectivityManager.NetworkCallback) { runCatching { app.getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(cb) } }

    private fun answers(t: Ticket, host: String, network: Network?): Boolean = try {
        val u = URL(t.url(host))
        val c = (if (network != null) network.openConnection(u, java.net.Proxy.NO_PROXY) else u.openConnection(java.net.Proxy.NO_PROXY)) as HttpURLConnection
        try {
            c.requestMethod = "HEAD"; c.connectTimeout = 3_000; c.readTimeout = 3_000
            c.responseCode == 200 && c.contentLengthLong == t.size
        } finally {
            c.disconnect()
        }
    } catch (e: IOException) {
        false
    }

    @androidx.annotation.RequiresApi(29)
    private suspend fun join(w: Ticket.Wifi): Pair<Network, ConnectivityManager.NetworkCallback> {
        val cm = app.getSystemService(ConnectivityManager::class.java)
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .setNetworkSpecifier(WifiNetworkSpecifier.Builder().setSsid(w.ssid).apply { if (w.pass.isNotEmpty()) setWpa2Passphrase(w.pass) }.build())
            .build()
        var used: ConnectivityManager.NetworkCallback? = null
        val n = withTimeoutOrNull(60_000) {
            suspendCancellableCoroutine<Network?> { c ->
                val cb = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) { if (c.isActive) c.resume(network) }
                    override fun onUnavailable() { if (c.isActive) c.resume(null) }
                }
                used = cb
                cm.requestNetwork(request, cb)
            }
        }
        val cb = used
        if (n == null || cb == null) { cb?.let(::leave); throw IOException("join") }
        return n to cb
    }
}
