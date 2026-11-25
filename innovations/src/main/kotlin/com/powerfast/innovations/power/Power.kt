package com.powerfast.innovations.power

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.common.Json
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.SecureRandom
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

/**
 * N-095 — budget-scoped access tokens: scope (read, control), data cap, allowed windows, one-tap revocation.
 * Only the SHA-256 of a token is stored. DEFERRED (§25, D-093): a separate add-only scope — not built.
 */
class AccessTokens {
    enum class Scope { READ, CONTROL }
    data class Token(val id: String, val label: String, val sha256: String, val scope: Scope, val dataCapBytes: Long?, val windowStartMinute: Int? = null, val windowEndMinute: Int? = null, val revoked: Boolean = false, val usedBytes: Long = 0)
    enum class Denied { UNKNOWN_TOKEN, REVOKED, SCOPE, OUTSIDE_WINDOW, DATA_CAP }
    private val tokens = LinkedHashMap<String, Token>()

    /** Returns the secret ONCE; it cannot be read back. */
    fun create(label: String, scope: Scope, dataCapBytes: Long? = null, windowStartMinute: Int? = null, windowEndMinute: Int? = null): Pair<Token, String> {
        val raw = ByteArray(24).also { SecureRandom().nextBytes(it) }; val secret = "pf_" + Base64.getUrlEncoder().withoutPadding().encodeToString(raw)
        val t = Token(Hashes.sha256Hex(secret.toByteArray()).take(8), label, Hashes.sha256Hex(secret.toByteArray()), scope, dataCapBytes, windowStartMinute, windowEndMinute); tokens[t.id] = t; return t to secret }
    fun list(): List<Token> = tokens.values.toList()
    fun revoke(id: String) { tokens[id]?.let { tokens[id] = it.copy(revoked = true) } }
    fun restore(saved: List<Token>) { for (t in saved) tokens[t.id] = t }

    /** [needsControl]: add/pause/resume/remove; [addBytes]: size of a download the call would start (counted against the cap). Null = allowed. */
    fun check(secret: String?, needsControl: Boolean, minuteOfDay: Int, addBytes: Long = 0): Denied? {
        if (secret == null) return Denied.UNKNOWN_TOKEN
        val h = Hashes.sha256Hex(secret.toByteArray()); val t = tokens.values.firstOrNull { Hashes.sameDigest(it.sha256, h) } ?: return Denied.UNKNOWN_TOKEN
        if (t.revoked) return Denied.REVOKED
        if (needsControl && t.scope != Scope.CONTROL) return Denied.SCOPE
        if (t.windowStartMinute != null && t.windowEndMinute != null) { val open = if (t.windowStartMinute <= t.windowEndMinute) minuteOfDay in t.windowStartMinute until t.windowEndMinute else minuteOfDay >= t.windowStartMinute || minuteOfDay < t.windowEndMinute; if (!open) return Denied.OUTSIDE_WINDOW }
        if (t.dataCapBytes != null && t.usedBytes + addBytes > t.dataCapBytes) return Denied.DATA_CAP
        return null
    }
    fun tokenOf(secret: String): Token? { val h = Hashes.sha256Hex(secret.toByteArray()); return tokens.values.firstOrNull { Hashes.sameDigest(it.sha256, h) } }
    fun onBytes(id: String, bytes: Long) { tokens[id]?.let { tokens[id] = it.copy(usedBytes = it.usedBytes + bytes) } }
    /** Bytes a running task of this token may still fetch (enforcement within the engine's accounting step). */
    fun remaining(id: String): Long? = tokens[id]?.let { t -> t.dataCapBytes?.let { (it - t.usedBytes).coerceAtLeast(0) } }
}

/** N-096 — structured command line over adb and Termux: a stable command set with JSON output, protected by a token. */
class CommandLine(private val tokens: AccessTokens, private val backend: Backend) {
    interface Backend { fun add(url: String, name: String?): Long; fun status(): List<Map<String, Any?>>; fun pause(id: Long?): Int; fun resume(id: Long?): Int; fun budget(): Map<String, Any?>; fun sizeOf(url: String): Long? = null }
    companion object { const val VERSION = 1
        val COMMANDS = linkedMapOf("help" to "list commands", "version" to "protocol version", "status" to "queue as JSON (read)", "budget" to "bundle remainder (read)", "add <url> [--name N]" to "add a download (control)",
            "pause [id]" to "pause one or all (control)", "resume [id]" to "resume one or all (control)") }
    private fun err(code: String, msg: String) = Json.write(linkedMapOf("ok" to false, "error" to code, "message" to msg))
    private fun ok(data: Any?) = Json.write(linkedMapOf("ok" to true, "data" to data))

    /** [args] exactly as given to `am broadcast`/the Termux wrapper; `--token T` is required for everything except help/version. Always returns valid JSON. */
    fun run(args: List<String>, minuteOfDay: Int): String {
        val a = ArrayList(args); var token: String? = null; var name: String? = null
        fun opt(flag: String): String? { val i = a.indexOf(flag); if (i < 0) return null; if (i + 1 >= a.size) { a.removeAt(i); return "" }; val v = a[i + 1]; a.removeAt(i + 1); a.removeAt(i); return v }
        token = opt("--token"); name = opt("--name")
        val cmd = a.firstOrNull() ?: return err("usage", "no command; try help")
        if (cmd == "help") return ok(COMMANDS); if (cmd == "version") return ok(linkedMapOf("protocol" to VERSION))
        val control = cmd in setOf("add", "pause", "resume")
        if (cmd !in setOf("status", "budget", "add", "pause", "resume")) return err("unknown_command", cmd)
        var addBytes = 0L
        if (cmd == "add") { val url = a.getOrNull(1) ?: return err("usage", "add <url>"); if (!url.matches(Regex("(?i)^(https?|ftp|magnet):.+"))) return err("bad_url", "only http, https, ftp and magnet links"); addBytes = backend.sizeOf(url) ?: 0 }
        tokens.check(token, control, minuteOfDay, addBytes)?.let { return err("denied_" + it.name.lowercase(), "token refused") }
        return try { when (cmd) {
            "status" -> ok(backend.status()); "budget" -> ok(backend.budget())
            "add" -> { val id = backend.add(a[1], name); tokens.tokenOf(token!!)?.let { tokens.onBytes(it.id, addBytes) }; ok(linkedMapOf("id" to id)) }
            "pause" -> ok(linkedMapOf("changed" to backend.pause(a.getOrNull(1)?.toLongOrNull())))
            else -> ok(linkedMapOf("changed" to backend.resume(a.getOrNull(1)?.toLongOrNull()))) } } catch (e: Exception) { err("failed", e.javaClass.simpleName) }
    }
}

/**
 * N-099 — signed reproducible job manifest: one text file describes a whole job; the author signs it (ECDSA
 * P-256 / SHA-256) and the receiver sees the author's key fingerprint. A tampered manifest is refused.
 * Trust in the key itself is the user's decision (fingerprint shown; no signing chain — DEFERRED §25).
 */
object JobManifest {
    const val FORMAT = "powerfast-job-1"
    data class Source(val url: String, val mirrors: List<String> = emptyList(), val name: String, val bytes: Long? = null, val sha256: String? = null, val select: List<String> = emptyList())
    data class Job(val title: String, val author: String, val createdAtMs: Long, val sources: List<Source>, val post: List<String> = emptyList() /* verify | extract | file:<folder> — never "run" */, val budgetBytes: Long? = null, val window: String? = null)
    private val ALLOWED_POST = Regex("verify|extract|file:[^\\n\\r]{1,120}")

    fun keyPair(): KeyPair = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }.generateKeyPair()
    fun fingerprint(publicKeyDer: ByteArray): String = Hashes.sha256Hex(publicKeyDer)
    private fun body(j: Job): String = Json.write(linkedMapOf("format" to FORMAT, "title" to j.title, "author" to j.author, "created_at_ms" to j.createdAtMs, "budget_bytes" to j.budgetBytes, "window" to j.window, "post" to j.post,
        "sources" to j.sources.map { linkedMapOf("url" to it.url, "mirrors" to it.mirrors, "name" to it.name, "bytes" to it.bytes, "sha256" to it.sha256, "select" to it.select) }))

    /** The file: line 1 = body JSON, line 2 = base64 public key (X.509 DER), line 3 = base64 signature over the UTF-8 bytes of line 1. */
    fun sign(j: Job, kp: KeyPair): String { require(j.post.all { ALLOWED_POST.matches(it) }) { "post step not allowed" }
        val b = body(j); val sig = Signature.getInstance("SHA256withECDSA").apply { initSign(kp.private); update(b.toByteArray()) }.sign()
        return b + "\n" + Base64.getEncoder().encodeToString(kp.public.encoded) + "\n" + Base64.getEncoder().encodeToString(sig) + "\n" }

    sealed class Opened { data class Valid(val job: Job, val authorKeyFingerprint: String, val knownAuthor: Boolean) : Opened(); data class Refused(val reason: String) : Opened() }
    /** [trustedFingerprints] = authors the user accepted before; an unknown author is valid-but-unknown and needs the user's decision. */
    fun open(text: String, trustedFingerprints: Set<String> = emptySet()): Opened {
        val lines = text.trimEnd('\n', '\r').split('\n').map { it.trimEnd('\r') }; if (lines.size != 3) return Opened.Refused("not a signed manifest")
        val key = runCatching { Base64.getDecoder().decode(lines[1]) }.getOrNull() ?: return Opened.Refused("bad key"); val sig = runCatching { Base64.getDecoder().decode(lines[2]) }.getOrNull() ?: return Opened.Refused("bad signature")
        val ok = runCatching { val pk = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(key)); Signature.getInstance("SHA256withECDSA").apply { initVerify(pk); update(lines[0].toByteArray()) }.verify(sig) }.getOrDefault(false)
        if (!ok) return Opened.Refused("signature does not match (tampered or damaged)")
        val o = runCatching { Json.obj(lines[0]) }.getOrNull() ?: return Opened.Refused("bad body"); if (o["format"] != FORMAT) return Opened.Refused("unknown format")
        return runCatching {
            @Suppress("UNCHECKED_CAST") val src = (o["sources"] as List<Map<String, Any?>>).map { Source(it["url"] as String, (it["mirrors"] as List<*>).map { m -> m.toString() }, it["name"] as String, (it["bytes"] as? Number)?.toLong(), it["sha256"] as? String, (it["select"] as List<*>).map { m -> m.toString() }) }
            val post = (o["post"] as List<*>).map { it.toString() }; if (!post.all { ALLOWED_POST.matches(it) }) return Opened.Refused("manifest asks for a step that is not allowed")
            if (src.any { !it.url.matches(Regex("(?i)^(https?|ftp|magnet):.+")) || it.name.contains('/') || it.name.contains('\\') || it.name == ".." }) return Opened.Refused("manifest has an unsafe link or name")
            val fp = fingerprint(key)
            Opened.Valid(Job(o["title"] as String, o["author"] as String, (o["created_at_ms"] as Number).toLong(), src, post, (o["budget_bytes"] as? Number)?.toLong(), o["window"] as? String), fp, fp in trustedFingerprints) as Opened
        }.getOrElse { Opened.Refused("bad body") }
    }
}

/** N-100 — automation-app plug-in: the documented events, conditions and actions, and their evaluation. */
object Automation {
    enum class Event { DOWNLOAD_FINISHED, DOWNLOAD_FAILED, QUEUE_EMPTY, WINDOW_OPENED, WINDOW_CLOSED, BUNDLE_LOW, BUNDLE_EXPIRING, LINK_EXPIRING }
    enum class Condition { BUNDLE_REMAINDER_BELOW, CHEAP_WINDOW_ACTIVE, QUEUE_NOT_EMPTY, ON_NETWORK_LABEL, CHARGING }
    enum class Action { ADD_LINK, PAUSE_ALL, RESUME_ALL, START_WINDOW_QUEUE, SET_SPEED_LIMIT }
    const val ACTION_EVENT = "com.powerfast.downloader.automation.EVENT"       // broadcast, signature-or-token protected
    const val ACTION_FIRE = "com.powerfast.downloader.automation.FIRE_SETTING" // Locale/Tasker plug-in protocol compatible

    data class State(val bundleRemainingBytes: Long?, val cheapWindowActive: Boolean, val queueSize: Int, val networkLabel: String?, val charging: Boolean)
    fun holds(c: Condition, arg: String?, s: State): Boolean = when (c) {
        Condition.BUNDLE_REMAINDER_BELOW -> s.bundleRemainingBytes != null && arg?.toLongOrNull() != null && s.bundleRemainingBytes < arg.toLong()
        Condition.CHEAP_WINDOW_ACTIVE -> s.cheapWindowActive; Condition.QUEUE_NOT_EMPTY -> s.queueSize > 0; Condition.ON_NETWORK_LABEL -> arg != null && arg.equals(s.networkLabel, true); Condition.CHARGING -> s.charging }

    /** Variables of an event for the automation app (%pf_…); never a cookie, token or full signed URL. */
    fun variables(e: Event, fileName: String? = null, bytes: Long? = null, host: String? = null, window: String? = null, remainingBytes: Long? = null, failure: String? = null): Map<String, String> = buildMap {
        put("%pf_event", e.name.lowercase()); fileName?.let { put("%pf_file", it) }; bytes?.let { put("%pf_bytes", it.toString()) }; host?.let { put("%pf_host", it) }; window?.let { put("%pf_window", it) }
        remainingBytes?.let { put("%pf_bundle_left", it.toString()) }; failure?.let { put("%pf_failure", it) } }

    sealed class Parsed { data class Ok(val action: Action, val arg: String?) : Parsed(); data class Bad(val reason: String) : Parsed() }
    /** Validates an action request coming from an automation app before anything runs. */
    fun parseAction(name: String?, arg: String?): Parsed { val a = runCatching { Action.valueOf(name ?: "") }.getOrNull() ?: return Parsed.Bad("unknown action")
        return when (a) { Action.ADD_LINK -> if (arg != null && arg.matches(Regex("(?i)^(https?|ftp|magnet):\\S+"))) Parsed.Ok(a, arg) else Parsed.Bad("link missing or unsupported")
            Action.SET_SPEED_LIMIT -> if (arg?.toLongOrNull()?.let { it >= 0 } == true) Parsed.Ok(a, arg) else Parsed.Bad("speed must be a number of bytes per second"); else -> Parsed.Ok(a, null) } }
    fun documentation(): String = buildString { append("Events: ").append(Event.values().joinToString { it.name }).append("\nConditions: ").append(Condition.values().joinToString { it.name }).append("\nActions: ").append(Action.values().joinToString { it.name }) }
}
