package com.powerfast.sources

import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.SourceException
import com.powerfast.plugins.net.Urls
import com.powerfast.plugins.rules.RuleEngine
import java.util.Base64

data class DownloadPlan(val files: List<SourceFile>, val totalBytes: Long, val skipped: Int, val revision: String?)

/**
 * Hugging Face Hub repository download (R-0071): file patterns, revision pinning to a commit, dry run.
 * A token is the user's own and is only needed for gated or private repositories the user may access.
 */
class HuggingFaceClient(http: HttpFetcher, private val token: String? = null, private val base: String = "https://huggingface.co") : SourceClient(http) {
    private fun auth(): Map<String, String> = token?.let { mapOf("Authorization" to "Bearer $it") } ?: emptyMap()

    private fun repoPath(type: String, repo: String): String {
        val parts = repo.split('/')
        if (parts.size !in 1..2) throw SourceException("bad-id", "not a repository id")
        parts.forEach { requireSegment(it, "repository id") }
        return when (type) { "model" -> ""; "dataset" -> "datasets/"; "space" -> "spaces/"; else -> throw SourceException("bad-id", "unknown repository type") } + repo
    }

    /** The commit a branch or tag points at, so every file of one download comes from the same revision. */
    fun resolveRevision(type: String, repo: String, revision: String = "main"): String {
        val api = "$base/api/${type}s/$repo/revision/${Urls.encode(revision)}"
        repoPath(type, repo)
        return jsonObject(get(api, auth()))["sha"].str() ?: throw SourceException("bad-answer", "no commit in the answer")
    }

    /**
     * Plans a download without fetching file bytes (the dry run): lists the tree at [revision] and
     * keeps the files that match [include] and do not match [exclude] (glob patterns).
     */
    fun plan(type: String, repo: String, revision: String, include: List<String> = emptyList(), exclude: List<String> = emptyList()): DownloadPlan {
        val path = repoPath(type, repo)
        val tree = jsonAny(get("$base/api/${type}s/$repo/tree/${Urls.encode(revision)}?recursive=true", auth())).list()
        var skipped = 0
        val files = tree.mapNotNull { e ->
            val m = e.obj() ?: return@mapNotNull null
            if (m["type"] != "file") return@mapNotNull null
            val p = m["path"].str() ?: return@mapNotNull null
            if (p.split('/').any { it == ".." || it.isEmpty() }) return@mapNotNull null
            val wanted = (include.isEmpty() || include.any { RuleEngine.glob(it, p) }) && exclude.none { RuleEngine.glob(it, p) }
            if (!wanted) { skipped++; return@mapNotNull null }
            val lfs = m["lfs"].obj()
            SourceFile(p, "$base/$path/resolve/${Urls.encode(revision)}/" + p.split('/').joinToString("/") { Urls.encode(it) }, lfs?.get("size").long() ?: m["size"].long(),
                lfs?.get("oid").str()?.let { mapOf("sha256" to it.lowercase()) } ?: emptyMap(), headers = auth())
        }
        return DownloadPlan(files, files.sumOf { it.sizeBytes ?: 0 }, skipped, revision)
    }
}

/** Kaggle API with the user's own API token (R-0073). Competition data additionally needs the rules accepted on the site. */
class KaggleClient(http: HttpFetcher, username: String, key: String, private val base: String = "https://www.kaggle.com/api/v1") : SourceClient(http) {
    private val auth = mapOf("Authorization" to "Basic " + Base64.getEncoder().encodeToString("$username:$key".toByteArray(Charsets.UTF_8)))

    fun datasetFiles(owner: String, dataset: String): List<SourceFile> {
        requireSegment(owner, "owner"); requireSegment(dataset, "dataset")
        return jsonObject(get("$base/datasets/list/$owner/$dataset", auth))["datasetFiles"].list().mapNotNull { f ->
            val name = f.obj()?.get("name").str() ?: return@mapNotNull null
            SourceFile(name, "$base/datasets/download/$owner/$dataset/" + Urls.encode(name), f.obj()?.get("totalBytes").long(), headers = auth)
        }
    }

    fun datasetArchive(owner: String, dataset: String): SourceFile {
        requireSegment(owner, "owner"); requireSegment(dataset, "dataset")
        return SourceFile("$dataset.zip", "$base/datasets/download/$owner/$dataset", headers = auth, mimeType = "application/zip")
    }

    fun competitionFiles(competition: String): List<SourceFile> {
        requireSegment(competition, "competition")
        val r = try { jsonAny(get("$base/competitions/data/list/$competition", auth)) } catch (e: SourceException) {
            throw if (e.code == "forbidden") SourceException("rules-not-accepted", "accept the competition rules on kaggle.com first") else e
        }
        return r.list().mapNotNull { f ->
            val name = f.obj()?.get("name").str() ?: return@mapNotNull null
            SourceFile(name, "$base/competitions/data/download/$competition/" + Urls.encode(name), f.obj()?.get("totalBytes").long(), headers = auth)
        }
    }

    override fun toString(): String = "KaggleClient(token set)"
}

data class Release(val tag: String, val name: String?, val prerelease: Boolean, val published: String?, val assets: List<SourceFile>)

/** GitHub Releases REST API: assets, direct download and the published SHA-256 digest (R-0074). */
class GitHubReleasesClient(http: HttpFetcher, private val token: String? = null, private val base: String = "https://api.github.com") : SourceClient(http) {
    private fun headers() = mapOf("Accept" to "application/vnd.github+json", "X-GitHub-Api-Version" to "2022-11-28") + (token?.let { mapOf("Authorization" to "Bearer $it") } ?: emptyMap())

    fun latest(owner: String, repo: String): Release = toRelease(jsonObject(get("$base/repos/${requireSegment(owner, "owner")}/${requireSegment(repo, "repository")}/releases/latest", headers())))
    fun byTag(owner: String, repo: String, tag: String): Release = toRelease(jsonObject(get("$base/repos/${requireSegment(owner, "owner")}/${requireSegment(repo, "repository")}/releases/tags/${Urls.encode(tag)}", headers())))
    fun list(owner: String, repo: String, perPage: Int = 30): List<Release> =
        jsonAny(get("$base/repos/${requireSegment(owner, "owner")}/${requireSegment(repo, "repository")}/releases?per_page=${perPage.coerceIn(1, 100)}", headers())).list().mapNotNull { it.obj()?.let(::toRelease) }

    companion object {
        fun toRelease(m: Map<*, *>): Release = Release(m["tag_name"].str() ?: "", m["name"].str(), m["prerelease"] == true, m["published_at"].str(), m["assets"].list().mapNotNull { a ->
            val am = a.obj() ?: return@mapNotNull null
            val url = am["browser_download_url"].str() ?: return@mapNotNull null
            val digest = am["digest"].str()
            SourceFile(am["name"].str() ?: return@mapNotNull null, url, am["size"].long(),
                if (digest != null && digest.contains(':')) mapOf(digest.substringBefore(':').lowercase() to digest.substringAfter(':').lowercase()) else emptyMap(), am["content_type"].str())
        })
    }
}

/** PyPI JSON API: files of a release with digests and the yanked flag (R-0075). */
class PyPiClient(http: HttpFetcher, private val base: String = "https://pypi.org/pypi") : SourceClient(http) {
    fun files(project: String, version: String? = null, includeYanked: Boolean = false): List<SourceFile> {
        requireSegment(project, "project name")
        val url = if (version == null) "$base/$project/json" else "$base/$project/${requireSegment(version.replace("+", "-").replace("!", "-"), "version").let { Urls.encode(version) }}/json"
        return jsonObject(get(url))["urls"].list().mapNotNull { f ->
            val m = f.obj() ?: return@mapNotNull null
            val yanked = m["yanked"] == true
            if (yanked && !includeYanked) return@mapNotNull null
            val u = m["url"].str() ?: return@mapNotNull null
            SourceFile(m["filename"].str() ?: return@mapNotNull null, u, m["size"].long(), m["digests"].obj().orEmpty().entries.filter { it.value is String }.associate { it.key.toString().replace("_", "") to (it.value as String).lowercase() },
                note = listOfNotNull(m["packagetype"].str(), if (yanked) "yanked" + (m["yanked_reason"].str()?.let { ": $it" } ?: "") else null, m["requires_python"].str()?.let { "python $it" }).joinToString("; ").ifEmpty { null })
        }
    }
}

/** Internet Archive: item metadata with per-file checksums (R-0076) and download with alternative servers (R-0077). */
class InternetArchiveClient(http: HttpFetcher, private val base: String = "https://archive.org") : SourceClient(http) {
    fun item(identifier: String, includeDerivatives: Boolean = true): SourceRecord {
        requireSegment(identifier, "item identifier")
        val m = jsonObject(get("$base/metadata/$identifier"))
        if (m.isEmpty()) throw SourceException("not-found", "no such item")
        if (m["is_dark"] == true) throw SourceException("unavailable", "the archive has made this item unavailable")
        val meta = m["metadata"].obj()
        val dir = m["dir"].str()
        val servers = (listOfNotNull(m["d1"].str(), m["d2"].str()) + m["workable_servers"].list().mapNotNull { it.str() }).distinct().filter { it.matches(Regex("^[a-z0-9.-]+\\.archive\\.org$")) }
        val files = m["files"].list().mapNotNull { f ->
            val fm = f.obj() ?: return@mapNotNull null
            val name = fm["name"].str() ?: return@mapNotNull null
            if (name.split('/').any { it == ".." }) return@mapNotNull null
            if (!includeDerivatives && fm["source"].str() == "derivative") return@mapNotNull null
            if (fm["private"].str() == "true") return@mapNotNull null
            val encoded = name.split('/').joinToString("/") { Urls.encode(it) }
            val hashes = buildMap { fm["md5"].str()?.let { put("md5", it.lowercase()) }; fm["sha1"].str()?.let { put("sha1", it.lowercase()) }; fm["crc32"].str()?.let { put("crc32", it.lowercase()) } }
            SourceFile(name, "$base/download/$identifier/$encoded", fm["size"].long(), hashes, mirrors = if (dir != null) servers.map { "https://$it$dir/$encoded" } else emptyList(), note = fm["format"].str())
        }
        fun one(v: Any?): String? = when (v) { is String -> v; is List<*> -> v.firstOrNull() as? String; else -> null }
        val creators = when (val c = meta?.get("creator")) { is String -> listOf(c); is List<*> -> c.filterIsInstance<String>(); else -> emptyList() }
        return SourceRecord(identifier, one(meta?.get("title")), creators, one(meta?.get("date")), one(meta?.get("description")), "$base/details/$identifier", one(meta?.get("licenseurl")), files)
    }
}
