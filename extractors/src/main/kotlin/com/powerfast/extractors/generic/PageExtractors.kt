package com.powerfast.extractors.generic

import com.powerfast.discovery.util.Json
import com.powerfast.extractors.Chapter
import com.powerfast.extractors.Durations
import com.powerfast.extractors.Extraction
import com.powerfast.extractors.ExtractionContext
import com.powerfast.extractors.Extractor
import com.powerfast.extractors.FormatKind
import com.powerfast.extractors.HtmlScanner
import com.powerfast.extractors.MediaFormat
import com.powerfast.extractors.MediaInfo
import com.powerfast.extractors.MediaList
import com.powerfast.extractors.Mime
import com.powerfast.extractors.SubtitleTrack
import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.net.UrlSafety
import com.powerfast.plugins.net.Urls

internal fun HttpResponse?.htmlOrNull(): String? {
    val p = this ?: return null
    val type = p.header("content-type")?.lowercase() ?: ""
    if (type.isNotEmpty() && !type.contains("html") && !type.contains("xml")) return null
    return p.text()
}

internal fun pageId(url: String): String = url.substringBefore('#').trimEnd('/').substringAfterLast('/').substringBefore('?').ifEmpty { Urls.host(url) ?: "page" }.take(80)

/** schema.org JSON-LD: VideoObject, AudioObject, MusicRecording, PodcastEpisode, ImageObject, ItemList. */
class JsonLdExtractor : Extractor {
    override val id = "generic.jsonld"
    override fun suitable(url: String) = true

    override fun extract(ctx: ExtractionContext, url: String, page: HttpResponse?): Extraction {
        val html = page.htmlOrNull() ?: return Extraction.NoMatch
        val nodes = ArrayList<Map<*, *>>()
        for (t in HtmlScanner.scan(html)) {
            if (t.name != "script" || t.attr("type")?.lowercase()?.contains("ld+json") != true) continue
            val parsed = try { Json.parse(t.text?.trim() ?: continue) } catch (e: Exception) { continue }
            collect(parsed, nodes, 0)
        }
        val media = nodes.filter { typeOf(it).any { ty -> ty in MEDIA_TYPES } }.mapNotNull { toInfo(it, url) }
        if (media.isEmpty()) return Extraction.NoMatch
        val locked = media.firstOrNull { it.requiresAuthorization && it.formats.isEmpty() }
        if (media.all { it.formats.isEmpty() }) {
            return if (locked != null) Extraction.Refused("not-free", "the page marks this media as not free to access") else Extraction.NoMatch
        }
        val usable = media.filter { it.formats.isNotEmpty() }
        return if (usable.size == 1) Extraction.Single(usable[0]) else Extraction.Many(MediaList(pageId(url), url, id, usable[0].title, usable))
    }

    private fun collect(v: Any?, out: MutableList<Map<*, *>>, depth: Int) {
        if (depth > 6 || out.size > 500) return
        when (v) {
            is List<*> -> v.forEach { collect(it, out, depth + 1) }
            is Map<*, *> -> {
                out += v
                collect(v["@graph"], out, depth + 1)
                for (k in listOf("video", "audio", "associatedMedia", "itemListElement", "item", "hasPart", "mainEntity", "subjectOf", "track", "episode")) collect(v[k], out, depth + 1)
            }
            else -> {}
        }
    }

    private fun typeOf(m: Map<*, *>): List<String> = when (val t = m["@type"]) { is String -> listOf(t); is List<*> -> t.filterIsInstance<String>(); else -> emptyList() }
    private fun str(v: Any?): String? = when (v) {
        is String -> v.trim().takeIf { it.isNotEmpty() }
        is Map<*, *> -> str(v["url"] ?: v["name"] ?: v["@id"])
        is List<*> -> v.firstNotNullOfOrNull { str(it) }
        is Number -> v.toString()
        else -> null
    }
    private fun int(v: Any?): Int? = when (v) { is Number -> v.toInt(); is String -> v.filter { it.isDigit() }.take(6).toIntOrNull(); is Map<*, *> -> int(v["value"]); else -> null }

    private fun toInfo(m: Map<*, *>, pageUrl: String): MediaInfo? {
        val types = typeOf(m)
        val content = str(m["contentUrl"])?.let { Urls.resolve(pageUrl, it) }
        val formats = ArrayList<MediaFormat>()
        if (content != null && UrlSafety.check(content, allowHttp = true) is UrlSafety.Verdict.Allowed) {
            val mime = str(m["encodingFormat"])
            var kind = Mime.kindOf(content, mime)
            if (kind == FormatKind.UNKNOWN) kind = when {
                types.any { it == "AudioObject" || it == "MusicRecording" || it == "PodcastEpisode" } -> FormatKind.AUDIO
                types.any { it == "ImageObject" } -> FormatKind.IMAGE
                else -> FormatKind.MUXED
            }
            formats += MediaFormat("jsonld-0", content, kind, Mime.extOf(content), mime, int(m["width"]), int(m["height"]),
                bitrateKbps = int(m["bitrate"]), sizeBytes = str(m["contentSize"])?.toLongOrNull(), language = str(m["inLanguage"]))
        }
        val free = m["isAccessibleForFree"]
        val notFree = free == false || (free is String && free.equals("false", ignoreCase = true)) || m["requiresSubscription"] == true
        val chapters = (m["hasPart"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().filter { "Clip" in typeOf(it) }.mapNotNull { c ->
            val start = (c["startOffset"] as? Number)?.toDouble() ?: return@mapNotNull null
            Chapter(start, (c["endOffset"] as? Number)?.toDouble(), str(c["name"]) ?: "")
        }
        return MediaInfo(
            id = pageId(str(m["@id"]) ?: str(m["url"]) ?: content ?: pageUrl), pageUrl = pageUrl, extractor = id,
            title = str(m["name"]) ?: str(m["headline"]), description = str(m["description"])?.take(5000),
            uploader = str(m["author"]) ?: str(m["creator"]) ?: str(m["publisher"]), durationSeconds = Durations.parse(str(m["duration"])),
            thumbnailUrl = str(m["thumbnailUrl"])?.let { Urls.resolve(pageUrl, it) }, published = str(m["uploadDate"]) ?: str(m["datePublished"]),
            formats = formats, chapters = chapters, album = str(m["inAlbum"]), artist = str(m["byArtist"]),
            requiresAuthorization = notFree, liveNow = (m["publication"] as? Map<*, *>)?.get("isLiveBroadcast") == true,
        )
    }

    companion object { val MEDIA_TYPES = setOf("VideoObject", "AudioObject", "MusicRecording", "PodcastEpisode", "ImageObject", "Clip", "Movie", "TVEpisode") }
}

/** OpenGraph og:video / og:audio and Twitter player stream meta tags. */
class OpenGraphExtractor : Extractor {
    override val id = "generic.opengraph"
    override fun suitable(url: String) = true

    override fun extract(ctx: ExtractionContext, url: String, page: HttpResponse?): Extraction {
        val html = page.htmlOrNull() ?: return Extraction.NoMatch
        val meta = ArrayList<Pair<String, String>>()
        var titleTag: String? = null
        for (t in HtmlScanner.scan(html)) {
            if (t.name == "title" && titleTag == null) titleTag = t.text?.let { HtmlScanner.stripTags(it) }
            if (t.name != "meta") continue
            val key = (t.attr("property") ?: t.attr("name"))?.lowercase() ?: continue
            meta += key to (t.attr("content") ?: continue)
        }
        fun first(vararg keys: String) = keys.firstNotNullOfOrNull { k -> meta.firstOrNull { it.first == k }?.second }
        val formats = ArrayList<MediaFormat>()
        // og:video groups: each og:video (or :url / :secure_url) starts a group; :type/:width/:height follow it.
        for (prefix in listOf("og:video", "og:audio")) {
            var current: MutableMap<String, String>? = null
            val groups = ArrayList<MutableMap<String, String>>()
            for ((k, v) in meta) {
                if (!k.startsWith(prefix)) continue
                val sub = k.removePrefix(prefix).removePrefix(":")
                val startsNew = sub == "" || (sub == "url" && current?.containsKey("url") == true)
                if (current == null || startsNew) { current = LinkedHashMap(); groups += current }
                when (sub) { "", "url" -> current["url"] = v; "secure_url" -> current["secure"] = v; else -> current[sub] = v }
            }
            for (g in groups) {
                val raw = g["secure"] ?: g["url"] ?: continue
                val u = Urls.resolve(url, raw) ?: continue
                val mime = g["type"]
                if (mime?.lowercase()?.contains("html") == true || mime?.lowercase()?.contains("flash") == true) continue // an embeddable player, not media
                var kind = Mime.kindOf(u, mime)
                if (kind == FormatKind.UNKNOWN) { if (mime == null) continue; kind = if (prefix == "og:audio") FormatKind.AUDIO else FormatKind.MUXED }
                if (UrlSafety.check(u, allowHttp = true) !is UrlSafety.Verdict.Allowed) continue
                formats += MediaFormat("og-${formats.size}", u, kind, Mime.extOf(u), mime, g["width"]?.toIntOrNull(), g["height"]?.toIntOrNull())
            }
        }
        first("twitter:player:stream")?.let { s ->
            val u = Urls.resolve(url, s)
            if (u != null && formats.none { it.url == u } && UrlSafety.check(u, allowHttp = true) is UrlSafety.Verdict.Allowed) {
                val mime = first("twitter:player:stream:content_type")
                val kind = Mime.kindOf(u, mime)
                if (kind != FormatKind.UNKNOWN) formats += MediaFormat("tw-0", u, kind, Mime.extOf(u), mime, first("twitter:player:width")?.toIntOrNull(), first("twitter:player:height")?.toIntOrNull())
            }
        }
        if (formats.isEmpty()) return Extraction.NoMatch
        return Extraction.Single(MediaInfo(
            id = pageId(url), pageUrl = first("og:url")?.let { Urls.resolve(url, it) } ?: url, extractor = id,
            title = first("og:title", "twitter:title") ?: titleTag, description = first("og:description", "twitter:description", "description")?.take(5000),
            uploader = first("og:site_name", "author"), durationSeconds = first("og:video:duration", "video:duration", "music:duration")?.toDoubleOrNull(),
            thumbnailUrl = first("og:image:secure_url", "og:image", "twitter:image")?.let { Urls.resolve(url, it) },
            published = first("article:published_time", "video:release_date", "og:updated_time"), formats = formats.distinctBy { it.url },
            tags = meta.filter { it.first == "video:tag" || it.first == "article:tag" }.map { it.second }.take(50),
        ))
    }
}

/** HTML5 video and audio elements with their source and track children (public, in-page media). */
class Html5MediaExtractor : Extractor {
    override val id = "generic.html5"
    override fun suitable(url: String) = true

    override fun extract(ctx: ExtractionContext, url: String, page: HttpResponse?): Extraction {
        val html = page.htmlOrNull() ?: return Extraction.NoMatch
        val tags = HtmlScanner.scan(html)
        val title = tags.firstOrNull { it.name == "title" }?.text?.let { HtmlScanner.stripTags(it) }
        val items = ArrayList<MediaInfo>()
        var i = 0
        while (i < tags.size) {
            val t = tags[i]
            if (t.name != "video" && t.name != "audio") { i++; continue }
            val formats = ArrayList<MediaFormat>()
            val subs = ArrayList<SubtitleTrack>()
            fun add(src: String?, type: String?, h: Int?, label: String?) {
                val u = src?.takeIf { !it.startsWith("blob:") && !it.startsWith("data:") && !it.startsWith("javascript:") }?.let { Urls.resolve(url, it) } ?: return
                if (UrlSafety.check(u, allowHttp = true) !is UrlSafety.Verdict.Allowed) return
                var kind = Mime.kindOf(u, type)
                if (kind == FormatKind.UNKNOWN || kind == FormatKind.IMAGE) kind = if (t.name == "audio") FormatKind.AUDIO else FormatKind.MUXED
                if (t.name == "audio" && kind == FormatKind.MUXED) kind = FormatKind.AUDIO
                if (formats.none { it.url == u }) formats += MediaFormat("html5-${items.size}-${formats.size}", u, kind, Mime.extOf(u), type, height = h, note = label)
            }
            add(t.attr("src"), t.attr("type"), t.attr("height")?.toIntOrNull(), null)
            var j = i + 1
            while (j < tags.size && (tags[j].name == "source" || tags[j].name == "track")) {
                val c = tags[j]
                if (c.name == "source") add(c.attr("src"), c.attr("type"), (c.attr("size") ?: c.attr("res") ?: c.attr("height") ?: c.attr("label")?.filter { it.isDigit() })?.toIntOrNull(), c.attr("label"))
                else if (c.attr("kind").let { it == null || it == "subtitles" || it == "captions" }) {
                    c.attr("src")?.let { Urls.resolve(url, it) }?.let { u -> subs += SubtitleTrack(u, c.attr("srclang"), c.attr("label"), Mime.extOf(u)) }
                }
                j++
            }
            if (formats.isNotEmpty()) {
                items += MediaInfo(id = if (items.isEmpty()) pageId(url) else pageId(url) + "-${items.size + 1}", pageUrl = url, extractor = id,
                    title = t.attr("title") ?: t.attr("aria-label") ?: title, thumbnailUrl = t.attr("poster")?.let { Urls.resolve(url, it) }, formats = formats, subtitles = subs)
            }
            i = j
        }
        return when (items.size) {
            0 -> Extraction.NoMatch
            1 -> Extraction.Single(items[0])
            else -> Extraction.Many(MediaList(pageId(url), url, id, title, items))
        }
    }
}

/**
 * oEmbed (oembed.com): the page advertises a JSON endpoint with link rel="alternate"
 * type="application/json+oembed". Only "video"/"photo" answers with a direct media URL become
 * formats; an HTML player snippet is metadata only (title, author, thumbnail) and is never scraped.
 */
class OEmbedExtractor : Extractor {
    override val id = "generic.oembed"
    override fun suitable(url: String) = true

    override fun extract(ctx: ExtractionContext, url: String, page: HttpResponse?): Extraction {
        val html = page.htmlOrNull() ?: return Extraction.NoMatch
        val link = HtmlScanner.scan(html).firstOrNull { it.name == "link" && it.attr("type")?.lowercase() == "application/json+oembed" && it.attr("href") != null } ?: return Extraction.NoMatch
        val endpoint = Urls.resolve(url, link.attr("href")!!) ?: return Extraction.NoMatch
        if (UrlSafety.check(endpoint) !is UrlSafety.Verdict.Allowed) return Extraction.NoMatch
        val res = ctx.get(endpoint, "application/json")
        if (!res.isSuccess) return Extraction.NoMatch
        val info = parse(res.text(), url) ?: return Extraction.NoMatch
        return if (info.formats.isEmpty()) Extraction.NoMatch else Extraction.Single(info)
    }

    /** Parses an oEmbed answer; formats stay empty when it only carries a player. */
    fun parse(json: String, pageUrl: String): MediaInfo? {
        val m = try { Json.parse(json) as? Map<*, *> } catch (e: Exception) { null } ?: return null
        val type = m["type"] as? String ?: return null
        val formats = ArrayList<MediaFormat>()
        val direct = m["url"] as? String
        if (type == "photo" && direct != null) {
            Urls.resolve(pageUrl, direct)?.let { u ->
                if (UrlSafety.check(u, allowHttp = true) is UrlSafety.Verdict.Allowed) {
                    formats += MediaFormat("oembed-0", u, FormatKind.IMAGE, Mime.extOf(u), width = (m["width"] as? Number)?.toInt(), height = (m["height"] as? Number)?.toInt())
                }
            }
        }
        return MediaInfo(id = pageId(pageUrl), pageUrl = pageUrl, extractor = id, title = m["title"] as? String, uploader = m["author_name"] as? String,
            thumbnailUrl = (m["thumbnail_url"] as? String)?.let { Urls.resolve(pageUrl, it) }, formats = formats)
    }
}

/** Feeds a page advertises with link rel="alternate" (RSS, Atom): returned so the UI can offer "subscribe". */
object FeedDiscovery {
    fun feedLinks(html: String, pageUrl: String): List<Pair<String, String?>> = HtmlScanner.scan(html)
        .filter { it.name == "link" && it.attr("rel")?.lowercase()?.split(' ')?.contains("alternate") == true }
        .filter { it.attr("type")?.lowercase() in setOf("application/rss+xml", "application/atom+xml", "application/feed+json") }
        .mapNotNull { t -> t.attr("href")?.let { Urls.resolve(pageUrl, it) }?.let { it to t.attr("title") } }
}
