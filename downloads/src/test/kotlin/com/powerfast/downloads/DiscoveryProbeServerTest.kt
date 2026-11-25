package com.powerfast.downloads

import com.powerfast.core.engine.Probe
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.downloads.engine.Discovery
import com.powerfast.model.Identification
import com.powerfast.core.transport.Transport
import com.sun.net.httpserver.HttpServer
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * bug-discovery 0.3.0: the whole probe → discovery path against a real in-process HTTP server (the JDK's
 * com.sun.net.httpserver: no new dependency), with the app's real OkHttp transport: the :core probe, the head (4 KiB) and
 * tail (64 KiB) range reads, the plain-GET fallback for servers without Range, and the download policy.
 * Fixtures are synthetic bytes built in code (no third-party media).
 */
class DiscoveryProbeServerTest {

    private enum class RangeMode { RANGES, IGNORES_RANGES, REJECTS_BOUNDED_RANGES }

    private class Served(val inspection: Discovery.Inspection, val requests: List<String?>) {
        val id: Identification get() = inspection.identification
    }

    /** The transport under test: the app's own OkHttp transport. */
    private fun transport(): Transport = OkHttpTransport(OkHttpClient())

    /** Serves [body] at [path] (JDK in-process HTTP server) and runs the app's probe + discovery against it. */
    private fun serve(path: String, contentType: String?, body: ByteArray, mode: RangeMode = RangeMode.RANGES, extra: Map<String, String> = emptyMap()): Served {
        val ranges = CopyOnWriteArrayList<String?>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { ex ->
            try {
                val range = ex.requestHeaders.getFirst("Range")
                ranges += range
                var start = 0L
                var end = body.size - 1L
                var partial = false
                var code = 200
                if (range != null && range.startsWith("bytes=") && mode != RangeMode.IGNORES_RANGES) {
                    val spec = range.removePrefix("bytes=")
                    val bounded = spec.substringAfter('-').isNotEmpty()
                    if (bounded && mode == RangeMode.REJECTS_BOUNDED_RANGES) {
                        code = 416
                    } else if (mode == RangeMode.RANGES) {
                        start = spec.substringBefore('-').toLong()
                        spec.substringAfter('-').takeIf { it.isNotEmpty() }?.let { end = minOf(it.toLong(), body.size - 1L) }
                        partial = true
                        code = 206
                    }
                }
                val h = ex.responseHeaders
                if (code == 416) {
                    h.add("Content-Range", "bytes */${body.size}")
                    ex.sendResponseHeaders(416, -1)
                } else {
                    contentType?.let { h.add("Content-Type", it) }
                    if (mode == RangeMode.RANGES) { h.add("Accept-Ranges", "bytes"); h.add("ETag", "\"pf-test\"") }
                    if (partial) h.add("Content-Range", "bytes $start-$end/${body.size}")
                    extra.forEach { (k, v) -> h.add(k, v) }
                    val len = end - start + 1
                    ex.sendResponseHeaders(code, len)
                    ex.responseBody.use { it.write(body, start.toInt(), len.toInt()) }
                }
            } catch (_: java.io.IOException) {
                // the client closed the connection after the bytes it needed (probe, head read)
            } finally {
                ex.close()
            }
        }
        server.start()
        try {
            val url = "http://127.0.0.1:${server.address.port}$path"
            val t = transport()
            val p = Probe(t).probe(url)
            assertTrue("probe HTTP ${p.code}", p.code in 200..299)
            return Served(Discovery.inspect(t, url, p), ranges.toList())
        } finally {
            server.stop(0)
        }
    }

    // ---- fixtures

    private fun ascii(s: String) = s.toByteArray(Charsets.ISO_8859_1)

    /** Deterministic filler that matches no signature (xorshift). */
    private fun filler(size: Int, seed: Long = 0x2545F4914F6CDD1DL): ByteArray {
        var x = seed
        return ByteArray(size) {
            x = x xor (x shl 13); x = x xor (x ushr 7); x = x xor (x shl 17)
            (x ushr 24).toByte()
        }
    }

    private fun mp4(): ByteArray =
        byteArrayOf(0, 0, 0, 0x18) + ascii("ftypisom") + byteArrayOf(0, 0, 2, 0) + ascii("isomiso2") +
            byteArrayOf(0, 0x03, 0x0D, 0x48) + ascii("mdat") + filler(200_000)

    private fun jpg(): ByteArray =
        byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 0x00, 0x10) + ascii("JFIF") +
            byteArrayOf(0, 1, 1, 0, 0, 1, 0, 1, 0, 0) + filler(150_000) + byteArrayOf(0xFF.toByte(), 0xD9.toByte())

    private fun pdf(): ByteArray =
        ascii("%PDF-1.7\n%âãÏÓ\n1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n") + ascii(" ".repeat(120_000)) +
            ascii("\ntrailer\n<< /Root 1 0 R >>\nstartxref\n9\n%%EOF\n")

    private fun mp3(): ByteArray {
        val id3 = ascii("ID3") + byteArrayOf(3, 0, 0, 0, 0, 0, 0x0A) + ByteArray(10)
        val frame = byteArrayOf(0xFF.toByte(), 0xFB.toByte(), 0x90.toByte(), 0x64) + ByteArray(413)
        val out = ByteArrayOutputStream()
        out.write(id3)
        repeat(300) { out.write(frame) }
        return out.toByteArray()
    }

    private fun zip(vararg entries: Pair<String, ByteArray>, bigStoredLast: Int = 0): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { z ->
            for ((name, data) in entries) {
                z.putNextEntry(ZipEntry(name))
                z.write(data)
                z.closeEntry()
            }
            if (bigStoredLast > 0) {
                val data = filler(bigStoredLast)
                val e = ZipEntry("payload.bin").apply {
                    method = ZipEntry.STORED; size = data.size.toLong(); compressedSize = data.size.toLong()
                    crc = CRC32().also { it.update(data) }.value
                }
                z.putNextEntry(e)
                z.write(data)
                z.closeEntry()
            }
        }
        return bos.toByteArray()
    }

    private fun docx(): ByteArray = zip(
        "[Content_Types].xml" to ascii("<?xml version=\"1.0\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"/>"),
        "_rels/.rels" to ascii("<?xml version=\"1.0\"?><Relationships/>"),
        "word/document.xml" to ascii("<?xml version=\"1.0\"?><w:document/>"),
    )

    private fun apk(): ByteArray = zip(
        "AndroidManifest.xml" to byteArrayOf(3, 0, 8, 0) + ByteArray(60),
        "classes.dex" to ascii("dex\n035\u0000") + ByteArray(100),
        "resources.arsc" to byteArrayOf(2, 0, 0x0C, 0) + ByteArray(60),
        "META-INF/MANIFEST.MF" to ascii("Manifest-Version: 1.0\n"),
    )

    private fun assertFile(s: Served, format: String) {
        val id = s.id
        assertNull(s.inspection.error, s.inspection.error)
        assertEquals(id.toString(), format, id.formatId)
        assertTrue(id.toString(), id.verdict == Identification.IDENTIFIED || id.verdict == Identification.PROBABLE)
        assertTrue(id.confidencePercent in 1..100)
        assertNull("a $format must be downloadable: ${id.blockedReason}", id.blockedReason)
        assertFalse(id.streamManifest)
        assertFalse(id.conflicts.toString(), id.htmlInsteadOfFile)
        assertNotNull(id.supportStatus)
        assertTrue(s.inspection.headBytesRead > 0)
    }

    // ---- the sponsor's cases

    @Test fun mp4Video() {
        val s = serve("/media/clip.mp4", "video/mp4", mp4())
        assertFile(s, "mp4")
        assertEquals("video", s.id.category)
        assertEquals(Identification.IDENTIFIED, s.id.verdict)
        // head (0-4095) and tail (last 64 KiB) were both range reads after the probe's open range.
        assertTrue(s.requests.toString(), s.requests.contains("bytes=0-4095"))
        assertTrue(s.requests.toString(), s.requests.any { it != null && it.startsWith("bytes=") && !it.startsWith("bytes=0-") })
    }

    @Test fun jpgPhoto() = assertFile(serve("/p/photo.jpg", "image/jpeg", jpg()), "jpeg")

    @Test fun pdfDocument() = assertFile(serve("/docs/report.pdf", "application/pdf", pdf()), "pdf")

    @Test fun zipArchive() {
        val s = serve("/files/archive.zip", "application/zip", zip("a.txt" to ascii("hello"), "b/c.txt" to ascii("world"), bigStoredLast = 120_000))
        assertFile(s, "zip")
        assertEquals("archive", s.id.category)
    }

    @Test fun apkApp() {
        val s = serve("/apps/app-release.apk", "application/vnd.android.package-archive", apk())
        assertFile(s, "apk")
        assertEquals("installer", s.id.category)
    }

    @Test fun docxDocument() = assertFile(serve("/docs/letter.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", docx()), "docx")

    @Test fun docxServedAsOctetStreamWithCharsetParameter() =
        assertFile(serve("/docs/letter.docx", "Application/Octet-Stream; Charset=\"binary\"", docx()), "docx")

    @Test fun mp3Audio() = assertFile(serve("/music/song.mp3", "audio/mpeg", mp3()), "mp3")

    @Test fun htmlPageInsteadOfTheFile() {
        val page = ascii("<!DOCTYPE html><html><head><title>Sign in</title></head><body><form action=\"/login\">" +
            "<input name=\"password\" type=\"password\"></form></body></html>")
        val s = serve("/media/movie.mp4", "text/html; charset=UTF-8", page)
        assertTrue(s.id.toString(), s.id.htmlInsteadOfFile)
        assertTrue(s.id.conflicts.any { it.startsWith("HTML_INSTEAD_OF_FILE") })
        assertEquals("html", s.id.formatId)
        assertNull("a web page is a conflict to show, not a refusal", s.id.blockedReason)
    }

    @Test fun extensionlessFileIsIdentifiedFromItsBytes() {
        val s = serve("/download/7f3a9c", "application/octet-stream", pdf())
        assertFile(s, "pdf")
        assertTrue(s.inspection.verdict!!.suggestedFileName.orEmpty(), s.inspection.verdict!!.suggestedFileName.orEmpty().endsWith(".pdf"))
    }

    @Test fun extensionlessFileWithoutContentTypeIsIdentifiedFromItsBytes() = assertFile(serve("/get", null, jpg()), "jpeg")

    @Test fun serverWithoutRangeSupport() {
        val s = serve("/files/archive.zip", "application/zip", zip("a.txt" to ascii("hello"), bigStoredLast = 100_000), RangeMode.IGNORES_RANGES)
        assertFile(s, "zip")
    }

    @Test fun serverThatRejectsBoundedRangesFallsBackToAPlainGet() {
        val s = serve("/media/clip.mp4", "video/mp4", mp4(), RangeMode.REJECTS_BOUNDED_RANGES)
        assertFile(s, "mp4")
        assertTrue(s.inspection.rangeFallback)
        assertTrue(s.requests.toString(), s.requests.contains(null))
    }

    @Test fun unknownResourceIsDownloadableWithAWarning() {
        val s = serve("/blob/data", "application/octet-stream", DiscoveryWiringTest.unknownBytes() + filler(50_000))
        assertEquals(Identification.UNKNOWN, s.id.verdict)
        assertNull(s.id.blockedReason)
        assertFalse(s.id.streamManifest)
        assertTrue(s.id.warning.orEmpty(), s.id.warning.orEmpty().contains("plain file"))
    }

    @Test fun strayAuthChallengeOnADeliveredFileIsNotRefused() =
        assertFile(serve("/files/archive.zip", "application/zip", zip("a.txt" to ascii("x")), extra = mapOf("WWW-Authenticate" to "Negotiate")), "zip")

    private val m3u8 = ascii("#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:10\n#EXT-X-MEDIA-SEQUENCE:0\n#EXTINF:10.0,\nseg0.ts\n#EXTINF:10.0,\nseg1.ts\n#EXT-X-ENDLIST\n")

    @Test fun m3u8GoesToTheQualityPicker() {
        val s = serve("/live/index.m3u8", "application/vnd.apple.mpegurl", m3u8)
        assertEquals("hls", s.id.formatId)
        assertTrue(s.id.streamManifest)
        assertNull("a manifest must never be failed by discovery", s.id.blockedReason)
    }

    @Test fun m3u8WithoutExtensionAndAGenericTypeIsRecognisedFromItsText() {
        val s = serve("/play?id=42", "text/plain; charset=utf-8", m3u8)
        assertEquals(s.id.toString(), "hls", s.id.formatId)
        assertTrue(s.id.streamManifest)
        assertNull(s.id.blockedReason)
    }

    @Test fun torrentFileOverHttpIsNotRefused() {
        // MODULES audit finding 12: a .torrent reached over HTTP must not be refused as "not in this build".
        val meta = ascii("d8:announce30:http://tracker.example.org/ann4:infod6:lengthi1024e4:name5:a.bin12:piece lengthi16384e6:pieces20:") +
            ByteArray(20) + ascii("ee")
        val s = serve("/t/linux.torrent", "application/x-bittorrent", meta)
        assertNull(s.id.blockedReason)
        assertFalse(s.id.streamManifest)
        assertEquals(s.id.toString(), "torrent", s.id.formatId)
    }

    @Test fun unreachableResourceGivesAReasonNotSilence() {
        val port = java.net.ServerSocket(0).use { it.localPort } // closed again: connections are refused
        val url = "http://127.0.0.1:$port/gone.bin"
        val p = com.powerfast.core.engine.ProbeResult(200, 10_000, true, "\"x\"", "application/octet-stream", "http/1.1")
        val i = Discovery.inspect(transport(), url, p)
        // Bytes could not be read: identified from headers only, and the warning says so; nothing is refused.
        assertNull(i.identification.blockedReason)
        assertTrue(i.identification.toString(), i.identification.warning.orEmpty().contains("headers only"))
        assertEquals(i, Discovery.lastInspection)
    }
}
