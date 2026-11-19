package com.powerfast.core.ot

import com.powerfast.core.TestSupport
import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.ProxyUnsupportedException
import com.powerfast.testserver.FaultServer
import com.powerfast.testserver.Socks5TestServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * OT-3 (ADR-019, SR-7): proxy set for probe, segments, a redirect to another host, DNS and retries.
 * Pass: 0 direct connections and 0 local DNS resolutions of target names; any unsupported case refuses.
 */
@Timeout(value = 120, unit = TimeUnit.SECONDS)
class OT3ProxyBypassTest {
    @TempDir lateinit var dir: File

    @Test
    fun probeSegmentsRedirectAndRetriesAllUseTheProxy() {
        FaultServer().use { a ->
            FaultServer().use { b ->
                Socks5TestServer(null, null).use { socks ->
                    val size = 8 * MIB
                    // Host A (127.0.0.1) redirects to host B under another name (localhost); B cuts one segment response once → engine retry.
                    // dropOnceAt only hits ranged responses starting above 0, so the probe (bytes=0-) cannot use it up (IR-10 #1).
                    val target = "http://localhost:${b.port()}/f/ot3/$size?dropOnceAt=3000000"
                    val url = a.url("/r?to=" + URLEncoder.encode(target, Charsets.UTF_8))
                    val t = OkHttpTransport(OkHttpClient(), ProxyRoute.Socks5("127.0.0.1", socks.port()))
                    val (r, out) = TestSupport.download(dir, url, t, DownloadConfig(retryBackoffMs = 50, checkpointIntervalMs = 200))
                    assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
                    assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
                    println("OT-3: proxy destinations=${socks.destinations.toSet()} upstream=${socks.upstreamConnects} A=${a.connections} B=${b.connections} retries=${r.retries}")
                    assertTrue(a.stat("redirect") >= 1, "redirect exercised")
                    assertEquals(1L, b.stat("inj_drop_once"), "one response was cut")
                    assertTrue(r.retries >= 1, "retry exercised")
                    assertEquals(a.connections.get() + b.connections.get(), socks.upstreamConnects.get(), "0 direct connections")
                    assertEquals(0L, socks.ipRequests.get(), "target names resolved by the proxy, not locally (0 local DNS)")
                    assertTrue(socks.destinations.any { it == "127.0.0.1:${a.port()}" })
                    assertTrue(socks.destinations.any { it == "localhost:${b.port()}" })
                }
            }
        }
    }

    @Test
    fun unsupportedProxyTypeRefusesInsteadOfConnectingDirectly() {
        assertThrows(ProxyUnsupportedException::class.java) {
            OkHttpTransport(OkHttpClient(), ProxyRoute.Socks4("127.0.0.1", 1080))
        }
    }
}
