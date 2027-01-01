package com.powerfast.streams

import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.streams.dash.DashContentProtection
import com.powerfast.streams.dash.DashParser
import com.powerfast.streams.drm.ProtectionClassifier
import com.powerfast.streams.hls.HlsKey
import com.powerfast.streams.model.ProtectionClass
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamPolicy
import com.powerfast.streams.model.StreamRefusedException
import com.powerfast.streams.model.StreamTechnology
import com.powerfast.streams.plan.StreamDetector
import com.powerfast.streams.plan.StreamResolver
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream

/** D-105 §7.5 seven classes; FR-149 refusal rule; FR-384 A-0157; NFR-LEG-01. No key is ever fetched for a refused class. */
class ProtectionTest {
    private fun key(method: String, uri: String? = "https://k.test/key", format: String? = null) = HlsKey(method, uri, null, format, null)

    @Test
    fun hlsClasses() {
        assertEquals(ProtectionClass.UNENCRYPTED, ProtectionClassifier.classifyHls(emptyList()).cls)
        assertEquals(ProtectionClass.UNENCRYPTED, ProtectionClassifier.classifyHls(listOf(key("NONE", null))).cls)
        assertEquals(ProtectionClass.ENCRYPTED_AUTHORIZED_KEY, ProtectionClassifier.classifyHls(listOf(key("AES-128"))).cls)
        assertEquals(ProtectionClass.ENCRYPTED_AUTHORIZED_KEY, ProtectionClassifier.classifyHls(listOf(key("AES-128", format = "identity"))).cls)
        assertEquals(ProtectionClass.DRM_PROTECTED, ProtectionClassifier.classifyHls(listOf(key("SAMPLE-AES"))).cls)
        assertEquals(ProtectionClass.DRM_PROTECTED, ProtectionClassifier.classifyHls(listOf(key("SAMPLE-AES-CTR"))).cls)
        val wv = ProtectionClassifier.classifyHls(listOf(key("SAMPLE-AES-CTR", "data:text/plain;base64,AAAA", "urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")))
        assertEquals(ProtectionClass.DRM_PROTECTED, wv.cls); assertEquals("Widevine", wv.system)
        val fp = ProtectionClassifier.classifyHls(listOf(key("SAMPLE-AES", "skd://asset", "com.apple.streamingkeydelivery")))
        assertEquals("FairPlay", fp.system)
        assertEquals("PlayReady", ProtectionClassifier.classifyHls(listOf(key("SAMPLE-AES", format = "com.microsoft.playready"))).system)
        assertEquals(ProtectionClass.DRM_PROTECTED, ProtectionClassifier.classifyHls(listOf(key("AES-128", "skd://x"))).cls)
        assertEquals(ProtectionClass.REQUIRES_LICENSE, ProtectionClassifier.classifyHls(listOf(key("AES-128", format = "org.w3.clearkey"))).cls)
        assertEquals(ProtectionClass.UNSUPPORTED_ENCRYPTION, ProtectionClassifier.classifyHls(listOf(key("AES-128", "data:;base64,AAECAwQFBgcICQoLDA0ODw=="))).cls)
        assertEquals(ProtectionClass.UNKNOWN_PROTECTION, ProtectionClassifier.classifyHls(listOf(key("AES-256-XYZ"))).cls)
        assertEquals(ProtectionClass.UNKNOWN_PROTECTION, ProtectionClassifier.classifyHls(listOf(key("AES-128", format = "com.vendor.unknown"))).cls)
        // An identity AES-128 tag next to a DRM tag: DRM wins.
        assertEquals(ProtectionClass.DRM_PROTECTED, ProtectionClassifier.classifyHls(listOf(key("AES-128"), key("SAMPLE-AES", format = "com.widevine"))).cls)
    }

    @Test
    fun dashClasses() {
        assertEquals(ProtectionClass.UNENCRYPTED, ProtectionClassifier.classifyDash(emptyList()).cls)
        val wv = ProtectionClassifier.classifyDash(
            listOf(
                DashContentProtection("urn:mpeg:dash:mp4protection:2011", "cenc", "1234"),
                DashContentProtection("urn:uuid:EDEF8BA9-79D6-4ACE-A3C8-27DCD51D21ED", null, null),
            ),
        )
        assertEquals(ProtectionClass.DRM_PROTECTED, wv.cls); assertEquals("Widevine", wv.system)
        assertEquals(ProtectionClass.REQUIRES_LICENSE, ProtectionClassifier.classifyDash(listOf(DashContentProtection("urn:uuid:e2719d58-a985-b3c9-781a-b030af78d30e", null, null))).cls)
        assertEquals(ProtectionClass.UNKNOWN_PROTECTION, ProtectionClassifier.classifyDash(listOf(DashContentProtection("urn:mpeg:dash:mp4protection:2011", "cenc", null))).cls)
        assertEquals(ProtectionClass.REQUIRES_LICENSE, ProtectionClassifier.classifyDash(listOf(DashContentProtection("urn:uuid:00000000-0000-0000-0000-000000000001", null, null, "https://lic.test"))).cls)
    }

    @Test
    fun mpdContentProtectionParsedAndProbeRefusesBeforeAnyMedia() {
        val mpd = """
            <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" xmlns:cenc="urn:mpeg:cenc:2013" xmlns:dashif="https://dashif.org/" type="static" mediaPresentationDuration="PT4S">
             <Period><AdaptationSet mimeType="video/mp4">
              <ContentProtection schemeIdUri="urn:mpeg:dash:mp4protection:2011" value="cenc" cenc:default_KID="11111111-2222-3333-4444-555555555555"/>
              <ContentProtection schemeIdUri="urn:uuid:9a04f079-9840-4286-ab92-e65be0885f95"><dashif:laurl>https://lic.test/pr</dashif:laurl></ContentProtection>
              <SegmentTemplate media="s${'$'}Number${'$'}.m4s" duration="2" initialization="i.mp4"/>
              <Representation id="v" bandwidth="1" height="720"/>
             </AdaptationSet></Period></MPD>
        """.trimIndent()
        val parsed = DashParser.parse(mpd, "https://h.test/m.mpd")
        val cps = parsed.allContentProtections
        assertEquals("11111111-2222-3333-4444-555555555555", cps[0].defaultKid)
        assertEquals("https://lic.test/pr", cps[1].licenseUrl)

        TestHttpServer().use { s ->
            s.put("/m.mpd", mpd)
            val resolver = StreamResolver(OkHttpTransport(OkHttpClient()))
            val m = resolver.probe(s.url("/m.mpd"))
            assertFalse(m.downloadable)
            assertEquals(RefusalReason.DRM_PROTECTED, m.refusal!!.reason)
            assertEquals(ProtectionClass.DRM_PROTECTED, m.protection.cls)
            assertEquals("PlayReady", m.protection.system)
            assertEquals(1, m.variants.size) // still analysed (detectable ≠ downloadable)
            val e = assertThrows<StreamRefusedException> { resolver.plan(m, m.variants[0], null, emptyList()) }
            assertEquals(RefusalReason.DRM_PROTECTED, e.reason)
            assertEquals(0, s.hitCount("/i.mp4"))
            assertEquals(0, s.hitCount("/s1.m4s"))
        }
    }

    @Test
    fun hlsSampleAesRefusedWithoutFetchingKey() {
        TestHttpServer().use { s ->
            s.put("/m.m3u8", "#EXTM3U\n#EXT-X-TARGETDURATION:2\n#EXT-X-KEY:METHOD=SAMPLE-AES,URI=\"${s.url("/key")}\",KEYFORMAT=\"identity\"\n#EXTINF:2,\na.ts\n#EXT-X-ENDLIST\n")
            s.put("/key", ByteArray(16))
            val m = StreamResolver(OkHttpTransport(OkHttpClient())).probe(s.url("/m.m3u8"))
            assertEquals(RefusalReason.DRM_PROTECTED, m.refusal!!.reason)
            assertEquals(0, s.hitCount("/key"))
        }
    }

    @Test
    fun clearKeyPolicySwitch() {
        TestHttpServer().use { s ->
            s.put("/m.m3u8", "#EXTM3U\n#EXT-X-TARGETDURATION:2\n#EXT-X-KEY:METHOD=AES-128,URI=\"key\"\n#EXTINF:2,\na.ts\n#EXT-X-ENDLIST\n")
            val on = StreamResolver(OkHttpTransport(OkHttpClient())).probe(s.url("/m.m3u8"))
            assertTrue(on.downloadable)
            assertEquals(ProtectionClass.ENCRYPTED_AUTHORIZED_KEY, on.protection.cls)
            val off = StreamResolver(OkHttpTransport(OkHttpClient()), StreamPolicy(allowClearKeyAes128 = false)).probe(s.url("/m.m3u8"))
            assertEquals(RefusalReason.ENCRYPTION_NOT_ALLOWED, off.refusal!!.reason)
        }
    }

    @Test
    fun liveMasterOffersOnlyAValidSourcePageWithoutStartingSegments() {
        TestHttpServer().use { s ->
            s.put("/master.m3u8", "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=900000\nvariant.m3u8\n")
            s.put("/variant.m3u8", "#EXTM3U\n#EXT-X-TARGETDURATION:3\n#EXTINF:3,\na.ts\n")
            val manifest = StreamResolver(OkHttpTransport(OkHttpClient())).probe(s.url("/master.m3u8"))
            assertEquals(RefusalReason.LIVE_NOT_SUPPORTED, manifest.refusal?.reason)
            assertEquals(0, s.hitCount("/a.ts"))
            assertFalse(manifest.downloadable)
            val source = "https://example.net/watch?id=12"
            val headers = mapOf("referer" to "$source#time", "Cookie" to "unused")
            assertEquals(source, manifest.liveSourcePage(headers).toString())
            assertNull(manifest.copy(live = false).liveSourcePage(headers))
            assertNull(manifest.liveSourcePage(emptyMap()))
            for (ref in listOf("javascript:test", "file:///tmp/show", "https://u:p@example.net", "https://example.net/movie.mpd?x=1", s.url("/master.m3u8"))) {
                assertNull(manifest.liveSourcePage(mapOf("Referer" to ref)))
            }
        }
    }

    @Test
    fun liveClipUsesCompleteSegmentsWithinSelectedLimit() {
        TestHttpServer().use { server ->
            val segments = (1..20).joinToString("") { "#EXTINF:5,\n$it.ts\n" }
            server.put("/live.m3u8", "#EXTM3U\n#EXT-X-TARGETDURATION:5\n$segments")
            val resolver = StreamResolver(OkHttpTransport(OkHttpClient()))
            val manifest = resolver.probe(server.url("/live.m3u8"))
            fun count(seconds: Int) = resolver.planLiveClip(manifest, maxSeconds = seconds).tracks.single().segments.size
            assertEquals(3, count(16))
            assertEquals(12, count(60))
            assertEquals(20, count(300))
            assertThrows<IllegalArgumentException> { count(301) }
        }
    }

    @Test
    fun liveRefusedAndExpiredOrAuthDetected() {
        TestHttpServer().use { s ->
            s.put("/live.m3u8", "#EXTM3U\n#EXT-X-TARGETDURATION:2\n#EXTINF:2,\na.ts\n#EXTINF:2,\nb.ts\n")
            s.status("/gone.m3u8", 410)
            s.status("/auth.m3u8", 401)
            val r = StreamResolver(OkHttpTransport(OkHttpClient()))
            val live = r.probe(s.url("/live.m3u8"))
            assertTrue(live.live)
            assertEquals(RefusalReason.LIVE_NOT_SUPPORTED, live.refusal!!.reason)
            assertEquals(4.0, live.dvrWindowSec!!, 1e-9)
            assertEquals(RefusalReason.LINK_EXPIRED, assertThrows<StreamRefusedException> { r.probe(s.url("/gone.m3u8")) }.reason)
            assertEquals(RefusalReason.AUTHENTICATION_REQUIRED, assertThrows<StreamRefusedException> { r.probe(s.url("/auth.m3u8")) }.reason)
        }
    }

    @Test
    fun initSegmentProtectionBoxes() {
        assertEquals(ProtectionClass.UNENCRYPTED, ProtectionClassifier.classifyInitSegment(box("ftyp", ByteArray(8)) + box("moov", box("mvhd", ByteArray(20)))).cls)
        val wvId = "edef8ba979d64acea3c827dcd51d21ed".chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val pssh = box("pssh", ByteArray(4) + wvId + ByteArray(4))
        val p = ProtectionClassifier.classifyInitSegment(box("ftyp", ByteArray(8)) + box("moov", pssh))
        assertEquals(ProtectionClass.DRM_PROTECTED, p.cls); assertEquals("Widevine", p.system)
        val stsd = box("stsd", ByteArray(4) + byteArrayOf(0, 0, 0, 1) + box("encv", ByteArray(78)))
        val enc = box("moov", box("trak", box("mdia", box("minf", box("stbl", stsd)))))
        assertEquals(ProtectionClass.UNKNOWN_PROTECTION, ProtectionClassifier.classifyInitSegment(enc).cls)
    }

    @Test
    fun detectorSmoothHdsLowLatency() {
        val ism = """<?xml version="1.0"?><SmoothStreamingMedia MajorVersion="2" MinorVersion="0" Duration="100" IsLive="FALSE"><Protection><ProtectionHeader SystemID="9A04F079-9840-4286-AB92-E65BE0885F95">AAAA</ProtectionHeader></Protection><StreamIndex Type="video"/></SmoothStreamingMedia>"""
        val d = StreamDetector.detect(ism)!!
        assertEquals(StreamTechnology.SMOOTH_STREAMING, d.technology)
        assertEquals(ProtectionClass.DRM_PROTECTED, d.protection.cls)
        assertEquals(false, d.live)
        val clearIsm = """<SmoothStreamingMedia MajorVersion="2" IsLive="TRUE"><StreamIndex Type="video"/></SmoothStreamingMedia>"""
        assertEquals(ProtectionClass.UNENCRYPTED, StreamDetector.detect(clearIsm)!!.protection.cls)
        val f4m = """<manifest xmlns="http://ns.adobe.com/f4m/1.0"><streamType>recorded</streamType><media url="a"/></manifest>"""
        assertEquals(StreamTechnology.HDS, StreamDetector.detect(f4m)!!.technology)
        val f4mDrm = """<manifest xmlns="http://ns.adobe.com/f4m/2.0"><drmAdditionalHeader id="d">AA</drmAdditionalHeader></manifest>"""
        assertEquals(ProtectionClass.DRM_PROTECTED, StreamDetector.detect(f4mDrm)!!.protection.cls)
        val llhls = "#EXTM3U\n#EXT-X-SERVER-CONTROL:CAN-BLOCK-RELOAD=YES\n#EXT-X-PART-INF:PART-TARGET=0.5\n#EXT-X-TARGETDURATION:2\n"
        val ll = StreamDetector.detect(llhls)!!
        assertEquals(StreamTechnology.LOW_LATENCY_HLS, ll.technology)
        assertEquals(true, ll.live)
        assertNull(StreamDetector.detect("<html><video src=x></html>"))
        assertNotNull(StreamDetector.detect("<MPD type=\"static\"></MPD>"))
    }

    @Test
    fun smoothStreamingProbeIsDetectionOnly() {
        TestHttpServer().use { s ->
            s.put("/v.ism/Manifest", """<SmoothStreamingMedia MajorVersion="2" IsLive="FALSE"><StreamIndex Type="video"/></SmoothStreamingMedia>""")
            val m = StreamResolver(OkHttpTransport(OkHttpClient())).probe(s.url("/v.ism/Manifest"))
            assertEquals(StreamTechnology.SMOOTH_STREAMING, m.technology)
            assertEquals(RefusalReason.DETECTED_ONLY, m.refusal!!.reason)
        }
    }

    private fun box(type: String, payload: ByteArray): ByteArray {
        val bos = ByteArrayOutputStream()
        DataOutputStream(bos).use { it.writeInt(8 + payload.size); it.writeBytes(type); it.write(payload) }
        return bos.toByteArray()
    }
}
