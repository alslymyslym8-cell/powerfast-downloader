package com.powerfast.streams.android.media

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import com.powerfast.streams.job.MediaProcessor
import com.powerfast.streams.plan.OutputFormat
import java.io.File
import java.nio.ByteBuffer
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.abs

/**
 * Remux and merge without re-encoding (ADR-011: Media3 first; FR-143 B-0366; D-105 §10 "avoid transcoding
 * whenever remuxing is sufficient").
 *
 * Order: (1) Media3 Transformer, which transmuxes when no edit is asked for; (2) the platform
 * MediaExtractor + MediaMuxer (MP4 or WebM, sample copy); (3) give up, and the caller keeps the delivered
 * container (TS) or the separate tracks. Every output is checked: it must open and its duration must be
 * within the tolerance of the playlist's duration ("within one segment", FR-143 / FR-384).
 *
 * Blocking; call off the main thread (the engine runs it on Dispatchers.IO inside the merge host).
 */
@OptIn(UnstableApi::class)
class Media3Processor(
    private val context: Context,
    private val timeoutMs: Long = TimeUnit.HOURS.toMillis(3),
    /** Allowed duration difference: the larger of this and 2 % of the expected duration. */
    private val toleranceSec: Double = 12.0,
) : MediaProcessor {

    override fun remux(input: File, output: File, format: OutputFormat, expectedDurationSec: Double?): Boolean {
        if (format == OutputFormat.MP4 || format == OutputFormat.M4A) {
            if (transformer(output) { t -> t.start(MediaItem.fromUri(Uri.fromFile(input)), output.absolutePath) } && verify(output, expectedDurationSec)) return true
            output.delete()
        }
        if (format == OutputFormat.MP4 || format == OutputFormat.M4A || format == OutputFormat.WEBM) {
            if (platformMux(listOf(input to null), output, format) && verify(output, expectedDurationSec)) return true
            output.delete()
        }
        return false
    }

    override fun merge(video: File, audio: File, output: File, format: OutputFormat, expectedDurationSec: Double?): Boolean {
        if (format == OutputFormat.MP4) {
            val ok = transformer(output) { t ->
                val v = EditedMediaItem.Builder(MediaItem.fromUri(Uri.fromFile(video))).setRemoveAudio(true).build()
                val a = EditedMediaItem.Builder(MediaItem.fromUri(Uri.fromFile(audio))).setRemoveVideo(true).build()
                @Suppress("DEPRECATION")
                val composition = Composition.Builder(listOf(EditedMediaItemSequence(listOf(v)), EditedMediaItemSequence(listOf(a))))
                    .setTransmuxVideo(true)
                    .setTransmuxAudio(true)
                    .build()
                t.start(composition, output.absolutePath)
            }
            if (ok && verify(output, expectedDurationSec)) return true
            output.delete()
        }
        if (format == OutputFormat.MP4 || format == OutputFormat.WEBM) {
            if (platformMux(listOf(video to "video/", audio to "audio/"), output, format) && verify(output, expectedDurationSec)) return true
            output.delete()
        }
        return false
    }

    /** Runs one Transformer export on its own looper thread and waits for it. */
    private fun transformer(output: File, start: (Transformer) -> Unit): Boolean {
        output.delete()
        val thread = HandlerThread("pf-media3-export").apply { start() }
        val done = CountDownLatch(1)
        var ok = false
        val handler = Handler(thread.looper)
        var transformer: Transformer? = null
        handler.post {
            try {
                val t = Transformer.Builder(context)
                    .setLooper(thread.looper)
                    .addListener(object : Transformer.Listener {
                        override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                            ok = true
                            done.countDown()
                        }

                        override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                            Log.w(TAG, "Media3 export failed: ${exportException.errorCodeName}", exportException)
                            done.countDown()
                        }
                    })
                    .build()
                transformer = t
                start(t)
            } catch (e: Exception) {
                Log.w(TAG, "Media3 export could not start", e)
                done.countDown()
            }
        }
        val finished = done.await(timeoutMs, TimeUnit.MILLISECONDS)
        if (!finished) handler.post { transformer?.cancel() }
        thread.quitSafely()
        return finished && ok && output.length() > 0
    }

    /**
     * Sample copy with the platform muxer. [inputs]: file and the MIME prefix of the tracks to take from it
     * (null = every audio and video track). Samples are interleaved by timestamp.
     */
    @SuppressLint("WrongConstant")
    private fun platformMux(inputs: List<Pair<File, String?>>, output: File, format: OutputFormat): Boolean {
        output.delete()
        val extractors = ArrayList<MediaExtractor>()
        var muxer: MediaMuxer? = null
        var started = false
        try {
            val mode = if (format == OutputFormat.WEBM) MediaMuxer.OutputFormat.MUXER_OUTPUT_WEBM else MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4
            val m = MediaMuxer(output.absolutePath, mode)
            muxer = m
            val trackMap = HashMap<Pair<Int, Int>, Int>()
            var maxInput = 1 shl 20
            inputs.forEachIndexed { ei, (file, prefix) ->
                val ex = MediaExtractor()
                ex.setDataSource(file.absolutePath)
                extractors += ex
                for (ti in 0 until ex.trackCount) {
                    val f = ex.getTrackFormat(ti)
                    val mime = f.getString(android.media.MediaFormat.KEY_MIME) ?: continue
                    val wanted = if (prefix != null) mime.startsWith(prefix) else (mime.startsWith("video/") || mime.startsWith("audio/"))
                    if (!wanted) continue
                    ex.selectTrack(ti)
                    if (f.containsKey(android.media.MediaFormat.KEY_MAX_INPUT_SIZE)) {
                        maxInput = maxOf(maxInput, f.getInteger(android.media.MediaFormat.KEY_MAX_INPUT_SIZE))
                    }
                    trackMap[ei to ti] = m.addTrack(f)
                }
            }
            if (trackMap.isEmpty()) return false
            m.start()
            started = true
            val buf = ByteBuffer.allocateDirect(maxInput.coerceAtMost(16 shl 20))
            val info = MediaCodec.BufferInfo()
            val active = extractors.indices.filter { extractors[it].sampleTrackIndex >= 0 }.toMutableList()
            while (active.isNotEmpty()) {
                val ei = active.minByOrNull { extractors[it].sampleTime }!!
                val ex = extractors[ei]
                val ti = ex.sampleTrackIndex
                val dst = trackMap[ei to ti]
                if (dst != null) {
                    buf.clear()
                    val size = ex.readSampleData(buf, 0)
                    if (size >= 0) {
                        val flags = if (ex.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC != 0) MediaCodec.BUFFER_FLAG_KEY_FRAME else 0
                        info.set(0, size, ex.sampleTime, flags)
                        m.writeSampleData(dst, buf, info)
                    }
                }
                if (!ex.advance() || ex.sampleTrackIndex < 0) active.remove(ei)
            }
            m.stop()
            started = false
            return output.length() > 0
        } catch (e: Exception) {
            Log.w(TAG, "platform muxer failed", e)
            return false
        } finally {
            if (started) runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
            extractors.forEach { runCatching { it.release() } }
        }
    }

    /** The output opens and its duration matches the playlist (when the playlist gave one). */
    fun verify(file: File, expectedDurationSec: Double?): Boolean {
        if (!file.isFile || file.length() == 0L) return false
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(file.absolutePath)
            val ms = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: return expectedDurationSec == null
            if (expectedDurationSec == null) return true
            val tol = maxOf(toleranceSec, expectedDurationSec * 0.02)
            abs(ms / 1000.0 - expectedDurationSec) <= tol
        } catch (e: Exception) {
            Log.w(TAG, "output check failed", e)
            false
        } finally {
            runCatching { r.release() }
        }
    }

    private companion object {
        const val TAG = "PfStreamsMedia"
    }
}
