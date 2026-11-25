package com.powerfast.updater

import java.io.IOException

/** Where the manifest comes from. Blocking; the controller calls it on the IO dispatcher. */
fun interface ManifestSource {
    /** @throws IOException when no source could be reached; [ManifestException] when the content is bad. */
    fun fetch(): UpdateManifest
}

/** Tries each source in order; the first that answers with a valid manifest wins. */
class FallbackManifestSource(private val sources: List<ManifestSource>) : ManifestSource {
    init {
        require(sources.isNotEmpty()) { "at least one source" }
    }

    override fun fetch(): UpdateManifest {
        var last: Exception? = null
        for (s in sources) {
            try {
                return s.fetch()
            } catch (e: IOException) {
                last = e
            } catch (e: ManifestException) {
                last = e
            }
        }
        throw last!!
    }
}

/**
 * Supplies extra request headers at call time (for example a token the user typed in Settings for a
 * private mirror). Nothing is hard-coded in this module and no value is ever logged.
 */
fun interface HeaderProvider {
    fun headers(url: String): Map<String, String>

    companion object {
        val NONE = HeaderProvider { emptyMap() }
    }
}

/**
 * Manifest at one or more fixed https URLs, tried in order (own domain first, then mirrors — ADR-015
 * item 1). Works as-is with GitHub Releases when the manifest is attached to each release:
 * `https://github.com/<owner>/<repo>/releases/latest/download/update-manifest.json`
 * (see [GitHubReleases.latestAssetUrl]).
 */
class HttpManifestSource(
    private val urls: List<String>,
    private val fetcher: HttpFetcher = UrlConnectionFetcher(),
    private val headerProvider: HeaderProvider = HeaderProvider.NONE,
) : ManifestSource {
    init {
        require(urls.isNotEmpty()) { "at least one manifest URL" }
        require(urls.all { ManifestParser.isHttps(it) }) { "manifest URLs must be https" }
    }

    override fun fetch(): UpdateManifest {
        var last: Exception? = null
        for (url in urls) {
            try {
                return ManifestParser.parse(fetchText(fetcher, url, headerProvider.headers(url)))
            } catch (e: IOException) {
                last = e
            } catch (e: ManifestException) {
                last = e
            }
        }
        throw last ?: IOException("no manifest URL")
    }

    internal companion object {
        const val MAX_MANIFEST_BYTES = 1 shl 20

        fun fetchText(fetcher: HttpFetcher, url: String, headers: Map<String, String>): String =
            fetcher.get(url, headers + mapOf("Accept" to "application/json, application/octet-stream;q=0.9, */*;q=0.5")).use { r ->
                if (r.code != 200) throw IOException("HTTP ${r.code}")
                String(r.body.readLimited(MAX_MANIFEST_BYTES), Charsets.UTF_8)
            }
    }
}

/**
 * GitHub Releases REST source: reads the release JSON at [apiUrl] (for example
 * `https://api.github.com/repos/<owner>/<repo>/releases/latest`, or `…/releases` for a list), finds the
 * asset named [manifestAssetName] and loads the manifest from its download URL. The URL is configuration;
 * any GitHub-API-compatible host (Gitea, Forgejo) works. No token is built in: a public repository needs
 * none, and for anything else the app passes a [HeaderProvider].
 */
class GitHubReleasesSource(
    private val apiUrl: String,
    private val manifestAssetName: String = GitHubReleases.DEFAULT_MANIFEST_ASSET,
    private val allowPrerelease: Boolean = false,
    private val fetcher: HttpFetcher = UrlConnectionFetcher(),
    private val headerProvider: HeaderProvider = HeaderProvider.NONE,
) : ManifestSource {
    init {
        require(ManifestParser.isHttps(apiUrl)) { "apiUrl must be https" }
    }

    override fun fetch(): UpdateManifest {
        val json = HttpManifestSource.fetchText(
            fetcher, apiUrl,
            headerProvider.headers(apiUrl) + mapOf("X-GitHub-Api-Version" to "2022-11-28"),
        )
        val assetUrl = GitHubReleases.findManifestAssetUrl(json, manifestAssetName, allowPrerelease)
            ?: throw IOException("No '$manifestAssetName' asset in the release")
        return ManifestParser.parse(HttpManifestSource.fetchText(fetcher, assetUrl, headerProvider.headers(assetUrl)))
    }
}

object GitHubReleases {
    const val DEFAULT_MANIFEST_ASSET = "update-manifest.json"

    /** Direct, API-free URL of an asset of the latest non-prerelease release. */
    fun latestAssetUrl(owner: String, repo: String, assetName: String = DEFAULT_MANIFEST_ASSET, host: String = "github.com"): String {
        require(owner.matches(SAFE) && repo.matches(SAFE) && assetName.matches(SAFE)) { "unsafe name" }
        return "https://$host/$owner/$repo/releases/latest/download/$assetName"
    }

    fun latestReleaseApiUrl(owner: String, repo: String, apiHost: String = "api.github.com"): String {
        require(owner.matches(SAFE) && repo.matches(SAFE)) { "unsafe name" }
        return "https://$apiHost/repos/$owner/$repo/releases/latest"
    }

    /**
     * [json] is one release object or a list of releases (newest first, as the API returns them).
     * Drafts are skipped; pre-releases too unless [allowPrerelease]. Returns the https
     * `browser_download_url` of the asset called [assetName], or null.
     */
    fun findManifestAssetUrl(json: String, assetName: String, allowPrerelease: Boolean): String? {
        val root = try { MiniJson.parse(json) } catch (e: MiniJson.JsonException) { return null }
        val releases: List<Any?> = when (root) {
            is Map<*, *> -> listOf(root)
            is List<*> -> root
            else -> return null
        }
        for (r in releases) {
            val o = r as? Map<*, *> ?: continue
            if (o["draft"] == true) continue
            if (o["prerelease"] == true && !allowPrerelease) continue
            val assets = o["assets"] as? List<*> ?: continue
            for (a in assets) {
                val ao = a as? Map<*, *> ?: continue
                if (ao["name"] == assetName) {
                    val u = ao["browser_download_url"] as? String
                    if (ManifestParser.isHttps(u)) return u
                }
            }
        }
        return null
    }

    private val SAFE = Regex("^[A-Za-z0-9._-]{1,100}$")
}
