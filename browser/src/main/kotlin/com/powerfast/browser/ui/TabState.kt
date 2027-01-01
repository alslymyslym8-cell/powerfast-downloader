package com.powerfast.browser.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.powerfast.browser.engine.EngineTab
import com.powerfast.browser.logic.NetworkLog
import com.powerfast.browser.logic.SnifferStore
import java.util.concurrent.atomic.AtomicInteger

enum class ErrorKind { NETWORK, DNS, SSL, CRASH }

data class PageError(val kind: ErrorKind, val url: String?, val description: String)

/** UI state of one tab. Fields marked @Volatile are read on WebView request threads. */
class TabState(val id: String, val incognito: Boolean, initialUrl: String, initialTitle: String = "") {
    /** X25: tracks of a web call in this page. */
    var callTracks by mutableStateOf(0)
    var url by mutableStateOf(initialUrl)
    var title by mutableStateOf(initialTitle)
    var progress by mutableIntStateOf(100)
    var loading by mutableStateOf(false)
    var canBack by mutableStateOf(false)
    var canForward by mutableStateOf(false)
    var error by mutableStateOf<PageError?>(null)
    var secureUrl by mutableStateOf<String?>(null)
    var submittedSearch: com.powerfast.browser.logic.AddressResult.Search? = null
    var desktop by mutableStateOf(false)
    var snifferVersion by mutableIntStateOf(0)
    var blockedOnPage by mutableIntStateOf(0)

    /** Compose state: the browser screen re-attaches the view whenever the engine tab is (re)created. */
    var engineTab by mutableStateOf<EngineTab?>(null)
    /** URL to load when the tab's engine is first created (restored tabs load lazily). */
    var pendingUrl: String? = initialUrl.takeIf { it.isNotBlank() && it != "about:blank" }

    val sniffer = SnifferStore()
    val net = NetworkLog()
    val blockedCounter = AtomicInteger(0)

    @Volatile var pageUrlForThreads: String = initialUrl
    @Volatile var pageTitleForThreads: String = initialTitle
    @Volatile var pageHost: String? = null
    @Volatile var siteAdblock: Boolean = true
    @Volatile var capture: Boolean = true
    /** The engine listener of this tab (service-worker requests of the selected tab go to it). */
    var engineListener: com.powerfast.browser.engine.EngineTabListener? = null
    /** Main-frame request of the navigation in progress (request thread → main thread). */
    @Volatile var mainFrameRequest: com.powerfast.browser.logic.NavigationStart? = null

    val isBlank: Boolean get() = url.isBlank() || url == "about:blank"
}
