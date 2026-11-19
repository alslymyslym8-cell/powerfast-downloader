package com.powerfast.core.ot

import com.powerfast.core.TestSupport
import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.testserver.FaultServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.util.Random
import java.util.concurrent.TimeUnit

/**
 * OT-6 (SR-1; S2 defect 1): cancelling calls while file writes and syncs are in progress.
 * Pass: no closed file channel; no corrupted file (SHA-256).
 */
@Timeout(value = 180, unit = TimeUnit.SECONDS)
class OT6CancelDuringWritesTest {
    @TempDir lateinit var dir: File

    @Test
    fun repeatedCancelKeepsChannelOpenAndFileExact() {
        FaultServer().use { server ->
            val size = 32 * MIB
            val url = server.url("/f/ot6/$size?rate=2000000")
            val out = File(dir, "out.bin")
            val journal = FileJournal(File(dir, "j"), "ot6")
            val transport = OkHttpTransport(OkHttpClient())
            val rnd = Random(11)
            val events = java.util.Collections.synchronizedList(ArrayList<String>())
            val listener = object : DownloadListener { override fun onEvent(message: String) { events += message } }
            val cfg = DownloadConfig(checkpointIntervalMs = 50) // syncs run constantly while calls are cancelled
            FileChannelStorage.open(out).use { storage ->
                var cycles = 0
                var status = DownloadStatus.PAUSED
                while (status == DownloadStatus.PAUSED && cycles < 60) {
                    val d = SegmentedDownloader("ot6", url, transport, storage, journal, cfg, listener)
                    var result: com.powerfast.core.engine.DownloadResult? = null
                    val th = Thread { result = d.run() }
                    th.start()
                    Thread.sleep(200L + rnd.nextInt(400))
                    d.pause()
                    th.join()
                    assertTrue(storage.isOpen, "file channel still open after cancel (cycle $cycles)")
                    status = result!!.status
                    assertTrue(status != DownloadStatus.FAILED, "cycle $cycles failed: ${result!!.reason} ${result!!.message}")
                    cycles++
                }
                println("OT-6: $cycles pause/cancel cycles, final $status")
                assertTrue(cycles >= 3, "cancel exercised several times")
                if (status != DownloadStatus.COMPLETE) {
                    val r = SegmentedDownloader("ot6", url, transport, storage, journal, cfg, listener).run()
                    assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
                }
            }
            assertFalse(events.any { it.contains("ClosedChannel") || it.contains("ClosedByInterrupt") }, "no closed-channel errors")
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
        }
    }

    /** Negative control documenting S2 defect 1: interrupting a writer closes the shared channel for everyone. */
    @Test
    fun interruptClosesSharedChannel_whyTheEngineNeverInterrupts() {
        RandomAccessFile(File(dir, "x.bin"), "rw").use { raf ->
            val ch = raf.channel
            val writer = Thread {
                val buf = ByteBuffer.allocate(64 * 1024)
                var pos = 0L
                try {
                    while (true) {
                        buf.clear()
                        ch.write(buf, pos % (64 * MIB))
                        pos += buf.capacity()
                    }
                } catch (_: Exception) {
                    // ClosedByInterruptException expected
                }
            }
            writer.start()
            Thread.sleep(100)
            writer.interrupt()
            writer.join(5_000)
            assertFalse(ch.isOpen, "an interrupt during FileChannel I/O closes the channel")
        }
    }
}
