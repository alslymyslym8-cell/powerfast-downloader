package com.powerfast.core.ot

import com.powerfast.core.TestSupport
import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.testserver.FaultServer
import com.powerfast.testserver.Socks5TestServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * OT-2 (ADR-019): SOCKS5 with username/password through our own socket factory.
 * Pass: all bytes through the proxy, connections counted at the proxy; a wrong password is refused with an error.
 */
@Timeout(value = 120, unit = TimeUnit.SECONDS)
class OT2Socks5AuthTest {
    @TempDir lateinit var dir: File

    @Test
    fun allTrafficGoesThroughAuthenticatedProxy() {
        FaultServer().use { origin ->
            Socks5TestServer("pf-user", "pf-pass").use { socks ->
                val size = 8 * MIB
                val t = OkHttpTransport(OkHttpClient(), ProxyRoute.Socks5("127.0.0.1", socks.port(), "pf-user", "pf-pass"))
                val (r, out) = TestSupport.download(dir, origin.url("/f/ot2/$size"), t)
                assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
                assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
                println("OT-2: proxy accepted=${socks.accepted} authOk=${socks.authOk} upstream=${socks.upstreamConnects} origin conns=${origin.connections} bytes via proxy=${socks.bytesDown}")
                assertTrue(socks.accepted.get() >= 2)
                assertEquals(socks.accepted.get(), socks.authOk.get(), "every proxy connection authenticated")
                assertEquals(origin.connections.get(), socks.upstreamConnects.get(), "every origin connection came from the proxy")
                assertTrue(socks.bytesDown.get() >= size, "all body bytes passed through the proxy")
            }
        }
    }

    @Test
    fun wrongPasswordIsRefusedNotBypassed() {
        FaultServer().use { origin ->
            Socks5TestServer("pf-user", "pf-pass").use { socks ->
                val t = OkHttpTransport(OkHttpClient(), ProxyRoute.Socks5("127.0.0.1", socks.port(), "pf-user", "WRONG"))
                val (r, _) = TestSupport.download(dir, origin.url("/f/ot2b/${MIB}"), t)
                assertEquals(DownloadStatus.FAILED, r.status)
                assertTrue(socks.authFail.get() >= 1, "proxy saw the failed authentication")
                assertEquals(0L, origin.connections.get(), "no direct connection to the origin")
                println("OT-2 wrong password: ${r.reason} ${r.message}")
            }
        }
    }
}
