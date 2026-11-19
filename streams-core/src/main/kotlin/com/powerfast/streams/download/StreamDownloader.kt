package com.powerfast.streams.download

import com.powerfast.core.engine.Probe
import com.powerfast.core.transport.ProxyAuthException
import com.powerfast.core.transport.ProxyUnsupportedException
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.streams.drm.ProtectionClassifier
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.ProtectionClass
import com.powerfast.streams.model.StreamPolicy
import com.powerfast.streams.plan.AesKeyRef
import com.powerfast.streams.plan.SegmentRef
import com.powerfast.streams.plan.StreamPlan
import com.powerfast.streams.plan.TrackPlan
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.RandomAccessFile
import java.security.GeneralSecurityException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadFactory
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import java.util.zip.CRC32
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

data class StreamDownloadConfig(
    /** Parts fetched at once (default 5; clamped to 1…8, the FUSE writer ceiling seen in S1). */
    val parallelSegments: Int = 5,
    /** Failed attempts per part before the job fails; a part is never skipped silently (FR-384 A-0156). */
    val maxRetriesPerSegment: Int = 8,
    val retryBaseMs: Long = 500,
    val retryMaxMs: Long = 15_000,
    val maxRetryAfterMs: Long = 30_000,
    val bufferSize: Int = 64 * 1024,
    /** How far ahead of the join cursor parts may be fetched (bounds the disk used by loose part files). */
    val lookAheadParts: Int = 24,
    val progressIntervalMs: Long = 500,
) {
    val parallel: Int get() = parallelSegments.coerceIn(1, 8)
}

enum class StreamStatus { COMPLETE, PAUSED, CANCELLED, FAILED }

enum class StreamFailure { NETWORK, HTTP, LINK_EXPIRED, AUTHENTICATION_REQUIRED, DRM_PROTECTED, KEY, STORAGE }

data class StreamProgress(
    val partsDone: Int,
    val partsTotal: Int,
    val bytes: Long,
    val bytesPerSecond: Long,
    val trackIndex: Int,
    val trackCount: Int,
)

interface StreamDownloadListener {
    fun onProgress(p: StreamProgress) {}
    fun onEvent(message: String) {}
}

data class StreamDownloadResult(
    val status: StreamStatus,
    /** Joined file per entry of [StreamPlan.all], in that order (only meaningful when COMPLETE). */
    val trackFiles: List<File>,
    val failure: StreamFailure? = null,
    val message: String? = null,
    /** EXT-X-GAP parts the server declared absent (reported, not silent). */
    val gaps: Int = 0,
    val bytes: Long = 0,
    val partsFetched: Int = 0,
)

/**
 * Fetches the parts of a [StreamPlan] in parallel through :core's [Transport] (OkHttp, ADR-002), with
 * retry and back-off, and joins each track in order into one file. Resume: every part is written to its
 * own file, synced, then recorded in the [SegmentJournal]; parts are appended to the track file in order
 * and the journal records the track length after each append. After a crash or a pause, appended parts
 * are kept, finished loose parts are re-checked by size and CRC, and only the rest is fetched.
 *
 * Pause and cancel never interrupt threads (SR-1): they cancel the open calls.
 */
class StreamDownloader(
    private val plan: StreamPlan,
    private val transport: Transport,
    private val workDir: File,
    private val headers: Map<String, String> = emptyMap(),
    private val config: StreamDownloadConfig = StreamDownloadConfig(),
    private val listener: StreamDownloadListener = object : StreamDownloadListener {},
    private val policy: StreamPolicy = StreamPolicy(),
) {
    private val stop = AtomicReference<StreamStatus?>(null)
    private val activeCalls: MutableSet<TransportCall> = ConcurrentHashMap.newKeySet()
    private val keys = ConcurrentHashMap<String, ByteArray>() // memory only: keys are never written to disk
    private val bytes = AtomicLong()
    private val fetched = AtomicInteger()
    private val sleeper = Object()
    private val keyLock = Object()

    fun pause() = halt(StreamStatus.PAUSED)

    fun cancel() = halt(StreamStatus.CANCELLED)

    private fun halt(s: StreamStatus) {
        stop.compareAndSet(null, s)
        activeCalls.forEach { it.cancel() }
        synchronized(sleeper) { sleeper.notifyAll() }
    }

    private val partsDir = File(workDir, "parts")

    fun trackFile(index: Int, track: TrackPlan): File = File(workDir, "track$index.${track.container.extension}")

    fun run(): StreamDownloadResult {
        partsDir.mkdirs()
        val journal = SegmentJournal.open(File(workDir, "journal"), plan.fingerprint())
        val tracks = plan.all
        val files = tracks.mapIndexed { i, t -> trackFile(i, t) }
        val total = tracks.sumOf { it.parts.size }
        var done = 0
        var gaps = 0
        val pool = Executors.newFixedThreadPool(config.parallel, DaemonFactory)
        try {
            tracks.forEachIndexed { ti, track ->
                if (stop.get() != null) return finish(stop.get()!!, files, null, null, gaps)
                val r = runTrack(ti, track, files[ti], journal, pool, done, total, tracks.size)
                gaps += r.gaps
                done += track.parts.size
                if (r.failure != null) {
                    stop.compareAndSet(null, StreamStatus.FAILED)
                    return finish(StreamStatus.FAILED, files, r.failure, r.message, gaps)
                }
                if (stop.get() != null) return finish(stop.get()!!, files, null, null, gaps)
            }
        } finally {
            pool.shutdown() // never shutdownNow: no interrupts (SR-1)
            pool.awaitTermination(30, TimeUnit.SECONDS)
        }
        partsDir.deleteRecursively()
        return finish(StreamStatus.COMPLETE, files, null, null, gaps)
    }

    private fun finish(s: StreamStatus, files: List<File>, f: StreamFailure?, msg: String?, gaps: Int) =
        StreamDownloadResult(s, files, f, msg, gaps, bytes.get(), fetched.get())

    private class TrackOutcome(val failure: StreamFailure?, val message: String?, val gaps: Int)

    private sealed class Fetch {
        class Ok(val size: Long, val crc: Long) : Fetch()
        object Stopped : Fetch()
        class Fail(val failure: StreamFailure, val message: String) : Fetch()
    }

    private fun partFile(ti: Int, pi: Int) = File(partsDir, "t${ti}_$pi.part")

    private fun runTrack(
        ti: Int,
        track: TrackPlan,
        out: File,
        journal: SegmentJournal,
        pool: java.util.concurrent.ExecutorService,
        doneBefore: Int,
        total: Int,
        trackCount: Int,
    ): TrackOutcome {
        val parts = track.parts
        val n = parts.size
        val st = journal.state
        var cursor = st.appendedUpTo(ti) + 1
        var offset = st.appendedBytes(ti)
        RandomAccessFile(out, "rw").use { raf ->
            val ch = raf.channel
            if (ch.size() < offset) {
                listener.onEvent("track $ti shorter than journal ($offset): joining again from the start")
                cursor = 0; offset = 0
            }
            ch.truncate(offset)
            if (cursor == 0 && offset == 0L) bytes.addAndGet(0) else bytes.addAndGet(offset)

            // Loose finished parts: keep only those whose file still matches the journal.
            val ready = HashSet<Int>()
            st.downloaded[ti]?.forEach { (pi, d) ->
                if (pi >= cursor) {
                    val f = partFile(ti, pi)
                    if (f.isFile && f.length() == d.size && crcOf(f) == d.crc) {
                        ready += pi; bytes.addAndGet(d.size)
                    } else {
                        f.delete()
                    }
                }
            }
            var gaps = 0
            val queue = LinkedBlockingQueue<Pair<Int, Fetch>>()
            val inFlight = HashSet<Int>()
            var sched = cursor
            var failure: Fetch.Fail? = null
            var lastReport = 0L
            var lastBytes = bytes.get()
            var lastTime = System.nanoTime()

            fun report(force: Boolean) {
                val now = System.nanoTime()
                val dtMs = (now - lastTime) / 1_000_000
                if (!force && dtMs < config.progressIntervalMs) return
                val b = bytes.get()
                val bps = if (dtMs > 0) (b - lastBytes) * 1000 / dtMs else 0
                lastBytes = b; lastTime = now; lastReport = now
                listener.onProgress(StreamProgress(doneBefore + cursor, total, b, bps, ti, trackCount))
            }

            while (cursor < n) {
                if (stop.get() != null) break
                // Join every part that is ready, in order.
                while (cursor < n && (cursor in ready || parts[cursor].gap)) {
                    if (parts[cursor].gap) {
                        gaps++
                        listener.onEvent("part $cursor of track $ti is marked EXT-X-GAP by the server; skipped and reported")
                    } else {
                        val f = partFile(ti, cursor)
                        try {
                            f.inputStream().channel.use { src ->
                                var pos = 0L
                                val size = src.size()
                                while (pos < size) pos += src.transferTo(pos, size - pos, ch.position(offset + pos))
                                offset += size
                            }
                            ch.force(false)
                        } catch (e: IOException) {
                            return TrackOutcome(StreamFailure.STORAGE, "cannot join part $cursor: ${e.message}", gaps)
                        }
                    }
                    journal.recordAppended(ti, cursor, offset)
                    partFile(ti, cursor).delete()
                    ready -= cursor
                    cursor++
                }
                if (cursor >= n) break
                while (inFlight.size < config.parallel && sched < n && sched < cursor + config.lookAheadParts) {
                    val pi = sched++
                    if (pi in ready || pi in inFlight || parts[pi].gap) continue
                    inFlight += pi
                    val ref = parts[pi]
                    val isInit = track.init != null && pi == 0
                    pool.execute {
                        val r = try {
                            fetchPart(ti, pi, ref, isInit && track.container == Container.FMP4)
                        } catch (t: Throwable) {
                            Fetch.Fail(StreamFailure.NETWORK, "part $pi of track $ti: ${t.javaClass.simpleName}: ${t.message}")
                        }
                        queue.put(pi to r)
                    }
                }
                report(false)
                val ev = queue.poll(200, TimeUnit.MILLISECONDS) ?: continue
                inFlight -= ev.first
                when (val r = ev.second) {
                    is Fetch.Ok -> {
                        journal.recordDownloaded(ti, ev.first, r.size, r.crc)
                        ready += ev.first
                    }
                    is Fetch.Fail -> {
                        failure = r
                        halt(StreamStatus.FAILED)
                    }
                    Fetch.Stopped -> Unit
                }
            }
            // Let running fetches return (their calls were cancelled by halt()).
            while (inFlight.isNotEmpty()) {
                val ev = queue.poll(30, TimeUnit.SECONDS) ?: break
                inFlight -= ev.first
                val r = ev.second
                if (r is Fetch.Ok) journal.recordDownloaded(ti, ev.first, r.size, r.crc)
            }
            report(true)
            failure?.let { return TrackOutcome(it.failure, it.message, gaps) }
            return TrackOutcome(null, null, gaps)
        }
    }

    private fun backoff(attempt: Int, retryAfterMs: Long) {
        val ms = if (retryAfterMs > 0) {
            minOf(retryAfterMs, config.maxRetryAfterMs)
        } else {
            minOf(config.retryBaseMs shl minOf(attempt, 20), config.retryMaxMs) + (Math.random() * config.retryBaseMs).toLong()
        }
        synchronized(sleeper) { if (stop.get() == null) sleeper.wait(ms) }
    }

    private fun fetchPart(ti: Int, pi: Int, ref: SegmentRef, scanInit: Boolean): Fetch {
        var last = "unknown error"
        for (attempt in 0..config.maxRetriesPerSegment) {
            if (stop.get() != null) return Fetch.Stopped
            var retryAfter = 0L
            try {
                val cipher = ref.key?.let { cipherFor(it) }
                val call = transport.newCall(
                    TransportRequest(
                        url = ref.url,
                        rangeStart = ref.range?.offset,
                        rangeEndInclusive = ref.range?.endInclusive,
                        segmentIndex = pi % config.parallel,
                        headers = headers,
                    ),
                )
                activeCalls += call
                if (stop.get() != null) call.cancel()
                try {
                    call.execute().use { r ->
                        when {
                            r.code == 200 || r.code == 206 -> Unit
                            r.code == 401 -> return Fetch.Fail(StreamFailure.AUTHENTICATION_REQUIRED, "HTTP 401 for part $pi of track $ti: sign-in required")
                            r.code == 403 || r.code == 410 -> return Fetch.Fail(StreamFailure.LINK_EXPIRED, "HTTP ${r.code} for part $pi of track $ti (link expired or refused)")
                            r.code == 429 || r.code == 503 -> {
                                retryAfter = Probe.retryAfterMs(r.header("Retry-After"))
                                throw IOException("HTTP ${r.code}")
                            }
                            r.code == 408 || r.code >= 500 -> throw IOException("HTTP ${r.code}")
                            else -> return Fetch.Fail(StreamFailure.HTTP, "HTTP ${r.code} for part $pi of track $ti")
                        }
                        val range = ref.range
                        var skip = 0L
                        val expected: Long? = if (range != null) {
                            if (r.code == 206) {
                                val cr = r.header("Content-Range")?.removePrefix("bytes ")?.substringBefore('-')?.trim()?.toLongOrNull()
                                if (cr != null && cr != range.offset) throw IOException("Content-Range starts at $cr, asked ${range.offset}")
                            } else {
                                skip = range.offset // server ignored Range: read past the prefix
                            }
                            range.length
                        } else {
                            r.header("Content-Length")?.trim()?.toLongOrNull()?.takeIf { r.header("Content-Encoding") == null }
                        }
                        return writePart(ti, pi, r.body, skip, expected, cipher, scanInit)
                    }
                } finally {
                    activeCalls -= call
                }
            } catch (e: ProxyUnsupportedException) {
                return Fetch.Fail(StreamFailure.NETWORK, e.message ?: "proxy unsupported (fail-closed, ADR-019)")
            } catch (e: ProxyAuthException) {
                return Fetch.Fail(StreamFailure.NETWORK, e.message ?: "proxy refused the credentials")
            } catch (e: AuthException) {
                return Fetch.Fail(StreamFailure.AUTHENTICATION_REQUIRED, e.message ?: "authorisation required")
            } catch (e: KeyException) {
                return Fetch.Fail(StreamFailure.KEY, e.message ?: "key error")
            } catch (e: DrmInInitException) {
                return Fetch.Fail(StreamFailure.DRM_PROTECTED, e.message ?: "DRM")
            } catch (e: IOException) {
                if (stop.get() != null) return Fetch.Stopped
                last = e.message ?: e.toString()
                listener.onEvent("part $pi of track $ti: attempt ${attempt + 1} failed: $last")
                if (attempt < config.maxRetriesPerSegment) backoff(attempt, retryAfter)
            }
        }
        return Fetch.Fail(StreamFailure.NETWORK, "part $pi of track $ti could not be downloaded after ${config.maxRetriesPerSegment + 1} attempts: $last")
    }

    private class KeyException(message: String) : Exception(message)
    private class AuthException(message: String) : Exception(message)
    private class DrmInInitException(message: String) : Exception(message)

    private fun writePart(ti: Int, pi: Int, body: InputStream, skipBytes: Long, expected: Long?, cipher: Cipher?, scanInit: Boolean): Fetch {
        val tmp = File(partsDir, "t${ti}_$pi.tmp")
        val crc = CRC32()
        var raw = 0L
        var size = 0L
        val buf = ByteArray(config.bufferSize)
        var skip = skipBytes
        var limit = expected ?: Long.MAX_VALUE
        val initCopy = if (scanInit) java.io.ByteArrayOutputStream() else null
        FileOutputStream(tmp).use { fos ->
            fun emit(b: ByteArray, off: Int, len: Int) {
                if (len <= 0) return
                fos.write(b, off, len); crc.update(b, off, len); size += len
                initCopy?.takeIf { it.size() < MAX_INIT_SCAN }?.write(b, off, len)
            }
            while (limit > 0) {
                val n = body.read(buf)
                if (n < 0) break
                var from = 0
                if (skip > 0) {
                    val s = minOf(skip, n.toLong()).toInt(); skip -= s; from = s
                }
                val take = minOf((n - from).toLong(), limit).toInt()
                if (take <= 0) continue
                limit -= take
                raw += take
                bytes.addAndGet(take.toLong())
                if (cipher != null) cipher.update(buf, from, take)?.let { emit(it, 0, it.size) } else emit(buf, from, take)
            }
            if (expected != null && raw != expected) throw IOException("short body: $raw of $expected bytes")
            if (cipher != null) {
                val tail = try {
                    cipher.doFinal()
                } catch (e: GeneralSecurityException) {
                    throw KeyException("part $pi of track $ti does not decrypt with the playlist's AES-128 key (${e.javaClass.simpleName})")
                }
                emit(tail, 0, tail.size)
            }
            fos.fd.sync()
        }
        if (initCopy != null) {
            val p = ProtectionClassifier.classifyInitSegment(initCopy.toByteArray())
            if (!p.cls.downloadable) {
                tmp.delete()
                throw DrmInInitException("${p.cls} refused (${p.system ?: "unknown system"}; ${p.detail})")
            }
        }
        val dst = partFile(ti, pi)
        if (!tmp.renameTo(dst)) {
            dst.delete()
            if (!tmp.renameTo(dst)) throw IOException("cannot rename ${tmp.name}")
        }
        fetched.incrementAndGet()
        return Fetch.Ok(size, crc.value)
    }

    /** B-0357 clear-key AES-128: key fetched from the playlist's own key URI with the same session headers. */
    private fun cipherFor(k: AesKeyRef): Cipher {
        if (!policy.allowClearKeyAes128) throw KeyException("clear-key AES-128 is switched off by policy")
        // One fetch per key URI even when several workers need it at once.
        val key = keys[k.keyUri] ?: synchronized(keyLock) { keys[k.keyUri] ?: fetchKey(k.keyUri).also { keys[k.keyUri] = it } }
        return Cipher.getInstance("AES/CBC/PKCS5Padding").apply {
            init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(k.iv))
        }
    }

    private fun fetchKey(uri: String): ByteArray {
        if (!uri.startsWith("http://", true) && !uri.startsWith("https://", true)) throw KeyException("key URI is not http(s)")
        val call = transport.newCall(TransportRequest(uri, headers = headers))
        activeCalls += call
        try {
            call.execute().use { r ->
                if (r.code == 401 || r.code == 403) throw AuthException("key URI answered HTTP ${r.code}: AUTHENTICATION_REQUIRED (the session is not authorised; never bypassed)")
                if (r.code in 400..499 && r.code != 408 && r.code != 429) throw KeyException("key URI answered HTTP ${r.code}")
                if (r.code !in 200..299) throw IOException("key URI answered HTTP ${r.code}")
                val b = r.body.readNBytesCompat(64)
                if (b.size != 16) throw KeyException("AES-128 key must be 16 bytes, got ${b.size}")
                return b
            }
        } finally {
            activeCalls -= call
        }
    }

    private fun InputStream.readNBytesCompat(max: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val b = ByteArray(max)
        while (out.size() < max) {
            val n = read(b, 0, max - out.size())
            if (n < 0) break
            out.write(b, 0, n)
        }
        return out.toByteArray()
    }

    private fun crcOf(f: File): Long {
        val c = CRC32()
        f.inputStream().use { inp ->
            val b = ByteArray(64 * 1024)
            while (true) {
                val n = inp.read(b)
                if (n < 0) break
                c.update(b, 0, n)
            }
        }
        return c.value
    }

    private companion object {
        const val MAX_INIT_SCAN = 4 shl 20

        val DaemonFactory = ThreadFactory { r -> Thread(r, "pf-stream-part").apply { isDaemon = true } }
    }
}
