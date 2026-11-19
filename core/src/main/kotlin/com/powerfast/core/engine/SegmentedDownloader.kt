package com.powerfast.core.engine

import com.powerfast.core.journal.Journal
import com.powerfast.core.journal.JournalState
import com.powerfast.core.storage.Storage
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import java.io.IOException
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

data class DownloadConfig(
    /** ADR-003 decision 4: default ceiling 4 per download. */
    val connections: Int = 4,
    /** S16 value: 1 MiB minimum segment. */
    val minSegmentSize: Long = 1L shl 20,
    val bufferSize: Int = 64 * 1024,
    /** ADR-004 decision 3: about every 2 s. */
    val checkpointIntervalMs: Long = 2_000,
    val speedFloorBytesPerSec: Long = 1_024,
    val speedFloorWindowMs: Long = 10_000,
    val maxRetriesPerSegment: Int = 20,
    val retryBackoffMs: Long = 300,
    val maxRetryAfterMs: Long = 30_000,
    val dynamicSplit: Boolean = true,
    val presize: Boolean = true,
)

enum class DownloadStatus { COMPLETE, PAUSED, FAILED }

enum class FailReason { NONE, RESOURCE_CHANGED, RANGE_NOT_SATISFIABLE, TOO_MANY_RETRIES, HTTP_ERROR, SIZE_UNKNOWN, STORAGE_ERROR }

data class DownloadResult(
    val status: DownloadStatus,
    val reason: FailReason,
    val totalSize: Long,
    val bytesReceived: Long,
    val resumedFromBytes: Long,
    val checkpoints: Int,
    val checkpointLatenciesMicros: List<Long>,
    val elapsedMs: Long,
    val retries: Long,
    val stallsDetected: Long,
    val segmentsAtEnd: Int,
    val message: String? = null,
) {
    fun checkpointP95Micros(): Long {
        if (checkpointLatenciesMicros.isEmpty()) return 0
        val s = checkpointLatenciesMicros.sorted()
        return s[((s.size - 1) * 95) / 100]
    }

    /** Fraction of wall time spent in checkpoints (S2 device pass: ≤ 5 %). */
    fun checkpointCostFraction(): Double =
        if (elapsedMs <= 0) 0.0 else checkpointLatenciesMicros.sum() / 1000.0 / elapsedMs
}

interface DownloadListener {
    fun onProgress(committedOrWritten: Long, total: Long) {}
    fun onCheckpoint(seq: Long, latencyMicros: Long) {}
    fun onEvent(message: String) {}
}

/**
 * R0 skeleton of the segmented HTTP engine (ADR-002, ADR-003, ADR-004).
 *
 * Rules carried from the spikes: write → fdatasync → journal commit (ADR-004 rule 1); If-Range on
 * every ranged request (rule 5); calls are cancelled by closing them, never by interrupting threads
 * that write files (SR-1); streaming probe (SR-5); minimum-speed watchdog (SR-3).
 *
 * [run] blocks until the download completes, fails or is paused with [pause].
 */
class SegmentedDownloader(
    private val taskId: String,
    private val url: String,
    private val transport: Transport,
    private val storage: Storage,
    private val journal: Journal,
    private val config: DownloadConfig = DownloadConfig(),
    private val listener: DownloadListener = object : DownloadListener {},
) {
    private val segLock = Any()
    private val checkpointLock = Any()
    private val segments = ArrayList<Segment>()
    private val nextIndex = AtomicInteger()
    private val activeCalls = java.util.concurrent.ConcurrentHashMap.newKeySet<TransportCall>()
    private val bytesReceived = AtomicLong()
    private val retries = AtomicLong()
    private val latencies = java.util.Collections.synchronizedList(ArrayList<Long>())
    private val failure = AtomicReference<Pair<FailReason, String>?>(null)
    private var seq = 0L
    private var totalSize = -1L
    private var validator: String? = null

    @Volatile private var paused = false

    @Volatile private var stopped = false

    /** Stops all transfers by closing their calls. Storage stays open (OT-6). */
    fun pause() {
        paused = true
        activeCalls.forEach { it.cancel() }
    }

    fun run(): DownloadResult {
        val t0 = System.nanoTime()
        var resumedFrom = 0L
        val existing = journal.load()
        if (existing != null && existing.url == url && existing.taskId == taskId) {
            if (existing.complete) {
                return result(DownloadStatus.COMPLETE, FailReason.NONE, t0, existing.totalSize, existing.totalSize, null)
            }
            totalSize = existing.totalSize
            validator = existing.validator
            seq = existing.seq
            synchronized(segLock) {
                existing.segments.forEachIndexed { i, r -> segments += Segment(i, r.start, r.end, r.committed) }
                nextIndex.set(segments.size)
            }
            resumedFrom = existing.committedBytes
            if (storage.length() < existing.segments.maxOf { it.committed }) {
                listener.onEvent("file shorter than journal; restarting from zero")
                synchronized(segLock) { segments.forEach { it.offset = it.start } }
                resumedFrom = 0
            }
            listener.onEvent("resume: $resumedFrom of $totalSize bytes committed")
        } else {
            val probe = try {
                Probe(transport).probe(url)
            } catch (e: IOException) {
                return result(DownloadStatus.FAILED, FailReason.HTTP_ERROR, t0, -1, 0, "probe failed: ${e.message}")
            }
            listener.onEvent("probe: ${probe.code} ${probe.protocol} size=${probe.totalSize} ranges=${probe.rangeSupported}")
            if (probe.code !in 200..299) {
                return result(DownloadStatus.FAILED, FailReason.HTTP_ERROR, t0, -1, 0, "probe HTTP ${probe.code}")
            }
            if (probe.totalSize <= 0) {
                return result(DownloadStatus.FAILED, FailReason.SIZE_UNKNOWN, t0, -1, 0, "size unknown (R0 skeleton needs a size)")
            }
            totalSize = probe.totalSize
            validator = if (probe.rangeSupported) probe.validator else null
            val plan = if (probe.rangeSupported) {
                SegmentPlanner.plan(totalSize, config.connections, config.minSegmentSize)
            } else {
                listOf(Segment(0, 0, totalSize, 0)) // range ignored: one stream from zero
            }
            synchronized(segLock) {
                segments += plan
                nextIndex.set(segments.size)
            }
            if (config.presize) storage.presize(totalSize)
            checkpoint(complete = false) // ADR-004 rule 9: the first journal write at task start
        }

        val watchdog = SpeedFloorWatchdog(config.speedFloorBytesPerSec, config.speedFloorWindowMs).start()
        val checkpointer = Thread({
            while (!stopped) {
                try {
                    Thread.sleep(config.checkpointIntervalMs)
                } catch (_: InterruptedException) {
                    return@Thread
                }
                if (!stopped) runCatching { checkpoint(complete = false) }
                    .onFailure { failure.compareAndSet(null, FailReason.STORAGE_ERROR to "checkpoint: ${it.message}"); pause() }
            }
        }, "pf-checkpoint-$taskId").apply { isDaemon = true }
        checkpointer.start()

        val rangeMode = validator != null || segments.size > 1 || (segments.firstOrNull()?.start ?: 0L) > 0L
        val workerCount = if (rangeMode) config.connections.coerceAtLeast(1) else 1
        val workers = List(workerCount) { n ->
            Thread({ workerLoop(watchdog, rangeMode) }, "pf-seg-$taskId-$n")
        }
        workers.forEach { it.start() }
        workers.forEach { it.join() }
        stopped = true
        watchdog.stop()

        val allDone = synchronized(segLock) { segments.all { it.done } }
        val fail = failure.get()
        return try {
            checkpoint(complete = allDone && fail == null)
            when {
                fail != null -> result(DownloadStatus.FAILED, fail.first, t0, totalSize, resumedFrom, fail.second, watchdog)
                allDone -> result(DownloadStatus.COMPLETE, FailReason.NONE, t0, totalSize, resumedFrom, null, watchdog)
                else -> result(DownloadStatus.PAUSED, FailReason.NONE, t0, totalSize, resumedFrom, null, watchdog)
            }
        } catch (e: IOException) {
            result(DownloadStatus.FAILED, FailReason.STORAGE_ERROR, t0, totalSize, resumedFrom, e.message, watchdog)
        }
    }

    private fun result(
        status: DownloadStatus,
        reason: FailReason,
        t0: Long,
        total: Long,
        resumedFrom: Long,
        msg: String?,
        watchdog: SpeedFloorWatchdog? = null,
    ) = DownloadResult(
        status = status,
        reason = reason,
        totalSize = total,
        bytesReceived = bytesReceived.get(),
        resumedFromBytes = resumedFrom,
        checkpoints = latencies.size,
        checkpointLatenciesMicros = synchronized(latencies) { latencies.toList() },
        elapsedMs = (System.nanoTime() - t0) / 1_000_000,
        retries = retries.get(),
        stallsDetected = watchdog?.stallsDetected?.get() ?: 0,
        segmentsAtEnd = synchronized(segLock) { segments.size },
        message = msg,
    )

    /**
     * write → fdatasync → journal. The offsets are copied BEFORE the sync, so every committed offset
     * covers only bytes whose write call had returned before the sync started.
     */
    private fun checkpoint(complete: Boolean) {
        synchronized(checkpointLock) {
            val records = synchronized(segLock) { segments.map { it.toRecord() } }
            val started = System.nanoTime()
            storage.sync()
            seq += 1
            journal.commit(JournalState(taskId, url, totalSize, validator, records, complete, seq))
            val micros = (System.nanoTime() - started) / 1_000
            latencies += micros
            listener.onCheckpoint(seq, micros)
            listener.onProgress(records.sumOf { it.committed - it.start }, totalSize)
        }
    }

    private fun claimSegment(): Segment? {
        synchronized(segLock) {
            val free = segments.firstOrNull { !it.assigned && !it.done }
            if (free != null) {
                free.assigned = true
                return free
            }
            if (!config.dynamicSplit) return null
            val victim = segments.filter { it.assigned && !it.done }.maxByOrNull { it.remaining } ?: return null
            val tail = SegmentPlanner.split(victim, nextIndex.get(), config.minSegmentSize) ?: return null
            nextIndex.incrementAndGet()
            tail.assigned = true
            segments += tail
            listener.onEvent("split: $victim -> new $tail")
            return tail
        }
    }

    private fun workerLoop(watchdog: SpeedFloorWatchdog, rangeMode: Boolean) {
        val buffer = ByteBuffer.allocate(config.bufferSize)
        while (!paused && failure.get() == null) {
            val seg = claimSegment() ?: return
            try {
                transferSegment(seg, buffer, watchdog, rangeMode)
            } finally {
                synchronized(segLock) { seg.assigned = false }
            }
        }
    }

    private fun transferSegment(seg: Segment, buffer: ByteBuffer, watchdog: SpeedFloorWatchdog, rangeMode: Boolean) {
        var attempts = 0
        while (!seg.done && !paused && failure.get() == null) {
            if (!rangeMode && seg.offset > seg.start) seg.offset = seg.start // no ranges: restart stream from zero
            val request = TransportRequest(
                url = url,
                rangeStart = if (rangeMode) seg.offset else null,
                rangeEndInclusive = if (rangeMode) seg.end - 1 else null,
                ifRange = validator,
                segmentIndex = seg.index,
            )
            val call = transport.newCall(request)
            activeCalls += call
            if (paused) call.cancel()
            val watch = watchdog.watch { call.cancel() }
            var retryAfterMs = 0L
            try {
                call.execute().use { r ->
                    when {
                        rangeMode && r.code == 206 -> {
                            val crStart = r.header("Content-Range")?.removePrefix("bytes ")?.substringBefore('-')?.trim()?.toLongOrNull()
                            if (crStart != seg.offset) throw IOException("Content-Range start $crStart != ${seg.offset}")
                        }
                        rangeMode && r.code == 200 -> {
                            // With If-Range a 200 means the resource changed (or the server ignores ranges): never mix versions (SR-13, S2 defect 6).
                            failure.compareAndSet(null, FailReason.RESOURCE_CHANGED to "200 to a ranged request with If-Range")
                            return
                        }
                        !rangeMode && r.code == 200 -> Unit
                        r.code == 416 -> {
                            failure.compareAndSet(null, FailReason.RANGE_NOT_SATISFIABLE to "416")
                            return
                        }
                        r.code == 429 || r.code == 503 -> {
                            retryAfterMs = (r.header("Retry-After")?.trim()?.toLongOrNull() ?: 1L) * 1000
                            throw IOException("HTTP ${r.code}")
                        }
                        else -> throw IOException("HTTP ${r.code}")
                    }
                    val body = r.body
                    while (!paused) {
                        val want = minOf(buffer.capacity().toLong(), seg.end - seg.offset).toInt()
                        if (want <= 0) break
                        val n = body.read(buffer.array(), 0, want)
                        if (n < 0) throw IOException("early end of stream at ${seg.offset} (segment end ${seg.end})")
                        (buffer as java.nio.Buffer).position(0).limit(n) // Buffer cast: Android < 31 lacks ByteBuffer covariant overloads
                        try {
                            storage.write(seg.offset, buffer)
                        } catch (e: IOException) {
                            failure.compareAndSet(null, FailReason.STORAGE_ERROR to "write: ${e.message}")
                            return
                        }
                        (buffer as java.nio.Buffer).clear()
                        seg.offset = minOf(seg.offset + n, seg.end)
                        watch.bytes.addAndGet(n.toLong())
                        bytesReceived.addAndGet(n.toLong())
                    }
                }
            } catch (e: IOException) {
                if (paused) return
                attempts++
                retries.incrementAndGet()
                listener.onEvent("segment ${seg.index} attempt $attempts failed: ${e.message}")
                if (attempts > config.maxRetriesPerSegment) {
                    failure.compareAndSet(null, FailReason.TOO_MANY_RETRIES to "segment ${seg.index}: ${e.message}")
                    return
                }
                sleepQuietly(if (retryAfterMs > 0) minOf(retryAfterMs, config.maxRetryAfterMs) else config.retryBackoffMs * attempts.coerceAtMost(10))
            } finally {
                watchdog.unwatch(watch)
                activeCalls -= call
            }
        }
    }

    private fun sleepQuietly(ms: Long) {
        val until = System.nanoTime() + ms * 1_000_000
        while (!paused && System.nanoTime() < until) {
            try {
                Thread.sleep(minOf(50L, ms))
            } catch (_: InterruptedException) {
                return
            }
        }
    }
}
