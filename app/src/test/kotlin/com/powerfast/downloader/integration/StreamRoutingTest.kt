package com.powerfast.downloader.integration

import com.powerfast.downloader.integration.StreamRouting.Kind
import com.powerfast.streams.android.StreamJob
import com.powerfast.streams.android.StreamJobState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** bug-streams 0.3.0: which links go to the quality picker, and what happens to stream jobs on host loss. */
class StreamRoutingTest {
    @Test
    fun urlsWithQueryStringsFragmentsAndPathParameters() {
        assertEquals(Kind.HLS, StreamRouting.kindOfUrl("https://cdn.test/v/master.m3u8"))
        assertEquals(Kind.HLS, StreamRouting.kindOfUrl("https://cdn.test/v/master.m3u8?token=a.b.c&exp=1"))
        assertEquals(Kind.HLS, StreamRouting.kindOfUrl("https://cdn.test/v/MASTER.M3U8#t=10"))
        assertEquals(Kind.HLS, StreamRouting.kindOfUrl("https://cdn.test/v/index.m3u8;jsessionid=XYZ?x=1"))
        assertEquals(Kind.DASH, StreamRouting.kindOfUrl("https://cdn.test/d/manifest.mpd?sig=abc"))
        assertEquals(Kind.HLS, StreamRouting.kindOfUrl("https://o.test/v.ism/manifest(format=m3u8-aapl)"))
        assertEquals(Kind.DASH, StreamRouting.kindOfUrl("https://o.test/v.isml/Manifest(format=mpd-time-csf)"))
        assertEquals(Kind.HLS, StreamRouting.kindOfUrl("https://api.test/play?id=7&format=m3u8"))
        assertNull(StreamRouting.kindOfUrl("https://cdn.test/file.mp4?m3u8=1"))
        assertNull(StreamRouting.kindOfUrl("https://cdn.test/playlist?id=1"))
        assertNull(StreamRouting.kindOfUrl("https://cdn.test/a.m3u8.zip"))
    }

    @Test
    fun mimeTypesInAnyCaseWithParameters() {
        assertEquals(Kind.HLS, StreamRouting.kindOfMime("application/vnd.apple.mpegurl"))
        assertEquals(Kind.HLS, StreamRouting.kindOfMime("application/x-mpegURL; charset=utf-8"))
        assertEquals(Kind.HLS, StreamRouting.kindOfMime("audio/mpegurl"))
        assertEquals(Kind.HLS, StreamRouting.kindOfMime("Audio/X-MpegURL"))
        assertEquals(Kind.DASH, StreamRouting.kindOfMime("application/dash+xml"))
        assertNull(StreamRouting.kindOfMime("text/plain"))
        assertNull(StreamRouting.kindOfMime(null))
        assertTrue(StreamRouting.isGenericMime("text/plain; charset=UTF-8"))
        assertTrue(StreamRouting.isGenericMime(null))
        assertTrue(StreamRouting.isGenericMime("binary/octet-stream"))
        assertFalse(StreamRouting.isGenericMime("video/mp4"))
    }

    @Test
    fun firstBytesDecideWhateverTheType() {
        assertEquals(Kind.HLS, StreamRouting.kindOfBody("#EXTM3U\n#EXT-X-VERSION:3\n".toByteArray()))
        assertEquals(Kind.HLS, StreamRouting.kindOfBody("﻿\r\n#EXTM3U\n".toByteArray()))
        assertEquals(Kind.DASH, StreamRouting.kindOfBody("<?xml version=\"1.0\"?>\n<MPD xmlns=\"urn:mpeg:dash:schema:mpd:2011\">".toByteArray()))
        assertEquals(Kind.DASH, StreamRouting.kindOfBody("<mpd:MPD xmlns:mpd=\"x\">".toByteArray()))
        assertNull(StreamRouting.kindOfBody("<html><body>MPD</body></html>".toByteArray()))
        assertNull(StreamRouting.kindOfBody(byteArrayOf(0, 0, 0, 0x18, 0x66, 0x74, 0x79, 0x70)))
        assertNull(StreamRouting.kindOfBody(null))
    }

    @Test
    fun afterProbeEvidenceOrder() {
        // text/plain playlist without an extension: the body decides.
        assertEquals(Kind.HLS, StreamRouting.kindAfterProbe("https://x.test/p?id=1", null, "text/plain", null, "#EXTM3U\n".toByteArray()))
        // The discovery verdict as ProbeResult.detectedType carries it.
        assertEquals(Kind.HLS, StreamRouting.kindAfterProbe("https://x.test/p", null, "text/plain", "HTTP Live Streaming playlist (hls)"))
        assertEquals(Kind.DASH, StreamRouting.kindAfterProbe("https://x.test/p", null, null, "MPEG-DASH MPD (dash-mpd)"))
        // A redirect to a .m3u8.
        assertEquals(Kind.HLS, StreamRouting.kindAfterProbe("https://x.test/s/abc", "https://cdn.test/v/index.m3u8?t=1", "application/octet-stream", null))
        assertNull(StreamRouting.kindAfterProbe("https://x.test/f.zip", "https://x.test/f.zip", "application/zip", "ZIP archive (zip)"))
    }

    @Test
    fun browserHandOffNamesAndSniffDecision() {
        assertTrue(StreamRouting.isStream("https://cdn.test/play?id=9", null, "Clip.m3u8"))
        assertTrue(StreamRouting.isStream("https://cdn.test/play?id=9", null, "index.php.mpd"))
        assertTrue(StreamRouting.isStream("https://cdn.test/play?id=9", "application/vnd.apple.mpegurl", "play"))
        assertFalse(StreamRouting.isStream("https://cdn.test/movie.mp4", "video/mp4", "movie.mp4"))
        assertTrue(StreamRouting.worthSniffing("https://cdn.test/play?id=9", "play", null))
        assertTrue(StreamRouting.worthSniffing("https://cdn.test/p", "p.txt", "text/plain"))
        assertFalse(StreamRouting.worthSniffing("https://cdn.test/movie.mp4?t=1", "movie.mp4", null))
        assertFalse(StreamRouting.worthSniffing("https://cdn.test/a", "a.zip", "application/octet-stream"))
        assertFalse(StreamRouting.worthSniffing("https://cdn.test/a", "a", "video/mp4"))
    }

    private fun job(id: Long, s: StreamJobState) = StreamJob(id, "https://h.test/$id.m3u8", "f$id", "720p", s)

    @Test
    fun hostLossPausesFetchingJobsButNotMerges() {
        val jobs = listOf(
            job(1, StreamJobState.DOWNLOADING), job(2, StreamJobState.QUEUED), job(3, StreamJobState.RESOLVING),
            job(4, StreamJobState.MERGING), job(5, StreamJobState.PAUSED), job(6, StreamJobState.COMPLETED),
        )
        assertEquals(setOf(1L, 2L, 3L), HostLossPolicy.toPause(jobs))
        // After the loss the paused jobs still ask for a host, so they resume when one attaches.
        val after = listOf(job(1, StreamJobState.PAUSED), job(5, StreamJobState.PAUSED))
        assertTrue(HostLossPolicy.needsHost(after, setOf(1L)))
        assertFalse(HostLossPolicy.needsHost(after, emptySet())) // a user pause does not hold the host
        assertFalse(HostLossPolicy.needsHost(listOf(job(6, StreamJobState.COMPLETED)), setOf(6L)))
        assertTrue(HostLossPolicy.needsHost(listOf(job(4, StreamJobState.MERGING)), emptySet()))
    }
}
