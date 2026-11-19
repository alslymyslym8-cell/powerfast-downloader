package com.powerfast.discovery

import com.powerfast.discovery.Fixtures.Entry
import com.powerfast.discovery.Fixtures.ascii
import com.powerfast.discovery.Fixtures.bytes
import com.powerfast.discovery.Fixtures.hex
import com.powerfast.discovery.Fixtures.identify
import com.powerfast.discovery.Fixtures.utf8
import com.powerfast.discovery.Fixtures.zip
import com.powerfast.discovery.Fixtures.zipOf
import com.powerfast.discovery.detect.ZipInspector
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class StructuralDetectionTest {

    private fun expect(format: String, b: ByteArray, url: String? = null, verdict: Verdict = Verdict.IDENTIFIED) {
        val id = identify(b, url)
        assertEquals(format, id.formatId, "candidates: ${id.candidates.take(4).map { it.formatId to it.confidence }}")
        assertEquals(verdict, id.verdict, format)
    }

    // ---------------------------------------------------------------- ZIP packages
    @Test fun docx() = expect("docx", zipOf("[Content_Types].xml", "_rels/.rels", "word/document.xml"))
    @Test fun xlsx() = expect("xlsx", zipOf("[Content_Types].xml", "_rels/.rels", "xl/workbook.xml"))
    @Test fun pptx() = expect("pptx", zipOf("[Content_Types].xml", "_rels/.rels", "ppt/presentation.xml"))
    @Test fun threeMf() = expect("3mf", zipOf("[Content_Types].xml", "_rels/.rels", "3D/3dmodel.model"))
    @Test fun vsix() = expect("vsix", zipOf("[Content_Types].xml", "extension.vsixmanifest"))
    @Test fun xps() = expect("xps", zipOf("[Content_Types].xml", "FixedDocSeq.fdseq", "Documents/1/FixedDoc.fdoc"))
    @Test fun genericOpc() = expect("ooxml", zipOf("[Content_Types].xml", "_rels/.rels"))

    private fun odf(mime: String, vararg more: String) = zip(Entry("mimetype", ascii(mime), stored = true), *more.map { Entry(it, utf8("<x/>")) }.toTypedArray())

    @Test fun odt() = expect("odt", odf("application/vnd.oasis.opendocument.text", "content.xml", "META-INF/manifest.xml"))
    @Test fun ods() = expect("ods", odf("application/vnd.oasis.opendocument.spreadsheet", "content.xml"))
    @Test fun odp() = expect("odp", odf("application/vnd.oasis.opendocument.presentation", "content.xml"))
    @Test fun odg() = expect("odg", odf("application/vnd.oasis.opendocument.graphics", "content.xml"))
    @Test fun odfOther() = expect("odf", odf("application/vnd.oasis.opendocument.formula", "content.xml"))
    @Test fun epub() = expect("epub", odf("application/epub+zip", "META-INF/container.xml", "OEBPS/content.opf"))
    @Test fun openRaster() = expect("ora", odf("image/openraster", "stack.xml"))
    @Test fun krita() = expect("kra", odf("application/x-krita", "maindoc.xml"))

    @Test fun apk() = expect("apk", zipOf("AndroidManifest.xml", "classes.dex", "resources.arsc", "META-INF/MANIFEST.MF"))
    @Test fun apkManifestOnly() = expect("apk", zipOf("AndroidManifest.xml", "res/a.xml"))
    @Test fun aab() = expect("aab", zipOf("BundleConfig.pb", "base/manifest/AndroidManifest.xml", "base/dex/classes.dex"))
    @Test fun apks() = expect("apks", zipOf("toc.pb", "splits/base-master.apk", "splits/base-arm64_v8a.apk"))
    @Test fun xapk() = expect("xapk", zipOf("manifest.json", "com.example.app.apk", "icon.png"))
    @Test fun apkm() = expect("apkm", zipOf("info.json", "base.apk", "split_config.arm64_v8a.apk"))
    @Test fun ipa() = expect("ipa", zipOf("Payload/Example.app/Info.plist", "Payload/Example.app/Example"))
    @Test fun msix() = expect("msix", zipOf("AppxManifest.xml", "AppxBlockMap.xml", "[Content_Types].xml"))
    @Test fun msixBundle() = expect("msixbundle", zipOf("AppxMetadata/AppxBundleManifest.xml", "x64.msix"))
    @Test fun jar() = expect("jar", zipOf("META-INF/MANIFEST.MF", "com/example/Main.class"))
    @Test fun war() = expect("war", zipOf("META-INF/MANIFEST.MF", "WEB-INF/web.xml", "index.jsp"))
    @Test fun ear() = expect("ear", zipOf("META-INF/MANIFEST.MF", "META-INF/application.xml", "app.war"))
    @Test fun cbz() = expect("cbz", zipOf("001.jpg", "002.jpg", "003.png", "ComicInfo.xml"), verdict = Verdict.PROBABLE)
    @Test fun npz() = expect("npz", zipOf("a.npy", "b.npy"))
    @Test fun kmz() = expect("kmz", zipOf("doc.kml", "files/icon.png"))
    @Test fun usdz() = expect("usdz", zip(Entry("scene.usdc", ascii("PXR-USDC"), stored = true), Entry("tex.png", ByteArray(4), stored = true)))
    @Test fun scorm() = expect("scorm", zipOf("imsmanifest.xml", "adlcp_rootv1p2.xsd", "index.html"))
    @Test fun imsPackage() = expect("ims-package", zipOf("imsmanifest.xml", "res/page.html"))
    @Test fun imsccByExtension() = expect("imscc", zipOf("imsmanifest.xml", "res/page.html"), url = "https://lms.example.org/export/course.imscc")
    @Test fun plainZip() = expect("zip", zipOf("readme.txt", "data/a.bin"))

    @Test
    fun apkIsNotPlainZipAndNotDocx() {
        val apk = zipOf("AndroidManifest.xml", "classes.dex")
        val id = identify(apk, url = "https://example.org/app.zip")
        assertEquals("apk", id.formatId)
        assertTrue(id.conflicts.isEmpty(), "zip extension is an ancestor of apk: ${id.conflicts}")
        val asDocx = identify(apk, url = "https://example.org/report.docx")
        assertEquals("apk", asDocx.formatId)
        assertTrue(asDocx.conflicts.any { it.type == ConflictType.EXTENSION_MISMATCH }, asDocx.conflicts.toString())
    }

    @Test
    fun apkBehindJarRulesWins() {
        // APKs carry META-INF/MANIFEST.MF too; the Android markers decide.
        val id = identify(zipOf("META-INF/MANIFEST.MF", "META-INF/CERT.RSA", "AndroidManifest.xml", "classes.dex"))
        assertEquals("apk", id.formatId)
        assertTrue(id.candidates.none { it.formatId == "jar" && it.confidence > 0.5 })
    }

    @Test
    fun centralDirectoryFromTailWhenHeadIsShort() {
        val z = zip(Entry("[Content_Types].xml", ByteArray(6000) { 'a'.code.toByte() }), Entry("word/document.xml", utf8("<w/>")))
        val head = z.copyOf(4096) // only the first (large, deflated) entry header is visible
        val headOnly = Fixtures.identifier.identify(ResourceEvidence(headBytes = head, totalSize = z.size.toLong()))
        assertEquals("ooxml", headOnly.formatId, "head alone shows only [Content_Types].xml")
        val tail = z.copyOfRange(maxOf(0, z.size - ResourceEvidence.DEFAULT_TAIL_BYTES), z.size)
        val withTail = Fixtures.identifier.identify(ResourceEvidence(headBytes = head, tailBytes = tail, totalSize = z.size.toLong()))
        assertEquals("docx", withTail.formatId)
        assertTrue(withTail.best!!.evidence.any { it.detail.contains("central directory") })
    }

    @Test
    fun callerSuppliedEntryList() {
        val id = Fixtures.identifier.identify(ResourceEvidence(headBytes = hex("504B0304"), zipEntries = listOf("AndroidManifest.xml", "classes.dex")))
        assertEquals("apk", id.formatId)
        val noBytes = Fixtures.identifier.identify(ResourceEvidence(zipEntries = listOf("BundleConfig.pb", "base/manifest/AndroidManifest.xml")))
        assertEquals("aab", noBytes.formatId)
    }

    @Test
    fun zipInspectorReadsNamesFlagsAndMimetype() {
        val z = odf("application/epub+zip", "META-INF/container.xml")
        val l = ZipInspector.inspect(z, z)
        assertNotNull(l)
        assertTrue(l!!.complete)
        assertEquals(listOf("mimetype", "META-INF/container.xml"), l.names)
        val local = ZipInspector.inspect(z, null)!!
        assertEquals("application/epub+zip", local.mimetype)
        assertFalse(local.complete)
        assertFalse(l.anyEncrypted)
        assertEquals(null, ZipInspector.inspect(hex("00112233"), null))
    }

    @Test
    fun zipNamesWithUtf8Flag() {
        val z = zipOf("مستند/ملف.txt", "日本.txt")
        val l = ZipInspector.inspect(z, z)!!
        assertEquals(listOf("مستند/ملف.txt", "日本.txt"), l.names)
    }

    @Test
    fun corruptCentralDirectoryIsReportedNotTrusted() {
        val z = zip(Entry("a.txt", utf8("A"), stored = true), Entry("b.txt", utf8("B"), stored = true))
        val broken = z.copyOf()
        val eocd = (broken.size - 22 downTo 0).first { broken[it] == 0x50.toByte() && broken[it + 1] == 0x4B.toByte() && broken[it + 2] == 5.toByte() && broken[it + 3] == 6.toByte() }
        val cdStart = (com.powerfast.discovery.util.Bytes.u32le(broken, eocd + 16)!!).toInt()
        broken[cdStart] = 0 // destroy the first central header signature
        val l = ZipInspector.inspect(broken, broken)!!
        assertFalse(l.complete, "falls back to local headers")
        assertEquals(listOf("a.txt", "b.txt"), l.names)
    }

    // ---------------------------------------------------------------- binaries
    private fun pe(dll: Boolean, machine: Int = 0x8664, magic: Int = 0x20B): ByteArray {
        val b = bytes(512, 0 to ascii("MZ"), 0x80 to ascii("PE\u0000\u0000"))
        b[0x3C] = 0x80.toByte()
        b[0x84] = (machine and 0xFF).toByte(); b[0x85] = (machine shr 8).toByte()
        val ch = 0x0002 or (if (dll) 0x2000 else 0)
        b[0x80 + 22] = (ch and 0xFF).toByte(); b[0x80 + 23] = (ch shr 8).toByte()
        b[0x80 + 24] = (magic and 0xFF).toByte(); b[0x80 + 25] = (magic shr 8).toByte()
        return b
    }

    @Test fun peExe() {
        val id = identify(pe(false))
        assertEquals("pe", id.formatId)
        assertTrue(id.best!!.evidence.first().detail.contains("x86-64"))
        assertTrue(id.best!!.evidence.first().detail.contains("PE32+"))
    }
    @Test fun peDll() = expect("pe-dll", pe(true, 0xAA64, 0x10B))
    @Test fun msDos() {
        val b = bytes(256, 0 to ascii("MZ")); b[0x3C] = 0x40
        expect("msdos-exe", b)
    }
    @Test fun peHeaderBeyondInspectedBytes() {
        val b = bytes(128, 0 to ascii("MZ")); b[0x3C] = 0x00; b[0x3D] = 0x10 // e_lfanew = 4096
        val id = Fixtures.identifier.identify(ResourceEvidence(headBytes = b))
        assertTrue(id.candidates.any { it.formatId == "pe" && it.evidence.any { e -> e.detail.contains("beyond") } })
    }
    @Test fun javaClassVsFatMachO() {
        expect("java-class", hex("CAFEBABE00000041") + ByteArray(32))
        expect("macho-fat", hex("CAFEBABE00000002") + ByteArray(32))
    }
    @Test fun binaryStlBySize() {
        val n = 3
        val b = ByteArray(84 + 50 * n)
        b[80] = n.toByte()
        val id = identify(b)
        assertEquals("stl", id.formatId)
        assertEquals(Verdict.IDENTIFIED, id.verdict)
        val wrong = ByteArray(84 + 50 * n + 1).also { it[80] = n.toByte() }
        assertFalse(identify(wrong).candidates.any { it.formatId == "stl" })
    }
    @Test fun annexB() {
        assertTrue(identify(hex("0000000167640028ACD940")).candidates.any { it.formatId == "h264-es" })
        assertTrue(identify(hex("00000001400C01FFFF0160")).candidates.any { it.formatId == "h265-es" })
        assertTrue(identify(hex("0000000109F0")).candidates.any { it.formatId == "h264-es" })
        assertFalse(identify(hex("000001BA4400040004")).candidates.any { it.formatId == "h264-es" || it.formatId == "h265-es" }, "MPEG-PS is not Annex B")
    }
    @Test fun av1() = assertTrue(identify(hex("12000A0B0000002400")).candidates.any { it.formatId == "av1-obu" })

    @Test
    fun ooxmlVsZipVsApkSameBytesDifferentEntries() {
        val ids = listOf(
            zipOf("[Content_Types].xml", "word/document.xml") to "docx",
            zipOf("readme.md") to "zip",
            zipOf("AndroidManifest.xml", "classes.dex") to "apk",
            zipOf("[Content_Types].xml", "xl/workbook.xml") to "xlsx",
        ).map { (b, f) -> f to identify(b).formatId }
        for ((expected, got) in ids) assertEquals(expected, got)
    }

    @Test
    fun cramfsTarAndIsoNeedTheirOffsets() {
        val tar = bytes(1024, 0 to ascii("file.txt"), 257 to ascii("ustar\u000000"))
        expect("tar", tar)
        val iso = bytes(36 * 1024, 32769 to ascii("CD001"))
        expect("iso9660", iso)
        val short = Fixtures.identifier.identify(ResourceEvidence(headBytes = ByteArray(4096), totalSize = 1_000_000))
        assertTrue(short.needsMoreBytes.any { it.startsWith("iso9660-1") }, "ISO rule must report it needs more bytes")
    }
}
