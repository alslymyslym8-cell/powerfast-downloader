package com.powerfast.core.unique

import com.powerfast.core.util.Json
import java.io.File
import java.io.IOException
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import org.jsoup.Jsoup

/**
 * R22: visited pages kept whole, to be found again by any word they contained. Three files per page: facts, text and
 * the page. Old pages go first when the space is used up; pages the user keeps stay.
 */
class VisitArchive(private val dir: File, private val limitBytes: () -> Long) {
    data class Visit(val id: String, val url: String, val title: String, val at: Long, val bytes: Long, val keep: Boolean)
    class Hit(val visit: Visit, val around: String)

    init { dir.mkdirs() }

    private fun file(id: String, end: String): File { require(ID.matches(id)); return File(dir, id + end) }

    /** Saves the MHTML [page]; null = not saved, because it is private or nothing new. */
    @Synchronized
    fun add(url: String, title: String, page: ByteArray, now: Long, never: List<String> = emptyList()): Visit? {
        if (!allowed(url, never)) return null
        val html = Mhtml.parse(page).firstOrNull { it.mime == "text/html" } ?: return null
        val d = Jsoup.parse(java.io.ByteArrayInputStream(html.data), null, url)
        // A page with a password or card field may show private things.
        if (d.select("input[type=password], input[autocomplete^=cc-]").isNotEmpty()) return null
        d.select("script, style, noscript, template").remove()
        val text = d.body().text().take(200_000)
        if (text.length < 40) return null
        val old = list().firstOrNull { it.url == url }
        // The same page again on the same day replaces its older copy.
        if (old != null && !old.keep && now - old.at < 86_400_000L) remove(old.id)
        val id = "$now-${url.hashCode().toUInt().toString(16)}"
        file(id, ".txt").writeText(text)
        GZIPOutputStream(file(id, ".page").outputStream()).use { it.write(page) }
        val v = Visit(id, url, title.ifBlank { d.title() }.ifBlank { url }, now, file(id, ".page").length() + file(id, ".txt").length(), false)
        store(v)
        shrink(id)
        return v.takeIf { file(id, ".json").exists() }
    }

    /** Written last, so that a half-saved page is never listed. */
    private fun store(v: Visit) {
        val t = file(v.id, ".new")
        t.writeText(Json.stringify(mapOf("url" to v.url, "title" to v.title, "at" to v.at, "bytes" to v.bytes, "keep" to v.keep)))
        if (!t.renameTo(file(v.id, ".json"))) throw IOException("cannot write")
    }

    fun list(): List<Visit> = dir.listFiles().orEmpty().filter { it.name.endsWith(".json") }.mapNotNull { f ->
        runCatching { Json.parseObject(f.readText()).let { Visit(f.name.removeSuffix(".json"), it["url"].toString(), it["title"].toString(), (it["at"] as Number).toLong(), (it["bytes"] as Number).toLong(), it["keep"] == true) } }.getOrNull()
    }.sortedByDescending { it.at }

    /** Pages with all words of [query], the newest first. Arabic letter forms and accents do not matter. */
    fun search(query: String, max: Int = 100): List<Hit> {
        val words = plain(query).split(' ').filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        return list().asSequence().mapNotNull { v ->
            val text = runCatching { file(v.id, ".txt").readText() }.getOrDefault("")
            val p = plain(text)
            val head = plain(v.title + " " + v.url)
            if (words.any { it !in p && it !in head }) return@mapNotNull null
            val at = words.map { p.indexOf(it) }.filter { it >= 0 }.minOrNull() ?: 0
            // plain() keeps the length, so the place is the same in the original text.
            Hit(v, text.substring(maxOf(0, at - 60).coerceAtMost(text.length), minOf(text.length, at + 120)).trim())
        }.take(max).toList()
    }

    fun page(id: String): ByteArray = GZIPInputStream(file(id, ".page").inputStream()).use { it.readBytes() }
    @Synchronized fun keep(id: String, yes: Boolean) { list().firstOrNull { it.id == id }?.let { store(it.copy(keep = yes)) } }
    @Synchronized fun remove(id: String) { for (e in listOf(".json", ".txt", ".page", ".new")) file(id, e).delete() }
    @Synchronized fun clear() { dir.listFiles().orEmpty().forEach { it.delete() } }
    fun bytes(): Long = dir.listFiles().orEmpty().sumOf { it.length() }

    private fun shrink(newest: String) {
        val limit = limitBytes()
        var now = bytes()
        for (v in list().filter { !it.keep && it.id != newest }.reversed()) { if (now <= limit) return; remove(v.id); now -= v.bytes }
        if (now > limit) remove(newest)
    }

    companion object {
        private val ID = Regex("[0-9a-f-]{1,40}")

        fun allowed(url: String, never: List<String>): Boolean {
            val h = runCatching { java.net.URI(url).host?.lowercase() }.getOrNull() ?: return false
            return url.startsWith("http") && never.none { n -> n.trim().lowercase().removePrefix("www.").let { it.isNotEmpty() && (h == it || h.endsWith(".$it")) } }
        }

        /** One character for one character: lower case, no Arabic letter variants, no accents. */
        fun plain(s: String): String = buildString(s.length) {
            for (c in s) append(when (c) {
                'أ', 'إ', 'آ', 'ٱ' -> 'ا'; 'ى' -> 'ي'; 'ة' -> 'ه'
                in '\u00C0'..'\u024F' -> java.text.Normalizer.normalize(c.toString(), java.text.Normalizer.Form.NFD)[0].lowercaseChar()
                else -> if (c.isWhitespace()) ' ' else c.lowercaseChar()
            })
        }
    }
}

/** Answers the requests of a browser from a saved page only. Parts without an address (cid:) get a made-up one. */
class SavedParts(mhtml: ByteArray) {
    private val parts = HashMap<String, PagePart>()
    val start: String

    init {
        val all = Mhtml.parse(mhtml)
        start = (all.firstOrNull { it.mime == "text/html" } ?: throw IOException("the saved page is empty")).url
        for (p in all) {
            val q = if (p.mime == "text/html" || p.mime == "text/css") PagePart(p.url, p.id, p.mime, String(p.data, Charsets.UTF_8).replace("cid:", CID).toByteArray()) else p
            if (p.url.isNotEmpty()) parts.putIfAbsent(p.url.removePrefix("cid:").let { if (it != p.url) CID + it else it }.substringBefore('#'), q)
            p.id?.let { parts[CID + it] = q }
        }
    }

    fun get(url: String): PagePart? = parts[url.substringBefore('#')]

    private companion object { const val CID = "https://part.invalid/" }
}
