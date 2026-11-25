package com.powerfast.innovations

import com.powerfast.innovations.common.Json
import com.powerfast.innovations.reliability.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File

class ReliabilityTest {
    @Test fun expiryFromSignedUrls() {
        val aws = LinkExpiry.fromUrl("https://b.s3.amazonaws.com/f.zip?X-Amz-Date=20261125T100000Z&X-Amz-Expires=3600&X-Amz-Signature=abc") as Expiry.Known
        assertEquals(1795600800L + 3600, aws.atEpochSeconds)
        val abs = LinkExpiry.fromUrl("https://cdn.example/f.bin?token=x&expires=1795600000") as Expiry.Known
        assertEquals(1795600000L, abs.atEpochSeconds); assertTrue(abs.exact)
        val ms = LinkExpiry.fromUrl("https://cdn.example/f.bin?e=1795600000000") as Expiry.Known
        assertEquals(1795600000L, ms.atEpochSeconds)
        val az = LinkExpiry.fromUrl("https://x.blob.core.windows.net/c/f?se=2026-11-25T12%3A00%3A00Z&sig=1") as Expiry.Known
        assertEquals(1795608000L, az.atEpochSeconds)
    }
    @Test fun expiryUnknownIsNeverGuessed() {
        assertTrue(LinkExpiry.fromUrl("https://example.com/file.zip") is Expiry.Unknown)
        assertTrue(LinkExpiry.fromUrl("https://example.com/file.zip?e=12&id=77") is Expiry.Unknown)
        assertTrue(LinkExpiry.fromHeaders(mapOf("Content-Type" to "a/b"), 100) is Expiry.Unknown)
        val est = LinkExpiry.fromHeaders(mapOf("Expires" to "Wed, 25 Nov 2026 12:00:00 GMT"), 1795600000L) as Expiry.Known
        assertFalse(est.exact); assertEquals(1795608000L, est.atEpochSeconds)
    }
    @Test fun countdownWarnsAndQueueOrdersSoonestFirst() {
        val now = 1_795_600_000L
        val a = LinkExpiry.Task(1, 100_000_000, Expiry.Known(now + 100, "expires", true), 0)
        val b = LinkExpiry.Task(2, 1_000, Expiry.Known(now + 50, "expires", true), 1)
        val c = LinkExpiry.Task(3, 1_000, Expiry.Unknown, 2)
        val ca = LinkExpiry.countdown(a, 125_000, now)
        assertEquals(LinkExpiry.Verdict.WILL_EXPIRE_FIRST, ca.verdict); assertEquals(700L, ca.shortfallSeconds)
        assertEquals(LinkExpiry.Verdict.FITS, LinkExpiry.countdown(b, 125_000, now).verdict)
        assertEquals(LinkExpiry.Verdict.EXPIRY_UNKNOWN, LinkExpiry.countdown(c, 125_000, now).verdict)
        assertEquals(LinkExpiry.Verdict.ALREADY_EXPIRED, LinkExpiry.countdown(b, 125_000, now + 60).verdict)
        assertEquals(listOf(2L, 1L, 3L), LinkExpiry.order(listOf(c, a, b)).map { it.id })
    }
    @Test fun backgroundMeterHandsOverBeforeTimeout() {
        val h = 3_600_000L
        fun f(host: BackgroundTime.Host, used: Long?, job: Boolean, vis: Boolean, work: Long?) = BackgroundTime.evaluate(BackgroundTime.Facts(host, used, 6 * h, job, vis, work))
        assertEquals(BackgroundTime.Action.STAY, f(BackgroundTime.Host.FOREGROUND_SERVICE, h, true, false, h).action)
        assertEquals(5 * h, f(BackgroundTime.Host.FOREGROUND_SERVICE, h, true, false, h).leftMs)
        assertEquals(BackgroundTime.Action.MOVE_TO_JOB, f(BackgroundTime.Host.FOREGROUND_SERVICE, 6 * h - 60_000, true, true, null).action)
        assertEquals(BackgroundTime.Action.ASK_ONE_TAP, f(BackgroundTime.Host.FOREGROUND_SERVICE, 6 * h - 60_000, true, false, null).action)
        assertEquals(BackgroundTime.Action.PAUSE_SAFELY, f(BackgroundTime.Host.FOREGROUND_SERVICE, 6 * h, false, false, null).action)
        assertEquals(BackgroundTime.Action.ASK_ONE_TAP, f(BackgroundTime.Host.FOREGROUND_SERVICE, h, false, false, 8 * h).action)
        assertTrue(f(BackgroundTime.Host.USER_INITIATED_JOB, null, true, true, null).unlimited)
        assertTrue(f(BackgroundTime.Host.FOREGROUND_SERVICE, null, false, false, null).unlimited)
        val card = BackgroundTime.rebootCard(listOf(10L, null, 5L)); assertTrue(card.show); assertEquals(15L, card.bytesLeft)
        assertFalse(BackgroundTime.rebootCard(emptyList()).show)
    }
    @Test fun outageLearnerPredictsAndHalvesCheckpoint() {
        val l = OutageLearner()
        for (day in 0L until 14) for (hour in 0..23) l.observe(day, (day % 7).toInt(), hour, hour !in 18..21)
        assertTrue(l.ready); assertTrue(l.predictedOutage(2, 19)); assertFalse(l.predictedOutage(2, 10))
        assertEquals(1000L, l.checkpointIntervalMs(2000, 3, 17)); assertEquals(2000L, l.checkpointIntervalMs(2000, 3, 12))
        assertEquals(8, l.windowHours(1, 10)); assertFalse(l.fitsWindow(9.0, 1, 10)); assertTrue(l.fitsWindow(7.5, 1, 10))
        assertEquals(1.0, l.accuracy(listOf(Triple(0, 19, true), Triple(0, 3, false))), 0.0001)
        assertNull(OutageLearner().outageProbability(0, 0))
    }
    @Test fun usableEarlyPlansIndexFirstAndCoversFileOnce() {
        val total = 10_000_000L
        val zip = UsableEarly.plan(UsableEarly.Kind.ZIP, total)
        assertEquals(total - 256 * 1024, zip[0].start); assertEquals(total, zip.sumOf { it.length })
        val head = ByteArray(40); "ftyp".toByteArray().copyInto(head, 4); head[3] = 24; "mdat".toByteArray().copyInto(head, 28); head[24] = 0; head[25] = 0x10; head[26] = 0; head[27] = 0
        assertEquals(UsableEarly.Kind.MP4, UsableEarly.kindOf("x.bin", head))
        val scan = UsableEarly.scanMp4(head); assertNull(scan.moovOffset); assertEquals(24L + 0x100000, scan.nextBoxOffset)
        val mp4 = UsableEarly.plan(UsableEarly.Kind.MP4, 2_000_000, head)
        assertEquals(24L + 0x100000, mp4[0].start); assertEquals(2_000_000L, mp4.sumOf { it.length }); assertEquals(0L, mp4[1].start)
        assertEquals(1, UsableEarly.plan(UsableEarly.Kind.OTHER, 500).size)
        val ex = UsableEarly.extractable(listOf("a" to UsableEarly.Range(0, 99), "b" to UsableEarly.Range(100, 900)), listOf(UsableEarly.Range(0, 500)))
        assertEquals(listOf("a"), ex)
    }
    @Test fun orphanAdoptedOnlyWhenOverlapMatches() {
        val remote = ByteArray(600_000) { (it * 31 % 251).toByte() }
        val f = File.createTempFile("orphan", ".crdownload"); f.deleteOnExit()
        f.writeBytes(remote.copyOf(300_000))
        val fetch = { w: OrphanAdoption.Window -> remote.copyOfRange(w.offset.toInt(), w.offset.toInt() + w.length) }
        val ok = OrphanAdoption.decide(f, 600_000, fetch = fetch) as OrphanAdoption.Decision.Adopt
        assertEquals(300_000L - 4096, ok.resumeFrom)
        val bad = remote.copyOf(300_000); bad[150_000] = (bad[150_000] + 1).toByte(); f.writeBytes(bad)
        // corrupt a sampled window to be sure the difference is seen
        val bad2 = remote.copyOf(300_000); bad2[10] = (bad2[10] + 1).toByte(); f.writeBytes(bad2)
        assertTrue(OrphanAdoption.decide(f, 600_000, fetch = fetch) is OrphanAdoption.Decision.Refuse)
        f.writeBytes(remote.copyOf(300_000))
        assertTrue(OrphanAdoption.decide(f, 600_000) { null } is OrphanAdoption.Decision.Refuse)
        assertTrue(OrphanAdoption.decide(f, 1000, fetch = fetch) is OrphanAdoption.Decision.Refuse)
        assertEquals(listOf("movie.mp4.crdownload", "movie.part"), OrphanAdoption.candidates("movie.mp4", listOf("movie.mp4.crdownload", "movie.part", "other.part", "movie.mp4")))
    }
    @Test fun relocationPausesAndMovesWithoutRefetch() {
        val vols = listOf(Relocation.Volume("int", "Internal", 5_000_000_000, false, true), Relocation.Volume("sd", "SD", 100, true, true))
        val p = Relocation.plan(Relocation.Trigger.STORAGE_FULL, 1_000_000, 2_000_000, "sd", vols)
        assertTrue(p.pauseFirst); assertEquals("int", p.target!!.id); assertEquals(0L, p.refetchBytes); assertTrue(p.movePartial)
        val gone = Relocation.plan(Relocation.Trigger.VOLUME_REMOVED, 1_000_000, 2_000_000, "sd", vols)
        assertFalse(gone.movePartial); assertEquals(1_000_000L, gone.refetchBytes)
        assertNull(Relocation.plan(Relocation.Trigger.STORAGE_FULL, 1, 9_000_000_000, "sd", vols).target)
    }
    @Test fun jsonRoundTrip() {
        val src = linkedMapOf("a" to 1L, "ب" to "نص \"x\"\n", "l" to listOf(true, null, 2.5), "o" to linkedMapOf("k" to "v"))
        val text = Json.write(src); assertEquals(src, Json.parse(text))
        assertThrows(Json.ParseException::class.java) { Json.parse("{\"a\":}") }
        assertThrows(Json.ParseException::class.java) { Json.parse("[1,2") }
    }
}
