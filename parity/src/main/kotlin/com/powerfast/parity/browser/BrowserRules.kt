package com.powerfast.parity.browser

import com.powerfast.parity.capture.CaptureRules
import com.powerfast.parity.capture.Hosts
import com.powerfast.parity.listing.Grouping
import com.powerfast.parity.listing.TimeBucket

/** Tab list operations (B-0172, B-0173, B-0174, B-0175, B-0176, B-0185): pure list logic over tab ids. */
data class TabInfo(val id: String, val url: String, val title: String, val incognito: Boolean = false, val frozen: Boolean = false)

class TabList(val tabs: List<TabInfo>, val closed: List<TabInfo> = emptyList(), private val closedMax: Int = 25) {
    fun reorder(from: Int, to: Int): TabList {
        if (from !in tabs.indices || to !in tabs.indices || from == to) return this
        val l = tabs.toMutableList(); l.add(to, l.removeAt(from)); return TabList(l, closed, closedMax)
    }

    /** A clone opens right after its source and is never frozen. */
    fun clone(id: String, newId: String): TabList {
        val i = tabs.indexOfFirst { it.id == id }; if (i < 0) return this
        val l = tabs.toMutableList(); l.add(i + 1, tabs[i].copy(id = newId, frozen = false)); return TabList(l, closed, closedMax)
    }

    /** Frozen tabs are not closed by "close all" or "close selected"; private tabs are never remembered for undo. */
    fun close(ids: Set<String>, force: Boolean = false): TabList {
        val gone = tabs.filter { it.id in ids && (force || !it.frozen) }
        return TabList(tabs - gone.toSet(), (gone.filter { !it.incognito && it.url.isNotEmpty() && it.url != "about:blank" }.reversed() + closed).take(closedMax), closedMax)
    }

    fun closeAll(): TabList = close(tabs.map { it.id }.toSet())

    /** Undo close: the most recently closed tab comes back at the end. */
    fun reopen(newId: String): Pair<TabList, TabInfo?> {
        val t = closed.firstOrNull() ?: return this to null
        val restored = t.copy(id = newId)
        return TabList(tabs + restored, closed.drop(1), closedMax) to restored
    }

    fun setFrozen(id: String, frozen: Boolean): TabList = TabList(tabs.map { if (it.id == id) it.copy(frozen = frozen) else it }, closed, closedMax)

    /** Range select: every tab between the anchor and the tapped one, inclusive. */
    fun range(anchorId: String, toId: String): Set<String> {
        val a = tabs.indexOfFirst { it.id == anchorId }; val b = tabs.indexOfFirst { it.id == toId }
        if (a < 0 || b < 0) return emptySet()
        return tabs.subList(minOf(a, b), maxOf(a, b) + 1).map { it.id }.toSet()
    }

    /** "Bookmark all tabs": normal tabs with a web address, without duplicates. */
    fun bookmarkable(): List<TabInfo> = tabs.filter { !it.incognito && (it.url.startsWith("http://") || it.url.startsWith("https://")) }.distinctBy { it.url }
}

/** Paste-and-go (B-0179): a pasted link is opened, other text is searched. Only the first line is used. */
object PasteAndGo {
    sealed interface Target { data class Url(val url: String) : Target; data class Search(val query: String) : Target }
    fun target(clip: String?): Target? {
        val s = clip?.lineSequence()?.map { it.trim() }?.firstOrNull { it.isNotEmpty() }?.take(2000) ?: return null
        val lower = s.lowercase()
        if (lower.startsWith("http://") || lower.startsWith("https://")) return Target.Url(s)
        if (lower.startsWith("javascript:") || lower.startsWith("file:") || lower.startsWith("content:") || lower.startsWith("data:")) return Target.Search(s)
        if (!s.contains(' ') && Regex("""^[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)+(:\d+)?(/\S*)?$""").matches(s)) return Target.Url("https://$s")
        return Target.Search(s)
    }
}

/** Privacy request headers (B-0214, B-0215): Do Not Track / Global Privacy Control and Save-Data. */
data class PrivacyHeaders(val doNotTrack: Boolean = false, val saveData: Boolean = false) {
    fun headers(): Map<String, String> = buildMap { if (doNotTrack) { put("DNT", "1"); put("Sec-GPC", "1") }; if (saveData) put("Save-Data", "on") }
}

/** Captured-media list filters (B-0199, B-0200, B-0201, B-0202, B-0203, S-0072, S-0073). */
data class CapturedView(
    val url: String, val name: String, val kind: String, val mimeType: String?, val sizeBytes: Long?, val durationSeconds: Long?,
    val height: Int?, val language: String?, val pageTitle: String, val capturedAtMillis: Long, val hasAudio: Boolean? = null, val experimental: Boolean = false,
)

data class CapturedFilter(
    val kinds: Set<String> = emptySet(), val minBytes: Long? = null, val maxBytes: Long? = null, val minDurationSeconds: Long? = null,
    val minHeight: Int? = null, val languages: Set<String> = emptySet(), val nameRegex: String = "", val hideExperimental: Boolean = false, val hideNoAudio: Boolean = false,
) {
    private val rx = CaptureRules.compile(nameRegex)
    val regexInvalid: Boolean get() = nameRegex.isNotBlank() && rx == null

    /** Unknown size / duration / height never hides an item: the filter only removes what is known not to fit. */
    fun accepts(c: CapturedView): Boolean {
        if (kinds.isNotEmpty() && c.kind !in kinds) return false
        if (c.sizeBytes != null) { if (minBytes != null && c.sizeBytes < minBytes) return false; if (maxBytes != null && c.sizeBytes > maxBytes) return false }
        if (minDurationSeconds != null && c.durationSeconds != null && c.durationSeconds < minDurationSeconds) return false
        if (minHeight != null && c.height != null && c.height < minHeight) return false
        if (languages.isNotEmpty() && c.language != null && c.language.lowercase().substringBefore('-') !in languages) return false
        if (rx != null && !rx.containsMatchIn(c.name) && !rx.containsMatchIn(c.pageTitle)) return false
        if (hideExperimental && c.experimental) return false
        if (hideNoAudio && c.hasAudio == false) return false
        return true
    }

    fun apply(list: List<CapturedView>): List<CapturedView> = list.filter(::accepts)
}

object CapturedList {
    fun groupByTime(list: List<CapturedView>, nowMillis: Long, zone: java.time.ZoneId): List<Pair<TimeBucket, List<CapturedView>>> =
        list.sortedByDescending { it.capturedAtMillis }.groupBy { Grouping.bucket(it.capturedAtMillis, nowMillis, zone) }.toList().sortedBy { it.first.ordinal }

    enum class AutoClear { NEVER, ON_PAGE_CHANGE, ON_TAB_CLOSE, AFTER_1_HOUR, AFTER_1_DAY, ON_EXIT }

    /** Items to keep under the auto-clear policy. [event] is what just happened: "page", "tab", "exit" or "tick". */
    fun retain(list: List<CapturedView>, policy: AutoClear, event: String, nowMillis: Long): List<CapturedView> = when (policy) {
        AutoClear.NEVER -> list
        AutoClear.ON_PAGE_CHANGE -> if (event == "page" || event == "tab" || event == "exit") emptyList() else list
        AutoClear.ON_TAB_CLOSE -> if (event == "tab" || event == "exit") emptyList() else list
        AutoClear.ON_EXIT -> if (event == "exit") emptyList() else list
        AutoClear.AFTER_1_HOUR -> list.filter { nowMillis - it.capturedAtMillis < 3_600_000L }
        AutoClear.AFTER_1_DAY -> list.filter { nowMillis - it.capturedAtMillis < 86_400_000L }
    }

    /** Text for "share links" of several captured items. */
    fun shareText(items: List<CapturedView>): String = items.joinToString("\n") { it.url }
}

/** Custom sniffer types (B-0204): extra extensions and MIME prefixes the user wants captured. */
class CustomSnifferTypes(extensions: Collection<String> = emptyList(), mimePrefixes: Collection<String> = emptyList()) {
    val extensions = extensions.map { it.trim().trimStart('.').lowercase() }.filter { it.matches(Regex("[a-z0-9]{1,8}")) }.toSet()
    val mimePrefixes = mimePrefixes.map { it.trim().lowercase() }.filter { it.matches(Regex("[a-z0-9.+-]+/[a-z0-9.+*-]*")) }.map { it.removeSuffix("*") }.toSet()
    fun matches(url: String, mime: String?): Boolean = (CaptureRules.extensionOf(url)?.let { it in extensions } ?: false) || (mime?.lowercase()?.let { m -> mimePrefixes.any { m.startsWith(it) } } ?: false)
}

/**
 * Userscript manager rules (B-0231, B-0232): reads the ==UserScript== header and decides where a script runs.
 * Scripts are the user's own additions and run only on pages they match; @grant values are shown as permissions
 * and nothing beyond page JavaScript is ever granted.
 */
data class UserScript(val name: String, val version: String, val description: String, val matches: List<String>, val excludes: List<String>, val grants: List<String>, val runAt: String, val updateUrl: String?, val source: String, val enabled: Boolean = true) {
    fun runsOn(url: String): Boolean = enabled && matches.any { UserScripts.matchPattern(it, url) } && excludes.none { UserScripts.matchPattern(it, url) }
}

object UserScripts {
    const val MAX_BYTES = 512 * 1024

    fun parse(source: String): UserScript? {
        if (source.toByteArray().size > MAX_BYTES) return null
        val header = Regex("""//\s*==UserScript==(.*?)//\s*==/UserScript==""", RegexOption.DOT_MATCHES_ALL).find(source)?.groupValues?.get(1) ?: return null
        val meta = Regex("""//\s*@([A-Za-z:-]+)[ \t]+(.+)""").findAll(header).map { it.groupValues[1].lowercase() to it.groupValues[2].trim() }.toList()
        fun one(k: String) = meta.firstOrNull { it.first == k }?.second
        fun many(vararg k: String) = meta.filter { it.first in k }.map { it.second }
        val name = one("name") ?: return null
        val matches = many("match", "include")
        if (matches.isEmpty()) return null
        return UserScript(name.take(100), one("version") ?: "", (one("description") ?: "").take(300), matches, many("exclude", "exclude-match"), many("grant").filter { it != "none" },
            one("run-at") ?: "document-end", (one("updateurl") ?: one("downloadurl"))?.takeIf { it.startsWith("https://") }, source)
    }

    /** Match patterns in the userscript syntax (scheme, host with a leading wildcard, path with wildcards), all-urls, or a glob. Only http(s) pages. */
    fun matchPattern(pattern: String, url: String): Boolean {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return false
        val p = pattern.trim()
        if (p == "<all_urls>" || p == "*") return true
        val m = Regex("""^(\*|https?)://([^/]+)(/.*)?$""").find(p)
        if (m != null) {
            val (scheme, host, path0) = m.destructured
            if (scheme != "*" && !url.startsWith("$scheme://")) return false
            val h = Hosts.of(url) ?: return false
            val hostOk = host == "*" || (if (host.startsWith("*.")) h == host.drop(2) || h.endsWith(host.drop(1)) else glob(host, h))
            if (!hostOk) return false
            val urlPath = url.substringAfter("://").let { if (it.contains('/')) "/" + it.substringAfter('/') else "/" }
            return glob(path0.ifEmpty { "/*" }, urlPath)
        }
        return glob(p, url)
    }

    private fun glob(pattern: String, text: String): Boolean = Regex(pattern.split('*').joinToString(".*") { Regex.escape(it) }).matches(text)

    /** True when [remote] is a newer version ("1.10" > "1.9"). */
    fun isNewer(remote: String, local: String): Boolean {
        val a = remote.split('.', '-').map { it.toIntOrNull() ?: 0 }; val b = local.split('.', '-').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(a.size, b.size)) { val x = a.getOrElse(i) { 0 }; val y = b.getOrElse(i) { 0 }; if (x != y) return x > y }
        return false
    }
}

/** Bookmarklets (B-0189): a bookmark whose address is javascript:… runs only when the user taps it, on the open page. */
object Bookmarklets {
    fun isBookmarklet(url: String): Boolean = url.trim().startsWith("javascript:", ignoreCase = true)
    /** The script to evaluate, percent-decoded; null if empty or too large. */
    fun script(url: String): String? {
        if (!isBookmarklet(url)) return null
        val raw = url.trim().substring("javascript:".length)
        val s = runCatching { java.net.URLDecoder.decode(raw.replace("+", "%2B"), "UTF-8") }.getOrDefault(raw).trim()
        return s.takeIf { it.isNotEmpty() && it.length <= 100_000 }
    }
}

/**
 * Per-site certificate exceptions (S-0102, C-0392): the user may accept one certificate for one host, identified by
 * its SHA-256 fingerprint. A different certificate on the same host is refused again. TLS checks are never
 * switched off globally, and downloads by the engine never use these exceptions.
 */
class CertExceptions(entries: Map<String, Entry> = emptyMap()) {
    data class Entry(val sha256: String, val acceptedAtMillis: Long, val reason: String)
    val entries: Map<String, Entry> = entries.mapKeys { it.key.lowercase() }

    fun isAccepted(host: String, sha256: String): Boolean = entries[host.lowercase()]?.sha256.equals(normalize(sha256), ignoreCase = true) && normalize(sha256).length == 64
    fun accept(host: String, sha256: String, nowMillis: Long, reason: String): CertExceptions =
        if (normalize(sha256).length != 64 || host.isBlank()) this else CertExceptions(entries + (host.lowercase() to Entry(normalize(sha256), nowMillis, reason.take(60))))
    fun remove(host: String): CertExceptions = CertExceptions(entries - host.lowercase())
    fun encode(): String = entries.entries.joinToString("\n") { "${it.key}\t${it.value.sha256}\t${it.value.acceptedAtMillis}\t${it.value.reason}" }

    companion object {
        fun normalize(fp: String): String = fp.filter { it.isLetterOrDigit() }.lowercase()
        fun fingerprint(derCertificate: ByteArray): String = java.security.MessageDigest.getInstance("SHA-256").digest(derCertificate).joinToString("") { "%02x".format(it) }
        fun pretty(fp: String): String = normalize(fp).uppercase().chunked(2).joinToString(":")
        fun decode(text: String?): CertExceptions = CertExceptions(text?.lines()?.mapNotNull { l ->
            val p = l.split('\t'); if (p.size < 3 || p[1].length != 64) null else p[0] to Entry(p[1], p[2].toLongOrNull() ?: 0, p.getOrElse(3) { "" })
        }?.toMap() ?: emptyMap())
    }
}

/** Reader mode / text extraction (B-0248, B-0480): keeps the main text of a page as plain paragraphs. */
object Reader {
    data class Article(val title: String, val paragraphs: List<String>) { val text: String get() = (listOf(title) + paragraphs).filter { it.isNotBlank() }.joinToString("\n\n") }

    fun extract(html: String): Article {
        var s = html
        for (t in listOf("script", "style", "noscript", "nav", "header", "footer", "aside", "form", "svg", "iframe", "button", "select"))
            s = s.replace(Regex("<$t\\b.*?</$t\\s*>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
        s = s.replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), " ")
        val title = Regex("<h1[^>]*>(.*?)</h1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(s)?.groupValues?.get(1)?.let(::plain)
            ?: Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(html)?.groupValues?.get(1)?.let(::plain) ?: ""
        val scope = Regex("<(article|main)\\b[^>]*>(.*?)</\\1\\s*>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).findAll(s).maxByOrNull { it.value.length }?.groupValues?.get(2) ?: s
        val blocks = Regex("<(p|h2|h3|h4|li|blockquote|pre)\\b[^>]*>(.*?)</\\1\\s*>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).findAll(scope)
            .map { plain(it.groupValues[2]) }.filter { it.length >= 2 }.toList()
        val paragraphs = if (blocks.sumOf { it.length } >= 200) blocks else plain(scope.replace(Regex("<(br|/p|/div|/h\\d)\\s*/?>", RegexOption.IGNORE_CASE), "\n")).let { listOf(it) }.filter { it.isNotBlank() }
        return Article(title, paragraphs.distinct())
    }

    private fun plain(s: String): String = s.replace(Regex("<[^>]*>"), " ").replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
        .replace(Regex("[ \\t\\x0B\\f\\r]+"), " ").replace(Regex(" ?\\n ?"), "\n").replace(Regex("\\n{3,}"), "\n\n").trim()

    /** Splits text into chunks for text-to-speech (B-0249): sentence boundaries, at most [max] characters. */
    fun speechChunks(text: String, max: Int = 3500): List<String> {
        val out = ArrayList<String>(); val cur = StringBuilder()
        for (sentence in text.split(Regex("(?<=[.!?؟。\\n])\\s+"))) {
            var s = sentence.trim(); if (s.isEmpty()) continue
            while (s.length > max) { if (cur.isNotEmpty()) { out += cur.toString(); cur.clear() }; out += s.take(max); s = s.drop(max) }
            if (cur.length + s.length + 1 > max && cur.isNotEmpty()) { out += cur.toString(); cur.clear() }
            if (cur.isNotEmpty()) cur.append(' '); cur.append(s)
        }
        if (cur.isNotEmpty()) out += cur.toString()
        return out
    }
}

/** External-app confirmation (B-0219): which links leave the browser and need a question first. */
object ExternalLinks {
    enum class Decision { OPEN_IN_BROWSER, ASK, HANDLE_INTERNALLY, BLOCK }
    private val internal = setOf("magnet")
    private val blocked = setOf("javascript", "file", "content", "data", "vbscript")
    fun decide(url: String, incognito: Boolean): Decision {
        val scheme = url.substringBefore(':', "").lowercase()
        return when {
            scheme == "http" || scheme == "https" || scheme == "about" || scheme == "blob" -> Decision.OPEN_IN_BROWSER
            scheme in internal -> Decision.HANDLE_INTERNALLY
            scheme in blocked || scheme.isEmpty() -> Decision.BLOCK
            // intent:, market:, tel:, mailto:, app schemes: always ask; in a private tab the question says the other app will see the link.
            else -> Decision.ASK
        }
    }
}

/** QR content (B-0153): what a scanned code holds, decided locally. */
object QrContent {
    sealed interface Result { data class Links(val urls: List<String>) : Result; data class Text(val text: String) : Result; data object Empty : Result }
    fun parse(raw: String?): Result {
        val s = raw?.trim() ?: return Result.Empty
        if (s.isEmpty()) return Result.Empty
        if (s.startsWith("powerfast://", true)) com.powerfast.parity.capture.Query.parse(s)["url"]?.let { if (com.powerfast.parity.capture.UrlValidation.check(it) == null) return Result.Links(listOf(it)) }
        val links = com.powerfast.parity.capture.LinkExtractor.all(s, 100).map { it.url }
        return if (links.isNotEmpty()) Result.Links(links) else Result.Text(s.take(2000))
    }
}
