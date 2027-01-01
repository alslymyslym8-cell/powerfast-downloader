package com.powerfast.torrent.logic

import com.powerfast.model.NetworkRule
import com.powerfast.torrent.EncryptionMode
import com.powerfast.torrent.TorrentSettings
import java.net.URI
import java.util.Locale

/**
 * Proxy plan for the torrent session (ADR-019, SR-7 "fail closed").
 *
 * libtorrent can send TCP peer connections, HTTP trackers and host-name lookups through a SOCKS5 or HTTP proxy,
 * but it has no proxy path for every UDP-based feature that a mobile client uses by default. So behind a proxy the
 * plan turns off everything that could leave the device directly (DHT, LSD, uTP, UPnP/NAT-PMP, incoming peers,
 * UDP and WebTorrent trackers, web seeds); a proxy type it cannot honour at all is refused and the engine does not
 * start. Nothing is ever sent directly "for a moment".
 */
sealed interface ProxyPlan {
    data object Direct : ProxyPlan

    data class Proxied(
        val type: Type,
        val host: String,
        val port: Int,
        val username: String?,
        val password: String?,
    ) : ProxyPlan {
        enum class Type { SOCKS5, HTTP }

        override fun toString(): String = "Proxied(type=$type, host=$host, port=$port, auth=${username != null})"
    }

    data class Refused(val reason: String) : ProxyPlan

    companion object {
        fun from(proxy: String?): ProxyPlan {
            if (proxy.isNullOrBlank()) return Direct
            val uri = try {
                URI(proxy.trim())
            } catch (e: Exception) {
                return Refused("proxy address is not a valid URI")
            }
            val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return Refused("proxy address has no scheme")
            val host = uri.host?.takeIf { it.isNotBlank() } ?: return Refused("proxy address has no host")
            val port = uri.port
            if (port !in 1..65535) return Refused("proxy port is missing or invalid")
            val (user, pass) = uri.rawUserInfo?.let { info ->
                val i = info.indexOf(':')
                val u = java.net.URLDecoder.decode(if (i >= 0) info.substring(0, i) else info, "UTF-8")
                val p = if (i >= 0) java.net.URLDecoder.decode(info.substring(i + 1), "UTF-8") else null
                u to p
            } ?: (null to null)
            val type = when (scheme) {
                "socks5", "socks5h" -> Proxied.Type.SOCKS5
                "http" -> Proxied.Type.HTTP
                // SOCKS4 cannot resolve host names at the proxy (DNS would leak); a TLS link to the proxy itself
                // (https://) is not supported by libtorrent. Both are refused rather than downgraded.
                "socks4", "socks4a" -> return Refused("SOCKS4 proxies cannot carry torrent traffic without leaking DNS")
                "https" -> return Refused("TLS connections to the proxy are not supported for torrents")
                else -> return Refused("proxy type '$scheme' is not supported for torrents")
            }
            if (user != null && user.length > 255) return Refused("proxy user name too long")
            if (pass != null && pass.length > 255) return Refused("proxy password too long")
            return Proxied(type, host, port, user?.takeIf { it.isNotEmpty() }, pass)
        }
    }
}

/** What Android currently offers (filled by the network watcher). */
data class NetworkSnapshot(
    val connected: Boolean,
    val wifi: Boolean,
    val metered: Boolean,
    val vpn: Boolean,
    val interfaceName: String?,
    /** R35: a mobile network kept open beside Wi-Fi, when the user wants both. */
    val mobileInterface: String? = null,
)

sealed interface NetworkDecision {
    data class Allowed(val bindInterface: String?, val metered: Boolean, val second: String? = null) : NetworkDecision
    data class Blocked(val reason: Reason) : NetworkDecision
    enum class Reason { NO_NETWORK, WAITING_WIFI, WAITING_UNMETERED, NO_INTERFACE }
}

/** "Only on Wi-Fi" / unmetered / bind-to-network rule for the torrent session. */
object NetworkGate {
    fun decide(rule: NetworkRule, bindToNetwork: Boolean, n: NetworkSnapshot): NetworkDecision {
        if (!n.connected) return NetworkDecision.Blocked(NetworkDecision.Reason.NO_NETWORK)
        when (rule) {
            NetworkRule.WIFI_ONLY -> if (!n.wifi) return NetworkDecision.Blocked(NetworkDecision.Reason.WAITING_WIFI)
            NetworkRule.UNMETERED_ONLY -> if (n.metered) return NetworkDecision.Blocked(NetworkDecision.Reason.WAITING_UNMETERED)
            NetworkRule.ANY -> {}
        }
        if (bindToNetwork) {
            val iface = n.interfaceName?.takeIf { it.isNotBlank() }
                ?: return NetworkDecision.Blocked(NetworkDecision.Reason.NO_INTERFACE)
            return NetworkDecision.Allowed(iface, n.metered)
        }
        // R35: only a rule that permits mobile data may add it, and never beside a VPN (it would go around it).
        val second = n.mobileInterface?.takeIf { rule == NetworkRule.ANY && n.wifi && !n.vpn && n.interfaceName != null && it != n.interfaceName }
        return NetworkDecision.Allowed(if (second != null) n.interfaceName else null, n.metered, second)
    }
}

/** Tracker list rules: default list (A-0316), WebTorrent off (ADR-007), UDP removed behind a proxy (ADR-019). */
object TrackerRules {
    private fun scheme(url: String) = url.substringBefore("://", "").lowercase(Locale.ROOT)

    fun isWebTorrent(url: String) = scheme(url) == "ws" || scheme(url) == "wss"
    fun isUdp(url: String) = scheme(url) == "udp"
    fun isSupported(url: String) = scheme(url) in setOf("http", "https", "udp")

    fun isI2p(url: String): Boolean = runCatching { java.net.URI(url).host }.getOrNull()?.lowercase(Locale.ROOT)?.endsWith(".i2p") == true

    /** R20: this torrent belongs to I2P. One that also has ordinary trackers does so only while I2P is switched on. */
    fun goesI2p(trackers: List<String>, i2pOn: Boolean): Boolean = trackers.any(::isI2p) && (i2pOn || trackers.all(::isI2p))

    fun prepare(own: List<String>, defaults: List<String>, addDefaults: Boolean, proxied: Boolean): List<String> {
        val all = LinkedHashSet<String>()
        own.forEach { all += it.trim() }
        // Public trackers would show the address of someone who uses an I2P torrent.
        if (addDefaults && !goesI2p(own.filter { it.isNotBlank() }, false)) defaults.forEach { all += it.trim() }
        return all.filter { it.isNotEmpty() && isSupported(it) && !(proxied && isUdp(it)) }
    }

    /** Parses the user-editable default list (one URL per line; blank lines and '#' comments ignored). */
    fun parseList(text: String): List<String> =
        text.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") && isSupported(it) }.distinct()
}

/**
 * The complete libtorrent session configuration, as plain values so the fail-closed rules are tested on the JVM.
 * [com.powerfast.torrent.engine.TorrentEngine] copies every field into a SettingsPack and reads them back.
 */
data class SessionConfig(
    val listenInterfaces: String,
    val outgoingInterfaces: String,
    val enableDht: Boolean,
    val enableLsd: Boolean,
    val enableUpnp: Boolean,
    val enableNatpmp: Boolean,
    val enableIncomingTcp: Boolean,
    val enableIncomingUtp: Boolean,
    val enableOutgoingUtp: Boolean,
    val enableOutgoingTcp: Boolean,
    val anonymousMode: Boolean,
    val encryption: EncryptionMode,
    val proxy: ProxyPlan,
    val downloadRateLimit: Int,      // 0 = unlimited (libtorrent)
    val uploadRateLimit: Int,
    val activeDownloads: Int,
    val activeSeeds: Int,
    val activeLimit: Int,
    val connectionsLimit: Int,
    val stripWebSeeds: Boolean,
    val stripUdpTrackers: Boolean,
    val pexAllowed: Boolean,
    val userAgent: String,
    val i2pPort: Int = 0,
) {
    val proxied: Boolean get() = proxy is ProxyPlan.Proxied

    companion object {
        const val USER_AGENT = "PowerFast"

        /** Null limit or a limit above Int.MAX_VALUE becomes 0 (unlimited); the smaller of user cap and budget wins. */
        fun rate(userCap: Long?, budget: Long?): Int {
            val v = listOfNotNull(userCap?.takeIf { it > 0 }, budget?.takeIf { it > 0 }).minOrNull() ?: return 0
            return if (v >= Int.MAX_VALUE) 0 else v.toInt()
        }

        fun build(
            s: TorrentSettings,
            proxy: ProxyPlan,
            network: NetworkDecision.Allowed,
            budgetDown: Long? = null,
            budgetUp: Long? = null,
        ): SessionConfig {
            require(proxy !is ProxyPlan.Refused) { "refused proxy must never reach the session" }
            val proxied = proxy is ProxyPlan.Proxied
            val port = if (s.randomPort) 0 else s.listenPort.coerceIn(1024, 65535)
            val second = network.second?.takeIf { !proxied }
            val first = network.bindInterface?.takeIf { network.second == null || second != null }
            val listen = first?.let { "$it:$port" + (second?.let { m -> ",$m:$port" } ?: "") } ?: "0.0.0.0:$port,[::]:$port"
            val incoming = s.incomingConnections && !proxied
            return SessionConfig(
                listenInterfaces = listen,
                outgoingInterfaces = listOfNotNull(first, second).joinToString(","),
                enableDht = s.dht && !proxied,
                enableLsd = s.lsd && !proxied,
                enableUpnp = s.portMapping && incoming,
                enableNatpmp = s.portMapping && incoming,
                enableIncomingTcp = incoming,
                enableIncomingUtp = incoming && s.utp,
                enableOutgoingUtp = s.utp && !proxied,
                enableOutgoingTcp = true,
                anonymousMode = s.anonymousMode,
                encryption = s.encryption,
                proxy = proxy,
                downloadRateLimit = rate(s.downloadLimit, budgetDown),
                uploadRateLimit = rate(s.uploadLimit, budgetUp),
                activeDownloads = s.maxActiveDownloads.coerceIn(1, 50),
                activeSeeds = if (s.seedingEnabled) s.maxActiveSeeds.coerceIn(0, 50) else 0,
                activeLimit = (s.maxActiveDownloads.coerceIn(1, 50) + s.maxActiveSeeds.coerceIn(0, 50)),
                connectionsLimit = s.maxConnections.coerceIn(10, 2000),
                stripWebSeeds = proxied,
                stripUdpTrackers = proxied,
                pexAllowed = s.pex,
                userAgent = if (s.anonymousMode) "" else USER_AGENT,
                // With a proxy every connection belongs to the proxy.
                i2pPort = if (proxied) 0 else s.i2pPort,
            )
        }
    }
}
