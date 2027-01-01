package com.powerfast.media.core

/** Containers this module can read the structure of. [formatId] is the id in :discovery's formats registry. */
enum class ContainerFormat(val label: String, val formatId: String?) {
    MP4("MP4 (ISO BMFF)", "mp4"),
    MOV("QuickTime MOV", "mov"),
    MATROSKA("Matroska", "mkv"),
    WEBM("WebM", "webm"),
    MPEG_TS("MPEG transport stream", "mpeg-ts"),
    OGG("Ogg", "ogg"),
    WAV("WAV (RIFF)", "wav"),
    FLAC("FLAC", "flac"),
    MP3("MP3", "mp3"),
    AAC_ADTS("AAC (ADTS)", "aac"),
    AVI("AVI (RIFF)", "avi"),
    UNKNOWN("Unknown", null),
}

enum class TrackType { VIDEO, AUDIO, SUBTITLE, OTHER }

/**
 * Canonical codec ids used across the module (lower case, FFmpeg-like names so that a later
 * FFmpeg module can use them unchanged). [TrackInfo.codecTag] keeps what the file really said.
 */
object Codecs {
    const val H264 = "h264"
    const val HEVC = "hevc"
    const val VVC = "vvc"
    const val AV1 = "av1"
    const val VP8 = "vp8"
    const val VP9 = "vp9"
    const val MPEG1_VIDEO = "mpeg1video"
    const val MPEG2_VIDEO = "mpeg2video"
    const val MPEG4 = "mpeg4"
    const val H263 = "h263"
    const val THEORA = "theora"
    const val MJPEG = "mjpeg"
    const val PRORES = "prores"
    const val MSMPEG4 = "msmpeg4"
    const val WMV = "wmv"
    const val VC1 = "vc1"
    const val DV = "dvvideo"

    const val AAC = "aac"
    const val MP3 = "mp3"
    const val MP2 = "mp2"
    const val AC3 = "ac3"
    const val EAC3 = "eac3"
    const val AC4 = "ac4"
    const val DTS = "dts"
    const val TRUEHD = "truehd"
    const val OPUS = "opus"
    const val VORBIS = "vorbis"
    const val FLAC = "flac"
    const val ALAC = "alac"
    const val PCM = "pcm"
    const val PCM_FLOAT = "pcm_float"
    const val PCM_ALAW = "pcm_alaw"
    const val PCM_MULAW = "pcm_mulaw"
    const val ADPCM = "adpcm"
    const val AMR_NB = "amr_nb"
    const val AMR_WB = "amr_wb"
    const val WMA = "wma"
    const val SPEEX = "speex"

    const val SUB_SRT = "subrip"
    const val SUB_ASS = "ass"
    const val SUB_SSA = "ssa"
    const val SUB_WEBVTT = "webvtt"
    const val SUB_TX3G = "mov_text"
    const val SUB_TTML = "ttml"
    const val SUB_PGS = "hdmv_pgs"
    const val SUB_VOBSUB = "dvd_subtitle"
    const val SUB_DVB = "dvb_subtitle"
    const val SUB_TELETEXT = "dvb_teletext"
    const val SUB_CEA608 = "eia_608"

    const val UNKNOWN = "unknown"

    val VIDEO = setOf(H264, HEVC, VVC, AV1, VP8, VP9, MPEG1_VIDEO, MPEG2_VIDEO, MPEG4, H263, THEORA, MJPEG, PRORES, MSMPEG4, WMV, VC1, DV)
    val AUDIO = setOf(AAC, MP3, MP2, AC3, EAC3, AC4, DTS, TRUEHD, OPUS, VORBIS, FLAC, ALAC, PCM, PCM_FLOAT, PCM_ALAW, PCM_MULAW, ADPCM, AMR_NB, AMR_WB, WMA, SPEEX)
}

/** Encryption signalling found on one track. Reported only: nothing in this module decrypts. */
data class TrackProtection(
    /** Scheme type as written in the file: cenc, cbcs, cbc1, cens, or a container-specific name. */
    val scheme: String?,
    /** Codec the sample entry said the protected stream contains (ISO BMFF `frma`). */
    val originalFormat: String?,
    /** Default key identifier as hex. A KID names a key; it is not a key. */
    val defaultKeyId: String?,
)

data class TrackInfo(
    val index: Int,
    /** Track id in the container (track_ID, TrackNumber, PID, Ogg serial). */
    val id: Long?,
    val type: TrackType,
    /** One of [Codecs]. */
    val codec: String,
    /** What the container said: sample entry fourcc, Matroska CodecID, TS stream type, WAVE format tag. */
    val codecTag: String,
    /** RFC 6381 codecs string when it can be built from the configuration record. */
    val codecString: String? = null,
    val profile: String? = null,
    val width: Int? = null,
    val height: Int? = null,
    val frameRate: Double? = null,
    val channels: Int? = null,
    val sampleRate: Int? = null,
    val bitDepth: Int? = null,
    /** Bits per second, when the container states it or it can be derived from sample sizes. */
    val bitrate: Long? = null,
    /** As written (ISO 639-2 or BCP 47); null when absent or "und". */
    val language: String? = null,
    val isDefault: Boolean? = null,
    val isForced: Boolean? = null,
    val durationMs: Long? = null,
    val title: String? = null,
    val protection: TrackProtection? = null,
) {
    val encrypted: Boolean get() = protection != null
}

data class Chapter(val startMs: Long, val endMs: Long?, val title: String?, val language: String? = null)

/** Protection status of the whole file. This module reports signalling; it never removes protection. */
enum class ProtectionStatus {
    /** No encryption signalling was found in the structures that were read. */
    NONE_DETECTED,
    /** Samples or packets are marked encrypted, no DRM system is named. */
    ENCRYPTED,
    /** A DRM system is named (pssh system id, CA descriptor). */
    DRM_SIGNALLED,
}

data class ProtectionInfo(
    val status: ProtectionStatus = ProtectionStatus.NONE_DETECTED,
    val schemes: Set<String> = emptySet(),
    /** Names of the DRM systems signalled (or the raw system id when not known). */
    val drmSystems: List<String> = emptyList(),
) {
    val isProtected: Boolean get() = status != ProtectionStatus.NONE_DETECTED
}

enum class IntegrityCode {
    /** The file ends before a structure it declares. */
    TRUNCATED,
    /** ISO BMFF without a movie box: not playable alone (unfinished recording, or a fragment without its init segment). */
    MOOV_MISSING,
    /** Durations stated in different places disagree. */
    DURATION_MISMATCH,
    /** No duration is stated and none could be derived. */
    DURATION_UNKNOWN,
    /** A structure could not be parsed; the report is partial. */
    MALFORMED,
    /** A container was recognised but no track was found. */
    NO_TRACKS,
    /** The stream has no end marker (Ogg end-of-stream page). */
    NO_END_MARKER,
    /** The header promises an index that is not in the file (AVI idx1). */
    INDEX_MISSING,
    /** The source size is not known, so truncation could not be checked. */
    SIZE_UNKNOWN,
}

data class IntegrityWarning(val code: IntegrityCode, val detail: String)

data class MediaInfo(
    val container: ContainerFormat,
    /** Extra container facts: brands, DocType, packet size. */
    val containerDetail: String? = null,
    val tracks: List<TrackInfo> = emptyList(),
    val durationMs: Long? = null,
    /** True when [durationMs] is an estimate (PCR span, constant-bitrate guess, partial scan). */
    val durationEstimated: Boolean = false,
    /** Overall bits per second (file size over duration) when both are known. */
    val bitrate: Long? = null,
    val sizeBytes: Long? = null,
    /** ISO BMFF with movie fragments (fMP4 / CMAF / DASH segment). */
    val fragmented: Boolean = false,
    val tags: Map<String, String> = emptyMap(),
    val chapters: List<Chapter> = emptyList(),
    val protection: ProtectionInfo = ProtectionInfo(),
    val warnings: List<IntegrityWarning> = emptyList(),
) {
    val video: List<TrackInfo> get() = tracks.filter { it.type == TrackType.VIDEO }
    val audio: List<TrackInfo> get() = tracks.filter { it.type == TrackType.AUDIO }
    val subtitles: List<TrackInfo> get() = tracks.filter { it.type == TrackType.SUBTITLE }
    fun has(code: IntegrityCode): Boolean = warnings.any { it.code == code }
}
