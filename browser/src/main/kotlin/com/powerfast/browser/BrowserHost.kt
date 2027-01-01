package com.powerfast.browser

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.powerfast.browser.adblock.HttpListFetcher
import com.powerfast.browser.adblock.ListFetcher
import com.powerfast.browser.ui.BrowserActivity
import com.powerfast.model.DownloadsApi

/** The Android host supplies its download queue and optionally an integrated browser destination. */
interface BrowserHost {
    fun browserIntent(context: Context, url: String?): Intent? = null
    fun browserDownloads(context: Context): DownloadsApi?
}

object BrowserDeps {
    @Volatile var host: BrowserHost? = null
    /** "Public or private?" in the download sheet; set by the app in the main process, null = no choice shown. */
    @Volatile var saveChoice: (@androidx.compose.runtime.Composable (private: Boolean, onChange: (Boolean) -> Unit) -> Unit)? = null

    /** Fetcher for ad-block lists; replace with an engine-backed "system" task when the contract offers one (ADR-018). */
    @Volatile var listFetcher: ListFetcher = HttpListFetcher

    /**
     * r1b (C-0176): transfers of other engines (torrents, HLS/DASH jobs) for the floating window, already
     * shaped as list rows. Set by the app in the main process; null = HTTP downloads only.
     */
    @Volatile var extraTransfers: kotlinx.coroutines.flow.Flow<List<com.powerfast.model.DownloadItem>>? = null

    fun downloads(context: Context): DownloadsApi? =
        host?.browserDownloads(context) ?: (context.applicationContext as? BrowserHost)?.browserDownloads(context)

    internal fun embeddedIntent(context: Context, url: String?): Intent? =
        (host ?: context.applicationContext as? BrowserHost)?.browserIntent(
            context, url?.takeIf { com.powerfast.browser.logic.Urls.isHttp(it) && it.length < 8192 },
        )

    /** Intent that opens the built-in browser (optionally at [url], http/https only). */
    fun openIntent(context: Context, url: String? = null): Intent =
        embeddedIntent(context, url) ?: Intent(context, BrowserActivity::class.java).apply {
            if (url != null && (url.startsWith("http://", true) || url.startsWith("https://", true))) data = Uri.parse(url)
        }
}
