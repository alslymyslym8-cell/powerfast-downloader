package com.powerfast.browser.logic

import java.net.URLDecoder

/** File-name guessing for browser downloads (Content-Disposition, URL path, MIME). Pure Kotlin. */
object FileNames {
    private val MIME_EXT = mapOf(
        "video/mp4" to "mp4", "video/webm" to "webm", "video/x-matroska" to "mkv", "video/quicktime" to "mov", "video/3gpp" to "3gp",
        "audio/mpeg" to "mp3", "audio/mp4" to "m4a", "audio/aac" to "aac", "audio/ogg" to "ogg", "audio/opus" to "opus", "audio/flac" to "flac", "audio/wav" to "wav",
        "application/zip" to "zip", "application/x-7z-compressed" to "7z", "application/vnd.rar" to "rar", "application/x-rar-compressed" to "rar",
        "application/vnd.android.package-archive" to "apk", "text/plain" to "txt", "text/html" to "html",
        "image/jpeg" to "jpg", "image/png" to "png", "image/gif" to "gif", "image/webp" to "webp", "image/svg+xml" to "svg", "image/avif" to "avif",
        "application/vnd.apple.mpegurl" to "m3u8", "application/x-mpegurl" to "m3u8", "application/dash+xml" to "mpd",
        "application/x-bittorrent" to "torrent", "application/json" to "json", "application/xml" to "xml",
    )

    fun extensionForMime(mime: String?): String? = mime?.substringBefore(';')?.trim()?.lowercase()?.let {
        MediaClassifier.documentExtensions[it] ?: MIME_EXT[it]
    }

    /** Keep the known document extension even when the endpoint or HTML title has its own suffix. */
    fun documentName(url: String, mime: String?, title: String?): String {
        val extension = extensionForMime(mime)?.takeIf { it in MediaClassifier.documentExtensions.values }
            ?: MediaClassifier.extensionOf(url)?.takeIf { it in MediaClassifier.documentExtensions.values }
            ?: return guess(url, null, mime)
        val pathName = fromUrl(url) ?: "download"
        val base = title?.takeIf { it.isNotBlank() } ?: pathName
        val stem = if (base.endsWith(".$extension", ignoreCase = true)) base.dropLast(extension.length + 1) else base
        return sanitize(sanitize(stem) + "." + extension)
    }

    fun guess(url: String, contentDisposition: String?, mimeType: String?): String {
        val fromCd = fromContentDisposition(contentDisposition)
        var name = fromCd ?: fromUrl(url) ?: "download"
        name = sanitize(name)
        val ext = extensionForMime(mimeType)
        if (ext != null && !name.contains('.') && mimeType?.startsWith("application/octet-stream") != true) name = "$name.$ext"
        return name
    }

    fun fromContentDisposition(cd: String?): String? {
        if (cd.isNullOrBlank()) return null
        Regex("filename\\*\\s*=\\s*([^']*)'[^']*'([^;]+)", RegexOption.IGNORE_CASE).find(cd)?.let { m ->
            val charset = m.groupValues[1].ifBlank { "UTF-8" }
            return try { URLDecoder.decode(m.groupValues[2].trim().replace("+", "%2B"), charset) } catch (e: Exception) { null }?.takeIf { it.isNotBlank() }
        }
        Regex("filename\\s*=\\s*\"((?:[^\"\\\\]|\\\\.)*)\"", RegexOption.IGNORE_CASE).find(cd)?.let { return it.groupValues[1].replace("\\\"", "\"").takeIf { n -> n.isNotBlank() } }
        Regex("filename\\s*=\\s*([^;]+)", RegexOption.IGNORE_CASE).find(cd)?.let { return it.groupValues[1].trim().takeIf { n -> n.isNotBlank() } }
        return null
    }

    fun fromUrl(url: String): String? {
        val path = url.substringBefore('#').substringBefore('?').substringAfter("://", "").substringAfter('/', "")
        val last = path.substringAfterLast('/')
        if (last.isBlank()) return null
        return try { URLDecoder.decode(last.replace("+", "%2B"), "UTF-8") } catch (e: Exception) { last }
    }

    /** Removes path separators, reserved and control characters; keeps Arabic and other letters. */
    fun sanitize(name: String): String {
        var s = name.replace(Regex("[\\\\/:*?\"<>|\\u0000-\\u001f\\u007f\\u202a-\\u202e\\u2066-\\u2069]"), "_").trim().trim('.', ' ')
        if (s.isEmpty()) s = "download"
        if (s.length > 200) {
            val dot = s.lastIndexOf('.')
            val ext = if (dot > 0 && s.length - dot <= 10) s.substring(dot) else ""
            s = s.take(200 - ext.length) + ext
        }
        return s
    }

    fun formatBytes(bytes: Long?): String? {
        if (bytes == null || bytes < 0) return null
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var v = bytes.toDouble(); var u = 0
        while (v >= 1024 && u < units.size - 1) { v /= 1024; u++ }
        return if (u == 0) "$bytes B" else String.format(java.util.Locale.ROOT, if (v >= 100) "%.0f %s" else "%.1f %s", v, units[u])
    }
}
