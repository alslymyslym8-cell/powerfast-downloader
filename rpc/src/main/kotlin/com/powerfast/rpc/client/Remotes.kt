package com.powerfast.rpc.client

import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpRequest
import com.powerfast.r3.common.Json
import com.powerfast.r3.common.Urls
import com.powerfast.r3.common.list
import com.powerfast.r3.common.long
import com.powerfast.r3.common.obj
import com.powerfast.r3.common.str
import java.io.IOException
import java.util.Base64

enum class RemoteKind { ARIA2, TRANSMISSION, QBITTORRENT }

/**
 * A remote download server the app controls (A-0461…A-0468, A-0462 profiles). The password / secret is held
 * apart by the app's encrypted store; [toString] and [toMap] never include it. Plain http is accepted only
 * for local-network addresses unless [allowPlainHttp] is set by the user (A-0463 connection methods).
 */
data class ServerProfile(
    val name: String,
    val kind: RemoteKind,
    val baseUrl: String,
    val user: String = "",
    val secret: String = "",
    /** Connect when the app starts (FDM-0273). */
    val autoConnect: Boolean = false,
    val allowPlainHttp: Boolean = false,
    /** Web address that serves the server's download folder, for "download from server to phone" (A-0466). */
    val filesBaseUrl: String = "",
    /** The server's download folder that [filesBaseUrl] maps to. */
    val filesRoot: String = "",
) {
    override fun toString(): String = "ServerProfile($name, $kind, ${Urls.redact(baseUrl)})"

    fun toMap(): Map<String, Any?> = linkedMapOf("name" to name, "kind" to kind.name, "baseUrl" to baseUrl, "user" to user, "autoConnect" to autoConnect, "allowPlainHttp" to allowPlainHttp,
        "filesBaseUrl" to filesBaseUrl, "filesRoot" to filesRoot)

    fun problem(): String? {
        val u = Urls.parse(baseUrl) ?: return "address_invalid"
        val host = u.host ?: return "address_invalid"
        return when (u.scheme.lowercase()) {
            "https" -> null
            "http" -> if (allowPlainHttp || isLocal(host)) null else "plain_http_needs_opt_in"
            else -> "address_invalid"
        }
    }

    companion object {
        fun isLocal(host: String): Boolean {
            val h = host.lowercase()
            if (h == "localhost" || h.endsWith(".local") || h.endsWith(".lan") || h == "::1") return true
            val p = h.split('.').map { it.toIntOrNull() ?: return false }
            return p.size == 4 && (p[0] == 10 || p[0] == 127 || (p[0] == 192 && p[1] == 168) || (p[0] == 172 && p[1] in 16..31))
        }

        fun fromMap(m: Map<String, Any?>, secret: String = ""): ServerProfile? {
            val kind = try { RemoteKind.valueOf(m.str("kind") ?: return null) } catch (_: Exception) { return null }
            return ServerProfile(m.str("name") ?: return null, kind, m.str("baseUrl") ?: return null, m.str("user") ?: "", secret, m["autoConnect"] == true, m["allowPlainHttp"] == true,
                m.str("filesBaseUrl") ?: "", m.str("filesRoot") ?: "")
        }

        fun listToJson(profiles: List<ServerProfile>): String = Json.stringify(profiles.map { it.toMap() })

        @Suppress("UNCHECKED_CAST")
        fun listFromJson(text: String): List<ServerProfile> = try { (Json.parse(text) as? List<*>)?.mapNotNull { (it as? Map<String, Any?>)?.let { m -> fromMap(m) } } ?: emptyList() } catch (_: Json.ParseException) { emptyList() }
    }
}

data class RemoteTask(val id: String, val name: String, val status: Status, val totalBytes: Long, val doneBytes: Long, val downBytesPerSecond: Long, val upBytesPerSecond: Long = 0, val folder: String = "", val error: String? = null) {
    enum class Status { ACTIVE, WAITING, PAUSED, COMPLETE, ERROR, SEEDING, CHECKING, UNKNOWN }
    val percent: Int get() = if (totalBytes <= 0) 0 else (doneBytes * 100 / totalBytes).toInt().coerceIn(0, 100)
}

data class RemoteStats(val downBytesPerSecond: Long, val upBytesPerSecond: Long, val active: Int, val version: String = "")

class RemoteException(message: String, val authFailed: Boolean = false) : IOException(message)

/** One interface for every kind of server, so the UI and the hand-off actions (A-0475…A-0477) do not care which it is. */
interface RemoteClient {
    val profile: ServerProfile
    fun stats(): RemoteStats
    fun list(): List<RemoteTask>
    /** Adds a link (http(s), ftp, magnet); returns the server's id for it when the server gives one. */
    fun add(uri: String, paused: Boolean = false, folder: String? = null): String?
    fun pause(id: String)
    fun resume(id: String)
    fun remove(id: String, deleteData: Boolean = false)

    companion object {
        fun create(profile: ServerProfile, http: HttpClient): RemoteClient {
            profile.problem()?.let { throw RemoteException(it) }
            return when (profile.kind) {
                RemoteKind.ARIA2 -> Aria2Client(profile, http)
                RemoteKind.TRANSMISSION -> TransmissionClient(profile, http)
                RemoteKind.QBITTORRENT -> QBittorrentClient(profile, http)
            }
        }
    }
}

private const val MAX_REPLY = 16 shl 20

/** aria2 JSON-RPC client (A-0461). */
class Aria2Client(override val profile: ServerProfile, private val http: HttpClient) : RemoteClient {
    private var nextId = 1
    private val endpoint = profile.baseUrl.trimEnd('/').let { if (it.endsWith("/jsonrpc")) it else "$it/jsonrpc" }

    private fun call(method: String, vararg params: Any?): Any? {
        val body = Json.stringify(linkedMapOf("jsonrpc" to "2.0", "id" to "pf${nextId++}", "method" to method, "params" to (if (profile.secret.isEmpty()) emptyList() else listOf("token:${profile.secret}")) + params.toList()))
        http.execute(HttpRequest(endpoint, "POST", mapOf("Content-Type" to "application/json"), body.toByteArray(Charsets.UTF_8))).use { r ->
            val m = try { Json.parseObject(r.text(MAX_REPLY)) } catch (_: Json.ParseException) { throw RemoteException("HTTP ${r.code}: not an aria2 answer") }
            m.obj("error")?.let { e -> val msg = e.str("message") ?: "error"; throw RemoteException(msg, authFailed = msg.contains("Unauthorized", true)) }
            return m["result"]
        }
    }

    private val keys = listOf("gid", "status", "totalLength", "completedLength", "downloadSpeed", "uploadSpeed", "dir", "files", "errorMessage", "bittorrent")

    @Suppress("UNCHECKED_CAST")
    private fun task(m: Map<String, Any?>): RemoteTask {
        val path = ((m.list("files")?.firstOrNull() as? Map<String, Any?>)?.str("path") ?: "")
        val name = m.obj("bittorrent")?.obj("info")?.str("name") ?: path.substringAfterLast('/').ifEmpty { ((m.list("files")?.firstOrNull() as? Map<String, Any?>)?.list("uris")?.firstOrNull() as? Map<String, Any?>)?.str("uri")?.let { Urls.fileName(it) } ?: m.str("gid") ?: "" }
        val status = when (m.str("status")) { "active" -> RemoteTask.Status.ACTIVE; "waiting" -> RemoteTask.Status.WAITING; "paused" -> RemoteTask.Status.PAUSED; "complete" -> RemoteTask.Status.COMPLETE; "error" -> RemoteTask.Status.ERROR; else -> RemoteTask.Status.UNKNOWN }
        return RemoteTask(m.str("gid") ?: "", name, status, m.long("totalLength") ?: 0, m.long("completedLength") ?: 0, m.long("downloadSpeed") ?: 0, m.long("uploadSpeed") ?: 0, m.str("dir") ?: "", m.str("errorMessage"))
    }

    @Suppress("UNCHECKED_CAST")
    private fun tasks(v: Any?): List<RemoteTask> = (v as? List<*>)?.mapNotNull { (it as? Map<String, Any?>)?.let { m -> task(m) } } ?: emptyList()

    override fun stats(): RemoteStats {
        @Suppress("UNCHECKED_CAST") val s = call("aria2.getGlobalStat") as? Map<String, Any?> ?: emptyMap()
        @Suppress("UNCHECKED_CAST") val v = try { call("aria2.getVersion") as? Map<String, Any?> } catch (_: RemoteException) { null }
        return RemoteStats(s.long("downloadSpeed") ?: 0, s.long("uploadSpeed") ?: 0, (s.long("numActive") ?: 0).toInt(), v?.str("version") ?: "")
    }

    override fun list(): List<RemoteTask> = tasks(call("aria2.tellActive", keys)) + tasks(call("aria2.tellWaiting", 0, 1000, keys)) + tasks(call("aria2.tellStopped", 0, 1000, keys))

    override fun add(uri: String, paused: Boolean, folder: String?): String? {
        val o = LinkedHashMap<String, Any?>()
        if (paused) o["pause"] = "true"
        folder?.let { o["dir"] = it }
        return call("aria2.addUri", listOf(uri), o) as? String
    }

    override fun pause(id: String) { call("aria2.pause", id) }
    override fun resume(id: String) { call("aria2.unpause", id) }
    override fun remove(id: String, deleteData: Boolean) { try { call("aria2.remove", id) } catch (e: RemoteException) { if (e.authFailed) throw e; call("aria2.removeDownloadResult", id) } }

    /** Direct download from the server to the phone (A-0466): the web address of a finished file, when the profile maps the folder. */
    fun fileUrl(task: RemoteTask): String? = Companion.fileUrl(profile, task.folder, task.name)

    companion object {
        fun fileUrl(profile: ServerProfile, folder: String, name: String): String? {
            if (profile.filesBaseUrl.isEmpty() || name.isEmpty() || name.contains("..")) return null
            val root = profile.filesRoot.trimEnd('/')
            val f = folder.trimEnd('/')
            if (root.isNotEmpty() && f != root && !f.startsWith("$root/")) return null
            val rel = (if (root.isEmpty()) "" else f.removePrefix(root)).trim('/')
            if (rel.split('/').any { it == ".." }) return null
            return profile.filesBaseUrl.trimEnd('/') + "/" + (if (rel.isEmpty()) emptyList() else rel.split('/')).plus(name.split('/')).joinToString("/") { Urls.percentEncode(it) }
        }
    }
}

/** Transmission RPC client (A-0468): session-id handshake (409), optional Basic auth. */
class TransmissionClient(override val profile: ServerProfile, private val http: HttpClient) : RemoteClient {
    private val endpoint = profile.baseUrl.trimEnd('/').let { if (it.endsWith("/rpc")) it else "$it/transmission/rpc" }
    @Volatile private var sessionId: String? = null

    private fun call(method: String, args: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val body = Json.stringify(linkedMapOf("method" to method, "arguments" to args)).toByteArray(Charsets.UTF_8)
        repeat(2) {
            val h = LinkedHashMap<String, String>()
            h["Content-Type"] = "application/json"
            sessionId?.let { s -> h["X-Transmission-Session-Id"] = s }
            if (profile.user.isNotEmpty() || profile.secret.isNotEmpty()) h["Authorization"] = "Basic " + Base64.getEncoder().encodeToString("${profile.user}:${profile.secret}".toByteArray(Charsets.UTF_8))
            http.execute(HttpRequest(endpoint, "POST", h, body)).use { r ->
                when (r.code) {
                    409 -> { sessionId = r.header("X-Transmission-Session-Id") ?: throw RemoteException("no session id from the server"); return@use }
                    401, 403 -> throw RemoteException("sign-in refused", authFailed = true)
                    200 -> {
                        val m = try { Json.parseObject(r.text(MAX_REPLY)) } catch (_: Json.ParseException) { throw RemoteException("not a Transmission answer") }
                        if (m.str("result") != "success") throw RemoteException(m.str("result") ?: "error")
                        return m.obj("arguments") ?: emptyMap()
                    }
                    else -> throw RemoteException("HTTP ${r.code}")
                }
            }
        }
        throw RemoteException("session handshake failed")
    }

    private fun ids(id: String): List<Any> = listOf(id.toLongOrNull() ?: id)

    override fun stats(): RemoteStats {
        val s = call("session-stats")
        val v = try { call("session-get", mapOf("fields" to listOf("version"))).str("version") } catch (_: RemoteException) { null }
        return RemoteStats(s.long("downloadSpeed") ?: 0, s.long("uploadSpeed") ?: 0, (s.long("activeTorrentCount") ?: 0).toInt(), v ?: "")
    }

    @Suppress("UNCHECKED_CAST")
    override fun list(): List<RemoteTask> = (call("torrent-get", mapOf("fields" to listOf("id", "name", "status", "totalSize", "sizeWhenDone", "leftUntilDone", "rateDownload", "rateUpload", "downloadDir", "errorString", "error")))
        .list("torrents") ?: emptyList()).mapNotNull { it as? Map<String, Any?> }.map { t ->
        val total = t.long("sizeWhenDone") ?: t.long("totalSize") ?: 0
        val status = when {
            (t.long("error") ?: 0) != 0L -> RemoteTask.Status.ERROR
            else -> when (t.long("status")?.toInt()) { 0 -> if ((t.long("leftUntilDone") ?: 1) == 0L && total > 0) RemoteTask.Status.COMPLETE else RemoteTask.Status.PAUSED; 1, 2 -> RemoteTask.Status.CHECKING; 3, 5 -> RemoteTask.Status.WAITING; 4 -> RemoteTask.Status.ACTIVE; 6 -> RemoteTask.Status.SEEDING; else -> RemoteTask.Status.UNKNOWN }
        }
        RemoteTask((t.long("id") ?: 0).toString(), t.str("name") ?: "", status, total, total - (t.long("leftUntilDone") ?: 0), t.long("rateDownload") ?: 0, t.long("rateUpload") ?: 0, t.str("downloadDir") ?: "", t.str("errorString")?.takeIf { it.isNotEmpty() })
    }

    override fun add(uri: String, paused: Boolean, folder: String?): String? {
        val a = linkedMapOf<String, Any?>("filename" to uri, "paused" to paused)
        folder?.let { a["download-dir"] = it }
        val r = call("torrent-add", a)
        return ((r.obj("torrent-added") ?: r.obj("torrent-duplicate"))?.long("id"))?.toString()
    }

    override fun pause(id: String) { call("torrent-stop", mapOf("ids" to ids(id))) }
    override fun resume(id: String) { call("torrent-start", mapOf("ids" to ids(id))) }
    override fun remove(id: String, deleteData: Boolean) { call("torrent-remove", mapOf("ids" to ids(id), "delete-local-data" to deleteData)) }
}

/** qBittorrent WebAPI v2 client (A-0467): cookie login, form-encoded commands; "stop/start" (v5) with "pause/resume" (v4) fallback. */
class QBittorrentClient(override val profile: ServerProfile, private val http: HttpClient) : RemoteClient {
    private val base = profile.baseUrl.trimEnd('/')
    @Volatile private var cookie: String? = null

    private fun form(fields: Map<String, String>): ByteArray = fields.entries.joinToString("&") { Urls.percentEncode(it.key) + "=" + Urls.percentEncode(it.value) }.toByteArray(Charsets.UTF_8)

    private fun login() {
        http.execute(HttpRequest("$base/api/v2/auth/login", "POST", mapOf("Content-Type" to "application/x-www-form-urlencoded", "Referer" to base), form(mapOf("username" to profile.user, "password" to profile.secret)))).use { r ->
            val text = r.text(4096)
            val sid = r.headers("Set-Cookie").firstOrNull { it.startsWith("SID=") || it.contains("SID=") }?.substringBefore(';')
            if (r.code == 403) throw RemoteException("the server has banned this address after failed sign-ins", authFailed = true)
            if (r.code != 200 || text.trim() == "Fails." || sid == null) throw RemoteException("sign-in refused", authFailed = true)
            cookie = sid.trim()
        }
    }

    private fun request(path: String, fields: Map<String, String>? = null): Pair<Int, String> {
        repeat(2) { attempt ->
            if (cookie == null) login()
            val h = linkedMapOf("Cookie" to cookie!!, "Referer" to base)
            if (fields != null) h["Content-Type"] = "application/x-www-form-urlencoded"
            http.execute(HttpRequest("$base/api/v2/$path", if (fields == null) "GET" else "POST", h, fields?.let { form(it) })).use { r ->
                if (r.code == 403 && attempt == 0) { cookie = null; return@use }
                return r.code to r.text(MAX_REPLY)
            }
        }
        throw RemoteException("sign-in refused", authFailed = true)
    }

    private fun ok(path: String, fields: Map<String, String>): String { val (c, t) = request(path, fields); if (c !in 200..299) throw RemoteException("HTTP $c"); return t }

    override fun stats(): RemoteStats {
        val (c, t) = request("transfer/info")
        if (c != 200) throw RemoteException("HTTP $c")
        val m = try { Json.parseObject(t) } catch (_: Json.ParseException) { throw RemoteException("not a qBittorrent answer") }
        val v = try { request("app/version").second.trim().take(32) } catch (_: IOException) { "" }
        return RemoteStats(m.long("dl_info_speed") ?: 0, m.long("up_info_speed") ?: 0, 0, v)
    }

    @Suppress("UNCHECKED_CAST")
    override fun list(): List<RemoteTask> {
        val (c, t) = request("torrents/info")
        if (c != 200) throw RemoteException("HTTP $c")
        val l = try { Json.parse(t) as? List<*> } catch (_: Json.ParseException) { null } ?: throw RemoteException("not a qBittorrent answer")
        return l.mapNotNull { it as? Map<String, Any?> }.map { m ->
            val st = m.str("state") ?: ""
            val status = when {
                st in setOf("error", "missingFiles") -> RemoteTask.Status.ERROR
                st in setOf("uploading", "stalledUP", "forcedUP", "queuedUP") -> RemoteTask.Status.SEEDING
                st in setOf("pausedUP", "stoppedUP") -> RemoteTask.Status.COMPLETE
                st in setOf("pausedDL", "stoppedDL") -> RemoteTask.Status.PAUSED
                st in setOf("queuedDL") -> RemoteTask.Status.WAITING
                st.startsWith("checking") || st == "moving" -> RemoteTask.Status.CHECKING
                st in setOf("downloading", "stalledDL", "metaDL", "forcedDL", "allocating", "forcedMetaDL") -> RemoteTask.Status.ACTIVE
                else -> RemoteTask.Status.UNKNOWN
            }
            val total = m.long("size") ?: 0
            RemoteTask(m.str("hash") ?: "", m.str("name") ?: "", status, total, m.long("completed") ?: ((m["progress"] as? Number)?.toDouble()?.let { (it * total).toLong() } ?: 0), m.long("dlspeed") ?: 0, m.long("upspeed") ?: 0, m.str("save_path") ?: "")
        }
    }

    override fun add(uri: String, paused: Boolean, folder: String?): String? {
        val f = linkedMapOf("urls" to uri, "paused" to paused.toString(), "stopped" to paused.toString())
        folder?.let { f["savepath"] = it }
        if (ok("torrents/add", f).trim() == "Fails.") throw RemoteException("the server refused the link")
        return null
    }

    private fun either(newPath: String, oldPath: String, id: String) { val (c, _) = request(newPath, mapOf("hashes" to id)); if (c == 404) ok(oldPath, mapOf("hashes" to id)) else if (c !in 200..299) throw RemoteException("HTTP $c") }

    override fun pause(id: String) = either("torrents/stop", "torrents/pause", id)
    override fun resume(id: String) = either("torrents/start", "torrents/resume", id)
    override fun remove(id: String, deleteData: Boolean) { ok("torrents/delete", mapOf("hashes" to id, "deleteFiles" to deleteData.toString())) }
}

/** Remote notification service (A-0465): compares two polls and says what finished or failed in between. */
object RemoteWatcher {
    data class Change(val task: RemoteTask, val kind: Kind) { enum class Kind { COMPLETED, FAILED, ADDED, REMOVED } }

    fun diff(before: List<RemoteTask>, after: List<RemoteTask>): List<Change> {
        val old = before.associateBy { it.id }
        val out = ArrayList<Change>()
        val doneStates = setOf(RemoteTask.Status.COMPLETE, RemoteTask.Status.SEEDING)
        for (t in after) {
            val o = old[t.id]
            when {
                o == null -> out += Change(t, Change.Kind.ADDED)
                t.status in doneStates && o.status !in doneStates -> out += Change(t, Change.Kind.COMPLETED)
                t.status == RemoteTask.Status.ERROR && o.status != RemoteTask.Status.ERROR -> out += Change(t, Change.Kind.FAILED)
            }
        }
        val now = after.map { it.id }.toSet()
        before.filter { it.id !in now }.forEach { out += Change(it, Change.Kind.REMOVED) }
        return out
    }

    /** Actions that only make sense on this device are hidden while the list shows a remote server (FDM-0276). */
    val LOCAL_ONLY_ACTIONS = setOf("open_file", "open_folder", "share_file", "move_file", "rename_file", "extract_archive", "verify_checksum", "set_as_ringtone", "install_package")
    fun visibleActions(all: List<String>, remoteSession: Boolean): List<String> = if (remoteSession) all.filter { it !in LOCAL_ONLY_ACTIONS } else all
}
