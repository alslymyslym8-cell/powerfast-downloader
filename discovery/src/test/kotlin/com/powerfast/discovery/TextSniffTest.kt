package com.powerfast.discovery

import com.powerfast.discovery.Fixtures.identify
import com.powerfast.discovery.Fixtures.utf8
import com.powerfast.discovery.detect.TextSniffer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

class TextSniffTest {

    private val samples: List<Pair<String, String>> = listOf(
        "hls" to "#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:6\n#EXTINF:6.0,\nseg0.ts\n",
        "m3u" to "#EXTM3U\n#EXTINF:123,Artist - Title\nsong.mp3\n",
        "pls" to "[playlist]\nFile1=http://radio.example.org/stream\nNumberOfEntries=1\nVersion=2\n",
        "webvtt" to "WEBVTT\n\n00:00.000 --> 00:01.000\nHello\n",
        "srt" to "1\n00:00:01,000 --> 00:00:02,500\nHello\n\n2\n00:00:03,000 --> 00:00:04,000\nWorld\n",
        "ass" to "[Script Info]\nTitle: x\nScriptType: v4.00+\n\n[V4+ Styles]\n",
        "ssa" to "[Script Info]\nScriptType: v4.00\n",
        "scc" to "Scenarist_SCC V1.0\n\n00:00:00:00\t9420 9420\n",
        "vobsub-idx" to "# VobSub index file, v7 (do not modify this line!)\nsize: 720x576\n",
        "sbv" to "0:00:01.000,0:00:02.000\nHello\n",
        "microdvd" to "{0}{25}Hello|World\n{30}{50}Second\n",
        "lrc" to "[ti:Song]\n[ar:Artist]\n[00:12.00]Line one\n[00:17.20]Line two\n",
        "ics" to "BEGIN:VCALENDAR\nVERSION:2.0\nEND:VCALENDAR\n",
        "vcard" to "BEGIN:VCARD\nVERSION:4.0\nFN:Example\nEND:VCARD\n",
        "html" to "<!DOCTYPE html>\n<html><head><title>x</title></head><body></body></html>",
        "html" to "<!-- comment -->\n<html lang=\"ar\" dir=\"rtl\"><body>مرحبا</body></html>",
        "svg" to "<?xml version=\"1.0\"?>\n<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"1\" height=\"1\"></svg>",
        "dash-mpd" to "<?xml version=\"1.0\"?>\n<MPD xmlns=\"urn:mpeg:dash:schema:mpd:2011\" type=\"static\"><Period/></MPD>",
        "smooth-client-manifest" to "<?xml version=\"1.0\"?><SmoothStreamingMedia MajorVersion=\"2\" MinorVersion=\"0\" Duration=\"100\"></SmoothStreamingMedia>",
        "smooth-server-manifest" to "<?xml version=\"1.0\"?><smil xmlns=\"http://www.w3.org/2001/SMIL20/Language\"><head><meta name=\"clientManifestRelativePath\" content=\"a.ismc\"/></head></smil>",
        "hds-f4m" to "<?xml version=\"1.0\"?><manifest xmlns=\"http://ns.adobe.com/f4m/1.0\"><streamType>recorded</streamType></manifest>",
        "xspf" to "<?xml version=\"1.0\"?><playlist version=\"1\" xmlns=\"http://xspf.org/ns/0/\"><trackList/></playlist>",
        "asx" to "<asx version=\"3.0\"><entry><ref href=\"mms://x\"/></entry></asx>",
        "smil" to "<smil><body><video src=\"a.mp4\"/></body></smil>",
        "qtl" to "<?xml version=\"1.0\"?><?quicktime type=\"application/x-quicktime-media-link\"?><embed src=\"rtsp://x\"/>",
        "ttml" to "<?xml version=\"1.0\"?><tt xmlns=\"http://www.w3.org/ns/ttml\" xml:lang=\"en\"><body/></tt>",
        "sami" to "<SAMI><HEAD><TITLE>x</TITLE></HEAD><BODY></BODY></SAMI>",
        "rss" to "<?xml version=\"1.0\"?><rss version=\"2.0\"><channel/></rss>",
        "atom" to "<?xml version=\"1.0\"?><feed xmlns=\"http://www.w3.org/2005/Atom\"></feed>",
        "plist-xml" to "<?xml version=\"1.0\"?><!DOCTYPE plist PUBLIC \"-//Apple//DTD PLIST 1.0//EN\" \"http://www.apple.com/DTDs/PropertyList-1.0.dtd\"><plist version=\"1.0\"><dict/></plist>",
        "fb2" to "<?xml version=\"1.0\"?><FictionBook xmlns=\"http://www.gribuser.ru/xml/fictionbook/2.0\"></FictionBook>",
        "kml" to "<?xml version=\"1.0\"?><kml xmlns=\"http://www.opengis.net/kml/2.2\"/>",
        "gpx" to "<?xml version=\"1.0\"?><gpx version=\"1.1\" creator=\"t\"/>",
        "collada" to "<?xml version=\"1.0\"?><COLLADA xmlns=\"http://www.collada.org/2005/11/COLLADASchema\" version=\"1.4.1\"/>",
        "amf" to "<?xml version=\"1.0\"?><amf unit=\"millimeter\"/>",
        "x3d" to "<?xml version=\"1.0\"?><X3D profile=\"Interchange\"/>",
        "ovf" to "<?xml version=\"1.0\"?><Envelope xmlns=\"http://schemas.dmtf.org/ovf/envelope/1\"/>",
        "metalink" to "<?xml version=\"1.0\"?><metalink xmlns=\"urn:ietf:params:xml:ns:metalink\"/>",
        "nzb" to "<?xml version=\"1.0\"?><!DOCTYPE nzb PUBLIC \"-//newzBin//DTD NZB 1.1//EN\" \"http://www.newzbin.com/DTD/nzb/nzb-1.1.dtd\"><nzb/>",
        "xml" to "<?xml version=\"1.0\"?><catalog><book/></catalog>",
        "json" to "{\"a\": [1, 2, {\"b\": null}], \"c\": true}",
        "gltf" to "{\"asset\": {\"version\": \"2.0\"}, \"scenes\": []}",
        "ipynb" to "{\"cells\": [], \"metadata\": {}, \"nbformat\": 4, \"nbformat_minor\": 5}",
        "har" to "{\"log\": {\"version\": \"1.2\", \"creator\": {\"name\": \"x\"}, \"entries\": []}}",
        "geojson" to "{\"type\": \"FeatureCollection\", \"features\": []}",
        "yaml" to "%YAML 1.2\n---\na: 1\n",
        "yaml" to "---\nname: demo\nversion: 1\nitems: []\n",
        "csv" to "a,b,c\n1,2,3\n4,5,6\n7,8,9\n",
        "tsv" to "a\tb\n1\t2\n3\t4\n5\t6\n",
        "stl" to "solid cube\n facet normal 0 0 1\n  outer loop\n   vertex 0 0 0\n  endloop\n endfacet\nendsolid cube\n",
        "obj" to "# obj\nmtllib a.mtl\nv 0 0 0\nv 1 0 0\nv 0 1 0\nf 1 2 3\n",
        "iges" to "This is a test IGES start section                                       S      1\n",
        "cue" to "FILE \"disc.bin\" BINARY\n  TRACK 01 MODE1/2352\n    INDEX 01 00:00:00\n",
        "intel-hex" to ":10010000214601360121470136007EFE09D2190140\n:00000001FF\n",
        "eml" to "Received: from x\nMessage-ID: <1@x>\nSubject: hi\nFrom: a@example.org\n\nbody\n",
        "mhtml" to "From: <Saved by Blink>\nSubject: page\nMIME-Version: 1.0\nContent-Type: multipart/related;\n\n",
        "mbox" to "From a@example.org Thu Jan  1 00:00:00 2026\nFrom: a@example.org\nSubject: hi\n\nbody\n",
        "ram" to "rtsp://media.example.org/a.rm\n",
        "text" to "Just some plain words, nothing more.\nAnother line here.",
    )

    @TestFactory
    fun eachTextFormat(): List<DynamicTest> = samples.mapIndexed { i, (format, text) ->
        DynamicTest.dynamicTest("$i $format") {
            val id = identify(utf8(text))
            assertEquals(format, id.formatId, "got ${id.candidates.take(3).map { it.formatId to it.confidence }}")
            assertTrue(id.verdict != Verdict.UNKNOWN, "$format verdict")
            assertTrue(id.best!!.contentVerified)
        }
    }

    @Test
    fun utf16AndBomsDecode() {
        val bom8 = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + utf8("WEBVTT\n\n")
        assertEquals("webvtt", identify(bom8).formatId)
        val le = byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + "[Script Info]\nScriptType: v4.00+\n".toByteArray(Charsets.UTF_16LE)
        assertEquals("ass", identify(le).formatId)
        val be = byteArrayOf(0xFE.toByte(), 0xFF.toByte()) + "<?xml version=\"1.0\"?><tt xmlns=\"http://www.w3.org/ns/ttml\"/>".toByteArray(Charsets.UTF_16BE)
        assertEquals("ttml", identify(be).formatId)
        val leNoBom = "1\n00:00:01,000 --> 00:00:02,000\nhi\n".toByteArray(Charsets.UTF_16LE)
        assertEquals("srt", identify(leNoBom).formatId)
        assertEquals("UTF-16LE", TextSniffer.decode(leNoBom)!!.encoding)
    }

    @Test
    fun binaryIsNotText() {
        assertNull(TextSniffer.decode(Fixtures.noise(512)))
        assertNull(TextSniffer.decode(Fixtures.hex("89504E470D0A1A0A0000000D49484452")))
        assertNull(TextSniffer.decode(ByteArray(0)))
    }

    @Test
    fun truncatedUtf8AtTheEndIsTolerated() {
        val s = utf8("#EXTM3U\n#EXTINF:5,\nسلام.ts\n")
        val cut = s.copyOf(s.size - 3) // cut inside a multi-byte sequence
        assertNotNull(TextSniffer.decode(cut))
    }

    @Test
    fun rootElementSkipsPrologue() {
        assertEquals("MPD", TextSniffer.rootElement("<?xml version=\"1.0\"?>\n<!-- c -->\n<!DOCTYPE x [<!ENTITY a \"b\">]>\n<MPD/>"))
        assertEquals("tt:tt", TextSniffer.rootElement("<tt:tt xmlns:tt=\"x\"/>"))
        assertNull(TextSniffer.rootElement("no markup"))
        assertNull(TextSniffer.rootElement("<!-- never closed"))
    }

    @Test
    fun jsonPrefixCheck() {
        assertTrue(TextSniffer.looksLikeJson("{\"a\": [1, 2"))
        assertTrue(TextSniffer.looksLikeJson("[{\"x\": \"]}\"}]"))
        assertFalse(TextSniffer.looksLikeJson("{\"a\": 1}}"))
        assertFalse(TextSniffer.looksLikeJson("{a: hello}"))
        assertFalse(TextSniffer.looksLikeJson("{\"a\": 1} trailing"))
    }

    @Test
    fun solidHeaderOfBinaryStlIsWeak() {
        val id = identify(utf8("solid exported by some tool"))
        val stl = id.candidates.first { it.formatId == "stl" }
        assertTrue(stl.confidence < 0.5, "binary STL headers can begin with 'solid'")
    }
}
