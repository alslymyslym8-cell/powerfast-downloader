package com.powerfast.downloads

import com.powerfast.discovery.ResourceEvidence
import com.powerfast.downloads.engine.Discovery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The :downloads side of the discovery wiring (architecture §8): what the runner acts on. Pure JVM. */
class DiscoveryWiringTest {
    companion object {
        fun noise(size: Int, seed: Long = 0x9E3779B97F4A7C15uL.toLong()): ByteArray {
            var x = seed
            return ByteArray(size) {
                x = x xor (x shl 13); x = x xor (x ushr 7); x = x xor (x shl 17)
                (x ushr 24).toByte()
            }
        }

        fun unknownBytes(): ByteArray = "ZQX1".toByteArray(Charsets.ISO_8859_1) + byteArrayOf(0, 0, 0, 0x2A) + noise(1024)
    }

    private fun verdict(url: String, contentType: String, head: ByteArray, disposition: String? = null) =
        Discovery.verdictOf(
            Discovery.engine.discover(
                ResourceEvidence(
                    url = url,
                    httpStatus = 206,
                    headers = ResourceEvidence.headers(
                        *listOfNotNull("Content-Type" to contentType, disposition?.let { "Content-Disposition" to it }).toTypedArray(),
                    ),
                    headBytes = head,
                    totalSize = 100_000,
                    source = "probe",
                ),
            ),
        )

    @Test
    fun zipIsDownloadedWithTheHttpEngine() {
        val zip = byteArrayOf(0x50, 0x4B, 0x03, 0x04) + ByteArray(60)
        val v = verdict("https://dl.example.com/files/archive.zip", "application/zip", zip)
        assertNull(v.blockReason)
        assertFalse(v.htmlInsteadOfFile)
        assertNotNull(v.supportStatus)
        assertTrue(v.reportJson.startsWith("{"))
    }

    @Test
    fun loginPageInsteadOfFileIsAConflict() {
        val html = "<!DOCTYPE html><html><head><title>Sign in</title></head><body><form action=\"/login\"></form></body></html>".toByteArray()
        val v = verdict("https://dl.example.com/files/movie.mp4", "text/html; charset=utf-8", html)
        assertTrue(v.conflicts.toString(), v.htmlInsteadOfFile)
    }

    @Test
    fun streamingManifestGoesToTheQualityPickerNotToAFailure() {
        // bug-discovery 0.3.0: a manifest used to come back NotAvailable → blockReason → the task FAILED.
        val m3u8 = "#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:10\n#EXTINF:10,\nseg0.ts\n".toByteArray()
        val v = verdict("https://cdn.example.com/live/index.m3u8", "application/vnd.apple.mpegurl", m3u8)
        assertNull(v.blockReason)
        assertTrue(v.streamManifest)
        assertTrue(v.identification.streamManifest)
        assertEquals("hls", v.identification.formatId)
    }

    @Test
    fun unknownBytesAreStillDownloadableWithAWarning() {
        // The :discovery Unknown fixture (DiagnosticReportTest): a made-up magic and high-entropy bytes.
        val v = verdict("https://dl.example.com/get/12345", "application/octet-stream", unknownBytes())
        assertNull(v.blockReason)
        assertFalse(v.streamManifest)
        assertEquals(v.identification.toString(), com.powerfast.model.Identification.UNKNOWN, v.identification.verdict)
        assertTrue(v.warning.orEmpty(), v.warning.orEmpty().contains("plain file"))
    }

    @Test
    fun identificationRecordRoundTrips() {
        val zip = byteArrayOf(0x50, 0x4B, 0x03, 0x04) + ByteArray(60)
        val i = verdict("https://dl.example.com/files/archive.zip", "application/zip", zip).identification
            .copy(conflicts = listOf("A: x\ny", "B: z"), warning = "w\tv", htmlInsteadOfFile = true)
        val back = Discovery.decode(Discovery.encode(i))!!
        assertEquals(i.copy(conflicts = listOf("A: x y", "B: z"), warning = "w v"), back)
        assertNull(Discovery.decode(""))
        assertNull(Discovery.decode("garbage"))
    }
}
