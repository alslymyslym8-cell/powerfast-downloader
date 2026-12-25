package com.powerfast.streams.model

import java.net.URI

/** Manifest family (FR-384: A-0156 HLS, A-0157 MPEG-DASH). */
enum class StreamProtocol { HLS, DASH }

/** Streaming technologies recognised by [com.powerfast.streams.plan.StreamDetector] (D-105 §5.1). */
enum class StreamTechnology(val downloadable: Boolean) {
    HLS(true),
    LOW_LATENCY_HLS(true),
    DASH(true),
    LOW_LATENCY_DASH(true),
    SMOOTH_STREAMING(false),
    HDS(false),
    UNKNOWN(false),
}

/** What one selectable track carries. */
enum class MediaKind { MUXED, VIDEO, AUDIO, SUBTITLE }

/** Segment container; decides how the parts are joined (FR-143 B-0366). */
enum class Container(val extension: String) {
    MPEG_TS("ts"),
    WEBM("webm"),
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

/**
 * Protection classification, exactly the seven classes of sponsor directive D-105 §7.5
 * (Universal_Acquisition_Master_Directive_2026-11-19). Ordinary encryption, access authentication and
 * commercial DRM are kept apart. Only [UNENCRYPTED] and [ENCRYPTED_AUTHORIZED_KEY] are downloaded.
 */
enum class ProtectionClass(val downloadable: Boolean) {
    /** No encryption signal. */
    UNENCRYPTED(true),

    /**
     * HLS METHOD=AES-128, KEYFORMAT absent or "identity", key served by the playlist's own http(s) key URI
     * to the same session: Circumvention_Exclusions class (b), B-0357 (not DRM). Downloaded only while
     * [StreamPolicy.allowClearKeyAes128] (counsel referral of FR-149 pending).
     */
    ENCRYPTED_AUTHORIZED_KEY(true),

    /** A commercial DRM system is signalled (Widevine, PlayReady, FairPlay, Marlin, ChinaDRM, Primetime…). */
    DRM_PROTECTED(false),

    /** The key is only delivered through a licence exchange (W3C EME ClearKey, or a licence server URL). */
    REQUIRES_LICENSE(false),

    /** The key or the media needs an authorisation the session does not have (401/403 on the key URI). */
    AUTHENTICATION_REQUIRED(false),

    /** Encryption that is not DRM but that this build does not handle (SAMPLE-AES identity, inline data: key). */
    UNSUPPORTED_ENCRYPTION(false),

    /** An encryption or protection signal that cannot be identified (unknown METHOD, KEYFORMAT or scheme). */
    UNKNOWN_PROTECTION(false),
}

data class Protection(val cls: ProtectionClass, val system: String? = null, val detail: String? = null) {
    companion object {
        val NONE = Protection(ProtectionClass.UNENCRYPTED)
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
    val technology: StreamTechnology = if (protocol == StreamProtocol.HLS) StreamTechnology.HLS else StreamTechnology.DASH,
    /** Time-shift (DVR) window in seconds when the manifest declares one (DASH timeShiftBufferDepth, HLS EVENT). */
    val dvrWindowSec: Double? = null,
    /** Consistency findings of the manifest analysis (D-105 §5.3); not fatal. */
    val warnings: List<String> = emptyList(),
    /** Why this manifest is analysed but not downloaded (D-105 §13: detectable ≠ downloadable); null = downloadable. */
    val refusal: Refusal? = null,
    /** HLS: the master playlist's EXT-X-DEFINE variables, for IMPORT in its media playlists. */
    val hlsDefines: Map<String, String> = emptyMap(),
) {
    val downloadable: Boolean get() = refusal == null

    /** Only an explicit one-off clip may use the current clear, self-contained HLS playlist. */
    val clipVariant: StreamVariant?
        get() {
            if (!live || protocol != StreamProtocol.HLS || refusal?.reason != RefusalReason.LIVE_NOT_SUPPORTED ||
                protection.cls != ProtectionClass.UNENCRYPTED
            ) return null
            return variants.firstOrNull { it.kind == MediaKind.MUXED && it.playlistUrl != null }
        }

    /** Return only a declared watch page, never credentials, a raw manifest, or a custom intent. */
    fun liveSourcePage(headers: Map<String, String>): URI? {
        if (!live || refusal?.reason != RefusalReason.LIVE_NOT_SUPPORTED) return null
        val ref = headers.entries.firstOrNull { it.key.equals("Referer", ignoreCase = true) }?.value ?: return null
        if (ref.length >= 8192) return null
        val page = runCatching { URI(ref.substringBefore('#')) }.getOrNull() ?: return null
        if (!page.scheme.equals("https", true) && !page.scheme.equals("http", true)) return null
        if (page.host.isNullOrBlank() || page.rawUserInfo != null || page.port > 65535) return null
        if (page.path.endsWith(".m3u8", true) || page.path.endsWith(".mpd", true)) return null
        if (page.toString() == sourceUrl.substringBefore('#')) return null
        return page
    }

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
    /** A protection class that is not downloaded (see [StreamRefusedException.protection]; NFR-LEG-01). */
    DRM_PROTECTED,

    /** The server wants an authorisation the session does not have (401/403). Never bypassed. */
    AUTHENTICATION_REQUIRED,

    /** The link answered 403/404/410 as expired; a fresh link from the page is needed. */
    LINK_EXPIRED,

    /** The technology is recognised (Smooth Streaming, HDS, …) but not downloaded in this build. */
    DETECTED_ONLY,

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

    /** The manifest could not be fetched: no connection, DNS, TLS, timeout, proxy refused (message has the cause). */
    NETWORK,
}

data class Refusal(val reason: RefusalReason, val message: String, val protection: Protection? = null) {
    fun toException() = StreamRefusedException(reason, message, protection)
}

class StreamRefusedException(
    val reason: RefusalReason,
    message: String,
    /** Set when the refusal comes from the protection classification. */
    val protection: Protection? = null,
) : Exception(message) {
    fun toRefusal() = Refusal(reason, message ?: reason.name, protection)
}

/** Policy switches; defaults follow FR-384 and Circumvention_Exclusions.md as of 2026-11-19. */
data class StreamPolicy(
    /** B-0357 class (b): clear-key AES-128 HLS with the key from the playlist's own key URI and no DRM signal. */
    val allowClearKeyAes128: Boolean = CLEAR_KEY_AES128,
    /** Live recording is B-0389 (R2): R1b refuses live playlists and dynamic MPDs. */
    val allowLive: Boolean = false,
) {
    companion object {
        /**
         * D-106: the ONE switch for plain AES-128 HLS (METHOD=AES-128, KEYFORMAT absent or "identity", http(s) key
         * URI from the playlist, no DRM signal). Read by :streams and by the :browser classifier, so both treat
         * the same stream the same way. Circumvention_Exclusions class (b); counsel referral of FR-149 pending.
         * Every DRM, licence, SAMPLE-AES or unknown-protection class stays refused regardless of this flag.
         */
        const val CLEAR_KEY_AES128: Boolean = true
    }
}

/** User-facing refusal text (MediaChoice artboard; System_Architecture §8.4 "protected content cannot be downloaded"). */
object RefusalMessages {
    fun english(reason: RefusalReason): String = when (reason) {
        RefusalReason.DRM_PROTECTED -> "Protected content (DRM) cannot be downloaded."
        RefusalReason.AUTHENTICATION_REQUIRED -> "This stream needs you to sign in on the site first."
        RefusalReason.LINK_EXPIRED -> "The link has expired. Open the page again to get a fresh link."
        RefusalReason.DETECTED_ONLY -> "This streaming format was recognised but cannot be downloaded in this version."
        RefusalReason.ENCRYPTION_NOT_ALLOWED -> "This encrypted stream is not downloaded in this build."
        RefusalReason.LIVE_NOT_SUPPORTED -> "Live streams cannot be recorded in this version."
        RefusalReason.UNSUPPORTED -> "This stream's format cannot be saved as one file in this version."
        RefusalReason.NOT_A_STREAM -> "This link is not an HLS or DASH stream."
        RefusalReason.MALFORMED -> "The stream's playlist could not be read."
        RefusalReason.NETWORK -> "The stream could not be reached. Check the connection and try again."
    }

    fun arabic(reason: RefusalReason): String = when (reason) {
        RefusalReason.DRM_PROTECTED -> "المحتوى المحمي بنظام إدارة الحقوق (DRM) لا يُنزَّل."
        RefusalReason.AUTHENTICATION_REQUIRED -> "يحتاج هذا البث إلى تسجيل الدخول في الموقع أولاً."
        RefusalReason.LINK_EXPIRED -> "انتهت صلاحية الرابط. افتح الصفحة مرة أخرى للحصول على رابط جديد."
        RefusalReason.DETECTED_ONLY -> "تم التعرّف على صيغة البث هذه لكن لا يمكن تنزيلها في هذا الإصدار."
        RefusalReason.ENCRYPTION_NOT_ALLOWED -> "هذا البث المشفّر لا يُنزَّل في هذا الإصدار."
        RefusalReason.LIVE_NOT_SUPPORTED -> "تسجيل البث المباشر غير متاح في هذا الإصدار."
        RefusalReason.UNSUPPORTED -> "لا يمكن حفظ صيغة هذا البث كملف واحد في هذا الإصدار."
        RefusalReason.NOT_A_STREAM -> "هذا الرابط ليس بث HLS أو DASH."
        RefusalReason.MALFORMED -> "تعذّرت قراءة قائمة تشغيل البث."
        RefusalReason.NETWORK -> "تعذّر الوصول إلى البث. تحقّق من الاتصال وحاول مرة أخرى."
    }
}
