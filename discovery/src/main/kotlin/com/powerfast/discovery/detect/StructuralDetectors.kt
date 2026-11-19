package com.powerfast.discovery.detect

import com.powerfast.discovery.DetectionMethod
import com.powerfast.discovery.util.Bytes

/**
 * Classifies ZIP-based packages by their entry names and stored `mimetype` entry
 * (Directive §3.10–3.13): OOXML vs ODF vs EPUB vs APK/AAB/XAPK/APKS/APKM vs JAR/WAR/EAR vs plain ZIP.
 * Entry names come from [ContentInput.zipEntries] (caller-supplied), the central directory in the
 * tail bytes, or the local headers visible in the head bytes.
 */
class ZipPackageDetector : ContentDetector {
    override val id = "zip-packages"
    override val producedFormatIds = setOf(
        "ooxml", "docx", "xlsx", "pptx", "xps", "vsix", "3mf", "odf", "odt", "ods", "odp", "odg", "epub", "ora", "kra",
        "apk", "aab", "xapk", "apks", "apkm", "ipa", "msix", "msixbundle", "jar", "war", "ear", "cbz", "npz", "usdz", "kmz",
        "scorm", "imscc", "ims-package",
    )

    override fun detect(input: ContentInput): List<Finding> {
        val listing = if (input.zipEntries != null) {
            ZipListing(input.zipEntries.map { ZipEntryInfo(it, false, -1, -1, -1, true) }, null, true, listOf("entry list supplied by caller"))
        } else {
            if (!ZipInspector.looksLikeZip(input.head) && input.effectiveTail == null) return emptyList()
            ZipInspector.inspect(input.head, input.effectiveTail) ?: return emptyList()
        }
        val mimetypeFromHead = if (input.zipEntries != null) ZipInspector.inspect(input.head, null)?.mimetype else listing.mimetype
        return classify(listing.names, mimetypeFromHead, listing.complete)
    }

    fun classify(names: List<String>, mimetype: String?, complete: Boolean): List<Finding> {
        val out = ArrayList<Finding>()
        val src = if (complete) "central directory" else "local headers in the inspected bytes"
        val strong = if (complete) 0.97 else 0.93
        fun add(id: String, c: Double, why: String) { out += Finding(id, c, DetectionMethod.ZIP_ENTRIES, "$why ($src)") }
        val set = names.toSet()
        val lower = names.map { it.lowercase() }
        fun has(n: String) = n in set
        fun anyPrefix(p: String) = names.any { it.startsWith(p) }
        fun anyEnds(s: String) = lower.any { it.endsWith(s) }

        when (mimetype) {
            null -> {}
            "application/epub+zip" -> add("epub", 0.98, "stored mimetype entry '$mimetype'")
            "application/vnd.oasis.opendocument.text", "application/vnd.oasis.opendocument.text-template" -> add("odt", 0.98, "stored mimetype entry '$mimetype'")
            "application/vnd.oasis.opendocument.spreadsheet", "application/vnd.oasis.opendocument.spreadsheet-template" -> add("ods", 0.98, "stored mimetype entry '$mimetype'")
            "application/vnd.oasis.opendocument.presentation", "application/vnd.oasis.opendocument.presentation-template" -> add("odp", 0.98, "stored mimetype entry '$mimetype'")
            "application/vnd.oasis.opendocument.graphics", "application/vnd.oasis.opendocument.graphics-template" -> add("odg", 0.98, "stored mimetype entry '$mimetype'")
            "image/openraster" -> add("ora", 0.98, "stored mimetype entry '$mimetype'")
            "application/x-krita" -> add("kra", 0.98, "stored mimetype entry '$mimetype'")
            else -> if (mimetype.startsWith("application/vnd.oasis.opendocument.")) add("odf", 0.95, "stored mimetype entry '$mimetype'")
        }
        if (out.isEmpty() && has("mimetype") && has("META-INF/manifest.xml") && names.any { it == "content.xml" }) add("odf", 0.9, "mimetype + META-INF/manifest.xml + content.xml")
        if (out.isEmpty() && has("mimetype") && has("META-INF/container.xml")) add("epub", 0.9, "mimetype + META-INF/container.xml")

        // Android
        when {
            has("BundleConfig.pb") -> add("aab", strong, "BundleConfig.pb entry (Android App Bundle)")
            has("toc.pb") && anyEnds(".apk") -> add("apks", strong, "toc.pb + split APK entries (bundletool APK set)")
            has("AndroidManifest.xml") && (has("classes.dex") || has("resources.arsc") || anyPrefix("META-INF/")) ->
                add("apk", strong, "AndroidManifest.xml with classes.dex/resources.arsc/META-INF")
            has("AndroidManifest.xml") -> add("apk", 0.9, "AndroidManifest.xml entry")
            has("manifest.json") && anyEnds(".apk") -> add("xapk", 0.92, "manifest.json + embedded APK entries (XAPK)")
            has("info.json") && (anyEnds(".apk") || has("base.apk")) -> add("apkm", 0.9, "info.json + embedded APK entries (APKM)")
        }
        // Office Open XML / OPC
        if (has("[Content_Types].xml")) {
            when {
                anyPrefix("word/") -> add("docx", strong, "[Content_Types].xml + word/ part")
                anyPrefix("xl/") -> add("xlsx", strong, "[Content_Types].xml + xl/ part")
                anyPrefix("ppt/") -> add("pptx", strong, "[Content_Types].xml + ppt/ part")
                has("3D/3dmodel.model") || anyPrefix("3D/") -> add("3mf", strong, "[Content_Types].xml + 3D/3dmodel.model")
                has("extension.vsixmanifest") -> add("vsix", strong, "[Content_Types].xml + extension.vsixmanifest")
                has("FixedDocSeq.fdseq") || has("FixedDocumentSequence.fdseq") || anyPrefix("Documents/") -> add("xps", 0.9, "[Content_Types].xml + fixed document sequence")
                else -> add("ooxml", 0.88, "[Content_Types].xml (OPC package, part type not visible yet)")
            }
        }
        // Windows / Apple packages
        if (has("AppxMetadata/AppxBundleManifest.xml")) add("msixbundle", strong, "AppxMetadata/AppxBundleManifest.xml")
        else if (has("AppxManifest.xml")) add("msix", strong, "AppxManifest.xml")
        if (names.any { it.startsWith("Payload/") && it.contains(".app/") }) add("ipa", strong, "Payload/<name>.app/ entries")
        // Java (after Android: APKs also carry META-INF/MANIFEST.MF)
        if (out.none { it.formatId in ANDROID }) {
            when {
                anyPrefix("WEB-INF/") -> add("war", 0.92, "WEB-INF/ entries")
                has("META-INF/application.xml") -> add("ear", 0.92, "META-INF/application.xml")
                has("META-INF/MANIFEST.MF") && names.any { it.endsWith(".class") } -> add("jar", 0.92, "META-INF/MANIFEST.MF + .class entries")
                has("META-INF/MANIFEST.MF") && out.isEmpty() -> add("jar", 0.8, "META-INF/MANIFEST.MF")
            }
        }
        // Others
        if (has("imsmanifest.xml")) {
            when {
                lower.any { it.startsWith("adlcp") || it.contains("/adlcp") } -> add("scorm", 0.9, "imsmanifest.xml + ADL SCORM schema files")
                lower.any { it.startsWith("course_settings/") } -> add("imscc", 0.8, "imsmanifest.xml + course_settings/")
                else -> add("ims-package", 0.88, "imsmanifest.xml")
            }
        }
        if (has("doc.kml")) add("kmz", 0.9, "doc.kml entry")
        val files = names.filterNot { it.endsWith("/") }
        if (files.isNotEmpty()) {
            val first = files.first().lowercase()
            if (first.endsWith(".usdc") || first.endsWith(".usda") || first.endsWith(".usd")) add("usdz", 0.9, "first entry is a USD layer")
            if (files.all { it.lowercase().endsWith(".npy") }) add("npz", 0.9, "only .npy entries")
            val images = files.filterNot { it.equals("ComicInfo.xml", true) || it.lowercase().endsWith(".txt") }
            if (out.isEmpty() && images.size >= 2 && images.all { f -> IMAGE_EXT.any { f.lowercase().endsWith(it) } }) {
                add("cbz", 0.7, "only image entries (comic book archive)")
            }
        }
        return out
    }

    companion object {
        private val ANDROID = setOf("apk", "aab", "apks", "xapk", "apkm")
        private val IMAGE_EXT = listOf(".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp", ".avif", ".jxl")
    }
}

/**
 * Structure checks that a fixed signature cannot express: PE header at e_lfanew (EXE vs DLL vs
 * plain MS-DOS), CAFEBABE (Java class vs Mach-O fat binary), binary STL size equation, H.264/H.265
 * Annex B NAL headers and the AV1 temporal-delimiter OBU.
 */
class BinaryStructureDetector : ContentDetector {
    override val id = "binary-structure"
    override val producedFormatIds = setOf("pe", "pe-dll", "msdos-exe", "macho-fat", "java-class", "stl", "h264-es", "h265-es", "av1-obu")

    override fun detect(input: ContentInput): List<Finding> {
        val b = input.head
        val out = ArrayList<Finding>()
        fun add(id: String, c: Double, d: String) { out += Finding(id, c, DetectionMethod.STRUCTURAL, d) }
        // PE / MZ
        if (b.size >= 2 && b[0] == 'M'.code.toByte() && b[1] == 'Z'.code.toByte()) {
            val lfanew = Bytes.u32le(b, 0x3C)
            when {
                lfanew == null -> {}
                lfanew + 24 <= b.size && Bytes.ascii(b, lfanew.toInt(), 4) == "PE\u0000\u0000" -> {
                    val p = lfanew.toInt()
                    val characteristics = Bytes.u16le(b, p + 22) ?: 0
                    val machine = Bytes.u16le(b, p + 4) ?: 0
                    val magic = Bytes.u16le(b, p + 24)
                    val kind = when (magic) { 0x10B -> "PE32"; 0x20B -> "PE32+"; else -> "PE" }
                    val arch = MACHINES[machine] ?: "machine 0x%04x".format(machine)
                    if (characteristics and 0x2000 != 0) add("pe-dll", 0.96, "PE signature at e_lfanew=$p, $kind, $arch, IMAGE_FILE_DLL set")
                    else add("pe", 0.96, "PE signature at e_lfanew=$p, $kind, $arch")
                }
                lfanew + 4 <= b.size -> add("msdos-exe", 0.7, "MZ header without PE signature at e_lfanew=$lfanew")
                else -> add("pe", 0.55, "MZ header; e_lfanew=$lfanew lies beyond the inspected ${b.size} bytes")
            }
        }
        // CAFEBABE
        if (b.size >= 8 && Bytes.u32be(b, 0) == 0xCAFEBABEL) {
            val n = Bytes.u32be(b, 4)!!
            val major = Bytes.u16be(b, 6)!!
            when {
                n in 1..30 -> add("macho-fat", 0.88, "CAFEBABE with nfat_arch=$n (Mach-O universal binary)")
                major in 45..80 -> add("java-class", 0.92, "CAFEBABE with class-file major version $major")
            }
        }
        // Binary STL: 80-byte header, uint32 triangle count, 50 bytes per triangle.
        val size = input.totalSize
        if (size != null && size >= 84 && b.size >= 84) {
            val n = Bytes.u32le(b, 80)!!
            if (n > 0 && 84 + 50 * n == size) add("stl", 0.85, "binary STL: 84 + 50 x $n triangles = total size $size")
        }
        // Annex B elementary streams
        val nalAt = when {
            Bytes.startsWith(b, byteArrayOf(0, 0, 0, 1)) -> 4
            Bytes.startsWith(b, byteArrayOf(0, 0, 1)) -> 3
            else -> -1
        }
        if (nalAt > 0 && nalAt + 1 < b.size) {
            val h0 = b[nalAt].toInt() and 0xFF
            val h1 = b[nalAt + 1].toInt() and 0xFF
            if (h0 and 0x80 == 0) {
                val avcType = h0 and 0x1F
                if (avcType == 7 || avcType == 9) add("h264-es", 0.55, "Annex B start code + H.264 NAL type $avcType (${if (avcType == 7) "SPS" else "AUD"})")
                val hevcType = (h0 shr 1) and 0x3F
                if ((hevcType == 32 || hevcType == 35) && (h0 and 1) == 0 && (h1 and 0x07) != 0) {
                    add("h265-es", 0.55, "Annex B start code + H.265 NAL type $hevcType (${if (hevcType == 32) "VPS" else "AUD"})")
                }
            }
        }
        // AV1 low-overhead bitstream: temporal delimiter OBU (0x12 0x00) followed by a sequence header OBU (0x0A).
        if (b.size >= 3 && (b[0].toInt() and 0xFF) == 0x12 && b[1].toInt() == 0 && (b[2].toInt() and 0xFF) == 0x0A) {
            add("av1-obu", 0.6, "AV1 temporal delimiter OBU followed by a sequence header OBU")
        }
        return out
    }

    companion object {
        val MACHINES = mapOf(0x14C to "x86", 0x8664 to "x86-64", 0x1C0 to "ARM", 0x1C4 to "ARMv7 Thumb-2", 0xAA64 to "ARM64", 0x200 to "IA-64")
    }
}
