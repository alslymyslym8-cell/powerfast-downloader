package com.powerfast.discovery.detect

import com.powerfast.discovery.DetectionMethod
import com.powerfast.discovery.registry.SignatureClause
import com.powerfast.discovery.registry.SignatureRule

enum class MatchOutcome { MATCH, NO_MATCH, NEEDS_MORE_BYTES, PARTIAL_PREFIX }

data class RuleResult(val rule: SignatureRule, val outcome: MatchOutcome, val matchedAt: List<Int>, val detail: String)

/**
 * Evaluates registry signature rules against head (and tail) bytes. A rule whose clauses need
 * bytes beyond the supplied input is reported as NEEDS_MORE_BYTES (or PARTIAL_PREFIX when the
 * available bytes match the start of a clause), never as a match.
 */
class SignatureMatcher(private val rules: List<SignatureRule>) {

    fun evaluate(input: ContentInput): List<RuleResult> = rules.map { evaluate(it, input) }

    fun evaluate(rule: SignatureRule, input: ContentInput): RuleResult {
        val at = ArrayList<Int>()
        var needMore = false
        var partial = false
        for (c in rule.clauses) {
            when (val r = clause(c, input)) {
                is ClauseResult.Hit -> at += r.at
                ClauseResult.Miss -> return RuleResult(rule, MatchOutcome.NO_MATCH, emptyList(), "")
                ClauseResult.NeedMore -> needMore = true
                ClauseResult.Partial -> { needMore = true; partial = true }
            }
        }
        return when {
            !needMore -> RuleResult(rule, MatchOutcome.MATCH, at, "rule ${rule.id} [${rule.source}]")
            partial || at.isNotEmpty() -> RuleResult(rule, MatchOutcome.PARTIAL_PREFIX, at,
                "rule ${rule.id}: matching so far but needs ${if (rule.needsTail) "tail bytes" else "${rule.headBytesNeeded} head bytes"}")
            else -> RuleResult(rule, MatchOutcome.NEEDS_MORE_BYTES, at, "rule ${rule.id} needs ${if (rule.needsTail) "tail bytes" else "${rule.headBytesNeeded} head bytes"}")
        }
    }

    private sealed class ClauseResult {
        class Hit(val at: Int) : ClauseResult()
        object Miss : ClauseResult()
        object NeedMore : ClauseResult()
        object Partial : ClauseResult()
    }

    private fun clause(c: SignatureClause, input: ContentInput): ClauseResult {
        if (c.fromEnd) {
            val tail = input.effectiveTail ?: return ClauseResult.NeedMore
            if (tail.size < c.offset) {
                // Tail shorter than the offset: only conclusive if the tail is the whole file.
                return if (input.headIsWhole) ClauseResult.Miss else ClauseResult.NeedMore
            }
            val pos = tail.size - c.offset
            return if (c.matchesAt(tail, pos)) ClauseResult.Hit(-c.offset) else ClauseResult.Miss
        }
        val data = input.head
        val complete = input.headIsWhole
        if (!c.isSearch) {
            if (c.offset + c.pattern.size <= data.size) {
                return if (c.matchesAt(data, c.offset)) ClauseResult.Hit(c.offset) else ClauseResult.Miss
            }
            if (complete || c.offset >= data.size) return if (complete) ClauseResult.Miss else ClauseResult.NeedMore
            val n = c.prefixMatchLength(data, c.offset)
            return if (n < 0) ClauseResult.Miss else if (n >= 3) ClauseResult.Partial else ClauseResult.NeedMore
        }
        val last = minOf(c.searchEnd, data.size - c.pattern.size)
        var p = c.offset
        while (p <= last) {
            if (c.matchesAt(data, p)) return ClauseResult.Hit(p)
            p++
        }
        return if (complete || data.size >= c.searchEnd + c.pattern.size) ClauseResult.Miss else ClauseResult.NeedMore
    }

    /** Signature detector view of the matcher. */
    fun asDetector(): ContentDetector = object : ContentDetector {
        override val id = "signatures"
        override val producedFormatIds = rules.map { it.formatId }.toSet()
        override fun detect(input: ContentInput): List<Finding> = evaluate(input).filter { it.outcome == MatchOutcome.MATCH }
            .map {
                // An unverified rule is weak evidence: its weight is capped and the finding is marked.
                val mark = if (it.rule.verified) "" else " (unverified rule, evidence class F)"
                Finding(it.rule.formatId, it.rule.weight, DetectionMethod.MAGIC_BYTES,
                    it.detail + mark + if (it.rule.note.isNotEmpty()) ": ${it.rule.note}" else "", it.rule.verified)
            }
    }
}
