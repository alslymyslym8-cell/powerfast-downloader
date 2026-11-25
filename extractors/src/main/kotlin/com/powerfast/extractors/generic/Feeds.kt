package com.powerfast.extractors.generic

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
import com.powerfast.plugins.net.SourceException
import com.powerfast.plugins.net.UrlSafety
import com.powerfast.plugins.net.Urls
import com.powerfast.plugins.net.Xml
import com.powerfast.plugins.net.attrOrNull
import com.powerfast.plugins.net.child
import com.powerfast.plugins.net.childText
import com.powerfast.plugins.net.children
import com.powerfast.plugins.net.descendants
import com.powerfast.plugins.net.local
import org.w3c.dom.Element

/**
 * RSS 2.0, Atom 1.0, podcast (itunes:, podcast:transcript) and Media RSS feeds: every item with an
 * enclosure or media:content becomes an entry (B-0315 playlists, B-0320 observed sources).
 */
class FeedExtractor : Extractor {
    override val id = "generic.feed"
    override fun suitable(url: String) = true

    override fun extract(ctx: ExtractionContext, url: String, page: HttpResponse?): Extraction {
        val p = page ?: return Extraction.NoMatch
        val type = p.header("content-type")?.lowercase() ?: ""
        val head = String(p.body, 0, minOf(p.body.size, 600), Charsets.UTF_8)
        val looksLikeFeed = type.contains("rss") || type.contains("atom") || ((type.contains("xml") || type.isEmpty() || type.contains("text/plain")) && (head.contains("<rss") || head.contains("<feed")))
        if (!looksLikeFeed) return Extraction.NoMatch
        val list = try { parse(p.body, url) } catch (e: SourceException) { return Extraction.Failed(e.code, e.message ?: "", false) }
        return if (list.entries.isEmpty()) Extraction.NoMatch else Extraction.Many(list.copy(extractor = id))
    }

    companion object {
        fun parse(xml: ByteArray, feedUrl: String): MediaList {
            val root = Xml.parse(xml)
            return when (root.local) {
                "rss" -> rss(root.child("channel") ?: throw SourceException("feed-invalid", "RSS without channel"), feedUrl)
                "feed" -> atom(root, feedUrl)
                else -> throw SourceException("feed-invalid", "not an RSS or Atom document")
            }
        }

        private fun format(u: String, type: String?, length: Long?, index: Int, e: Element? = null): MediaFormat? {
            if (UrlSafety.check(u, allowHttp = true) !is UrlSafety.Verdict.Allowed) return null
            var kind = Mime.kindOf(u, type)
            if (kind == FormatKind.UNKNOWN) kind = when (e?.attrOrNull("medium")) { "audio" -> FormatKind.AUDIO; "video" -> FormatKind.MUXED; "image" -> FormatKind.IMAGE; else -> return null }
            return MediaFormat("feed-$index", u, kind, Mime.extOf(u), type, e?.attrOrNull("width")?.toIntOrNull(), e?.attrOrNull("height")?.toIntOrNull(),
                bitrateKbps = e?.attrOrNull("bitrate")?.toDoubleOrNull()?.toInt(), sizeBytes = length?.takeIf { it > 0 }, language = e?.attrOrNull("lang"))
        }

        private fun rss(channel: Element, feedUrl: String): MediaList {
            val channelTitle = channel.childText("title")
            val channelAuthor = channel.childText("author")
            val channelImage = channel.children("image").firstNotNullOfOrNull { it.attrOrNull("href") ?: it.childText("url") }
            var next: String? = null
            for (l in channel.children("link")) if (l.attrOrNull("rel") == "next") next = l.attrOrNull("href")?.let { Urls.resolve(feedUrl, it) }
            val entries = channel.children("item").mapNotNull { item ->
                val formats = ArrayList<MediaFormat>()
                for (enc in item.children("enclosure")) {
                    val u = enc.attrOrNull("url")?.let { Urls.resolve(feedUrl, it) } ?: continue
                    format(u, enc.attrOrNull("type"), enc.attrOrNull("length")?.toLongOrNull(), formats.size)?.let { formats += it }
                }
                for (mc in item.descendants("content")) {
                    val u = mc.attrOrNull("url")?.let { Urls.resolve(feedUrl, it) } ?: continue
                    if (formats.any { it.url == u }) continue
                    format(u, mc.attrOrNull("type"), mc.attrOrNull("fileSize")?.toLongOrNull(), formats.size, mc)?.let { formats += it }
                }
                if (formats.isEmpty()) return@mapNotNull null
                val subs = item.children("transcript").mapNotNull { t ->
                    val u = t.attrOrNull("url")?.let { Urls.resolve(feedUrl, it) } ?: return@mapNotNull null
                    SubtitleTrack(u, t.attrOrNull("language"), null, when (t.attrOrNull("type")) { "text/vtt" -> "vtt"; "application/x-subrip", "application/srt" -> "srt"; else -> Mime.extOf(u) })
                }
                val guid = item.childText("guid") ?: formats[0].url
                MediaInfo(
                    id = guid.take(200), pageUrl = item.childText("link")?.let { Urls.resolve(feedUrl, it) } ?: feedUrl, extractor = "generic.feed",
                    title = item.childText("title"), description = (item.childText("summary") ?: item.childText("description"))?.let { HtmlScanner.stripTags(it).take(5000) },
                    uploader = item.childText("author") ?: item.childText("creator") ?: channelAuthor ?: channelTitle,
                    durationSeconds = Durations.parse(item.childText("duration")) ?: item.descendants("content").firstNotNullOfOrNull { it.attrOrNull("duration")?.toDoubleOrNull() },
                    thumbnailUrl = (item.children("image").firstNotNullOfOrNull { it.attrOrNull("href") } ?: item.descendants("thumbnail").firstNotNullOfOrNull { it.attrOrNull("url") } ?: channelImage)?.let { Urls.resolve(feedUrl, it) },
                    published = item.childText("pubDate") ?: item.childText("date"), formats = formats, subtitles = subs, album = channelTitle,
                    ageLimit = if (item.childText("explicit")?.lowercase() in setOf("yes", "true")) 18 else null,
                )
            }
            return MediaList(feedUrl, feedUrl, "generic.feed", channelTitle, entries, next)
        }

        private fun atom(feed: Element, feedUrl: String): MediaList {
            val title = feed.childText("title")
            val next = feed.children("link").firstOrNull { it.attrOrNull("rel") == "next" }?.attrOrNull("href")?.let { Urls.resolve(feedUrl, it) }
            val entries = feed.children("entry").mapNotNull { e ->
                val formats = ArrayList<MediaFormat>()
                for (l in e.children("link")) {
                    if (l.attrOrNull("rel") != "enclosure") continue
                    val u = l.attrOrNull("href")?.let { Urls.resolve(feedUrl, it) } ?: continue
                    format(u, l.attrOrNull("type"), l.attrOrNull("length")?.toLongOrNull(), formats.size)?.let { formats += it }
                }
                for (mc in e.descendants("content")) {
                    val u = mc.attrOrNull("url")?.let { Urls.resolve(feedUrl, it) } ?: continue
                    if (formats.any { it.url == u }) continue
                    format(u, mc.attrOrNull("type"), mc.attrOrNull("fileSize")?.toLongOrNull(), formats.size, mc)?.let { formats += it }
                }
                if (formats.isEmpty()) return@mapNotNull null
                val page = e.children("link").firstOrNull { it.attrOrNull("rel").let { r -> r == null || r == "alternate" } }?.attrOrNull("href")
                MediaInfo(
                    id = (e.childText("id") ?: formats[0].url).take(200), pageUrl = page?.let { Urls.resolve(feedUrl, it) } ?: feedUrl, extractor = "generic.feed",
                    title = e.childText("title"), description = e.childText("summary")?.let { HtmlScanner.stripTags(it).take(5000) },
                    uploader = e.child("author")?.childText("name") ?: feed.child("author")?.childText("name") ?: title,
                    thumbnailUrl = e.descendants("thumbnail").firstNotNullOfOrNull { it.attrOrNull("url") }?.let { Urls.resolve(feedUrl, it) },
                    published = e.childText("published") ?: e.childText("updated"), formats = formats, album = title,
                )
            }
            return MediaList(feed.childText("id") ?: feedUrl, feedUrl, "generic.feed", title, entries, next)
        }
    }
}

/** One channel of an M3U / M3U8 channel list (B-0334). */
data class M3uChannel(val name: String, val url: String, val tvgId: String?, val logo: String?, val group: String?, val durationSeconds: Long?, val attributes: Map<String, String>)

/**
 * Extended M3U channel lists ("IPTV lists"): #EXTINF lines with tvg-id, tvg-logo and group-title.
 * This is a list parser; each channel URL goes through the normal resource identification, where
 * protected streams are refused like any other.
 */
object M3uList {
    const val MAX_CHANNELS = 50_000
    private val ATTR = Regex("([A-Za-z0-9_-]+)=\"([^\"]*)\"")

    /** True for a media playlist of segments or an HLS master: those belong to the streams engine, not here. */
    fun isHlsPlaylist(text: String): Boolean = text.contains("#EXT-X-TARGETDURATION") || text.contains("#EXT-X-STREAM-INF") || text.contains("#EXT-X-MEDIA-SEQUENCE")

    fun parse(text: String, baseUrl: String?): List<M3uChannel> {
        if (isHlsPlaylist(text)) return emptyList()
        val out = ArrayList<M3uChannel>()
        var name: String? = null
        var attrs: Map<String, String> = emptyMap()
        var duration: Long? = null
        var group: String? = null
        for (raw in text.lineSequence()) {
            val line = raw.trim().removePrefix("﻿")
            if (line.isEmpty()) continue
            if (line.startsWith("#EXTINF:")) {
                val body = line.substring(8)
                val comma = lastTopLevelComma(body)
                val head = if (comma >= 0) body.substring(0, comma) else body
                name = if (comma >= 0) body.substring(comma + 1).trim() else null
                duration = head.trim().substringBefore(' ').toDoubleOrNull()?.toLong()?.takeIf { it > 0 }
                attrs = ATTR.findAll(head).associate { it.groupValues[1].lowercase() to it.groupValues[2] }
                continue
            }
            if (line.startsWith("#EXTGRP:")) { group = line.substring(8).trim(); continue }
            if (line.startsWith("#")) continue
            val url = (if (baseUrl != null) Urls.resolve(baseUrl, line) else line) ?: continue
            val scheme = Urls.scheme(url)
            if (scheme !in setOf("http", "https", "rtsp", "rtmp", "rtmps", "udp", "rtp", "mms", "srt")) { name = null; attrs = emptyMap(); continue }
            out += M3uChannel(name?.takeIf { it.isNotEmpty() } ?: attrs["tvg-name"] ?: url.substringAfterLast('/'), url, attrs["tvg-id"]?.takeIf { it.isNotEmpty() },
                attrs["tvg-logo"]?.takeIf { it.isNotEmpty() }, attrs["group-title"]?.takeIf { it.isNotEmpty() } ?: group, duration, attrs)
            name = null; attrs = emptyMap(); duration = null
            if (out.size >= MAX_CHANNELS) break
        }
        return out
    }

    private fun lastTopLevelComma(s: String): Int {
        var inQuote = false
        var last = -1
        for ((i, c) in s.withIndex()) { if (c == '"') inQuote = !inQuote else if (c == ',' && !inQuote && last < 0) last = i }
        // The title follows the first comma outside quotes; titles may contain commas themselves.
        return last
    }

    fun groups(channels: List<M3uChannel>): Map<String, List<M3uChannel>> = channels.groupBy { it.group ?: "" }
}
