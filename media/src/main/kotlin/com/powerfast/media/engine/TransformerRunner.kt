package com.powerfast.media.engine

import android.content.Context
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
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume

/**
 * Media3 Transformer (Apache-2.0) exports. With no effects and no target MIME type Transformer
 * transmuxes: samples go from extractor to muxer untouched. A target MIME type makes it transcode
 * with the device's MediaCodec. Output is MP4 (Transformer's muxer).
 */
@OptIn(UnstableApi::class)
internal class TransformerRunner(private val context: Context) {
    /** What to export. [videoMime]/[audioMime] non-null means "transcode to this type". */
    class Job(
        val video: File?,
        val audio: File?,
        val single: File?,
        val removeAudio: Boolean = false,
        val removeVideo: Boolean = false,
        val videoMime: String? = null,
        val audioMime: String? = null,
    )

    /** @return null on success, else an English failure message. */
    suspend fun export(job: Job, output: File, onProgress: (Float) -> Unit): String? = suspendCancellableCoroutine { cont ->
        output.delete()
        val thread = HandlerThread("pf-media-export").apply { start() }
        val handler = Handler(thread.looper)
        var transformer: Transformer? = null
        var finished = false

        fun finish(error: String?) {
            if (finished) return
            finished = true
            handler.removeCallbacksAndMessages(null)
            thread.quitSafely()
            if (cont.isActive) cont.resume(error)
        }

        val poll = object : Runnable {
            private val holder = ProgressHolder()
            override fun run() {
                val t = transformer ?: return
                if (finished) return
                try {
                    if (t.getProgress(holder) == Transformer.PROGRESS_STATE_AVAILABLE) onProgress(holder.progress / 100f)
                } catch (e: Exception) {
                    Log.i(TAG, "progress not available: ${e.javaClass.simpleName}")
                }
                handler.postDelayed(this, 500)
            }
        }

        handler.post {
            try {
                val builder = Transformer.Builder(context)
                    .setLooper(thread.looper)
                    .addListener(object : Transformer.Listener {
                        override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                            finish(if (output.length() > 0) null else "Media3 wrote an empty file")
                        }

                        override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                            Log.w(TAG, "Media3 export failed: ${exportException.errorCodeName}", exportException)
                            finish("Media3 export failed: ${exportException.errorCodeName}")
                        }
                    })
                job.videoMime?.let { builder.setVideoMimeType(it) }
                job.audioMime?.let { builder.setAudioMimeType(it) }
                val t = builder.build()
                transformer = t
                val single = job.single
                if (single != null) {
                    val item = EditedMediaItem.Builder(MediaItem.fromUri(Uri.fromFile(single))).setRemoveAudio(job.removeAudio).setRemoveVideo(job.removeVideo).build()
                    t.start(item, output.absolutePath)
                } else {
                    val v = EditedMediaItem.Builder(MediaItem.fromUri(Uri.fromFile(job.video!!))).setRemoveAudio(true).build()
                    val a = EditedMediaItem.Builder(MediaItem.fromUri(Uri.fromFile(job.audio!!))).setRemoveVideo(true).build()
                    @Suppress("DEPRECATION")
                    val composition = Composition.Builder(listOf(EditedMediaItemSequence(listOf(v)), EditedMediaItemSequence(listOf(a))))
                        .setTransmuxVideo(job.videoMime == null)
                        .setTransmuxAudio(job.audioMime == null)
                        .build()
                    t.start(composition, output.absolutePath)
                }
                handler.postDelayed(poll, 500)
            } catch (e: Exception) {
                Log.w(TAG, "Media3 export could not start", e)
                finish("Media3 export could not start: ${e.javaClass.simpleName}")
            }
        }

        cont.invokeOnCancellation {
            handler.post {
                finished = true
                runCatching { transformer?.cancel() }
                handler.removeCallbacksAndMessages(null)
                thread.quitSafely()
            }
        }
    }
}
