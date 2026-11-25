package com.powerfast.core.r2.sources

import java.net.URI
import java.util.Base64

/**
 * A-0158 M3U playlists as link sources: a plain or extended M3U whose entries are files (not an HLS media
 * playlist) becomes a list of downloads; `#EXTINF` titles become suggested names.
 */
object M3uLinks {
    data class Entry(val url: String, val title: String?, val durationSeconds: Long?)

    data class Result(val entries: List<Entry>, val isHlsPlaylist: Boolean, val skipped: Int)

    private val HLS_TAGS = listOf("#EXT-X-TARGETDURATION", "#EXT-X-STREAM-INF", "#EXT-X-MEDIA-SEQUENCE", "#EXT-X-KEY", "#EXT-X-MAP", "#EXT-X-ENDLIST")

    fun looksLikeM3u(text: String): Boolean {
        val t = text.trimStart('﻿', ' ', '\r', '\n', '\t')
        return t.startsWith("#EXTM3U") || t.lineSequence().take(20).any { it.startsWith("#EXTINF") }
    }

    /** [baseUrl] resolves relative entries. HLS playlists are reported, not expanded (the streams module owns them). */
    fun parse(text: String, baseUrl: String? = null, maxEntries: Int = 5_000): Result {
        val hls = HLS_TAGS.any { tag -> text.lineSequence().any { it.startsWith(tag) } }
        if (hls) return Result(emptyList(), true, 0)
        val out = ArrayList<Entry>()
        var title: String? = null
        var duration: Long? = null
        var skipped = 0
        val base = baseUrl?.let {
            try {
                URI(it.trim())
            } catch (_: Exception) {
                null
            }
        }
        for (raw in text.lineSequence()) {
            val line = raw.trim().trimStart('﻿')
            if (line.isEmpty()) continue
            if (line.startsWith("#EXTINF:")) {
                val body = line.removePrefix("#EXTINF:")
                val comma = body.lastIndexOf(',')
                duration = body.substringBefore(',').trim().substringBefore(' ').toDoubleOrNull()?.toLong()?.takeIf { it >= 0 }
                title = if (comma >= 0) body.substring(comma + 1).trim().takeIf { it.isNotEmpty() } else null
                continue
            }
            if (line.startsWith("#")) continue
            val url = resolve(line, base)
            if (url == null) {
                skipped++
            } else if (out.size < maxEntries) {
                out += Entry(url, title, duration)
            } else {
                skipped++
            }
            title = null
            duration = null
        }
        return Result(out, false, skipped)
    }

    private fun resolve(line: String, base: URI?): String? = try {
        val u = URI(line.replace(" ", "%20"))
        val abs = if (u.isAbsolute) u else base?.resolve(u)
        val scheme = abs?.scheme?.lowercase()
        if (abs != null && (scheme == "http" || scheme == "https" || scheme == "ftp" || scheme == "ftps" || scheme == "sftp")) abs.toString() else null
    } catch (_: Exception) {
        null
    }
}

/** A-0206 data: URLs (RFC 2397): decoded locally into bytes; nothing is fetched. */
object DataUrl {
    class Decoded(val mimeType: String, val charset: String?, val bytes: ByteArray) {
        /** A file extension for common types; "bin" otherwise. */
        fun extension(): String = when (mimeType) {
            "text/plain" -> "txt"
            "text/html" -> "html"
            "text/css" -> "css"
            "text/csv" -> "csv"
            "application/json" -> "json"
            "application/pdf" -> "pdf"
            "image/png" -> "png"
            "image/jpeg" -> "jpg"
            "image/gif" -> "gif"
            "image/webp" -> "webp"
            "image/svg+xml" -> "svg"
            "audio/mpeg" -> "mp3"
            "video/mp4" -> "mp4"
            else -> "bin"
        }
    }

    const val MAX_BYTES = 32 * 1024 * 1024

    fun isDataUrl(s: String): Boolean = s.trimStart().regionMatches(0, "data:", 0, 5, ignoreCase = true)

    /** @throws IllegalArgumentException for a malformed or oversized data: URL. */
    fun decode(url: String): Decoded {
        val s = url.trim()
        require(isDataUrl(s)) { "not a data: URL" }
        val comma = s.indexOf(',')
        require(comma >= 0) { "data: URL has no comma" }
        val meta = s.substring(5, comma)
        val payload = s.substring(comma + 1)
        val parts = meta.split(';').map { it.trim() }
        val base64 = parts.any { it.equals("base64", ignoreCase = true) }
        val mime = parts.firstOrNull()?.takeIf { it.contains('/') }?.lowercase() ?: "text/plain"
        val charset = parts.firstOrNull { it.startsWith("charset=", ignoreCase = true) }?.substring(8)
            ?: if (parts.firstOrNull().isNullOrEmpty()) "US-ASCII" else null
        require(payload.length <= MAX_BYTES * 3L) { "data: URL too large" }
        val bytes = if (base64) {
            val clean = percentDecode(payload).toString(Charsets.ISO_8859_1).filter { !it.isWhitespace() }
            try {
                Base64.getDecoder().decode(clean)
            } catch (_: IllegalArgumentException) {
                try {
                    Base64.getUrlDecoder().decode(clean)
                } catch (e: IllegalArgumentException) {
                    throw IllegalArgumentException("bad base64 in data: URL")
                }
            }
        } else {
            percentDecode(payload)
        }
        require(bytes.size <= MAX_BYTES) { "data: URL too large" }
        return Decoded(mime, charset, bytes)
    }

    private fun percentDecode(s: String): ByteArray {
        val out = java.io.ByteArrayOutputStream(s.length)
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '%' && i + 2 < s.length && Character.digit(s[i + 1], 16) >= 0 && Character.digit(s[i + 2], 16) >= 0) {
                out.write((Character.digit(s[i + 1], 16) shl 4) or Character.digit(s[i + 2], 16))
                i += 3
            } else {
                out.write(c.toString().toByteArray(Charsets.UTF_8))
                i++
            }
        }
        return out.toByteArray()
    }
}

/**
 * A-0207 blob: URLs: a blob lives only inside the page that made it, so the engine cannot fetch it. The
 * browser module reads it in the page (fetch → chunks over the JS bridge) and hands the bytes over; this
 * rule tells the add flow what to do.
 */
object BlobUrl {
    enum class Route { READ_IN_PAGE, NEEDS_BROWSER_TAB, MEDIA_SOURCE_NOT_A_FILE }

    fun isBlobUrl(s: String): Boolean = s.trimStart().regionMatches(0, "blob:", 0, 5, ignoreCase = true)

    /** Origin inside the blob URL ("blob:https://site/uuid" → "https://site"); null if malformed. */
    fun origin(url: String): String? {
        val inner = url.trim().substring(5.coerceAtMost(url.trim().length))
        return try {
            val u = URI(inner)
            if (u.scheme == null || u.host == null) null else u.scheme.lowercase() + "://" + u.host.lowercase() + (if (u.port > 0) ":" + u.port else "")
        } catch (_: Exception) {
            null
        }
    }

    /**
     * [fromBrowserTab] = the link came from our browser with the page still open. [isMediaSource] = the page
     * reported the blob as a MediaSource object (a player buffer, not a file; the stream detector handles it).
     */
    fun route(fromBrowserTab: Boolean, isMediaSource: Boolean): Route = when {
        isMediaSource -> Route.MEDIA_SOURCE_NOT_A_FILE
        fromBrowserTab -> Route.READ_IN_PAGE
        else -> Route.NEEDS_BROWSER_TAB
    }

    /** Reassembles chunks sent by the page; rejects gaps, overlaps and sizes over the declared total. */
    class ChunkAssembler(private val totalBytes: Long, private val sink: (ByteArray) -> Unit) {
        var received: Long = 0
            private set

        fun accept(offset: Long, base64: String): Boolean {
            if (offset != received) return false
            val bytes = try {
                Base64.getDecoder().decode(base64)
            } catch (_: IllegalArgumentException) {
                return false
            }
            if (received + bytes.size > totalBytes) return false
            sink(bytes)
            received += bytes.size
            return true
        }

        val complete: Boolean get() = received == totalBytes
    }
}
