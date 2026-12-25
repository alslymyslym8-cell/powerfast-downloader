package com.powerfast.streams.android

import android.content.Context
import com.powerfast.core.net.CredentialScope
import com.powerfast.core.transport.Transport
import com.powerfast.streams.android.media.Media3Processor
import com.powerfast.streams.android.service.ForegroundMergeHost
import com.powerfast.streams.android.service.MergeHost
import com.powerfast.streams.download.StreamDownloadConfig
import com.powerfast.streams.download.StreamDownloadListener
import com.powerfast.streams.download.StreamDownloader
import com.powerfast.streams.download.StreamProgress
import com.powerfast.streams.download.StreamStatus
import com.powerfast.streams.job.MediaProcessor
import com.powerfast.streams.job.StreamFinisher
import com.powerfast.streams.model.StreamManifest
import com.powerfast.streams.model.StreamPolicy
import com.powerfast.streams.model.StreamRefusedException
import com.powerfast.streams.model.StreamRendition
import com.powerfast.streams.model.StreamVariant
import com.powerfast.streams.plan.StreamPlan
import com.powerfast.streams.plan.StreamResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

data class StreamsConfig(
    /** App-private work area: parts, journals and joined tracks (one folder per job). */
    val workRoot: File,
    /** Where finished files land; the lead exports them through StorageBackend (ADR-006). */
    val outputDir: File,
    val download: StreamDownloadConfig = StreamDownloadConfig(),
    val policy: StreamPolicy = StreamPolicy(),
    val maxParallelJobs: Int = 2,
    /** Subtitle side files (B-0350 is R4 by scope; the MediaChoice artboard shows the option). */
    val subtitleSideFiles: Boolean = true,
)

/**
 * [StreamsApi] on top of :streams-core. The transport is :core's OkHttpTransport, so proxy routing
 * (ADR-019) and connection policy are the engine's. Jobs live in memory; parts and journals live on disk
 * under [StreamsConfig.workRoot], so a job started again with the same request resumes where it stopped.
 */
class StreamsEngine(
    context: Context,
    private val transport: Transport,
    private val config: StreamsConfig,
    private val processor: MediaProcessor = Media3Processor(context.applicationContext),
    private val mergeHost: MergeHost = ForegroundMergeHost(context.applicationContext),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : StreamsApi {

    private class Request(
        val manifest: StreamManifest,
        val headers: Map<String, String>,
        val variant: StreamVariant,
        val audio: StreamRendition?,
        val subtitles: List<StreamRendition>,
        val fileName: String,
        val frozenClip: StreamPlan? = null,
        val recording: Boolean = false,
    )

    private class Running(val request: Request) {
        val stopPolling = kotlinx.coroutines.CompletableDeferred<Unit>()
        @Volatile var downloader: StreamDownloader? = null
        @Volatile var job: Job? = null
        @Volatile var cancelled = false
        @Volatile var pauseRequested = false
    }

    private val resolver = StreamResolver(transport, config.policy)
    private val probed = ConcurrentHashMap<String, Pair<StreamManifest, Map<String, String>>>()
    private val running = ConcurrentHashMap<Long, Running>()
    private val ids = AtomicLong(System.currentTimeMillis())
    private val limiter = Semaphore(config.maxParallelJobs.coerceAtLeast(1))
    private val state = MutableStateFlow<List<StreamJob>>(emptyList())

    override val jobs: StateFlow<List<StreamJob>> = state

    override fun progress(id: Long): Flow<StreamJob?> = state.map { list -> list.firstOrNull { it.id == id } }.distinctUntilChanged()

    override suspend fun probe(url: String, headers: Map<String, String>): StreamProbe = withContext(Dispatchers.IO) {
        val result = try {
            // Cookie/Authorization go only to the manifest's own site (playlists may list segments, keys and
            // variants on any host): bound here, applied by the transport for every request (CredentialScope, S-02).
            val bound = CredentialScope.bind(url, headers)
            val m = resolver.probe(url, bound)
            probed[url] = m to bound
            StreamProbe(m, m.refusal)
        } catch (e: StreamRefusedException) {
            StreamProbe(null, e.toRefusal())
        } catch (e: Exception) {
            // Never swallowed: the picker shows the reason and this detail (bug-streams 0.3.0).
            StreamProbe(null, com.powerfast.streams.model.Refusal(com.powerfast.streams.model.RefusalReason.MALFORMED, e.message ?: e.javaClass.simpleName))
        }
        logProbe(url, result)
        result
    }

    /** One logcat line per probe for the emulator tests (e2e-media): host, outcome and reason only — no path, query or headers. */
    private fun logProbe(url: String, p: StreamProbe) {
        val host = runCatching { java.net.URI(url).host }.getOrNull() ?: "?"
        val m = p.manifest
        val line = if (p.refusal == null && m != null) {
            "probe ok host=$host protocol=${m.protocol} variants=${m.variants.size} audio=${m.audio.size} subs=${m.subtitles.size}"
        } else {
            "probe refused host=$host reason=${p.refusal?.reason}"
        }
        runCatching { android.util.Log.i(LOG_TAG, line) }
    }

    companion object {
        const val LOG_TAG = "PfStreams"
    }

    /** A moving playlist cannot safely be restored from a persisted VOD request. */
    suspend fun startLiveClip(manifest: StreamManifest, fileName: String, maxSeconds: Int? = 60): Long {
        val (cached, headers) = probed[manifest.sourceUrl] ?: error("Probe the live stream again")
        require(cached === manifest) { "The live stream changed. Open it again." }
        val variant = requireNotNull(manifest.clipVariant)
        val clip = if (maxSeconds == null) null else withContext(Dispatchers.IO) { resolver.planLiveClip(manifest, headers, maxSeconds) }
        val id = ids.incrementAndGet()
        val request = Request(manifest, headers, variant, null, emptyList(), fileName, frozenClip = clip, recording = maxSeconds == null)
        val active = Running(request)
        running[id] = active
        put(StreamJob(id, manifest.sourceUrl, fileName, variant.qualityLabel, StreamJobState.QUEUED, recording = request.recording))
        launch(id, active)
        return id
    }

    override suspend fun start(variant: StreamVariant, audio: StreamRendition?, subtitles: List<StreamRendition>, fileName: String): Long =
        start(variant, audio, subtitles, fileName, jobId = null)

    /**
     * As [start], with a fixed [jobId] (lead integration): a request persisted by the app is started again
     * after process death with its old id, so the same work folder and segment journal are reused (resume).
     */
    suspend fun start(variant: StreamVariant, audio: StreamRendition?, subtitles: List<StreamRendition>, fileName: String, jobId: Long?): Long {
        val (manifest, headers) = probed.values.firstOrNull { (m, _) -> variant in m.variants }
            ?: throw IllegalArgumentException("variant ${variant.id} was not returned by probe()")
        manifest.refusal?.let { throw it.toException() }
        val subs = if (config.subtitleSideFiles) subtitles else emptyList()
        if (jobId != null) {
            require(!running.containsKey(jobId)) { "job $jobId is already running" }
            ids.updateAndGet { maxOf(it, jobId) }
        }
        val id = jobId ?: ids.incrementAndGet()
        val r = Running(Request(manifest, headers, variant, audio, subs, fileName))
        running[id] = r
        put(StreamJob(id, manifest.sourceUrl, fileName, variant.qualityLabel, StreamJobState.QUEUED))
        launch(id, r)
        return id
    }

    /**
     * r1b: starts job [jobId] again from a freshly probed manifest (its signed links expired). The work folder
     * and the segment journal are kept, so parts already downloaded are not fetched again.
     * @throws IllegalStateException if the job is still running.
     */
    suspend fun restart(jobId: Long, variant: StreamVariant, audio: StreamRendition?, subtitles: List<StreamRendition>, fileName: String): Long {
        val old = running[jobId]
        if (old != null) {
            check(old.job?.isActive != true) { "job $jobId is still running" }
            running.remove(jobId)
        }
        return start(variant, audio, subtitles, fileName, jobId)
    }

    override suspend fun pause(id: Long) {
        val r = running[id] ?: return
        r.pauseRequested = true
        if (state.value.firstOrNull { it.id == id }?.state == StreamJobState.QUEUED) {
            if (r.request.recording) return cancel(id)
            r.job?.cancel()
        }
        if (r.request.recording) r.stopPolling.complete(Unit) else r.downloader?.pause()
        r.job?.join()
        if (r.request.recording) return
        edit(id) { if (it.state == StreamJobState.COMPLETED) it else it.copy(state = StreamJobState.PAUSED, bytesPerSecond = 0) }
    }

    override suspend fun resume(id: Long) {
        val r = running[id] ?: return
        val s = state.value.firstOrNull { it.id == id }?.state
        if (s != StreamJobState.PAUSED && s != StreamJobState.FAILED) return
        if (r.job?.isActive == true || r.request.recording) return
        r.pauseRequested = false
        r.downloader = null
        edit(id) { it.copy(state = StreamJobState.QUEUED, failure = null, failureCode = null) }
        launch(id, r)
    }

    override suspend fun cancel(id: Long) {
        val r = running[id] ?: return
        val status = state.value.firstOrNull { it.id == id }?.state
        if (status == StreamJobState.MERGING) return
        r.cancelled = true
        r.stopPolling.complete(Unit)
        if (status == StreamJobState.QUEUED) r.job?.cancel()
        r.downloader?.cancel()
        r.job?.join()
        workDir(id).deleteRecursively()
        edit(id) { if (it.state == StreamJobState.COMPLETED) it else it.copy(state = StreamJobState.CANCELLED, bytesPerSecond = 0) }
        running.remove(id)
    }

    /** Work folder of a job; stable for the request so a re-run resumes from the journal. */
    private fun workDir(id: Long) = File(config.workRoot, "stream-$id")

    private fun launch(id: Long, r: Running) {
        r.job = scope.launch {
            limiter.withPermit { runJob(id, r) }
        }
    }

    private suspend fun runJob(id: Long, r: Running) {
        val req = r.request
        try {
            edit(id) { it.copy(state = StreamJobState.RESOLVING) }
            if (r.cancelled) return
            if (req.recording) {
                recordLive(id, r)
                return
            }
            val plan = req.frozenClip ?: resolver.plan(req.manifest, req.variant, req.audio, req.subtitles, req.headers)
            if (r.cancelled) return
            if (r.pauseRequested) {
                edit(id) { it.copy(state = StreamJobState.PAUSED) }
                return
            }
            val dir = workDir(id)
            val d = StreamDownloader(plan, transport, dir, req.headers, config.download, Listener(id), config.policy)
            r.downloader = d
            if (r.pauseRequested) d.pause()
            edit(id) { it.copy(state = StreamJobState.DOWNLOADING) }
            val result = d.run()
            when (result.status) {
                StreamStatus.PAUSED -> edit(id) { it.copy(state = StreamJobState.PAUSED, bytesPerSecond = 0) }
                StreamStatus.CANCELLED -> edit(id) { it.copy(state = StreamJobState.CANCELLED, bytesPerSecond = 0) }
                StreamStatus.FAILED -> edit(id) {
                    it.copy(state = StreamJobState.FAILED, failure = result.message, failureCode = result.failure?.name, bytesPerSecond = 0)
                }
                StreamStatus.COMPLETE -> {
                    edit(id) { it.copy(state = StreamJobState.MERGING, bytesPerSecond = 0) }
                    val out = mergeHost.run(req.fileName) {
                        StreamFinisher(processor).finish(plan, result.trackFiles, config.outputDir, req.fileName)
                    }
                    dir.deleteRecursively()
                    val gapNote = if (result.gaps > 0) listOf("${result.gaps} part(s) were marked EXT-X-GAP by the server and are missing") else emptyList()
                    edit(id) {
                        it.copy(
                            state = StreamJobState.COMPLETED,
                            outputFiles = out.files.map { f -> f.absolutePath },
                            subtitleFiles = out.subtitleFiles.map { f -> f.absolutePath },
                            notes = out.notes + gapNote,
                        )
                    }
                }
            }
        } catch (e: StreamRefusedException) {
            edit(id) { it.copy(state = StreamJobState.FAILED, failure = e.message, failureCode = e.reason.name) }
        } catch (e: Exception) {
            edit(id) { it.copy(state = StreamJobState.FAILED, failure = e.message ?: e.toString(), failureCode = "UNKNOWN") }
        }
    }

    /** Stop saves complete MPEG-TS segments. Cancel discards the private staging file. */
    private suspend fun recordLive(id: Long, r: Running) {
        val req = r.request
        val dir = workDir(id)
        val batch = File(dir, "window")
        val staging = File(dir, "recording.ts")
        var sequence: Long? = null
        var parts = 0
        var duration = 0.0
        var firstPlan: StreamPlan? = null
        var interrupted = false
        try {
            check(dir.mkdirs() || dir.isDirectory)
            staging.outputStream().buffered().use { output ->
                while (!r.cancelled) {
                    val window = try {
                        resolver.nextLiveWindow(req.manifest, req.headers, sequence)
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException || sequence == null) throw e
                        interrupted = true
                        break
                    }
                    if (r.cancelled) return
                    val plan = window.plan
                    if (plan != null) {
                        val downloader = StreamDownloader(
                            plan, transport, batch, req.headers, config.download, policy = config.policy,
                        )
                        r.downloader = downloader
                        if (r.cancelled) return
                        val result = downloader.run()
                        if (r.cancelled) return
                        if (result.status != StreamStatus.COMPLETE || result.gaps != 0) {
                            if (sequence == null) error(result.message ?: "Incomplete live window")
                            interrupted = true
                            break
                        }
                        if (firstPlan == null) firstPlan = plan
                        result.trackFiles.single().inputStream().use { it.copyTo(output) }
                        output.flush()
                        check(batch.deleteRecursively())
                        sequence = window.lastSequence
                        parts += plan.tracks.single().segments.size
                        duration += plan.tracks.single().durationSec
                        edit(id) {
                            it.copy(state = StreamJobState.DOWNLOADING, partsDone = parts, bytes = staging.length())
                        }
                    }
                    if (window.ended || r.pauseRequested) break
                    kotlinx.coroutines.withTimeoutOrNull(window.delayMillis) { r.stopPolling.await() }
                    if (r.pauseRequested) break
                }
            }
            if (r.cancelled) return
            val track = requireNotNull(firstPlan).tracks.single()
            val summary = track.copy(segments = listOf(track.segments.first().copy(durationSec = duration)))
            edit(id) { it.copy(state = StreamJobState.MERGING) }
            val out = mergeHost.run(req.fileName) {
                StreamFinisher(processor).finish(StreamPlan(listOf(summary)), listOf(staging), config.outputDir, req.fileName)
            }
            edit(id) {
                it.copy(
                    state = StreamJobState.COMPLETED,
                    outputFiles = out.files.map { file -> file.absolutePath },
                    notes = out.notes,
                    recordingInterrupted = interrupted,
                )
            }
            running.remove(id, r)
        } finally {
            dir.deleteRecursively()
        }
    }

    private inner class Listener(private val id: Long) : StreamDownloadListener {
        override fun onProgress(p: StreamProgress) {
            edit(id) { it.copy(partsDone = p.partsDone, partsTotal = p.partsTotal, bytes = p.bytes, bytesPerSecond = p.bytesPerSecond) }
        }
    }

    private fun put(job: StreamJob) = state.update { list -> list.filterNot { it.id == job.id } + job }

    private fun edit(id: Long, f: (StreamJob) -> StreamJob) = state.update { list -> list.map { if (it.id == id) f(it) else it } }
}
