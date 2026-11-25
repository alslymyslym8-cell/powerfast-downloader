package com.powerfast.parity.capture

/** Sites where the app never offers to capture (S-0075). One host pattern per line. */
class SiteOptOut(patterns: Collection<String>) {
    val patterns: List<String> = patterns.map { it.trim().lowercase() }.filter { it.isNotEmpty() && !it.startsWith("#") }.distinct()
    fun isOptedOut(url: String): Boolean { val h = Hosts.of(url) ?: return false; return patterns.any { Hosts.matches(it, h) } }
    fun plus(host: String): SiteOptOut = SiteOptOut(patterns + host)
    fun minus(host: String): SiteOptOut = SiteOptOut(patterns - host.trim().lowercase())
    fun encode(): String = patterns.joinToString("\n")
    companion object { fun decode(text: String) = SiteOptOut(text.lines()) }
}

/** File types captured automatically (B-0026) plus user regex rules with a tester (S-0067). */
data class CaptureRule(val name: String, val regex: String, val enabled: Boolean = true)

class CaptureRules(extensions: Collection<String>, val rules: List<CaptureRule> = emptyList(), val blockPageOnly: Boolean = true) {
    val extensions: Set<String> = extensions.map { it.trim().trimStart('.').lowercase() }.filter { it.isNotEmpty() }.toSet()
    private val compiled: List<Pair<CaptureRule, Regex>> = rules.filter { it.enabled }.mapNotNull { r -> compile(r.regex)?.let { r to it } }

    enum class Decision { CAPTURE_BY_TYPE, CAPTURE_BY_RULE, PAGE_ONLY, IGNORE }
    data class Result(val decision: Decision, val rule: String? = null)

    fun decide(url: String, mimeType: String? = null): Result {
        compiled.firstOrNull { it.second.containsMatchIn(url) }?.let { return Result(Decision.CAPTURE_BY_RULE, it.first.name) }
        val ext = extensionOf(url)
        if (ext != null && ext in extensions) return Result(Decision.CAPTURE_BY_TYPE)
        val mime = mimeType?.substringBefore(';')?.trim()?.lowercase()
        // B-0024: a plain web page is not a download.
        if (mime == "text/html" || mime == "application/xhtml+xml" || (mime == null && (ext == null || ext in pageExtensions)))
            return Result(if (blockPageOnly) Decision.PAGE_ONLY else Decision.IGNORE)
        if (mime != null && (mime.startsWith("video/") || mime.startsWith("audio/") || mime == "application/octet-stream" || mime == "application/zip"))
            return Result(Decision.CAPTURE_BY_TYPE)
        return Result(Decision.IGNORE)
    }

    companion object {
        val defaultExtensions = listOf("zip", "rar", "7z", "tar", "gz", "tgz", "xz", "bz2", "iso", "img", "apk", "apks", "xapk", "exe", "msi", "dmg", "deb", "rpm",
            "pdf", "epub", "mobi", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "mp4", "mkv", "webm", "avi", "mov", "flv", "ts", "m4v", "3gp",
            "mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma", "torrent", "bin")
        private val pageExtensions = setOf("html", "htm", "php", "asp", "aspx", "jsp", "xhtml")

        fun extensionOf(url: String): String? {
            val path = url.substringBefore('#').substringBefore('?').substringAfter("://").substringAfter('/', "")
            val last = path.substringAfterLast('/')
            val ext = last.substringAfterLast('.', "").lowercase()
            return ext.takeIf { it.isNotEmpty() && it.length <= 8 && it.all { c -> c.isLetterOrDigit() } && last.contains('.') }
        }

        /** Catastrophic patterns are cut by length; a broken pattern is reported, never thrown. */
        fun compile(pattern: String): Regex? = if (pattern.isBlank() || pattern.length > 500) null else runCatching { Regex(pattern, RegexOption.IGNORE_CASE) }.getOrNull()
    }
}

/** Regex tester (S-0067): what a pattern matches in sample links, or why it is invalid. */
object RegexTester {
    data class Line(val text: String, val matched: Boolean, val match: String?, val groups: List<String>)
    data class Outcome(val error: String?, val lines: List<Line>) { val matchedCount: Int get() = lines.count { it.matched } }

    fun test(pattern: String, samples: List<String>): Outcome {
        if (pattern.isBlank()) return Outcome("empty", emptyList())
        if (pattern.length > 500) return Outcome("too long", emptyList())
        val rx = try { Regex(pattern, RegexOption.IGNORE_CASE) } catch (e: Exception) { return Outcome(e.message?.lineSequence()?.firstOrNull() ?: "invalid", emptyList()) }
        return Outcome(null, samples.filter { it.isNotBlank() }.take(200).map { s ->
            val m = rx.find(s)
            Line(s, m != null, m?.value, m?.groupValues?.drop(1) ?: emptyList())
        })
    }
}

/** Copy templates for captured items (S-0068) and the argument template for an external downloader (S-0069). */
object Templates {
    data class Item(val url: String, val name: String = "", val referer: String = "", val userAgent: String = "", val cookies: String = "", val title: String = "", val sizeBytes: Long? = null)

    val builtIn: Map<String, String> = linkedMapOf(
        "link" to "{url}",
        "name-link" to "{name}\t{url}",
        "markdown" to "[{title}]({url})",
        "html" to "<a href=\"{url}\">{name}</a>",
    )

    /** Placeholders: {url} {name} {title} {referer} {user_agent} {cookies} {host} {size}. Unknown ones stay as typed. */
    fun fill(template: String, item: Item, escape: (String) -> String = { it }): String {
        val values = mapOf(
            "url" to item.url, "name" to item.name, "title" to item.title.ifEmpty { item.name }, "referer" to item.referer,
            "user_agent" to item.userAgent, "cookies" to item.cookies, "host" to (Hosts.of(item.url) ?: ""), "size" to (item.sizeBytes?.toString() ?: ""),
        )
        return Regex("""\{([a-z_]+)\}""").replace(template) { m -> values[m.groupValues[1]]?.let(escape) ?: m.value }
    }

    fun fillAll(template: String, items: List<Item>): String = items.joinToString("\n") { fill(template, it) }

    /**
     * Arguments for another downloader app, one argument per template line, e.g. "--referer={referer}". Lines
     * whose placeholder value is empty are dropped. The result is passed as intent extras, never to a shell.
     */
    fun arguments(template: String, item: Item): List<String> = template.lines().map { it.trim() }.filter { it.isNotEmpty() }.mapNotNull { line ->
        val used = Regex("""\{([a-z_]+)\}""").findAll(line).map { it.groupValues[1] }.toList()
        val filled = fill(line, item)
        if (used.isNotEmpty() && used.all { fill("{$it}", item).isEmpty() }) null else filled
    }
}

/**
 * Share codes and short links in clipboard text (S-0009), recognised locally: nothing is sent anywhere until the
 * user confirms. Returns what was recognised so the UI can ask.
 */
object ShareCodes {
    enum class Kind { LINK, MAGNET, INFO_HASH, POWERFAST_LINK, ED2K }
    data class Hit(val kind: Kind, val text: String, val asLink: String?)

    private val infoHash = Regex("""(?<![0-9A-Za-z])([0-9a-fA-F]{40}|[A-Z2-7]{32})(?![0-9A-Za-z])""")
    private val ed2k = Regex("""ed2k://\|file\|[^|]+\|\d+\|[0-9a-fA-F]{32}\|[^\s]*""")
    private val own = Regex("""(?i)powerfast://add\?[^\s<>"']+""")

    fun recognise(text: CharSequence, limit: Int = 50): List<Hit> {
        val out = ArrayList<Hit>()
        for (m in own.findAll(text)) Query.parse(m.value)["url"]?.let { out += Hit(Kind.POWERFAST_LINK, m.value, it) }
        for (l in LinkExtractor.all(text, limit)) out += Hit(if (l.kind == LinkKind.MAGNET) Kind.MAGNET else Kind.LINK, l.url, l.url)
        for (m in ed2k.findAll(text)) out += Hit(Kind.ED2K, m.value, null)
        val covered = out.joinToString(" ") { it.text }
        for (m in infoHash.findAll(text)) {
            val h = m.value
            if (covered.contains(h, ignoreCase = true)) continue
            out += Hit(Kind.INFO_HASH, h, "magnet:?xt=urn:btih:" + h.lowercase())
        }
        return out.distinctBy { it.text }.take(limit)
    }
}

/** "Saved links for later" (B-0028): a small ordered list stored as text, newest first. */
class SavedLinks(entries: List<Entry> = emptyList(), private val max: Int = 500) {
    data class Entry(val url: String, val title: String, val savedAtMillis: Long)
    val entries: List<Entry> = entries.distinctBy { it.url }.take(max)

    fun add(url: String, title: String, nowMillis: Long): SavedLinks =
        if (UrlValidation.check(url) != null) this else SavedLinks(listOf(Entry(url, title.replace('\t', ' ').replace('\n', ' ').take(200), nowMillis)) + entries.filter { it.url != url }, max)
    fun remove(url: String): SavedLinks = SavedLinks(entries.filter { it.url != url }, max)
    fun encode(): String = entries.joinToString("\n") { "${it.savedAtMillis}\t${it.url}\t${it.title}" }

    companion object {
        fun decode(text: String): SavedLinks = SavedLinks(text.lines().mapNotNull { l ->
            val p = l.split('\t', limit = 3)
            val t = p.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
            val u = p.getOrNull(1)?.takeIf { UrlValidation.check(it) == null } ?: return@mapNotNull null
            Entry(u, p.getOrNull(2) ?: "", t)
        })
    }
}
