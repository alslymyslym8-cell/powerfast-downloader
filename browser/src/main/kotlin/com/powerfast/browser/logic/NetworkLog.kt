package com.powerfast.browser.logic

/**
 * Redaction for anything the browser shows in diagnostics or might log (D-105 rule 17; AR-03): query values
 * that look like credentials, tokens or signatures are replaced, long opaque path segments are shortened,
 * user-info and fragments are dropped. Cookies and Authorization headers are never recorded at all.
 */
object Redact {
    private val SENSITIVE = Regex(
        "^(token|access_token|id_token|refresh_token|auth|authorization|key|apikey|api_key|sig|signature|session|sessionid|sid|sess|" +
            "policy|credential|credentials|password|pass|pwd|secret|jwt|hdnts|hdntl|acl|hmac|hash|expires|exp|e|st|x-amz-.*|x-goog-.*|key-pair-id|" +
            "code|state|nonce|ticket|t|tk|u|uid|user|email)$",
        RegexOption.IGNORE_CASE,
    )
    const val MASK = "[redacted]"

    fun url(url: String?): String {
        if (url == null) return ""
        val scheme = url.substringBefore("://", "")
        if (scheme.isEmpty()) return url.take(16) + if (url.length > 16) "…" else ""
        val rest = url.substringAfter("://").substringBefore('#')
        val authority = rest.substringBefore('/').substringBefore('?').substringAfterLast('@')
        val pathAndQuery = rest.removePrefix(rest.substringBefore('/').substringBefore('?'))
        val path = pathAndQuery.substringBefore('?')
        val query = if (pathAndQuery.contains('?')) pathAndQuery.substringAfter('?') else null
        val safePath = path.split('/').joinToString("/") { seg -> if (seg.length > 48 && seg.none { it == '.' }) seg.take(8) + "…" else seg }
        val safeQuery = query?.split('&')?.joinToString("&") { p ->
            val name = p.substringBefore('=')
            if (!p.contains('=')) p.take(32)
            else if (SENSITIVE.matches(name) || p.substringAfter('=').length > 64) "$name=$MASK"
            else p.take(96)
        }
        return "$scheme://$authority$safePath" + (safeQuery?.let { "?$it" } ?: "")
    }

    /** Header names whose values are never shown or stored. */
    fun isSecretHeader(name: String): Boolean = name.trim().lowercase() in setOf("cookie", "set-cookie", "authorization", "proxy-authorization", "x-csrf-token", "x-xsrf-token")
}

/** One row of the network diagnostics view (AR-03). Only redacted values are stored. */
data class NetEntry(
    val timeMillis: Long,
    val method: String,
    val url: String,          // redacted
    val host: String?,
    val mainFrame: Boolean,
    val kind: MediaKind,
    val blocked: Boolean,
    val range: String?,       // value of the Range header, e.g. "bytes=0-"
    val accept: String?,
    // Response metadata is only known for requests the browser makes itself (manifest inspection);
    // WebView exposes no response headers for page requests (ADR-008 context).
    val status: Int? = null,
    val contentType: String? = null,
    val contentLength: Long? = null,
    val redirects: Int? = null,
    val elapsedMillis: Long? = null,
    val finalUrl: String? = null, // redacted
    val note: String? = null,
)

/** Ring buffer of the current page's requests, newest last. Thread-safe. */
class NetworkLog(private val capacity: Int = 600) {
    private val entries = ArrayDeque<NetEntry>()
    var total: Int = 0
        private set
    var blocked: Int = 0
        private set

    @Synchronized
    fun add(e: NetEntry) {
        total++
        if (e.blocked) blocked++
        if (entries.size >= capacity) entries.removeFirst()
        entries.addLast(e)
    }

    @Synchronized
    fun request(timeMillis: Long, method: String?, url: String, mainFrame: Boolean, blocked: Boolean, headers: Map<String, String>?) {
        val h = headers.orEmpty().filterKeys { !Redact.isSecretHeader(it) }
        add(NetEntry(timeMillis, method ?: "GET", Redact.url(url), Urls.host(url), mainFrame, MediaClassifier.classify(url, null), blocked,
            h.entries.firstOrNull { it.key.equals("Range", true) }?.value?.take(40), h.entries.firstOrNull { it.key.equals("Accept", true) }?.value?.take(80)))
    }

    @Synchronized fun snapshot(): List<NetEntry> = entries.toList()
    @Synchronized fun clear() { entries.clear(); total = 0; blocked = 0 }
}
