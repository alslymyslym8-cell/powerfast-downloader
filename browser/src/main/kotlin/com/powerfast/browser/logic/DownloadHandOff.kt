package com.powerfast.browser.logic

import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadsApi

/** A download the user is about to confirm (from DownloadListener, a long-press, or the media list). */
data class DownloadCandidate(
    val url: String,
    val fileName: String,
    val mimeType: String?,
    val sizeBytes: Long?,
    val pageUrl: String?,
    val userAgent: String?,
    val protection: Protection = Protection.NONE,
)

/** Header rules for downloads started from the browser (FR-106 B-0190: referer, cookies, User-Agent). */
object DownloadHeaders {
    private fun clean(v: String?): String? = v?.takeIf { it.isNotBlank() && it.none { c -> c == '\r' || c == '\n' || c == '\u0000' } }?.trim()

    fun build(downloadUrl: String, pageUrl: String?, userAgent: String?, cookie: String?, cookieConsent: Boolean): Map<String, String> {
        val h = LinkedHashMap<String, String>()
        clean(pageUrl)?.let { ref ->
            val l = ref.lowercase()
            val httpRef = l.startsWith("http://") || l.startsWith("https://")
            // No referer leak from an https page to an http download (browser default policy).
            val downgrade = l.startsWith("https://") && downloadUrl.lowercase().startsWith("http://")
            if (httpRef && !downgrade) h["Referer"] = ref.substringBefore('#')
        }
        clean(userAgent)?.let { h["User-Agent"] = it }
        // Cookies leave the browser only for the download's own origin and only with the user's per-site consent
        // (ADR-008 consequence 2; System_Architecture §9 cookies row).
        if (cookieConsent) clean(cookie)?.let { h["Cookie"] = it }
        return h
    }
}

/** Seam to the download service; constructed with the DownloadsApi the lead wires (BrowserHost). */
class DownloadHandOff(private val api: DownloadsApi) {
    /**
     * Called only after the user tapped "Download" on the confirmation sheet (no silent start, NFR-SAF-04).
     * Protected items are refused here as a second line of defence (NFR-LEG-01).
     */
    suspend fun add(candidate: DownloadCandidate, cookie: String?, cookieConsent: Boolean, privateFolder: Boolean = false): Long {
        val request = request(candidate, cookie, cookieConsent).copy(privateFolder = privateFolder)
        return if (api is MimeAwareDownloads) api.add(request, candidate.mimeType) else api.add(request)
    }

    suspend fun recover(id: Long, candidate: DownloadCandidate, cookie: String?, cookieConsent: Boolean) {
        val replacement = request(candidate, cookie, cookieConsent)
        api.refreshLink(id, replacement.url, replacement.headers)
    }

    private fun request(candidate: DownloadCandidate, cookie: String?, cookieConsent: Boolean): AddRequest {
        require(candidate.protection.downloadable) { "Protected content is never handed to the download service" }
        val l = candidate.url.lowercase()
        require(l.startsWith("http://") || l.startsWith("https://")) { "Only http(s) downloads are handed over" }
        val headers = DownloadHeaders.build(candidate.url, candidate.pageUrl, candidate.userAgent, cookie, cookieConsent)
        return AddRequest(url = candidate.url, fileName = FileNames.sanitize(candidate.fileName), headers = headers)
    }
}
