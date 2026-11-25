package com.powerfast.core.r2

import com.powerfast.core.r2.http.RequestHeaders
import com.powerfast.core.r2.integrity.DigestHeaders
import com.powerfast.core.r2.mirror.MirrorStrategy
import com.powerfast.core.r2.mirror.ServerStats
import com.powerfast.core.r2.net.MultiNetwork
import com.powerfast.core.r2.retry.AdaptiveConcurrency
import com.powerfast.core.r2.transport.AdaptiveGateTransport
import com.powerfast.core.r2.transport.ChallengeAuthTransport
import com.powerfast.core.r2.transport.ChunkedRangeTransport
import com.powerfast.core.r2.transport.MirrorTransport
import com.powerfast.core.r2.transport.MultiNetworkTransport
import com.powerfast.core.r2.transport.PolicyHeadersTransport
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.Closeable
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class R2TransportsTest {
    /** Records requests; answers with [answer]. */
    private class Fake(val answer: (TransportRequest) -> Triple<Int, Map<String, List<String>>, ByteArray> = { Triple(206, emptyMap(), ByteArray(0)) }) : Transport {
        val seen = CopyOnWriteArrayList<TransportRequest>()
        val closed = AtomicInteger()

        override fun newCall(request: TransportRequest): TransportCall = object : TransportCall {
            override fun execute(): TransportResponse {
                seen += request
                val (code, headers, body) = answer(request)
                if (code < 0) throw IOException("connect failed")
                return TransportResponse(code, "http/1.1", headers, ByteArrayInputStream(body), Closeable { closed.incrementAndGet() }, request.url)
            }

            override fun cancel() {}
        }
    }

    private fun seg(url: String = "https://a.example/f", start: Long? = 0, end: Long? = null, index: Int = 0, headers: Map<String, String> = emptyMap(), ifRange: String? = null) =
        TransportRequest(url, start, end, ifRange, index, headers)

    @Test
    fun chunkedRangesAreBounded() {
        val f = Fake()
        val t = ChunkedRangeTransport(f, 1L shl 20)
        t.newCall(seg(start = 100, end = 10_000_000)).execute()
        t.newCall(seg(start = 100, end = 500)).execute()
        t.newCall(seg(start = 100, end = null)).execute()
        t.newCall(seg(start = 0, end = null, index = -1)).execute() // the probe is not cut
        t.newCall(seg(start = null)).execute()
        assertEquals(listOf(100L + (1L shl 20) - 1, 500L, 100L + (1L shl 20) - 1, null, null), f.seen.map { it.rangeEndInclusive })
        val off = Fake(); ChunkedRangeTransport(off, 0).newCall(seg(start = 5, end = 99_999_999)).execute()
        assertEquals(99_999_999L, off.seen[0].rangeEndInclusive)
    }

    @Test
    fun policyHeaders() {
        val f = Fake()
        val t = PolicyHeadersTransport(f, RequestHeaders.Options(noCache = true, referer = "https://ref.example/"), DigestHeaders.Mode.LEGACY)
        t.newCall(seg(index = -1, headers = mapOf("User-Agent" to "Mine/1"))).execute()
        t.newCall(seg(index = 2, headers = mapOf("Accept-Encoding" to "gzip"))).execute()
        val probe = f.seen[0].headers
        assertEquals("Mine/1", probe["User-Agent"]); assertEquals("identity", probe["Accept-Encoding"]); assertEquals("no-cache", probe["Cache-Control"])
        assertEquals("https://ref.example/", probe["Referer"]); assertTrue(probe.containsKey("Want-Digest"))
        val segH = f.seen[1].headers
        assertEquals("identity", segH["Accept-Encoding"]); assertFalse(segH.containsKey("Want-Digest")); assertEquals(RequestHeaders.CHROME_ANDROID_UA, segH["User-Agent"])
    }

    @Test
    fun mirrorsShareSegmentsAndFailOver() {
        val primary = "https://a.example/f"
        val f = Fake { r -> if (r.url.contains("bad")) Triple(-1, emptyMap(), ByteArray(0)) else Triple(206, emptyMap(), ByteArray(100_000)) }
        var now = 0L
        val stats = ServerStats()
        val t = MirrorTransport(f, primary, listOf("https://b.example/f", "https://bad.example/f"), MirrorStrategy.IN_ORDER, stats, maxPerServer = 1, clockMs = { now })
        // probe → primary only
        t.newCall(seg(primary, index = -1, ifRange = "\"e\"")).execute().close()
        assertEquals(primary, f.seen[0].url); assertEquals("\"e\"", f.seen[0].ifRange)
        // three segments in flight: one per server (maxPerServer = 1)
        val r1 = t.newCall(seg(primary, index = 0, ifRange = "\"e\"")).execute()
        val r2 = t.newCall(seg(primary, index = 1, ifRange = "\"e\"")).execute()
        assertEquals(primary, f.seen[1].url); assertEquals("\"e\"", f.seen[1].ifRange)
        assertEquals("https://b.example/f", f.seen[2].url); assertNull(f.seen[2].ifRange) // validators are per server
        var failed = false
        try { t.newCall(seg(primary, index = 2)).execute() } catch (e: IOException) { failed = true }
        assertTrue(failed); assertEquals(1, t.failuresOf("https://bad.example/f"))
        r1.body.readBytes(); now = 1000; r1.close(); r2.close()
        assertEquals(100_000L, stats.get("a.example", "https")!!.multiSpeed)
        assertNull(stats.get("b.example", "https")) // closed without reading: no speed sample
        // slots were released: the next call goes to the primary again
        t.newCall(seg(primary, index = 3)).execute().close()
        assertEquals(primary, f.seen.last().url)
        // a request for another URL (a redirect target, say) is passed through untouched
        t.newCall(seg("https://other.example/x", index = 4)).execute().close()
        assertEquals("https://other.example/x", f.seen.last().url)
    }

    @Test
    fun multiNetworkRouting() {
        val wifi = Fake(); val cell = Fake()
        val t = MultiNetworkTransport(mapOf("w" to wifi, "c" to cell), listOf(MultiNetwork.Share("w", 3), MultiNetwork.Share("c", 1)))
        for (i in -1..7) t.newCall(seg(index = i)).execute()
        assertEquals(listOf(-1, 0, 1, 2, 4, 5, 6), wifi.seen.map { it.segmentIndex }); assertEquals(listOf(3, 7), cell.seen.map { it.segmentIndex })
        assertTrue(runCatching { MultiNetworkTransport(mapOf("w" to wifi), listOf(MultiNetwork.Share("x", 1))) }.isFailure)
    }

    @Test
    fun authorizationOnlyAfterChallenge() {
        val f = Fake { r ->
            val auth = r.headers["Authorization"]
            if (auth == "Basic dXNlcjo=") Triple(206, emptyMap(), ByteArray(1)) else Triple(401, mapOf("www-authenticate" to listOf("Basic realm=\"r\"")), ByteArray(0))
        }
        val t = ChallengeAuthTransport(f, "a.example", "user", null)
        assertEquals(206, t.newCall(seg()).execute().code)
        assertEquals(2, f.seen.size); assertNull(f.seen[0].headers["Authorization"]); assertEquals("Basic dXNlcjo=", f.seen[1].headers["Authorization"]); assertEquals(1, f.closed.get())
        // remembered: the next request carries it at once
        assertEquals(206, t.newCall(seg(index = 1)).execute().code); assertEquals(3, f.seen.size)
        // never to another host, never Basic over plain http, and wrong credentials are not retried in a loop
        t.newCall(seg("https://evil.example/f")).execute(); assertNull(f.seen.last().headers["Authorization"])
        val clear = Fake { Triple(401, mapOf("WWW-Authenticate" to listOf("Basic realm=\"r\"")), ByteArray(0)) }
        assertEquals(401, ChallengeAuthTransport(clear, "a.example", "user", "pw").newCall(seg("http://a.example/f")).execute().code); assertEquals(1, clear.seen.size)
        val wrong = Fake { Triple(401, mapOf("WWW-Authenticate" to listOf("Basic realm=\"r\"")), ByteArray(0)) }
        val w = ChallengeAuthTransport(wrong, "a.example", "user", "bad")
        assertEquals(401, w.newCall(seg()).execute().code); assertEquals(2, wrong.seen.size)
        assertEquals(401, w.newCall(seg()).execute().code); assertEquals(3, wrong.seen.size)
    }

    @Test
    fun digestChallengeIsAnswered() {
        val f = Fake { r ->
            val a = r.headers["Authorization"]
            if (a != null && a.startsWith("Digest ") && a.contains("uri=\"/dir/index.html?x=1\"") && a.contains("nc=00000001") && a.contains("algorithm=SHA-256")) Triple(206, emptyMap(), ByteArray(1))
            else Triple(401, mapOf("WWW-Authenticate" to listOf("Digest realm=\"r\", qop=\"auth\", algorithm=SHA-256, nonce=\"n1\"")), ByteArray(0))
        }
        val t = ChallengeAuthTransport(f, "a.example", "Mufasa", "Circle of Life", cnonce = { "c" })
        assertEquals(206, t.newCall(seg("http://a.example/dir/index.html?x=1")).execute().code) // Digest is allowed without TLS
        assertFalse(f.seen[1].headers.getValue("Authorization").contains("Circle"))
    }

    @Test
    fun adaptiveGateLimitsAndReacts() {
        val entered = AtomicInteger()
        val f = Fake { r -> entered.incrementAndGet(); Triple(if (r.url.contains("busy")) 429 else 206, emptyMap(), ByteArray(0)) }
        var now = 100_000L
        val gate = AdaptiveGateTransport(f, AdaptiveConcurrency(min = 1, max = 2, start = 2, holdMs = 1_000, increaseEveryMs = 1_000), clockMs = { now }, pollMs = 10)
        val a = gate.newCall(seg(index = 0)).execute()
        val b = gate.newCall(seg(index = 1)).execute()
        assertEquals(2, gate.activeCalls)
        val third = CountDownLatch(1)
        val th = Thread { gate.newCall(seg(index = 2)).execute().close(); third.countDown() }
        th.isDaemon = true; th.start()
        assertFalse(third.await(200, TimeUnit.MILLISECONDS)); assertEquals(2, entered.get()) // held back by the limit
        gate.newCall(seg(index = -1)).execute().close() // the probe is never held back
        a.close()
        assertTrue(third.await(2, TimeUnit.SECONDS)); b.close(); assertEquals(0, gate.activeCalls)
        // a 429 halves the limit
        now += 10_000
        gate.newCall(seg("https://a.example/busy", index = 3)).execute().close()
        assertEquals(1, gate.limit)
        // a waiting call can be cancelled
        val hold = gate.newCall(seg(index = 4)).execute()
        val waiting = gate.newCall(seg(index = 5))
        val failed = CountDownLatch(1)
        val t2 = Thread { try { waiting.execute() } catch (e: IOException) { failed.countDown() } }
        t2.isDaemon = true; t2.start()
        Thread.sleep(100); waiting.cancel()
        assertTrue(failed.await(2, TimeUnit.SECONDS)); hold.close(); assertEquals(0, gate.activeCalls)
    }
}
