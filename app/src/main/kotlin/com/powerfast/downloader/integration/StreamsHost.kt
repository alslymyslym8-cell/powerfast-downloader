package com.powerfast.downloader.integration

import android.content.Context
import com.powerfast.core.util.FileNames
import com.powerfast.downloads.DownloadsShared
import com.powerfast.downloads.HostedWork
import com.powerfast.streams.android.StreamJob
import com.powerfast.streams.android.StreamJobState
import com.powerfast.streams.android.StreamProbe
import com.powerfast.streams.android.StreamsConfig
import com.powerfast.streams.android.StreamsEngine
import com.powerfast.streams.job.StreamRefreshRules
import com.powerfast.streams.model.Refusal
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamPolicy
import com.powerfast.streams.model.StreamRendition
import com.powerfast.streams.model.StreamVariant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** A stream job as the list shows it: the engine's job plus where its files were published. */
data class StreamEntry(
    val job: StreamJob,
    val publishedUris: List<String> = emptyList(),
    val publishFailed: Boolean = false,
    /** True when the job could not be started again after a restart (link expired, refused, offline). */
    val restoreFailed: Boolean = false,
    /** r1b: the signed links expired and the playlist was fetched again at least once. */
    val linkRefreshed: Boolean = false,
)

/**
 * HLS / DASH in the main process (FR-384, FR-143). The engine uses the downloads module's transport, so the
 * proxy rules (ADR-019) and the global speed limit (ADR-017) apply; parts live in app-private storage, final
 * files land in app-specific storage and are then published to Download/PowerFast by the same Publisher as
 * HTTP downloads. Start requests are persisted (no cookies/headers in clear: headers only encrypted with
 * SecretBox, else dropped) so jobs start again after process death and resume from their segment journal.
 * Policy: [StreamPolicy] defaults — plain AES-128 HLS allowed under D-106 ([StreamPolicy.CLEAR_KEY_AES128]).
 */
class StreamsHost(context: Context) {
    private val app = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val store = StreamRequestStore(app)
    private val finishedStore = FinishedStreamStore(app)
    private val finished = MutableStateFlow(finishedStore.all())
    private val publishLock = Mutex()

    val engine = StreamsEngine(
        app,
        DownloadsShared.transport(app),
        StreamsConfig(
            workRoot = File(app.filesDir, "streams/work").apply { mkdirs() },
            // Internal: a private stream must not pass through external storage.
            outputDir = File(app.filesDir, "streams/out").apply { mkdirs() },
            policy = StreamPolicy(),
        ),
    )

    private val published = MutableStateFlow<Map<Long, List<String>>>(emptyMap())
    private val publishFailed = MutableStateFlow<Set<Long>>(emptySet())
    private val orphans = MutableStateFlow<List<StreamRequest>>(emptyList())
    private val handled = ConcurrentHashMap.newKeySet<Long>()

    // r1b: expired signed links are refreshed from the manifest (finished jobs: finishedStore above).
    private val refreshed = MutableStateFlow<Set<Long>>(emptySet())
    private val refreshCounts = ConcurrentHashMap<Long, Pair<Int, Int>>()
    private val refreshing = ConcurrentHashMap.newKeySet<Long>()

    private val entriesState = MutableStateFlow<List<StreamEntry>>(emptyList())
    /** Streams of the public list; the private ones are only in [privateEntries]. */
    val entries: StateFlow<List<StreamEntry>> = entriesState.asStateFlow()

    private val privateState = MutableStateFlow<List<StreamEntry>>(emptyList())
    /** Unfinished streams for the private folder, with their real names. */
    val privateEntries: StateFlow<List<StreamEntry>> = privateState.asStateFlow()
    /** Job id to real file name. The engine, its notifications and its files only see a name with [PRIVATE_PREFIX]. */
    private val privateNames = ConcurrentHashMap<Long, String>()

    /** Jobs paused because the downloads host went away (Android 15 dataSync limit, stopped job); resumed on the next attach. */
    private val hostPaused = MutableStateFlow<Set<Long>>(emptySet())

    /**
     * Keeps the downloads host (foreground service) while a stream job runs. When the host is lost, downloading
     * jobs are paused at their segment journal (no unprotected background work) and still ask for a host, so the
     * scheduler brings one back when Android allows it; they resume on that attach. A running merge is not
     * paused: it has its own mediaProcessing service ([com.powerfast.streams.android.service.StreamMergeService]).
     */
    val hostedWork: HostedWork = object : HostedWork {
        override val needsHost: StateFlow<Boolean> = kotlinx.coroutines.flow.combine(engine.jobs, hostPaused) { list, paused ->
            HostLossPolicy.needsHost(list, paused)
        }.stateIn(scope, SharingStarted.Eagerly, false)

        override suspend fun onHostAttached() {
            val ids = hostPaused.value
            if (ids.isEmpty()) return
            hostPaused.value = emptySet()
            for (id in ids) runCatching { engine.resume(id) }
        }

        override suspend fun onHostReleased() {
            val ids = HostLossPolicy.toPause(engine.jobs.value)
            if (ids.isEmpty()) return
            hostPaused.update { it + ids }
            for (id in ids) scope.launch { runCatching { engine.pause(id) } } // in parallel: a queued job's pause waits for its slot
        }
        override suspend fun checkpoint() {} // the segment journal commits itself
        override fun applyRateBudget(downloadBytesPerSecond: Long?) {} // the shared transport uses the global limiter
        override suspend fun onProxy(proxy: String?) {} // the shared transport follows Settings.proxy
        // r1b: stream jobs show in the foreground notification.
        override fun activeCount(): Int = engine.jobs.value.count { it.state in ACTIVE }
        override fun bytesPerSecond(): Long = engine.jobs.value.sumOf { if (it.state == StreamJobState.DOWNLOADING) it.bytesPerSecond else 0L }
    }

    init {
        scope.launch {
            val listed = kotlinx.coroutines.flow.combine(engine.jobs, published, publishFailed, orphans, finished) { jobs, pub, failed, orph, fin ->
                val live = jobs.map { StreamEntry(it, pub[it.id].orEmpty(), it.id in failed) }
                // Finished jobs of earlier runs (kept after a restart).
                val old = fin.filter { f -> jobs.none { it.id == f.id } }.map { f ->
                    StreamEntry(
                        StreamJob(f.id, f.url, f.fileName, f.qualityLabel, StreamJobState.COMPLETED, bytes = f.bytes),
                        publishedUris = f.uris,
                        publishFailed = f.publishFailed,
                    )
                }
                val dead = orph.filter { o -> jobs.none { it.id == o.id } }.map { o ->
                    StreamEntry(StreamJob(o.id, o.url, o.fileName, o.qualityLabel, StreamJobState.FAILED, failureCode = "RESTORE"), restoreFailed = true)
                }
                (live + dead + old).sortedByDescending { it.job.id }
            }
            // r1b: mark jobs whose playlist was refreshed after their links expired.
            kotlinx.coroutines.flow.combine(listed, refreshed) { list, refr ->
                if (refr.isEmpty()) list else list.map { if (it.job.id in refr) it.copy(linkRefreshed = true) else it }
            }.collect { all ->
                val (hidden, shown) = all.partition { isPrivate(it.job) }
                entriesState.value = shown
                privateState.value = hidden.filter { it.job.state != StreamJobState.CANCELLED && (it.job.state != StreamJobState.COMPLETED || it.publishFailed) }
                    .map { it.copy(job = it.job.copy(fileName = realName(it.job))) }
            }
        }
        scope.launch { engine.jobs.collect { onJobs(it) } }
        scope.launch { restore() }
    }

    private val transport = DownloadsShared.transport(app)

    /** R15: a better version of a saved stream. */
    private val qualityWatch = QualityWatch(app, this, scope).also { it.start() }

    suspend fun probe(url: String, headers: Map<String, String>): StreamProbe =
        try {
            engine.probe(url, headers)
        } catch (e: Exception) {
            StreamProbe(null, Refusal(RefusalReason.MALFORMED, e.message ?: e.javaClass.simpleName))
        }

    /**
     * Reads the first 4 KiB of [url] (Range 0-4095; a server that ignores ranges is read up to that size and
     * closed) and says whether it is an HLS playlist or a DASH MPD by its signature. Null on any error.
     * Used when the Content-Type says nothing (text/plain, octet-stream) — bug-streams 0.3.0.
     */
    suspend fun sniff(url: String, headers: Map<String, String>): StreamRouting.Kind? = kotlinx.coroutines.withContext(Dispatchers.IO) {
        val call = transport.newCall(com.powerfast.core.transport.TransportRequest(url, 0, SNIFF_BYTES - 1L, headers = headers))
        try {
            call.execute().use { r ->
                if (r.code !in 200..299) return@withContext null
                val out = java.io.ByteArrayOutputStream(SNIFF_BYTES)
                val buf = ByteArray(4096)
                while (out.size() < SNIFF_BYTES) {
                    val n = r.body.read(buf, 0, minOf(buf.size, SNIFF_BYTES - out.size()))
                    if (n < 0) break
                    out.write(buf, 0, n)
                }
                call.cancel()
                StreamRouting.kindOfBody(out.toByteArray())
            }
        } catch (e: Exception) {
            null
        }
    }

    /** Starts the chosen streams and persists the request. Returns the job id. */
    suspend fun start(
        url: String,
        headers: Map<String, String>,
        variant: StreamVariant,
        audio: StreamRendition?,
        subtitles: List<StreamRendition>,
        fileName: String,
        private: Boolean = false,
    ): Long {
        val real = FileNames.sanitize(fileName.ifBlank { defaultName(url) })
        val name = if (private) PRIVATE_PREFIX + java.util.UUID.randomUUID().toString().take(8) else real
        val id = engine.start(variant, audio, subtitles, name)
        store.put(StreamRequest(id, url, variant.id, variant.qualityLabel, audio?.id, subtitles.map { it.id }, name, headers, paused = false, realName = real.takeIf { private }))
        if (private) privateNames[id] = real else qualityWatch.started(url, headers, variant, name)
        return id
    }

    suspend fun pause(id: Long) {
        hostPaused.update { it - id } // the user's pause wins over an automatic resume
        engine.pause(id)
        store.update(id) { it.copy(paused = true) }
    }

    suspend fun resume(id: Long) {
        val orphan = orphans.value.firstOrNull { it.id == id }
        if (orphan != null) {
            orphans.update { l -> l.filterNot { it.id == id } }
            restoreOne(orphan.copy(paused = false))
            return
        }
        store.update(id) { it.copy(paused = false) }
        val job = engine.jobs.value.firstOrNull { it.id == id }
        if (job != null && job.state == StreamJobState.FAILED && job.failureCode == StreamRefreshRules.LINK_EXPIRED) {
            // The old links are dead: fetch the playlist again instead of asking them once more.
            if (refreshFromManifest(id)) return
        }
        engine.resume(id)
    }

    suspend fun cancel(id: Long) {
        hostPaused.update { it - id }
        orphans.update { l -> l.filterNot { it.id == id } }
        runCatching { engine.cancel(id) }
        File(app.filesDir, "streams/work/stream-$id").deleteRecursively()
        store.remove(id)
        privateNames.remove(id)
    }

    /** Forgotten password: every private stream goes, finished or not. */
    suspend fun erasePrivate() {
        for (id in privateState.value.map { it.job.id }) {
            cancel(id)
            dismiss(id)
        }
    }

    /** Removes a finished or failed entry from the list (files stay in Download/PowerFast). */
    fun dismiss(id: Long) {
        orphans.update { l -> l.filterNot { it.id == id } }
        published.update { it - id }
        finishedStore.remove(id)
        finished.update { l -> l.filterNot { it.id == id } }
        entriesState.update { l -> l.filterNot { it.job.id == id } }
        if (privateNames.remove(id) != null || privateState.value.any { it.job.id == id }) {
            // A private stream that could not be stored: its file must not stay behind unseen.
            engine.jobs.value.firstOrNull { it.id == id }?.let { j -> (j.outputFiles + j.subtitleFiles).forEach { File(it).delete() } }
            publishFailed.update { it - id }
        }
        store.remove(id)
    }

    private fun onJobs(jobs: List<StreamJob>) {
        for (j in jobs) {
            when (j.state) {
                StreamJobState.COMPLETED -> if (handled.add(j.id)) scope.launch { publish(j) }
                StreamJobState.CANCELLED -> store.remove(j.id)
                StreamJobState.FAILED -> maybeRefresh(j)
                else -> {}
            }
        }
    }

    private fun isPrivate(j: StreamJob) = j.fileName.startsWith(PRIVATE_PREFIX)
    private fun realName(j: StreamJob) = privateNames[j.id] ?: j.fileName.removePrefix(PRIVATE_PREFIX)

    /** Into the private folder; nothing of it goes to the list of finished streams. */
    private suspend fun keepPrivate(j: StreamJob) {
        var failed = false
        for (path in j.outputFiles + j.subtitleFiles) {
            val f = File(path)
            if (!f.isFile) continue
            try {
                com.powerfast.downloads.vault.PrivateFolder.get(app).take(f, f.name.replaceFirst(j.fileName, realName(j)), null)
            } catch (e: Exception) {
                failed = true
            }
        }
        if (failed) publishFailed.update { it + j.id }
        refreshCounts.remove(j.id)
        store.remove(j.id)
    }

    private suspend fun publish(j: StreamJob) = publishLock.withLock {
        if (isPrivate(j)) {
            keepPrivate(j)
            return@withLock
        }
        val uris = ArrayList<String>()
        var failed = false
        for (path in j.outputFiles + j.subtitleFiles) {
            val f = File(path)
            if (!f.isFile) continue
            try {
                uris += DownloadsShared.publish(app, f, f.name, null).uri
            } catch (e: Exception) {
                failed = true // the file stays in app-specific storage; the row says so
            }
        }
        published.update { it + (j.id to uris) }
        if (failed) publishFailed.update { it + j.id }
        refreshCounts.remove(j.id)
        store.remove(j.id)
        // The stored address has no query string or user-info (signed tokens are never kept, FinishedStreamCodec).
        val record = FinishedStream(j.id, StreamRefreshRules.redactUrl(j.manifestUrl), j.fileName, j.qualityLabel, uris, failed, j.bytes, System.currentTimeMillis())
        finishedStore.put(record)
        finished.update { l -> FinishedStreamCodec.trim(l.filterNot { it.id == j.id } + record) }
    }

    /** Automatic refresh of expired signed links ([StreamRefreshRules]); bounded, and never for a paused job. */
    private fun maybeRefresh(j: StreamJob) {
        val (count, partsAt) = refreshCounts[j.id] ?: (0 to 0)
        val effective = if (j.partsDone > partsAt) 0 else count
        if (!StreamRefreshRules.shouldRefresh(j.failureCode, effective)) return
        if (j.id in refreshing) return
        refreshCounts[j.id] = StreamRefreshRules.nextCount(count, partsAt, j.partsDone) to j.partsDone
        scope.launch { refreshFromManifest(j.id) }
    }

    /** Probes the manifest again and restarts job [id] on its journal. False when that was not possible. */
    private suspend fun refreshFromManifest(id: Long): Boolean {
        if (!refreshing.add(id)) return false
        try {
            val r = store.get(id) ?: return false
            if (r.paused) return false
            val probe = engine.probe(r.url, r.headers)
            val m = probe.manifest
            if (m == null || probe.refusal != null) return false
            val variant = m.variants.firstOrNull { it.id == r.variantId } ?: return false
            val audio = r.audioId?.let { a -> m.audio.firstOrNull { it.id == a } }
            val subs = m.subtitles.filter { it.id in r.subtitleIds }
            engine.restart(r.id, variant, audio, subs, r.fileName)
            refreshed.update { it + id }
            return true
        } catch (e: Exception) {
            return false
        } finally {
            refreshing.remove(id)
        }
    }

    /** After process death: probe again and start each persisted request with its old id (journal resume). */
    private suspend fun restore() {
        val all = store.all()
        for (r in all) r.realName?.let { privateNames[r.id] = it }
        for (r in all) restoreOne(r)
    }

    private suspend fun restoreOne(r: StreamRequest) {
        try {
            val probe = engine.probe(r.url, r.headers)
            val m = probe.manifest
            if (m == null || probe.refusal != null) throw IllegalStateException(probe.refusal?.message ?: "probe failed")
            val variant = m.variants.firstOrNull { it.id == r.variantId } ?: throw IllegalStateException("variant gone")
            val audio = r.audioId?.let { a -> m.audio.firstOrNull { it.id == a } }
            val subs = m.subtitles.filter { it.id in r.subtitleIds }
            engine.start(variant, audio, subs, r.fileName, jobId = r.id)
            if (r.paused) engine.pause(r.id)
        } catch (e: Exception) {
            orphans.update { l -> l.filterNot { it.id == r.id } + r }
        }
    }

    companion object {
        private const val SNIFF_BYTES = 4096

        /** Engine-side name of a stream that goes to the private folder. */
        const val PRIVATE_PREFIX = "pf-private-"

        val ACTIVE = setOf(StreamJobState.QUEUED, StreamJobState.RESOLVING, StreamJobState.DOWNLOADING, StreamJobState.MERGING)

        fun defaultName(url: String): String {
            val last = FileNames.fromUrl(url) ?: "stream"
            return last.substringBeforeLast('.').ifBlank { "stream" }
        }
    }
}

/** A persisted start request (the variant, audio and subtitle choice by id). */
data class StreamRequest(
    val id: Long,
    val url: String,
    val variantId: String,
    val qualityLabel: String,
    val audioId: String?,
    val subtitleIds: List<String>,
    val fileName: String,
    /** In memory; on disk only as SecretBox cipher text (dropped when the Keystore is unusable). */
    val headers: Map<String, String>,
    val paused: Boolean,
    /** Private streams: the name the file gets in the private folder ([fileName] is a stand-in). */
    val realName: String? = null,
)

/** SharedPreferences store of [StreamRequest]s; app-private, excluded from backup (allowBackup=false). */
internal class StreamRequestStore(context: Context) {
    private val prefs = context.getSharedPreferences("pf_stream_requests", Context.MODE_PRIVATE)
    private val lock = Any()

    fun all(): List<StreamRequest> = synchronized(lock) {
        prefs.all.values.mapNotNull { v -> (v as? String)?.let { runCatching { decode(it) }.getOrNull() } }.sortedBy { it.id }
    }

    fun get(id: Long): StreamRequest? = synchronized(lock) {
        prefs.getString(id.toString(), null)?.let { runCatching { decode(it) }.getOrNull() }
    }

    fun update(id: Long, f: (StreamRequest) -> StreamRequest) {
        synchronized(lock) {
            val cur = prefs.getString(id.toString(), null)?.let { runCatching { decode(it) }.getOrNull() } ?: return
            prefs.edit().putString(id.toString(), encode(f(cur))).apply()
        }
    }

    fun remove(id: Long) {
        synchronized(lock) { prefs.edit().remove(id.toString()).apply() }
    }

    fun put(r: StreamRequest) {
        synchronized(lock) { prefs.edit().putString(r.id.toString(), encode(r)).apply() }
    }

    private fun encode(r: StreamRequest): String = JSONObject().apply {
        put("id", r.id)
        put("url", r.url)
        put("variant", r.variantId)
        put("quality", r.qualityLabel)
        r.audioId?.let { put("audio", it) }
        put("subs", JSONArray(r.subtitleIds))
        put("name", r.fileName)
        put("paused", r.paused)
        r.realName?.let { put("realName", it) }
        if (r.headers.isNotEmpty()) {
            val cipher = DownloadsShared.encrypt(JSONObject(r.headers as Map<*, *>).toString())
            if (cipher != null) put("headers", cipher) // never in clear
        }
    }.toString()

    private fun decode(s: String): StreamRequest {
        val o = JSONObject(s)
        val subs = o.optJSONArray("subs")?.let { a -> (0 until a.length()).map { a.getString(it) } }.orEmpty()
        val headers = DownloadsShared.decrypt(o.optString("headers").takeIf { it.isNotEmpty() })?.let { plain ->
            val h = JSONObject(plain)
            h.keys().asSequence().associateWith { h.getString(it) }
        }.orEmpty()
        return StreamRequest(
            id = o.getLong("id"),
            url = o.getString("url"),
            variantId = o.getString("variant"),
            qualityLabel = o.optString("quality"),
            audioId = o.optString("audio").takeIf { o.has("audio") },
            subtitleIds = subs,
            fileName = o.getString("name"),
            headers = headers,
            paused = o.optBoolean("paused"),
            realName = o.optString("realName").takeIf { it.isNotEmpty() },
        )
    }
}
