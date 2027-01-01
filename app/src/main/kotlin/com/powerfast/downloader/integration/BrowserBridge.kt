package com.powerfast.downloader.integration

import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import android.os.Process
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.MainActivity
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadsApi
import com.powerfast.model.ProbeResult
import com.powerfast.model.Settings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Cross-process link from the browser (process ":browser", ADR-008) to the download service in the main process.
 * A bound service, not exported (only this app's uid can bind) and every message is checked against our own uid.
 * Carries url, file name, Referer, User-Agent and — only after the per-site consent the browser asks for — Cookie.
 * Nothing of it is logged or written anywhere; HLS/DASH manifests open the quality picker in the main process,
 * with their headers kept in memory only ([StreamHandoff]).
 */
internal object BridgeProtocol {
    const val SETTINGS = 1
    const val PROBE = 2
    const val ADD = 3
    // r1b: the browser process can also read the list and control downloads.
    const val LIST = 4
    const val PAUSE = 5
    const val RESUME = 6
    const val CANCEL = 7
    const val RETRY = 8
    const val PAUSE_ALL = 9
    const val RESUME_ALL = 10

    const val K_URL = "url"
    const val K_NAME = "name"
    const val K_HEADERS_KEYS = "hk"
    const val K_HEADERS_VALUES = "hv"
    const val K_PROXY = "proxy"
    const val K_ERROR = "error"
    const val K_ID = "id"
    const val K_FINAL_URL = "finalUrl"
    const val K_MIME = "mime"
    const val K_TOTAL = "total"
    const val K_RESUMABLE = "resumable"

    fun putHeaders(b: Bundle, h: Map<String, String>) {
        b.putStringArray(K_HEADERS_KEYS, h.keys.toTypedArray())
        b.putStringArray(K_HEADERS_VALUES, h.values.toTypedArray())
    }

    fun headers(b: Bundle): Map<String, String> {
        val k = b.getStringArray(K_HEADERS_KEYS) ?: return emptyMap()
        val v = b.getStringArray(K_HEADERS_VALUES) ?: return emptyMap()
        return k.indices.filter { it < v.size }.associate { k[it] to v[it] }
    }
}

/** HLS/DASH links handed over from the browser: kept in memory until the picker opens (never in an intent). */
object StreamHandoff {
    data class Pending(val url: String, val headers: Map<String, String>, val fileName: String?, val privateFolder: Boolean = false)

    private val pending = ConcurrentHashMap<Long, Pending>()
    private val random = java.security.SecureRandom()

    /** Random token: MainActivity is exported, so another app must not be able to guess a pending hand-off. */
    fun put(p: Pending): Long {
        var t: Long
        do { t = random.nextLong() and Long.MAX_VALUE } while (t == 0L || pending.putIfAbsent(t, p) != null)
        return t
    }

    fun take(token: Long): Pending? = pending.remove(token)

    /** Opens the quality picker in MainActivity for [p] (the link stays in memory; only the token is in the intent). */
    fun openPicker(context: android.content.Context, p: Pending) {
        val token = put(p)
        context.startActivity(
            Intent(context, MainActivity::class.java)
                .setAction(MainActivity.ACTION_PICK_STREAM)
                .putExtra(MainActivity.EXTRA_STREAM_TOKEN, token)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    /**
     * Integration R1: the ONE manifest decision of the app is [StreamRouting] (bug-streams: type, URL, suggested
     * name; a superset of team r1b's BridgeListRules.isManifest). Every entry point (browser hand-off, add sheet,
     * quick add, batch, intents) calls this or StreamRouting directly.
     */
    fun isManifest(url: String, mime: String?, fileName: String? = null): Boolean = StreamRouting.isStream(url, mime, fileName)

    /** Browser hand-off (BUG-BROWSER-0.3.0 #6): kept as a name for bug-browser's test; same decision as [isManifest]. */
    fun isManifestHandOff(url: String, fileName: String?, mime: String? = null): Boolean = isManifest(url, mime, fileName)
}

/** Main process side. */
class LocalBrowserDownloads(private val context: Context, private val api: DownloadsApi) :
    DownloadsApi by api, com.powerfast.browser.logic.MimeAwareDownloads {
    override suspend fun add(request: AddRequest): Long = add(request, null)

    override suspend fun add(request: AddRequest, mimeType: String?): Long {
        val url = request.url
        val name = request.fileName
        if (StreamHandoff.isManifest(url, mimeType, name) ||
            (StreamRouting.worthSniffing(url, name, mimeType) && AppGraph.streams.sniff(url, request.headers) != null)) {
            StreamHandoff.openPicker(context, StreamHandoff.Pending(url, request.headers, name, request.privateFolder))
            return 0
        }
        return api.add(request)
    }
}

class BrowserBridgeService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var messenger: Messenger

    override fun onCreate() {
        super.onCreate()
        val thread = HandlerThread("pf-browser-bridge").apply { start() }
        messenger = Messenger(object : Handler(thread.looper) {
            override fun handleMessage(msg: Message) {
                if (msg.sendingUid != Process.myUid()) return // own uid only (the service is not exported either)
                val reply = msg.replyTo ?: return
                val what = msg.what
                val seq = msg.arg1
                val data = Bundle(msg.data)
                scope.launch {
                    val out = runCatching { handle(what, data) }.getOrElse { e -> Bundle().apply { putString(BridgeProtocol.K_ERROR, e.message ?: e.javaClass.simpleName) } }
                    runCatching { reply.send(Message.obtain(null, what, seq, 0).apply { this.data = out }) }
                }
            }
        })
    }

    override fun onBind(intent: Intent?): IBinder = messenger.binder

    private suspend fun handle(what: Int, b: Bundle): Bundle {
        val api = AppGraph.api
        val out = Bundle()
        when (what) {
            BridgeProtocol.SETTINGS -> {
                val s = api.settings.first()
                out.putString(BridgeProtocol.K_PROXY, s.proxy)
            }
            BridgeProtocol.PROBE -> {
                val r = api.probe(b.getString(BridgeProtocol.K_URL).orEmpty(), BridgeProtocol.headers(b))
                out.putString(BridgeProtocol.K_FINAL_URL, r.finalUrl)
                out.putString(BridgeProtocol.K_NAME, r.fileName)
                out.putString(BridgeProtocol.K_MIME, r.mimeType)
                r.totalBytes?.let { out.putLong(BridgeProtocol.K_TOTAL, it) }
                out.putBoolean(BridgeProtocol.K_RESUMABLE, r.resumable)
                r.error?.let { out.putString(BridgeProtocol.K_ERROR, it) }
            }
            BridgeProtocol.ADD -> {
                val url = b.getString(BridgeProtocol.K_URL).orEmpty()
                val name = b.getString(BridgeProtocol.K_NAME)
                val headers = BridgeProtocol.headers(b)
                val request = AddRequest(url = url, fileName = name, headers = headers)
                val id = LocalBrowserDownloads(this, api).add(request, b.getString(BridgeProtocol.K_MIME))
                out.putLong(BridgeProtocol.K_ID, id)
            }
            BridgeProtocol.LIST -> BridgeList.write(out, api.downloads.first())
            BridgeProtocol.PAUSE -> api.pause(b.getLong(BridgeProtocol.K_ID))
            BridgeProtocol.RESUME -> api.resume(b.getLong(BridgeProtocol.K_ID))
            BridgeProtocol.CANCEL -> api.cancel(b.getLong(BridgeProtocol.K_ID))
            BridgeProtocol.RETRY -> api.retry(b.getLong(BridgeProtocol.K_ID))
            BridgeProtocol.PAUSE_ALL -> api.pauseAll()
            BridgeProtocol.RESUME_ALL -> api.resumeAll()
            else -> throw IllegalArgumentException("unknown request $what")
        }
        return out
    }
}

/**
 * ":browser" side: the [DownloadsApi] the browser gets through BrowserHost: settings, probe, add, and (r1b)
 * the download list with pause / resume / retry / cancel. Deleting files, reordering and settings changes stay
 * in the main app.
 */
class BrowserBridgeClient private constructor(context: Context) : DownloadsApi, com.powerfast.browser.logic.MimeAwareDownloads {
    private val app = context.applicationContext
    private val pending = ConcurrentHashMap<Int, CompletableDeferred<Bundle>>()
    private val seq = AtomicInteger(1)
    @Volatile private var service: CompletableDeferred<Messenger> = CompletableDeferred()
    @Volatile private var bound = false

    private val replies = Messenger(object : Handler(HandlerThread("pf-bridge-client").apply { start() }.looper) {
        override fun handleMessage(msg: Message) {
            pending.remove(msg.arg1)?.complete(Bundle(msg.data))
        }
    })

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            if (binder != null) service.complete(Messenger(binder))
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = CompletableDeferred()
            pending.values.forEach { it.completeExceptionally(IllegalStateException("download service disconnected")) }
            pending.clear()
        }

        /** API 28+: the binding will never reconnect by itself (e.g. the app was updated): unbind so the next call binds again. */
        override fun onBindingDied(name: ComponentName?) {
            onServiceDisconnected(name)
            synchronized(this@BrowserBridgeClient) {
                runCatching { app.unbindService(this) }
                bound = false
            }
        }
    }

    private fun ensureBound() {
        if (bound) return
        synchronized(this) {
            if (bound) return
            bound = app.bindService(Intent(app, BrowserBridgeService::class.java), connection, Context.BIND_AUTO_CREATE)
        }
    }

    private suspend fun call(what: Int, data: Bundle): Bundle {
        ensureBound()
        return withTimeout(TIMEOUT_MS) {
            val m = service.await()
            val id = seq.getAndIncrement()
            val d = CompletableDeferred<Bundle>()
            pending[id] = d
            m.send(Message.obtain(null, what, id, 0).apply { this.data = data; replyTo = replies })
            d.await()
        }
    }

    /** Polled once a second while somebody collects it; a failed call keeps the last list. */
    override val downloads: Flow<List<DownloadItem>> = flow {
        var last: List<DownloadItem>? = null
        while (true) {
            val next = runCatching { BridgeList.read(checked(call(BridgeProtocol.LIST, Bundle()))) }.getOrNull()
            if (next != null && next != last) {
                last = next
                emit(next)
            } else if (last == null) {
                last = emptyList()
                emit(emptyList())
            }
            kotlinx.coroutines.delay(LIST_POLL_MS)
        }
    }

    private fun checked(r: Bundle): Bundle {
        r.getString(BridgeProtocol.K_ERROR)?.let { throw IllegalStateException(it) }
        return r
    }

    private suspend fun control(what: Int, id: Long? = null) {
        checked(call(what, Bundle().apply { if (id != null) putLong(BridgeProtocol.K_ID, id) }))
    }

    override suspend fun add(request: AddRequest, mimeType: String?): Long {
        val r = call(BridgeProtocol.ADD, Bundle().apply {
            putString(BridgeProtocol.K_URL, request.url)
            request.fileName?.let { putString(BridgeProtocol.K_NAME, it) }
            mimeType?.let { putString(BridgeProtocol.K_MIME, it) }
            BridgeProtocol.putHeaders(this, request.headers)
        })
        return checked(r).getLong(BridgeProtocol.K_ID)
    }

    override val settings: Flow<Settings> = flow {
        val r = call(BridgeProtocol.SETTINGS, Bundle())
        r.getString(BridgeProtocol.K_ERROR)?.let { throw IllegalStateException(it) }
        emit(Settings(proxy = r.getString(BridgeProtocol.K_PROXY)))
    }

    override suspend fun probe(url: String, headers: Map<String, String>): ProbeResult {
        val r = call(BridgeProtocol.PROBE, Bundle().apply { putString(BridgeProtocol.K_URL, url); BridgeProtocol.putHeaders(this, headers) })
        return ProbeResult(
            finalUrl = r.getString(BridgeProtocol.K_FINAL_URL) ?: url,
            fileName = r.getString(BridgeProtocol.K_NAME) ?: "download",
            mimeType = r.getString(BridgeProtocol.K_MIME),
            totalBytes = if (r.containsKey(BridgeProtocol.K_TOTAL)) r.getLong(BridgeProtocol.K_TOTAL) else null,
            resumable = r.getBoolean(BridgeProtocol.K_RESUMABLE),
            error = r.getString(BridgeProtocol.K_ERROR),
        )
    }

    override suspend fun add(request: AddRequest): Long {
        val r = call(BridgeProtocol.ADD, Bundle().apply {
            putString(BridgeProtocol.K_URL, request.url)
            request.fileName?.let { putString(BridgeProtocol.K_NAME, it) }
            BridgeProtocol.putHeaders(this, request.headers)
        })
        r.getString(BridgeProtocol.K_ERROR)?.let { throw IllegalStateException(it) }
        return r.getLong(BridgeProtocol.K_ID)
    }

    private fun unsupported(): Nothing = throw UnsupportedOperationException("not available in the browser process")
    override suspend fun pause(id: Long) = control(BridgeProtocol.PAUSE, id)
    override suspend fun resume(id: Long) = control(BridgeProtocol.RESUME, id)
    override suspend fun retry(id: Long) = control(BridgeProtocol.RETRY, id)
    override suspend fun cancel(id: Long) = control(BridgeProtocol.CANCEL, id)
    override suspend fun delete(id: Long, deleteFile: Boolean) = unsupported()
    override suspend fun move(id: Long, toPosition: Int) = unsupported()
    override suspend fun pauseAll() = control(BridgeProtocol.PAUSE_ALL)
    override suspend fun resumeAll() = control(BridgeProtocol.RESUME_ALL)
    override suspend fun updateSettings(transform: (Settings) -> Settings) = unsupported()
    override suspend fun openTarget(id: Long): String? = unsupported()

    companion object {
        private const val TIMEOUT_MS = 30_000L
        private const val LIST_POLL_MS = 1_000L
        @Volatile private var instance: BrowserBridgeClient? = null

        fun get(context: Context): BrowserBridgeClient =
            instance ?: synchronized(this) { instance ?: BrowserBridgeClient(context).also { instance = it } }
    }
}
