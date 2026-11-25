package com.powerfast.discovery

import com.powerfast.discovery.detect.ContentInput
import com.powerfast.discovery.detect.MatchOutcome
import com.powerfast.discovery.detect.SignatureMatcher
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/**
 * Every signature rule of signatures.csv, exercised with bytes synthesised from the rule itself:
 * the rule must match, the identifier must report a content-verified candidate for the rule's
 * format, and the same bytes cut short must never match (truncated input).
 */
class SignatureCoverageTest {
    private val reg = Fixtures.registries
    private val matcher = SignatureMatcher(reg.signatures)

    @TestFactory
    fun everyRuleMatchesItsSynthesisedBytes(): List<DynamicTest> = reg.signatures.map { rule ->
        DynamicTest.dynamicTest("match ${rule.id}") {
            val (head, tail) = Fixtures.synthesize(rule)
            val input = ContentInput(head, tail, null, null)
            assertEquals(MatchOutcome.MATCH, matcher.evaluate(rule, input).outcome, "rule ${rule.id} [${rule.source}]")
            val id = Fixtures.identifier.identify(ResourceEvidence(headBytes = head, tailBytes = tail))
            val cand = id.candidates.firstOrNull { it.formatId == rule.formatId }
            assertNotNull(cand, "no candidate ${rule.formatId} for ${rule.id}; got ${id.candidates.map { it.formatId }}")
            assertTrue(cand!!.contentVerified, "${rule.formatId} not content-verified")
            val best = id.best
            if (rule.confidence < 0.5) {
                // A weak rule alone must not be enough to claim an identification (Directive §2.2).
                assertTrue(best == null || best.confidence < 0.8 || best.formatId != rule.formatId || cand.evidence.size > 1, "weak rule ${rule.id} identified alone")
                return@dynamicTest
            }
            assertNotNull(best, "verdict ${id.verdict} for ${rule.id}")
            assertTrue(
                best!!.formatId == rule.formatId || reg.related(best.formatId, rule.formatId) || reg.compatible(best.formatId, rule.formatId) ||
                    best.confidence >= cand.confidence,
                "rule ${rule.id}: best ${best.formatId} (${best.confidence}) hides ${rule.formatId} (${cand.confidence})",
            )
        }
    }

    @TestFactory
    fun everyRuleRefusesTruncatedInput(): List<DynamicTest> = reg.signatures.filter { r -> r.clauses.any { !it.fromEnd } }.map { rule ->
        DynamicTest.dynamicTest("truncated ${rule.id}") {
            val (head, _) = Fixtures.synthesize(rule)
            val lastNeeded = rule.clauses.filter { !it.fromEnd && !it.isSearch }.maxOfOrNull { it.offset + it.pattern.size }
                ?: rule.clauses.filter { !it.fromEnd }.minOf { it.offset + it.pattern.size }
            val cut = head.copyOf(lastNeeded - 1)
            val r = matcher.evaluate(rule, ContentInput(cut, null, null, null))
            assertNotEquals(MatchOutcome.MATCH, r.outcome, "rule ${rule.id} matched truncated input")
            // When the cut input is declared complete, the rule must say NO_MATCH, never 'needs more'.
            val whole = matcher.evaluate(rule, ContentInput(cut, null, cut.size.toLong(), null))
            assertEquals(MatchOutcome.NO_MATCH, whole.outcome, "rule ${rule.id} on a complete short file")
        }
    }

    @Test
    fun tailRulesNeedTailBytes() {
        val tailRules = reg.signatures.filter { it.needsTail }
        assertTrue(tailRules.size >= 6, "tail rules: ${tailRules.map { it.id }}")
        for (rule in tailRules) {
            val (head, tail) = Fixtures.synthesize(rule)
            assertNotNull(tail)
            val without = matcher.evaluate(rule, ContentInput(head, null, null, null))
            assertTrue(without.outcome == MatchOutcome.NEEDS_MORE_BYTES || without.outcome == MatchOutcome.PARTIAL_PREFIX || without.outcome == MatchOutcome.NO_MATCH, rule.id)
            assertNotEquals(MatchOutcome.MATCH, without.outcome, rule.id)
        }
    }

    @Test
    fun zeroBytesMatchNothingStrong() {
        val id = Fixtures.identify(ByteArray(4096))
        assertTrue(id.candidates.none { it.confidence >= 0.8 }, "zeros: ${id.candidates.map { it.formatId to it.confidence }}")
    }

    @Test
    fun maskedClausesRespectTheirMask() {
        val adts = reg.signatures.first { it.id == "adts-aac" }
        assertEquals(MatchOutcome.MATCH, matcher.evaluate(adts, ContentInput(Fixtures.hex("FFF1"), null, null, null)).outcome)
        assertEquals(MatchOutcome.MATCH, matcher.evaluate(adts, ContentInput(Fixtures.hex("FFF9"), null, null, null)).outcome)
        assertEquals(MatchOutcome.NO_MATCH, matcher.evaluate(adts, ContentInput(Fixtures.hex("FFFB"), null, null, null)).outcome, "MP3 sync is not ADTS")
        val eac3 = reg.signatures.first { it.id == "eac3" }
        assertEquals(MatchOutcome.MATCH, matcher.evaluate(eac3, ContentInput(Fixtures.hex("0B77000000 85"), null, null, null)).outcome)
        assertEquals(MatchOutcome.NO_MATCH, matcher.evaluate(eac3, ContentInput(Fixtures.hex("0B77000000 40"), null, null, null)).outcome)
    }

    @Test
    fun searchWindowsFindPatternsAnywhereInside() {
        val webm = reg.signatures.first { it.id == "ebml-webm" }
        for (at in listOf(4, 20, 60)) {
            val b = Fixtures.bytes(128, 0 to Fixtures.hex("1A45DFA3"), at to Fixtures.ascii("webm"))
            assertEquals(MatchOutcome.MATCH, matcher.evaluate(webm, ContentInput(b, null, null, null)).outcome, "at $at")
        }
        val outside = Fixtures.bytes(128, 0 to Fixtures.hex("1A45DFA3"), 70 to Fixtures.ascii("webm"))
        assertEquals(MatchOutcome.NO_MATCH, matcher.evaluate(webm, ContentInput(outside, null, null, null)).outcome)
    }

    @Test
    fun partialPrefixIsReportedForTruncatedPng() {
        val id = Fixtures.identify(Fixtures.hex("89504E47"), whole = false)
        assertTrue(id.needsMoreBytes.any { it.startsWith("png") }, id.needsMoreBytes.toString())
        assertTrue(id.candidates.any { it.formatId == "png" && it.confidence < 0.5 })
        assertEquals(Verdict.UNKNOWN, id.verdict)
        val withExt = Fixtures.identify(Fixtures.hex("89504E47"), url = "https://example.org/a.png", whole = false)
        assertEquals(Verdict.PROBABLE, withExt.verdict)
        assertEquals("png", withExt.formatId)
    }
}
