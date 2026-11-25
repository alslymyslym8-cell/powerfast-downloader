package com.powerfast.browser.logic

import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState

/**
 * Optional extra of the DownloadsApi the browser process gets (r1b): the MIME type the browser saw goes along
 * with the request, so the main process recognises an HLS/DASH manifest whose address has no .m3u8/.mpd ending.
 */
interface MimeAwareDownloads {
    suspend fun add(request: AddRequest, mimeType: String?): Long
}

/** Rules of the download list sent from the main process to the browser process (one Binder message). */
object BridgeListRules {
    /** A Binder transaction holds about 1 MiB; 100 short rows stay far below it. */
    const val MAX_ITEMS = 100
    const val MAX_TEXT = 512

    private val ACTIVE = setOf(
        DownloadState.RUNNING, DownloadState.PROBING, DownloadState.RETRYING, DownloadState.VERIFYING,
        DownloadState.QUEUED, DownloadState.WAITING_NETWORK, DownloadState.WAITING_WIFI, DownloadState.SCHEDULED,
    )

    fun isActive(state: DownloadState): Boolean = state in ACTIVE

    /** Unfinished downloads first (queue order), then the newest of the rest; at most [max] rows. */
    fun select(items: List<DownloadItem>, max: Int = MAX_ITEMS): List<DownloadItem> {
        if (max <= 0) return emptyList()
        val active = items.filter { isActive(it.state) || it.state == DownloadState.PAUSED }.sortedBy { it.queuePosition }
        val rest = items.filterNot { isActive(it.state) || it.state == DownloadState.PAUSED }.sortedByDescending { it.createdAtMillis }
        return (active + rest).take(max)
    }

    /** Long addresses are cut for the list (display only); query strings are dropped first: they may hold tokens. */
    fun shortUrl(url: String): String = url.substringBefore('#').substringBefore('?').take(MAX_TEXT)

    fun shortText(text: String?): String = (text ?: "").take(MAX_TEXT)

    /** Manifest by MIME type (parameters ignored) or by the path ending. */
    fun isManifest(url: String, mime: String?): Boolean {
        val m = mime?.substringBefore(';')?.trim()?.lowercase()
        if (m != null && m in MANIFEST_MIMES) return true
        val path = url.substringBefore('#').substringBefore('?').lowercase()
        return path.endsWith(".m3u8") || path.endsWith(".mpd")
    }

    val MANIFEST_MIMES = setOf(
        "application/vnd.apple.mpegurl", "application/x-mpegurl", "audio/mpegurl", "audio/x-mpegurl", "application/dash+xml",
    )
}

/** Decisions of the background ad-list job (B-0224). */
object AdListJobRules {
    /** The job wakes about once a day; each source still follows its own interval (AdBlockSchedule). */
    const val PERIOD_MS = 24L * 60 * 60 * 1000

    enum class Decision { UPDATE, SKIP, RETRY_LATER }

    fun wanted(adblockEnabled: Boolean, autoUpdate: Boolean): Boolean = adblockEnabled && autoUpdate

    /**
     * [settingsKnown] false = the main process did not answer, so the proxy setting is unknown: fetching now
     * could go around the user's proxy, so the job waits (fail closed, ADR-019).
     */
    fun decide(adblockEnabled: Boolean, autoUpdate: Boolean, settingsKnown: Boolean): Decision = when {
        !wanted(adblockEnabled, autoUpdate) -> Decision.SKIP
        !settingsKnown -> Decision.RETRY_LATER
        else -> Decision.UPDATE
    }
}

/** Result of reading Settings.proxy from the main process: [Known] (spec may be null = no proxy) or nothing. */
sealed interface ProxyRead {
    data class Known(val spec: String?) : ProxyRead
}

sealed interface ProxyDecision {
    /** The setting is unknown: refuse every page request (never "no proxy" by default). */
    data object Block : ProxyDecision
    /** Apply [spec] to WebView (null/blank = no proxy configured by the user). */
    data class Apply(val spec: String?) : ProxyDecision
}

/** ADR-019 SR-7 for the browser: an unreadable or timed-out setting blocks pages; it is never treated as direct. */
object BrowserProxyRules {
    fun decide(read: ProxyRead?): ProxyDecision = when (read) {
        null -> ProxyDecision.Block
        is ProxyRead.Known -> ProxyDecision.Apply(read.spec?.trim()?.takeIf { it.isNotEmpty() })
    }
}
