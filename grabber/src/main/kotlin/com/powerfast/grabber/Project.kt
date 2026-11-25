package com.powerfast.grabber

import com.powerfast.r3.common.Json
import com.powerfast.r3.common.bool
import com.powerfast.r3.common.int
import com.powerfast.r3.common.long
import com.powerfast.r3.common.obj
import com.powerfast.r3.common.str
import com.powerfast.r3.common.strings

enum class HostScope {
    /** Only the start page's host (B-0450). */
    SAME_HOST,
    /** The start host's registrable domain and all its sub-domains (B-0446). */
    MAIN_DOMAIN,
    /** Any host, limited by [GrabberProject.allowedDomains] / [GrabberProject.excludedDomains] (R-0004 host spanning). */
    SPAN_HOSTS,
}

enum class SaveLayout { KEEP_STRUCTURE, BY_CATEGORY, SINGLE_FOLDER }
enum class ExistingFilePolicy { OVERWRITE, SKIP, NEWER_ONLY }

/** A saved grabber project (B-0431, B-0437). Plain data; credentials are not part of it (see [loginHeaders]). */
data class GrabberProject(
    val name: String,
    val startUrls: List<String>,
    /** Link levels below the start page (B-0443, R-0001): 0 = start page only; -1 = no limit (mirror preset, R-0002). */
    val depth: Int = 1,
    val hostScope: HostScope = HostScope.SAME_HOST,
    val allowedDomains: List<String> = emptyList(),
    val excludedDomains: List<String> = emptyList(),
    /** Never climb above the start page's folder (B-0445, R-0004 no-parent). */
    val noParent: Boolean = false,
    val includeDirs: List<String> = emptyList(),
    val excludeDirs: List<String> = emptyList(),
    /** Wildcards on page URLs that may / may not be explored (B-0448). */
    val pageInclude: List<String> = emptyList(),
    val pageExclude: List<String> = emptyList(),
    /** File extensions to collect (B-0449, R-0005 accept list); empty = every non-page file. */
    val acceptExtensions: Set<String> = emptySet(),
    val rejectExtensions: Set<String> = emptySet(),
    val acceptRegex: String? = null,
    val rejectRegex: String? = null,
    val minBytes: Long? = null,
    val maxBytes: Long? = null,
    /** Pages whose address matches are never requested, so a crawl cannot sign the user out (B-0436). */
    val logoutPatterns: List<String> = DEFAULT_LOGOUT,
    val obeyRobots: Boolean = true,
    /** Polite pacing (R-0007): fixed wait between requests to one host; with [randomWait] it varies 0.5×–1.5×. */
    val waitMillis: Long = 500,
    val randomWait: Boolean = true,
    val maxPages: Int = 2_000,
    val maxFiles: Int = 20_000,
    val maxTotalBytes: Long = 0,
    /** Parallel requests (B-0458, B-0139); 1–8. */
    val concurrency: Int = 2,
    val retryLimit: Int = 2,
    val layout: SaveLayout = SaveLayout.KEEP_STRUCTURE,
    val existing: ExistingFilePolicy = ExistingFilePolicy.SKIP,
    /** Rewrite links in saved pages so they work offline (B-0440, R-0003). */
    val convertLinks: Boolean = false,
    /** Also fetch what a page needs to display: images, style sheets, scripts (B-0465). */
    val pageRequisites: Boolean = false,
    /** Only check that links exist; save nothing (R-0006). */
    val spiderOnly: Boolean = false,
    /** Show one entry for a file found under several addresses with the same name and size (B-0451). */
    val hideDuplicates: Boolean = true,
    /** Send every matching file to the download list without asking (B-0453). */
    val autoDownload: Boolean = false,
    /** Fetch and then delete, to warm a cache or test a site (B-0467). */
    val deleteAfter: Boolean = false,
    val userAgent: String? = null,
    /** "HH:MM" daily start, or empty (B-0463); the app's scheduler reads it. */
    val scheduleDaily: String = "",
    val template: String = "",
) {
    companion object {
        val DEFAULT_LOGOUT = listOf("*logout*", "*log-out*", "*log_out*", "*signout*", "*sign-out*", "*sign_out*", "*logoff*", "*/delete*", "*action=delete*", "*unsubscribe*")
        const val MAX_CONCURRENCY = 8

        fun toJson(p: GrabberProject): String = Json.stringify(linkedMapOf(
            "version" to 1, "name" to p.name, "startUrls" to p.startUrls, "depth" to p.depth, "hostScope" to p.hostScope.name, "allowedDomains" to p.allowedDomains,
            "excludedDomains" to p.excludedDomains, "noParent" to p.noParent, "includeDirs" to p.includeDirs, "excludeDirs" to p.excludeDirs, "pageInclude" to p.pageInclude,
            "pageExclude" to p.pageExclude, "acceptExtensions" to p.acceptExtensions.sorted(), "rejectExtensions" to p.rejectExtensions.sorted(), "acceptRegex" to p.acceptRegex,
            "rejectRegex" to p.rejectRegex, "minBytes" to p.minBytes, "maxBytes" to p.maxBytes, "logoutPatterns" to p.logoutPatterns, "obeyRobots" to p.obeyRobots,
            "waitMillis" to p.waitMillis, "randomWait" to p.randomWait, "maxPages" to p.maxPages, "maxFiles" to p.maxFiles, "maxTotalBytes" to p.maxTotalBytes,
            "concurrency" to p.concurrency, "retryLimit" to p.retryLimit, "layout" to p.layout.name, "existing" to p.existing.name, "convertLinks" to p.convertLinks,
            "pageRequisites" to p.pageRequisites, "spiderOnly" to p.spiderOnly, "hideDuplicates" to p.hideDuplicates, "autoDownload" to p.autoDownload, "deleteAfter" to p.deleteAfter,
            "userAgent" to p.userAgent, "scheduleDaily" to p.scheduleDaily, "template" to p.template))

        /** Reads a project; unknown or out-of-range values fall back to safe defaults. Null when it is not a project. */
        fun fromJson(text: String): GrabberProject? {
            val m = try { Json.parseObject(text) } catch (_: Json.ParseException) { return null }
            val name = m.str("name") ?: return null
            val d = GrabberProject(name, emptyList())
            fun <T> en(key: String, def: T, parse: (String) -> T): T = try { m.str(key)?.let(parse) ?: def } catch (_: Exception) { def }
            return GrabberProject(
                name.take(120), m.strings("startUrls").filter { it.startsWith("http://", true) || it.startsWith("https://", true) }.take(50), (m.int("depth") ?: d.depth).coerceIn(-1, 50),
                en("hostScope", d.hostScope) { HostScope.valueOf(it) }, m.strings("allowedDomains"), m.strings("excludedDomains"), m.bool("noParent") ?: d.noParent, m.strings("includeDirs"), m.strings("excludeDirs"),
                m.strings("pageInclude"), m.strings("pageExclude"), m.strings("acceptExtensions").map { it.lowercase().trimStart('.') }.toSet(), m.strings("rejectExtensions").map { it.lowercase().trimStart('.') }.toSet(),
                m.str("acceptRegex"), m.str("rejectRegex"), m.long("minBytes"), m.long("maxBytes"), if (m.containsKey("logoutPatterns")) m.strings("logoutPatterns") else DEFAULT_LOGOUT,
                m.bool("obeyRobots") ?: true, (m.long("waitMillis") ?: d.waitMillis).coerceIn(0, 600_000), m.bool("randomWait") ?: d.randomWait, (m.int("maxPages") ?: d.maxPages).coerceIn(1, 1_000_000),
                (m.int("maxFiles") ?: d.maxFiles).coerceIn(1, 5_000_000), (m.long("maxTotalBytes") ?: 0).coerceAtLeast(0), (m.int("concurrency") ?: d.concurrency).coerceIn(1, MAX_CONCURRENCY),
                (m.int("retryLimit") ?: d.retryLimit).coerceIn(0, 10), en("layout", d.layout) { SaveLayout.valueOf(it) }, en("existing", d.existing) { ExistingFilePolicy.valueOf(it) }, m.bool("convertLinks") ?: false, m.bool("pageRequisites") ?: false,
                m.bool("spiderOnly") ?: false, m.bool("hideDuplicates") ?: true, m.bool("autoDownload") ?: false, m.bool("deleteAfter") ?: false, m.str("userAgent"),
                m.str("scheduleDaily")?.takeIf { Regex("^\\d{1,2}:\\d{2}$").matches(it) } ?: "", m.str("template") ?: "")
        }
    }
}

/** Ready-made projects (B-0433 templates, R-0002 mirror preset). */
object GrabberTemplates {
    val IMAGES = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "avif", "tif", "tiff")
    val VIDEO = setOf("mp4", "mkv", "webm", "avi", "mov", "flv", "wmv", "m4v", "3gp", "ts", "mpg", "mpeg")
    val AUDIO = setOf("mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma")
    val DOCUMENTS = setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp", "epub", "txt", "rtf", "csv")
    val ARCHIVES = setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz", "iso", "apk", "exe", "msi", "dmg", "deb")

    val ids = listOf("images", "video", "audio", "documents", "archives", "all-files", "mirror", "single-page", "check-links")

    fun create(id: String, name: String, startUrl: String): GrabberProject? {
        val base = GrabberProject(name, listOf(startUrl), template = id)
        return when (id) {
            "images" -> base.copy(depth = 1, acceptExtensions = IMAGES, minBytes = 10 * 1024, layout = SaveLayout.SINGLE_FOLDER)
            "video" -> base.copy(depth = 2, acceptExtensions = VIDEO, layout = SaveLayout.SINGLE_FOLDER)
            "audio" -> base.copy(depth = 2, acceptExtensions = AUDIO, layout = SaveLayout.SINGLE_FOLDER)
            "documents" -> base.copy(depth = 2, acceptExtensions = DOCUMENTS, layout = SaveLayout.BY_CATEGORY)
            "archives" -> base.copy(depth = 2, acceptExtensions = ARCHIVES, layout = SaveLayout.BY_CATEGORY)
            "all-files" -> base.copy(depth = 2)
            "mirror" -> base.copy(depth = -1, noParent = true, convertLinks = true, pageRequisites = true, existing = ExistingFilePolicy.NEWER_ONLY, layout = SaveLayout.KEEP_STRUCTURE)
            "single-page" -> base.copy(depth = 0, convertLinks = true, pageRequisites = true)
            "check-links" -> base.copy(depth = 1, spiderOnly = true)
            else -> null
        }
    }

    fun categoryOf(extension: String): String = when (extension.lowercase()) {
        in IMAGES -> "Images"; in VIDEO -> "Video"; in AUDIO -> "Audio"; in DOCUMENTS -> "Documents"; in ARCHIVES -> "Programs and archives"; else -> "Other"
    }
}

/**
 * The four-step wizard (B-0432) with back navigation that keeps what was entered (B-0462):
 * 1 start page and name, 2 where to save, 3 how deep and which sites, 4 which files.
 */
class GrabberWizard(initial: GrabberProject = GrabberProject("", emptyList())) {
    var project: GrabberProject = initial
        private set
    var step: Int = 1
        private set

    fun update(change: (GrabberProject) -> GrabberProject) { project = change(project) }

    /** Problems that stop the current step from being left; keys are stable codes for the UI to translate. */
    fun problems(): List<String> = when (step) {
        1 -> buildList {
            if (project.name.isBlank()) add("name_missing")
            if (project.startUrls.isEmpty()) add("start_missing")
            if (project.startUrls.any { !(it.startsWith("http://", true) || it.startsWith("https://", true)) || com.powerfast.r3.common.Urls.host(it) == null }) add("start_invalid")
        }
        3 -> buildList {
            if (project.depth < -1) add("depth_invalid")
            if (project.hostScope == HostScope.SPAN_HOSTS && project.allowedDomains.isEmpty() && project.depth != 0) add("span_needs_domains")
        }
        4 -> buildList {
            if (project.acceptRegex != null && com.powerfast.r3.common.SafeRegex.compile(project.acceptRegex!!) == null) add("accept_regex_invalid")
            if (project.rejectRegex != null && com.powerfast.r3.common.SafeRegex.compile(project.rejectRegex!!) == null) add("reject_regex_invalid")
            if (project.minBytes != null && project.maxBytes != null && project.minBytes!! > project.maxBytes!!) add("size_range_invalid")
        }
        else -> emptyList()
    }

    fun next(): Boolean { if (step >= 4 || problems().isNotEmpty()) return false; step++; return true }
    fun back(): Boolean { if (step <= 1) return false; step--; return true }
    val canFinish: Boolean get() = step == 4 && problems().isEmpty()
}
