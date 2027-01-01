package com.powerfast.downloader.integration

/**
 * The one decision "does this link go to the HLS/DASH quality picker instead of the plain file engine?"
 * (bug-streams 0.3.0). Pure Kotlin so it is JVM-tested and the emulator team (branch e2e-media) can reuse it.
 *
 * Evidence, strongest first:
 *  1. the first bytes of the body: `#EXTM3U` (HLS) or an `<MPD` root (DASH) — whatever the Content-Type says,
 *     so playlists served as text/plain or application/octet-stream are caught;
 *  2. the Content-Type: the HLS and DASH media types, in any letter case, with parameters;
 *  3. the discovery engine's verdict on the probe (`… (hls)`, `… (dash-mpd)`);
 *  4. the URL: a `.m3u8` / `.mpd` path (query string and fragment ignored, `;jsessionid=` path parameters too),
 *     `format=m3u8` / `format=mpd` query parameters, Smooth-origin `manifest(format=m3u8-aapl)` / `(format=mpd-…)`;
 *  5. the file name the browser suggests (it appends `.m3u8` / `.mpd` to sniffed manifests).
 */
object StreamRouting {
    enum class Kind { HLS, DASH }

    val HLS_MIMES = setOf(
        "application/vnd.apple.mpegurl", "application/x-mpegurl", "application/mpegurl", "audio/mpegurl", "audio/x-mpegurl",
        "application/vnd.apple.mpegurl.audio", "video/mpegurl", "video/x-mpegurl",
    )
    val DASH_MIMES = setOf("application/dash+xml", "video/vnd.mpeg.dash.mpd")

    /** Types under which servers send playlists without saying so: the body must be looked at. */
    val GENERIC_MIMES = setOf(
        "", "text/plain", "application/octet-stream", "binary/octet-stream", "application/binary", "application/unknown",
        "application/x-unknown", "application/force-download", "text/xml", "application/xml",
    )

    fun normaliseMime(mime: String?): String? = mime?.substringBefore(';')?.trim()?.lowercase()

    fun kindOfMime(mime: String?): Kind? = when (normaliseMime(mime)) {
        in HLS_MIMES -> Kind.HLS
        in DASH_MIMES -> Kind.DASH
        else -> null
    }

    /** True when the type says nothing useful, so the first bytes decide. */
    fun isGenericMime(mime: String?): Boolean = normaliseMime(mime).let { it == null || it in GENERIC_MIMES }

    fun kindOfUrl(url: String): Kind? {
        val noFrag = url.trim().substringBefore('#')
        val path = noFrag.substringBefore('?').substringBefore(';').lowercase().trimEnd('/')
        if (path.endsWith(".m3u8")) return Kind.HLS
        if (path.endsWith(".mpd")) return Kind.DASH
        val l = noFrag.lowercase()
        if (Regex("/manifest\\([^)]*format=m3u8").containsMatchIn(l)) return Kind.HLS
        if (Regex("/manifest\\([^)]*format=mpd").containsMatchIn(l)) return Kind.DASH
        val query = noFrag.substringAfter('?', "").split('&')
        for (p in query) {
            val k = p.substringBefore('=').lowercase()
            val v = p.substringAfter('=', "").lowercase()
            if (k == "format") {
                if (v.startsWith("m3u8")) return Kind.HLS
                if (v.startsWith("mpd")) return Kind.DASH
            }
        }
        return null
    }

    fun kindOfName(fileName: String?): Kind? {
        val n = fileName?.trim()?.lowercase() ?: return null
        return when {
            n.endsWith(".m3u8") -> Kind.HLS
            n.endsWith(".mpd") -> Kind.DASH
            else -> null
        }
    }

    /** Discovery verdict text as ProbeResult.detectedType carries it: "Name (formatId)". */
    fun kindOfDetectedType(detectedType: String?): Kind? {
        val id = detectedType?.substringAfterLast('(')?.substringBefore(')')?.trim()?.lowercase() ?: return null
        return when (id) {
            "hls", "ll-hls", "hls-master", "hls-media" -> Kind.HLS
            "dash-mpd", "dash", "ll-dash" -> Kind.DASH
            else -> null
        }
    }

    /** Signature of the first bytes (BOM, whitespace and an XML declaration / comments skipped). */
    fun kindOfBody(head: ByteArray?): Kind? {
        if (head == null || head.isEmpty()) return null
        val text = String(head, 0, minOf(head.size, 8192), Charsets.UTF_8).trimStart('﻿', ' ', '\n', '\r', '\t')
        if (text.startsWith("#EXTM3U")) return Kind.HLS
        if (text.startsWith("<") && Regex("<(?:[A-Za-z0-9_]+:)?MPD[\\s>]").containsMatchIn(text)) return Kind.DASH
        return null
    }

    /** Before any network request: what the link and the hand-off already tell. */
    fun kindBeforeProbe(url: String, mime: String? = null, fileName: String? = null): Kind? =
        kindOfMime(mime) ?: kindOfUrl(url) ?: kindOfName(fileName)

    /**
     * Integration R1: bug-discovery's content identification (model.Identification: registry format id and its
     * streamManifest flag) as one more input of this decision, not a second parallel route.
     */
    fun kindOfIdentification(formatId: String?, streamManifest: Boolean): Kind? =
        kindOfDetectedType(formatId?.let { "($it)" }) ?: if (streamManifest) Kind.HLS.takeIf { formatId?.contains("dash", true) != true } ?: Kind.DASH else null

    /**
     * After the plain probe ([finalUrl], Content-Type [mime], discovery [detectedType], the identification's kind
     * [identified] from [kindOfIdentification]) and, if read, the first [head] bytes.
     */
    fun kindAfterProbe(url: String, finalUrl: String?, mime: String?, detectedType: String?, head: ByteArray? = null, identified: Kind? = null): Kind? =
        kindOfBody(head) ?: kindOfMime(mime) ?: identified ?: kindOfDetectedType(detectedType) ?: kindOfUrl(url) ?: finalUrl?.let { kindOfUrl(it) }

    fun isStream(url: String, mime: String? = null, fileName: String? = null): Boolean = kindBeforeProbe(url, mime, fileName) != null

    /** Extensions that are certainly not a manifest: their hand-off is not read again just to look at it. */
    private val FILE_EXTENSIONS = setOf(
        "mp4", "m4v", "m4a", "m4s", "mkv", "webm", "mov", "avi", "mp3", "aac", "flac", "ogg", "opus", "wav", "ts",
        "zip", "rar", "7z", "gz", "tgz", "xz", "tar", "iso", "img", "apk", "exe", "msi", "dmg", "bin", "pdf", "epub",
        "jpg", "jpeg", "png", "gif", "webp", "avif", "svg", "torrent", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
    )

    private fun extOf(s: String?): String? =
        s?.substringBefore('#')?.substringBefore('?')?.substringAfterLast('/')?.substringAfterLast('.', "")?.lowercase()?.takeIf { it.isNotEmpty() }

    /**
     * True when neither the type, the URL nor the name decides and the hand-off may be a manifest: the type is
     * generic or absent and neither the name nor the URL path has a known file extension.
     */
    fun worthSniffing(url: String, fileName: String?, mime: String?): Boolean {
        if (!isGenericMime(mime)) return false
        if (extOf(fileName) in FILE_EXTENSIONS) return false
        if (extOf(url) in FILE_EXTENSIONS) return false
        return true
    }
}
