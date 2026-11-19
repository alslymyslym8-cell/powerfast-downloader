package com.powerfast.core

import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.ContentRange
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import com.powerfast.core.engine.DownloadResult
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.FailReason
import com.powerfast.core.engine.Probe
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.journal.JournalState
import com.powerfast.core.journal.SegmentRecord
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.testserver.FaultServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.util.concurrent.TimeUnit

/** Regression tests for the IR-10 code review findings (docs/IR-10_Code_Review.md). Every fault is deterministic. */
@Timeout(value = 120, unit = TimeUnit.SECONDS)
class ReviewFixesTest {
    @TempDir lateinit var dir: File

    private val transport get() = OkHttpTransport(OkHttpClient(), readTimeoutMs = 5_000)

    /** IR-10 #2: one transient 503 at the probe is retried (Retry-After honoured), not fatal. */
    @Test
    fun probeRetriesTransient503() {
        FaultServer().use { server ->
            val size = 4 * MIB + 5
            val (r, out) = TestSupport.download(dir, server.url("/f/p503/$size?fail503Once=1"), transport)
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertEquals(1L, server.stat("inj_503_once"))
            assertTrue(r.retries >= 1, "probe retry counted")
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
        }
    }

    /** IR-10 #2: a non-transient answer at the probe still fails at once. */
    @Test
    fun probeDoesNotRetry404() {
        FaultServer().use { server ->
            val (r, _) = TestSupport.download(dir, server.url("/nothing/here/1"), transport)
            assertEquals(DownloadStatus.FAILED, r.status)
            assertEquals(FailReason.HTTP_ERROR, r.reason)
            assertEquals(0L, r.retries)
        }
    }

    /** IR-10 #3: attempts that make progress reset the per-segment retry count. */
    @Test
    fun retryCountResetsAfterProgress() {
        FaultServer().use { server ->
            val size = 6 * MIB
            val url = server.url("/f/cut/$size?cutEvery=${MIB}") // every response ends after 1 MiB: 5 failures on one segment
            val cfg = DownloadConfig(connections = 1, dynamicSplit = false, maxRetriesPerSegment = 2, retryBackoffMs = 10, checkpointIntervalMs = 200)
            val (r, out) = TestSupport.download(dir, url, transport, cfg)
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertTrue(r.retries > cfg.maxRetriesPerSegment, "more failures than the budget, each after progress: ${r.retries}")
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
        }
    }

    /** Control for IR-10 #3: without the reset the same server ends the task with TOO_MANY_RETRIES. */
    @Test
    fun retryCountWithoutResetRunsOut() {
        FaultServer().use { server ->
            val size = 6 * MIB
            val url = server.url("/f/cut2/$size?cutEvery=${MIB}")
            val cfg = DownloadConfig(
                connections = 1, dynamicSplit = false, maxRetriesPerSegment = 2, retryBackoffMs = 10,
                checkpointIntervalMs = 200, retryResetProgressBytes = Long.MAX_VALUE,
            )
            val (r, _) = TestSupport.download(dir, url, transport, cfg)
            assertEquals(DownloadStatus.FAILED, r.status)
            assertEquals(FailReason.TOO_MANY_RETRIES, r.reason)
        }
    }

    /** IR-10 #4: a 206 shorter than the requested range is partial progress, not a failure. */
    @Test
    fun short206IsPartialProgress() {
        FaultServer().use { server ->
            val size = 6 * MIB + 321
            val url = server.url("/f/short/$size?maxChunk=524288")
            val (r, out) = TestSupport.download(dir, url, transport, DownloadConfig(maxRetriesPerSegment = 0, checkpointIntervalMs = 200))
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertEquals(0L, r.retries, "no short answer counted as a failure")
            assertTrue(server.stat("short_206") > 4, "server sent short ranges")
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
        }
    }

    /** IR-10 #5: the checkpoint thread is joined before the final commit, so the journal ends COMPLETE. */
    @Test
    fun finalCommitIsTheLastCommit() {
        FaultServer().use { server ->
            repeat(5) { i ->
                val d = File(dir, "run$i").apply { mkdirs() }
                val size = 2 * MIB + i
                val (r, _) = TestSupport.download(d, server.url("/f/fin$i/$size"), transport, DownloadConfig(checkpointIntervalMs = 1), taskId = "fin$i")
                assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
                Thread.sleep(20) // a stray checkpoint thread would have committed by now
                val state = FileJournal(File(d, "journal"), "fin$i").load()
                assertTrue(state != null && state.complete, "journal says complete (run $i)")
            }
        }
    }

    /** IR-10 #6: ranges without a strong validator use one stream from zero (no unvalidated mixing). */
    @Test
    fun rangesWithoutValidatorUseOneStream() {
        FaultServer().use { server ->
            val size = 8 * MIB + 3
            val (r, out) = TestSupport.download(dir, server.url("/f/noval/$size?novalidator=1"), transport)
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertEquals(1, r.segmentsAtEnd)
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
        }
    }

    /** IR-10 #14: Last-Modified is a validator only when at least 1 s older than Date. */
    @Test
    fun lastModifiedMustBeStrong() {
        val lm = "Tue, 17 Nov 2026 01:00:00 GMT"
        assertEquals(lm, Probe.strongLastModified(lm, "Tue, 17 Nov 2026 01:00:05 GMT"))
        assertNull(Probe.strongLastModified(lm, lm))
        assertNull(Probe.strongLastModified(lm, null))
        assertNull(Probe.strongLastModified("not a date", "Tue, 17 Nov 2026 01:00:05 GMT"))
    }

    @Test
    fun contentRangeParsing() {
        assertEquals(ContentRange(10, 19, 100), ContentRange.parse("bytes 10-19/100"))
        assertEquals(ContentRange(0, 0, -1), ContentRange.parse("bytes 0-0/*"))
        assertNull(ContentRange.parse("bytes 20-10/100"))
        assertNull(ContentRange.parse("bytes 0-100/100"))
        assertNull(ContentRange.parse("bytes */100"))
        assertNull(ContentRange.parse(null))
    }

    /** IR-10 #8: a file whose committed bytes were replaced (here: zeroed, same length) fails the resume check. */
    @Test
    fun resumeCheckDetectsReplacedFile() {
        val (resumed, events) = pauseThenResume("tamper") { out ->
            RandomAccessFile(out, "rw").use { raf ->
                val zeros = ByteBuffer.allocate(1 shl 20)
                var pos = 0L
                while (pos < raf.length()) {
                    (zeros as java.nio.Buffer).clear()
                    pos += raf.channel.write(zeros, pos)
                }
                raf.channel.force(false)
            }
        }
        assertEquals(DownloadStatus.COMPLETE, resumed.status, resumed.message)
        assertEquals(0L, resumed.resumedFromBytes, "every segment with progress restarted")
        assertTrue(events.any { it.contains("resume check failed") }, "resume check reported the mismatch")
    }

    /** Control for IR-10 #8: an untouched file passes the check and the task resumes from the journal. */
    @Test
    fun resumeCheckPassesForUntouchedFile() {
        val (resumed, events) = pauseThenResume("keep") { }
        assertEquals(DownloadStatus.COMPLETE, resumed.status, resumed.message)
        assertTrue(resumed.resumedFromBytes >= 2 * MIB, "resumed from committed bytes: ${resumed.resumedFromBytes}")
        assertFalse(events.any { it.contains("resume check failed") })
    }

    private fun pauseThenResume(id: String, tamper: (File) -> Unit): Pair<DownloadResult, List<String>> {
        FaultServer().use { server ->
            val size = 16 * MIB
            val url = server.url("/f/$id/$size?rate=1000000")
            val out = File(dir, "$id.bin")
            val jdir = File(dir, "j-$id")
            val events = java.util.Collections.synchronizedList(ArrayList<String>())
            val listener = object : DownloadListener { override fun onEvent(message: String) { events += message } }
            val cfg = DownloadConfig(checkpointIntervalMs = 100)
            FileChannelStorage.open(out).use { storage ->
                val first = SegmentedDownloader(id, url, transport, storage, FileJournal(jdir, id), cfg, listener)
                val t = Thread { first.run() }
                t.start()
                val until = System.nanoTime() + 30_000_000_000L
                while ((FileJournal(jdir, id).load()?.committedBytes ?: 0L) < 2 * MIB && System.nanoTime() < until) Thread.sleep(50)
                first.pause()
                t.join()
            }
            val paused = FileJournal(jdir, id).load()!!
            assertFalse(paused.complete, "paused before the end")
            assertTrue(paused.segments.any { it.committed > it.start && it.tailCrc != SegmentRecord.NO_CRC }, "tail CRCs recorded")
            tamper(out)
            events.clear()
            // Same URL as the journal (another URL would start afresh and skip the check).
            val resumed = FileChannelStorage.open(out).use { storage ->
                SegmentedDownloader(id, url, transport, storage, FileJournal(jdir, id), cfg, listener).run()
            }
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
            return resumed to events.toList()
        }
    }

    /** IR-10 #9: a fresh start for a task id whose old journal has a higher seq still wins in load(). */
    @Test
    fun freshStartContinuesOldSequence() {
        FaultServer().use { server ->
            val jdir = File(dir, "journal")
            FileJournal(jdir, "t1").commit(JournalState("t1", "http://old.example/x", 10, null, listOf(SegmentRecord(0, 10, 5)), false, 100))
            val size = 1 * MIB + 1
            val url = server.url("/f/seq/$size")
            val (r, _) = TestSupport.download(dir, url, transport)
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            val state = FileJournal(jdir, "t1").load()!!
            assertEquals(url, state.url)
            assertTrue(state.complete)
            assertTrue(state.seq > 100)
        }
    }
}
