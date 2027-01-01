package com.powerfast.streams.plan

import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportRequest
import com.powerfast.streams.dash.DashAdaptationSet
import com.powerfast.streams.dash.DashMpd
import com.powerfast.streams.dash.DashParser
import com.powerfast.streams.dash.DashPeriod
import com.powerfast.streams.dash.DashRepresentation
import com.powerfast.streams.dash.SidxParser
import com.powerfast.streams.drm.ProtectionClassifier
import com.powerfast.streams.hls.HlsKey
import com.powerfast.streams.hls.HlsMasterPlaylist
import com.powerfast.streams.hls.HlsMediaPlaylist
import com.powerfast.streams.hls.HlsParser
import com.powerfast.streams.model.ByteRange
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.Protection
import com.powerfast.streams.model.Refusal
import com.powerfast.streams.model.StreamTechnology
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamManifest
import com.powerfast.streams.model.StreamPolicy
import com.powerfast.streams.model.StreamProtocol
import com.powerfast.streams.model.StreamRefusedException
import com.powerfast.streams.model.StreamRendition
import com.powerfast.streams.model.StreamVariant
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Turns a URL into a [StreamManifest] (probe) and a chosen variant into a [StreamPlan]. Every playlist
 * read is classified for DRM before anything else happens (fail-closed, NFR-LEG-01); live streams are
 * refused while [StreamPolicy.allowLive] is off (B-0389 is R2).
 */
class StreamResolver(
    private val transport: Transport,
    private val policy: StreamPolicy = StreamPolicy(),
    private val maxManifestBytes: Int = 16 shl 20,
) {
    // ---------------------------------------------------------------- probe

    /**
     * Reads and analyses the manifest at [url] (D-105 §5.3). A manifest that is understood but must not be
     * downloaded (protection class, live, detection-only technology) comes back with [StreamManifest.refusal]
     * set, so the picker can show what was found and why it is refused.
     * Relative URIs are resolved against the URL the manifest was finally served from (after redirects), as
     * players do; [StreamManifest.sourceUrl] stays [url] so a later re-read follows the same redirects again.
     * @throws StreamRefusedException NOT_A_STREAM, MALFORMED, LINK_EXPIRED, AUTHENTICATION_REQUIRED, NETWORK.
     */
    fun probe(url: String, headers: Map<String, String> = emptyMap()): StreamManifest {
        val doc = fetchDoc(url, headers)
        val text = doc.text
        val base = doc.url
        val detected = StreamDetector.detect(text, url)
            ?: throw StreamRefusedException(RefusalReason.NOT_A_STREAM, "not an HLS playlist, DASH MPD, Smooth Streaming or HDS manifest")
        val trimmed = text.trimStart('\uFEFF', ' ', '\n', '\r', '\t')
        return when (detected.technology) {
            StreamTechnology.HLS, StreamTechnology.LOW_LATENCY_HLS -> probeHls(url, base, trimmed, headers).copy(technology = detected.technology)
            StreamTechnology.DASH, StreamTechnology.LOW_LATENCY_DASH -> probeDash(url, base, trimmed).copy(technology = detected.technology)
            else -> {
                val protection = detected.protection
                val refusal = if (!protection.cls.downloadable) {
                    Refusal(RefusalReason.DRM_PROTECTED, "${protection.cls} (${protection.system ?: protection.detail})", protection)
                } else {
                    Refusal(RefusalReason.DETECTED_ONLY, "${detected.technology} is detected but not downloaded in this build")
                }
                StreamManifest(
                    url, StreamProtocol.DASH, emptyList(), emptyList(), emptyList(), detected.live == true, null, protection,
                    technology = detected.technology, warnings = detected.evidence, refusal = refusal,
                )
            }
        }
    }

    /** Runs [block]; a refusal it throws becomes the returned value instead. */
    private inline fun refusalOf(block: () -> Unit): Refusal? = try {
        block(); null
    } catch (e: StreamRefusedException) {
        e.toRefusal()
    }

    private fun probeHls(url: String, base: String, text: String, headers: Map<String, String>): StreamManifest {
        return when (val pl = HlsParser.parse(text, base)) {
            is HlsMediaPlaylist -> {
                val protection = ProtectionClassifier.classifyHls(pl.keys)
                val refusal = refusalOf { checkMedia(pl) }
                val variant = StreamVariant(
                    id = "hls:0", protocol = StreamProtocol.HLS, kind = MediaKind.MUXED,
                    playlistUrl = url, durationSec = pl.durationSec,
                )
                StreamManifest(
                    url, StreamProtocol.HLS, listOf(variant), emptyList(), emptyList(), pl.live, pl.durationSec, protection,
                    dvrWindowSec = if (pl.live) pl.durationSec else null, warnings = ManifestValidator.hlsMedia(pl), refusal = refusal,
                )
            }
            is HlsMasterPlaylist -> {
                if (pl.variants.isEmpty()) throw StreamRefusedException(RefusalReason.MALFORMED, "master playlist without variants")
                var protection = ProtectionClassifier.classifyHls(pl.sessionKeys)
                var refusal = refusalOf { ProtectionClassifier.enforce(protection, policy) }
                // The first variant's media playlist gives duration, live flag and keys (the next ones if it cannot be read).
                var first: HlsMediaPlaylist? = null
                var firstError: StreamRefusedException? = null
                for (v in pl.variants.take(3)) {
                    try {
                        val d = fetchDoc(v.uri, headers)
                        first = HlsParser.parse(d.text, d.url, pl.defines) as? HlsMediaPlaylist
                            ?: throw StreamRefusedException(RefusalReason.MALFORMED, "variant URI is not a media playlist")
                        break
                    } catch (e: StreamRefusedException) {
                        if (firstError == null) firstError = e
                    }
                }
                if (first == null) throw firstError ?: StreamRefusedException(RefusalReason.MALFORMED, "no readable variant playlist")
                protection = ProtectionClassifier.worst(protection, ProtectionClassifier.classifyHls(first.keys))
                if (refusal == null) refusal = refusalOf { checkMedia(first) }
                val duration = first.durationSec
                val audio = pl.media.filter { it.type == "AUDIO" }.mapIndexed { i, m ->
                    StreamRendition(
                        id = "hls:a$i", kind = MediaKind.AUDIO, groupId = m.groupId, language = m.language, name = m.name,
                        isDefault = m.isDefault, uri = m.uri, channels = m.channels,
                    )
                }
                val subs = pl.media.filter { it.type == "SUBTITLES" && it.uri != null }.mapIndexed { i, m ->
                    StreamRendition(
                        id = "hls:s$i", kind = MediaKind.SUBTITLE, groupId = m.groupId, language = m.language, name = m.name,
                        isDefault = m.isDefault, uri = m.uri, mimeType = "text/vtt",
                    )
                }
                val variants = pl.variants.mapIndexed { i, v ->
                    val separateAudio = audio.any { it.groupId == v.audioGroup && it.uri != null }
                    val audioOnly = v.height == null && v.codecs != null && v.codecs.split(',').all { c -> AUDIO_CODEC_PREFIXES.any { c.trim().startsWith(it) } }
                    StreamVariant(
                        id = "hls:$i", protocol = StreamProtocol.HLS,
                        kind = if (audioOnly) MediaKind.AUDIO else if (separateAudio) MediaKind.VIDEO else MediaKind.MUXED,
                        bandwidth = v.bandwidth, averageBandwidth = v.averageBandwidth, width = v.width, height = v.height,
                        frameRate = v.frameRate, codecs = v.codecs, audioGroupId = v.audioGroup, subtitleGroupId = v.subtitleGroup,
                        playlistUrl = v.uri, durationSec = duration,
                    )
                }.sortedWith(compareByDescending<StreamVariant> { it.height ?: 0 }.thenByDescending { it.bandwidth ?: 0 })
                StreamManifest(
                    url, StreamProtocol.HLS, variants, audio, subs, first.live, duration, protection,
                    dvrWindowSec = if (first.live) first.durationSec else null,
                    warnings = ManifestValidator.hlsMaster(pl) + ManifestValidator.hlsMedia(first),
                    refusal = refusal,
                    hlsDefines = pl.defines,
                )
            }
        }
    }

    /** Protection, live and shape checks of one media playlist; throws the refusal. */
    private fun checkMedia(pl: HlsMediaPlaylist): Protection {
        val p = ProtectionClassifier.classifyHls(pl.keys)
        ProtectionClassifier.enforce(p, policy) // protection is checked before live: the reason shown must be the protection
        if (pl.live && !policy.allowLive) throw StreamRefusedException(RefusalReason.LIVE_NOT_SUPPORTED, "live HLS playlist (no EXT-X-ENDLIST)")
        if (pl.iFramesOnly) throw StreamRefusedException(RefusalReason.UNSUPPORTED, "I-frame-only playlist")
        if (pl.segments.isEmpty()) throw StreamRefusedException(RefusalReason.MALFORMED, "media playlist without segments")
        return p
    }

    private fun probeDash(url: String, base: String, text: String): StreamManifest {
        val mpd = DashParser.parse(text, base)
        if (mpd.periods.isEmpty()) throw StreamRefusedException(RefusalReason.MALFORMED, "MPD without Period")
        val protection = ProtectionClassifier.classifyDash(mpd.allContentProtections)
        val refusal = refusalOf { checkDash(mpd) }
        val p0 = mpd.periods.first()
        val dur = mpd.durationSec
        val variants = ArrayList<StreamVariant>()
        val audio = ArrayList<StreamRendition>()
        val subs = ArrayList<StreamRendition>()
        p0.adaptationSets.forEachIndexed { ai, a ->
            a.representations.forEach { r ->
                val id = "dash:$ai:${r.id}"
                when (val kind = a.kindOf(r)) {
                    MediaKind.VIDEO, MediaKind.MUXED -> variants += StreamVariant(
                        id = id, protocol = StreamProtocol.DASH, kind = kind, bandwidth = r.bandwidth, width = r.width, height = r.height,
                        frameRate = r.frameRate, codecs = r.codecs, mimeType = r.mimeType, language = a.lang, label = a.label, durationSec = dur,
                    )
                    MediaKind.AUDIO -> audio += StreamRendition(
                        id = id, kind = MediaKind.AUDIO, language = a.lang, name = a.label, isDefault = "main" in a.roles,
                        codecs = r.codecs, bandwidth = r.bandwidth, mimeType = r.mimeType, channels = r.channels,
                    )
                    MediaKind.SUBTITLE -> subs += StreamRendition(
                        id = id, kind = MediaKind.SUBTITLE, language = a.lang, name = a.label, codecs = r.codecs, mimeType = r.mimeType,
                    )
                }
            }
        }
        // An audio-only MPD: its audio representations are the choices.
        if (variants.isEmpty()) {
            audio.forEach { a ->
                variants += StreamVariant(
                    id = a.id, protocol = StreamProtocol.DASH, kind = MediaKind.AUDIO, bandwidth = a.bandwidth, codecs = a.codecs,
                    mimeType = a.mimeType, language = a.language, label = a.name, durationSec = dur,
                )
            }
            audio.clear()
        }
        if (variants.isEmpty()) throw StreamRefusedException(RefusalReason.MALFORMED, "MPD without audio or video representations")
        variants.sortWith(compareByDescending<StreamVariant> { it.height ?: 0 }.thenByDescending { it.bandwidth ?: 0 })
        audio.sortWith(compareByDescending<StreamRendition> { it.isDefault }.thenByDescending { it.bandwidth ?: 0 })
        return StreamManifest(
            url, StreamProtocol.DASH, variants, audio, subs, mpd.live, dur, protection,
            dvrWindowSec = mpd.timeShiftBufferDepthSec, warnings = ManifestValidator.dash(mpd), refusal = refusal,
        )
    }

    private fun checkDash(mpd: DashMpd): Protection {
        val p = ProtectionClassifier.classifyDash(mpd.allContentProtections)
        ProtectionClassifier.enforce(p, policy)
        if (mpd.live && !policy.allowLive) throw StreamRefusedException(RefusalReason.LIVE_NOT_SUPPORTED, "dynamic MPD (live)")
        if (mpd.periods.isEmpty()) throw StreamRefusedException(RefusalReason.MALFORMED, "MPD without Period")
        return p
    }

    // ---------------------------------------------------------------- plan

    /**
     * Re-reads the playlists (signed segment URLs are fresh) and builds the parts to fetch.
     * [audio] null = the variant's own audio; [subtitles] become side files.
     */
    fun plan(
        manifest: StreamManifest,
        variant: StreamVariant,
        audio: StreamRendition?,
        subtitles: List<StreamRendition>,
        headers: Map<String, String> = emptyMap(),
    ): StreamPlan {
        manifest.refusal?.let { throw it.toException() }
        return planFor(manifest, variant, audio, subtitles, headers)
    }

    /**
     * Freeze a suffix of the currently available window, never a continuous recording. Re-read
     * protection and playlist shape at the user's tap. Resume must reuse this same plan.
     */
    fun planLiveClip(
        manifest: StreamManifest,
        headers: Map<String, String> = emptyMap(),
        maxSeconds: Int = 60,
    ): StreamPlan {
        require(maxSeconds in 1..300)
        val selected = manifest.clipVariant
            ?: throw StreamRefusedException(RefusalReason.UNSUPPORTED, "no clear HLS clip is available")
        val fresh = probe(manifest.sourceUrl, headers)
        val clearOnly = policy.copy(allowClearKeyAes128 = false)
        ProtectionClassifier.enforce(fresh.protection, clearOnly)
        val variant = fresh.clipVariant?.takeIf { it.id == selected.id && it.qualityLabel == selected.qualityLabel }
            ?: throw StreamRefusedException(RefusalReason.UNSUPPORTED, "the live stream changed")
        val document = fetchDoc(requireNotNull(variant.playlistUrl), headers)
        val playlist = HlsParser.parse(document.text, document.url, fresh.hlsDefines) as? HlsMediaPlaylist
            ?: throw StreamRefusedException(RefusalReason.MALFORMED, "expected a live media playlist")
        ProtectionClassifier.enforce(ProtectionClassifier.classifyHls(playlist.keys), clearOnly)
        if (!playlist.live || playlist.iFramesOnly) {
            throw StreamRefusedException(RefusalReason.UNSUPPORTED, "not a live media playlist")
        }
        var duration = 0.0
        var count = 0
        val last = playlist.segments.lastOrNull()
            ?: throw StreamRefusedException(RefusalReason.UNSUPPORTED, "empty live playlist")
        for (segment in playlist.segments.asReversed()) {
            if (segment.gap || segment.discontinuitySequence != last.discontinuitySequence || segment.map != last.map) break
            if (!segment.durationSec.isFinite() || segment.durationSec <= 0.0 ||
                duration + segment.durationSec > maxSeconds || count >= 120
            ) break
            duration += segment.durationSec
            count++
        }
        if (count == 0) throw StreamRefusedException(RefusalReason.UNSUPPORTED, "no complete segment fits the clip")
        val clip = playlist.copy(segments = playlist.segments.takeLast(count))
        return StreamPlan(listOf(hlsTrackPlan("main", MediaKind.MUXED, clip, variant.codecs)))
    }

    /**
     * Poll an explicitly requested clear HLS recording. Advance [afterSequence] only once
     * the returned batch has been appended. A final batch can accompany EXT-X-ENDLIST.
     */
    fun nextLiveWindow(
        manifest: StreamManifest,
        headers: Map<String, String> = emptyMap(),
        afterSequence: Long? = null,
    ): LiveWindow {
        val clearOnly = policy.copy(allowClearKeyAes128 = false)
        ProtectionClassifier.enforce(manifest.protection, clearOnly)
        val variant = manifest.clipVariant
            ?: throw StreamRefusedException(RefusalReason.UNSUPPORTED, "no clear muxed live HLS variant")
        val source = fetchDoc(manifest.sourceUrl, headers)
        val root = HlsParser.parse(source.text, source.url)
        val playlist = when (root) {
            is HlsMediaPlaylist -> {
                if (variant.playlistUrl != manifest.sourceUrl) {
                    throw StreamRefusedException(RefusalReason.UNSUPPORTED, "live master replaced by media playlist")
                }
                ProtectionClassifier.enforce(ProtectionClassifier.classifyHls(root.keys), clearOnly)
                validateLiveTags(source.text)
                root
            }
            is HlsMasterPlaylist -> {
                ProtectionClassifier.enforce(ProtectionClassifier.classifyHls(root.sessionKeys), clearOnly)
                validateLiveTags(source.text)
                val index = variant.id.substringAfter(':').toIntOrNull() ?: -1
                val current = root.variants.getOrNull(index)
                if (current == null || current.uri.substringBefore('?') != variant.playlistUrl?.substringBefore('?') ||
                    current.codecs != variant.codecs || current.width != variant.width || current.height != variant.height ||
                    root.media.any { it.type == "AUDIO" && it.groupId == current.audioGroup && it.uri != null }
                ) {
                    throw StreamRefusedException(RefusalReason.UNSUPPORTED, "live rendition changed")
                }
                val media = fetchDoc(current.uri, headers)
                val parsed = HlsParser.parse(media.text, media.url, root.defines) as? HlsMediaPlaylist
                    ?: throw StreamRefusedException(RefusalReason.MALFORMED, "expected a live media playlist")
                ProtectionClassifier.enforce(ProtectionClassifier.classifyHls(parsed.keys), clearOnly)
                validateLiveTags(media.text)
                parsed
            }
        }
        return liveWindow(playlist, variant.codecs, afterSequence)
    }

    private fun planFor(
        manifest: StreamManifest,
        variant: StreamVariant,
        audio: StreamRendition?,
        subtitles: List<StreamRendition>,
        headers: Map<String, String>,
    ): StreamPlan = when (manifest.protocol) {
        StreamProtocol.HLS -> planHls(variant, audio, subtitles, headers, manifest.hlsDefines)
        StreamProtocol.DASH -> planDash(manifest.sourceUrl, variant, audio, subtitles, headers)
    }

    private fun planHls(
        variant: StreamVariant,
        audio: StreamRendition?,
        subtitles: List<StreamRendition>,
        headers: Map<String, String>,
        imports: Map<String, String>,
    ): StreamPlan {
        val url = variant.playlistUrl ?: throw StreamRefusedException(RefusalReason.MALFORMED, "variant without playlist")
        val tracks = ArrayList<TrackPlan>()
        val separateAudio = audio?.uri != null
        tracks += hlsTrack(if (separateAudio) "video" else "main", if (separateAudio) MediaKind.VIDEO else variant.kind, url, headers, variant.codecs, imports = imports)
        if (separateAudio) tracks += hlsTrack("audio", MediaKind.AUDIO, audio!!.uri!!, headers, audio.codecs, audio.language, imports)
        val subs = subtitles.mapNotNull { s ->
            s.uri?.let { hlsTrack("sub-${s.language ?: s.id.substringAfterLast(':')}", MediaKind.SUBTITLE, it, headers, null, s.language, imports) }
        }
        return StreamPlan(tracks, subs)
    }

    private fun hlsTrack(
        name: String,
        kind: MediaKind,
        url: String,
        headers: Map<String, String>,
        codecs: String?,
        language: String? = null,
        imports: Map<String, String> = emptyMap(),
    ): TrackPlan {
        val d = fetchDoc(url, headers)
        val pl = HlsParser.parse(d.text, d.url, imports) as? HlsMediaPlaylist
            ?: throw StreamRefusedException(RefusalReason.MALFORMED, "expected a media playlist at $url")
        checkMedia(pl)
        return hlsTrackPlan(name, kind, pl, codecs, language)
    }

    companion object {
        internal val AUDIO_CODEC_PREFIXES = listOf("mp4a", "ac-3", "ec-3", "ac-4", "opus", "flac", "mp3", "vorbis", "alac")

        /** Pure mapping of a parsed media playlist to parts; public for tests. */
        fun hlsTrackPlan(name: String, kind: MediaKind, pl: HlsMediaPlaylist, codecs: String? = null, language: String? = null): TrackPlan {
            val maps = pl.segments.mapNotNull { it.map }.distinct()
            if (maps.size > 1) throw StreamRefusedException(RefusalReason.UNSUPPORTED, "the stream changes its init section (EXT-X-MAP) mid-way")
            val map = maps.firstOrNull()
            val first = pl.segments.first()
            val container = when {
                map != null -> Container.FMP4
                kind == MediaKind.SUBTITLE -> Container.WEBVTT
                else -> containerFromPath(first.uri)
            }
            val segments = pl.segments.map { s ->
                SegmentRef(s.uri, s.byteRange, s.durationSec, aesRef(s.key, s.mediaSequence), s.gap)
            }
            val init = map?.let { m ->
                val k = first.key
                if (k != null && k.iv == null) {
                    throw StreamRefusedException(RefusalReason.MALFORMED, "encrypted EXT-X-MAP without IV (RFC 8216 §4.3.2.5)")
                }
                SegmentRef(m.uri, m.byteRange, 0.0, aesRef(k, 0))
            }
            return TrackPlan(name, kind, container, init, segments, codecs, language)
        }

        private fun aesRef(k: HlsKey?, sequence: Long): AesKeyRef? {
            if (k == null || k.method == "NONE") return null
            // classifyHls already refused every non-AES-128 method; this is a second, local guard.
            if (k.method != "AES-128") throw StreamRefusedException(RefusalReason.DRM_PROTECTED, "METHOD=${k.method}")
            val iv = k.iv ?: ByteArray(16).also { b -> for (i in 0 until 8) b[15 - i] = (sequence ushr (8 * i)).toByte() }
            return AesKeyRef(k.uri!!, iv)
        }

        fun containerFromPath(url: String): Container {
            val path = url.substringBefore('?').substringBefore('#').lowercase()
            return when {
                path.endsWith(".aac") -> Container.ADTS_AAC
                path.endsWith(".vtt") || path.endsWith(".webvtt") -> Container.WEBVTT
                listOf(".mp4", ".m4s", ".m4a", ".m4v", ".cmfv", ".cmfa", ".fmp4").any { path.endsWith(it) } -> Container.FMP4
                else -> Container.MPEG_TS
            }
        }
    }

    private fun planDash(mpdUrl: String, variant: StreamVariant, audio: StreamRendition?, subtitles: List<StreamRendition>, headers: Map<String, String>): StreamPlan {
        val d = fetchDoc(mpdUrl, headers)
        val mpd = DashParser.parse(d.text, d.url)
        checkDash(mpd)
        val tracks = ArrayList<TrackPlan>()
        val main = dashTrack(mpd, variant.id, if (audio != null) "video" else "main", headers)
        tracks += main
        if (audio != null) tracks += dashTrack(mpd, audio.id, "audio", headers)
        val subs = subtitles.mapNotNull { s ->
            runCatching { dashTrack(mpd, s.id, "sub-${s.language ?: s.id.substringAfterLast(':')}", headers) }.getOrNull()
                ?.takeIf { it.container == Container.WEBVTT || it.container == Container.TTML }
        }
        return StreamPlan(tracks, subs)
    }

    private fun dashTrack(mpd: DashMpd, id: String, name: String, headers: Map<String, String>): TrackPlan {
        val parts = id.split(':', limit = 3)
        if (parts.size != 3 || parts[0] != "dash") throw StreamRefusedException(RefusalReason.MALFORMED, "bad DASH id $id")
        val asIndex = parts[1].toInt()
        val repId = parts[2]
        val firstSet = mpd.periods.first().adaptationSets.getOrNull(asIndex)
            ?: throw StreamRefusedException(RefusalReason.MALFORMED, "adaptation set $asIndex gone")
        val firstRep = firstSet.representations.firstOrNull { it.id == repId }
            ?: throw StreamRefusedException(RefusalReason.MALFORMED, "representation $repId gone")
        val kind = firstSet.kindOf(firstRep)
        val container = firstSet.containerOf(firstRep)

        var init: SegmentRef? = null
        val segments = ArrayList<SegmentRef>()
        mpd.periods.forEachIndexed { pi, period ->
            val (set, rep) = if (pi == 0) firstSet to firstRep else matchIn(period, kind, firstRep)
            val e = DashParser.expand(rep, period.durationSec)
            var pInit: SegmentRef? = null
            if (e.indexRange != null) {
                val idx = fetchBytes(rep.baseUrl, e.indexRange, headers)
                val refs = SidxParser.parse(idx, e.indexRange.offset)
                val firstOffset = refs.firstOrNull()?.range?.offset ?: throw StreamRefusedException(RefusalReason.MALFORMED, "empty sidx")
                pInit = SegmentRef(rep.baseUrl, ByteRange(0, firstOffset))
                refs.forEach { segments += SegmentRef(rep.baseUrl, it.range, it.durationSec) }
            } else {
                if (e.initUrl != null) pInit = SegmentRef(e.initUrl, e.initRange)
                e.media.forEach { (u, r, d) -> segments += SegmentRef(u, r, d) }
            }
            if (pi == 0) {
                init = pInit
            } else if (container == Container.FMP4 && pInit?.url?.substringBefore('?') != init?.url?.substringBefore('?')) {
                throw StreamRefusedException(RefusalReason.UNSUPPORTED, "multi-period MPD whose periods need different init segments")
            }
            if (set.containerOf(rep) != container) throw StreamRefusedException(RefusalReason.UNSUPPORTED, "container changes between periods")
        }
        return TrackPlan(name, kind, container, init, segments, firstRep.codecs, firstSet.lang)
    }

    /** Same representation id in a later period, else the same kind with the nearest bandwidth. */
    private fun matchIn(period: DashPeriod, kind: MediaKind, like: DashRepresentation): Pair<DashAdaptationSet, DashRepresentation> {
        val candidates = period.adaptationSets.flatMap { a -> a.representations.filter { a.kindOf(it) == kind }.map { a to it } }
        return candidates.firstOrNull { it.second.id == like.id }
            ?: candidates.minByOrNull { kotlin.math.abs((it.second.bandwidth ?: 0) - (like.bandwidth ?: 0)) }
            ?: throw StreamRefusedException(RefusalReason.UNSUPPORTED, "period ${period.id} has no matching $kind representation")
    }

    // ---------------------------------------------------------------- fetch

    /** A manifest body and the URL it was finally served from (after redirects): the base for relative URIs. */
    internal class Fetched(val text: String, val url: String)

    internal fun fetchText(url: String, headers: Map<String, String>): String = fetchDoc(url, headers).text

    /**
     * Fetches a playlist or MPD. HTTP refusals map to their reason; transport failures (DNS, TLS, timeout,
     * proxy, cleartext not permitted) become [RefusalReason.NETWORK] with the cause, so the picker can say why.
     */
    internal fun fetchDoc(url: String, headers: Map<String, String>): Fetched = try {
        val (bytes, finalUrl) = fetch(url, null, headers)
        Fetched(String(bytes, Charsets.UTF_8), finalUrl)
    } catch (e: HttpStatusException) {
        throw when (e.code) {
            401 -> StreamRefusedException(RefusalReason.AUTHENTICATION_REQUIRED, "HTTP 401: the site needs a sign-in for this stream")
            403, 404, 410 -> StreamRefusedException(RefusalReason.LINK_EXPIRED, "HTTP ${e.code}: the manifest link is expired or no longer valid")
            else -> StreamRefusedException(RefusalReason.MALFORMED, "HTTP ${e.code} for the manifest")
        }
    } catch (e: IOException) {
        throw StreamRefusedException(RefusalReason.NETWORK, "network: ${e.message ?: e.javaClass.simpleName}")
    }

    private fun fetchBytes(url: String, range: ByteRange, headers: Map<String, String>): ByteArray = try {
        fetch(url, range, headers).first
    } catch (e: HttpStatusException) {
        throw StreamRefusedException(if (e.code == 401) RefusalReason.AUTHENTICATION_REQUIRED else RefusalReason.LINK_EXPIRED, "HTTP ${e.code} for the segment index")
    } catch (e: IOException) {
        throw StreamRefusedException(RefusalReason.NETWORK, "network: ${e.message ?: e.javaClass.simpleName}")
    }

    private fun fetch(url: String, range: ByteRange?, headers: Map<String, String>): Pair<ByteArray, String> {
        if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) {
            throw StreamRefusedException(RefusalReason.UNSUPPORTED, "only http(s) manifests are read")
        }
        var last: IOException? = null
        repeat(3) { attempt ->
            try {
                val call = transport.newCall(TransportRequest(url, range?.offset, range?.endInclusive, headers = headers))
                call.execute().use { r ->
                    if (r.code !in 200..299) {
                        if (r.code in 400..499 && r.code != 408 && r.code != 429) throw HttpStatusException(r.code, url)
                        throw IOException("HTTP ${r.code} for $url")
                    }
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(16 * 1024)
                    var skip = if (range != null && r.code == 200) range.offset else 0L
                    var limit = range?.length ?: Long.MAX_VALUE
                    while (limit > 0) {
                        val n = r.body.read(buf)
                        if (n < 0) break
                        var from = 0
                        if (skip > 0) {
                            val s = minOf(skip, n.toLong()).toInt(); skip -= s; from = s
                        }
                        val take = minOf((n - from).toLong(), limit).toInt()
                        out.write(buf, from, take)
                        limit -= take
                        if (out.size() > maxManifestBytes) throw StreamRefusedException(RefusalReason.MALFORMED, "manifest larger than $maxManifestBytes bytes")
                    }
                    return out.toByteArray() to (r.finalUrl ?: url)
                }
            } catch (e: HttpStatusException) {
                throw e
            } catch (e: IOException) {
                last = e
                Thread.sleep(200L shl attempt)
            }
        }
        throw last ?: IOException("fetch failed: $url")
    }
}

/** A non-retryable HTTP status (4xx except 408 and 429). */
class HttpStatusException(val code: Int, val url: String) : IOException("HTTP $code for $url")
