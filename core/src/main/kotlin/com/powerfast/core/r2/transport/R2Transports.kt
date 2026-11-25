package com.powerfast.core.r2.transport

import com.powerfast.core.r2.http.RequestHeaders
import com.powerfast.core.r2.integrity.DigestHeaders
import com.powerfast.core.r2.mirror.MirrorSelector
import com.powerfast.core.r2.mirror.MirrorStrategy
import com.powerfast.core.r2.mirror.ServerStats
import com.powerfast.core.r2.net.HttpAuth
import com.powerfast.core.r2.net.MultiNetwork
import com.powerfast.core.r2.retry.AdaptiveConcurrency
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import java.io.Closeable
import java.io.IOException
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/*
 * R2a transport decorators. Each wraps the engine's [Transport], so the segmented engine needs no change:
 * they are stacked around OkHttpTransport by whoever builds a task's transport.
 */

/**
 * A-0033 fixed-size chunk requests: every ranged request is cut to at most [chunkBytes]. The engine already
 * treats a short 206 as "read to its end, then ask again", so a part becomes a chain of bounded requests.
 */
class ChunkedRangeTransport(private val inner: Transport, private val chunkBytes: Long) : Transport {
    override fun newCall(request: TransportRequest): TransportCall {
        val start = request.rangeStart
        if (start == null || chunkBytes <= 0 || request.segmentIndex < 0) return inner.newCall(request)
        val cap = start + chunkBytes.coerceAtLeast(MIN_CHUNK) - 1
        val end = request.rangeEndInclusive?.let { minOf(it, cap) } ?: cap
        return inner.newCall(request.copy(rangeEndInclusive = end))
    }

    companion object {
        const val MIN_CHUNK = 256L * 1024
    }
}

/**
 * S-0002 / A-0155 / FDM-0197 / A-0100: adds the policy headers (identity encoding on every ranged request,
 * no-cache, default User-Agent, Referer, Want-Digest). Headers already on the request win, except
 * Accept-Encoding on a ranged request.
 */
class PolicyHeadersTransport(
    private val inner: Transport,
    private val options: RequestHeaders.Options = RequestHeaders.Options(),
    private val digestMode: DigestHeaders.Mode = DigestHeaders.Mode.OFF,
) : Transport {
    override fun newCall(request: TransportRequest): TransportCall {
        val ranged = request.rangeStart != null
        val headers = LinkedHashMap(RequestHeaders.build(options, ranged, request.headers))
        // Want-Digest only on the probe: the answer describes the whole representation.
        if (request.segmentIndex < 0) DigestHeaders.requestHeaders(digestMode).forEach { (k, v) -> if (headers.keys.none { it.equals(k, true) }) headers[k] = v }
        return inner.newCall(request.copy(headers = headers))
    }
}

/**
 * A-0102 multi-source download with A-0104 strategies and A-0105 server profile: each segment call goes to
 * the mirror the selector picks; results feed the statistics. The caller must only list mirrors it has
 * verified to serve the same file (same length and validator, or verified bytes); If-Range is dropped for
 * other hosts because validators are per server, and the engine's Content-Range total check still applies.
 */
class MirrorTransport(
    private val inner: Transport,
    private val primaryUrl: String,
    mirrorUrls: List<String>,
    private val strategy: MirrorStrategy,
    private val stats: ServerStats,
    private val maxPerServer: Int,
    private val clockMs: () -> Long = System::currentTimeMillis,
    private val maxFailures: Int = 3,
) : Transport {
    private val urls = (listOf(primaryUrl) + mirrorUrls).distinct()
    private val inUse = ConcurrentHashMap<String, AtomicInteger>()
    private val failures = ConcurrentHashMap<String, AtomicInteger>()

    fun failuresOf(url: String): Int = failures[url]?.get() ?: 0

    private fun hostOf(url: String): Pair<String, String>? = try {
        val u = URI(url)
        u.host?.let { it.lowercase() to (u.scheme ?: "http").lowercase() }
    } catch (_: Exception) {
        null
    }

    @Synchronized
    private fun choose(): String {
        val list = urls.mapIndexed { i, u -> MirrorSelector.Mirror(u, i, failuresOf(u), inUse[u]?.get() ?: 0) }
        val pick = MirrorSelector.pick(list, strategy, stats, maxPerServer, maxFailures = maxFailures)
            ?: list.filter { it.failures < maxFailures }.minByOrNull { it.inUse }
            ?: list.first()
        inUse.getOrPut(pick.url) { AtomicInteger() }.incrementAndGet()
        return pick.url
    }

    private fun release(url: String) {
        inUse[url]?.decrementAndGet()
    }

    override fun newCall(request: TransportRequest): TransportCall {
        // The probe always asks the primary source.
        if (request.segmentIndex < 0 || request.url != primaryUrl) return inner.newCall(request)
        val url = choose()
        val sameHost = hostOf(url)?.first == hostOf(primaryUrl)?.first
        val call = inner.newCall(request.copy(url = url, ifRange = if (sameHost) request.ifRange else null))
        val released = AtomicBoolean(false)
        fun done() {
            if (released.compareAndSet(false, true)) release(url)
        }
        return object : TransportCall {
            override fun execute(): TransportResponse {
                val started = clockMs()
                val r = try {
                    call.execute()
                } catch (e: IOException) {
                    failures.getOrPut(url) { AtomicInteger() }.incrementAndGet()
                    hostOf(url)?.let { stats.recordError(it.first, it.second, clockMs() / 1000) }
                    done()
                    throw e
                }
                if (r.code !in 200..299) {
                    failures.getOrPut(url) { AtomicInteger() }.incrementAndGet()
                    hostOf(url)?.let { stats.recordError(it.first, it.second, clockMs() / 1000) }
                    done()
                    return r
                }
                val counter = CountingStream(r.body)
                return TransportResponse(r.code, r.protocol, r.allHeaders(), counter, Closeable {
                    r.close()
                    val ms = (clockMs() - started).coerceAtLeast(1)
                    if (counter.count >= MIN_SAMPLE_BYTES) hostOf(url)?.let { stats.recordSpeed(it.first, it.second, counter.count * 1000 / ms, true, clockMs() / 1000) }
                    done()
                }, r.finalUrl)
            }

            override fun cancel() {
                call.cancel()
                done()
            }
        }
    }

    private class CountingStream(input: java.io.InputStream) : java.io.FilterInputStream(input) {
        @Volatile var count = 0L

        override fun read(): Int = super.read().also { if (it >= 0) count++ }

        override fun read(b: ByteArray, off: Int, len: Int): Int = super.read(b, off, len).also { if (it > 0) count += it }
    }

    companion object {
        const val MIN_SAMPLE_BYTES = 64L * 1024
    }
}

/** A-0234 / A-0236: segment calls are spread over per-network transports by [shares]; the probe uses the first network. */
class MultiNetworkTransport(private val byNetwork: Map<String, Transport>, private val shares: List<MultiNetwork.Share>) : Transport {
    init {
        require(shares.isNotEmpty() && shares.all { it.networkId in byNetwork }) { "every share needs a transport" }
    }

    fun networkFor(segmentIndex: Int): String =
        if (segmentIndex < 0) shares.first().networkId else MultiNetwork.networkFor(segmentIndex, shares) ?: shares.first().networkId

    override fun newCall(request: TransportRequest): TransportCall = byNetwork.getValue(networkFor(request.segmentIndex)).newCall(request)
}

/**
 * A-0274 authorization only after a challenge (A-0284 per-download credentials, A-0286 empty password,
 * A-0244 Digest): the first request goes without credentials; a 401 with a challenge we can answer is
 * retried once with them. The answer for a host is remembered so later segment requests carry it at once.
 * Credentials are sent only to [credentialHost]; they never appear in logs or exceptions.
 */
class ChallengeAuthTransport(
    private val inner: Transport,
    private val credentialHost: String,
    private val user: String,
    private val password: String?,
    private val secureChannelOnlyBasic: Boolean = true,
    private val cnonce: () -> String = { java.util.UUID.randomUUID().toString().replace("-", "") },
) : Transport {
    @Volatile private var remembered: HttpAuth.Challenge? = null
    @Volatile private var rememberedPick: HttpAuth.Pick = HttpAuth.Pick.NONE
    private val nc = AtomicInteger(0)

    private fun authorization(url: String): String? {
        val ch = remembered ?: return null
        val path = try {
            URI(url).let { (it.rawPath?.ifEmpty { "/" } ?: "/") + (it.rawQuery?.let { q -> "?$q" } ?: "") }
        } catch (_: Exception) {
            "/"
        }
        return when (rememberedPick) {
            HttpAuth.Pick.BASIC -> HttpAuth.basic(user, password)
            HttpAuth.Pick.DIGEST_MD5, HttpAuth.Pick.DIGEST_SHA256 -> HttpAuth.digest(ch, user, password ?: "", "GET", path, cnonce(), nc.incrementAndGet())
            else -> null
        }
    }

    private fun allowed(url: String): Boolean = try {
        URI(url).host.equals(credentialHost, ignoreCase = true)
    } catch (_: Exception) {
        false
    }

    private fun secure(url: String) = url.startsWith("https://", ignoreCase = true)

    override fun newCall(request: TransportRequest): TransportCall {
        if (!allowed(request.url) || request.headers.keys.any { it.equals("Authorization", true) }) return inner.newCall(request)
        return object : TransportCall {
            @Volatile private var current: TransportCall? = null
            @Volatile private var cancelled = false

            private fun start(req: TransportRequest): TransportResponse {
                val c = inner.newCall(req)
                current = c
                if (cancelled) c.cancel()
                return c.execute()
            }

            override fun execute(): TransportResponse {
                val first = authorization(request.url)
                val r = start(if (first == null) request else request.copy(headers = request.headers + ("Authorization" to first)))
                if (r.code != 401) return r
                val challenges = HttpAuth.parseChallenges(r.allHeaders().filterKeys { it.equals("WWW-Authenticate", true) }.values.flatten())
                val (pick, ch) = HttpAuth.pick(challenges, secureChannel = secure(request.url), allowBasicInClear = !secureChannelOnlyBasic)
                // Already sent credentials for this nonce and they were refused (not a stale nonce): give the 401 to the caller.
                val stale = ch?.params?.get("stale").equals("true", true)
                if (ch == null || pick == HttpAuth.Pick.UNSUPPORTED || pick == HttpAuth.Pick.NONE || (first != null && !stale)) return r
                r.close()
                remembered = ch
                rememberedPick = pick
                nc.set(0)
                val auth = authorization(request.url) ?: return start(request)
                return start(request.copy(headers = request.headers + ("Authorization" to auth)))
            }

            override fun cancel() {
                cancelled = true
                current?.cancel()
            }
        }
    }
}

/**
 * R-0042 adaptive concurrency in front of a transport: at most `limit` segment calls are in flight; a 429 / 503
 * lowers the limit, healthy completions raise it again. The probe is never held back.
 */
class AdaptiveGateTransport(
    private val inner: Transport,
    private val controller: AdaptiveConcurrency,
    private val clockMs: () -> Long = System::currentTimeMillis,
    private val pollMs: Long = 50,
) : Transport {
    private val lock = Object()
    private var active = 0

    val activeCalls: Int get() = synchronized(lock) { active }

    val limit: Int get() = synchronized(lock) { controller.limit }

    override fun newCall(request: TransportRequest): TransportCall {
        if (request.segmentIndex < 0) return inner.newCall(request)
        val call = inner.newCall(request)
        return object : TransportCall {
            private val cancelled = AtomicBoolean(false)
            private val held = AtomicBoolean(false)

            private fun release() {
                if (held.compareAndSet(true, false)) synchronized(lock) {
                    active--
                    lock.notifyAll()
                }
            }

            override fun execute(): TransportResponse {
                synchronized(lock) {
                    while (active >= controller.limit && !cancelled.get()) lock.wait(pollMs)
                    if (cancelled.get()) throw IOException("cancelled while waiting for a connection slot")
                    active++
                    held.set(true)
                }
                val r = try {
                    call.execute()
                } catch (e: IOException) {
                    release()
                    throw e
                }
                synchronized(lock) {
                    when (r.code) {
                        429 -> controller.onSignal(AdaptiveConcurrency.Signal.HTTP_429, clockMs())
                        503 -> controller.onSignal(AdaptiveConcurrency.Signal.HTTP_503, clockMs())
                        in 200..299 -> controller.onHealthy(clockMs())
                    }
                }
                return TransportResponse(r.code, r.protocol, r.allHeaders(), r.body, Closeable {
                    r.close()
                    release()
                }, r.finalUrl)
            }

            override fun cancel() {
                cancelled.set(true)
                call.cancel()
                synchronized(lock) { lock.notifyAll() }
            }
        }
    }

    /** A stall reported by the engine's watchdog. */
    fun onStall() = synchronized(lock) { controller.onSignal(AdaptiveConcurrency.Signal.STALL, clockMs()) }
}
