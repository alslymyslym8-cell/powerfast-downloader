package com.powerfast.downloads.net

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule

/**
 * Network rules (A-0222 Wi-Fi only, A-0226/A-0227 unmetered only): follows the default network and tells
 * the scheduler about every change, so waiting tasks resume by themselves when the network returns.
 */
internal class NetworkMonitor(private val context: Context, private val onChange: () -> Unit) {
    /**
     * [validated]: NET_CAPABILITY_VALIDATED (Android checked the network reaches the internet);
     * [captivePortal]: NET_CAPABILITY_CAPTIVE_PORTAL (a sign-in page is in the way).
     */
    data class State(
        val connected: Boolean,
        val wifi: Boolean,
        val unmetered: Boolean,
        val validated: Boolean = connected,
        val captivePortal: Boolean = false,
    )

    /** Increases each time the default network becomes validated (a new network or a portal sign-in done). */
    @Volatile var validationEpoch: Long = 1
        private set

    private val cm = context.getSystemService(ConnectivityManager::class.java)

    @Volatile private var system: State = readNow()

    /** A direct link to a nearby phone is up (X14): without any other network it still counts as connected. */
    @Volatile var nearby: Boolean = false
        set(value) {
            if (field == value) return
            field = value
            onChange()
        }

    val state: State get() = system.let { if (nearby && !it.connected) State(true, true, true) else it }

    @Volatile private var started = false

    fun start() {
        if (started) return
        started = true
        try {
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    validationEpoch++ // another network: a portal seen on the old one says nothing about it
                    update(cm.getNetworkCapabilities(network))
                }

                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                    update(caps)
                }

                override fun onLost(network: Network) {
                    val next = State(false, false, false)
                    if (next != system) {
                        system = next
                        onChange()
                    }
                }
            })
        } catch (e: RuntimeException) {
            // Too many callbacks or a restricted profile: fall back to the snapshot taken at start.
        }
    }

    private fun update(caps: NetworkCapabilities?) {
        val next = from(caps)
        if (next != system) {
            if (next.validated && !system.validated) validationEpoch++
            system = next
            onChange()
        }
    }

    private fun readNow(): State = try {
        from(cm.activeNetwork?.let { cm.getNetworkCapabilities(it) })
    } catch (e: RuntimeException) {
        State(true, false, false)
    }

    private fun from(caps: NetworkCapabilities?): State {
        if (caps == null || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return State(false, false, false)
        val unmetered = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) ||
            (Build.VERSION.SDK_INT >= 30 && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_TEMPORARILY_NOT_METERED))
        val wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
            (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) && unmetered)
        val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val portal = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)
        return State(true, wifi, unmetered, validated, portal)
    }

    fun satisfies(rule: NetworkRule, s: State = state): Boolean = when (rule) {
        NetworkRule.ANY -> s.connected
        NetworkRule.WIFI_ONLY -> s.connected && s.wifi
        NetworkRule.UNMETERED_ONLY -> s.connected && s.unmetered
    }

    fun waitState(s: State = state): DownloadState = if (!s.connected) DownloadState.WAITING_NETWORK else DownloadState.WAITING_WIFI
}
