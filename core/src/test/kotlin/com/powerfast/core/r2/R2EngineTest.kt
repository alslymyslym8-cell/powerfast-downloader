package com.powerfast.core.r2

import com.powerfast.core.TestSupport
import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.r2.dns.DnsExchange
import com.powerfast.core.r2.dns.Resolver
import com.powerfast.core.r2.io.IoOptions
import com.powerfast.core.r2.retry.AdaptiveConcurrency
import com.powerfast.core.r2.transport.AdaptiveGateTransport
import com.powerfast.core.r2.transport.ChunkedRangeTransport
import com.powerfast.core.r2.transport.PolicyHeadersTransport
import com.powerfast.core.r2.transport.R2OkHttp
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.testserver.FaultServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/** The R2a transport decorators under the real segmented engine, against the fault-injection server. */
@Timeout(value = 120, unit = TimeUnit.SECONDS)
class R2EngineTest {
    @TempDir lateinit var dir: File

    @Test
    fun chunkedPolicyAndGateStillGiveAByteExactFile() {
        FaultServer().use { server ->
            val size = 6 * MIB + 321
            val client = R2OkHttp.apply(OkHttpClient.Builder(), IoOptions(connectTimeoutMs = 5_000, ioTimeoutMs = 5_000, socketReceiveBufferBytes = 256 * 1024)).build()
            val gate = AdaptiveGateTransport(OkHttpTransport(client, readTimeoutMs = 5_000), AdaptiveConcurrency(min = 1, max = 4, start = 2))
            val transport = PolicyHeadersTransport(ChunkedRangeTransport(gate, 512L * 1024))
            val (r, out) = TestSupport.download(dir, server.url("/f/r2chunk/$size"), transport, DownloadConfig(connections = 4, checkpointIntervalMs = 200))
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
            assertEquals(0, gate.activeCalls)
        }
    }

    @Test
    fun customResolverIsUsedForDirectConnectionsOnly() {
        var asked = 0
        val failing = Resolver(listOf(DnsExchange { asked++; throw IOException("no DNS in this test") }))
        val direct = R2OkHttp.apply(OkHttpClient.Builder(), resolver = failing).build()
        assertTrue(runCatching { direct.dns.lookup("host.invalid") }.isFailure)
        assertEquals(1, asked)
        // proxied: the builder's DNS is left alone, so the proxy route's remote resolution stays in charge
        val proxied = R2OkHttp.apply(OkHttpClient.Builder(), resolver = failing, proxied = true).build()
        assertTrue(proxied.dns === okhttp3.Dns.SYSTEM)
    }
}
