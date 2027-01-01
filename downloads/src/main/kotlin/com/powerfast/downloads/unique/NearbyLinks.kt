package com.powerfast.downloads.unique

import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.Transport
import com.powerfast.core.unique.DataLender
import com.powerfast.core.unique.SealedTransport
import com.powerfast.core.unique.Ticket
import com.powerfast.downloads.DownloadsRuntime
import java.io.IOException
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient

/** This phone lending its mobile data: [usedBytes] of [limitBytes]. */
data class Lending(val ticket: Ticket, val limitBytes: Long, val usedBytes: Long)

/** Phones nearby: lent mobile data (X27), and the sender's own hotspot as the network of a transfer (X14). */
class NearbyLinks internal constructor(private val rt: DownloadsRuntime, private val mobile: MobilePath) {
    private val _lending = MutableStateFlow<Lending?>(null)
    val lending: StateFlow<Lending?> = _lending
    private val _lenders = MutableStateFlow<List<Ticket>>(emptyList())
    val lenders: StateFlow<List<Ticket>> = _lenders
    private var server: DataLender? = null
    private val cm = rt.context.getSystemService(ConnectivityManager::class.java)

    @Synchronized
    fun lend(name: String, limitBytes: Long): Ticket {
        stopLending()
        if (!mobile.suitable()) throw IOException("wifi")
        val hosts = localAddresses().ifEmpty { throw IOException("wifi") }
        val code = Ticket.newCode()
        val used = java.util.concurrent.atomic.AtomicLong()
        val s = DataLender(
            code,
            budget = { if (mobile.network() == null) 0 else limitBytes - used.get() },
            resolve = { h -> (mobile.network() ?: throw IOException("no mobile network")).getAllByName(h).toList() },
            connect = { a ->
                val socket = (mobile.network() ?: throw IOException("no mobile network")).socketFactory.createSocket()
                try { socket.apply { connect(a, 8_000) } } catch (e: IOException) { socket.close(); throw e }
            },
            onBytes = { n ->
                val u = used.addAndGet(n)
                _lending.value?.let { l -> if (u - l.usedBytes > 256 * 1024 || u >= limitBytes) _lending.value = l.copy(usedBytes = u) }
            },
        )
        mobile.hold()
        val t = try {
            Ticket(Ticket.Kind.LANE, name, hosts, s.start(), code, limitBytes)
        } catch (e: IOException) {
            s.close(); mobile.release()
            throw e
        }
        server = s
        _lending.value = Lending(t, limitBytes, 0)
        return t
    }

    @Synchronized
    fun stopLending() {
        server?.let { it.close(); mobile.release() }
        server = null
        _lending.value = null
    }

    fun use(t: Ticket) { require(t.kind == Ticket.Kind.LANE); _lenders.value = (_lenders.value.filter { it.hosts.none(t.hosts::contains) } + t).takeLast(4) }
    fun forget(t: Ticket) { _lenders.value = _lenders.value - t }

    /** Only for https links: then the lending phone cannot read what passes through it. */
    internal fun lanesFor(url: String): List<Pair<String, Transport>> =
        if (!url.startsWith("https://", true) || !mobile.suitable()) emptyList()
        else _lenders.value.map { t -> "phone-${t.code.take(6)}" to OkHttpTransport(rt.http, ProxyRoute.Http(t.hosts.first(), t.port, DataLender.USER, t.code), connectTimeoutMs = 4_000) }

    // ---- the sender's hotspot ----

    private val networks = ConcurrentHashMap<String, Transport>()

    /** Opens the way to the phone that offers [t] at [host]; fails when it does not answer or does not know the code. */
    fun open(t: Ticket, host: String, network: Network?) {
        val plain = OkHttpTransport(if (network == null) rt.http else clientOn(rt.http, network), ProxyRoute.Direct, connectTimeoutMs = 4_000)
        val way = SealedTransport(plain, t, t.root(host))
        way.hello()
        networks["$host:${t.port}"] = way
        rt.network.nearby = networks.isNotEmpty()
    }

    fun close(t: Ticket, host: String) {
        networks.remove("$host:${t.port}")
        rt.network.nearby = networks.isNotEmpty()
    }

    internal fun transportFor(url: String): Transport? = if (networks.isEmpty()) null else runCatching { java.net.URI(url) }.getOrNull()?.let { networks["${it.host?.trim('[', ']')}:${it.port}"] }

    /** For addresses in the same network. */
    fun direct(): Transport = OkHttpTransport(rt.http, ProxyRoute.Direct, connectTimeoutMs = 4_000)

    /** Addresses of this phone in local networks: Wi-Fi, cable and its own hotspot, never the mobile operator's or a VPN's. */
    fun localAddresses(): List<String> {
        @Suppress("DEPRECATION")
        val other = cm.allNetworks.filter { n -> cm.getNetworkCapabilities(n)?.let { it.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || it.hasTransport(NetworkCapabilities.TRANSPORT_VPN) } == true }
            .mapNotNull { n: Network -> cm.getLinkProperties(n)?.let(LinkProperties::getInterfaceName) }
        return try {
            NetworkInterface.getNetworkInterfaces().toList()
                .filter { it.isUp && !it.isLoopback && !it.isPointToPoint && it.name !in other && NOT_LOCAL.none(it.name::startsWith) }
                .flatMap { it.inetAddresses.toList() }
                .filter { a: InetAddress -> a is Inet4Address && a.isSiteLocalAddress }
                .mapNotNull { it.hostAddress }.distinct().take(4)
        } catch (e: java.net.SocketException) {
            emptyList()
        }
    }

    internal companion object {
        private val NOT_LOCAL = listOf("rmnet", "ccmni", "pdp", "tun", "ppp", "dummy", "v4-rmnet", "ipsec")

        fun clientOn(base: OkHttpClient, network: Network): OkHttpClient = base.newBuilder()
            .socketFactory(network.socketFactory)
            .dns { hostname -> network.getAllByName(hostname).toList() }
            .connectionPool(ConnectionPool(4, 30, TimeUnit.SECONDS))
            .build()
    }
}
