package com.powerfast.sources

import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.SourceException
import com.powerfast.plugins.net.Urls
import com.powerfast.plugins.net.Xml
import com.powerfast.plugins.net.attrOrNull
import com.powerfast.plugins.net.child
import com.powerfast.plugins.net.childText
import com.powerfast.plugins.net.children
import com.powerfast.plugins.net.descendants
import com.powerfast.plugins.net.local

/** arXiv API (Atom) search and PDF link, paced at one request per 3 s (R-0065). */
class ArxivClient(http: HttpFetcher, private val pacer: Pacer = Pacer(3000), private val base: String = "https://export.arxiv.org/api/query") : SourceClient(http) {
    fun search(query: String, start: Int = 0, max: Int = 20): List<SourceRecord> {
        require(max in 1..200 && start >= 0)
        pacer.pace()
        return parse(get(Urls.withQuery(base, mapOf("search_query" to query, "start" to start.toString(), "max_results" to max.toString()))).body)
    }

    fun byId(id: String): SourceRecord? {
        if (!ID.matches(id)) throw SourceException("bad-id", "not an arXiv identifier")
        pacer.pace()
        return parse(get(Urls.withQuery(base, mapOf("id_list" to id))).body).firstOrNull()
    }

    companion object {
        val ID = Regex("^(?:\\d{4}\\.\\d{4,5}|[a-z-]+(?:\\.[A-Z]{2})?/\\d{7})(?:v\\d+)?$")

        fun parse(atom: ByteArray): List<SourceRecord> = Xml.parse(atom).children("entry").mapNotNull { e ->
            val idUrl = e.childText("id") ?: return@mapNotNull null
            val id = idUrl.substringAfter("/abs/")
            val pdf = e.children("link").firstOrNull { it.attrOrNull("title") == "pdf" || it.attrOrNull("type") == "application/pdf" }?.attrOrNull("href")
                ?: "https://arxiv.org/pdf/$id"
            SourceRecord(id, e.childText("title")?.replace(Regex("\\s+"), " "), e.children("author").mapNotNull { it.childText("name") }, e.childText("published"),
                e.childText("summary")?.replace(Regex("\\s+"), " "), idUrl.replace("http://", "https://"), null,
                listOf(SourceFile(id.replace('/', '_') + ".pdf", pdf.replace("http://", "https://"), mimeType = "application/pdf")), e.childText("doi"))
        }
    }
}

/** Zenodo records API with MD5 checksums and rate-limit handling (R-0066). */
class ZenodoClient(http: HttpFetcher, private val base: String = "https://zenodo.org/api") : SourceClient(http) {
    fun record(id: String): SourceRecord = toRecord(jsonObject(get("$base/records/${requireSegment(id, "record id")}")))

    fun search(query: String, page: Int = 1, size: Int = 20): List<SourceRecord> =
        jsonObject(get(Urls.withQuery("$base/records", mapOf("q" to query, "page" to page.toString(), "size" to size.coerceIn(1, 100).toString()))))["hits"].obj()?.get("hits").list().mapNotNull { it.obj()?.let(::toRecord) }

    companion object {
        fun toRecord(m: Map<*, *>): SourceRecord {
            val meta = m["metadata"].obj()
            val files = m["files"].list().mapNotNull { f ->
                val fm = f.obj() ?: return@mapNotNull null
                val url = fm["links"].obj()?.get("self").str() ?: return@mapNotNull null
                val sum = fm["checksum"].str()
                SourceFile(fm["key"].str() ?: fm["filename"].str() ?: return@mapNotNull null, url, fm["size"].long() ?: fm["filesize"].long(),
                    if (sum != null && sum.contains(':')) mapOf(sum.substringBefore(':').lowercase() to sum.substringAfter(':').lowercase()) else emptyMap())
            }
            return SourceRecord(m["id"]?.toString() ?: "", meta?.get("title").str(), meta?.get("creators").list().mapNotNull { it.obj()?.get("name").str() }, meta?.get("publication_date").str(),
                meta?.get("description").str(), m["links"].obj()?.let { it["self_html"].str() ?: it["html"].str() }, meta?.get("license").obj()?.get("id").str(), files, m["doi"].str() ?: meta?.get("doi").str())
        }
    }
}

data class OaiPage(val records: List<SourceRecord>, val resumptionToken: String?, val deleted: List<String>)

/** OAI-PMH 2.0 harvesting (R-0067), including DCAT distribution links as Zenodo publishes them (R-0068). */
class OaiPmhClient(http: HttpFetcher, private val endpoint: String) : SourceClient(http) {
    fun listRecords(metadataPrefix: String = "oai_dc", set: String? = null, from: String? = null, until: String? = null): OaiPage =
        parse(get(Urls.withQuery(endpoint, mapOf("verb" to "ListRecords", "metadataPrefix" to metadataPrefix, "set" to set, "from" to from, "until" to until))).body)

    /** The next page: only the token is sent, as the protocol requires. */
    fun resume(token: String): OaiPage = parse(get(Urls.withQuery(endpoint, mapOf("verb" to "ListRecords", "resumptionToken" to token))).body)

    fun harvest(metadataPrefix: String = "oai_dc", set: String? = null, maxPages: Int = 50, onPage: (OaiPage) -> Unit) {
        var page = listRecords(metadataPrefix, set)
        var n = 1
        while (true) {
            onPage(page)
            val t = page.resumptionToken ?: return
            if (++n > maxPages) return
            page = resume(t)
        }
    }

    companion object {
        fun parse(xml: ByteArray): OaiPage {
            val root = Xml.parse(xml)
            root.child("error")?.let { e ->
                val code = e.attrOrNull("code") ?: "error"
                if (code == "noRecordsMatch") return OaiPage(emptyList(), null, emptyList())
                throw SourceException("oai-$code", "the repository answered: $code")
            }
            val list = root.child("ListRecords") ?: root.child("GetRecord") ?: throw SourceException("bad-answer", "no ListRecords in the answer")
            val deleted = ArrayList<String>()
            val records = list.children("record").mapNotNull { r ->
                val header = r.child("header")
                val id = header?.childText("identifier") ?: return@mapNotNull null
                if (header.attrOrNull("status") == "deleted") { deleted += id; return@mapNotNull null }
                val md = r.child("metadata") ?: return@mapNotNull null
                fun all(n: String) = md.descendants(n).mapNotNull { it.textContent?.trim()?.takeIf { t -> t.isNotEmpty() } }
                val ids = all("identifier")
                val files = md.descendants("Distribution").mapNotNull { d ->
                    val url = d.descendants("downloadURL").firstOrNull()?.let { it.attrOrNull("rdf:resource") ?: it.textContent?.trim() } ?: return@mapNotNull null
                    if (!url.startsWith("https://") && !url.startsWith("http://")) return@mapNotNull null
                    SourceFile(Urls.decode(url.substringBefore('?').substringAfterLast('/')), url, d.descendants("byteSize").firstOrNull()?.textContent?.trim()?.toLongOrNull(),
                        mimeType = d.descendants("mediaType").firstOrNull()?.textContent?.trim()?.takeIf { it.isNotEmpty() })
                }
                SourceRecord(id, all("title").firstOrNull(), all("creator"), all("date").firstOrNull() ?: all("issued").firstOrNull(), all("description").firstOrNull(),
                    ids.firstOrNull { it.startsWith("https://") }, all("rights").firstOrNull(), files, ids.firstOrNull { Doi.normalise(it) != null && it.contains("10.") }?.let { Doi.normalise(it) })
            }
            val token = list.child("resumptionToken")?.textContent?.trim()?.takeIf { it.isNotEmpty() }
            return OaiPage(records, token, deleted)
        }
    }
}

/** DOI handling: normalisation and metadata through content negotiation at doi.org (R-0069). */
class DoiClient(http: HttpFetcher, private val resolver: String = "https://doi.org") : SourceClient(http) {
    /** CSL JSON metadata of a DOI. The resolver redirects to the registration agency; the fetcher follows it. */
    fun metadata(doi: String): SourceRecord {
        val d = Doi.normalise(doi) ?: throw SourceException("bad-id", "not a DOI")
        val m = jsonObject(get("$resolver/" + d.split('/').joinToString("/") { Urls.encode(it) }, mapOf("Accept" to "application/vnd.citationstyles.csl+json")))
        val date = m["issued"].obj()?.get("date-parts").list().firstOrNull().list().joinToString("-") { it.toString().padStart(2, '0') }.takeIf { it.isNotEmpty() }
        val title = when (val t = m["title"]) { is String -> t; is List<*> -> t.firstOrNull() as? String; else -> null }
        return SourceRecord(d, title, m["author"].list().mapNotNull { a -> a.obj()?.let { listOfNotNull(it["given"].str(), it["family"].str()).joinToString(" ").ifEmpty { it["literal"].str() ?: "" } }?.takeIf { it.isNotEmpty() } },
            date, m["abstract"].str(), m["URL"].str(), null, emptyList(), d)
    }
}

object Doi {
    private val RE = Regex("^10\\.\\d{4,9}/\\S+$")
    /** "https://doi.org/10.1/x", "doi:10.1/x" and "10.1/x" → "10.1/x" (lower case, as DOIs are case-insensitive). */
    fun normalise(s: String): String? {
        var t = s.trim()
        for (p in listOf("https://doi.org/", "http://doi.org/", "https://dx.doi.org/", "http://dx.doi.org/", "doi:", "DOI:")) if (t.startsWith(p, ignoreCase = true)) { t = t.substring(p.length); break }
        t = Urls.decode(t).trim()
        return if (RE.matches(t) && t.length <= 300) t.lowercase() else null
    }
}

data class OpenAccessCopy(val url: String, val pdfUrl: String?, val hostType: String?, val license: String?, val version: String?)

/**
 * Legal open-access copy lookup by DOI through the Unpaywall API (R-0070). The API asks for the
 * caller's email as a parameter; it comes from the user's settings and is never invented here.
 * If there is no open copy the answer is "none": no other source is tried.
 */
class UnpaywallClient(http: HttpFetcher, private val email: String, private val base: String = "https://api.unpaywall.org/v2") : SourceClient(http) {
    init { require(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(email)) { "Unpaywall needs the user's email address" } }

    fun lookup(doi: String): List<OpenAccessCopy> {
        val d = Doi.normalise(doi) ?: throw SourceException("bad-id", "not a DOI")
        val m = try { jsonObject(get(Urls.withQuery("$base/" + d.split('/').joinToString("/") { Urls.encode(it) }, mapOf("email" to email)))) }
        catch (e: SourceException) { if (e.code == "not-found") return emptyList() else throw e }
        if (m["is_oa"] != true) return emptyList()
        val best = m["best_oa_location"].obj()
        return (listOfNotNull(best) + m["oa_locations"].list().mapNotNull { it.obj() }).mapNotNull { l ->
            val url = l["url"].str() ?: return@mapNotNull null
            OpenAccessCopy(url, l["url_for_pdf"].str(), l["host_type"].str(), l["license"].str(), l["version"].str())
        }.distinctBy { it.url }
    }
}
