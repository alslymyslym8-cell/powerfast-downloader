package com.powerfast.streams.plan

import com.powerfast.streams.dash.DashMpd
import com.powerfast.streams.dash.DashParser
import com.powerfast.streams.hls.HlsMasterPlaylist
import com.powerfast.streams.hls.HlsMediaPlaylist
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.StreamManifest
import com.powerfast.streams.model.StreamRendition
import com.powerfast.streams.model.StreamVariant
import kotlin.math.abs

/** Consistency checks of a manifest (D-105 §5.3 "validate manifest consistency"). Findings are warnings, not refusals. */
object ManifestValidator {
    fun hlsMaster(pl: HlsMasterPlaylist): List<String> {
        val w = ArrayList<String>()
        val groups = pl.media.map { it.type to it.groupId }.toSet()
        pl.variants.forEachIndexed { i, v ->
            if (v.bandwidth == null) w += "variant $i has no BANDWIDTH (required by RFC 8216 §4.3.4.2)"
            if (v.codecs == null) w += "variant $i has no CODECS"
            if (v.audioGroup != null && ("AUDIO" to v.audioGroup) !in groups) w += "variant $i names AUDIO group '${v.audioGroup}' that no EXT-X-MEDIA defines"
            if (v.subtitleGroup != null && ("SUBTITLES" to v.subtitleGroup) !in groups) w += "variant $i names SUBTITLES group '${v.subtitleGroup}' that no EXT-X-MEDIA defines"
        }
        if (pl.variants.map { it.uri }.toSet().size < pl.variants.size) w += "two variants share one URI"
        return w
    }

    fun hlsMedia(pl: HlsMediaPlaylist): List<String> {
        val w = ArrayList<String>()
        val target = pl.targetDurationSec
        if (target == null) {
            w += "no EXT-X-TARGETDURATION (required)"
        } else {
            val over = pl.segments.count { Math.round(it.durationSec) > target + 0.0001 }
            if (over > 0) w += "$over segment(s) longer than EXT-X-TARGETDURATION $target s"
        }
        val gaps = pl.segments.count { it.gap }
        if (gaps > 0) w += "$gaps segment(s) marked EXT-X-GAP"
        val disc = pl.segments.count { it.discontinuity }
        if (disc > 0) w += "$disc discontinuit${if (disc == 1) "y" else "ies"}"
        return w
    }

    fun dash(mpd: DashMpd): List<String> {
        val w = ArrayList<String>()
        if (mpd.type == "static" && mpd.durationSec == null) w += "static MPD without mediaPresentationDuration or period durations"
        mpd.periods.forEachIndexed { pi, p ->
            p.adaptationSets.forEachIndexed { ai, a ->
                if (a.representations.isEmpty()) w += "period $pi adaptation set $ai has no Representation"
                a.representations.forEach { r ->
                    if (r.bandwidth == null) w += "representation '${r.id}' has no bandwidth (required)"
                    if (r.id.isEmpty()) w += "a representation in period $pi set $ai has no id"
                    val t = r.template
                    if (t != null && t.media != null && t.timeline == null && t.duration == null) {
                        w += "representation '${r.id}': SegmentTemplate has neither duration nor SegmentTimeline"
                    }
                    runCatching { DashParser.expand(r, p.durationSec) }.onFailure { e -> w += "representation '${r.id}': ${e.message}" }
                }
            }
        }
        return w
    }
}

/** D-105 §5.4 adaptive quality selection. */
sealed class QualityPreference {
    /** Best that suits a phone: highest at or below 1080p (falls back to the lowest above it). */
    object Auto : QualityPreference()
    object Highest : QualityPreference()
    object Lowest : QualityPreference()

    /** Nearest at or below [height] lines, else the lowest above it. */
    data class Resolution(val height: Int) : QualityPreference()

    /** Highest whose bandwidth is at or below [maxBitsPerSecond], else the lowest. */
    data class Bitrate(val maxBitsPerSecond: Long) : QualityPreference()
}

data class Selection(val variant: StreamVariant, val audio: StreamRendition?, val subtitles: List<StreamRendition>)

object QualitySelector {
    const val AUTO_MAX_HEIGHT = 1080

    fun selectVariant(variants: List<StreamVariant>, pref: QualityPreference): StreamVariant? {
        if (variants.isEmpty()) return null
        val byQuality = variants.sortedWith(compareBy<StreamVariant> { it.height ?: 0 }.thenBy { it.bandwidth ?: 0 })
        return when (pref) {
            QualityPreference.Highest -> byQuality.last()
            QualityPreference.Lowest -> byQuality.first()
            QualityPreference.Auto -> byQuality.lastOrNull { (it.height ?: 0) <= AUTO_MAX_HEIGHT } ?: byQuality.first()
            is QualityPreference.Resolution -> byQuality.lastOrNull { (it.height ?: 0) <= pref.height } ?: byQuality.first()
            is QualityPreference.Bitrate -> byQuality.sortedBy { it.bandwidth ?: 0 }.lastOrNull { (it.bandwidth ?: 0) <= pref.maxBitsPerSecond }
                ?: byQuality.minByOrNull { it.bandwidth ?: 0 }
        }
    }

    /** Audio for [variant]: preferred language first, then DEFAULT, then the highest bitrate. */
    fun selectAudio(manifest: StreamManifest, variant: StreamVariant, preferredLanguages: List<String> = emptyList()): StreamRendition? {
        val candidates = manifest.audioFor(variant).filter { manifest.protocol == com.powerfast.streams.model.StreamProtocol.DASH || it.uri != null }
        if (candidates.isEmpty()) return null
        preferredLanguages.forEach { lang -> candidates.firstOrNull { languageMatches(it.language, lang) }?.let { return it } }
        return candidates.firstOrNull { it.isDefault } ?: candidates.maxByOrNull { it.bandwidth ?: 0 }
    }

    fun selectSubtitles(manifest: StreamManifest, variant: StreamVariant, languages: List<String>): List<StreamRendition> =
        manifest.subtitlesFor(variant).filter { s -> languages.any { languageMatches(s.language, it) } }.distinctBy { it.language }

    fun select(manifest: StreamManifest, pref: QualityPreference, audioLanguages: List<String> = emptyList(), subtitleLanguages: List<String> = emptyList()): Selection? {
        val v = selectVariant(manifest.variants, pref) ?: return null
        return Selection(v, selectAudio(manifest, v, audioLanguages), selectSubtitles(manifest, v, subtitleLanguages))
    }

    /** "ar" matches "ar", "ar-EG", "ara" (ISO 639-2). */
    fun languageMatches(tag: String?, wanted: String): Boolean {
        val t = tag?.lowercase()?.replace('_', '-') ?: return false
        val w = wanted.lowercase()
        if (t == w || t.startsWith("$w-")) return true
        val iso2 = mapOf("ar" to listOf("ara"), "en" to listOf("eng"), "fr" to listOf("fra", "fre"), "de" to listOf("deu", "ger"), "es" to listOf("spa"))
        return iso2[w]?.any { t == it || t.startsWith("$it-") } == true
    }

    /** Variants within 10 % of [v]'s bandwidth at the same height (duplicates for the picker). */
    fun nearDuplicates(variants: List<StreamVariant>, v: StreamVariant): List<StreamVariant> =
        variants.filter { it.height == v.height && abs((it.bandwidth ?: 0) - (v.bandwidth ?: 0)) <= (v.bandwidth ?: 0) / 10 }
}

/** Output container chosen from codecs (D-105 §5.5: never assume MP4). */
enum class OutputFormat(val extension: String, val mime: String) {
    MP4("mp4", "video/mp4"),
    M4A("m4a", "audio/mp4"),
    WEBM("webm", "video/webm"),
    /** MPEG-TS kept as it is (no muxer here for its codecs, or remux failed: FR-143 fallback to TS). */
    TS("ts", "video/mp2t"),
    AAC("aac", "audio/aac"),
    /** Joined as delivered; nothing is remuxed. */
    ORIGINAL("bin", "application/octet-stream"),
}

enum class OutputAction { COPY, REMUX, MERGE, KEEP_SEPARATE }

data class OutputDecision(val format: OutputFormat, val action: OutputAction, val reason: String)

object OutputContainerPolicy {
    private val MP4_VIDEO = listOf("avc1", "avc3", "hvc1", "hev1", "av01", "mp4v", "vvc1", "vvi1", "dvh1", "dvhe")
    private val MP4_AUDIO = listOf("mp4a", "ac-3", "ec-3", "opus", "flac", "alac", "mp3", ".mp3")
    private val WEBM_CODECS = listOf("vp8", "vp9", "vp09", "vp08", "opus", "vorbis", "av01")
    private val TS_ONLY_AUDIO = listOf("ac-3", "ec-3", "mp4a.a5", "mp4a.a6", "dts")

    private fun codecList(c: String?): List<String> = c?.lowercase()?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
    private fun allIn(codecs: List<String>, family: List<String>) = codecs.all { c -> family.any { c.startsWith(it) } }

    /**
     * Decides the final container for the joined [tracks] (main tracks only). Unknown codecs never get remuxed:
     * the file stays in the container it was delivered in.
     */
    fun decide(tracks: List<TrackPlan>): OutputDecision {
        val codecs = tracks.flatMap { codecList(it.codecs) }
        val containers = tracks.map { it.container }.toSet()
        val single = tracks.singleOrNull()
        if (single != null) {
            val audioOnly = single.kind == MediaKind.AUDIO
            return when (single.container) {
                Container.FMP4 -> OutputDecision(if (audioOnly) OutputFormat.M4A else OutputFormat.MP4, OutputAction.COPY, "fMP4/CMAF parts joined: already MP4")
                Container.WEBM -> OutputDecision(OutputFormat.WEBM, OutputAction.COPY, "WebM parts joined: already WebM")
                Container.ADTS_AAC -> OutputDecision(OutputFormat.AAC, OutputAction.COPY, "packed ADTS audio")
                Container.MPEG_TS -> when {
                    codecs.isNotEmpty() && codecs.any { c -> TS_ONLY_AUDIO.any { c.startsWith(it) } } ->
                        OutputDecision(OutputFormat.TS, OutputAction.COPY, "AC-3/E-AC-3/DTS in TS: kept as TS (no MKV muxer without FFmpeg, ADR-011)")
                    codecs.isEmpty() || allIn(codecs, MP4_VIDEO + MP4_AUDIO) ->
                        OutputDecision(if (audioOnly) OutputFormat.M4A else OutputFormat.MP4, OutputAction.REMUX, "TS to MP4 without re-encoding (B-0366); TS kept if it fails")
                    else -> OutputDecision(OutputFormat.TS, OutputAction.COPY, "codecs $codecs have no MP4 mapping here: kept as TS")
                }
                else -> OutputDecision(OutputFormat.ORIGINAL, OutputAction.COPY, "container ${single.container} kept as delivered")
            }
        }
        // Separate video + audio.
        if (containers == setOf(Container.WEBM) || (codecs.isNotEmpty() && allIn(codecs, WEBM_CODECS) && codecs.any { it.startsWith("vp") })) {
            return OutputDecision(OutputFormat.WEBM, OutputAction.MERGE, "VP8/VP9/Opus/Vorbis tracks merged into WebM")
        }
        if (containers.all { it == Container.FMP4 || it == Container.MPEG_TS || it == Container.ADTS_AAC } &&
            (codecs.isEmpty() || allIn(codecs, MP4_VIDEO + MP4_AUDIO))
        ) {
            return OutputDecision(OutputFormat.MP4, OutputAction.MERGE, "video and audio merged into MP4 without re-encoding")
        }
        return OutputDecision(OutputFormat.ORIGINAL, OutputAction.KEEP_SEPARATE, "no container here takes codecs $codecs together: tracks kept as separate files")
    }
}
