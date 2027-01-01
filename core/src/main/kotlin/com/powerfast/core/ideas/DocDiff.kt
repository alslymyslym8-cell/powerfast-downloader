package com.powerfast.core.ideas

import java.io.IOException
import java.io.InputStream
import java.util.zip.ZipInputStream

/** Idea 13: what is different in the new version of a document, in words a person can read in two seconds. */
object DocDiff {
    /** [page] counts from 1; 0 = unknown. */
    data class Change(val before: String, val after: String, val page: Int)
    data class Result(val changes: List<Change>, val addedWords: Int, val removedWords: Int, val samePercent: Int) { val same: Boolean get() = changes.isEmpty() }

    const val PAGE = '\u000C'

    private class Word(val text: String, val page: Int) { val key = com.powerfast.core.unique.Speech.fold(text).ifEmpty { text } }

    private fun words(t: String): List<Word> {
        var page = 1
        val out = ArrayList<Word>()
        t.split(PAGE).forEach { p -> p.split(Regex("\\s+")).forEach { if (it.isNotEmpty()) out += Word(it, page) }; page++ }
        return if (PAGE in t) out else out.map { Word(it.text, 0) }
    }

    fun compare(old: String, new: String): Result {
        val a = words(old); val b = words(new)
        val runs = ArrayList<IntArray>() // a from, a to, b from, b to
        diff(a.map { it.key }, b.map { it.key }, 0, a.size, 0, b.size, runs, 0)
        // Changes with one or two equal words between them read better as one.
        val joined = ArrayList<IntArray>()
        for (r in runs.sortedBy { it[2] * 1_000_000L + it[0] }) {
            val l = joined.lastOrNull()
            if (l != null && r[0] - l[1] <= 2 && r[2] - l[3] <= 2 && r[0] >= l[1]) { l[1] = r[1]; l[3] = r[3] } else joined += r.clone()
        }
        val removed = runs.sumOf { it[1] - it[0] }; val added = runs.sumOf { it[3] - it[2] }
        fun text(w: List<Word>, from: Int, to: Int): String {
            if (from == to) return ""
            val a0 = maxOf(0, from - 3); val z = minOf(w.size, to + 2)
            val s = w.subList(a0, z).joinToString(" ") { it.text }
            return if (s.length > 160) s.take(157) + "…" else s
        }
        val changes = joined.map { r -> Change(text(a, r[0], r[1]), text(b, r[2], r[3]), b.getOrNull(minOf(r[2], b.size - 1))?.page ?: 0) }
        return Result(changes, added, removed, if (a.isEmpty() && b.isEmpty()) 100 else ((a.size - removed) * 200 / (a.size + b.size)).coerceIn(0, 100))
    }

    /** Splits at words that are unique on both sides (patience), and compares small rests exactly. */
    private fun diff(a: List<String>, b: List<String>, a0: Int, a1: Int, b0: Int, b1: Int, out: MutableList<IntArray>, depth: Int) {
        var i = a0; var j = b0; var p = a1; var q = b1
        while (i < p && j < q && a[i] == b[j]) { i++; j++ }
        while (i < p && j < q && a[p - 1] == b[q - 1]) { p--; q-- }
        if (i == p && j == q) return
        if (i == p || j == q) { out += intArrayOf(i, p, j, q); return }
        if ((p - i).toLong() * (q - j) <= 4_000_000L) return exact(a, b, i, p, j, q, out)
        // Runs of four words are nearly always unique, single words rarely are.
        fun marks(w: List<String>, from: Int, to: Int): Map<List<String>, Int> { val m = HashMap<List<String>, Int>(); for (k in from..to - 4) { val g = w.subList(k, k + 4); m[g] = if (g in m) -1 else k }; return m.filterValues { it >= 0 } }
        val mb = marks(b, j, q)
        val both = if (depth > 20) emptyList() else marks(a, i, p).mapNotNull { (g, x) -> mb[g]?.let { x to it } }.sortedBy { it.first }
        if (both.isEmpty()) { out += intArrayOf(i, p, j, q); return }
        // The longest chain that rises on both sides.
        val tails = ArrayList<Int>(); val back = IntArray(both.size) { -1 }
        for (k in both.indices) {
            var lo = 0; var hi = tails.size
            while (lo < hi) { val m = (lo + hi) / 2; if (both[tails[m]].second < both[k].second) lo = m + 1 else hi = m }
            if (lo > 0) back[k] = tails[lo - 1]
            if (lo == tails.size) tails += k else tails[lo] = k
        }
        val chain = ArrayList<Pair<Int, Int>>(); var k = tails.last()
        while (k >= 0) { chain += both[k]; k = back[k] }
        var x = i; var y = j
        for ((u, v) in chain.asReversed()) { if (u < x || v < y) continue; diff(a, b, x, u, y, v, out, depth + 1); x = u + 4; y = v + 4 }
        diff(a, b, x, p, y, q, out, depth + 1)
    }

    private fun exact(a: List<String>, b: List<String>, a0: Int, a1: Int, b0: Int, b1: Int, out: MutableList<IntArray>) {
        val n = a1 - a0; val m = b1 - b0
        val l = Array(n + 1) { IntArray(m + 1) }
        for (i in n - 1 downTo 0) for (j in m - 1 downTo 0) l[i][j] = if (a[a0 + i] == b[b0 + j]) l[i + 1][j + 1] + 1 else maxOf(l[i + 1][j], l[i][j + 1])
        var i = 0; var j = 0
        while (i < n || j < m) {
            if (i < n && j < m && a[a0 + i] == b[b0 + j]) { i++; j++; continue }
            val i0 = i; val j0 = j
            while (i < n || j < m) { if (i < n && j < m && a[a0 + i] == b[b0 + j]) break; if (j < m && (i == n || l[i][j + 1] >= l[i + 1][j])) j++ else i++ }
            out += intArrayOf(a0 + i0, a0 + i, b0 + j0, b0 + j)
        }
    }

    // ---- text of a document ----

    fun readable(name: String): Boolean = name.substringAfterLast('.', "").lowercase() in KINDS

    /** Null when there is no text to compare, for example a scan. */
    fun text(name: String, reader: com.powerfast.core.unique.RangeReader, open: () -> InputStream): String? {
        val t = when (name.substringAfterLast('.', "").lowercase()) {
            "pdf" -> PdfFile(reader).text()
            "docx" -> office(open(), Regex("word/(document|footnotes)\\.xml"), "</w:p>")
            "pptx" -> office(open(), Regex("ppt/slides/slide\\d+\\.xml"), "</a:p>")
            "odt", "odp" -> office(open(), Regex("content\\.xml"), "</text:p>")
            "html", "htm" -> org.jsoup.Jsoup.parse(plain(open())).text()
            in KINDS -> plain(open())
            else -> return null
        }
        return t.takeIf { x -> x.count { it.isLetterOrDigit() } > 20 }
    }

    private fun plain(i: InputStream): String = i.use { s -> String(limited(s), Charsets.UTF_8) }.removePrefix("\uFEFF")
    private fun limited(s: InputStream): ByteArray { val o = java.io.ByteArrayOutputStream(); val b = ByteArray(64 * 1024); while (true) { val n = s.read(b); if (n < 0) return o.toByteArray(); o.write(b, 0, n); if (o.size() > MAX) throw IOException("the document is too large") } }

    private fun office(i: InputStream, part: Regex, paragraph: String): String {
        val found = java.util.TreeMap<Int, String>()
        ZipInputStream(i).use { z ->
            while (true) {
                val e = z.nextEntry ?: break
                if (!part.matches(e.name)) continue
                found[Regex("\\d+").find(e.name)?.value?.toInt() ?: found.size] = String(limited(z), Charsets.UTF_8)
                    .replace(paragraph, "$paragraph\n").replace(Regex("<(w:tab|w:br|text:s|text:tab|text:line-break)[^>]*>"), " ").replace(Regex("<[^>]*>"), "")
                    .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&")
            }
        }
        return found.values.joinToString(PAGE.toString())
    }

    private val KINDS = setOf("pdf", "docx", "pptx", "odt", "odp", "txt", "md", "csv", "html", "htm", "srt", "vtt", "json", "xml", "log", "tex")
    private const val MAX = 24 shl 20
}
