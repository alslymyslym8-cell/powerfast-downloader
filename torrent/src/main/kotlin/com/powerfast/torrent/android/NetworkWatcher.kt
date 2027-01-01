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

    // R35: a mobile network that stays up beside Wi-Fi while [both] is on.
    @Volatile private var mobile: Pair<Network, String>? = null
    private var mobileCallback: ConnectivityManager.NetworkCallback? = null

    val mobileAddresses: Set<String> get() = mobile?.let { (n, _) -> runCatching { cm.getLinkProperties(n)?.linkAddresses?.mapNotNull { it.address.hostAddress?.substringBefore('%') }?.toSet() }.getOrNull() }.orEmpty()

    @Synchronized fun both(on: Boolean) {
        if (on == (mobileCallback != null)) return
        if (!on) {
            mobileCallback?.let { runCatching { cm.unregisterNetworkCallback(it) } }
            mobileCallback = null
            mobile = null
            state.value = snapshot(cm.activeNetwork)
            return
        }
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onLinkPropertiesChanged(network: Network, lp: android.net.LinkProperties) {
                val caps = cm.getNetworkCapabilities(network)
                val roaming = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_ROAMING) != true
                mobile = lp.interfaceName?.takeIf { !roaming }?.let { network to it }
                state.value = snapshot(cm.activeNetwork)
            }
            override fun onLost(network: Network) { mobile = null; state.value = snapshot(cm.activeNetwork) }
        }
        val request = android.net.NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build()
        runCatching { cm.requestNetwork(request, cb) }.onSuccess { mobileCallback = cb }
    }

    fun start() {
        if (registered) return
        runCatching { cm.registerDefaultNetworkCallback(callback) }.onSuccess { registered = true }
        state.value = snapshot(cm.activeNetwork)
    }

    fun stop() {
        both(false)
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
            mobileInterface = mobile?.second,
        )
    }
}
