package com.powerfast.grabber

import com.powerfast.r3.common.Html
import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpRequest
import com.powerfast.r3.common.Urls
import java.io.File
import java.io.IOException
import java.util.concurrent.Callable
import java.util.concurrent.Executors

enum class ItemKind { PAGE, FILE, REQUISITE }
enum class ItemStatus { FOUND, SAVED, UNCHANGED, BROKEN, FAILED }

/** One row of the grabber list (B-0454). [description] is the link text (B-0459); [selected] is the check box (B-0442). */
data class GrabbedItem(
    val url: String,
    val kind: ItemKind,
    val fileName: String,
    val depth: Int,
    val foundOn: String?,
    val description: String = "",
    val sizeBytes: Long? = null,
    val contentType: String? = null,
    val status: ItemStatus = ItemStatus.FOUND,
    val httpCode: Int? = null,
    val localPath: String? = null,
    val selected: Boolean = true,
) {
    val isImage: Boolean get() = Urls.extension(fileName) in GrabberTemplates.IMAGES || contentType?.startsWith("image/") == true
}

data class GrabberStats(
    val pagesFetched: Int = 0,
    val filesFound: Int = 0,
    val bytesFetched: Long = 0,
    val requests: Int = 0,
    val errors: Int = 0,
    val retries: Int = 0,
    val brokenLinks: Int = 0,
    val skipped: Map<SkipReason, Int> = emptyMap(),
    val elapsedMillis: Long = 0,
    /** "DONE", "STOPPED" (by the user) or the limit that ended the run ("MAX_PAGES", "MAX_FILES", "MAX_BYTES"). */
    val endedBy: String = "DONE",
)

data class GrabResult(val items: List<GrabbedItem>, val stats: GrabberStats) {
    /** Files to hand to the download list: checked files that were found but not saved by the grabber itself. */
    fun filesForDownloadList(): List<GrabbedItem> = items.filter { it.kind == ItemKind.FILE && it.selected && it.status == ItemStatus.FOUND }
    fun broken(): List<GrabbedItem> = items.filter { it.status == ItemStatus.BROKEN }
    fun pictures(): List<GrabbedItem> = items.filter { it.kind != ItemKind.PAGE && it.isImage }
}

fun interface GrabberListener { fun onEvent(item: GrabbedItem?, stats: GrabberStats) }

/**
 * Site grabber / spider (B-0431, R-0001…R-0007). Breadth-first, level by level; each level is fetched by a
 * small pool. Only GET and HEAD are sent; forms are never submitted and scripts never run (B-0447 is a
 * browser feature). [loginHeaders] (the user's own session cookie or Authorization for the start site,
 * B-0435) are sent to the start hosts only and never written to disk or logs.
 */
class SiteGrabber(
    private val project: GrabberProject,
    private val http: HttpClient,
    /** Where pages / requisites are saved; null = explore only (list what is there). */
    private val outputDir: File? = null,
    private val loginHeaders: Map<String, String> = emptyMap(),
    /** Save matching files with the grabber itself instead of handing them to the download list. */
    private val saveFilesInline: Boolean = false,
    private val sleeper: (Long) -> Unit = { if (it > 0) Thread.sleep(it) },
    private val random: java.util.Random = java.util.Random(),
    private val clock: () -> Long = System::currentTimeMillis,
    private val listener: GrabberListener? = null,
) {
    companion object {
        const val MAX_PAGE_BYTES = 8 shl 20
        const val MAX_INLINE_FILE_BYTES = 256L shl 20
        const val AGENT_TOKEN = "PowerFast"
    }

    private val scope = Scope(project)
    private val paths = MirrorPaths(project.layout)
    private val startHosts = project.startUrls.mapNotNull { Urls.host(it) }.toSet()
    private val robots = HashMap<String, Robots>()
    private val nextSlot = HashMap<String, Long>()
    private val lock = Any()

    // counters (guarded by lock)
    private var pages = 0; private var files = 0; private var bytes = 0L; private var requests = 0; private var errors = 0; private var retries = 0; private var broken = 0
    private val skipped = java.util.EnumMap<SkipReason, Int>(SkipReason::class.java)
    private var started = 0L

    private fun stats(endedBy: String = "RUNNING") = synchronized(lock) { GrabberStats(pages, files, bytes, requests, errors, retries, broken, HashMap(skipped), clock() - started, endedBy) }
    private fun skip(r: SkipReason) = synchronized(lock) { skipped[r] = (skipped[r] ?: 0) + 1 }

    private fun headersFor(url: String): Map<String, String> {
        val h = LinkedHashMap<String, String>()
        project.userAgent?.let { h["User-Agent"] = it }
        if (Urls.host(url) in startHosts) h.putAll(loginHeaders)
        return h
    }

    /** Polite pacing per host (R-0007); also honours robots.txt Crawl-delay. */
    private fun pace(host: String, crawlDelay: Long?) {
        val base = maxOf(project.waitMillis, crawlDelay ?: 0)
        if (base <= 0) return
        val wait = if (project.randomWait) (base * (0.5 + random.nextDouble())).toLong() else base
        val sleepFor: Long
        synchronized(lock) {
            val now = clock()
            val slot = maxOf(now, nextSlot[host] ?: 0)
            nextSlot[host] = slot + wait
            sleepFor = slot - now
        }
        sleeper(sleepFor)
    }

    private fun robotsFor(url: String): Robots {
        if (!project.obeyRobots) return Robots.ALLOW_ALL
        val u = Urls.parse(url) ?: return Robots.ALLOW_ALL
        val origin = "${u.scheme}://${u.rawAuthority}"
        synchronized(robots) { robots[origin]?.let { return it } }
        val r = try {
            synchronized(lock) { requests++ }
            http.execute(HttpRequest("$origin/robots.txt", "GET", headersFor(url).filterKeys { it.equals("User-Agent", true) })).use { resp ->
                if (resp.code in 200..299) Robots.parse(resp.text(Robots.MAX_BYTES), AGENT_TOKEN) else Robots.ALLOW_ALL
            }
        } catch (_: IOException) { Robots.ALLOW_ALL }
        synchronized(robots) { robots[origin] = r }
        return r
    }

    private fun allowedByRobots(url: String): Boolean {
        val u = Urls.parse(url) ?: return false
        return robotsFor(url).allows((u.rawPath?.ifEmpty { "/" } ?: "/") + (u.rawQuery?.let { "?$it" } ?: ""))
    }

    private class Fetched(val code: Int, val contentType: String?, val body: ByteArray?, val size: Long?, val finalUrl: String, val lastModified: Long?)

    /** GET or HEAD with retries (B-0461, B-0140): network errors, 429 and 5xx are retried; 4xx are final. */
    private fun fetch(url: String, method: String, maxBody: Int, extra: Map<String, String> = emptyMap(), sink: File? = null, maxFile: Long = 0): Fetched? {
        var attempt = 0
        while (true) {
            pace(Urls.host(url) ?: "", robotsFor(url).crawlDelayMillis)
            synchronized(lock) { requests++ }
            try {
                http.execute(HttpRequest(url, method, headersFor(url) + extra)).use { r ->
                    if ((r.code == 429 || r.code in 500..599) && attempt < project.retryLimit) { attempt++; synchronized(lock) { retries++ }; sleeper(minOf(30_000L, 1000L shl (attempt - 1))); return@use }
                    val type = r.header("Content-Type")?.substringBefore(';')?.trim()?.lowercase()
                    val length = r.header("Content-Range")?.substringAfterLast('/')?.toLongOrNull() ?: r.header("Content-Length")?.toLongOrNull()
                    val modified = Timestamping.parseHttpDate(r.header("Last-Modified"))
                    if (method == "HEAD" || r.code !in 200..299) return Fetched(r.code, type, null, length, r.finalUrl, modified)
                    if (sink != null) {
                        val tmp = File(sink.parentFile, sink.name + ".pfpart")
                        sink.parentFile.mkdirs()
                        var n = 0L
                        try {
                            tmp.outputStream().use { out ->
                                val buf = ByteArray(64 * 1024)
                                while (true) { val k = r.body.read(buf); if (k < 0) break; n += k; if (n > maxFile) throw IOException("file larger than the limit"); out.write(buf, 0, k) }
                            }
                            if (sink.exists()) sink.delete()
                            if (!tmp.renameTo(sink)) throw IOException("cannot save ${sink.name}")
                        } finally { tmp.delete() }
                        synchronized(lock) { bytes += n }
                        return Fetched(r.code, type, null, n, r.finalUrl, modified)
                    }
                    val body = r.bytes(maxBody)
                    synchronized(lock) { bytes += body.size }
                    return Fetched(r.code, type, body, body.size.toLong(), r.finalUrl, modified)
                }
            } catch (e: IOException) {
                if (attempt >= project.retryLimit) { synchronized(lock) { errors++ }; return null }
                attempt++
                synchronized(lock) { retries++ }
                sleeper(minOf(30_000L, 1000L shl (attempt - 1)))
            }
        }
    }

    private class PageOut(val item: GrabbedItem, val links: List<com.powerfast.r3.common.HtmlLink>, val html: String?, val finalUrl: String)

    private fun charsetOf(body: ByteArray, contentTypeHeader: String?): java.nio.charset.Charset {
        val head = String(body, 0, minOf(body.size, 2048), Charsets.ISO_8859_1)
        val name = Regex("charset\\s*=\\s*[\"']?([\\w-]+)", RegexOption.IGNORE_CASE).find(contentTypeHeader ?: "")?.groupValues?.get(1)
            ?: Regex("<meta[^>]+charset\\s*=\\s*[\"']?([\\w-]+)", RegexOption.IGNORE_CASE).find(head)?.groupValues?.get(1)
        return try { if (name != null) charset(name) else Charsets.UTF_8 } catch (_: Exception) { Charsets.UTF_8 }
    }

    private fun processPage(url: String, depth: Int, foundOn: String?, text: String): PageOut {
        val name = Urls.fileName(url) ?: "index.html"
        if (!allowedByRobots(url)) { skip(SkipReason.ROBOTS); return PageOut(GrabbedItem(url, ItemKind.PAGE, name, depth, foundOn, text, status = ItemStatus.FAILED, httpCode = null, selected = false), emptyList(), null, url) }
        val f = fetch(url, "GET", MAX_PAGE_BYTES) ?: return PageOut(GrabbedItem(url, ItemKind.PAGE, name, depth, foundOn, text, status = ItemStatus.BROKEN), emptyList(), null, url)
        if (f.code !in 200..299) return PageOut(GrabbedItem(url, ItemKind.PAGE, name, depth, foundOn, text, status = ItemStatus.BROKEN, httpCode = f.code), emptyList(), null, url)
        val isHtml = f.contentType == null || f.contentType.contains("html")
        if (!isHtml || f.body == null) {
            // It looked like a page but is a file: list it as one.
            return PageOut(GrabbedItem(url, ItemKind.FILE, name, depth, foundOn, text, f.size, f.contentType, httpCode = f.code), emptyList(), null, f.finalUrl)
        }
        val html = String(f.body, charsetOf(f.body, f.contentType))
        synchronized(lock) { pages++ }
        return PageOut(GrabbedItem(url, ItemKind.PAGE, name, depth, foundOn, Html.title(html) ?: text, f.size, f.contentType, httpCode = f.code), Html.links(html, f.finalUrl), html, f.finalUrl)
    }

    private fun probeFile(item: GrabbedItem): GrabbedItem {
        if (!allowedByRobots(item.url)) { skip(SkipReason.ROBOTS); return item.copy(status = ItemStatus.FAILED, selected = false) }
        var f = fetch(item.url, "HEAD", 0)
        if (f != null && f.code in setOf(403, 405, 501)) f = fetch(item.url, "GET", 1, mapOf("Range" to "bytes=0-0")) ?: f
        if (f == null) return item.copy(status = ItemStatus.BROKEN)
        if (f.code !in 200..299) return item.copy(status = ItemStatus.BROKEN, httpCode = f.code)
        return item.copy(sizeBytes = f.size, contentType = f.contentType, httpCode = f.code)
    }

    private fun saveFile(item: GrabbedItem, root: File): GrabbedItem {
        val rel = paths.pathFor(item.url, false)
        val target = paths.fileFor(root, rel)
        val extra = HashMap<String, String>()
        if (target.exists()) when (project.existing) {
            ExistingFilePolicy.SKIP -> return item.copy(status = ItemStatus.UNCHANGED, localPath = rel, sizeBytes = target.length())
            ExistingFilePolicy.NEWER_ONLY -> extra["If-Modified-Since"] = Timestamping.formatHttpDate(target.lastModified())
            ExistingFilePolicy.OVERWRITE -> {}
        }
        if (!allowedByRobots(item.url)) { skip(SkipReason.ROBOTS); return item.copy(status = ItemStatus.FAILED, selected = false) }
        val f = fetch(item.url, "GET", 0, extra, target, project.maxBytes ?: MAX_INLINE_FILE_BYTES) ?: return item.copy(status = ItemStatus.FAILED)
        if (f.code == 304) return item.copy(status = ItemStatus.UNCHANGED, localPath = rel, sizeBytes = target.length(), httpCode = 304)
        if (f.code !in 200..299) return item.copy(status = ItemStatus.BROKEN, httpCode = f.code)
        f.lastModified?.let { target.setLastModified(it) }
        if (project.deleteAfter) { target.delete(); return item.copy(status = ItemStatus.SAVED, sizeBytes = f.size, contentType = f.contentType, httpCode = f.code) }
        return item.copy(status = ItemStatus.SAVED, localPath = rel, sizeBytes = f.size, contentType = f.contentType, httpCode = f.code)
    }

    private fun key(url: String): String = url.substringBefore('#')

    fun run(shouldStop: () -> Boolean = { false }): GrabResult {
        started = clock()
        val pool = Executors.newFixedThreadPool(project.concurrency.coerceIn(1, GrabberProject.MAX_CONCURRENCY)) { r -> Thread(r, "pf-grabber").apply { isDaemon = true } }
        val items = ArrayList<GrabbedItem>()
        val seen = HashSet<String>()
        val nameAndSize = HashSet<String>()
        val savedPages = ArrayList<Triple<String, String, String>>() // url, relative path, html
        var endedBy = "DONE"
        val savePages = outputDir != null && !project.spiderOnly && (project.convertLinks || project.pageRequisites)
        val probeFiles = project.spiderOnly || project.minBytes != null || project.maxBytes != null || outputDir == null
        try {
            var level = project.startUrls.map { key(it) }.filter { Urls.isHttp(it) && seen.add(it) }.map { Triple(it, null as String?, "") }
            var depth = 0
            loop@ while (level.isNotEmpty()) {
                if (shouldStop()) { endedBy = "STOPPED"; break }
                val budget = project.maxPages - synchronized(lock) { pages }
                if (budget <= 0) { endedBy = "MAX_PAGES"; break }
                val batch = level.take(budget)
                if (batch.size < level.size) repeat(level.size - batch.size) { skip(SkipReason.LIMIT) }
                val d = depth
                val outs = pool.invokeAll(batch.map { (u, from, text) -> Callable { if (shouldStop()) null else processPage(u, d, from, text) } }).map { it.get() }
                val next = ArrayList<Triple<String, String?, String>>()
                val newFiles = ArrayList<GrabbedItem>()
                for (out in outs) {
                    if (out == null) { endedBy = "STOPPED"; continue }
                    if (out.item.status == ItemStatus.FAILED && !out.item.selected) continue // refused by robots.txt: counted, not listed
                    if (out.item.status == ItemStatus.BROKEN) synchronized(lock) { broken++ }
                    if (out.item.kind == ItemKind.FILE) { newFiles += out.item; continue }
                    var pageItem = out.item
                    if (out.html != null && savePages) {
                        val rel = paths.pathFor(out.item.url, true)
                        savedPages += Triple(out.finalUrl, rel, out.html)
                        pageItem = pageItem.copy(localPath = rel, status = ItemStatus.SAVED)
                    }
                    items += pageItem
                    listener?.onEvent(pageItem, stats())
                    for (l in out.links) {
                        val u = key(l.url)
                        if (l.kind == "form" || l.kind == "link") continue
                        val requisite = l.kind in setOf("img", "css", "script")
                        val navigable = l.kind in setOf("a", "frame", "meta")
                        if (navigable && Scope.looksLikePage(u)) {
                            if (u in seen) continue
                            val why = scope.whyNotExplore(u, depth + 1)
                            if (why != null) { if (seen.add("skip $u")) skip(why); continue }
                            seen += u
                            next += Triple(u, out.item.url, l.text)
                        } else {
                            if (u in seen) continue
                            val asRequisite = requisite && project.pageRequisites
                            if (requisite && !asRequisite && project.acceptExtensions.isEmpty() && l.kind != "img") continue
                            val why = scope.whyOutOfScope(u).takeIf { !asRequisite || it == SkipReason.SCHEME || it == SkipReason.LOGOUT } ?: if (asRequisite) null else scope.whyNotCollect(u)
                            if (why != null) { if (seen.add("skip $u")) skip(why); continue }
                            seen += u
                            newFiles += GrabbedItem(u, if (asRequisite) ItemKind.REQUISITE else ItemKind.FILE, l.download?.takeIf { it.isNotBlank() }?.let { MirrorPaths.safeSegment(it) } ?: Urls.fileName(u) ?: "file", depth + 1, out.item.url, l.text)
                        }
                    }
                }
                // files of this level: probe (sizes, broken links) and/or save
                val room = project.maxFiles - synchronized(lock) { files }
                if (newFiles.size > room) { repeat(newFiles.size - maxOf(room, 0)) { skip(SkipReason.LIMIT) }; endedBy = "MAX_FILES" }
                val work = newFiles.take(maxOf(room, 0))
                val done = pool.invokeAll(work.map { f ->
                    Callable {
                        when {
                            shouldStop() -> f
                            outputDir != null && !project.spiderOnly && (f.kind == ItemKind.REQUISITE || saveFilesInline) -> {
                                val probed = if (f.kind == ItemKind.FILE && (project.minBytes != null || project.maxBytes != null) && f.sizeBytes == null) probeFile(f) else f
                                if (probed.status != ItemStatus.FOUND || scope.whyNotBySize(probed.sizeBytes) != null) probed else saveFile(probed, outputDir)
                            }
                            probeFiles && f.httpCode == null -> probeFile(f)
                            else -> f
                        }
                    }
                }).map { it.get() }
                for (f in done) {
                    if (f.status == ItemStatus.FAILED && !f.selected) continue
                    if (f.status == ItemStatus.BROKEN) { synchronized(lock) { broken++ }; items += f.copy(selected = false); listener?.onEvent(f, stats()); continue }
                    if (f.kind == ItemKind.FILE) {
                        val bySize = scope.whyNotBySize(f.sizeBytes)
                        if (bySize != null) { skip(bySize); continue }
                        if (project.hideDuplicates && f.sizeBytes != null && !nameAndSize.add(f.fileName.lowercase() + "|" + f.sizeBytes)) { skip(SkipReason.DUPLICATE); continue }
                    }
                    synchronized(lock) { files++ }
                    items += f
                    listener?.onEvent(f, stats())
                }
                if (endedBy == "MAX_FILES" || endedBy == "STOPPED") break
                if (project.maxTotalBytes > 0 && synchronized(lock) { bytes } >= project.maxTotalBytes) { endedBy = "MAX_BYTES"; break }
                level = next
                depth++
            }
            if (outputDir != null && savePages) {
                for ((finalUrl, rel, html) in savedPages) {
                    val text = if (project.convertLinks) LinkConverter.convert(html, finalUrl, rel) { paths.known(key(it))?.takeIf { p -> paths.fileFor(outputDir, p).exists() || savedPages.any { s -> s.second == p } } } else html
                    val f = paths.fileFor(outputDir, rel)
                    if (project.deleteAfter) continue
                    if (f.exists() && project.existing == ExistingFilePolicy.SKIP) continue
                    f.parentFile.mkdirs()
                    f.writeText(text, Charsets.UTF_8)
                }
            }
        } finally {
            pool.shutdownNow()
        }
        val final = stats(endedBy)
        listener?.onEvent(null, final)
        return GrabResult(items, final)
    }
}
