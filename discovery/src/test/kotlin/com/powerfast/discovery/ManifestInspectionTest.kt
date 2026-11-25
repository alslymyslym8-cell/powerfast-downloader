package com.powerfast.discovery

import com.powerfast.discovery.Fixtures.identify
import com.powerfast.discovery.Fixtures.utf8
import com.powerfast.discovery.manifest.ManifestInspector
import com.powerfast.discovery.manifest.ManifestKind
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ManifestInspectionTest {
    private val master = """
        #EXTM3U
        #EXT-X-INDEPENDENT-SEGMENTS
        #EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID="aud",NAME="English",LANGUAGE="en",URI="a/en.m3u8"
        #EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID="aud",NAME="العربية",LANGUAGE="ar",URI="a/ar.m3u8"
        #EXT-X-MEDIA:TYPE=SUBTITLES,GROUP-ID="sub",NAME="English",LANGUAGE="en",URI="s/en.m3u8"
        #EXT-X-STREAM-INF:BANDWIDTH=800000,RESOLUTION=640x360,CODECS="avc1.4d401e,mp4a.40.2",AUDIO="aud"
        v360.m3u8
        #EXT-X-STREAM-INF:BANDWIDTH=2500000,RESOLUTION=1280x720,CODECS="avc1.4d401f,mp4a.40.2",AUDIO="aud"
        v720.m3u8
        #EXT-X-I-FRAME-STREAM-INF:BANDWIDTH=90000,URI="iframe.m3u8"
    """.trimIndent() + "\n"

    private fun media(end: Boolean, type: String? = null) = buildString {
        append("#EXTM3U\n#EXT-X-VERSION:7\n#EXT-X-TARGETDURATION:6\n#EXT-X-MEDIA-SEQUENCE:0\n")
        if (type != null) append("#EXT-X-PLAYLIST-TYPE:$type\n")
        append("#EXT-X-MAP:URI=\"init.mp4\"\n")
        repeat(3) { append("#EXTINF:6.0,\nseg$it.m4s\n") }
        if (end) append("#EXT-X-ENDLIST\n")
    }

    @Test
    fun hlsMaster() {
        val id = identify(utf8(master), url = "https://cdn.example.org/v/master.m3u8")
        assertEquals("hls", id.formatId)
        val m = id.manifest!!
        assertEquals(ManifestKind.HLS_MASTER, m.kind)
        assertEquals("hls-master", m.manifestId)
        assertEquals(2, m.variantCount)
        assertEquals(3, m.renditionCount)
        assertEquals(0, m.segmentCount)
        assertNull(m.live, "live status lives in the media playlists")
        assertTrue(m.mediaTypes.containsAll(listOf("audio", "subtitles", "video")))
        assertTrue(m.issues.isEmpty(), m.issues.toString())
        assertEquals(ProtectionClass.UNENCRYPTED, id.protection.primary)
    }

    @Test
    fun hlsMediaVodLiveAndTruncated() {
        val vod = ManifestInspector.hls(media(end = true), complete = true)
        assertEquals(ManifestKind.HLS_MEDIA, vod.kind)
        assertEquals(false, vod.live)
        assertEquals(3, vod.segmentCount)
        assertTrue(vod.fragmentedMp4)
        assertEquals(false, ManifestInspector.hls(media(end = false, type = "VOD"), complete = false).live)
        assertEquals(true, ManifestInspector.hls(media(end = false, type = "EVENT"), complete = false).live)
        assertEquals(true, ManifestInspector.hls(media(end = false), complete = true).live, "complete without ENDLIST = live")
        assertNull(ManifestInspector.hls(media(end = false), complete = false).live, "truncated text cannot decide")
        // through the identifier: head bytes only, total size unknown -> truncated
        val id = Fixtures.identifier.identify(ResourceEvidence(headBytes = utf8(media(end = false))))
        assertNull(id.manifest!!.live)
        assertTrue(id.manifest!!.truncated)
    }

    @Test
    fun llHlsAndByteRanges() {
        val ll = "#EXTM3U\n#EXT-X-TARGETDURATION:4\n#EXT-X-SERVER-CONTROL:CAN-BLOCK-RELOAD=YES,PART-HOLD-BACK=1.0\n#EXT-X-PART-INF:PART-TARGET=0.33\n" +
            "#EXT-X-PART:DURATION=0.33,URI=\"p0.mp4\"\n#EXTINF:4.0,\ns0.mp4\n#EXT-X-BYTERANGE:1000@0\n"
        val m = ManifestInspector.hls(ll, complete = true)
        assertTrue(m.lowLatency)
        assertEquals("ll-hls", m.manifestId)
        assertTrue(m.usesByteRanges)
    }

    @Test
    fun hlsMixingMasterAndMediaIsAConflict() {
        val bad = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1\nv.m3u8\n#EXTINF:6,\ns.ts\n"
        val id = identify(utf8(bad))
        assertEquals(ManifestKind.HLS_AMBIGUOUS, id.manifest!!.kind)
        assertTrue(id.conflicts.any { it.type == ConflictType.MANIFEST_INCONSISTENT })
        val noHeader = ManifestInspector.hls("#EXTINF:5,\na.ts\n", complete = true)
        assertTrue(noHeader.issues.any { it.contains("#EXTM3U") })
    }

    @Test
    fun hlsAttributeLists() {
        val a = ManifestInspector.attrs("#EXT-X-STREAM-INF:BANDWIDTH=1280000,CODECS=\"avc1.4d401f,mp4a.40.2\",RESOLUTION=1280x720")
        assertEquals("1280000", a["BANDWIDTH"])
        assertEquals("avc1.4d401f,mp4a.40.2", a["CODECS"])
        assertEquals("1280x720", a["RESOLUTION"])
        val k = ManifestInspector.attrs("#EXT-X-KEY:METHOD=SAMPLE-AES,URI=\"skd://key\",KEYFORMAT=\"com.apple.streamingkeydelivery\",KEYFORMATVERSIONS=\"1\"")
        assertEquals("SAMPLE-AES", k["METHOD"])
        assertEquals("com.apple.streamingkeydelivery", k["KEYFORMAT"])
    }

    private val mpdStatic = """<?xml version="1.0" encoding="UTF-8"?>
<MPD xmlns="urn:mpeg:dash:schema:mpd:2011" xmlns:cenc="urn:mpeg:cenc:2013" type="static" mediaPresentationDuration="PT10S" profiles="urn:mpeg:dash:profile:isoff-on-demand:2011">
  <Period>
    <AdaptationSet contentType="video" mimeType="video/mp4">
      <Representation id="v1" bandwidth="500000" width="640" height="360"><BaseURL>v1.mp4</BaseURL><SegmentBase indexRange="0-100"/></Representation>
      <Representation id="v2" bandwidth="1500000" width="1280" height="720"><BaseURL>v2.mp4</BaseURL><SegmentBase indexRange="0-100"/></Representation>
    </AdaptationSet>
    <AdaptationSet contentType="audio" mimeType="audio/mp4" lang="ar">
      <Representation id="a1" bandwidth="128000"/>
    </AdaptationSet>
  </Period>
</MPD>
"""

    @Test
    fun dashStatic() {
        val id = identify(utf8(mpdStatic), url = "https://example.org/v/manifest.mpd")
        assertEquals("dash-mpd", id.formatId)
        val m = id.manifest!!
        assertEquals(ManifestKind.DASH, m.kind)
        assertEquals(false, m.live)
        assertEquals("dash-static", m.manifestId)
        assertEquals(1, m.periodCount)
        assertEquals(2, m.adaptationSetCount)
        assertEquals(3, m.representationCount)
        assertEquals(setOf("video", "audio"), m.mediaTypes)
        assertTrue(m.usesByteRanges)
        assertTrue(m.encryption.isEmpty())
        assertEquals(ProtectionClass.UNENCRYPTED, id.protection.primary)
    }

    @Test
    fun dashDynamicAndLowLatency() {
        val live = "<MPD type=\"dynamic\" availabilityStartTime=\"2026-01-01T00:00:00Z\"><ServiceDescription id=\"0\"><Latency target=\"3000\"/></ServiceDescription><Period><AdaptationSet><SegmentTemplate availabilityTimeOffset=\"1.5\"/></AdaptationSet></Period></MPD>"
        val m = ManifestInspector.dash(live, complete = true)
        assertEquals(true, m.live)
        assertTrue(m.lowLatency)
        assertEquals("ll-dash", m.manifestId)
        val noType = ManifestInspector.dash("<MPD><Period/></MPD>", complete = true)
        assertEquals(false, noType.live)
        assertTrue(noType.issues.any { it.contains("static by default") })
        val odd = ManifestInspector.dash("<MPD type=\"weird\"/>", complete = true)
        assertNull(odd.live)
    }

    @Test
    fun dashContentProtectionSignals() {
        val mpd = """<MPD xmlns:cenc="urn:mpeg:cenc:2013" type="static"><Period><AdaptationSet>
            <ContentProtection schemeIdUri="urn:mpeg:dash:mp4protection:2011" value="cenc" cenc:default_KID="10000000-1000-1000-1000-100000000001"/>
            <ContentProtection schemeIdUri="urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed"><cenc:pssh>AAAA</cenc:pssh></ContentProtection>
            <ContentProtection schemeIdUri="urn:uuid:9A04F079-9840-4286-AB92-E65BE0885F95"/>
            </AdaptationSet></Period></MPD>"""
        val m = ManifestInspector.dash(mpd, complete = true)
        assertEquals(3, m.encryption.size)
        assertEquals("cenc", m.encryption[0].scheme)
        assertEquals("edef8ba9-79d6-4ace-a3c8-27dcd51d21ed", m.encryption[1].systemId)
        assertTrue(m.encryption[1].detail.contains("pssh"))
        assertEquals("9a04f079-9840-4286-ab92-e65be0885f95", m.encryption[2].systemId)
    }

    @Test
    fun smoothStreaming() {
        val ismc = """<?xml version="1.0"?><SmoothStreamingMedia MajorVersion="2" MinorVersion="2" Duration="0" IsLive="TRUE">
            <StreamIndex Type="video" Chunks="0"><QualityLevel Index="0" Bitrate="1000"/><QualityLevel Index="1" Bitrate="2000"/></StreamIndex>
            <StreamIndex Type="audio"><QualityLevel Index="0" Bitrate="128"/></StreamIndex>
            <Protection><ProtectionHeader SystemID="9A04F079-9840-4286-AB92-E65BE0885F95">AAAA</ProtectionHeader></Protection>
            </SmoothStreamingMedia>"""
        val id = identify(utf8(ismc), url = "https://example.org/v.ism/Manifest")
        assertEquals("smooth-client-manifest", id.formatId)
        assertEquals(true, id.manifest!!.live)
        assertEquals(2, id.manifest!!.adaptationSetCount)
        assertEquals(3, id.manifest!!.variantCount)
        assertEquals(setOf("video", "audio"), id.manifest!!.mediaTypes)
        assertEquals(ProtectionClass.DRM_PROTECTED, id.protection.primary)
        assertEquals("playready", id.protection.drmSystems.single().id)
        assertEquals("smooth-client-manifest", id.url!!.manifestHint)
    }

    @Test
    fun hdsF4m() {
        val f4m = "<?xml version=\"1.0\"?><manifest xmlns=\"http://ns.adobe.com/f4m/1.0\"><streamType>live</streamType><media url=\"a\" bitrate=\"1\"/><media url=\"b\" bitrate=\"2\"/></manifest>"
        val id = identify(utf8(f4m))
        assertEquals("hds-f4m", id.formatId)
        assertEquals(true, id.manifest!!.live)
        assertEquals(2, id.manifest!!.variantCount)
        val drm = ManifestInspector.hds("<manifest xmlns=\"http://ns.adobe.com/f4m/2.0\"><streamType>recorded</streamType><drmAdditionalHeader id=\"x\">AA</drmAdditionalHeader></manifest>", true)
        assertEquals(false, drm.live)
        assertEquals(1, drm.encryption.size)
    }

    @Test
    fun manifestFromUrlOnlyIsProbableWithoutAnalysis() {
        val id = Fixtures.identifier.identify(ResourceEvidence(url = "https://example.org/live/index.m3u8"))
        assertEquals("hls", id.formatId)
        assertEquals(Verdict.PROBABLE, id.verdict)
        assertNull(id.manifest)
        assertTrue(id.notes.any { it.contains("declared metadata only") })
        assertFalse(id.best!!.contentVerified)
        assertNotNull(id.url!!.manifestHint)
    }
}
