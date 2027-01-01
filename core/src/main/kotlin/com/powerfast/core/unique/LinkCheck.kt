package com.powerfast.core.unique

/** X05: what a one-byte test of a link, sent exactly as the download will send it, says before the browser lets go. */
object LinkCheck {
    enum class Verdict { GOOD, NEEDS_LOGIN, GONE, EXPIRED, WEB_PAGE, SERVER_ERROR, OTHER_FILE }

    /**
     * [expectedMime] and [expectedSize] are what the browser saw; [total] is the size in the answer, null when unknown.
     * A server that only dislikes the test (405, 416, 429, 501) is not a reason to warn.
     */
    fun verdict(code: Int, mime: String?, total: Long?, expectedMime: String?, expectedSize: Long?, cookiesSent: Boolean): Verdict = when {
        code == 401 || code == 407 -> Verdict.NEEDS_LOGIN
        code == 403 -> if (cookiesSent) Verdict.EXPIRED else Verdict.NEEDS_LOGIN
        code == 404 -> Verdict.GONE
        code == 410 -> Verdict.EXPIRED
        code >= 500 && code != 501 -> Verdict.SERVER_ERROR
        code !in 200..299 -> Verdict.GOOD
        isPage(mime) && expectedMime != null && !isPage(expectedMime) -> if (cookiesSent) Verdict.WEB_PAGE else Verdict.NEEDS_LOGIN
        total != null && expectedSize != null && expectedSize > 0 && total != expectedSize -> Verdict.OTHER_FILE
        else -> Verdict.GOOD
    }

    fun isPage(mime: String?): Boolean = mime?.substringBefore(';')?.trim()?.lowercase() in setOf("text/html", "application/xhtml+xml")

    /** The full size from the answer to `Range: bytes=0-0`; a compressed or chunked answer has none. */
    fun total(code: Int, contentRange: String?, contentLength: Long?, contentEncoding: String?): Long? = when {
        code == 206 -> contentRange?.substringAfterLast('/')?.trim()?.toLongOrNull()
        !contentEncoding.isNullOrBlank() && !contentEncoding.equals("identity", true) -> null
        else -> contentLength?.takeIf { it > 0 }
    }
}
