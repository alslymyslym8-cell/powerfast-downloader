package com.powerfast.browser.engine

import android.content.Intent
import android.net.Uri
import android.view.View

/**
 * ADR-008: the browser talks to its engine only through this interface, so GeckoView could be added later
 * without changing the rest of :browser. One implementation in R1b: [WebViewEngine] (Android System WebView).
 */
interface BrowserEngine {
    val capabilities: EngineCapabilities

    /** Throws [EngineUnavailableException] when no WebView provider is installed or enabled (ADM-0400). */
    fun createTab(id: String, incognito: Boolean, config: TabConfig, listener: EngineTabListener): EngineTab

    /** WebView proxy override from ProxyResolver / Settings.proxy (ADR-019). Callback false = not applied (fail closed). */
    fun setProxy(rule: String?, onResult: (Boolean) -> Unit)

    /** ADR-019: refuse every request until the next successful [setProxy] (the proxy setting is unknown). */
    fun blockAllRequests()

    /** Cookie export for one origin, used only after per-site consent (ADR-008 consequence 2). */
    fun cookiesFor(url: String, incognito: Boolean): String?

    /** B-0211: clear cookies, web storage and cache of normal browsing. */
    fun clearBrowsingData(cookies: Boolean, cache: Boolean, onDone: () -> Unit)

    /** Clears incognito data (separate profile if supported, otherwise every cookie and storage). */
    fun clearIncognitoData(onDone: () -> Unit)

    val defaultUserAgent: String?

    /**
     * Requests made by service workers never reach a tab's WebViewClient (BUG-BROWSER-0.3.0 #4). They are
     * reported to this listener (the selected tab's) for ad blocking, fail-closed proxy and the sniffer.
     */
    fun setServiceWorkerListener(listener: EngineTabListener?) {}
}

data class EngineCapabilities(
    val webViewPackage: String?,
    val webViewVersion: String?,
    val multiProfile: Boolean,
    val documentStartScript: Boolean,
    val webMessageListener: Boolean,
    val proxyOverride: Boolean,
    val algorithmicDarkening: Boolean,
)

data class TabConfig(
    val javascript: Boolean,
    val blockImages: Boolean,
    val userAgent: String?,
    val desktop: Boolean,
    val darken: Boolean,
    val captureMedia: Boolean,
    /** X25: load the call recorder script. */
    val recordCalls: Boolean = false,
)

class EngineUnavailableException(message: String, cause: Throwable? = null) : Exception(message, cause)

interface EngineTab {
    val id: String
    val view: View
    val hasCertificate: Boolean get() = false
    val incognito: Boolean
    fun load(url: String)
    fun goBack()
    fun goForward()
    fun canGoBack(): Boolean
    fun canGoForward(): Boolean
    fun reload()
    fun stop()
    fun currentUrl(): String?
    fun applyConfig(config: TabConfig)
    fun find(query: String)
    fun findNext(forward: Boolean)
    fun clearFind()

    /** The page with its pictures and styles as MHTML in [file]; false when WebView could not save it. */
    fun savePage(file: java.io.File, onDone: (Boolean) -> Unit) { onDone(false) }

    /** X25: starts or ends the recording of the call in this page. */
    fun recordCall(on: Boolean) {}
    fun onPause()
    fun onResume()
    fun destroy()
}

/** What a long press hit. [mediaUrl]: a `<video>`/`<audio>` source found by the script hit test (http(s) or blob:). */
data class HitInfo(val linkUrl: String?, val imageUrl: String?, val pageUrl: String?, val mediaUrl: String? = null)

data class DownloadInfo(
    val url: String,
    val userAgent: String?,
    val contentDisposition: String?,
    val mimeType: String?,
    val contentLength: Long,
    val pageUrl: String?,
)

/**
 * Events from a tab. Methods marked "any thread" may be called on WebView's request threads; the
 * implementation of the listener must be thread-safe there. Everything else arrives on the main thread.
 */
interface EngineTabListener {
    fun onPageStarted(url: String) {}
    fun onPageFinished(url: String) {}
    fun onUrlChanged(url: String, isReload: Boolean) {}
    fun onProgress(percent: Int) {}
    fun onTitle(title: String) {}
    /** Any thread. Return true to answer the request with an empty response (ad blocking only). */
    fun shouldBlockRequest(url: Uri, isMainFrame: Boolean): Boolean = false
    /** Any thread. Observation only (sniffer and diagnostics); the request continues unchanged unless [blocked]. */
    fun onRequestObserved(url: String, isMainFrame: Boolean, method: String?, headers: Map<String, String>?, blocked: Boolean) {}
    /** Any thread. A message from the injected sniffer script. */
    fun onScriptMessage(json: String, isMainFrame: Boolean) {}
    fun onCall(event: com.powerfast.browser.logic.CallEvent) {}
    fun onDownloadRequested(info: DownloadInfo) {}
    /** A page asked for a new window; [url] is the first URL it navigated to. */
    fun onNewWindow(url: String, isUserGesture: Boolean) {}
    fun onHttpAuth(host: String, realm: String?, proceed: (String, String) -> Unit, cancel: () -> Unit) { cancel() }
    fun onMainFrameError(url: String?, code: Int, description: String) {}
    fun onSslError(url: String?) {}
    fun onRendererGone(crashed: Boolean) {}
    fun onShowFileChooser(intent: Intent, deliver: (Array<Uri>?) -> Unit): Boolean = false
    fun onLongPress(hit: HitInfo) {}
    fun onEnterFullscreen(view: View, exit: () -> Unit) {}
    fun onExitFullscreen() {}
    /** Non-web scheme (intent:, mailto:, tel:, magnet:, market:). Return true when handled. */
    fun onExternalScheme(url: String): Boolean = true
    fun onFindResult(activeIndex: Int, count: Int) {}
}
