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
        val cellular: Boolean = false,
    ) {
        fun parallelLimit(global: Int, mobile: Int?): Int = if (cellular && !wifi && mobile != null) minOf(global, mobile) else global

        fun allowsDownload(global: NetworkRule, task: NetworkRule, size: Long?, wifiAboveBytes: Long?): Boolean =
            allows(global) && allows(task) && (wifi || size == null || wifiAboveBytes == null || size <= wifiAboveBytes)

        fun allows(rule: NetworkRule): Boolean = connected && when (rule) {
            NetworkRule.ANY -> true
            NetworkRule.WIFI_ONLY -> wifi
            NetworkRule.UNMETERED_ONLY -> unmetered
        }
    }

    /** Increases each time the default network becomes validated (a new network or a portal sign-in done). */
    @Volatile var validationEpoch: Long = 1
        private set

    private val cm = context.getSystemService(ConnectivityManager::class.java)

    @Volatile var state: State = readNow()
        private set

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
                    if (next != state) {
                        state = next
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
        if (next != state) {
            if (next.validated && !state.validated) validationEpoch++
            state = next
            onChange()
        }
    }

    private fun readNow(): State = try {
        from(cm.activeNetwork?.let { cm.getNetworkCapabilities(it) })
    } catch (e: RuntimeException) {
        State(false, false, false)
    }

    private fun from(caps: NetworkCapabilities?): State {
        if (caps == null || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return State(false, false, false)
        val unmetered = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) ||
            (Build.VERSION.SDK_INT >= 30 && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_TEMPORARILY_NOT_METERED))
        // An unmetered subscription or a VPN alone does not establish a Wi-Fi transport.
        val wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val portal = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)
        return State(true, wifi, unmetered, validated, portal, caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))
    }

    fun satisfies(rule: NetworkRule, s: State = state): Boolean = s.allows(rule)

    fun waitState(s: State = state): DownloadState = if (!s.connected) DownloadState.WAITING_NETWORK else DownloadState.WAITING_WIFI
}
