package com.powerfast.core.r2

import com.powerfast.core.r2.mirror.AccelerationMirrors
import com.powerfast.core.r2.mirror.MirrorSelector
import com.powerfast.core.r2.mirror.MirrorSelector.Mirror
import com.powerfast.core.r2.mirror.MirrorStrategy
import com.powerfast.core.r2.mirror.ServerStat
import com.powerfast.core.r2.mirror.ServerStats
import com.powerfast.core.r2.sources.BlobUrl
import com.powerfast.core.r2.sources.DataUrl
import com.powerfast.core.r2.sources.M3uLinks
import com.powerfast.core.r2.speed.DataSaver
import com.powerfast.core.r2.speed.LimiterState
import com.powerfast.core.r2.speed.Quota
import com.powerfast.core.r2.speed.QuotaConfig
import com.powerfast.core.r2.speed.QuotaUsage
import com.powerfast.core.r2.speed.SpeedLimits
import com.powerfast.core.r2.speed.TrafficMode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.ZoneId
import java.util.Base64

class MirrorSpeedSourcesTest {
    private val utc = ZoneId.of("UTC")

    @Test
    fun serverStatsAverageAndPersist() {
        val s = ServerStats(timeoutSeconds = 100)
        s.recordSpeed("A.example", "HTTPS", 1000, false, 10)
        s.recordSpeed("a.example", "https", 3000, false, 11)
        assertEquals(2000L, s.get("a.example", "https")!!.singleSpeed)
        s.recordSpeed("a.example", "https", 9000, true, 12)
        assertEquals(9000L, s.get("a.example", "https")!!.multiSpeed)
        s.recordError("b.example", "http", 20)
        val text = s.save()
        val r = ServerStats(100); r.load(text + "\ngarbage line\nhost=, protocol=x")
        assertEquals(s.all(), r.all())
        assertEquals(ServerStat.Status.ERROR, r.get("b.example", "http")!!.status)
        r.expire(113)
        assertEquals(1, r.all().size)
        r.expire(1000)
        assertTrue(r.all().isEmpty())
    }

    @Test
    fun mirrorStrategies() {
        val stats = ServerStats()
        stats.recordSpeed("slow.example", "https", 10_000, true, 1)
        stats.recordSpeed("fast.example", "https", 5_000_000, true, 1)
        stats.recordError("bad.example", "https", 1)
        val m = listOf(Mirror("https://slow.example/f", 0), Mirror("https://bad.example/f", 1), Mirror("https://fast.example/f", 2), Mirror("https://new.example/f", 3))
        assertEquals("https://slow.example/f", MirrorSelector.pick(m, MirrorStrategy.IN_ORDER, stats, 2)!!.url)
        assertEquals("https://fast.example/f", MirrorSelector.pick(m, MirrorStrategy.FEEDBACK, stats, 2)!!.url)
        assertEquals("https://fast.example/f", MirrorSelector.pick(m, MirrorStrategy.ADAPTIVE, stats, 2)!!.url)
        // once the best is in use, ADAPTIVE measures the unknown mirror; FEEDBACK stays on the best until its per-server limit
        val busy = m.map { if (it.rank == 2) it.copy(inUse = 1) else it }
        assertEquals("https://new.example/f", MirrorSelector.pick(busy, MirrorStrategy.ADAPTIVE, stats, 2)!!.url)
        assertEquals("https://fast.example/f", MirrorSelector.pick(busy, MirrorStrategy.FEEDBACK, stats, 2)!!.url)
        val full = m.map { if (it.rank == 2) it.copy(inUse = 2) else it }
        assertEquals("https://slow.example/f", MirrorSelector.pick(full, MirrorStrategy.FEEDBACK, stats, 2)!!.url)
        assertEquals("https://new.example/f", MirrorSelector.pick(full, MirrorStrategy.ADAPTIVE, stats, 2)!!.url)
        // failed mirrors are skipped; nothing usable → null
        assertEquals("https://bad.example/f", MirrorSelector.pick(m.map { if (it.rank == 0) it.copy(failures = 3) else it }, MirrorStrategy.IN_ORDER, stats, 2)!!.url)
        assertNull(MirrorSelector.pick(m.map { it.copy(failures = 3) }, MirrorStrategy.FEEDBACK, stats, 2))
        // only slow and errored known → slow one beats errored
        assertEquals("https://slow.example/f", MirrorSelector.pick(m.take(2), MirrorStrategy.ADAPTIVE, stats, 2)!!.url)
    }

    @Test
    fun distributeAndReuse() {
        val stats = ServerStats()
        stats.recordSpeed("fast.example", "https", 5_000_000, true, 1)
        val m = listOf(Mirror("https://a.example/f", 0), Mirror("https://fast.example/f", 1))
        assertEquals(mapOf("https://fast.example/f" to 2, "https://a.example/f" to 2), MirrorSelector.distribute(m, 6, MirrorStrategy.FEEDBACK, stats, 2))
        assertEquals(mapOf("https://a.example/f" to 3), MirrorSelector.distribute(m, 3, MirrorStrategy.IN_ORDER, stats, 4))
        val dead = m.map { it.copy(failures = 3) }
        assertEquals(dead, MirrorSelector.reuse(dead, emptySet(), reuseEnabled = false))
        val again = MirrorSelector.reuse(dead, setOf("https://a.example/f"), reuseEnabled = true)
        assertEquals(3, again[0].failures); assertEquals(0, again[1].failures)
        val partly = listOf(m[0], dead[1])
        assertEquals(partly, MirrorSelector.reuse(partly, emptySet(), true))
    }

    @Test
    fun accelerationMirrors() {
        val cfg = AccelerationMirrors.Config(githubPrefixes = listOf("https://ghp.example", "http://insecure.example/"), huggingFaceHosts = listOf("hf-mirror.example", "evil.example/path", "u@h"))
        val gh = "https://github.com/o/r/releases/download/v1/a.zip"
        assertEquals(listOf("https://ghp.example/$gh", gh), AccelerationMirrors.candidates(gh, cfg))
        val hf = "https://huggingface.co/org/model/resolve/main/model.bin?download=true"
        assertEquals(listOf("https://hf-mirror.example/org/model/resolve/main/model.bin?download=true", hf), AccelerationMirrors.candidates(hf, cfg))
        assertEquals(listOf("https://example.org/x"), AccelerationMirrors.candidates("https://example.org/x", cfg))
        assertEquals("github", AccelerationMirrors.kind(gh)); assertNull(AccelerationMirrors.kind("https://notgithub.com/x"))
        assertTrue(AccelerationMirrors.mayCarryCredentials(gh, gh)); assertFalse(AccelerationMirrors.mayCarryCredentials("https://ghp.example/$gh", gh))
    }

    @Test
    fun trafficModesSnailAndPersistence() {
        var s = LimiterState()
        assertEquals(0L, SpeedLimits.effectiveDownload(s, 0))
        s = s.copy(mode = TrafficMode.MEDIUM, manualBytesPerSecond = 5_000_000)
        assertEquals(2L * 1024 * 1024, SpeedLimits.effectiveDownload(s, 0))
        s = SpeedLimits.toggleSnail(s, 1000, forMillis = 60_000)
        assertEquals(64L * 1024, SpeedLimits.effectiveDownload(s, 2000))
        assertEquals(2L * 1024 * 1024, SpeedLimits.effectiveDownload(s, 61_000))
        val back = SpeedLimits.decode(SpeedLimits.encode(s))
        assertEquals(s, back)
        assertFalse(SpeedLimits.restore(back, 61_000).snailOn); assertTrue(SpeedLimits.restore(back, 2000).snailOn)
        assertFalse(SpeedLimits.toggleSnail(s, 2000).snailOn)
        assertTrue(SpeedLimits.snailActive(SpeedLimits.toggleSnail(LimiterState(), 0), Long.MAX_VALUE))
        assertEquals(LimiterState(), SpeedLimits.decode("rubbish")); assertEquals(LimiterState(), SpeedLimits.decode(null))
        assertEquals(250_000L, SpeedLimits.perSegment(1_000_000, 0, 4)); assertEquals(100_000L, SpeedLimits.perSegment(1_000_000, 100_000, 4))
        assertEquals(0L, SpeedLimits.perSegment(0, 0, 4)); assertEquals(4096L, SpeedLimits.perSegment(8000, 0, 8))
    }

    @Test
    fun dailyQuota() {
        val day1 = 1704067200000L // 2024-01-01T00:00Z
        val c = QuotaConfig(dailyBytes = 1000, dailyMeteredBytes = 300, perWindowBytes = 500)
        var u = Quota.add(QuotaUsage(), 200, metered = true, nowMillis = day1 + 10, zone = utc, windowId = "w1")
        assertEquals(100L to Quota.Block.DAILY_METERED, Quota.remaining(c, u, true, day1 + 20, utc, "w1"))
        assertEquals(300L to Quota.Block.WINDOW, Quota.remaining(c, u, false, day1 + 20, utc, "w1"))
        assertEquals(800L to Quota.Block.DAILY, Quota.remaining(c, u, false, day1 + 20, utc))
        u = Quota.add(u, 100, true, day1 + 30, utc, "w1")
        assertEquals(Quota.Block.DAILY_METERED, Quota.blocked(c, u, true, day1 + 40, utc, "w1"))
        assertEquals(Quota.Block.NONE, Quota.blocked(c, u, false, day1 + 40, utc, "w1"))
        u = Quota.add(u, 300, false, day1 + 50, utc, "w1")
        assertEquals(Quota.Block.WINDOW, Quota.blocked(c, u, false, day1 + 60, utc, "w1"))
        assertEquals(Quota.Block.NONE, Quota.blocked(c, u, false, day1 + 60, utc, "w2"))
        u = Quota.add(u, 400, false, day1 + 70, utc, "w2")
        assertEquals(Quota.Block.DAILY, Quota.blocked(c, u, false, day1 + 80, utc, "w2"))
        // next day everything is free again; the day counter restarts on add
        val day2 = Quota.nextDayMillis(day1 + 80, utc)
        assertEquals(day1 + 86_400_000L, day2)
        assertEquals(Quota.Block.NONE, Quota.blocked(c, u, true, day2 + 1, utc, "w3"))
        val n = Quota.add(u, 5, false, day2 + 1, utc, "w3")
        assertEquals(5L, n.bytes); assertEquals("2024-01-02", n.day); assertEquals(5L, n.windowBytes)
        assertEquals(u, Quota.decode(Quota.encode(u))); assertEquals(QuotaUsage(), Quota.decode("x"))
        assertEquals(Long.MAX_VALUE to Quota.Block.NONE, Quota.remaining(QuotaConfig(), u, true, day1, utc))
    }

    @Test
    fun dataSaver() {
        val o = DataSaver.Options(enabled = true)
        assertEquals(DataSaver.Effect(true, 8, true, true, true, null), DataSaver.apply(o, metered = false, systemDataSaverOn = true, sizeBytes = 1L shl 40, requestedConnections = 8))
        val big = DataSaver.apply(o, true, false, 500L shl 20, 8)
        assertFalse(big.startDownload); assertEquals(2, big.connections); assertFalse(big.seed); assertFalse(big.checkUpdates)
        assertTrue(DataSaver.apply(o, true, false, 500L shl 20, 8, userForced = true).startDownload)
        assertTrue(DataSaver.apply(o, true, false, null, 1).startDownload)
        assertEquals(2, DataSaver.apply(DataSaver.Options(enabled = false), true, true, 10, 8).connections)
    }

    @Test
    fun m3uLinks() {
        val text = "﻿#EXTM3U\n#EXTINF:123, Artist - Title\nhttp://a.example/one.mp3\n\n#EXTINF:-1 tvg-id=\"x\",Second, part\nsub/two file.mp3\n# comment\nfile:///etc/passwd\nhttps://b.example/three.mp3\n"
        assertTrue(M3uLinks.looksLikeM3u(text)); assertFalse(M3uLinks.looksLikeM3u("hello"))
        val r = M3uLinks.parse(text, "http://base.example/dir/list.m3u")
        assertFalse(r.isHlsPlaylist); assertEquals(1, r.skipped)
        assertEquals(listOf(
            M3uLinks.Entry("http://a.example/one.mp3", "Artist - Title", 123),
            M3uLinks.Entry("http://base.example/dir/sub/two%20file.mp3", "part", null),
            M3uLinks.Entry("https://b.example/three.mp3", null, null),
        ), r.entries)
        assertEquals(2, M3uLinks.parse(text, null).skipped)
        assertTrue(M3uLinks.parse("#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXTINF:6,\nseg0.ts\n").isHlsPlaylist)
        assertEquals(1, M3uLinks.parse("http://a/1\nhttp://a/2\n", maxEntries = 1).entries.size)
    }

    @Test
    fun dataUrls() {
        val d = DataUrl.decode("data:text/plain;charset=utf-8;base64," + Base64.getEncoder().encodeToString("héllo".toByteArray()))
        assertEquals("text/plain", d.mimeType); assertEquals("utf-8", d.charset); assertEquals("héllo", String(d.bytes)); assertEquals("txt", d.extension())
        val p = DataUrl.decode("data:,A%20brief%20note%")
        assertEquals("A brief note%", String(p.bytes)); assertEquals("US-ASCII", p.charset)
        assertEquals("png", DataUrl.decode("DATA:image/png;base64,iVBORw0KGgo=").extension())
        assertEquals(2, DataUrl.decode("data:application/octet-stream;base64,_-8=").bytes.size) // url-safe alphabet
        assertThrows<IllegalArgumentException> { DataUrl.decode("data:text/plain;base64,@@@") }
        assertThrows<IllegalArgumentException> { DataUrl.decode("data:nocomma") }
        assertThrows<IllegalArgumentException> { DataUrl.decode("http://x") }
        assertTrue(DataUrl.isDataUrl(" data:,x")); assertFalse(DataUrl.isDataUrl("dat"))
    }

    @Test
    fun blobUrls() {
        assertTrue(BlobUrl.isBlobUrl("blob:https://site.example/1b2c")); assertFalse(BlobUrl.isBlobUrl("https://x"))
        assertEquals("https://site.example", BlobUrl.origin("blob:https://Site.example/1b2c")); assertEquals("http://h:8080", BlobUrl.origin("blob:http://h:8080/id"))
        assertNull(BlobUrl.origin("blob:nonsense")); assertNull(BlobUrl.origin("blob:"))
        assertEquals(BlobUrl.Route.READ_IN_PAGE, BlobUrl.route(true, false)); assertEquals(BlobUrl.Route.NEEDS_BROWSER_TAB, BlobUrl.route(false, false))
        assertEquals(BlobUrl.Route.MEDIA_SOURCE_NOT_A_FILE, BlobUrl.route(true, true))
        val out = java.io.ByteArrayOutputStream()
        val a = BlobUrl.ChunkAssembler(6) { out.write(it) }
        val b64 = { s: String -> Base64.getEncoder().encodeToString(s.toByteArray()) }
        assertTrue(a.accept(0, b64("abc"))); assertFalse(a.accept(5, b64("x"))); assertFalse(a.accept(3, "@@")); assertFalse(a.accept(3, b64("defg")))
        assertFalse(a.complete); assertTrue(a.accept(3, b64("def"))); assertTrue(a.complete); assertEquals("abcdef", out.toString())
    }
}
