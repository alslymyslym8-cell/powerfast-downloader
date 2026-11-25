package com.powerfast.cloud

import com.powerfast.discovery.util.Json
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.net.SourceException
import com.powerfast.plugins.net.Urls
import java.util.Base64

/** A link the user pasted, recognised as a cloud item (no network needed). */
data class CloudLink(val providerId: String, val id: String, val isFolder: Boolean, val resourceKey: String? = null)

/** Google Drive API v3 (A-0412 files and folders, A-0413 document export, A-0414 public links, abuse flag, quota). */
class GoogleDriveAdapter(http: HttpFetcher, oauth: OAuthClient, private val base: String = "https://www.googleapis.com/drive/v3") : ApiClient(http, oauth), CloudAdapter {
    override val providerId = "google-drive"
    private val fields = "id,name,mimeType,size,modifiedTime,md5Checksum,sha256Checksum,capabilities/canDownload"

    private fun item(m: Map<*, *>): CloudItem {
        val mime = m["mimeType"] as? String
        val hashes = buildMap { (m["md5Checksum"] as? String)?.let { put("md5", it.lowercase()) }; (m["sha256Checksum"] as? String)?.let { put("sha256", it.lowercase()) } }
        return CloudItem(m["id"] as? String ?: throw SourceException("bad-answer", "item without id"), m["name"] as? String ?: "untitled", mime == FOLDER,
            (m["size"] as? String)?.toLongOrNull() ?: (m["size"] as? Number)?.toLong(), mime, m["modifiedTime"] as? String, hashes, needsExport = mime != null && mime in EXPORTS)
    }

    override fun list(folderId: String?, pageToken: String?): CloudPage {
        val id = (folderId ?: "root").also { requireId(it) }
        val url = Urls.withQuery("$base/files", mapOf("q" to "'$id' in parents and trashed = false", "fields" to "nextPageToken,files($fields)", "pageSize" to "200",
            "orderBy" to "folder,name", "supportsAllDrives" to "true", "includeItemsFromAllDrives" to "true", "pageToken" to pageToken))
        val m = json(call(HttpRequest.get(url, auth())))
        return CloudPage((m["files"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().map { item(it) }, m["nextPageToken"] as? String)
    }

    override fun metadata(id: String): CloudItem {
        requireId(id)
        return item(json(call(HttpRequest.get(Urls.withQuery("$base/files/$id", mapOf("fields" to fields, "supportsAllDrives" to "true")), auth()))))
    }

    override fun download(item: CloudItem, exportMime: String?): DownloadTarget = download(item, exportMime, acknowledgeAbuse = false)

    /**
     * [acknowledgeAbuse] is the Drive API's own parameter for a file Google flagged as possibly harmful;
     * it is sent only after the user read the warning and confirmed (A-0414). It does not lift any quota.
     */
    fun download(item: CloudItem, exportMime: String?, acknowledgeAbuse: Boolean): DownloadTarget {
        requireId(item.id)
        if (item.isFolder) throw SourceException("is-folder", "a folder is downloaded item by item")
        if (item.needsExport) {
            val choices = EXPORTS.getValue(item.mimeType!!)
            val target = exportMime ?: choices.first().first
            val ext = choices.firstOrNull { it.first == target }?.second ?: throw SourceException("export-format", "this document cannot be exported as $target")
            val url = Urls.withQuery("$base/files/${item.id}/export", mapOf("mimeType" to target))
            return DownloadTarget(HttpRequest.get(url, auth()), if (item.name.endsWith(".$ext")) item.name else "${item.name}.$ext", null, supportsRanges = false)
        }
        val url = Urls.withQuery("$base/files/${item.id}", mapOf("alt" to "media", "supportsAllDrives" to "true", "acknowledgeAbuse" to if (acknowledgeAbuse) "true" else null))
        return DownloadTarget(HttpRequest.get(url, auth()), item.name, item.sizeBytes, supportsRanges = true, expectedHashes = item.hashes)
    }

    fun exportChoices(item: CloudItem): List<Pair<String, String>> = EXPORTS[item.mimeType].orEmpty()

    override fun quota(): Quota {
        val q = json(call(HttpRequest.get("$base/about?fields=storageQuota", auth())))["storageQuota"] as? Map<*, *>
        return Quota((q?.get("usage") as? String)?.toLongOrNull(), (q?.get("limit") as? String)?.toLongOrNull())
    }

    override fun copy(id: String, destinationFolderId: String, newName: String?): String? {
        requireId(id); requireId(destinationFolderId)
        val body = Json.write(buildMap { put("parents", listOf(destinationFolderId)); newName?.let { put("name", it) } }, indent = false)
        return json(call(HttpRequest.postJson("$base/files/$id/copy?supportsAllDrives=true&fields=id", body, auth())))["id"] as? String
    }

    /** Drive's own reasons, kept apart so the UI can explain them. None of them is worked around. */
    override fun mapError(r: HttpResponse): SourceException {
        val reason = try { ((((Json.parse(r.text()) as? Map<*, *>)?.get("error") as? Map<*, *>)?.get("errors") as? List<*>)?.firstOrNull() as? Map<*, *>)?.get("reason") as? String } catch (e: Exception) { null }
        return when (reason) {
            "downloadQuotaExceeded" -> SourceException("download-quota", "the owner's download quota for this file is exceeded; try again later")
            "cannotDownloadAbusiveFile" -> SourceException("abuse-flag", "Google flagged this file as possibly harmful; confirm to download it anyway")
            "userRateLimitExceeded", "rateLimitExceeded" -> SourceException("rate-limited", "Drive asks to slow down", r.header("retry-after")?.toLongOrNull() ?: 30)
            "storageQuotaExceeded" -> SourceException("quota-exceeded", "storage quota exceeded")
            "cannotDownloadFile", "fileNotDownloadable" -> SourceException("not-downloadable", "the owner disabled download for this item")
            else -> super.mapError(r)
        }
    }

    companion object {
        const val FOLDER = "application/vnd.google-apps.folder"
        /** Workspace type → (export MIME, extension), preferred first. */
        val EXPORTS: Map<String, List<Pair<String, String>>> = mapOf(
            "application/vnd.google-apps.document" to listOf("application/vnd.openxmlformats-officedocument.wordprocessingml.document" to "docx", "application/pdf" to "pdf", "application/vnd.oasis.opendocument.text" to "odt", "text/plain" to "txt", "application/epub+zip" to "epub"),
            "application/vnd.google-apps.spreadsheet" to listOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" to "xlsx", "application/pdf" to "pdf", "application/vnd.oasis.opendocument.spreadsheet" to "ods", "text/csv" to "csv"),
            "application/vnd.google-apps.presentation" to listOf("application/vnd.openxmlformats-officedocument.presentationml.presentation" to "pptx", "application/pdf" to "pdf", "application/vnd.oasis.opendocument.presentation" to "odp"),
            "application/vnd.google-apps.drawing" to listOf("image/png" to "png", "application/pdf" to "pdf", "image/svg+xml" to "svg"),
        )
        private val ID = Regex("^[A-Za-z0-9_-]{5,128}$")
        internal fun requireId(id: String) { if (id != "root" && id != "appDataFolder" && !ID.matches(id)) throw SourceException("bad-id", "not a Drive item id") }

        /** Recognises Drive and Docs links. The item is then read through the API with the user's sign-in. */
        fun parseLink(url: String): CloudLink? {
            val host = Urls.host(url) ?: return null
            if (host != "drive.google.com" && host != "docs.google.com") return null
            val path = url.substringAfter(host).substringBefore('?').substringBefore('#')
            val query = Urls.parseQuery(url.substringAfter('?', "").substringBefore('#'))
            val key = query["resourcekey"]
            Regex("^/(?:drive/)?(?:u/\\d+/)?folders/([A-Za-z0-9_-]{5,128})").find(path)?.let { return CloudLink("google-drive", it.groupValues[1], true, key) }
            Regex("^/(?:file|document|spreadsheets|presentation|drawings)/(?:u/\\d+/)?d/([A-Za-z0-9_-]{5,128})").find(path)?.let { return CloudLink("google-drive", it.groupValues[1], false, key) }
            if (path == "/open" || path == "/uc") query["id"]?.takeIf { ID.matches(it) }?.let { return CloudLink("google-drive", it, false, key) }
            return null
        }
    }
}

/** Dropbox API v2 (A-0416). */
class DropboxAdapter(http: HttpFetcher, oauth: OAuthClient, private val api: String = "https://api.dropboxapi.com/2", private val content: String = "https://content.dropboxapi.com/2") : ApiClient(http, oauth), CloudAdapter {
    override val providerId = "dropbox"

    private fun item(m: Map<*, *>): CloudItem = CloudItem(m["id"] as? String ?: m["path_lower"] as? String ?: throw SourceException("bad-answer", "entry without id"), m["name"] as? String ?: "untitled",
        m[".tag"] == "folder", (m["size"] as? Number)?.toLong(), null, m["server_modified"] as? String,
        buildMap { (m["content_hash"] as? String)?.let { put("dropbox-content-hash", it.lowercase()) } }, needsExport = (m["is_downloadable"] == false), path = m["path_display"] as? String)

    override fun list(folderId: String?, pageToken: String?): CloudPage {
        val r = if (pageToken != null) call(HttpRequest.postJson("$api/files/list_folder/continue", Json.write(mapOf("cursor" to pageToken), indent = false), auth()))
        else call(HttpRequest.postJson("$api/files/list_folder", Json.write(mapOf("path" to (folderId ?: ""), "limit" to 500, "include_non_downloadable_files" to true), indent = false), auth()))
        val m = json(r)
        return CloudPage((m["entries"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().map { item(it) }, if (m["has_more"] == true) m["cursor"] as? String else null)
    }

    override fun metadata(id: String): CloudItem = item(json(call(HttpRequest.postJson("$api/files/get_metadata", Json.write(mapOf("path" to id), indent = false), auth()))))

    override fun download(item: CloudItem, exportMime: String?): DownloadTarget {
        if (item.isFolder) throw SourceException("is-folder", "a folder is downloaded item by item")
        val endpoint = if (item.needsExport) "export" else "download"
        // Dropbox-API-Arg must be HTTP-header-safe JSON: non-ASCII characters are \u-escaped.
        val arg = headerSafe(Json.write(mapOf("path" to item.id), indent = false))
        return DownloadTarget(HttpRequest("POST", "$content/files/$endpoint", auth() + ("Dropbox-API-Arg" to arg)), item.name, item.sizeBytes, supportsRanges = !item.needsExport, expectedHashes = item.hashes)
    }

    override fun quota(): Quota {
        val m = json(call(HttpRequest("POST", "$api/users/get_space_usage", auth())))
        return Quota((m["used"] as? Number)?.toLong(), ((m["allocation"] as? Map<*, *>)?.get("allocated") as? Number)?.toLong())
    }

    override fun copy(id: String, destinationFolderId: String, newName: String?): String? {
        val src = metadata(id)
        val to = destinationFolderId.trimEnd('/') + "/" + (newName ?: src.name)
        val m = json(call(HttpRequest.postJson("$api/files/copy_v2", Json.write(mapOf("from_path" to id, "to_path" to to, "autorename" to true), indent = false), auth())))
        return (m["metadata"] as? Map<*, *>)?.get("id") as? String
    }

    override fun mapError(r: HttpResponse): SourceException {
        val summary = try { (Json.parse(r.text()) as? Map<*, *>)?.get("error_summary") as? String } catch (e: Exception) { null } ?: ""
        return when {
            r.status == 409 && summary.startsWith("path/not_found") -> SourceException("not-found", "the item does not exist")
            r.status == 409 && summary.contains("restricted_content") -> SourceException("not-downloadable", "Dropbox restricts this content")
            r.status == 409 && summary.contains("insufficient_space") -> SourceException("quota-exceeded", "storage quota exceeded")
            r.status == 409 -> SourceException("conflict", "Dropbox refused the request")
            else -> super.mapError(r)
        }
    }

    companion object {
        fun headerSafe(json: String): String = buildString { for (c in json) if (c.code in 0x20..0x7e) append(c) else append("\\u%04x".format(c.code)) }

        fun parseLink(url: String): CloudLink? {
            val host = Urls.host(url) ?: return null
            if (host != "www.dropbox.com" && host != "dropbox.com") return null
            val path = url.substringAfter(host).substringBefore('?')
            return when {
                path.startsWith("/scl/fo/") || path.startsWith("/sh/") -> CloudLink("dropbox", url, true)
                path.startsWith("/scl/fi/") || path.startsWith("/s/") -> CloudLink("dropbox", url, false)
                else -> null
            }
        }
    }
}

/** Microsoft Graph v1.0 for OneDrive and SharePoint document libraries (A-0415). */
class OneDriveAdapter(http: HttpFetcher, oauth: OAuthClient, private val base: String = "https://graph.microsoft.com/v1.0") : ApiClient(http, oauth), CloudAdapter {
    override val providerId = "onedrive"
    private val select = "id,name,size,file,folder,lastModifiedDateTime,package"

    private fun item(m: Map<*, *>): CloudItem {
        val file = m["file"] as? Map<*, *>
        val h = file?.get("hashes") as? Map<*, *>
        val hashes = buildMap {
            (h?.get("sha256Hash") as? String)?.let { put("sha256", it.lowercase()) }
            (h?.get("sha1Hash") as? String)?.let { put("sha1", it.lowercase()) }
            (h?.get("quickXorHash") as? String)?.let { put("quickxor", it) }
        }
        return CloudItem(m["id"] as? String ?: throw SourceException("bad-answer", "item without id"), m["name"] as? String ?: "untitled", m["folder"] != null,
            (m["size"] as? Number)?.toLong(), file?.get("mimeType") as? String, m["lastModifiedDateTime"] as? String, hashes, needsExport = m["package"] != null)
    }

    private fun itemPath(id: String?): String = if (id == null) "/me/drive/root" else { requireId(id); if (id.contains('!') && id.startsWith("share:")) "/shares/${id.removePrefix("share:")}/driveItem" else "/me/drive/items/$id" }

    override fun list(folderId: String?, pageToken: String?): CloudPage {
        val url = pageToken?.also { if (!it.startsWith("$base/")) throw SourceException("bad-page", "page link is not a Graph address") }
            ?: "$base${itemPath(folderId)}/children?\$select=$select&\$top=200"
        val m = json(call(HttpRequest.get(url, auth())))
        return CloudPage((m["value"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().map { item(it) }, m["@odata.nextLink"] as? String)
    }

    override fun metadata(id: String): CloudItem = item(json(call(HttpRequest.get("$base${itemPath(id)}?\$select=$select", auth()))))

    override fun download(item: CloudItem, exportMime: String?): DownloadTarget {
        if (item.isFolder) throw SourceException("is-folder", "a folder is downloaded item by item")
        if (item.needsExport) throw SourceException("not-downloadable", "OneNote notebooks and similar packages have no file content")
        return DownloadTarget(HttpRequest.get("$base${itemPath(item.id)}/content", auth()), item.name, item.sizeBytes, supportsRanges = true, expectedHashes = item.hashes)
    }

    override fun quota(): Quota {
        val q = json(call(HttpRequest.get("$base/me/drive?\$select=quota", auth())))["quota"] as? Map<*, *>
        return Quota((q?.get("used") as? Number)?.toLong(), (q?.get("total") as? Number)?.toLong())
    }

    /** Graph copies asynchronously (202 + monitor URL): the result is null and the copy appears when the service finishes. */
    override fun copy(id: String, destinationFolderId: String, newName: String?): String? {
        requireId(destinationFolderId)
        val body = Json.write(buildMap { put("parentReference", mapOf("id" to destinationFolderId)); newName?.let { put("name", it) } }, indent = false)
        call(HttpRequest.postJson("$base${itemPath(id)}/copy", body, auth()))
        return null
    }

    companion object {
        private val ID = Regex("^(?:share:)?[A-Za-z0-9!_.-]{3,300}$")
        internal fun requireId(id: String) { if (!ID.matches(id)) throw SourceException("bad-id", "not a OneDrive item id") }

        /** Graph "shares" token for a sharing link: "u!" + base64url of the link. */
        fun shareToken(sharingUrl: String): String = "u!" + Base64.getUrlEncoder().withoutPadding().encodeToString(sharingUrl.toByteArray(Charsets.UTF_8))

        fun parseLink(url: String): CloudLink? {
            val host = Urls.host(url) ?: return null
            val isOneDrive = host == "1drv.ms" || host == "onedrive.live.com" || host.endsWith(".sharepoint.com")
            if (!isOneDrive || !url.startsWith("https://")) return null
            return CloudLink("onedrive", "share:" + shareToken(url), isFolder = url.contains("/:f:/") || url.contains("/f/"))
        }
    }
}

object CloudLinks {
    /** Which configured provider a pasted link belongs to; null for anything else. */
    fun recognise(url: String): CloudLink? = GoogleDriveAdapter.parseLink(url) ?: DropboxAdapter.parseLink(url) ?: OneDriveAdapter.parseLink(url)
}
