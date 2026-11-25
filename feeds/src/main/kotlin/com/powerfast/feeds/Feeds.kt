package com.powerfast.feeds

import com.powerfast.r3.common.Glob
import com.powerfast.r3.common.Html
import com.powerfast.r3.common.Json
import com.powerfast.r3.common.SafeRegex
import com.powerfast.r3.common.Urls
import com.powerfast.r3.common.bool
import com.powerfast.r3.common.int
import com.powerfast.r3.common.list
import com.powerfast.r3.common.long
import com.powerfast.r3.common.str
import com.powerfast.r3.common.strings
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.ByteArrayInputStream
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.xml.parsers.DocumentBuilderFactory

data class Enclosure(val url: String, val type: String = "", val length: Long = 0)

data class FeedItem(val id: String, val title: String, val link: String?, val publishedMillis: Long?, val enclosures: List<Enclosure>, val summary: String = "") {
    /** What to download for this item: enclosures first, else a link that is a magnet or looks like a file. */
    fun downloadUrls(): List<String> = enclosures.map { it.url }.ifEmpty { listOfNotNull(link?.takeIf { it.startsWith("magnet:", true) || Urls.extension(it) in FILE_EXT }) }

    companion object { private val FILE_EXT = setOf("torrent", "mp3", "m4a", "mp4", "mkv", "zip", "pdf", "epub", "ogg", "opus", "webm", "nzb") }
}

data class Feed(val title: String, val link: String?, val items: List<FeedItem>)

class FeedParseException(message: String) : Exception(message)

/** RSS 2.0, RSS 1.0 (RDF) and Atom reader (A-0217, A-0398, B-0677). DTDs and entities are refused (no XXE, no entity bombs). */
object FeedParser {
    const val MAX_BYTES = 8 shl 20
    const val MAX_ITEMS = 5000

    fun parse(bytes: ByteArray, feedUrl: String = ""): Feed {
        if (bytes.size > MAX_BYTES) throw FeedParseException("feed larger than ${MAX_BYTES / (1 shl 20)} MiB")
        val head = String(bytes, 0, minOf(bytes.size, 4096), Charsets.ISO_8859_1)
        val all = if (bytes.size <= 4096) head else String(bytes, Charsets.ISO_8859_1)
        if (all.contains("<!DOCTYPE", true) || all.contains("<!ENTITY", true)) throw FeedParseException("feeds with a DOCTYPE or entities are not read")
        val doc = try {
            val f = DocumentBuilderFactory.newInstance()
            f.isNamespaceAware = false
            f.isExpandEntityReferences = false
            try { f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) } catch (_: Exception) { }
            try { f.setFeature("http://xml.org/sax/features/external-general-entities", false) } catch (_: Exception) { }
            try { f.setFeature("http://xml.org/sax/features/external-parameter-entities", false) } catch (_: Exception) { }
            try { f.isXIncludeAware = false } catch (_: Exception) { }
            val b = f.newDocumentBuilder()
            b.setErrorHandler(null)
            b.setEntityResolver { _, _ -> org.xml.sax.InputSource(java.io.StringReader("")) }
            b.parse(ByteArrayInputStream(bytes))
        } catch (e: Exception) { throw FeedParseException("not a readable feed") }
        val root = doc.documentElement ?: throw FeedParseException("empty feed")
        return when (local(root.nodeName)) {
            "rss" -> rss(children(root, "channel").firstOrNull() ?: throw FeedParseException("no channel"), feedUrl, null)
            "RDF", "rdf" -> rss(children(root, "channel").firstOrNull() ?: root, feedUrl, root)
            "feed" -> atom(root, feedUrl)
            else -> throw FeedParseException("not an RSS or Atom feed")
        }
    }

    private fun local(name: String): String = name.substringAfter(':')

    private fun children(e: Element, name: String, exact: Boolean = false): List<Element> {
        val out = ArrayList<Element>()
        var n: Node? = e.firstChild
        while (n != null) { if (n is Element && (if (exact) n.nodeName == name else (n.nodeName == name || (!name.contains(':') && !n.nodeName.contains(':') && n.nodeName == name)))) out += n; n = n.nextSibling }
        return out
    }

    private fun text(e: Element, name: String): String? = children(e, name).firstOrNull()?.textContent?.trim()?.takeIf { it.isNotEmpty() }
    private fun resolve(base: String, ref: String?): String? {
        val r = ref?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        if (r.startsWith("magnet:", true)) return r
        val u = if (base.isEmpty()) r.takeIf { Urls.scheme(it) != null } else Html.resolve(base, r)
        return u?.takeIf { Urls.scheme(it) in setOf("http", "https", "ftp", "ftps") }
    }

    fun parseDate(s: String?): Long? {
        val t = s?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        try { return ZonedDateTime.parse(t.replace(Regex("\\s+"), " ").replace(" UT", " GMT").replace(Regex(" (EST|EDT|CST|CDT|MST|MDT|PST|PDT)$")) { m -> mapOf("EST" to " -0500", "EDT" to " -0400", "CST" to " -0600", "CDT" to " -0500", "MST" to " -0700", "MDT" to " -0600", "PST" to " -0800", "PDT" to " -0700")[m.groupValues[1]]!! }, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli() } catch (_: Exception) { }
        try { return java.time.OffsetDateTime.parse(t).toInstant().toEpochMilli() } catch (_: Exception) { }
        try { return java.time.LocalDate.parse(t.take(10)).atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli() } catch (_: Exception) { }
        return null
    }

    private fun rss(channel: Element, feedUrl: String, rdfRoot: Element?): Feed {
        val items = (children(channel, "item") + (rdfRoot?.let { children(it, "item") } ?: emptyList())).take(MAX_ITEMS).map { it ->
            val link = resolve(feedUrl, text(it, "link"))
            val enc = ArrayList<Enclosure>()
            for (e in children(it, "enclosure")) resolve(feedUrl, e.getAttribute("url"))?.let { u -> enc += Enclosure(u, e.getAttribute("type"), e.getAttribute("length").toLongOrNull() ?: 0) }
            for (e in children(it, "media:content", exact = true) + children(it, "media:group", exact = true).flatMap { g -> children(g, "media:content", exact = true) })
                resolve(feedUrl, e.getAttribute("url"))?.let { u -> if (enc.none { x -> x.url == u }) enc += Enclosure(u, e.getAttribute("type"), e.getAttribute("fileSize").toLongOrNull() ?: 0) }
            text(it, "torrent:magnetURI")?.let { m -> if (m.startsWith("magnet:", true) && enc.none { x -> x.url == m }) enc += Enclosure(m, "application/x-bittorrent") }
            val title = text(it, "title") ?: ""
            val guid = text(it, "guid") ?: it.getAttribute("rdf:about").takeIf { a -> a.isNotEmpty() } ?: link ?: enc.firstOrNull()?.url ?: title
            FeedItem(guid, Html.text(title), link, parseDate(text(it, "pubDate") ?: text(it, "dc:date")), enc, Html.text(text(it, "description") ?: "").take(500))
        }
        return Feed(Html.text(text(channel, "title") ?: ""), resolve(feedUrl, text(channel, "link")), items.filter { it.id.isNotEmpty() })
    }

    private fun atom(root: Element, feedUrl: String): Feed {
        fun link(e: Element, rel: String): List<Element> = children(e, "link").filter { (it.getAttribute("rel").ifEmpty { "alternate" }) == rel }
        val items = children(root, "entry").take(MAX_ITEMS).map { it ->
            val alt = link(it, "alternate").firstOrNull()?.let { l -> resolve(feedUrl, l.getAttribute("href")) }
            val enc = link(it, "enclosure").mapNotNull { l -> resolve(feedUrl, l.getAttribute("href"))?.let { u -> Enclosure(u, l.getAttribute("type"), l.getAttribute("length").toLongOrNull() ?: 0) } }
            val title = text(it, "title") ?: ""
            FeedItem(text(it, "id") ?: alt ?: title, Html.text(title), alt, parseDate(text(it, "published") ?: text(it, "updated")), enc, Html.text(text(it, "summary") ?: "").take(500))
        }
        return Feed(Html.text(text(root, "title") ?: ""), link(root, "alternate").firstOrNull()?.let { resolve(feedUrl, it.getAttribute("href")) }, items.filter { it.id.isNotEmpty() })
    }
}

/** A subscribed feed (FLD-0072 per-feed folder, S-0060 per-feed refresh interval, FLD-0075 old-item removal). */
data class Subscription(
    val url: String,
    val title: String = "",
    val folder: String = "",
    val refreshMinutes: Int = 60,
    val enabled: Boolean = true,
    /** Queue every new enclosure without a rule (podcasts, B-0677). */
    val downloadAllNew: Boolean = false,
    val keepItems: Int = 500,
    val keepDays: Int = 90,
    val category: String = "",
) {
    fun isDue(lastCheckMillis: Long, nowMillis: Long): Boolean = enabled && nowMillis - lastCheckMillis >= refreshMinutes.coerceIn(5, 7 * 24 * 60) * 60_000L
}

data class Episode(val season: Int, val episode: Int) : Comparable<Episode> {
    override fun compareTo(other: Episode): Int = compareValuesBy(this, other, { it.season }, { it.episode })
    override fun toString(): String = "S%02dE%02d".format(season, episode)

    companion object {
        private val PATTERNS = listOf(Regex("(?i)\\bS(\\d{1,3})[ ._-]?E(\\d{1,4})\\b"), Regex("(?i)\\b(\\d{1,2})x(\\d{1,4})\\b"), Regex("(?i)\\bseason[ ._-]?(\\d{1,3})[ ._-]+episode[ ._-]?(\\d{1,4})\\b"))
        private val ABSOLUTE = Regex("(?i)(?:\\bep(?:isode)?[ ._-]?|[ ._-]-[ ._-]|#)(\\d{1,4})\\b")

        fun find(title: String): Episode? {
            for (p in PATTERNS) p.find(title)?.let { return Episode(it.groupValues[1].toInt(), it.groupValues[2].toInt()) }
            return ABSOLUTE.find(title)?.let { Episode(1, it.groupValues[1].toInt()) }
        }

        fun isRepackOrProper(title: String): Boolean = Regex("(?i)\\b(repack|proper|rerip|real)\\b").containsMatchIn(title)
    }
}

/**
 * Auto-download rule (A-0398). Text filters are words (all must appear), `|`-separated alternatives, wildcards
 * with `*`, or a regular expression when [useRegex]. [episodeFilter] uses the common form `1x01-10;2x05-;3x07`.
 * With [smartEpisodes] an episode is taken once; a later REPACK / PROPER of it is taken once more (S-0059).
 */
data class FeedRule(
    val name: String,
    val mustContain: String = "",
    val mustNotContain: String = "",
    val useRegex: Boolean = false,
    val episodeFilter: String = "",
    val smartEpisodes: Boolean = false,
    /** Feed URLs the rule applies to; empty = all feeds. */
    val feeds: List<String> = emptyList(),
    val folder: String = "",
    val category: String = "",
    val addPaused: Boolean = false,
    val enabled: Boolean = true,
    /** After a match the rule sleeps this many days (0 = no pause). */
    val ignoreDays: Int = 0,
    val minBytes: Long = 0,
    val maxBytes: Long = 0,
) {
    /** A copy to edit (S-0060 rule cloning). */
    fun clone(existingNames: Collection<String>): FeedRule {
        var i = 2
        var n = "$name (copy)"
        while (n in existingNames) n = "$name (copy ${i++})"
        return copy(name = n)
    }

    private fun textMatches(filter: String, title: String, whenEmpty: Boolean): Boolean {
        if (filter.isBlank()) return whenEmpty
        if (useRegex) return SafeRegex.compile(filter)?.let { SafeRegex.contains(it, title) } ?: false
        return filter.split('|').map { it.trim() }.filter { it.isNotEmpty() }.any { alt ->
            alt.split(Regex("\\s+")).all { word -> if (word.contains('*') || word.contains('?')) Glob.toRegex("*$word*").matches(title) else title.contains(word, ignoreCase = true) }
        }
    }

    fun episodeAllowed(ep: Episode?): Boolean {
        if (episodeFilter.isBlank()) return true
        if (ep == null) return false
        for (part in episodeFilter.split(';').map { it.trim() }.filter { it.isNotEmpty() }) {
            val m = Regex("^(\\d+)x(\\d+)?(-)?(\\d+)?$").find(part) ?: continue
            if (m.groupValues[1].toInt() != ep.season) continue
            val from = m.groupValues[2].toIntOrNull() ?: return true
            val open = m.groupValues[3] == "-"
            val to = m.groupValues[4].toIntOrNull()
            if (if (!open) ep.episode == from else if (to == null) ep.episode >= from else ep.episode in from..to) return true
        }
        return false
    }

    fun matches(item: FeedItem, feedUrl: String): Boolean {
        if (!enabled) return false
        if (feeds.isNotEmpty() && feedUrl !in feeds) return false
        if (!textMatches(mustContain, item.title, true)) return false
        if (textMatches(mustNotContain, item.title, false)) return false
        if (!episodeAllowed(Episode.find(item.title))) return false
        val size = item.enclosures.firstOrNull()?.length ?: 0
        if (size > 0 && ((minBytes > 0 && size < minBytes) || (maxBytes > 0 && size > maxBytes))) return false
        return true
    }
}

data class FeedMatch(val item: FeedItem, val url: String, val folder: String, val category: String, val addPaused: Boolean, val rule: String?)

/** What the watcher remembers between checks. Plain data; the app stores it. */
class FeedState {
    /** item id → first seen (ms), per feed URL. */
    val seen = HashMap<String, MutableMap<String, Long>>()
    /** "rule|S01E02" → 1 normal copy taken, 2 a repack was also taken. */
    val episodes = HashMap<String, Int>()
    val ruleLastMatch = HashMap<String, Long>()
    val lastCheck = HashMap<String, Long>()

    fun toJson(): String = Json.stringify(linkedMapOf("seen" to seen, "episodes" to episodes, "ruleLastMatch" to ruleLastMatch, "lastCheck" to lastCheck))

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromJson(text: String): FeedState {
            val s = FeedState()
            val m = try { Json.parseObject(text) } catch (_: Json.ParseException) { return s }
            (m["seen"] as? Map<String, Any?>)?.forEach { (feed, ids) -> s.seen[feed] = HashMap((ids as? Map<String, Any?>)?.mapNotNull { (k, v) -> (v as? Number)?.let { k to it.toLong() } }?.toMap() ?: emptyMap()) }
            (m["episodes"] as? Map<String, Any?>)?.forEach { (k, v) -> (v as? Number)?.let { s.episodes[k] = it.toInt() } }
            (m["ruleLastMatch"] as? Map<String, Any?>)?.forEach { (k, v) -> (v as? Number)?.let { s.ruleLastMatch[k] = it.toLong() } }
            (m["lastCheck"] as? Map<String, Any?>)?.forEach { (k, v) -> (v as? Number)?.let { s.lastCheck[k] = it.toLong() } }
            return s
        }
    }
}

object FeedWatcher {
    /**
     * Compares a freshly read feed with what was seen before and returns the downloads to queue.
     * The first read of a feed only records its items (nothing old is fetched) unless [queueOnFirstRead].
     */
    fun process(feed: Feed, sub: Subscription, rules: List<FeedRule>, state: FeedState, nowMillis: Long, queueOnFirstRead: Boolean = false): List<FeedMatch> {
        val firstRead = sub.url !in state.seen
        val seen = state.seen.getOrPut(sub.url) { HashMap() }
        val out = ArrayList<FeedMatch>()
        for (item in feed.items) {
            if (seen.containsKey(item.id)) continue
            seen[item.id] = nowMillis
            if (firstRead && !queueOnFirstRead) continue
            val url = item.downloadUrls().firstOrNull() ?: continue
            var matched: FeedRule? = null
            for (r in rules) {
                if (!r.matches(item, sub.url)) continue
                if (r.ignoreDays > 0 && nowMillis - (state.ruleLastMatch[r.name] ?: Long.MIN_VALUE / 2) < r.ignoreDays * 86_400_000L) continue
                if (r.smartEpisodes) {
                    val ep = Episode.find(item.title)
                    if (ep != null) {
                        val key = "${r.name}|$ep"
                        val level = state.episodes[key] ?: 0
                        val repack = Episode.isRepackOrProper(item.title)
                        if (level >= 2 || (level == 1 && !repack)) continue
                        state.episodes[key] = if (repack) 2 else 1
                    }
                }
                matched = r
                break
            }
            if (matched != null) {
                state.ruleLastMatch[matched.name] = nowMillis
                out += FeedMatch(item, url, matched.folder.ifEmpty { sub.folder }, matched.category.ifEmpty { sub.category }, matched.addPaused, matched.name)
            } else if (sub.downloadAllNew) {
                for (u in item.downloadUrls()) out += FeedMatch(item, u, sub.folder, sub.category, false, null)
            }
        }
        state.lastCheck[sub.url] = nowMillis
        prune(sub, state, feed, nowMillis)
        return out
    }

    /** Remove old feed items (FLD-0075): ids no longer in the feed are forgotten after [Subscription.keepDays] or beyond [Subscription.keepItems]. */
    fun prune(sub: Subscription, state: FeedState, feed: Feed, nowMillis: Long) {
        val seen = state.seen[sub.url] ?: return
        val current = feed.items.map { it.id }.toSet()
        seen.entries.removeIf { it.key !in current && nowMillis - it.value > sub.keepDays.coerceAtLeast(1) * 86_400_000L }
        if (seen.size > sub.keepItems.coerceAtLeast(current.size)) {
            val extra = seen.entries.filter { it.key !in current }.sortedBy { it.value }.take(seen.size - sub.keepItems.coerceAtLeast(current.size)).map { it.key }
            extra.forEach { seen.remove(it) }
        }
    }
}

/** Export / import of feeds as OPML 2.0 (TTL-0066), and of subscriptions with rules as JSON. */
object FeedExport {
    private fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    fun toOpml(subs: List<Subscription>, title: String = "PowerFast feeds"): String = buildString {
        append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<opml version=\"2.0\">\n  <head><title>").append(esc(title)).append("</title></head>\n  <body>\n")
        for (s in subs) append("    <outline type=\"rss\" text=\"").append(esc(s.title.ifEmpty { s.url })).append("\" xmlUrl=\"").append(esc(s.url)).append("\"/>\n")
        append("  </body>\n</opml>\n")
    }

    fun fromOpml(text: String): List<Subscription> {
        if (text.contains("<!DOCTYPE", true) || text.contains("<!ENTITY", true)) return emptyList()
        return Html.tags(text).filter { it.name == "outline" && !it.closing }.mapNotNull { t ->
            val url = (t.attrs["xmlurl"] ?: return@mapNotNull null).trim()
            if (!Urls.isHttp(url)) null else Subscription(url, t.attrs["title"] ?: t.attrs["text"] ?: "")
        }.distinctBy { it.url }.take(2000)
    }

    fun toJson(subs: List<Subscription>, rules: List<FeedRule>): String = Json.stringify(linkedMapOf("version" to 1,
        "feeds" to subs.map { linkedMapOf("url" to it.url, "title" to it.title, "folder" to it.folder, "refreshMinutes" to it.refreshMinutes, "enabled" to it.enabled, "downloadAllNew" to it.downloadAllNew, "keepItems" to it.keepItems, "keepDays" to it.keepDays, "category" to it.category) },
        "rules" to rules.map { linkedMapOf("name" to it.name, "mustContain" to it.mustContain, "mustNotContain" to it.mustNotContain, "useRegex" to it.useRegex, "episodeFilter" to it.episodeFilter, "smartEpisodes" to it.smartEpisodes, "feeds" to it.feeds,
            "folder" to it.folder, "category" to it.category, "addPaused" to it.addPaused, "enabled" to it.enabled, "ignoreDays" to it.ignoreDays, "minBytes" to it.minBytes, "maxBytes" to it.maxBytes) }))

    @Suppress("UNCHECKED_CAST")
    fun fromJson(text: String): Pair<List<Subscription>, List<FeedRule>> {
        val m = try { Json.parseObject(text) } catch (_: Json.ParseException) { return emptyList<Subscription>() to emptyList() }
        val subs = (m.list("feeds") ?: emptyList()).mapNotNull { it as? Map<String, Any?> }.mapNotNull { f ->
            val url = f.str("url")?.takeIf { Urls.isHttp(it) } ?: return@mapNotNull null
            Subscription(url, f.str("title") ?: "", f.str("folder") ?: "", (f.int("refreshMinutes") ?: 60).coerceIn(5, 10_080), f.bool("enabled") ?: true, f.bool("downloadAllNew") ?: false, (f.int("keepItems") ?: 500).coerceIn(10, 100_000), (f.int("keepDays") ?: 90).coerceIn(1, 3650), f.str("category") ?: "")
        }
        val rules = (m.list("rules") ?: emptyList()).mapNotNull { it as? Map<String, Any?> }.mapNotNull { r ->
            val name = r.str("name") ?: return@mapNotNull null
            if (r.bool("useRegex") == true && listOf(r.str("mustContain"), r.str("mustNotContain")).any { !it.isNullOrBlank() && SafeRegex.compile(it) == null }) return@mapNotNull null
            FeedRule(name, r.str("mustContain") ?: "", r.str("mustNotContain") ?: "", r.bool("useRegex") ?: false, r.str("episodeFilter") ?: "", r.bool("smartEpisodes") ?: false, r.strings("feeds"), r.str("folder") ?: "",
                r.str("category") ?: "", r.bool("addPaused") ?: false, r.bool("enabled") ?: true, (r.int("ignoreDays") ?: 0).coerceIn(0, 3650), r.long("minBytes") ?: 0, r.long("maxBytes") ?: 0)
        }
        return subs to rules
    }
}
