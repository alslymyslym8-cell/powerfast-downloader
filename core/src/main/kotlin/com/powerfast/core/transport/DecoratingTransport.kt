package com.powerfast.core.transport

import com.powerfast.core.engine.RateLimiter
import java.io.FilterInputStream
import java.io.InputStream

/**
 * Adds per-task request headers (Referer, Cookie, User-Agent, Authorization; A-0268…A-0275) to every call,
 * throttles response bodies through [limiters] (task limiter, then global; ADR-017), and reports every body
 * byte to [onBytes] (live speed). Range and If-Range set by the engine always win over user headers.
 */
class DecoratingTransport(
    private val inner: Transport,
    private val headers: Map<String, String> = emptyMap(),
    private val limiters: List<RateLimiter> = emptyList(),
    private val onBytes: (Int) -> Unit = {},
) : Transport {
    override fun newCall(request: TransportRequest): TransportCall {
        val merged = LinkedHashMap<String, String>()
        headers.forEach { (k, v) -> if (!isReserved(k)) merged[k] = v }
        merged.putAll(request.headers)
        val call = inner.newCall(request.copy(headers = merged))
        return object : TransportCall {
            @Volatile private var cancelled = false

            override fun execute(): TransportResponse {
                val r = call.execute()
                return r.withBody(ThrottledStream(r.body, limiters, onBytes) { cancelled })
            }

            override fun cancel() {
                cancelled = true
                call.cancel()
            }
        }
    }

    private class ThrottledStream(
        input: InputStream,
        private val limiters: List<RateLimiter>,
        private val onBytes: (Int) -> Unit,
        private val stopped: () -> Boolean,
    ) : FilterInputStream(input) {
        override fun read(): Int {
            val one = ByteArray(1)
            val n = read(one, 0, 1)
            return if (n <= 0) -1 else one[0].toInt() and 0xFF
        }

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (len == 0) return 0
            val active = limiters.filter { !it.unlimited }
            val granted = ArrayList<Pair<RateLimiter, Int>>(active.size)
            var want = len
            for (l in active) {
                val g = l.acquire(want, stopped)
                granted += l to g
                want = minOf(want, g)
            }
            val n = super.read(b, off, want)
            val used = n.coerceAtLeast(0)
            granted.forEach { (l, g) -> l.refund(g - used) }
            if (n > 0) onBytes(n)
            return n
        }
    }

    companion object {
        private val RESERVED = setOf("range", "if-range", "host", "content-length", "transfer-encoding", "connection")

        fun isReserved(name: String): Boolean = name.trim().lowercase() in RESERVED
    }
}
