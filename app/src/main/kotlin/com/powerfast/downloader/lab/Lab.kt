package com.powerfast.downloader.lab

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.Uri
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import com.powerfast.core.util.Json
import com.powerfast.downloads.Downloads
import com.powerfast.downloads.DownloadsShared
import com.powerfast.downloads.HostedWork
import com.powerfast.downloads.PublishedFile
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** What the larger tools (docs/UNIQUE_FEATURES.md, group 4) share: the network with the user's proxy, a place for settings, and the service that keeps them running. */
@SuppressLint("StaticFieldLeak") // the application context
object Lab {
    lateinit var app: Context
        private set
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val needs = MutableStateFlow(false)
    private val holders = HashSet<Any>()

    fun init(context: Context) {
        app = context.applicationContext
        Downloads.register(app, object : HostedWork {
            override val needsHost: StateFlow<Boolean> = needs
            override suspend fun onHostAttached() = Unit
            override suspend fun onHostReleased() = Unit
            override suspend fun checkpoint() = Unit
            override fun applyRateBudget(downloadBytesPerSecond: Long?) = Unit
            override suspend fun onProxy(proxy: String?) = Unit
            override fun activeCount(): Int = synchronized(holders) { holders.size }
        })
        Follow.start()
    }

    /** While anything is held, the download service keeps the app running. */
    fun hold(key: Any) { synchronized(holders) { holders += key; needs.value = true }; DownloadsShared.kick(app) }
    fun release(key: Any) { synchronized(holders) { holders -= key; needs.value = holders.isNotEmpty() }; DownloadsShared.kick(app) }

    val transport: Transport get() = DownloadsShared.transport(app)

    fun unmetered(): Boolean = runCatching { !app.getSystemService(ConnectivityManager::class.java).isActiveNetworkMetered }.getOrDefault(false)

    class Loaded(val url: String, val code: Int, val type: String, val headers: List<Pair<String, String>>, val body: ByteArray) {
        val text: String get() {
            val name = Regex("charset=[\"']?([\\w-]+)", RegexOption.IGNORE_CASE).find(type)?.groupValues?.get(1) ?: Regex("<meta[^>]+charset=[\"']?([\\w-]+)", RegexOption.IGNORE_CASE).find(String(body, 0, minOf(body.size, 2048), Charsets.ISO_8859_1))?.groupValues?.get(1)
            return String(body, runCatching { charset(name ?: "UTF-8") }.getOrDefault(Charsets.UTF_8))
        }
    }

    fun load(url: String, max: Int = 8 shl 20, headers: Map<String, String> = emptyMap(), post: ByteArray? = null): Loaded {
        val r = request(TransportRequest(url, headers = headers, post = post)).execute()
        return r.use { Loaded(r.finalUrl ?: url, r.code, r.header("Content-Type").orEmpty(), r.allHeaders().flatMap { (k, v) -> v.map { k to it } }, read(r, max)) }
    }

    fun request(r: TransportRequest): TransportCall = transport.newCall(r)

    private fun read(r: TransportResponse, max: Int): ByteArray {
        val o = ByteArrayOutputStream(); val b = ByteArray(32 * 1024)
        while (true) { val n = r.body.read(b); if (n < 0) return o.toByteArray(); o.write(b, 0, n); if (o.size() > max) throw IOException("the answer is too long") }
    }

    fun page(url: String): String = load(url).let { if (it.code !in 200..299) throw IOException("HTTP ${it.code}"); it.text }

    fun publish(f: File, name: String, mime: String? = null): PublishedFile = DownloadsShared.publish(app, f, com.powerfast.core.util.FileNames.sanitize(name), mime)
    fun temp(name: String): File = File(app.cacheDir, "lab-$name-${System.nanoTime()}")

    // ---- settings; secrets are locked with the key of the phone ----

    private val prefs by lazy { app.getSharedPreferences("lab", Context.MODE_PRIVATE) }
    fun get(k: String): String = prefs.getString(k, "").orEmpty()
    fun put(k: String, v: String) = prefs.edit().putString(k, v).apply()
    fun secret(k: String): String = DownloadsShared.decrypt(prefs.getString("s_$k", null)).orEmpty()
    fun putSecret(k: String, v: String) { val c = if (v.isEmpty()) null else DownloadsShared.encrypt(v) ?: throw IOException("the phone cannot store this safely"); prefs.edit().putString("s_$k", c).apply() }
    fun list(k: String): List<Map<String, Any?>> = runCatching { (Json.parse(get(k).ifEmpty { "[]" }) as List<*>).mapNotNull { e -> (e as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value } } }.getOrDefault(emptyList())
    fun putList(k: String, l: List<Map<String, Any?>>) = put(k, Json.stringify(l))

    /** The file of a finished download. */
    suspend fun uriOf(id: Long): Uri = Uri.parse(com.powerfast.downloader.AppGraph.api.openTarget(id) ?: throw IOException("the file is gone"))
}
