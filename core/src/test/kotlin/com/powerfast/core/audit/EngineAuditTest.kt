package com.powerfast.core.audit

import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadResult
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.FailReason
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.TimeUnit

/** Regression tests for docs/audit/ENGINE.md (audit D-114). */
@Timeout(value = 60, unit = TimeUnit.SECONDS)
class EngineAuditTest {
    @TempDir lateinit var dir: File

    private val mib = 1L shl 20

    /** In-memory server: [ranges] = 206 with Content-Range and a strong ETag; [bodyLen] = length of a plain 200. */
    private open class Fake(
        val total: Long,
        val bodyLen: Long,
        val ranges: Boolean,
        val cutAt: Long = Long.MAX_VALUE,
        val segmentCode: Int = 206,
        val sendLength: Boolean = true,
    ) : Transport {
        @Volatile var calls = 0

        override fun newCall(request: TransportRequest): TransportCall = object : TransportCall {
            override fun execute(): TransportResponse {
                calls++
                val start = request.rangeStart ?: 0
                val probe = request.segmentIndex == -1
                val h = HashMap<String, List<String>>()
                h["ETag"] = listOf("\"x\"")
                val code: Int
                val len: Long
                if (ranges && request.rangeStart != null) {
                    code = if (probe) 206 else segmentCode
                    val end = request.rangeEndInclusive ?: (total - 1)
                    len = end - start + 1
                    h["Content-Range"] = listOf("bytes $start-$end/$total")
                } else {
                    code = 200
                    len = if (probe) total else bodyLen
                }
                if (sendLength || probe) h["Content-Length"] = listOf(len.toString())
                val limit = minOf(len, cutAt)
                val body = object : InputStream() {
                    var pos = 0L
                    override fun read(): Int {
                        val b = ByteArray(1)
                        return if (read(b, 0, 1) < 0) -1 else b[0].toInt() and 0xff
                    }

                    override fun read(b: ByteArray, off: Int, l: Int): Int {
                        if (pos >= limit) {
                            if (limit < len) throw IOException("cut")
                            return -1
                        }
                        val n = minOf(l.toLong(), limit - pos).toInt()
                        for (i in 0 until n) b[off + i] = ((start + pos + i) % 251).toByte()
                        pos += n
                        return n
                    }
                }
                return TransportResponse(code, "http/1.1", h, body, Closeable {})
            }

            override fun cancel() {}
        }
    }

    private fun run(t: Transport, pre: ((File) -> Unit)? = null): Pair<DownloadResult, File> {
        val out = File(dir, "o.bin")
        pre?.invoke(out)
        val cfg = DownloadConfig(maxRetriesPerSegment = 3, retryBackoffMs = 1, checkpointIntervalMs = 100)
        val r = FileChannelStorage.open(out).use { SegmentedDownloader("t", "http://x/f", t, it, FileJournal(File(dir, "j"), "t"), cfg).run() }
        return r to out
    }

    /** ENGINE-2: without ranges a link that always drops used to restart forever; now the retry budget ends it. */
    @Test
    fun noRangesAlwaysCutEndsWithTooManyRetries() {
        val (r, _) = run(Fake(4 * mib, 4 * mib, ranges = false, cutAt = mib))
        assertEquals(DownloadStatus.FAILED, r.status)
        assertEquals(FailReason.TOO_MANY_RETRIES, r.reason)
    }

    /** ENGINE-3: a longer body than probed was cut at the old length and reported COMPLETE. */
    @Test
    fun noRangesLongerBodyIsResourceChanged() {
        assertEquals(FailReason.RESOURCE_CHANGED, run(Fake(4 * mib, 5 * mib, ranges = false)).first.reason)
        // Also without a Content-Length (chunked or unpacked by the transport).
        File(dir, "j").deleteRecursively()
        assertEquals(FailReason.RESOURCE_CHANGED, run(Fake(4 * mib, 5 * mib, ranges = false, sendLength = false)).first.reason)
    }

    @Test
    fun noRangesExactLengthCompletes() {
        val (r, out) = run(Fake(4 * mib, 4 * mib, ranges = false))
        assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
        assertEquals(4 * mib, out.length())
    }

    /** ENGINE-7: a 403 mid-transfer ends the task as an HTTP error at once (no retry loop as a network fault). */
    @Test
    fun forbiddenSegmentIsHttpError() {
        val t = Fake(8 * mib, 0, ranges = true, segmentCode = 403)
        val (r, _) = run(t)
        assertEquals(FailReason.HTTP_ERROR, r.reason)
        assertTrue(r.message!!.contains("HTTP 403"), r.message)
        assertTrue(t.calls <= 1 + 4, "no retries: ${t.calls} calls")
    }

    /** ENGINE-10: a longer leftover partial file is cut to the new size before a fresh plan. */
    @Test
    fun leftoverLongerFileIsTruncated() {
        val (r, out) = run(Fake(3 * mib, 0, ranges = true)) { it.writeBytes(ByteArray((5 * mib).toInt())) }
        assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
        assertEquals(3 * mib, out.length())
    }

    /** ENGINE-4: a RuntimeException in a worker ends the task (on Android an uncaught one kills the process). */
    @Test
    fun runtimeExceptionInWorkerFailsTask() {
        val bad = object : Transport {
            val inner = Fake(4 * mib, 0, ranges = true)
            override fun newCall(request: TransportRequest): TransportCall =
                if (request.segmentIndex >= 0) throw IllegalStateException("boom") else inner.newCall(request)
        }
        val (r, _) = run(bad)
        assertEquals(DownloadStatus.FAILED, r.status)
        assertTrue(r.message!!.contains("IllegalStateException"), r.message)
    }

    /** ENGINE-5: Cookie and custom headers never follow a redirect to another site; Authorization never to another host. */
    @Test
    fun crossSiteRedirectDropsCredentials() {
        MockWebServer().use { target ->
            MockWebServer().use { origin ->
                target.enqueue(MockResponse.Builder().code(200).body("ok").build())
                val loopback = java.net.InetAddress.getByName("127.0.0.1")
                target.start(loopback, 0)
                origin.start(loopback, 0)
                // 127.0.0.1 → localhost: another host for the guard.
                val to = "http://localhost:${target.port}/file"
                origin.enqueue(MockResponse.Builder().code(302).addHeader("Location", to).build())
                val t = OkHttpTransport(OkHttpClient())
                val req = TransportRequest(
                    url = "http://127.0.0.1:${origin.port}/start",
                    headers = mapOf("Cookie" to "sid=secret", "Authorization" to "Bearer x", "X-Api-Key" to "k", "User-Agent" to "ua"),
                )
                t.newCall(req).execute().use { assertEquals(200, it.code) }
                val first = origin.takeRequest()
                assertEquals("sid=secret", first.headers["Cookie"])
                assertEquals("identity", first.headers["Accept-Encoding"])
                val second = target.takeRequest()
                assertNull(second.headers["Cookie"])
                assertNull(second.headers["Authorization"])
                assertNull(second.headers["X-Api-Key"])
                assertEquals("ua", second.headers["User-Agent"])
            }
        }
    }

    @Test
    fun sameSiteRule() {
        // Integration R1: one guard; its site rule is CredentialScope.sameSite.
        val g = com.powerfast.core.net.CredentialScope
        assertTrue(g.sameSite("www.example.com", "dl.example.com"))
        assertTrue(g.sameSite("a.example.co.uk", "b.example.co.uk"))
        assertFalse(g.sameSite("evil.co.uk", "example.co.uk"))
        assertFalse(g.sameSite("example.com", "example.net"))
        assertFalse(g.sameSite("127.0.0.1", "localhost"))
        assertFalse(g.sameSite("10.0.0.1", "10.0.0.2"))
    }
}
