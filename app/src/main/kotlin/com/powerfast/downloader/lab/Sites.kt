package com.powerfast.downloader.lab

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.powerfast.core.unique.SaveCheck
import com.powerfast.core.unique.SiteGrab
import com.powerfast.core.unique.WebArchive
import com.powerfast.core.util.Json
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** X24 and X10: whole websites saved for reading without the internet, with rules that change while it runs and a check of the result. */
object Sites {
    data class Site(val id: String, val url: String, val at: Long, val bytes: Long, val running: Boolean = false, val progress: SiteGrab.Progress? = null, val error: String? = null)
    data class Check(val site: String, val done: Int, val total: Int, val reports: List<SaveCheck.Report>, val finished: Boolean)

    const val START_RULES = "depth 3\npages 300\ndelay 300\nparallel 2\n- logout\n- /calendar/\n"
    private val root by lazy { File(Lab.app.filesDir, "sites").apply { mkdirs() } }
    private val grabs = ConcurrentHashMap<String, SiteGrab>()
    private val archives = ConcurrentHashMap<String, WebArchive>()
    private val _sites = MutableStateFlow<List<Site>>(emptyList())
    val sites: StateFlow<List<Site>> = _sites
    private val _check = MutableStateFlow<Check?>(null)
    val check: StateFlow<Check?> = _check
    private var checking: Job? = null

    fun refresh() {
        val now = _sites.value.associateBy { it.id }
        _sites.value = root.listFiles().orEmpty().mapNotNull { d ->
            val m = runCatching { Json.parseObject(File(d, "about.json").readText()) }.getOrNull() ?: return@mapNotNull null
            val s = Site(d.name, m["url"].toString(), (m["at"] as? Number)?.toLong() ?: 0, File(d, "site.warc.gz").length())
            now[d.name]?.let { s.copy(running = it.running, progress = it.progress, error = it.error) } ?: s
        }.sortedByDescending { it.at }
    }

    fun archive(id: String): WebArchive = archives.getOrPut(id) { WebArchive(File(root, id)) }
    fun rules(id: String): String = File(root, "$id/rules.txt").takeIf { it.exists() }?.readText() ?: START_RULES
    fun setRules(id: String, text: String) { val t = File(root, "$id/rules.new"); t.writeText(text); t.renameTo(File(root, "$id/rules.txt")) }

    fun add(address: String): String {
        val url = address.trim().let { if ("://" in it) it else "https://$it" }
        if (runCatching { URI(url).host }.getOrNull() == null || !url.startsWith("http")) throw IOException("this is not a web address")
        val id = WebArchive.id(url)
        File(root, id).mkdirs()
        File(root, "$id/about.json").let { if (!it.exists()) it.writeText(Json.stringify(mapOf("url" to url, "at" to System.currentTimeMillis()))) }
        if (!File(root, "$id/rules.txt").exists()) setRules(id, START_RULES)
        refresh()
        run(id)
        return id
    }

    private fun set(id: String, f: (Site) -> Site) = _sites.update { l -> l.map { if (it.id == id) f(it) else it } }

    fun run(id: String) {
        val s = _sites.value.firstOrNull { it.id == id } ?: return
        if (grabs.containsKey(id)) return
        val a = archive(id)
        val g = SiteGrab(s.url, a, { rules(id) }, ::fetch)
        grabs[id] = g
        Lab.hold(g)
        set(id) { it.copy(running = true, error = null) }
        Lab.scope.launch {
            var last = 0L
            val e = runCatching {
                g.run { p -> val t = System.currentTimeMillis(); if (t - last > 400) { last = t; set(id) { it.copy(progress = p, bytes = a.size) } } }
                if (a.open(s.url) == null) throw IOException("the first page did not load")
            }.exceptionOrNull()
            grabs.remove(id)
            Lab.release(g)
            set(id) { it.copy(running = false, error = e?.message, bytes = a.size) }
        }
    }

    fun stop(id: String) { grabs[id]?.stopped = true }

    fun delete(id: String) {
        stop(id)
        archives.remove(id)?.close()
        File(root, id).deleteRecursively()
        refresh()
    }

    /** The archive as a standard WARC file among the downloads. */
    fun export(id: String): String {
        val s = _sites.value.first { it.id == id }
        val t = Lab.temp("warc")
        File(root, "$id/site.warc.gz").copyTo(t, true)
        return Lab.publish(t, "${URI(s.url).host}.warc.gz", "application/gzip").name
    }

    private fun fetch(url: String): WebArchive.Page = Lab.load(url, 64 shl 20).let { WebArchive.Page(it.url, it.code, it.type, it.headers, it.body) }

    // ---- X10 ----

    fun startCheck(id: String) {
        checking?.cancel()
        val a = archive(id)
        val pages = a.urls.filter { it.type == "text/html" && it.status in 200..299 }.sortedBy { it.offset }.take(40)
        _check.value = Check(id, 0, pages.size, emptyList(), false)
        val key = Any()
        Lab.hold(key)
        checking = Lab.scope.launch {
            try {
                for ((i, p) in pages.withIndex()) {
                    delay(300)
                    val live = runCatching { fetch(p.url) }.getOrNull()?.takeIf { it.status in 200..299 }
                    // Pictures of the first pages only: drawing a page twice takes several seconds.
                    val same = if (live != null && i < 5) picture(a, p.url) else null
                    val r = live?.let { SaveCheck.page(a, WebArchive.Page(p.url, it.status, it.type, it.headers, it.body), same) }
                    _check.update { c -> c?.copy(done = i + 1, reports = if (r != null) c.reports + r else c.reports) }
                }
                _check.update { it?.copy(finished = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _check.update { it?.copy(finished = true) }
            } finally {
                Lab.release(key)
            }
        }
    }

    fun clearCheck() { checking?.cancel(); _check.value = null }

    private suspend fun picture(a: WebArchive, url: String): Int? {
        val saved = draw(url, a) ?: return null
        val live = draw(url, null) ?: return null
        return SaveCheck.picture(saved, live, WIDTH)
    }

    /** One page drawn without being shown; null when it does not finish in time. */
    private suspend fun draw(url: String, a: WebArchive?): IntArray? = withContext(Dispatchers.Main) {
        withTimeoutOrNull(20_000) {
            val w = view(a)
            try {
                w.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                w.measure(View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(HEIGHT, View.MeasureSpec.EXACTLY))
                w.layout(0, 0, WIDTH, HEIGHT)
                suspendCancellableCoroutine { c -> (w.webViewClient as Client).finished = { if (c.isActive) c.resume(Unit) }; w.loadUrl(url) }
                delay(1_500)
                val b = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
                w.draw(Canvas(b))
                IntArray(WIDTH * HEIGHT).also { b.getPixels(it, 0, WIDTH, 0, 0, WIDTH, HEIGHT); b.recycle() }
            } finally {
                w.destroy()
            }
        }
    }

    private const val WIDTH = 400
    private const val HEIGHT = 1200

    /** With [a] the page comes from the archive only and the network is closed. */
    private class Client(private val a: WebArchive?) : WebViewClient() {
        var finished: (() -> Unit)? = null
        override fun onPageFinished(view: WebView, url: String?) { finished?.invoke() }
        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
            val saved = a ?: return null
            val p = runCatching { saved.open(request.url.toString()) }.getOrNull() ?: return WebResourceResponse("text/plain", "utf-8", 404, "Not saved", emptyMap(), ByteArrayInputStream(ByteArray(0)))
            val charset = p.headers.firstOrNull { it.first.equals("content-type", true) }?.second?.substringAfter("charset=", "")?.trim('"', ' ')?.ifEmpty { null }
            return WebResourceResponse(p.type.ifEmpty { "application/octet-stream" }, charset, 200, "OK", mapOf("Access-Control-Allow-Origin" to "*"), ByteArrayInputStream(p.body))
        }
    }

    @SuppressLint("SetJavaScriptEnabled") // saved pages need their scripts; they have no network and no bridge to the app
    fun view(a: WebArchive?, context: android.content.Context = Lab.app): WebView = WebView(context).apply {
        webViewClient = Client(a)
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = false
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
    }
}
