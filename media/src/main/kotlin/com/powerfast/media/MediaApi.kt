package com.powerfast.media

import android.content.Context
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import com.powerfast.media.core.MediaInfo
import com.powerfast.media.core.plan.MediaOperation
import com.powerfast.media.core.plan.MediaPlanner
import com.powerfast.media.core.plan.OperationPlan
import com.powerfast.media.core.plan.OutputContainer
import com.powerfast.media.core.plan.TranscodeTarget
import com.powerfast.media.engine.MediaEngine
import java.io.File

/** What to do when the output file already exists (FDM-0152). */
enum class ExistsPolicy { RENAME, OVERWRITE, SKIP }

/** Where an operation writes: `<directory>/<baseName>.<extension chosen by the plan>`. */
data class OutputTarget(val directory: File, val baseName: String, val existsPolicy: ExistsPolicy = ExistsPolicy.RENAME)

sealed class MediaResult {
    abstract val plan: OperationPlan

    /** The output was written and passed the structural check. [output] is the inspection of the new file. */
    data class Done(val file: File, override val plan: OperationPlan, val output: MediaInfo, val engine: String, val notes: List<String>) : MediaResult()

    /** Nothing was attempted: the plan says why ([OperationPlan.reason], [OperationPlan.status]). */
    data class Refused(override val plan: OperationPlan) : MediaResult()

    /** The output exists and the policy is SKIP. */
    data class Skipped(val existing: File, override val plan: OperationPlan) : MediaResult()

    /** It was attempted and did not produce a valid file; nothing is left behind. */
    data class Failed(override val plan: OperationPlan, val message: String) : MediaResult()
}

/**
 * Hook for the app's foreground service (exposed, not wired). The engine calls [run] around every
 * long operation; the app passes a host that keeps a `mediaProcessing` foreground service alive
 * (Android 15+, ADR-005), like `ForegroundMergeHost` in :streams.
 */
interface MediaWorkHost {
    suspend fun <T> run(operation: MediaOperation, label: String, block: suspend () -> T): T
}

/** Runs the work with no host: tests, or a caller that already holds a suitable foreground service. */
object InlineMediaWorkHost : MediaWorkHost {
    override suspend fun <T> run(operation: MediaOperation, label: String, block: suspend () -> T): T = block()
}

/** Facts the app's service needs to host media work (ADR-005). */
object MediaForeground {
    const val PERMISSION_MEDIA_PROCESSING = "android.permission.FOREGROUND_SERVICE_MEDIA_PROCESSING"
    const val PERMISSION_DATA_SYNC = "android.permission.FOREGROUND_SERVICE_DATA_SYNC"

    /** Android 15 gives a mediaProcessing service six hours in 24; `Service.onTimeout(int, int)` must stop it. */
    const val MEDIA_PROCESSING_LIMIT_HOURS = 6

    /** mediaProcessing on API 35+, dataSync on API 29–34, untyped below. */
    fun serviceType(sdk: Int = Build.VERSION.SDK_INT): Int = when {
        sdk >= 35 -> ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING
        sdk >= 29 -> ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        else -> 0
    }
}

/**
 * Media processing (Directive §10). Every operation first asks the [planner]; a plan that is not
 * possible is returned as [MediaResult.Refused] without touching the file. Original quality is
 * kept: all operations copy samples, except [transcode], which runs only when the user asked.
 * Protected files (DRM or encrypted samples) are refused by every operation.
 *
 * All functions suspend and do their work off the main thread; cancelling the coroutine stops the
 * operation and removes the partial output.
 */
interface MediaApi {
    /** Device-aware planner: use it to show what each operation would do before running it. */
    val planner: MediaPlanner

    /** Structural inspection (:media-core); falls back to MediaExtractor / MediaMetadataRetriever for containers it does not read. */
    suspend fun inspect(file: File): MediaInfo

    /** Same for a content:// or file:// URI the app may read. */
    suspend fun inspect(uri: Uri): MediaInfo

    /** A video frame (at [atMs], default one tenth in) or the embedded cover of an audio file; null when there is none. */
    suspend fun thumbnail(file: File, atMs: Long? = null, maxSizePx: Int = 512): Bitmap?

    suspend fun remux(input: File, target: OutputTarget, preferred: OutputContainer? = null, onProgress: (Float) -> Unit = {}): MediaResult
    suspend fun extractAudio(input: File, target: OutputTarget, trackIndex: Int? = null, onProgress: (Float) -> Unit = {}): MediaResult
    suspend fun extractVideo(input: File, target: OutputTarget, onProgress: (Float) -> Unit = {}): MediaResult
    suspend fun merge(video: File, audio: File, target: OutputTarget, preferred: OutputContainer? = null, onProgress: (Float) -> Unit = {}): MediaResult

    /** Cuts [startMs, endMs) without re-encoding; the result starts at the key frame at or before [startMs]. */
    suspend fun trim(input: File, startMs: Long, endMs: Long, target: OutputTarget, onProgress: (Float) -> Unit = {}): MediaResult

    /** Re-encodes with device codecs. Refused unless [userRequested] is true. */
    suspend fun transcode(input: File, target: OutputTarget, codecs: TranscodeTarget, userRequested: Boolean, onProgress: (Float) -> Unit = {}): MediaResult
}

object Media {
    fun api(context: Context, host: MediaWorkHost = InlineMediaWorkHost): MediaApi = MediaEngine(context.applicationContext, host)
}
