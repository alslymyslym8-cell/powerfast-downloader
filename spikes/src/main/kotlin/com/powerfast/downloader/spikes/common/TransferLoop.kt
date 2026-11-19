package com.powerfast.downloader.spikes.common

import android.content.Context
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import okhttp3.OkHttpClient
import java.io.IOException

/**
 * Downloads [url] over and over (bytes discarded) until [targetBytes] in total have arrived. Progress
 * is persisted under [key] so a restarted job or service continues; within a pass it resumes with Range.
 * Used by S6 (UIDT) and S7 (FGS). Cancellation closes the call (SR-1), never interrupts.
 */
class TransferLoop(
    private val context: Context,
    private val key: String,
    private val url: String,
    private val targetBytes: Long,
    private val log: (String) -> Unit,
) {
    @Volatile private var stopped = false
    @Volatile private var call: TransportCall? = null
    private val transport = OkHttpTransport(OkHttpClient(), readTimeoutMs = 30_000)
    private val prefs = context.getSharedPreferences("transfer_$key", Context.MODE_PRIVATE)

    var total: Long
        get() = prefs.getLong("total", 0)
        private set(v) = prefs.edit().putLong("total", v).apply()

    private var passOffset: Long
        get() = prefs.getLong("pass", 0)
        set(v) = prefs.edit().putLong("pass", v).apply()

    fun reset() = prefs.edit().clear().apply()

    /** @return true when the target was reached. */
    fun runLoop(onProgress: (Long) -> Unit = {}): Boolean {
        if (url.isBlank()) {
            log("No test URL set")
            return false
        }
        var t = total
        var off = passOffset
        while (!stopped && t < targetBytes) {
            try {
                val c = transport.newCall(TransportRequest(url = url, rangeStart = if (off > 0) off else null))
                call = c
                if (stopped) c.cancel()
                c.execute().use { r ->
                    if (r.code == 200 && off > 0) off = 0 // range ignored: the pass starts again
                    if (r.code !in 200..299) throw IOException("HTTP ${r.code}")
                    val buf = ByteArray(64 * 1024)
                    var sinceSave = 0L
                    while (!stopped && t < targetBytes) {
                        val n = r.body.read(buf)
                        if (n < 0) break
                        t += n
                        off += n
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
            } catch (e: IOException) {
                if (stopped) break
                log("transfer error: ${e.message}; retry in 2 s")
                total = t
                passOffset = off
                try { Thread.sleep(2_000) } catch (_: InterruptedException) { break }
            }
        }
        total = t
        passOffset = off
        onProgress(t)
        return t >= targetBytes
    }

    fun stop() {
        stopped = true
        call?.cancel()
    }
}
