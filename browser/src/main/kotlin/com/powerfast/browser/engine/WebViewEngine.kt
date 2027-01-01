package com.powerfast.browser.engine

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.ContextThemeWrapper
import android.view.MotionEvent
import android.view.View
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.HttpAuthHandler
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.ProfileStore
import androidx.webkit.ProxyConfig
import androidx.webkit.ProxyController
import androidx.webkit.ScriptHandler
import androidx.webkit.ServiceWorkerClientCompat
import androidx.webkit.ServiceWorkerControllerCompat
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.powerfast.browser.logic.LongPressScript
import com.powerfast.browser.logic.CallEvent
import com.powerfast.browser.logic.ScriptAuth
import java.io.ByteArrayInputStream
import java.util.concurrent.Executor

/**
 * Android System WebView implementation of [BrowserEngine] (ADR-008 option A).
 * Settings limited to what §24 needs: no file or content access, no universal file access, mixed content
 * never allowed, TLS errors never bypassed (per-site exceptions are R2, FR-141), no geolocation.
 */
class WebViewEngine(private val activity: Activity) : BrowserEngine {
    private val main = Handler(Looper.getMainLooper())
    private val script: String by lazy { activity.assets.open("pf_sniffer.js").bufferedReader().use { it.readText() } }

    private val recorder: String by lazy { activity.assets.open("pf_recorder.js").bufferedReader().use { it.readText() } }

    /**
     * True while a configured proxy could not be applied, or before the proxy setting is known: every request
     * is refused (ADR-019 SR-7). Starts true, so nothing loads before [setProxy] has run once.
     */
    @Volatile var failClosed: Boolean = true
        private set

    override fun blockAllRequests() {
        failClosed = true
    }

    override val capabilities: EngineCapabilities by lazy {
        val pkg = try { WebViewCompat.getCurrentWebViewPackage(activity) } catch (e: Throwable) { null }
        fun f(name: String) = try { WebViewFeature.isFeatureSupported(name) } catch (e: Throwable) { false }
        EngineCapabilities(
            webViewPackage = pkg?.packageName,
            webViewVersion = pkg?.versionName,
            multiProfile = f(WebViewFeature.MULTI_PROFILE),
            documentStartScript = f(WebViewFeature.DOCUMENT_START_SCRIPT),
            webMessageListener = f(WebViewFeature.WEB_MESSAGE_LISTENER),
            proxyOverride = f(WebViewFeature.PROXY_OVERRIDE),
            algorithmicDarkening = f(WebViewFeature.ALGORITHMIC_DARKENING),
        )
    }

    override val defaultUserAgent: String? by lazy { try { WebSettings.getDefaultUserAgent(activity) } catch (e: Throwable) { null } }

    override fun createTab(id: String, incognito: Boolean, config: TabConfig, listener: EngineTabListener): EngineTab {
        val theme = if (config.darken) android.R.style.Theme_Material_NoActionBar else android.R.style.Theme_Material_Light_NoActionBar
        val wv = try {
            WebView(ContextThemeWrapper(activity, theme))
        } catch (e: Throwable) {
            // MissingWebViewPackageException and friends are not public; any failure here means no usable provider.
            throw EngineUnavailableException(e.message ?: "WebView unavailable", e)
        }
        if (incognito && capabilities.multiProfile) {
            ProfileStore.getInstance().getOrCreateProfile(INCOGNITO_PROFILE)
            WebViewCompat.setProfile(wv, INCOGNITO_PROFILE)
        }
        installServiceWorkerClient()
        return WebViewTab(id, wv, incognito, config, listener)
    }

    @Volatile private var swListener: EngineTabListener? = null
    private var swInstalled = false

    override fun setServiceWorkerListener(listener: EngineTabListener?) { swListener = listener }

    /**
     * BUG-BROWSER-0.3.0 #4: on pages controlled by a service worker every subresource fetch is made by the worker,
     * and those requests never reach the tab's WebViewClient — the sniffer saw nothing and, worse, the
     * fail-closed proxy rule (ADR-019) and ad blocking did not apply to them. They are observed here.
     */
    private fun installServiceWorkerClient() {
        if (swInstalled) return
        swInstalled = true
        fun f(name: String) = try { WebViewFeature.isFeatureSupported(name) } catch (e: Throwable) { false }
        if (!f(WebViewFeature.SERVICE_WORKER_BASIC_USAGE) || !f(WebViewFeature.SERVICE_WORKER_SHOULD_INTERCEPT_REQUEST)) return
        try {
            ServiceWorkerControllerCompat.getInstance().setServiceWorkerClient(object : ServiceWorkerClientCompat() {
                override fun shouldInterceptRequest(request: WebResourceRequest): WebResourceResponse? {
                    if (failClosed) return emptyResponse()
                    val l = swListener ?: return null
                    val url = request.url
                    val blocked = try { l.shouldBlockRequest(url, false) } catch (e: Throwable) { false }
                    try { l.onRequestObserved(url.toString(), false, request.method, request.requestHeaders, blocked) } catch (e: Throwable) { }
                    return if (blocked) emptyResponse() else null
                }
            })
        } catch (e: Throwable) {
        }
    }

    override fun setProxy(rule: String?, onResult: (Boolean) -> Unit) {
        val exec = Executor { r -> main.post(r) }
        if (rule.isNullOrBlank()) {
            failClosed = false
            if (capabilities.proxyOverride) {
                try { ProxyController.getInstance().clearProxyOverride(exec) { onResult(true) } } catch (e: Throwable) { onResult(true) }
            } else onResult(true)
            return
        }
        failClosed = true
        // Integration R1 (audit MODULES-06): the stored proxy cannot be read ("unreadable://…"): stay blocked.
        if (rule.trim().startsWith("unreadable://", ignoreCase = true)) { onResult(false); return }
        if (!capabilities.proxyOverride || rule.contains('@')) { onResult(false); return } // no WebView proxy API / no proxy auth in WebView
        try {
            val cfg = ProxyConfig.Builder().addProxyRule(rule.trim()).build()
            ProxyController.getInstance().setProxyOverride(cfg, exec) { failClosed = false; onResult(true) }
        } catch (e: Throwable) {
            onResult(false)
        }
    }

    override fun cookiesFor(url: String, incognito: Boolean): String? = try {
        if (incognito && capabilities.multiProfile) ProfileStore.getInstance().getProfile(INCOGNITO_PROFILE)?.cookieManager?.getCookie(url)
        else CookieManager.getInstance().getCookie(url)
    } catch (e: Throwable) { null }

    override fun clearBrowsingData(cookies: Boolean, cache: Boolean, onDone: () -> Unit) {
        try {
            if (cookies) {
                CookieManager.getInstance().removeAllCookies(null)
                CookieManager.getInstance().flush()
                WebStorage.getInstance().deleteAllData()
            }
            if (cache) WebView(activity).apply { clearCache(true); destroy() }
        } catch (e: Throwable) {
        }
        onDone()
    }

    override fun clearIncognitoData(onDone: () -> Unit) {
        try {
            if (capabilities.multiProfile) {
                val store = ProfileStore.getInstance()
                store.getProfile(INCOGNITO_PROFILE)?.let { p ->
                    p.cookieManager.removeAllCookies(null)
                    p.webStorage.deleteAllData()
                }
                try { store.deleteProfile(INCOGNITO_PROFILE) } catch (e: Throwable) { /* still in use; data already cleared */ }
            } else {
                // No separate profile: incognito shared the normal cookie jar, so everything is cleared (the UI says so).
                CookieManager.getInstance().removeAllCookies(null)
                WebStorage.getInstance().deleteAllData()
                WebView(activity).apply { clearCache(true); destroy() }
            }
        } catch (e: Throwable) {
        }
        onDone()
    }

    private fun emptyResponse() = WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))

    private class Bridge(private val listener: EngineTabListener, private val token: String) {
        @JavascriptInterface
        fun postMessage(message: String?) {
            CallEvent.parse(message, token)?.let { e -> Handler(Looper.getMainLooper()).post { listener.onCall(e) }; return }
            if (ScriptAuth.isAuthentic(message, token)) listener.onScriptMessage(message!!, false)
        }
    }

    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    private inner class WebViewTab(
        override val id: String,
        private val wv: WebView,
        override val incognito: Boolean,
        private var config: TabConfig,
        private val listener: EngineTabListener,
    ) : EngineTab {
        override val view: View get() = wv
        override val hasCertificate: Boolean get() = wv.certificate != null
        private var scriptHandler: ScriptHandler? = null
        private var destroyed = false
        /** BUG-BROWSER-0.3.0 #8: only reports carrying this tab's token are accepted. */
        private val token = ScriptAuth.newToken()
        private val tabScript: String by lazy { ScriptAuth.scriptWithToken(script, token) }
        private var recorderHandler: ScriptHandler? = null
        /** Frames with a call and how many tracks each has; the one being recorded. */
        private val calls = java.util.WeakHashMap<androidx.webkit.JavaScriptReplyProxy, Int>()
        private var recorded: androidx.webkit.JavaScriptReplyProxy? = null
        private var touchX = Float.NaN
        private var touchY = Float.NaN

        init {
            wv.settings.apply {
                domStorageEnabled = true
                allowFileAccess = false
                allowContentAccess = false
                @Suppress("DEPRECATION")
                allowFileAccessFromFileURLs = false
                @Suppress("DEPRECATION")
                allowUniversalAccessFromFileURLs = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                setSupportMultipleWindows(true)
                javaScriptCanOpenWindowsAutomatically = true // the pop-up policy decides in onCreateWindow
                builtInZoomControls = true
                displayZoomControls = false
                setGeolocationEnabled(false)
                mediaPlaybackRequiresUserGesture = true
                useWideViewPort = true
                if (incognito && !capabilities.multiProfile) cacheMode = WebSettings.LOAD_NO_CACHE
            }
            CookieManager.getInstance().setAcceptThirdPartyCookies(wv, false)
            applyConfig(config)
            if (capabilities.webMessageListener) {
                WebViewCompat.addWebMessageListener(wv, BRIDGE, setOf("*")) { _, message, _, isMainFrame, reply ->
                    CallEvent.parse(message.data, token)?.let { e -> onCallMessage(e, reply); return@addWebMessageListener }
                    message.data?.let { if (ScriptAuth.isAuthentic(it, token)) listener.onScriptMessage(it, isMainFrame) }
                }
            } else {
                wv.addJavascriptInterface(Bridge(listener, token), BRIDGE)
            }
            updateScript()
            wv.webViewClient = Client()
            wv.webChromeClient = Chrome()
            wv.setDownloadListener { url, ua, cd, mime, len -> listener.onDownloadRequested(DownloadInfo(url, ua, cd, mime, len, wv.url)) }
            wv.setFindListener { active, count, done -> if (done) listener.onFindResult(active, count) }
            // Last touch-down point, for the script hit test of long presses WebView cannot type.
            wv.setOnTouchListener { _, e -> if (e.actionMasked == MotionEvent.ACTION_DOWN) { touchX = e.x; touchY = e.y }; false }
            wv.setOnLongClickListener { onLongClick() }
            wv.isLongClickable = true
        }

        private fun updateScript() {
            if (!capabilities.documentStartScript) return
            if (config.captureMedia && config.javascript) {
                if (scriptHandler == null) scriptHandler = WebViewCompat.addDocumentStartJavaScript(wv, tabScript, setOf("*"))
            } else {
                scriptHandler?.remove(); scriptHandler = null
            }
            if (config.recordCalls && config.javascript) {
                if (recorderHandler == null) recorderHandler = WebViewCompat.addDocumentStartJavaScript(wv, ScriptAuth.scriptWithToken(recorder, token), setOf("*"))
            } else {
                recorderHandler?.remove(); recorderHandler = null
            }
        }

        private fun onCallMessage(e: CallEvent, from: androidx.webkit.JavaScriptReplyProxy) {
            if (e is CallEvent.Tracks) { calls[from] = e.count; listener.onCall(CallEvent.Tracks(calls.values.maxOrNull() ?: 0)) } else if (from == recorded) listener.onCall(e)
        }

        override fun recordCall(on: Boolean) {
            if (destroyed) return
            val order = if (on) "pfrec:start" else "pfrec:stop"
            if (capabilities.webMessageListener) {
                if (on) recorded = calls.maxByOrNull { it.value }?.key
                runCatching { recorded?.postMessage(order) }
            } else wv.evaluateJavascript("document.dispatchEvent(new CustomEvent('pfrec',{detail:'$order'}))", null)
        }

        private fun injectFallback() {
            if (!capabilities.documentStartScript && config.captureMedia && config.javascript && !destroyed) {
                wv.evaluateJavascript(tabScript, null)
            }
        }

        private fun onLongClick(): Boolean {
            val r = wv.hitTestResult
            when (r.type) {
                WebView.HitTestResult.SRC_ANCHOR_TYPE -> listener.onLongPress(HitInfo(r.extra, null, wv.url))
                WebView.HitTestResult.IMAGE_TYPE -> listener.onLongPress(HitInfo(null, r.extra, wv.url))
                WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> {
                    val image = r.extra
                    val msg = Handler(Looper.getMainLooper()) { m ->
                        listener.onLongPress(HitInfo(m.data.getString("url"), image, wv.url)); true
                    }.obtainMessage()
                    wv.requestFocusNodeHref(msg)
                }
                WebView.HitTestResult.EDIT_TEXT_TYPE -> return false
                else -> { scriptHitTest(); return false } // text selection etc. stay WebView's
            }
            return true
        }

        /** BUG-BROWSER-0.3.0 #5: image under an overlay, CSS background image, or a `<video>`/`<audio>`. */
        private fun scriptHitTest() {
            if (destroyed || !config.javascript || touchX.isNaN()) return
            val page = wv.url
            try {
                wv.evaluateJavascript(LongPressScript.script(touchX, touchY)) { raw ->
                    if (!destroyed) LongPressScript.parse(raw, page)?.let { listener.onLongPress(it) }
                }
            } catch (e: Throwable) {
            }
        }

        override fun load(url: String) { if (!destroyed) wv.loadUrl(url) }
        override fun goBack() { if (wv.canGoBack()) wv.goBack() }
        override fun goForward() { if (wv.canGoForward()) wv.goForward() }
        override fun canGoBack() = !destroyed && wv.canGoBack()
        override fun canGoForward() = !destroyed && wv.canGoForward()
        override fun reload() { if (!destroyed) wv.reload() }
        override fun stop() { if (!destroyed) wv.stopLoading() }
        override fun currentUrl(): String? = if (destroyed) null else wv.url

        override fun applyConfig(config: TabConfig) {
            this.config = config
            wv.settings.apply {
                javaScriptEnabled = config.javascript
                blockNetworkImage = config.blockImages
                loadsImagesAutomatically = !config.blockImages
                userAgentString = config.userAgent
                loadWithOverviewMode = config.desktop
            }
            if (capabilities.algorithmicDarkening) {
                try { WebSettingsCompat.setAlgorithmicDarkeningAllowed(wv.settings, config.darken) } catch (e: Throwable) {}
            }
            updateScript()
        }

        override fun find(query: String) { wv.findAllAsync(query) }
        override fun findNext(forward: Boolean) { wv.findNext(forward) }
        override fun clearFind() { wv.clearMatches() }
        override fun savePage(file: java.io.File, onDone: (Boolean) -> Unit) {
            if (destroyed) onDone(false) else wv.saveWebArchive(file.path, false) { onDone(it != null) }
        }
        override fun onPause() { if (!destroyed) wv.onPause() }
        override fun onResume() { if (!destroyed) wv.onResume() }

        override fun destroy() {
            if (destroyed) return
            destroyed = true
            if (swListener === listener) swListener = null
            scriptHandler?.remove(); scriptHandler = null
            (wv.parent as? android.view.ViewGroup)?.removeView(wv)
            wv.stopLoading()
            wv.webChromeClient = null
            wv.destroy()
        }

        private inner class Client : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url
                return when (url.scheme?.lowercase()) {
                    "http", "https", "about", "blob", "data", "javascript" -> false
                    null -> false
                    else -> listener.onExternalScheme(url.toString())
                }
            }

            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                listener.onPageStarted(url)
                injectFallback()
            }

            override fun onPageFinished(view: WebView, url: String) {
                listener.onPageFinished(url)
                injectFallback()
            }

            override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                listener.onUrlChanged(url, isReload)
            }

            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                if (failClosed) return emptyResponse()
                val url = request.url
                val blocked = listener.shouldBlockRequest(url, request.isForMainFrame)
                listener.onRequestObserved(url.toString(), request.isForMainFrame, request.method, request.requestHeaders, blocked)
                if (blocked) return emptyResponse()
                return null // never change or block the page beyond the ad-block decision
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) listener.onMainFrameError(request.url.toString(), error.errorCode, error.description?.toString().orEmpty())
            }

            override fun onReceivedHttpAuthRequest(view: WebView, handler: HttpAuthHandler, host: String, realm: String?) {
                listener.onHttpAuth(host, realm, { u, p -> handler.proceed(u, p) }, { handler.cancel() })
            }

            @SuppressLint("WebViewClientOnReceivedSslError")
            override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
                handler.cancel() // NFR-SAF-02: never proceed on a certificate error in R1b
                listener.onSslError(error.url)
            }

            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                listener.onRendererGone(detail.didCrash())
                return true // the tab replaces this WebView; the process and the downloads keep running
            }
        }

        private inner class Chrome : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) { listener.onProgress(newProgress) }
            override fun onReceivedTitle(view: WebView, title: String?) { if (title != null) listener.onTitle(title) }

            override fun onCreateWindow(view: WebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message): Boolean {
                // A throw-away WebView receives the window; its first navigation tells us the URL. The real
                // page then opens in a tab of ours, according to the pop-up policy (B-0221, ADM-0359).
                val temp = WebView(activity)
                if (incognito && capabilities.multiProfile) WebViewCompat.setProfile(temp, INCOGNITO_PROFILE)
                var done = false
                fun take(url: String?) {
                    if (done || url.isNullOrBlank() || url == "about:blank") return
                    done = true
                    temp.stopLoading()
                    main.post { temp.destroy() }
                    listener.onNewWindow(url, isUserGesture)
                }
                temp.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(v: WebView, r: WebResourceRequest): Boolean { take(r.url.toString()); return true }
                    override fun onPageStarted(v: WebView, url: String, favicon: Bitmap?) { take(url) }
                    override fun shouldInterceptRequest(v: WebView, r: WebResourceRequest): WebResourceResponse? =
                        if (r.isForMainFrame) { main.post { take(r.url.toString()) }; emptyResponse() } else emptyResponse()
                }
                val transport = resultMsg.obj as? WebView.WebViewTransport ?: return false
                transport.webView = temp
                resultMsg.sendToTarget()
                main.postDelayed({ if (!done) { done = true; temp.destroy() } }, 10_000)
                return true
            }

            override fun onShowFileChooser(webView: WebView, filePathCallback: ValueCallback<Array<Uri>>, fileChooserParams: FileChooserParams): Boolean {
                val intent: Intent = try { fileChooserParams.createIntent() } catch (e: Throwable) { filePathCallback.onReceiveValue(null); return true }
                val handled = listener.onShowFileChooser(intent) { uris -> filePathCallback.onReceiveValue(uris) }
                if (!handled) filePathCallback.onReceiveValue(null)
                return true
            }

            override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                listener.onEnterFullscreen(view) { callback.onCustomViewHidden() }
            }

            override fun onHideCustomView() { listener.onExitFullscreen() }

            override fun onPermissionRequest(request: PermissionRequest) {
                request.deny() // camera/microphone for pages: not in R1b (site permissions R2, ODM-0257…)
            }

            override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
                callback.invoke(origin, false, false)
            }
        }
    }

    companion object {
        const val INCOGNITO_PROFILE = "pf_incognito"
        const val BRIDGE = "pfBridge"
    }
}
