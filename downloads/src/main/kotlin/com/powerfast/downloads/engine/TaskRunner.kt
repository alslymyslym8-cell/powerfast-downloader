package com.powerfast.downloads.engine

import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import com.powerfast.core.engine.DownloadResult
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.FailReason
import com.powerfast.core.engine.Probe
import com.powerfast.core.engine.RateLimiter
import com.powerfast.core.engine.RetryPolicy
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.engine.SingleStreamDownloader
import com.powerfast.core.net.ProxySpec
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.DecoratingTransport
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.ProxyAuthException
import com.powerfast.core.transport.ProxyUnsupportedException
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import com.powerfast.core.util.Checksums
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.db.RoomJournal
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.downloads.storage.Publisher
import com.powerfast.model.DownloadState
import com.powerfast.model.FailureKind
import com.powerfast.model.Settings
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicReference

/**
 * Runs one task on its own thread: probe → segmented (or single-stream) transfer with journal resume →
 * optional checksum → publish. Stops only through the engine's pause path (calls are closed, never
 * interrupted; SR-1), so every stop ends with a journal commit.
 *
 * State rule: the API writes user decisions (PAUSED, CANCELLED) at once; the runner's own final writes
 * apply only while the task is still in a running state, so a late runner never overwrites the user.
 */
internal class TaskRunner(
    private val rt: DownloadsRuntime,
    val taskId: Long,
    private val settings: Settings,
    taskSpeedLimit: Long?,
    private val onDone: (TaskRunner) -> Unit,
) {
    enum class Stop(val rank: Int) { HOST_LOST(1), YIELD(1), SETTINGS(1), NETWORK(2), USER_PAUSE(3), CANCEL(4), DELETE(5) }

    private val stop = AtomicReference<Stop?>(null)
    @Volatile private var pauseHook: (() -> Unit)? = null
    @Volatile var waitState: DownloadState = DownloadState.WAITING_NETWORK

    /** Speed floor chosen at start; 0 when a speed limit is set (a throttled link must not look like a stall). */
    val floorBytesPerSec: Long = floorFor(settings.globalSpeedLimitBytesPerSecond, taskSpeedLimit)

    private val stopped: Boolean get() = stop.get() != null

    fun stop(reason: Stop, wait: DownloadState? = null) {
        while (true) {
            val cur = stop.get()
            if (cur != null && cur.rank >= reason.rank) break
            if (stop.compareAndSet(cur, reason)) {
                if (wait != null) waitState = wait
                break
            }
        }
        pauseHook?.invoke()
    }

    fun start() {
        Thread({
            try {
                run()
            } catch (t: Throwable) {
                if (!stopped) fail(FailureKind.UNKNOWN, t.message ?: t.javaClass.simpleName)
                else endStopped(null)
            } finally {
                rt.live.end(taskId)
                rt.notifier.cancelProgress(taskId)
                onDone(this)
            }
        }, "pf-task-$taskId").start()
    }

    private fun run() {
        var t = rt.dao.get(taskId) ?: return
        val route = try {
            ProxySpec.parse(settings.proxy)
        } catch (e: ProxySpec.InvalidProxyException) {
            return fail(FailureKind.PROXY_FAILED_CLOSED, e.message)
        }
        val base = try {
            OkHttpTransport(rt.http, route)
        } catch (e: ProxyUnsupportedException) {
            return fail(FailureKind.PROXY_FAILED_CLOSED, e.message)
        }
        val live = rt.live.begin(taskId, t.doneBytes, t.totalBytes)
        val taskLimiter = RateLimiter(t.speedLimit ?: 0)
        val transport: Transport = DecoratingTransport(base, rt.headersFor(t), listOf(taskLimiter, rt.globalLimiter)) {
            live.session.addAndGet(it.toLong())
        }
        val committedBefore = t.doneBytes
        val temp = rt.publisher.tempFile(t.publicId)
        val portal = PortalGuard(transport)

        // 1. Probe (FR-035: size, name, type, resumability before the transfer).
        if (!t.probed && !t.dataComplete) {
            t = rt.mutateRunning(taskId) { it.copy(state = DownloadState.PROBING.name) } ?: return endStopped(null)
            val p = try {
                Probe(transport).probe(t.url) { c ->
                    pauseHook = { c.cancel() }
                    if (stopped) c.cancel()
                }
            } catch (e: IOException) {
                if (stopped) return endStopped(null)
                if (isProxyConfigError(e)) return fail(FailureKind.PROXY_FAILED_CLOSED, e.message)
                return transient(e.message ?: e.javaClass.simpleName, 0, committedBefore, live.session.get())
            }
            if (stopped) return endStopped(null)
            if (p.code in 200..299 && isHtml(p.contentType) && expectsBinary(t.displayName, null)) {
                return fail(FailureKind.CAPTIVE_PORTAL, "a web page (${p.contentType}) came back instead of the file; sign in to the network or open the link in a browser")
            }
            when {
                p.code in 200..299 -> Unit
                p.code in RETRYABLE -> return transient("HTTP ${p.code}", p.retryAfterMs, committedBefore, 0)
                p.code == 401 || p.code == 403 || p.code == 410 -> return fail(FailureKind.LINK_EXPIRED, "HTTP ${p.code}")
                else -> return fail(FailureKind.HTTP, "HTTP ${p.code}")
            }
            val name = if (t.nameFromUser) t.displayName else rt.resolveName(p.contentDisposition, p.finalUrl, t.url, p.contentType)
            val size = p.totalSize.takeIf { it > 0 }
            t = rt.mutateRunning(taskId) {
                it.copy(
                    probed = true,
                    totalBytes = size,
                    resumable = p.rangeSupported && p.validator != null,
                    mimeType = p.contentType?.substringBefore(';')?.trim(),
                    finalUrl = p.finalUrl,
                    displayName = name,
                )
            } ?: return endStopped(null)
            live.total = size
        }

        // 2. Transfer.
        if (!t.dataComplete) {
            val total = t.totalBytes
            val dir = temp.parentFile ?: rt.publisher.tempDir()
            if (total != null && total > 0) {
                val need = total - t.doneBytes + SPACE_MARGIN
                if (dir.usableSpace in 1 until need) return fail(FailureKind.NO_SPACE, "needs ${need shr 20} MiB, ${dir.usableSpace shr 20} MiB free")
            }
            t = rt.mutateRunning(taskId) { it.copy(state = DownloadState.RUNNING.name, startedAt = it.startedAt ?: System.currentTimeMillis()) }
                ?: return endStopped(null)
            val config = DownloadConfig(
                connections = t.maxConnections.coerceIn(1, 16),
                checkpointIntervalMs = 2_000,
                checkpointEveryBytes = 16L shl 20,
                speedFloorBytesPerSec = floorBytesPerSec,
                speedFloorWindowMs = 10_000,
                maxRetriesPerSegment = 6,
            )
            val listener = object : DownloadListener {
                override fun onProgress(committedOrWritten: Long, total: Long) {
                    rt.live.onCheckpoint(taskId, committedOrWritten)
                }
            }
            dir.mkdirs()
            portal.expectBinary = expectsBinary(t.displayName, t.mimeType)
            val result: DownloadResult = if (total != null && total > 0) {
                FileChannelStorage.open(temp).use { storage ->
                    val d = SegmentedDownloader(t.publicId, t.url, portal, storage, RoomJournal(rt.dao, taskId, t.publicId, rt.dbLock), config, listener)
                    pauseHook = { d.pause() }
                    if (stopped) d.pause()
                    d.run()
                }
            } else {
                temp.delete() // not resumable: always from zero
                FileChannelStorage.open(temp).use { storage ->
                    val d = SingleStreamDownloader(t.url, portal, storage, config, listener)
                    pauseHook = { d.pause() }
                    if (stopped) d.pause()
                    d.run()
                }
            }
            pauseHook = null
            if (result.status != DownloadStatus.COMPLETE && stopped) return endStopped(temp)
            if (result.status != DownloadStatus.COMPLETE && portal.tripped) {
                return fail(FailureKind.CAPTIVE_PORTAL, "a web page came back instead of the file; sign in to the network, then retry")
            }
            when (result.status) {
                DownloadStatus.COMPLETE -> {
                    t = rt.mutateRunning(taskId) {
                        it.copy(dataComplete = true, totalBytes = result.totalSize, doneBytes = result.totalSize)
                    } ?: return endStopped(temp)
                }
                DownloadStatus.PAUSED -> return transient(result.message ?: "transfer stopped", 0, committedBefore, live.session.get())
                DownloadStatus.FAILED -> return classify(result, committedBefore, live.session.get())
            }
        }

        // 3. Optional checksum (A-0095).
        val expected = Checksums.parse(t.expectedHash)
        if (expected != null && t.hashState != "MATCH") {
            t = rt.mutateRunning(taskId) { it.copy(state = DownloadState.VERIFYING.name) } ?: return endStopped(temp)
            val got = try {
                Checksums.digest(temp, expected.algorithm) { stopped }
            } catch (e: IOException) {
                return fail(FailureKind.UNKNOWN, "checksum read failed: ${e.message}")
            } ?: return endStopped(temp)
            if (got != expected.hex) {
                rt.mutateRunning(taskId) { it.copy(hashState = "MISMATCH") }
                return fail(FailureKind.CHECKSUM_MISMATCH, "expected ${expected.hex.take(12)}…, got ${got.take(12)}…")
            }
            t = rt.mutateRunning(taskId) { it.copy(hashState = "MATCH") } ?: return endStopped(temp)
        }
        if (stopped) return endStopped(temp)

        // 4. Publish to Download/PowerFast.
        if (!temp.isFile) {
            rt.dao.clearJournal(taskId)
            rt.mutateRunning(taskId) { it.copy(dataComplete = false, probed = false, doneBytes = 0) }
            return transient("partial file missing; starting again", 0, committedBefore, 0)
        }
        val published = try {
            rt.publisher.publish(temp, t.displayName, t.mimeType)
        } catch (e: Publisher.PublishException) {
            return fail(e.kind, e.message)
        }
        rt.dao.deleteSegments(taskId)
        val done = rt.mutate(taskId, { it.state != DownloadState.CANCELLED.name }) {
            it.copy(
                state = DownloadState.COMPLETED.name,
                stateReason = null,
                errorDetail = null,
                destinationRef = published.uri,
                displayName = published.name,
                completedAt = System.currentTimeMillis(),
                retryCount = 0,
                retryEpisodeStartedAt = null,
                nextRetryAt = null,
            )
        }
        if (done != null) rt.notifier.completed(done, published.uri, rt.publisher.mimeFor(published.name, done.mimeType))
    }

    private fun classify(r: DownloadResult, committedBefore: Long, sessionBytes: Long) {
        val msg = r.message ?: r.reason.name
        when (r.reason) {
            FailReason.RESOURCE_CHANGED, FailReason.RANGE_NOT_SATISFIABLE -> fail(FailureKind.SIZE_CHANGED, msg)
            FailReason.STORAGE_ERROR -> fail(if (Publisher.isNoSpace(msg)) FailureKind.NO_SPACE else FailureKind.UNKNOWN, msg)
            FailReason.SIZE_UNKNOWN -> {
                rt.mutateRunning(taskId) { it.copy(totalBytes = null, probed = true) }
                transient(msg, 0, committedBefore, sessionBytes)
            }
            FailReason.HTTP_ERROR -> {
                val code = HTTP_CODE.find(msg)?.groupValues?.get(1)?.toIntOrNull()
                when {
                    msg.startsWith("probe failed:") -> fail(FailureKind.PROXY_FAILED_CLOSED, msg)
                    code == 401 || code == 403 || code == 410 -> fail(FailureKind.LINK_EXPIRED, msg)
                    code != null && code !in RETRYABLE -> fail(FailureKind.HTTP, msg)
                    else -> transient(msg, 0, committedBefore, sessionBytes)
                }
            }
            else -> transient(msg, 0, committedBefore, sessionBytes)
        }
    }

    /** A transient failure: back-off within the retry budget (API §2.1c); no network = wait, budget untouched. */
    private fun transient(detail: String, retryAfterMs: Long, committedBefore: Long, sessionBytes: Long) {
        if (stopped) return endStopped(null)
        if (!rt.network.state.connected) {
            rt.mutateRunning(taskId) { it.copy(state = DownloadState.WAITING_NETWORK.name, errorDetail = detail) }
            return
        }
        val now = System.currentTimeMillis()
        val policy = RetryPolicy(budgetMs = settings.retryBudgetMinutes.coerceAtLeast(1) * 60_000L)
        val latest = rt.dao.get(taskId) ?: return
        val progressed = latest.doneBytes > committedBefore || (!latest.resumable && sessionBytes >= PROGRESS_BYTES)
        val attempts = (if (progressed) 0 else latest.retryCount) + 1
        val episode = (if (progressed) null else latest.retryEpisodeStartedAt) ?: now
        if (!settings.autoRetry || policy.exhausted(attempts, episode, now)) {
            return fail(FailureKind.NETWORK, "$detail (gave up after $attempts attempts)")
        }
        val delay = policy.delayMs(attempts, retryAfterMs)
        rt.mutateRunning(taskId) {
            it.copy(
                state = DownloadState.RETRYING.name,
                errorDetail = detail,
                retryCount = attempts,
                retryEpisodeStartedAt = episode,
                nextRetryAt = now + delay,
            )
        }
    }

    private fun fail(kind: FailureKind, detail: String?) {
        if (stopped) return endStopped(null)
        val t = rt.mutateRunning(taskId) {
            it.copy(state = DownloadState.FAILED.name, stateReason = kind.name, errorDetail = detail, nextRetryAt = null)
        }
        if (t != null) rt.notifier.failed(t, detail)
    }

    private fun endStopped(temp: File?) {
        when (stop.get()) {
            Stop.CANCEL, Stop.DELETE -> {
                (temp ?: rt.dao.get(taskId)?.let { rt.publisher.tempFile(it.publicId) })?.delete()
                if (stop.get() == Stop.CANCEL) rt.dao.clearJournal(taskId)
                rt.notifier.cancelProgress(taskId)
            }
            Stop.USER_PAUSE -> rt.notifier.cancelProgress(taskId)
            Stop.NETWORK -> rt.mutateRunning(taskId) { it.copy(state = waitState.name) }
            Stop.HOST_LOST, Stop.YIELD, Stop.SETTINGS, null -> rt.mutateRunning(taskId) { it.copy(state = DownloadState.QUEUED.name) }
        }
    }

    /**
     * Captive-portal guard (API §2.1a row 2): a 2xx HTML answer where a non-HTML file is expected is never
     * written; the call fails and the task ends with CAPTIVE_PORTAL instead of saving a login page.
     */
    private class PortalGuard(private val inner: Transport) : Transport {
        @Volatile var expectBinary = false
        @Volatile var tripped = false

        override fun newCall(request: TransportRequest): TransportCall {
            val c = inner.newCall(request)
            return object : TransportCall {
                override fun execute(): TransportResponse {
                    val r = c.execute()
                    if (expectBinary && r.code in 200..299 && isHtml(r.header("Content-Type"))) {
                        tripped = true
                        r.close()
                        throw IOException("captive portal suspected: HTML instead of the file")
                    }
                    return r
                }

                override fun cancel() = c.cancel()
            }
        }
    }

    private fun isProxyConfigError(e: Throwable): Boolean {
        var t: Throwable? = e
        val seen = HashSet<Throwable>()
        while (t != null && seen.add(t)) {
            if (t is ProxyAuthException || t is ProxyUnsupportedException) return true
            t.suppressed.forEach { if (it is ProxyAuthException || it is ProxyUnsupportedException) return true }
            t = t.cause
        }
        return false
    }

    companion object {
        const val SPEED_FLOOR = 4L * 1024 // API §2.1b: F = 4 KiB/s over W = 10 s
        const val SPACE_MARGIN = 16L shl 20
        const val PROGRESS_BYTES = 1L shl 20
        private val HTML_EXTENSIONS = setOf("html", "htm", "xhtml", "shtml", "php", "asp", "aspx", "jsp", "cgi")

        fun isHtml(contentType: String?): Boolean {
            val ct = contentType?.substringBefore(';')?.trim()?.lowercase() ?: return false
            return ct == "text/html" || ct == "application/xhtml+xml"
        }

        /** A file is expected (not a web page) when the probed type is not HTML, or the name has a non-web extension. */
        fun expectsBinary(name: String, probedMime: String?): Boolean {
            if (probedMime != null && probedMime.contains('/')) return !isHtml(probedMime)
            val ext = name.substringAfterLast('.', "").lowercase()
            return ext.isNotEmpty() && ext != name.lowercase() && ext !in HTML_EXTENSIONS
        }

        fun floorFor(globalLimit: Long?, taskLimit: Long?): Long =
            if ((globalLimit ?: 0) > 0 || (taskLimit ?: 0) > 0) 0 else SPEED_FLOOR

        val RETRYABLE = setOf(408, 425, 429, 500, 502, 503, 504)
        private val HTTP_CODE = Regex("HTTP (\\d{3})")
    }
}
