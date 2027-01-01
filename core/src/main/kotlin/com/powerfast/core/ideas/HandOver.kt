package com.powerfast.core.ideas

import java.io.IOException
import java.io.InputStream

/**
 * Idea 5: reads a file that is still being downloaded. Where the bytes have not arrived yet the reader waits for them,
 * so a phone beside this one can take the file while it comes in here.
 */
class GrowingFile(
    val size: Long,
    /** Safely stored parts: start and end (not included), in any order. */
    private val stored: () -> List<Pair<Long, Long>>,
    private val read: (position: Long, into: ByteArray, offset: Int, length: Int) -> Int,
    /** False when the download was deleted or failed for good. */
    private val alive: () -> Boolean = { true },
    private val sleep: (Long) -> Unit = { Thread.sleep(it) },
    private val patienceMs: Long = 25_000,
) {
    /** How many bytes from [at] on are there without a hole. */
    fun ready(at: Long): Long {
        var end = at
        var more = true
        val parts = stored()
        while (more) { more = false; for ((a, b) in parts) if (a <= end && b > end) { end = b; more = true } }
        return end - at
    }

    fun open(from: Long): InputStream = object : InputStream() {
        private var at = from
        private var known = 0L
        override fun read(): Int { val b = ByteArray(1); return if (read(b, 0, 1) < 0) -1 else b[0].toInt() and 255 }
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (len == 0) return 0
            if (at >= size) return -1
            var waited = 0L
            while (known <= 0) {
                known = ready(at)
                if (known > 0) break
                if (!alive()) throw IOException("the download on the other phone ended")
                // The receiver comes back by itself; a closed line is better than one that looks dead.
                if (waited >= patienceMs) throw IOException("this part has not arrived yet")
                sleep(200); waited += 200
            }
            val n = this@GrowingFile.read(at, b, off, minOf(len.toLong(), known, size - at).toInt())
            if (n <= 0) throw IOException("the file became shorter")
            at += n; known -= n
            return n
        }
    }
}

/** Idea 1: when a finished file may leave the phone and stay only as a name. Every "no" has a reason. */
object GhostRule {
    enum class No { NOT_FINISHED, TOO_SMALL, NO_FINGERPRINT, LOCAL_LINK, LINK_EXPIRES, LINK_DEAD, FILE_CHANGED, NEEDS_LOGIN }

    /** [code], [siteSize] and [siteTag] are what the site answers right now. */
    fun refusal(finished: Boolean, url: String, size: Long, sha256: String?, secretHeaders: Boolean, tag: String?, code: Int, siteSize: Long, siteTag: String?, isPage: Boolean): No? = when {
        !finished -> No.NOT_FINISHED
        size < SMALLEST -> No.TOO_SMALL
        sha256 == null -> No.NO_FINGERPRINT
        nearby(url) -> No.LOCAL_LINK
        secretHeaders || code == 401 || code == 403 -> No.NEEDS_LOGIN
        expires(url) -> No.LINK_EXPIRES
        code !in 200..299 || isPage -> No.LINK_DEAD
        siteSize != size || (tag != null && siteTag != null && tag != siteTag) -> No.FILE_CHANGED
        else -> null
    }

    /** Links that carry their own end: they work today and not next month. */
    fun expires(url: String): Boolean = url.substringAfter('?', "").split('&').map { it.substringBefore('=').lowercase() }.any { k ->
        k in KEYS || k.startsWith("x-amz-") || k.startsWith("x-goog-") || k.endsWith("signature") || k.endsWith("token")
    }

    private fun nearby(url: String): Boolean {
        val h = runCatching { java.net.URI(url).host }.getOrNull()?.lowercase() ?: return true
        return h == "localhost" || h.endsWith(".local") || Regex("^(127|10|192\\.168|169\\.254|172\\.(1[6-9]|2\\d|3[01]))\\..*|^\\[.*").matches(h)
    }

    private val KEYS = setOf("expires", "expire", "exp", "expiry", "sig", "sign", "hmac", "hdnts", "hdnea", "policy", "key-pair-id", "se", "st", "verify", "md5", "e", "validto", "ttl")
    const val SMALLEST = 1L shl 20
}
