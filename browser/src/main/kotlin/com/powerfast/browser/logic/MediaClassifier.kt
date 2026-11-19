package com.powerfast.browser.logic

/** What the sniffer thinks a URL is (FR-107 B-0197). SEGMENT items are counted but not listed. */
enum class MediaKind { HLS, DASH, VIDEO, AUDIO, SEGMENT, NONE;
    val isListed: Boolean get() = this == HLS || this == DASH || this == VIDEO || this == AUDIO
    val isManifest: Boolean get() = this == HLS || this == DASH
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
    private val SEGMENT_EXT = setOf("ts", "m4s", "m4f", "cmfv", "cmfa", "m4v_seg", "fmp4")

    fun classify(url: String, mimeType: String? = null): MediaKind {
        val lower = url.lowercase()
        if (!(lower.startsWith("http://") || lower.startsWith("https://"))) return MediaKind.NONE
        val mime = mimeType?.substringBefore(';')?.trim()?.lowercase().orEmpty()
        when {
            mime in HLS_MIME -> return MediaKind.HLS
            mime in DASH_MIME -> return MediaKind.DASH
            mime in SEGMENT_MIME -> return MediaKind.SEGMENT
        }
        val ext = extensionOf(url)
        when (ext) {
            in HLS_EXT -> return MediaKind.HLS
            in DASH_EXT -> return MediaKind.DASH
            in SEGMENT_EXT -> return MediaKind.SEGMENT
        }
        if (mime.startsWith("video/")) return MediaKind.VIDEO
        if (mime.startsWith("audio/")) return MediaKind.AUDIO
        if (mime.isNotEmpty() && mime !in GENERIC_MIME) return MediaKind.NONE
        return when (ext) {
            in VIDEO_EXT -> MediaKind.VIDEO
            in AUDIO_EXT -> MediaKind.AUDIO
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
