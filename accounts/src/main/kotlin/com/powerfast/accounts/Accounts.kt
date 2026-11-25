package com.powerfast.accounts

import com.powerfast.r3.common.Hex
import com.powerfast.r3.common.Json
import com.powerfast.r3.common.Urls
import com.powerfast.r3.common.long
import com.powerfast.r3.common.str
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

enum class CredentialKind {
    /** User name + password for HTTP auth or FTP (A-0289). */
    PASSWORD,
    /** Bearer token sent as `Authorization: Bearer …` (R-0029). */
    BEARER,
    /** API key sent in a named header (R-0051). */
    API_KEY,
    /** Cookies pasted or imported from a browser export (A-0279). */
    COOKIES,
    /** Password of one protected file or folder link (B-0706), keyed by its address. */
    LINK_PASSWORD,
}

/** Why an account is switched off for a while (B-0703). */
enum class DisableReason(val defaultMinutes: Int) { WRONG_CREDENTIALS(0), RATE_LIMITED(15), SERVER_ERROR(5), QUOTA_EXHAUSTED(24 * 60), EXPIRED(0), BLOCKED(60) }

/** An account's public part. The secret lives only in the vault as cipher text. */
data class Account(
    val id: String,
    val kind: CredentialKind,
    /** "example.com" (with sub-domains), "*.example.com", or for LINK_PASSWORD the exact address without query. */
    val hostPattern: String,
    val user: String = "",
    val label: String = "",
    /** Header name for API_KEY (default X-Api-Key). */
    val headerName: String = "X-Api-Key",
    val enabled: Boolean = true,
    /** Allow sending over plain http. Off by default: credentials go over https only. */
    val allowPlainHttp: Boolean = false,
    val disabledUntilMillis: Long = 0,
    val disableReason: DisableReason? = null,
    val createdAtMillis: Long = 0,
    val lastUsedMillis: Long = 0,
) {
    fun usable(nowMillis: Long): Boolean = enabled && disableReason.let { it == null || (it.defaultMinutes > 0 && nowMillis >= disabledUntilMillis) }
}

/** Supplies the key that protects secrets at rest. On Android it is a hardware-backed AndroidKeyStore AES key. */
fun interface KeyProvider { fun key(): SecretKey }

/** AES-256-GCM with a fresh 96-bit nonce per value; the account id is bound as associated data so a cipher text cannot be moved to another account. */
class SecretVault(private val keys: KeyProvider, private val random: SecureRandom = SecureRandom()) {
    class VaultException(message: String) : Exception(message)

    fun seal(plain: String, accountId: String): String {
        val nonce = ByteArray(12).also { random.nextBytes(it) }
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, keys.key(), GCMParameterSpec(128, nonce))
        c.updateAAD(accountId.toByteArray(Charsets.UTF_8))
        return "v1." + Base64.getEncoder().encodeToString(nonce + c.doFinal(plain.toByteArray(Charsets.UTF_8)))
    }

    fun open(sealed: String, accountId: String): String {
        if (!sealed.startsWith("v1.")) throw VaultException("unknown secret format")
        val raw = try { Base64.getDecoder().decode(sealed.substring(3)) } catch (_: IllegalArgumentException) { throw VaultException("secret is damaged") }
        if (raw.size < 12 + 16) throw VaultException("secret is damaged")
        return try {
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.DECRYPT_MODE, keys.key(), GCMParameterSpec(128, raw, 0, 12))
            c.updateAAD(accountId.toByteArray(Charsets.UTF_8))
            String(c.doFinal(raw, 12, raw.size - 12), Charsets.UTF_8)
        } catch (_: java.security.GeneralSecurityException) { throw VaultException("secret cannot be opened (wrong key or changed data)") }
    }
}

/**
 * Accounts / site sign-ins manager (A-0289, R-0029, R-0051, B-0703, B-0706). Secrets are sealed by the vault;
 * nothing here prints them, and the saved form holds cipher text only.
 */
class AccountStore(private val vault: SecretVault, private val clock: () -> Long = System::currentTimeMillis) {
    private val accounts = LinkedHashMap<String, Account>()
    private val sealed = HashMap<String, String>()
    private val random = SecureRandom()

    @Synchronized fun add(kind: CredentialKind, hostPattern: String, secret: String, user: String = "", label: String = "", headerName: String = "X-Api-Key", allowPlainHttp: Boolean = false): Account {
        require(secret.isNotEmpty()) { "secret is empty" }
        val pattern = if (kind == CredentialKind.LINK_PASSWORD) linkKey(hostPattern) else hostPattern.trim().lowercase()
        require(pattern.isNotEmpty() && (kind == CredentialKind.LINK_PASSWORD || pattern.all { it.isLetterOrDigit() || it in ".-*:[]" })) { "bad host pattern" }
        require(Regex("^[A-Za-z0-9-]{1,64}$").matches(headerName)) { "bad header name" }
        val id = Hex.encode(ByteArray(8).also { random.nextBytes(it) })
        val a = Account(id, kind, pattern, user, label, headerName, allowPlainHttp = allowPlainHttp, createdAtMillis = clock())
        accounts[id] = a; sealed[id] = vault.seal(secret, id)
        return a
    }

    @Synchronized fun update(account: Account, newSecret: String? = null) {
        if (!accounts.containsKey(account.id)) return
        accounts[account.id] = account
        if (!newSecret.isNullOrEmpty()) { sealed[account.id] = vault.seal(newSecret, account.id); accounts[account.id] = account.copy(disableReason = null, disabledUntilMillis = 0) }
    }

    @Synchronized fun remove(id: String) { accounts.remove(id); sealed.remove(id) }
    @Synchronized fun all(): List<Account> = accounts.values.toList()
    @Synchronized fun get(id: String): Account? = accounts[id]

    /** The secret, for building a request. Callers must not keep or log it. */
    @Synchronized fun secret(id: String): String? = sealed[id]?.let { vault.open(it, id) }

    private fun linkKey(url: String): String = url.trim().substringBefore('#').substringBefore('?')

    private fun specificity(pattern: String): Int = pattern.removePrefix("*.").length * 2 + if (pattern.startsWith("*.")) 0 else 1

    /** Accounts that may be used for [url] now: host matches, usable, and https unless the account allows http. Most specific first. */
    @Synchronized fun candidates(url: String, kinds: Set<CredentialKind> = CredentialKind.values().toSet()): List<Account> {
        val u = Urls.parse(url) ?: return emptyList()
        val host = u.host?.lowercase() ?: return emptyList()
        val scheme = u.scheme.lowercase()
        val now = clock()
        return accounts.values.filter { a ->
            a.kind in kinds && a.usable(now) && (scheme == "https" || scheme == "ftps" || scheme == "sftp" || a.allowPlainHttp) &&
                (if (a.kind == CredentialKind.LINK_PASSWORD) a.hostPattern == linkKey(url) else Urls.hostMatches(a.hostPattern.substringBefore(':'), host))
        }.sortedByDescending { specificity(it.hostPattern) }
    }

    @Synchronized fun markUsed(id: String) { accounts[id]?.let { accounts[id] = it.copy(lastUsedMillis = clock()) } }

    /** Temporary disable (B-0703). Reasons with no time-out stay off until the user edits the account. */
    @Synchronized fun disable(id: String, reason: DisableReason, minutes: Int? = null, retryAfterSeconds: Long? = null) {
        val a = accounts[id] ?: return
        val mins = minutes ?: reason.defaultMinutes
        val until = if (mins <= 0) Long.MAX_VALUE else clock() + maxOf(mins * 60_000L, (retryAfterSeconds ?: 0).coerceIn(0, 7 * 86_400) * 1000)
        accounts[id] = a.copy(disableReason = reason, disabledUntilMillis = until)
    }

    @Synchronized fun reenable(id: String) { accounts[id]?.let { accounts[id] = it.copy(disableReason = null, disabledUntilMillis = 0, enabled = true) } }

    /** What to do with an account after a response (B-0703). */
    fun onResponse(id: String, httpCode: Int, retryAfterSeconds: Long? = null) {
        when {
            httpCode in 200..399 -> { if (get(id)?.disableReason != null) reenable(id); markUsed(id) }
            httpCode == 401 -> disable(id, DisableReason.WRONG_CREDENTIALS)
            httpCode == 429 -> disable(id, DisableReason.RATE_LIMITED, retryAfterSeconds = retryAfterSeconds)
            httpCode == 402 || httpCode == 509 -> disable(id, DisableReason.QUOTA_EXHAUSTED)
            httpCode == 403 -> disable(id, DisableReason.BLOCKED)
            httpCode in 500..599 -> disable(id, DisableReason.SERVER_ERROR)
        }
    }

    @Synchronized fun toJson(): String = Json.stringify(linkedMapOf("version" to 1, "accounts" to accounts.values.map { a ->
        linkedMapOf("id" to a.id, "kind" to a.kind.name, "host" to a.hostPattern, "user" to a.user, "label" to a.label, "header" to a.headerName, "enabled" to a.enabled, "plainHttp" to a.allowPlainHttp,
            "disabledUntil" to a.disabledUntilMillis, "disableReason" to a.disableReason?.name, "created" to a.createdAtMillis, "used" to a.lastUsedMillis, "secret" to sealed[a.id])
    }))

    /** Loads saved accounts; entries whose secret cannot be opened with the current key are dropped and counted. */
    @Synchronized fun load(text: String): Int {
        accounts.clear(); sealed.clear()
        var dropped = 0
        val root = try { Json.parseObject(text) } catch (_: Json.ParseException) { return 0 }
        for (raw in (root["accounts"] as? List<*> ?: emptyList<Any?>())) {
            @Suppress("UNCHECKED_CAST") val m = raw as? Map<String, Any?> ?: continue
            try {
                val id = m.str("id")!!; val secret = m.str("secret")!!
                vault.open(secret, id)
                accounts[id] = Account(id, CredentialKind.valueOf(m.str("kind")!!), m.str("host")!!, m.str("user") ?: "", m.str("label") ?: "", m.str("header") ?: "X-Api-Key", m["enabled"] != false, m["plainHttp"] == true,
                    m.long("disabledUntil") ?: 0, m.str("disableReason")?.let { DisableReason.valueOf(it) }, m.long("created") ?: 0, m.long("used") ?: 0)
                sealed[id] = secret
            } catch (_: Exception) { dropped++ }
        }
        return dropped
    }

    override fun toString(): String = "AccountStore(${accounts.size} accounts)"
}
