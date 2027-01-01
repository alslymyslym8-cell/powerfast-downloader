package com.powerfast.core.engine

import com.powerfast.core.journal.BlockHash
import com.powerfast.core.journal.Journal
import com.powerfast.core.journal.JournalState
import com.powerfast.core.journal.SegmentRecord
import com.powerfast.core.storage.Storage
import com.powerfast.core.transport.ProxyAuthException
import com.powerfast.core.transport.ProxyUnsupportedException
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import java.io.IOException
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import java.util.zip.CRC32

data class DownloadConfig(
    /** ADR-003 decision 4: default ceiling 4 per download. */
    val connections: Int = 4,
    /** S16 value: 1 MiB minimum segment. */
    val minSegmentSize: Long = 1L shl 20,
    val bufferSize: Int = 64 * 1024,
    /** ADR-004 decision 3: about every 2 s. */
    val checkpointIntervalMs: Long = 2_000,
    /**
     * Also checkpoint after this many bytes were written since the last checkpoint, whichever comes first
     * ([CheckpointTrigger]). 0 or less = time only. Default 16 MiB (S2 finding on the first device run).
     */
    val checkpointEveryBytes: Long = 16L shl 20,
    val speedFloorBytesPerSec: Long = 1_024,
    val speedFloorWindowMs: Long = 10_000,
    /** Failed attempts in a row without real progress, per segment (and for the probe) before the task fails. */
    val maxRetriesPerSegment: Int = 20,
    /** An attempt that moved its segment forward by at least this many bytes resets the retry count (ADR-003 decision 3). */
    val retryResetProgressBytes: Long = 256L * 1024,
    val retryBackoffMs: Long = 300,
    val maxRetryAfterMs: Long = 30_000,
    val dynamicSplit: Boolean = true,
    val presize: Boolean = true,
    /** Block ledger (N-004): block size in bytes; 0 = off. Used only if the journal stores blocks. */
    val blockSize: Long = 0,
    /** Ledger blocks of the last N ticks are re-read and compared on resume (Database_Design §4.4). */
    val ledgerRecheckTicks: Int = 2,
    /** At most this many blocks are hashed per checkpoint (bounds the read-back after an upgrade). */
    val maxLedgerBlocksPerTick: Int = 64,
    /**
     * R06: when nothing is left to split, an idle connection fetches the slowest remaining piece a second time and the
     * first copy to finish wins. Costs at most one small piece of extra data. Off by default (mobile data).
     */
    val hedgeTail: Boolean = false,
    /** A piece gets a backup only if it has run this long and still needs at least this long. */
    val hedgeAfterMs: Long = 1_500,
    val hedgeMaxBytes: Long = 4L shl 20,
    /** R04: a 429 or 503 while several connections are open closes one of them instead of retrying with all. */
    val shrinkOnRefusal: Boolean = false,
    /** R28: the end of the file right after its beginning. */
    val edgesFirst: Boolean = false,
)

enum class DownloadStatus { COMPLETE, PAUSED, FAILED }

/** `Content-Range: bytes start-end/total` of a 206; [total] is -1 for `*`. */
internal data class ContentRange(val start: Long, val endInclusive: Long, val total: Long) {
    companion object {
        fun parse(value: String?): ContentRange? {
            val v = value?.trim() ?: return null
            if (!v.startsWith("bytes ")) return null
            val spec = v.removePrefix("bytes ").trim()
            val range = spec.substringBefore('/')
            val start = range.substringBefore('-', "").trim().toLongOrNull() ?: return null
            val end = range.substringAfter('-', "").trim().toLongOrNull() ?: return null
            val total = spec.substringAfter('/', "").trim().let { if (it == "*") -1L else it.toLongOrNull() ?: return null }
            if (start < 0 || end < start || (total >= 0 && end >= total)) return null
            return ContentRange(start, end, total)
        }
    }
}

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
    /** Per checkpoint: time in fdatasync + journal commit only (the tail-CRC read-back excluded), µs. */
    val checkpointSyncCommitMicros: List<Long> = emptyList(),
    /** Periodic checkpoints by cause (the start and final checkpoints are in neither). */
    val checkpointsByTime: Int = 0,
    val checkpointsByBytes: Int = 0,
) {
    /** Fraction of wall time spent in whole checkpoints, tail-CRC read-back included. */
    fun checkpointCostFractionInclCrc(): Double =
        if (elapsedMs <= 0) 0.0 else checkpointLatenciesMicros.sum() / 1000.0 / elapsedMs

    /** S2 measure: time in fdatasync + journal commit ÷ wall time (device pass: ≤ 5 %). */
    fun checkpointCostFraction(): Double =
        if (elapsedMs <= 0) 0.0 else checkpointSyncCommitMicros.sum() / 1000.0 / elapsedMs

    /** p95 of fdatasync + journal commit, µs. */
    fun checkpointP95Micros(): Long = p95(checkpointSyncCommitMicros)

    /** p95 of the whole checkpoint (incl. the tail-CRC read-back), µs. */
    fun checkpointP95MicrosInclCrc(): Long = p95(checkpointLatenciesMicros)

    private fun p95(v: List<Long>): Long {
        if (v.isEmpty()) return 0
        val s = v.sorted()
        return s[((s.size - 1) * 95) / 100]
    }
}

/** Why a checkpoint ran: the first one at task start, a periodic one (time or bytes), or the final one. */
enum class CheckpointCause { START, TIME, BYTES, FINAL }

/** Timing of one checkpoint, µs. [syncMicros] + [commitMicros] is the S2 checkpoint cost. */
data class CheckpointTiming(
    val seq: Long,
    val cause: CheckpointCause,
    val syncMicros: Long,
    val tailCrcMicros: Long,
    val commitMicros: Long,
    val totalMicros: Long,
    val committedBytes: Long,
) {
    val syncCommitMicros: Long get() = syncMicros + commitMicros
}

interface DownloadListener {
    fun onProgress(committedOrWritten: Long, total: Long) {}
    fun onCheckpoint(seq: Long, latencyMicros: Long) {}
    /** Called after [onCheckpoint] with the split of the same checkpoint. */
    fun onCheckpointTiming(timing: CheckpointTiming) {}
    fun onEvent(message: String) {}
    /** R04: the server answered 429 or 503 while [activeConnections] were open. */
    fun onRefused(code: Int, activeConnections: Int) {}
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
    /** Workers that still take segments; guarded by [segLock]. */
    private var aliveWorkers = 0
    private val hedgeWins = AtomicInteger()
    private val hedgesStarted = AtomicInteger()

    /** R06 diagnostics: backup connections started, and how many of them finished first. */
    val hedges: Int get() = hedgesStarted.get()
    val hedgesWon: Int get() = hedgeWins.get()
    private val retries = AtomicLong()
    private val latencies = java.util.Collections.synchronizedList(ArrayList<Long>())
    private val syncCommitLatencies = java.util.Collections.synchronizedList(ArrayList<Long>())
    private val byTime = AtomicInteger()
    private val byBytes = AtomicInteger()
    private val trigger = CheckpointTrigger(config.checkpointIntervalMs.coerceAtLeast(1), config.checkpointEveryBytes)
    private val failure = AtomicReference<Pair<FailReason, String>?>(null)
    private var seq = 0L
    private var totalSize = -1L
    private var validator: String? = null
    private var rangeMode = false

    /** Buffer for the tail CRC of the resume check; used only under [checkpointLock] or before workers start. */
    private val tailBuf = ByteBuffer.allocate(SegmentRecord.TAIL_CHECK_BYTES.toInt())

    @Volatile private var tailCheckSupported = true

    @Volatile private var paused = false

    private val ledgerOn = config.blockSize > 0 && journal.supportsBlocks
    /** Block indices already in the ledger; used only under [checkpointLock] or before workers start. */
    private val ledgered = HashSet<Long>()
    @Volatile var ledgerMismatches = 0
        private set

    /** Stops all transfers by closing their calls. Storage stays open (OT-6). */
    fun pause() {
        paused = true
        activeCalls.forEach { it.cancel() }
    }

    fun run(): DownloadResult {
        val t0 = System.nanoTime()
        var resumedFrom = 0L
        val existing = journal.load()
        // Audit ENGINE-11: a journal whose segments do not end at its total size (the size row changed after a re-probe)
        // cannot be resumed: it would complete a file of the wrong length. Such a journal starts the task afresh.
        val usable = existing != null && existing.url == url && existing.taskId == taskId &&
            (existing.complete || (existing.totalSize > 0 && existing.segments.isNotEmpty() && existing.segments.maxOf { it.end } == existing.totalSize))
        if (existing != null && usable) {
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
            rangeMode = computeRangeMode()
            if (!rangeMode) {
                listener.onEvent("no ranges or no strong validator: restarting the single stream from zero")
                synchronized(segLock) { segments.forEach { it.offset = it.start } }
            } else if (storage.length() < existing.segments.maxOf { it.committed }) {
                listener.onEvent("file shorter than journal; restarting from zero")
                synchronized(segLock) { segments.forEach { it.offset = it.start } }
            } else {
                verifyCommittedTails(existing.segments)
                if (ledgerOn) verifyLedger()
            }
            resumedFrom = synchronized(segLock) { segments.sumOf { it.offset - it.start } }
            listener.onEvent("resume: $resumedFrom of $totalSize bytes committed")
        } else {
            // Finding IR-10 #9: continue the sequence of an old journal for this task so the new state wins in load().
            seq = existing?.seq ?: 0L
            val probe = when (val p = probeWithRetry()) {
                is ProbeOutcome.Ok -> p.result
                is ProbeOutcome.Stop -> return result(p.status, p.reason, t0, -1, 0, p.message)
            }
            listener.onEvent("probe: ${probe.code} ${probe.protocol} size=${probe.totalSize} ranges=${probe.rangeSupported}")
            if (probe.totalSize <= 0) {
                return result(DownloadStatus.FAILED, FailReason.SIZE_UNKNOWN, t0, -1, 0, "size unknown (R0 skeleton needs a size)")
            }
            totalSize = probe.totalSize
            // ADR-004 rule 5: ranges without a strong validator could mix two versions of a changed resource.
            // Until verified resume (N-003, R1a) exists, such files use one stream from zero and are never resumed.
            val useRanges = probe.rangeSupported && probe.validator != null
            if (probe.rangeSupported && !useRanges) listener.onEvent("ranges supported but no strong validator: one stream, no resume")
            validator = if (useRanges) probe.validator else null
            val plan = if (useRanges) {
                if (config.edgesFirst) SegmentPlanner.planEdgesFirst(totalSize, config.connections, config.minSegmentSize)
                else SegmentPlanner.plan(totalSize, config.connections, config.minSegmentSize)
            } else {
                listOf(Segment(0, 0, totalSize, 0)) // one stream from zero
            }
            synchronized(segLock) {
                segments += plan
                nextIndex.set(segments.size)
            }
            rangeMode = computeRangeMode()
            if (ledgerOn) journal.clearBlocks()
            // Audit ENGINE-10: a partial file left from an earlier, longer attempt would keep trailing bytes; cut it first.
            if (storage.length() > totalSize) storage.truncate(totalSize)
            if (config.presize) storage.presize(totalSize)
            checkpoint(complete = false, CheckpointCause.START) // ADR-004 rule 9: the first journal write at task start
        }

        val watchdog = SpeedFloorWatchdog(config.speedFloorBytesPerSec, config.speedFloorWindowMs).start()
        // Every N ms OR every M bytes, whichever first (CheckpointTrigger). Stopped through the trigger and joined
        // before the final commit (IR-10 #5). Never interrupted: it syncs the shared file channel, and an interrupt
        // during FileChannel I/O would close the channel (SR-1).
        trigger.restart()
        val checkpointer = Thread({
            while (true) {
                val reason = trigger.awaitDue() ?: break
                val cause = if (reason == CheckpointTrigger.Reason.BYTES) CheckpointCause.BYTES else CheckpointCause.TIME
                runCatching { checkpoint(complete = false, cause) }
                    .onFailure { failure.compareAndSet(null, FailReason.STORAGE_ERROR to "checkpoint: ${it.message}"); pause() }
            }
        }, "pf-checkpoint-$taskId").apply { isDaemon = true }
        checkpointer.start()

        val workerCount = if (rangeMode) config.connections.coerceAtLeast(1) else 1
        synchronized(segLock) { aliveWorkers = workerCount }
        val workers = List(workerCount) { n ->
            Thread({ workerLoop(watchdog, rangeMode) }, "pf-seg-$taskId-$n")
        }
        workers.forEach { it.start() }
        workers.forEach { it.join() }
        trigger.stop()
        checkpointer.join()
        watchdog.stop()

        val allDone = synchronized(segLock) { segments.all { it.done } }
        val fail = failure.get()
        return try {
            checkpoint(complete = allDone && fail == null, CheckpointCause.FINAL)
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
        checkpointSyncCommitMicros = synchronized(syncCommitLatencies) { syncCommitLatencies.toList() },
        checkpointsByTime = byTime.get(),
        checkpointsByBytes = byBytes.get(),
    )

    /**
     * write → fdatasync → journal. The offsets are copied BEFORE the sync, so every committed offset
     * covers only bytes whose write call had returned before the sync started.
     */
    private fun checkpoint(complete: Boolean, cause: CheckpointCause) {
        synchronized(checkpointLock) {
            val copied = synchronized(segLock) { segments.map { it.toRecord() } }
            val started = System.nanoTime()
            storage.sync()
            val synced = System.nanoTime()
            // The CRC covers only bytes below the copied offsets, which were written before the sync began.
            val records = if (rangeMode) copied.map { withTailCrc(it) } else copied
            val blocks = if (ledgerOn && rangeMode && tailCheckSupported) newLedgerBlocks(records, seq + 1) else emptyList()
            val crcDone = System.nanoTime()
            seq += 1
            val state = JournalState(taskId, url, totalSize, validator, records, complete, seq)
            if (ledgerOn) journal.commit(state, blocks) else journal.commit(state)
            blocks.forEach { ledgered += it.index }
            val ended = System.nanoTime()
            val micros = (ended - started) / 1_000
            val syncMicros = (synced - started) / 1_000
            val commitMicros = (ended - crcDone) / 1_000
            latencies += micros
            syncCommitLatencies += syncMicros + commitMicros
            when (cause) {
                CheckpointCause.TIME -> byTime.incrementAndGet()
                CheckpointCause.BYTES -> byBytes.incrementAndGet()
                else -> Unit
            }
            val committedBytes = records.sumOf { it.committed - it.start }
            listener.onCheckpoint(seq, micros)
            listener.onCheckpointTiming(
                CheckpointTiming(seq, cause, syncMicros, (crcDone - synced) / 1_000, commitMicros, micros, committedBytes),
            )
            listener.onProgress(committedBytes, totalSize)
        }
    }

    private fun computeRangeMode(): Boolean = synchronized(segLock) {
        validator != null || segments.size > 1 || (segments.firstOrNull()?.start ?: 0L) > 0L
    }

    private fun withTailCrc(r: SegmentRecord): SegmentRecord {
        if (!tailCheckSupported || r.committed <= r.start) return r
        return try {
            r.copy(tailCrc = crcOf(r.tailStart, r.committed))
        } catch (_: UnsupportedOperationException) {
            tailCheckSupported = false
            listener.onEvent("storage cannot read back: resume check disabled for this task")
            r
        }
    }

    /** CRC32 of the file bytes [from, to). */
    private fun crcOf(from: Long, to: Long): Long {
        val crc = CRC32()
        var pos = from
        while (pos < to) {
            val buf = tailBuf as java.nio.Buffer // Buffer cast: Android < 31 lacks ByteBuffer covariant overloads
            buf.clear()
            buf.limit(minOf(tailBuf.capacity().toLong(), to - pos).toInt())
            val n = storage.read(pos, tailBuf)
            if (n < 0) throw IOException("end of file at $pos (expected data up to $to)")
            crc.update(tailBuf.array(), 0, n)
            pos += n
        }
        return crc.value
    }

    /**
     * Resume check (ADR-004 rule 5, IR-10 #8): the last committed bytes of each segment must still have the
     * CRC recorded at commit time. A segment whose bytes changed (truncated, replaced, zeroed) starts again.
     */
    private fun verifyCommittedTails(records: List<SegmentRecord>) {
        records.forEachIndexed { i, r ->
            if (r.committed <= r.start) return@forEachIndexed
            if (r.tailCrc == SegmentRecord.NO_CRC) {
                listener.onEvent("segment $i: no tail CRC in the journal; not checked")
                return@forEachIndexed
            }
            val ok = try {
                crcOf(r.tailStart, r.committed) == r.tailCrc
            } catch (_: UnsupportedOperationException) {
                listener.onEvent("segment $i: storage cannot read back; not checked")
                true
            } catch (e: IOException) {
                listener.onEvent("segment $i: resume check read failed: ${e.message}")
                false
            }
            if (!ok) {
                listener.onEvent("segment $i: resume check failed (file bytes differ from the journal); segment restarts")
                synchronized(segLock) { segments[i].offset = segments[i].start }
            }
        }
    }

    /** Blocks wholly inside committed bytes, in file order ([limit] at most, skipping [skip]). */
    private fun coveredBlocks(records: List<SegmentRecord>, limit: Int, skip: Set<Long>): List<Long> {
        val b = config.blockSize
        val merged = ArrayList<LongArray>()
        records.filter { it.committed > it.start }.sortedBy { it.start }.forEach { r ->
            val last = merged.lastOrNull()
            if (last != null && r.start <= last[1]) last[1] = maxOf(last[1], r.committed) else merged += longArrayOf(r.start, r.committed)
        }
        val out = ArrayList<Long>()
        for (iv in merged) {
            var i = (iv[0] + b - 1) / b
            while (out.size < limit) {
                val from = i * b
                val to = minOf(from + b, totalSize)
                if (from >= totalSize || to > iv[1]) break
                if (i !in skip) out += i
                i++
            }
            if (out.size >= limit) break
        }
        return out
    }

    private fun newLedgerBlocks(records: List<SegmentRecord>, tick: Long): List<BlockHash> = try {
        coveredBlocks(records, config.maxLedgerBlocksPerTick, ledgered).map { i ->
            val from = i * config.blockSize
            BlockHash(i, crcOf(from, minOf(from + config.blockSize, totalSize)), tick)
        }
    } catch (_: UnsupportedOperationException) {
        tailCheckSupported = false
        emptyList()
    }

    /**
     * Block-ledger resume check (N-004): blocks committed in the last [DownloadConfig.ledgerRecheckTicks] ticks are
     * re-read and compared. A block whose bytes differ moves its segment back to the block start; ledger rows
     * that no longer lie in committed bytes are dropped so they are hashed again.
     */
    private fun verifyLedger() {
        val blocks = journal.loadBlocks()
        if (blocks.isEmpty()) return
        ledgered.addAll(blocks.map { it.index })
        val maxSeq = blocks.maxOf { it.seq }
        val recent = blocks.filter { it.seq > maxSeq - config.ledgerRecheckTicks.coerceAtLeast(1) }
        for (blk in recent) {
            val from = blk.index * config.blockSize
            val to = minOf(from + config.blockSize, totalSize)
            val ok = try {
                to <= storage.length() && crcOf(from, to) == blk.crc
            } catch (_: UnsupportedOperationException) {
                return
            } catch (e: IOException) {
                false
            }
            if (!ok) {
                ledgerMismatches++
                listener.onEvent("block ${blk.index}: ledger check failed; re-downloading from offset $from")
                synchronized(segLock) {
                    segments.filter { it.start < to && it.offset > from }.forEach { it.offset = maxOf(it.start, from) }
                }
            }
        }
        val committedNow = synchronized(segLock) { segments.map { it.toRecord() } }
        val stillCovered = coveredBlocks(committedNow, Int.MAX_VALUE, emptySet()).toHashSet()
        ledgered.retainAll(stillCovered)
    }

    private sealed class ProbeOutcome {
        class Ok(val result: ProbeResult) : ProbeOutcome()

        class Stop(val status: DownloadStatus, val reason: FailReason, val message: String) : ProbeOutcome()
    }

    /** The probe uses the same retry policy as segments (IR-10 #2, ADR-003 decision 3): 408/429/5xx and I/O errors. */
    private fun probeWithRetry(): ProbeOutcome {
        var attempts = 0
        while (true) {
            if (paused) return ProbeOutcome.Stop(DownloadStatus.PAUSED, FailReason.NONE, "paused during probe")
            var call: TransportCall? = null
            var retryAfterMs = 0L
            var error: String
            try {
                val p = Probe(transport).probe(url) { c ->
                    call = c
                    activeCalls += c
                    if (paused) c.cancel()
                }
                if (p.code in 200..299) return ProbeOutcome.Ok(p)
                if (p.code !in RETRYABLE_CODES) {
                    return ProbeOutcome.Stop(DownloadStatus.FAILED, FailReason.HTTP_ERROR, "probe HTTP ${p.code}")
                }
                retryAfterMs = p.retryAfterMs
                error = "HTTP ${p.code}"
            } catch (e: IOException) {
                if (paused) return ProbeOutcome.Stop(DownloadStatus.PAUSED, FailReason.NONE, "paused during probe")
                if (isConfigurationError(e)) {
                    return ProbeOutcome.Stop(DownloadStatus.FAILED, FailReason.HTTP_ERROR, "probe failed: ${e.message}")
                }
                error = e.message ?: e.javaClass.simpleName
            } finally {
                call?.let { activeCalls -= it }
            }
            attempts++
            retries.incrementAndGet()
            listener.onEvent("probe attempt $attempts failed: $error")
            if (attempts > config.maxRetriesPerSegment) {
                return ProbeOutcome.Stop(DownloadStatus.FAILED, FailReason.HTTP_ERROR, "probe failed after $attempts attempts: $error")
            }
            sleepQuietly(if (retryAfterMs > 0) minOf(retryAfterMs, config.maxRetryAfterMs) else config.retryBackoffMs * attempts.coerceAtMost(10))
        }
    }

    /** Proxy refusals are not transient. OkHttp may wrap or suppress the original, so the whole chain is searched. */
    private fun isConfigurationError(e: Throwable): Boolean {
        val seen = HashSet<Throwable>()
        val todo = ArrayDeque<Throwable>().apply { add(e) }
        while (todo.isNotEmpty()) {
            val t = todo.removeFirst()
            if (!seen.add(t)) continue
            if (t is ProxyAuthException || t is ProxyUnsupportedException) return true
            t.cause?.let { todo.add(it) }
            todo.addAll(t.suppressed)
        }
        return false
    }

    /** The next piece to fetch, or null. The caller holds [segLock]. */
    private fun claimLocked(): Segment? {
        val free = segments.firstOrNull { !it.assigned && !it.done }
        if (free != null) return free.also { taken(it) }
        if (!config.dynamicSplit) return null
        val victim = segments.filter { it.assigned && !it.done && !it.hedged }.maxByOrNull { it.remaining } ?: return null
        val tail = SegmentPlanner.split(victim, nextIndex.get(), config.minSegmentSize) ?: return null
        nextIndex.incrementAndGet()
        segments += tail
        listener.onEvent("split: $victim -> new $tail")
        return tail.also { taken(it) }
    }

    private fun taken(seg: Segment) {
        seg.assigned = true
        seg.claimedAtNanos = System.nanoTime()
        seg.claimedOffset = seg.offset
    }

    /** R06: the running piece that will finish last, if it is slow enough for a backup. The caller holds [segLock]. */
    private fun hedgeCandidateLocked(): Segment? {
        val now = System.nanoTime()
        fun restMs(s: Segment): Long {
            val ms = ((now - s.claimedAtNanos) / 1_000_000).coerceAtLeast(1)
            val moved = s.offset - s.claimedOffset
            return if (moved <= 0) Long.MAX_VALUE else s.remaining * ms / moved
        }
        return segments
            .filter { it.assigned && !it.done && !it.hedged && it.remaining <= config.hedgeMaxBytes && (now - it.claimedAtNanos) / 1_000_000 >= config.hedgeAfterMs }
            .map { it to restMs(it) }.filter { it.second >= config.hedgeAfterMs }
            .maxByOrNull { it.second }?.first
    }

    private fun workerLoop(watchdog: SpeedFloorWatchdog, rangeMode: Boolean) {
        val buffer = ByteBuffer.allocate(config.bufferSize)
        while (!paused && failure.get() == null) {
            var backup: Segment? = null
            val seg = synchronized(segLock) {
                claimLocked() ?: run {
                    val wait = config.hedgeTail && rangeMode && segments.any { !it.done }
                    if (!wait) {
                        aliveWorkers--
                        return
                    }
                    backup = hedgeCandidateLocked()?.also { it.hedged = true }
                    null
                }
            }
            var retired = false
            try {
                when {
                    seg != null -> retired = transferSegment(seg, buffer, watchdog, rangeMode)
                    backup != null -> hedgeSegment(backup!!, buffer, watchdog)
                    else -> sleepQuietly(HEDGE_POLL_MS)
                }
            } catch (t: Throwable) {
                // Audit ENGINE-4: an uncaught exception on any thread kills the whole app process on Android.
                // Anything that is not an IOException (a library bug, a bad proxy credential length) ends the task instead.
                if (!paused) failure.compareAndSet(null, FailReason.HTTP_ERROR to "unexpected ${t.javaClass.simpleName}: ${t.message}")
                pause()
                return
            } finally {
                // A retired worker already gave its segment back under the lock.
                if (seg != null && !retired) synchronized(segLock) { seg.assigned = false }
            }
            if (retired) return
        }
    }

    /** Moves the written mark of [seg] to [to]; two connections may race, so it only ever grows. */
    private fun advance(seg: Segment, to: Long) = synchronized(segLock) {
        if (to > seg.offset) seg.offset = minOf(to, seg.end)
    }

    /** R04: gives [seg] back and ends this worker, unless it is the last one. */
    private fun retire(seg: Segment): Boolean = synchronized(segLock) {
        if (aliveWorkers <= 1) return false
        aliveWorkers--
        seg.assigned = false
        true
    }

    /**
     * R06: fetches the rest of [seg] on this connection while its own connection continues. Both copies carry the same
     * If-Range validator, so they are the same bytes of the same version. Any problem here only ends the backup.
     */
    private fun hedgeSegment(seg: Segment, buffer: ByteBuffer, watchdog: SpeedFloorWatchdog) {
        val from = seg.offset
        val end = seg.end
        if (from >= end) return
        val call = transport.newCall(TransportRequest(url, from, end - 1, validator, segmentIndex = nextIndex.getAndIncrement()))
        activeCalls += call
        seg.hedgeCall = call
        if (paused || seg.done) call.cancel()
        val watch = watchdog.watch { call.cancel() }
        hedgesStarted.incrementAndGet()
        listener.onEvent("backup connection for $seg")
        try {
            call.execute().use { r ->
                val cr = ContentRange.parse(r.header("Content-Range"))
                if (r.code != 206 || cr == null || cr.start != from || (cr.total >= 0 && cr.total != totalSize)) return
                var pos = from
                while (!paused && !seg.done) {
                    val want = minOf(buffer.capacity().toLong(), minOf(end, cr.endInclusive + 1) - pos).toInt()
                    if (want <= 0) break
                    val n = r.body.read(buffer.array(), 0, want)
                    if (n < 0) break
                    (buffer as java.nio.Buffer).position(0).limit(n)
                    storage.write(pos, buffer)
                    (buffer as java.nio.Buffer).clear()
                    pos += n
                    watch.bytes.addAndGet(n.toLong())
                    bytesReceived.addAndGet(n.toLong())
                    val ahead = pos > seg.offset
                    advance(seg, pos)
                    if (ahead) trigger.onBytesWritten(n.toLong())
                    if (ahead && seg.done) {
                        hedgeWins.incrementAndGet()
                        listener.onEvent("the backup finished segment ${seg.index} first")
                        seg.primaryCall?.cancel()
                    }
                }
            }
        } catch (e: IOException) {
            if (!paused && !seg.done) listener.onEvent("backup connection ended: ${e.message}")
        } finally {
            (buffer as java.nio.Buffer).clear()
            watchdog.unwatch(watch)
            activeCalls -= call
            seg.hedgeCall = null
        }
    }

    /** Returns true when this worker gave the segment back and must end ([retire]). */
    private fun transferSegment(seg: Segment, buffer: ByteBuffer, watchdog: SpeedFloorWatchdog, rangeMode: Boolean): Boolean {
        var attempts = 0 // failed attempts in a row without real progress (IR-10 #3)
        while (!seg.done && !paused && failure.get() == null) {
            if (!rangeMode && seg.offset > seg.start) seg.offset = seg.start // no ranges: restart stream from zero
            // The write position of this connection; seg.offset may run ahead of it when a backup is faster (R06).
            var pos = seg.offset
            if (seg.done) break
            val request = TransportRequest(
                url = url,
                rangeStart = if (rangeMode) pos else null,
                rangeEndInclusive = if (rangeMode) seg.end - 1 else null,
                ifRange = validator,
                segmentIndex = seg.index,
            )
            val call = transport.newCall(request)
            activeCalls += call
            seg.primaryCall = call
            if (paused) call.cancel()
            val watch = watchdog.watch { call.cancel() }
            var retryAfterMs = 0L
            val offsetBefore = seg.offset
            try {
                call.execute().use { r ->
                    var responseEnd = Long.MAX_VALUE // exclusive end of the bytes this response carries
                    when {
                        rangeMode && r.code == 206 -> {
                            val cr = ContentRange.parse(r.header("Content-Range"))
                                ?: throw IOException("bad Content-Range: ${r.header("Content-Range")}")
                            if (cr.start != pos) throw IOException("Content-Range start ${cr.start} != $pos")
                            if (cr.total >= 0 && cr.total != totalSize) {
                                failure.compareAndSet(null, FailReason.RESOURCE_CHANGED to "Content-Range total ${cr.total} != $totalSize")
                                return false
                            }
                            // A server may answer with less than the requested range (IR-10 #4): read to its end, then ask again.
                            responseEnd = cr.endInclusive + 1
                        }
                        rangeMode && r.code == 200 -> {
                            // With If-Range a 200 means the resource changed (or the server ignores ranges): never mix versions (SR-13, S2 defect 6).
                            failure.compareAndSet(null, FailReason.RESOURCE_CHANGED to "200 to a ranged request with If-Range")
                            return false
                        }
                        !rangeMode && r.code == 200 -> {
                            // Audit ENGINE-3: the single stream must carry exactly the probed length, else the file changed.
                            val len = r.header("Content-Length")?.trim()?.toLongOrNull()
                            if (len != null && len != totalSize) {
                                failure.compareAndSet(null, FailReason.RESOURCE_CHANGED to "Content-Length $len != $totalSize")
                                return false
                            }
                        }
                        r.code == 416 -> {
                            failure.compareAndSet(null, FailReason.RANGE_NOT_SATISFIABLE to "416")
                            return false
                        }
                        r.code == 429 || r.code == 503 -> {
                            retryAfterMs = Probe.retryAfterMs(r.header("Retry-After"))
                            val open = activeCalls.size
                            if (open > 1) listener.onRefused(r.code, open)
                            if (config.shrinkOnRefusal && retire(seg)) {
                                listener.onEvent("HTTP ${r.code} with $open connections: one connection fewer")
                                return true
                            }
                            throw IOException("HTTP ${r.code}")
                        }
                        r.code in 400..499 && r.code !in RETRYABLE_CODES -> {
                            // Audit ENGINE-7: 401/403/404/410 mid-transfer (an expired link) is not a network fault: no retries.
                            failure.compareAndSet(null, FailReason.HTTP_ERROR to "segment ${seg.index}: HTTP ${r.code}")
                            return false
                        }
                        else -> throw IOException("HTTP ${r.code}")
                    }
                    val body = r.body
                    while (!paused && !seg.done) {
                        val want = minOf(buffer.capacity().toLong(), minOf(seg.end, responseEnd) - pos).toInt()
                        if (want <= 0) break
                        val n = body.read(buffer.array(), 0, want)
                        if (n < 0) throw IOException("early end of stream at $pos (segment end ${seg.end})")
                        (buffer as java.nio.Buffer).position(0).limit(n) // Buffer cast: Android < 31 lacks ByteBuffer covariant overloads
                        try {
                            storage.write(pos, buffer)
                        } catch (e: IOException) {
                            failure.compareAndSet(null, FailReason.STORAGE_ERROR to "write: ${e.message}")
                            return false
                        }
                        (buffer as java.nio.Buffer).clear()
                        pos += n
                        advance(seg, pos)
                        watch.bytes.addAndGet(n.toLong())
                        bytesReceived.addAndGet(n.toLong())
                        trigger.onBytesWritten(n.toLong())
                    }
                    if (!rangeMode && !paused && seg.done && body.read() >= 0) {
                        // Audit ENGINE-3: more bytes than the probed length: never publish a cut copy of a changed file.
                        failure.compareAndSet(null, FailReason.RESOURCE_CHANGED to "the response is longer than $totalSize bytes")
                        return false
                    }
                    if (!paused && !seg.done && pos >= responseEnd) {
                        listener.onEvent("segment ${seg.index}: short 206 ended at $pos; requesting the rest")
                    }
                }
                attempts = 0 // the response was read to its end: not a failure
            } catch (e: IOException) {
                if (paused || seg.done) return false // stopped, or the backup connection finished this piece (R06)
                // Audit ENGINE-2: without ranges every attempt starts again from zero, so its bytes are not progress.
                if (rangeMode && seg.offset - offsetBefore >= config.retryResetProgressBytes) attempts = 0
                attempts++
                retries.incrementAndGet()
                listener.onEvent("segment ${seg.index} attempt $attempts failed: ${e.message}")
                if (attempts > config.maxRetriesPerSegment) {
                    failure.compareAndSet(null, FailReason.TOO_MANY_RETRIES to "segment ${seg.index}: ${e.message}")
                    return false
                }
                sleepQuietly(if (retryAfterMs > 0) minOf(retryAfterMs, config.maxRetryAfterMs) else config.retryBackoffMs * attempts.coerceAtMost(10))
            } finally {
                watchdog.unwatch(watch)
                activeCalls -= call
                if (seg.primaryCall === call) seg.primaryCall = null
                if (seg.done) seg.hedgeCall?.cancel()
            }
        }
        return false
    }

    private companion object {
        const val HEDGE_POLL_MS = 100L
        val RETRYABLE_CODES = setOf(408, 429, 500, 502, 503, 504)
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
