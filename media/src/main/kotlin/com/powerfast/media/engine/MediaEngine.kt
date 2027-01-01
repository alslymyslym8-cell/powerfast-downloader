package com.powerfast.media.engine

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.util.Log
import com.powerfast.media.ExistsPolicy
import com.powerfast.media.MediaApi
import com.powerfast.media.MediaResult
import com.powerfast.media.MediaWorkHost
import com.powerfast.media.OutputTarget
import com.powerfast.media.core.ContainerFormat
import com.powerfast.media.core.IntegrityCode
import com.powerfast.media.core.MediaInfo
import com.powerfast.media.core.MediaInspector
import com.powerfast.media.core.TrackInfo
import com.powerfast.media.core.TrackType
import com.powerfast.media.core.plan.AndroidMime
import com.powerfast.media.core.plan.MediaOperation
import com.powerfast.media.core.plan.MediaPlanner
import com.powerfast.media.core.plan.OperationPlan
import com.powerfast.media.core.plan.OutputContainer
import com.powerfast.media.core.plan.PlanAction
import com.powerfast.media.core.plan.TranscodeTarget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

/**
 * [MediaApi] on Media3 Transformer and the platform extractor/muxer. Order for a stream copy into
 * MP4: Media3 transmux first (ADR-011), then the platform sample copy; other containers and
 * key-frame trim use the platform sample copy directly. Every output is written to a temporary
 * file, inspected with :media-core, and only then moved to its name.
 */
internal class MediaEngine(
    private val context: Context,
    private val host: MediaWorkHost,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : MediaApi {
    override val planner: MediaPlanner by lazy { MediaPlanner(Build.VERSION.SDK_INT, AndroidDeviceCodecs()) }
    private val transformer = TransformerRunner(context)

    override suspend fun inspect(file: File): MediaInfo = withContext(io) {
        val structural = MediaInspector.inspect(file)
        val size = file.length()
        val platform = { PlatformInspector.inspect(size, { it.setDataSource(file.absolutePath) }, { it.setDataSource(file.absolutePath) }) }
        resolve(structural, platform)
    }

    override suspend fun inspect(uri: Uri): MediaInfo = withContext(io) {
        val pfd = openDescriptor(context, uri) ?: return@withContext MediaInfo(ContainerFormat.UNKNOWN)
        val source = DescriptorSource(pfd)
        try {
            val structural = MediaInspector.inspect(source)
            val size = source.size.takeIf { it >= 0 }
            resolve(structural) { PlatformInspector.inspect(size, { it.setDataSource(context, uri, null) }, { it.setDataSource(context, uri) }) }
        } finally {
            source.close()
        }
    }

    /** Structure first; the platform only for containers the structure reader does not know, or to fill gaps (never for protected files). */
    private fun resolve(structural: MediaInfo, platform: () -> MediaInfo?): MediaInfo = when {
        structural.protection.isProtected -> structural
        structural.container == ContainerFormat.UNKNOWN -> platform() ?: structural
        structural.tracks.isNotEmpty() && PlatformInspector.needsAugment(structural) -> PlatformInspector.augment(structural, platform())
        else -> structural
    }

    override suspend fun thumbnail(file: File, atMs: Long?, maxSizePx: Int): Bitmap? = withContext(io) {
        // no frame is taken from a protected file
        if (MediaInspector.inspect(file).protection.isProtected) null else Thumbnails.of(file, atMs, maxSizePx)
    }

    // ---------- operations ----------

    override suspend fun remux(input: File, target: OutputTarget, preferred: OutputContainer?, onProgress: (Float) -> Unit): MediaResult {
        val info = structure(input)
        return execute(planner.remux(info, preferred), listOf(input to info), target, onProgress)
    }

    override suspend fun extractAudio(input: File, target: OutputTarget, trackIndex: Int?, onProgress: (Float) -> Unit): MediaResult {
        val info = structure(input)
        return execute(planner.extractAudio(info, trackIndex), listOf(input to info), target, onProgress)
    }

    override suspend fun extractVideo(input: File, target: OutputTarget, onProgress: (Float) -> Unit): MediaResult {
        val info = structure(input)
        return execute(planner.extractVideo(info), listOf(input to info), target, onProgress)
    }

    override suspend fun merge(video: File, audio: File, target: OutputTarget, preferred: OutputContainer?, onProgress: (Float) -> Unit): MediaResult {
        val v = structure(video); val a = structure(audio)
        return execute(planner.merge(v, a, preferred), listOf(video to v, audio to a), target, onProgress)
    }

    override suspend fun trim(input: File, startMs: Long, endMs: Long, target: OutputTarget, onProgress: (Float) -> Unit): MediaResult {
        val info = structure(input)
        return execute(planner.trim(info, startMs, endMs), listOf(input to info), target, onProgress, startMs, endMs)
    }

    override suspend fun transcode(input: File, target: OutputTarget, codecs: TranscodeTarget, userRequested: Boolean, onProgress: (Float) -> Unit): MediaResult {
        val info = structure(input)
        return execute(planner.transcode(info, codecs, userRequested), listOf(input to info), target, onProgress, codecs = codecs)
    }

    /** The plan is made from the file structure only: the platform's view never overrides a protection or integrity finding. */
    private suspend fun structure(file: File): MediaInfo = withContext(io) {
        val s = MediaInspector.inspect(file)
        // Containers the structure reader does not know (ASF, FLV…): plan from what the platform exposes.
        if (s.container == ContainerFormat.UNKNOWN && file.length() > 0) PlatformInspector.inspect(file.length(), { it.setDataSource(file.absolutePath) }, { it.setDataSource(file.absolutePath) }) ?: s else s
    }

    private fun destination(target: OutputTarget, extension: String): File {
        target.directory.mkdirs()
        val clean = target.baseName.replace(Regex("[\\\\/:*?\"<>|\\u0000-\\u001f]"), "_").trim().trim('.').ifEmpty { "media" }.take(120)
        val first = File(target.directory, "$clean.$extension")
        if (target.existsPolicy != ExistsPolicy.RENAME || !first.exists()) return first
        var n = 1
        while (true) { val f = File(target.directory, "$clean ($n).$extension"); if (!f.exists()) return f; n++ }
    }

    private suspend fun execute(
        plan: OperationPlan, sources: List<Pair<File, MediaInfo>>, target: OutputTarget, onProgress: (Float) -> Unit,
        startMs: Long? = null, endMs: Long? = null, codecs: TranscodeTarget? = null,
    ): MediaResult {
        val container = plan.container
        if (!plan.possible || container == null) return MediaResult.Refused(plan)
        val out = destination(target, container.extension)
        if (out.exists() && target.existsPolicy == ExistsPolicy.SKIP) return MediaResult.Skipped(out, plan)
        if (sources.any { it.first.absoluteFile == out.absoluteFile }) return MediaResult.Failed(plan, "the output would overwrite its own input")
        val temp = File(out.parentFile, ".${out.name}.pfpart")

        return host.run(plan.operation, out.name) {
            withContext(io) {
                val job = coroutineContext[Job]
                val active = { job?.isActive != false }
                val notes = ArrayList(plan.notes)
                try {
                    temp.delete()
                    val engine = perform(plan, container, sources, temp, onProgress, active, startMs, endMs, codecs, notes)
                    val written = MediaInspector.inspect(temp)
                    val problem = check(plan, written, sources, startMs, endMs)
                    if (problem != null) {
                        temp.delete()
                        return@withContext MediaResult.Failed(plan, problem)
                    }
                    if (out.exists() && !out.delete()) { temp.delete(); return@withContext MediaResult.Failed(plan, "the existing output file could not be replaced") }
                    if (!temp.renameTo(out)) { temp.delete(); return@withContext MediaResult.Failed(plan, "the output could not be moved to its name") }
                    MediaResult.Done(out, plan, written, engine, notes)
                } catch (e: CancellationException) {
                    temp.delete()
                    throw e
                } catch (e: InterruptedException) {
                    temp.delete()
                    throw CancellationException("media operation cancelled")
                } catch (e: CopyFailure) {
                    temp.delete()
                    MediaResult.Failed(plan, e.message ?: "copy failed")
                } catch (e: Exception) {
                    temp.delete()
                    Log.w(TAG, "media operation failed", e)
                    MediaResult.Failed(plan, "${e.javaClass.simpleName}: ${e.message}")
                }
            }
        }
    }

    private fun picks(info: MediaInfo, kept: List<Int>): List<CopyInput.Pick> = kept.mapNotNull { index ->
        val t = info.tracks.firstOrNull { it.index == index } ?: return@mapNotNull null
        val ordinal = info.tracks.filter { it.type == t.type }.indexOf(t)
        CopyInput.Pick(t.type, ordinal, t.codec)
    }

    /** Runs the plan into [temp]; returns the name of the engine that produced the file. */
    private suspend fun perform(
        plan: OperationPlan, container: OutputContainer, sources: List<Pair<File, MediaInfo>>, temp: File, onProgress: (Float) -> Unit, active: () -> Boolean,
        startMs: Long?, endMs: Long?, codecs: TranscodeTarget?, notes: MutableList<String>,
    ): String {
        val (file, info) = sources[0]
        val totalMs = sources.mapNotNull { it.second.durationMs }.maxOrNull()

        if (plan.action == PlanAction.TRANSCODE) {
            val c = codecs!!
            val v = info.video.firstOrNull(); val a = info.audio.firstOrNull()
            val job = TransformerRunner.Job(
                video = null, audio = null, single = file, removeAudio = c.audioCodec == null || a == null, removeVideo = c.videoCodec == null || v == null,
                videoMime = c.videoCodec?.takeIf { v != null && v.codec != it }?.let { AndroidMime.of(it) },
                audioMime = c.audioCodec?.takeIf { a != null && a.codec != it }?.let { AndroidMime.of(it) },
            )
            transformer.export(job, temp, onProgress)?.let { throw CopyFailure(it) }
            notes += "re-encoded with device codecs on the user's request"
            return "media3-transformer (transcode)"
        }

        if (plan.action == PlanAction.RAW_STREAM_COPY) {
            StreamCopier.rawAudio(CopyInput(file, picks(info, plan.keptTracks)), temp, totalMs, onProgress, active)
            return "platform extractor (raw MPEG audio frames)"
        }

        val inputs: List<CopyInput> = if (plan.operation == MediaOperation.MERGE) {
            val (audioFile, audioInfo) = sources[1]
            listOf(CopyInput(file, picks(info, listOf(info.video.first().index))), CopyInput(audioFile, picks(audioInfo, listOf(audioInfo.audio.first().index))))
        } else listOf(CopyInput(file, picks(info, plan.keptTracks)))

        // Media3 first for MP4 when it can express the selection: at most one video and one audio track, no trim.
        val mp4 = container == OutputContainer.MP4 || container == OutputContainer.M4A
        if (mp4 && plan.operation != MediaOperation.TRIM) {
            val job: TransformerRunner.Job? = when (plan.operation) {
                MediaOperation.MERGE -> TransformerRunner.Job(video = file, audio = sources[1].first, single = null)
                MediaOperation.REMUX, MediaOperation.TRANSCODE -> if (info.video.size <= 1 && info.audio.size <= 1) TransformerRunner.Job(null, null, file) else null
                MediaOperation.EXTRACT_VIDEO -> if (info.video.size == 1) TransformerRunner.Job(null, null, file, removeAudio = true) else null
                MediaOperation.EXTRACT_AUDIO -> if (info.audio.size == 1) TransformerRunner.Job(null, null, file, removeVideo = true) else null
                else -> null
            }
            if (job != null) {
                val error = transformer.export(job, temp, onProgress)
                if (error == null && check(plan, MediaInspector.inspect(temp), sources, null, null) == null) return "media3-transformer (transmux)"
                temp.delete()
                notes += "Media3 could not transmux this file (${error ?: "its output failed the check"}); the platform sample copy was used"
            }
        }
        val realStart = StreamCopier.mux(inputs, temp, container, startMs, endMs, totalMs, onProgress, active)
        if (startMs != null && realStart != startMs) notes += "the cut starts at $realStart ms (key frame at or before $startMs ms)"
        return "platform muxer (sample copy)"
    }

    /** Structural check of the written file: tracks present, codecs unchanged for copies, duration in range. Null when fine. */
    private fun check(plan: OperationPlan, written: MediaInfo, sources: List<Pair<File, MediaInfo>>, startMs: Long?, endMs: Long?): String? {
        if (written.container == ContainerFormat.UNKNOWN) return "the output is not a readable media file"
        if (written.has(IntegrityCode.TRUNCATED) || written.has(IntegrityCode.MOOV_MISSING)) return "the output is incomplete: ${written.warnings.joinToString { it.detail }}"
        if (written.tracks.none { it.type == TrackType.VIDEO || it.type == TrackType.AUDIO }) return "the output has no audio or video track"

        if (plan.action != PlanAction.TRANSCODE) {
            val expected: List<TrackInfo> = if (plan.operation == MediaOperation.MERGE) listOf(sources[0].second.video.first(), sources[1].second.audio.first())
            else plan.keptTracks.mapNotNull { i -> sources[0].second.tracks.firstOrNull { it.index == i } }
            for (type in listOf(TrackType.VIDEO, TrackType.AUDIO)) {
                val want = expected.filter { it.type == type }.map { it.codec }.sorted()
                val got = written.tracks.filter { it.type == type }.map { it.codec }.sorted()
                if (want != got) return "the output holds ${got.ifEmpty { listOf("no") }.joinToString()} ${type.name.lowercase()} where ${want.ifEmpty { listOf("none") }.joinToString()} was expected"
            }
        }
        val sourceMs = if (plan.operation == MediaOperation.MERGE) minOf(sources[0].second.durationMs ?: Long.MAX_VALUE, sources[1].second.durationMs ?: Long.MAX_VALUE).takeIf { it != Long.MAX_VALUE }
        else sources[0].second.durationMs
        val outMs = written.durationMs
        if (plan.operation == MediaOperation.TRIM) {
            if (outMs == null || outMs <= 0) return "the trimmed file has no duration"
            if (endMs != null && outMs > endMs + 2000) return "the trimmed file is longer than the requested end"
        } else if (sourceMs != null && outMs != null && sourceMs > 0) {
            val tolerance = maxOf(2000.0, sourceMs * 0.03)
            if (plan.operation == MediaOperation.MERGE) { if (outMs + tolerance < sourceMs) return "the merged file is shorter than its sources ($outMs ms of $sourceMs ms)" }
            else if (abs(outMs - sourceMs) > tolerance) return "the output lasts $outMs ms, the source $sourceMs ms"
        }
        return null
    }
}
