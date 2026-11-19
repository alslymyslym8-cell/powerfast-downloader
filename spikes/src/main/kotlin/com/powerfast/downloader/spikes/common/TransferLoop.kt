package com.powerfast.downloader.spikes.common

import android.content.Context
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import okhttp3.OkHttpClient
import java.io.IOException
import java.util.Random

/**
 * Downloads from the test URLs over and over (bytes discarded) until [targetBytes] in total have arrived.
 * Progress is persisted under [key] so a restarted job or service continues; within a pass it resumes with Range
 * (a server that ignores Range answers 200 and the pass starts again).
 *
 * Failures (S7 on SM-T970 retried every 2 s for 15 minutes with no detail): exponential back-off with jitter,
 * 2 s doubling to a 60 s cap, reset after an attempt that made progress; every attempt is logged with the HTTP
 * protocol, response code, Server and Content-Length headers, bytes received and the exception class. After
 * [FAILURES_BEFORE_FALLBACK] failed attempts in a row on one URL the loop moves to the next of [urls].
 *
 * Used by S6 (UIDT) and S7 (FGS). Cancellation closes the call (SR-1), never interrupts.
 */
class TransferLoop(
    private val context: Context,
    private val key: String,
    urls: List<String>,
    private val targetBytes: Long,
    private val log: (String) -> Unit,
) {
    private val urls = urls.map { it.trim() }.filter { it.isNotEmpty() }

    @Volatile private var stopped = false

    @Volatile private var call: TransportCall? = null
    private val transport = OkHttpTransport(OkHttpClient(), readTimeoutMs = 30_000)
    private val prefs = context.getSharedPreferences("transfer_$key", Context.MODE_PRIVATE)
    private val random = Random()

    var total: Long
        get() = prefs.getLong("total", 0)
        private set(v) = prefs.edit().putLong("total", v).apply()

    private var passOffset: Long
        get() = prefs.getLong("pass", 0)
        set(v) = prefs.edit().putLong("pass", v).apply()

    /** Index into [urls] of the URL in use; kept so a restarted job stays on the URL that worked. */
    private var urlIndex: Int
        get() = prefs.getInt("urlIndex", 0)
        set(v) = prefs.edit().putInt("urlIndex", v).apply()

    /** The URL the loop uses now (for summaries). */
    val currentUrl: String get() = if (urls.isEmpty()) "" else urls[urlIndex.mod(urls.size)]

    fun reset() = prefs.edit().clear().apply()

    /** @return true when the target was reached. */
    fun runLoop(onProgress: (Long) -> Unit = {}): Boolean {
        if (urls.isEmpty()) {
            log("No test URL set")
            return false
        }
        var t = total
        var off = passOffset
        var idx = urlIndex.mod(urls.size)
        var failures = 0 // failed attempts in a row on this URL without progress
        var attempt = 0L
        while (!stopped && t < targetBytes) {
            val url = urls[idx]
            attempt++
            var protocol = "n/a"
            var code = -1
            var server = "n/a"
            var contentLength = "n/a"
            var got = 0L
            try {
                val c = transport.newCall(TransportRequest(url = url, rangeStart = if (off > 0) off else null))
                call = c
                if (stopped) c.cancel()
                c.execute().use { r ->
                    protocol = r.protocol
                    code = r.code
                    server = r.header("Server") ?: "-"
                    contentLength = r.header("Content-Length") ?: "-"
                    log("attempt $attempt url#${idx + 1} ${hostOf(url)}: protocol=$protocol code=$code Server=$server Content-Length=$contentLength from=$off")
                    if (r.code == 200 && off > 0) off = 0 // range ignored: the pass starts again
                    if (r.code !in 200..299) throw IOException("HTTP ${r.code}")
                    val buf = ByteArray(64 * 1024)
                    var sinceSave = 0L
                    while (!stopped && t < targetBytes) {
                        val n = r.body.read(buf)
                        if (n < 0) break
                        t += n
                        off += n
                        got += n
                        sinceSave += n
                        if (sinceSave >= 8L shl 20) {
                            total = t
                            passOffset = off
                            sinceSave = 0
                            onProgress(t)
                        }
                    }
                }
                if (!stopped) off = 0 // pass finished
                failures = 0
            } catch (e: IOException) {
                if (stopped) break
                total = t
                passOffset = off
                if (got >= PROGRESS_RESET_BYTES) failures = 0
                failures++
                var delayMs = backoffMs(failures, random)
                val detail = "attempt $attempt url#${idx + 1} ${hostOf(url)}: ${e.javaClass.name}: ${e.message}; " +
                    "protocol=$protocol code=$code Server=$server Content-Length=$contentLength bytesThisAttempt=$got " +
                    "failuresInRow=$failures"
                if (failures >= FAILURES_BEFORE_FALLBACK && urls.size > 1) {
                    idx = (idx + 1) % urls.size
                    urlIndex = idx
                    off = 0 // another file: start its pass from zero
                    passOffset = 0
                    failures = 0
                    delayMs = BASE_DELAY_MS
                    log("$detail; switching to url#${idx + 1} ${hostOf(urls[idx])} in ${delayMs} ms")
                } else {
                    log("$detail; retry in ${delayMs} ms")
                }
                if (!sleepUnlessStopped(delayMs)) break
            }
        }
        total = t
        passOffset = off
        onProgress(t)
        return t >= targetBytes
    }

    /** Sleeps in short steps so [stop] takes effect quickly; false if stopped. Never relies on interrupts. */
    private fun sleepUnlessStopped(ms: Long): Boolean {
        val until = System.nanoTime() + ms * 1_000_000
        while (!stopped && System.nanoTime() < until) {
            try {
                Thread.sleep(minOf(100L, ms))
            } catch (_: InterruptedException) {
                return false
            }
        }
        return !stopped
    }

    fun stop() {
        stopped = true
        call?.cancel()
    }

    companion object {
        const val BASE_DELAY_MS = 2_000L
        const val MAX_DELAY_MS = 60_000L
        const val FAILURES_BEFORE_FALLBACK = 3

        /** An attempt that received at least this much counts as progress and resets the back-off. */
        const val PROGRESS_RESET_BYTES = 256L * 1024

        /**
         * Exponential back-off with jitter: 2 s, 4 s, 8 s … capped at 60 s for the [failures]-th failure in a row,
         * then ±20 % of random jitter (kept within 2–60 s) so several devices or jobs do not retry in step.
         */
        fun backoffMs(failures: Int, random: Random): Long {
            val nominal = minOf(BASE_DELAY_MS shl (failures - 1).coerceIn(0, 16), MAX_DELAY_MS)
            val jittered = (nominal * (0.8 + 0.4 * random.nextDouble())).toLong()
            return jittered.coerceIn(BASE_DELAY_MS, MAX_DELAY_MS)
        }

        fun hostOf(url: String): String = try {
            java.net.URI(url).host ?: url
        } catch (_: Exception) {
            url
        }
    }
}
