package com.powerfast.browser.logic

/**
 * What the sniffer thinks a URL is (FR-107 B-0197; D-105 §6.3). SEGMENT items are grouped under their stream
 * and counted, never listed on their own; NONE is an unrelated page resource. FILE = a non-media download.
 */
enum class MediaKind { HLS, DASH, VIDEO, AUDIO, SUBTITLE, IMAGE, DOCUMENT, FILE, SEGMENT, NONE;
    val isListed: Boolean get() = this != SEGMENT && this != NONE
    val isManifest: Boolean get() = this == HLS || this == DASH
    /** Counts toward the "N media found" badge. */
    val isMedia: Boolean get() = this == HLS || this == DASH || this == VIDEO || this == AUDIO
}

/** Classification by MIME type first, then by the path extension (query and fragment ignored). Pure Kotlin. */
object MediaClassifier {
    private val HLS_MIME = setOf("application/vnd.apple.mpegurl", "application/x-mpegurl", "audio/mpegurl", "audio/x-mpegurl", "application/mpegurl")
    private val DASH_MIME = setOf("application/dash+xml")
    private val SEGMENT_MIME = setOf("video/mp2t", "video/iso.segment", "audio/iso.segment")
    private val GENERIC_MIME = setOf("", "application/octet-stream", "binary/octet-stream", "text/plain", "application/binary", "application/force-download", "application/unknown")

    private val HLS_EXT = setOf("m3u8")
    private val DASH_EXT = setOf("mpd")
    private val VIDEO_EXT = setOf("mp4", "m4v", "webm", "mkv", "mov", "3gp", "3g2", "flv", "avi", "wmv", "ogv", "mpg", "mpeg")
    private val AUDIO_EXT = setOf("mp3", "m4a", "aac", "ogg", "oga", "opus", "wav", "flac", "wma", "weba", "amr", "mka")
    private val SEGMENT_EXT = setOf("ts", "m4s", "m4f", "cmfv", "cmfa", "m4v_seg", "fmp4", "aac_seg")
    private val SUBTITLE_EXT = setOf("vtt", "srt", "ttml", "dfxp", "ass", "ssa", "sbv")
    private val SUBTITLE_MIME = setOf("text/vtt", "application/ttml+xml", "application/x-subrip", "text/srt")
    internal val documentExtensions = mapOf(
        "application/pdf" to "pdf",
        "application/epub+zip" to "epub",
        "application/msword" to "doc",
        "application/vnd.ms-excel" to "xls",
        "application/vnd.ms-powerpoint" to "ppt",
        "application/rtf" to "rtf",
        "text/rtf" to "rtf",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to "docx",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" to "xlsx",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation" to "pptx",
        "application/vnd.oasis.opendocument.text" to "odt",
        "application/vnd.oasis.opendocument.spreadsheet" to "ods",
        "application/vnd.oasis.opendocument.presentation" to "odp",
    )
    private val DOCUMENT_EXT = documentExtensions.values.toSet()
    private val IMAGE_EXT = setOf("jpg", "jpeg", "png", "gif", "webp", "avif", "bmp", "svg", "heic")

    fun classify(url: String, mimeType: String? = null): MediaKind {
        val lower = url.lowercase()
        if (!(lower.startsWith("http://") || lower.startsWith("https://"))) return MediaKind.NONE
        val mime = mimeType?.substringBefore(';')?.trim()?.lowercase().orEmpty()
        when {
            mime in HLS_MIME -> return MediaKind.HLS
            mime in DASH_MIME -> return MediaKind.DASH
            mime in SEGMENT_MIME -> return MediaKind.SEGMENT
            mime in SUBTITLE_MIME -> return MediaKind.SUBTITLE
        }
        if (mime in documentExtensions) return MediaKind.DOCUMENT
        val ext = extensionOf(url)
        when (ext) {
            in HLS_EXT -> return MediaKind.HLS
            in DASH_EXT -> return MediaKind.DASH
            in SEGMENT_EXT -> return MediaKind.SEGMENT
            in SUBTITLE_EXT -> return MediaKind.SUBTITLE
        }
        if (mime.startsWith("video/")) return MediaKind.VIDEO
        if (mime.startsWith("audio/")) return MediaKind.AUDIO
        if (mime.startsWith("image/")) return MediaKind.IMAGE
        if (mime.isNotEmpty() && mime !in GENERIC_MIME) return MediaKind.NONE
        return when (ext) {
            in VIDEO_EXT -> MediaKind.VIDEO
            in AUDIO_EXT -> MediaKind.AUDIO
            in IMAGE_EXT -> MediaKind.IMAGE
            in DOCUMENT_EXT -> MediaKind.DOCUMENT
            else -> MediaKind.NONE
        }
    }

    /** Lower-case extension of the last path segment, or null. */
    fun extensionOf(url: String): String? {
        val noFrag = url.substringBefore('#')
        val path = noFrag.substringBefore('?').substringAfter("://", noFrag).let { p -> p.indexOf('/').let { if (it < 0) "" else p.substring(it) } }
        val last = path.substringAfterLast('/')
        val dot = last.lastIndexOf('.')
        if (dot <= 0 || dot == last.length - 1) return null
        val ext = last.substring(dot + 1).lowercase()
        return if (ext.length in 1..8 && ext.all { it.isLetterOrDigit() || it == '_' }) ext else null
    }
}

/** Container label for the panel (D-105 §6.5 "Container"). */
object Containers {
    fun of(url: String, mimeType: String?, kind: MediaKind): String? {
        val mime = mimeType?.substringBefore(';')?.trim()?.lowercase()
        if (kind == MediaKind.HLS) return "HLS (m3u8)"
        if (kind == MediaKind.DASH) return "DASH (mpd)"
        val ext = MediaClassifier.extensionOf(url)
        return when {
            ext != null -> ext.uppercase()
            mime != null && mime.contains('/') -> mime.substringAfter('/').uppercase()
            else -> null
        }
    }
}
