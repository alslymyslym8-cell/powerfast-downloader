package com.powerfast.parity.batch

import java.math.BigInteger

/**
 * Batch link patterns (B-0112, B-0113, B-0115): "https://host/file[001-120].zip", "[a-f]", "[1-9:2]" (step) and
 * "{red,green,blue}" lists. Numbers are BigInteger, so ranges beyond 64 bits work; leading zeros set the width.
 */
object BatchPattern {
    const val DEFAULT_CAP = 1000

    sealed interface Part {
        data class Text(val text: String) : Part
        data class Numbers(val from: BigInteger, val to: BigInteger, val step: BigInteger, val width: Int) : Part
        data class Letters(val from: Char, val to: Char, val step: Int) : Part
        data class Choice(val options: List<String>) : Part
    }

    class PatternError(message: String) : IllegalArgumentException(message)

    data class Preview(val total: BigInteger, val first: List<String>, val last: String?, val capped: Boolean, val cap: Int) {
        /** How many links will really be made. */
        val produced: Int get() = if (capped) cap else total.toInt()
    }

    private val range = Regex("""\[(\d+)-(\d+)(?::(\d+))?]|\[([A-Za-z])-([A-Za-z])(?::(\d+))?]|\{([^{}]*,[^{}]*)\}""")

    fun parse(pattern: String): List<Part> {
        val parts = ArrayList<Part>()
        var pos = 0
        for (m in range.findAll(pattern)) {
            if (m.range.first > pos) parts += Part.Text(pattern.substring(pos, m.range.first))
            val g = m.groupValues
            parts += when {
                g[1].isNotEmpty() -> {
                    val a = BigInteger(g[1]); val b = BigInteger(g[2])
                    val step = if (g[3].isEmpty()) BigInteger.ONE else BigInteger(g[3])
                    if (step.signum() <= 0) throw PatternError("step must be 1 or more")
                    val width = if (g[1].length > 1 && g[1].startsWith("0") || g[2].length > 1 && g[2].startsWith("0")) maxOf(g[1].length, g[2].length) else 0
                    Part.Numbers(a, b, step, width)
                }
                g[4].isNotEmpty() -> {
                    val a = g[4][0]; val b = g[5][0]
                    if (a.isUpperCase() != b.isUpperCase()) throw PatternError("letter range must use one case")
                    val step = if (g[6].isEmpty()) 1 else g[6].toIntOrNull() ?: throw PatternError("step too large")
                    if (step <= 0) throw PatternError("step must be 1 or more")
                    Part.Letters(a, b, step)
                }
                else -> Part.Choice(g[7].split(','))
            }
            pos = m.range.last + 1
        }
        if (pos < pattern.length) parts += Part.Text(pattern.substring(pos))
        return parts
    }

    fun hasPattern(pattern: String): Boolean = range.containsMatchIn(pattern)

    private fun size(p: Part): BigInteger = when (p) {
        is Part.Text -> BigInteger.ONE
        is Part.Numbers -> (p.to - p.from).abs() / p.step + BigInteger.ONE
        is Part.Letters -> BigInteger.valueOf((kotlin.math.abs(p.to - p.from) / p.step + 1).toLong())
        is Part.Choice -> BigInteger.valueOf(p.options.size.toLong())
    }

    private fun at(p: Part, i: BigInteger): String = when (p) {
        is Part.Text -> p.text
        is Part.Numbers -> {
            val v = if (p.to >= p.from) p.from + p.step * i else p.from - p.step * i
            v.toString().padStart(p.width, '0')
        }
        is Part.Letters -> (if (p.to >= p.from) p.from + p.step * i.toInt() else p.from - p.step * i.toInt()).toString()
        is Part.Choice -> p.options[i.toInt()]
    }

    fun count(parts: List<Part>): BigInteger = parts.fold(BigInteger.ONE) { acc, p -> acc * size(p) }

    /** The [index]-th link (the last range changes fastest), without building the whole list. */
    fun itemAt(parts: List<Part>, index: BigInteger): String {
        var rest = index
        val out = arrayOfNulls<String>(parts.size)
        for (i in parts.indices.reversed()) {
            val s = size(parts[i])
            out[i] = at(parts[i], rest % s)
            rest /= s
        }
        return out.joinToString("")
    }

    fun expand(pattern: String, cap: Int = DEFAULT_CAP): List<String> {
        val parts = parse(pattern)
        val n = count(parts).min(BigInteger.valueOf(cap.toLong())).toInt()
        return List(n) { itemAt(parts, BigInteger.valueOf(it.toLong())) }
    }

    fun preview(pattern: String, cap: Int = DEFAULT_CAP, show: Int = 3): Preview {
        val parts = parse(pattern)
        val total = count(parts)
        val capped = total > BigInteger.valueOf(cap.toLong())
        val produced = if (capped) cap else total.toInt()
        val first = List(minOf(show, produced)) { itemAt(parts, BigInteger.valueOf(it.toLong())) }
        val last = if (produced > show) itemAt(parts, BigInteger.valueOf((produced - 1).toLong())) else null
        return Preview(total, first, last, capped, cap)
    }
}

/** A batch add as one group or one download per link, with the 100-link selection cap and a skipped summary (B-0115, FDM-0097, FDM-0099). */
object BatchPlan {
    const val SELECTION_CAP = 100

    enum class SkipReason { DUPLICATE_IN_BATCH, ALREADY_IN_LIST, INVALID, OVER_CAP }
    data class Skipped(val url: String, val reason: SkipReason)
    data class Plan(val accepted: List<String>, val skipped: List<Skipped>, val groupFolder: String?) {
        val skippedByReason: Map<SkipReason, Int> get() = skipped.groupingBy { it.reason }.eachCount()
    }

    /** [groupName] non-null = one group: every file goes to a sub-folder with that name (B-0150). */
    fun plan(urls: List<String>, existing: Set<String>, groupName: String?, cap: Int = SELECTION_CAP, isValid: (String) -> Boolean): Plan {
        val accepted = ArrayList<String>(); val skipped = ArrayList<Skipped>(); val seen = HashSet<String>()
        for (raw in urls) {
            val u = raw.trim()
            if (u.isEmpty()) continue
            when {
                !isValid(u) -> skipped += Skipped(u, SkipReason.INVALID)
                !seen.add(u) -> skipped += Skipped(u, SkipReason.DUPLICATE_IN_BATCH)
                u in existing -> skipped += Skipped(u, SkipReason.ALREADY_IN_LIST)
                accepted.size >= cap -> skipped += Skipped(u, SkipReason.OVER_CAP)
                else -> accepted += u
            }
        }
        val folder = groupName?.trim()?.replace(Regex("""[\\/:*?"<>|\u0000-\u001f]"""), "_")?.trim('.', ' ')?.take(80)?.ifEmpty { null }
        return Plan(accepted, skipped, folder)
    }

    /** 'Load more' (FDM-0098): pages of a long link list. */
    fun <T> page(all: List<T>, loaded: Int, pageSize: Int = SELECTION_CAP): List<T> = all.subList(0, minOf(all.size, loaded + pageSize))
}
