package com.powerfast.media.core.subtitle

import java.nio.charset.Charset
import kotlin.math.roundToLong

enum class SubtitleFormat(val extension: String, val mime: String, val writable: Boolean) {
    SRT("srt", "application/x-subrip", true),
    WEBVTT("vtt", "text/vtt", true),
    ASS("ass", "text/x-ass", false),
    SSA("ssa", "text/x-ssa", false),
    TTML("ttml", "application/ttml+xml", false),
    LRC("lrc", "application/x-lrc", true),
    SBV("sbv", "text/x-sbv", true),
    /** MicroDVD: frame-based `{start}{end}text`; needs a frame rate (from the file's `{1}{1}fps` line or the caller). */
    MICRODVD("sub", "text/x-microdvd", false),
    SAMI("smi", "application/x-sami", false),
}

/**
 * One cue. [text] is plain text with line breaks as '\n'; the only markup kept is `<i>`, `<b>`
 * and `<u>` (what SRT and WebVTT share). Positioning, colours, fonts and karaoke are dropped on parse.
 */
data class Cue(val startMs: Long, val endMs: Long, val text: String)

data class SubtitleDocument(
    val format: SubtitleFormat,
    val cues: List<Cue>,
    val metadata: Map<String, String> = emptyMap(),
    /** What was dropped or repaired while parsing. */
    val notes: List<String> = emptyList(),
)

class SubtitleException(message: String) : Exception(message)

data class ConversionResult(
    val text: String,
    val from: SubtitleFormat,
    val to: SubtitleFormat,
    val cueCount: Int,
    val detectedCharset: Charset,
    val charsetConfidence: Double,
    val notes: List<String>,
) {
    /** Output is always UTF-8 without a byte-order mark. */
    fun bytes(): ByteArray = text.toByteArray(Charsets.UTF_8)
}

/**
 * Subtitle conversion (Directive §3.7, §10): SRT ↔ WebVTT, ASS/SSA → SRT/WebVTT, TTML → SRT/WebVTT,
 * LRC and SBV both ways, MicroDVD and SAMI → any writer, with timing shift. Writers exist for SRT,
 * WebVTT, LRC and SBV; ASS, SSA, TTML, MicroDVD and SAMI are read-only.
 */
object Subtitles {
    fun detect(text: String): SubtitleFormat? {
        val t = text.trimStart('\uFEFF', ' ', '\t', '\r', '\n')
        val head = t.take(4096)
        return when {
            head.startsWith("WEBVTT") -> SubtitleFormat.WEBVTT
            head.startsWith("[Script Info]", ignoreCase = true) || Regex("(?m)^\\[V4\\+? Styles\\]", RegexOption.IGNORE_CASE).containsMatchIn(head) || Regex("(?m)^Dialogue:").containsMatchIn(head) ->
                if (Regex("(?mi)^ScriptType:\\s*v4\\.00\\s*$").containsMatchIn(head) || (head.contains("[V4 Styles]", true) && !head.contains("[V4+ Styles]", true))) SubtitleFormat.SSA else SubtitleFormat.ASS
            head.startsWith("<") && Regex("<tt[\\s>]").containsMatchIn(head) -> SubtitleFormat.TTML
            Regex("(?m)^\\d{1,3}:\\d{2}:\\d{2}[.,]\\d{1,3}\\s*-->").containsMatchIn(head) -> SubtitleFormat.SRT
            Regex("(?m)^\\d{1,2}:\\d{2}:\\d{2}\\.\\d{3},\\d{1,2}:\\d{2}:\\d{2}\\.\\d{3}\\s*$").containsMatchIn(head) -> SubtitleFormat.SBV
            Regex("(?m)^\\[\\d{1,3}:\\d{2}([.:]\\d{1,3})?\\]").containsMatchIn(head) -> SubtitleFormat.LRC
            Regex("(?m)^\\d{2}:\\d{2}[.,]\\d{3}\\s*-->").containsMatchIn(head) -> SubtitleFormat.WEBVTT
            Regex("<sami[\\s>]", RegexOption.IGNORE_CASE).containsMatchIn(head) -> SubtitleFormat.SAMI
            Regex("(?m)^\\{\\d+\\}\\{\\d*\\}").containsMatchIn(head) -> SubtitleFormat.MICRODVD
            else -> null
        }
    }

    /** [frameRate] is used only for MicroDVD files that do not state their own. */
    fun parse(text: String, format: SubtitleFormat? = null, frameRate: Double? = null): SubtitleDocument {
        val clean = text.removePrefix("\uFEFF").replace("\r\n", "\n").replace('\r', '\n')
        val f = format ?: detect(clean) ?: throw SubtitleException("subtitle format not recognised")
        return when (f) {
            SubtitleFormat.SRT -> SrtVtt.parseSrt(clean)
            SubtitleFormat.WEBVTT -> SrtVtt.parseVtt(clean)
            SubtitleFormat.ASS, SubtitleFormat.SSA -> Ass.parse(clean, f)
            SubtitleFormat.TTML -> Ttml.parse(clean)
            SubtitleFormat.LRC -> LrcSbv.parseLrc(clean)
            SubtitleFormat.SBV -> LrcSbv.parseSbv(clean)
            SubtitleFormat.MICRODVD -> FrameAndSami.parseMicroDvd(clean, frameRate)
            SubtitleFormat.SAMI -> FrameAndSami.parseSami(clean)
        }
    }

    fun write(doc: SubtitleDocument, target: SubtitleFormat): String = when (target) {
        SubtitleFormat.SRT -> SrtVtt.writeSrt(doc)
        SubtitleFormat.WEBVTT -> SrtVtt.writeVtt(doc)
        SubtitleFormat.LRC -> LrcSbv.writeLrc(doc)
        SubtitleFormat.SBV -> LrcSbv.writeSbv(doc)
        else -> throw SubtitleException("writing ${target.name} is not supported: its styling cannot be produced from plain cues")
    }

    /**
     * Shifts every cue by [deltaMs] (negative = earlier). Cues that would end at or before zero
     * are dropped and counted in the notes; a start before zero is clamped to zero.
     */
    fun shift(doc: SubtitleDocument, deltaMs: Long): SubtitleDocument {
        if (deltaMs == 0L) return doc
        var dropped = 0
        val cues = doc.cues.mapNotNull { c ->
            val end = c.endMs + deltaMs
            if (end <= 0) { dropped++; null } else Cue((c.startMs + deltaMs).coerceAtLeast(0), end, c.text)
        }
        return doc.copy(cues = cues, notes = doc.notes + listOfNotNull("$dropped cue(s) dropped: they would end before 0 after the shift".takeIf { dropped > 0 }))
    }

    /** Multiplies every time by [factor] (frame-rate repair, e.g. 25.0 / 23.976). */
    fun rescale(doc: SubtitleDocument, factor: Double): SubtitleDocument {
        require(factor > 0 && factor.isFinite()) { "factor must be positive" }
        return doc.copy(cues = doc.cues.map { Cue((it.startMs * factor).roundToLong(), (it.endMs * factor).roundToLong(), it.text) })
    }

    /**
     * Bytes in, text out: detects the encoding (unless [charset] is given) and the source format,
     * applies [shiftMs], writes [target] as UTF-8.
     */
    fun convert(input: ByteArray, target: SubtitleFormat, charset: Charset? = null, shiftMs: Long = 0, sourceFormat: SubtitleFormat? = null, languageHint: String? = null, frameRate: Double? = null): ConversionResult {
        val (text, detection) = CharsetDetector.decode(input, charset, languageHint)
        var doc = parse(text, sourceFormat, frameRate)
        doc = shift(doc, shiftMs)
        val notes = ArrayList(doc.notes)
        if (detection.confidence < 0.6) notes += "encoding guessed as ${detection.charset.name()} with low confidence (${detection.reason}); check the text"
        if (target == SubtitleFormat.LRC && doc.format != SubtitleFormat.LRC) notes += "LRC keeps start times only; end times and line breaks are not stored"
        return ConversionResult(write(doc, target), doc.format, target, doc.cues.size, detection.charset, detection.confidence, notes)
    }

    // ---------- shared helpers ----------
    internal val KEPT_TAG = Regex("</?[ibu]>", RegexOption.IGNORE_CASE)
    private val ANY_TAG = Regex("</?[a-zA-Z][^>]*>|<\\d{1,2}:\\d{2}(:\\d{2})?[.,]\\d{1,3}>")
    private val ENTITY = Regex("&(amp|lt|gt|nbsp|lrm|rlm|quot|apos|#\\d+|#x[0-9a-fA-F]+);")

    internal fun decodeEntities(s: String): String = ENTITY.replace(s) { m ->
        when (val e = m.groupValues[1]) {
            "amp" -> "&"; "lt" -> "<"; "gt" -> ">"; "nbsp" -> "\u00A0"; "lrm" -> "\u200E"; "rlm" -> "\u200F"; "quot" -> "\""; "apos" -> "'"
            else -> runCatching { String(Character.toChars(if (e.startsWith("#x")) e.substring(2).toInt(16) else e.substring(1).toInt())) }.getOrDefault(m.value)
        }
    }

    /** Drops every tag except i/b/u (normalised to lower case). Returns the text and whether something was dropped. */
    internal fun keepSimpleTags(s: String): Pair<String, Boolean> {
        var dropped = false
        val out = ANY_TAG.replace(s) { m -> if (KEPT_TAG.matches(m.value)) m.value.lowercase() else { dropped = true; "" } }
        return out to dropped
    }

    internal fun stripAllTags(s: String): String = ANY_TAG.replace(s, "")

    internal fun tidy(text: String): String = text.split('\n').map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")

    internal fun sorted(cues: List<Cue>): List<Cue> = cues.filter { it.text.isNotBlank() && it.endMs > it.startMs }.sortedWith(compareBy({ it.startMs }, { it.endMs }))
}
