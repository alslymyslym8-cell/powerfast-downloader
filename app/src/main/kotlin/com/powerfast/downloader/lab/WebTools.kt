package com.powerfast.downloader.lab

import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.unique.Assistant
import com.powerfast.core.unique.ElementFinder
import com.powerfast.core.unique.SitePlugin
import com.powerfast.downloader.AppGraph
import com.powerfast.model.AddRequest
import com.powerfast.model.ConflictPolicy
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.jsoup.Jsoup

/** R14: a download link on a page is followed: when the page offers a new file behind it, the file is downloaded, also after a redesign. */
object Follow {
    data class Item(val page: String, val title: String, val print: String, val last: String, val checkedAt: Long, val lost: Boolean)

    private val _items = MutableStateFlow<List<Item>>(emptyList())
    val items: StateFlow<List<Item>> = _items

    fun start() {
        _items.value = Lab.list("follow").mapNotNull { m -> Item(m["page"] as? String ?: return@mapNotNull null, m["title"].toString(), m["print"].toString(), m["last"].toString(), (m["at"] as? Number)?.toLong() ?: 0, m["lost"] == true) }
        Lab.scope.launch {
            while (true) {
                delay(10 * 60_000L)
                if (Lab.unmetered()) for (i in _items.value) if (System.currentTimeMillis() - i.checkedAt > EVERY_MS) runCatching { look(i) }
            }
        }
    }

    private fun save(l: List<Item>) { _items.value = l; Lab.putList("follow", l.map { mapOf("page" to it.page, "title" to it.title, "print" to it.print, "last" to it.last, "at" to it.checkedAt, "lost" to it.lost) }) }

    /** The links of a page: text and address. */
    fun links(page: String): List<Pair<String, String>> = Lab.load(page).let { p -> Jsoup.parse(p.text, p.url).select("a[href]").map { it.text().ifBlank { it.attr("title") } to it.absUrl("href") }.filter { it.second.startsWith("http") }.distinctBy { it.second }.take(500) }

    fun add(page: String, link: Pair<String, String>) {
        val p = Lab.load(page)
        val print = ElementFinder.printOfLink(p.text, p.url, link.second) ?: throw IOException("the link is no longer on the page")
        save(_items.value.filter { it.page != page || it.last != link.second } + Item(page, link.first.ifBlank { link.second.substringAfterLast('/') }, print.toJson(), link.second, System.currentTimeMillis(), false))
    }

    fun remove(i: Item) = save(_items.value - i)

    /** True when a new file was found and added. */
    suspend fun look(i: Item): Boolean {
        val p = Lab.load(i.page)
        if (p.code !in 200..299) throw IOException("HTTP ${p.code}")
        val now = ElementFinder.findLink(p.text, p.url, ElementFinder.fromJson(i.print))
        val next = i.copy(checkedAt = System.currentTimeMillis(), lost = now == null)
        val new = now != null && now != i.last
        if (new) AppGraph.api.add(AddRequest(url = now!!, headers = mapOf("Referer" to i.page), onDuplicate = ConflictPolicy.SKIP))
        // The look of the found link replaces the old one, so small changes add up without losing it.
        save(_items.value.map { if (it == i) (if (now == null) next else next.copy(last = now, print = ElementFinder.printOfLink(p.text, p.url, now)?.toJson() ?: i.print)) else it })
        return new
    }

    private const val EVERY_MS = 12 * 3_600_000L
}

/** X20: site recipes with their own tests. */
object Recipes {
    data class Entry(val recipe: SitePlugin, val problem: String?, val testedAt: Long)

    private val _all = MutableStateFlow<List<Entry>?>(null)
    val all: StateFlow<List<Entry>?> = _all

    fun load(): List<Entry> = _all.value ?: Lab.list("recipes").mapNotNull { m -> runCatching { Entry(SitePlugin.parse(m["recipe"].toString()), m["problem"] as? String, (m["at"] as? Number)?.toLong() ?: 0) }.getOrNull() }.also { _all.value = it }

    private fun save(l: List<Entry>) { _all.value = l; Lab.putList("recipes", l.map { mapOf("recipe" to it.recipe.toJson(), "problem" to it.problem, "at" to it.testedAt) }) }

    /** A new recipe is kept only after it was tested once, so that its elements are known for later repairs. */
    fun add(text: String): Entry = test(SitePlugin.parse(text)).also { e -> save(load().filter { it.recipe.name != e.recipe.name } + e) }
    fun remove(e: Entry) = save(load().filter { it.recipe.name != e.recipe.name })
    fun forUrl(url: String): SitePlugin? = load().firstOrNull { it.recipe.handles(url) }?.recipe
    fun resolve(r: SitePlugin, url: String): String = r.resolve(url, Lab::page).url

    private fun probe(url: String): SitePlugin.File = Lab.request(TransportRequest(url, 0, 0)).execute().use { r ->
        if (r.code !in 200..299) throw IOException("HTTP ${r.code}")
        val name = r.header("Content-Disposition")?.let { Regex("filename=\"?([^\";]+)").find(it)?.groupValues?.get(1) } ?: java.net.URLDecoder.decode((r.finalUrl ?: url).substringBefore('?').substringAfterLast('/'), "UTF-8")
        SitePlugin.File(name, r.header("Content-Range")?.substringAfterLast('/')?.toLongOrNull() ?: r.header("Content-Length")?.toLongOrNull() ?: -1, r.header("Content-Type").orEmpty().startsWith("text/html"))
    }

    fun test(r: SitePlugin): Entry {
        val (bad, found) = r.check(Lab::page, ::probe)
        return Entry(if (found != null) r.copy(prints = r.prints + found.prints) else r, bad, System.currentTimeMillis())
    }

    fun testAll() = save(load().map { test(it.recipe) })

    /** First the app's own repair, then the assistant when one is set up. The old recipe stays when neither passes the test. */
    fun repair(e: Entry): Boolean {
        var fixed = e.recipe.healed(Lab::page)?.let(::test)?.takeIf { it.problem == null }
        if (fixed == null && Ask.ready) {
            var last: String? = null
            runCatching { e.recipe.resolve(e.recipe.test.url) { u -> Lab.page(u).also { last = it } } }
            val steps = SitePlugin.parseSteps(Ask.talk(e.recipe.repairQuestion(e.problem ?: "it does not work", last)))
            fixed = steps?.let { test(e.recipe.copy(steps = it, prints = emptyMap())) }?.takeIf { it.problem == null }
        }
        fixed?.let { f -> save(load().map { if (it.recipe.name == e.recipe.name) f else it }) }
        return fixed != null
    }
}

/** X26: the assistant of the user's choice; any service with the common chat interface works. */
object Ask {
    const val SERVICE = "https://api.openai.com/v1"
    const val SEARCH = "https://html.duckduckgo.com/html/?q={q}"
    val ready: Boolean get() = Lab.secret("ai_key").isNotEmpty() && Lab.get("ai_model").isNotEmpty()

    fun talk(m: List<Assistant.Message>): String {
        val root = Lab.get("ai_service").ifEmpty { SERVICE }.trimEnd('/')
        if (!root.startsWith("https://")) throw IOException("the address of the service must start with https")
        val r = Lab.load("$root/chat/completions", 4 shl 20, mapOf("Authorization" to "Bearer ${Lab.secret("ai_key")}", "Content-Type" to "application/json"), Assistant.request(Lab.get("ai_model"), m).toByteArray())
        return try { Assistant.answer(String(r.body)) } catch (e: com.powerfast.core.util.Json.ParseException) { throw IOException("HTTP ${r.code}") }
    }

    fun find(wish: String, onStep: (String) -> Unit): Assistant.Result = Assistant.find(
        wish, 8, ::talk,
        search = { q -> Lab.load(Lab.get("ai_search").ifEmpty { SEARCH }.replace("{q}", java.net.URLEncoder.encode(q, "UTF-8"))).let { Assistant.hits(it.text, it.url) } },
        open = { u -> if (!public(u)) throw IOException("this address is not on the public web"); Lab.load(u, 2 shl 20).text },
        onStep = onStep,
    )

    /** The assistant must not be led into the home network by a page. */
    private fun public(u: String): Boolean = runCatching { java.net.InetAddress.getAllByName(java.net.URI(u).host).none { it.isSiteLocalAddress || it.isLoopbackAddress || it.isLinkLocalAddress || it.isAnyLocalAddress } }.getOrDefault(false)
}
