package com.powerfast.downloader.ui.add

import com.powerfast.core.ops.LinkListParser

/** TC-00744. Accept file[001-120].jpg, img[a-f].png, or a star plus a separate range. */
internal object BatchPattern {
    private val range = Regex("""\[([0-9]+|[A-Za-z])-([0-9]+|[A-Za-z])]""")
    private const val MAX_LINKS = 10_000

    fun expand(input: String, starRange: String): List<String>? {
        val pattern = input.trim()
        val matches = range.findAll(pattern).toList()
        val match = if (starRange.isBlank()) matches.singleOrNull() ?: return null
            else range.matchEntire("[" + starRange.trim() + "]") ?: return null
        val template = if (starRange.isBlank()) pattern.replaceRange(match.range, "*") else pattern
        if (template.count { it == '*' } != 1) return null
        val (left, right) = match.destructured
        val numbers = left.all(Char::isDigit) && right.all(Char::isDigit)
        val first: Long
        val last: Long
        if (numbers) {
            first = left.toLongOrNull() ?: return null
            last = right.toLongOrNull() ?: return null
        } else {
            if (left.length != 1 || right.length != 1 ||
                !(left[0] in 'a'..'z' && right[0] in 'a'..'z' || left[0] in 'A'..'Z' && right[0] in 'A'..'Z')) return null
            first = left[0].code.toLong()
            last = right[0].code.toLong()
        }
        if (last < first || last - first >= MAX_LINKS) return null
        val width = if (left.startsWith('0') && left.length > 1) left.length else 1
        val longestBytes = template.toByteArray(Charsets.UTF_8).size.toLong() + maxOf(left.length, right.length)
        if ((last - first + 1) * longestBytes > 8L * 1024 * 1024) return null
        if (!LinkListParser.isUrl(template.replace("*", left))) return null
        return (first..last).map { i ->
            template.replace("*", if (numbers) i.toString().padStart(width, '0') else i.toInt().toChar().toString())
        }
    }
}
