package com.powerfast.streams

import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamRefusedException
import com.powerfast.streams.plan.StreamResolver
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class LiveWindowTest {
    private val resolver = StreamResolver(OkHttpTransport(OkHttpClient()))
    private val path = "/live.m3u8"

    private fun playlist(start: Int, count: Int, tags: String = ""): String = buildString {
        append("#EXTM3U\n#EXT-X-TARGETDURATION:4\n#EXT-X-MEDIA-SEQUENCE:$start\n")
        append(tags)
        repeat(count) { append("#EXTINF:4,\n${start + it}.ts\n") }
    }

    @Test
    fun latestThenOnlyUnseenUntilEnd() {
        TestHttpServer().use { server ->
            server.put(path, playlist(7, 3) + "#EXT-X-PART:DURATION=1,URI=\"partial.ts\"\n")
            val manifest = resolver.probe(server.url(path))
            val first = resolver.nextLiveWindow(manifest)
            assertEquals(listOf(server.url("/9.ts")), first.plan!!.tracks.single().segments.map { it.url })
            assertEquals(9L, first.lastSequence)
            assertFalse(first.ended)
            assertEquals(2000L, first.delayMillis)
            val idle = resolver.nextLiveWindow(manifest, afterSequence = first.lastSequence)
            assertNull(idle.plan)
            assertEquals(first.lastSequence, idle.lastSequence)
            server.put(path, playlist(9, 3) + "#EXT-X-ENDLIST\n")
            val final = resolver.nextLiveWindow(manifest, afterSequence = idle.lastSequence)
            assertEquals(listOf("10.ts", "11.ts"), final.plan!!.tracks.single().segments.map { it.url.substringAfterLast('/') })
            assertEquals(11L, final.lastSequence)
            assertTrue(final.ended)
            val ended = resolver.nextLiveWindow(manifest, afterSequence = final.lastSequence)
            assertTrue(ended.ended)
            assertNull(ended.plan)
        }
    }

    @Test
    fun refusesLostSegmentsTimelineBreaksAndNonTs() {
        TestHttpServer().use { server ->
            server.put(path, playlist(7, 3))
            val manifest = resolver.probe(server.url(path))
            for (body in listOf(
                playlist(11, 2), playlist(6, 2),
                playlist(10, 1, "#EXT-X-GAP\n"),
                playlist(10, 1, "#EXT-X-DISCONTINUITY\n"),
                playlist(10, 1, "#EXT-X-SKIP:SKIPPED-SEGMENTS=1\n"),
                playlist(10, 1, "#EXT-X-MAP:URI=\"init.mp4\"\n"),
                playlist(10, 1).replace("10.ts", "10.m4s"),
            )) {
                server.put(path, body)
                assertThrows<StreamRefusedException> { resolver.nextLiveWindow(manifest, afterSequence = 9L) }
            }
        }
    }

    @Test
    fun rechecksMasterAndMediaProtectionOnEveryPoll() {
        TestHttpServer().use { server ->
            val master = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=500000\nlive.m3u8\n"
            server.put("/master.m3u8", master)
            server.put(path, playlist(7, 3))
            val manifest = resolver.probe(server.url("/master.m3u8"))
            assertEquals(9L, resolver.nextLiveWindow(manifest).lastSequence)
            server.put(path, playlist(10, 1, "#EXT-X-KEY:METHOD=AES-128,URI=\"key\"\n"))
            val refusal = assertThrows<StreamRefusedException> { resolver.nextLiveWindow(manifest, afterSequence = 9L) }
            assertEquals(RefusalReason.ENCRYPTION_NOT_ALLOWED, refusal.reason)
            server.put(path, playlist(10, 1))
            server.put("/master.m3u8", master + "#EXT-X-SESSION-KEY:METHOD=SAMPLE-AES,URI=\"key\"\n")
            val drm = assertThrows<StreamRefusedException> { resolver.nextLiveWindow(manifest, afterSequence = 9L) }
            assertEquals(RefusalReason.DRM_PROTECTED, drm.reason)
            assertEquals(0, server.hitCount("/key"))
            assertEquals(0, server.hitCount("/10.ts"))
        }
    }
}
