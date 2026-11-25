package com.powerfast.discovery

import com.powerfast.discovery.detect.BinaryStructureDetector
import com.powerfast.discovery.detect.TextSniffer
import com.powerfast.discovery.detect.ZipPackageDetector
import com.powerfast.discovery.registry.Csv
import com.powerfast.discovery.registry.RegistryFormatException
import com.powerfast.discovery.registry.Registries
import com.powerfast.discovery.registry.SignatureRule
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RegistryConsistencyTest {
    private val reg = Fixtures.registries

    @Test
    fun registriesLoadWithVersions() {
        for (n in Registries.NAMES) {
            val info = reg.info[n]
            assertNotNull(info, n)
            assertEquals(n, info!!.name)
            assertTrue(info.version >= 1, n)
            // Schema 2: signatures.csv carries verified / evidence_class / source, formats.csv detection_basis / evidence_class,
            // extensions.csv source (review D105 H-1).
            assertEquals(if (n in setOf("signatures", "formats", "extensions")) 2 else 1, info.schema, n)
            assertTrue(Regex("\\d{4}-\\d{2}-\\d{2}").matches(info.updated) && info.updated >= "2026-11-19", "$n updated=${info.updated}")
        }
    }

    @Test
    fun sizesMeetTheBrief() {
        assertTrue(reg.signatures.size >= 250, "signatures: ${reg.signatures.size}")
        assertTrue(reg.formats.size >= 300, "formats: ${reg.formats.size}")
        assertTrue(reg.extensions.size >= 400, "extensions: ${reg.extensions.size}")
        assertTrue(reg.mimeTypes.size >= 300, "mime types: ${reg.mimeTypes.size}")
        assertTrue(reg.protocols.size >= 30, "protocols: ${reg.protocols.size}")
        assertTrue(reg.drmSystems.size >= 7)
        assertTrue(reg.encryptionSchemes.size >= 10)
        assertTrue(reg.containers.size >= 15)
        assertTrue(reg.manifests.size >= 12)
    }

    @Test
    fun directiveSectionsAreCovered() {
        // One or more representative ids per Directive §3.1–3.18 list.
        val required = mapOf(
            "3.1 video" to listOf("mp4", "mkv", "webm", "avi", "mov", "wmv", "flv", "mpeg-ps", "mpeg-ts", "m2ts", "3gp", "3g2", "ogv", "mxf", "gxf", "dv", "nsv", "wtv", "dvr-ms", "y4m", "ivf"),
            "3.2 audio" to listOf("mp3", "m4a", "aac", "flac", "wav", "wma", "ogg", "opus", "ac3", "eac3", "dts", "dtshd", "aiff", "ape", "wavpack", "tta", "tak", "amr", "au", "caf", "midi", "realaudio", "voc", "musepack", "speex", "dsf", "dff"),
            "3.5 manifests" to listOf("m3u", "hls", "dash-mpd", "smooth-server-manifest", "smooth-client-manifest", "asx", "pls", "xspf", "smil", "ram", "qtl", "hds-f4m"),
            "3.6 segments" to listOf("mpeg-dash-segment", "h264-es", "h265-es", "h266-es", "av1-obu", "ivf"),
            "3.7 subtitles" to listOf("srt", "webvtt", "ass", "ssa", "ttml", "scc", "ebu-stl", "microdvd", "vobsub-idx", "sbv", "lrc", "sami"),
            "3.8 images" to listOf("jpeg", "png", "gif", "webp", "avif", "svg", "bmp", "tiff", "heic", "heif", "ico", "icns", "psd", "psb", "tga", "dds", "exr", "radiance-hdr", "jp2", "jxl", "raw-generic"),
            "3.9 raw" to listOf("cr2", "cr3", "nef", "arw", "dng", "raf", "orf", "rw2", "pef", "hasselblad-raw", "iiq", "kdc", "mos"),
            "3.10 documents" to listOf("pdf", "doc", "docx", "rtf", "odt", "xls", "xlsx", "ods", "csv", "tsv", "ppt", "pptx", "odp", "text", "markdown", "html", "xml", "json", "yaml"),
            "3.11 ebooks" to listOf("epub", "mobi", "azw", "kfx", "djvu", "fb2", "fb3", "lit", "lrf", "palmdb", "cbz", "cbr", "cbt", "cb7", "acv"),
            "3.12 archives" to listOf("zip", "rar", "7z", "tar", "gzip", "bzip2", "xz", "zstd", "compress", "lzip", "lzma", "lzop", "lz4", "cab", "arj", "ace", "arc", "cpio", "ar", "iso9660", "udf", "chm"),
            "3.13 installers" to listOf("apk", "aab", "apks", "xapk", "apkm", "ipa", "pkg-xar", "dmg", "pe", "msi", "msix", "msixbundle", "deb", "rpm", "appimage", "flatpak", "snap", "jar", "war", "ear"),
            "3.14 disk images" to listOf("iso9660", "img-raw", "bin-cue", "cue", "nrg", "mdf", "vhd", "vhdx", "vmdk", "qcow", "qcow2", "vdi", "ova", "ovf"),
            "3.15 3d" to listOf("stl", "obj", "fbx", "glb", "gltf", "blend", "3mf", "step", "iges", "ifc", "dwg", "dxf", "collada", "usd", "usdz", "ply", "amf", "skp", "3ds", "max", "maya-ascii", "maya-binary"),
            "3.16 scientific" to listOf("hdf5", "netcdf", "fits", "dicom", "nifti", "nrrd", "npy", "npz", "parquet", "feather", "arrow", "mat-v5", "spss-sav", "sas7bdat", "rds"),
            "3.17 game" to listOf("quake-pak", "godot-pck", "vpk", "wad", "bsa", "ba2", "uasset", "unreal-pak", "big", "game-dat", "unity-bundle"),
            "3.18 specialized" to listOf("sqlite", "ttf", "otf", "woff2", "scorm", "imscc", "kml", "shapefile", "geopackage", "uimage", "dicom", "warc", "ini", "backup-generic"),
        )
        for ((section, ids) in required) for (id in ids) assertNotNull(reg.format(id), "$section: missing format '$id'")
    }

    @Test
    fun everyFormatIsHonestAboutSupport() {
        for (f in reg.formats.values) {
            // Nothing format-specific is acquired, processed or validated by this module yet. A format is
            // Detection Only when a sourced basis backs its detection and Unsupported when none does.
            val detect = f.capabilities.getValue(Capability.DETECT)
            assertTrue(detect == SupportStatus.PARTIALLY_SUPPORTED || detect == SupportStatus.UNSUPPORTED, "${f.id} detection $detect")
            assertEquals(if (detect.isWorking) SupportStatus.DETECTION_ONLY else SupportStatus.UNSUPPORTED, f.supportStatus, f.id)
            for (c in listOf(Capability.DOWNLOAD, Capability.RESUME, Capability.PROCESS, Capability.VALIDATE, Capability.PLAY, Capability.EXPORT)) {
                assertEquals(SupportStatus.UNSUPPORTED, f.capabilities[c], "${f.id} $c")
            }
            assertFalse(f.capabilities.values.any { it == SupportStatus.FULLY_SUPPORTED }, "${f.id} claims Fully Supported")
            assertTrue(f.testEvidence.isNotEmpty(), f.id)
            assertTrue(Regex("\\d{4}-\\d{2}-\\d{2}").matches(f.lastVerified) && f.lastVerified >= "2026-11-19", "${f.id} last_verified=${f.lastVerified}")
            assertTrue(f.priority in setOf("P1", "P2", "P3"), f.id)
        }
    }

    @Test
    fun detectionMethodsMatchTheDetectorsInCode() {
        val sigFormats = reg.signatures.map { it.formatId }.toSet()
        val structural = ZipPackageDetector().producedFormatIds + BinaryStructureDetector().producedFormatIds
        val text = TextSniffer().producedFormatIds
        for (f in reg.formats.values) {
            assertEquals(f.id in sigFormats, "magic-bytes" in f.detectionMethods, "${f.id} magic-bytes")
            assertEquals(f.id in structural, "structural" in f.detectionMethods, "${f.id} structural")
            assertEquals(f.id in text, "text-sniff" in f.detectionMethods, "${f.id} text-sniff")
            if (!f.contentDetectable) assertTrue(f.knownLimitations.contains("No content signature"), f.id)
            // A passed test status needs a sourced basis; a matcher test of an unverified rule is not evidence.
            if (f.detectionBasis.isEmpty()) assertTrue(f.testStatus.startsWith("Not evidenced"), "${f.id}: ${f.testStatus}")
            else assertEquals(if (f.contentDetectable) "Passed (synthetic fixtures)" else "Passed (extension/MIME lookup only)", f.testStatus, f.id)
        }
        for (id in structural + text + sigFormats) assertNotNull(reg.format(id), "detector emits unknown format '$id'")
    }

    @Test
    fun formatDetectionStatusFollowsItsSourcedBasis() {
        val verifiedSig = reg.signatures.filter { it.verified }.map { it.formatId }.toSet()
        val anySig = reg.signatures.map { it.formatId }.toSet()
        val structural = ZipPackageDetector().producedFormatIds + BinaryStructureDetector().producedFormatIds
        val text = TextSniffer().producedFormatIds
        var lowered = 0
        for (f in reg.formats.values) {
            val expected = ArrayList<String>()
            if (f.id in verifiedSig) expected += "signature"
            if (f.id in structural) expected += "structural"
            if (f.id in text) expected += "text-sniff"
            if (!f.contentDetectable) {
                val sources = f.extensions.flatMap { (reg.extensionSources[it] ?: "none").split('+') }.filter { it != "none" }.toSortedSet()
                expected += sources.map { "extension:$it" }
            }
            assertEquals(expected, f.detectionBasis, "${f.id} detection_basis")
            assertEquals(if (expected.isEmpty()) "F" else "C", f.evidenceClass, f.id)
            // D-107 (2): JVM tests cap detection at Partially Supported; without a sourced basis it is Unsupported.
            assertEquals(if (expected.isEmpty()) SupportStatus.UNSUPPORTED else SupportStatus.PARTIALLY_SUPPORTED, f.capabilities[Capability.DETECT], f.id)
            if (expected.isEmpty()) {
                lowered++
                assertTrue(f.knownLimitations.contains("detection status lowered"), f.id)
                if (f.id in anySig) assertTrue(f.knownLimitations.contains("evidence class F"), f.id)
            }
        }
        assertTrue(lowered in 1..60, "formats without a sourced detection basis: $lowered")
        for ((e, src) in reg.extensionSources) assertTrue(src in setOf("tika", "mime-db", "tika+mime-db", "none"), ".$e source '$src'")
        assertEquals(reg.extensions.keys, reg.extensionSources.keys)
        // A format whose only rule is unverified is not claimed; one with a sourced rule is.
        assertEquals(SupportStatus.UNSUPPORTED, reg.requireFormat("dts").supportStatus)
        assertEquals(SupportStatus.DETECTION_ONLY, reg.requireFormat("gzip").supportStatus)
        assertEquals(listOf("signature"), reg.requireFormat("png").detectionBasis)
        // The loader refuses a detection claim without a basis.
        val base = Registries.NAMES.associateWith { n ->
            Registries::class.java.getResourceAsStream("${Registries.RESOURCE_DIR}$n.csv")!!.use { String(it.readBytes()) }
        }
        val dts = base.getValue("formats").lines().first { it.startsWith("dts,") }
        val claimed = base.toMutableMap()
        claimed["formats"] = base.getValue("formats").replace(dts, dts.replace("Unsupported,Unsupported,Unsupported,Unsupported,Unsupported,Unsupported,Unsupported", "Detection Only,Partially Supported,Unsupported,Unsupported,Unsupported,Unsupported,Unsupported"))
        assertTrue(claimed["formats"] != base["formats"])
        assertThrows(RegistryFormatException::class.java) { Registries.load { claimed[it] } }
    }

    @Test
    fun nothingClaimsFullySupportedWithoutADeviceRun() {
        // Decision D-107 (2): 'Fully Supported' needs functional tests on an emulator or a device. None exist yet.
        for (f in reg.formats.values) {
            assertFalse(f.supportStatus == SupportStatus.FULLY_SUPPORTED, f.id)
            assertFalse(f.capabilities.values.any { it == SupportStatus.FULLY_SUPPORTED }, f.id)
        }
        for (p in reg.protocols) for (s in listOf(p.detectionSupport, p.downloadSupport, p.resumeSupport, p.supportStatus)) assertFalse(s == SupportStatus.FULLY_SUPPORTED, p.id)
        for (m in reg.manifests) assertFalse(m.analysisSupport == SupportStatus.FULLY_SUPPORTED, m.id)
        for (d in reg.drmSystems) for (s in listOf(d.detectionSupport, d.supportStatus)) assertFalse(s == SupportStatus.FULLY_SUPPORTED, d.id)
        for (e in reg.encryptionSchemes) for (s in listOf(e.detectionSupport, e.decryptionSupport)) assertFalse(s == SupportStatus.FULLY_SUPPORTED, e.id)
        for (a in com.powerfast.discovery.adapter.BuiltInAdapters.all()) {
            assertFalse(a.descriptor.capabilities.values.any { it == SupportStatus.FULLY_SUPPORTED }, a.descriptor.id)
        }
        // No status cell of a shipped registry file carries the label.
        for (n in Registries.NAMES) {
            val text = Registries::class.java.getResourceAsStream("${Registries.RESOURCE_DIR}$n.csv")!!.use { String(it.readBytes()) }
            val table = Csv.parse(n, text)
            for (row in table.rows) for ((col, v) in row) assertFalse(v.trim() == "Fully Supported", "$n.csv ${row.values.first()} $col")
        }
    }

    @Test
    fun protocolDetectionClaimsAreBackedByATest() {
        // The schemes that a test of this module names (UrlResolverTest, the list in protocolRegistryCoversTheBriefAndStaysHonest,
        // pipeline tests). Keep in step with TESTED_SCHEMES in tools/registry-gen/gen.py.
        val tested = setOf("http", "https", "ftp", "ftps", "sftp", "smb", "dav", "davs", "magnet", "ed2k", "ipfs", "ipns", "rtmp", "rtmps", "rtsp", "srt",
            "data", "blob", "rist", "mms", "news", "file", "content", "udp")
        val nonScheme = setOf("bittorrent", "metalink") // .torrent signature rules and the Metalink text sniff have their own tests
        for (p in reg.protocols) {
            val backed = p.schemes.any { it in tested } || p.id in nonScheme
            if (p.detectionSupport.isWorking) assertTrue(backed, "${p.id} claims detection but no test names a scheme of ${p.schemes}")
            if (!backed) {
                assertEquals(SupportStatus.UNSUPPORTED, p.detectionSupport, p.id)
                assertFalse(p.supportStatus.isWorking || p.supportStatus == SupportStatus.DETECTION_ONLY || p.supportStatus == SupportStatus.ANALYSIS_ONLY, "${p.id} status ${p.supportStatus}")
            }
        }
        for (id in listOf("scp", "nfs", "rsync", "tftp", "afp", "gopher", "s3", "gs")) assertEquals(SupportStatus.UNSUPPORTED, reg.protocol(id)!!.detectionSupport, id)
        for (s in tested) assertTrue(reg.protocolForScheme(s)!!.detectionSupport == SupportStatus.PARTIALLY_SUPPORTED, s)
        // Encryption signalling: detection is claimed only where ProtectionTest or ManifestInspectionTest exercises the signal.
        for (id in listOf("cens", "cbc1", "zip-aes")) assertEquals(SupportStatus.UNSUPPORTED, reg.encryptionScheme(id)!!.detectionSupport, id)
        for (id in listOf("aes-128-hls", "sample-aes-hls", "sample-aes-ctr-hls", "cenc", "cbcs", "zip-traditional", "luks", "pdf-standard")) {
            assertEquals(SupportStatus.PARTIALLY_SUPPORTED, reg.encryptionScheme(id)!!.detectionSupport, id)
        }
    }

    @Test
    fun extensionAndMimeRegistriesMirrorFormats() {
        for (f in reg.formats.values) {
            for (e in f.extensions) assertTrue(f.id in reg.formatsForExtension(e), "${f.id} .$e")
            for (m in f.mimeTypes) assertTrue(f.id in (reg.mime(m)?.formatIds ?: emptyList()), "${f.id} $m")
        }
        for ((e, ids) in reg.extensions) for (id in ids) assertTrue(e in reg.requireFormat(id).extensions, "extensions.csv .$e -> $id")
        for ((m, entry) in reg.mimeTypes) for (id in entry.formatIds) assertTrue(m in reg.requireFormat(id).mimeTypes, "mime_types.csv $m -> $id")
        assertEquals(listOf("mp4"), reg.formatsForExtension(".MP4").take(1))
        assertTrue(reg.formatsForExtension("dat").size >= 2, "dat is ambiguous")
    }

    @Test
    fun parentChainsAreAcyclicAndResolve() {
        for (f in reg.formats.values) {
            val anc = reg.ancestors(f.id)
            assertFalse(f.id in anc, "${f.id} cycles")
            assertTrue(anc.size < 6, f.id)
        }
        assertEquals(listOf("ooxml", "zip"), reg.ancestors("docx"))
        assertEquals(listOf("jar", "zip"), reg.ancestors("apk"))
        assertTrue(reg.related("docx", "zip"))
        assertTrue(reg.compatible("mov", "mp4"), "ISOBMFF brands are interchangeable readings")
        assertFalse(reg.compatible("docx", "apk"), "zip family is broad: no compatibility")
        assertFalse(reg.compatible("mp4", "html"))
    }

    @Test
    fun drmSystemIdsAreTheVerifiedDashIfValues() {
        val expected = mapOf(
            "widevine" to "edef8ba9-79d6-4ace-a3c8-27dcd51d21ed", "playready" to "9a04f079-9840-4286-ab92-e65be0885f95",
            "fairplay" to "94ce86fb-07ff-4f43-adb8-93d2fa968ca2", "clearkey-dashif" to "e2719d58-a985-b3c9-781a-b030af78d30e",
            "w3c-common-pssh" to "1077efec-c0b2-4d02-ace3-3c1e52e2fb4b", "marlin" to "5e629af5-38da-4063-8977-97ffbd9902d4",
            "primetime" to "f239e769-efa3-4850-9c16-a903c6932efb",
        )
        for ((id, uuid) in expected) {
            val d = reg.drmSystems.first { it.id == id }
            assertEquals(uuid, d.systemId, id)
            assertTrue(d.verifiedAgainst.contains("DASH-IF"), id)
            assertEquals(d, reg.drmBySystemId(uuid.uppercase()), id)
            assertEquals(d, reg.drmBySystemId("urn:uuid:$uuid"), id)
        }
        for (d in reg.drmSystems) {
            if (d.commercial) {
                assertEquals(ProtectionClass.DRM_PROTECTED, d.drmClass, d.id)
                assertEquals(SupportStatus.PROTECTED_NOT_DOWNLOADABLE, d.supportStatus, d.id)
            } else {
                assertEquals(SupportStatus.DETECTION_ONLY, d.supportStatus, d.id)
            }
        }
        assertEquals("fairplay", reg.drmByKeyFormat("com.apple.streamingkeydelivery")?.id)
        assertEquals("widevine", reg.drmByKeyFormat("urn:uuid:EDEF8BA9-79D6-4ACE-A3C8-27DCD51D21ED")?.id)
        assertEquals("playready", reg.drmByKeyFormat("com.microsoft.playready")?.id)
    }

    @Test
    fun encryptionSchemesNeverClaimDecryption() {
        for (e in reg.encryptionSchemes) assertEquals(SupportStatus.UNSUPPORTED, e.decryptionSupport, e.id)
        for (s in listOf("cenc", "cens", "cbc1", "cbcs", "aes-128-hls", "sample-aes-hls", "aes-256-generic", "aes-gcm")) assertNotNull(reg.encryptionScheme(s), s)
    }

    @Test
    fun protocolRegistryCoversTheBriefAndStaysHonest() {
        for (s in listOf("http", "https", "ftp", "ftps", "sftp", "smb", "dav", "davs", "magnet", "ed2k", "ipfs", "ipns", "rtmp", "rtmps", "rtsp", "srt", "data", "blob", "rist", "mms", "news", "file", "content")) {
            assertNotNull(reg.protocolForScheme(s), "scheme $s")
        }
        for (p in reg.protocols) {
            if (p.downloadSupport.isWorking) {
                assertEquals("core.http-segmented", p.adapterId, "${p.id} claims download without the core engine")
                assertTrue(p.knownLimitations.contains("CI run"), "${p.id} must cite evidence")
            }
        }
        assertTrue(reg.protocolForScheme("RTSP")!!.isRealTime)
        assertFalse(reg.protocolForScheme("https")!!.isRealTime)
    }

    @Test
    fun csvParserHandlesQuotingAndRejectsBadFiles() {
        val t = Csv.parse("x", "# registry=x; version=3; schema=1; updated=2026-11-19; a note\na,b\n\"1,2\",\"say \"\"hi\"\"\"\n\"multi\nline\",z\n")
        assertEquals(3, t.info.version)
        assertEquals("a note", t.info.note)
        assertEquals(2, t.rows.size)
        assertEquals("1,2", t.rows[0]["a"])
        assertEquals("say \"hi\"", t.rows[0]["b"])
        assertEquals("multi\nline", t.rows[1]["a"])
        assertThrows(RegistryFormatException::class.java) { Csv.parse("x", "a,b\n1,2\n") }
        assertThrows(RegistryFormatException::class.java) { Csv.parse("x", "# registry=y; version=1; schema=1\na\n") }
        assertThrows(RegistryFormatException::class.java) { Csv.parse("x", "# registry=x; version=1; schema=1\na,b\n1\n") }
        assertThrows(RegistryFormatException::class.java) { Csv.parse("x", "# registry=x; version=1; schema=1\na\n\"open\n") }
        assertThrows(RegistryFormatException::class.java) { Csv.parse("x", "# registry=x; version=one; schema=1\na\n") }
    }

    @Test
    fun signatureClauseSyntaxIsValidated() {
        val r = SignatureRule.parse("t", "png", "0:89504E47 & 8-16:41??43 & -4:00FF/00FF", 0.5, "")
        assertEquals(3, r.clauses.size)
        assertTrue(r.clauses[1].isSearch)
        assertTrue(r.clauses[1].wildcard[1])
        assertTrue(r.clauses[2].fromEnd)
        assertEquals(8, r.specificity)
        for (bad in listOf("0:8", "x:00", "0:ZZ", "5-2:00", "0:00/0", "-1:0000", "0:FF/0F")) {
            assertThrows(RegistryFormatException::class.java) { SignatureRule.parse("t", "png", bad, 0.5, "") }
        }
        assertThrows(RegistryFormatException::class.java) { SignatureRule.parse("t", "png", "0:00", 1.0, "") }
    }

    @Test
    fun loaderRejectsDanglingReferences() {
        val base = Registries.NAMES.associateWith { n ->
            Registries::class.java.getResourceAsStream("${Registries.RESOURCE_DIR}$n.csv")!!.use { String(it.readBytes()) }
        }
        val broken = base.toMutableMap()
        broken["signatures"] = base.getValue("signatures") + "bad-ref,no-such-format,0:00,0.50,true,C,libmagic:x:1,\n"
        assertThrows(RegistryFormatException::class.java) { Registries.load { broken[it] } }
        assertThrows(RegistryFormatException::class.java) { Registries.load { if (it == "drm_systems") null else base[it] } }
        val badStatus = base.toMutableMap()
        badStatus["formats"] = base.getValue("formats").replaceFirst("Detection Only", "Mostly Works")
        assertThrows(RegistryFormatException::class.java) { Registries.load { badStatus[it] } }
        assertEquals(reg.formats.size, Registries.load { base[it] }.formats.size)
    }

    @Test
    fun everySignatureRuleRecordsItsSource() {
        for (r in reg.signatures) {
            assertTrue(r.evidenceClass in SignatureRule.EVIDENCE_CLASSES, "${r.id}: class ${r.evidenceClass}")
            assertEquals(r.evidenceClass != "F", r.verified, "${r.id}: verified must be false exactly for class F")
            assertTrue(r.sourceReference.isNotBlank(), "${r.id}: no source")
            assertEquals(r.evidenceClass == "F", r.sourceReference.startsWith("none:"), "${r.id}: source '${r.sourceReference}'")
            if (r.verified) {
                assertTrue(SOURCE_KEYS.any { r.sourceReference.removePrefix("narrows ").startsWith(it) }, "${r.id}: unknown source key in '${r.sourceReference}'")
            }
        }
        // The unverified list may only shrink: a new rule needs a source before it ships.
        val unverified = reg.signatures.filter { !it.verified }
        assertTrue(unverified.size <= 53, "unverified rules: ${unverified.size} ${unverified.map { it.id }}")
        assertTrue(reg.signatures.count { it.verified } >= 417)
    }

    @Test
    fun classFSignatureRulesAreNeverStrong() {
        assertTrue(SignatureRule.UNVERIFIED_MAX_WEIGHT < SignatureRule.STRONG_CONFIDENCE)
        assertTrue(ResourceIdentifier.UNVERIFIED_ONLY_MAX_CONFIDENCE < SignatureRule.STRONG_CONFIDENCE)
        val classF = reg.signatures.filter { it.evidenceClass == "F" }
        assertTrue(classF.isNotEmpty())
        for (r in classF) {
            assertFalse(r.verified, r.id)
            assertFalse(r.isStrong, "${r.id} is class F and strong")
            assertTrue(r.weight <= SignatureRule.UNVERIFIED_MAX_WEIGHT, "${r.id} weight ${r.weight}")
            // The rule's own bytes, with nothing else: never Identified on this rule alone.
            val (head, tail) = Fixtures.synthesize(r)
            val id = Fixtures.identifier.identify(ResourceEvidence(headBytes = head, tailBytes = tail))
            val cand = id.candidates.first { it.formatId == r.formatId }
            val own = cand.evidence.filter { it.method == DetectionMethod.MAGIC_BYTES && it.detail.startsWith("rule ${r.id} ") }
            assertTrue(own.isNotEmpty(), "${r.id}: no evidence from the rule")
            for (e in own) {
                assertFalse(e.verified, "${r.id}: evidence marked verified")
                assertTrue(e.weight <= SignatureRule.UNVERIFIED_MAX_WEIGHT, "${r.id}: evidence weight ${e.weight}")
            }
            if (cand.evidence.none { it.verified }) {
                assertTrue(cand.weakEvidenceOnly, r.id)
                assertTrue(cand.confidence <= ResourceIdentifier.UNVERIFIED_ONLY_MAX_CONFIDENCE, "${r.id}: confidence ${cand.confidence}")
                assertFalse(id.verdict == Verdict.IDENTIFIED && id.best?.formatId == r.formatId, "${r.id} identified its format alone")
            }
        }
        // Loader: the class and the verified flag cannot disagree, and schema-1 files are refused.
        val base = Registries.NAMES.associateWith { n ->
            Registries::class.java.getResourceAsStream("${Registries.RESOURCE_DIR}$n.csv")!!.use { String(it.readBytes()) }
        }
        for (bad in listOf("x1,png,0:00,0.90,true,F,none: nothing,\n", "x2,png,0:00,0.90,false,C,libmagic:x:1,\n", "x3,png,0:00,0.90,true,C,,\n",
            "x4,png,0:00,0.90,true,B,libmagic:x:1,\n", "x5,png,0:00,0.90,maybe,C,libmagic:x:1,\n")) {
            val m = base.toMutableMap()
            m["signatures"] = base.getValue("signatures") + bad
            assertThrows(RegistryFormatException::class.java, { Registries.load { m[it] } }, bad)
        }
        val old = base.toMutableMap()
        old["signatures"] = "# registry=signatures; version=1; schema=1; updated=2026-11-19\nid,format_id,clauses,confidence,note\npng,png,0:89504E47,0.90,\n"
        assertThrows(RegistryFormatException::class.java) { Registries.load { old[it] } }
    }

    @Test
    fun statusLabelsAreTheDirectiveNames() {
        assertEquals(
            listOf("Fully Supported", "Partially Supported", "Detection Only", "Analysis Only", "Requires External Dependency",
                "Requires Authorized Authentication", "Requires Specialized Hardware", "Protected / Not Downloadable", "Unsupported", "Unknown"),
            SupportStatus.entries.map { it.label },
        )
        assertEquals(
            listOf("Unencrypted", "Encrypted with authorized key access", "DRM protected", "Requires license", "Authentication required",
                "Unsupported encryption", "Unknown protection mechanism"),
            ProtectionClass.entries.map { it.label },
        )
        for (s in SupportStatus.entries) assertEquals(s, SupportStatus.fromLabel(s.label))
        assertThrows(IllegalArgumentException::class.java) { SupportStatus.fromLabel("Supported") }
    }

    private companion object {
        /** Source keys of signatures.csv (explained in tools/registry-gen/sig_sources.py). */
        val SOURCE_KEYS = listOf("libmagic:", "tika:", "mp4ra:", "rfc1952:", "spec:", "src:")
    }
}
