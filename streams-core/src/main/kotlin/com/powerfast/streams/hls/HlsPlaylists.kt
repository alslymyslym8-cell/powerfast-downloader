package com.powerfast.streams.hls

import com.powerfast.streams.model.ByteRange
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamRefusedException
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** Resolves [ref] against [base] (RFC 3986). Non-http references (skd:, data:) are returned unchanged. */
internal fun resolveUrl(base: String, ref: String): String {
    val r = ref.trim()
    val scheme = Regex("^([A-Za-z][A-Za-z0-9+.-]*):").find(r)?.groupValues?.get(1)
    if (scheme != null) {
        // Absolute reference. http(s) is normalised by HttpUrl; other schemes (skd:, data:, urn:) stay as written.
        return if (scheme.equals("http", true) || scheme.equals("https", true)) r.toHttpUrlOrNull()?.toString() ?: r else r
    }
    return base.toHttpUrlOrNull()?.resolve(r)?.toString() ?: r
}

/** EXT-X-KEY / EXT-X-SESSION-KEY. [iv] null = derive from the media sequence number (RFC 8216 §5.2). */
class HlsKey(
    val method: String,
    val uri: String?,
    val iv: ByteArray?,
    val keyFormat: String?,
    val keyFormatVersions: String?,
) {
    override fun toString(): String = "HlsKey(method=$method, keyFormat=$keyFormat, uri=$uri)"
}

data class HlsMap(val uri: String, val byteRange: ByteRange?)

data class HlsSegment(
    val uri: String,
    val durationSec: Double,
    val title: String?,
    val byteRange: ByteRange?,
    /** An EXT-X-DISCONTINUITY tag precedes this segment. */
    val discontinuity: Boolean,
    val discontinuitySequence: Long,
    val mediaSequence: Long,
    /** Key in effect (null or METHOD=NONE = clear). */
    val key: HlsKey?,
    val map: HlsMap?,
    val gap: Boolean,
)

data class HlsVariantStream(
    val uri: String,
    val bandwidth: Long?,
    val averageBandwidth: Long?,
    val width: Int?,
    val height: Int?,
    val codecs: String?,
    val frameRate: Double?,
    val audioGroup: String?,
    val subtitleGroup: String?,
    val videoGroup: String?,
    val hdcpLevel: String?,
)

data class HlsMedia(
    val type: String,
    val groupId: String,
    val name: String?,
    val language: String?,
    val uri: String?,
    val isDefault: Boolean,
    val autoselect: Boolean,
    val forced: Boolean,
    val channels: String?,
    val characteristics: String?,
)

sealed class HlsPlaylist {
    abstract val baseUrl: String
}

data class HlsMasterPlaylist(
    override val baseUrl: String,
    val variants: List<HlsVariantStream>,
    val media: List<HlsMedia>,
    val sessionKeys: List<HlsKey>,
    val iFrameVariantCount: Int,
    /** EXT-X-DEFINE variables of the master; media playlists may IMPORT them (RFC 8216bis §4.4.2.3). */
    val defines: Map<String, String> = emptyMap(),
) : HlsPlaylist()

data class HlsMediaPlaylist(
    override val baseUrl: String,
    val targetDurationSec: Double?,
    val mediaSequence: Long,
    val discontinuitySequence: Long,
    val segments: List<HlsSegment>,
    val endList: Boolean,
    /** VOD, EVENT or null. */
    val playlistType: String?,
    /** Every key tag seen, in order (for DRM classification). */
    val keys: List<HlsKey>,
    val iFramesOnly: Boolean,
) : HlsPlaylist() {
    /** RFC 8216 §6.2.1: a playlist without EXT-X-ENDLIST may still grow (live or event). */
    val live: Boolean get() = !endList && playlistType != "VOD"

    val durationSec: Double get() = segments.sumOf { it.durationSec }
}

/**
 * HLS playlist parser (RFC 8216 / draft-pantos-hls-rfc8216bis): master and media playlists, alternate
 * renditions (EXT-X-MEDIA), init sections (EXT-X-MAP), byte ranges, discontinuities, keys, gaps,
 * EXT-X-ENDLIST vs live. Unknown tags are ignored (§4.1). Variable substitution (EXT-X-DEFINE) is applied for
 * NAME/VALUE, QUERYPARAM (from the playlist URL's query) and IMPORT (from the master's variables, [parse] imports).
 */
object HlsParser {
    private const val MAX_LINES = 2_000_000

    fun parse(text: String, baseUrl: String, imports: Map<String, String> = emptyMap()): HlsPlaylist {
        val lines = text.removePrefix("﻿").lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (lines.isEmpty() || lines.first() != "#EXTM3U") {
            throw StreamRefusedException(RefusalReason.NOT_A_STREAM, "not an HLS playlist (no #EXTM3U)")
        }
        if (lines.size > MAX_LINES) throw StreamRefusedException(RefusalReason.MALFORMED, "playlist too large")
        val defines = HashMap<String, String>()
        val isMaster = lines.any { it.startsWith("#EXT-X-STREAM-INF") }
        return if (isMaster) parseMaster(lines, baseUrl, defines, imports) else parseMedia(lines, baseUrl, defines, imports)
    }

    private fun substitute(s: String, defines: Map<String, String>): String {
        if (defines.isEmpty() || !s.contains("{$")) return s
        return Regex("\\{\\$([A-Za-z0-9_-]+)}").replace(s) { m -> defines[m.groupValues[1]] ?: m.value }
    }

    private fun define(line: String, base: String, defines: MutableMap<String, String>, imports: Map<String, String>) {
        val a = AttributeList.parse(line.substringAfter(':'))
        a["NAME"]?.let { name -> a["VALUE"]?.let { defines[name] = it }; return }
        a["QUERYPARAM"]?.let { q -> queryParam(base, q)?.let { defines[q] = it }; return }
        a["IMPORT"]?.let { i -> imports[i]?.let { defines[i] = it } }
    }

    /** Value of query parameter [name] of [url] (decoded), or null. */
    internal fun queryParam(url: String, name: String): String? {
        val q = url.substringBefore('#').substringAfter('?', "")
        if (q.isEmpty()) return null
        return q.split('&').firstNotNullOfOrNull { p ->
            val k = p.substringBefore('=')
            if (k == name) runCatching { java.net.URLDecoder.decode(p.substringAfter('=', ""), "UTF-8") }.getOrNull() else null
        }
    }

    private fun parseMaster(lines: List<String>, base: String, defines: MutableMap<String, String>, imports: Map<String, String>): HlsMasterPlaylist {
        val variants = ArrayList<HlsVariantStream>()
        val media = ArrayList<HlsMedia>()
        val sessionKeys = ArrayList<HlsKey>()
        var iFrames = 0
        var pending: AttributeList? = null
        for (raw in lines) {
            val line = substitute(raw, defines)
            when {
                line.startsWith("#EXT-X-DEFINE:") -> define(raw, base, defines, imports)
                line.startsWith("#EXT-X-STREAM-INF:") -> pending = AttributeList.parse(line.substringAfter(':'))
                line.startsWith("#EXT-X-I-FRAME-STREAM-INF") -> iFrames++
                line.startsWith("#EXT-X-MEDIA:") -> {
                    val a = AttributeList.parse(line.substringAfter(':'))
                    val type = a["TYPE"] ?: continue
                    val group = a["GROUP-ID"] ?: continue
                    media += HlsMedia(
                        type = type,
                        groupId = group,
                        name = a["NAME"],
                        language = a["LANGUAGE"],
                        uri = a["URI"]?.let { resolveUrl(base, it) },
                        isDefault = a["DEFAULT"] == "YES",
                        autoselect = a["AUTOSELECT"] == "YES",
                        forced = a["FORCED"] == "YES",
                        channels = a["CHANNELS"],
                        characteristics = a["CHARACTERISTICS"],
                    )
                }
                line.startsWith("#EXT-X-SESSION-KEY:") -> sessionKeys += parseKey(line, base)
                line.startsWith("#") -> Unit
                else -> {
                    val a = pending ?: continue
                    pending = null
                    val res = a["RESOLUTION"]?.lowercase()?.split('x')
                    variants += HlsVariantStream(
                        uri = resolveUrl(base, line),
                        bandwidth = a["BANDWIDTH"]?.toLongOrNull(),
                        averageBandwidth = a["AVERAGE-BANDWIDTH"]?.toLongOrNull(),
                        width = res?.getOrNull(0)?.toIntOrNull(),
                        height = res?.getOrNull(1)?.toIntOrNull(),
                        codecs = a["CODECS"],
                        frameRate = a["FRAME-RATE"]?.toDoubleOrNull(),
                        audioGroup = a["AUDIO"],
                        subtitleGroup = a["SUBTITLES"]?.takeIf { it != "NONE" },
                        videoGroup = a["VIDEO"],
                        hdcpLevel = a["HDCP-LEVEL"],
                    )
                }
            }
        }
        return HlsMasterPlaylist(base, variants, media, sessionKeys, iFrames, defines.toMap())
    }

    internal fun parseKey(line: String, base: String): HlsKey {
        val a = AttributeList.parse(line.substringAfter(':'))
        val method = a["METHOD"] ?: "NONE"
        return HlsKey(
            method = method.uppercase(),
            uri = a["URI"]?.let { resolveUrl(base, it) },
            iv = a["IV"]?.let { parseIv(it) },
            keyFormat = a["KEYFORMAT"],
            keyFormatVersions = a["KEYFORMATVERSIONS"],
        )
    }

    /** IV is a 0x-prefixed hexadecimal of 128 bits; shorter values are left-padded with zeros. */
    internal fun parseIv(v: String): ByteArray {
        val hex = v.trim().removePrefix("0x").removePrefix("0X")
        if (hex.isEmpty() || hex.length > 32 || !hex.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) {
            throw StreamRefusedException(RefusalReason.MALFORMED, "bad IV")
        }
        val padded = hex.padStart(32, '0')
        return ByteArray(16) { i -> padded.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
    }

    /**
     * `n[@o]`; without `@o` the range starts where the previous range of the same resource ended, or at 0 for
     * the first range of a resource (as players do; RFC 8216 leaves that case undefined).
     */
    private fun parseByteRange(spec: String, previousEnd: Long?): ByteRange {
        val len = spec.substringBefore('@').trim().toLongOrNull()
        val off = if (spec.contains('@')) spec.substringAfter('@').trim().toLongOrNull() else (previousEnd ?: 0L)
        if (len == null || len <= 0 || off == null || off < 0) {
            throw StreamRefusedException(RefusalReason.MALFORMED, "bad EXT-X-BYTERANGE '$spec'")
        }
        return ByteRange(off, len)
    }

    private fun parseMedia(lines: List<String>, base: String, defines: MutableMap<String, String>, imports: Map<String, String>): HlsMediaPlaylist {
        var target: Double? = null
        var mediaSeq = 0L
        var discSeq = 0L
        var endList = false
        var type: String? = null
        var iFramesOnly = false
        val segments = ArrayList<HlsSegment>()
        val keys = ArrayList<HlsKey>()

        var key: HlsKey? = null
        var map: HlsMap? = null
        var duration: Double? = null
        var title: String? = null
        var pendingRange: String? = null
        var discontinuity = false
        var gap = false
        var discCount = 0L
        // last byte-range end per resource, for ranges without an explicit offset
        val lastEnd = HashMap<String, Long>()

        for (raw in lines) {
            val line = substitute(raw, defines)
            when {
                line.startsWith("#EXT-X-DEFINE:") -> define(raw, base, defines, imports)
                line.startsWith("#EXT-X-TARGETDURATION:") -> target = line.substringAfter(':').trim().toDoubleOrNull()
                line.startsWith("#EXT-X-MEDIA-SEQUENCE:") -> mediaSeq = line.substringAfter(':').trim().toLongOrNull() ?: 0
                line.startsWith("#EXT-X-DISCONTINUITY-SEQUENCE:") -> discSeq = line.substringAfter(':').trim().toLongOrNull() ?: 0
                line == "#EXT-X-ENDLIST" -> endList = true
                line.startsWith("#EXT-X-PLAYLIST-TYPE:") -> type = line.substringAfter(':').trim().uppercase()
                line == "#EXT-X-I-FRAMES-ONLY" -> iFramesOnly = true
                line == "#EXT-X-DISCONTINUITY" -> { discontinuity = true; discCount++ }
                line == "#EXT-X-GAP" -> gap = true
                line.startsWith("#EXTINF:") -> {
                    val v = line.substringAfter(':')
                    duration = v.substringBefore(',').trim().toDoubleOrNull()
                        ?: throw StreamRefusedException(RefusalReason.MALFORMED, "bad EXTINF '$line'")
                    title = v.substringAfter(',', "").trim().ifEmpty { null }
                }
                line.startsWith("#EXT-X-BYTERANGE:") -> pendingRange = line.substringAfter(':')
                line.startsWith("#EXT-X-KEY:") -> {
                    val k = parseKey(line, base)
                    keys += k
                    // Several EXT-X-KEY tags in a row with different KEYFORMATs describe one key; any DRM one
                    // is caught by the classifier through [keys]. The segment keeps the last tag.
                    key = if (k.method == "NONE") null else k
                }
                line.startsWith("#EXT-X-MAP:") -> {
                    val a = AttributeList.parse(line.substringAfter(':'))
                    val uri = a["URI"]?.let { resolveUrl(base, it) }
                        ?: throw StreamRefusedException(RefusalReason.MALFORMED, "EXT-X-MAP without URI")
                    map = HlsMap(uri, a["BYTERANGE"]?.let { parseByteRange(it, 0) })
                }
                line.startsWith("#") -> Unit
                else -> {
                    val d = duration ?: throw StreamRefusedException(RefusalReason.MALFORMED, "segment without EXTINF: $line")
                    val uri = resolveUrl(base, line)
                    val range = pendingRange?.let { parseByteRange(it, lastEnd[uri]) }
                    if (range != null) lastEnd[uri] = range.offset + range.length
                    segments += HlsSegment(
                        uri = uri,
                        durationSec = d,
                        title = title,
                        byteRange = range,
                        discontinuity = discontinuity,
                        discontinuitySequence = discSeq + discCount,
                        mediaSequence = mediaSeq + segments.size,
                        key = key,
                        map = map,
                        gap = gap,
                    )
                    duration = null
                    title = null
                    pendingRange = null
                    discontinuity = false
                    gap = false
                }
            }
        }
        return HlsMediaPlaylist(base, target, mediaSeq, discSeq, segments, endList, type, keys, iFramesOnly)
    }
}

/** RFC 8216 §4.2 attribute list: `NAME=value,NAME="quoted, value"`. Quotes are removed. */
class AttributeList private constructor(private val map: Map<String, String>) {
    operator fun get(name: String): String? = map[name]

    val names: Set<String> get() = map.keys

    companion object {
        fun parse(s: String): AttributeList {
            val out = LinkedHashMap<String, String>()
            var i = 0
            val n = s.length
            while (i < n) {
                while (i < n && (s[i] == ',' || s[i] == ' ')) i++
                val eq = s.indexOf('=', i)
                if (eq < 0) break
                val name = s.substring(i, eq).trim()
                i = eq + 1
                val value: String
                if (i < n && s[i] == '"') {
                    val close = s.indexOf('"', i + 1)
                    if (close < 0) {
                        value = s.substring(i + 1)
                        i = n
                    } else {
                        value = s.substring(i + 1, close)
                        i = close + 1
                    }
                    while (i < n && s[i] != ',') i++
                } else {
                    val comma = s.indexOf(',', i).let { if (it < 0) n else it }
                    value = s.substring(i, comma).trim()
                    i = comma
                }
                if (name.isNotEmpty()) out[name.uppercase()] = value
            }
            return AttributeList(out)
        }
    }
}
