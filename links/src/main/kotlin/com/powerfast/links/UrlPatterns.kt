package com.powerfast.links

/**
 * Batch / pattern URL generation (B-0114 parameterised URIs, IDM-style batch download).
 * Syntax (as aria2 `-P`): `{a,b,c}` sets; `[1-10]` numeric ranges, `[001-120]` zero-padded,
 * `[1-99:2]` stepped; `[a-z]` and `[A-Z:3]` letter ranges. `\{` and `\[` are literal.
 * Expansion is lazy and capped so a typo cannot create millions of tasks.
 */
object UrlPatterns {
    const val DEFAULT_MAX = 10_000

    class PatternException(message: String) : IllegalArgumentException(message)

    private sealed class Part {
        abstract val count: Long
        abstract fun at(i: Long): String
        class Literal(val text: String) : Part() { override val count = 1L; override fun at(i: Long) = text }
        class Choice(val options: List<String>) : Part() { override val count = options.size.toLong(); override fun at(i: Long) = options[i.toInt()] }
        class Numbers(val from: Long, val to: Long, val step: Long, val width: Int) : Part() {
            override val count = (to - from) / step + 1
            override fun at(i: Long): String = (from + i * step).toString().padStart(width, '0')
        }
        class Letters(val from: Char, val to: Char, val step: Int) : Part() {
            override val count = ((to - from) / step + 1).toLong()
            override fun at(i: Long): String = (from + (i * step).toInt()).toString()
        }
    }

    private fun parse(pattern: String): List<Part> {
        val parts = ArrayList<Part>()
        val lit = StringBuilder()
        fun flush() { if (lit.isNotEmpty()) { parts += Part.Literal(lit.toString()); lit.clear() } }
        var i = 0
        while (i < pattern.length) {
            val c = pattern[i]
            when {
                c == '\\' && i + 1 < pattern.length && pattern[i + 1] in "{}[]\\" -> { lit.append(pattern[i + 1]); i += 2 }
                c == '{' -> {
                    val end = pattern.indexOf('}', i)
                    if (end < 0) throw PatternException("missing '}'")
                    val options = pattern.substring(i + 1, end).split(',')
                    if (options.any { it.isEmpty() } ) throw PatternException("empty option in {…}")
                    flush(); parts += Part.Choice(options); i = end + 1
                }
                c == '[' -> {
                    val end = pattern.indexOf(']', i)
                    val body = if (end < 0) null else pattern.substring(i + 1, end)
                    val range = body?.let { parseRange(it) }
                    // "[...]" that is not a range (e.g. an IPv6 host or a literal bracket in a query) stays literal.
                    if (range == null) { lit.append(c); i++ } else { flush(); parts += range; i = end + 1 }
                }
                else -> { lit.append(c); i++ }
            }
        }
        flush()
        return parts
    }

    private val NUM = Regex("^(\\d{1,18})-(\\d{1,18})(?::(\\d{1,9}))?$")
    private val LET = Regex("^([a-zA-Z])-([a-zA-Z])(?::(\\d{1,2}))?$")

    private fun parseRange(body: String): Part? {
        NUM.find(body)?.let { m ->
            val a = m.groupValues[1]; val b = m.groupValues[2]
            val from = a.toLong(); val to = b.toLong()
            val step = m.groupValues[3].ifEmpty { "1" }.toLong()
            if (step <= 0) throw PatternException("step must be at least 1")
            if (to < from) throw PatternException("range end is before its start: [$body]")
            val padded = (a.length > 1 && a.startsWith("0")) || (b.length > 1 && b.startsWith("0"))
            return Part.Numbers(from, to, step, if (padded) maxOf(a.length, b.length) else 0)
        }
        LET.find(body)?.let { m ->
            val from = m.groupValues[1][0]; val to = m.groupValues[2][0]
            val step = m.groupValues[3].ifEmpty { "1" }.toInt()
            if (step <= 0) throw PatternException("step must be at least 1")
            if (from.isUpperCase() != to.isUpperCase()) throw PatternException("letter range mixes cases: [$body]")
            if (to < from) throw PatternException("range end is before its start: [$body]")
            return Part.Letters(from, to, step)
        }
        return null
    }

    fun isPattern(text: String): Boolean = try { parse(text).any { it !is Part.Literal } } catch (_: PatternException) { true }

    /** Number of URLs the pattern produces (saturates at Long.MAX_VALUE). */
    fun count(pattern: String): Long {
        var n = 1L
        for (p in parse(pattern)) { n = try { Math.multiplyExact(n, p.count) } catch (_: ArithmeticException) { return Long.MAX_VALUE } }
        return n
    }

    /** Lazy expansion, right-most part varying fastest. Throws when the pattern yields more than [max]. */
    fun expand(pattern: String, max: Int = DEFAULT_MAX): Sequence<String> {
        val parts = parse(pattern)
        val total = count(pattern)
        if (total > max) throw PatternException("pattern makes $total links (limit $max)")
        return sequence {
            val idx = LongArray(parts.size)
            var produced = 0L
            while (produced < total) {
                yield(buildString { for ((k, p) in parts.withIndex()) append(p.at(idx[k])) })
                produced++
                var k = parts.size - 1
                while (k >= 0) { idx[k]++; if (idx[k] < parts[k].count) break; idx[k] = 0; k-- }
            }
        }
    }

    /** IDM-style batch: each `*` in [template] is replaced by the counter [from]..[to], padded to [width] digits. */
    fun expandWildcard(template: String, from: Long, to: Long, width: Int = 0, step: Long = 1, max: Int = DEFAULT_MAX): List<String> {
        if (!template.contains('*')) throw PatternException("the address has no * placeholder")
        if (to < from || step <= 0) throw PatternException("bad range")
        if ((to - from) / step + 1 > max) throw PatternException("more than $max links")
        return generateSequence(from) { it + step }.takeWhile { it <= to }.map { template.replace("*", it.toString().padStart(width, '0')) }.toList()
    }

    /** IDM letter batch: `*` replaced by letters [from]..[to]. */
    fun expandWildcardLetters(template: String, from: Char, to: Char): List<String> {
        if (!template.contains('*') || to < from) throw PatternException("bad letter range")
        return (from..to).map { template.replace("*", it.toString()) }
    }

    /** Guesses a pattern from two sample URLs that differ in one number (first and last of a series). */
    fun inferFromSamples(first: String, last: String): String? {
        if (first.length > last.length + 12 || first == last) return null
        var p = 0
        while (p < first.length && p < last.length && first[p] == last[p]) p++
        var s = 0
        while (s < first.length - p && s < last.length - p && first[first.length - 1 - s] == last[last.length - 1 - s]) s++
        var start = p
        while (start > 0 && first[start - 1].isDigit()) start--
        var endA = first.length - s; var endB = last.length - s
        while (endA < first.length && first[endA].isDigit() && endB < last.length && last[endB].isDigit()) { endA++; endB++ }
        val a = first.substring(start, endA); val b = last.substring(start, endB)
        if (a.isEmpty() || b.isEmpty() || !a.all { it.isDigit() } || !b.all { it.isDigit() } || a.length > 18 || b.length > 18) return null
        if (a.toLong() >= b.toLong()) return null
        return first.substring(0, start).replace("[", "\\[").replace("{", "\\{") + "[$a-$b]" + first.substring(endA).replace("[", "\\[").replace("{", "\\{")
    }
}
