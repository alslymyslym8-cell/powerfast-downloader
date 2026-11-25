package com.powerfast.extractors.meta

import com.powerfast.discovery.util.Json
import com.powerfast.extractors.Chapter
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.SourceException
import com.powerfast.plugins.net.UrlSafety
import com.powerfast.plugins.net.Urls
import java.security.MessageDigest

data class Segment(val startSeconds: Double, val endSeconds: Double, val category: String, val action: String, val uuid: String?)

/**
 * Community segment lookup through the public SponsorBlock API (FR-152). It reads segment times only.
 *
 * Privacy-preserving lookup (B-0423): the request carries the first 4 hex characters of the SHA-256 of
 * the video id, the server answers for every video sharing that prefix, and the match is made here —
 * the service never learns which video was asked about. The API base URL can be replaced (B-0422).
 */
class SponsorBlockClient(private val http: HttpFetcher, apiBase: String = DEFAULT_API) {
    private val base: String

    init {
        val b = apiBase.trim().trimEnd('/')
        val v = UrlSafety.check(b)
        if (v is UrlSafety.Verdict.Refused) throw IllegalArgumentException("API address refused: ${v.reason}")
        base = b
    }

    fun segments(videoId: String, categories: Set<String> = DEFAULT_CATEGORIES, service: String = "YouTube"): List<Segment> {
        val bad = categories.firstOrNull { it !in ALL_CATEGORIES }
        if (bad != null) throw IllegalArgumentException("unknown category '$bad'")
        val url = Urls.withQuery("$base/api/skipSegments/${hashPrefix(videoId)}", mapOf("categories" to Json.write(categories.sorted(), indent = false), "service" to service))
        val r = http.fetch(HttpRequest.get(url, mapOf("Accept" to "application/json")))
        if (r.status == 404) return emptyList()
        if (r.status == 429) throw SourceException("rate-limited", "segment service asks to slow down", r.header("retry-after")?.toLongOrNull())
        if (!r.isSuccess) throw SourceException("http-${r.status}", "segment service answered HTTP ${r.status}")
        return parse(r.text(), videoId, categories)
    }

    companion object {
        const val DEFAULT_API = "https://sponsor.ajay.app"
        val ALL_CATEGORIES = setOf("sponsor", "selfpromo", "interaction", "intro", "outro", "preview", "music_offtopic", "filler", "chapter", "poi_highlight", "exclusive_access")
        val DEFAULT_CATEGORIES = setOf("sponsor")

        fun hashPrefix(videoId: String): String = MessageDigest.getInstance("SHA-256").digest(videoId.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }.take(4)

        fun parse(json: String, videoId: String, categories: Set<String>): List<Segment> {
            val list = try { Json.parse(json) as? List<*> } catch (e: Exception) { null } ?: throw SourceException("bad-answer", "segment service answer is not a list")
            val mine = list.filterIsInstance<Map<*, *>>().firstOrNull { it["videoID"] == videoId } ?: return emptyList()
            return (mine["segments"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().mapNotNull { s ->
                val seg = s["segment"] as? List<*> ?: return@mapNotNull null
                val a = (seg.getOrNull(0) as? Number)?.toDouble() ?: return@mapNotNull null
                val b = (seg.getOrNull(1) as? Number)?.toDouble() ?: return@mapNotNull null
                val cat = s["category"] as? String ?: return@mapNotNull null
                if (cat !in categories || b < a || a < 0) return@mapNotNull null
                Segment(a, b, cat, s["actionType"] as? String ?: "skip", s["UUID"] as? String)
            }.sortedBy { it.startSeconds }
        }
    }
}

object SegmentPlanner {
    /** Marks segments as chapters (B-0420): the video is cut into "content" and category chapters, existing chapters are kept inside content. */
    fun asChapters(segments: List<Segment>, durationSeconds: Double, existing: List<Chapter> = emptyList(), contentTitle: String = "Content"): List<Chapter> {
        val merged = merge(segments.filter { it.endSeconds > it.startSeconds }, durationSeconds)
        val points = sortedSetOf(0.0, durationSeconds)
        merged.forEach { points += it.first; points += it.second }
        existing.forEach { if (it.startSeconds in 0.0..durationSeconds) points += it.startSeconds }
        val list = points.toList()
        val out = ArrayList<Chapter>()
        for (i in 0 until list.size - 1) {
            val s = list[i]; val e = list[i + 1]
            if (e - s < 0.001) continue
            val mid = (s + e) / 2
            val seg = segments.firstOrNull { mid >= it.startSeconds && mid < it.endSeconds }
            val title = seg?.let { "[" + it.category + "]" } ?: existing.lastOrNull { it.startSeconds <= s + 0.0005 }?.title ?: contentTitle
            if (out.isNotEmpty() && out.last().title == title) out[out.size - 1] = out.last().copy(endSeconds = e) else out += Chapter(s, e, title)
        }
        return out
    }

    /** Overlapping segments merged and clamped to the duration. */
    fun merge(segments: List<Segment>, durationSeconds: Double): List<Pair<Double, Double>> {
        val out = ArrayList<Pair<Double, Double>>()
        for (s in segments.sortedBy { it.startSeconds }) {
            val a = s.startSeconds.coerceIn(0.0, durationSeconds); val b = s.endSeconds.coerceIn(0.0, durationSeconds)
            if (b <= a) continue
            if (out.isNotEmpty() && a <= out.last().second) out[out.size - 1] = out.last().first to maxOf(out.last().second, b) else out += a to b
        }
        return out
    }

    /**
     * Removing segments (B-0421): the ranges to KEEP, for the media engine's cut-and-join. Ranges shorter
     * than [minKeepSeconds] are dropped so no sliver remains between two removed segments.
     */
    fun keepRanges(segments: List<Segment>, durationSeconds: Double, minKeepSeconds: Double = 0.5): List<Pair<Double, Double>> {
        val out = ArrayList<Pair<Double, Double>>()
        var pos = 0.0
        for ((a, b) in merge(segments.filter { it.action == "skip" }, durationSeconds)) {
            if (a - pos >= minKeepSeconds) out += pos to a
            pos = b
        }
        if (durationSeconds - pos >= minKeepSeconds) out += pos to durationSeconds
        return out
    }

    /** Chapters moved onto the timeline that remains after [keep] ranges are joined. */
    fun remapChapters(chapters: List<Chapter>, keep: List<Pair<Double, Double>>): List<Chapter> {
        val out = ArrayList<Chapter>()
        var offset = 0.0
        for ((ks, ke) in keep) {
            for (c in chapters) {
                val s = maxOf(c.startSeconds, ks); val e = minOf(c.endSeconds ?: ke, ke)
                if (e - s > 0.001) {
                    val ns = s - ks + offset; val ne = e - ks + offset
                    if (out.isNotEmpty() && out.last().title == c.title && kotlin.math.abs(out.last().endSeconds!! - ns) < 0.001) out[out.size - 1] = out.last().copy(endSeconds = ne)
                    else out += Chapter(ns, ne, c.title)
                }
            }
            offset += ke - ks
        }
        return out
    }
}
