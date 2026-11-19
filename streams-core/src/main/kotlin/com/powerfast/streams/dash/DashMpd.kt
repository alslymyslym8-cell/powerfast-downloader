package com.powerfast.streams.dash

import com.powerfast.streams.hls.resolveUrl
import com.powerfast.streams.model.ByteRange
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamRefusedException
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.ceil

data class DashContentProtection(val schemeIdUri: String, val value: String?, val defaultKid: String?, val licenseUrl: String? = null)

/** SegmentTemplate after inheritance (Period → AdaptationSet → Representation, ISO/IEC 23009-1 §5.3.9.1). */
data class DashSegmentTemplate(
    val media: String?,
    val initialization: String?,
    val startNumber: Long,
    val timescale: Long,
    val duration: Long?,
    val presentationTimeOffset: Long,
    val timeline: List<DashTimelineEntry>?,
)

/** One `S` element: start [t] (null = previous end), duration [d], repeat [r] (-1 = until the next S or the period end). */
data class DashTimelineEntry(val t: Long?, val d: Long, val r: Long)

data class DashSegmentUrl(val media: String?, val mediaRange: ByteRange?)

data class DashSegmentList(
    val initialization: String?,
    val initializationRange: ByteRange?,
    val timescale: Long,
    val duration: Long?,
    val urls: List<DashSegmentUrl>,
)

data class DashSegmentBase(val initializationRange: ByteRange?, val indexRange: ByteRange?, val timescale: Long)

data class DashRepresentation(
    val id: String,
    val bandwidth: Long?,
    val width: Int?,
    val height: Int?,
    val frameRate: Double?,
    val codecs: String?,
    val mimeType: String?,
    val audioSamplingRate: String?,
    val channels: String?,
    /** Fully resolved base URL (MPD → Period → AdaptationSet → Representation BaseURL chain). */
    val baseUrl: String,
    val template: DashSegmentTemplate?,
    val list: DashSegmentList?,
    val base: DashSegmentBase?,
    val contentProtections: List<DashContentProtection>,
)

data class DashAdaptationSet(
    val id: String?,
    val contentType: String?,
    val mimeType: String?,
    val lang: String?,
    val codecs: String?,
    val roles: List<String>,
    val label: String?,
    val contentProtections: List<DashContentProtection>,
    val representations: List<DashRepresentation>,
) {
    fun kindOf(rep: DashRepresentation): MediaKind {
        val mime = (rep.mimeType ?: mimeType ?: "").lowercase()
        val codecs = (rep.codecs ?: codecs ?: "").lowercase()
        val ct = contentType?.lowercase()
        return when {
            ct == "text" || mime.startsWith("text/") || mime.contains("ttml") ||
                (mime == "application/mp4" && (codecs.startsWith("stpp") || codecs.startsWith("wvtt"))) -> MediaKind.SUBTITLE
            ct == "audio" || mime.startsWith("audio/") -> MediaKind.AUDIO
            ct == "video" || mime.startsWith("video/") -> {
                val hasAudio = codecs.split(',').any { c -> AUDIO_CODECS.any { c.trim().startsWith(it) } }
                val hasVideo = codecs.isEmpty() || codecs.split(',').any { c -> AUDIO_CODECS.none { c.trim().startsWith(it) } }
                if (hasAudio && hasVideo) MediaKind.MUXED else if (hasAudio) MediaKind.AUDIO else MediaKind.VIDEO
            }
            else -> MediaKind.VIDEO
        }
    }

    fun containerOf(rep: DashRepresentation): Container {
        val mime = (rep.mimeType ?: mimeType ?: "").lowercase()
        return when {
            mime == "video/mp2t" -> Container.MPEG_TS
            mime == "video/webm" || mime == "audio/webm" -> Container.WEBM
            mime == "text/vtt" -> Container.WEBVTT
            mime.contains("ttml") -> Container.TTML
            mime.endsWith("/mp4") || mime == "application/mp4" -> Container.FMP4
            mime == "audio/aac" -> Container.ADTS_AAC
            else -> Container.UNKNOWN
        }
    }

    private companion object {
        val AUDIO_CODECS = listOf("mp4a", "ac-3", "ec-3", "ac-4", "opus", "flac", "mp3", "vorbis", "dtsc", "dtse")
    }
}

data class DashPeriod(
    val id: String?,
    val startSec: Double,
    /** Explicit or derived (next period start, or MPD duration minus start); null if unknown. */
    val durationSec: Double?,
    val adaptationSets: List<DashAdaptationSet>,
)

data class DashMpd(
    val url: String,
    /** "static" (on demand) or "dynamic" (live). */
    val type: String,
    val mediaPresentationDurationSec: Double?,
    val periods: List<DashPeriod>,
    /** Time-shift (DVR) window of a dynamic MPD. */
    val timeShiftBufferDepthSec: Double? = null,
    val profiles: String? = null,
) {
    val live: Boolean get() = type == "dynamic"

    val durationSec: Double?
        get() = mediaPresentationDurationSec ?: periods.mapNotNull { it.durationSec }.takeIf { it.size == periods.size }?.sum()

    val allContentProtections: List<DashContentProtection>
        get() = periods.flatMap { p -> p.adaptationSets.flatMap { a -> a.contentProtections + a.representations.flatMap { it.contentProtections } } }
}

/** Expanded segment list of one representation in one period. [indexRange] set = SegmentBase whose sidx must be read. */
data class DashExpansion(
    val initUrl: String?,
    val initRange: ByteRange?,
    val media: List<Triple<String, ByteRange?, Double>>,
    val indexRange: ByteRange? = null,
)

/**
 * MPEG-DASH MPD parser (ISO/IEC 23009-1): Period / AdaptationSet / Representation, BaseURL chain,
 * SegmentTemplate with `$RepresentationID$`, `$Number$`, `$Time$`, `$Bandwidth$` (with `%0Nd`) and
 * SegmentTimeline, SegmentList, SegmentBase with indexRange, ContentProtection.
 */
object DashParser {
    fun parse(xml: String, mpdUrl: String): DashMpd {
        val text = xml.removePrefix("﻿")
        // XXE: an MPD never needs a DTD; refuse any DOCTYPE before the parser sees it.
        if (text.contains("<!DOCTYPE", ignoreCase = true) || text.contains("<!ENTITY", ignoreCase = true)) {
            throw StreamRefusedException(RefusalReason.MALFORMED, "MPD with a DOCTYPE is refused")
        }
        val root = try {
            val f = DocumentBuilderFactory.newInstance()
            f.isNamespaceAware = true
            f.isExpandEntityReferences = false
            runCatching { f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            runCatching { f.setFeature("http://xml.org/sax/features/external-general-entities", false) }
            f.newDocumentBuilder().parse(InputSource(StringReader(text))).documentElement
        } catch (e: Exception) {
            throw StreamRefusedException(RefusalReason.MALFORMED, "MPD is not valid XML: ${e.message}")
        }
        if (root.local() != "MPD") throw StreamRefusedException(RefusalReason.NOT_A_STREAM, "root element is not MPD")

        val type = root.attr("type") ?: "static"
        val mpdDuration = root.attr("mediaPresentationDuration")?.let { IsoDuration.seconds(it) }
        val mpdBase = baseUrlOf(root, mpdUrl)

        val periodEls = root.children("Period")
        val rawStarts = ArrayList<Double?>()
        var prevEnd: Double? = 0.0
        periodEls.forEach { p ->
            val start = p.attr("start")?.let { IsoDuration.seconds(it) } ?: prevEnd
            val dur = p.attr("duration")?.let { IsoDuration.seconds(it) }
            rawStarts += start
            prevEnd = if (start != null && dur != null) start + dur else null
        }
        val periods = periodEls.mapIndexed { i, p ->
            val start = rawStarts[i] ?: 0.0
            val explicit = p.attr("duration")?.let { IsoDuration.seconds(it) }
            val next = rawStarts.getOrNull(i + 1)
            val duration = explicit ?: next?.let { it - start } ?: mpdDuration?.let { it - start }
            parsePeriod(p, mpdBase, start, duration)
        }
        return DashMpd(
            mpdUrl, type, mpdDuration, periods,
            timeShiftBufferDepthSec = root.attr("timeShiftBufferDepth")?.let { IsoDuration.seconds(it) },
            profiles = root.attr("profiles"),
        )
    }

    private fun parsePeriod(p: Element, parentBase: String, start: Double, duration: Double?): DashPeriod {
        val base = baseUrlOf(p, parentBase)
        val pTemplate = p.child("SegmentTemplate")
        val pList = p.child("SegmentList")
        val pBase = p.child("SegmentBase")
        val sets = p.children("AdaptationSet").map { a ->
            val aBase = baseUrlOf(a, base)
            val aProt = protections(a)
            val aTemplate = a.child("SegmentTemplate")
            val aList = a.child("SegmentList")
            val aSegBase = a.child("SegmentBase")
            val reps = a.children("Representation").map { r ->
                val rBase = baseUrlOf(r, aBase)
                val templates = listOfNotNull(pTemplate, aTemplate, r.child("SegmentTemplate"))
                val lists = listOfNotNull(pList, aList, r.child("SegmentList"))
                val bases = listOfNotNull(pBase, aSegBase, r.child("SegmentBase"))
                DashRepresentation(
                    id = r.attr("id") ?: "",
                    bandwidth = r.attr("bandwidth")?.toLongOrNull(),
                    width = (r.attr("width") ?: a.attr("width"))?.toIntOrNull(),
                    height = (r.attr("height") ?: a.attr("height"))?.toIntOrNull(),
                    frameRate = (r.attr("frameRate") ?: a.attr("frameRate"))?.let { frameRate(it) },
                    codecs = r.attr("codecs") ?: a.attr("codecs"),
                    mimeType = r.attr("mimeType") ?: a.attr("mimeType"),
                    audioSamplingRate = r.attr("audioSamplingRate") ?: a.attr("audioSamplingRate"),
                    channels = (r.child("AudioChannelConfiguration") ?: a.child("AudioChannelConfiguration"))?.attr("value"),
                    baseUrl = rBase,
                    template = if (templates.isEmpty()) null else mergeTemplate(templates),
                    list = if (lists.isEmpty()) null else parseList(lists),
                    base = if (bases.isEmpty()) null else parseSegmentBase(bases),
                    contentProtections = protections(r),
                )
            }
            DashAdaptationSet(
                id = a.attr("id"),
                contentType = a.attr("contentType"),
                mimeType = a.attr("mimeType"),
                lang = a.attr("lang"),
                codecs = a.attr("codecs"),
                roles = a.children("Role").mapNotNull { it.attr("value") },
                label = a.child("Label")?.textContent?.trim(),
                contentProtections = aProt,
                representations = reps,
            )
        }
        return DashPeriod(p.attr("id"), start, duration, sets)
    }

    private fun protections(e: Element): List<DashContentProtection> = e.children("ContentProtection").map { cp ->
        var kid: String? = null
        val attrs = cp.attributes
        for (i in 0 until attrs.length) {
            val n = attrs.item(i)
            if ((n.localName ?: n.nodeName).endsWith("default_KID")) kid = n.nodeValue
        }
        var laurl: String? = null
        for (i in 0 until attrs.length) {
            val n = attrs.item(i)
            if ((n.localName ?: n.nodeName).equals("laurl", true)) laurl = n.nodeValue
        }
        var c: Node? = cp.firstChild
        while (c != null) {
            if (c is Element && (c.local().equals("Laurl", true) || c.local() == "licenseAcquisitionUrl")) laurl = c.textContent?.trim()
            c = c.nextSibling
        }
        DashContentProtection(cp.attr("schemeIdUri") ?: "", cp.attr("value"), kid, laurl)
    }

    /** Lower levels override attributes of higher ones; a SegmentTimeline is inherited when absent below. */
    private fun mergeTemplate(levels: List<Element>): DashSegmentTemplate {
        fun pick(name: String): String? = levels.asReversed().firstNotNullOfOrNull { it.attr(name) }
        val timelineEl = levels.asReversed().firstNotNullOfOrNull { it.child("SegmentTimeline") }
        val timeline = timelineEl?.children("S")?.map { s ->
            DashTimelineEntry(
                t = s.attr("t")?.toLongOrNull(),
                d = s.attr("d")?.toLongOrNull() ?: throw StreamRefusedException(RefusalReason.MALFORMED, "S without d"),
                r = s.attr("r")?.toLongOrNull() ?: 0,
            )
        }
        val initAttr = pick("initialization") ?: levels.asReversed().firstNotNullOfOrNull { it.child("Initialization")?.attr("sourceURL") }
        return DashSegmentTemplate(
            media = pick("media"),
            initialization = initAttr,
            startNumber = pick("startNumber")?.toLongOrNull() ?: 1,
            timescale = pick("timescale")?.toLongOrNull()?.takeIf { it > 0 } ?: 1,
            duration = pick("duration")?.toLongOrNull()?.takeIf { it > 0 },
            presentationTimeOffset = pick("presentationTimeOffset")?.toLongOrNull() ?: 0,
            timeline = timeline,
        )
    }

    private fun parseList(levels: List<Element>): DashSegmentList {
        val own = levels.last()
        fun pick(name: String): String? = levels.asReversed().firstNotNullOfOrNull { it.attr(name) }
        val init = levels.asReversed().firstNotNullOfOrNull { it.child("Initialization") }
        val urls = levels.asReversed().firstOrNull { it.children("SegmentURL").isNotEmpty() }?.children("SegmentURL") ?: own.children("SegmentURL")
        return DashSegmentList(
            initialization = init?.attr("sourceURL"),
            initializationRange = init?.attr("range")?.let { rangeAttr(it) },
            timescale = pick("timescale")?.toLongOrNull()?.takeIf { it > 0 } ?: 1,
            duration = pick("duration")?.toLongOrNull()?.takeIf { it > 0 },
            urls = urls.map { DashSegmentUrl(it.attr("media"), it.attr("mediaRange")?.let { r -> rangeAttr(r) }) },
        )
    }

    private fun parseSegmentBase(levels: List<Element>): DashSegmentBase {
        fun pick(name: String): String? = levels.asReversed().firstNotNullOfOrNull { it.attr(name) }
        val init = levels.asReversed().firstNotNullOfOrNull { it.child("Initialization") }
        return DashSegmentBase(
            initializationRange = init?.attr("range")?.let { rangeAttr(it) },
            indexRange = pick("indexRange")?.let { rangeAttr(it) },
            timescale = pick("timescale")?.toLongOrNull()?.takeIf { it > 0 } ?: 1,
        )
    }

    /** `first-last` inclusive (ISO/IEC 23009-1 byte range syntax). */
    internal fun rangeAttr(v: String): ByteRange {
        val a = v.substringBefore('-').trim().toLongOrNull()
        val b = v.substringAfter('-', "").trim().toLongOrNull()
        if (a == null || b == null || b < a) throw StreamRefusedException(RefusalReason.MALFORMED, "bad range '$v'")
        return ByteRange(a, b - a + 1)
    }

    private fun frameRate(v: String): Double? =
        if (v.contains('/')) {
            val n = v.substringBefore('/').toDoubleOrNull()
            val d = v.substringAfter('/').toDoubleOrNull()
            if (n != null && d != null && d != 0.0) n / d else null
        } else {
            v.toDoubleOrNull()
        }

    private fun baseUrlOf(e: Element, parent: String): String {
        val b = e.child("BaseURL")?.textContent?.trim()?.takeIf { it.isNotEmpty() } ?: return parent
        return resolveUrl(parent, b)
    }

    /**
     * Expands one representation's parts for a period of [periodDurationSec] seconds.
     * @throws StreamRefusedException UNSUPPORTED when the segment count cannot be known (no duration).
     */
    fun expand(rep: DashRepresentation, periodDurationSec: Double?): DashExpansion {
        val t = rep.template
        val l = rep.list
        val b = rep.base
        return when {
            t != null && t.media != null -> expandTemplate(rep, t, periodDurationSec)
            l != null && l.urls.isNotEmpty() -> {
                val per = l.duration?.let { it.toDouble() / l.timescale }
                    ?: periodDurationSec?.let { it / l.urls.size } ?: 0.0
                DashExpansion(
                    initUrl = l.initialization?.let { resolveUrl(rep.baseUrl, it) } ?: l.initializationRange?.let { rep.baseUrl },
                    initRange = l.initializationRange,
                    media = l.urls.map { u -> Triple(u.media?.let { resolveUrl(rep.baseUrl, it) } ?: rep.baseUrl, u.mediaRange, per) },
                )
            }
            b != null && b.indexRange != null -> DashExpansion(null, null, emptyList(), indexRange = b.indexRange)
            else -> DashExpansion(null, null, listOf(Triple(rep.baseUrl, null, periodDurationSec ?: 0.0))) // single file
        }
    }

    private fun expandTemplate(rep: DashRepresentation, t: DashSegmentTemplate, periodDurationSec: Double?): DashExpansion {
        val media = t.media!!
        val init = t.initialization?.let { resolveUrl(rep.baseUrl, SegmentTemplateFormat.expand(it, rep.id, null, null, rep.bandwidth)) }
        val out = ArrayList<Triple<String, ByteRange?, Double>>()
        val ts = t.timescale.toDouble()
        if (t.timeline != null) {
            var number = t.startNumber
            var time = 0L
            val periodEnd = periodDurationSec?.let { (it * ts).toLong() + t.presentationTimeOffset }
            t.timeline.forEachIndexed { i, s ->
                if (s.t != null) time = s.t
                val repeat = if (s.r >= 0) {
                    s.r
                } else {
                    val nextT = t.timeline.getOrNull(i + 1)?.t
                    val end = nextT ?: periodEnd
                        ?: throw StreamRefusedException(RefusalReason.UNSUPPORTED, "open-ended SegmentTimeline without a period duration")
                    (ceil((end - time).toDouble() / s.d) - 1).toLong().coerceAtLeast(0)
                }
                for (k in 0..repeat) {
                    out += Triple(resolveUrl(rep.baseUrl, SegmentTemplateFormat.expand(media, rep.id, number, time, rep.bandwidth)), null, s.d / ts)
                    number++
                    time += s.d
                    if (out.size > MAX_SEGMENTS) throw StreamRefusedException(RefusalReason.UNSUPPORTED, "too many segments")
                }
            }
        } else {
            val d = t.duration ?: throw StreamRefusedException(RefusalReason.UNSUPPORTED, "SegmentTemplate without duration or timeline")
            val total = periodDurationSec ?: throw StreamRefusedException(RefusalReason.UNSUPPORTED, "segment count unknown: no period duration")
            val segSec = d / ts
            val count = ceil(total / segSec - 1e-9).toLong().coerceAtLeast(1)
            if (count > MAX_SEGMENTS) throw StreamRefusedException(RefusalReason.UNSUPPORTED, "too many segments")
            for (k in 0 until count) {
                val number = t.startNumber + k
                val time = k * d + t.presentationTimeOffset
                val dur = if (k == count - 1) total - k * segSec else segSec
                out += Triple(resolveUrl(rep.baseUrl, SegmentTemplateFormat.expand(media, rep.id, number, time, rep.bandwidth)), null, dur)
            }
        }
        return DashExpansion(init, null, out)
    }

    private const val MAX_SEGMENTS = 500_000

    private fun Element.local(): String = localName ?: nodeName.substringAfter(':')
    private fun Element.attr(name: String): String? = getAttribute(name).takeIf { hasAttribute(name) && it.isNotEmpty() }
    private fun Element.children(name: String): List<Element> {
        val out = ArrayList<Element>()
        var n: Node? = firstChild
        while (n != null) {
            if (n is Element && n.local() == name) out += n
            n = n.nextSibling
        }
        return out
    }
    private fun Element.child(name: String): Element? = children(name).firstOrNull()
}

/** `$Identifier[%0Nd]$` substitution; `$$` is a literal dollar (ISO/IEC 23009-1 §5.3.9.4.4). */
object SegmentTemplateFormat {
    fun expand(template: String, representationId: String, number: Long?, time: Long?, bandwidth: Long?): String {
        val sb = StringBuilder()
        var i = 0
        while (i < template.length) {
            val c = template[i]
            if (c != '$') {
                sb.append(c); i++; continue
            }
            val end = template.indexOf('$', i + 1)
            if (end < 0) {
                sb.append(template, i, template.length); break
            }
            val token = template.substring(i + 1, end)
            if (token.isEmpty()) {
                sb.append('$')
            } else {
                val ident = token.substringBefore('%')
                val fmt = if (token.contains('%')) "%" + token.substringAfter('%') else null
                val value: Any? = when (ident) {
                    "RepresentationID" -> representationId
                    "Number" -> number
                    "Time" -> time
                    "Bandwidth" -> bandwidth
                    else -> null
                }
                when {
                    value == null -> sb.append('$').append(token).append('$') // unknown: leave as written
                    value is String -> sb.append(value)
                    fmt != null -> sb.append(String.format(java.util.Locale.ROOT, fmt.replace(Regex("[a-zA-Z]$"), "d"), value))
                    else -> sb.append(value)
                }
            }
            i = end + 1
        }
        return sb.toString()
    }
}

/** ISO 8601 durations as used by MPDs (`PT1H2M3.5S`, `P1DT2H`). Years and months count as 365 and 30 days. */
object IsoDuration {
    private val RE = Regex(
        "^(-)?P(?:([0-9.]+)Y)?(?:([0-9.]+)M)?(?:([0-9.]+)W)?(?:([0-9.]+)D)?(?:T(?:([0-9.]+)H)?(?:([0-9.]+)M)?(?:([0-9.]+)S)?)?$",
    )

    fun seconds(v: String): Double? {
        val m = RE.matchEntire(v.trim()) ?: return null
        fun g(i: Int) = m.groupValues[i].takeIf { it.isNotEmpty() }?.toDoubleOrNull() ?: 0.0
        val s = g(2) * 365 * 86400 + g(3) * 30 * 86400 + g(4) * 7 * 86400 + g(5) * 86400 + g(6) * 3600 + g(7) * 60 + g(8)
        return if (m.groupValues[1] == "-") -s else s
    }
}

/** `sidx` box reader for SegmentBase indexRange (ISO/IEC 14496-12 §8.16.3). */
object SidxParser {
    data class Reference(val range: ByteRange, val durationSec: Double)

    /**
     * [bytes] start at the sidx box, which sits at absolute file offset [boxOffset].
     * @throws StreamRefusedException UNSUPPORTED for a hierarchical index (references to other sidx boxes).
     */
    fun parse(bytes: ByteArray, boxOffset: Long): List<Reference> {
        val r = Reader(bytes)
        while (r.remaining() >= 8) {
            val start = r.pos
            var size = r.u32()
            val type = r.fourcc()
            if (size == 1L) size = r.u64()
            if (size < 8) break
            if (type != "sidx") {
                r.pos = start + size.toInt(); continue
            }
            val version = r.u8()
            r.skip(3)
            r.skip(4) // reference_ID
            val timescale = r.u32().coerceAtLeast(1)
            val firstOffset: Long
            if (version == 0) {
                r.skip(4); firstOffset = r.u32()
            } else {
                r.skip(8); firstOffset = r.u64()
            }
            r.skip(2)
            val count = r.u16()
            var offset = boxOffset + start + size + firstOffset
            val out = ArrayList<Reference>(count)
            repeat(count) {
                val word = r.u32()
                if (word ushr 31 == 1L) throw StreamRefusedException(RefusalReason.UNSUPPORTED, "hierarchical sidx")
                val refSize = word and 0x7fffffff
                val dur = r.u32()
                r.skip(4)
                out += Reference(ByteRange(offset, refSize), dur.toDouble() / timescale)
                offset += refSize
            }
            return out
        }
        throw StreamRefusedException(RefusalReason.MALFORMED, "no sidx box in index range")
    }

    internal class Reader(private val b: ByteArray) {
        var pos = 0
        fun remaining() = b.size - pos
        private fun need(n: Int) {
            if (pos + n > b.size) throw StreamRefusedException(RefusalReason.MALFORMED, "truncated box")
        }
        fun u8(): Int { need(1); return b[pos++].toInt() and 0xff }
        fun u16(): Int = (u8() shl 8) or u8()
        fun u32(): Long = (u16().toLong() shl 16) or u16().toLong()
        fun u64(): Long = (u32() shl 32) or u32()
        fun fourcc(): String { need(4); val s = String(b, pos, 4, Charsets.ISO_8859_1); pos += 4; return s }
        fun skip(n: Int) { need(n); pos += n }
    }
}
