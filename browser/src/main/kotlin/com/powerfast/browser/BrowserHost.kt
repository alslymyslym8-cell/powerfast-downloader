package com.powerfast.browser

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.powerfast.browser.adblock.HttpListFetcher
import com.powerfast.browser.adblock.ListFetcher
import com.powerfast.browser.ui.BrowserActivity
import com.powerfast.model.DownloadsApi

/**
 * Integration seam for the lead (ADR-008). The browser runs in process ":browser"; the app supplies a
 * [DownloadsApi] for that process (for example a bound-service client to the download service), either by
 * letting its Application implement [BrowserHost] or by setting [BrowserDeps.host] in Application.onCreate
 * (which also runs in ":browser"). Without one, the browser still works and says that downloads are not connected.
 */
interface BrowserHost {
    fun browserDownloads(context: Context): DownloadsApi?
}

object BrowserDeps {
    @Volatile var host: BrowserHost? = null
    /** Fetcher for ad-block lists; replace with an engine-backed "system" task when the contract offers one (ADR-018). */
    @Volatile var listFetcher: ListFetcher = HttpListFetcher

    /**
     * r1b (C-0176): transfers of other engines (torrents, HLS/DASH jobs) for the floating window, already
     * shaped as list rows. Set by the app in the main process; null = HTTP downloads only.
     */
    @Volatile var extraTransfers: kotlinx.coroutines.flow.Flow<List<com.powerfast.model.DownloadItem>>? = null

    fun downloads(context: Context): DownloadsApi? =
        host?.browserDownloads(context) ?: (context.applicationContext as? BrowserHost)?.browserDownloads(context)

    /** Intent that opens the built-in browser (optionally at [url], http/https only). */
    fun openIntent(context: Context, url: String? = null): Intent =
        Intent(context, BrowserActivity::class.java).apply {
            if (url != null && (url.startsWith("http://", true) || url.startsWith("https://", true))) data = Uri.parse(url)
        }
}
