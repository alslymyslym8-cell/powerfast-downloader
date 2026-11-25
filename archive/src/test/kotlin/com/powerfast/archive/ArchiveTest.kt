package com.powerfast.archive

import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.CRC32
import java.util.zip.Deflater
import java.util.zip.GZIPOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class ArchiveTest {
    private lateinit var dir: File

    @Before fun setUp() { dir = java.nio.file.Files.createTempDirectory("pf-archive").toFile() }
    @After fun tearDown() { dir.deleteRecursively() }

    private fun zipOf(vararg entries: Pair<String, ByteArray>): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { z -> for ((n, d) in entries) { z.putNextEntry(ZipEntry(n)); z.write(d); z.closeEntry() } }
        return bos.toByteArray()
    }

    private fun file(name: String, data: ByteArray): File = File(dir, name).also { it.parentFile.mkdirs(); it.writeBytes(data) }
    private fun plain() = Extractor(ExtractOptions(subfolderPattern = ""))

    // ---- hand-made ZIP writer for encrypted entries ----
    private class Raw(val name: String, val method: Int, val flags: Int, val crc: Long, val data: ByteArray, val size: Long, val extra: ByteArray = ByteArray(0), val madeBy: Int = 20, val ext: Long = 0)

    private fun le(vararg parts: Any): ByteArray {
        val bos = ByteArrayOutputStream()
        for (p in parts) when (p) {
            is Short -> bos.write(ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(p).array())
            is Int -> bos.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(p).array())
            is ByteArray -> bos.write(p)
            else -> error("type")
        }
        return bos.toByteArray()
    }

    private fun rawZip(entries: List<Raw>, sameOffset: Boolean = false): ByteArray {
        val out = ByteArrayOutputStream()
        val cd = ByteArrayOutputStream()
        var firstOffset = -1
        for (e in entries) {
            val nameB = e.name.toByteArray()
            var off = out.size()
            if (sameOffset && firstOffset >= 0) off = firstOffset else {
                out.write(le(0x04034b50, 20.toShort(), e.flags.toShort(), e.method.toShort(), 0, e.crc.toInt(), e.data.size, e.size.toInt(), nameB.size.toShort(), e.extra.size.toShort(), nameB, e.extra, e.data))
            }
            if (firstOffset < 0) firstOffset = off
            cd.write(le(0x02014b50, e.madeBy.toShort(), 20.toShort(), e.flags.toShort(), e.method.toShort(), 0, e.crc.toInt(), e.data.size, e.size.toInt(),
                nameB.size.toShort(), e.extra.size.toShort(), 0.toShort(), 0.toShort(), 0.toShort(), e.ext.toInt(), off, nameB, e.extra))
        }
        val cdOff = out.size()
        out.write(cd.toByteArray())
        out.write(le(0x06054b50, 0.toShort(), 0.toShort(), entries.size.toShort(), entries.size.toShort(), cd.size(), cdOff, 0.toShort()))
        return out.toByteArray()
    }

    private fun deflate(data: ByteArray): ByteArray {
        val d = Deflater(Deflater.DEFAULT_COMPRESSION, true)
        d.setInput(data); d.finish()
        val bos = ByteArrayOutputStream(); val buf = ByteArray(8192)
        while (!d.finished()) bos.write(buf, 0, d.deflate(buf))
        return bos.toByteArray()
    }

    private fun crc(data: ByteArray): Long = CRC32().also { it.update(data) }.value

    private fun zipCrypto(name: String, plain: ByteArray, password: String): Raw {
        val c = crc(plain)
        val comp = deflate(plain)
        val keys = ZipCryptoStream.initKeys(password)
        val header = ByteArray(12) { (it * 7 + 1).toByte() }
        header[11] = ((c ushr 24) and 0xff).toByte()
        val out = ByteArray(12 + comp.size)
        (header + comp).forEachIndexed { i, b ->
            val p = b.toInt() and 0xff
            out[i] = (p xor ZipCryptoStream.streamByte(keys)).toByte()
            ZipCryptoStream.update(keys, p)
        }
        return Raw(name, 8, 1, c, out, plain.size.toLong())
    }

    private fun aes(name: String, plain: ByteArray, password: String, strength: Int = 3): Raw {
        val keyLen = when (strength) { 1 -> 16; 2 -> 24; else -> 32 }
        val salt = ByteArray(keyLen / 2) { (it + 3).toByte() }
        val keys = AesDecryptStream.derive(password, salt, keyLen)
        val comp = deflate(plain)
        val cipher = Cipher.getInstance("AES/ECB/NoPadding"); cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keys, 0, keyLen, "AES"))
        val enc = ByteArray(comp.size)
        val counter = ByteArray(16); val pad = ByteArray(16)
        for (i in comp.indices) {
            if (i % 16 == 0) { var k = 0; while (k < 16) { counter[k]++; if (counter[k].toInt() != 0) break; k++ }; cipher.update(counter, 0, 16, pad, 0) }
            enc[i] = (comp[i].toInt() xor pad[i % 16].toInt()).toByte()
        }
        val mac = Mac.getInstance("HmacSHA1"); mac.init(SecretKeySpec(keys, keyLen, keyLen, "HmacSHA1"))
        val tag = mac.doFinal(enc).copyOfRange(0, 10)
        val data = salt + keys.copyOfRange(2 * keyLen, 2 * keyLen + 2) + enc + tag
        val extra = le(0x9901.toShort(), 7.toShort(), 2.toShort(), "AE".toByteArray(), byteArrayOf(strength.toByte()), 8.toShort())
        return Raw(name, 99, 1, 0, data, plain.size.toLong(), extra)
    }

    // ---- tests ----

    @Test fun extractsZipWithFoldersAndReportsProgress() {
        val z = file("a.zip", zipOf("x.txt" to "hello".toByteArray(), "sub/y.bin" to ByteArray(100_000) { 7 }, "empty/" to ByteArray(0)))
        var calls = 0
        val r = Extractor().extract(z, File(dir, "out")) { _, _, _ -> calls++; true }
        assertEquals(ExtractResult.Status.OK, r.status)
        assertEquals("hello", File(dir, "out/a/x.txt").readText())
        assertEquals(100_000, File(dir, "out/a/sub/y.bin").length())
        assertTrue(File(dir, "out/a/empty").isDirectory)
        assertEquals(100_005, r.bytes)
        assertTrue(calls > 0)
        assertTrue(dir.walk().none { it.name.endsWith(".pfpart") })
    }

    @Test fun refusesPathTraversalAndLeavesNothingBehind() {
        for (evil in listOf("../evil.txt", "a/../../evil.txt", "/abs/evil.txt", "C:\\evil.txt", "..\\evil.txt", "ok/\u0001x")) {
            val z = file("t.zip", zipOf("good.txt" to "1".toByteArray(), evil to "2".toByteArray()))
            val out = File(dir, "out")
            val r = plain().extract(z, out)
            assertEquals(evil, ExtractResult.Status.UNSAFE, r.status)
            assertFalse(File(dir, "evil.txt").exists())
            assertFalse("partial output must be removed", File(out, "good.txt").exists())
        }
    }

    @Test fun pathSafetyRules() {
        assertEquals(listOf("a", "b.txt"), PathSafety.segments("a//./b.txt"))
        assertEquals(listOf("ab_c"), PathSafety.segments("ab:c"))
        for (bad in listOf("..", "a/../b", "/x", "nul.txt", "COM1", "", "a/ /b", "x".repeat(300), "D:/x")) {
            try { PathSafety.segments(bad); fail("accepted '$bad'") } catch (e: ArchiveSafetyException) { assertEquals(ArchiveSafetyException.Reason.PATH_TRAVERSAL, e.reason) }
        }
    }

    @Test fun symlinkDestinationCannotBeEscaped() {
        val outside = File(dir, "outside").also { it.mkdirs() }
        val out = File(dir, "out").also { it.mkdirs() }
        try { java.nio.file.Files.createSymbolicLink(File(out, "link").toPath(), outside.toPath()) } catch (_: Exception) { return }
        val z = file("s.zip", zipOf("link/pwned.txt" to "x".toByteArray()))
        val r = plain().extract(z, out)
        assertEquals(ExtractResult.Status.UNSAFE, r.status)
        assertFalse(File(outside, "pwned.txt").exists())
    }

    @Test fun refusesZipBombByRatio() {
        val z = file("bomb.zip", zipOf("zeros" to ByteArray(40 shl 20)))
        assertTrue(z.length() < 100_000)
        val r = plain().extract(z, File(dir, "out"))
        assertEquals(ExtractResult.Status.UNSAFE, r.status)
        assertTrue(r.message!!.contains("ratio"))
        assertFalse(File(dir, "out/zeros").exists())
        assertFalse(File(dir, "out/zeros.pfpart").exists())
    }

    @Test fun refusesWhenHeaderLiesAboutSize() {
        // The header says 10 bytes; the stream really inflates to 20 MiB. Limits count real bytes.
        val big = ByteArray(20 shl 20)
        val raw = rawZip(listOf(Raw("liar", 8, 0, crc(big), deflate(big), 10)))
        val r = Extractor(ExtractOptions(subfolderPattern = "", limits = ArchiveLimits(maxTotalBytes = 1 shl 20, maxRatio = 1_000_000))).extract(file("liar.zip", raw), File(dir, "out"))
        assertEquals(ExtractResult.Status.UNSAFE, r.status)
    }

    @Test fun refusesTooManyEntriesAndTotalSize() {
        val z = file("many.zip", zipOf(*(1..50).map { "f$it" to byteArrayOf(1) }.toTypedArray()))
        assertEquals(ExtractResult.Status.UNSAFE, Extractor(ExtractOptions(limits = ArchiveLimits(maxEntries = 10))).extract(z, File(dir, "o1")).status)
        val r = java.util.Random(1)
        val z2 = file("big.zip", zipOf("a" to ByteArray(3000).also { r.nextBytes(it) }, "b" to ByteArray(3000).also { r.nextBytes(it) }))
        assertEquals(ExtractResult.Status.UNSAFE, Extractor(ExtractOptions(limits = ArchiveLimits(maxTotalBytes = 4000))).extract(z2, File(dir, "o2")).status)
        assertEquals(ExtractResult.Status.UNSAFE, Extractor(ExtractOptions(limits = ArchiveLimits(maxEntryBytes = 2000))).extract(z2, File(dir, "o3")).status)
    }

    @Test fun refusesOverlappingEntries() {
        val d = "same".toByteArray()
        val raw = rawZip(listOf(Raw("a", 0, 0, crc(d), d, 4), Raw("b", 0, 0, crc(d), d, 4)), sameOffset = true)
        val r = plain().extract(file("overlap.zip", raw), File(dir, "out"))
        assertEquals(ExtractResult.Status.UNSAFE, r.status)
        assertTrue(r.message!!.contains("overlap"))
    }

    @Test fun zipSymlinkEntryIsNotCreated() {
        val t = "/etc/passwd".toByteArray()
        val raw = rawZip(listOf(Raw("link", 0, 0, crc(t), t, t.size.toLong(), madeBy = (3 shl 8) or 20, ext = 0xA1FFL shl 16), Raw("ok.txt", 0, 0, crc(t), t, t.size.toLong())))
        val r = plain().extract(file("l.zip", raw), File(dir, "out"))
        assertEquals(ExtractResult.Status.OK, r.status)
        assertFalse(File(dir, "out/link").exists())
        assertTrue(File(dir, "out/ok.txt").exists())
        assertEquals(1, r.warnings.size)
    }

    @Test fun corruptAndTruncatedZip() {
        val good = zipOf("x" to ByteArray(5000) { it.toByte() })
        assertEquals(ExtractResult.Status.CORRUPT, plain().extract(file("t.zip", good.copyOf(good.size - 30)), File(dir, "o")).status)
        val damaged = good.clone(); damaged[60] = (damaged[60] + 1).toByte(); damaged[61] = (damaged[61] + 9).toByte()
        val r = plain().extract(file("d.zip", damaged), File(dir, "o2"))
        assertEquals(ExtractResult.Status.CORRUPT, r.status)
        assertFalse(File(dir, "o2/x").exists())
    }

    @Test fun zipCryptoPasswordListAutoTry() {
        val secret = "The quick brown fox ".repeat(200).toByteArray()
        val z = file("enc.zip", rawZip(listOf(zipCrypto("s.txt", secret, "pässword"))))
        assertEquals(ExtractResult.Status.PASSWORD_REQUIRED, plain().extract(z, File(dir, "o")).status)
        assertEquals(ExtractResult.Status.WRONG_PASSWORD, plain().extract(z, File(dir, "o"), listOf("a", "b")).status)
        val r = plain().extract(z, File(dir, "o"), listOf("a", "pässword", "c"))
        assertEquals(ExtractResult.Status.OK, r.status)
        assertEquals("pässword", r.passwordUsed)
        assertArrayEquals(secret, File(dir, "o/s.txt").readBytes())
        assertFalse("result text must not show the password", r.toString().contains("pässword"))
    }

    @Test fun winZipAesAllStrengths() {
        val secret = ByteArray(70_000) { (it % 251).toByte() }
        for (s in 1..3) {
            val z = file("aes$s.zip", rawZip(listOf(aes("s.bin", secret, "pw$s", s))))
            assertEquals(ExtractResult.Status.WRONG_PASSWORD, plain().extract(z, File(dir, "o$s"), listOf("nope")).status)
            val r = plain().extract(z, File(dir, "o$s"), listOf("nope", "pw$s"))
            assertEquals(ExtractResult.Status.OK, r.status)
            assertArrayEquals(secret, File(dir, "o$s/s.bin").readBytes())
        }
    }

    @Test fun aesTamperedDataFailsAuthentication() {
        val e = aes("s.bin", ByteArray(5000) { 1 }, "pw")
        e.data[40] = (e.data[40] + 1).toByte()
        val r = plain().extract(file("t.zip", rawZip(listOf(e))), File(dir, "o"), listOf("pw"))
        assertNotEquals(ExtractResult.Status.OK, r.status)
        assertFalse(File(dir, "o/s.bin").exists())
    }

    @Test fun overwritePoliciesAndSkipPatterns() {
        val z = file("p.zip", zipOf("a.txt" to "new".toByteArray(), "Thumbs.db" to "x".toByteArray(), "d/readme.nfo" to "x".toByteArray()))
        val out = File(dir, "out").also { it.mkdirs() }
        File(out, "a.txt").writeText("old")
        var r = Extractor(ExtractOptions(subfolderPattern = "", overwrite = OverwritePolicy.SKIP, skipPatterns = listOf("thumbs.db", "*.nfo"))).extract(z, out)
        assertEquals("old", File(out, "a.txt").readText())
        assertEquals(setOf("a.txt", "Thumbs.db", "d/readme.nfo"), r.skipped.toSet())
        r = Extractor(ExtractOptions(subfolderPattern = "", overwrite = OverwritePolicy.RENAME)).extract(z, out)
        assertEquals("old", File(out, "a.txt").readText())
        assertEquals("new", File(out, "a (1).txt").readText())
        Extractor(ExtractOptions(subfolderPattern = "", overwrite = OverwritePolicy.OVERWRITE)).extract(z, out)
        assertEquals("new", File(out, "a.txt").readText())
    }

    @Test fun subfolderPatternAndDeleteAfter() {
        val ex = Extractor(ExtractOptions(subfolderPattern = "{archive}-{ext}", deleteArchiveAfter = true))
        assertEquals("movie-zip", ex.subfolderFor("movie.zip"))
        assertEquals("data-tar.gz", ex.subfolderFor("data.tar.gz"))
        assertEquals("pack", Extractor().subfolderFor("pack.part01.rar"))
        try { Extractor(ExtractOptions(subfolderPattern = "../{archive}")).subfolderFor("x.zip"); fail() } catch (_: ArchiveSafetyException) { }
        val z = file("movie.zip", zipOf("m" to "1".toByteArray()))
        val r = ex.extract(z, dir)
        assertEquals(ExtractResult.Status.OK, r.status)
        assertTrue(File(dir, "movie-zip/m").exists())
        assertFalse(z.exists())
        assertEquals(listOf(z), r.deletedSources)
        // a failed extraction never deletes the archive
        val bad = file("bad.zip", zipOf("../x" to "1".toByteArray()))
        ex.extract(bad, dir)
        assertTrue(bad.exists())
    }

    @Test fun deepExtractionAndNestingLimit() {
        val inner = zipOf("deep.txt" to "deep".toByteArray())
        val z = file("outer.zip", zipOf("inner.zip" to inner, "top.txt" to "top".toByteArray()))
        val r = Extractor(ExtractOptions(subfolderPattern = "", deep = true)).extract(z, File(dir, "o"))
        assertEquals(ExtractResult.Status.OK, r.status)
        assertEquals("deep", File(dir, "o/inner_extracted/deep.txt").readText())
        assertFalse(File(dir, "o/inner.zip").exists())
        var nested = zipOf("core.txt" to "c".toByteArray())
        repeat(6) { nested = zipOf("n.zip" to nested) }
        val r2 = Extractor(ExtractOptions(subfolderPattern = "", deep = true)).extract(file("nest.zip", nested), File(dir, "o2"))
        assertEquals(ExtractResult.Status.UNSAFE, r2.status)
        assertTrue(File(dir, "o2").walk().none { it.isFile })
    }

    // ---- TAR / GZIP ----
    private fun tarHeader(name: String, size: Long, type: Char, link: String = ""): ByteArray {
        val h = ByteArray(512)
        name.toByteArray().copyInto(h, 0)
        "0000644\u0000".toByteArray().copyInto(h, 100)
        String.format("%011o\u0000", size).toByteArray().copyInto(h, 124)
        h[156] = type.code.toByte()
        link.toByteArray().copyInto(h, 157)
        "ustar\u000000".toByteArray().copyInto(h, 257)
        for (i in 148..155) h[i] = 32
        val sum = h.sumOf { it.toInt() and 0xff }
        String.format("%06o\u0000 ", sum).toByteArray().copyInto(h, 148)
        return h
    }

    private fun tarOf(vararg entries: Triple<String, ByteArray, Char>): ByteArray {
        val bos = ByteArrayOutputStream()
        for ((n, d, t) in entries) {
            bos.write(tarHeader(n, if (t == '0') d.size.toLong() else 0, t, if (t == '2' || t == '1') String(d) else ""))
            if (t == '0') { bos.write(d); bos.write(ByteArray((512 - d.size % 512) % 512)) }
        }
        bos.write(ByteArray(1024))
        return bos.toByteArray()
    }

    private fun gz(data: ByteArray): ByteArray = ByteArrayOutputStream().also { b -> GZIPOutputStream(b).use { it.write(data) } }.toByteArray()

    @Test fun extractsTarAndTarGzAndSkipsLinks() {
        val tar = tarOf(Triple("dir/", ByteArray(0), '5'), Triple("dir/a.txt", "aaa".toByteArray(), '0'), Triple("evil-link", "/etc/passwd".toByteArray(), '2'),
            Triple("hard", "dir/a.txt".toByteArray(), '1'), Triple("b.bin", ByteArray(1300) { 3 }, '0'))
        for ((name, bytes) in listOf("t.tar" to tar, "t.tar.gz" to gz(tar), "t2.tgz" to gz(tar))) {
            val out = File(dir, "o-$name")
            val r = plain().extract(file(name, bytes), out)
            assertEquals(name, ExtractResult.Status.OK, r.status)
            assertEquals("aaa", File(out, "dir/a.txt").readText())
            assertEquals(1300, File(out, "b.bin").length())
            assertFalse(File(out, "evil-link").exists())
            assertFalse(File(out, "hard").exists())
            assertEquals(2, r.warnings.size)
        }
    }

    @Test fun tarTraversalAndBadChecksumAreRefused() {
        assertEquals(ExtractResult.Status.UNSAFE, plain().extract(file("e.tar", tarOf(Triple("../../x", "1".toByteArray(), '0'))), File(dir, "o")).status)
        val bad = tarOf(Triple("a", "1".toByteArray(), '0')); bad[0] = 'b'.code.toByte()
        assertEquals(ExtractResult.Status.CORRUPT, plain().extract(file("c.tar", bad), File(dir, "o")).status)
    }

    @Test fun tarLongNamesGnuAndPax() {
        val long = "d/" + "n".repeat(150) + ".txt"
        val bos = ByteArrayOutputStream()
        val nameData = (long + "\u0000").toByteArray()
        bos.write(tarHeader("././@LongLink", nameData.size.toLong(), 'L')); bos.write(nameData); bos.write(ByteArray((512 - nameData.size % 512) % 512))
        bos.write(tarHeader("short", 2, '0')); bos.write("hi".toByteArray()); bos.write(ByteArray(510))
        val rec = "path=pax/p.txt\n"; val pax = ("${rec.length + 3} $rec").toByteArray()
        assertEquals(pax.size, rec.length + 3)
        bos.write(tarHeader("PaxHeader", pax.size.toLong(), 'x')); bos.write(pax); bos.write(ByteArray(512 - pax.size))
        bos.write(tarHeader("ignored", 1, '0')); bos.write("z".toByteArray()); bos.write(ByteArray(511))
        bos.write(ByteArray(1024))
        val r = plain().extract(file("l.tar", bos.toByteArray()), File(dir, "o"))
        assertEquals(ExtractResult.Status.OK, r.status)
        assertEquals("hi", File(dir, "o/$long").readText())
        assertEquals("z", File(dir, "o/pax/p.txt").readText())
    }

    @Test fun gzipSingleFileAndGzipBomb() {
        val r = plain().extract(file("notes.txt.gz", gz("note".toByteArray())), File(dir, "o"))
        assertEquals(ExtractResult.Status.OK, r.status)
        assertEquals("note", File(dir, "o/notes.txt").readText())
        val bomb = plain().extract(file("bomb.gz", gz(ByteArray(40 shl 20))), File(dir, "o2"))
        assertEquals(ExtractResult.Status.UNSAFE, bomb.status)
        assertTrue(File(dir, "o2").walk().none { it.isFile })
    }

    @Test fun formatDetectionAndUnsupportedFormats() {
        assertEquals(ArchiveFormat.RAR5, ArchiveFormats.detect(byteArrayOf(0x52, 0x61, 0x72, 0x21, 0x1A, 0x07, 0x01, 0x00)))
        assertEquals(ArchiveFormat.RAR4, ArchiveFormats.detect(byteArrayOf(0x52, 0x61, 0x72, 0x21, 0x1A, 0x07, 0x00, 0x00)))
        assertEquals(ArchiveFormat.SEVEN_ZIP, ArchiveFormats.detect(byteArrayOf(0x37, 0x7A, 0xBC.toByte(), 0xAF.toByte(), 0x27, 0x1C)))
        assertEquals(ArchiveFormat.ZIP, ArchiveFormats.detect(zipOf("a" to byteArrayOf(1)), "renamed.jpg"))
        assertEquals(ArchiveFormat.UNKNOWN, ArchiveFormats.detect("hello".toByteArray(), "x.zip"))
        val r = plain().extract(file("x.rar", byteArrayOf(0x52, 0x61, 0x72, 0x21, 0x1A, 0x07, 0x01, 0x00, 1, 2, 3)), File(dir, "o"))
        assertEquals(ExtractResult.Status.UNSUPPORTED_FORMAT, r.status)
        assertEquals(ExtractResult.Status.UNSUPPORTED_FORMAT, plain().extract(file("fake.zip", "MZ this is not a zip".toByteArray()), File(dir, "o")).status)
    }

    @Test fun zipDirectoryOverRandomReadForRemotePreview() {
        val bytes = zipOf("one.txt" to "1".repeat(1000).toByteArray(), "two.txt" to "2222".toByteArray())
        val reads = ArrayList<Pair<Long, Int>>()
        val src = object : RandomRead {
            override val size = bytes.size.toLong()
            override fun read(position: Long, length: Int): ByteArray { reads += position to length; return bytes.copyOfRange(position.toInt(), position.toInt() + length) }
        }
        val list = ZipDirectory.read(src)
        assertEquals(listOf("one.txt", "two.txt"), list.map { it.name })
        assertEquals(1000L, list[0].size)
        reads.clear()
        // partial ZIP download (B-0109): only the bytes of the chosen entry are read
        assertEquals("2222", ZipEntryReader.open(src, list[1], null).readBytes().toString(Charsets.UTF_8))
        assertTrue(reads.all { it.first >= list[1].localHeaderOffset })
        assertTrue(list[1].localHeaderOffset in ZipDirectory.entryRange(list[1]))
    }

    @Test fun cancelStopsAndCleansUp() {
        val z = file("c.zip", zipOf("a" to ByteArray(300_000) { it.toByte() }, "b" to ByteArray(300_000) { it.toByte() }))
        val r = plain().extract(z, File(dir, "o")) { _, done, _ -> done < 100_000 }
        assertEquals(ExtractResult.Status.CANCELLED, r.status)
        assertTrue(File(dir, "o").walk().none { it.isFile })
        assertTrue(z.exists())
    }

    @Test fun multipartGrouping() {
        val sets = MultipartSets.group(listOf("Show.part1.rar", "Show.part3.rar", "show.part2.rar", "old.rar", "old.r00", "old.r01", "disc.zip.001", "disc.zip.002",
            "vid.mkv.001", "vid.mkv.003", "s.z01", "s.z02", "s.zip", "Show.part1.rev", "readme.txt"))
        val by = sets.associateBy { it.base.lowercase() + ":" + it.kind }
        val show = by["show:RAR_PART"]!!
        assertTrue(show.complete); assertEquals(3, show.parts.size); assertEquals(listOf("Show.part1.rev"), show.recoveryVolumes)
        assertEquals(listOf("old.rar", "old.r00", "old.r01"), by["old:RAR_OLD"]!!.parts)
        assertTrue(by["disc.zip:ZIP_NUMBERED"]!!.complete)
        assertEquals(listOf(2), by["vid.mkv:NUMBERED"]!!.missing)
        assertEquals(listOf("s.z01", "s.z02", "s.zip"), by["s:ZIP_SPLIT"]!!.parts)
        assertTrue(by["s:ZIP_SPLIT"]!!.complete)
        assertFalse(MultipartSets.group(listOf("q.z01", "q.z02")).single().complete)
        assertNull(MultipartSets.partOf("report.2024"))
        assertNull(MultipartSets.partOf("a.000"))
        assertEquals(mapOf("show.part2.rar" to "Show.part2.rar"), MultipartSets.correctNames(listOf("Show.part1.rar", "Show.part3.rar", "show.part2.rar")))
    }

    @Test fun autoExtractPlans() {
        val P = AutoExtractPlanner
        assertEquals(AutoExtractPlanner.Plan.Nothing, P.plan("a.zip", listOf("a.zip"), enabled = false))
        assertEquals(AutoExtractPlanner.Plan.Extract("a.zip", listOf("a.zip")), P.plan("a.zip", listOf("a.zip")))
        assertEquals(AutoExtractPlanner.Plan.WaitForParts(listOf(2)), P.plan("v.mkv.003", listOf("v.mkv.001", "v.mkv.003")))
        assertEquals(AutoExtractPlanner.Plan.Join(listOf("v.mkv.001", "v.mkv.002"), "v.mkv"), P.plan("v.mkv.002", listOf("v.mkv.001", "v.mkv.002")))
        assertEquals(AutoExtractPlanner.Plan.Unsupported("RAR"), P.plan("x.part2.rar", listOf("x.part1.rar", "x.part2.rar")))
        assertEquals(AutoExtractPlanner.Plan.WaitForParts(listOf(1)), P.plan("x.part2.rar", listOf("x.part2.rar")))
        assertEquals(AutoExtractPlanner.Plan.Nothing, P.plan("x.part1.rev", listOf("x.part1.rar")))
        assertEquals(AutoExtractPlanner.Plan.Unsupported("7z"), P.plan("x.7z", listOf("x.7z")))
        assertEquals(AutoExtractPlanner.Plan.Nothing, P.plan("movie.mkv", listOf("movie.mkv")))
    }

    @Test fun joinSplitFilesThenExtract() {
        val zip = zipOf("joined.txt" to ByteArray(5000) { (it % 13).toByte() })
        val cut = zip.size / 3
        file("j.zip.001", zip.copyOfRange(0, cut)); file("j.zip.002", zip.copyOfRange(cut, 2 * cut)); file("j.zip.003", zip.copyOfRange(2 * cut, zip.size))
        val parts = SplitJoiner.partsFor(dir, "j.zip.002")!!
        assertEquals(3, parts.size)
        assertEquals(zip.size.toLong(), SplitJoiner.join(parts, File(dir, "j.zip")))
        assertEquals(ExtractResult.Status.OK, plain().extract(File(dir, "j.zip"), File(dir, "o")).status)
        assertEquals(5000, File(dir, "o/joined.txt").length())
        File(dir, "j.zip.002").delete()
        assertNull(SplitJoiner.partsFor(dir, "j.zip.001"))
        try { SplitJoiner.join(parts.take(1), File(dir, "j.zip")); fail("must not overwrite") } catch (_: java.io.IOException) { }
    }

    @Test fun sfvAndSidecarChecksums() {
        val a = file("a.bin", "hello".toByteArray()); file("b.bin", "world".toByteArray())
        val sfv = "; generated\na.bin 3610a686\nb.bin 00000000\nmissing.bin 12345678\n../outside 11111111\n"
        val res = ChecksumFiles.verify(ChecksumFiles.parseSfv(sfv), dir)
        assertEquals(listOf(ChecksumOutcome.Status.OK, ChecksumOutcome.Status.MISMATCH, ChecksumOutcome.Status.MISSING, ChecksumOutcome.Status.MISSING), res.map { it.status })
        val sha = FileHashes.digest(a, "SHA-256")!!
        assertEquals("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824", sha)
        val lines = ChecksumFiles.parseDigests("$sha  a.bin\nSHA256 (a.bin) = $sha\nMD5 (a.bin) = 5d41402abc4b2a76b9719d911017c592\n# c\n$sha\nnot a hash line", "a.bin")
        assertEquals(4, lines.size)
        assertTrue(ChecksumFiles.verify(lines, dir).all { it.status == ChecksumOutcome.Status.OK })
        assertEquals("a.bin.sha512", ChecksumFiles.sidecarNames("a.bin").first())
        assertEquals("RETRY_DOWNLOAD", ChecksumFiles.afterMismatch(0)); assertEquals("KEEP_MARKED_BAD", ChecksumFiles.afterMismatch(2))
    }

    @Test fun duplicateDetectionByContent() {
        val a = file("a", ByteArray(200_000) { 1 }); val b = file("d/b", ByteArray(200_000) { 1 })
        val c = file("c", ByteArray(200_000) { 1 }.also { it[150_000] = 2 }); val d = file("d2", ByteArray(10) { 1 })
        val idx = ContentHashIndex().apply { add(a); add(c); add(d) }
        assertEquals(a, idx.findDuplicate(b))
        assertNull(idx.findDuplicate(file("e", ByteArray(200_000) { 9 })))
        assertNull(idx.findDuplicate(a))
        idx.add(b)
        assertEquals(listOf(setOf(a, b)), idx.duplicateGroups().map { it.toSet() })
    }

    @Test fun createZipOnlyFromInsideBaseDir() {
        val a = file("src/a.txt", "a".toByteArray()); val b = file("src/s/b.txt", "b".toByteArray()); val outside = file("secret.txt", "s".toByteArray())
        val target = File(dir, "made.zip")
        assertEquals(2, ArchiveCreator.zip(listOf(a, b, outside), File(dir, "src"), target))
        FileRandomRead(target).use { assertEquals(listOf("a.txt", "s/b.txt"), ZipDirectory.read(it).map { e -> e.name }) }
    }

    @Test fun extractionQueueRunsJobsInOrderWithStates() {
        val q = ExtractionQueue()
        val j1 = q.enqueue(file("q1.zip", zipOf("a" to ByteArray(100_000))), File(dir, "o"))
        val j2 = q.enqueue(file("q2.zip", zipOf("../bad" to ByteArray(1))), File(dir, "o"))
        val j3 = q.enqueue(file("q3.zip", zipOf("c" to ByteArray(1))), File(dir, "o"))
        q.cancel(j3.id)
        val seen = ArrayList<String>()
        q.listener = { seen += "${it.id}:${it.state}" }
        q.runAll()
        assertEquals(ExtractionQueue.State.DONE, j1.state); assertEquals(100, j1.percent)
        assertEquals(ExtractionQueue.State.FAILED, j2.state); assertEquals(ExtractResult.Status.UNSAFE, j2.result!!.status)
        assertEquals(ExtractionQueue.State.CANCELLED, j3.state)
        assertTrue(seen.indexOf("1:DONE") < seen.indexOf("2:RUNNING"))
        q.clearFinished(); assertTrue(q.jobs().isEmpty())
    }

    @Test fun passwordListOrderAndRedaction() {
        val p = PasswordList(listOf("a", "b", "c"))
        p.markWorked("c"); p.add("")
        assertEquals(listOf("c", "a", "b"), p.candidates())
        assertFalse(p.toString().contains("a,"))
        assertEquals("PasswordList(3 entries)", p.toString())
    }
}
