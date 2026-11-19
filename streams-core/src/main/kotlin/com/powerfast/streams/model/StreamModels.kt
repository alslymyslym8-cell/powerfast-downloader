package com.powerfast.streams.model

/** Manifest family (FR-384: A-0156 HLS, A-0157 MPEG-DASH). */
enum class StreamProtocol { HLS, DASH }

/** What one selectable track carries. */
enum class MediaKind { MUXED, VIDEO, AUDIO, SUBTITLE }

/** Segment container; decides how the parts are joined (FR-143 B-0366). */
enum class Container(val extension: String) {
    MPEG_TS("ts"),
    FMP4("mp4"),
    ADTS_AAC("aac"),
    WEBVTT("vtt"),
    TTML("ttml"),
    UNKNOWN("bin"),
}

/** A byte range inside a resource: [offset], [offset] + [length]). */
data class ByteRange(val offset: Long, val length: Long) {
    init {
        require(offset >= 0 && length > 0) { "bad byte range $offset/$length" }
    }

    val endInclusive: Long get() = offset + length - 1
}

/**
 * One choice in the quality picker (FR-143 ADM-0097): a video (or muxed audio+video) rendition.
 * [estimatedBytes] is bandwidth × duration when both are known ("size where known").
 */
data class StreamVariant(
    val id: String,
    val protocol: StreamProtocol,
    val kind: MediaKind,
    val bandwidth: Long? = null,
    val averageBandwidth: Long? = null,
    val width: Int? = null,
    val height: Int? = null,
    val frameRate: Double? = null,
    val codecs: String? = null,
    val mimeType: String? = null,
    val language: String? = null,
    val label: String? = null,
    /** HLS AUDIO group this variant plays with. */
    val audioGroupId: String? = null,
    /** HLS SUBTITLES group. */
    val subtitleGroupId: String? = null,
    /** HLS: URL of the variant's media playlist. DASH: null (segments come from the MPD). */
    val playlistUrl: String? = null,
    val durationSec: Double? = null,
) {
    val estimatedBytes: Long?
        get() {
            val bw = averageBandwidth ?: bandwidth ?: return null
            val d = durationSec ?: return null
            return (bw * d / 8).toLong()
        }

    /** "1080p", "720p", or the bandwidth when the height is unknown. */
    val qualityLabel: String
        get() = height?.let { "${it}p" } ?: bandwidth?.let { "${it / 1000} kbps" } ?: (label ?: id)
}

/** An alternate audio or subtitle rendition (HLS EXT-X-MEDIA, DASH audio/text AdaptationSet). */
data class StreamRendition(
    val id: String,
    val kind: MediaKind,
    val groupId: String? = null,
    val language: String? = null,
    val name: String? = null,
    val isDefault: Boolean = false,
    /** HLS: media playlist URL; null when the audio is carried inside the variant itself. DASH: null. */
    val uri: String? = null,
    val codecs: String? = null,
    val bandwidth: Long? = null,
    val mimeType: String? = null,
    val channels: String? = null,
)

/** Result of the DRM / encryption classification (NFR-LEG-01, FR-384, FR-149 refusal rule, X-8). */
enum class ProtectionClass {
    /** No encryption signal. */
    NONE,

    /**
     * HLS METHOD=AES-128, KEYFORMAT absent or "identity", key from the playlist's own http(s) key URI:
     * Circumvention_Exclusions class (b), B-0357 (not DRM). Allowed only while [StreamPolicy.allowClearKeyAes128].
     */
    CLEAR_KEY_AES128,

    /** A DRM signal: refused before any key is fetched or used. */
    PROTECTED,
}

data class Protection(val cls: ProtectionClass, val system: String? = null, val detail: String? = null) {
    companion object {
        val NONE = Protection(ProtectionClass.NONE)
    }
}

/** Everything the picker needs after a probe. */
data class StreamManifest(
    val sourceUrl: String,
    val protocol: StreamProtocol,
    val variants: List<StreamVariant>,
    val audio: List<StreamRendition>,
    val subtitles: List<StreamRendition>,
    val live: Boolean,
    val durationSec: Double?,
    val protection: Protection,
) {
    /** Audio renditions usable with [variant] (its HLS group, or every DASH audio set). */
    fun audioFor(variant: StreamVariant): List<StreamRendition> = when (protocol) {
        StreamProtocol.HLS -> audio.filter { it.groupId != null && it.groupId == variant.audioGroupId }
        StreamProtocol.DASH -> if (variant.kind == MediaKind.VIDEO) audio else emptyList()
    }

    fun subtitlesFor(variant: StreamVariant): List<StreamRendition> = when (protocol) {
        StreamProtocol.HLS -> subtitles.filter { it.groupId != null && it.groupId == variant.subtitleGroupId }
        StreamProtocol.DASH -> subtitles
    }
}

/** Why a stream is not downloaded. */
enum class RefusalReason {
    /** DRM signal (NFR-LEG-01). */
    DRM_PROTECTED,

    /** Clear-key AES-128 while the policy switch is off (counsel referral of FR-149). */
    ENCRYPTION_NOT_ALLOWED,

    /** Live / dynamic stream: recording is B-0389 (R2), not R1b. */
    LIVE_NOT_SUPPORTED,

    /** A valid stream shape this build cannot join into one file. */
    UNSUPPORTED,

    /** The URL is not an HLS playlist or a DASH MPD. */
    NOT_A_STREAM,

    /** The playlist or MPD could not be parsed. */
    MALFORMED,
}

class StreamRefusedException(val reason: RefusalReason, message: String) : Exception(message)

/** Policy switches; defaults follow FR-384 and Circumvention_Exclusions.md as of 2026-11-19. */
data class StreamPolicy(
    /** B-0357 class (b): clear-key AES-128 HLS with the key from the playlist's own key URI and no DRM signal. */
    val allowClearKeyAes128: Boolean = true,
    /** Live recording is B-0389 (R2): R1b refuses live playlists and dynamic MPDs. */
    val allowLive: Boolean = false,
)

/** User-facing refusal text (MediaChoice artboard; System_Architecture §8.4 "protected content cannot be downloaded"). */
object RefusalMessages {
    fun english(reason: RefusalReason): String = when (reason) {
        RefusalReason.DRM_PROTECTED -> "Protected content (DRM) cannot be downloaded."
        RefusalReason.ENCRYPTION_NOT_ALLOWED -> "This encrypted stream is not downloaded in this build."
        RefusalReason.LIVE_NOT_SUPPORTED -> "Live streams cannot be recorded in this version."
        RefusalReason.UNSUPPORTED -> "This stream's format cannot be saved as one file in this version."
        RefusalReason.NOT_A_STREAM -> "This link is not an HLS or DASH stream."
        RefusalReason.MALFORMED -> "The stream's playlist could not be read."
    }

    fun arabic(reason: RefusalReason): String = when (reason) {
        RefusalReason.DRM_PROTECTED -> "المحتوى المحمي بنظام إدارة الحقوق (DRM) لا يُنزَّل."
        RefusalReason.ENCRYPTION_NOT_ALLOWED -> "هذا البث المشفّر لا يُنزَّل في هذا الإصدار."
        RefusalReason.LIVE_NOT_SUPPORTED -> "تسجيل البث المباشر غير متاح في هذا الإصدار."
        RefusalReason.UNSUPPORTED -> "لا يمكن حفظ صيغة هذا البث كملف واحد في هذا الإصدار."
        RefusalReason.NOT_A_STREAM -> "هذا الرابط ليس بث HLS أو DASH."
        RefusalReason.MALFORMED -> "تعذّرت قراءة قائمة تشغيل البث."
    }
}
