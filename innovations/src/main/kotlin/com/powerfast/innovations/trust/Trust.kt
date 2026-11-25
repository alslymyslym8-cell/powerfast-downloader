package com.powerfast.innovations.trust

import com.powerfast.innovations.common.Json
import com.powerfast.innovations.common.list
import com.powerfast.innovations.common.long
import com.powerfast.innovations.common.str

/**
 * N-061 / FR-325 — provenance record ("birth certificate") of every file. Travels as a sidecar
 * `<name>.provenance.json` in offline sharing. Never contains cookies, tokens or passwords: URLs are stored
 * with their query redacted unless the caller passes an already-redacted URL.
 */
data class Provenance(
    val fileName: String, val sizeBytes: Long, val sha256: String?, val sourceUrl: String, val sourcePage: String?, val redirects: List<String>,
    val tlsCertSha256: String?, val downloadedAtMs: Long, val network: String?, val verification: String, // "verified:sha256" | "not-checked" | "mismatch"
    val hops: List<String> = emptyList(), // offline hand-overs: "shared by <device label> at <ms>"
) {
    fun toJson(): String = Json.write(linkedMapOf("format" to FORMAT, "file" to fileName, "size" to sizeBytes, "sha256" to sha256, "source" to sourceUrl, "page" to sourcePage,
        "redirects" to redirects, "tls_cert_sha256" to tlsCertSha256, "downloaded_at_ms" to downloadedAtMs, "network" to network, "verification" to verification, "hops" to hops))
    /** A new record for the receiver of an offline share; the origin is kept, the hop is added. */
    fun handedOver(byLabel: String, atMs: Long): Provenance = copy(hops = hops + "shared by $byLabel at $atMs")

    companion object {
        const val FORMAT = "powerfast-provenance-1"
        fun sidecarName(fileName: String) = "$fileName.provenance.json"
        private val SECRET = Regex("(?i)(token|sig|signature|key|auth|password|passwd|pwd|secret|session|sid|credential|x-amz-[a-z-]+|x-goog-[a-z-]+|access_token|se|sp|sv)")
        /** Removes user-info and the values of secret-looking query parameters. */
        fun redact(url: String): String {
            var u = url.replace(Regex("^([a-zA-Z][a-zA-Z0-9+.-]*://)[^/@]*@"), "$1")
            val q = u.indexOf('?'); if (q < 0) return u.substringBefore('#')
            val base = u.substring(0, q); val query = u.substring(q + 1).substringBefore('#')
            u = base + "?" + query.split('&').joinToString("&") { kv -> val k = kv.substringBefore('='); if (SECRET.matches(k)) "$k=REDACTED" else kv }
            return u
        }
        fun create(fileName: String, size: Long, sha256: String?, url: String, page: String?, redirects: List<String>, cert: String?, atMs: Long, network: String?, verified: Boolean?): Provenance =
            Provenance(fileName, size, sha256, redact(url), page?.let { redact(it) }, redirects.map { redact(it) }, cert, atMs, network,
                when (verified) { true -> "verified:sha256"; false -> "mismatch"; null -> "not-checked" })
        fun parse(json: String): Provenance? = runCatching {
            val o = Json.obj(json); if (o["format"] != FORMAT) return null
            Provenance(o.str("file")!!, o.long("size")!!, o.str("sha256"), o.str("source")!!, o.str("page"), o.list("redirects").map { it.toString() }, o.str("tls_cert_sha256"),
                o.long("downloaded_at_ms") ?: 0, o.str("network"), o.str("verification") ?: "not-checked", o.list("hops").map { it.toString() })
        }.getOrNull()
    }
}

/** N-062 — right-to-left spoof and masquerade guard. */
object SpoofGuard {
    enum class Warning { DIRECTION_OVERRIDE, DOUBLE_EXTENSION, EXECUTABLE, TYPE_DISGUISED, INVISIBLE_CHARACTERS, TRAILING_SPACE_OR_DOT, MIXED_SCRIPT_EXTENSION }
    data class Report(val displayName: String, val trueExtension: String, val warnings: Set<Warning>) { val safe: Boolean get() = warnings.isEmpty() }

    private fun isBidi(c: Char) = c in '‪'..'‮' || c in '⁦'..'⁩' || c == '‎' || c == '‏' || c == '؜'
    private fun isInvisible(c: Char) = c == '​' || c == '‌' && false || c == '⁠' || c == '﻿' || c == '­' || c == '᠎'
    val EXECUTABLE = setOf("exe", "scr", "com", "bat", "cmd", "pif", "msi", "vbs", "js", "jse", "wsf", "ps1", "lnk", "hta", "jar", "apk", "apks", "xapk", "sh", "deb", "rpm", "dmg", "app", "cpl", "reg", "dll")
    private val DOCUMENT = setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "jpg", "jpeg", "png", "gif", "mp3", "mp4", "mkv", "avi", "zip", "rar", "epub", "webp", "m4a", "mov")

    /**
     * The name is analysed in LOGICAL order (how the bytes are stored), which is what the system uses to pick
     * an opener. [displayName] has the dangerous characters removed; [trueExtension] is the real last extension.
     * [contentType] is the type detected from content (e.g. "exe", "pdf"), when known.
     */
    fun inspect(rawName: String, contentType: String? = null): Report {
        val w = LinkedHashSet<Warning>()
        if (rawName.any { isBidi(it) && it !in "‎‏" } ) w += Warning.DIRECTION_OVERRIDE
        if (rawName.any { isInvisible(it) }) w += Warning.INVISIBLE_CHARACTERS
        val clean = rawName.filterNot { isBidi(it) || isInvisible(it) || it < ' ' }
        if (clean != clean.trimEnd(' ', '.')) w += Warning.TRAILING_SPACE_OR_DOT
        val name = clean.trimEnd(' ', '.')
        val parts = name.split('.'); val ext = if (parts.size > 1) parts.last().lowercase() else ""
        if (ext.any { it.code > 127 } && ext.any { it.code < 128 && it.isLetter() }) w += Warning.MIXED_SCRIPT_EXTENSION
        if (ext in EXECUTABLE) { w += Warning.EXECUTABLE
            if (parts.size > 2 && parts[parts.size - 2].lowercase().trim() in DOCUMENT) w += Warning.DOUBLE_EXTENSION }
        // Many spaces before the real extension hide it in a narrow list: "report.pdf                .exe"
        if (ext in EXECUTABLE && Regex("\\s{3,}\\.[^.]+$").containsMatchIn(name)) w += Warning.DOUBLE_EXTENSION
        if (contentType != null && ext.isNotEmpty() && contentType.lowercase() != ext && (contentType.lowercase() in EXECUTABLE) != (ext in EXECUTABLE)) w += Warning.TYPE_DISGUISED
        return Report(name, ext, w)
    }

    /** Wraps a file name for insertion into Arabic or English sentences: First Strong Isolate … Pop Directional Isolate. */
    fun isolate(name: String): String = "⁨" + name.filterNot { isBidi(it) } + "⁩"
}

/** N-063 — expectation mismatch alarm: compare what was promised with what arrived before the file becomes openable. */
object ExpectationAlarm {
    data class Expected(val bytes: Long?, val mimeType: String?, val fileName: String?, val family: String? = null)
    data class Actual(val bytes: Long, /** Type from content, e.g. "mp4", "exe", "html", "zip". */ val contentType: String?, val family: String?)
    enum class Mismatch { SIZE_DIFFERS, EXECUTABLE_INSTEAD_OF_MEDIA_OR_DOCUMENT, WEB_PAGE_INSTEAD_OF_FILE, TYPE_FAMILY_DIFFERS }
    data class Verdict(val mismatches: List<Mismatch>, val detail: String) { val stop: Boolean get() = mismatches.isNotEmpty() }

    fun familyOf(mimeOrExt: String?): String? { val v = mimeOrExt?.lowercase()?.substringBefore(';')?.trim() ?: return null
        return when {
            v.startsWith("video/") || v in setOf("mp4", "mkv", "avi", "mov", "webm", "ts", "m4v", "3gp") -> "video"
            v.startsWith("audio/") || v in setOf("mp3", "m4a", "ogg", "opus", "flac", "wav", "aac") -> "audio"
            v.startsWith("image/") || v in setOf("jpg", "jpeg", "png", "gif", "webp", "bmp") -> "image"
            v == "text/html" || v == "application/xhtml+xml" || v in setOf("html", "htm") -> "html"
            v in setOf("application/pdf", "pdf", "epub", "application/epub+zip", "doc", "docx", "txt", "text/plain") || v.startsWith("application/vnd.openxmlformats") || v == "application/msword" -> "document"
            v in setOf("application/x-msdownload", "application/x-dosexec", "application/vnd.android.package-archive", "application/x-sh", "application/x-elf", "application/x-executable") || v in SpoofGuard.EXECUTABLE || v == "elf" -> "executable"
            v in setOf("application/zip", "zip", "rar", "7z", "gz", "tar", "xz", "application/x-7z-compressed", "application/vnd.rar", "application/gzip", "application/x-tar") -> "archive"
            else -> null } }

    /** Size tolerance 1% (GIP criterion); an unknown expectation is never a mismatch. */
    fun check(e: Expected, a: Actual, sizeTolerance: Double = 0.01): Verdict {
        val out = ArrayList<Mismatch>(); val notes = ArrayList<String>()
        if (e.bytes != null && e.bytes > 0 && Math.abs(a.bytes - e.bytes) > e.bytes * sizeTolerance) { out += Mismatch.SIZE_DIFFERS; notes += "expected ${e.bytes} bytes, got ${a.bytes}" }
        val ef = e.family ?: familyOf(e.mimeType)?.takeIf { it != "html" || e.fileName == null } ?: familyOf(e.fileName?.substringAfterLast('.', "")) ?: familyOf(e.mimeType)
        val af = a.family ?: familyOf(a.contentType)
        if (ef != null && af != null && ef != af) {
            when { af == "executable" && ef in setOf("video", "audio", "image", "document") -> out += Mismatch.EXECUTABLE_INSTEAD_OF_MEDIA_OR_DOCUMENT
                af == "html" -> out += Mismatch.WEB_PAGE_INSTEAD_OF_FILE
                else -> out += Mismatch.TYPE_FAMILY_DIFFERS }
            notes += "expected $ef, got $af" }
        return Verdict(out, notes.joinToString("; "))
    }
}

/** N-064 / FR-326 — family profiles with an approval queue. Visible to the child; not a security barrier. */
class FamilyProfiles(parentPin: String, private val salt: ByteArray) {
    data class ChildProfile(val id: String, val name: String, val allowedHosts: Set<String>, val allowedTypes: Set<String>, val quotaBytes: Long)
    enum class Decision { ALLOWED, NEEDS_APPROVAL }
    data class Request(val id: Long, val profileId: String, val url: String, val host: String, val type: String?, val bytes: Long?, val reason: String, val state: String = "waiting")

    private val pinHash = hash(parentPin)
    private val profiles = LinkedHashMap<String, ChildProfile>(); private val used = HashMap<String, Long>(); private val queue = LinkedHashMap<Long, Request>(); private var next = 1L
    private var failures = 0; private var lockedUntilMs = 0L
    private fun hash(pin: String): String { // PBKDF2 keeps a 4–6 digit PIN from being read back from storage at a glance
        val f = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256"); return com.powerfast.innovations.common.Hashes.hex(f.generateSecret(javax.crypto.spec.PBEKeySpec(pin.toCharArray(), salt, 20_000, 256)).encoded) }

    fun put(p: ChildProfile) { profiles[p.id] = p }
    fun profile(id: String) = profiles[id]
    fun usedBytes(id: String) = used[id] ?: 0
    fun remaining(id: String) = ((profiles[id]?.quotaBytes ?: 0) - usedBytes(id)).coerceAtLeast(0)
    fun onBytes(id: String, bytes: Long) { used[id] = usedBytes(id) + bytes }

    private fun hostAllowed(p: ChildProfile, host: String) = p.allowedHosts.any { host.equals(it, true) || host.endsWith(".$it", true) }

    /** Requests inside the visible limits start; anything else waits for the parent, with the reason shown to the child. */
    fun request(profileId: String, url: String, host: String, type: String?, bytes: Long?): Pair<Decision, Request?> {
        val p = profiles[profileId] ?: return Decision.NEEDS_APPROVAL to enqueue(profileId, url, host, type, bytes, "unknown_profile")
        val reason = when { !hostAllowed(p, host) -> "source_not_on_list"; type != null && p.allowedTypes.isNotEmpty() && type.lowercase() !in p.allowedTypes -> "type_not_on_list"
            bytes == null -> "size_unknown"; bytes > remaining(profileId) -> "over_data_allowance"; else -> null }
        return if (reason == null) Decision.ALLOWED to null else Decision.NEEDS_APPROVAL to enqueue(profileId, url, host, type, bytes, reason)
    }
    private fun enqueue(pid: String, url: String, host: String, type: String?, bytes: Long?, reason: String) = Request(next++, pid, url, host, type, bytes, reason).also { queue[it.id] = it }
    fun waiting(): List<Request> = queue.values.filter { it.state == "waiting" }

    /** Wrong PINs lock approvals for a growing time (5 tries, then 1 min doubling). Returns null on a wrong PIN or while locked. */
    fun decide(requestId: Long, pin: String, approve: Boolean, nowMs: Long): Request? {
        if (nowMs < lockedUntilMs) return null
        if (!java.security.MessageDigest.isEqual(hash(pin).toByteArray(), pinHash.toByteArray())) { failures++; if (failures >= 5) lockedUntilMs = nowMs + 60_000L * (1L shl minOf(failures - 5, 6)); return null }
        failures = 0
        val r = queue[requestId]?.takeIf { it.state == "waiting" } ?: return null
        return r.copy(state = if (approve) "approved" else "declined").also { queue[requestId] = it }
    }
}

/** N-065 — privacy receipt: what the server saw. Values of cookies and credentials are never stored, only their names. */
class PrivacyReceipt(val taskId: Long) {
    data class Exchange(val host: String, val network: String, val route: String, val userAgent: String?, val referrer: String?, val cookieNames: List<String>, val sentAuthorization: Boolean, val tls: Boolean)
    private val exchanges = ArrayList<Exchange>()

    /** Called once per request with the headers actually sent. */
    fun onRequest(url: String, network: String, route: String, headers: Map<String, String>) {
        val h = headers.mapKeys { it.key.lowercase() }
        val host = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://(?:[^/@]*@)?(\\[[^\\]]+\\]|[^/:?#]+)").find(url)?.groupValues?.get(1)?.lowercase() ?: "?"
        val cookies = h["cookie"]?.split(';')?.map { it.substringBefore('=').trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        val e = Exchange(host, network, route, h["user-agent"], h["referer"]?.let { Provenance.redact(it) }, cookies, "authorization" in h || "proxy-authorization" in h, url.startsWith("https", true))
        if (e !in exchanges) exchanges += e
    }
    data class Summary(val hosts: List<String>, val networks: List<String>, val routes: List<String>, val userAgents: List<String>, val referrers: List<String>, val cookieNamesByHost: Map<String, List<String>>, val authorizationSentTo: List<String>, val plainHttpHosts: List<String>)
    fun summary(): Summary = Summary(exchanges.map { it.host }.distinct(), exchanges.map { it.network }.distinct(), exchanges.map { it.route }.distinct(), exchanges.mapNotNull { it.userAgent }.distinct(),
        exchanges.mapNotNull { it.referrer }.distinct(), exchanges.filter { it.cookieNames.isNotEmpty() }.groupBy { it.host }.mapValues { e -> e.value.flatMap { it.cookieNames }.distinct() },
        exchanges.filter { it.sentAuthorization }.map { it.host }.distinct(), exchanges.filter { !it.tls }.map { it.host }.distinct())
}

/** N-066 — route policy per source with leak guard (fail closed, ADR-019). */
object RoutePolicy {
    enum class Route { DIRECT, PROXY, TOR_APP, VPN_ONLY }
    data class Rule(val hostPattern: String, val route: Route, val proxyName: String? = null)
    data class NetState(val vpnUp: Boolean, val proxiesUp: Set<String>, val torProxyUp: Boolean)
    sealed class Decision {
        data class Go(val route: Route, val proxyName: String?) : Decision()
        /** Pause; never continue on the direct route. */
        data class Pause(val reasonCode: String) : Decision()
    }
    fun matches(pattern: String, host: String): Boolean = pattern == "*" || host.equals(pattern, true) || (pattern.startsWith("*.") && (host.endsWith(pattern.substring(1), true) || host.equals(pattern.substring(2), true)))
    /** Most specific rule wins (exact host, then the longest wildcard, then "*"). No rule = [default]. */
    fun ruleFor(host: String, rules: List<Rule>): Rule? = rules.filter { matches(it.hostPattern, host) }.maxByOrNull { if (it.hostPattern == "*") 0 else if (it.hostPattern.startsWith("*.")) it.hostPattern.length else 10_000 }
    fun decide(host: String, rules: List<Rule>, s: NetState, default: Route = Route.DIRECT): Decision {
        val r = ruleFor(host, rules) ?: Rule("*", default)
        return when (r.route) {
            Route.DIRECT -> Decision.Go(Route.DIRECT, null)
            Route.VPN_ONLY -> if (s.vpnUp) Decision.Go(Route.VPN_ONLY, null) else Decision.Pause("vpn_down")
            Route.TOR_APP -> if (s.torProxyUp) Decision.Go(Route.TOR_APP, "tor") else Decision.Pause("tor_app_not_running")
            Route.PROXY -> if (r.proxyName != null && r.proxyName in s.proxiesUp) Decision.Go(Route.PROXY, r.proxyName) else Decision.Pause("proxy_down")
        }
    }
    /** Redirects and mirrors are re-checked: every host a task contacts must be allowed on the current route. */
    fun leakFree(hosts: List<String>, rules: List<Rule>, s: NetState): Boolean = hosts.all { decide(it, rules, s) is Decision.Go }
}
