package com.powerfast.streams

import com.powerfast.streams.dash.DashParser
import com.powerfast.streams.dash.IsoDuration
import com.powerfast.streams.dash.SegmentTemplateFormat
import com.powerfast.streams.dash.SidxParser
import com.powerfast.streams.model.ByteRange
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamRefusedException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream

class DashParserTest {
    private val url = "https://cdn.example.test/vod/manifest.mpd?sig=1"

    private val mpd = """
        <?xml version="1.0" encoding="UTF-8"?>
        <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT0H0M20.0S" minBufferTime="PT2S" profiles="urn:mpeg:dash:profile:isoff-live:2011">
          <BaseURL>media/</BaseURL>
          <Period id="p0">
            <AdaptationSet id="1" contentType="video" mimeType="video/mp4" segmentAlignment="true">
              <SegmentTemplate timescale="1000" duration="4000" startNumber="1" initialization="${'$'}RepresentationID${'$'}/init.mp4" media="${'$'}RepresentationID${'$'}/seg-${'$'}Number%05d${'$'}.m4s"/>
              <Representation id="v720" bandwidth="2500000" width="1280" height="720" codecs="avc1.64001f" frameRate="30000/1001"/>
              <Representation id="v360" bandwidth="800000" width="640" height="360" codecs="avc1.4d401e">
                <BaseURL>low/</BaseURL>
              </Representation>
            </AdaptationSet>
            <AdaptationSet id="2" contentType="audio" mimeType="audio/mp4" lang="ar">
              <Role schemeIdUri="urn:mpeg:dash:role:2011" value="main"/>
              <AudioChannelConfiguration schemeIdUri="urn:mpeg:dash:23003:3:audio_channel_configuration:2011" value="2"/>
              <SegmentTemplate timescale="48000" initialization="a/init.mp4" media="a/${'$'}Time${'$'}.m4s">
                <SegmentTimeline>
                  <S t="0" d="192000" r="3"/>
                  <S d="96000"/>
                </SegmentTimeline>
              </SegmentTemplate>
              <Representation id="aud" bandwidth="128000" codecs="mp4a.40.2" audioSamplingRate="48000"/>
            </AdaptationSet>
            <AdaptationSet id="3" contentType="text" mimeType="text/vtt" lang="en">
              <Representation id="sub-en" bandwidth="500"><BaseURL>subs/en.vtt</BaseURL></Representation>
            </AdaptationSet>
          </Period>
        </MPD>
    """.trimIndent()

    @Test
    fun templateNumberTimelineTimeAndBaseUrlChain() {
        val m = DashParser.parse(mpd, url)
        assertFalse(m.live)
        assertEquals(20.0, m.durationSec!!, 1e-9)
        val p = m.periods.single()
        assertEquals(20.0, p.durationSec!!, 1e-9)
        val video = p.adaptationSets[0]
        val v720 = video.representations[0]
        assertEquals(MediaKind.VIDEO, video.kindOf(v720))
        assertEquals(Container.FMP4, video.containerOf(v720))
        assertEquals(29.97, v720.frameRate!!, 0.01)
        assertEquals("https://cdn.example.test/vod/media/", v720.baseUrl)
        val e = DashParser.expand(v720, p.durationSec)
        assertEquals("https://cdn.example.test/vod/media/v720/init.mp4", e.initUrl)
        assertEquals(5, e.media.size)
        assertEquals("https://cdn.example.test/vod/media/v720/seg-00001.m4s", e.media[0].first)
        assertEquals("https://cdn.example.test/vod/media/v720/seg-00005.m4s", e.media[4].first)
        assertEquals(4.0, e.media[0].third, 1e-9)

        val v360 = video.representations[1]
        assertEquals("https://cdn.example.test/vod/media/low/", v360.baseUrl)
        assertEquals("https://cdn.example.test/vod/media/low/v360/seg-00002.m4s", DashParser.expand(v360, 20.0).media[1].first)

        val audioSet = p.adaptationSets[1]
        val aud = audioSet.representations.single()
        assertEquals(MediaKind.AUDIO, audioSet.kindOf(aud))
        assertEquals("2", aud.channels)
        assertEquals(listOf("main"), audioSet.roles)
        val ae = DashParser.expand(aud, 20.0)
        assertEquals(5, ae.media.size) // r=3 → 4 segments, then one more
        assertEquals("https://cdn.example.test/vod/media/a/0.m4s", ae.media[0].first)
        assertEquals("https://cdn.example.test/vod/media/a/576000.m4s", ae.media[3].first)
        assertEquals("https://cdn.example.test/vod/media/a/768000.m4s", ae.media[4].first)
        assertEquals(2.0, ae.media[4].third, 1e-9)

        val text = p.adaptationSets[2]
        val sub = text.representations.single()
        assertEquals(MediaKind.SUBTITLE, text.kindOf(sub))
        assertEquals(Container.WEBVTT, text.containerOf(sub))
        val se = DashParser.expand(sub, 20.0)
        assertEquals("https://cdn.example.test/vod/media/subs/en.vtt", se.media.single().first)
        assertNull(se.initUrl)
    }

    @Test
    fun timelineRepeatUntilPeriodEnd() {
        val x = """
            <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT10S">
             <Period><AdaptationSet mimeType="video/mp4">
              <SegmentTemplate timescale="10" media="s${'$'}Number${'$'}.m4s" startNumber="0">
                <SegmentTimeline><S t="0" d="20" r="-1"/></SegmentTimeline>
              </SegmentTemplate>
              <Representation id="r" bandwidth="1"/>
             </AdaptationSet></Period></MPD>
        """.trimIndent()
        val m = DashParser.parse(x, "https://h.test/a.mpd")
        val e = DashParser.expand(m.periods[0].adaptationSets[0].representations[0], m.periods[0].durationSec)
        assertEquals(5, e.media.size)
        assertEquals("https://h.test/s0.m4s", e.media[0].first)
        assertEquals("https://h.test/s4.m4s", e.media[4].first)
    }

    @Test
    fun segmentListAndSegmentBase() {
        val x = """
            <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT6S">
             <Period>
              <AdaptationSet mimeType="video/mp4">
               <Representation id="list" bandwidth="1">
                <BaseURL>https://media.test/list/file.mp4</BaseURL>
                <SegmentList timescale="1" duration="2">
                  <Initialization sourceURL="init.mp4"/>
                  <SegmentURL media="s1.m4s"/>
                  <SegmentURL mediaRange="100-199"/>
                  <SegmentURL media="s3.m4s" mediaRange="0-9"/>
                </SegmentList>
               </Representation>
               <Representation id="base" bandwidth="2">
                <BaseURL>https://media.test/base/whole.mp4</BaseURL>
                <SegmentBase indexRange="800-899"><Initialization range="0-799"/></SegmentBase>
               </Representation>
              </AdaptationSet>
             </Period></MPD>
        """.trimIndent()
        val reps = DashParser.parse(x, "https://h.test/a.mpd").periods[0].adaptationSets[0].representations
        val l = DashParser.expand(reps[0], 6.0)
        assertEquals("https://media.test/list/init.mp4", l.initUrl)
        assertEquals(3, l.media.size)
        assertEquals("https://media.test/list/s1.m4s", l.media[0].first)
        assertEquals("https://media.test/list/file.mp4", l.media[1].first)
        assertEquals(ByteRange(100, 100), l.media[1].second)
        assertEquals(2.0, l.media[2].third, 1e-9)
        val b = DashParser.expand(reps[1], 6.0)
        assertEquals(ByteRange(800, 100), b.indexRange)
        assertEquals(ByteRange(0, 800), reps[1].base!!.initializationRange)
    }

    @Test
    fun multiPeriodDurationsAndDynamic() {
        val x = """
            <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="dynamic" timeShiftBufferDepth="PT30M" availabilityStartTime="2026-01-01T00:00:00Z">
             <Period id="a" start="PT0S"><AdaptationSet mimeType="video/mp4"><Representation id="r" bandwidth="1"/></AdaptationSet></Period>
             <Period id="b" start="PT1M"><AdaptationSet mimeType="video/mp4"><Representation id="r" bandwidth="1"/></AdaptationSet></Period>
            </MPD>
        """.trimIndent()
        val m = DashParser.parse(x, "https://h.test/live.mpd")
        assertTrue(m.live)
        assertEquals(1800.0, m.timeShiftBufferDepthSec!!, 1e-9)
        assertEquals(60.0, m.periods[0].durationSec!!, 1e-9)
        assertNull(m.periods[1].durationSec)
    }

    @Test
    fun doctypeRefused() {
        val e = assertThrows<StreamRefusedException> {
            DashParser.parse("<?xml version=\"1.0\"?><!DOCTYPE x [<!ENTITY e SYSTEM \"file:///etc/passwd\">]><MPD>&e;</MPD>", url)
        }
        assertEquals(RefusalReason.MALFORMED, e.reason)
    }

    @Test
    fun templateFormatAndDurations() {
        assertEquals("v-0042-\$-7-x.m4s", SegmentTemplateFormat.expand("v-\$Number%04d\$-\$\$-\$Time\$-\$RepresentationID\$.m4s", "x", 42, 7, null))
        assertEquals("b500.m4s", SegmentTemplateFormat.expand("b\$Bandwidth\$.m4s", "r", 1, 0, 500))
        assertEquals(3723.5, IsoDuration.seconds("PT1H2M3.5S")!!, 1e-9)
        assertEquals(93600.0, IsoDuration.seconds("P1DT2H")!!, 1e-9)
        assertNull(IsoDuration.seconds("garbage"))
    }

    @Test
    fun sidxReferences() {
        val bos = ByteArrayOutputStream()
        DataOutputStream(bos).use { o ->
            o.writeInt(32 + 12 * 2); o.writeBytes("sidx")
            o.writeInt(0) // version 0, flags
            o.writeInt(1); o.writeInt(1000) // reference_ID, timescale
            o.writeInt(0); o.writeInt(0) // earliest_presentation_time, first_offset
            o.writeShort(0); o.writeShort(2)
            o.writeInt(5000); o.writeInt(2000); o.writeInt(0x90000000.toInt())
            o.writeInt(6000); o.writeInt(1500); o.writeInt(0x90000000.toInt())
        }
        val bytes = bos.toByteArray()
        val refs = SidxParser.parse(bytes, 800)
        assertEquals(2, refs.size)
        assertEquals(ByteRange(800L + bytes.size, 5000), refs[0].range)
        assertEquals(ByteRange(800L + bytes.size + 5000, 6000), refs[1].range)
        assertEquals(2.0, refs[0].durationSec, 1e-9)
    }
}
