package com.powerfast.innovations

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.common.MB
import com.powerfast.innovations.datacost.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ArchiveTriageTest {
    private fun zip(entries: List<Pair<String, ByteArray>>, stored: Set<String> = emptySet()): ByteArray {
        val bo = ByteArrayOutputStream()
        ZipOutputStream(bo).use { z -> for ((n, d) in entries) { val e = ZipEntry(n); e.time = 1_700_000_000_000
            if (n in stored) { e.method = ZipEntry.STORED; e.size = d.size.toLong(); e.compressedSize = d.size.toLong(); e.crc = CRC32().also { it.update(d) }.value }
            z.putNextEntry(e); z.write(d); z.closeEntry() } }
        return bo.toByteArray()
    }
    private fun data(seed: Int, n: Int) = ByteArray(n) { ((it * seed + it / 7) % 253).toByte() }
    private fun listing(b: ByteArray, tail: Int = RemoteZip.TAIL_PROBE.toInt()): RemoteZip.Listing {
        val t = b.copyOfRange(maxOf(0, b.size - tail), b.size)
        return when (val p = RemoteZip.list(t, b.size.toLong())) { is RemoteZip.Probe.Done -> p.listing
            is RemoteZip.Probe.NeedMore -> (RemoteZip.list(b.copyOfRange(p.range.start.toInt(), b.size), b.size.toLong()) as RemoteZip.Probe.Done).listing
            else -> throw AssertionError("not zip") }
    }

    @Test fun remoteZipListsFromTailAndFetchesOneEntry() {
        val entries = listOf("كتاب/فصل ١.txt" to data(3, 50_000), "b.bin" to data(5, 200_000), "c/stored.dat" to data(7, 3000))
        val z = zip(entries, stored = setOf("c/stored.dat")); val l = listing(z)
        assertEquals(listOf("كتاب/فصل ١.txt", "b.bin", "c/stored.dat"), l.entries.map { it.name }); assertEquals(200_000L, l.entries[1].size)
        for ((i, e) in l.entries.withIndex()) { val r = RemoteZip.recordRange(l, e)
            val out = ByteArrayOutputStream(); RemoteZip.extract(e, z.copyOfRange(r.start.toInt(), r.endInclusive.toInt() + 1), out)
            assertArrayEquals(entries[i].second, out.toByteArray()); assertTrue(r.length <= e.compressedSize + e.compressedSize / 100 + 200) }
        assertEquals(z.size.toLong() - l.centralDirectorySize - 22, RemoteZip.cost(l, l.entries))
        // a probe smaller than the directory asks for exactly the directory
        val many = zip((0 until 400).map { "file-number-$it-with-a-long-name.txt" to ByteArray(10) })
        val small = RemoteZip.list(many.copyOfRange(many.size - 1000, many.size), many.size.toLong())
        assertTrue(small is RemoteZip.Probe.NeedMore); assertEquals(400, listing(many, 1000).entries.size)
        assertTrue(RemoteZip.list(ByteArray(500), 500) is RemoteZip.Probe.NotZip)
        val bad = z.copyOf(); val r1 = RemoteZip.recordRange(l, l.entries[2]); bad[r1.endInclusive.toInt()] = (bad[r1.endInclusive.toInt()] + 1).toByte()
        assertThrows(RemoteZip.EntryException::class.java) { RemoteZip.extract(l.entries[2], bad.copyOfRange(r1.start.toInt(), r1.endInclusive.toInt() + 1), ByteArrayOutputStream()) }
        assertNull(RemoteZip.safePath("../../etc/passwd")); assertNull(RemoteZip.safePath("/abs")); assertNull(RemoteZip.safePath("C:\\x")); assertEquals("a/b.txt", RemoteZip.safePath("a//./b.txt"))
    }
    @Test fun zipDeltaFetchesOnlyChangedEntries() {
        val base = (0 until 20).map { "e$it.bin" to data(it + 2, 40_000) }
        val oldZ = zip(base); val newZ = zip(base.mapIndexed { i, p -> if (i == 4 || i == 11) p.first to data(99 + i, 40_000) else p })
        val plan = ZipDelta.plan(listing(oldZ), listing(newZ)); val l = listing(newZ)
        val changed = RemoteZip.recordRange(l, l.entries[4]).length + RemoteZip.recordRange(l, l.entries[11]).length
        assertTrue(plan.fetchBytes <= changed + l.centralDirectorySize + 22 + newZ.size / 20, "fetch ${plan.fetchBytes}")
        assertEquals(newZ.size.toLong(), plan.fetchBytes + plan.reusedBytes)
        val dir = Files.createTempDirectory("delta").toFile(); val lf = File(dir, "old.zip").apply { writeBytes(oldZ) }; val t = File(dir, "new.zip")
        var fetched = 0L
        val h = ZipDelta.apply(plan, lf, t) { off, len -> fetched += len; newZ.copyOfRange(off.toInt(), (off + len).toInt()) }
        assertEquals(Hashes.sha256Hex(newZ), h); assertArrayEquals(newZ, t.readBytes()); assertEquals(plan.fetchBytes, fetched)
        dir.deleteRecursively()
    }
    @Test fun streamingExtractionResumesAndRefusesUnsafe() {
        val z = zip(listOf("a.txt" to data(1, 1000), "../evil.txt" to data(2, 10), "d/b.txt" to data(3, 2000), "c.txt" to data(4, 500)))
        val dir = Files.createTempDirectory("sx").toFile(); val done = ArrayList<Int>()
        val p = StreamingExtraction.extract(z.inputStream(), dir) { i, _ -> done += i }
        assertEquals(4, p.completedEntries); assertEquals(listOf("../evil.txt"), p.skippedUnsafe); assertEquals(3500L, p.bytesWritten)
        assertArrayEquals(data(3, 2000), File(dir, "d/b.txt").readBytes()); assertFalse(File(dir.parentFile, "evil.txt").exists())
        File(dir, "a.txt").delete()
        val p2 = StreamingExtraction.extract(z.inputStream(), dir, alreadyCompleted = 3)
        assertEquals(500L, p2.bytesWritten); assertFalse(File(dir, "a.txt").exists())
        assertThrows(IllegalStateException::class.java) { StreamingExtraction.extract(z.inputStream(), dir, maxTotalBytes = 1200) }
        assertNotNull(StreamingExtraction.refusal("Rar!\u001a\u0007".toByteArray(Charsets.ISO_8859_1))); assertNotNull(StreamingExtraction.refusal(byteArrayOf('7'.code.toByte(), 'z'.code.toByte(), 0xBC.toByte(), 0xAF.toByte(), 0x27, 0x1C)))
        assertNull(StreamingExtraction.refusal(z)); dir.deleteRecursively()
    }
    @Test fun duplicateGuardByDigestAndFingerprint() {
        val head = data(9, 1_200_000); val sha = Hashes.sha256Hex(data(1, 10))
        val lib = listOf(DuplicateGuard.LibraryFile(1, "a.iso", 5000, mapOf("sha256" to sha)), DuplicateGuard.LibraryFile(2, "b.mp4", 7_000_000, headFingerprint = DuplicateGuard.headFingerprint(7_000_000, head)))
        val b64 = java.util.Base64.getEncoder().encodeToString(Hashes.unhex(sha))
        assertEquals(sha, DuplicateGuard.announcedDigests(mapOf("Repr-Digest" to "sha-256=:$b64:"))["sha256"]); assertEquals(sha, DuplicateGuard.announcedDigests(mapOf("Digest" to "SHA-256=$b64"))["sha256"])
        assertEquals(sha, DuplicateGuard.announcedDigests(mapOf("ETag" to "\"$sha\""))["sha256"]); assertTrue(DuplicateGuard.announcedDigests(mapOf("ETag" to "\"abc\"")).isEmpty())
        val m = DuplicateGuard.check(lib, null, mapOf("sha256" to sha.uppercase())); assertEquals(1L, m.file!!.id); assertEquals(0L, m.probeBytes); assertEquals(DuplicateGuard.Certainty.ANNOUNCED_DIGEST, m.certainty)
        val f = DuplicateGuard.check(lib, 7_000_000, emptyMap(), head); assertEquals(2L, f.file!!.id); assertEquals(DuplicateGuard.Certainty.HEAD_FINGERPRINT_CONFIRM, f.certainty); assertTrue(f.probeBytes <= MB)
        assertNull(DuplicateGuard.check(lib, 7_000_001, emptyMap(), head).file); assertTrue(DuplicateGuard.worthProbing(lib, 7_000_000)); assertFalse(DuplicateGuard.worthProbing(lib, 5000))
    }
    @Test fun variantAdvisorPreselectsCheapestSuitable() {
        val vs = listOf(VariantAdvisor.Variant("1080", "1080p", 900 * MB, 1080), VariantAdvisor.Variant("480", "480p", 200 * MB, 480), VariantAdvisor.Variant("240", "240p", 60 * MB, 240), VariantAdvisor.Variant("a", "audio", 8 * MB, 128, audioOnly = true))
        val a = VariantAdvisor.advise(vs, 500_000, minQuality = 360); assertEquals("480", a.preselected!!.id); assertEquals(100_000_000L, a.lines.first { it.variant.id == "480" }.costMicro); assertEquals(4, a.lines.size)
        assertEquals("a", VariantAdvisor.advise(vs, 1, wantAudioOnly = true).preselected!!.id); assertEquals("240", VariantAdvisor.advise(vs, 1).preselected!!.id)
        val apks = listOf(VariantAdvisor.Variant("u", "universal", 80 * MB, abi = "universal"), VariantAdvisor.Variant("arm64", "arm64", 30 * MB, abi = "arm64-v8a"), VariantAdvisor.Variant("x86", "x86", 25 * MB, abi = "x86"))
        assertEquals("arm64", VariantAdvisor.advise(apks, 1, deviceAbis = listOf("arm64-v8a", "armeabi-v7a")).preselected!!.id)
        assertNull(VariantAdvisor.advise(vs, 1, minQuality = 360, budgetBytes = 100 * MB).preselected)
    }
    @Test fun linkInboxSpendsNothingUntilReleased() {
        val box = LinkInbox(); val a = box.capture("https://a/x.zip", 1); box.capture("https://a/x.zip", 2); val b = box.capture("https://b/y.zip", 3)
        assertEquals(2, box.items().size); assertEquals(0L, box.probeBytesSpent)
        assertEquals(0, box.probeBatch(false) { Triple(1L, null, null) }); assertEquals(0L, box.probeBytesSpent)
        assertEquals(2, box.probeBatch(true) { if (it.contains("x")) Triple(40 * MB, "x.zip", null) else Triple(null, null, "HTTP 403") })
        assertEquals(4000L, box.probeBytesSpent); assertEquals(0L, box.payloadBytesSpent)
        val t = box.total(listOf(a.id, b.id), 500_000); assertEquals(40 * MB, t.knownBytes); assertEquals(1, t.unknownCount); assertEquals(20_000_000L, t.costMicro)
        assertEquals(1, box.release(listOf(a.id)).size); assertEquals(0, box.release(listOf(a.id)).size)
    }
    @Test fun networkLabelsWorkWithoutLocation() {
        val n = NetworkLabels(); val wifi = NetworkLabels.NetworkKey("wifi", false); val sim = NetworkLabels.NetworkKey("cellular", true, 1)
        assertTrue(n.needsPrompt(sim)); assertEquals(NetworkLabels.Verdict.ASK, n.verdict(sim, 5, emptyList())); assertEquals(NetworkLabels.Verdict.ALLOW, n.verdict(wifi, 5, emptyList()))
        n.set(sim, NetworkLabels.Label.EXPENSIVE); assertFalse(n.needsPrompt(sim))
        val rules = listOf(NetworkLabels.Rule(NetworkLabels.Label.EXPENSIVE, true, maxBytesPerTask = 10 * MB), NetworkLabels.Rule(NetworkLabels.Label.VOUCHER, false))
        assertEquals(NetworkLabels.Verdict.ALLOW, n.verdict(sim, MB, rules)); assertEquals(NetworkLabels.Verdict.ASK, n.verdict(sim, 50 * MB, rules))
        n.set(wifi, NetworkLabels.Label.VOUCHER); assertEquals(NetworkLabels.Verdict.BLOCK, n.verdict(wifi, 1, rules))
        val m = NetworkLabels(); m.import(n.export()); assertEquals(NetworkLabels.Label.EXPENSIVE, m.labelOf(sim)); assertEquals("sim1", sim.id)
    }
    @Test fun politeModeBacksOffAndRecovers() {
        val p = PoliteMode(); var t = 0L
        repeat(10) { assertNull(p.onSample(t, 40 + it % 3L, 1_000_000)); t += 1000 }
        assertEquals(500_000L, p.onSample(t, 160, 1_000_000)); t += 1000; assertEquals(250_000L, p.onSample(t, 200, 500_000)); t += 1000
        assertEquals(250_000L, p.onSample(t, 41, 250_000)); t += 29_000; assertEquals(250_000L, p.onSample(t, 41, 250_000)); t += 1000
        assertNull(p.onSample(t, 42, 250_000)); assertTrue(p.baselineMs!! in 40..42)
    }
    @Test fun operatorMessagesParsedOrRefused() {
        val today = java.time.LocalDate.of(2026, 11, 25).toEpochDay()
        val a = OperatorMessage.parse("عزيزي المشترك، رصيدك المتبقي ١٫٥ جيجا صالح حتى 30/11/2026", today)!!
        assertEquals(1500 * MB, a.remainingBytes); assertEquals(java.time.LocalDate.of(2026, 11, 30).toEpochDay(), a.expiresAtEpochDay)
        val b = OperatorMessage.parse("Your 5 GB bundle: remaining 750 MB, valid until 2026-12-01.", today)!!
        assertEquals(750 * MB, b.remainingBytes); assertEquals(java.time.LocalDate.of(2026, 12, 1).toEpochDay(), b.expiresAtEpochDay)
        assertEquals(320 * MB, OperatorMessage.parse("تم استهلاك 680 ميجابايت والمتبقي 320 ميجابايت", today)!!.remainingBytes)
        assertEquals(200 * MB, OperatorMessage.parse("200 MB left in your pack", today)!!.remainingBytes)
        assertNull(OperatorMessage.parse("You bought 2 GB for 1000", today)); assertNull(OperatorMessage.parse("مرحبا بك", today))
    }
    @Test fun tariffPackParsesAndNeverDowngrades() {
        val json = """{"format":"powerfast-tariffs-1","version":3,"country":"YE","updated":20417,"offers":[{"id":"n1","operator":"OpA","name_ar":"باقة الليل","name_en":"Night 2GB","mb":2000,"price":600,"days":7,"currency":"YER","window":"23:00-06:00"},{"id":"d1","operator":"OpA","name_ar":"يومية","name_en":"Daily","mb":250,"price":150.5,"days":1,"currency":"YER"}]}"""
        val p = TariffCatalogue.parse(json); assertEquals(2, p.offers.size); assertEquals(300_000L, p.offers[0].microPerMb); assertEquals(150_500_000L, p.offers[1].priceMicro)
        val w = TariffCatalogue.toWindow(p.offers[0])!!; assertTrue(w.wraps); assertNull(TariffCatalogue.toWindow(p.offers[1]))
        val b = TariffCatalogue.toBundle(p.offers[0], "sim1", 1000); assertEquals(2000 * MB, b.sizeBytes); assertEquals(1000 + 7 * 86_400_000L, b.expiresAtMs)
        assertFalse(TariffCatalogue.shouldReplace(p, p)); assertTrue(TariffCatalogue.shouldReplace(p, p.copy(version = 4))); assertTrue(TariffCatalogue.shouldReplace(null, p))
        assertThrows(TariffCatalogue.PackException::class.java) { TariffCatalogue.parse("{\"format\":\"x\"}") }
        assertThrows(TariffCatalogue.PackException::class.java) { TariffCatalogue.parse(json.replace("\"days\":7", "\"days\":0")) }
        assertThrows(TariffCatalogue.PackException::class.java) { TariffCatalogue.parse(json.replace("\"d1\"", "\"n1\"")) }
    }
}
