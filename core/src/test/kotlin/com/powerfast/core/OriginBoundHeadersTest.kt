package com.powerfast.core

import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.util.UrlKey
import com.sun.net.httpserver.HttpServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference

class OriginBoundHeadersTest {
    @Test fun schemeHostAndEffectivePortDetermineCredentialScope() {
        assertTrue(UrlKey.sameOrigin("https://EXAMPLE.com/a", "https://example.com:443/b"))
        assertFalse(UrlKey.sameOrigin("https://example.com/a", "http://example.com/a"))
        assertFalse(UrlKey.sameOrigin("https://example.com/a", "https://example.com:8443/a"))
        assertFalse(UrlKey.sameOrigin("https://example.com/a", "https://sub.example.com/a"))
    }

    @Test fun redirectToAnotherPortDropsManualSiteCredentials() {
        val origin = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val other = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val first = AtomicReference<String?>()
        val redirected = AtomicReference<String?>()
        val redirectedAuthorization = AtomicReference<String?>()
        origin.createContext("/file") { exchange ->
            first.set(exchange.requestHeaders.getFirst("Cookie"))
            exchange.responseHeaders.set("Location", "http://127.0.0.1:${other.address.port}/file")
            exchange.sendResponseHeaders(302, -1)
            exchange.close()
        }
        other.createContext("/file") { exchange ->
            redirected.set(exchange.requestHeaders.getFirst("Cookie"))
            redirectedAuthorization.set(exchange.requestHeaders.getFirst("Authorization"))
            exchange.sendResponseHeaders(200, -1)
            exchange.close()
        }
        origin.start()
        other.start()
        try {
            val request = TransportRequest("http://127.0.0.1:${origin.address.port}/file",
                headers = mapOf("Cookie" to "session=test", "Authorization" to "Bearer test"))
            OkHttpTransport(OkHttpClient()).newCall(request).execute().use { assertEquals(200, it.code) }
            assertEquals("session=test", first.get())
            assertNull(redirected.get())
            assertNull(redirectedAuthorization.get())
        } finally {
            origin.stop(0)
            other.stop(0)
        }
    }
}
