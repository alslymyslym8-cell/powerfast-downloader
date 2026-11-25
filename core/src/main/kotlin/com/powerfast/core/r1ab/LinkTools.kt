package com.powerfast.core.r1ab

import java.nio.charset.StandardCharsets

// R1a team B: pure text rules for adding links (B1) and naming / filing finished files (B5).

/** B-0063: one entry per line; invalid lines are kept and shown, never dropped silently. */
object LinkLines {
    enum class Kind { HTTP, MAGNET, INVALID }

    data class Line(val number: Int, val text: String, val kind: Kind, val url: String?, val fileName: String? = null)

    private val URL = Regex("""https?://[^\s<>"'«»]+""", RegexOption.IGNORE_CASE)
    private val MAGNET = Regex("""magnet:\?[^\s<>"']+""", RegexOption.IGNORE_CASE)

    fun trimUrl(u: String): String = u.trimEnd('.', ',', ';', ':', ')', ']', '}', '!', '?', '،')

    /** Blank lines are skipped. A line may hold surrounding text; the first link in it is used. */
    fun parse(text: String): List<Line> {
        val out = ArrayList<Line>()
        var n = 0
        for (raw in text.lineSequence()) {
            n++
            val line = raw.trim().trim('﻿')
            if (line.isEmpty()) continue
            val magnet = MAGNET.find(line)?.value
            val http = URL.find(line)?.value?.let { trimUrl(it) }
            out += when {
                magnet != null && (http == null || line.indexOf(magnet) <= line.indexOf(http)) -> Line(n, line, Kind.MAGNET, magnet)
                http != null && validHttp(http) -> Line(n, line, Kind.HTTP, http)
                else -> Line(n, line, Kind.INVALID, null)
            }
        }
        return out
    }

    /** Every http(s) link in a free text (B-0002: several shared items, text with links inside). */
    fun allUrls(text: CharSequence): List<String> = URL.findAll(text).map { trimUrl(it.value) }.filter { validHttp(it) }.distinct().toList()

    fun validHttp(u: String): Boolean {
        val host = HostMatch.hostOf(u) ?: return false
        return (u.startsWith("http://", true) || u.startsWith("https://", true)) && host.none { it.isWhitespace() } && host != "."
    }

    /** B-0118 "Delete duplicates": one entry per identical URL (first kept); invalid lines stay. */
    fun dedupe(lines: List<Line>): List<Line> {
        val seen = HashSet<String>()
        return lines.filter { it.url == null || seen.add(it.url) }
    }

    enum class Sort { ORIGINAL, URL, NAME, HOST }

    /** B-0118 "Sorting". */
    fun sort(lines: List<Line>, by: Sort): List<Line> = when (by) {
        Sort.ORIGINAL -> lines.sortedBy { it.number }
        Sort.URL -> lines.sortedBy { (it.url ?: it.text).lowercase() }
        Sort.NAME -> lines.sortedBy { (it.fileName ?: it.url?.substringBefore('?')?.substringAfterLast('/') ?: it.text).lowercase() }
        Sort.HOST -> lines.sortedWith(compareBy({ it.url?.let { u -> HostMatch.hostOf(u) } ?: "￿" }, { it.number }))
    }
}

/**
 * B-0110 / B-0111 batch patterns. Two forms:
 *  - `*` placeholder with a range given beside it: [expandNumbers] (zero-padded to a width) and [expandLetters];
 *  - inline ranges in the link itself: `[1-20]`, `[001-120]` (width from the zeros), `[1-9:2]` (step), `[a-f]`, `[A-C]`.
 */
object BatchPattern {
    const val MAX = 5_000

    class TooManyException(val count: Long) : IllegalArgumentException("the pattern makes $count links (limit $MAX)")

    fun expandNumbers(template: String, from: Long, to: Long, step: Long = 1, width: Int = 0): List<String> {
        require(template.contains('*')) { "the link has no * placeholder" }
        require(from >= 0 && to >= 0) { "numbers must not be negative" }
        val s = if (step <= 0) 1 else step
        val count = kotlin.math.abs(to - from) / s + 1
        if (count > MAX) throw TooManyException(count)
        val out = ArrayList<String>(count.toInt())
        var v = from
        repeat(count.toInt()) {
            out += template.replace("*", v.toString().padStart(width.coerceIn(0, 18), '0'))
            v += if (to >= from) s else -s
        }
        return out
    }

    fun expandLetters(template: String, from: Char, to: Char): List<String> {
        require(template.contains('*')) { "the link has no * placeholder" }
        require(sameAlphabet(from, to)) { "letters must both be a–z or both A–Z" }
        val range = if (to >= from) (from..to).toList() else (to..from).toList().reversed()
        return range.map { template.replace("*", it.toString()) }
    }

    private fun sameAlphabet(a: Char, b: Char): Boolean = (a in 'a'..'z' && b in 'a'..'z') || (a in 'A'..'Z' && b in 'A'..'Z')

    private val RANGE = Regex("""\[(\d+)-(\d+)(?::(\d+))?]|\[([a-z])-([a-z])]|\[([A-Z])-([A-Z])]""")

    fun hasInlineRange(template: String): Boolean = RANGE.containsMatchIn(template)

    /** Expands every inline range (cartesian product, leftmost range varies slowest). */
    fun expandInline(template: String): List<String> {
        val m = RANGE.find(template) ?: return listOf(template)
        val values: List<String> = if (m.groupValues[1].isNotEmpty()) {
            val a = m.groupValues[1]
            val b = m.groupValues[2]
            val from = a.toLongOrNull() ?: throw IllegalArgumentException("number too large")
            val to = b.toLongOrNull() ?: throw IllegalArgumentException("number too large")
            val step = m.groupValues[3].toLongOrNull()?.takeIf { it > 0 } ?: 1
            val width = if (a.length > 1 && a.startsWith("0") || b.length > 1 && b.startsWith("0")) maxOf(a.length, b.length) else 0
            val count = kotlin.math.abs(to - from) / step + 1
            if (count > MAX) throw TooManyException(count)
            (0 until count.toInt()).map { i -> (if (to >= from) from + i * step else from - i * step).toString().padStart(width, '0') }
        } else {
            val from = (m.groupValues[4] + m.groupValues[6])[0]
            val to = (m.groupValues[5] + m.groupValues[7])[0]
            (if (to >= from) (from..to).toList() else (to..from).toList().reversed()).map { it.toString() }
        }
        val head = template.substring(0, m.range.first)
        val tails = expandInline(template.substring(m.range.last + 1))
        val total = values.size.toLong() * tails.size
        if (total > MAX) throw TooManyException(total)
        return values.flatMap { v -> tails.map { head + v + it } }
    }
}

/** A-0272: "Name: value" lines for custom request headers. */
object HeaderLines {
    data class Parsed(val headers: Map<String, String>, val rejected: List<String>)

    private const val SEPARATORS = "()<>@,;:\\\"/[]?={}"

    fun validName(name: String): Boolean = name.isNotEmpty() && name.none { it.code <= 0x20 || it.code >= 0x7F || it in SEPARATORS }

    fun parse(text: String): Parsed {
        val ok = LinkedHashMap<String, String>()
        val bad = ArrayList<String>()
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            val i = line.indexOf(':')
            val name = if (i > 0) line.substring(0, i).trim() else ""
            val value = if (i > 0) line.substring(i + 1).trim() else ""
            if (i <= 0 || !validName(name) || value.any { it == '\u0000' }) bad += line else ok[name] = value
        }
        return Parsed(ok, bad)
    }

    fun format(headers: Map<String, String>): String = headers.entries.joinToString("\n") { "${it.key}: ${it.value}" }
}

/**
 * A-0506: ADM-compatible intent extras. `com.dv.get.ACTION_LIST_ADD` holds links separated by "<line>", each
 * optionally followed by "<info>" and a file name.
 */
object AdmIntentList {
    const val EXTRA_LIST = "com.dv.get.ACTION_LIST_ADD"
    const val EXTRA_PATH = "com.dv.get.ACTION_LIST_PATH"
    const val EXTRA_HEADERS = "android.media.intent.extra.HTTP_HEADERS"
    const val EXTRA_FILENAME = "com.android.extra.filename"

    data class Entry(val url: String, val fileName: String?)

    fun parse(list: String?): List<Entry> {
        if (list.isNullOrBlank()) return emptyList()
        return list.split("<line>").flatMap { it.split('\n') }.mapNotNull { item ->
            val url = item.substringBefore("<info>").trim()
            val name = item.substringAfter("<info>", "").trim().takeIf { it.isNotEmpty() }
            if (LinkLines.validHttp(url)) Entry(url, name) else null
        }
    }
}

/** B-0541: a readable name. The real (last) extension never changes. */
object NameBeautifier {
    private val TRACKING = Regex("""[?&;](utm_[a-z]+|fbclid|gclid|msclkid|mc_eid|ref|source|token|sig|signature|expires|e|st|download|dl|v|t|s|id)=[^&;?]*""", RegexOption.IGNORE_CASE)

    fun beautify(name: String): String {
        var n = name
        // URL encoding (once or twice encoded), only when it decodes to valid text.
        repeat(2) { if (Regex("%[0-9A-Fa-f]{2}").containsMatchIn(n)) n = decode(n) }
        val dot = n.lastIndexOf('.')
        var base = if (dot > 0 && dot < n.length - 1) n.substring(0, dot) else n
        var ext = if (dot > 0 && dot < n.length - 1) n.substring(dot + 1) else ""
        // "file.zip?token=1" kept as part of the name: cut tracking parameters from the extension and the base.
        if (ext.contains('?') || ext.contains('&')) ext = ext.substringBefore('?').substringBefore('&')
        base = TRACKING.replace(base, "")
        // Duplicate extension: "file.zip.zip" → "file.zip".
        while (ext.isNotEmpty() && base.lowercase().endsWith(".${ext.lowercase()}")) base = base.dropLast(ext.length + 1)
        base = base.replace('_', ' ').replace('+', ' ').replace(Regex("\\s+"), " ").trim().trim('-', '.', ' ')
        if (base.isEmpty()) return name
        return if (ext.isEmpty()) base else "$base.$ext"
    }

    private fun decode(s: String): String = try {
        val out = java.io.ByteArrayOutputStream()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '%' && i + 2 < s.length + 0 && isHex(s[i + 1]) && isHex(s[i + 2])) {
                out.write(s.substring(i + 1, i + 3).toInt(16))
                i += 3
            } else {
                out.write(c.toString().toByteArray(StandardCharsets.UTF_8))
                i++
            }
        }
        val bytes = out.toByteArray()
        val text = StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString()
        if (text.any { it == '/' || it == '\\' || it.code < 0x20 }) s else text
    } catch (e: java.nio.charset.CharacterCodingException) {
        s
    }

    private fun isHex(c: Char) = c in '0'..'9' || c in 'a'..'f' || c in 'A'..'F'
}

/** B-0551 / B-0093: file categories and their folders. */
object Categories {
    enum class Category(val folder: String) {
        VIDEO("Video"), MUSIC("Music"), IMAGES("Images"), DOCUMENTS("Documents"), ARCHIVES("Archives"), APPS("Apps"), OTHER("Other")
    }

    private val BY_EXT: Map<String, Category> = buildMap {
        fun put(c: Category, vararg e: String) = e.forEach { this[it] = c }
        put(Category.VIDEO, "mp4", "mkv", "webm", "avi", "mov", "flv", "wmv", "m4v", "3gp", "ts", "mpg", "mpeg", "m2ts", "vob")
        put(Category.MUSIC, "mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma", "amr", "mka", "aiff")
        put(Category.IMAGES, "jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "heic", "heif", "tif", "tiff", "avif", "ico")
        put(Category.DOCUMENTS, "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf", "odt", "ods", "odp", "epub", "mobi", "azw3", "csv", "md", "djvu", "srt", "ass", "vtt")
        put(Category.ARCHIVES, "zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz", "zst", "iso", "img", "cab", "lz", "lzma")
        put(Category.APPS, "apk", "apks", "xapk", "apkm", "exe", "msi", "dmg", "deb", "rpm", "appimage", "pkg", "jar")
    }

    fun of(fileName: String, mimeType: String?): Category {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        BY_EXT[ext]?.let { return it }
        val m = mimeType?.substringBefore(';')?.trim()?.lowercase() ?: return Category.OTHER
        return when {
            m.startsWith("video/") -> Category.VIDEO
            m.startsWith("audio/") -> Category.MUSIC
            m.startsWith("image/") -> Category.IMAGES
            m.startsWith("text/") || m == "application/pdf" -> Category.DOCUMENTS
            m == "application/vnd.android.package-archive" -> Category.APPS
            m.contains("zip") || m.contains("compressed") || m.contains("tar") -> Category.ARCHIVES
            else -> Category.OTHER
        }
    }
}

/** B-0069: a sub-folder below Download/PowerFast. It can never leave that folder. */
object FolderNames {
    private const val RESERVED = "<>:\"|?*"
    const val MAX_DEPTH = 4
    const val MAX_RECENT = 8

    /** "Movies/2024" from user text; "" for the base folder. Dots-only, hidden and empty segments are dropped. */
    fun clean(raw: String?): String {
        if (raw == null) return ""
        return raw.split('/', '\\').map { seg ->
            seg.filter { it.code >= 0x20 && it.code != 0x7F && it !in RESERVED && it !in '‪'..'‮' && it !in '⁦'..'⁩' }
                .trim().trimEnd('.', ' ').trimStart('.').take(60).trim()
        }.filter { it.isNotEmpty() }.take(MAX_DEPTH).joinToString("/")
    }

    /** Where a download is published: the task's own folder, else the type folder when cataloguing, else the default. */
    fun resolve(taskFolder: String?, defaultFolder: String, catalogByType: Boolean, fileName: String, mimeType: String?): String = when {
        taskFolder != null -> clean(taskFolder)
        catalogByType -> Categories.of(fileName, mimeType).folder
        else -> clean(defaultFolder)
    }

    fun remember(recent: List<String>, folder: String): List<String> {
        val f = clean(folder)
        if (f.isEmpty()) return recent
        return (listOf(f) + recent.filter { !it.equals(f, ignoreCase = true) }).take(MAX_RECENT)
    }
}

/** N-084: digit style. Only digits change; links, file names and hashes must not be passed through this. */
object Numerals {
    fun localize(text: String, arabic: Boolean): String {
        if (!arabic) return text
        val sb = StringBuilder(text.length)
        for (c in text) sb.append(if (c in '0'..'9') ('٠' + (c - '0')) else c)
        return sb.toString()
    }

    /** Arabic-Indic and Persian digits typed by the user → 0-9 (number fields). */
    fun toLatin(text: String): String {
        val sb = StringBuilder(text.length)
        for (c in text) sb.append(
            when (c) {
                in '٠'..'٩' -> '0' + (c - '٠')
                in '۰'..'۹' -> '0' + (c - '۰')
                else -> c
            },
        )
        return sb.toString()
    }
}

/** N-086: offline help search — every word of the query must appear in the topic's title or body (Arabic folded). */
object HelpSearch {
    fun fold(s: String): String {
        val sb = StringBuilder(s.length)
        for (c in s.lowercase()) {
            when (c) {
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ى' -> sb.append('ي')
                'ة' -> sb.append('ه')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                'ـ' -> Unit
                in 'ً'..'ْ' -> Unit
                else -> sb.append(c)
            }
        }
        return Numerals.toLatin(sb.toString())
    }

    fun matches(query: String, title: String, body: String): Boolean {
        val words = fold(query).split(' ', '\t').filter { it.isNotBlank() }
        if (words.isEmpty()) return true
        val hay = fold("$title $body")
        return words.all { hay.contains(it) }
    }
}
