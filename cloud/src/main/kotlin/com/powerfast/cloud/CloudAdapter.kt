package com.powerfast.cloud

import com.powerfast.discovery.util.Json
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.net.SourceException

/** Transfer mode as a task attribute (R-0057). */
enum class TransferMode { DIRECT_DOWNLOAD, REMOTE_TRANSFER, SYNCHRONISATION, SERVER_SIDE_TRANSFER, UPLOAD }

data class CloudItem(
    val id: String,
    val name: String,
    val isFolder: Boolean,
    val sizeBytes: Long?,
    val mimeType: String?,
    val modified: String?,
    /** Lower-case hex digests by algorithm ("md5", "sha1", "sha256", "quickxor" is base64) when the provider gives them. */
    val hashes: Map<String, String> = emptyMap(),
    /** Provider document that has no bytes of its own and must be exported (A-0413). */
    val needsExport: Boolean = false,
    val path: String? = null,
)

data class CloudPage(val items: List<CloudItem>, val nextPageToken: String?)
data class Quota(val usedBytes: Long?, val totalBytes: Long?)

/** What the download engine needs: a URL and the headers to send. toString never prints the headers. */
class DownloadTarget(val request: HttpRequest, val fileName: String, val sizeBytes: Long?, val supportsRanges: Boolean, val expectedHashes: Map<String, String> = emptyMap()) {
    override fun toString(): String = "DownloadTarget($fileName, $sizeBytes bytes)"
}

/**
 * A cloud storage provider reached only through its official API with the user's own sign-in.
 * Nothing here scrapes web pages, bypasses a quota or downloads what the account may not read.
 */
interface CloudAdapter {
    val providerId: String
    fun list(folderId: String?, pageToken: String? = null): CloudPage
    fun metadata(id: String): CloudItem
    /** [exportMime] chooses the export format for documents that need export. */
    fun download(item: CloudItem, exportMime: String? = null): DownloadTarget
    fun quota(): Quota
    /** Server-side copy inside this remote (R-0058): no bytes pass through the device. Returns the new item's id, or null while the provider copies asynchronously. */
    fun copy(id: String, destinationFolderId: String, newName: String? = null): String?

    /** Every item below [folderId], depth first, with paths. Stops at [maxItems]. */
    fun walk(folderId: String?, maxItems: Int = 10_000, maxDepth: Int = 20): List<CloudItem> {
        val out = ArrayList<CloudItem>()
        val visited = HashSet<String>()
        fun go(id: String?, prefix: String, depth: Int) {
            if (depth > maxDepth || (id != null && !visited.add(id))) return
            var token: String? = null
            do {
                val page = list(id, token)
                for (i in page.items) {
                    if (out.size >= maxItems) return
                    val safe = i.name.replace('/', '_').replace('\\', '_').let { if (it == "." || it == "..") "_" else it }
                    val p = prefix + safe
                    if (i.isFolder) go(i.id, "$p/", depth + 1) else out += i.copy(path = p)
                }
                token = page.nextPageToken
            } while (token != null && out.size < maxItems)
        }
        go(folderId, "", 0)
        return out
    }
}

/** Shared plumbing: bearer token, JSON, provider-neutral error codes. */
abstract class ApiClient(protected val http: HttpFetcher, protected val oauth: OAuthClient) {
    protected fun auth(): Map<String, String> = mapOf("Authorization" to "Bearer " + oauth.accessToken())

    protected fun call(request: HttpRequest): HttpResponse {
        val r = http.fetch(request)
        if (r.isSuccess) return r
        throw mapError(r)
    }

    protected fun json(r: HttpResponse): Map<*, *> = try { Json.parse(r.text()) as? Map<*, *> } catch (e: Exception) { null } ?: throw SourceException("bad-answer", "the service answer is not JSON")

    protected open fun mapError(r: HttpResponse): SourceException {
        val retry = r.header("retry-after")?.toLongOrNull()
        return when (r.status) {
            401 -> SourceException("sign-in-required", "the service rejected the sign-in")
            403 -> SourceException("forbidden", "the account may not access this item")
            404 -> SourceException("not-found", "the item does not exist or is not shared with this account")
            429 -> SourceException("rate-limited", "the service asks to slow down", retry ?: 30)
            507 -> SourceException("quota-exceeded", "storage quota exceeded")
            in 500..599 -> SourceException("server-error", "the service answered HTTP ${r.status}", retry)
            else -> SourceException("http-${r.status}", "the service answered HTTP ${r.status}")
        }
    }
}
