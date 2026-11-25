package com.powerfast.browser.adblock

import android.content.Context
import com.powerfast.browser.R
import com.powerfast.browser.data.AdblockSourceEntity
import com.powerfast.browser.data.BrowserDb
import com.powerfast.browser.data.BrowserSettings
import com.powerfast.browser.logic.AdBlockSchedule
import com.powerfast.browser.logic.HostsMatcher
import com.powerfast.browser.logic.HostsParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URI
import java.net.URL

/**
 * Fetches one hosts list. ADR-018 says list downloads should go through the core engine as "system" tasks;
 * the R1b contract (DownloadsApi) has no system-task call yet, so this default fetcher runs in ":browser"
 * and honours the user's proxy fail-closed (ADR-019 SR-7). The lead can replace it via BrowserDeps.
 */
fun interface ListFetcher {
    /** Blocking; called on an IO thread. Returns the list text or throws. */
    fun fetch(url: String, proxy: String?): String
}

object HttpListFetcher : ListFetcher {
    private const val MAX_BYTES = 25L * 1024 * 1024

    override fun fetch(url: String, proxy: String?): String {
        require(url.startsWith("https://", ignoreCase = true)) { "Only https list sources are fetched" }
        val conn = (if (proxy.isNullOrBlank()) URL(url).openConnection(Proxy.NO_PROXY) else URL(url).openConnection(toProxy(proxy))) as HttpURLConnection
        try {
            conn.connectTimeout = 20_000
            conn.readTimeout = 30_000
            conn.instanceFollowRedirects = true
            conn.setRequestProperty("User-Agent", "PowerFast-Browser-Adblock")
            val code = conn.responseCode
            if (code !in 200..299) throw java.io.IOException("HTTP $code")
            val len = conn.contentLengthLong
            if (len > MAX_BYTES) throw java.io.IOException("List too large")
            conn.inputStream.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val n = input.read(buf)
                    if (n < 0) break
                    total += n
                    if (total > MAX_BYTES) throw java.io.IOException("List too large")
                    out.write(buf, 0, n)
                }
                return out.toString("UTF-8")
            }
        } finally {
            conn.disconnect()
        }
    }

    /** "socks5://host:port" or "http://host:port". Anything else is refused (fail closed, never direct). */
    fun toProxy(spec: String): Proxy {
        val u = URI(spec.trim())
        val host = u.host ?: throw IllegalArgumentException("Bad proxy")
        val type = when (u.scheme?.lowercase()) {
            "socks5", "socks", "socks4" -> Proxy.Type.SOCKS
            "http", "https" -> Proxy.Type.HTTP
            else -> throw IllegalArgumentException("Unsupported proxy scheme")
        }
        val port = if (u.port > 0) u.port else if (type == Proxy.Type.SOCKS) 1080 else 8080
        return Proxy(type, InetSocketAddress.createUnresolved(host, port))
    }
}

/** Default remote sources fetched on the device (not shipped in the APK). Licences recorded in docs/BROWSER_NOTICES.md. */
data class DefaultSource(val name: String, val url: String, val licence: String, val fileName: String)

val DEFAULT_SOURCES = listOf(
    DefaultSource("AdAway default hosts", "https://adaway.org/hosts.txt", "CC BY 3.0 (AdAway)", "adaway.txt"),
    DefaultSource("Steven Black base list (own entries)", "https://raw.githubusercontent.com/StevenBlack/hosts/master/data/StevenBlack/hosts", "MIT (Steven Black)", "stevenblack.txt"),
)

/**
 * Ad-block runtime of the ":browser" process (ADR-018 option A). The matcher is immutable and swapped atomically;
 * shouldInterceptRequest threads read it without locks.
 */
class AdBlocker private constructor(private val context: Context) {
    @Volatile var matcher: HostsMatcher = HostsMatcher.EMPTY
        private set
    @Volatile var loaded: Boolean = false
        private set
    private val mutex = Mutex()
    private val db get() = BrowserDb.get(context)
    private val dir: File get() = File(context.filesDir, "adblock").apply { mkdirs() }

    suspend fun ensureSources() = withContext(Dispatchers.IO) {
        mutex.withLock {
            val dao = db.adblockSources()
            if (dao.count() == 0) {
                dao.insert(AdblockSourceEntity(name = "PowerFast starter list", url = "", enabled = true, builtIn = true, licence = "PowerFast (own list)", lastSuccessMillis = null, lastAttemptMillis = null, lastError = null, hostCount = 0, fileName = ""))
                for (s in DEFAULT_SOURCES) dao.insert(AdblockSourceEntity(name = s.name, url = s.url, enabled = true, builtIn = false, licence = s.licence, lastSuccessMillis = null, lastAttemptMillis = null, lastError = null, hostCount = 0, fileName = s.fileName))
            }
        }
    }

    /** Rebuilds the matcher from enabled sources (IO thread). */
    suspend fun reload() = withContext(Dispatchers.IO) {
        ensureSources()
        mutex.withLock {
            val set = HashSet<String>(64 * 1024)
            for (s in db.adblockSources().allNow()) {
                if (!s.enabled) continue
                if (s.builtIn) {
                    context.resources.openRawResource(R.raw.pf_hosts_starter).bufferedReader().useLines { HostsParser.parse(it, set) }
                } else {
                    val f = File(dir, s.fileName)
                    if (f.exists()) f.bufferedReader().useLines { HostsParser.parse(it, set) }
                }
            }
            matcher = HostsMatcher(set)
            loaded = true
        }
    }

    /** Newest successful update of an enabled remote source; null if none ever succeeded. */
    suspend fun lastSuccess(): Long? = withContext(Dispatchers.IO) {
        db.adblockSources().allNow().filter { it.enabled && !it.builtIn }.mapNotNull { it.lastSuccessMillis }.maxOrNull()
    }

    suspend fun isOutdated(): Boolean {
        val s = BrowserSettings.get(context).current
        if (!s.adblockEnabled) return false
        return AdBlockSchedule.isOutdated(lastSuccess(), s.adblockIntervalDays, System.currentTimeMillis())
    }

    /** Auto-update (B-0224): runs when due; a failed update keeps the previous list and records the error. */
    suspend fun updateIfDue(fetcher: ListFetcher, proxy: String?) {
        val s = BrowserSettings.get(context).current
        if (!s.adblockEnabled || !s.adblockAutoUpdate) return
        val now = System.currentTimeMillis()
        val due = db.adblockSources().allNow().any { it.enabled && !it.builtIn && AdBlockSchedule.isDue(it.lastSuccessMillis, it.lastAttemptMillis, s.adblockIntervalDays, now) }
        if (due) updateAll(fetcher, proxy, force = false)
    }

    /** "Update now" (ADM-0396 "Update manually"). Returns the number of sources that failed. */
    suspend fun updateAll(fetcher: ListFetcher, proxy: String?, force: Boolean = true): Int = withContext(Dispatchers.IO) {
        ensureSources()
        val interval = BrowserSettings.get(context).current.adblockIntervalDays
        var failed = 0
        for (src in db.adblockSources().allNow()) {
            if (!src.enabled || src.builtIn || src.url.isBlank()) continue
            val now = System.currentTimeMillis()
            if (!force && !AdBlockSchedule.isDue(src.lastSuccessMillis, src.lastAttemptMillis, interval, now)) continue
            try {
                val text = fetcher.fetch(src.url, proxy)
                val count = HostsParser.parse(text.lineSequence()).size
                if (count == 0) throw java.io.IOException("No hosts in the list")
                val tmp = File(dir, src.fileName + ".tmp")
                tmp.writeText(text)
                if (!tmp.renameTo(File(dir, src.fileName))) { File(dir, src.fileName).delete(); tmp.renameTo(File(dir, src.fileName)) }
                db.adblockSources().update(src.copy(lastSuccessMillis = now, lastAttemptMillis = now, lastError = null, hostCount = count))
            } catch (e: Exception) {
                failed++
                db.adblockSources().update(src.copy(lastAttemptMillis = now, lastError = (e.message ?: e.javaClass.simpleName).take(200)))
            }
        }
        reload()
        failed
    }

    suspend fun addSource(name: String, url: String) = withContext(Dispatchers.IO) {
        val file = "user_" + System.currentTimeMillis() + ".txt"
        db.adblockSources().insert(AdblockSourceEntity(name = name.ifBlank { url }, url = url, enabled = true, builtIn = false, licence = null, lastSuccessMillis = null, lastAttemptMillis = null, lastError = null, hostCount = 0, fileName = file))
    }

    suspend fun removeSource(src: AdblockSourceEntity) = withContext(Dispatchers.IO) {
        db.adblockSources().delete(src.id)
        if (src.fileName.isNotBlank()) File(dir, src.fileName).delete()
        reload()
    }

    suspend fun setEnabled(src: AdblockSourceEntity, enabled: Boolean) = withContext(Dispatchers.IO) {
        db.adblockSources().update(src.copy(enabled = enabled))
        reload()
    }

    companion object {
        @Volatile private var instance: AdBlocker? = null
        fun get(context: Context): AdBlocker = instance ?: synchronized(this) { instance ?: AdBlocker(context.applicationContext).also { instance = it } }
    }
}
