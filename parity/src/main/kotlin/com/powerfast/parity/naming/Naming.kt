package com.powerfast.parity.naming

import com.powerfast.parity.capture.Hosts

/** File-name rules (B-0543, B-0544, C-0282): illegal characters, reserved names, length, optional ASCII-only. */
data class NameOptions(val asciiOnly: Boolean = false, val maxLength: Int = 200, val replacement: Char = '_', val fallback: String = "download", val collapseSpaces: Boolean = true)

object NameSanitizer {
    private val reserved = setOf("con", "prn", "aux", "nul") + (1..9).map { "com$it" } + (1..9).map { "lpt$it" }
    private const val ILLEGAL = "\\/:*?\"<>|"

    fun split(name: String): Pair<String, String> {
        val i = name.lastIndexOf('.')
        if (i <= 0 || i == name.length - 1 || name.length - i > 10) return name to ""
        // double extensions that belong together
        val base = name.substring(0, i); val ext = name.substring(i + 1)
        if (base.lowercase().endsWith(".tar") && base.length > 4) return base.dropLast(4) to "tar.$ext"
        return base to ext
    }

    fun join(base: String, ext: String): String = if (ext.isEmpty()) base else "$base.$ext"

    fun sanitize(raw: String, o: NameOptions = NameOptions()): String {
        val sb = StringBuilder()
        for (c in raw) {
            when {
                c.code < 32 || c.code == 127 -> {}
                c in ILLEGAL -> sb.append(o.replacement)
                c == '‮' || c == '‭' || c == '⁦' || c == '⁧' || c == '‏' || c == '‎' -> {} // direction overrides hide the real extension
                o.asciiOnly && c.code > 126 -> sb.append(o.replacement)
                else -> sb.append(c)
            }
        }
        var s = sb.toString()
        if (o.collapseSpaces) s = s.replace(Regex("\\s+"), " ").replace(Regex(Regex.escape(o.replacement.toString()) + "{2,}"), o.replacement.toString())
        s = s.trim().trim('.').trim()
        if (s.isEmpty() || s.all { it == o.replacement }) s = o.fallback
        var (base, ext) = split(s)
        if (base.lowercase() in reserved) base = o.replacement + base
        ext = ext.take(20)
        // Limit by UTF-8 bytes: most file systems allow 255 bytes per name.
        val budget = (minOf(o.maxLength, 255) - (if (ext.isEmpty()) 0 else ext.toByteArray().size + 1)).coerceAtLeast(1)
        base = trimBytes(base, budget).trim().trimEnd('.').ifEmpty { o.fallback }
        return join(base, ext)
    }

    fun trimBytes(s: String, maxBytes: Int): String {
        if (s.toByteArray().size <= maxBytes) return s
        val sb = StringBuilder(); var used = 0
        var i = 0
        while (i < s.length) {
            val cp = s.codePointAt(i); val len = String(Character.toChars(cp)).toByteArray().size
            if (used + len > maxBytes) break
            sb.appendCodePoint(cp); used += len; i += Character.charCount(cp)
        }
        return sb.toString()
    }

    /** "name (2).ext" — the first free name (C-0287). */
    fun unique(name: String, exists: (String) -> Boolean): String {
        if (!exists(name)) return name
        val (base, ext) = split(name)
        val m = Regex("""^(.*) \((\d+)\)$""").find(base)
        val stem = m?.groupValues?.get(1) ?: base
        var n = (m?.groupValues?.get(2)?.toIntOrNull() ?: 1) + 1
        while (true) { val c = join("$stem ($n)", ext); if (!exists(c)) return c; n++ }
    }

    /** Suffix of unfinished files (C-0291): letters, digits, dots and dashes only. */
    fun incompleteSuffix(raw: String, default: String = ".part"): String {
        val s = raw.trim().trimStart('.').filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(12)
        return if (s.isEmpty()) default else ".$s"
    }
}

/** MIME <-> extension for names that arrive without one (S-0004) or with the wrong one (B-0540, C-0285). */
object MimeNames {
    private val byMime = mapOf(
        "application/zip" to "zip", "application/x-zip-compressed" to "zip", "application/vnd.rar" to "rar", "application/x-rar-compressed" to "rar",
        "application/x-7z-compressed" to "7z", "application/gzip" to "gz", "application/x-gzip" to "gz", "application/x-tar" to "tar", "application/x-xz" to "xz",
        "application/x-bzip2" to "bz2", "application/pdf" to "pdf", "application/epub+zip" to "epub", "application/vnd.android.package-archive" to "apk",
        "application/x-iso9660-image" to "iso", "application/x-bittorrent" to "torrent", "application/json" to "json", "application/xml" to "xml",
        "application/msword" to "doc", "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to "docx",
        "application/vnd.ms-excel" to "xls", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" to "xlsx",
        "application/vnd.ms-powerpoint" to "ppt", "application/vnd.openxmlformats-officedocument.presentationml.presentation" to "pptx",
        "application/x-msdownload" to "exe", "application/x-apple-diskimage" to "dmg", "application/vnd.apple.mpegurl" to "m3u8", "application/dash+xml" to "mpd",
        "video/mp4" to "mp4", "video/x-matroska" to "mkv", "video/webm" to "webm", "video/quicktime" to "mov", "video/x-msvideo" to "avi", "video/mp2t" to "ts",
        "video/3gpp" to "3gp", "video/x-flv" to "flv", "audio/mpeg" to "mp3", "audio/mp4" to "m4a", "audio/aac" to "aac", "audio/flac" to "flac", "audio/ogg" to "ogg",
        "audio/opus" to "opus", "audio/wav" to "wav", "audio/x-wav" to "wav", "audio/webm" to "weba", "image/jpeg" to "jpg", "image/png" to "png", "image/gif" to "gif",
        "image/webp" to "webp", "image/svg+xml" to "svg", "image/bmp" to "bmp", "image/avif" to "avif", "text/plain" to "txt", "text/csv" to "csv", "text/html" to "html",
        "application/x-subrip" to "srt", "text/vtt" to "vtt",
    )
    private val sameFamily = listOf(setOf("jpg", "jpeg", "jpe"), setOf("htm", "html"), setOf("tgz", "gz"), setOf("mp4", "m4v"), setOf("m4a", "mp4"), setOf("ogg", "oga", "opus"), setOf("tif", "tiff"), setOf("apk", "zip"), setOf("epub", "zip"), setOf("docx", "zip"), setOf("xlsx", "zip"), setOf("pptx", "zip"), setOf("xapk", "zip"), setOf("apks", "zip"))

    fun extensionFor(mime: String?): String? = mime?.substringBefore(';')?.trim()?.lowercase()?.let { byMime[it] }
    fun mimeFor(extension: String?): String? { val e = extension?.lowercase() ?: return null; return byMime.entries.firstOrNull { it.value == e }?.key }

    /** Adds the extension only when the name has none; generic types never add one. */
    fun withExtension(name: String, mime: String?): String {
        val (_, ext) = NameSanitizer.split(name)
        if (ext.isNotEmpty()) return name
        val e = extensionFor(mime) ?: return name
        return "$name.$e"
    }

    data class Fix(val newName: String, val from: String, val to: String)

    /** [detectedExtension] comes from the content (magic bytes). Null = the name is fine or nothing certain. */
    fun fixMislabelled(name: String, detectedExtension: String?): Fix? {
        val det = detectedExtension?.lowercase()?.trimStart('.') ?: return null
        val (base, ext) = NameSanitizer.split(name)
        val cur = ext.lowercase()
        if (cur == det || sameFamily.any { cur in it && det in it }) return null
        return Fix(if (cur.isEmpty()) "$name.$det" else NameSanitizer.join(base, det), cur, det)
    }
}

/**
 * Name and folder templates with a live preview (B-0545, B-0549, C-0253, C-0254, C-0255, C-0284, FDM-0228,
 * B-0292, S-0074). Placeholders: {name} {ext} {host} {site} {title} {date} {time} {year} {month} {day}
 * {type} {category} {playlist} {index} {id} {quality} {element}. "{index:3}" pads to three digits;
 * "{title|name}" uses the first value that is not empty.
 */
data class NameContext(
    val originalName: String,
    val url: String = "",
    val pageTitle: String = "",
    val pageElement: String = "",
    val mimeType: String? = null,
    val category: String = "",
    val playlist: String = "",
    val index: Int? = null,
    val id: String = "",
    val quality: String = "",
    val epochMillis: Long = 0,
    val zone: java.time.ZoneId = java.time.ZoneOffset.UTC,
)

object NameTemplate {
    const val DEFAULT = "{name}.{ext}"
    private val token = Regex("""\{([a-z_|]+)(?::(\d{1,2}))?\}""")
    val placeholders = listOf("name", "ext", "host", "site", "title", "element", "date", "time", "year", "month", "day", "type", "category", "playlist", "index", "id", "quality")

    fun unknownPlaceholders(template: String): List<String> = token.findAll(template).flatMap { it.groupValues[1].split('|') }.filter { it !in placeholders }.distinct().toList()

    fun values(c: NameContext): Map<String, String> {
        val (base, ext0) = NameSanitizer.split(c.originalName)
        val ext = ext0.ifEmpty { MimeNames.extensionFor(c.mimeType) ?: "" }
        val host = Hosts.of(c.url) ?: ""
        val t = java.time.Instant.ofEpochMilli(c.epochMillis).atZone(c.zone)
        fun two(n: Int) = n.toString().padStart(2, '0')
        return mapOf(
            "name" to base, "ext" to ext, "host" to host, "site" to siteOf(host), "title" to c.pageTitle.trim(), "element" to c.pageElement.trim(),
            "date" to "${t.year}-${two(t.monthValue)}-${two(t.dayOfMonth)}", "time" to "${two(t.hour)}-${two(t.minute)}",
            "year" to t.year.toString(), "month" to two(t.monthValue), "day" to two(t.dayOfMonth),
            "type" to typeOf(ext, c.mimeType), "category" to c.category, "playlist" to c.playlist.trim(), "index" to (c.index?.toString() ?: ""),
            "id" to c.id, "quality" to c.quality,
        )
    }

    /** "www.dl.example.co.uk" -> "example" (a readable site name; a heuristic, not the public-suffix list). */
    fun siteOf(host: String): String {
        val parts = host.removePrefix("www.").split('.').filter { it.isNotEmpty() }
        if (parts.size <= 1) return parts.firstOrNull() ?: ""
        val second = setOf("co", "com", "org", "net", "gov", "edu", "ac")
        return if (parts.size >= 3 && parts[parts.size - 2] in second && parts.last().length == 2) parts[parts.size - 3] else parts[parts.size - 2]
    }

    fun typeOf(ext: String, mime: String?): String {
        val m = mime?.lowercase() ?: ""
        val e = ext.lowercase()
        return when {
            m.startsWith("video/") || e in setOf("mp4", "mkv", "webm", "avi", "mov", "flv", "m4v", "3gp", "ts") -> "video"
            m.startsWith("audio/") || e in setOf("mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma") -> "audio"
            m.startsWith("image/") || e in setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "svg") -> "image"
            e in setOf("zip", "rar", "7z", "tar", "gz", "tgz", "xz", "bz2") -> "archive"
            e in setOf("pdf", "epub", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt") -> "document"
            e in setOf("apk", "apks", "xapk", "apkm") -> "app"
            else -> "other"
        }
    }

    private fun fill(template: String, v: Map<String, String>, clean: (String) -> String): String = token.replace(template) { m ->
        val keys = m.groupValues[1].split('|')
        if (keys.any { it !in placeholders }) return@replace m.value
        val value = keys.firstNotNullOfOrNull { v[it]?.takeIf { s -> s.isNotEmpty() } } ?: ""
        val pad = m.groupValues[2].toIntOrNull()
        clean(if (pad != null && value.all { it.isDigit() } && value.isNotEmpty()) value.padStart(pad, '0') else value)
    }

    /** The final file name: sanitised, never empty, extension kept when the template forgot it. */
    fun fileName(template: String, c: NameContext, o: NameOptions = NameOptions()): String {
        val v = values(c)
        val raw = fill(template.ifBlank { DEFAULT }, v) { it.replace('/', o.replacement).replace('\\', o.replacement) }
        var s = raw.replace(Regex("""\s*[-_.]?\s*\(\s*\)|\[\s*]"""), "").replace(Regex("\\s{2,}"), " ").trim().trim('-', '_', ' ')
        if (s.endsWith(".")) s = s.trimEnd('.')
        if (s.isEmpty() || s == ".${v["ext"]}") s = NameSanitizer.join(v["name"].orEmpty().ifEmpty { o.fallback }, v["ext"].orEmpty())
        val ext = v["ext"].orEmpty()
        if (ext.isNotEmpty() && !s.lowercase().endsWith(".${ext.lowercase()}")) s = "$s.$ext"
        return NameSanitizer.sanitize(s, o)
    }

    /**
     * A relative sub-folder such as "{type}/{site}" (C-0254, C-0255, B-0549). Every segment is sanitised;
     * "." and ".." segments and absolute paths are impossible, empty segments are dropped.
     */
    fun folder(template: String, c: NameContext, o: NameOptions = NameOptions()): String {
        val v = values(c)
        return template.replace('\\', '/').split('/').mapNotNull { seg ->
            val filled = fill(seg, v) { it.replace('/', o.replacement).replace('\\', o.replacement) }.trim()
            if (filled.isEmpty() || filled.all { it == '.' }) null
            else NameSanitizer.sanitize(filled, o.copy(maxLength = 80, fallback = "_")).takeIf { it != "_" || filled == "_" }
        }.take(6).joinToString("/")
    }
}
