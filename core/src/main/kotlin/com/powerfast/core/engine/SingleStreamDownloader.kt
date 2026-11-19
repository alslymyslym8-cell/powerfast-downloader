package com.powerfast.core.engine

import com.powerfast.core.storage.Storage
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import java.io.IOException
import java.nio.ByteBuffer

/**
 * One plain GET from byte 0 for resources whose length is unknown (chunked, no Content-Length), which
 * [SegmentedDownloader] does not take. Not resumable: a stop or failure restarts from zero next time.
 * Same safety rules: calls are cancelled by closing them (SR-1) and a speed-floor watchdog ends stalls.
 */
class SingleStreamDownloader(
    private val url: String,
    private val transport: Transport,
    private val storage: Storage,
    private val config: DownloadConfig = DownloadConfig(),
    private val listener: DownloadListener = object : DownloadListener {},
) {
    @Volatile private var paused = false
    @Volatile private var call: TransportCall? = null

    fun pause() {
        paused = true
        call?.cancel()
    }

    fun run(): DownloadResult {
        val t0 = System.nanoTime()
        var written = 0L
        val watchdog = SpeedFloorWatchdog(config.speedFloorBytesPerSec, config.speedFloorWindowMs).start()
        fun result(status: DownloadStatus, reason: FailReason, msg: String?) = DownloadResult(
            status = status, reason = reason, totalSize = if (status == DownloadStatus.COMPLETE) written else -1,
            bytesReceived = written, resumedFromBytes = 0, checkpoints = 0, checkpointLatenciesMicros = emptyList(),
            elapsedMs = (System.nanoTime() - t0) / 1_000_000, retries = 0,
            stallsDetected = watchdog.stallsDetected.get(), segmentsAtEnd = 1, message = msg,
        )
        try {
            if (paused) return result(DownloadStatus.PAUSED, FailReason.NONE, null)
            val c = transport.newCall(TransportRequest(url = url, segmentIndex = 0))
            call = c
            if (paused) c.cancel()
            val watch = watchdog.watch { c.cancel() }
            try {
                c.execute().use { r ->
                    if (r.code == 206) {
                        return result(DownloadStatus.FAILED, FailReason.RESOURCE_CHANGED, "partial response to a full-file request")
                    }
                    if (r.code !in 200..299) return result(DownloadStatus.FAILED, FailReason.HTTP_ERROR, "HTTP ${r.code}")
                    val buffer = ByteArray(config.bufferSize)
                    var lastSync = System.nanoTime()
                    while (!paused) {
                        val n = r.body.read(buffer)
                        if (n < 0) break
                        try {
                            storage.write(written, ByteBuffer.wrap(buffer, 0, n))
                        } catch (e: IOException) {
                            return result(DownloadStatus.FAILED, FailReason.STORAGE_ERROR, "write: ${e.message}")
                        }
                        written += n
                        watch.bytes.addAndGet(n.toLong())
                        if (System.nanoTime() - lastSync > config.checkpointIntervalMs * 1_000_000) {
                            listener.onProgress(written, -1)
                            lastSync = System.nanoTime()
                        }
                    }
                }
            } finally {
                watchdog.unwatch(watch)
            }
            if (paused) return result(DownloadStatus.PAUSED, FailReason.NONE, null)
            storage.sync()
            listener.onProgress(written, written)
            return result(DownloadStatus.COMPLETE, FailReason.NONE, null)
        } catch (e: IOException) {
            if (paused) return result(DownloadStatus.PAUSED, FailReason.NONE, null)
            return result(DownloadStatus.FAILED, FailReason.TOO_MANY_RETRIES, e.message ?: e.javaClass.simpleName)
        } finally {
            watchdog.stop()
        }
    }
}
