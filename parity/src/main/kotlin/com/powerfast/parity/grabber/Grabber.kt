package com.powerfast.parity.grabber

import com.powerfast.parity.capture.CaptureRules
import com.powerfast.parity.capture.Hosts

enum class GrabKind { LINK, IMAGE, VIDEO, AUDIO, FRAME, MAGNET, ARCHIVE, DOCUMENT, PAGE }

data class GrabbedLink(val url: String, val kind: GrabKind, val text: String, val foundOn: String, val depth: Int, val sizeBytes: Long? = null) {
    val extension: String? get() = CaptureRules.extensionOf(url)
    val name: String get() = url.substringBefore('#').substringBefore('?').trimEnd('/').substringAfterLast('/').ifEmpty { Hosts.of(url) ?: url }
}

/**
 * Reads the links of one HTML page (B-0131, B-0136, B-0152, TDM-0201) without a browser: anchors, images
 * (src, srcset, data-src), video / audio / source, iframes and magnet links. Relative links are resolved against
 * the page address or its <base href>.
 */
object HtmlLinks {
    private val tag = Regex("""<(a|img|video|audio|source|iframe|frame|embed|link|base|area)\b([^>]*)>""", RegexOption.IGNORE_CASE)
    private val attr = Regex("""([a-zA-Z_:][-a-zA-Z0-9_:.]*)\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s"'>]+))""")
    private val anchorText = Regex("""<a\b[^>]*>(.*?)</a>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val magnet = Regex("""magnet:\?[^\s<>"']+""", RegexOption.IGNORE_CASE)

    private val archives = setOf("zip", "rar", "7z", "tar", "gz", "tgz", "xz", "bz2", "iso", "apk", "exe", "msi", "dmg", "bin", "img", "deb", "rpm")
    private val documents = setOf("pdf", "epub", "mobi", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv")
    private val images = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "avif", "heic")
    private val videos = setOf("mp4", "mkv", "webm", "avi", "mov", "flv", "m4v", "3gp", "ts", "m3u8", "mpd")
    private val audios = setOf("mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma")

    fun kindByExtension(url: String, fallback: GrabKind): GrabKind = when (CaptureRules.extensionOf(url)) {
        in archives -> GrabKind.ARCHIVE
        in documents -> GrabKind.DOCUMENT
        in images -> GrabKind.IMAGE
        in videos -> GrabKind.VIDEO
        in audios -> GrabKind.AUDIO
        else -> fallback
    }

    fun extract(html: String, pageUrl: String, depth: Int = 0, limit: Int = 5000): List<GrabbedLink> {
        var base = pageUrl
        val out = LinkedHashMap<String, GrabbedLink>()
        val texts = HashMap<String, String>()
        for (m in anchorText.findAll(html)) {
            val href = attrs(m.value.substringBefore('>'))["href"] ?: continue
            texts.putIfAbsent(href, stripTags(m.groupValues[1]).take(120))
        }
        fun add(raw: String?, kind: GrabKind, text: String = "") {
            if (raw.isNullOrBlank() || out.size >= limit) return
            val r = unescape(raw.trim())
            if (r.startsWith("magnet:", true)) { out.putIfAbsent(r, GrabbedLink(r, GrabKind.MAGNET, text, pageUrl, depth)); return }
            val abs = resolve(base, r) ?: return
            val k = if (kind == GrabKind.LINK) kindByExtension(abs, GrabKind.LINK) else kind
            out.putIfAbsent(abs, GrabbedLink(abs, k, text, pageUrl, depth))
        }
        for (m in tag.findAll(html)) {
            val name = m.groupValues[1].lowercase()
            val a = attrs(m.groupValues[2])
            when (name) {
                "base" -> a["href"]?.let { h -> resolve(pageUrl, h)?.let { base = it } }
                "a", "area" -> add(a["href"], GrabKind.LINK, texts[a["href"] ?: ""] ?: a["title"] ?: "")
                "img" -> {
                    add(a["src"], GrabKind.IMAGE, a["alt"] ?: ""); add(a["data-src"], GrabKind.IMAGE, a["alt"] ?: ""); add(a["data-original"], GrabKind.IMAGE, a["alt"] ?: "")
                    (a["srcset"] ?: a["data-srcset"])?.split(',')?.forEach { add(it.trim().substringBefore(' '), GrabKind.IMAGE, a["alt"] ?: "") }
                }
                "video" -> { add(a["src"], GrabKind.VIDEO); add(a["poster"], GrabKind.IMAGE) }
                "audio" -> add(a["src"], GrabKind.AUDIO)
                "source" -> add(a["src"], if ((a["type"] ?: "").startsWith("audio")) GrabKind.AUDIO else kindByExtension(resolve(base, a["src"] ?: "") ?: "", GrabKind.VIDEO))
                "iframe", "frame" -> add(a["src"], GrabKind.FRAME)
                "embed" -> add(a["src"], GrabKind.LINK)
                "link" -> if ((a["rel"] ?: "").lowercase().let { it.contains("enclosure") || it.contains("alternate") && (a["type"] ?: "").contains("rss") }) add(a["href"], GrabKind.LINK)
            }
        }
        for (m in magnet.findAll(html)) add(m.value, GrabKind.MAGNET)
        return out.values.toList()
    }

    internal fun attrs(s: String): Map<String, String> {
        val out = HashMap<String, String>()
        for (m in attr.findAll(s)) out.putIfAbsent(m.groupValues[1].lowercase(), m.groupValues[2].ifEmpty { m.groupValues[3].ifEmpty { m.groupValues[4] } })
        return out
    }

    fun stripTags(s: String): String = unescape(s.replace(Regex("<[^>]*>"), " ")).replace(Regex("\\s+"), " ").trim()

    fun unescape(s: String): String = s.replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">").replace("&nbsp;", " ")

    fun title(html: String): String? = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(html)?.groupValues?.get(1)?.let { stripTags(it) }?.ifEmpty { null }

    /** Resolves [ref] against [base]; only http(s) and ftp results are kept (no javascript:, data:, mailto:). */
    fun resolve(base: String, ref: String): String? {
        val r = ref.trim()
        if (r.isEmpty() || r.startsWith("#")) return null
        val lower = r.lowercase()
        if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("mailto:") || lower.startsWith("tel:") || lower.startsWith("blob:") || lower.startsWith("about:")) return null
        return try {
            val u = java.net.URI(base).resolve(java.net.URI(r.replace(" ", "%20"))).normalize()
            val scheme = u.scheme?.lowercase() ?: return null
            if (scheme != "http" && scheme != "https" && scheme != "ftp") return null
            if (u.host.isNullOrEmpty()) return null
            java.net.URI(u.scheme, u.rawAuthority, u.rawPath, u.rawQuery, null).toString()
        } catch (e: Exception) { null }
    }
}

/** Filters of the "download all links" dialog and the grabber (B-0048, B-0133). */
data class GrabFilter(
    val kinds: Set<GrabKind> = emptySet(),          // empty = every kind
    val extensions: Set<String> = emptySet(),       // empty = every extension
    val regex: String = "",
    val minBytes: Long? = null,
    val maxBytes: Long? = null,
    val sameHostOnly: Boolean = false,
    val text: String = "",
) {
    private val rx: Regex? = CaptureRules.compile(regex)
    val regexInvalid: Boolean get() = regex.isNotBlank() && rx == null

    fun accepts(l: GrabbedLink): Boolean {
        if (kinds.isNotEmpty() && l.kind !in kinds) return false
        if (extensions.isNotEmpty() && (l.extension == null || l.extension !in extensions)) return false
        if (rx != null && !rx.containsMatchIn(l.url) && !rx.containsMatchIn(l.name)) return false
        if (text.isNotBlank() && !l.url.contains(text, true) && !l.text.contains(text, true)) return false
        if (sameHostOnly && Hosts.of(l.url) != Hosts.of(l.foundOn)) return false
        // Size filters apply only to links whose size is known (TDM-0042/TDM-0045 fill it in later).
        if (l.sizeBytes != null) {
            if (minBytes != null && l.sizeBytes < minBytes) return false
            if (maxBytes != null && l.sizeBytes > maxBytes) return false
        }
        return true
    }

    fun apply(links: List<GrabbedLink>): List<GrabbedLink> = links.filter(::accepts)
}

/** Limits and notices of one grabber run (B-0132, TDM-0205). */
data class GrabOptions(val maxDepth: Int = 0, val maxPages: Int = 50, val maxLinks: Int = 5000, val threads: Int = 4, val sameHostOnly: Boolean = true, val followFrames: Boolean = true)

enum class GrabNotice { PAGE_LIMIT_REACHED, LINK_LIMIT_REACHED, SOME_PAGES_FAILED, NOTHING_FOUND, CANCELLED }

data class GrabResult(val links: List<GrabbedLink>, val pagesRead: Int, val errors: Map<String, String>, val notices: Set<GrabNotice>)

/** A page fetch supplied by the caller (OkHttp in the app, a map in tests). Returns HTML, or throws. */
fun interface PageFetcher { fun fetch(url: String): String }

/**
 * Breadth-first crawl from several start pages (B-0132, B-0138): depth 0 reads only the start pages; frames are
 * always scanned one level deeper (TDM-0201). Pages are read in parallel batches of [GrabOptions.threads].
 */
class Grabber(private val fetcher: PageFetcher, private val options: GrabOptions = GrabOptions()) {
    @Volatile var cancelled = false

    fun run(startUrls: List<String>, onProgress: (pagesRead: Int, links: Int) -> Unit = { _, _ -> }): GrabResult {
        val links = LinkedHashMap<String, GrabbedLink>()
        val errors = LinkedHashMap<String, String>()
        val notices = HashSet<GrabNotice>()
        val visited = HashSet<String>()
        var frontier: List<Pair<String, Int>> = startUrls.map { it.trim() }.filter { it.isNotEmpty() }.distinct().map { it to 0 }
        var pages = 0
        val pool = java.util.concurrent.Executors.newFixedThreadPool(options.threads.coerceIn(1, 16))
        try {
            while (frontier.isNotEmpty() && !cancelled) {
                val batch = ArrayList<Pair<String, Int>>()
                for (f in frontier) {
                    if (pages + batch.size >= options.maxPages) { notices += GrabNotice.PAGE_LIMIT_REACHED; break }
                    if (visited.add(f.first)) batch += f
                }
                val futures = batch.map { (url, depth) -> Triple(url, depth, pool.submit<String> { fetcher.fetch(url) }) }
                val next = ArrayList<Pair<String, Int>>()
                for ((url, depth, fut) in futures) {
                    val html = try { fut.get() } catch (e: Exception) {
                        errors[url] = (e.cause ?: e).let { it.message ?: it.javaClass.simpleName }; notices += GrabNotice.SOME_PAGES_FAILED; null
                    }
                    pages++
                    if (html == null) continue
                    for (l in HtmlLinks.extract(html, url, depth, options.maxLinks)) {
                        if (links.size >= options.maxLinks) { notices += GrabNotice.LINK_LIMIT_REACHED; break }
                        links.putIfAbsent(l.url, l)
                        val sameHost = Hosts.of(l.url) == Hosts.of(url)
                        val follow = when (l.kind) {
                            GrabKind.FRAME -> options.followFrames && depth <= options.maxDepth
                            GrabKind.LINK -> depth < options.maxDepth && (sameHost || !options.sameHostOnly)
                            else -> false
                        }
                        if (follow && l.url !in visited) next += l.url to depth + 1
                    }
                    onProgress(pages, links.size)
                }
                frontier = next.distinctBy { it.first }
            }
        } finally { pool.shutdownNow() }
        if (cancelled) notices += GrabNotice.CANCELLED
        if (links.isEmpty()) notices += GrabNotice.NOTHING_FOUND
        return GrabResult(links.values.toList(), pages, errors, notices)
    }
}

/** Export of grabbed links as text (B-0133), and sub-folder by package (B-0150): one folder per source page. */
object GrabExport {
    fun asText(links: List<GrabbedLink>): String = links.joinToString("\n") { it.url }

    fun packageFolder(pageTitle: String?, pageUrl: String): String {
        val raw = pageTitle?.takeIf { it.isNotBlank() } ?: Hosts.of(pageUrl) ?: "links"
        return raw.replace(Regex("""[\\/:*?"<>|\u0000-\u001f]"""), " ").replace(Regex("\\s+"), " ").trim().trim('.').take(60).trim().ifEmpty { "links" }
    }
}
