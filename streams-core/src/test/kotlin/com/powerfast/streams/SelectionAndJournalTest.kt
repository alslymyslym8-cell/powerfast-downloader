package com.powerfast.streams

import com.powerfast.streams.download.SegmentJournal
import com.powerfast.streams.hls.HlsMediaPlaylist
import com.powerfast.streams.hls.HlsParser
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.Protection
import com.powerfast.streams.model.StreamManifest
import com.powerfast.streams.model.StreamProtocol
import com.powerfast.streams.model.StreamRendition
import com.powerfast.streams.model.StreamVariant
import com.powerfast.streams.plan.ManifestValidator
import com.powerfast.streams.plan.OutputAction
import com.powerfast.streams.plan.OutputContainerPolicy
import com.powerfast.streams.plan.OutputFormat
import com.powerfast.streams.plan.QualityPreference
import com.powerfast.streams.plan.QualitySelector
import com.powerfast.streams.plan.SegmentRef
import com.powerfast.streams.plan.StreamPlan
import com.powerfast.streams.plan.TrackPlan
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class SelectionAndJournalTest {
    @TempDir lateinit var dir: File

    private fun v(h: Int, bw: Long) = StreamVariant("v$h-$bw", StreamProtocol.HLS, MediaKind.VIDEO, bandwidth = bw, height = h, audioGroupId = "a", durationSec = 100.0)

    private val variants = listOf(v(2160, 16_000_000), v(1080, 5_000_000), v(720, 2_500_000), v(480, 1_000_000), v(360, 600_000))
    private val audio = listOf(
        StreamRendition("en", MediaKind.AUDIO, "a", "en", "English", isDefault = true, uri = "u1"),
        StreamRendition("ar", MediaKind.AUDIO, "a", "ar-EG", "العربية", uri = "u2"),
    )
    private val subs = listOf(StreamRendition("sar", MediaKind.SUBTITLE, "s", "ara", uri = "x"), StreamRendition("sen", MediaKind.SUBTITLE, "s", "en", uri = "y"))
    private val manifest = StreamManifest("u", StreamProtocol.HLS, variants.map { it.copy(subtitleGroupId = "s") }, audio, subs, false, 100.0, Protection.NONE)

    @Test
    fun qualityModes() {
        assertEquals(2160, QualitySelector.selectVariant(variants, QualityPreference.Highest)!!.height)
        assertEquals(360, QualitySelector.selectVariant(variants, QualityPreference.Lowest)!!.height)
        assertEquals(1080, QualitySelector.selectVariant(variants, QualityPreference.Auto)!!.height)
        assertEquals(720, QualitySelector.selectVariant(variants, QualityPreference.Resolution(800))!!.height)
        assertEquals(360, QualitySelector.selectVariant(variants, QualityPreference.Resolution(100))!!.height)
        assertEquals(720, QualitySelector.selectVariant(variants, QualityPreference.Bitrate(3_000_000))!!.height)
        assertEquals(360, QualitySelector.selectVariant(variants, QualityPreference.Bitrate(1))!!.height)
        assertNull(QualitySelector.selectVariant(emptyList(), QualityPreference.Auto))
        assertEquals(12_500_000L * 5, v(1, 5_000_000).estimatedBytes) // 5 Mbit/s × 100 s / 8
    }

    @Test
    fun audioAndSubtitleSelection() {
        val sel = QualitySelector.select(manifest, QualityPreference.Auto, audioLanguages = listOf("ar"), subtitleLanguages = listOf("ar"))!!
        assertEquals("ar", sel.audio!!.id)
        assertEquals(listOf("sar"), sel.subtitles.map { it.id }) // "ara" matches "ar"
        assertEquals("en", QualitySelector.select(manifest, QualityPreference.Auto)!!.audio!!.id) // DEFAULT
    }

    private fun track(kind: MediaKind, c: Container, codecs: String?) = TrackPlan(kind.name.lowercase(), kind, c, null, listOf(SegmentRef("u", durationSec = 1.0)), codecs)

    @Test
    fun outputContainerFollowsCodecs() {
        val ts = OutputContainerPolicy.decide(listOf(track(MediaKind.MUXED, Container.MPEG_TS, "avc1.64001f,mp4a.40.2")))
        assertEquals(OutputFormat.MP4, ts.format); assertEquals(OutputAction.REMUX, ts.action)
        val ac3 = OutputContainerPolicy.decide(listOf(track(MediaKind.MUXED, Container.MPEG_TS, "avc1.64001f,ac-3")))
        assertEquals(OutputFormat.TS, ac3.format); assertEquals(OutputAction.COPY, ac3.action)
        val unknown = OutputContainerPolicy.decide(listOf(track(MediaKind.MUXED, Container.MPEG_TS, "xyz1")))
        assertEquals(OutputFormat.TS, unknown.format)
        assertEquals(OutputFormat.M4A, OutputContainerPolicy.decide(listOf(track(MediaKind.AUDIO, Container.FMP4, "mp4a.40.2"))).format)
        assertEquals(OutputAction.COPY, OutputContainerPolicy.decide(listOf(track(MediaKind.MUXED, Container.FMP4, null))).action)
        val webm = OutputContainerPolicy.decide(listOf(track(MediaKind.VIDEO, Container.WEBM, "vp9"), track(MediaKind.AUDIO, Container.WEBM, "opus")))
        assertEquals(OutputFormat.WEBM, webm.format); assertEquals(OutputAction.MERGE, webm.action)
        val mp4 = OutputContainerPolicy.decide(listOf(track(MediaKind.VIDEO, Container.FMP4, "avc1.4d401e"), track(MediaKind.AUDIO, Container.FMP4, "mp4a.40.2")))
        assertEquals(OutputFormat.MP4, mp4.format); assertEquals(OutputAction.MERGE, mp4.action)
        val mixed = OutputContainerPolicy.decide(listOf(track(MediaKind.VIDEO, Container.FMP4, "avc1.4d401e"), track(MediaKind.AUDIO, Container.WEBM, "vorbis")))
        assertEquals(OutputAction.KEEP_SEPARATE, mixed.action)
    }

    @Test
    fun manifestValidationFindings() {
        val pl = HlsParser.parse("#EXTM3U\n#EXT-X-TARGETDURATION:4\n#EXTINF:9,\na.ts\n#EXT-X-GAP\n#EXTINF:4,\nb.ts\n#EXT-X-ENDLIST\n", "https://h.test/i.m3u8") as HlsMediaPlaylist
        val w = ManifestValidator.hlsMedia(pl)
        assertTrue(w.any { it.contains("longer than EXT-X-TARGETDURATION") }, w.toString())
        assertTrue(w.any { it.contains("EXT-X-GAP") }, w.toString())
    }

    @Test
    fun journalRoundTripTornTailAndFingerprintChange() {
        val f = File(dir, "j")
        val j = SegmentJournal.open(f, "fp1")
        j.recordDownloaded(0, 3, 100, 0xabc)
        j.recordDownloaded(0, 4, 200, 0xdef)
        j.recordAppended(0, 3, 1000)
        f.appendText("D 0 9 5 1|deadbeef\n") // bad line CRC
        f.appendText("D 0 10 5 1|") // torn
        val again = SegmentJournal.open(f, "fp1")
        assertEquals(3, again.state.appendedUpTo(0))
        assertEquals(1000L, again.state.appendedBytes(0))
        assertEquals(setOf(4), again.state.downloaded[0]!!.keys)
        assertEquals(SegmentJournal.Done(200, 0xdef), again.state.downloaded[0]!![4])
        assertTrue(!f.readText().contains("deadbeef"), "damaged tail cut off")
        again.recordAppended(0, 4, 1200)
        assertEquals(4, SegmentJournal.open(f, "fp1").state.appendedUpTo(0))
        val other = SegmentJournal.open(f, "fp2")
        assertEquals(-1, other.state.appendedUpTo(0))
        assertTrue(other.state.downloaded.isEmpty())
    }

    @Test
    fun fingerprintIgnoresSignedQueryButNotParts() {
        fun plan(q: String, n: Int) = StreamPlan(listOf(TrackPlan("main", MediaKind.MUXED, Container.MPEG_TS, null, (0 until n).map { SegmentRef("https://h.test/s$it.ts?$q") })))
        assertEquals(plan("token=1", 3).fingerprint(), plan("token=2", 3).fingerprint())
        assertNotEquals(plan("token=1", 3).fingerprint(), plan("token=1", 4).fingerprint())
    }
}
