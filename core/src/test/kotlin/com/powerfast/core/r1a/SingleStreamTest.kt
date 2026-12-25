package com.powerfast.core.r1a

import com.powerfast.core.TestSupport
import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.Probe
import com.powerfast.core.engine.RateLimiter
import com.powerfast.core.engine.SingleStreamDownloader
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.DecoratingTransport
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.testserver.FaultServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

@Timeout(value = 60, unit = TimeUnit.SECONDS)
class SingleStreamTest {
    @TempDir lateinit var dir: File

    @Test
    fun taskProxyCredentialsNeverReachTheOrigin() {
        FaultServer().use { server ->
            var observed = false
            val client = OkHttpClient.Builder().addNetworkInterceptor { chain ->
                val request = chain.request()
                assertEquals(null, request.header("Proxy-Authorization"))
                assertEquals("PF-test", request.header("User-Agent"))
                observed = true
                chain.proceed(request)
            }.build()
            val transport = DecoratingTransport(OkHttpTransport(client), mapOf(
                "pRoXy-AuThOrIzAtIoN" to "test-only", "User-Agent" to "PF-test",
            ))
            Probe(transport).probe(server.url("/f/headers/100"))
            assertTrue(observed)
        }
    }

    @Test
    fun singleStreamIsByteExactAndCounted() {
        FaultServer().use { server ->
            val size = 3 * MIB + 5
            val counted = AtomicLong()
            val t = DecoratingTransport(OkHttpTransport(OkHttpClient(), readTimeoutMs = 5_000), mapOf("User-Agent" to "PF-test"), onBytes = { counted.addAndGet(it.toLong()) })
            val out = File(dir, "s.bin")
            val r = FileChannelStorage.open(out).use { SingleStreamDownloader(server.url("/f/ss/$size?ignorerange=1"), t, it).run() }
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertEquals(size, r.totalSize)
            assertEquals(size, counted.get())
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
        }
    }

    @Test
    fun throttledTransportRespectsLimitAndProbeReportsFinalUrl() {
        FaultServer().use { server ->
            val size = 1 * MIB
            val limiter = RateLimiter(2 * MIB)
            val t = DecoratingTransport(OkHttpTransport(OkHttpClient(), readTimeoutMs = 5_000), limiters = listOf(limiter))
            val target = server.url("/f/thr/$size")
            val p = Probe(t).probe(server.url("/r?to=" + java.net.URLEncoder.encode(target, "UTF-8")))
            assertEquals(206, p.code)
            assertEquals(target, p.finalUrl)
            val out = File(dir, "t.bin")
            val t0 = System.nanoTime()
            val r = FileChannelStorage.open(out).use { SingleStreamDownloader(target, t, it).run() }
            val secs = (System.nanoTime() - t0) / 1e9
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertTrue(secs >= 0.35, "1 MiB at 2 MiB/s took only $secs s")
        }
    }
}
