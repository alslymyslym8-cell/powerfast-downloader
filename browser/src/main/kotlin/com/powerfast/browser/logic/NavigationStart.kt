package com.powerfast.browser.logic

/**
 * The main-frame request of the navigation in progress, as seen on WebView's request thread
 * (BUG-BROWSER-0.3.0 #3). `onPageStarted` arrives later on the main thread; [resetPoint] says from which
 * moment on the media list belongs to the new page.
 */
data class NavigationStart(val url: String, val atMillis: Long) {
    companion object {
        /**
         * Start of the new page: the observed main-frame request when it is for the page that started (same URL
         * without fragment) and not in the future; otherwise [nowMillis] (back/forward cache, loadData, a
         * redirect we did not see) — the old behaviour, which never keeps an entry of the previous page.
         */
        fun resetPoint(request: NavigationStart?, startedUrl: String, nowMillis: Long): Long {
            if (request == null) return nowMillis
            if (request.atMillis > nowMillis || nowMillis - request.atMillis > 60_000) return nowMillis
            return if (request.url.substringBefore('#') == startedUrl.substringBefore('#')) request.atMillis else nowMillis
        }
    }
}
