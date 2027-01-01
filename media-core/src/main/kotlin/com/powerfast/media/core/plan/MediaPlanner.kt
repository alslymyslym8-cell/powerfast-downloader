package com.powerfast.media.core.plan

import com.powerfast.discovery.SupportStatus
import com.powerfast.media.core.Codecs
import com.powerfast.media.core.ContainerFormat
import com.powerfast.media.core.IntegrityCode
import com.powerfast.media.core.MediaInfo
import com.powerfast.media.core.TrackInfo
import com.powerfast.media.core.TrackType

/** Output containers the planner can choose. [deviceMuxer] is false when no Android or Media3 muxer writes it. */
enum class OutputContainer(val extension: String, val mime: String, val deviceMuxer: Boolean) {
    MP4("mp4", "video/mp4", true),
    M4A("m4a", "audio/mp4", true),
    WEBM("webm", "video/webm", true),
    /** Audio-only WebM. WebM is a Matroska subset, so the file is written with the .mka extension. */
    WEBM_AUDIO("mka", "audio/webm", true),
    OGG("ogg", "audio/ogg", true),
    /** The MPEG audio frames as they are: an .mp3 file is its own elementary stream. */
    MP3("mp3", "audio/mpeg", true),
    MKV("mkv", "video/x-matroska", false),
    MKA("mka", "audio/x-matroska", false),
}

enum class MediaOperation { REMUX, EXTRACT_AUDIO, EXTRACT_VIDEO, MERGE, TRIM, TRANSCODE }

enum class PlanAction {
    /** Samples are copied into another container; nothing is re-encoded. */
    COPY_STREAMS,
    /** The elementary stream is written as it is (MP3). */
    RAW_STREAM_COPY,
    /** Decode and encode with device codecs. Only ever planned on an explicit user request. */
    TRANSCODE,
    NOT_POSSIBLE,
}

/** Machine-readable reason, so the UI can show a translated sentence. */
enum class PlanReason {
    OK,
    /** The file signals DRM or encryption: no operation is offered (no DRM removal of any kind). */
    PROTECTED,
    /** The file could not be read as media, or has no usable track. */
    SOURCE_NOT_READABLE,
    NO_SUITABLE_TRACK,
    /** No muxer on the device holds these codecs together; an FFmpeg module would. */
    NO_DEVICE_MUXER,
    /** Copying is impossible and the user did not ask for transcoding. */
    TRANSCODE_NOT_REQUESTED,
    /** The device has no decoder or encoder for a codec the transcode needs. */
    NO_DEVICE_CODEC,
    INVALID_RANGE,
}

data class OperationPlan(
    val operation: MediaOperation,
    val action: PlanAction,
    val container: OutputContainer?,
    /** Directive §22 status of this operation for this input on this device. */
    val status: SupportStatus,
    val reason: PlanReason,
    /** English detail for logs and diagnostics. */
    val detail: String,
    /** Indices ([TrackInfo.index]) of the tracks that are written. */
    val keptTracks: List<Int> = emptyList(),
    /** Tracks that cannot be carried over, each with its reason. Never dropped silently. */
    val droppedTracks: List<Pair<Int, String>> = emptyList(),
    /** True when the same result could be reached by transcoding, if the user asks for it. */
    val transcodeWouldWork: Boolean = false,
    val notes: List<String> = emptyList(),
) {
    val possible: Boolean get() = action != PlanAction.NOT_POSSIBLE
}

/** What the device can decode and encode; the Android module answers from MediaCodecList. */
interface DeviceCodecs {
    fun hasDecoder(codec: String): Boolean
    fun hasEncoder(codec: String): Boolean

    /** Nothing available: the JVM, or a device query that failed. */
    object None : DeviceCodecs {
        override fun hasDecoder(codec: String) = false
        override fun hasEncoder(codec: String) = false
    }
}

data class TranscodeTarget(val videoCodec: String? = Codecs.H264, val audioCodec: String? = Codecs.AAC)

/** Android MIME types of the codec ids, both ways (MediaFormat.KEY_MIME). */
object AndroidMime {
    private val MAP = linkedMapOf(
        Codecs.H264 to "video/avc", Codecs.HEVC to "video/hevc", Codecs.AV1 to "video/av01", Codecs.VP9 to "video/x-vnd.on2.vp9", Codecs.VP8 to "video/x-vnd.on2.vp8",
        Codecs.MPEG4 to "video/mp4v-es", Codecs.H263 to "video/3gpp", Codecs.MPEG2_VIDEO to "video/mpeg2", Codecs.VVC to "video/vvc", Codecs.MJPEG to "video/mjpeg",
        Codecs.AAC to "audio/mp4a-latm", Codecs.OPUS to "audio/opus", Codecs.VORBIS to "audio/vorbis", Codecs.MP3 to "audio/mpeg", Codecs.MP2 to "audio/mpeg-L2",
        Codecs.FLAC to "audio/flac", Codecs.AC3 to "audio/ac3", Codecs.EAC3 to "audio/eac3", Codecs.AC4 to "audio/ac4", Codecs.DTS to "audio/vnd.dts",
        Codecs.TRUEHD to "audio/true-hd", Codecs.PCM to "audio/raw", Codecs.ALAC to "audio/alac", Codecs.AMR_NB to "audio/3gpp", Codecs.AMR_WB to "audio/amr-wb",
        Codecs.SUB_SRT to "application/x-subrip", Codecs.SUB_WEBVTT to "text/vtt", Codecs.SUB_TX3G to "text/3gpp-tt", Codecs.SUB_TTML to "application/ttml+xml",
    )
    private val REVERSE = MAP.entries.associate { it.value to it.key }

    fun of(codec: String): String? = MAP[codec]
    fun codecOf(mime: String): String = REVERSE[mime.lowercase()] ?: Codecs.UNKNOWN
}

/**
 * Decides what an operation can do with a file on a given Android API level, before anything is
 * written (Directive §5.5: "never assume that all streams can be merged into MP4"; §10: preserve
 * quality, no unnecessary transcoding, never imply a conversion without a decoder).
 *
 * The muxer tables are those of the platform `MediaMuxer`, which Media3 Transformer uses:
 * MP4 (H.264, MPEG-4, H.263, HEVC, AV1 from API 34; AAC, AMR), WebM (VP8, VP9; Vorbis, Opus),
 * Ogg (Opus, API 29+). Matroska has no muxer on the device: it needs the optional FFmpeg module (ADR-011).
 */
class MediaPlanner(private val apiLevel: Int, private val codecs: DeviceCodecs = DeviceCodecs.None) {

    private fun mp4Video(codec: String) = codec == Codecs.H264 || codec == Codecs.HEVC || codec == Codecs.MPEG4 || codec == Codecs.H263 || (codec == Codecs.AV1 && apiLevel >= 34)
    private fun mp4Audio(codec: String) = codec == Codecs.AAC || codec == Codecs.AMR_NB || codec == Codecs.AMR_WB
    private fun webmVideo(codec: String) = codec == Codecs.VP8 || codec == Codecs.VP9
    private fun webmAudio(codec: String) = codec == Codecs.VORBIS || codec == Codecs.OPUS

    /** True when the device muxer for [container] accepts [codec]. */
    fun canHold(container: OutputContainer, codec: String): Boolean = when (container) {
        OutputContainer.MP4 -> mp4Video(codec) || mp4Audio(codec)
        OutputContainer.M4A -> mp4Audio(codec)
        OutputContainer.WEBM -> webmVideo(codec) || webmAudio(codec)
        OutputContainer.WEBM_AUDIO -> webmAudio(codec)
        OutputContainer.OGG -> codec == Codecs.OPUS && apiLevel >= 29
        OutputContainer.MP3 -> codec == Codecs.MP3 || codec == Codecs.MP2
        OutputContainer.MKV, OutputContainer.MKA -> false
    }

    private fun refuse(op: MediaOperation, status: SupportStatus, reason: PlanReason, detail: String, transcode: Boolean = false, dropped: List<Pair<Int, String>> = emptyList()) =
        OperationPlan(op, PlanAction.NOT_POSSIBLE, null, status, reason, detail, droppedTracks = dropped, transcodeWouldWork = transcode)

    /** Checks shared by every operation; null when the input may be processed. */
    private fun gate(op: MediaOperation, info: MediaInfo): OperationPlan? {
        if (info.protection.isProtected || info.tracks.any { it.encrypted }) {
            val what = info.protection.drmSystems.joinToString().ifEmpty { info.protection.schemes.joinToString().ifEmpty { "encrypted samples" } }
            return refuse(op, SupportStatus.PROTECTED_NOT_DOWNLOADABLE, PlanReason.PROTECTED, "the file is protected ($what): it is not processed and nothing is decrypted")
        }
        if (info.container == ContainerFormat.UNKNOWN) return refuse(op, SupportStatus.UNKNOWN, PlanReason.SOURCE_NOT_READABLE, "the container was not identified")
        if (info.has(IntegrityCode.MOOV_MISSING)) return refuse(op, SupportStatus.UNSUPPORTED, PlanReason.SOURCE_NOT_READABLE, "the file has no movie index (moov): it cannot be read as it is")
        if (info.video.isEmpty() && info.audio.isEmpty()) return refuse(op, SupportStatus.UNSUPPORTED, PlanReason.SOURCE_NOT_READABLE, "no audio or video track was found")
        return null
    }

    private fun integrityNotes(info: MediaInfo): List<String> =
        info.warnings.filter { it.code == IntegrityCode.TRUNCATED || it.code == IntegrityCode.DURATION_MISMATCH }.map { "source: ${it.detail}" }

    private fun choose(video: List<TrackInfo>, audio: List<TrackInfo>, preferred: OutputContainer?): OutputContainer? {
        val av = video + audio
        val candidates = when {
            preferred != null -> listOf(preferred)
            video.isEmpty() -> listOf(OutputContainer.M4A, OutputContainer.OGG, OutputContainer.WEBM_AUDIO, OutputContainer.MP3)
            else -> listOf(OutputContainer.MP4, OutputContainer.WEBM)
        }
        return candidates.firstOrNull { c -> (c != OutputContainer.OGG && c != OutputContainer.MP3 || av.size == 1) && av.all { canHold(c, it.codec) } }
    }

    private fun copyPlan(op: MediaOperation, info: MediaInfo, video: List<TrackInfo>, audio: List<TrackInfo>, preferred: OutputContainer?, extraNotes: List<String> = emptyList(), others: List<TrackInfo> = emptyList()): OperationPlan {
        val dropped = others.map { it.index to (if (it.type == TrackType.SUBTITLE) "subtitle tracks cannot be written by the device muxers" else "data tracks are not copied") }
        val container = choose(video, audio, preferred)
        if (container == null) {
            val names = (video + audio).joinToString("+") { it.codec }
            val canTranscode = (video + audio).all { codecs.hasDecoder(it.codec) || preferredHolds(it, preferred) } && codecs.hasEncoder(Codecs.AAC)
            val target = preferred?.let { "${it.name} cannot hold $names on this device" } ?: "no device muxer holds $names together (MP4: H.264/HEVC/MPEG-4/AV1+AAC; WebM: VP8/VP9+Vorbis/Opus)"
            return refuse(op, SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, PlanReason.NO_DEVICE_MUXER, "$target; a Matroska muxer (optional FFmpeg module, ADR-011) is needed to copy the streams", canTranscode, dropped)
        }
        val action = if (container == OutputContainer.MP3) PlanAction.RAW_STREAM_COPY else PlanAction.COPY_STREAMS
        return OperationPlan(
            op, action, container, SupportStatus.PARTIALLY_SUPPORTED, PlanReason.OK,
            "copy ${(video + audio).joinToString("+") { it.codec }} into ${container.name} without re-encoding",
            keptTracks = (video + audio).map { it.index }, droppedTracks = dropped, notes = integrityNotes(info) + extraNotes,
        )
    }

    private fun preferredHolds(t: TrackInfo, preferred: OutputContainer?): Boolean = preferred != null && canHold(preferred, t.codec)

    /** Change the container, keep every audio and video stream as it is. */
    fun remux(info: MediaInfo, preferred: OutputContainer? = null): OperationPlan {
        gate(MediaOperation.REMUX, info)?.let { return it }
        return copyPlan(MediaOperation.REMUX, info, info.video, info.audio, preferred, others = info.tracks.filter { it.type != TrackType.VIDEO && it.type != TrackType.AUDIO })
    }

    /** Copy one audio stream into the container that fits its codec. */
    fun extractAudio(info: MediaInfo, trackIndex: Int? = null): OperationPlan {
        val op = MediaOperation.EXTRACT_AUDIO
        gate(op, info)?.let { return it }
        val track = (if (trackIndex != null) info.audio.firstOrNull { it.index == trackIndex } else info.audio.firstOrNull { it.isDefault != false } ?: info.audio.firstOrNull())
            ?: return refuse(op, SupportStatus.UNSUPPORTED, PlanReason.NO_SUITABLE_TRACK, "the file has no audio track" + (trackIndex?.let { " with index $it" } ?: ""))
        val container = choose(emptyList(), listOf(track), null)
        if (container == null) {
            val canTranscode = codecs.hasDecoder(track.codec) && codecs.hasEncoder(Codecs.AAC)
            return refuse(op, SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, PlanReason.NO_DEVICE_MUXER,
                "${track.codec} audio cannot be copied into a container the device can write; copying it needs the optional FFmpeg module, or it can be transcoded to AAC on request", canTranscode)
        }
        return copyPlan(op, info, emptyList(), listOf(track), container)
    }

    /** Copy the video stream alone (no audio). */
    fun extractVideo(info: MediaInfo, trackIndex: Int? = null): OperationPlan {
        val op = MediaOperation.EXTRACT_VIDEO
        gate(op, info)?.let { return it }
        val track = (if (trackIndex != null) info.video.firstOrNull { it.index == trackIndex } else info.video.firstOrNull())
            ?: return refuse(op, SupportStatus.UNSUPPORTED, PlanReason.NO_SUITABLE_TRACK, "the file has no video track")
        return copyPlan(op, info, listOf(track), emptyList(), null)
    }

    /** One file from the video of [video] and the audio of [audio] (separately downloaded streams). */
    fun merge(video: MediaInfo, audio: MediaInfo, preferred: OutputContainer? = null): OperationPlan {
        val op = MediaOperation.MERGE
        gate(op, video)?.let { return it }
        gate(op, audio)?.let { return it }
        val v = video.video.firstOrNull() ?: return refuse(op, SupportStatus.UNSUPPORTED, PlanReason.NO_SUITABLE_TRACK, "the first file has no video track")
        val a = audio.audio.firstOrNull() ?: return refuse(op, SupportStatus.UNSUPPORTED, PlanReason.NO_SUITABLE_TRACK, "the second file has no audio track")
        val notes = ArrayList<String>()
        val vd = video.durationMs; val ad = audio.durationMs
        if (vd != null && ad != null && kotlin.math.abs(vd - ad) > maxOf(2000.0, maxOf(vd, ad) * 0.05)) notes += "the two files differ in length: video $vd ms, audio $ad ms"
        val plan = copyPlan(op, video, listOf(v), listOf(a), preferred, notes + integrityNotes(audio))
        return if (plan.possible) plan.copy(detail = "merge ${v.codec} video and ${a.codec} audio into ${plan.container!!.name} without re-encoding") else plan
    }

    /** Cut [startMs, endMs) without re-encoding. The cut starts at the key frame at or before [startMs]. */
    fun trim(info: MediaInfo, startMs: Long, endMs: Long): OperationPlan {
        val op = MediaOperation.TRIM
        gate(op, info)?.let { return it }
        val duration = info.durationMs
        if (startMs < 0 || endMs <= startMs || (duration != null && startMs >= duration)) {
            return refuse(op, SupportStatus.UNSUPPORTED, PlanReason.INVALID_RANGE, "invalid range $startMs–$endMs ms" + (duration?.let { " for a $it ms file" } ?: ""))
        }
        val notes = listOf("the cut starts at the key frame at or before the requested start, so the result may begin earlier; no frame is re-encoded")
        return copyPlan(op, info, info.video.take(1), info.audio, null, notes, info.tracks.filter { it.type != TrackType.VIDEO && it.type != TrackType.AUDIO } + info.video.drop(1))
    }

    /**
     * Re-encode with device codecs. Refused unless [userRequested]; refused with «Requires External
     * Dependency» when the device lacks a decoder for the source or an encoder for the target.
     */
    fun transcode(info: MediaInfo, target: TranscodeTarget, userRequested: Boolean): OperationPlan {
        val op = MediaOperation.TRANSCODE
        gate(op, info)?.let { return it }
        if (!userRequested) return refuse(op, SupportStatus.UNSUPPORTED, PlanReason.TRANSCODE_NOT_REQUESTED, "transcoding lowers quality and is done only on an explicit request", transcode = true)
        val video = if (target.videoCodec != null) info.video.take(1) else emptyList()
        val audio = if (target.audioCodec != null) info.audio.take(1) else emptyList()
        if (video.isEmpty() && audio.isEmpty()) return refuse(op, SupportStatus.UNSUPPORTED, PlanReason.NO_SUITABLE_TRACK, "no track to transcode")
        val missing = ArrayList<String>()
        for (t in video) { if (t.codec != target.videoCodec && !codecs.hasDecoder(t.codec)) missing += "decoder for ${t.codec}"; if (t.codec != target.videoCodec && !codecs.hasEncoder(target.videoCodec!!)) missing += "encoder for ${target.videoCodec}" }
        for (t in audio) { if (t.codec != target.audioCodec && !codecs.hasDecoder(t.codec)) missing += "decoder for ${t.codec}"; if (t.codec != target.audioCodec && !codecs.hasEncoder(target.audioCodec!!)) missing += "encoder for ${target.audioCodec}" }
        if (missing.isNotEmpty()) {
            return refuse(op, SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, PlanReason.NO_DEVICE_CODEC, "this device has no ${missing.distinct().joinToString(", ")}; a software codec (optional FFmpeg module) would be needed")
        }
        val outVideo = video.map { it.copy(codec = target.videoCodec!!) }
        val outAudio = audio.map { it.copy(codec = target.audioCodec!!) }
        val container = choose(outVideo, outAudio, null)
            ?: return refuse(op, SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, PlanReason.NO_DEVICE_MUXER, "no device muxer holds ${(outVideo + outAudio).joinToString("+") { it.codec }} together")
        val same = video.all { it.codec == target.videoCodec } && audio.all { it.codec == target.audioCodec }
        val kept = video.filter { it.codec == target.videoCodec } + audio.filter { it.codec == target.audioCodec }
        return OperationPlan(
            op, if (same) PlanAction.COPY_STREAMS else PlanAction.TRANSCODE, container, SupportStatus.PARTIALLY_SUPPORTED, PlanReason.OK,
            if (same) "the streams already use the requested codecs: they are copied, not re-encoded" else "transcode to ${(outVideo + outAudio).joinToString("+") { it.codec }} in ${container.name} with device codecs",
            keptTracks = (video + audio).map { it.index },
            droppedTracks = info.tracks.filter { it !in video && it !in audio }.map { it.index to "only the first video and audio track are transcoded" },
            notes = integrityNotes(info) + (if (kept.isNotEmpty() && !same) listOf("${kept.joinToString { it.codec }} already matches the target and is copied") else emptyList()),
        )
    }
}
