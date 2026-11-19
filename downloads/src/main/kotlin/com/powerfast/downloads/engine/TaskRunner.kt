package com.powerfast.downloads.engine

import com.powerfast.model.MAX_DOWNLOAD_CONNECTIONS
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
import com.powerfast.core.engine.HostLimits
import com.powerfast.core.engine.LengthChangeRule
import com.powerfast.core.engine.PortalWait
import com.powerfast.core.engine.SpaceRule
import com.powerfast.core.net.NamedProxy
import com.powerfast.core.net.ProxyChooser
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
import com.powerfast.downloads.storage.StagingStorage
import com.powerfast.downloads.storage.Publisher
import com.powerfast.model.DownloadState
import com.powerfast.model.FailureKind
import com.powerfast.model.NetworkRule
import com.powerfast.model.Settings
import com.powerfast.model.WaitReason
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
    enum class Stop(val rank: Int) { HOST_LOST(1), YIELD(1), SETTINGS(1), NETWORK(2), LOW_SPACE(2), WINDOW(2), USER_PAUSE(3), CANCEL(4), DELETE(5) }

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
        // Check again on this worker: a network callback may arrive between queue selection and start.
        rt.publisher.fatSizeError(t.destinationLabel, t.totalBytes)?.let { return fail(FailureKind.STORAGE_DENIED, it) }
        if (parkForNetwork(t, t.totalBytes)) return
        // Proxy manager (A-0246/A-0248), fail closed: an unknown named proxy or a bad spec never goes direct.
        val route = try {
            ProxyChooser.route(t.proxyName, settings.proxy, settings.proxies.map { NamedProxy(it.name, it.spec) })
        } catch (e: IllegalArgumentException) {
            return fail(FailureKind.PROXY_FAILED_CLOSED, e.message)
        }
        rt.events.info(taskId, "RUN", "url=${t.url} proxy=${t.proxyName ?: if (settings.proxy != null) "default" else "none"}")
        val base = try {
            OkHttpTransport(rt.http, route)
        } catch (e: ProxyUnsupportedException) {
            return fail(FailureKind.PROXY_FAILED_CLOSED, e.message)
        }
        val live = rt.live.begin(taskId, t.doneBytes, t.totalBytes)
        val taskLimiter = RateLimiter(t.speedLimit ?: 0)
        val transport: Transport = DecoratingTransport(base, rt.headersFor(t, t.url), listOf(taskLimiter, rt.globalLimiter)) {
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
                // API §2.1a: with a network portal signal (or no validated network) this is a captive portal → wait;
                // otherwise the link itself is a web page (row 2a, LOOKS_LIKE_WEB_PAGE) → the user must act.
                val net = rt.network.state
                if (net.captivePortal || !net.validated) return portalWait("probe: ${p.contentType}")
                return fail(FailureKind.CAPTIVE_PORTAL, "a web page (${p.contentType}) came back instead of the file; sign in to the network or open the link in a browser")
            }
            when {
                p.code in 200..299 -> Unit
                p.code in RETRYABLE -> return transient("HTTP ${p.code}", p.retryAfterMs, committedBefore, 0)
                p.code == 401 || p.code == 403 || p.code == 410 -> return failOrFailover(FailureKind.LINK_EXPIRED, "HTTP ${p.code}", p.code)
                else -> return failOrFailover(FailureKind.HTTP, "HTTP ${p.code}", p.code)
            }
            // A successful probe establishes the size before discovery ranges or payload transfer.
            rt.publisher.fatSizeError(t.destinationLabel, p.totalSize)?.let { return fail(FailureKind.STORAGE_DENIED, it) }
            if (parkForNetwork(t, p.totalSize.takeIf { it > 0 })) return
            // Universal Resource Discovery (D-105, architecture §8): identify the resource and let the engine selection decide.
            val dv = Discovery.run(transport, t.url, p) { c ->
                pauseHook = { c.cancel() }
                if (stopped) c.cancel()
            }
            if (stopped) return endStopped(null)
            if (dv != null) {
                rt.events.log(taskId, EventLog.Level.INFO, "DISCOVERY", dv.reportJson, maxLength = EventLog.MAX_REPORT)
                if (dv.htmlInsteadOfFile) {
                    val net = rt.network.state
                    if (net.captivePortal || !net.validated || t.probed) return portalWait("discovery: HTML instead of the file")
                    return fail(FailureKind.CAPTIVE_PORTAL, "a web page came back instead of the file (${dv.conflicts.firstOrNull() ?: "HTML"}); sign in or open the link in a browser")
                }
                // Refused (e.g. DRM, expired signed URL) or NotAvailable (e.g. a streaming manifest until R1b): never overridden.
                if (dv.blockReason != null) return fail(FailureKind.UNKNOWN, "not downloaded — ${dv.blockReason}")
            }
            val suggested = dv?.suggestedFileName?.let { com.powerfast.core.util.FileNames.sanitize(it) }?.takeIf { it.isNotBlank() }
            val name = if (t.nameFromUser) t.displayName else suggested ?: rt.resolveName(p.contentDisposition, p.finalUrl, t.url, p.contentType)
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
            // Free-space check before start (C-0278) → PAUSED with LOW_SPACE, resumed when space returns (API §2.2).
            val freeNow = rt.freeSpace()
            val remainingNow = StagingStorage.remaining(temp, total, t.doneBytes)
            if (SpaceRule.shouldPause(freeNow, settings.lowSpaceThresholdBytes, remainingNow)) {
                return lowSpace("needs ${(remainingNow ?: 0) shr 20} MiB, ${freeNow shr 20} MiB free")
            }
            t = rt.mutateRunning(taskId) { it.copy(state = DownloadState.RUNNING.name, startedAt = it.startedAt ?: System.currentTimeMillis()) }
                ?: return endStopped(null)
            val connections = HostLimits.connectionsFor(t.url, t.maxConnections, settings.hostRules.map { HostLimits.HostRule(it.pattern, it.maxConnections) })
            val config = DownloadConfig(
                blockSize = t.blockSize,
                connections = connections.coerceIn(1, MAX_DOWNLOAD_CONNECTIONS),
                checkpointIntervalMs = settings.checkpointSeconds * 1_000L,
                checkpointEveryBytes = 16L shl 20,
                speedFloorBytesPerSec = floorBytesPerSec,
                speedFloorWindowMs = 10_000,
                maxRetriesPerSegment = if (settings.maxRetries == null && settings.autoRetry) 6 else 0,
            )
            val listener = object : DownloadListener {
                override fun onProgress(committedOrWritten: Long, total: Long) {
                    rt.live.onCheckpoint(taskId, committedOrWritten)
                }
            }
            dir.mkdirs()
            portal.expectBinary = expectsBinary(t.displayName, t.mimeType)
            val result: DownloadResult = if (total != null && total > 0) {
                StagingStorage(temp) { reserved ->
                    if (reserved) rt.events.info(taskId, "SPACE_RESERVED", "reserved storage for the known-size transfer")
                    else rt.events.info(taskId, "SPARSE_FALLBACK", "filesystem cannot reserve blocks; free-space margin applies")
                }.use { storage ->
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
                return portalWait("transfer: HTML instead of the file")
            }
            when (result.status) {
                DownloadStatus.COMPLETE -> {
                    t = rt.mutateRunning(taskId) {
                        it.copy(dataComplete = true, totalBytes = result.totalSize, doneBytes = result.totalSize, sizeRechecks = 0, portalAttempts = 0)
                    } ?: return endStopped(temp)
                }
                DownloadStatus.PAUSED -> return transient(result.message ?: "transfer stopped", 0, committedBefore, live.session.get())
                DownloadStatus.FAILED -> return classify(result, committedBefore, live.session.get())
            }
        }

        // A journal can survive removal or truncation of the staging file. Check before hashing or publishing.
        if (!temp.isFile || t.totalBytes != temp.length()) {
            if (temp.exists() && !temp.delete()) return fail(FailureKind.UNKNOWN, "could not reset incomplete staging file")
            synchronized(rt.dbLock) {
                rt.dao.clearJournal(taskId)
                rt.mutateRunning(taskId) {
                    it.copy(dataComplete = false, probed = false, doneBytes = 0, hashState = if (it.expectedHash == null) "NONE" else "PENDING")
                }
            }
            return transient("staging file missing or length changed; starting again", 0, committedBefore, 0)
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
        val published = try {
            rt.publisher.publish(temp, t.displayName, t.mimeType, settings.fileExistsPolicy, t.destinationLabel)
        } catch (e: Publisher.PublishException) {
            if (e.kind == FailureKind.NO_SPACE) return lowSpace(e.message ?: "no space")
            return fail(e.kind, e.message)
        }
        rt.events.info(taskId, "COMPLETED", "${published.name} ${if (published.keptExisting) "(existing file kept)" else ""}")
        rt.dao.deleteSegments(taskId)
        rt.dao.deleteBlocks(taskId)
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
            FailReason.RESOURCE_CHANGED, FailReason.RANGE_NOT_SATISFIABLE -> lengthRecheck(msg, committedBefore, sessionBytes)
            FailReason.STORAGE_ERROR -> if (Publisher.isNoSpace(msg)) lowSpace(msg) else fail(FailureKind.UNKNOWN, msg)
            FailReason.SIZE_UNKNOWN -> {
                rt.mutateRunning(taskId) { it.copy(totalBytes = null, probed = true) }
                transient(msg, 0, committedBefore, sessionBytes)
            }
            FailReason.HTTP_ERROR -> {
                val code = HTTP_CODE.find(msg)?.groupValues?.get(1)?.toIntOrNull()
                when {
                    msg.startsWith("probe failed:") -> fail(FailureKind.PROXY_FAILED_CLOSED, msg)
                    code == 401 || code == 403 || code == 410 -> failOrFailover(FailureKind.LINK_EXPIRED, msg, code)
                    code != null && code !in RETRYABLE -> failOrFailover(FailureKind.HTTP, msg, code)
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
        val attempts = (if (progressed && settings.maxRetries == null) 0 else latest.retryCount) + 1
        val episode = (if (progressed) null else latest.retryEpisodeStartedAt) ?: now
        val exhausted = settings.maxRetries?.let { attempts > it } ?: policy.exhausted(attempts, episode, now)
        if (!settings.autoRetry || exhausted) {
            val reason = "$detail (gave up after $attempts attempts)"
            if (settings.maxRetries != null || !settings.autoRetry) return fail(FailureKind.NETWORK, reason)
            return failOrFailover(FailureKind.NETWORK, reason, null)
        }
        // A source that keeps failing hands over to a verified mirror (Directive §9.2) instead of waiting out the budget.
        if (attempts >= FAILOVER_AFTER_ATTEMPTS && rt.sources.failover(latest, detail, null) != null) {
            rt.mutateRunning(taskId) {
                it.copy(
                    state = DownloadState.QUEUED.name,
                    errorDetail = "switched to a mirror after: $detail",
                    retryCount = if (settings.maxRetries == null) 0 else attempts,
                    retryEpisodeStartedAt = if (settings.maxRetries == null) null else episode,
                )
            }
            return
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
            it.copy(state = DownloadState.FAILED.name, stateReason = kind.name, errorDetail = detail, nextRetryAt = null, waitReason = null)
        }
        rt.events.error(taskId, "FAILED", "${kind.name}: $detail")
        if (t != null) rt.notifier.failed(t, detail)
    }

    /** Before failing for a source problem, a verified mirror may take over (Directive §9.2, §4.2 `source`). */
    private fun failOrFailover(kind: FailureKind, detail: String, status: Int?) {
        if (stopped) return endStopped(null)
        val t = rt.dao.get(taskId) ?: return
        if (rt.sources.failover(t, detail, status) != null) {
            rt.mutateRunning(taskId) { it.copy(state = DownloadState.QUEUED.name, errorDetail = "switched to a mirror after: $detail", retryCount = 0, retryEpisodeStartedAt = null) }
            return
        }
        fail(kind, detail)
    }

    /**
     * X-6 / S2 defect 2: a length or total mismatch (or a 200 to If-Range) re-probes ONCE; same length and
     * validator → resume (a server inconsistency); anything else, or a second mismatch → SIZE_CHANGED.
     */
    private fun lengthRecheck(msg: String, committedBefore: Long, sessionBytes: Long) {
        if (stopped) return endStopped(null)
        val t = rt.dao.get(taskId) ?: return
        val p = try {
            Probe(rt.transportFor(t)).probe(t.url)
        } catch (e: Exception) {
            null
        }
        val d = LengthChangeRule.decide(t.totalBytes, t.validator, p?.code, p?.totalSize?.takeIf { it > 0 }, p?.validator, t.sizeRechecks >= 1)
        rt.events.warn(taskId, "SIZE_RECHECK", "$msg → ${d.name} (probe ${p?.code} size ${p?.totalSize})")
        when (d) {
            LengthChangeRule.Decision.RESUME -> {
                rt.mutateRunning(taskId) {
                    it.copy(state = DownloadState.RETRYING.name, sizeRechecks = it.sizeRechecks + 1, errorDetail = msg, nextRetryAt = System.currentTimeMillis() + 2_000)
                }
            }
            LengthChangeRule.Decision.FAIL_SIZE_CHANGED -> fail(FailureKind.SIZE_CHANGED, msg)
            LengthChangeRule.Decision.RETRY_PROBE_LATER -> transient(msg, 0, committedBefore, sessionBytes)
        }
    }

    /** Captive portal (API §2.1a row 2, X5): WAITING_NETWORK with reason CAPTIVE_PORTAL; no retry budget used. */
    private fun portalWait(detail: String) {
        if (stopped) return endStopped(null)
        val now = System.currentTimeMillis()
        val t = rt.mutateRunning(taskId) {
            val n = it.portalAttempts + 1
            it.copy(
                state = DownloadState.WAITING_NETWORK.name,
                waitReason = WaitReason.CAPTIVE_PORTAL.name,
                errorDetail = "sign-in page instead of the file ($detail); waiting for the network to be validated",
                portalEpoch = rt.network.validationEpoch,
                portalAttempts = n,
                portalRecheckAt = now + PortalWait.recheckDelayMs(n),
                nextRetryAt = null,
            )
        }
        rt.events.warn(taskId, "CAPTIVE_PORTAL", "$detail; attempts=${t?.portalAttempts}")
    }

    /** Low space (API §2.2): PAUSED with reason LOW_SPACE (not FAILED); the scheduler resumes it when space returns. */
    private fun lowSpace(detail: String) {
        if (stopped && stop.get() != Stop.LOW_SPACE) return endStopped(null)
        rt.mutate(taskId, { it.state in Scheduler.RUNNING_STATES }) {
            it.copy(state = DownloadState.PAUSED.name, waitReason = WaitReason.LOW_SPACE.name, errorDetail = detail, nextRetryAt = null)
        }
        rt.events.warn(taskId, "LOW_SPACE", detail)
    }

    private fun parkForNetwork(t: TaskEntity, knownSize: Long?): Boolean {
        val rules = rt.settingsNow()
        val network = rt.network.state
        val taskRule = com.powerfast.downloads.Mapping.enumOr(t.networkPolicy, NetworkRule.ANY)
        if (network.allowsDownload(rules.networkRule, taskRule, knownSize, rules.wifiAboveBytes)) return false
        rt.mutateRunning(taskId) { it.copy(state = rt.network.waitState(network).name, totalBytes = knownSize ?: it.totalBytes) }
        return true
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
            Stop.LOW_SPACE -> rt.mutateRunning(taskId) {
                it.copy(state = DownloadState.PAUSED.name, waitReason = WaitReason.LOW_SPACE.name, errorDetail = "free space below the threshold")
            }.also { rt.events.warn(taskId, "LOW_SPACE", "paused while running") }
            Stop.WINDOW -> rt.mutateRunning(taskId) { it.copy(state = DownloadState.SCHEDULED.name, waitReason = WaitReason.OUTSIDE_WINDOW.name) }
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
        const val FAILOVER_AFTER_ATTEMPTS = 3
        private val HTTP_CODE = Regex("HTTP (\\d{3})")
    }
}
