package com.powerfast.downloads.r2a

import android.app.DownloadManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Environment
import com.powerfast.core.r2.net.NetInfo
import com.powerfast.core.r2.net.NetType
import javax.net.SocketFactory

/** Android side of the R2a network rules: every usable network as a pure [NetInfo] (A-0225, A-0230, TDM-0009, A-0234). */
object R2aNetworks {
    fun snapshot(context: Context): List<NetInfo> {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return emptyList()
        @Suppress("DEPRECATION")
        val all = cm.allNetworks
        return all.mapNotNull { n -> cm.getNetworkCapabilities(n)?.let { toInfo(n.toString(), it) } }
    }

    fun toInfo(id: String, caps: NetworkCapabilities): NetInfo? {
        if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return null
        val type = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> NetType.VPN
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetType.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetType.ETHERNET
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetType.CELLULAR
            else -> NetType.OTHER
        }
        return NetInfo(
            id = id,
            type = type,
            metered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED),
            roaming = Build.VERSION.SDK_INT >= 28 && !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_ROAMING),
            validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
            ssid = null, // needs the location permission; the SSID whitelist asks for it only when the user turns it on
            downstreamKbps = caps.linkDownstreamBandwidthKbps,
        )
    }

    /** A-0235 / A-0236: the socket factory that binds connections to one network; null when the network is gone. */
    fun socketFactory(context: Context, networkId: String): SocketFactory? {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return null
        @Suppress("DEPRECATION")
        val n: Network = cm.allNetworks.firstOrNull { it.toString() == networkId } ?: return null
        return n.socketFactory
    }
}

/** A-0233 Wi-Fi lock: held only while [com.powerfast.core.r2.net.NetRules.wantWifiLock] says so. */
class R2aWifiLock(context: Context) {
    private val lock: WifiManager.WifiLock? = try {
        @Suppress("DEPRECATION")
        (context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager)
            ?.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "PowerFast:downloads")
            ?.apply { setReferenceCounted(false) }
    } catch (_: RuntimeException) {
        null
    }

    val held: Boolean get() = lock?.isHeld == true

    @Synchronized
    fun set(wanted: Boolean) {
        val l = lock ?: return
        try {
            if (wanted && !l.isHeld) l.acquire() else if (!wanted && l.isHeld) l.release()
        } catch (_: RuntimeException) {
            // a lock is an optimisation; a refusal must never stop a download
        }
    }
}

/**
 * A-0042 hand-off to the Android system downloader: the user may pass a plain http(s) link to DownloadManager
 * (e.g. to let the system handle a small file). Secret headers are never passed on, and the system's own
 * network rules apply. Returns the DownloadManager id, or null when the link cannot be handed over.
 */
object R2aSystemDownloader {
    fun canHandOff(url: String, hasSecretHeaders: Boolean): Boolean {
        val u = url.trim().lowercase()
        return !hasSecretHeaders && (u.startsWith("https://") || u.startsWith("http://"))
    }

    fun handOff(context: Context, url: String, fileName: String, wifiOnly: Boolean, userAgent: String? = null, hasSecretHeaders: Boolean = false): Long? {
        if (!canHandOff(url, hasSecretHeaders)) return null
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return null
        val safeName = fileName.replace('/', '_').replace('\\', '_').trim().ifEmpty { "download" }
        return try {
            val req = DownloadManager.Request(Uri.parse(url.trim()))
                .setTitle(safeName)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)
                .setAllowedOverMetered(!wifiOnly)
                .setAllowedOverRoaming(false)
            if (!userAgent.isNullOrBlank()) req.addRequestHeader("User-Agent", userAgent)
            dm.enqueue(req)
        } catch (_: RuntimeException) {
            null
        }
    }
}
