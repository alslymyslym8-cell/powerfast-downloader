package com.powerfast.browser.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DrmClassificationTest {
    private val clearMaster = """
        #EXTM3U
        #EXT-X-VERSION:3
        #EXT-X-STREAM-INF:BANDWIDTH=800000,RESOLUTION=640x360,CODECS="avc1.4d401e,mp4a.40.2"
        360p/index.m3u8
        #EXT-X-STREAM-INF:BANDWIDTH=5000000,RESOLUTION=1920x1080,CODECS="avc1.640028,mp4a.40.2"
        1080p/index.m3u8
        #EXT-X-STREAM-INF:BANDWIDTH=64000,CODECS="mp4a.40.5"
        audio/index.m3u8
    """.trimIndent()

    @Test
    fun clearHlsMasterListsVariants() {
        val info = ManifestInspector.inspectHls(clearMaster)!!
        assertEquals(Protection.NONE, info.protection)
        assertTrue(info.isMaster)
        assertEquals(3, info.variants.size)
        assertEquals(1080, info.bestHeight)
        assertEquals("1080p", info.variants.first().label)
        assertEquals("1080p/index.m3u8", info.variants.first().uri)
        assertTrue(info.variants.last().audioOnly)
    }

    @Test
    fun sampleAesIsDrm() {
        val media = """
            #EXTM3U
            #EXT-X-TARGETDURATION:6
            #EXT-X-KEY:METHOD=SAMPLE-AES,URI="skd://key-id-123",KEYFORMAT="com.apple.streamingkeydelivery",KEYFORMATVERSIONS="1"
            #EXTINF:6.0,
            seg0.ts
            #EXT-X-ENDLIST
        """.trimIndent()
        val info = ManifestInspector.inspectHls(media)!!
        assertEquals(Protection.DRM, info.protection)
        assertFalse(info.protection.downloadable)
        assertTrue("FairPlay" in info.drmSystems)
    }

    @Test
    fun sampleAesCtrAndWidevineKeyFormatAreDrm() {
        assertEquals(Protection.DRM, ManifestInspector.classifyHlsKey("SAMPLE-AES-CTR", "urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed", "data:text/plain;base64,AAAA"))
        assertEquals(Protection.DRM, ManifestInspector.classifyHlsKey("SAMPLE-AES-CENC", null, null))
        assertEquals(Protection.DRM, ManifestInspector.classifyHlsKey("AES-128", "com.microsoft.playready", "https://k.example/key"))
        val master = "#EXTM3U\n#EXT-X-SESSION-KEY:METHOD=SAMPLE-AES-CTR,KEYFORMAT=\"urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed\",URI=\"data:,x\"\n#EXT-X-STREAM-INF:BANDWIDTH=1\nv.m3u8\n"
        val info = ManifestInspector.inspectHls(master)!!
        assertEquals(Protection.DRM, info.protection)
        assertTrue("Widevine" in info.drmSystems)
    }

    @Test
    fun aes128IdentityIsEncryptedAndFollowsTheSharedPolicy() {
        val media = "#EXTM3U\n#EXT-X-KEY:METHOD=AES-128,URI=\"https://k.example/key.bin\",IV=0x1234\n#EXTINF:4,\ns.ts\n#EXT-X-ENDLIST\n"
        val info = ManifestInspector.inspectHls(media)!!
        assertEquals(Protection.ENCRYPTED, info.protection)
        // D-106: same answer as :streams (StreamPolicy.CLEAR_KEY_AES128).
        assertEquals(com.powerfast.streams.model.StreamPolicy.CLEAR_KEY_AES128, info.protection.downloadable)
        assertEquals(4.0, info.durationSeconds!!, 0.001)
    }

    @Test
    fun methodNoneIsClearAndLiveIsDetected() {
        val live = "#EXTM3U\n#EXT-X-KEY:METHOD=NONE\n#EXTINF:4,\ns1.ts\n#EXTINF:4,\ns2.ts\n"
        val info = ManifestInspector.inspectHls(live)!!
        assertEquals(Protection.NONE, info.protection)
        assertTrue(info.isLive)
        assertNull(info.durationSeconds)
    }

    @Test
    fun notAPlaylist() {
        assertNull(ManifestInspector.inspectHls("<html>nope</html>"))
        assertNull(ManifestInspector.inspectDash("#EXTM3U"))
    }

    private val clearMpd = """
        <?xml version="1.0" encoding="UTF-8"?>
        <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT1M30.5S">
          <!-- <ContentProtection schemeIdUri="urn:mpeg:dash:mp4protection:2011"/> commented out -->
          <Period>
            <AdaptationSet mimeType="video/mp4" codecs="avc1.64001f">
              <Representation id="v1" bandwidth="1500000" width="1280" height="720"/>
              <Representation id="v2" bandwidth="4500000" width="1920" height="1080"/>
            </AdaptationSet>
            <AdaptationSet mimeType="audio/mp4">
              <Representation id="a1" bandwidth="128000" codecs="mp4a.40.2"/>
            </AdaptationSet>
          </Period>
        </MPD>
    """.trimIndent()

    @Test
    fun clearDashListsRepresentations() {
        val info = ManifestInspector.inspectDash(clearMpd)!!
        assertEquals(Protection.NONE, info.protection)
        assertEquals(3, info.variants.size)
        assertEquals(1080, info.bestHeight)
        assertEquals(90.5, info.durationSeconds!!, 0.001)
        assertTrue(info.variants.last().audioOnly)
        assertNotNull(info.estimatedBytes)
    }

    @Test
    fun contentProtectionIsDrm() {
        val mpd = """
            <MPD type="static" mediaPresentationDuration="PT10S"><Period><AdaptationSet mimeType="video/mp4">
              <ContentProtection schemeIdUri="urn:mpeg:dash:mp4protection:2011" value="cenc" cenc:default_KID="11111111-2222-3333-4444-555555555555"/>
              <ContentProtection schemeIdUri="urn:uuid:EDEF8BA9-79D6-4ACE-A3C8-27DCD51D21ED"><cenc:pssh>AAAA</cenc:pssh></ContentProtection>
              <ContentProtection schemeIdUri="urn:uuid:9a04f079-9840-4286-ab92-e65be0885f95"/>
              <Representation id="1" bandwidth="1000" width="640" height="360"/>
            </AdaptationSet></Period></MPD>
        """.trimIndent()
        val info = ManifestInspector.inspectDash(mpd)!!
        assertEquals(Protection.DRM, info.protection)
        assertTrue(info.drmSystems.containsAll(listOf("Widevine", "PlayReady", "CENC")))
    }

    @Test
    fun namespacedContentProtectionAndDynamicMpd() {
        val mpd = "<mpd:MPD type=\"dynamic\"><mpd:Period><mpd:AdaptationSet><mpd:ContentProtection schemeIdUri=\"urn:uuid:e2719d58-a985-b3c9-781a-b030af78d30e\"/></mpd:AdaptationSet></mpd:Period></mpd:MPD>"
        val info = ManifestInspector.inspectDash(mpd)!!
        assertEquals(Protection.DRM, info.protection)
        assertTrue(info.isLive)
        assertTrue("ClearKey" in info.drmSystems)
    }

    @Test
    fun manifestDrmPropagatesToTheCapturedItem() {
        val s = SnifferStore()
        s.add("https://cdn.example/a.m3u8", null, "https://p.example/", "P", DetectionMethod.NETWORK_REQUEST, 1)
        s.attachManifest("https://cdn.example/a.m3u8", ManifestInspector.inspectHls("#EXTM3U\n#EXT-X-KEY:METHOD=SAMPLE-AES,URI=\"skd://x\"\n#EXTINF:1,\na.ts\n")!!)
        assertEquals(Protection.DRM, s.snapshot().single().protection)
        assertEquals(0, s.offerableCount())
    }

    @Test
    fun isoDurations() {
        assertEquals(3723.5, ManifestInspector.isoDuration("PT1H2M3.5S")!!, 0.001)
        assertEquals(86400.0, ManifestInspector.isoDuration("P1D")!!, 0.001)
        assertNull(ManifestInspector.isoDuration("garbage"))
    }
}
