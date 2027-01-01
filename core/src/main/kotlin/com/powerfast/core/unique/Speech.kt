package com.powerfast.core.unique

/** R17: what was said and when; becomes subtitles and can be searched. */
object Speech {
    data class Word(val text: String, val fromMs: Long, val toMs: Long)
    data class Line(val text: String, val fromMs: Long, val toMs: Long)

    /** Lines of readable length: a new one after a pause, after 42 letters, or after 6 seconds. */
    fun lines(words: List<Word>): List<Line> {
        val o = ArrayList<Line>()
        var now = ArrayList<Word>()
        fun end() { if (now.isNotEmpty()) { o += Line(now.joinToString(" ") { it.text }, now.first().fromMs, now.last().toMs); now = ArrayList() } }
        for (w in words) {
            if (now.isNotEmpty() && (w.fromMs - now.last().toMs > 700 || now.sumOf { it.text.length + 1 } + w.text.length > 42 || w.toMs - now.first().fromMs > 6_000)) end()
            now += w
        }
        end()
        // Very short lines stay a little longer on the screen, never into the next one.
        return o.mapIndexed { i, l -> val next = o.getOrNull(i + 1)?.fromMs ?: Long.MAX_VALUE; l.copy(toMs = maxOf(l.toMs, minOf(l.fromMs + 1_000, next))) }
    }

    fun srt(lines: List<Line>): String {
        fun t(ms: Long) = "%02d:%02d:%02d,%03d".format(java.util.Locale.ROOT, ms / 3_600_000, ms / 60_000 % 60, ms / 1000 % 60, ms % 1000)
        return lines.withIndex().joinToString("\n") { (i, l) -> "${i + 1}\n${t(l.fromMs)} --> ${t(l.toMs)}\n${l.text}\n" }
    }

    /** One line per word; kept in the app for the search. */
    fun store(words: List<Word>): String = words.joinToString("\n") { "${it.fromMs} ${it.toMs} ${it.text}" }
    fun load(text: String): List<Word> = text.lines().mapNotNull { l -> val p = l.split(' ', limit = 3); if (p.size == 3) Word(p[2], p[0].toLongOrNull() ?: return@mapNotNull null, p[1].toLongOrNull() ?: return@mapNotNull null) else null }

    /** Letters that are written in several ways count as one: case, accents, Arabic vowel signs, forms of alef, ya and ta. */
    fun fold(s: String): String = java.text.Normalizer.normalize(s.lowercase(), java.text.Normalizer.Form.NFD).filter { it.category != CharCategory.NON_SPACING_MARK && it != '\u0640' }
        .replace(Regex("[أإآٱ]"), "ا").replace('ى', 'ي').replace('ة', 'ه').filter { it.isLetterOrDigit() }

    /** Times at which [phrase] is said, with the words around it. */
    fun find(words: List<Word>, phrase: String): List<Line> {
        val q = phrase.split(Regex("\\s+")).map(::fold).filter { it.isNotEmpty() }
        if (q.isEmpty()) return emptyList()
        val f = words.map { fold(it.text) }
        return (0..words.size - q.size).filter { i -> q.indices.all { k -> if (k == q.size - 1) f[i + k].startsWith(q[k]) else f[i + k] == q[k] } }
            .map { i -> Line(words.subList(maxOf(0, i - 4), minOf(words.size, i + q.size + 5)).joinToString(" ") { it.text }, words[i].fromMs, words[i + q.size - 1].toMs) }
    }
}
