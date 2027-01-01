package com.powerfast.downloads.r1ac

import com.powerfast.core.util.FileNames
import java.util.Locale

/*
 * R1a Team C (tag r1ac): pure rules behind the C2–C9 rows. No Android types here, so everything in this file
 * is tested on the JVM (R1acLogicTest).
 */

/** Daily "HH:MM-HH:MM" windows (C-0196 quiet hours). A window may cross midnight; equal ends mean the whole day. */
object TimeWindow {
    /** Minutes since midnight for "HH:MM", or null when the text is not a time. */
    fun parseTime(text: String): Int? {
        val p = text.trim().split(':')
        if (p.size != 2) return null
        val h = p[0].toIntOrNull() ?: return null
        val m = p[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun parse(window: String?): Pair<Int, Int>? {
        val w = window?.trim().orEmpty()
        val dash = w.indexOf('-')
        if (dash <= 0) return null
        val a = parseTime(w.substring(0, dash)) ?: return null
        val b = parseTime(w.substring(dash + 1)) ?: return null
        return a to b
    }

    fun valid(window: String): Boolean = parse(window) != null

    fun contains(window: String?, minuteOfDay: Int): Boolean {
        val (a, b) = parse(window) ?: return false
        return when {
            a == b -> true
            a < b -> minuteOfDay in a until b
            else -> minuteOfDay >= a || minuteOfDay < b
        }
    }
}

/** Events that can notify (C-0151, C-0166, C-0198). */
enum class NotifyEvent(val code: String) { FINISHED("done"), FAILED("failed"), QUEUED("queued"), ALL_DONE("alldone"), INTERCEPT("intercept") }

/** Statistics of the service notification (C-0193), in display order. */
enum class ServiceStat(val code: String) { PERCENT("percent"), DOWNLOADED("downloaded"), SIZE("size"), SPEED("speed"), ELAPSED("elapsed"), LEFT("left") }

/** Command buttons of the service notification (C-0143, C-0138, C-0459). Android shows at most three. */
enum class NotifyCommand(val code: String) { START_ALL("start"), STOP_ALL("stop"), ADD("add"), SCHEDULER("scheduler"), SETTINGS("settings"), BROWSER("browser"), EXIT("exit") }

/** Sound and vibration of one event. [sound]: "default", "none" or a content URI of a tone the user picked. */
data class EventSignal(val enabled: Boolean, val sound: String, val vibrate: Boolean, val vibrateMs: Int)

/**
 * Notification choices (FR-217…FR-220). Importance: 1 = min, 2 = low, 3 = default, 4 = high.
 * Lock screen: 0 = show, 1 = hide content, 2 = hide.
 */
data class NotifyConfig(
    val progress: Boolean = true,
    val serviceImportance: Int = 2,
    val taskImportance: Int = 2,
    val eventImportance: Int = 3,
    val serviceLock: Int = 0,
    val taskLock: Int = 0,
    val clearOnExit: Boolean = false,
    val vibrationMaster: Boolean = true,
    /** "notification", "music", "alarm", "ring" or "system" (C-0197). */
    val stream: String = "notification",
    val quietOn: Boolean = false,
    val quietWindow: String = "23:00-07:00",
    val stats: List<ServiceStat> = listOf(ServiceStat.PERCENT, ServiceStat.SPEED, ServiceStat.LEFT),
    val commands: List<NotifyCommand> = listOf(NotifyCommand.STOP_ALL, NotifyCommand.ADD, NotifyCommand.EXIT),
    val showCommandNames: Boolean = true,
    val signals: Map<NotifyEvent, EventSignal> = defaultSignals,
) {
    fun signal(e: NotifyEvent): EventSignal = signals[e] ?: defaultSignals.getValue(e)

    companion object {
        val defaultSignals: Map<NotifyEvent, EventSignal> = mapOf(
            NotifyEvent.FINISHED to EventSignal(true, "default", true, 250),
            NotifyEvent.FAILED to EventSignal(true, "default", true, 400),
            NotifyEvent.QUEUED to EventSignal(false, "none", false, 150),
            NotifyEvent.ALL_DONE to EventSignal(false, "default", true, 500),
            NotifyEvent.INTERCEPT to EventSignal(false, "none", false, 100),
        )
    }
}

object NotifyRules {
    const val MAX_COMMANDS = 3

    fun clampImportance(v: Int): Int = v.coerceIn(1, 4)

    /** True when the event must be silent now: quiet hours are on and the time is inside the window (C-0196). */
    fun quietNow(c: NotifyConfig, minuteOfDay: Int): Boolean = c.quietOn && TimeWindow.contains(c.quietWindow, minuteOfDay)

    /** Whether [e] produces a notification at all (C-0151: none when disabled). */
    fun posts(c: NotifyConfig, e: NotifyEvent): Boolean = c.signal(e).enabled

    /** Effective vibration length in ms; 0 = no vibration (C-0164, C-0165: the master switch turns all vibration off). */
    fun vibrationMs(c: NotifyConfig, e: NotifyEvent, quiet: Boolean): Int {
        val s = c.signal(e)
        if (quiet || !c.vibrationMaster || !s.vibrate) return 0
        return s.vibrateMs.coerceIn(50, 3000)
    }

    /** Effective sound: "none" in quiet hours or when the event has none. */
    fun sound(c: NotifyConfig, e: NotifyEvent, quiet: Boolean): String = if (quiet) "none" else c.signal(e).sound.ifBlank { "none" }

    /**
     * Android fixes a channel's sound, vibration and importance when it is created, so each distinct choice
     * gets its own channel id; channels of older choices are deleted. The id is stable for equal choices.
     */
    fun channelId(base: String, importance: Int, sound: String, vibrationMs: Int, stream: String, lock: Int): String {
        val key = "$importance|$sound|$vibrationMs|$stream|$lock"
        var h = 1125899906842597L
        for (ch in key) h = 31 * h + ch.code
        return base + "_" + java.lang.Long.toHexString(h and 0xFFFFFFFFFFL)
    }

    fun commands(c: NotifyConfig): List<NotifyCommand> = c.commands.distinct().take(MAX_COMMANDS)

    /**
     * The statistics line of the service notification in the chosen order (C-0193). Values are already
     * formatted by the caller; a statistic without a value (unknown size, no speed yet) is left out.
     */
    fun statsLine(stats: List<ServiceStat>, values: Map<ServiceStat, String?>): String =
        stats.distinct().mapNotNull { values[it]?.takeIf { v -> v.isNotBlank() } }.joinToString(" · ")

    fun percent(done: Long, total: Long): Int? = if (total > 0) (done * 100 / total).toInt().coerceIn(0, 100) else null

    fun etaSeconds(done: Long, total: Long, bytesPerSecond: Long): Long? =
        if (total > 0 && bytesPerSecond > 0 && total >= done) (total - done) / bytesPerSecond else null

    fun duration(seconds: Long): String {
        val s = seconds.coerceAtLeast(0)
        val h = s / 3600
        val m = (s % 3600) / 60
        val sec = s % 60
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, sec) else String.format(Locale.US, "%d:%02d", m, sec)
    }
}

/** A save location (FR-242, FR-244). */
data class FolderRef(
    /** "ms" = public Download/<path> through MediaStore (file on Android 8–9); "tree" = a folder the user picked with the system picker (SAF), also SD cards. */
    val kind: String,
    /** "ms": relative path under Download, e.g. "PowerFast/Video". "tree": the tree URI. */
    val value: String,
    val label: String,
    /** "tree" only: sub-folders under the picked folder, "a/b". */
    val sub: String = "",
) {
    val isTree: Boolean get() = kind == KIND_TREE

    fun child(name: String): FolderRef {
        val clean = Folders.cleanSegment(name) ?: return this
        return if (isTree) copy(sub = Folders.join(sub, clean), label = "$label/$clean")
        else copy(value = Folders.join(value, clean), label = "$label/$clean")
    }

    fun encode(): String = listOf(kind, value, label, sub).joinToString(SEP) { it.replace(SEP, " ") }

    companion object {
        const val KIND_MEDIASTORE = "ms"
        const val KIND_TREE = "tree"
        private const val SEP = "\u001F"
        val DEFAULT = FolderRef(KIND_MEDIASTORE, "PowerFast", "Download/PowerFast")

        fun mediaStore(path: String): FolderRef {
            val p = Folders.cleanPath(path).ifEmpty { "PowerFast" }
            return FolderRef(KIND_MEDIASTORE, p, "Download/$p")
        }

        fun decode(text: String?): FolderRef? {
            if (text.isNullOrBlank()) return null
            val p = text.split(SEP)
            if (p.size < 3) return null
            if (p[0] != KIND_MEDIASTORE && p[0] != KIND_TREE) return null
            if (p[1].isBlank()) return null
            return FolderRef(p[0], if (p[0] == KIND_MEDIASTORE) Folders.cleanPath(p[1]).ifEmpty { "PowerFast" } else p[1], p[2], Folders.cleanPath(p.getOrElse(3) { "" }))
        }
    }
}

object Folders {
    const val MAX_RECENT = 8
    private val reserved = setOf('\\', ':', '*', '?', '"', '<', '>', '|')

    /** One safe folder name, or null. Never ".", "..", empty, or with a separator (containment, FR-246 C-0283). */
    fun cleanSegment(name: String): String? {
        val s = name.trim().filter { it.code >= 0x20 && it !in reserved && it != '/' }.trim().trimEnd('.').trim()
        if (s.isEmpty() || s == "." || s == "..") return null
        return s.take(80)
    }

    /** A relative path of safe segments: "a//../b" → "a/b". */
    fun cleanPath(path: String): String = path.split('/', '\\').mapNotNull { cleanSegment(it) }.joinToString("/")

    fun join(a: String, b: String): String = listOf(a, b).filter { it.isNotEmpty() }.joinToString("/")

    /** Most-recent-first list without duplicates, at most [MAX_RECENT] (C-0250). */
    fun pushRecent(recent: List<FolderRef>, used: FolderRef): List<FolderRef> =
        (listOf(used) + recent.filterNot { sameTarget(it, used) }).take(MAX_RECENT)

    fun toggleFavourite(favourites: List<FolderRef>, f: FolderRef): List<FolderRef> =
        if (favourites.any { sameTarget(it, f) }) favourites.filterNot { sameTarget(it, f) } else favourites + f

    fun sameTarget(a: FolderRef, b: FolderRef): Boolean = a.kind == b.kind && a.value == b.value && a.sub == b.sub

    fun encodeList(list: List<FolderRef>): String = list.joinToString("\n") { it.encode() }

    fun decodeList(text: String?): List<FolderRef> = text.orEmpty().split('\n').mapNotNull { FolderRef.decode(it) }
}

/** A file category (FR-243): files whose extension is in [extensions] go to sub-folder [folder]. */
data class Category(val id: String, val name: String, val folder: String, val extensions: Set<String>, val builtIn: Boolean = false)

object Categories {
    /** Built-in list of FR-243: Archives, Programs, Video, Music, Images, Documents; "Others" catches the rest. */
    val builtIn: List<Category> = listOf(
        Category("archives", "Archives", "Archives", setOf("zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz", "zst", "iso", "cab", "lz", "lzma"), true),
        Category("programs", "Programs", "Programs", setOf("apk", "apks", "xapk", "exe", "msi", "dmg", "deb", "rpm", "appimage", "jar", "bin", "img", "apkm", "pkg"), true),
        Category("video", "Video", "Video", setOf("mp4", "mkv", "webm", "avi", "mov", "flv", "wmv", "m4v", "3gp", "ts", "mpg", "mpeg", "m2ts", "vob"), true),
        Category("music", "Music", "Music", setOf("mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma", "mid", "amr", "mka", "aiff"), true),
        Category("images", "Images", "Images", setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "heic", "tif", "tiff", "ico", "avif", "heif"), true),
        Category("documents", "Documents", "Documents", setOf("pdf", "epub", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv", "odt", "ods", "odp", "rtf", "mobi", "djvu", "azw3", "md", "srt", "ass", "vtt"), true),
    )
    val others = Category("others", "Others", "Others", emptySet(), true)

    fun extensionOf(fileName: String): String {
        val dot = fileName.lastIndexOf('.')
        return if (dot <= 0 || dot == fileName.length - 1) "" else fileName.substring(dot + 1).lowercase(Locale.ROOT)
    }

    fun parseExtensions(text: String): Set<String> =
        text.split(',', ' ', ';', '\n').map { it.trim().trimStart('.', '*').lowercase(Locale.ROOT) }.filter { it.isNotEmpty() && it.all { c -> c.isLetterOrDigit() } }.toSet()

    /**
     * Custom categories win over the built-in list (C-0260). D-118: the one category system of the app; team B's
     * auto-category rules (B-0551, core r1ab.Categories) are fed in: their extra extensions are in [builtIn] and
     * their MIME-type fallback ([byMime]) applies when the extension is unknown or missing. Else "Others".
     */
    fun categoryFor(fileName: String, custom: List<Category>, mimeType: String? = null): Category {
        val ext = extensionOf(fileName)
        if (ext.isNotEmpty()) {
            (custom.firstOrNull { ext in it.extensions } ?: builtIn.firstOrNull { ext in it.extensions })?.let { return it }
        }
        return byMime(mimeType) ?: others
    }

    /** Team B's MIME rules (B-0551), mapped onto the built-in categories. */
    fun byMime(mimeType: String?): Category? {
        val m = mimeType?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT) ?: return null
        val id = when {
            m.startsWith("video/") -> "video"
            m.startsWith("audio/") -> "music"
            m.startsWith("image/") -> "images"
            m.startsWith("text/") || m == "application/pdf" -> "documents"
            m == "application/vnd.android.package-archive" -> "programs"
            m.contains("zip") || m.contains("compressed") || m.contains("tar") -> "archives"
            else -> return null
        }
        return builtIn.firstOrNull { it.id == id }
    }

    private const val F = "\u001F"

    fun encode(custom: List<Category>): String =
        custom.joinToString("\n") { listOf(it.id, it.name.replace(F, " "), it.folder, it.extensions.sorted().joinToString(",")).joinToString(F) }

    fun decode(text: String?): List<Category> = text.orEmpty().split('\n').mapNotNull { line ->
        val p = line.split(F)
        if (p.size < 4 || p[0].isBlank() || p[1].isBlank()) return@mapNotNull null
        val folder = Folders.cleanSegment(p[2]) ?: return@mapNotNull null
        Category(p[0], p[1], folder, parseExtensions(p[3]))
    }
}

/** Where a finished file goes (FR-242/FR-243 order): the task's own folder, else the default folder; then the category sub-folder when cataloguing applies. */
object Routing {
    fun destination(
        taskFolder: FolderRef?,
        defaultFolder: FolderRef?,
        cataloguing: Boolean,
        taskCataloguing: Boolean?,
        fileName: String,
        custom: List<Category>,
        mimeType: String? = null,
    ): FolderRef? {
        val base = taskFolder ?: defaultFolder
        val useCategories = taskCataloguing ?: cataloguing
        if (!useCategories) return base
        val cat = Categories.categoryFor(fileName, custom, mimeType)
        return (base ?: FolderRef.DEFAULT).child(cat.folder)
    }
}

/** Per-site profile (C-0336) and site help text (C-0434). Null fields keep the general setting. */
data class SiteProfile(
    /** "example.com" (the host and its sub-domains) or "*.example.com". */
    val pattern: String,
    val connections: Int? = null,
    val speedLimitKb: Long? = null,
    val userAgent: String? = null,
    val referer: String? = null,
    val folder: FolderRef? = null,
    val startPaused: Boolean? = null,
    /** Shown when a download from this site fails (C-0434). */
    val note: String? = null,
    val namePrefix: String? = null,
)

object SiteProfiles {
    fun hostOf(url: String): String? {
        val rest = url.trim().substringAfter("://", "")
        if (rest.isEmpty()) return null
        val authority = rest.substringBefore('/').substringBefore('?').substringBefore('#').substringAfterLast('@')
        val host = if (authority.startsWith("[")) authority.substringBefore(']') + "]" else authority.substringBefore(':')
        return host.lowercase(Locale.ROOT).trimEnd('.').ifEmpty { null }
    }

    fun normalisePattern(text: String): String? {
        var p = text.trim().lowercase(Locale.ROOT)
        if (p.contains("://")) p = hostOf(p) ?: return null
        p = p.removePrefix("*.").substringBefore('/').trim('.')
        if (p.isEmpty() || p.any { it.isWhitespace() } || !p.contains('.')) return null
        return p
    }

    fun matches(pattern: String, host: String): Boolean {
        val p = pattern.removePrefix("*.").lowercase(Locale.ROOT)
        val h = host.lowercase(Locale.ROOT)
        return h == p || h.endsWith(".$p")
    }

    /** The most specific (longest) matching profile. */
    fun find(profiles: List<SiteProfile>, url: String): SiteProfile? {
        val host = hostOf(url) ?: return null
        return profiles.filter { matches(it.pattern, host) }.maxByOrNull { it.pattern.length }
    }

    fun validPrefix(text: String): Boolean {
        val prefix = text.trim()
        return prefix.length <= 40 && (prefix.isEmpty() || FileNames.sanitize(prefix) == prefix)
    }

    fun suggestName(profiles: List<SiteProfile>, url: String, original: String): String {
        val prefix = find(profiles, url)?.namePrefix?.trim() ?: return original
        if (prefix.isEmpty() || !validPrefix(prefix)) return original
        val base = FileNames.sanitize(original)
        if (base.startsWith("$prefix - ")) return base
        return FileNames.sanitize("$prefix - $base")
    }

    fun toMap(p: SiteProfile): Map<String, Any?> = mapOf(
        "pattern" to p.pattern, "connections" to p.connections, "speedLimitKb" to p.speedLimitKb, "userAgent" to p.userAgent,
        "referer" to p.referer, "folder" to p.folder?.encode(), "startPaused" to p.startPaused, "note" to p.note,
        "namePrefix" to p.namePrefix,
    )

    fun fromMap(m: Map<String, Any?>): SiteProfile? {
        val pattern = (m["pattern"] as? String)?.let { normalisePattern(it) } ?: return null
        return SiteProfile(
            pattern = pattern,
            connections = (m["connections"] as? Number)?.toInt()?.coerceIn(1, 16),
            speedLimitKb = (m["speedLimitKb"] as? Number)?.toLong()?.takeIf { it > 0 },
            userAgent = (m["userAgent"] as? String)?.takeIf { it.isNotBlank() && headerSafe(it) },
            referer = (m["referer"] as? String)?.takeIf { it.isNotBlank() && headerSafe(it) },
            folder = FolderRef.decode(m["folder"] as? String),
            startPaused = m["startPaused"] as? Boolean,
            namePrefix = (m["namePrefix"] as? String)?.trim()?.takeIf { it.isNotEmpty() && validPrefix(it) },
            note = (m["note"] as? String)?.takeIf { it.isNotBlank() }?.take(500),
        )
    }

    fun headerSafe(v: String): Boolean = v.none { it == '\r' || it == '\n' || it.code == 0 }
}

/** Values of one connection type (C-0339). */
data class ConnectionProfile(val maxParallel: Int = 3, val connections: Int = 8, val speedLimitKb: Long = 0)

/** TalkBack progress steps (C-0467): one announcement each time a download passes another 10 %. */
class ProgressSteps(private val stepPercent: Int = 10) {
    private val last = HashMap<Long, Int>()

    /** Returns the step reached (10, 20, … 100) when [percent] crossed a new step for [id], else null. */
    fun step(id: Long, percent: Int?): Int? {
        if (percent == null) return null
        val bucket = (percent.coerceIn(0, 100) / stepPercent) * stepPercent
        val prev = last[id]
        last[id] = bucket
        if (prev == null) return null // first sight: no announcement for progress made before
        return if (bucket > prev) bucket else null
    }

    fun forget(id: Long) { last.remove(id) }

    fun retain(ids: Set<Long>) { last.keys.retainAll(ids) }
}

/** Digits for sizes, speeds and counts (C-0238, NFR-RTL-03). */
object Numerals {
    const val WESTERN = "western"
    const val ARABIC_INDIC = "arabic"
    const val PERSIAN = "persian"

    fun convert(text: String, style: String): String {
        val zero = when (style) {
            ARABIC_INDIC -> '٠'
            PERSIAN -> '۰'
            else -> return text
        }
        val sb = StringBuilder(text.length)
        for (c in text) {
            when (c) {
                in '0'..'9' -> sb.append(zero + (c - '0'))
                '.' -> sb.append(if (isBetweenDigits(text, sb.length)) '٫' else c)
                else -> sb.append(c)
            }
        }
        return sb.toString()
    }

    private fun isBetweenDigits(text: String, i: Int): Boolean =
        i > 0 && i < text.length - 1 && text[i - 1] in '0'..'9' && text[i + 1] in '0'..'9'
}

/** WCAG 2 contrast (FR-233: a user colour pair under 4.5:1 shows a warning). Colours are 0xAARRGGBB or 0xRRGGBB. */
object Contrast {
    private fun channel(v: Int): Double {
        val c = v / 255.0
        return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
    }

    fun luminance(argb: Int): Double =
        0.2126 * channel((argb shr 16) and 0xFF) + 0.7152 * channel((argb shr 8) and 0xFF) + 0.0722 * channel(argb and 0xFF)

    fun ratio(a: Int, b: Int): Double {
        val la = luminance(a)
        val lb = luminance(b)
        val hi = maxOf(la, lb)
        val lo = minOf(la, lb)
        return (hi + 0.05) / (lo + 0.05)
    }

    fun readable(foreground: Int, background: Int): Boolean = ratio(foreground, background) >= 4.5

    /** Black or white, whichever reads better on [background]. */
    fun onColor(background: Int): Int = if (ratio(0xFFFFFF, background) >= ratio(0x000000, background)) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()

    /** [foreground] with alpha drawn over [background] (both opaque afterwards). */
    fun over(foreground: Int, background: Int): Int {
        val a = ((foreground ushr 24) and 0xFF) / 255.0
        fun mix(shift: Int): Int {
            val f = (foreground shr shift) and 0xFF
            val b = (background shr shift) and 0xFF
            return Math.round(f * a + b * (1 - a)).toInt().coerceIn(0, 255)
        }
        return (0xFF shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
    }

    fun parseHex(text: String): Int? {
        val t = text.trim().removePrefix("#")
        if (t.length != 6 && t.length != 8) return null
        val v = t.toLongOrNull(16) ?: return null
        return if (t.length == 6) (0xFF000000L or v).toInt() else v.toInt()
    }

    fun toHex(argb: Int): String = String.format(Locale.US, "#%08X", argb)
}

/** C-0307: which finished entries leave the list. */
object Cleanup {
    const val DAY_MS = 86_400_000L

    /** Ids of finished items completed more than [days] days before [now]; 0 or less = never. */
    fun expired(finished: List<Pair<Long, Long?>>, days: Int, now: Long): List<Long> {
        if (days <= 0) return emptyList()
        val limit = now - days * DAY_MS
        return finished.filter { (_, completedAt) -> completedAt != null && completedAt < limit }.map { it.first }
    }
}

/** C-0184: only passive content may be opened automatically; installers, scripts and unknown types never are. */
object AutoOpen {
    private val safeExt = setOf(
        "mp4", "mkv", "webm", "avi", "mov", "m4v", "3gp", "mp3", "m4a", "aac", "flac", "ogg", "opus", "wav",
        "jpg", "jpeg", "png", "gif", "webp", "bmp", "pdf", "epub", "txt",
    )

    fun allowed(fileName: String, mime: String?): Boolean {
        val ext = Categories.extensionOf(fileName)
        if (ext !in safeExt) return false
        val m = mime?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT) ?: return true
        if (m == "application/vnd.android.package-archive" || m.contains("javascript") || m.contains("x-sh") || m.contains("msdownload")) return false
        return true
    }
}

/** External add requests (FR-293): our extras and the list format of ADM-compatible callers ("url<info>name<line>url…"). */
data class ExternalLink(val url: String, val name: String?)

object IntentLinks {
    private val urlRegex = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)

    fun parseList(text: String?): List<ExternalLink> {
        if (text.isNullOrBlank()) return emptyList()
        val out = ArrayList<ExternalLink>()
        for (part in text.split("<line>", "\n")) {
            val p = part.trim()
            if (p.isEmpty()) continue
            val url = p.substringBefore("<info>").trim()
            val name = if (p.contains("<info>")) p.substringAfter("<info>").trim().ifEmpty { null } else null
            if (isHttp(url)) out += ExternalLink(url, name?.substringAfterLast('/')?.substringAfterLast('\\'))
        }
        return out.distinctBy { it.url }
    }

    /** Every http(s) link in shared text items (C-0447 SEND_MULTIPLE). */
    fun fromTexts(texts: List<CharSequence?>): List<String> =
        texts.filterNotNull().flatMap { t -> urlRegex.findAll(t).map { it.value.trimEnd('.', ',', ';', ')', ']') }.toList() }.distinct()

    fun isHttp(url: String): Boolean {
        val l = url.lowercase(Locale.ROOT)
        return (l.startsWith("http://") && l.length > 7 || l.startsWith("https://") && l.length > 8) && url.none { it.isWhitespace() }
    }

    private val allowedHeaders = setOf("referer", "user-agent", "cookie", "authorization", "accept", "accept-language", "origin")

    /** Headers another app may pass: a fixed list of names, no line breaks (header injection). */
    fun cleanHeaders(raw: Map<String, String?>): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        for ((k, v) in raw) {
            val name = k.trim()
            if (v == null || name.lowercase(Locale.ROOT) !in allowedHeaders) continue
            if (!SiteProfiles.headerSafe(v) || v.length > 8192) continue
            out[name] = v.trim()
        }
        return out
    }
}
