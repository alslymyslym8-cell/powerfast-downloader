package com.powerfast.extractors

enum class FormatKind { MUXED, VIDEO, AUDIO, IMAGE, MANIFEST_HLS, MANIFEST_DASH, UNKNOWN }

/** One downloadable representation of a media item (B-0297 format listing). */
data class MediaFormat(
    val id: String,
    val url: String,
    val kind: FormatKind,
    val ext: String? = null,
    val mime: String? = null,
    val width: Int? = null,
    val height: Int? = null,
    val fps: Double? = null,
    val vcodec: String? = null,
    val acodec: String? = null,
    val bitrateKbps: Int? = null,
    val sizeBytes: Long? = null,
    val language: String? = null,
    /** True for an original-language track, false for a dub, null when unknown (B-0308). */
    val originalAudio: Boolean? = null,
    val note: String? = null,
) {
    val hasVideo: Boolean get() = kind == FormatKind.MUXED || kind == FormatKind.VIDEO || kind == FormatKind.MANIFEST_HLS || kind == FormatKind.MANIFEST_DASH
    val hasAudio: Boolean get() = kind == FormatKind.MUXED || kind == FormatKind.AUDIO || kind == FormatKind.MANIFEST_HLS || kind == FormatKind.MANIFEST_DASH
}

data class SubtitleTrack(val url: String, val language: String?, val label: String?, val format: String?, val automatic: Boolean = false)

data class Chapter(val startSeconds: Double, val endSeconds: Double?, val title: String)

data class MediaInfo(
    val id: String,
    val pageUrl: String,
    val extractor: String,
    val title: String? = null,
    val description: String? = null,
    val uploader: String? = null,
    val durationSeconds: Double? = null,
    val thumbnailUrl: String? = null,
    /** ISO-8601 date or date-time as published by the page. */
    val published: String? = null,
    val ageLimit: Int? = null,
    val formats: List<MediaFormat> = emptyList(),
    val subtitles: List<SubtitleTrack> = emptyList(),
    val chapters: List<Chapter> = emptyList(),
    val album: String? = null,
    val artist: String? = null,
    val tags: List<String> = emptyList(),
    /** The page says the content is not free to access; nothing is fetched without the user's own session. */
    val requiresAuthorization: Boolean = false,
    val liveNow: Boolean = false,
)

/** A list of items: playlist, channel, feed, gallery, carousel (B-0315, B-0319, B-0288, B-0482). */
data class MediaList(
    val id: String,
    val pageUrl: String,
    val extractor: String,
    val title: String?,
    val entries: List<MediaInfo>,
    /** Next page of the same list, when the source paginates. */
    val nextPageUrl: String? = null,
)

sealed class Extraction {
    data class Single(val info: MediaInfo) : Extraction()
    data class Many(val list: MediaList) : Extraction()
    /** Nothing this extractor understands on the page; the next extractor is tried. */
    object NoMatch : Extraction()
    /** The source must not be acquired: DRM, sign-in wall, licence. Reported to the user, never worked around. */
    data class Refused(val code: String, val reason: String) : Extraction()
    data class Failed(val code: String, val reason: String, val temporary: Boolean) : Extraction()
}

object Mime {
    private val VIDEO_EXT = setOf("mp4", "m4v", "webm", "mkv", "mov", "avi", "flv", "ogv", "ts", "3gp", "mpg", "mpeg")
    private val AUDIO_EXT = setOf("mp3", "m4a", "aac", "ogg", "oga", "opus", "flac", "wav", "weba", "wma", "m4b")
    private val IMAGE_EXT = setOf("jpg", "jpeg", "png", "webp", "gif", "avif", "bmp", "svg")

    fun extOf(url: String): String? {
        val path = url.substringBefore('#').substringBefore('?')
        val name = path.substringAfterLast('/')
        val e = name.substringAfterLast('.', "").lowercase()
        return e.takeIf { it.length in 1..5 && it.all { c -> c.isLetterOrDigit() } }
    }

    fun kindOf(url: String, mime: String?): FormatKind {
        val m = mime?.lowercase()?.substringBefore(';')?.trim()
        val e = extOf(url)
        return when {
            m == "application/vnd.apple.mpegurl" || m == "application/x-mpegurl" || m == "audio/mpegurl" || e == "m3u8" -> FormatKind.MANIFEST_HLS
            m == "application/dash+xml" || e == "mpd" -> FormatKind.MANIFEST_DASH
            m?.startsWith("video/") == true -> FormatKind.MUXED
            m?.startsWith("audio/") == true -> FormatKind.AUDIO
            m?.startsWith("image/") == true -> FormatKind.IMAGE
            e in VIDEO_EXT -> FormatKind.MUXED
            e in AUDIO_EXT -> FormatKind.AUDIO
            e in IMAGE_EXT -> FormatKind.IMAGE
            else -> FormatKind.UNKNOWN
        }
    }
}

/** ISO-8601 durations as used by schema.org and podcasts: PT1H2M3S, 01:02:03, 3723. */
object Durations {
    private val ISO = Regex("^P(?:(\\d+)D)?(?:T(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+(?:\\.\\d+)?)S)?)?$")

    fun parse(s: String?): Double? {
        val t = s?.trim() ?: return null
        if (t.isEmpty()) return null
        ISO.matchEntire(t.uppercase())?.let { m ->
            if (m.groupValues.drop(1).all { it.isEmpty() }) return null
            return (m.groupValues[1].toDoubleOrNull() ?: 0.0) * 86400 + (m.groupValues[2].toDoubleOrNull() ?: 0.0) * 3600 +
                (m.groupValues[3].toDoubleOrNull() ?: 0.0) * 60 + (m.groupValues[4].toDoubleOrNull() ?: 0.0)
        }
        if (t.contains(':')) {
            val parts = t.split(':').map { it.toDoubleOrNull() ?: return null }
            if (parts.size > 3) return null
            return parts.fold(0.0) { acc, p -> acc * 60 + p }
        }
        return t.toDoubleOrNull()
    }
}
