package com.powerfast.streams

import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.plan.SegmentRef
import com.powerfast.streams.plan.StreamResolver
import com.powerfast.streams.plan.TrackPlan
import com.powerfast.streams.sharp.SharpLater
import com.powerfast.streams.sharp.SharpLater.Layer
import com.powerfast.streams.sharp.SharpLater.Part
import java.io.File
import java.io.IOException
import java.net.URI
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Idea 3: the whole film first, sharp later. */
class SharpLaterTest {
    @TempDir lateinit var dir: File
    private val transport = OkHttpTransport(okhttp3.OkHttpClient())

    private fun body(k: String) = ByteArray(3000) { (k.hashCode() * 31 + it).toByte() }
    private fun track(s: TestHttpServer, q: String, n: Int = 6, seconds: Double = 4.0, kind: MediaKind = MediaKind.MUXED, init: Boolean = false): TrackPlan {
        for (i in 0 until n) s.put("/$q/$i", body("$q$i"))
        if (init) s.put("/$q/init", body("${q}init"))
        return TrackPlan(q, kind, if (init) Container.FMP4 else Container.MPEG_TS, if (init) SegmentRef(s.url("/$q/init")) else null, (0 until n).map { SegmentRef(s.url("/$q/$it"), durationSec = seconds) })
    }
    private fun get(u: String) = (URI(u).toURL().openConnection() as java.net.HttpURLConnection).let { c -> if (c.responseCode in 200..299) c.inputStream.readBytes() else null }

    @Test
    fun `small parts first, then sharp ones from where the viewer is`() {
        TestHttpServer().use { s ->
            val x = SharpLater(track(s, "low"), track(s, "high"), null, File(dir, "a")); val w = x.Worker(transport, emptyMap())
            assertEquals(24.0, x.durationSec); val order = ArrayList<Part>()
            repeat(6) { val p = x.next()!!; order += p; assertTrue(w.fetch(p)) }
            assertEquals((0..5).map { Part(Layer.SMALL, it) }, order); assertTrue(x.progress().playable); assertFalse(x.progress().done)
            x.playingSec = 9.0 // in part 2
            x.Server("secret").use { server ->
                server.start()
                val base = server.url().substringBeforeLast('/')
                assertTrue("film.m3u8" in String(get(server.url())!!)); val list = String(get("$base/film.m3u8")!!)
                assertEquals(6, list.lines().count { it.startsWith("film/") }); assertTrue(list.trim().endsWith("#EXT-X-ENDLIST"))
                assertArrayEquals(body("low3"), get("$base/film/3"))
                val later = ArrayList<Int>()
                while (true) { val p = x.next() ?: break; assertEquals(Layer.SHARP, p.layer); later += p.index; assertTrue(w.fetch(p)) }
                assertEquals(listOf(3, 4, 5, 0, 1, 2), later)
                assertArrayEquals(body("high3"), get("$base/film/3"))
                assertNull(get("$base/film/9")); assertNull(get("$base/../low-0")); assertNull(get("http://127.0.0.1:${server.port}/wrong/film/3"))
            }
            val (plan, files) = x.join(dir)
            assertEquals(1, plan.tracks.size); assertArrayEquals((0..5).map { body("high$it") }.reduce { a, b -> a + b }, files[0].readBytes())
            // What is on the disk counts after a restart.
            assertTrue(SharpLater(x.small, x.sharp, null, File(dir, "a")).progress().done)
            x.delete(); assertFalse(File(dir, "a").exists())
        }
    }

    @Test
    fun `a head and its part are of the same version, and the sound comes first`() {
        TestHttpServer().use { s ->
            val x = SharpLater(track(s, "low", init = true), track(s, "high", init = true), track(s, "sound", 5, 5.0, MediaKind.AUDIO, true), File(dir, "b")); val w = x.Worker(transport, emptyMap())
            repeat(5) { val p = x.next()!!; assertEquals(Layer.SOUND, p.layer); w.fetch(p) }
            repeat(6) { w.fetch(x.next()!!) }
            x.Server("k").use { v ->
                v.start(); val base = v.url().substringBeforeLast('/')
                assertTrue("sound.m3u8" in x.master()); assertArrayEquals(body("soundinit"), get("$base/sound/init"))
                assertArrayEquals(body("lowinit"), get("$base/film/init-2"))
                assertTrue(w.fetch(Part(Layer.SHARP, 2))) // arrives between the two requests
                assertArrayEquals(body("low2"), get("$base/film/2"))
                assertArrayEquals(body("highinit"), get("$base/film/init-2")); assertArrayEquals(body("high2"), get("$base/film/2"))
            }
        }
    }

    @Test
    fun `versions that do not fit together are refused`() {
        TestHttpServer().use { s ->
            val a = track(s, "low")
            assertNull(SharpLater.why(a, track(s, "high")))
            assertNotNull(SharpLater.why(a, track(s, "h2", 7))); assertNotNull(SharpLater.why(a, track(s, "h3", 6, 5.0))); assertNotNull(SharpLater.why(a, track(s, "h4", init = true)))
            assertThrows(IOException::class.java) { SharpLater(a, track(s, "h5", 7), null, dir) }
            val x = SharpLater(a, track(s, "high"), null, File(dir, "c")); s.status("/low/0", 404)
            assertThrows(IOException::class.java) { x.Worker(transport, emptyMap()).fetch(x.next()!!) }
        }
    }

    /** With real films made by ffmpeg, where it is installed: a player must decode the mix without an error. */
    @Test
    fun `a real player plays a film that is half sharp`() {
        org.junit.jupiter.api.Assumptions.assumeTrue(runCatching { ProcessBuilder("ffmpeg", "-version").redirectErrorStream(true).start().apply { inputStream.readBytes() }.waitFor() == 0 }.getOrDefault(false))
        fun run(vararg c: String): String { val p = ProcessBuilder(*c).redirectErrorStream(true).start(); val o = String(p.inputStream.readBytes()); assertTrue(p.waitFor(60, TimeUnit.SECONDS)); return o }
        for (kind in listOf("mpegts", "fmp4")) TestHttpServer().use { s ->
            for ((q, size) in listOf("low" to "160x120", "high" to "480x360")) {
                val d = File(dir, "$kind-$q").apply { mkdirs() }
                run("ffmpeg", "-v", "error", "-f", "lavfi", "-i", "testsrc2=s=$size:r=10:d=8", "-f", "lavfi", "-i", "sine=440:d=8", "-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv420p", "-g", "20", "-keyint_min", "20", "-sc_threshold", "0", "-c:a", "aac", "-f", "hls", "-hls_time", "2", "-hls_playlist_type", "vod", "-hls_segment_type", kind, "-hls_segment_filename", "$d/s%d.x", "$d/p.m3u8")
                d.listFiles()!!.forEach { s.put("/$q/${it.name}", it.readBytes()) }
            }
            s.put("/master.m3u8", "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=100000,RESOLUTION=160x120\nlow/p.m3u8\n#EXT-X-STREAM-INF:BANDWIDTH=900000,RESOLUTION=480x360\nhigh/p.m3u8\n")
            val r = StreamResolver(transport); val m = r.probe(s.url("/master.m3u8"))
            fun plan(h: Int) = r.plan(m, m.variants.first { it.height == h }, null, emptyList()).tracks.single()
            val x = SharpLater(plan(120), plan(360), null, File(dir, "real-$kind")); val w = x.Worker(transport, emptyMap())
            repeat(x.parts) { w.fetch(x.next()!!) }; x.playingSec = 3.0; repeat(2) { w.fetch(x.next()!!) } // parts 2 and 3 are sharp
            x.Server("k").use { v ->
                v.start()
                val o = run("ffmpeg", "-v", "error", "-extension_picky", "0", "-allowed_extensions", "ALL", "-i", v.url(), "-map", "0:v", "-vf", "scale=32:24", "-f", "framemd5", "-")
                // ffmpeg drops a picture or two at each change of an fMP4 version; the film must still go on to its end.
                val shown = o.lines().filter { it.startsWith("0,") }
                assertTrue(shown.size in (if (kind == "fmp4") 72 else 80)..80 && shown.last().split(",")[1].trim() == "79", "$kind: $o")
            }
        }
    }
}
