package com.powerfast.sources

import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.SourceException
import com.powerfast.plugins.net.Urls
import com.powerfast.plugins.net.Xml
import com.powerfast.plugins.net.attrOrNull
import com.powerfast.plugins.net.child
import com.powerfast.plugins.net.childText
import com.powerfast.plugins.net.children
import org.w3c.dom.Element

enum class AcquisitionType(val rel: String, val direct: Boolean) {
    OPEN_ACCESS("http://opds-spec.org/acquisition/open-access", true),
    GENERIC("http://opds-spec.org/acquisition", true),
    SAMPLE("http://opds-spec.org/acquisition/sample", true),
    BORROW("http://opds-spec.org/acquisition/borrow", false),
    BUY("http://opds-spec.org/acquisition/buy", false),
    SUBSCRIBE("http://opds-spec.org/acquisition/subscribe", false),
}

data class OpdsAcquisition(val type: AcquisitionType, val url: String, val mimeType: String?, /** Final type behind an indirect acquisition (e.g. a licence document first). */ val indirectType: String?)
data class OpdsEntry(val id: String, val title: String?, val authors: List<String>, val summary: String?, val coverUrl: String?, val acquisitions: List<OpdsAcquisition>, /** Link to a sub-catalogue, for navigation entries. */ val navigationUrl: String?)
data class OpdsFeed(val title: String?, val entries: List<OpdsEntry>, val nextUrl: String?, val searchUrl: String?)

/**
 * OPDS 1.2 catalogue client with acquisition-type filtering (R-0078). Only open-access, generic and
 * sample acquisitions are downloadable; buy, borrow and subscribe links are shown as "at the library's
 * site" and never fetched. A DRM-wrapped type (ACSM, LCP licence) is reported, not acquired.
 */
class OpdsClient(http: HttpFetcher) : SourceClient(http) {
    fun feed(url: String): OpdsFeed = parse(get(url, mapOf("Accept" to "application/atom+xml;profile=opds-catalog, application/atom+xml;q=0.9")).body, url)

    companion object {
        val PROTECTED_TYPES = setOf("application/vnd.adobe.adept+xml", "application/vnd.readium.lcp.license.v1.0+json", "application/x-mobipocket-ebook+drm")

        fun parse(xml: ByteArray, feedUrl: String): OpdsFeed {
            val root = Xml.parse(xml)
            fun link(e: Element, rel: String) = e.children("link").firstOrNull { it.attrOrNull("rel") == rel }?.attrOrNull("href")?.let { Urls.resolve(feedUrl, it) }
            val entries = root.children("entry").map { e ->
                val acq = e.children("link").mapNotNull { l ->
                    val type = AcquisitionType.entries.firstOrNull { it.rel == l.attrOrNull("rel") } ?: return@mapNotNull null
                    val href = l.attrOrNull("href")?.let { Urls.resolve(feedUrl, it) } ?: return@mapNotNull null
                    var ind = l.child("indirectAcquisition")
                    var inner: String? = null
                    while (ind != null) { inner = ind.attrOrNull("type"); ind = ind.child("indirectAcquisition") }
                    OpdsAcquisition(type, href, l.attrOrNull("type"), inner)
                }
                val nav = e.children("link").firstOrNull { it.attrOrNull("type")?.contains("profile=opds-catalog") == true || it.attrOrNull("rel") == "subsection" }?.attrOrNull("href")?.let { Urls.resolve(feedUrl, it) }
                OpdsEntry(e.childText("id") ?: "", e.childText("title"), e.children("author").mapNotNull { it.childText("name") }, e.childText("summary") ?: e.childText("content"),
                    link(e, "http://opds-spec.org/image") ?: link(e, "http://opds-spec.org/image/thumbnail"), acq, if (acq.isEmpty()) nav else null)
            }
            return OpdsFeed(root.childText("title"), entries, link(root, "next"), link(root, "search"))
        }

        /** The acquisitions a download may use, best first; [wantedTypes] narrows by MIME type (e.g. EPUB only). */
        fun downloadable(entry: OpdsEntry, wantedTypes: Set<String>? = null, allowSamples: Boolean = false): List<OpdsAcquisition> = entry.acquisitions
            .filter { it.type.direct && (allowSamples || it.type != AcquisitionType.SAMPLE) }
            .filter { it.mimeType !in PROTECTED_TYPES && it.indirectType !in PROTECTED_TYPES && it.indirectType == null }
            .filter { wantedTypes == null || it.mimeType?.substringBefore(';')?.trim() in wantedTypes }
            .sortedBy { it.type.ordinal }

        fun isProtected(a: OpdsAcquisition): Boolean = a.mimeType in PROTECTED_TYPES || a.indirectType in PROTECTED_TYPES
    }
}

/** CKAN open-data portals: dataset search and resource download (R-0080). */
class CkanClient(http: HttpFetcher, portalBase: String) : SourceClient(http) {
    private val base = portalBase.trimEnd('/').also { require(it.startsWith("https://")) { "portal address must be https" } }

    private fun result(m: Map<*, *>): Any? {
        if (m["success"] != true) throw SourceException("portal-error", "the portal reported an error")
        return m["result"]
    }

    fun search(query: String, rows: Int = 20, start: Int = 0): List<SourceRecord> =
        result(jsonObject(get(Urls.withQuery("$base/api/3/action/package_search", mapOf("q" to query, "rows" to rows.coerceIn(1, 100).toString(), "start" to start.toString())))))
            .obj()?.get("results").list().mapNotNull { it.obj()?.let(::toRecord) }

    fun dataset(id: String): SourceRecord = toRecord(result(jsonObject(get(Urls.withQuery("$base/api/3/action/package_show", mapOf("id" to id))))).obj() ?: throw SourceException("bad-answer", "no dataset in the answer"))

    private fun toRecord(m: Map<*, *>): SourceRecord = SourceRecord(m["id"].str() ?: m["name"].str() ?: "", m["title"].str(), listOfNotNull(m["author"].str(), m["organization"].obj()?.get("title").str()).distinct(),
        m["metadata_modified"].str(), m["notes"].str(), m["name"].str()?.let { "$base/dataset/$it" }, m["license_id"].str() ?: m["license_title"].str(),
        m["resources"].list().mapNotNull { r ->
            val rm = r.obj() ?: return@mapNotNull null
            val url = rm["url"].str()?.takeIf { it.startsWith("https://") || it.startsWith("http://") } ?: return@mapNotNull null
            val hash = rm["hash"].str()
            val hashes = when {
                hash == null -> emptyMap()
                hash.contains(':') -> mapOf(hash.substringBefore(':').lowercase() to hash.substringAfter(':').lowercase())
                hash.length == 32 -> mapOf("md5" to hash.lowercase()); hash.length == 40 -> mapOf("sha1" to hash.lowercase()); hash.length == 64 -> mapOf("sha256" to hash.lowercase())
                else -> emptyMap()
            }
            SourceFile(rm["name"].str() ?: url.substringAfterLast('/'), url, rm["size"].long(), hashes, rm["mimetype"].str(), note = rm["format"].str())
        })
}

/** Attachments of a forum thread through the Discourse API (R-0081): public topics, or with the user's own API key. */
class DiscourseClient(http: HttpFetcher, forumBase: String, private val apiKey: String? = null, private val apiUser: String? = null) : SourceClient(http) {
    private val base = forumBase.trimEnd('/').also { require(it.startsWith("https://")) { "forum address must be https" } }
    private fun headers() = if (apiKey != null) mapOf("Api-Key" to apiKey, "Api-Username" to (apiUser ?: "system")) else emptyMap()

    fun attachments(topicId: Long): List<SourceFile> {
        val m = jsonObject(get("$base/t/$topicId.json", headers()))
        val posts = m["post_stream"].obj()?.get("posts").list()
        val out = LinkedHashMap<String, SourceFile>()
        for (p in posts) {
            val cooked = p.obj()?.get("cooked").str() ?: continue
            // Uploads are rendered as <a class="attachment" href="/uploads/...">name</a>.
            for (a in ATTACHMENT.findAll(cooked)) {
                val url = Urls.resolve("$base/", a.groupValues[1].replace("&amp;", "&")) ?: continue
                if (Urls.host(url) != Urls.host(base) && !a.groupValues[1].startsWith("https://")) continue
                out.getOrPut(url) { SourceFile(a.groupValues[2].trim().ifEmpty { url.substringAfterLast('/') }, url, headers = headers()) }
            }
        }
        return out.values.toList()
    }

    companion object { private val ATTACHMENT = Regex("<a[^>]{0,300}class=\"attachment\"[^>]{0,300}href=\"([^\"]{1,2000})\"[^>]{0,300}>([^<]{0,300})</a>") }
    override fun toString(): String = "DiscourseClient($base)"
}

/**
 * Course material through Moodle's official web-service API with the user's own token (R-0079).
 * The token is issued by the site to the enrolled user; only files that user may open are listed.
 */
class MoodleClient(http: HttpFetcher, siteBase: String, private val token: String) : SourceClient(http) {
    private val base = siteBase.trimEnd('/').also { require(it.startsWith("https://")) { "site address must be https" } }

    fun courseFiles(courseId: Long): List<SourceFile> {
        val r = http.fetch(com.powerfast.plugins.net.HttpRequest.postForm("$base/webservice/rest/server.php",
            mapOf("wstoken" to token, "wsfunction" to "core_course_get_contents", "moodlewsrestformat" to "json", "courseid" to courseId.toString()), mapOf("User-Agent" to userAgent)))
        if (!r.isSuccess) throw SourceException("http-${r.status}", "the site answered HTTP ${r.status}")
        val any = jsonAny(r)
        any.obj()?.get("errorcode").str()?.let { throw SourceException(if (it == "invalidtoken") "auth-required" else "site-error", "the site refused the request ($it)") }
        val out = ArrayList<SourceFile>()
        for (section in any.list()) for (module in section.obj()?.get("modules").list()) for (c in module.obj()?.get("contents").list()) {
            val cm = c.obj() ?: continue
            if (cm["type"] != "file") continue
            val url = cm["fileurl"].str()?.takeIf { it.startsWith("$base/") } ?: continue
            val folder = listOfNotNull(section.obj()?.get("name").str(), module.obj()?.get("name").str()).joinToString("/") { it.replace('/', '_') }
            // The API's file URLs take the same token as a POST field or header; it is passed as a header so it never sits in a stored URL.
            out += SourceFile((if (folder.isEmpty()) "" else "$folder/") + (cm["filename"].str() ?: continue).replace('/', '_'), url, cm["filesize"].long(), mimeType = cm["mimetype"].str(), headers = mapOf("Authorization" to "Bearer $token"))
        }
        return out
    }

    override fun toString(): String = "MoodleClient($base)"
}
