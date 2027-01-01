package com.powerfast.downloads

import android.content.Context
import com.powerfast.core.net.ProxySpec
import com.powerfast.core.transport.DecoratingTransport
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.IOException

/**
 * Another engine hosted by the downloads foreground service (R1b integration, D-104): the torrent session.
 * :downloads does not depend on the engine; the app registers an adapter with [Downloads.register].
 */
interface HostedWork {
    /** True while this work needs a host (downloading, seeding, fetching metadata, or a user action pending). */
    val needsHost: StateFlow<Boolean>

    /** A host (foreground service or job) is attached. Called on every attach; must be idempotent. */
    suspend fun onHostAttached()

    /** The last host went away (no work, Android 15 dataSync limit, or a stopped job). */
    suspend fun onHostReleased()

    /** Journal tick (ADR-004, every [Downloads.CHECKPOINT_MS] ms while a host is attached). */
    suspend fun checkpoint()

    /** ADR-017: this work's share of the global speed limit, in bytes per second; null = no limit. */
    fun applyRateBudget(downloadBytesPerSecond: Long?)

    /** Settings.proxy at registration and on every change (ADR-019, fail-closed in the engine). */
    suspend fun onProxy(proxy: String?)

    // ---- added by r1b (defaults keep older adapters compiling) ----

    /** Transfers this work is running now; added to the count in the foreground notification. */
    fun activeCount(): Int = 0

    /** Download speed of this work in bytes per second; added to the speed in the foreground notification. */
    fun bytesPerSecond(): Long = 0L

    /**
     * The network this work needs to go on, when it waits for one and nothing of it runs. The queue then plans a
     * wake-up of the app (also after the process was ended) and attaches a host; ask for a new look with
     * [DownloadsShared.kick] when it changes.
     */
    fun networkWait(): NetworkWait = NetworkWait.NONE
}

/** See [HostedWork.networkWait]. */
enum class NetworkWait {
    NONE, ANY, UNMETERED;

    companion object {
        /** One wake-up serves all: the one that comes first, so any network when somebody waits for just that. */
        fun of(all: List<NetworkWait>): NetworkWait = when {
            ANY in all -> ANY
            UNMETERED in all -> UNMETERED
            else -> NONE
        }

        /** What [rule] waits for while the current network does not satisfy it. */
        fun forRule(rule: com.powerfast.model.NetworkRule): NetworkWait =
            if (rule == com.powerfast.model.NetworkRule.ANY) ANY else UNMETERED
    }
}

/** A file published to public Download/PowerFast by the same [com.powerfast.downloads.storage.Publisher] as HTTP downloads. */
data class PublishedFile(val uri: String, val name: String)

/**
 * HTTP transport for other engines (streams): same OkHttp client and fail-closed proxy rules as the download
 * engine (ADR-019), rebuilt when Settings.proxy changes, default User-Agent, and the global speed limit (ADR-017).
 */
internal class SettingsTransport(private val rt: DownloadsRuntime) : Transport {
    @Volatile private var cached: Pair<String?, Transport>? = null

    private fun current(): Transport {
        val proxy = rt.settingsNow().proxy
        cached?.let { (p, t) -> if (p == proxy) return t }
        val route = try {
            ProxySpec.parse(proxy)
        } catch (e: ProxySpec.InvalidProxyException) {
            throw IOException("proxy setting is invalid (blocked until it is fixed): ${e.message}")
        }
        val t = DecoratingTransport(
            OkHttpTransport(rt.http, route),
            mapOf("User-Agent" to DownloadsRuntime.DEFAULT_USER_AGENT),
            listOf(rt.globalLimiter),
        )
        cached = proxy to t
        return t
    }

    override fun newCall(request: TransportRequest): TransportCall = current().newCall(request)
}

/** Public helpers over internal pieces of :downloads that the R1b engines reuse. */
object DownloadsShared {
    /** Transport for :streams (see [SettingsTransport]). */
    fun transport(context: Context): Transport = Downloads.runtime(context).sharedTransport

    /** Publishes [src] to Download/PowerFast (MediaStore 29+, file + FileProvider 26–28). Deletes [src] on success. */
    @Throws(IOException::class)
    fun publish(context: Context, src: File, name: String, mime: String?): PublishedFile {
        val p = Downloads.runtime(context).publisher.publish(src, name, mime)
        return PublishedFile(p.uri, p.name)
    }

    /** Mobile data beside Wi-Fi: the same monthly amount for HTTP downloads (R02) and torrents (R35). */
    fun mobileAllowed(context: Context): Boolean = Downloads.runtime(context).unique.mobileLeft()
    fun mobileUsed(context: Context, bytes: Long) = Downloads.runtime(context).unique.mobileUsed(bytes)

    /** The original ideas (docs/ORIGINAL_IDEAS.md). */
    fun ideas(context: Context): com.powerfast.downloads.ideas.Ideas = Downloads.runtime(context).ideas

    /** Lent mobile data and transfers over another phone's hotspot (X14, X27). */
    fun nearby(context: Context): com.powerfast.downloads.unique.NearbyLinks = Downloads.runtime(context).unique.nearby

    /** AES-GCM under the app's Keystore key; null when the Keystore is unusable (keep the secret in memory then). */
    fun encrypt(plain: String): String? = SecretBox.encrypt(plain)

    fun decrypt(cipher: String?): String? = SecretBox.decrypt(cipher)

    /** Asks the queue to re-evaluate (e.g. a hosted work now needs the service). */
    fun kick(context: Context) = Downloads.runtime(context).kick()
}
