package com.powerfast.discovery

import com.powerfast.discovery.Fixtures.ascii
import com.powerfast.discovery.Fixtures.bytes
import com.powerfast.discovery.Fixtures.hex
import com.powerfast.discovery.Fixtures.identify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Unverified (evidence class F) signature rules are weak evidence (review D105 H-1): alone they make
 * a format Probable, never Identified; an independent signal lifts the cap; they never displace or
 * contradict what verified evidence says.
 */
class UnverifiedRuleTest {
    private val reg = Fixtures.registries

    /** DTS core sync word: the rule `dts-core` has no primary source. */
    private val dts = bytes(256, 0 to hex("7FFE8001"))

    @Test fun unverifiedRuleAloneIsProbableNeverIdentified() {
        assertFalse(reg.signatures.first { it.id == "dts-core" }.verified)
        val id = identify(dts)
        assertEquals(Verdict.PROBABLE, id.verdict)
        assertEquals("dts", id.formatId)
        val best = id.best!!
        assertTrue(best.weakEvidenceOnly)
        assertTrue(best.contentVerified)
        assertTrue(best.confidence < 0.8, "confidence ${best.confidence}")
        assertTrue(best.evidence.all { !it.verified })
        assertTrue(id.notes.any { it.contains("unverified signature rule") }, id.notes.toString())
        // The file name is not given an extension on weak evidence.
        assertEquals(null, id.suggestedFileName)
    }

    @Test fun independentSignalCorroboratesAnUnverifiedRule() {
        val ext = reg.requireFormat("dts").extensions.first()
        val withExt = identify(dts, url = "https://example.org/track.$ext")
        val c = withExt.candidates.first { it.formatId == "dts" }
        assertFalse(c.weakEvidenceOnly, "the URL extension is an independent signal")
        assertTrue(c.evidence.any { it.verified && it.method == DetectionMethod.URL_EXTENSION })
        assertTrue(c.confidence > identify(dts).confidence)
        // Two independent declared signals on top of the unverified match are enough to identify.
        val mime = reg.requireFormat("dts").mimeTypes.firstOrNull()
        if (mime != null) {
            val both = identify(dts, url = "https://example.org/track.$ext", headers = Fixtures.h("Content-Type" to mime))
            assertEquals("dts", both.formatId)
            assertEquals(Verdict.IDENTIFIED, both.verdict)
            assertFalse(both.best!!.weakEvidenceOnly)
        }
    }

    @Test fun aVerifiedRuleForTheSameFormatCorroborates() {
        // 'ftyp' + brand 'hvc1': the brand rule is unverified, the generic ftyp rule is sourced.
        assertFalse(reg.signatures.first { it.id == "ftyp-hvc1" }.verified)
        assertTrue(reg.signatures.first { it.id == "isobmff-ftyp-other" }.verified)
        val id = identify(bytes(64, 4 to ascii("ftyphvc1")))
        assertEquals("mp4", id.formatId)
        assertFalse(id.best!!.weakEvidenceOnly)
        assertTrue(id.best!!.evidence.any { it.verified } && id.best!!.evidence.any { !it.verified })
    }

    @Test fun unverifiedChildDoesNotDisplaceAVerifiedParent() {
        // STEP header (sourced) with an IFC schema line (the 'ifc' rule is unverified).
        assertFalse(reg.signatures.first { it.id == "ifc" }.verified)
        val text = ascii("ISO-10303-21;\nHEADER;\nFILE_DESCRIPTION(('ViewDefinition'),'2;1');\nFILE_SCHEMA(('IFC4'));\nENDSEC;\n")
        val id = identify(text)
        assertEquals("step", id.formatId)
        assertEquals(Verdict.IDENTIFIED, id.verdict)
        val ifc = id.candidates.firstOrNull { it.formatId == "ifc" }
        assertNotNull(ifc)
        assertTrue(ifc!!.weakEvidenceOnly)
        // With the .ifc extension the refinement is corroborated and wins.
        val named = identify(text, url = "https://example.org/building.ifc")
        assertEquals("ifc", named.formatId)
        assertFalse(named.best!!.weakEvidenceOnly)
    }

    @Test fun unverifiedContentDoesNotContradictDeclaredMetadata() {
        val id = identify(dts, url = "https://example.org/movie.mp4", headers = Fixtures.h("Content-Type" to "video/mp4"))
        assertTrue(id.conflicts.none { it.type == ConflictType.EXTENSION_MISMATCH || it.type == ConflictType.MIME_MISMATCH }, id.conflicts.toString())
        assertTrue(id.conflicts.any { it.type == ConflictType.CONTENT_DOES_NOT_CONFIRM_DECLARED }, id.conflicts.toString())
        assertTrue(id.verdict != Verdict.IDENTIFIED)
    }

    @Test fun verifiedRulesKeepTheirStrength() {
        val gz = identify(hex("1F8B0800000000000003") + ByteArray(64))
        assertEquals("gzip", gz.formatId)
        assertEquals(Verdict.IDENTIFIED, gz.verdict)
        assertFalse(gz.best!!.weakEvidenceOnly)
        val rule = reg.signatures.first { it.id == "gzip" }
        assertTrue(rule.verified); assertEquals("A", rule.evidenceClass)
        assertTrue(rule.sourceReference.startsWith("rfc1952:"))
        assertEquals(rule.confidence, rule.weight)
    }
}
