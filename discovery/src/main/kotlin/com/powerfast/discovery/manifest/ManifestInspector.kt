package com.powerfast.discovery.manifest

import com.powerfast.discovery.protection.EncryptionSignal
import com.powerfast.discovery.protection.SignalSource

enum class ManifestKind { HLS_MASTER, HLS_MEDIA, HLS_AMBIGUOUS, DASH, SMOOTH, HDS, OTHER }

/**
 * What a first look at a streaming manifest tells (Directive §2.1 manifest identification and the
 * part of §5.3 owned by R1a: kind, live/VOD, low latency, counts, encryption signalling).
 * Codec/resolution/segment parsing is R1b. [live] is null when the inspected text cannot decide
 * (for example a media playlist cut before a possible #EXT-X-ENDLIST).
 */
data class ManifestInfo(
    val formatId: String,
    val manifestId: String,
    val kind: ManifestKind,
    val live: Boolean?,
    val lowLatency: Boolean,
    val variantCount: Int,
    val renditionCount: Int,
    val segmentCount: Int,
    val periodCount: Int,
    val adaptationSetCount: Int,
    val representationCount: Int,
    val mediaTypes: Set<String>,
    val usesByteRanges: Boolean,
    val fragmentedMp4: Boolean,
    val encryption: List<EncryptionSignal>,
    val truncated: Boolean,
    val issues: List<String>,
)

object ManifestInspector {

    /** Inspects [text] as the manifest format [formatId]; [complete] = the text is the whole manifest. */
    fun inspect(formatId: String, text: String, complete: Boolean): ManifestInfo? = when (formatId) {
        "hls" -> hls(text, complete)
        "dash-mpd" -> dash(text, complete)
        "smooth-client-manifest" -> smooth(text, complete)
        "hds-f4m" -> hds(text, complete)
        else -> null
    }

    // ------------------------------------------------------------------ HLS (RFC 8216)
    fun hls(text: String, complete: Boolean): ManifestInfo {
        val lines = text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        val issues = ArrayList<String>()
        if (lines.firstOrNull() != "#EXTM3U") issues += "first line is not #EXTM3U (RFC 8216 §4.3.1.1)"
        val variants = lines.count { it.startsWith("#EXT-X-STREAM-INF") }
        val iframes = lines.count { it.startsWith("#EXT-X-I-FRAME-STREAM-INF") }
        val renditions = lines.count { it.startsWith("#EXT-X-MEDIA:") }
        val segments = lines.count { it.startsWith("#EXTINF") }
        val mediaTags = segments + lines.count { it.startsWith("#EXT-X-TARGETDURATION") || it.startsWith("#EXT-X-MEDIA-SEQUENCE") }
        val masterTags = variants + iframes + renditions
        val kind = when {
            masterTags > 0 && mediaTags > 0 -> { issues += "playlist mixes master and media tags (RFC 8216 §4.1 forbids this)"; ManifestKind.HLS_AMBIGUOUS }
            masterTags > 0 -> ManifestKind.HLS_MASTER
            mediaTags > 0 -> ManifestKind.HLS_MEDIA
            else -> { issues += "no master or media playlist tags in the inspected text"; ManifestKind.HLS_AMBIGUOUS }
        }
        val playlistType = lines.firstOrNull { it.startsWith("#EXT-X-PLAYLIST-TYPE:") }?.substringAfter(':')?.trim()?.uppercase()
        val endList = lines.any { it == "#EXT-X-ENDLIST" }
        val live: Boolean? = when (kind) {
            ManifestKind.HLS_MEDIA -> when {
                playlistType == "VOD" || endList -> false
                playlistType == "EVENT" -> true
                complete -> true
                else -> null
            }
            else -> null
        }
        val ll = lines.any { it.startsWith("#EXT-X-PART-INF") || it.startsWith("#EXT-X-PART:") || it.startsWith("#EXT-X-PRELOAD-HINT") } ||
            lines.any { it.startsWith("#EXT-X-SERVER-CONTROL") && it.contains("CAN-BLOCK-RELOAD=YES") }
        val media = LinkedHashSet<String>()
        lines.filter { it.startsWith("#EXT-X-MEDIA:") }.forEach { l -> attrs(l)["TYPE"]?.let { media += it.lowercase() } }
        if (variants > 0) media += "video"
        val enc = lines.filter { it.startsWith("#EXT-X-KEY:") || it.startsWith("#EXT-X-SESSION-KEY:") }.map { l ->
            val a = attrs(l)
            EncryptionSignal(
                source = if (l.startsWith("#EXT-X-SESSION-KEY")) SignalSource.HLS_SESSION_KEY else SignalSource.HLS_KEY,
                method = a["METHOD"]?.uppercase(),
                scheme = null,
                systemId = null,
                keyFormat = a["KEYFORMAT"],
                keyUriPresent = a["URI"] != null,
                licenseUrlPresent = false,
                detail = "METHOD=${a["METHOD"]}${a["KEYFORMAT"]?.let { ", KEYFORMAT=$it" } ?: ""}",
            )
        }
        if (enc.any { it.method == null }) issues += "#EXT-X-KEY without METHOD"
        return ManifestInfo("hls", when {
            ll -> "ll-hls"
            kind == ManifestKind.HLS_MASTER -> "hls-master"
            else -> "hls-media"
        }, kind, live, ll, variants, renditions, segments, 0, 0, 0, media,
            lines.any { it.startsWith("#EXT-X-BYTERANGE") }, lines.any { it.startsWith("#EXT-X-MAP") }, enc, !complete, issues)
    }

    /** Parses an HLS attribute list (`KEY=VALUE,KEY="quoted, value"`). */
    fun attrs(line: String): Map<String, String> {
        val s = line.substringAfter(':', "")
        val out = LinkedHashMap<String, String>()
        var i = 0
        while (i < s.length) {
            val eq = s.indexOf('=', i)
            if (eq < 0) break
            val key = s.substring(i, eq).trim().trimStart(',').trim()
            var j = eq + 1
            val value: String
            if (j < s.length && s[j] == '"') {
                val end = s.indexOf('"', j + 1)
                value = if (end < 0) s.substring(j + 1) else s.substring(j + 1, end)
                j = if (end < 0) s.length else end + 1
            } else {
                val end = s.indexOf(',', j).let { if (it < 0) s.length else it }
                value = s.substring(j, end)
                j = end
            }
            if (key.isNotEmpty()) out.putIfAbsent(key.uppercase(), value)
            i = if (j < s.length && s[j] == ',') j + 1 else j
        }
        return out
    }

    // ------------------------------------------------------------------ DASH (ISO/IEC 23009-1)
    fun dash(text: String, complete: Boolean): ManifestInfo {
        val issues = ArrayList<String>()
        val mpdTag = Regex("<(?:\\w+:)?MPD\\b[^>]*>", RegexOption.DOT_MATCHES_ALL).find(text)?.value
        if (mpdTag == null) issues += "no <MPD> start tag found"
        val type = mpdTag?.let { xmlAttr(it, "type") }
        val live = when (type) { "dynamic" -> true; "static" -> false; null -> if (mpdTag != null) false else null; else -> { issues += "unknown MPD@type '$type'"; null } }
        if (mpdTag != null && type == null) issues += "MPD@type absent: static by default (ISO/IEC 23009-1 §5.3.1.2)"
        val periods = Regex("<(?:\\w+:)?Period\\b").findAll(text).count()
        val sets = Regex("<(?:\\w+:)?AdaptationSet\\b[^>]*>", RegexOption.DOT_MATCHES_ALL).findAll(text).toList()
        val reps = Regex("<(?:\\w+:)?Representation\\b").findAll(text).count()
        val media = LinkedHashSet<String>()
        for (s in sets) {
            val tag = s.value
            (xmlAttr(tag, "contentType") ?: xmlAttr(tag, "mimeType")?.substringBefore('/'))?.let { media += it.lowercase() }
        }
        Regex("<(?:\\w+:)?Representation\\b[^>]*mimeType=\"([a-z]+)/").findAll(text).forEach { media += it.groupValues[1] }
        val ll = Regex("<(?:\\w+:)?ServiceDescription\\b").containsMatchIn(text) && Regex("<(?:\\w+:)?Latency\\b").containsMatchIn(text) ||
            Regex("availabilityTimeOffset=\"(?!0\")").containsMatchIn(text)
        val enc = ArrayList<EncryptionSignal>()
        Regex("<(?:\\w+:)?ContentProtection\\b([^>]*?)(/>|>(.*?)</(?:\\w+:)?ContentProtection>)", RegexOption.DOT_MATCHES_ALL).findAll(text).forEach { m ->
            val attrsText = m.groupValues[1]
            val body = m.groupValues.getOrNull(3) ?: ""
            val scheme = xmlAttr("<x $attrsText>", "schemeIdUri")?.trim() ?: ""
            val value = xmlAttr("<x $attrsText>", "value")
            val kid = Regex("default_KID=\"([^\"]+)\"").find(attrsText)?.groupValues?.get(1)
            val laurl = Regex("<(?:\\w+:)?(Laurl|laurl|la_url|LA_URL)\\b").containsMatchIn(body) || body.contains("licenseServerUrl", true)
            val pssh = Regex("<(?:\\w+:)?pssh\\b").containsMatchIn(body)
            val lowerScheme = scheme.lowercase()
            enc += when {
                lowerScheme == "urn:mpeg:dash:mp4protection:2011" -> EncryptionSignal(SignalSource.DASH_CONTENT_PROTECTION, null, value?.lowercase(), null, null, false, laurl,
                    "mp4protection scheme=${value ?: "?"}${kid?.let { ", default_KID present" } ?: ""}")
                lowerScheme.startsWith("urn:uuid:") -> EncryptionSignal(SignalSource.DASH_CONTENT_PROTECTION, null, null, lowerScheme.removePrefix("urn:uuid:"), null, false, laurl,
                    "system ${lowerScheme.removePrefix("urn:uuid:")}${if (pssh) ", cenc:pssh present" else ""}${if (laurl) ", license URL signalled" else ""}")
                else -> EncryptionSignal(SignalSource.DASH_CONTENT_PROTECTION, null, null, null, null, false, laurl, "unrecognised ContentProtection scheme '$scheme'")
            }
        }
        return ManifestInfo("dash-mpd", when { ll -> "ll-dash"; live == true -> "dash-dynamic"; else -> "dash-static" },
            ManifestKind.DASH, live, ll, reps, 0, 0, periods, sets.size, reps, media,
            text.contains("indexRange=") || text.contains("mediaRange="), text.contains("SegmentTemplate") || text.contains("SegmentBase") || text.contains("SegmentList"),
            enc, !complete, issues)
    }

    // ------------------------------------------------------------------ Smooth Streaming ([MS-SSTR])
    fun smooth(text: String, complete: Boolean): ManifestInfo {
        val issues = ArrayList<String>()
        val root = Regex("<SmoothStreamingMedia\\b[^>]*>", RegexOption.DOT_MATCHES_ALL).find(text)?.value
        if (root == null) issues += "no <SmoothStreamingMedia> start tag"
        val live = root?.let { xmlAttr(it, "IsLive")?.equals("true", ignoreCase = true) ?: false }
        val streams = Regex("<StreamIndex\\b[^>]*>", RegexOption.DOT_MATCHES_ALL).findAll(text).toList()
        val media = streams.mapNotNull { xmlAttr(it.value, "Type")?.lowercase() }.toSet()
        val levels = Regex("<QualityLevel\\b").findAll(text).count()
        val enc = Regex("<ProtectionHeader\\b[^>]*>", RegexOption.DOT_MATCHES_ALL).findAll(text).map { m ->
            val sys = xmlAttr(m.value, "SystemID")
            EncryptionSignal(SignalSource.SMOOTH_PROTECTION_HEADER, null, null, sys?.trim('{', '}')?.lowercase(), null, false, false, "ProtectionHeader SystemID=${sys ?: "?"}")
        }.toList()
        return ManifestInfo("smooth-client-manifest", "smooth", ManifestKind.SMOOTH, live, false, levels, streams.size, 0, 0, streams.size, levels, media,
            false, true, enc, !complete, issues)
    }

    // ------------------------------------------------------------------ Adobe HDS (F4M)
    fun hds(text: String, complete: Boolean): ManifestInfo {
        val issues = ArrayList<String>()
        val streamType = Regex("<streamType>\\s*([^<\\s]+)\\s*</streamType>").find(text)?.groupValues?.get(1)?.lowercase()
        val live = when (streamType) { "live" -> true; "recorded" -> false; "liveorrecorded" -> null; null -> null; else -> { issues += "unknown streamType '$streamType'"; null } }
        val medias = Regex("<media\\b").findAll(text).count()
        val enc = Regex("<drmAdditionalHeader\\b").findAll(text).map {
            EncryptionSignal(SignalSource.HDS_DRM_HEADER, null, null, null, "com.adobe.primetime", false, false, "drmAdditionalHeader (Adobe Access / Primetime)")
        }.toList()
        return ManifestInfo("hds-f4m", "hds", ManifestKind.HDS, live, false, medias, 0, 0, 0, 0, medias, if (medias > 0) setOf("video") else emptySet(),
            false, false, enc, !complete, issues)
    }

    fun xmlAttr(tag: String, name: String): String? =
        Regex("(?:^|[\\s<])(?:\\w+:)?$name\\s*=\\s*\"([^\"]*)\"").find(tag)?.groupValues?.get(1)
            ?: Regex("(?:^|[\\s<])(?:\\w+:)?$name\\s*=\\s*'([^']*)'").find(tag)?.groupValues?.get(1)
}
