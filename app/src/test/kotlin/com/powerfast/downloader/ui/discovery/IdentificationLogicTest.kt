package com.powerfast.downloader.ui.discovery

import com.powerfast.downloader.ui.discovery.IdentificationLogic.Confidence
import com.powerfast.downloader.ui.discovery.IdentificationLogic.Kind
import com.powerfast.model.Identification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** bug-discovery 0.3.0: what the add sheet and details show for an identification. Pure JVM. */
class IdentificationLogicTest {
    private fun id(category: String?, verdict: String = Identification.IDENTIFIED, stream: Boolean = false) =
        Identification(typeName = "X", formatId = "x", category = category, verdict = verdict, confidencePercent = 95, streamManifest = stream)

    @Test fun categoriesMapToTheSponsorsKinds() {
        assertEquals(Kind.VIDEO, IdentificationLogic.kind(id("video")))
        assertEquals(Kind.AUDIO, IdentificationLogic.kind(id("audio")))
        assertEquals(Kind.IMAGE, IdentificationLogic.kind(id("image")))
        assertEquals(Kind.IMAGE, IdentificationLogic.kind(id("camera-raw")))
        assertEquals(Kind.DOCUMENT, IdentificationLogic.kind(id("document")))
        assertEquals(Kind.DOCUMENT, IdentificationLogic.kind(id("ebook")))
        assertEquals(Kind.ARCHIVE, IdentificationLogic.kind(id("archive")))
        assertEquals(Kind.APP, IdentificationLogic.kind(id("installer")))
        assertEquals(Kind.STREAM, IdentificationLogic.kind(id("streaming-manifest")))
        assertEquals(Kind.STREAM, IdentificationLogic.kind(id(null, stream = true)))
        assertEquals(Kind.OTHER, IdentificationLogic.kind(id("specialized")))
        assertEquals(Kind.OTHER, IdentificationLogic.kind(id(null)))
    }

    @Test fun confidenceFollowsTheVerdict() {
        assertEquals(Confidence.IDENTIFIED, IdentificationLogic.confidence(id("video")))
        assertEquals(Confidence.PROBABLE, IdentificationLogic.confidence(id("video", Identification.PROBABLE)))
        assertEquals(Confidence.UNKNOWN, IdentificationLogic.confidence(id("video", Identification.UNKNOWN)))
        assertEquals(Confidence.UNKNOWN, IdentificationLogic.confidence(id("video", "garbage")))
    }

    @Test fun typeLabelNamesKindTypeAndFormat() {
        assertEquals("Video · MPEG-4 Part 14 (mp4)", IdentificationLogic.typeLabel("Video", Identification(typeName = "MPEG-4 Part 14", formatId = "mp4")))
        assertNull(IdentificationLogic.typeLabel("File", Identification()))
    }

    @Test fun onlyRefusalsBlockTheAddButton() {
        assertFalse(IdentificationLogic.blocks(null))
        assertFalse(IdentificationLogic.blocks(Identification(warning = "type not identified: downloaded as a plain file")))
        assertFalse(IdentificationLogic.blocks(Identification(htmlInsteadOfFile = true, conflicts = listOf("HTML_INSTEAD_OF_FILE: …"))))
        assertTrue(IdentificationLogic.blocks(Identification(blockedReason = "Protected / Not Downloadable: DRM protected (Widevine)")))
    }
}
