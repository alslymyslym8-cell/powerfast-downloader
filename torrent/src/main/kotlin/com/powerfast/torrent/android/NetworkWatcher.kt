package com.powerfast.torrent.android

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.powerfast.torrent.logic.NetworkSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Default-network snapshot for the torrent rules ("only on Wi-Fi", metered seeding stop, bind-to-network). */
class NetworkWatcher(context: Context) {
    private val cm = context.getSystemService(ConnectivityManager::class.java)
    private val state = MutableStateFlow(snapshot(cm.activeNetwork))
    val snapshot: StateFlow<NetworkSnapshot> = state.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) { state.value = snapshot(network) }
        override fun onLost(network: Network) { state.value = snapshot(cm.activeNetwork) }
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) { state.value = snapshot(network) }
        override fun onLinkPropertiesChanged(network: Network, lp: android.net.LinkProperties) { state.value = snapshot(network) }
    }
    private var registered = false

    fun start() {
        if (registered) return
        runCatching { cm.registerDefaultNetworkCallback(callback) }.onSuccess { registered = true }
        state.value = snapshot(cm.activeNetwork)
    }

    fun stop() {
        if (!registered) return
        runCatching { cm.unregisterNetworkCallback(callback) }
        registered = false
    }

    private fun snapshot(network: Network?): NetworkSnapshot {
        if (network == null) return NetworkSnapshot(false, false, true, false, null)
        val caps = runCatching { cm.getNetworkCapabilities(network) }.getOrNull()
            ?: return NetworkSnapshot(false, false, true, false, null)
        val lp = runCatching { cm.getLinkProperties(network) }.getOrNull()
        return NetworkSnapshot(
            connected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
            wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET),
            metered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED),
            vpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN),
            interfaceName = lp?.interfaceName,
        )
    }
}
