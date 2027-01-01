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
import com.powerfast.downloads.storage.Publisher
import com.powerfast.downloads.vault.PrivateFolder
import com.powerfast.downloads.vault.PrivateId
import com.powerfast.model.DownloadState
import com.powerfast.model.FailureKind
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

    /** Team-B options as they were when the task started (running downloads keep their values). */
    private val opts = rt.extras.now()
    private val record = rt.extras.task(taskId)

    /** N-006 trickle profile: one connection, no stall kills, progress saved after every small piece. */
    val trickle: Boolean = com.powerfast.core.r1ab.Trickle.active(opts.trickle.name, record.lastSpeed, record.trickle)

    /** Speed floor chosen at start; 0 when a speed limit is set (a throttled link must not look like a stall). */
    val floorBytesPerSec: Long = expectedFloor(settings.globalSpeedLimitBytesPerSecond, taskSpeedLimit)

    /** The floor this runner would choose for these limits (A-0078: the user's floor; 0 in trickle mode). */
    fun expectedFloor(globalLimit: Long?, taskLimit: Long?): Long =
        if (trickle || opts.unique.politeSpeed) 0 else floorFor(globalLimit, taskLimit, opts.speedFloorBytesPerSecond)

    private val startedAtMs = System.currentTimeMillis()
    @Volatile private var sessionBytes: () -> Long = { 0L }

    private val stopped: Boolean get() = stop.get() != null

    @Volatile private var tempRef: File? = null

    /** For "why is it slow" (R11). */
    @Volatile var usedConnections = 0
        private set
    @Volatile var refusals = 0
        private set
    @Volatile var bonded = false
    @Volatile private var extraConnections = 0
    @Volatile private var manyPaths = false
        private set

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
                noteSpeed()
                if (bonded) rt.unique.endLanes()
                rt.live.end(taskId)
                rt.notifier.cancelProgress(taskId)
                onDone(this)
            }
        }, "pf-task-$taskId").start()
    }

    private fun run() {
        var t = rt.dao.get(taskId) ?: return
        val private = PrivateId.isPrivate(t.publicId)
        // Killed between "file in the private folder" and "row removed": only the row is left to do.
        if (private && PrivateFolder.get(rt.context).files.has(t.publicId)) return finishPrivate(t)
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
        sessionBytes = { live.session.get() }
        val taskLimiter = RateLimiter(rt.effectiveTaskLimit(t) ?: 0)
        // R02 / X18: Wi-Fi and mobile data together when the user allowed it; otherwise just [base].
        val lanes = rt.unique.lanesFor(t, base, route, opts.unique)
        bonded = lanes?.mobile == true
        extraConnections = lanes?.extraConnections ?: 0
        manyPaths = lanes != null
        val transport: Transport = DecoratingTransport(lanes?.transport ?: base, rt.headersFor(t, t.url), listOf(taskLimiter, rt.globalLimiter, rt.unique.politeLimiter)) {
            live.session.addAndGet(it.toLong())
        }
        val committedBefore = t.doneBytes
        val temp = rt.publisher.tempFile(t.publicId)
        tempRef = temp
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
            // Universal Resource Discovery (D-105, architecture §8): identify the resource and let the engine selection decide.
            val inspection = Discovery.inspect(transport, t.url, p) { c ->
                pauseHook = { c.cancel() }
                if (stopped) c.cancel()
            }
            if (stopped) return endStopped(null)
            val dv = inspection.verdict
            // The identification is kept for the details screen (cache + durable event-log record), also without a verdict.
            Discovery.cache[taskId] = inspection.identification
            rt.events.log(taskId, EventLog.Level.INFO, Discovery.EVENT_CODE, Discovery.encode(inspection.identification), maxLength = 4096)
            if (dv == null) rt.events.warn(taskId, "DISCOVERY_FAILED", inspection.error)
            if (dv != null) {
                rt.events.log(taskId, EventLog.Level.INFO, "DISCOVERY", dv.reportJson, maxLength = EventLog.MAX_REPORT)
                dv.warning?.let { rt.events.warn(taskId, "DISCOVERY_WARNING", it) }
                if (dv.htmlInsteadOfFile) {
                    val net = rt.network.state
                    if (net.captivePortal || !net.validated || t.probed) return portalWait("discovery: HTML instead of the file")
                    return fail(FailureKind.CAPTIVE_PORTAL, "a web page came back instead of the file (${dv.conflicts.firstOrNull() ?: "HTML"}); sign in or open the link in a browser")
                }
                // Refused only (DRM / protection, authorization, expired signed URL): never overridden, never circumvented.
                if (dv.blockReason != null) return fail(Discovery.failureKind(dv), "not downloaded — ${dv.blockReason}")
                // HLS / DASH: the stream engine downloads it after the user picks a quality; the details screen offers the picker.
                // (The add sheet routes manifests to the picker before a task exists; this covers imports and other adds.)
                if (dv.streamManifest) return fail(FailureKind.UNSUPPORTED_RESOURCE, Discovery.STREAM_DETAIL)
                // Everything else — Unknown types and resources without a dedicated adapter included — is a plain file.
            }
            val suggested = dv?.suggestedFileName?.let { com.powerfast.core.util.FileNames.sanitize(it) }?.takeIf { it.isNotBlank() }
            val name = if (t.nameFromUser) t.displayName else suggested?.let { rt.pretty(it) } ?: rt.resolveName(p.contentDisposition, p.finalUrl, t.url, p.contentType)
            val size = p.totalSize.takeIf { it > 0 }
            com.powerfast.downloads.unique.UniqueRuntime.tagOf(p.headers)?.let { tag -> rt.extras.putTask(taskId) { it.copy(syncTag = tag) } }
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
            // A-0129 / A-0223: size rules on mobile data (the size is known only after the probe).
            val netNow = rt.network.state
            val onMobile = netNow.connected && !netNow.wifi && !netNow.unmetered
            when (com.powerfast.core.r1ab.MobileSizeRule.decide(total, onMobile, opts.maxSizeOnMobileBytes, opts.wifiAboveBytes)) {
                com.powerfast.core.r1ab.MobileSizeRule.Decision.REFUSE ->
                    return fail(FailureKind.UNKNOWN, "not downloaded on mobile data: ${(total ?: 0) shr 20} MiB is above the limit of ${opts.maxSizeOnMobileBytes shr 20} MiB; retry on Wi-Fi or raise the limit")
                com.powerfast.core.r1ab.MobileSizeRule.Decision.WAIT_FOR_WIFI -> if (t.networkPolicy == com.powerfast.model.NetworkRule.ANY.name) {
                    rt.events.info(taskId, "WAIT_WIFI_SIZE", "${(total ?: 0) shr 20} MiB is above ${opts.wifiAboveBytes shr 20} MiB")
                    rt.mutateRunning(taskId) { it.copy(state = DownloadState.QUEUED.name, networkPolicy = com.powerfast.model.NetworkRule.WIFI_ONLY.name) }
                    return
                }
                com.powerfast.core.r1ab.MobileSizeRule.Decision.START -> Unit
            }
            // A-0091: FAT32 cannot hold 4 GiB; refused before the first byte, nothing is left behind.
            if (t.doneBytes == 0L && com.powerfast.core.r1ab.Fat32.refuses(total, rt.workingFsType())) {
                temp.delete()
                return fail(FailureKind.UNKNOWN, "this storage is FAT32 and cannot hold a file of 4 GB or more; use the internal storage or format the card as exFAT")
            }
            // Free-space check before start (C-0278) → PAUSED with LOW_SPACE, resumed when space returns (API §2.2).
            val freeNow = rt.freeSpace()
            val remainingNow = if (total != null && total > 0) total - t.doneBytes else null
            if (SpaceRule.shouldPause(freeNow, settings.lowSpaceThresholdBytes, remainingNow)) {
                return lowSpace("needs ${(remainingNow ?: 0) shr 20} MiB, ${freeNow shr 20} MiB free")
            }
            t = rt.mutateRunning(taskId) { it.copy(state = DownloadState.RUNNING.name, startedAt = it.startedAt ?: System.currentTimeMillis()) }
                ?: return endStopped(null)
            val allowed = HostLimits.connectionsFor(t.url, t.maxConnections, settings.hostRules.map { HostLimits.HostRule(it.pattern, it.maxConnections) })
            // R04 / R05: what this site accepted and what was fastest last time; the second path gets connections of its own.
            val connections = rt.unique.connectionsFor(t.url, allowed, opts.unique) + extraConnections
            if (trickle && !record.trickle) {
                rt.extras.putTask(taskId) { it.copy(trickle = true) }
                rt.events.info(taskId, "TRICKLE", "slow link (${record.lastSpeed} B/s): one connection, small checkpoints")
            }
            val config = DownloadConfig(
                blockSize = t.blockSize,
                connections = if (trickle) 1 else connections.coerceIn(1, 16),
                // A-0050: the user's checkpoint interval; trickle saves after every small piece.
                checkpointIntervalMs = if (trickle) com.powerfast.core.r1ab.Trickle.CHECKPOINT_MS else opts.checkpointSeconds.coerceIn(1, 30) * 1000L,
                checkpointEveryBytes = if (trickle) com.powerfast.core.r1ab.Trickle.CHECKPOINT_BYTES else 16L shl 20,
                speedFloorBytesPerSec = floorBytesPerSec,
                speedFloorWindowMs = opts.speedFloorWindowSeconds.coerceIn(3, 120) * 1000L,
                // A-0065: with an exact retry count every failure is counted at task level.
                maxRetriesPerSegment = if (trickle) com.powerfast.core.r1ab.Trickle.SEGMENT_RETRIES else if (opts.maxRetries >= 0) 1 else 6,
                // A-0016: SMART = dynamic splitting, CLASSIC = fixed equal parts.
                dynamicSplit = opts.splitMode == com.powerfast.model.SplitMode.SMART && !trickle,
                // R06: never on a metered network, and not when a limit (not the connection) decides the speed.
                hedgeTail = opts.unique.hedgeTail && !trickle && netNow.unmetered && floorBytesPerSec > 0,
                shrinkOnRefusal = opts.unique.learnSites && !trickle,
                edgesFirst = opts.unique.edgesFirst && !trickle,
            )
            // A-0085: reserve the whole file first; where the file system cannot, fall back to a free-space check with a margin.
            if (opts.preallocate && total != null && total > 0 && t.doneBytes == 0L) {
                dir.mkdirs()
                when (com.powerfast.downloads.r1ab.Prealloc.reserve(temp, total)) {
                    com.powerfast.downloads.r1ab.Prealloc.Result.RESERVED -> rt.events.info(taskId, "PREALLOCATED", "${total shr 20} MiB")
                    com.powerfast.downloads.r1ab.Prealloc.Result.NO_SPACE -> {
                        temp.delete()
                        return lowSpace("cannot reserve ${total shr 20} MiB")
                    }
                    com.powerfast.downloads.r1ab.Prealloc.Result.UNSUPPORTED -> {
                        rt.events.info(taskId, "PREALLOC_FALLBACK", "not supported here; free-space check with a margin")
                        if (freeNow in 0 until total + SPACE_MARGIN) return lowSpace("needs ${total shr 20} MiB plus a margin, ${freeNow shr 20} MiB free")
                    }
                }
            }
            val listener = object : DownloadListener {
                override fun onProgress(committedOrWritten: Long, total: Long) {
                    rt.live.onCheckpoint(taskId, committedOrWritten)
                }

                override fun onRefused(code: Int, activeConnections: Int) {
                    refusals++
                    if (opts.unique.learnSites) rt.unique.refused(t.url, activeConnections)
                    rt.events.warn(taskId, "SITE_LIMIT", "HTTP $code with $activeConnections connections")
                }
            }
            dir.mkdirs()
            usedConnections = config.connections
            val transferStarted = System.currentTimeMillis()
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
            if (opts.unique.learnSites && !manyPaths && refusals == 0 && floorBytesPerSec > 0 && result.totalSize > 0) {
                rt.unique.measured(t.url, config.connections, result.bytesReceived, System.currentTimeMillis() - transferStarted)
            }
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

        // 3b. A-0094: hash of every finished file when the option is on (kept with the download, shown in details).
        val autoName = opts.autoHash
        val autoAlg = autoName?.let { com.powerfast.downloads.r1ab.OptionsCodec.javaAlgorithm(it) }
        if (autoName != null && autoAlg != null && temp.isFile && !rt.extras.task(taskId).hashes.containsKey(autoName)) {
            rt.mutateRunning(taskId) { it.copy(state = DownloadState.VERIFYING.name) } ?: return endStopped(temp)
            val hex = try {
                Checksums.digest(temp, autoAlg) { stopped }
            } catch (e: IOException) {
                rt.events.warn(taskId, "HASH_FAILED", e.message)
                ""
            } ?: return endStopped(temp)
            if (hex.isNotEmpty()) rt.extras.putTask(taskId) { it.copy(hashes = it.hashes + (autoName to hex)) }
        }
        if (stopped) return endStopped(temp)

        // 4. Publish to Download/PowerFast.
        if (!temp.isFile) {
            rt.dao.clearJournal(taskId)
            rt.mutateRunning(taskId) { it.copy(dataComplete = false, probed = false, doneBytes = 0) }
            return transient("partial file missing; starting again", 0, committedBefore, 0)
        }
        if (private) {
            try {
                PrivateFolder.get(rt.context).files.moveIn(t.publicId, temp, t.displayName, rt.publisher.mimeFor(t.displayName, t.mimeType))
            } catch (e: IOException) {
                if (Publisher.isNoSpace(e.message)) return lowSpace("no space for the private folder")
                return fail(FailureKind.STORAGE_DENIED, e.message)
            }
            return finishPrivate(t)
        }
        // B-0069 / B-0551: the download's own folder, else the type folder, else the default folder.
        val publishSub = com.powerfast.core.r1ab.FolderNames.resolve(
            // D-118: cataloguing by type is Team C's (StorageRouter); team B's catalogByType is migrated into it.
            rt.extras.task(taskId).folder, opts.defaultFolder, false, t.displayName, rt.publisher.mimeFor(t.displayName, t.mimeType),
        )
        val published = try {
            // Integration R1: team B's folder (B-0069 / B-0551) when it is set, else Team C's router (FR-242…FR-244);
            // the temp file is deleted only after the COMPLETED write (audit ENGINE-6).
            rt.publisher.publish(temp, t.displayName, t.mimeType, settings.fileExistsPolicy, publishSub, taskId, keepSource = true)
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
                destinationLabel = Publisher.labelFor(publishSub),
                displayName = published.name,
                completedAt = System.currentTimeMillis(),
                retryCount = 0,
                retryEpisodeStartedAt = null,
                nextRetryAt = null,
            )
        }
        temp.delete() // only now that the task row says COMPLETED (audit ENGINE-6)
        if (done != null) {
            rt.notifier.completed(done, published.uri, rt.publisher.mimeFor(published.name, done.mimeType))
            // B-0640 / B-0653: the completion action runs once, here, and never on failure.
            val rec = rt.extras.task(taskId)
            val action = rec.onComplete?.let { c -> com.powerfast.model.CompletionAction.entries.firstOrNull { it.name == c } } ?: opts.onComplete
            val queueEmpty = rt.dao.inStates(Scheduler.WORK_STATES).none { it.id != taskId }
            if (action == com.powerfast.model.CompletionAction.REMOVE_FROM_LIST) {
                synchronized(rt.dbLock) {
                    rt.dao.deleteSegments(taskId)
                    rt.dao.delete(taskId)
                }
                rt.extras.removeTask(taskId)
            }
            rt.extras.emitCompletion(
                com.powerfast.model.CompletionEvent(taskId, published.name, rt.publisher.mimeFor(published.name, done.mimeType), published.uri, action, queueEmpty),
            )
        }
    }

    /** The file is in the private folder; the list, the log and the notification keep nothing of it. */
    private fun finishPrivate(t: TaskEntity) {
        rt.notifier.completedPrivate(t)
        synchronized(rt.dbLock) {
            rt.dao.deleteSegments(taskId)
            rt.dao.deleteBlocks(taskId)
            rt.dao.delete(taskId)
        }
        rt.extras.removeTask(taskId)
        rt.memorySecrets.remove(taskId)
        rt.overrides.remove(taskId)
        Discovery.cache.remove(taskId)
        rt.events.forget(taskId)
        PrivateFolder.get(rt.context).changed()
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
    private fun transient(rawDetail: String, retryAfterMs: Long, committedBefore: Long, sessionBytes: Long) {
        if (stopped) return endStopped(null)
        // Exception texts can quote a URL with its token: the row, the UI and notifications get the redacted form.
        val detail = explainTls(com.powerfast.core.util.Redactor.redact(rawDetail))
        if (!rt.network.state.connected) {
            rt.mutateRunning(taskId) { it.copy(state = DownloadState.WAITING_NETWORK.name, errorDetail = detail) }
            return
        }
        val now = System.currentTimeMillis()
        val policy = RetryPolicy(budgetMs = settings.retryBudgetMinutes.coerceAtLeast(1) * 60_000L)
        val latest = rt.dao.get(taskId) ?: return
        // Audit ENGINE-12: without ranges every run starts from zero, so bytes received are never progress; counting
        // them reset the episode on every run and a link that always drops never failed (endless re-downloads).
        val progressed = latest.resumable && latest.doneBytes > committedBefore
        val attempts = (if (progressed) 0 else latest.retryCount) + 1
        val episode = (if (progressed) null else latest.retryEpisodeStartedAt) ?: now
        // A-0065: an exact retry count, when set, replaces the time budget (0 = no retries).
        val spent = if (opts.maxRetries >= 0) com.powerfast.core.r1ab.RetryCount.exhausted(opts.maxRetries, attempts) else policy.exhausted(attempts, episode, now)
        if (!settings.autoRetry || spent) {
            return failOrFailover(FailureKind.NETWORK, "$detail (gave up after $attempts attempts)", null)
        }
        // A source that keeps failing hands over to a verified mirror (Directive §9.2) instead of waiting out the budget.
        if (attempts >= FAILOVER_AFTER_ATTEMPTS && rt.sources.failover(latest, detail, null) != null) {
            rt.mutateRunning(taskId) { it.copy(state = DownloadState.QUEUED.name, errorDetail = "switched to a mirror after: $detail", retryCount = 0, retryEpisodeStartedAt = null) }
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

    /** N-006: remembers the average speed of this run so AUTO trickle can switch on for the next one. */
    private fun noteSpeed() {
        try {
            val speed = com.powerfast.core.r1ab.Trickle.measured(sessionBytes(), System.currentTimeMillis() - startedAtMs) ?: return
            if (rt.dao.get(taskId) != null) rt.extras.putTask(taskId) { it.copy(lastSpeed = speed) }
        } catch (e: Exception) {
            // a measurement only
        }
    }

    private fun fail(kind: FailureKind, rawDetail: String?) {
        if (stopped) return endStopped(null)
        val detail = rawDetail?.let { com.powerfast.core.util.Redactor.redact(it) }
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

    private fun endStopped(temp: File?) {
        when (stop.get()) {
            Stop.CANCEL, Stop.DELETE -> {
                // Audit ENGINE-8: after a delete the row is gone, so the partial file is found through [tempRef].
                (temp ?: tempRef ?: rt.dao.get(taskId)?.let { rt.publisher.tempFile(it.publicId) })?.delete()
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

        /** A-0261: a failed TLS handshake gets a plain explanation (old servers that offer only TLS 1.0/1.1 are refused). */
        fun explainTls(detail: String): String {
            val d = detail.lowercase()
            val tls = d.contains("handshake") || d.contains("protocol_version") || d.contains("sslprotocolexception") || d.contains("unsupported protocol")
            return if (tls && !d.contains("tls 1.2")) "$detail — the secure connection was refused: this app needs TLS 1.2 or newer (see Advanced settings > Minimum TLS version)" else detail
        }

        fun floorFor(globalLimit: Long?, taskLimit: Long?, floor: Long = SPEED_FLOOR): Long =
            if ((globalLimit ?: 0) > 0 || (taskLimit ?: 0) > 0) 0 else floor.coerceAtLeast(0)

        val RETRYABLE = setOf(408, 425, 429, 500, 502, 503, 504)
        const val FAILOVER_AFTER_ATTEMPTS = 3
        private val HTTP_CODE = Regex("HTTP (\\d{3})")
    }
}
