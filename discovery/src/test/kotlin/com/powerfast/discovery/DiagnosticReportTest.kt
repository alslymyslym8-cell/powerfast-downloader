package com.powerfast.discovery

import com.powerfast.discovery.Fixtures.ascii
import com.powerfast.discovery.Fixtures.bytes
import com.powerfast.discovery.Fixtures.h
import com.powerfast.discovery.Fixtures.hex
import com.powerfast.discovery.Fixtures.utf8
import com.powerfast.discovery.adapter.EngineSelection
import com.powerfast.discovery.report.DiagnosticReport
import com.powerfast.discovery.util.Bytes
import com.powerfast.discovery.util.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class DiagnosticReportTest {
    private val engine = DiscoveryEngine(Fixtures.registries, clock = { Instant.parse("2026-11-19T12:00:00Z") })

    @Suppress("UNCHECKED_CAST")
    private fun json(r: DiscoveryResult) = Json.parse(r.report.toJson()) as Map<String, Any?>

    @Test fun unknownResourceReportHasEveryDirectiveField() {
        val head = ascii("ZQX1") + hex("0000002A") + Fixtures.noise(1024)
        val r = engine.discover(ResourceEvidence(url = "https://data.example.org/files/sample.qqq", httpStatus = 200, httpProtocol = "h2",
            headers = h("Content-Type" to "application/octet-stream", "Server" to "x", "Set-Cookie" to "sid=1"), headBytes = head, totalSize = 1_000_000, source = "probe"))
        assertEquals(Verdict.UNKNOWN, r.identification.verdict)
        val j = json(r)
        for (k in listOf("reportVersion", "generatedAt", "engine", "source", "verdict", "format", "confidence", "candidates", "conflicts", "observable", "headers",
            "bytes", "containerGuesses", "transport", "protection", "capabilities", "rulesNeedingMoreBytes", "dependenciesNeeded", "suggestedAdapterCategory", "notes", "nextSteps")) {
            assertTrue(j.containsKey(k), "missing $k")
        }
        assertEquals(1L, j["reportVersion"]); assertEquals("2026-11-19T12:00:00Z", j["generatedAt"])
        assertEquals("UNKNOWN", j["verdict"]); assertEquals("unknown", j["format"]); assertEquals("probe", j["source"])
        val bytesInfo = j["bytes"] as Map<*, *>
        assertEquals(Bytes.hex(head, 0, 64), bytesInfo["hexFirstBytes"])
        assertTrue((bytesInfo["entropyBitsPerByte"] as Double) > 7.0)
        assertEquals(false, bytesInfo["looksLikeText"])
        val obs = j["observable"] as Map<*, *>
        assertEquals("qqq", obs["declaredExtension"]); assertEquals(1_000_000L, obs["totalSize"]); assertEquals("h2", obs["httpProtocol"])
        assertEquals("REDACTED", (j["headers"] as Map<*, *>)["Set-Cookie"])
        val guesses = (j["containerGuesses"] as List<*>).map { (it as Map<*, *>)["structure"] }
        assertTrue("compressed or encrypted payload" in guesses, guesses.toString())
        assertEquals("FORMAT_DETECTOR", j["suggestedAdapterCategory"])
        assertTrue((j["nextSteps"] as List<*>).any { it.toString().contains("Directive §18") })
        assertEquals("Unknown protection mechanism", (j["protection"] as Map<*, *>)["class"])
        val caps = j["capabilities"] as Map<*, *>
        assertEquals("Unknown", (caps["DETECT"] as Map<*, *>)["status"])
        assertTrue(r.download is EngineSelection.Selected, "raw bytes of an unknown resource can still be transferred over https")
    }

    @Test fun containerGuessesForStructuredUnknowns() {
        fun g(b: ByteArray, size: Long? = null) = DiagnosticReport.containerGuesses(b, size).map { it.structure }
        assertTrue("ISOBMFF/QuickTime-like box" in g(hex("00000010") + ascii("zzzz") + ByteArray(8)))
        assertTrue("RIFF/IFF-like chunk" in g(ascii("ABCD") + hex("10000000") + ascii("WXYZ") + ByteArray(8)))
        val ts = ByteArray(188 * 3 + 1).also { for (k in 0..2) it[k * 188] = 0x47 }
        assertTrue("MPEG transport stream-like" in g(ts))
        assertTrue("embedded ZIP" in g(ascii("MZ") + ByteArray(100) + hex("504B0304") + ByteArray(10)))
        assertTrue("embedded PNG" in g(ByteArray(10) + hex("89504E470D0A1A0A")))
        assertTrue("zero-filled header" in g(ByteArray(4096)))
        assertTrue("highly repetitive data" in g(ByteArray(4096)))
        assertTrue("key/value text" in g(utf8("a = 1\nb = 2\nc: 3\n")))
        assertTrue("ASN.1 DER-like" in g(hex("308203A1") + ByteArray(16)))
        assertTrue(g(ByteArray(0)).isEmpty())
    }

    @Test fun identifiedResourceReport() {
        val r = engine.discover(ResourceEvidence(url = "https://example.org/a.png", headBytes = hex("89504E470D0A1A0A0000000D49484452"), totalSize = 16))
        val j = json(r)
        assertEquals("IDENTIFIED", j["verdict"]); assertEquals("png", j["format"])
        val top = (j["candidates"] as List<*>).first() as Map<*, *>
        assertEquals("png", top["format"]); assertEquals(true, top["contentVerified"])
        assertTrue((top["evidence"] as List<*>).isNotEmpty())
        assertEquals("Unencrypted", (j["protection"] as Map<*, *>)["class"])
        val caps = j["capabilities"] as Map<*, *>
        assertEquals("Partially Supported", (caps["DOWNLOAD"] as Map<*, *>)["status"])
        assertEquals("core.http-segmented", (caps["DOWNLOAD"] as Map<*, *>)["adapter"])
        assertEquals("Detection Only", (caps["PLAY"] as Map<*, *>)["status"])
    }

    @Test fun manifestReportAndSuggestion() {
        val r = engine.discover(ResourceEvidence(url = "https://example.org/live.m3u8", headBytes = utf8("#EXTM3U\n#EXT-X-TARGETDURATION:2\n#EXTINF:2,\na.ts\n")))
        val j = json(r)
        val m = j["manifest"] as Map<*, *>
        assertEquals("HLS_MEDIA", m["kind"]); assertEquals(null, m["live"]); assertEquals(true, m["truncated"])
        assertEquals("STREAMING_ENGINE", j["suggestedAdapterCategory"])
        assertTrue((j["dependenciesNeeded"] as List<*>).any { it.toString().contains("streaming engine") })
    }

    @Test fun htmlReportSuggestsExtractor() {
        val r = engine.discover(ResourceEvidence(url = "https://example.org/v.mp4", headBytes = utf8("<!doctype html><html>sign in</html>")))
        val j = json(r)
        assertEquals("EXTRACTOR", j["suggestedAdapterCategory"])
        assertTrue((j["conflicts"] as List<*>).any { (it as Map<*, *>)["type"] == "HTML_INSTEAD_OF_FILE" })
        assertTrue((j["nextSteps"] as List<*>).any { it.toString().contains("user's own session") })
    }

    @Test fun protocolReports() {
        val rtsp = json(engine.discover(ResourceEvidence(url = "rtsp://cam.local/stream")))
        assertEquals("STREAMING_ENGINE", rtsp["suggestedAdapterCategory"])
        val sftp = json(engine.discover(ResourceEvidence(url = "sftp://host/f.bin")))
        assertEquals("PROTOCOL_CLIENT", sftp["suggestedAdapterCategory"])
        val unknown = json(engine.discover(ResourceEvidence(url = "newproto://x/y")))
        assertEquals("PROTOCOL_CLIENT", unknown["suggestedAdapterCategory"])
        assertTrue(((unknown["transport"] as Map<*, *>)["resemblesKnownProtocol"] as String).startsWith("no"))
        val noBytes = json(engine.discover(ResourceEvidence(url = "https://x/a.bin")))
        assertTrue((noBytes["nextSteps"] as List<*>).any { it.toString().contains("first 4096 bytes") })
        assertEquals(null, noBytes["bytes"])
    }

    @Test fun reportNeedsMoreBytesForIso() {
        val r = engine.discover(ResourceEvidence(url = "https://x/disc.iso", headBytes = ByteArray(4096), totalSize = 700_000_000))
        val j = json(r)
        assertTrue((j["rulesNeedingMoreBytes"] as List<*>).any { it.toString().startsWith("iso9660-1") })
        assertTrue((j["containerGuesses"] as List<*>).any { (it as Map<*, *>)["structure"] == "zero-filled header" })
        assertEquals("iso9660", j["format"], "declared .iso with starved ISO rules stays a probable ISO")
        assertEquals("PROBABLE", j["verdict"])
    }

    @Test fun jsonWriterAndParser() {
        val v = linkedMapOf("s" to "a\"b\\c\n\t\u0001", "n" to 42, "d" to 1.5, "b" to true, "z" to null, "l" to listOf(1, "x", listOf<Any>()), "m" to emptyMap<String, Any>(), "e" to Verdict.UNKNOWN, "nan" to Double.NaN)
        for (indent in listOf(true, false)) {
            @Suppress("UNCHECKED_CAST")
            val back = Json.parse(Json.write(v, indent)) as Map<String, Any?>
            assertEquals("a\"b\\c\n\t\u0001", back["s"]); assertEquals(42L, back["n"]); assertEquals(1.5, back["d"]); assertEquals(true, back["b"])
            assertTrue(back.containsKey("z")); assertEquals(listOf(1L, "x", emptyList<Any>()), back["l"]); assertEquals("UNKNOWN", back["e"]); assertEquals(null, back["nan"])
        }
        assertEquals("\u00e9", Json.parse("\"\\u00e9\""))
        for (bad in listOf("{", "[1,", "{\"a\" 1}", "tru", "\"x", "1 2", "{\"a\":1,}", "")) assertThrows(Json.ParseException::class.java) { Json.parse(bad) }
    }

    @Test fun bytesHelpers() {
        val b = hex("0102030405")
        assertEquals(0x0201, Bytes.u16le(b, 0)); assertEquals(0x0102, Bytes.u16be(b, 0)); assertEquals(null, Bytes.u16le(b, 4))
        assertEquals(0x04030201L, Bytes.u32le(b, 0)); assertEquals(0x01020304L, Bytes.u32be(b, 0)); assertEquals(null, Bytes.u32be(b, 2))
        assertEquals("01 02", Bytes.hex(b, 0, 2)); assertEquals("0102", Bytes.hex(b, 0, 2, ""))
        assertEquals(2, Bytes.indexOf(b, hex("0304"))); assertEquals(-1, Bytes.indexOf(b, hex("0504")))
        assertEquals(0.0, Bytes.entropy(ByteArray(100))); assertEquals(8.0, Bytes.entropy(ByteArray(256) { it.toByte() }), 1e-9)
        assertEquals(listOf("abcd", "efghij"), Bytes.asciiStrings(ascii("abcd") + byteArrayOf(0) + ascii("ef") + byteArrayOf(1) + ascii("efghij")).let { listOf(it[0], it[1]) })
        assertEquals(1.0, Bytes.printableRatio(ascii("hello\n")))
        assertEquals(0.5, Bytes.nullRatio(byteArrayOf(0, 1)))
        assertNotNull(Bytes.ascii(b, 0, 5)); assertEquals(null, Bytes.ascii(b, 3, 5))
        assertFalse(Bytes.startsWith(b, hex("0102030405FF")))
        assertEquals(1024, bytes(1024).size)
    }
}
