package com.powerfast.core.unique

import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/** R06, R04 and R02 against an in-memory server whose speed can differ per request. */
@Timeout(value = 60, unit = TimeUnit.SECONDS)
class HedgeAndLanesTest {
    @TempDir lateinit var dir: File
    private val mib = 1 shl 20

    /** [bytesPerSecond] of each request (0 = as fast as possible); [maxOpen] connections, more get a 429. */
    private class Server(val size: Int, val maxOpen: Int = 99, val bytesPerSecond: (TransportRequest) -> Long = { 0 }) : Transport {
        val open = AtomicInteger()
        val peak = AtomicInteger()
        val refused = AtomicInteger()
        val sent = AtomicLong()

        override fun newCall(request: TransportRequest) = object : TransportCall {
            @Volatile var cancelled = false
            override fun execute(): TransportResponse {
                val start = (request.rangeStart ?: 0).toInt()
                val end = (request.rangeEndInclusive ?: (size - 1L)).toInt()
                val rate = bytesPerSecond(request)
                val probe = request.segmentIndex < 0
                if (!probe) {
                    val n = open.incrementAndGet()
                    if (n > maxOpen) {
                        open.decrementAndGet()
                        refused.incrementAndGet()
                        return TransportResponse(429, "h", emptyMap(), InputStream.nullInputStream(), {})
                    }
                    peak.accumulateAndGet(n, ::maxOf)
                }
                val body = object : InputStream() {
                    var pos = start
                    override fun read(): Int = throw UnsupportedOperationException()
                    override fun read(b: ByteArray, off: Int, len: Int): Int {
                        if (cancelled) throw IOException("cancelled")
                        if (pos > end) return -1
                        var n = minOf(len, end - pos + 1)
                        if (rate > 0) {
                            n = minOf(n, 8192)
                            Thread.sleep(maxOf(1, n * 1000L / rate))
                        }
                        for (i in 0 until n) b[off + i] = at(pos + i)
                        pos += n
                        sent.addAndGet(n.toLong())
                        return n
                    }
                }
                val closed = java.util.concurrent.atomic.AtomicBoolean()
                return TransportResponse(
                    206, "h", mapOf("ETag" to listOf("\"v\""), "Content-Range" to listOf("bytes $start-$end/$size")), body,
                    { if (!probe && closed.compareAndSet(false, true)) open.decrementAndGet() },
                )
            }

            override fun cancel() { cancelled = true }
        }

        companion object {
            fun at(i: Int): Byte = (i * 31 + i / 4093).toByte()
        }
    }

    private fun get(t: Transport, config: DownloadConfig, listener: DownloadListener = object : DownloadListener {}, size: Int): SegmentedDownloader {
        val out = File(dir, "f")
        FileChannelStorage.open(out).use { st ->
            val d = SegmentedDownloader("t", "http://x/f", t, st, FileJournal(File(dir, "j"), "t"), config, listener)
            val r = d.run()
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertArrayEquals(ByteArray(size) { Server.at(it) }, out.readBytes())
            return d
        }
    }

    @Test fun `a backup connection finishes the piece that got stuck on a slow connection`() {
        val size = 4 * mib
        // Only the first connection for the last quarter is slow (20 KiB/s): alone it would need about 50 s.
        val slowUsed = AtomicInteger()
        val s = Server(size) { r -> if (r.rangeStart == 3L * mib && slowUsed.getAndIncrement() == 0) 20_480 else 0 }
        val t0 = System.nanoTime()
        val d = get(s, DownloadConfig(connections = 4, hedgeTail = true, hedgeAfterMs = 300), size = size)
        val ms = (System.nanoTime() - t0) / 1_000_000
        assertEquals(1, d.hedges)
        assertEquals(1, d.hedgesWon)
        assertTrue(ms < 10_000, "took $ms ms")
        assertTrue(s.sent.get() < size + mib, "extra data stays under one piece: ${s.sent.get() - size}")
    }

    @Test fun `no backup when every connection is fast`() {
        val size = 8 * mib
        val s = Server(size)
        assertEquals(0, get(s, DownloadConfig(connections = 4, hedgeTail = true), size = size).hedges)
        assertEquals(size.toLong(), s.sent.get())
    }

    @Test fun `a backup that fails does not disturb the download`() {
        val size = 2 * mib
        val inner = Server(size) { if (it.segmentIndex == 1) 400_000 else 0 }
        val t = object : Transport {
            override fun newCall(request: TransportRequest): TransportCall {
                if (request.segmentIndex >= 2) return object : TransportCall {
                    override fun execute(): TransportResponse = throw IOException("no route")
                    override fun cancel() = Unit
                }
                return inner.newCall(request)
            }
        }
        val d = get(t, DownloadConfig(connections = 2, hedgeTail = true, hedgeAfterMs = 200), size = size)
        assertEquals(1, d.hedges)
        assertEquals(0, d.hedgesWon)
    }

    @Test fun `the download shrinks to what the server accepts and reports it`() {
        val size = 8 * mib
        val s = Server(size, maxOpen = 2) { 4_000_000 }
        val seen = java.util.Collections.synchronizedList(ArrayList<Int>())
        val memory = HostMemory()
        get(
            s, DownloadConfig(connections = 8, shrinkOnRefusal = true, hedgeTail = true, maxRetriesPerSegment = 3, retryBackoffMs = 10, maxRetryAfterMs = 50),
            object : DownloadListener {
                override fun onRefused(code: Int, activeConnections: Int) { seen += activeConnections; memory.refused("x", activeConnections) }
            },
            size,
        )
        assertTrue(s.refused.get() in 1..12, "refusals: ${s.refused.get()}")
        assertTrue(seen.isNotEmpty() && seen.all { it > 1 })
        assertTrue(memory.cap("x")!! in 1..7)
    }

    @Test fun `pieces go over both paths and the cap of the second one holds`() {
        val size = 24 * mib
        val wifi = Server(size) { 3_000_000 }
        val mobile = Server(size) { 3_000_000 }
        val cap = DataCap(4L * mib, "m", 0) { "m" }
        val memory = HostMemory()
        val lanes = listOf(
            Lane("wifi") { wifi },
            Lane("mobile", maxCalls = 2, budget = { cap.left() }) { mobile.takeIf { cap.allows() } },
        )
        val t = LaneTransport(lanes, { memory.pathSpeed("x", it) }, { n, b -> if (n == "mobile") cap.add(b.toLong()) }, { n, v -> memory.measuredPath("x", n, v) })
        get(t, DownloadConfig(connections = 6, maxRetriesPerSegment = 6, retryBackoffMs = 10), size = size)
        assertTrue(mobile.sent.get() > mib, "mobile carried ${mobile.sent.get()}")
        // Two connections may each finish the read they had started when the cap was reached.
        assertTrue(cap.usedBytes() <= 4L * mib + 2 * 64 * 1024, "used ${cap.usedBytes()}")
        assertTrue(memory.pathSpeed("x", "mobile")!! > 0)
        assertEquals(0, wifi.open.get() + mobile.open.get())
    }

    @Test fun `a second path that answers with an error never fails the download`() {
        val size = 6 * mib
        val wifi = Server(size) { 6_000_000 }
        val calls = AtomicInteger()
        val blocked = object : Transport {
            override fun newCall(request: TransportRequest) = object : TransportCall {
                override fun execute(): TransportResponse {
                    calls.incrementAndGet()
                    return TransportResponse(403, "h", emptyMap(), InputStream.nullInputStream(), {})
                }
                override fun cancel() = Unit
            }
        }
        val t = LaneTransport(listOf(Lane("wifi") { wifi }, Lane("mobile", 1) { blocked }), { null })
        get(t, DownloadConfig(connections = 4, maxRetriesPerSegment = 2, retryBackoffMs = 10), size = size)
        assertEquals(1, calls.get())
    }
}
