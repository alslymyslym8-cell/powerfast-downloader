package com.powerfast.core.ot

import com.powerfast.core.TestSupport
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.FailReason
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.TransportRequest
import com.powerfast.testserver.FaultServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.InterruptedIOException
import java.util.concurrent.TimeUnit

/**
 * OT-4 (SR-3, SR-4; S2 defects 3 and 4): a silent server is ended by the body read timeout;
 * slow-loris (bytes trickling faster than the read timeout) is ended only by the engine's speed floor.
 */
@Timeout(value = 120, unit = TimeUnit.SECONDS)
class OT4ReadTimeoutWatchdogTest {
    @TempDir lateinit var dir: File

    @Test
    fun silentServerEndsAtReadTimeout() {
        FaultServer().use { server ->
            val t = OkHttpTransport(OkHttpClient(), readTimeoutMs = 1_000)
            val call = t.newCall(TransportRequest(server.url("/f/silent/1048576?mode=silent")))
            val started = System.nanoTime()
            call.execute().use { r ->
                assertEquals(200, r.code)
                assertThrows(InterruptedIOException::class.java) { r.body.read(ByteArray(8192)) }
            }
            val ms = (System.nanoTime() - started) / 1_000_000
            println("OT-4 silent: ended after $ms ms (read timeout 1000 ms)")
            assertTrue(ms in 800L..5_000L, "ended near the read timeout, took $ms ms")
        }
    }

    @Test
    fun slowLorisDefeatsReadTimeoutAlone() {
        FaultServer().use { server ->
            val t = OkHttpTransport(OkHttpClient(), readTimeoutMs = 1_500)
            val call = t.newCall(TransportRequest(server.url("/f/loris1/1048576?mode=slowloris&interval=300")))
            call.execute().use { r ->
                var got = 0
                val until = System.nanoTime() + 4_000_000_000L
                while (System.nanoTime() < until) {
                    val n = r.body.read(ByteArray(16))
                    if (n < 0) break
                    got += n
                }
                println("OT-4 control: read timeout alone let slow-loris trickle $got bytes in 4 s without error")
                assertTrue(got >= 5, "bytes kept trickling")
            }
            call.cancel()
        }
    }

    @Test
    fun slowLorisIsEndedBySpeedFloor() {
        FaultServer().use { server ->
            val t = OkHttpTransport(OkHttpClient(), readTimeoutMs = 1_500)
            val cfg = DownloadConfig(
                connections = 1, speedFloorBytesPerSec = 1_024, speedFloorWindowMs = 2_000,
                maxRetriesPerSegment = 2, retryBackoffMs = 100, checkpointIntervalMs = 500,
            )
            val started = System.nanoTime()
            val (r, _) = TestSupport.download(dir, server.url("/f/loris2/1048576?mode=slowloris&interval=300"), t, cfg)
            val ms = (System.nanoTime() - started) / 1_000_000
            println("OT-4 slow-loris: ${r.status} ${r.reason}, stalls=${r.stallsDetected}, $ms ms")
            assertEquals(DownloadStatus.FAILED, r.status)
            assertEquals(FailReason.TOO_MANY_RETRIES, r.reason)
            assertTrue(r.stallsDetected >= 3, "each attempt ended by the speed floor")
            assertTrue(ms < 30_000)
        }
    }
}
