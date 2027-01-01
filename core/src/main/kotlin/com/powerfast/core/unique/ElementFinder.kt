package com.powerfast.core.unique

import com.powerfast.core.util.Json
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * R14: remembers what an element of a page looks like and finds it again after the page was redesigned: the most
 * similar element wins when it is similar enough and clearly better than the second.
 */
object ElementFinder {
    data class Print(
        val tag: String, val text: String, val id: String, val classes: List<String>, val attributes: Map<String, String>,
        val path: List<String>, val parentText: String, val neighbours: List<String>,
    ) {
        fun toJson(): String = Json.stringify(mapOf("tag" to tag, "text" to text, "id" to id, "classes" to classes, "attributes" to attributes, "path" to path, "parentText" to parentText, "neighbours" to neighbours))
    }

    fun fromJson(s: String): Print = Json.parseObject(s).let { o ->
        fun list(k: String) = (o[k] as? List<*>)?.map { it.toString() }.orEmpty()
        Print(o["tag"].toString(), o["text"]?.toString().orEmpty(), o["id"]?.toString().orEmpty(), list("classes"), (o["attributes"] as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value.toString() }.orEmpty(), list("path"), o["parentText"]?.toString().orEmpty(), list("neighbours"))
    }

    fun print(e: Element): Print = Print(
        e.tagName(), e.text().take(200), e.id(), e.classNames().toList().take(20),
        e.attributes().associate { it.key to it.value.take(300) }.filterKeys { it != "class" && it != "id" && it != "style" },
        e.parents().map { it.tagName() }.reversed(), e.parent()?.text().orEmpty().take(200),
        e.parent()?.children()?.map { it.tagName() }.orEmpty().take(30),
    )

    /** The link on [html] whose address is [href], as a print; used when the user picks a link. */
    fun printOfLink(html: String, base: String, href: String): Print? {
        val d = Jsoup.parse(html, base)
        return d.select("a[href]").firstOrNull { it.absUrl("href").substringBefore('#') == href.substringBefore('#') }?.let(::print)
    }

    class Hit(val element: Element, val score: Double)

    fun find(d: Document, p: Print, least: Double = 0.55): Hit? {
        val all = d.getElementsByTag(p.tag).map { Hit(it, score(print(it), p)) }.sortedByDescending { it.score }
        val best = all.firstOrNull() ?: return null
        if (best.score < least) return null
        val second = all.getOrNull(1)
        // Two equally good elements with different targets: better no answer than a wrong one.
        if (second != null && best.score - second.score < 0.02 && best.element.attr("href") != second.element.attr("href")) return null
        return best
    }

    fun findLink(html: String, base: String, p: Print): String? = find(Jsoup.parse(html, base), p)?.element?.absUrl("href")?.takeIf { it.startsWith("http") }

    private fun score(a: Print, b: Print): Double {
        var sum = 0.0; var weight = 0.0
        fun add(w: Double, v: Double) { sum += w * v; weight += w }
        // Version numbers change with every release: they are compared as "some number".
        fun norm(s: String) = s.lowercase().replace(Regex("\\d+"), "0")
        if (b.text.isNotEmpty() || a.text.isNotEmpty()) add(3.0, alike(norm(a.text), norm(b.text)))
        if (b.id.isNotEmpty()) add(1.5, if (a.id == b.id) 1.0 else 0.0)
        if (b.classes.isNotEmpty()) add(1.5, overlap(a.classes, b.classes))
        b.attributes["href"]?.let { add(3.0, alike(norm(path(a.attributes["href"].orEmpty())), norm(path(it)))) }
        val rest = b.attributes.filterKeys { it != "href" }
        if (rest.isNotEmpty()) add(1.0, rest.count { a.attributes[it.key] == it.value }.toDouble() / rest.size)
        add(1.0, alike(a.path.joinToString(" "), b.path.joinToString(" ")))
        if (b.parentText.isNotEmpty()) add(1.0, alike(norm(a.parentText), norm(b.parentText)))
        add(0.5, overlap(a.neighbours, b.neighbours))
        return sum / weight
    }

    private fun path(u: String) = u.substringAfter("://").substringBefore('?')
    private fun overlap(a: List<String>, b: List<String>): Double { val x = a.toSet(); val y = b.toSet(); return if (x.isEmpty() && y.isEmpty()) 1.0 else x.intersect(y).size.toDouble() / x.union(y).size }

    /** 1 = the same, 0 = nothing in common (Dice coefficient of letter pairs). */
    fun alike(a: String, b: String): Double {
        if (a == b) return 1.0
        if (a.length < 2 || b.length < 2) return 0.0
        val m = HashMap<String, Int>()
        for (i in 0 until a.length - 1) m.merge(a.substring(i, i + 2), 1, Int::plus)
        var hit = 0
        for (i in 0 until b.length - 1) { val k = b.substring(i, i + 2); val n = m[k] ?: 0; if (n > 0) { hit++; m[k] = n - 1 } }
        return 2.0 * hit / (a.length + b.length - 2)
    }
}
