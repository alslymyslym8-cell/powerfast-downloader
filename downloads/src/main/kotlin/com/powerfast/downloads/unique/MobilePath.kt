package com.powerfast.downloads.unique

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.Transport
import java.util.concurrent.TimeUnit
import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.OkHttpClient

/**
 * R02: the mobile network as a second path while Wi-Fi stays the default one. Android normally switches mobile data
 * off when Wi-Fi is there; the request keeps it on only while a download uses it ([hold] / [release]).
 */
internal class MobilePath(private val context: Context, private val client: () -> OkHttpClient) {
    private val cm = context.getSystemService(ConnectivityManager::class.java)
    private val lock = Any()
    private var users = 0
    private var callback: ConnectivityManager.NetworkCallback? = null
    @Volatile private var ready: Pair<Network, Transport>? = null

    /** Wi-Fi (or cable) is the default network and no VPN is on: a second path beside a VPN would leak around it. */
    fun suitable(): Boolean = try {
        val caps = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        caps != null && !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) && !caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) &&
            (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
    } catch (e: RuntimeException) {
        false
    }

    /** Null while the mobile network is not up, or when the phone is roaming. */
    fun transport(): Transport? = ready?.second?.takeIf { suitable() }

    fun hold() = synchronized(lock) {
        users++
        if (callback != null) return@synchronized
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                val roaming = Build.VERSION.SDK_INT >= 28 && !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_ROAMING)
                val usable = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) && !roaming
                if (!usable) ready = null else if (ready?.first != network) ready = network to transportOn(network)
            }

            override fun onLost(network: Network) {
                if (ready?.first == network) ready = null
            }
        }
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        try {
            cm.requestNetwork(request, cb)
            callback = cb
        } catch (e: RuntimeException) {
            // No mobile radio, a managed profile, or too many requests: the download simply stays on Wi-Fi.
        }
    }

    fun release() = synchronized(lock) {
        users = (users - 1).coerceAtLeast(0)
        if (users > 0) return@synchronized
        callback?.let { runCatching { cm.unregisterNetworkCallback(it) } }
        callback = null
        ready = null
    }

    /** Its own pool and its own DNS: a connection or an address learned over Wi-Fi is never reused on mobile data. */
    private fun transportOn(network: Network): Transport {
        val c = client().newBuilder()
            .socketFactory(network.socketFactory)
            .dns(object : Dns {
                override fun lookup(hostname: String) = network.getAllByName(hostname).toList()
            })
            .connectionPool(ConnectionPool(4, 30, TimeUnit.SECONDS))
            .build()
        return OkHttpTransport(c, ProxyRoute.Direct, connectTimeoutMs = 8_000)
    }
}
