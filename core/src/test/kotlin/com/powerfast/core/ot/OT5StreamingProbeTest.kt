package com.powerfast.core.ot

import com.powerfast.core.TestSupport
import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.Probe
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
import java.util.concurrent.TimeUnit

/**
 * OT-5 (SR-5; S2 defect 5): streaming probe against a server that ignores Range and sends a 2 GiB 200.
 * Pass: memory stays bounded; the call is closed (or adopted) after headers.
 */
@Timeout(value = 120, unit = TimeUnit.SECONDS)
class OT5StreamingProbeTest {
    @TempDir lateinit var dir: File

    @Test
    fun probeClosesAfterHeadersOnHuge200() {
        FaultServer().use { server ->
            val twoGiB = 2L * 1024 * MIB
            val rt = Runtime.getRuntime()
            System.gc()
            val heapBefore = rt.totalMemory() - rt.freeMemory()
            val started = System.nanoTime()
            val p = Probe(OkHttpTransport(OkHttpClient())).probe(server.url("/f/big/$twoGiB?ignorerange=1"))
            val ms = (System.nanoTime() - started) / 1_000_000
            Thread.sleep(500)
            val heapAfter = rt.totalMemory() - rt.freeMemory()
            val sent = server.bytesSent("big")
            println("OT-5: code=${p.code} size=${p.totalSize} ranges=${p.rangeSupported} in $ms ms; server wrote $sent bytes; heap delta ${(heapAfter - heapBefore) / MIB} MiB")
            assertEquals(200, p.code)
            assertEquals(twoGiB, p.totalSize)
            assertFalse(p.rangeSupported)
            assertTrue(ms < 5_000, "returned after headers")
            assertTrue(sent < 64 * MIB, "body not drained: server wrote only $sent bytes")
            assertTrue(heapAfter - heapBefore < 256 * MIB, "memory bounded")
        }
    }

    @Test
    fun rangeIgnoringServerIsAdoptedAsSingleStream() {
        FaultServer().use { server ->
            val size = 4 * MIB + 99
            val (r, out) = TestSupport.download(dir, server.url("/f/norange/$size?ignorerange=1"), OkHttpTransport(OkHttpClient()))
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertEquals(1, r.segmentsAtEnd)
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
        }
    }
}
