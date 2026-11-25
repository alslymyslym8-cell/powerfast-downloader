package com.powerfast.accounts

import com.powerfast.r3.common.Hex
import com.powerfast.r3.common.Urls
import java.security.MessageDigest
import java.util.Base64

/** One challenge of a `WWW-Authenticate` header. */
data class Challenge(val scheme: String, val params: Map<String, String>) {
    val realm: String get() = params["realm"] ?: ""
}

/**
 * HTTP authentication schemes (A-0285) and the choice of the strongest one offered (R-0030):
 * Digest SHA-256 > Digest SHA-512-256 is not offered by the JDK everywhere, so SHA-256 > MD5; Digest > Bearer > Basic.
 * Basic is only answered over https unless the account allows plain http. NTLM / Negotiate are recognised and declined.
 */
object HttpAuth {
    fun parseChallenges(headerValues: List<String>): List<Challenge> {
        val out = ArrayList<Challenge>()
        for (value in headerValues) {
            var i = 0
            val n = value.length
            var scheme: String? = null
            var params = LinkedHashMap<String, String>()
            fun flush() { scheme?.let { out += Challenge(it.lowercase(), params) }; scheme = null; params = LinkedHashMap() }
            while (i < n) {
                while (i < n && (value[i] == ' ' || value[i] == ',' || value[i] == '\t')) i++
                val start = i
                while (i < n && value[i] != ' ' && value[i] != '=' && value[i] != ',') i++
                val token = value.substring(start, i)
                if (token.isEmpty()) { i++; continue }
                var j = i
                while (j < n && value[j] == ' ') j++
                if (j < n && value[j] == '=' && scheme != null && !(j + 1 < n && value[j + 1] == '=')) {
                    i = j + 1
                    while (i < n && value[i] == ' ') i++
                    val v = StringBuilder()
                    if (i < n && value[i] == '"') {
                        i++
                        while (i < n && value[i] != '"') { if (value[i] == '\\' && i + 1 < n) i++; v.append(value[i]); i++ }
                        i++
                    } else { while (i < n && value[i] != ',' && value[i] != ' ') { v.append(value[i]); i++ } }
                    params[token.lowercase()] = v.toString()
                } else {
                    flush()
                    scheme = token
                    // token68 form ("Negotiate abc==") — skip the blob
                    if (j < n && value[j] != ',' ) { val save = j; var k = j; while (k < n && value[k] != ',' && value[k] != ' ' && value[k] != '=') k++; if (k < n && value[k] == '=' && (k + 1 >= n || value[k + 1] == '=' || value[k + 1] == ',' || value[k + 1] == ' ')) { while (k < n && value[k] != ',') k++; i = k } else i = save }
                }
            }
            flush()
        }
        return out
    }

    private fun strength(c: Challenge): Int = when (c.scheme) {
        "digest" -> when ((c.params["algorithm"] ?: "MD5").uppercase().removeSuffix("-SESS")) { "SHA-256" -> 40; "MD5" -> 30; else -> -1 }
        "bearer" -> 20
        "basic" -> 10
        else -> -1
    }

    /** The strongest challenge this app can answer with the given kind of credential; null when none. */
    fun choose(challenges: List<Challenge>, kind: CredentialKind, https: Boolean, allowPlainHttp: Boolean = false): Challenge? = challenges
        .filter { c ->
            when (kind) {
                CredentialKind.PASSWORD -> c.scheme == "digest" || (c.scheme == "basic" && (https || allowPlainHttp))
                CredentialKind.BEARER -> c.scheme == "bearer" && (https || allowPlainHttp)
                else -> false
            } && strength(c) > 0
        }
        .filter { c -> c.scheme != "digest" || (c.params["qop"]?.split(',')?.map { it.trim() }?.let { "auth" in it } ?: true) }
        .maxByOrNull { strength(it) }

    fun basic(user: String, password: String): String = "Basic " + Base64.getEncoder().encodeToString("$user:$password".toByteArray(Charsets.UTF_8))
    fun bearer(token: String): String = "Bearer $token"

    private fun h(alg: String, s: String): String = Hex.encode(MessageDigest.getInstance(alg).digest(s.toByteArray(Charsets.UTF_8)))
    private fun q(s: String): String = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

    /** RFC 7616 Digest response (qop=auth or legacy no-qop; MD5 / SHA-256 and their -sess forms). */
    fun digest(c: Challenge, user: String, password: String, method: String, uri: String, cnonce: String, nc: Int = 1): String {
        val algName = (c.params["algorithm"] ?: "MD5")
        val sess = algName.uppercase().endsWith("-SESS")
        val alg = if (algName.uppercase().removeSuffix("-SESS") == "SHA-256") "SHA-256" else "MD5"
        val nonce = c.params["nonce"] ?: ""
        var ha1 = h(alg, "$user:${c.realm}:$password")
        if (sess) ha1 = h(alg, "$ha1:$nonce:$cnonce")
        val ha2 = h(alg, "$method:$uri")
        val hasQop = c.params["qop"] != null
        val ncText = "%08x".format(nc)
        val response = if (hasQop) h(alg, "$ha1:$nonce:$ncText:$cnonce:auth:$ha2") else h(alg, "$ha1:$nonce:$ha2")
        val sb = StringBuilder("Digest username=${q(user)}, realm=${q(c.realm)}, nonce=${q(nonce)}, uri=${q(uri)}, response=\"$response\"")
        if (c.params["algorithm"] != null) sb.append(", algorithm=").append(algName)
        c.params["opaque"]?.let { sb.append(", opaque=").append(q(it)) }
        if (hasQop) sb.append(", qop=auth, nc=").append(ncText).append(", cnonce=").append(q(cnonce))
        return sb.toString()
    }

    /**
     * The Authorization header for [url] answering the server's challenges with [account]; null when the
     * account must not be sent there (wrong host, plain http, no scheme in common).
     */
    fun authorization(account: Account, secret: String, url: String, method: String, challengeHeaders: List<String>, cnonce: String = Hex.encode(ByteArray(8).also { java.security.SecureRandom().nextBytes(it) })): String? {
        val u = Urls.parse(url) ?: return null
        val host = u.host ?: return null
        if (!Urls.hostMatches(account.hostPattern.substringBefore(':'), host)) return null
        val https = u.scheme.equals("https", true)
        val c = choose(parseChallenges(challengeHeaders), account.kind, https, account.allowPlainHttp) ?: return null
        return when (c.scheme) {
            "digest" -> digest(c, account.user, secret, method, (u.rawPath?.ifEmpty { "/" } ?: "/") + (u.rawQuery?.let { "?$it" } ?: ""), cnonce)
            "basic" -> basic(account.user, secret)
            "bearer" -> bearer(secret)
            else -> null
        }
    }

    /** Headers sent up front (no challenge needed) for token-style accounts. */
    fun preemptiveHeaders(account: Account, secret: String, url: String): Map<String, String> {
        val u = Urls.parse(url) ?: return emptyMap()
        val host = u.host ?: return emptyMap()
        if (!u.scheme.equals("https", true) && !account.allowPlainHttp) return emptyMap()
        if (account.kind != CredentialKind.LINK_PASSWORD && !Urls.hostMatches(account.hostPattern.substringBefore(':'), host)) return emptyMap()
        if (secret.any { it == '\r' || it == '\n' }) return emptyMap()
        return when (account.kind) {
            CredentialKind.BEARER -> mapOf("Authorization" to bearer(secret))
            CredentialKind.API_KEY -> mapOf(account.headerName to secret)
            CredentialKind.COOKIES -> CookieJar.parse(secret).headerFor(url)?.let { mapOf("Cookie" to it) } ?: emptyMap()
            else -> emptyMap()
        }
    }
}

data class Cookie(val domain: String, val includeSubdomains: Boolean, val path: String, val secure: Boolean, val expiresAtSeconds: Long, val name: String, val value: String, val httpOnly: Boolean = false) {
    override fun toString(): String = "Cookie($name@$domain)"
}

/**
 * Cookie login with a pasted browser export (A-0279). Reads Netscape `cookies.txt`, a JSON export
 * (array of {domain, name, value, path, secure, expirationDate}) or a raw `Cookie:` header line.
 * Cookies are only ever sent to the domain, path and scheme they belong to.
 */
class CookieJar(val cookies: List<Cookie>) {
    fun headerFor(url: String, nowSeconds: Long = System.currentTimeMillis() / 1000): String? {
        val u = Urls.parse(url) ?: return null
        val host = u.host?.lowercase() ?: return null
        val https = u.scheme.equals("https", true)
        val path = u.rawPath?.ifEmpty { "/" } ?: "/"
        val list = cookies.filter { c ->
            val d = c.domain.trimStart('.').lowercase()
            (host == d || (c.includeSubdomains && host.endsWith(".$d"))) && (!c.secure || https) && (c.expiresAtSeconds == 0L || c.expiresAtSeconds > nowSeconds) &&
                (path == c.path || path.startsWith(if (c.path.endsWith("/")) c.path else c.path + "/") || c.path == "/")
        }.sortedByDescending { it.path.length }
        return if (list.isEmpty()) null else list.joinToString("; ") { "${it.name}=${it.value}" }
    }

    fun expired(nowSeconds: Long): Int = cookies.count { it.expiresAtSeconds in 1..nowSeconds }
    override fun toString(): String = "CookieJar(${cookies.size} cookies)"

    companion object {
        const val MAX_COOKIES = 3000
        private fun ok(name: String, value: String) = name.isNotEmpty() && name.none { it <= ' ' || it in "=;," } && value.none { it < ' ' || it == ';' }

        /** [defaultDomain] is needed only for the raw header form, which does not say where the cookies belong. */
        fun parse(text: String, defaultDomain: String = ""): CookieJar {
            val t = text.trim().removePrefix("﻿")
            val out = ArrayList<Cookie>()
            if (t.startsWith("[") || t.startsWith("{")) {
                val parsed = try { com.powerfast.r3.common.Json.parse(t) } catch (_: com.powerfast.r3.common.Json.ParseException) { null }
                val list = (parsed as? List<*>) ?: ((parsed as? Map<*, *>)?.get("cookies") as? List<*>) ?: emptyList<Any?>()
                for (raw in list.take(MAX_COOKIES)) {
                    val m = raw as? Map<*, *> ?: continue
                    val name = m["name"] as? String ?: continue; val value = m["value"] as? String ?: ""; val domain = m["domain"] as? String ?: continue
                    if (!ok(name, value)) continue
                    out += Cookie(domain, domain.startsWith(".") || m["hostOnly"] == false, m["path"] as? String ?: "/", m["secure"] == true, ((m["expirationDate"] ?: m["expires"]) as? Number)?.toLong() ?: 0, name, value, m["httpOnly"] == true)
                }
                return CookieJar(out)
            }
            val lines = t.lines()
            val tabbed = lines.any { it.count { c -> c == '\t' } >= 6 }
            if (tabbed) {
                for (raw in lines.take(MAX_COOKIES * 2)) {
                    var line = raw.trimEnd('\r')
                    var httpOnly = false
                    if (line.startsWith("#HttpOnly_")) { line = line.substring(10); httpOnly = true } else if (line.startsWith("#") || line.isBlank()) continue
                    val f = line.split('\t')
                    if (f.size < 7 || !ok(f[5], f[6])) continue
                    out += Cookie(f[0], f[1].equals("TRUE", true) || f[0].startsWith("."), f[2].ifEmpty { "/" }, f[3].equals("TRUE", true), f[4].toLongOrNull() ?: 0, f[5], f[6], httpOnly)
                    if (out.size >= MAX_COOKIES) break
                }
                return CookieJar(out)
            }
            if (defaultDomain.isNotEmpty()) {
                for (pair in t.removePrefix("Cookie:").removePrefix("cookie:").split(';')) {
                    val name = pair.substringBefore('=').trim(); val value = pair.substringAfter('=', "").trim()
                    if (pair.contains('=') && ok(name, value)) out += Cookie(defaultDomain.lowercase(), true, "/", true, 0, name, value)
                }
            }
            return CookieJar(out)
        }
    }
}
