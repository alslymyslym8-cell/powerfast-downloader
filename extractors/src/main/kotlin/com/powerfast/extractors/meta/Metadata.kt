package com.powerfast.extractors.meta

import com.powerfast.discovery.util.Json
import com.powerfast.discovery.util.Redactor
import com.powerfast.extractors.Chapter
import com.powerfast.extractors.MediaInfo

/** Sidecar files and tag maps written next to a download (FR-151). Embedding into the container is the media engine's job. */
object Sidecars {
    /**
     * Info JSON (B-0412) and "resume from saved metadata" (S-0043). Format URLs are stored redacted
     * by default because they often carry short-lived signatures; with [keepUrls] they are kept so a
     * later run can retry without asking the site again.
     */
    fun infoJson(info: MediaInfo, keepUrls: Boolean = false): String = Json.write(mapOf(
        "id" to info.id, "extractor" to info.extractor, "webpage_url" to Redactor.url(info.pageUrl), "title" to info.title, "description" to info.description,
        "uploader" to info.uploader, "duration" to info.durationSeconds, "thumbnail" to info.thumbnailUrl?.let { Redactor.url(it) }, "upload_date" to info.published,
        "age_limit" to info.ageLimit, "album" to info.album, "artist" to info.artist, "tags" to info.tags, "is_live" to info.liveNow,
        "chapters" to info.chapters.map { mapOf("start_time" to it.startSeconds, "end_time" to it.endSeconds, "title" to it.title) },
        "formats" to info.formats.map { f ->
            mapOf("format_id" to f.id, "url" to (if (keepUrls) f.url else Redactor.url(f.url)), "kind" to f.kind, "ext" to f.ext, "width" to f.width, "height" to f.height,
                "fps" to f.fps, "vcodec" to f.vcodec, "acodec" to f.acodec, "tbr" to f.bitrateKbps, "filesize" to f.sizeBytes, "language" to f.language)
        },
        "subtitles" to info.subtitles.map { mapOf("url" to (if (keepUrls) it.url else Redactor.url(it.url)), "language" to it.language, "ext" to it.format, "automatic" to it.automatic) },
    ))

    /** Reads back what [infoJson] wrote; null when the text is not such a file. */
    fun readInfoJson(text: String): MediaInfo? {
        val m = try { Json.parse(text) as? Map<*, *> } catch (e: Exception) { null } ?: return null
        val id = m["id"] as? String ?: return null
        val formats = (m["formats"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().mapNotNull { f ->
            val url = f["url"] as? String ?: return@mapNotNull null
            com.powerfast.extractors.MediaFormat(f["format_id"] as? String ?: return@mapNotNull null, url,
                runCatching { com.powerfast.extractors.FormatKind.valueOf(f["kind"] as String) }.getOrDefault(com.powerfast.extractors.FormatKind.UNKNOWN),
                f["ext"] as? String, null, (f["width"] as? Number)?.toInt(), (f["height"] as? Number)?.toInt(), (f["fps"] as? Number)?.toDouble(),
                f["vcodec"] as? String, f["acodec"] as? String, (f["tbr"] as? Number)?.toInt(), (f["filesize"] as? Number)?.toLong(), f["language"] as? String)
        }
        return MediaInfo(id, m["webpage_url"] as? String ?: "", m["extractor"] as? String ?: "", m["title"] as? String, m["description"] as? String,
            m["uploader"] as? String, (m["duration"] as? Number)?.toDouble(), m["thumbnail"] as? String, m["upload_date"] as? String, (m["age_limit"] as? Number)?.toInt(),
            formats, emptyList(),
            (m["chapters"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().mapNotNull { c -> Chapter((c["start_time"] as? Number)?.toDouble() ?: return@mapNotNull null, (c["end_time"] as? Number)?.toDouble(), c["title"] as? String ?: "") },
            m["album"] as? String, m["artist"] as? String, (m["tags"] as? List<*>).orEmpty().filterIsInstance<String>())
    }

    /** True when saved formats can still be used: none of the URLs was redacted. */
    fun canResumeFrom(info: MediaInfo): Boolean = info.formats.isNotEmpty() && info.formats.none { it.url.contains(Redactor.MARK) }

    // ---- internet shortcut files (B-0415) ----

    private fun oneLine(s: String) = s.replace('\r', ' ').replace('\n', ' ')

    /** Windows .url */
    fun urlShortcut(url: String): String = "[InternetShortcut]\r\nURL=${oneLine(url)}\r\n"
    /** macOS .webloc */
    fun weblocShortcut(url: String): String = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<plist version=\"1.0\"><dict><key>URL</key><string>${xml(oneLine(url))}</string></dict></plist>\n"
    /** freedesktop .desktop link */
    fun desktopShortcut(url: String, name: String): String = "[Desktop Entry]\nEncoding=UTF-8\nName=${oneLine(name)}\nType=Link\nURL=${oneLine(url)}\nIcon=text-html\n"

    private fun xml(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    // ---- tags (B-0405, B-0407) ----

    /** Tag map for the media engine to embed; keys follow common container tag names. */
    fun tags(info: MediaInfo, trackNumber: Int? = null, albumArtist: String? = null): Map<String, String> = buildMap {
        info.title?.let { put("title", it) }
        (info.artist ?: info.uploader)?.let { put("artist", it) }
        info.album?.let { put("album", it) }
        (albumArtist ?: info.artist)?.takeIf { info.album != null }?.let { put("album_artist", it) }
        trackNumber?.let { put("track", it.toString()) }
        info.published?.take(10)?.let { put("date", it) }
        info.description?.let { put("comment", it.take(1000)) }
        put("purl", Redactor.url(info.pageUrl))
    }

    // ---- chapters (B-0409) ----

    /** Fills missing chapter ends from the next start and the duration; drops empty or reversed chapters. */
    fun normalise(chapters: List<Chapter>, durationSeconds: Double?): List<Chapter> {
        val sorted = chapters.filter { it.startSeconds >= 0 }.sortedBy { it.startSeconds }
        return sorted.mapIndexedNotNull { i, c ->
            val end = c.endSeconds ?: sorted.getOrNull(i + 1)?.startSeconds ?: durationSeconds ?: return@mapIndexedNotNull null
            if (end <= c.startSeconds) null else Chapter(c.startSeconds, end, c.title)
        }
    }

    /** FFMETADATA1 chapter text, the exchange format a muxer reads. */
    fun ffmetadata(chapters: List<Chapter>, tags: Map<String, String> = emptyMap()): String {
        fun esc(s: String) = s.replace("\\", "\\\\").replace("=", "\\=").replace(";", "\\;").replace("#", "\\#").replace("\n", "\\\n")
        val sb = StringBuilder(";FFMETADATA1\n")
        tags.forEach { (k, v) -> sb.append(esc(k)).append('=').append(esc(v)).append('\n') }
        for (c in chapters) {
            val end = c.endSeconds ?: continue
            sb.append("[CHAPTER]\nTIMEBASE=1/1000\nSTART=").append((c.startSeconds * 1000).toLong()).append("\nEND=").append((end * 1000).toLong()).append("\ntitle=").append(esc(c.title)).append('\n')
        }
        return sb.toString()
    }

    /** Chapters written in a description as "0:00 Intro" lines. */
    fun chaptersFromDescription(description: String?, durationSeconds: Double?): List<Chapter> {
        val re = Regex("^\\s*(?:[-*•]\\s*)?\\(?((?:\\d{1,2}:)?\\d{1,2}:\\d{2})\\)?\\s*[-–—:]?\\s*(\\S.{0,150})$")
        val found = description.orEmpty().lines().mapNotNull { l ->
            val m = re.matchEntire(l) ?: return@mapNotNull null
            val t = com.powerfast.extractors.Durations.parse(m.groupValues[1]) ?: return@mapNotNull null
            Chapter(t, null, m.groupValues[2].trim())
        }
        if (found.size < 2 || found[0].startSeconds != 0.0) return emptyList()
        if (found.zipWithNext().any { it.second.startSeconds <= it.first.startSeconds }) return emptyList()
        return normalise(found, durationSeconds)
    }
}
