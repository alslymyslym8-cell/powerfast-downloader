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
    fun streamingManifestIsNotDownloadedAsAFile() {
        val m3u8 = "#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:10\n#EXTINF:10,\nseg0.ts\n".toByteArray()
        val v = verdict("https://cdn.example.com/live/index.m3u8", "application/vnd.apple.mpegurl", m3u8)
        assertNotNull(v.blockReason)
        assertEquals(v.supportStatus, v.blockReason!!.substringBefore(':'))
    }
}
