package com.powerfast.parity.category

import com.powerfast.parity.capture.CaptureRules
import com.powerfast.parity.capture.Hosts

/**
 * Categories with rules by extension, URL pattern and site (B-0553, B-0554, C-0264, C-0265, C-0266, C-0286).
 * The first category in list order whose rule matches wins; site and URL rules beat extension rules.
 */
data class Category(
    val id: String,
    val name: String,
    val folder: String,                       // relative sub-folder; "" = the download folder itself
    val extensions: Set<String> = emptySet(),
    val sites: List<String> = emptyList(),    // host patterns
    val urlRegex: String = "",
    val builtIn: Boolean = false,
)

class CategoryRules(val categories: List<Category>, val useCategoryFolder: Boolean = true) {
    private val compiled = categories.associate { it.id to CaptureRules.compile(it.urlRegex) }

    fun categorize(url: String, fileName: String, mimeType: String? = null): Category? {
        val host = Hosts.of(url)
        categories.firstOrNull { c -> compiled[c.id]?.containsMatchIn(url) == true }?.let { return it }
        if (host != null) categories.firstOrNull { c -> c.sites.any { Hosts.matches(it, host) } }?.let { return it }
        val ext = fileName.substringAfterLast('.', "").lowercase().ifEmpty { CaptureRules.extensionOf(url) ?: "" }
        if (ext.isNotEmpty()) categories.firstOrNull { ext in it.extensions }?.let { return it }
        val m = mimeType?.lowercase() ?: return null
        val id = when { m.startsWith("video/") -> "video"; m.startsWith("audio/") -> "music"; m.startsWith("image/") -> "images"; else -> return null }
        return categories.firstOrNull { it.id == id }
    }

    /** Folder for a new download: the category folder when the option is on (C-0266), else "". */
    fun folderFor(url: String, fileName: String, mimeType: String? = null): String =
        if (!useCategoryFolder) "" else categorize(url, fileName, mimeType)?.folder ?: ""

    fun move(id: String, by: Int): CategoryRules {
        val i = categories.indexOfFirst { it.id == id }; if (i < 0) return this
        val j = (i + by).coerceIn(0, categories.lastIndex); if (i == j) return this
        val l = categories.toMutableList(); l.add(j, l.removeAt(i)); return CategoryRules(l, useCategoryFolder)
    }

    fun upsert(c: Category): CategoryRules {
        val clean = c.copy(extensions = c.extensions.map { it.trim().trimStart('.').lowercase() }.filter { it.isNotEmpty() }.toSet(),
            folder = c.folder.replace('\\', '/').split('/').filter { it.isNotBlank() && it.any { ch -> ch != '.' } }.joinToString("/"))
        val i = categories.indexOfFirst { it.id == c.id }
        return CategoryRules(if (i < 0) categories + clean else categories.toMutableList().also { it[i] = clean }, useCategoryFolder)
    }

    fun remove(id: String): CategoryRules = CategoryRules(categories.filter { it.id != id }, useCategoryFolder)
    fun reset(): CategoryRules = CategoryRules(defaults, useCategoryFolder)

    /** One category per line: id \t name \t folder \t ext,ext \t site,site \t regex \t builtIn. */
    fun encode(): String = categories.joinToString("\n") { c ->
        listOf(c.id, c.name, c.folder, c.extensions.sorted().joinToString(","), c.sites.joinToString(","), c.urlRegex, if (c.builtIn) "1" else "0").joinToString("\t") { it.replace('\t', ' ').replace('\n', ' ') }
    }

    companion object {
        val defaults: List<Category> = listOf(
            Category("video", "Video", "Video", setOf("mp4", "mkv", "webm", "avi", "mov", "flv", "m4v", "3gp", "ts", "wmv", "mpg", "mpeg"), builtIn = true),
            Category("music", "Music", "Music", setOf("mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma"), builtIn = true),
            Category("images", "Images", "Images", setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "avif", "heic"), builtIn = true),
            Category("documents", "Documents", "Documents", setOf("pdf", "epub", "mobi", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv", "odt"), builtIn = true),
            Category("archives", "Archives", "Archives", setOf("zip", "rar", "7z", "tar", "gz", "tgz", "xz", "bz2", "iso", "img"), builtIn = true),
            Category("apps", "Apps", "Apps", setOf("apk", "apks", "xapk", "apkm", "aab", "obb"), builtIn = true),
            Category("programs", "Programs", "Programs", setOf("exe", "msi", "dmg", "deb", "rpm", "appimage", "pkg"), builtIn = true),
            Category("torrents", "Torrents", "Torrents", setOf("torrent"), builtIn = true),
        )

        fun decode(text: String, useCategoryFolder: Boolean = true): CategoryRules {
            val list = text.lines().mapNotNull { l ->
                val p = l.split('\t'); if (p.size < 3 || p[0].isBlank()) return@mapNotNull null
                Category(p[0], p[1], p[2], p.getOrElse(3) { "" }.split(',').filter { it.isNotBlank() }.toSet(), p.getOrElse(4) { "" }.split(',').filter { it.isNotBlank() }, p.getOrElse(5) { "" }, p.getOrElse(6) { "0" } == "1")
            }.distinctBy { it.id }
            return CategoryRules(list.ifEmpty { defaults }, useCategoryFolder)
        }
    }
}

/** Android package file families (B-0588). Recognised for labelling only: the app never installs anything by itself. */
object ApkFamily {
    enum class Kind { APK, SPLIT_BUNDLE_APKS, XAPK, APKM, AAB, OBB }
    fun of(fileName: String): Kind? = when (fileName.substringAfterLast('.', "").lowercase()) {
        "apk" -> Kind.APK; "apks" -> Kind.SPLIT_BUNDLE_APKS; "xapk" -> Kind.XAPK; "apkm" -> Kind.APKM; "aab" -> Kind.AAB; "obb" -> Kind.OBB; else -> null
    }
    /** Only a plain .apk can be handed to the system installer by the user; bundles need a separate installer. */
    fun openableBySystemInstaller(kind: Kind): Boolean = kind == Kind.APK
}

/** File-type icon keys (TDM-0183): a stable key per type that the UI maps to a vector icon. */
object FileTypeIcons {
    enum class Icon { VIDEO, AUDIO, IMAGE, ARCHIVE, PDF, DOCUMENT, SHEET, SLIDES, TEXT, CODE, APP, PROGRAM, DISK_IMAGE, TORRENT, SUBTITLE, FONT, EBOOK, FOLDER, UNKNOWN }
    private val map: Map<String, Icon> = buildMap {
        fun put(i: Icon, vararg e: String) = e.forEach { put(it, i) }
        put(Icon.VIDEO, "mp4", "mkv", "webm", "avi", "mov", "flv", "m4v", "3gp", "ts", "wmv", "mpg", "mpeg", "m3u8", "mpd")
        put(Icon.AUDIO, "mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma", "mid", "amr")
        put(Icon.IMAGE, "jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "avif", "heic", "tif", "tiff", "ico")
        put(Icon.ARCHIVE, "zip", "rar", "7z", "tar", "gz", "tgz", "xz", "bz2", "zst", "cab")
        put(Icon.PDF, "pdf"); put(Icon.EBOOK, "epub", "mobi", "azw3", "fb2")
        put(Icon.DOCUMENT, "doc", "docx", "odt", "rtf"); put(Icon.SHEET, "xls", "xlsx", "ods", "csv"); put(Icon.SLIDES, "ppt", "pptx", "odp")
        put(Icon.TEXT, "txt", "log", "md", "nfo"); put(Icon.CODE, "json", "xml", "html", "htm", "js", "css", "kt", "java", "py", "sh", "yml", "yaml")
        put(Icon.APP, "apk", "apks", "xapk", "apkm", "aab", "obb"); put(Icon.PROGRAM, "exe", "msi", "dmg", "deb", "rpm", "appimage", "pkg", "bin")
        put(Icon.DISK_IMAGE, "iso", "img", "vhd", "vmdk"); put(Icon.TORRENT, "torrent"); put(Icon.SUBTITLE, "srt", "vtt", "ass", "ssa", "sub")
        put(Icon.FONT, "ttf", "otf", "woff", "woff2")
    }
    fun of(fileName: String, mime: String? = null, isFolder: Boolean = false): Icon {
        if (isFolder) return Icon.FOLDER
        map[fileName.substringAfterLast('.', "").lowercase()]?.let { return it }
        val m = mime?.lowercase() ?: return Icon.UNKNOWN
        return when { m.startsWith("video/") -> Icon.VIDEO; m.startsWith("audio/") -> Icon.AUDIO; m.startsWith("image/") -> Icon.IMAGE; m.startsWith("text/") -> Icon.TEXT; else -> Icon.UNKNOWN }
    }
}
