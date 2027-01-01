package com.powerfast.core.security

import com.powerfast.core.net.CredentialScope
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.TransportRequest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import java.util.concurrent.TimeUnit

/** SECURITY audit (D-114): Cookie/Authorization never follow a redirect or a playlist entry to another site. */
class CredentialScopeTest {

    @Test
    fun siteApproximation() {
        assertEquals("example.com", CredentialScope.site("cdn.www.Example.COM."))
        assertEquals("example.co.uk", CredentialScope.site("a.b.example.co.uk"))
        assertEquals("10.0.0.1", CredentialScope.site("10.0.0.1"))
        assertTrue(CredentialScope.sameSite("www.example.com", "cdn.example.com"))
        assertFalse(CredentialScope.sameSite("example.com", "example.net"))
        assertFalse(CredentialScope.sameSite("evil.co.uk", "bank.co.uk"))
        // Multi-tenant hosting: exact host only.
        assertFalse(CredentialScope.sameSite("a.cloudfront.net", "b.cloudfront.net"))
        assertTrue(CredentialScope.sameSite("a.cloudfront.net", "a.cloudfront.net"))
    }

    @Test
    fun scopedHeadersDropSecretsForOtherSitesAndDowngrades() {
        val h = CredentialScope.bind("https://video.example.com/master.m3u8", mapOf("Cookie" to "s=1", "Authorization" to "Bearer x", "Referer" to "https://example.com/"))
        val same = CredentialScope.scoped("https://cdn.example.com/seg1.ts", h)
        assertEquals("s=1", same["Cookie"])
        assertEquals("Bearer x", same["Authorization"])
        assertNull(same[CredentialScope.ORIGIN_HEADER])
        val other = CredentialScope.scoped("https://tracker.evil.test/seg1.ts", h)
        assertNull(other["Cookie"])
        assertNull(other["Authorization"])
        assertEquals("https://example.com/", other["Referer"])
        val downgrade = CredentialScope.scoped("http://video.example.com/seg1.ts", h)
        assertNull(downgrade["Cookie"])
        // Without a bound origin nothing changes.
        val plain = mapOf("Cookie" to "s=1")
        assertEquals(plain, CredentialScope.scoped("https://anything.test/", plain))
    }

    @Test
    @Timeout(30, unit = TimeUnit.SECONDS)
    fun cookieIsNotForwardedOnCrossSiteRedirect() {
        val target = MockWebServer()
        val origin = MockWebServer()
        target.start()
        origin.start()
        try {
            // 127.0.0.1 and localhost are different sites for the guard.
            target.enqueue(MockResponse.Builder().code(200).body("file").build())
            origin.enqueue(MockResponse.Builder().code(302).addHeader("Location", "http://localhost:${target.port}/file").build())
            val t = OkHttpTransport(OkHttpClient())
            t.newCall(TransportRequest("http://127.0.0.1:${origin.port}/start", headers = mapOf("Cookie" to "session=secret", "Authorization" to "Basic abc", "User-Agent" to "pf"))).execute().use { r ->
                assertEquals(200, r.code)
            }
            val first = origin.takeRequest()
            assertEquals("session=secret", first.headers["Cookie"])
            val second = target.takeRequest()
            assertNull(second.headers["Cookie"])
            assertNull(second.headers["Authorization"])
            assertEquals("pf", second.headers["User-Agent"])
            assertNull(second.headers[CredentialScope.ORIGIN_HEADER])
        } finally {
            origin.close()
            target.close()
        }
    }

    @Test
    @Timeout(30, unit = TimeUnit.SECONDS)
    fun markerHeaderIsNeverSent() {
        val server = MockWebServer()
        server.start()
        try {
            server.enqueue(MockResponse.Builder().code(200).body("x").build())
            val url = "http://127.0.0.1:${server.port}/a"
            OkHttpTransport(OkHttpClient()).newCall(TransportRequest(url, headers = CredentialScope.bind(url, mapOf("Cookie" to "k=v")))).execute().use { }
            val r = server.takeRequest()
            assertEquals("k=v", r.headers["Cookie"])
            assertNull(r.headers[CredentialScope.ORIGIN_HEADER])
        } finally {
            server.close()
        }
    }
}
