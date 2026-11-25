package com.powerfast.core.inc3

/**
 * Categories (C-0259 built-in list, C-0260 custom categories with extension lists, C-0262 auto-categorise,
 * C-0258 / B-0551 folder per file type). A category is derived from the file name; nothing is stored per task.
 */
object Categories {
    const val VIDEO = "video"
    const val AUDIO = "audio"
    const val IMAGE = "image"
    const val DOCUMENT = "document"
    const val ARCHIVE = "archive"
    const val APP = "app"
    const val OTHER = "other"

    data class Category(val id: String, val extensions: Set<String>, val folder: String, val custom: Boolean = false)

    val BUILT_IN: List<Category> = listOf(
        Category(VIDEO, setOf("mp4", "mkv", "webm", "avi", "mov", "flv", "wmv", "m4v", "3gp", "ts", "mpg", "mpeg"), "Video"),
        Category(AUDIO, setOf("mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma", "amr"), "Audio"),
        Category(IMAGE, setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "heic", "avif", "tif", "tiff"), "Images"),
        Category(DOCUMENT, setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "epub", "odt", "ods", "odp", "rtf", "csv", "mobi", "djvu"), "Documents"),
        Category(ARCHIVE, setOf("zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz", "zst", "iso", "img", "cab"), "Archives"),
        Category(APP, setOf("apk", "apks", "xapk", "apkm", "exe", "msi", "dmg", "deb", "rpm", "jar"), "Apps"),
    )

    fun extensionOf(fileName: String): String {
        val dot = fileName.lastIndexOf('.')
        return if (dot <= 0 || dot == fileName.length - 1) "" else fileName.substring(dot + 1).lowercase()
    }

    /** Custom categories win over built-in ones; the MIME type is used only when the extension says nothing. */
    fun of(fileName: String, mime: String?, custom: List<Category> = emptyList()): String {
        val ext = extensionOf(fileName)
        if (ext.isNotEmpty()) {
            custom.firstOrNull { ext in it.extensions }?.let { return it.id }
            BUILT_IN.firstOrNull { ext in it.extensions }?.let { return it.id }
        }
        val m = mime?.substringBefore(';')?.trim()?.lowercase() ?: return OTHER
        return when {
            m.startsWith("video/") -> VIDEO
            m.startsWith("audio/") -> AUDIO
            m.startsWith("image/") -> IMAGE
            m == "application/pdf" || m.startsWith("text/") -> DOCUMENT
            m == "application/zip" || m == "application/x-7z-compressed" || m == "application/vnd.rar" || m == "application/gzip" -> ARCHIVE
            m == "application/vnd.android.package-archive" -> APP
            else -> OTHER
        }
    }

    /** Folder name for [categoryId] (custom categories carry their own), or null for "other". */
    fun folderOf(categoryId: String, custom: List<Category> = emptyList()): String? =
        (custom.firstOrNull { it.id == categoryId } ?: BUILT_IN.firstOrNull { it.id == categoryId })?.folder?.takeIf { it.isNotBlank() }

    /** "name=ext1,ext2" lines (one custom category per line). Bad lines are skipped. The folder is the name. */
    fun parseCustom(text: String): List<Category> = text.lines().mapNotNull { line ->
        val eq = line.indexOf('=')
        if (eq <= 0) return@mapNotNull null
        val name = Destinations.cleanSegment(line.substring(0, eq)) ?: return@mapNotNull null
        val exts = line.substring(eq + 1).split(',', ' ', ';').map { it.trim().trimStart('.').lowercase() }
            .filter { e -> e.isNotEmpty() && e.length <= 12 && e.all { it.isLetterOrDigit() } }.toSet()
        if (exts.isEmpty()) null else Category("custom:" + name.lowercase(), exts, name, custom = true)
    }.distinctBy { it.id }

    fun formatCustom(list: List<Category>): String = list.joinToString("\n") { it.folder + "=" + it.extensions.sorted().joinToString(",") }
}

/**
 * Where a finished file goes (B-0069, C-0100, C-0248, C-0271). A destination is either a path under the
 * public Download folder ("Download/PowerFast", "Download/PowerFast/Video") or a folder the user picked with
 * the system picker (a "content://" tree URI).
 */
object Destinations {
    const val ROOT = "Download/PowerFast"

    sealed interface Target {
        /** [subPath] is relative to Download/, never empty, no leading or trailing slash. */
        data class Public(val subPath: String) : Target
        data class Tree(val uri: String) : Target
    }

    fun isTree(label: String?): Boolean = label != null && label.startsWith("content://")

    /** One safe folder name, or null: no separators, no "." / "..", no control characters. */
    fun cleanSegment(raw: String): String? {
        val s = raw.trim().filter { it.code >= 0x20 && it != '/' && it != '\\' && it != ':' && it != '*' && it != '?' && it != '"' && it != '<' && it != '>' && it != '|' }
            .trim().trimEnd('.').trim()
        return if (s.isEmpty() || s == "." || s == ".." || s.length > 80) null else s
    }

    /** Never leaves Download/: bad or missing labels fall back to [ROOT]; at most four levels. */
    fun parse(label: String?): Target {
        if (label == null || label.isBlank()) return Target.Public(ROOT.removePrefix("Download/"))
        if (isTree(label)) return Target.Tree(label.trim())
        val parts = label.trim().replace('\\', '/').split('/').filter { it.isNotBlank() }
        val rest = if (parts.firstOrNull().equals("Download", ignoreCase = true)) parts.drop(1) else parts
        val clean = rest.take(4).map { cleanSegment(it) ?: return Target.Public("PowerFast") }
        return Target.Public(if (clean.isEmpty()) "PowerFast" else clean.joinToString("/"))
    }

    /** Canonical label of a public folder. */
    fun label(t: Target.Public): String = "Download/" + t.subPath

    /** [base] with [folder] appended once (cataloguing by type); tree destinations are left alone. */
    fun withSubfolder(base: String?, folder: String?): String {
        val t = parse(base)
        if (t !is Target.Public) return base!!
        val seg = folder?.let { cleanSegment(it) } ?: return label(t)
        if (t.subPath.split('/').last().equals(seg, ignoreCase = true)) return label(t)
        return label(parse(label(t) + "/" + seg) as Target.Public)
    }

    /** Most recent first, no repeats, at most [max] (C-0250). */
    fun pushRecent(recent: List<String>, label: String, max: Int = 6): List<String> =
        (listOf(label) + recent.filter { it != label }).take(max)
}

/** "Beautiful" file names (B-0541): separators to spaces, repeated spaces removed; the extension is kept. */
object NameCleanup {
    fun beautify(name: String): String {
        val dot = name.lastIndexOf('.')
        val hasExt = dot > 0 && dot < name.length - 1 && name.length - dot <= 9
        val stem = if (hasExt) name.substring(0, dot) else name
        val ext = if (hasExt) name.substring(dot) else ""
        val s = stem.replace("%20", " ").replace('_', ' ').replace('+', ' ').replace('.', ' ')
            .replace(Regex("\\s+"), " ").trim()
        return (if (s.isEmpty()) stem else s) + ext
    }
}

/** Numeral style (C-0238): Western "123" or Arabic-Indic "١٢٣". Only digits change; separators stay. */
object Numerals {
    const val WESTERN = "western"
    const val ARABIC = "arabic"

    fun apply(text: String, style: String): String {
        if (style != ARABIC) return text
        val sb = StringBuilder(text.length)
        for (c in text) sb.append(if (c in '0'..'9') ('٠' + (c - '0')) else c)
        return sb.toString()
    }

    /** Back to Western digits (for parsing what the user typed). */
    fun toWestern(text: String): String {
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

/** Screen-reader progress (C-0467): one announcement per [step] percent, not one per tick. */
object ProgressAnnounce {
    fun bucket(percent: Int?, step: Int = 10): Int? = percent?.let { (it.coerceIn(0, 100) / step) * step }

    fun shouldAnnounce(previousPercent: Int?, percent: Int?, step: Int = 10): Boolean {
        val b = bucket(percent, step) ?: return false
        val a = bucket(previousPercent, step)
        return a == null || b > a
    }
}
