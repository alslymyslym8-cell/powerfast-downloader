package com.powerfast.core.util

/**
 * Redaction for the event log and the diagnostic export (AR-09; Database_Design §8; "never log cookies or
 * tokens"). [redact] removes secrets: Cookie / Set-Cookie / Authorization / Proxy-Authorization values,
 * Bearer/Basic credentials, user:password in URLs and token-like query parameters. [forExport] also cuts
 * every URL down to scheme://host/… so paths and file names do not leave the device in a diagnostic report.
 */
object Redactor {
    const val MASK = "[redacted]"

    private val SECRET_HEADER = Regex(
        "(?i)\\b(cookie|set-cookie|authorization|proxy-authorization|x-api-key|x-auth-token|x-csrf-token)(\"?\\s*[:=]\\s*\"?)([^\\r\\n,;}\\]\"]*(?:[;,][^\\r\\n,;}\\]\"]*)*)",
    )
    private val SCHEME_CRED = Regex("(?i)\\b(bearer|basic|digest|token)\\s+[A-Za-z0-9._~+/=-]{6,}")
    private val USERINFO = Regex("(?i)\\b([a-z][a-z0-9+.-]*://)[^/@\\s:?#]+(?::[^/@\\s?#]*)?@")
    private val SECRET_PARAMS = setOf(
        "token", "access_token", "refresh_token", "id_token", "auth", "authorization", "key", "api_key", "apikey", "sig",
        "signature", "x-amz-signature", "x-amz-credential", "x-amz-security-token", "x-goog-signature", "x-goog-credential",
        "password", "pass", "pwd", "session", "sessionid", "sid", "secret", "policy", "key-pair-id", "jwt", "hmac", "st", "e", "expires",
        "hdnts", "hdnea", "cookie", "code",
    )
    private val QUERY_PARAM = Regex("([?&;])([^=&#\\s]+)=([^&#\\s\"']*)")
    private val URL = Regex("(?i)\\b(https?|ftp|socks5h?|socks4a?)://([^/\\s?#\"'<>]+)([^\\s\"'<>]*)")

    fun redact(text: String?): String {
        if (text.isNullOrEmpty()) return text ?: ""
        var s = SECRET_HEADER.replace(text) { m -> m.groupValues[1] + m.groupValues[2] + MASK }
        s = SCHEME_CRED.replace(s) { m -> m.groupValues[1] + " " + MASK }
        s = USERINFO.replace(s) { m -> m.groupValues[1] + MASK + "@" }
        s = QUERY_PARAM.replace(s) { m ->
            val name = m.groupValues[2]
            if (name.lowercase() in SECRET_PARAMS) m.groupValues[1] + name + "=" + MASK else m.value
        }
        return s
    }

    /** [redact] plus URLs shortened to scheme://host/… (host without user info). */
    fun forExport(text: String?): String {
        val s = redact(text)
        return URL.replace(s) { m ->
            val host = m.groupValues[2].substringAfterLast('@')
            val rest = m.groupValues[3]
            m.groupValues[1] + "://" + host + if (rest.isEmpty() || rest == "/") rest else "/…"
        }
    }

    /** A file name reduced to its extension ("*.mp4"), for exports. */
    fun fileName(name: String?): String {
        if (name.isNullOrEmpty()) return ""
        val ext = name.substringAfterLast('.', "")
        return if (ext.isEmpty() || ext.length > 8 || ext == name) "*" else "*.$ext"
    }

    /** A proxy spec without its credentials (socks5://host:port). */
    fun proxy(spec: String?): String? = spec?.let { USERINFO.replace(it) { m -> m.groupValues[1] } }
}
