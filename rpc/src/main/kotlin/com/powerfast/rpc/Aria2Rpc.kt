package com.powerfast.rpc

import com.powerfast.r3.common.Json
import com.powerfast.r3.common.Secrets

/**
 * aria2-compatible JSON-RPC 2.0 (A-0478, A-0481, A-0483, A-0488): the method set existing remotes (AriaNg,
 * browser add-ons) use to add, list and control downloads. Every call needs `token:<secret>` as its first
 * parameter (A-0479). Methods that would stop the app, write sessions, or run programs do not exist here.
 */
class Aria2Rpc(private val backend: RpcBackend, private val secret: String, val gids: GidMap = GidMap()) {
    class RpcError(val code: Int, message: String) : Exception(message)

    companion object {
        val METHODS = listOf("aria2.addUri", "aria2.remove", "aria2.forceRemove", "aria2.pause", "aria2.forcePause", "aria2.pauseAll", "aria2.forcePauseAll", "aria2.unpause", "aria2.unpauseAll",
            "aria2.tellStatus", "aria2.getUris", "aria2.getFiles", "aria2.tellActive", "aria2.tellWaiting", "aria2.tellStopped", "aria2.getGlobalStat", "aria2.getGlobalOption",
            "aria2.changeGlobalOption", "aria2.getOption", "aria2.purgeDownloadResult", "aria2.removeDownloadResult", "aria2.getVersion", "aria2.getSessionInfo",
            "system.multicall", "system.listMethods", "system.listNotifications")
        val NOTIFICATIONS = listOf("aria2.onDownloadStart", "aria2.onDownloadPause", "aria2.onDownloadStop", "aria2.onDownloadComplete", "aria2.onDownloadError")
        /** Methods that only read; the only ones a GET request may call (S-0100). */
        val READ_ONLY = setOf("aria2.tellStatus", "aria2.getUris", "aria2.getFiles", "aria2.tellActive", "aria2.tellWaiting", "aria2.tellStopped", "aria2.getGlobalStat", "aria2.getGlobalOption",
            "aria2.getOption", "aria2.getVersion", "aria2.getSessionInfo", "system.listMethods", "system.listNotifications")
        const val MAX_BATCH = 100
    }

    private val sessionId = Secrets.randomToken(20)

    /** Result of one HTTP body. [authFailed] feeds the login-failure ban. */
    class Reply(val body: String?, val authFailed: Boolean)

    fun handle(text: String, readOnly: Boolean = false): Reply {
        val parsed = try { Json.parse(text) } catch (_: Json.ParseException) { return Reply(error(null, -32700, "Parse error"), false) }
        var authFailed = false
        fun one(req: Any?): Map<String, Any?>? {
            @Suppress("UNCHECKED_CAST")
            val m = req as? Map<String, Any?> ?: return errorMap(null, -32600, "Invalid Request")
            val id = m["id"]
            val method = m["method"] as? String ?: return errorMap(id, -32600, "Invalid Request")
            val params = m["params"] as? List<*> ?: if (m["params"] == null) emptyList<Any?>() else return errorMap(id, -32602, "Invalid params")
            val result = try { call(method, params, readOnly, 0) } catch (e: RpcError) {
                if (e.code == 1 && e.message == "Unauthorized") authFailed = true
                return if (m.containsKey("id")) errorMap(id, e.code, e.message ?: "error") else null
            }
            return if (m.containsKey("id")) linkedMapOf("id" to id, "jsonrpc" to "2.0", "result" to result) else null
        }
        return when (parsed) {
            is List<*> -> {
                if (parsed.isEmpty() || parsed.size > MAX_BATCH) return Reply(error(null, -32600, "Invalid Request"), false)
                val out = parsed.mapNotNull { one(it) }
                Reply(if (out.isEmpty()) null else Json.stringify(out), authFailed)
            }
            else -> Reply(one(parsed)?.let { Json.stringify(it) }, authFailed)
        }
    }

    private fun errorMap(id: Any?, code: Int, message: String) = linkedMapOf("id" to id, "jsonrpc" to "2.0", "error" to linkedMapOf("code" to code, "message" to message))
    private fun error(id: Any?, code: Int, message: String) = Json.stringify(errorMap(id, code, message))

    private fun authorise(params: List<*>): List<*> {
        val first = params.firstOrNull() as? String
        if (first == null || !first.startsWith("token:") || !Secrets.equal(first.substring(6), secret)) throw RpcError(1, "Unauthorized")
        return params.drop(1)
    }

    private fun gidParam(p: List<*>, i: Int = 0): Long {
        val gid = p.getOrNull(i) as? String ?: throw RpcError(1, "GID required")
        return gids.idFor(gid) ?: throw RpcError(1, "GID $gid is not found")
    }

    private fun describe(d: RpcDownload, keys: List<*>?): Map<String, Any?> {
        val gid = gids.gidFor(d.id)
        val path = if (d.dir.isEmpty()) d.fileName else d.dir.trimEnd('/') + "/" + d.fileName
        val file = linkedMapOf("index" to "1", "path" to path, "length" to d.totalLength.toString(), "completedLength" to d.completedLength.toString(), "selected" to "true",
            "uris" to listOf(linkedMapOf("uri" to d.url, "status" to "used")))
        val all = linkedMapOf<String, Any?>("gid" to gid, "status" to d.status, "totalLength" to d.totalLength.toString(), "completedLength" to d.completedLength.toString(), "uploadLength" to "0",
            "downloadSpeed" to d.downloadSpeed.toString(), "uploadSpeed" to "0", "connections" to d.connections.toString(), "dir" to d.dir, "numPieces" to "0", "pieceLength" to "0", "files" to listOf(file))
        if (d.errorCode != 0) { all["errorCode"] = d.errorCode.toString(); all["errorMessage"] = d.errorMessage ?: "" }
        val wanted = keys?.filterIsInstance<String>()?.takeIf { it.isNotEmpty() } ?: return all
        return all.filterKeys { it in wanted }
    }

    private fun page(list: List<RpcDownload>, p: List<*>): List<Map<String, Any?>> {
        val offset = (p.getOrNull(0) as? Number)?.toInt() ?: throw RpcError(1, "offset required")
        val num = ((p.getOrNull(1) as? Number)?.toInt() ?: throw RpcError(1, "num required")).coerceIn(0, 1000)
        val ordered = if (offset < 0) list.asReversed().drop(-offset - 1) else list.drop(offset)
        return ordered.take(num).map { describe(it, p.getOrNull(2) as? List<*>) }
    }

    private fun call(method: String, rawParams: List<*>, readOnly: Boolean, depth: Int): Any? {
        if (method !in METHODS) throw RpcError(-32601, "Method not found")
        if (readOnly && method !in READ_ONLY) throw RpcError(1, "This method needs a POST request")
        if (method == "system.multicall") {
            if (depth > 0) throw RpcError(1, "nested multicall")
            val calls = rawParams.firstOrNull() as? List<*> ?: throw RpcError(-32602, "Invalid params")
            if (calls.size > MAX_BATCH) throw RpcError(1, "too many calls")
            return calls.map { c ->
                @Suppress("UNCHECKED_CAST") val m = c as? Map<String, Any?>
                val name = m?.get("methodName") as? String
                if (name == null) linkedMapOf("code" to 1, "message" to "bad call") else try { listOf(call(name, m["params"] as? List<*> ?: emptyList<Any?>(), readOnly, depth + 1)) } catch (e: RpcError) { linkedMapOf("code" to e.code, "message" to e.message) }
            }
        }
        if (method == "system.listMethods") return METHODS
        if (method == "system.listNotifications") return NOTIFICATIONS
        val p = authorise(rawParams)
        return when (method) {
            "aria2.addUri" -> {
                val uris = (p.getOrNull(0) as? List<*>)?.filterIsInstance<String>()?.filter { AddOptions.acceptableUri(it) } ?: emptyList()
                if (uris.isEmpty()) throw RpcError(1, "No URI to download")
                @Suppress("UNCHECKED_CAST") val opts = p.getOrNull(1) as? Map<String, Any?> ?: emptyMap()
                val wantGid = opts["gid"] as? String
                if (wantGid != null && !gids.isFree(wantGid)) throw RpcError(1, "GID ${wantGid.take(32)} is not valid or already in use")
                val id = try { backend.add(uris, AddOptions.fromAria2(opts)) } catch (e: Exception) { throw RpcError(1, e.message ?: "could not add") }
                if (wantGid != null) gids.bind(wantGid, id)
                gids.gidFor(id)
            }
            "aria2.remove", "aria2.forceRemove" -> { val id = gidParam(p); if (!backend.remove(id)) throw RpcError(1, "cannot remove"); gids.gidFor(id) }
            "aria2.pause", "aria2.forcePause" -> { val id = gidParam(p); if (!backend.pause(id)) throw RpcError(1, "cannot pause"); gids.gidFor(id) }
            "aria2.unpause" -> { val id = gidParam(p); if (!backend.resume(id)) throw RpcError(1, "cannot unpause"); gids.gidFor(id) }
            "aria2.pauseAll", "aria2.forcePauseAll" -> { backend.pauseAll(); "OK" }
            "aria2.unpauseAll" -> { backend.resumeAll(); "OK" }
            "aria2.tellStatus" -> describe(backend.get(gidParam(p)) ?: throw RpcError(1, "not found"), p.getOrNull(1) as? List<*>)
            "aria2.getUris" -> listOf(linkedMapOf("uri" to (backend.get(gidParam(p)) ?: throw RpcError(1, "not found")).url, "status" to "used"))
            "aria2.getFiles" -> describe(backend.get(gidParam(p)) ?: throw RpcError(1, "not found"), null)["files"]
            "aria2.tellActive" -> backend.list().filter { it.status == "active" }.map { describe(it, p.getOrNull(0) as? List<*>) }
            "aria2.tellWaiting" -> page(backend.list().filter { it.status == "waiting" || it.status == "paused" }, p)
            "aria2.tellStopped" -> page(backend.list().filter { it.status in setOf("complete", "error", "removed") }, p)
            "aria2.getGlobalStat" -> backend.stat().let { linkedMapOf("downloadSpeed" to it.downloadSpeed.toString(), "uploadSpeed" to "0", "numActive" to it.numActive.toString(), "numWaiting" to it.numWaiting.toString(), "numStopped" to it.numStopped.toString(), "numStoppedTotal" to it.numStopped.toString()) }
            "aria2.getGlobalOption" -> backend.globalOptions()
            "aria2.getOption" -> { gidParam(p); backend.globalOptions() }
            "aria2.changeGlobalOption" -> {
                @Suppress("UNCHECKED_CAST") val o = p.getOrNull(0) as? Map<String, Any?> ?: throw RpcError(1, "options required")
                backend.changeGlobalOptions(o.filterKeys { it in setOf("max-concurrent-downloads", "max-overall-download-limit") }.mapValues { it.value.toString() }); "OK"
            }
            "aria2.purgeDownloadResult" -> { backend.purgeStopped(); "OK" }
            "aria2.removeDownloadResult" -> { val id = gidParam(p); val d = backend.get(id); if (d == null || d.status !in setOf("complete", "error", "removed")) throw RpcError(1, "not a stopped download"); backend.remove(id); "OK" }
            "aria2.getVersion" -> linkedMapOf("version" to backend.version, "enabledFeatures" to listOf("HTTPS", "Message Digest"))
            "aria2.getSessionInfo" -> linkedMapOf("sessionId" to sessionId)
            else -> throw RpcError(-32601, "Method not found")
        }
    }

    /** JSON text of a notification for WebSocket clients (A-0481). */
    fun notification(event: String, id: Long): String? = if (event in NOTIFICATIONS) Json.stringify(linkedMapOf("jsonrpc" to "2.0", "method" to event, "params" to listOf(linkedMapOf("gid" to gids.gidFor(id))))) else null
}
