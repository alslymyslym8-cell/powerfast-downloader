package com.powerfast.core

import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.CheckpointCause
import com.powerfast.core.engine.CheckpointTiming
import com.powerfast.core.engine.CheckpointTrigger
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.journal.Journal
import com.powerfast.core.journal.JournalState
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.storage.Storage
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.testserver.FaultServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer
import java.util.Collections
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

/** ADR-004 decision 3 proposal: checkpoint every N ms OR every M bytes, whichever first (S2 finding 3). */
@Timeout(value = 120, unit = TimeUnit.SECONDS)
class CheckpointTriggerTest {
    @TempDir lateinit var dir: File

    private val transport get() = OkHttpTransport(OkHttpClient(), readTimeoutMs = 5_000)

    private class FakeClock {
        var now = 1_000_000_000L
        fun advanceMs(ms: Long) {
            now += ms * 1_000_000
        }
    }

    @Test
    fun defaultsAreTwoSecondsOrSixteenMiB() {
        val c = DownloadConfig()
        assertEquals(2_000L, c.checkpointIntervalMs)
        assertEquals(16L * MIB, c.checkpointEveryBytes)
    }

    @Test
    fun timeFiresWhenBytesStayBelowTheBound() {
        val clock = FakeClock()
        val t = CheckpointTrigger(2_000, 16 * MIB) { clock.now }
        t.onBytesWritten(MIB)
        clock.advanceMs(1_999)
        assertNull(t.dueReason(clock.now))
        clock.advanceMs(1)
        assertEquals(CheckpointTrigger.Reason.TIME, t.dueReason(clock.now))
    }

    @Test
    fun bytesFireBeforeTheInterval() {
        val clock = FakeClock()
        val t = CheckpointTrigger(2_000, 16 * MIB) { clock.now }
        repeat(255) { t.onBytesWritten(64 * 1024) } // 16 MiB - 64 KiB
        clock.advanceMs(100)
        assertNull(t.dueReason(clock.now))
        t.onBytesWritten(64 * 1024)
        assertEquals(CheckpointTrigger.Reason.BYTES, t.dueReason(clock.now))
    }

    @Test
    fun restartResetsBothBounds() {
        val clock = FakeClock()
        val t = CheckpointTrigger(2_000, MIB) { clock.now }
        t.onBytesWritten(2 * MIB)
        clock.advanceMs(5_000)
        assertEquals(CheckpointTrigger.Reason.BYTES, t.dueReason(clock.now), "bytes win a tie")
        t.restart(clock.now)
        assertEquals(0L, t.bytesSinceLast)
        assertNull(t.dueReason(clock.now))
        clock.advanceMs(2_000)
        assertEquals(CheckpointTrigger.Reason.TIME, t.dueReason(clock.now))
    }

    @Test
    fun zeroBytesMeansTimeOnly() {
        val clock = FakeClock()
        val t = CheckpointTrigger(2_000, 0) { clock.now }
        t.onBytesWritten(10L shl 30)
        assertNull(t.dueReason(clock.now))
        clock.advanceMs(2_000)
        assertEquals(CheckpointTrigger.Reason.TIME, t.dueReason(clock.now))
    }

    @Test
    fun awaitWakesOnBytesLongBeforeTheInterval() {
        val t = CheckpointTrigger(60_000, MIB)
        val writer = Thread {
            Thread.sleep(100)
            repeat(16) { t.onBytesWritten(64 * 1024) }
        }
        val start = System.nanoTime()
        writer.start()
        assertEquals(CheckpointTrigger.Reason.BYTES, t.awaitDue())
        val ms = (System.nanoTime() - start) / 1_000_000
        assertTrue(ms < 10_000, "woken by the byte bound, not the 60 s interval ($ms ms)")
        writer.join()
        assertEquals(0L, t.bytesSinceLast, "a new period began")
    }

    @Test
    fun awaitWakesOnTime() {
        val t = CheckpointTrigger(150, 0)
        val start = System.nanoTime()
        assertEquals(CheckpointTrigger.Reason.TIME, t.awaitDue())
        assertTrue((System.nanoTime() - start) / 1_000_000 >= 140)
    }

    @Test
    fun stopReleasesTheWaiter() {
        val t = CheckpointTrigger(60_000, 0)
        val got = AtomicLong(-1)
        val waiter = Thread { got.set(if (t.awaitDue() == null) 0 else 1) }
        waiter.start()
        Thread.sleep(100)
        t.stop()
        waiter.join(5_000)
        assertEquals(0L, got.get(), "awaitDue returned null after stop")
        assertNull(t.awaitDue(), "stays stopped")
    }

    /** With a 60 s interval only the byte bound can cause periodic checkpoints. */
    @Test
    fun engineCheckpointsOnBytes() {
        FaultServer().use { server ->
            val size = 16 * MIB
            val cfg = DownloadConfig(checkpointIntervalMs = 60_000, checkpointEveryBytes = MIB)
            val (r, out) = TestSupport.download(dir, server.url("/f/bytes/$size?rate=4000000"), transport, cfg)
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
            assertEquals(0, r.checkpointsByTime)
            assertTrue(r.checkpointsByBytes >= 4, "byte-triggered checkpoints: ${r.checkpointsByBytes}")
            assertEquals(r.checkpoints, r.checkpointSyncCommitMicros.size)
        }
    }

    /** Time-only (the S2 '2 s' selector): no byte checkpoints, however many bytes arrive. */
    @Test
    fun engineTimeOnlyIgnoresBytes() {
        FaultServer().use { server ->
            val size = 16 * MIB
            val cfg = DownloadConfig(checkpointIntervalMs = 60_000, checkpointEveryBytes = 0)
            val (r, out) = TestSupport.download(dir, server.url("/f/time/$size?rate=4000000"), transport, cfg)
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
            assertEquals(0, r.checkpointsByBytes)
            assertEquals(0, r.checkpointsByTime)
            assertEquals(2, r.checkpoints, "start + final only")
        }
    }

    /**
     * ADR-004 rule 1 under the byte trigger: every commit follows a sync, and every committed byte was written
     * (the write call had returned) before that sync began.
     */
    @Test
    fun byteTriggerKeepsWriteSyncJournalOrder() {
        FaultServer().use { server ->
            val size = 24 * MIB + 333
            val writes = Collections.synchronizedList(ArrayList<LongArray>()) // [start, end, doneSeq]
            val events = AtomicLong()
            val syncStartedAt = AtomicLong(-1)
            val violations = Collections.synchronizedList(ArrayList<String>())
            val timings = Collections.synchronizedList(ArrayList<CheckpointTiming>())
            var lastSyncSeq = -1L
            var lastCommitSeq = -1L
            val file = File(dir, "order.bin")
            FileChannelStorage.open(file).use { inner ->
                val storage = object : Storage by inner {
                    override fun write(position: Long, src: ByteBuffer) {
                        val n = src.remaining().toLong()
                        inner.write(position, src)
                        writes += longArrayOf(position, position + n, events.incrementAndGet())
                    }

                    override fun sync() {
                        syncStartedAt.set(events.incrementAndGet())
                        inner.sync()
                        lastSyncSeq = events.incrementAndGet()
                    }
                }
                val fileJournal = FileJournal(File(dir, "j"), "order")
                val journal = object : Journal by fileJournal {
                    override fun commit(state: JournalState) {
                        if (lastSyncSeq < 0 || lastSyncSeq < lastCommitSeq) violations += "commit ${state.seq} without a sync after the previous commit"
                        val before = syncStartedAt.get()
                        val done = synchronized(writes) { writes.filter { it[2] < before }.map { it[0] to it[1] } }
                        state.segments.forEach { seg ->
                            if (!covered(done, seg.start, seg.committed)) violations += "seq ${state.seq}: [${seg.start}, ${seg.committed}) not written before the sync"
                        }
                        fileJournal.commit(state)
                        lastCommitSeq = events.incrementAndGet()
                    }
                }
                val listener = object : DownloadListener {
                    override fun onCheckpointTiming(timing: CheckpointTiming) {
                        timings += timing
                    }
                }
                val cfg = DownloadConfig(checkpointIntervalMs = 60_000, checkpointEveryBytes = 512 * 1024)
                val r = SegmentedDownloader("order", server.url("/f/order/$size?rate=6000000"), transport, storage, journal, cfg, listener).run()
                assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
                assertTrue(r.checkpointsByBytes >= 4, "byte checkpoints: ${r.checkpointsByBytes}")
            }
            assertTrue(violations.isEmpty(), violations.take(5).joinToString("\n"))
            assertEquals(TestSupport.expected(size), TestSupport.sha256(file))
            assertEquals(CheckpointCause.START, timings.first().cause)
            assertEquals(CheckpointCause.FINAL, timings.last().cause)
            assertTrue(timings.any { it.cause == CheckpointCause.BYTES })
            timings.forEach { assertTrue(it.syncCommitMicros <= it.totalMicros) }
        }
    }

    /** True if the union of [ranges] covers [from, to). */
    private fun covered(ranges: List<Pair<Long, Long>>, from: Long, to: Long): Boolean {
        if (to <= from) return true
        var reach = from
        for ((s, e) in ranges.sortedBy { it.first }) {
            if (s > reach) break
            if (e > reach) reach = e
            if (reach >= to) return true
        }
        return reach >= to
    }
}
