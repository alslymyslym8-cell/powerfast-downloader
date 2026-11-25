package com.powerfast.core.r2.auth

import java.net.URI
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * R-0048 OAuth 2.0 for native apps (RFC 8252): the authorization request opens in the EXTERNAL browser
 * (Custom Tab), never an embedded WebView, and always carries PKCE S256 (RFC 7636) and a state value.
 */
object OAuthNative {
    data class Pkce(val verifier: String, val challenge: String) {
        val method: String get() = "S256"

        override fun toString(): String = "Pkce(challenge=$challenge)"
    }

    private val B64 = Base64.getUrlEncoder().withoutPadding()

    fun newPkce(random: SecureRandom = SecureRandom()): Pkce {
        val raw = ByteArray(32)
        random.nextBytes(raw)
        return pkceFor(B64.encodeToString(raw))
    }

    fun pkceFor(verifier: String): Pkce {
        require(verifier.length in 43..128 && verifier.all { it.isLetterOrDigit() || it in "-._~" }) { "bad PKCE verifier" }
        return Pkce(verifier, B64.encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))))
    }

    fun newState(random: SecureRandom = SecureRandom()): String = ByteArray(16).also { random.nextBytes(it) }.let { B64.encodeToString(it) }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8").replace("+", "%20")

    /** Authorization URL. The endpoint must be https; PKCE cannot be left out. */
    fun authorizationUrl(endpoint: String, clientId: String, redirectUri: String, scopes: List<String>, state: String, pkce: Pkce, extra: Map<String, String> = emptyMap()): String {
        require(endpoint.startsWith("https://")) { "authorization endpoint must be https" }
        require(RedirectUris.check(redirectUri) != RedirectUris.Kind.REJECTED) { "redirect URI not allowed for a native app" }
        val p = LinkedHashMap<String, String>()
        p["response_type"] = "code"
        p["client_id"] = clientId
        p["redirect_uri"] = redirectUri
        if (scopes.isNotEmpty()) p["scope"] = scopes.joinToString(" ")
        p["state"] = state
        p["code_challenge"] = pkce.challenge
        p["code_challenge_method"] = pkce.method
        for ((k, v) in extra) if (k !in p) p[k] = v
        return endpoint + (if (endpoint.contains('?')) "&" else "?") + p.entries.joinToString("&") { enc(it.key) + "=" + enc(it.value) }
    }

    sealed class Callback {
        data class Code(val code: String) : Callback() {
            override fun toString(): String = "Code(***)"
        }

        data class Error(val error: String, val description: String?) : Callback()

        /** State missing or different: the answer is dropped (CSRF / mix-up defence). */
        object StateMismatch : Callback()

        object NotOurs : Callback()
    }

    /** Parses the redirect that came back to the app. */
    fun parseCallback(uri: String, expectedRedirectUri: String, expectedState: String): Callback {
        val base = uri.substringBefore('?').substringBefore('#')
        if (!base.equals(expectedRedirectUri.substringBefore('?'), ignoreCase = false)) return Callback.NotOurs
        val q = uri.substringAfter('?', "").substringBefore('#')
        val p = q.split('&').mapNotNull { val i = it.indexOf('='); if (i <= 0) null else it.substring(0, i) to java.net.URLDecoder.decode(it.substring(i + 1), "UTF-8") }.toMap()
        if (p["state"] == null || !MessageDigest.isEqual(p.getValue("state").toByteArray(), expectedState.toByteArray())) return Callback.StateMismatch
        p["error"]?.let { return Callback.Error(it, p["error_description"]) }
        val code = p["code"]?.takeIf { it.isNotEmpty() } ?: return Callback.Error("invalid_response", "no code")
        return Callback.Code(code)
    }

    /** Form body of the token request; no client secret (a native app is a public client). */
    fun tokenRequestBody(clientId: String, code: String, redirectUri: String, pkce: Pkce): String =
        listOf("grant_type" to "authorization_code", "code" to code, "redirect_uri" to redirectUri, "client_id" to clientId, "code_verifier" to pkce.verifier)
            .joinToString("&") { enc(it.first) + "=" + enc(it.second) }

    /** RFC 8252 §8.12: an embedded WebView must not be used for the authorization request. */
    enum class UserAgentKind { CUSTOM_TAB, EXTERNAL_BROWSER, EMBEDDED_WEBVIEW }

    fun allowed(kind: UserAgentKind): Boolean = kind != UserAgentKind.EMBEDDED_WEBVIEW
}

/** R-0049 redirect URI choices (RFC 8252 §7): private-use reverse-domain scheme, claimed https link, or loopback. */
object RedirectUris {
    enum class Kind { PRIVATE_SCHEME, CLAIMED_HTTPS, LOOPBACK, REJECTED }

    fun check(redirectUri: String): Kind {
        val u = try {
            URI(redirectUri.trim())
        } catch (_: Exception) {
            return Kind.REJECTED
        }
        val scheme = u.scheme?.lowercase() ?: return Kind.REJECTED
        if (u.rawFragment != null) return Kind.REJECTED
        return when (scheme) {
            "https" -> if (u.host.isNullOrEmpty()) Kind.REJECTED else Kind.CLAIMED_HTTPS
            "http" -> if (u.host == "127.0.0.1" || u.host == "[::1]") Kind.LOOPBACK else Kind.REJECTED
            // RFC 8252 §7.1: the scheme is a reversed domain name the app controls: it must contain a dot.
            else -> if (scheme.contains('.') && scheme.all { it.isLetterOrDigit() || it == '.' || it == '-' || it == '+' } && scheme !in RESERVED) Kind.PRIVATE_SCHEME else Kind.REJECTED
        }
    }

    private val RESERVED = setOf("javascript", "data", "file", "content", "intent", "about", "blob")

    /** The preferred redirect for this app: the claimed https link when the domain is verified, else the private scheme. */
    fun preferred(appId: String, verifiedDomain: String?): String =
        if (!verifiedDomain.isNullOrBlank()) "https://$verifiedDomain/oauth2redirect" else "${appId.lowercase()}:/oauth2redirect"
}

/**
 * R-0050 device authorization grant (RFC 8628) polling rules: wait `interval` seconds between polls (5 when
 * absent), add 5 s on `slow_down`, keep polling on `authorization_pending`, stop on anything else or at expiry.
 */
class DeviceGrantPoller(intervalSeconds: Int?, private val expiresInSeconds: Long, private val startedAtMillis: Long) {
    sealed class Next {
        data class PollAt(val atMillis: Long) : Next()
        data class Done(val outcome: Outcome, val detail: String? = null) : Next()
    }

    enum class Outcome { TOKEN, DENIED, EXPIRED, ERROR }

    var intervalSeconds: Int = (intervalSeconds ?: 5).coerceIn(1, 3600)
        private set

    fun first(): Next = schedule(startedAtMillis)

    /** [error] is the token endpoint's `error` value, or null when it answered with a token. */
    fun onResponse(error: String?, nowMillis: Long): Next = when (error) {
        null -> Next.Done(Outcome.TOKEN)
        "authorization_pending" -> schedule(nowMillis)
        "slow_down" -> {
            intervalSeconds = (intervalSeconds + 5).coerceAtMost(3600)
            schedule(nowMillis)
        }
        "access_denied" -> Next.Done(Outcome.DENIED)
        "expired_token" -> Next.Done(Outcome.EXPIRED)
        else -> Next.Done(Outcome.ERROR, error)
    }

    /** A network timeout counts as a failed poll: RFC 8628 §3.5 asks for exponential back-off, here doubling up to 60 s. */
    fun onTimeout(nowMillis: Long): Next {
        intervalSeconds = (intervalSeconds * 2).coerceAtMost(60)
        return schedule(nowMillis)
    }

    private fun schedule(nowMillis: Long): Next {
        val at = nowMillis + intervalSeconds * 1000L
        return if (at >= startedAtMillis + expiresInSeconds * 1000) Next.Done(Outcome.EXPIRED) else Next.PollAt(at)
    }

    companion object {
        fun requestBody(clientId: String, scopes: List<String>): String =
            "client_id=" + URLEncoder.encode(clientId, "UTF-8") + if (scopes.isEmpty()) "" else "&scope=" + URLEncoder.encode(scopes.joinToString(" "), "UTF-8").replace("+", "%20")

        fun pollBody(clientId: String, deviceCode: String): String =
            "grant_type=" + URLEncoder.encode("urn:ietf:params:oauth:grant-type:device_code", "UTF-8") + "&device_code=" + URLEncoder.encode(deviceCode, "UTF-8") + "&client_id=" + URLEncoder.encode(clientId, "UTF-8")

        /** The code shown to the user, grouped for reading ("WDJBMJHT" → "WDJB-MJHT"); the verification URL must be https. */
        fun displayCode(userCode: String): String = if (userCode.contains('-') || userCode.length < 8) userCode else userCode.chunked(4).joinToString("-")

        fun verificationUrlOk(url: String): Boolean = url.startsWith("https://")
    }
}
