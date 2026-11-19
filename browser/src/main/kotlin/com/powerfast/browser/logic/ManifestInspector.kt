package com.powerfast.browser.logic

import com.powerfast.streams.model.StreamPolicy

/**
 * Protection status of a captured item.
 * DRM: EME/Widevine/PlayReady/FairPlay (SAMPLE-AES*, a key format other than identity, skd:// keys, DASH
 * ContentProtection) — never offered; no circumvention of any kind. ENCRYPTED: plain HLS AES-128 with an
 * identity key served by the playlist's own key URI — offered only while the shared D-106 policy flag
 * [StreamPolicy.CLEAR_KEY_AES128] is on (the same flag :streams uses), so browser and streams agree.
 */
enum class Protection { NONE, DRM, ENCRYPTED, UNKNOWN;
    val downloadable: Boolean get() = this == NONE || (this == ENCRYPTED && StreamPolicy.CLEAR_KEY_AES128)
}

/**
 * The seven classes of D-105 §7.5. Ordinary encryption, access authentication and commercial DRM are kept apart.
 * Offered: UNENCRYPTED, AUTH_REQUIRED (with the user's cookie consent) and, under D-106, ENCRYPTED_AUTHORIZED_KEY.
 */
enum class DrmClass {
    UNENCRYPTED,
    ENCRYPTED_AUTHORIZED_KEY,   // plain HLS AES-128, key served to the session; offered only under D-106 (StreamPolicy.CLEAR_KEY_AES128)
    DRM_PROTECTED,              // CENC / SAMPLE-AES / ContentProtection in the manifest
    REQUIRES_LICENSE,           // the page asked for an EME key system (licence exchange)
    AUTH_REQUIRED,              // the server wants a signed-in session (401/403 on inspection)
    UNSUPPORTED_ENCRYPTION,     // an encryption method we do not know
    UNKNOWN;                    // not inspected yet or inspection failed for another reason

    val offerable: Boolean get() = this == UNENCRYPTED || this == AUTH_REQUIRED ||
        (this == ENCRYPTED_AUTHORIZED_KEY && StreamPolicy.CLEAR_KEY_AES128)
}

data class Track(val type: String, val language: String?, val name: String?, val uri: String?)

data class Variant(
    val bandwidth: Long? = null,
    val width: Int? = null,
    val height: Int? = null,
    val codecs: String? = null,
    val uri: String? = null,
    val audioOnly: Boolean = false,
    val frameRate: Double? = null,
) {
    /** "1080p", "720p" or a bitrate label. */
    val label: String get() = when {
        height != null && height > 0 -> "${height}p"
        bandwidth != null -> "${(bandwidth + 500) / 1000} kb/s"
        else -> "?"
    }
}

data class ManifestInfo(
    val kind: MediaKind,
    val protection: Protection,
    val drmSystems: Set<String>,
    val variants: List<Variant>,
    val isMaster: Boolean,
    val isLive: Boolean,
    val durationSeconds: Double?,
    val audioTracks: List<Track> = emptyList(),
    val subtitleTracks: List<Track> = emptyList(),
    val unknownMethod: String? = null,
) {
    val codecs: List<String> get() = variants.flatMap { v -> v.codecs?.split(',')?.map { it.trim() }.orEmpty() }.filter { it.isNotEmpty() }.distinct()
    val bestFrameRate: Double? get() = variants.mapNotNull { it.frameRate }.maxOrNull()
    val bestHeight: Int? get() = variants.mapNotNull { it.height }.maxOrNull()
    /** Rough size of the best variant when duration and bitrate are known. */
    val estimatedBytes: Long? get() {
        val d = durationSeconds ?: return null
        val bw = variants.mapNotNull { it.bandwidth }.maxOrNull() ?: return null
        return (bw / 8.0 * d).toLong()
    }
}

object ManifestInspector {
    private val ATTR = Regex("([A-Z0-9-]+)=(\"[^\"]*\"|[^,]*)")
    private val XML_ATTR = Regex("([A-Za-z_:][A-Za-z0-9_:.-]*)\\s*=\\s*(\"[^\"]*\"|'[^']*')")
    private val CONTENT_PROTECTION = Regex("<(?:[A-Za-z0-9_]+:)?ContentProtection\\b([^>]*)>")
    private val REPRESENTATION = Regex("<(?:[A-Za-z0-9_]+:)?Representation\\b([^>]*)>")
    private val ADAPTATION = Regex("<(?:[A-Za-z0-9_]+:)?AdaptationSet\\b([^>]*)>")
    private val MPD = Regex("<(?:[A-Za-z0-9_]+:)?MPD\\b([^>]*)>")
    private val COMMENT = Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL)
    private val PSSH = Regex("<(?:[A-Za-z0-9_]+:)?pssh\\b", RegexOption.IGNORE_CASE)

    /** Known DRM system ids (DASH-IF registry) and HLS key formats. */
    val DRM_SYSTEMS: Map<String, String> = mapOf(
        "edef8ba9-79d6-4ace-a3c8-27dcd51d21ed" to "Widevine",
        "9a04f079-9840-4286-ab92-e65be0885f95" to "PlayReady",
        "94ce86fb-07ff-4f43-adb8-93d2fa968ca2" to "FairPlay",
        "e2719d58-a985-b3c9-781a-b030af78d30e" to "ClearKey",
        "1077efec-c0b2-4d02-ace3-3c1e52e2fb4b" to "ClearKey",
        "f239e769-efa3-4850-9c16-a903c6932efb" to "Adobe Primetime",
        "5e629af5-38da-4063-8977-97ffbd9902d4" to "Marlin",
        "com.widevine" to "Widevine",
        "com.widevine.alpha" to "Widevine",
        "com.apple.streamingkeydelivery" to "FairPlay",
        "com.microsoft.playready" to "PlayReady",
        "urn:mpeg:dash:mp4protection:2011" to "CENC",
    )

    fun inspect(kind: MediaKind, text: String): ManifestInfo? = when (kind) {
        MediaKind.HLS -> inspectHls(text)
        MediaKind.DASH -> inspectDash(text)
        else -> null
    }

    /** Null when the text is not an HLS playlist. */
    fun inspectHls(text: String): ManifestInfo? {
        val lines = text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (lines.isEmpty() || !lines.first().removePrefix("\uFEFF").startsWith("#EXTM3U")) return null
        var protection = Protection.NONE
        val systems = linkedSetOf<String>()
        val variants = ArrayList<Variant>()
        var master = false
        var duration = 0.0
        var sawExtinf = false
        var ended = false
        var unknown: String? = null
        val audio = ArrayList<Track>()
        val subs = ArrayList<Track>()
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            when {
                line.startsWith("#EXT-X-KEY:") || line.startsWith("#EXT-X-SESSION-KEY:") -> {
                    val a = attrs(line.substringAfter(':'))
                    val p = classifyHlsKey(a["METHOD"], a["KEYFORMAT"], a["URI"])
                    if (p == Protection.UNKNOWN) { unknown = a["METHOD"]; if (protection == Protection.NONE || protection == Protection.ENCRYPTED) protection = p }
                    else if (p != Protection.NONE) {
                        if (p == Protection.DRM || protection == Protection.NONE) protection = p
                        val fmt = a["KEYFORMAT"]?.lowercase()
                        val uri = a["URI"]?.lowercase()
                        when {
                            fmt != null && fmt != "identity" -> systems.add(systemName(fmt))
                            uri != null && uri.startsWith("skd://") -> systems.add("FairPlay")
                            p == Protection.DRM -> systems.add("SAMPLE-AES")
                        }
                    }
                }
                line.startsWith("#EXT-X-STREAM-INF:") -> {
                    master = true
                    val a = attrs(line.substringAfter(':'))
                    val uri = lines.drop(i + 1).firstOrNull { !it.startsWith("#") }
                    val (w, h) = resolution(a["RESOLUTION"])
                    val codecs = a["CODECS"]
                    variants.add(Variant(a["BANDWIDTH"]?.toLongOrNull(), w, h, codecs, uri, audioOnly = h == null && codecs != null && !codecs.contains("avc") && !codecs.contains("hvc") && !codecs.contains("hev") && !codecs.contains("vp0") && !codecs.contains("av01"), frameRate = a["FRAME-RATE"]?.toDoubleOrNull()))
                }
                line.startsWith("#EXT-X-MEDIA:") -> {
                    val a = attrs(line.substringAfter(':'))
                    val t = Track(a["TYPE"].orEmpty(), a["LANGUAGE"], a["NAME"], a["URI"])
                    when (a["TYPE"]?.uppercase()) {
                        "AUDIO" -> audio.add(t)
                        "SUBTITLES", "CLOSED-CAPTIONS" -> subs.add(t)
                    }
                }
                line.startsWith("#EXTINF:") -> {
                    sawExtinf = true
                    duration += line.substringAfter(':').substringBefore(',').trim().toDoubleOrNull() ?: 0.0
                }
                line.startsWith("#EXT-X-ENDLIST") -> ended = true
            }
            i++
        }
        return ManifestInfo(
            kind = MediaKind.HLS,
            protection = protection,
            drmSystems = systems,
            variants = variants.sortedByDescending { it.height ?: 0 },
            isMaster = master,
            isLive = !master && sawExtinf && !ended,
            durationSeconds = if (sawExtinf && ended) duration else null,
            audioTracks = audio,
            subtitleTracks = subs,
            unknownMethod = unknown,
        )
    }

    fun classifyHlsKey(method: String?, keyFormat: String?, uri: String?): Protection {
        val m = method?.trim()?.uppercase() ?: return Protection.NONE
        if (m == "NONE") return Protection.NONE
        val fmt = keyFormat?.trim()?.lowercase()
        if (m.startsWith("SAMPLE-AES")) return Protection.DRM
        if (fmt != null && fmt != "identity") return Protection.DRM
        if (uri != null && uri.trim().lowercase().startsWith("skd://")) return Protection.DRM
        return if (m == "AES-128") Protection.ENCRYPTED else Protection.UNKNOWN // unknown method: never offered
    }

    /** Null when the text is not a DASH MPD. */
    fun inspectDash(raw: String): ManifestInfo? {
        val text = COMMENT.replace(raw, "")
        val mpd = MPD.find(text) ?: return null
        val mpdAttrs = xmlAttrs(mpd.groupValues[1])
        val systems = linkedSetOf<String>()
        var protected = false
        for (cp in CONTENT_PROTECTION.findAll(text)) {
            protected = true
            val scheme = xmlAttrs(cp.groupValues[1])["schemeIdUri"]?.lowercase()?.removePrefix("urn:uuid:")
            systems.add(scheme?.let { systemName(it) } ?: "CENC")
        }
        if (!protected && PSSH.containsMatchIn(text)) { protected = true; systems.add("CENC") }
        val variants = ArrayList<Variant>()
        // Representation attributes may be inherited from the enclosing AdaptationSet; approximate by
        // tracking the last AdaptationSet seen before each Representation.
        val sets = ADAPTATION.findAll(text).map { it.range.first to xmlAttrs(it.groupValues[1]) }.toList()
        for (r in REPRESENTATION.findAll(text)) {
            val a = xmlAttrs(r.groupValues[1])
            val parent = sets.lastOrNull { it.first < r.range.first }?.second.orEmpty()
            val mime = (a["mimeType"] ?: parent["mimeType"] ?: parent["contentType"] ?: "").lowercase()
            val w = (a["width"] ?: parent["width"])?.toIntOrNull()
            val h = (a["height"] ?: parent["height"])?.toIntOrNull()
            if (mime.startsWith("text") || mime.contains("ttml") || mime.contains("vtt") || (parent["contentType"] ?: "") == "text") continue
            variants.add(Variant(a["bandwidth"]?.toLongOrNull(), w, h, a["codecs"] ?: parent["codecs"], a["id"], audioOnly = mime.startsWith("audio") || (h == null && mime.contains("audio")), frameRate = frameRate(a["frameRate"] ?: parent["frameRate"])))
        }
        val audio = ArrayList<Track>()
        val subs = ArrayList<Track>()
        for ((_, a) in sets) {
            val mime = (a["mimeType"] ?: "").lowercase()
            val ct = (a["contentType"] ?: "").lowercase()
            when {
                ct == "audio" || mime.startsWith("audio") -> audio.add(Track("AUDIO", a["lang"], a["label"], null))
                ct == "text" || mime.startsWith("text") || mime.contains("ttml") || mime.contains("vtt") -> subs.add(Track("SUBTITLES", a["lang"], a["label"], null))
            }
        }
        val live = mpdAttrs["type"].equals("dynamic", ignoreCase = true)
        return ManifestInfo(
            kind = MediaKind.DASH,
            protection = if (protected) Protection.DRM else Protection.NONE,
            drmSystems = systems,
            variants = variants.sortedByDescending { it.height ?: 0 },
            isMaster = true,
            isLive = live,
            durationSeconds = if (live) null else isoDuration(mpdAttrs["mediaPresentationDuration"]),
            audioTracks = audio,
            subtitleTracks = subs,
        )
    }

    fun systemName(idOrFormat: String): String = DRM_SYSTEMS[idOrFormat.lowercase().removePrefix("urn:uuid:")] ?: idOrFormat

    fun attrs(list: String): Map<String, String> =
        ATTR.findAll(list).associate { it.groupValues[1] to it.groupValues[2].trim().removeSurrounding("\"") }

    private fun xmlAttrs(list: String): Map<String, String> =
        XML_ATTR.findAll(list).associate { it.groupValues[1].substringAfter(':') to it.groupValues[2].substring(1, it.groupValues[2].length - 1) }

    private fun resolution(v: String?): Pair<Int?, Int?> {
        val parts = v?.lowercase()?.split('x') ?: return null to null
        return parts.getOrNull(0)?.toIntOrNull() to parts.getOrNull(1)?.toIntOrNull()
    }

    /** "25", "30000/1001" -> fps. */
    fun frameRate(v: String?): Double? {
        if (v.isNullOrBlank()) return null
        val parts = v.split('/')
        val n = parts[0].toDoubleOrNull() ?: return null
        val d = parts.getOrNull(1)?.toDoubleOrNull() ?: 1.0
        return if (d > 0) n / d else null
    }

    /** ISO-8601 duration such as PT1H2M3.5S (days accepted). */
    fun isoDuration(v: String?): Double? {
        val m = Regex("^P(?:(\\d+(?:\\.\\d+)?)D)?(?:T(?:(\\d+(?:\\.\\d+)?)H)?(?:(\\d+(?:\\.\\d+)?)M)?(?:(\\d+(?:\\.\\d+)?)S)?)?$").find(v?.trim() ?: return null) ?: return null
        val (d, h, mi, s) = m.destructured
        return (d.toDoubleOrNull() ?: 0.0) * 86400 + (h.toDoubleOrNull() ?: 0.0) * 3600 + (mi.toDoubleOrNull() ?: 0.0) * 60 + (s.toDoubleOrNull() ?: 0.0)
    }
}
