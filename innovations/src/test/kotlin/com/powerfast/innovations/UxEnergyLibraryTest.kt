package com.powerfast.innovations

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.energy.*
import com.powerfast.innovations.library.*
import com.powerfast.innovations.ux.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File
import java.nio.file.Files

class UxEnergyLibraryTest {
    private fun data(seed: Int, n: Int) = ByteArray(n) { ((it * seed + it / 7) % 253).toByte() }

    @Test fun situationPresetsFromSixQuestions() {
        assertTrue(SituationPresets.QUESTIONS.size <= 6)
        val s = SituationPresets.setup(SituationPresets.Answers(true, 23 * 60, 6 * 60, true, SituationPresets.Power.SOLAR, true, true, true))
        assertEquals("ANY", s.networkRule); assertEquals(1, s.maxParallelDownloads); assertEquals(1, s.windows.size); assertTrue(s.windows[0].wraps); assertTrue(s.politeMode); assertEquals(1000L, s.checkpointIntervalMs)
        assertTrue(s.visitModePrompt && s.bundleLedger && s.linkInbox && s.streamingExtraction && s.heavyWorkOnlyWhenCharging); assertEquals("shared_line", s.reasons["politeMode"])
        val t = SituationPresets.setup(SituationPresets.Answers(false, usesVoucherWifi = false, power = SituationPresets.Power.GRID_STABLE, lineSharedWithFamily = false, mostlyMobileData = false, lowStoragePhone = false))
        assertEquals("WIFI_ONLY", t.networkRule); assertEquals(8, t.defaultConnections); assertTrue(t.windows.isEmpty()); assertFalse(t.bundleLedger); assertEquals(2000L, t.checkpointIntervalMs)
    }
    @Test fun anchoredEstimatesAreCorrectBeforeAndAfter() {
        val night = AnchoredEstimates.Anchor("night_end", "نهاية باقة الليل", 6 * 60); val power = AnchoredEstimates.Anchor("power", "عودة الكهرباء", 18 * 60)
        val p = AnchoredEstimates.phrase(1 * 60, 240, listOf(night, power))!!; assertEquals(AnchoredEstimates.Relation.BEFORE, p.relation); assertEquals("night_end", p.anchor.id); assertEquals(60, p.minutesApart)
        val q = AnchoredEstimates.phrase(17 * 60, 90, listOf(night, power))!!; assertEquals(AnchoredEstimates.Relation.AFTER, q.relation); assertEquals("power", q.anchor.id); assertEquals(30, q.minutesApart)
        assertTrue(AnchoredEstimates.finishesBefore(60, 240, night)); assertFalse(AnchoredEstimates.finishesBefore(60, 400, night)); assertTrue(AnchoredEstimates.finishesBefore(23 * 60, 400, night)); assertNull(AnchoredEstimates.phrase(0, 5, emptyList()))
    }
    @Test fun oneHandLayoutIgnoresTextDirection() {
        assertEquals(OneHandLayout.Side.END, OneHandLayout.primarySide(OneHandLayout.Hand.RIGHT, rtl = false)); assertEquals(OneHandLayout.Side.START, OneHandLayout.primarySide(OneHandLayout.Hand.RIGHT, rtl = true))
        assertEquals(OneHandLayout.Side.END, OneHandLayout.primarySide(OneHandLayout.Hand.LEFT, rtl = true)); assertTrue(OneHandLayout.inThumbZone(1700f, 2400f)); assertFalse(OneHandLayout.inThumbZone(300f, 2400f))
        assertEquals(listOf("c", "b", "a"), OneHandLayout.bottomOrder(listOf("a", "b", "c"), OneHandLayout.Hand.RIGHT, false)); assertEquals(listOf("a", "b", "c"), OneHandLayout.bottomOrder(listOf("a", "b", "c"), OneHandLayout.Hand.RIGHT, true))
    }
    @Test fun lowEndProfileBoundsAndLabels() {
        val low = LowEndProfile.Device(2048, false, 4, 900); val l = LowEndProfile.limits(low); assertTrue(l.lowEnd); assertEquals(50, l.historyPageSize); assertEquals(0 until 50, LowEndProfile.page(1000, 0, l)); assertEquals(950 until 1000, LowEndProfile.page(1000, 19, l)); assertTrue(LowEndProfile.page(1000, 30, l).isEmpty())
        assertFalse(LowEndProfile.limits(LowEndProfile.Device(8192, false, 8, 9000)).lowEnd); assertTrue(LowEndProfile.limits(LowEndProfile.Device(6000, true, 8, 9000)).lowEnd)
        assertTrue(LowEndProfile.FEATURE_COSTS.all { it.estimate && it.memoryMb > 0 }); assertTrue(LowEndProfile.warn(low, "browser")); assertFalse(LowEndProfile.warn(low, "speed_map")); assertNotNull(LowEndProfile.cost("torrent"))
    }
    @Test fun practiceModeSpendsNoBytes() {
        val p = PracticeMode(); val a = p.add("فيلم", 100_000_000); val b = p.add("كتاب", 10_000_000, window = "night")
        p.tick(10_000, 1_000_000); assertEquals("RUNNING", p.tasks()[0].state); assertEquals("SCHEDULED", p.tasks()[1].state); assertEquals(10_000_000L, p.tasks()[0].done)
        p.tick(10_000, 1_000_000, powerCut = true); assertEquals(16L shl 20, p.tasks()[0].done); assertTrue(p.lesson().wastedBytes > 0)
        p.pause(a.id); p.tick(1000, 1_000_000, maxParallel = 2, openWindow = "night"); assertEquals("RUNNING", p.tasks()[1].state)
        p.tick(20_000, 1_000_000, maxParallel = 2, openWindow = "night"); assertEquals("COMPLETED", p.tasks()[1].state); assertEquals(1, p.lesson().completed); assertEquals(0L, p.networkBytesUsed); assertEquals(b.id, 2)
    }
    @Test fun spokenStatusAndCommands() {
        assertTrue(SpokenStatus.sentence(SpokenStatus.Counts(2, 1, 0, 3, 14), true).contains("التنزيلات الجارية: 2")); assertTrue(SpokenStatus.sentence(SpokenStatus.Counts(0, 0, 0, 0, null), false).startsWith("No downloads"))
        assertEquals(SpokenStatus.Command.PAUSE_ALL, SpokenStatus.command("أوقف التنزيلات")); assertEquals(SpokenStatus.Command.RESUME_ALL, SpokenStatus.command("استأنف")); assertEquals(SpokenStatus.Command.STATUS, SpokenStatus.command("ما حالة الطابور"))
        assertEquals(SpokenStatus.Command.UNKNOWN, SpokenStatus.command("احذف كل شيء")); assertEquals(7, SpokenStatus.GUIDE_STEPS.size)
    }
    @Test fun batteryBudgetRespectsReserve() {
        val b = BatteryBudget(); b.record("sim1", 100_000_000, 2.0)
        val e = b.estimate("sim1", 900_000_000, 60, 40, false); assertEquals(18.0, e.percent, 0.001); assertTrue(e.learned); assertTrue(e.allowedNow)
        val f = b.estimate("sim1", 2_000_000_000, 60, 40, false); assertFalse(f.allowedNow); assertEquals(1_000_000_000L, f.bytesAllowed); assertEquals("exceeds_reserve", f.reasonCode)
        assertTrue(b.estimate("sim1", 2_000_000_000, 60, 40, true).allowedNow); assertFalse(b.estimate("wifi", 1_000_000, 50, 40, false).learned)
        assertTrue(b.mustPause(40, 40, false)); assertFalse(b.mustPause(40, 40, true)); assertFalse(b.mustPause(41, 40, false))
    }
    @Test fun flashFriendlyAndHeavyWorkAndReport() {
        assertEquals("none", FlashFriendly.policy(true, false).preallocate); assertTrue(FlashFriendly.policy(true, false).journalFlushMs > FlashFriendly.policy(false, false).journalFlushMs)
        val m = FlashFriendly.WriteMeter(); m.onPayload(1000); m.onJournal(50); assertEquals(1050L, m.totalWritten); assertTrue(m.ratio(1000) <= 1.1); assertNotNull(FlashFriendly.rewriteWarning("merge", 5, true)); assertNull(FlashFriendly.rewriteWarning("merge", 5, false))
        fun c(ch: Boolean, th: Int? = 0, temp: Float? = 30f, bat: Int = 80) = HeavyWork.Conditions(ch, bat, th, temp, false)
        assertEquals(HeavyWork.Decision.RUN, HeavyWork.decide(HeavyWork.Kind.MERGE, c(true))); assertEquals(HeavyWork.Decision.DEFER_UNTIL_CHARGING, HeavyWork.decide(HeavyWork.Kind.MERGE, c(false)))
        assertEquals(HeavyWork.Decision.DEFER_UNTIL_COOL, HeavyWork.decide(HeavyWork.Kind.EXTRACT, c(true, th = 3))); assertEquals(HeavyWork.Decision.DEFER_UNTIL_COOL, HeavyWork.decide(HeavyWork.Kind.EXTRACT, c(true, temp = 42f)))
        assertEquals(HeavyWork.Decision.RUN_USER_FORCED, HeavyWork.decide(HeavyWork.Kind.CONVERT, c(false, th = 3), doItNow = true)); assertEquals(HeavyWork.Decision.DEFER_UNTIL_COOL, HeavyWork.decide(HeavyWork.Kind.CONVERT, c(false, th = 5), doItNow = true))
        assertEquals(HeavyWork.Decision.RUN, HeavyWork.decide(HeavyWork.Kind.HASH_CHECK, c(false)))
        val r = ImpactReport.build(ImpactReport.Month(2_000, 7_200_000, 12.0, 100.0, 12, 1_000, 0)); assertEquals(2.0, r.radioHours, 0.001); assertEquals(12, r.batterySharePercent); assertEquals("download_while_cool_or_fewer_connections", r.adviceCode)
        assertEquals("all_good", ImpactReport.build(ImpactReport.Month(1000, 1, 1.0, 100.0, 0, 1000, 0)).adviceCode)
    }
    @Test fun storageForecastWarnsBeforeStart() {
        val gb = 1L shl 30
        val r = StorageForecast.precheck(listOf(StorageForecast.QueueItem(1, 2 * gb), StorageForecast.QueueItem(2, 3 * gb, post = "merge"), StorageForecast.QueueItem(3, null), StorageForecast.QueueItem(4, gb, volume = "sd")), mapOf("internal" to 7 * gb, "sd" to 5 * gb), reserveBytes = 0)
        assertEquals(listOf(2L), r.warnings.map { it.itemId }); assertEquals("merge", r.warnings[0].phase); assertEquals(gb, r.warnings[0].shortBytes); assertEquals(1, r.unknownSizes); assertEquals(8 * gb, r.peakBytesByVolume["internal"])
        assertEquals("extract", StorageForecast.precheck(listOf(StorageForecast.QueueItem(1, gb, post = "extract", extractedBytes = 3 * gb)), mapOf("internal" to 3 * gb), 0).warnings[0].phase)
        assertEquals(10, StorageForecast.daysUntilFull(10 * gb, listOf(gb, gb, gb))); assertNull(StorageForecast.daysUntilFull(gb, listOf(0, 0)))
    }
    @Test fun cleanupShowsCostAndBinRestores() {
        val dir = Files.createTempDirectory("clean").toFile(); val f = File(dir, "setup.apk").apply { writeBytes(ByteArray(2_000_000)) }; val day = 86_400_000L
        val c = Cleanup(File(dir, ".bin"), keepMs = 7 * day)
        val cand = Cleanup.Candidate(f, "installer", 0, 1 * day, false, 500_000); val rules = listOf(Cleanup.Rule("installer", 7, onlyIfInstalledOrOpened = true))
        assertTrue(c.propose(listOf(cand), rules, 5 * day).isEmpty()); val p = c.propose(listOf(cand), rules, 9 * day)[0]; assertEquals(1_000_000L, p.redownloadCostMicro); assertTrue(p.warn)
        assertTrue(c.propose(listOf(cand.copy(usedAtMs = null)), rules, 99 * day).isEmpty())
        val b = c.delete(f, 9 * day)!!; assertFalse(f.exists()); assertEquals(1, c.binned().size); assertEquals(0L, c.purge(10 * day)); assertTrue(c.restore(b)); assertTrue(f.exists()); assertTrue(c.binned().isEmpty())
        c.delete(f, 9 * day); assertEquals(2_000_000L, c.purge(17 * day)); assertTrue(c.binned().isEmpty()); dir.deleteRecursively()
    }
    @Test fun offloadRestoreIsProvenIdentical() {
        val dir = Files.createTempDirectory("off").toFile(); val bytes = data(5, 50_000); val f = File(dir, "big.iso").apply { writeBytes(bytes) }
        val card = Offload.offload(f, "https://h.example/big.iso?token=T", emptyList(), 0); assertFalse(f.exists()); assertFalse(card.sourceUrl.contains("token=T")); assertEquals(50_000L, card.bytes)
        f.writeBytes(bytes); assertEquals(Offload.Restore.IDENTICAL, Offload.verifyRestored(card, f)); bytes[7] = 1; f.writeBytes(bytes); assertEquals(Offload.Restore.DIFFERENT_CONTENT, Offload.verifyRestored(card, f))
        f.writeBytes(ByteArray(3)); assertEquals(Offload.Restore.DIFFERENT_SIZE, Offload.verifyRestored(card, f))
        assertFalse(Offload.sourceWarning(card, false, 86_400_000L).second); assertTrue(Offload.sourceWarning(card, false, 4 * 86_400_000L).second); assertFalse(Offload.sourceWarning(card, true, 9 * 86_400_000L).second); dir.deleteRecursively()
    }
    @Test fun archiveGuardDetectsAndRepairsSingleBlockCorruption() {
        val dir = Files.createTempDirectory("guard").toFile(); val orig = data(17, 10 * 4096 + 1234); val f = File(dir, "important.bin").apply { writeBytes(orig) }
        val g = ArchiveGuard.build(f, blockSize = 4096, groupSize = 4); assertEquals(11, g.blockSha256.size); assertEquals(3, g.parity.size); assertTrue(ArchiveGuard.scrub(f, g).isEmpty())
        for (blk in 0..10) { val d = orig.copyOf(); d[blk * 4096 + 5] = (d[blk * 4096 + 5] + 1).toByte(); f.writeBytes(d)
            assertEquals(listOf(blk), ArchiveGuard.scrub(f, g)); assertEquals(listOf(blk), ArchiveGuard.repair(f, g, listOf(blk)).repaired); assertArrayEquals(orig, f.readBytes()) }
        val d = orig.copyOf(); d[5] = 9; d[4096 + 5] = 9; d[9 * 4096] = (d[9 * 4096] + 3).toByte(); f.writeBytes(d); val bad = ArchiveGuard.scrub(f, g); assertEquals(listOf(0, 1, 9), bad)
        val r = ArchiveGuard.repair(f, g, bad); assertEquals(listOf(9), r.repaired); assertEquals(listOf(0, 1), r.needDownload)
        val noParity = ArchiveGuard.build(f, 4096, 4, withParity = false); assertEquals(listOf(3), ArchiveGuard.repair(f, noParity, listOf(3)).needDownload); dir.deleteRecursively()
    }
    @Test fun cardCheckFindsFakeCapacity() {
        class Mem(val real: Int, val mode: String) : CardCheck.Target { val store = ByteArray(real)
            override fun write(offset: Long, data: ByteArray) { when { offset + data.size <= real -> data.copyInto(store, offset.toInt()); mode == "wrap" -> data.copyInto(store, (offset % real).toInt()); else -> Unit } }
            override fun read(offset: Long, length: Int): ByteArray = if (offset + length <= real) store.copyOfRange(offset.toInt(), offset.toInt() + length) else if (mode == "wrap") store.copyOfRange((offset % real).toInt(), (offset % real).toInt() + length) else ByteArray(length) }
        var t = 0L; val clock = { t += 1_000_000; t }
        val good = CardCheck.run(Mem(64 * 1024, "ok"), 64 * 1024, blockSize = 4096, nanoTime = clock); assertNull(good.firstBadOffset); assertFalse(good.fakeCapacitySuspected); assertEquals(65_536L, good.testedBytes); assertTrue(good.writeBytesPerSecond > 0)
        val wrap = CardCheck.run(Mem(16 * 1024, "wrap"), 64 * 1024, blockSize = 4096, nanoTime = clock); assertTrue(wrap.fakeCapacitySuspected); assertEquals(0L, wrap.firstBadOffset)
        val zero = CardCheck.run(Mem(16 * 1024, "zero"), 64 * 1024, blockSize = 4096, nanoTime = clock); assertTrue(zero.fakeCapacitySuspected); assertEquals(16_384L, zero.firstBadOffset)
        val fail = CardCheck.run(object : CardCheck.Target { override fun write(offset: Long, data: ByteArray) = throw java.io.IOException("EIO"); override fun read(offset: Long, length: Int) = ByteArray(0) }, 8192, 4096); assertNotNull(fail.error)
    }
    @Test fun tieredLibraryKnowsDetachedMedia() {
        val lib = TieredLibrary(); val day = 86_400_000L; val sha = Hashes.sha256Hex(byteArrayOf(1))
        lib.put(TieredLibrary.Entry(1, "فيلم قديم.mkv", 3_000, sha, "internal", "Internal", "/i/a.mkv", 0, 0)); lib.put(TieredLibrary.Entry(2, "new.mkv", 5_000, null, "internal", "Internal", "/i/b.mkv", 99 * day, 99 * day)); lib.put(TieredLibrary.Entry(3, "small.txt", 10, null, "internal", "Internal", "/i/c", 0, 0))
        val rule = TieredLibrary.MoveRule(1_000, 30, "internal", "usb-1", "الفلاشة الزرقاء"); val plan = lib.plan(rule, 100 * day, 2_000); assertEquals(listOf(1L), plan.map { it.id })
        lib.setAttached("usb-1", true); lib.moved(1, rule, "/usb/a.mkv"); assertEquals(TieredLibrary.Where.Here("/usb/a.mkv"), lib.locate(1))
        lib.setAttached("usb-1", false); assertEquals(TieredLibrary.Where.Detached("الفلاشة الزرقاء", "/usb/a.mkv"), lib.locate(1)); assertEquals(1, lib.search("فيلم قديم").size); assertTrue(lib.search("فيلم")[0].second is TieredLibrary.Where.Detached)
        assertEquals(1L, lib.alreadyOwned(null, null, sha.uppercase())!!.first.id); assertEquals(2L, lib.alreadyOwned("NEW.mkv", 5_000, null)!!.first.id); assertNull(lib.alreadyOwned("x", 1, null)); assertEquals(TieredLibrary.Where.Unknown, lib.locate(77))
    }
}
