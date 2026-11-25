package com.powerfast.innovations.multidevice

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.common.Json
import com.powerfast.innovations.share.ShareServer
import java.io.InputStream
import java.io.OutputStream

/**
 * N-068 — household web page with no install: a handler for [ShareServer] (same access code, same LAN rules).
 * Family members add a link, see the queue and pull finished files from the shelf. Also answers a minimal
 * aria2-style JSON-RPC (`aria2.addUri`, `aria2.tellActive`, `aria2.getVersion`) for tools.
 */
class HouseholdPage(private val backend: Backend) : ShareServer.Handler {
    interface Backend { fun add(url: String, who: String?): Long; fun queue(): List<Map<String, Any?>> }
    private fun html(body: String) = ShareServer.Response(200, "text/html; charset=utf-8", ("<!doctype html><html lang=\"ar\" dir=\"rtl\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>PowerFast</title>" +
        "<style>body{font-family:sans-serif;margin:16px}input,button{min-height:48px;font-size:16px}input[type=url]{width:100%;box-sizing:border-box;direction:ltr}li{margin:8px 0}</style></head><body>$body</body></html>").toByteArray())
    private fun form(msg: String = "") = html("<h1>تنزيلات البيت / Home downloads</h1>$msg<form method=\"post\" action=\"add\"><label>الرابط / Link<br><input type=\"url\" name=\"url\" required></label><br><label>اسمك / Your name<br><input name=\"who\" maxlength=\"40\"></label><br><button>أضف / Add</button></form>" +
        "<p><a href=\"queue\">الطابور / Queue</a> · <a href=\"./\">الملفات الجاهزة / Finished files</a></p>")
    private fun formField(body: ByteArray, name: String): String? = String(body, Charsets.UTF_8).split('&').firstOrNull { it.substringBefore('=') == name }?.substringAfter('=', "")?.let { runCatching { java.net.URLDecoder.decode(it, "UTF-8") }.getOrNull() }

    override fun handle(method: String, path: String, query: Map<String, String>, body: ByteArray): ShareServer.Response? = when {
        path == "home" && method == "GET" -> form()
        path == "add" && method == "POST" -> { val url = formField(body, "url")?.trim()
            if (url == null || !url.matches(Regex("(?i)^(https?|ftp)://\\S{4,2000}$"))) form("<p><b>رابط غير صالح / Not a valid link</b></p>").copy(status = 400)
            else { val id = backend.add(url, formField(body, "who")?.take(40)); form("<p>تمت الإضافة (#$id) / Added</p>") } }
        path == "queue" && method == "GET" -> html("<h1>الطابور / Queue</h1><ul>" + backend.queue().joinToString("") { "<li><bdi>${ShareServer.esc(it["name"].toString())}</bdi> — ${ShareServer.esc(it["state"].toString())} ${it["percent"] ?: ""}%</li>" } + "</ul><p><a href=\"home\">رجوع / Back</a></p>")
        path == "queue.json" && method == "GET" -> ShareServer.Response(200, "application/json", Json.write(backend.queue()).toByteArray())
        path == "jsonrpc" && method == "POST" -> rpc(body)
        else -> null
    }
    private fun rpc(body: ByteArray): ShareServer.Response { val o = runCatching { Json.obj(String(body, Charsets.UTF_8)) }.getOrNull() ?: return ShareServer.Response(400, "application/json", "{\"error\":\"parse\"}".toByteArray())
        val id = o["id"]; val params = (o["params"] as? List<*>)?.filterNot { it is String && it.startsWith("token:") } ?: emptyList<Any?>()
        val result: Any? = when (o["method"]) { "aria2.getVersion" -> linkedMapOf("version" to "powerfast-household-1", "enabledFeatures" to listOf("HTTP"))
            "aria2.addUri" -> { val url = ((params.firstOrNull() as? List<*>)?.firstOrNull() as? String)?.takeIf { it.matches(Regex("(?i)^(https?|ftp)://\\S+$")) } ?: return err(id, 1, "bad uri"); backend.add(url, "rpc").toString(16).padStart(16, '0') }
            "aria2.tellActive" -> backend.queue().map { linkedMapOf("gid" to it["id"].toString(), "status" to it["state"].toString().lowercase(), "totalLength" to (it["bytes"] ?: 0).toString()) }
            else -> return err(id, 1, "method not supported") }
        return ShareServer.Response(200, "application/json", Json.write(linkedMapOf("jsonrpc" to "2.0", "id" to id, "result" to result)).toByteArray()) }
    private fun err(id: Any?, code: Int, m: String) = ShareServer.Response(200, "application/json", Json.write(linkedMapOf("jsonrpc" to "2.0", "id" to id, "error" to linkedMapOf("code" to code, "message" to m))).toByteArray())
}

/** N-069 — shared family queue with fair shares: shares sum to the bundle; beyond a share waits for approval. */
class FamilyQueue(val bundleBytes: Long) {
    data class Member(val id: String, val name: String, val shareBytes: Long, val priority: Int = 0)
    data class Request(val id: Long, val memberId: String, val bytes: Long, val state: String /* running | waiting_approval | approved */)
    private val members = LinkedHashMap<String, Member>(); private val used = HashMap<String, Long>(); private val reqs = LinkedHashMap<Long, Request>(); private var next = 1L

    /** Shares must sum to exactly the bundle. */
    fun setMembers(ms: List<Member>) { require(ms.sumOf { it.shareBytes } == bundleBytes) { "shares must sum to the bundle" }; require(ms.all { it.shareBytes >= 0 }); members.clear(); ms.forEach { members[it.id] = it } }
    /** Equal split with the remainder given to the first members, so the sum is exact. */
    fun equalShares(ids: List<Pair<String, String>>): List<Member> { val each = bundleBytes / ids.size; var extra = bundleBytes - each * ids.size; return ids.map { (id, n) -> Member(id, n, each + if (extra-- > 0) 1 else 0) } }
    fun used(id: String) = used[id] ?: 0
    fun left(id: String) = ((members[id]?.shareBytes ?: 0) - used(id)).coerceAtLeast(0)
    fun request(memberId: String, bytes: Long): Request { val within = memberId in members && bytes <= left(memberId)
        return Request(next++, memberId, bytes, if (within) "running" else "waiting_approval").also { reqs[it.id] = it } }
    fun approve(id: Long) { reqs[id]?.takeIf { it.state == "waiting_approval" }?.let { reqs[id] = it.copy(state = "approved") } }
    fun onBytes(memberId: String, bytes: Long) { used[memberId] = used(memberId) + bytes }
    fun waiting() = reqs.values.filter { it.state == "waiting_approval" }
    /** Who used what (the ledger view). */
    fun usage(): List<Triple<String, Long, Long>> = members.values.map { Triple(it.name, used(it.id), it.shareBytes) }
    /** Start order: priority, then the member who used the smallest part of their share. */
    fun order(pending: List<Request>): List<Request> = pending.filter { it.state != "waiting_approval" }.sortedWith(compareByDescending<Request> { members[it.memberId]?.priority ?: 0 }.thenBy { m -> members[m.memberId]?.let { if (it.shareBytes == 0L) 1.0 else used(it.id).toDouble() / it.shareBytes } ?: 1.0 }.thenBy { it.id })
}

/** N-070 — old-phone download box mode: charge- and heat-aware policy for a phone left on its charger. */
object BoxMode {
    data class Facts(val charging: Boolean, val batteryPercent: Int, val batteryTempC: Float, val thermalStatus: Int?, val screenOn: Boolean)
    data class Policy(val download: Boolean, val serveLan: Boolean, val maxConnections: Int, val keepScreenOff: Boolean, val reasonCode: String, val chargeAdvice: String?)
    /** Thermal back-off in steps; a hot battery on a charger stops work entirely (battery safety first). */
    fun policy(f: Facts): Policy = when {
        f.batteryTempC >= 45f || (f.thermalStatus ?: 0) >= 4 -> Policy(false, false, 0, true, "too_hot_stop", "unplug_and_cool")
        f.batteryTempC >= 40f || (f.thermalStatus ?: 0) >= 2 -> Policy(true, true, 2, true, "warm_reduced", null)
        !f.charging && f.batteryPercent < 20 -> Policy(false, true, 0, true, "battery_low_not_charging", "connect_charger")
        else -> Policy(true, true, 8, true, "normal", if (f.charging && f.batteryPercent >= 100) "always_full_battery_ages_use_charge_limit_if_available" else null)
    }
}

/** N-071 — zero-storage pass-through: stream to the final destination with a bounded buffer and a running hash. */
object PassThrough {
    data class Result(val bytes: Long, val sha256: String, val peakBufferBytes: Int)
    /** Copies with one fixed buffer (peak internal use = [bufferBytes], far below the 64 MB criterion); returns the SHA-256 for comparison with the source's. */
    fun copy(input: InputStream, output: OutputStream, bufferBytes: Int = 1 shl 20, onProgress: (Long) -> Unit = {}): Result {
        val md = java.security.MessageDigest.getInstance("SHA-256"); val buf = ByteArray(bufferBytes); var total = 0L
        while (true) { val n = input.read(buf); if (n < 0) break; output.write(buf, 0, n); md.update(buf, 0, n); total += n; onProgress(total) }
        output.flush(); return Result(total, Hashes.hex(md.digest()), bufferBytes)
    }
    /** Resume is possible only when the destination can report its length and re-read its tail for the overlap check. */
    fun canResume(destinationSupportsAppendAndRead: Boolean, serverSupportsRanges: Boolean) = destinationSupportsAppendAndRead && serverSupportsRanges
}

/** N-072 — friend relay with pairing by QR: a request the helper must approve after seeing the cost. */
object FriendRelay {
    const val PREFIX = "PFRELAY1:"
    data class Ask(val url: String, val name: String, val bytes: Long?, val sha256: String?, val from: String, val nonce: String)
    /** QR payload (compact JSON after a prefix). The URL is carried as is: it is the thing being asked for; cookies are never included. */
    fun encode(a: Ask): String = PREFIX + Json.write(linkedMapOf("u" to a.url, "n" to a.name, "b" to a.bytes, "h" to a.sha256, "f" to a.from, "x" to a.nonce))
    fun decode(qr: String): Ask? { if (!qr.startsWith(PREFIX)) return null; return runCatching { val o = Json.obj(qr.substring(PREFIX.length))
        val u = o["u"] as String; if (!u.matches(Regex("(?i)^(https?|ftp|magnet):\\S+$"))) return null
        Ask(u, (o["n"] as String).replace(Regex("[/\\\\\\u0000-\\u001f\\u202a-\\u202e]"), "_"), (o["b"] as? Number)?.toLong(), o["h"] as? String, (o["f"] as? String ?: "").take(40), o["x"] as? String ?: "") }.getOrNull() }

    enum class State { RECEIVED, APPROVED, DECLINED, DOWNLOADED, HANDED_OVER, VERIFY_FAILED }
    class Session(val ask: Ask) { var state = State.RECEIVED; private set
        /** What the helper sees before agreeing. */
        fun costMicro(microPerMb: Long): Long? = ask.bytes?.let { com.powerfast.innovations.datacost.costMicro(it, microPerMb) }
        fun decide(approve: Boolean) { check(state == State.RECEIVED); state = if (approve) State.APPROVED else State.DECLINED }
        /** The download may start only after approval. */
        val mayDownload: Boolean get() = state == State.APPROVED
        fun onDownloaded() { check(state == State.APPROVED); state = State.DOWNLOADED }
        /** Requester side after the local hand-over: the hash must equal the helper's (and the asked one, when given). */
        fun onHandedOver(helperSha256: String, receivedSha256: String): State { check(state == State.DOWNLOADED)
            state = if (Hashes.sameDigest(helperSha256, receivedSha256) && (ask.sha256 == null || Hashes.sameDigest(ask.sha256, receivedSha256))) State.HANDED_OVER else State.VERIFY_FAILED; return state } }
}

/** N-075 — rule and settings passport by QR: export a chosen piece of configuration; import only after a preview. */
object SettingsPassport {
    const val PREFIX = "PFPASS1:"
    /** Keys that may never travel: secrets and device-bound values. */
    private val FORBIDDEN = Regex("(?i)(password|passwd|token|cookie|secret|credential|proxy|authorization|key)")
    val ALLOWED_KINDS = setOf("rule", "tariff_window", "site_profile", "network_rule", "setting")

    fun export(kind: String, values: Map<String, Any?>): String { require(kind in ALLOWED_KINDS) { "kind" }; require(values.keys.none { FORBIDDEN.containsMatchIn(it) }) { "secrets are never exported" }
        return PREFIX + Json.write(linkedMapOf("k" to kind, "v" to values)) }
    data class Change(val key: String, val from: Any?, val to: Any?)
    sealed class Preview { data class Ok(val kind: String, val changes: List<Change>, val unchanged: Int, val values: Map<String, Any?>) : Preview(); data class Refused(val reason: String) : Preview() }

    /** Nothing is applied here: the result lists every change against [current] for the user's confirmation. */
    fun preview(payload: String, current: Map<String, Any?>): Preview {
        if (!payload.startsWith(PREFIX)) return Preview.Refused("not a PowerFast passport"); if (payload.length > 4000) return Preview.Refused("too large")
        val o = runCatching { Json.obj(payload.substring(PREFIX.length)) }.getOrNull() ?: return Preview.Refused("unreadable")
        val kind = o["k"] as? String ?: return Preview.Refused("unreadable"); if (kind !in ALLOWED_KINDS) return Preview.Refused("unknown kind")
        @Suppress("UNCHECKED_CAST") val v = o["v"] as? Map<String, Any?> ?: return Preview.Refused("unreadable")
        if (v.keys.any { FORBIDDEN.containsMatchIn(it) }) return Preview.Refused("contains a secret field")
        val changes = v.filter { current[it.key] != it.value }.map { Change(it.key, current[it.key], it.value) }
        return Preview.Ok(kind, changes, v.size - changes.size, v)
    }
    /** Applies ONLY the keys the user confirmed. */
    fun apply(p: Preview.Ok, confirmedKeys: Set<String>, current: Map<String, Any?>): Map<String, Any?> = current + p.values.filterKeys { it in confirmedKeys }
}
