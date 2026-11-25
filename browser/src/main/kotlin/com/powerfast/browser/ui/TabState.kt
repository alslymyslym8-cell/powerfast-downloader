package com.powerfast.browser.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.powerfast.browser.engine.EngineTab
import com.powerfast.browser.logic.NetworkLog
import com.powerfast.browser.logic.SnifferStore
import java.util.concurrent.atomic.AtomicInteger

enum class ErrorKind { NETWORK, SSL, CRASH }

data class PageError(val kind: ErrorKind, val url: String?, val description: String)

/** UI state of one tab. Fields marked @Volatile are read on WebView request threads. */
class TabState(val id: String, val incognito: Boolean, initialUrl: String, initialTitle: String = "") {
    var url by mutableStateOf(initialUrl)
    var title by mutableStateOf(initialTitle)
    var progress by mutableIntStateOf(100)
    var loading by mutableStateOf(false)
    var canBack by mutableStateOf(false)
    var canForward by mutableStateOf(false)
    var error by mutableStateOf<PageError?>(null)
    var desktop by mutableStateOf(false)
    var snifferVersion by mutableIntStateOf(0)
    var blockedOnPage by mutableIntStateOf(0)

    var engineTab: EngineTab? = null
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

    val isBlank: Boolean get() = url.isBlank() || url == "about:blank"
}
