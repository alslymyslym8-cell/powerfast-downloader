package com.powerfast.core.unique

import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.atomic.AtomicInteger

/**
 * One network path for pieces of a download (R02, R34, X18). [transport] returns null while the path is not usable
 * (mobile data off, cap reached). [maxCalls] bounds the connections on this path, 0 = no bound.
 */
class Lane(
    val name: String,
    val maxCalls: Int = 0,
    /** Most bytes one request on this lane may ask for; 0 = no bound. Used to stay inside a data cap. */
    val budget: () -> Long = { Long.MAX_VALUE },
    val transport: () -> Transport?,
) {
    internal val open = AtomicInteger()
    internal val failures = AtomicInteger()
}

/**
 * Sends every piece of one download over the network path that should deliver it soonest. The choice uses the speed
 * per connection measured so far ([speedOf], filled from [HostMemory]) and the number of connections already open on
 * each path; a path without a measurement is tried once. A path that fails to answer is skipped for a while, so a
 * weak mobile signal never slows the download down. Requests without a range (the probe) always use the first lane.
 */
class LaneTransport(
    private val lanes: List<Lane>,
    private val speedOf: (String) -> Long?,
    private val onBytes: (lane: String, bytes: Int) -> Unit = { _, _ -> },
    private val onSpeed: (lane: String, bytesPerSecond: Long) -> Unit = { _, _ -> },
    private val nanos: () -> Long = System::nanoTime,
) : Transport {
    init {
        require(lanes.isNotEmpty()) { "at least one lane" }
    }

    internal fun choose(request: TransportRequest): Pair<Lane, Transport> {
        val first = lanes.first()
        val size = length(request)?.coerceAtLeast(1)
        val usable = if (size == null || request.segmentIndex < 0) listOf(first) else lanes
        var best: Triple<Lane, Transport, Double>? = null
        for (lane in usable) {
            val secondary = lane !== first
            if (secondary) {
                if (lane.failures.get() >= MAX_FAILURES) continue
                if (lane.maxCalls > 0 && lane.open.get() >= lane.maxCalls) continue
                if (lane.budget() < MIN_PIECE) continue
            }
            val t = lane.transport() ?: continue
            val known = speedOf(lane.name)
            // Connections are spread in proportion to the speed of each path; an unmeasured path is tried early.
            val perCall = (known ?: UNKNOWN_SPEED).coerceAtLeast(1).toDouble()
            val cost = (lane.open.get() + 1) / perCall
            if (best == null || cost < best.third) best = Triple(lane, t, cost)
        }
        best?.let { return it.first to it.second }
        return first to (first.transport() ?: throw IOException("no network path available"))
    }

    private fun length(r: TransportRequest): Long? {
        val s = r.rangeStart ?: return null
        val e = r.rangeEndInclusive ?: return null
        return e - s + 1
    }

    override fun newCall(request: TransportRequest): TransportCall {
        val (lane, transport) = synchronized(this) { choose(request).also { it.first.open.incrementAndGet() } }
        val secondary = lane !== lanes.first()
        // On the extra path only a limited piece is asked for; the engine then asks for the rest, and the path is
        // chosen again. So a slow path or a data cap never holds a large part of the file.
        val asked = if (!secondary) request else {
            val start = request.rangeStart!!
            val most = minOf(MAX_PIECE, lane.budget()).coerceAtLeast(1)
            request.copy(rangeEndInclusive = minOf(request.rangeEndInclusive!!, start + most - 1))
        }
        val call = try {
            transport.newCall(asked)
        } catch (e: Throwable) {
            lane.open.decrementAndGet()
            throw e
        }
        return LaneCall(lane, call, secondary)
    }

    private inner class LaneCall(private val lane: Lane, private val call: TransportCall, private val secondary: Boolean) : TransportCall {
        private val released = java.util.concurrent.atomic.AtomicBoolean()
        @Volatile private var cancelled = false

        private fun release() {
            if (released.compareAndSet(false, true)) lane.open.decrementAndGet()
        }

        override fun execute(): TransportResponse {
            val r = try {
                call.execute()
            } catch (e: IOException) {
                if (!cancelled) lane.failures.incrementAndGet()
                release()
                throw e
            }
            if (secondary && r.code != 206) {
                // The link may be tied to the first path's address, or the operator answers with its own page: this is a
                // fact about the path, not about the file, so it must not fail the download. The path is not used again.
                lane.failures.set(MAX_FAILURES)
                r.close()
                release()
                throw IOException("the ${lane.name} path answered HTTP ${r.code}")
            }
            lane.failures.set(0)
            val started = nanos()
            var moved = 0L
            val body = object : FilterInputStream(r.body) {
                override fun read(): Int {
                    val b = ByteArray(1)
                    return if (read(b, 0, 1) <= 0) -1 else b[0].toInt() and 0xFF
                }

                override fun read(b: ByteArray, off: Int, len: Int): Int {
                    if (secondary && lane.budget() <= 0) throw IOException("the data cap of the ${lane.name} path is reached")
                    val n = try {
                        super.read(b, off, len)
                    } catch (e: IOException) {
                        if (!cancelled) lane.failures.incrementAndGet()
                        throw e
                    }
                    if (n > 0) {
                        moved += n
                        onBytes(lane.name, n)
                    }
                    return n
                }
            }
            return Closing(r, body) {
                val ms = (nanos() - started) / 1_000_000
                if (ms >= MIN_MEASURE_MS && moved >= MIN_MEASURE_BYTES) onSpeed(lane.name, moved * 1000 / ms)
                release()
            }.response
        }

        override fun cancel() {
            cancelled = true
            call.cancel()
            // A call cancelled before execute() never returns a response to close.
            release()
        }
    }

    /** [r] with [body], running [after] once when the response is closed. */
    private class Closing(r: TransportResponse, body: InputStream, after: () -> Unit) {
        private val once = java.util.concurrent.atomic.AtomicBoolean()
        val response = TransportResponse(
            r.code, r.protocol, r.allHeaders(), body,
            {
                if (once.compareAndSet(false, true)) after()
                r.close()
            },
            r.finalUrl,
        )
    }

    companion object {
        const val MAX_FAILURES = 3
        const val MAX_PIECE = 16L shl 20
        const val MIN_PIECE = 256L * 1024
        const val MIN_MEASURE_MS = 500L
        const val MIN_MEASURE_BYTES = 128L * 1024
        /** Assumed speed of a path never used for this site: high enough to be tried, then replaced by a measurement. */
        const val UNKNOWN_SPEED = 4L * 1024 * 1024
    }
}
