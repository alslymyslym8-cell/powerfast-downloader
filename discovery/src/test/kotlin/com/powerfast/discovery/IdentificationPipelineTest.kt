package com.powerfast.discovery

import com.powerfast.discovery.Fixtures.ascii
import com.powerfast.discovery.Fixtures.bytes
import com.powerfast.discovery.Fixtures.h
import com.powerfast.discovery.Fixtures.hex
import com.powerfast.discovery.Fixtures.identify
import com.powerfast.discovery.Fixtures.utf8
import com.powerfast.discovery.detect.ContentDetector
import com.powerfast.discovery.detect.ContentInput
import com.powerfast.discovery.detect.Finding
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Pipeline behaviour: extensionless files, lying extensions and MIME types, HTML instead of files, unknown and truncated input. */
class IdentificationPipelineTest {
    private val png = hex("89504E470D0A1A0A0000000D4948445200000001000000010806000000")
    private val mp4 = hex("00000018") + ascii("ftypmp42") + hex("00000000") + ascii("isommp42") + hex("00000008") + ascii("free")

    @Test fun extensionlessFileIsIdentifiedFromContent() {
        val id = identify(png, url = "https://example.org/download/12345")
        assertEquals("png", id.formatId); assertEquals(Verdict.IDENTIFIED, id.verdict)
        assertNull(id.declared.urlExtension); assertTrue(id.conflicts.isEmpty())
        assertTrue(id.best!!.evidence.all { it.method == DetectionMethod.MAGIC_BYTES })
    }

    @Test fun wrongExtensionIsAConflict() {
        val id = identify(png, url = "https://example.org/photo.jpg")
        assertEquals("png", id.formatId)
        val c = id.conflicts.single { it.type == ConflictType.EXTENSION_MISMATCH }
        assertEquals("jpeg", c.declared); assertEquals("png", c.observed)
        assertEquals("photo.jpg.png", id.suggestedFileName)
    }

    @Test fun mimeTypeLies() {
        val id = identify(mp4, url = "https://cdn.example.org/v", headers = h("Content-Type" to "image/gif"))
        assertEquals("mp4", id.formatId)
        assertTrue(id.conflicts.any { it.type == ConflictType.MIME_MISMATCH && it.declared == "gif" })
        val generic = identify(mp4, headers = h("Content-Type" to "application/octet-stream"))
        assertTrue(generic.conflicts.isEmpty(), "octet-stream claims nothing")
        assertTrue(generic.notes.any { it.contains("makes no format claim") })
    }

    @Test fun compatibleIsobmffBrandsAreNotConflicts() {
        val id = identify(mp4, url = "https://example.org/clip.mov", headers = h("Content-Type" to "video/quicktime"))
        assertEquals(Verdict.IDENTIFIED, id.verdict)
        assertTrue(id.conflicts.isEmpty(), id.conflicts.toString())
        val m4a = identify(hex("00000018") + ascii("ftypM4A ") + ByteArray(8), url = "https://example.org/song.m4a")
        assertEquals("m4a", m4a.formatId)
    }

    @Test fun htmlInsteadOfMp4CaptivePortal() {
        val page = utf8("<!DOCTYPE html><html><head><title>Wi-Fi</title></head><body><form>Please log in to continue: <input type=password></form></body></html>")
        val id = identify(page, url = "https://cdn.example.org/movie.mp4", headers = h("Content-Type" to "video/mp4"), status = 200)
        assertEquals("html", id.formatId)
        val c = id.conflicts.first { it.type == ConflictType.HTML_INSTEAD_OF_FILE }
        assertTrue(c.message.contains("login page or captive portal"), c.message)
        assertTrue(id.conflicts.any { it.type == ConflictType.EXTENSION_MISMATCH })
        assertTrue(id.conflicts.any { it.type == ConflictType.MIME_MISMATCH })
    }

    @Test fun htmlLandingPageAndErrorPages() {
        val landing = identify(utf8("<html><body><a href='/real.zip'>Download</a></body></html>"), url = "https://example.org/file.zip")
        assertTrue(landing.conflicts.first { it.type == ConflictType.HTML_INSTEAD_OF_FILE }.message.contains("landing or download page"))
        val notFound = identify(utf8("<html><body>Not Found</body></html>"), url = "https://example.org/a.iso", status = 404)
        assertTrue(notFound.conflicts.any { it.type == ConflictType.ERROR_STATUS })
        assertTrue(notFound.conflicts.first { it.type == ConflictType.HTML_INSTEAD_OF_FILE }.message.contains("HTTP 404"))
        val expired = identify(utf8("<?xml version=\"1.0\"?><Error><Code>AccessDenied</Code></Error>"), url = "https://b.s3.amazonaws.com/a.mp4", status = 403)
        assertTrue(expired.conflicts.any { it.type == ConflictType.HTML_INSTEAD_OF_FILE && it.message.contains("403") })
        val jsonApi = identify(utf8("<html><body>Sign in</body></html>"), headers = h("Content-Type" to "application/json"))
        assertTrue(jsonApi.conflicts.any { it.type == ConflictType.HTML_INSTEAD_OF_FILE }, "generic JSON type still expects JSON, not a page")
    }

    @Test fun realHtmlPageIsNotAConflict() {
        val id = identify(utf8("<!DOCTYPE html><html></html>"), url = "https://example.org/index.html", headers = h("Content-Type" to "text/html; charset=utf-8"))
        assertTrue(id.conflicts.isEmpty(), id.conflicts.toString())
    }

    @Test fun unknownBytesStayUnknown() {
        val id = identify(Fixtures.noise(4096), url = "https://example.org/blob.xyz", whole = false)
        assertEquals(Verdict.UNKNOWN, id.verdict)
        assertNull(id.best); assertEquals("unknown", id.formatId); assertEquals(0.0, id.confidence)
        assertTrue(id.notes.any { it.contains("Directive §2.2") })
        assertTrue(id.notes.any { it.contains("'.xyz' is not in the extension registry") })
    }

    @Test fun declaredOnlyIsProbableNeverIdentified() {
        val id = Fixtures.identifier.identify(ResourceEvidence(url = "https://example.org/archive.7z", headers = h("Content-Type" to "application/x-7z-compressed")))
        assertEquals("7z", id.formatId); assertEquals(Verdict.PROBABLE, id.verdict)
        assertFalse(id.best!!.contentVerified); assertTrue(id.confidence <= 0.6)
        assertTrue(id.notes.any { it.contains("no content bytes") })
    }

    @Test fun declaredMetadataDisagreeWithoutContent() {
        val id = Fixtures.identifier.identify(ResourceEvidence(url = "https://example.org/a.mp4", headers = h("Content-Type" to "application/pdf")))
        assertTrue(id.conflicts.any { it.type == ConflictType.DECLARED_METADATA_DISAGREE })
    }

    @Test fun contentDoesNotConfirmDeclared() {
        val id = identify(bytes(256, 0 to ascii("\u0001\u0002\u0003 random header"), fill = 7), url = "https://example.org/a.png", whole = false)
        assertEquals(Verdict.UNKNOWN, id.verdict, id.candidates.toString())
        assertTrue(id.conflicts.any { it.type == ConflictType.CONTENT_DOES_NOT_CONFIRM_DECLARED })
    }

    @Test fun extensionOnlyFormatsAreProbableWithContent() {
        val id = identify(bytes(1024, fill = 0x80.toByte()), url = "https://example.org/frames.yuv", whole = false)
        assertEquals("yuv", id.formatId)
        assertEquals(Verdict.PROBABLE, id.verdict, "yuv has no signature: extension is all there is")
    }

    @Test fun parentRefinementTiffToVendorRaw() {
        val tiff = bytes(64, 0 to hex("49492A0008000000"))
        val nef = identify(tiff, url = "https://example.org/DSC_0001.NEF")
        assertEquals("nef", nef.formatId); assertEquals(Verdict.IDENTIFIED, nef.verdict)
        assertTrue(nef.best!!.evidence.any { it.method == DetectionMethod.PARENT_REFINEMENT })
        assertTrue(nef.conflicts.isEmpty())
        val plain = identify(tiff)
        assertEquals("tiff", plain.formatId)
        val cbr = identify(hex("526172211A070100") + ByteArray(16), url = "https://example.org/issue1.cbr")
        assertEquals("cbr", cbr.formatId)
    }

    @Test fun completeZipListingBlocksFalseRefinement() {
        val z = Fixtures.zipOf("a.txt", "b.txt")
        val id = identify(z, url = "https://example.org/fake.docx", tail = z)
        assertEquals("zip", id.formatId, "the full entry list shows no word/ part")
        assertTrue(id.conflicts.any { it.type == ConflictType.EXTENSION_MISMATCH })
        val headOnly = identify(z.copyOf(40), url = "https://example.org/real.docx", whole = false)
        assertEquals("docx", headOnly.formatId, "with only one local header visible, the extension may refine zip")
    }

    @Test fun truncatedInputIsReportedHonestly() {
        val id = identify(hex("1F8B"), url = "https://example.org/x.gz", whole = false)
        assertTrue(id.verdict != Verdict.IDENTIFIED)
        assertTrue(id.needsMoreBytes.isNotEmpty())
        val empty = Fixtures.identifier.identify(ResourceEvidence(headBytes = ByteArray(0)))
        assertEquals(Verdict.UNKNOWN, empty.verdict)
    }

    @Test fun protocolAndUrlAreReported() {
        val id = identify(png, url = "https://short.example/p", status = 200)
        assertEquals("https", id.protocol!!.id)
        val magnet = Fixtures.identifier.identify(ResourceEvidence(url = "magnet:?xt=urn:btih:${"a".repeat(40)}"))
        assertEquals("magnet", magnet.protocol!!.id); assertEquals(Verdict.UNKNOWN, magnet.verdict)
        assertTrue(magnet.url!!.magnet!!.isValid)
    }

    @Test fun contentEncodingIsNoted() {
        val id = identify(utf8("{\"a\":1}"), headers = h("Content-Encoding" to "gzip"))
        assertTrue(id.notes.any { it.contains("Content-Encoding 'gzip'") })
    }

    @Test fun failingDetectorDoesNotBreakIdentification() {
        val boom = object : ContentDetector {
            override val id = "boom"
            override val producedFormatIds = emptySet<String>()
            override fun detect(input: ContentInput): List<Finding> = throw IllegalStateException("broken detector")
        }
        val ident = ResourceIdentifier(Fixtures.registries, extraDetectors = listOf(boom))
        val id = ident.identify(ResourceEvidence(headBytes = png))
        assertEquals("png", id.formatId)
        assertTrue(id.notes.any { it.contains("detector boom failed") })
    }

    @Test fun extraFindingsWithUnknownFormatAreIgnored() {
        val id = Fixtures.identifier.identify(ResourceEvidence(headBytes = png), listOf(Finding("no-such-format", 0.9, DetectionMethod.ADAPTER, "x")))
        assertEquals("png", id.formatId)
        assertTrue(id.candidates.none { it.formatId == "no-such-format" })
    }

    @Test fun candidatesKeepEvidenceAndOrder() {
        val id = identify(png, url = "https://example.org/a.png", headers = h("Content-Type" to "image/png"))
        val best = id.best!!
        assertTrue(best.confidence > 0.97)
        assertTrue(best.evidence.map { it.method }.containsAll(listOf(DetectionMethod.MAGIC_BYTES, DetectionMethod.URL_EXTENSION, DetectionMethod.CONTENT_TYPE)))
        assertTrue(id.candidates.zipWithNext().all { (a, b) -> !(b.contentVerified && b.confidence > a.confidence && !a.contentVerified) })
    }

    @Test fun headWithEmbeddedSecretsIsStillIdentified() {
        val json = utf8("{\"token\": \"abc\", \"items\": [1,2,3]}")
        assertEquals("json", identify(json).formatId)
    }
}
