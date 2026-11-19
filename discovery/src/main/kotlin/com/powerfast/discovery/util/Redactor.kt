package com.powerfast.discovery.util

/**
 * Redaction of credentials, cookies, tokens and signatures (Directive §1 rule 17, §16).
 * Everything that leaves this module in a report or a log line goes through here.
 * Values are replaced, never hashed or truncated, so nothing of the secret survives.
 */
object Redactor {
    const val MARK = "REDACTED"

    private val SENSITIVE_HEADERS = setOf(
        "cookie", "set-cookie", "set-cookie2", "authorization", "proxy-authorization", "www-authenticate-token",
        "x-api-key", "x-auth-token", "x-access-token", "x-csrf-token", "x-xsrf-token", "x-amz-security-token",
        "x-goog-api-key", "x-goog-signature", "x-amz-signature", "x-ms-authorization", "x-client-secret",
        "x-session-id", "x-refresh-token", "x-id-token", "cf-access-jwt-assertion", "x-forwarded-access-token",
    )
    private val SENSITIVE_PARTS = setOf(
        "token", "secret", "session", "auth", "authorization", "password", "passwd", "pwd", "apikey", "signature",
        "sig", "credential", "credentials", "cookie", "jwt", "bearer", "hmac", "key",
    )
    /** Header whose value is a URL that may carry secrets in its query. */
    private val URL_HEADERS = setOf("location", "content-location", "referer", "origin", "link", "refresh")

    private val SENSITIVE_PARAMS = setOf(
        "x-amz-signature", "x-amz-credential", "x-amz-security-token", "x-goog-signature", "x-goog-credential",
        "signature", "sig", "lsig", "policy", "key-pair-id", "token", "access_token", "id_token", "refresh_token",
        "auth", "authorization", "apikey", "api_key", "key", "password", "pass", "passwd", "pwd", "secret",
        "client_secret", "session", "sessionid", "session_id", "sid", "jsessionid", "phpsessid", "hdnts", "hdnea",
        "__token__", "hmac", "hash", "md5", "st", "wmsauthsign", "awsaccesskeyid", "googleaccessid", "code",
        "jwt", "ticket", "nonce", "otp", "sas", "sv_sig", "skoid", "sktid", "skt", "ske", "sks", "skv", "credential",
    )

    fun isSensitiveHeader(name: String): Boolean {
        val n = name.trim().lowercase()
        if (n in SENSITIVE_HEADERS) return true
        return n.split('-', '_').any { it in SENSITIVE_PARTS }
    }

    fun isSensitiveParam(name: String): Boolean {
        val n = name.trim().lowercase()
        if (n in SENSITIVE_PARAMS) return true
        return n.split('-', '_', '.').any { it in SENSITIVE_PARTS }
    }

    /** Redacts one header value. Cookie headers keep only the number of cookies. */
    fun header(name: String, value: String): String {
        val n = name.trim().lowercase()
        return when {
            n == "cookie" -> "$MARK (${value.split(';').count { it.isNotBlank() }} cookie(s))"
            n == "set-cookie" || n == "set-cookie2" -> MARK
            n == "authorization" || n == "proxy-authorization" -> {
                val scheme = value.trim().substringBefore(' ', "")
                if (scheme.isNotEmpty() && scheme.length < 20 && scheme.all { it.isLetter() || it == '-' }) "$scheme $MARK" else MARK
            }
            isSensitiveHeader(n) -> MARK
            n in URL_HEADERS -> freeText(url(value))
            else -> freeText(value)
        }
    }

    fun headers(headers: Map<String, List<String>>): Map<String, List<String>> =
        headers.entries.associate { (k, v) -> k to v.map { header(k, it) } }

    /**
     * Redacts a URL: user-info, sensitive query and fragment parameter values. The URL keeps its
     * shape so it stays useful for diagnosis. Non-hierarchical schemes (magnet:, data:) are handled.
     */
    fun url(raw: String): String {
        val s = raw.trim()
        if (s.startsWith("data:", ignoreCase = true)) {
            val comma = s.indexOf(',')
            return if (comma < 0) s else s.substring(0, comma + 1) + "<${s.length - comma - 1} chars>"
        }
        var schemeEnd = s.indexOf("://")
        var out = s
        if (schemeEnd > 0) {
            val authStart = schemeEnd + 3
            val pathStart = s.indexOfAny(charArrayOf('/', '?', '#'), authStart).let { if (it < 0) s.length else it }
            val authority = s.substring(authStart, pathStart)
            val at = authority.lastIndexOf('@')
            if (at >= 0) out = s.substring(0, authStart) + "$MARK@" + authority.substring(at + 1) + s.substring(pathStart)
        } else {
            schemeEnd = -1
        }
        val q = out.indexOf('?')
        val h = out.indexOf('#')
        val base: String
        var query: String? = null
        var frag: String? = null
        when {
            q >= 0 && (h < 0 || q < h) -> {
                base = out.substring(0, q)
                if (h >= 0) { query = out.substring(q + 1, h); frag = out.substring(h + 1) } else query = out.substring(q + 1)
            }
            h >= 0 -> { base = out.substring(0, h); frag = out.substring(h + 1) }
            else -> base = out
        }
        val sb = StringBuilder(base)
        if (query != null) sb.append('?').append(params(query))
        if (frag != null) sb.append('#').append(if (frag.contains('=')) params(frag) else frag)
        return sb.toString()
    }

    private fun params(q: String): String = q.split('&').joinToString("&") { p ->
        val eq = p.indexOf('=')
        if (eq < 0) p else {
            val name = p.substring(0, eq)
            val decodedName = try { java.net.URLDecoder.decode(name, "UTF-8") } catch (_: IllegalArgumentException) { name }
            if (isSensitiveParam(decodedName)) "$name=$MARK" else p
        }
    }

    private val JWT = Regex("eyJ[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{8,}")
    private val BEARER = Regex("(?i)\\b(bearer|basic|digest|negotiate)\\s+[A-Za-z0-9._~+/=-]{8,}")
    private val KV = Regex("(?i)([\"']?)([A-Za-z0-9_.-]*(?:token|secret|password|passwd|pwd|apikey|api_key|signature|session|auth|credential|cookie|key)[A-Za-z0-9_.-]*)\\1(\\s*[:=]\\s*)([\"']?)([^\"'&\\s,;}]{1,})")
    private val LONG_SECRET = Regex("[A-Za-z0-9+/_-]{40,}={0,2}")
    private val URL_IN_TEXT = Regex("(?i)\\b(?:https?|ftps?|sftp|rtmps?|rtsp|wss?)://[^\\s\"'<>]+")

    /**
     * Redacts secrets inside free text (header values, strings found in file bytes): JWTs,
     * authorization credentials, `key=value` pairs with sensitive keys, URLs with sensitive
     * parameters, and long opaque base64/hex runs that are likely tokens.
     */
    fun freeText(text: String): String {
        var t = URL_IN_TEXT.replace(text) { url(it.value) }
        t = JWT.replace(t, "<$MARK:jwt>")
        t = BEARER.replace(t) { "${it.groupValues[1]} $MARK" }
        t = KV.replace(t) { m ->
            val v = m.groupValues[5]
            if (v == MARK || v.startsWith("<$MARK")) m.value
            else "${m.groupValues[1]}${m.groupValues[2]}${m.groupValues[1]}${m.groupValues[3]}${m.groupValues[4]}$MARK"
        }
        t = LONG_SECRET.replace(t) { if (it.value.contains(MARK) || !looksLikeSecret(it.value)) it.value else "<$MARK:${it.value.length} chars>" }
        return t
    }

    /** An opaque run is treated as a secret unless it reads like a path of short segments or plain words. */
    fun looksLikeSecret(run: String): Boolean {
        val segments = run.split('/')
        if (segments.size > 1 && segments.all { it.length < 32 }) return false
        val longest = segments.maxByOrNull { it.length } ?: run
        val words = longest.split('-', '_')
        if (words.size > 1 && words.all { it.length < 16 }) return false
        val digits = longest.count { it.isDigit() }
        val upper = longest.count { it.isUpperCase() }
        val lower = longest.count { it.isLowerCase() }
        val hexOnly = longest.all { it in "0123456789abcdefABCDEF" }
        return hexOnly || (digits > 0 && (upper > 0 || lower > 0)) || (upper > 0 && lower > 0 && longest.length >= 40)
    }
}
