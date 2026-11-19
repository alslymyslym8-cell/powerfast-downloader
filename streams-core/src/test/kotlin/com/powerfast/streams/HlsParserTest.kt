package com.powerfast.streams

import com.powerfast.streams.hls.AttributeList
import com.powerfast.streams.hls.HlsMasterPlaylist
import com.powerfast.streams.hls.HlsMediaPlaylist
import com.powerfast.streams.hls.HlsParser
import com.powerfast.streams.model.ByteRange
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamRefusedException
import com.powerfast.streams.plan.StreamResolver
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class HlsParserTest {
    private val base = "https://cdn.example.test/show/master.m3u8"

    private val master = """
        #EXTM3U
        #EXT-X-VERSION:6
        #EXT-X-INDEPENDENT-SEGMENTS
        #EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID="aud",LANGUAGE="ar",NAME="العربية",DEFAULT=YES,AUTOSELECT=YES,CHANNELS="2",URI="audio/ar.m3u8"
        #EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID="aud",LANGUAGE="en",NAME="English",DEFAULT=NO,URI="audio/en.m3u8"
        #EXT-X-MEDIA:TYPE=SUBTITLES,GROUP-ID="subs",LANGUAGE="ar",NAME="Arabic",DEFAULT=NO,FORCED=NO,URI="subs/ar.m3u8"
        #EXT-X-MEDIA:TYPE=CLOSED-CAPTIONS,GROUP-ID="cc",LANGUAGE="en",NAME="CC",INSTREAM-ID="CC1"
        #EXT-X-STREAM-INF:BANDWIDTH=5000000,AVERAGE-BANDWIDTH=4500000,RESOLUTION=1920x1080,CODECS="avc1.640028,mp4a.40.2",FRAME-RATE=29.970,AUDIO="aud",SUBTITLES="subs",CLOSED-CAPTIONS="cc"
        v1080/index.m3u8
        #EXT-X-STREAM-INF:BANDWIDTH=1400000,RESOLUTION=854x480,CODECS="avc1.4d401e,mp4a.40.2",AUDIO="aud",SUBTITLES="subs"
        /abs/v480/index.m3u8
        #EXT-X-STREAM-INF:BANDWIDTH=128000,CODECS="mp4a.40.2"
        https://other.example.test/audio-only.m3u8
        #EXT-X-I-FRAME-STREAM-INF:BANDWIDTH=90000,URI="iframes.m3u8"
    """.trimIndent()

    @Test
    fun masterVariantsAndRenditions() {
        val pl = HlsParser.parse(master, base) as HlsMasterPlaylist
        assertEquals(3, pl.variants.size)
        val v = pl.variants[0]
        assertEquals("https://cdn.example.test/show/v1080/index.m3u8", v.uri)
        assertEquals(5_000_000L, v.bandwidth)
        assertEquals(4_500_000L, v.averageBandwidth)
        assertEquals(1920, v.width); assertEquals(1080, v.height)
        assertEquals("avc1.640028,mp4a.40.2", v.codecs) // quoted value with a comma
        assertEquals(29.97, v.frameRate!!, 1e-9)
        assertEquals("aud", v.audioGroup); assertEquals("subs", v.subtitleGroup)
        assertEquals("https://cdn.example.test/abs/v480/index.m3u8", pl.variants[1].uri)
        assertEquals("https://other.example.test/audio-only.m3u8", pl.variants[2].uri)
        assertEquals(1, pl.iFrameVariantCount)

        val audio = pl.media.filter { it.type == "AUDIO" }
        assertEquals(2, audio.size)
        assertEquals("العربية", audio[0].name)
        assertEquals("ar", audio[0].language)
        assertTrue(audio[0].isDefault)
        assertEquals("https://cdn.example.test/show/audio/ar.m3u8", audio[0].uri)
        assertEquals("2", audio[0].channels)
        val subs = pl.media.single { it.type == "SUBTITLES" }
        assertEquals("https://cdn.example.test/show/subs/ar.m3u8", subs.uri)
        assertNull(pl.media.single { it.type == "CLOSED-CAPTIONS" }.uri)
    }

    private val media = """
        #EXTM3U
        #EXT-X-VERSION:7
        #EXT-X-TARGETDURATION:6
        #EXT-X-MEDIA-SEQUENCE:100
        #EXT-X-DISCONTINUITY-SEQUENCE:3
        #EXT-X-PLAYLIST-TYPE:VOD
        #EXT-X-MAP:URI="init.mp4",BYTERANGE="720@0"
        #EXTINF:6.006,first
        #EXT-X-BYTERANGE:1000@720
        media.mp4
        #EXTINF:6.006,
        #EXT-X-BYTERANGE:1200
        media.mp4
        #EXT-X-DISCONTINUITY
        #EXTINF:4.5,
        seg3.m4s?token=abc
        #EXT-X-GAP
        #EXTINF:6,
        seg4.m4s
        #EXT-X-ENDLIST
    """.trimIndent()

    @Test
    fun mediaPlaylistMapRangesDiscontinuityGapEndlist() {
        val pl = HlsParser.parse(media, "https://cdn.example.test/v/index.m3u8") as HlsMediaPlaylist
        assertEquals(6.0, pl.targetDurationSec)
        assertEquals(100, pl.mediaSequence)
        assertTrue(pl.endList)
        assertFalse(pl.live)
        assertEquals(4, pl.segments.size)
        val s0 = pl.segments[0]
        assertEquals("first", s0.title)
        assertEquals(ByteRange(720, 1000), s0.byteRange)
        assertEquals(ByteRange(1720, 1200), pl.segments[1].byteRange) // continues after the previous range
        assertEquals("https://cdn.example.test/v/init.mp4", s0.map!!.uri)
        assertEquals(ByteRange(0, 720), s0.map!!.byteRange)
        assertEquals(100L, s0.mediaSequence); assertEquals(103L, pl.segments[3].mediaSequence)
        assertFalse(pl.segments[1].discontinuity)
        assertTrue(pl.segments[2].discontinuity)
        assertEquals(3L, pl.segments[1].discontinuitySequence)
        assertEquals(4L, pl.segments[2].discontinuitySequence)
        assertEquals("https://cdn.example.test/v/seg3.m4s?token=abc", pl.segments[2].uri)
        assertTrue(pl.segments[3].gap)
        assertEquals(6.006 + 6.006 + 4.5 + 6, pl.durationSec, 1e-9)

        val plan = StreamResolver.hlsTrackPlan("main", MediaKind.MUXED, pl)
        assertEquals(Container.FMP4, plan.container)
        assertEquals(ByteRange(0, 720), plan.init!!.range)
        assertEquals(5, plan.parts.size)
        assertTrue(plan.segments[3].gap)
    }

    @Test
    fun liveWithoutEndlistAndEventType() {
        val live = "#EXTM3U\n#EXT-X-TARGETDURATION:4\n#EXT-X-MEDIA-SEQUENCE:7\n#EXTINF:4,\na.ts\n#EXTINF:4,\nb.ts\n"
        val pl = HlsParser.parse(live, base) as HlsMediaPlaylist
        assertTrue(pl.live)
        val event = "#EXTM3U\n#EXT-X-PLAYLIST-TYPE:EVENT\n#EXT-X-TARGETDURATION:4\n#EXTINF:4,\na.ts\n"
        assertTrue((HlsParser.parse(event, base) as HlsMediaPlaylist).live)
        val vodNoEnd = "#EXTM3U\n#EXT-X-PLAYLIST-TYPE:VOD\n#EXT-X-TARGETDURATION:4\n#EXTINF:4,\na.ts\n"
        assertFalse((HlsParser.parse(vodNoEnd, base) as HlsMediaPlaylist).live)
    }

    @Test
    fun keysAndIv() {
        val text = """
            #EXTM3U
            #EXT-X-TARGETDURATION:4
            #EXT-X-MEDIA-SEQUENCE:5
            #EXT-X-KEY:METHOD=AES-128,URI="https://keys.example.test/k1",IV=0x000102030405060708090A0B0C0D0E0F
            #EXTINF:4,
            a.ts
            #EXT-X-KEY:METHOD=AES-128,URI="k2"
            #EXTINF:4,
            b.ts
            #EXT-X-KEY:METHOD=NONE
            #EXTINF:4,
            c.ts
            #EXT-X-ENDLIST
        """.trimIndent()
        val pl = HlsParser.parse(text, base) as HlsMediaPlaylist
        assertEquals(3, pl.keys.size)
        assertArrayEquals(ByteArray(16) { it.toByte() }, pl.segments[0].key!!.iv)
        assertEquals("https://cdn.example.test/show/k2", pl.segments[1].key!!.uri)
        assertNull(pl.segments[2].key)
        val plan = StreamResolver.hlsTrackPlan("main", MediaKind.MUXED, pl)
        assertEquals(Container.MPEG_TS, plan.container)
        // No IV attribute: the media sequence number (6) as a 128-bit big-endian value.
        assertArrayEquals(ByteArray(16).also { it[15] = 6 }, plan.segments[1].key!!.iv)
        assertNull(plan.segments[2].key)
        assertArrayEquals(ByteArray(16).also { it[15] = 0x2a }, HlsParser.parseIv("0x2A"))
    }

    @Test
    fun variableSubstitution() {
        val text = "#EXTM3U\n#EXT-X-DEFINE:NAME=\"p\",VALUE=\"seg\"\n#EXT-X-TARGETDURATION:2\n#EXTINF:2,\n{\$p}1.ts\n#EXT-X-ENDLIST\n"
        val pl = HlsParser.parse(text, base) as HlsMediaPlaylist
        assertEquals("https://cdn.example.test/show/seg1.ts", pl.segments[0].uri)
    }

    @Test
    fun changingMapIsRefusedNotMisjoined() {
        val text = "#EXTM3U\n#EXT-X-TARGETDURATION:2\n#EXT-X-MAP:URI=\"i1.mp4\"\n#EXTINF:2,\na.m4s\n#EXT-X-DISCONTINUITY\n#EXT-X-MAP:URI=\"i2.mp4\"\n#EXTINF:2,\nb.m4s\n#EXT-X-ENDLIST\n"
        val pl = HlsParser.parse(text, base) as HlsMediaPlaylist
        val e = assertThrows<StreamRefusedException> { StreamResolver.hlsTrackPlan("main", MediaKind.MUXED, pl) }
        assertEquals(RefusalReason.UNSUPPORTED, e.reason)
    }

    @Test
    fun notAPlaylistAndMalformed() {
        assertEquals(RefusalReason.NOT_A_STREAM, assertThrows<StreamRefusedException> { HlsParser.parse("<html>", base) }.reason)
        assertEquals(RefusalReason.MALFORMED, assertThrows<StreamRefusedException> { HlsParser.parse("#EXTM3U\na.ts\n", base) }.reason)
        assertEquals(RefusalReason.MALFORMED, assertThrows<StreamRefusedException> { HlsParser.parse("#EXTM3U\n#EXTINF:x,\na.ts\n", base) }.reason)
    }

    @Test
    fun attributeListQuotedCommas() {
        val a = AttributeList.parse("""BANDWIDTH=1,CODECS="a,b",NAME="x=y", URI="u"""")
        assertEquals("1", a["BANDWIDTH"]); assertEquals("a,b", a["CODECS"]); assertEquals("x=y", a["NAME"]); assertEquals("u", a["URI"])
    }
}
