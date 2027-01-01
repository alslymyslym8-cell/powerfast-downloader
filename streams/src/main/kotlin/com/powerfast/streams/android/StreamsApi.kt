package com.powerfast.streams.android

import com.powerfast.streams.model.Refusal
import com.powerfast.streams.model.StreamManifest
import com.powerfast.streams.model.StreamRendition
import com.powerfast.streams.model.StreamVariant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Result of [StreamsApi.probe]: the analysed manifest (null if it could not be read) and why it is refused, if it is. */
data class StreamProbe(val manifest: StreamManifest?, val refusal: Refusal?) {
    val downloadable: Boolean get() = manifest != null && refusal == null
}

enum class StreamJobState { QUEUED, RESOLVING, DOWNLOADING, PAUSED, MERGING, COMPLETED, FAILED, CANCELLED }

/** One stream job as the UI sees it. */
data class StreamJob(
    val id: Long,
    val manifestUrl: String,
    val fileName: String,
    /** e.g. "720p" or "128 kbps". */
    val qualityLabel: String,
    val state: StreamJobState,
    val partsDone: Int = 0,
    val partsTotal: Int = 0,
    val bytes: Long = 0,
    val bytesPerSecond: Long = 0,
    /** Final files (absolute paths); empty until COMPLETED. */
    val outputFiles: List<String> = emptyList(),
    val subtitleFiles: List<String> = emptyList(),
    /** Failure or refusal text (English, for logs); the UI maps [failureCode] to its own strings. */
    val failure: String? = null,
    val failureCode: String? = null,
    /** Notes such as "TS kept: remux failed" (FR-143 fallback) or EXT-X-GAP reports. */
    val notes: List<String> = emptyList(),
    val recording: Boolean = false,
    val recordingInterrupted: Boolean = false,
) {
    val fraction: Float get() = if (partsTotal > 0) partsDone.toFloat() / partsTotal else 0f
}

/**
 * HLS / DASH downloads (FR-384 A-0156, A-0157; FR-143 ADM-0097, B-0366). Implemented by
 * [StreamsEngine]; the lead wires it into the downloads service.
 */
interface StreamsApi {
    /** Reads and analyses the manifest; never downloads media. DRM and other refused classes come back in [StreamProbe.refusal]. */
    suspend fun probe(url: String, headers: Map<String, String> = emptyMap()): StreamProbe

    /**
     * Starts a job for [variant] of a manifest returned by [probe] in this process. [audio] null = the
     * variant's own audio. [subtitles] are saved as side files. Returns the job id.
     * @throws IllegalArgumentException if the variant does not belong to a probed manifest.
     * @throws com.powerfast.streams.model.StreamRefusedException if the manifest is refused.
     */
    suspend fun start(variant: StreamVariant, audio: StreamRendition?, subtitles: List<StreamRendition>, fileName: String): Long

    val jobs: StateFlow<List<StreamJob>>

    fun progress(id: Long): Flow<StreamJob?>

    suspend fun pause(id: Long)

    suspend fun resume(id: Long)

    suspend fun cancel(id: Long)
}
