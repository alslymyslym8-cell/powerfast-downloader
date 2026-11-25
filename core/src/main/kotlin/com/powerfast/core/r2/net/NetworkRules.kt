package com.powerfast.core.r2.net

import java.net.InetAddress
import java.net.Socket
import javax.net.SocketFactory

/** Transport classes the rules know (A-0225, TDM-0008/0009). */
enum class NetType { WIFI, CELLULAR, ETHERNET, VPN, OTHER }

/** What the platform layer reports about one usable network. Pure data; filled by the Android monitor. */
data class NetInfo(
    val id: String,
    val type: NetType,
    val metered: Boolean,
    val roaming: Boolean = false,
    val validated: Boolean = true,
    /** Wi-Fi network name without quotes; null when unknown (no location permission) or not Wi-Fi. */
    val ssid: String? = null,
    val downstreamKbps: Int = 0,
)

/** A-0229 cellular prompt answer. */
enum class CellularChoice { ASK, ALWAYS, NEVER }

/**
 * Network policy of one download or of the app defaults. A-0225 allowed types, A-0230 roaming, A-0229 cellular
 * prompt, A-0231 large-file alert, TTL-0024 SSID whitelist, TDM-0021 Wi-Fi only on auto-retry,
 * TDM-0144 no cellular in the background, TDM-0008/0009 user-defined networks.
 */
data class NetPolicy(
    val allowedTypes: Set<NetType> = setOf(NetType.WIFI, NetType.CELLULAR, NetType.ETHERNET, NetType.VPN, NetType.OTHER),
    val allowMetered: Boolean = true,
    val allowRoaming: Boolean = false,
    val cellular: CellularChoice = CellularChoice.ASK,
    /** A-0231: ask before a file larger than this goes over mobile data; 0 = never ask. */
    val largeFileAlertBytes: Long = 100L shl 20,
    /** TTL-0024: when not empty, Wi-Fi counts only on these networks. */
    val ssidWhitelist: Set<String> = emptySet(),
    /** TDM-0021: automatic retries wait for Wi-Fi even if the first try may use mobile data. */
    val wifiOnlyOnAutoRetry: Boolean = false,
    /** TDM-0144: mobile data only while the app is in the foreground. */
    val noCellularInBackground: Boolean = false,
    /** TDM-0009: when not empty, only these network ids are used ("User Defined" mode). */
    val userDefinedNetworkIds: Set<String> = emptySet(),
)

object NetRules {
    enum class Verdict {
        ALLOWED,
        WAIT_WIFI,
        WAIT_NETWORK,
        WAIT_ROAMING,
        WAIT_SSID,
        WAIT_FOREGROUND,
        /** The UI must ask (cellular prompt or large-file alert) before this network is used. */
        ASK_CELLULAR,
        ASK_LARGE_FILE,
    }

    data class Context(
        val sizeBytes: Long? = null,
        val isAutoRetry: Boolean = false,
        val appInForeground: Boolean = true,
        /** The user already said yes for this download (A-0229 "once"). */
        val cellularConfirmedOnce: Boolean = false,
        val largeFileConfirmed: Boolean = false,
    )

    fun check(p: NetPolicy, n: NetInfo?, c: Context = Context()): Verdict {
        if (n == null || !n.validated) return Verdict.WAIT_NETWORK
        if (p.userDefinedNetworkIds.isNotEmpty() && n.id !in p.userDefinedNetworkIds) return Verdict.WAIT_NETWORK
        if (n.type !in p.allowedTypes) return if (n.type == NetType.CELLULAR) Verdict.WAIT_WIFI else Verdict.WAIT_NETWORK
        if (n.roaming && !p.allowRoaming) return Verdict.WAIT_ROAMING
        if (n.type == NetType.WIFI && p.ssidWhitelist.isNotEmpty()) {
            val ssid = n.ssid?.trim('"')
            if (ssid == null || p.ssidWhitelist.none { it.trim('"') == ssid }) return Verdict.WAIT_SSID
        }
        val mobile = n.type == NetType.CELLULAR
        if (n.metered && !p.allowMetered) return Verdict.WAIT_WIFI
        if (mobile) {
            if (c.isAutoRetry && p.wifiOnlyOnAutoRetry) return Verdict.WAIT_WIFI
            if (!c.appInForeground && p.noCellularInBackground) return Verdict.WAIT_FOREGROUND
            when (p.cellular) {
                CellularChoice.NEVER -> return Verdict.WAIT_WIFI
                CellularChoice.ASK -> if (!c.cellularConfirmedOnce) return if (c.appInForeground) Verdict.ASK_CELLULAR else Verdict.WAIT_WIFI
                CellularChoice.ALWAYS -> Unit
            }
        }
        if ((mobile || n.metered) && p.largeFileAlertBytes > 0 && !c.largeFileConfirmed) {
            val size = c.sizeBytes
            if (size != null && size > p.largeFileAlertBytes) return if (c.appInForeground) Verdict.ASK_LARGE_FILE else Verdict.WAIT_WIFI
        }
        return Verdict.ALLOWED
    }

    /** The best allowed network of several (TDM-0008): unmetered first, then faster, then stable by id. */
    fun choose(p: NetPolicy, nets: List<NetInfo>, c: Context = Context()): NetInfo? =
        nets.filter { check(p, it, c) == Verdict.ALLOWED }
            .sortedWith(compareBy<NetInfo>({ it.metered }, { -it.downstreamKbps }, { it.id }))
            .firstOrNull()

    /** FLD-0054 first-run Wi-Fi-only choice → the default policy. */
    fun firstRunPolicy(wifiOnly: Boolean): NetPolicy =
        if (wifiOnly) NetPolicy(allowedTypes = setOf(NetType.WIFI, NetType.ETHERNET), allowMetered = false, cellular = CellularChoice.NEVER)
        else NetPolicy(cellular = CellularChoice.ASK)

    /** A-0233 Wi-Fi lock: hold a high-performance Wi-Fi lock only while a transfer really runs on Wi-Fi. */
    fun wantWifiLock(enabled: Boolean, activeTransfers: Int, onWifi: Boolean): Boolean = enabled && activeTransfers > 0 && onWifi

    /** TDM-0010 / TDM-0141: boost needs Wi-Fi and mobile data both up; tells the UI what to offer. */
    enum class BoostHint { READY, ENABLE_MOBILE_DATA, ENABLE_WIFI, NOT_USEFUL }

    fun boostHint(nets: List<NetInfo>, sizeBytes: Long?, boostEnabled: Boolean): BoostHint {
        val wifi = nets.any { it.type == NetType.WIFI && it.validated }
        val cell = nets.any { it.type == NetType.CELLULAR && it.validated }
        if (sizeBytes != null && sizeBytes < (20L shl 20)) return BoostHint.NOT_USEFUL
        return when {
            wifi && cell -> BoostHint.READY
            wifi -> BoostHint.ENABLE_MOBILE_DATA
            cell -> BoostHint.ENABLE_WIFI
            else -> BoostHint.NOT_USEFUL
        }.let { if (it == BoostHint.READY && !boostEnabled) BoostHint.READY else it }
    }

    /** TDM-0141: offer the boost once per download when it is ready, off, and the file is big and slow. */
    fun shouldPromptBoost(hint: BoostHint, boostEnabled: Boolean, alreadyPrompted: Boolean, speedBytesPerSecond: Long, etaSeconds: Long?): Boolean =
        hint == BoostHint.READY && !boostEnabled && !alreadyPrompted && etaSeconds != null && etaSeconds > 300 && speedBytesPerSecond < (2L shl 20)
}

/**
 * A-0234 multi-network boost and A-0236 split requests across several interfaces: connections of one download
 * are shared between the allowed networks in proportion to their speed; every network keeps at least one.
 * Mobile data takes part only when the policy allows it for this download (never silently).
 */
object MultiNetwork {
    data class Share(val networkId: String, val connections: Int)

    fun split(p: NetPolicy, nets: List<NetInfo>, connections: Int, c: NetRules.Context = NetRules.Context(), measuredBytesPerSecond: Map<String, Long> = emptyMap()): List<Share> {
        val usable = nets.filter { NetRules.check(p, it, c) == NetRules.Verdict.ALLOWED }.sortedBy { it.id }
        val total = connections.coerceAtLeast(1)
        if (usable.isEmpty()) return emptyList()
        if (usable.size == 1 || total == 1) {
            val best = NetRules.choose(p, usable, c) ?: usable.first()
            return listOf(Share(best.id, total))
        }
        val use = usable.take(total)
        fun weight(n: NetInfo): Double = (measuredBytesPerSecond[n.id]?.takeIf { it > 0 }?.toDouble() ?: (n.downstreamKbps.takeIf { it > 0 }?.times(125.0)) ?: 1.0)
        val sum = use.sumOf { weight(it) }
        val out = use.associate { it.id to 1 }.toMutableMap()
        var left = total - use.size
        // Largest-remainder method on the spare connections.
        val exact = use.associate { it.id to (weight(it) / sum * (total - use.size)) }
        for (n in use) {
            val whole = exact.getValue(n.id).toInt()
            out[n.id] = out.getValue(n.id) + whole
            left -= whole
        }
        for (n in use.sortedByDescending { exact.getValue(it.id) - exact.getValue(it.id).toInt() }) {
            if (left <= 0) break
            out[n.id] = out.getValue(n.id) + 1
            left--
        }
        return use.map { Share(it.id, out.getValue(it.id)) }
    }

    /** Which network a segment index uses, round-robin by share (stable for a given split). */
    fun networkFor(segmentIndex: Int, shares: List<Share>): String? {
        val total = shares.sumOf { it.connections }
        if (total <= 0) return null
        var k = ((segmentIndex % total) + total) % total
        for (s in shares) {
            if (k < s.connections) return s.networkId
            k -= s.connections
        }
        return shares.last().networkId
    }
}

/**
 * A-0235 bind to an interface or source address: sockets are bound to a local address before connecting.
 * On Android the platform layer passes `Network.getSocketFactory()` as [delegate] instead (binding by network).
 */
class BoundSocketFactory(private val local: InetAddress, private val delegate: SocketFactory = getDefault()) : SocketFactory() {
    private fun bind(s: Socket): Socket {
        if (!s.isBound) s.bind(java.net.InetSocketAddress(local, 0))
        return s
    }

    override fun createSocket(): Socket = bind(delegate.createSocket())

    override fun createSocket(host: String, port: Int): Socket = delegate.createSocket(host, port, local, 0)

    override fun createSocket(host: String, port: Int, localHost: InetAddress, localPort: Int): Socket = delegate.createSocket(host, port, local, localPort)

    override fun createSocket(host: InetAddress, port: Int): Socket = delegate.createSocket(host, port, local, 0)

    override fun createSocket(address: InetAddress, port: Int, localAddress: InetAddress, localPort: Int): Socket = delegate.createSocket(address, port, local, localPort)

    companion object {
        /** Finds the first address of the interface named [name] (e.g. "wlan0"); IPv4 preferred. Null if absent or down. */
        fun addressOf(name: String, interfaces: List<java.net.NetworkInterface> = java.util.Collections.list(java.net.NetworkInterface.getNetworkInterfaces())): InetAddress? {
            val nif = interfaces.firstOrNull { it.name == name && runCatching { it.isUp }.getOrDefault(false) } ?: return null
            val addrs = java.util.Collections.list(nif.inetAddresses)
            return addrs.firstOrNull { it is java.net.Inet4Address } ?: addrs.firstOrNull()
        }
    }
}
