package com.powerfast.extractors.formats

import com.powerfast.extractors.FormatKind
import com.powerfast.extractors.MediaFormat

enum class CodecFamily(val free: Boolean) { AV1(true), VP9(true), VP8(true), HEVC(false), AVC(false), VVC(false), DOLBY_VISION(false), THEORA(true), MPEG4(false),
    OPUS(true), VORBIS(true), FLAC(true), AAC(false), MP3(true), AC3(false), EAC3(false), DTS(false), ALAC(true), PCM(true), UNKNOWN(false) }

enum class DynamicRange { SDR, HDR10, HLG, DOLBY_VISION, UNKNOWN }

/** Recognition of codec strings (RFC 6381) and resolution classes (B-0312, B-0313). Recognition only: no decoding. */
object CodecInfo {
    fun family(codec: String?): CodecFamily {
        val c = codec?.trim()?.lowercase() ?: return CodecFamily.UNKNOWN
        return when {
            c.startsWith("av01") || c == "av1" -> CodecFamily.AV1
            c.startsWith("vp09") || c.startsWith("vp9") -> CodecFamily.VP9
            c.startsWith("vp08") || c.startsWith("vp8") -> CodecFamily.VP8
            c.startsWith("dvh1") || c.startsWith("dvhe") || c.startsWith("dva1") || c.startsWith("dvav") -> CodecFamily.DOLBY_VISION
            c.startsWith("hvc1") || c.startsWith("hev1") || c == "hevc" || c == "h265" -> CodecFamily.HEVC
            c.startsWith("avc1") || c.startsWith("avc3") || c == "h264" -> CodecFamily.AVC
            c.startsWith("vvc1") || c.startsWith("vvi1") || c == "vvc" || c == "h266" -> CodecFamily.VVC
            c.startsWith("theora") -> CodecFamily.THEORA
            c.startsWith("mp4v") -> CodecFamily.MPEG4
            c.startsWith("opus") -> CodecFamily.OPUS
            c.startsWith("vorbis") -> CodecFamily.VORBIS
            c.startsWith("flac") || c == "fLaC".lowercase() -> CodecFamily.FLAC
            c.startsWith("mp4a.40.34") || c.startsWith("mp4a.69") || c.startsWith("mp4a.6b") || c == "mp3" -> CodecFamily.MP3
            c.startsWith("mp4a") || c == "aac" -> CodecFamily.AAC
            c.startsWith("ec-3") || c == "eac3" -> CodecFamily.EAC3
            c.startsWith("ac-3") || c == "ac3" -> CodecFamily.AC3
            c.startsWith("dts") -> CodecFamily.DTS
            c.startsWith("alac") -> CodecFamily.ALAC
            c.startsWith("pcm") || c.startsWith("lpcm") -> CodecFamily.PCM
            else -> CodecFamily.UNKNOWN
        }
    }

    /**
     * Dynamic range from the codec string where it says so: Dolby Vision sample entries; VP9 profile 2/3
     * and AV1/HEVC 10-bit with PQ (16) or HLG (18) transfer characteristics in the string.
     */
    fun dynamicRange(codec: String?): DynamicRange {
        val c = codec?.trim()?.lowercase() ?: return DynamicRange.UNKNOWN
        val p = c.split('.')
        return when (family(c)) {
            CodecFamily.DOLBY_VISION -> DynamicRange.DOLBY_VISION
            CodecFamily.VP9 -> when { p.size >= 7 && p[6] == "16" -> DynamicRange.HDR10; p.size >= 7 && p[6] == "18" -> DynamicRange.HLG; p.size >= 7 -> DynamicRange.SDR; else -> DynamicRange.UNKNOWN }
            CodecFamily.AV1 -> when { p.size >= 8 && p[7] == "16" -> DynamicRange.HDR10; p.size >= 8 && p[7] == "18" -> DynamicRange.HLG; p.size >= 8 -> DynamicRange.SDR; else -> DynamicRange.UNKNOWN }
            CodecFamily.AVC -> DynamicRange.SDR
            else -> DynamicRange.UNKNOWN
        }
    }

    /** "8K", "4K", "1440p", "1080p", … from the shorter side so portrait video is labelled correctly. */
    fun resolutionLabel(width: Int?, height: Int?): String? {
        val h = when {
            width != null && height != null -> minOf(width, height)
            height != null -> height
            width != null -> width * 9 / 16
            else -> return null
        }
        return when {
            h >= 4320 -> "8K"
            h >= 2160 -> "4K"
            else -> "${h}p"
        }
    }

    fun isFreeContainer(ext: String?): Boolean = ext?.lowercase() in setOf("webm", "mkv", "ogg", "ogv", "oga", "opus", "flac", "weba")
}

/** What this device can decode; formats outside it are hidden, not offered and failed (B-0311). */
data class DeviceSupport(val videoFamilies: Set<CodecFamily>, val audioFamilies: Set<CodecFamily>, val maxHeight: Int? = null, val hdr: Boolean = false) {
    fun supports(f: MediaFormat): Boolean {
        val v = CodecInfo.family(f.vcodec); val a = CodecInfo.family(f.acodec)
        if (f.vcodec != null && v != CodecFamily.UNKNOWN && v !in videoFamilies) return false
        if (f.acodec != null && a != CodecFamily.UNKNOWN && a !in audioFamilies) return false
        if (maxHeight != null && f.height != null && minOf(f.height, f.width ?: f.height) > maxHeight) return false
        if (!hdr && CodecInfo.dynamicRange(f.vcodec).let { it == DynamicRange.DOLBY_VISION }) return false
        return true
    }

    companion object {
        /** Codecs every Android 8+ device must decode (CDD): a safe default when the app has not probed MediaCodecList. */
        val BASELINE = DeviceSupport(setOf(CodecFamily.AVC, CodecFamily.VP8, CodecFamily.VP9, CodecFamily.HEVC, CodecFamily.MPEG4),
            setOf(CodecFamily.AAC, CodecFamily.MP3, CodecFamily.OPUS, CodecFamily.VORBIS, CodecFamily.FLAC, CodecFamily.PCM))
    }
}

/** Filters of the picker (B-0309). */
data class FormatFilter(
    val kinds: Set<FormatKind>? = null,
    val minHeight: Int? = null,
    val maxHeight: Int? = null,
    val exts: Set<String>? = null,
    val videoFamilies: Set<CodecFamily>? = null,
    val language: String? = null,
    val maxSizeBytes: Long? = null,
    val hideUnsupported: DeviceSupport? = null,
) {
    fun accepts(f: MediaFormat): Boolean {
        if (kinds != null && f.kind !in kinds) return false
        if (minHeight != null && (f.height ?: return false) < minHeight) return false
        if (maxHeight != null && f.height != null && f.height > maxHeight) return false
        if (exts != null && f.ext?.lowercase() !in exts) return false
        if (videoFamilies != null && f.hasVideo && CodecInfo.family(f.vcodec) !in videoFamilies) return false
        if (language != null && f.language != null && !langMatches(f.language, language)) return false
        if (maxSizeBytes != null && f.sizeBytes != null && f.sizeBytes > maxSizeBytes) return false
        if (hideUnsupported != null && !hideUnsupported.supports(f)) return false
        return true
    }

    companion object {
        fun langMatches(tag: String, wanted: String): Boolean {
            val a = tag.lowercase().replace('_', '-'); val b = wanted.lowercase().replace('_', '-')
            return a == b || a.substringBefore('-') == b.substringBefore('-')
        }
    }
}

/**
 * Format sorting (B-0299). The sort string is a comma list of keys, best first; a leading '+' prefers
 * smaller values; `res:720` prefers the largest value not above 720; `codec:av1` / `ext:mp4` /
 * `lang:ar` prefer one value. Keys: res, fps, br, size, codec, acodec, ext, lang, hdr, free, proto.
 */
class FormatSort private constructor(private val keys: List<Key>) {
    private class Key(val name: String, val reverse: Boolean, val arg: String?)

    val comparator: Comparator<MediaFormat> = Comparator { a, b ->
        for (k in keys) {
            val c = compare(k, a, b)
            if (c != 0) return@Comparator c
        }
        a.id.compareTo(b.id)
    }

    fun sort(formats: List<MediaFormat>): List<MediaFormat> = formats.sortedWith(comparator)

    private fun number(k: Key, f: MediaFormat): Double? = when (k.name) {
        "res" -> f.height?.toDouble()?.let { h -> minOf(h, f.width?.toDouble() ?: h) }
        "fps" -> f.fps
        "br" -> f.bitrateKbps?.toDouble()
        "size" -> f.sizeBytes?.toDouble()
        else -> null
    }

    private fun score(k: Key, f: MediaFormat): Int = when (k.name) {
        "codec" -> if (k.arg != null) (if (CodecInfo.family(f.vcodec).name.equals(k.arg, true) || f.vcodec?.startsWith(k.arg, true) == true) 1 else 0) else VIDEO_RANK.indexOf(CodecInfo.family(f.vcodec)).let { if (it < 0) 0 else VIDEO_RANK.size - it }
        "acodec" -> if (k.arg != null) (if (CodecInfo.family(f.acodec).name.equals(k.arg, true)) 1 else 0) else AUDIO_RANK.indexOf(CodecInfo.family(f.acodec)).let { if (it < 0) 0 else AUDIO_RANK.size - it }
        "ext" -> if (f.ext.equals(k.arg, true)) 1 else 0
        "lang" -> when { k.arg != null && f.language != null && FormatFilter.langMatches(f.language, k.arg) -> 2; f.originalAudio == true -> 1; else -> 0 }
        "hdr" -> if (CodecInfo.dynamicRange(f.vcodec).let { it != DynamicRange.SDR && it != DynamicRange.UNKNOWN }) 1 else 0
        "free" -> (if (CodecInfo.isFreeContainer(f.ext)) 1 else 0) + (if (f.vcodec == null || CodecInfo.family(f.vcodec).free) 1 else 0)
        "proto" -> when (f.kind) { FormatKind.MANIFEST_HLS, FormatKind.MANIFEST_DASH -> 0; else -> if (f.url.startsWith("https:")) 2 else 1 }
        else -> 0
    }

    private fun compare(k: Key, a: MediaFormat, b: MediaFormat): Int {
        if (k.name in NUMERIC) {
            val x = number(k, a); val y = number(k, b)
            if (x == null && y == null) return 0
            if (x == null) return 1
            if (y == null) return -1
            val limit = k.arg?.toDoubleOrNull()
            if (limit != null) {
                val xo = x > limit; val yo = y > limit
                if (xo != yo) return if (xo) 1 else -1
                return if (xo) x.compareTo(y) else y.compareTo(x)
            }
            return if (k.reverse) x.compareTo(y) else y.compareTo(x)
        }
        val c = score(k, b).compareTo(score(k, a))
        return if (k.reverse) -c else c
    }

    companion object {
        private val NUMERIC = setOf("res", "fps", "br", "size")
        private val ALL = NUMERIC + setOf("codec", "acodec", "ext", "lang", "hdr", "free", "proto")
        private val VIDEO_RANK = listOf(CodecFamily.AV1, CodecFamily.VVC, CodecFamily.HEVC, CodecFamily.DOLBY_VISION, CodecFamily.VP9, CodecFamily.AVC, CodecFamily.VP8, CodecFamily.MPEG4, CodecFamily.THEORA)
        private val AUDIO_RANK = listOf(CodecFamily.FLAC, CodecFamily.ALAC, CodecFamily.PCM, CodecFamily.OPUS, CodecFamily.VORBIS, CodecFamily.AAC, CodecFamily.EAC3, CodecFamily.AC3, CodecFamily.DTS, CodecFamily.MP3)
        const val DEFAULT = "res,fps,hdr,codec,br,size,proto"

        fun parse(spec: String): FormatSort {
            val keys = spec.split(',').map { it.trim() }.filter { it.isNotEmpty() }.map { raw ->
                val reverse = raw.startsWith("+")
                val body = raw.removePrefix("+")
                val name = body.substringBefore(':').lowercase()
                require(name in ALL) { "unknown sort key '$name'" }
                Key(name, reverse, body.substringAfter(':', "").ifEmpty { null })
            }
            require(keys.size <= 12) { "too many sort keys" }
            return FormatSort(keys)
        }
    }
}

/** Ready-made choices of the picker (B-0300, B-0306). */
enum class Preset(val expression: String, val sort: String) {
    BEST("bv*+ba/b", FormatSort.DEFAULT),
    BALANCED_1080("bv*[height<=1080]+ba/b[height<=1080]/b", "res:1080,fps,codec:avc,br"),
    DATA_SAVER_480("bv*[height<=480]+ba/b[height<=480]/w", "res:480,+br"),
    MOST_COMPATIBLE_MP4("b[ext=mp4]/bv*[ext=mp4]+ba[ext=m4a]/b", "ext:mp4,res:1080,codec:avc"),
    FREE_FORMATS("bv*+ba/b", "free,res,fps,br"),
    AUDIO_ONLY("ba/b", "acodec,br"),
    VIDEO_ONLY_MUTE("bv/b", FormatSort.DEFAULT),
    SMALLEST("w", "+size,+br,+res"),
}
