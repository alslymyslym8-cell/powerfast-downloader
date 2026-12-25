package com.powerfast.core

import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.FailReason
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.testserver.FaultServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Engine behaviour against the fault-injection server (not one of OT-1…OT-6). */
@Timeout(value = 120, unit = TimeUnit.SECONDS)
class EngineTest {
    @TempDir lateinit var dir: File

    private val transport get() = OkHttpTransport(OkHttpClient(), readTimeoutMs = 5_000)

    @Test
    fun hundredQueuedDownloadsShareTransportWithoutMixingFiles() {
        val pool = Executors.newFixedThreadPool(8)
        val shared = transport
        try {
            FaultServer().use { server ->
                val jobs = (1..100).map { index ->
                    pool.submit {
                        val id = "queue$index"
                        val size = 65536L + index * 31
                        val folder = File(dir, id)
                        check(folder.mkdir())
                        val (result, output) = TestSupport.download(
                            folder, server.url("/f/$id/$size"), shared, taskId = id,
                        )
                        assertEquals(DownloadStatus.COMPLETE, result.status, id)
                        assertEquals(TestSupport.expected(size), TestSupport.sha256(output), id)
                    }
                }
                jobs.forEach { it.get() }
            }
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun cleanDownloadIsByteExact() {
        FaultServer().use { server ->
            val size = 12 * MIB + 777
            val (r, out) = TestSupport.download(dir, server.url("/f/clean/$size"), transport)
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
            assertTrue(r.checkpoints >= 2, "first journal write at task start plus the final one")
        }
    }

    @Test
    fun randomFaultsStillGiveByteExactFile() {
        val faults = FaultServer.Faults().apply {
            dropPerMiB = 0.05
            e503 = 0.03
            badContentRange = 0.05
        }
        FaultServer(0, 42, faults).use { server ->
            val size = 16 * MIB
            val (r, out) = TestSupport.download(dir, server.url("/f/faulty/$size"), transport, DownloadConfig(checkpointIntervalMs = 100, retryBackoffMs = 50))
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
        }
    }

    @Test
    fun changedResourceIsDetectedNeverMixed() {
        FaultServer().use { server ->
            val size = 16 * MIB
            val url = server.url("/f/chg/$size?rate=1000000")
            val out = File(dir, "out.bin")
            val journal = FileJournal(File(dir, "j"), "chg")
            FileChannelStorage.open(out).use { storage ->
                val d = SegmentedDownloader("chg", url, transport, storage, journal, DownloadConfig(checkpointIntervalMs = 100))
                val t = Thread { d.run() }
                t.start()
                Thread.sleep(1_000)
                d.pause()
                t.join()
                server.bumpVersion("chg", size)
                val r = SegmentedDownloader("chg", url, transport, storage, journal, DownloadConfig(checkpointIntervalMs = 100)).run()
                assertEquals(DownloadStatus.FAILED, r.status)
                assertEquals(FailReason.RESOURCE_CHANGED, r.reason)
            }
        }
    }
}
