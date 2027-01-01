package com.powerfast.core.unique

import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.net.URI
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import org.jsoup.Jsoup
import org.jsoup.nodes.Document

/** A saved website in one standard WARC file (ISO 28500) with a small index beside it; other archive tools can read it. */
class WebArchive(private val dir: File) : Closeable {
    class Saved(val url: String, val status: Int, val type: String, val offset: Long, val length: Long)
    class Page(val url: String, val status: Int, val type: String, val headers: List<Pair<String, String>>, val body: ByteArray)

    val warc = File(dir.apply { mkdirs() }, "site.warc.gz")
    private val list = File(dir, "site.index")
    private val index = ConcurrentHashMap<String, Saved>()
    private val file: RandomAccessFile

    init {
        if (list.exists()) list.readLines().forEach { l -> l.split('\t').takeIf { it.size == 5 }?.let { f -> runCatching { Saved(f[0], f[1].toInt(), f[2], f[3].toLong(), f[4].toLong()) }.getOrNull()?.let { index[key(it.url)] = it } } }
        file = RandomAccessFile(warc, "rw")
        // A record cut by a stop is not in the index: it is written over.
        file.setLength(minOf(file.length(), index.values.maxOfOrNull { it.offset + it.length } ?: 0))
        if (file.length() == 0L) append("warcinfo", null, "application/warc-fields", "software: PowerFast\r\nformat: WARC File Format 1.1\r\n".toByteArray())
    }

    val urls: List<Saved> get() = index.values.toList()
    val size: Long get() = warc.length()
    fun has(url: String) = index.containsKey(key(url))

    @Synchronized
    private fun append(type: String, url: String?, mime: String, block: ByteArray): Pair<Long, Long> {
        val at = file.length()
        val o = ByteArrayOutputStream()
        GZIPOutputStream(o).use { g ->
            g.write(("WARC/1.1\r\nWARC-Type: $type\r\nWARC-Record-ID: <urn:uuid:${UUID.randomUUID()}>\r\nWARC-Date: ${Instant.now().epochSecond.let(Instant::ofEpochSecond)}\r\n" +
                (if (url != null) "WARC-Target-URI: $url\r\n" else "") + "Content-Type: $mime\r\nContent-Length: ${block.size}\r\n\r\n").toByteArray())
            g.write(block)
            g.write("\r\n\r\n".toByteArray())
        }
        file.seek(at)
        file.write(o.toByteArray())
        return at to o.size().toLong()
    }

    fun put(p: Page) {
        val url = p.url.substringBefore('#')
        require('\t' !in url && '\n' !in url && '\r' !in url)
        fun clean(s: String) = s.replace(Regex("[\\r\\n\\t]"), " ")
        // The body is stored as it is read, so the headers about its packing no longer apply.
        val head = "HTTP/1.1 ${p.status} OK\r\n" + p.headers.filter { it.first.lowercase() !in DROP }.joinToString("") { "${clean(it.first)}: ${clean(it.second)}\r\n" } + "Content-Length: ${p.body.size}\r\n\r\n"
        val (at, n) = append("response", url, "application/http; msgtype=response", head.toByteArray() + p.body)
        val s = Saved(url, p.status, clean(p.type).substringBefore(';').trim().lowercase(), at, n)
        synchronized(list) { list.appendText("${s.url}\t${s.status}\t${s.type}\t${s.offset}\t${s.length}\n") }
        index[key(url)] = s
    }

    fun get(url: String): Page? {
        val s = index[key(url)] ?: return null
        val raw = ByteArray(s.length.toInt())
        synchronized(this) { file.seek(s.offset); file.readFully(raw) }
        val b = GZIPInputStream(raw.inputStream()).readBytes()
        fun end(from: Int): Int { for (i in from until b.size - 3) if (b[i] == 13.toByte() && b[i + 1] == 10.toByte() && b[i + 2] == 13.toByte() && b[i + 3] == 10.toByte()) return i; throw IOException("damaged record") }
        val a = end(0) + 4
        val h = end(a)
        val headers = String(b, a, h - a, Charsets.ISO_8859_1).split("\r\n").drop(1).filter { ':' in it }.map { it.substringBefore(':') to it.substringAfter(':').trim() }
        return Page(s.url, s.status, s.type, headers, b.copyOfRange(h + 4, b.size - 4))
    }

    /** Like [get], and follows a saved redirect. */
    fun open(url: String): Page? {
        var p = get(url)
        for (i in 0 until 5) { if (p == null || p.status !in 300..399) return p; p = p.headers.firstOrNull { it.first.equals("location", true) }?.let { get(it.second) } }
        return p
    }

    override fun close() = file.close()

    companion object {
        // Logins never go into an archive that may be shared.
        private val DROP = setOf("content-encoding", "transfer-encoding", "content-length", "set-cookie", "set-cookie2", "connection")
        fun key(url: String): String = url.substringBefore('#').let { u -> runCatching { URI(u) }.getOrNull()?.let { if (it.rawPath.isNullOrEmpty() && it.rawQuery == null) "$u/" else u } ?: u }.replaceFirst("http://", "https://").replaceFirst("://www.", "://")
        fun id(url: String) = MessageDigest.getInstance("SHA-256").digest(url.toByteArray()).take(8).joinToString("") { "%02x".format(it) }
    }
}

/**
 * The rules of a running grab (X24). They are plain text and are read again before every address:
 * `- text` leaves out, `+ text` takes only what matches, `*` stands for anything; `delay 500`, `parallel 2`, `depth 3`, `pages 500`.
 */
class GrabRules(text: String) {
    private val out = ArrayList<Regex>()
    private val only = ArrayList<Regex>()
    var delayMs = 300L; private set
    var parallel = 2; private set
    var depth = 3; private set
    var pages = 300; private set
    val mistakes = ArrayList<String>()

    init {
        for (raw in text.lines()) {
            val l = raw.trim()
            if (l.isEmpty() || l.startsWith("#")) continue
            val word = l.substringBefore(' ')
            val rest = l.substringAfter(' ', "").trim()
            fun number(max: Int): Int? = rest.toIntOrNull()?.takeIf { it in 0..max } ?: run { mistakes += l; null }
            when {
                l.startsWith("-") && l.length > 1 -> out += pattern(l.drop(1).trim())
                l.startsWith("+") && l.length > 1 -> only += pattern(l.drop(1).trim())
                word == "delay" -> number(60_000)?.let { delayMs = it.toLong() }
                word == "parallel" -> number(6)?.let { parallel = it } // 0 = pause
                word == "depth" -> number(50)?.let { depth = it }
                word == "pages" -> number(20_000)?.let { pages = it }
                else -> mistakes += l
            }
        }
    }

    private fun pattern(s: String) = Regex(s.split('*').joinToString(".*") { Regex.escape(it) }, RegexOption.IGNORE_CASE)
    fun allows(url: String) = out.none { it.containsMatchIn(url) } && (only.isEmpty() || only.any { it.containsMatchIn(url) })
}

/** Saves the pages of one site and everything they show. Stops and goes on where it was: saved pages are not fetched again. */
class SiteGrab(
    private val start: String,
    private val archive: WebArchive,
    private val rules: () -> String,
    private val fetch: (String) -> WebArchive.Page,
    private val sleep: (Long) -> Unit = Thread::sleep,
) {
    data class Progress(val saved: Int, val waiting: Int, val failed: Int, val skipped: Int, val now: String)

    private class Job(val url: String, val depth: Int, val page: Boolean)

    private val queue = ArrayDeque<Job>()
    private val seen = HashSet<String>()
    private var busy = 0
    private var saved = 0
    private var failed = 0
    private var skipped = 0
    private var pages = 0
    private var nextAt = 0L
    private val host = URI(start).host.removePrefix("www.")
    private val lock = Object()
    private var robots: List<String> = emptyList()
    @Volatile var stopped = false

    fun run(onProgress: (Progress) -> Unit) {
        robots = runCatching { fetch(URI(start).resolve("/robots.txt").toString()) }.getOrNull()?.takeIf { it.status == 200 }?.let { closed(String(it.body)) }.orEmpty()
        add(Job(start, 0, true))
        val workers = (0 until 6).map { n -> Thread({ work(n, onProgress) }, "pf-grab-$n").apply { isDaemon = true; start() } }
        workers.forEach { it.join() }
    }

    private fun add(j: Job) { synchronized(lock) { if (seen.add(WebArchive.key(j.url))) { queue += j; lock.notifyAll() } } }

    private fun work(n: Int, onProgress: (Progress) -> Unit) {
        while (!stopped) {
            val r = GrabRules(rules())
            val j = synchronized(lock) {
                if (queue.isEmpty() && busy == 0) { lock.notifyAll(); return }
                if (queue.isEmpty() || n >= r.parallel) { lock.wait(500); null } else {
                    // What a page shows comes before the next page, so a stopped grab has whole pages.
                    val i = queue.indexOfFirst { !it.page }.coerceAtLeast(0)
                    queue.removeAt(i).also { busy++ }
                }
            } ?: continue
            try {
                // Rules are applied here and not when a link is found: a new rule also cleans the waiting list.
                if (!r.allows(j.url) || (j.page && (j.depth > r.depth || pages >= r.pages)) || robots.any { pathOf(j.url).startsWith(it) && sameSite(j.url) }) { synchronized(lock) { skipped++ }; continue }
                one(j, r)
            } catch (e: IOException) {
                synchronized(lock) { failed++ }
            } catch (e: IllegalArgumentException) {
                synchronized(lock) { failed++ }
            } finally {
                onProgress(synchronized(lock) { busy--; lock.notifyAll(); Progress(saved, queue.size, failed, skipped, j.url) })
            }
        }
    }

    private fun one(j: Job, r: GrabRules) {
        val old = archive.open(j.url)
        val p = old ?: load(j.url, r.delayMs)
        if (p.status !in 200..299) throw IOException("HTTP ${p.status}")
        if (old == null) {
            if (!archive.has(p.url)) archive.put(p)
            if (WebArchive.key(p.url) != WebArchive.key(j.url)) archive.put(WebArchive.Page(j.url, 302, "", listOf("Location" to p.url), ByteArray(0)))
        }
        synchronized(lock) { saved++; if (j.page) pages++ }
        val type = p.type.substringBefore(';').trim().lowercase()
        if (j.page && sameSite(p.url) && (type == "text/html" || type == "application/xhtml+xml")) {
            val d = Jsoup.parse(p.body.inputStream(), null, p.url)
            shown(d).forEach { add(Job(it, j.depth, false)) }
            d.select("a[href], area[href]").map { it.absUrl("href").substringBefore('#') }.filter { it.startsWith("http") && sameSite(it) }.forEach { add(Job(it, j.depth + 1, true)) }
        } else if (type == "text/css") {
            cssUrls(String(p.body), p.url).forEach { add(Job(it, j.depth, false)) }
        }
    }

    private fun load(url: String, delay: Long): WebArchive.Page {
        val wait = synchronized(lock) { val now = System.currentTimeMillis(); val at = maxOf(now, nextAt); nextAt = at + delay; at - now }
        if (wait > 0) sleep(wait)
        return fetch(url)
    }

    private fun sameSite(u: String) = runCatching { URI(u).host?.removePrefix("www.") == host }.getOrDefault(false)
    private fun pathOf(u: String) = runCatching { URI(u).rawPath }.getOrNull().orEmpty().ifEmpty { "/" }

    companion object {
        /** Everything a page needs to look right. */
        fun shown(d: Document): List<String> {
            val o = LinkedHashSet<String>()
            d.select("img[src], script[src], source[src], video[src], audio[src], iframe[src], embed[src], input[type=image][src]").forEach { o += it.absUrl("src") }
            d.select("link[href]").filter { l -> l.attr("rel").lowercase().split(' ').any { it in setOf("stylesheet", "icon", "preload", "apple-touch-icon", "manifest") } }.forEach { o += it.absUrl("href") }
            d.select("video[poster]").forEach { o += it.absUrl("poster") }
            d.select("[srcset]").forEach { e -> e.attr("srcset").split(Regex(",\\s+")).forEach { s -> resolve(e.baseUri(), s.trim().substringBefore(' '))?.let { o += it } } }
            d.select("style").forEach { o += cssUrls(it.data(), d.location()) }
            d.select("[style]").forEach { o += cssUrls(it.attr("style"), d.location()) }
            return o.filter { it.startsWith("http") }.map { it.substringBefore('#') }
        }

        fun cssUrls(css: String, base: String): List<String> =
            (Regex("url\\(\\s*['\"]?([^'\")]+)['\"]?\\s*\\)").findAll(css) + Regex("@import\\s+['\"]([^'\"]+)['\"]").findAll(css)).mapNotNull { resolve(base, it.groupValues[1].trim()) }.filter { it.startsWith("http") }.toList()

        private fun resolve(base: String, s: String): String? = if (s.isEmpty() || s.startsWith("data:")) null else runCatching { URI(base).resolve(s.replace(" ", "%20")).toString() }.getOrNull()

        /** Paths that robots.txt closes for every program. */
        fun closed(txt: String): List<String> {
            val o = ArrayList<String>()
            var mine = false; var agents = false
            for (raw in txt.lines()) {
                val l = raw.substringBefore('#').trim()
                val k = l.substringBefore(':').trim().lowercase(); val v = l.substringAfter(':', "").trim()
                if (k == "user-agent") { if (!agents) mine = false; agents = true; if (v == "*") mine = true } else if (k.isNotEmpty()) { agents = false; if (mine && k == "disallow" && v.startsWith("/") && '*' !in v) o += v.removeSuffix("$") }
            }
            return o
        }
    }
}

/** X10: how well a saved page matches the page on the site now. */
object SaveCheck {
    class Report(val url: String, val textPercent: Int, val missing: List<String>, val picturePercent: Int? = null) {
        val score: Int get() = listOfNotNull(textPercent, picturePercent).plus(if (missing.isEmpty()) 100 else maxOf(0, 100 - missing.size * 10)).average().toInt()
    }

    fun page(archive: WebArchive, live: WebArchive.Page, picturePercent: Int? = null): Report {
        val saved = archive.open(live.url)
        val now = Jsoup.parse(live.body.inputStream(), null, live.url)
        val text = if (saved == null) 0 else words(Jsoup.parse(saved.body.inputStream(), null, live.url).text(), now.text())
        return Report(live.url, text, SiteGrab.shown(now).filter { !archive.has(it) }, picturePercent)
    }

    /** Percent of words that both texts have in the same order. */
    fun words(a: String, b: String): Int {
        val x = a.split(Regex("\\s+")).filter { it.isNotEmpty() }.take(4000)
        val y = b.split(Regex("\\s+")).filter { it.isNotEmpty() }.take(4000)
        if (x.isEmpty() && y.isEmpty()) return 100
        var row = IntArray(y.size + 1)
        for (w in x) { val n = IntArray(y.size + 1); for (j in y.indices) n[j + 1] = if (w == y[j]) row[j] + 1 else maxOf(n[j], row[j + 1]); row = n }
        return 200 * row[y.size] / (x.size + y.size)
    }

    /** Percent of points with nearly the same colour; both pictures have the size [width] x rows, as ARGB. */
    fun picture(a: IntArray, b: IntArray, width: Int): Int {
        val n = maxOf(a.size, b.size)
        if (n == 0) return 100
        var same = 0
        // A point may have moved by one: letters are drawn a little differently each time.
        fun near(p: Int, q: Int) = kotlin.math.abs((p shr 16 and 255) - (q shr 16 and 255)) + kotlin.math.abs((p shr 8 and 255) - (q shr 8 and 255)) + kotlin.math.abs((p and 255) - (q and 255)) < 60
        for (i in 0 until minOf(a.size, b.size)) if (intArrayOf(0, 1, -1, width, -width).any { d -> i + d in b.indices && near(a[i], b[i + d]) }) same++
        return (same * 100L / n).toInt()
    }
}
