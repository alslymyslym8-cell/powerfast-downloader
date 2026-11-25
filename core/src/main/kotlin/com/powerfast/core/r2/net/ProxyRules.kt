package com.powerfast.core.r2.net

import java.net.URI
import java.security.MessageDigest

/** What a proxy is used for (A-0247 scoped proxy) and for which protocol (A-0240). */
enum class ProxyScope { DOWNLOADS, UPDATES, TRACKERS, PEERS, BROWSER }

/** A-0245: how an HTTP proxy carries the request. */
enum class ProxyMethod { GET, CONNECT_TUNNEL }

/**
 * Proxy configuration beyond the single R1a setting. [byScheme] maps "http", "https", "ftp", "all" to a proxy
 * spec string ("socks5://…", "http://…", "direct"); [byScope] overrides per use. Every spec is parsed by the
 * fail-closed ProxySpec of :core; nothing here ever falls back to a direct connection on error (ADR-019).
 */
data class ProxyConfig(
    val byScheme: Map<String, String> = emptyMap(),
    val byScope: Map<ProxyScope, String> = emptyMap(),
    val bypass: List<String> = emptyList(),
    /** A-0242. */
    val useSystemProxy: Boolean = false,
    /** FLD-0050. */
    val applyMode: ApplyMode = ApplyMode.NOW,
) {
    enum class ApplyMode { NOW, ON_RESTART }
}

object ProxyRules {
    sealed class Resolution {
        object Direct : Resolution()
        data class Via(val spec: String) : Resolution()
        /** The configuration cannot be honoured: the caller refuses the connection (fail closed). */
        data class Refuse(val reason: String) : Resolution()
    }

    /**
     * A-0243 bypass list. Entries: exact host, ".suffix" or "*.suffix", "localhost", IPv4 literal, CIDR
     * ("10.0.0.0/8"), "<local>" (names without a dot), optional ":port".
     */
    fun bypassed(host: String, port: Int, bypass: List<String>): Boolean {
        val h = host.lowercase().trim('[', ']').trimEnd('.')
        for (raw in bypass) {
            var e = raw.trim().lowercase()
            if (e.isEmpty()) continue
            var ePort: Int? = null
            val colon = e.lastIndexOf(':')
            if (colon > 0 && e.indexOf(':') == colon && e.substring(colon + 1).all { it.isDigit() } && colon < e.length - 1) {
                ePort = e.substring(colon + 1).toIntOrNull()
                e = e.substring(0, colon)
            }
            if (ePort != null && ePort != port) continue
            val hit = when {
                e == "*" -> true
                e == "<local>" -> !h.contains('.') && !h.contains(':')
                e.contains('/') -> inCidr(h, e)
                e.startsWith("*.") -> h.endsWith(e.substring(1)) || h == e.substring(2)
                e.startsWith(".") -> h.endsWith(e) || h == e.substring(1)
                else -> h == e
            }
            if (hit) return true
        }
        return false
    }

    private fun ipv4(s: String): Long? {
        val p = s.split('.')
        if (p.size != 4) return null
        var v = 0L
        for (x in p) {
            val n = x.toIntOrNull() ?: return null
            if (n !in 0..255 || x.length > 3) return null
            v = (v shl 8) or n.toLong()
        }
        return v
    }

    fun inCidr(host: String, cidr: String): Boolean {
        val base = ipv4(cidr.substringBefore('/')) ?: return false
        val bits = cidr.substringAfter('/').toIntOrNull()?.takeIf { it in 0..32 } ?: return false
        val ip = ipv4(host) ?: return false
        if (bits == 0) return true
        val mask = (0xFFFFFFFFL shl (32 - bits)) and 0xFFFFFFFFL
        return (ip and mask) == (base and mask)
    }

    /**
     * Resolves the proxy for [url] used for [scope]. Order: bypass → scope proxy → scheme proxy → "all" →
     * system proxy (when enabled) → direct. [systemProxy] is what the platform reported ("host:port" style spec
     * or null); with useSystemProxy on and a system value that cannot be read ([systemProxyUnreadable]) the
     * result is Refuse, never Direct.
     */
    fun resolve(c: ProxyConfig, url: String, scope: ProxyScope, systemProxy: String? = null, systemProxyUnreadable: Boolean = false): Resolution {
        val u = try {
            URI(url.trim())
        } catch (_: Exception) {
            return Resolution.Refuse("bad URL")
        }
        val scheme = u.scheme?.lowercase() ?: return Resolution.Refuse("URL has no scheme")
        val host = u.host ?: return Resolution.Refuse("URL has no host")
        val port = if (u.port > 0) u.port else when (scheme) {
            "https", "wss" -> 443
            "ftp" -> 21
            else -> 80
        }
        if (bypassed(host, port, c.bypass)) return Resolution.Direct
        val spec = c.byScope[scope] ?: c.byScheme[scheme] ?: c.byScheme["all"]
        if (spec != null) return if (spec.trim().equals("direct", true)) Resolution.Direct else Resolution.Via(spec.trim())
        if (c.useSystemProxy) {
            if (systemProxyUnreadable) return Resolution.Refuse("system proxy is on but could not be read")
            if (!systemProxy.isNullOrBlank()) return Resolution.Via(systemProxy.trim())
        }
        return Resolution.Direct
    }

    /** A-0242: turns java.net.Proxy entries of the system selector into a spec; null = direct; throws on types we cannot honour. */
    fun fromSystem(proxies: List<java.net.Proxy>): String? {
        val p = proxies.firstOrNull() ?: return null
        if (p.type() == java.net.Proxy.Type.DIRECT) return null
        val a = p.address() as? java.net.InetSocketAddress ?: throw IllegalStateException("system proxy has no address")
        val scheme = if (p.type() == java.net.Proxy.Type.SOCKS) "socks5" else "http"
        return "$scheme://${a.hostString}:${a.port}"
    }

    /** A-0245: HTTPS always tunnels; plain HTTP uses GET through the proxy unless the user asked for a tunnel. */
    fun method(targetScheme: String, preferTunnel: Boolean): ProxyMethod =
        if (targetScheme.equals("https", true) || preferTunnel) ProxyMethod.CONNECT_TUNNEL else ProxyMethod.GET

    /** FLD-0050: true when a changed proxy must be applied to running transfers now (checkpoint, reconnect). */
    fun applyNow(old: ProxyConfig, new: ProxyConfig): Boolean = new.applyMode == ProxyConfig.ApplyMode.NOW && old.copy(applyMode = new.applyMode) != new

    /** Never resolve a host locally when a proxy carries the connection (DNS leak); bypassed and direct hosts may. */
    fun mayResolveLocally(r: Resolution): Boolean = r is Resolution.Direct
}

/**
 * A-0244 proxy authentication schemes and A-0274 authorization only after a challenge: Basic and Digest
 * (RFC 7616: MD5, SHA-256, qop=auth) answers built from a `Proxy-Authenticate` / `WWW-Authenticate` challenge.
 * NTLM / Negotiate are recognised and reported as unsupported (the request fails closed; no fallback).
 */
object HttpAuth {
    data class Challenge(val scheme: String, val params: Map<String, String>)

    /** Parses one or more challenges from header values. */
    fun parseChallenges(headerValues: List<String>): List<Challenge> {
        val out = ArrayList<Challenge>()
        for (v in headerValues) {
            var rest = v.trim()
            while (rest.isNotEmpty()) {
                val sp = rest.indexOf(' ')
                val rawScheme = (if (sp < 0) rest else rest.substring(0, sp)).trim()
                val schemeEndsList = rawScheme.endsWith(",") || sp < 0
                val scheme = rawScheme.trimEnd(',')
                if (scheme.isEmpty()) break
                rest = if (sp < 0) "" else rest.substring(sp + 1).trim()
                val params = LinkedHashMap<String, String>()
                if (!schemeEndsList) {
                    // token68 form ("Negotiate abc=="): one chunk up to a comma or the end, not followed by a space
                    val chunk = rest.substringBefore(',')
                    val afterEq = chunk.substringAfter('=', "")
                    if (!chunk.contains(' ') && TOKEN68.matches(chunk) && afterEq.all { it == '=' }) {
                        params["token"] = chunk
                        rest = rest.substringAfter(',', "").trim()
                    } else {
                        while (rest.isNotEmpty()) {
                            val m = PARAM.find(rest)
                            if (m == null || m.range.first != 0) break
                            params[m.groupValues[1].lowercase()] = m.groupValues[2].ifEmpty { m.groupValues[3] }.replace("\\\"", "\"")
                            rest = rest.substring(m.range.last + 1).trim().removePrefix(",").trim()
                        }
                    }
                }
                out += Challenge(scheme, params)
            }
        }
        return out
    }

    private val PARAM = Regex("^([A-Za-z0-9_\\-]+)\\s*=\\s*(?:\"((?:[^\"\\\\]|\\\\.)*)\"|([^,\\s]*))")
    private val TOKEN68 = Regex("^[A-Za-z0-9\\-._~+/]+=*$")

    enum class Pick { DIGEST_SHA256, DIGEST_MD5, BASIC, UNSUPPORTED, NONE }

    /** Strongest scheme we can answer. Basic over plain HTTP to an origin is allowed only when [allowBasicInClear]. */
    fun pick(challenges: List<Challenge>, secureChannel: Boolean, allowBasicInClear: Boolean = false): Pair<Pick, Challenge?> {
        if (challenges.isEmpty()) return Pick.NONE to null
        val digests = challenges.filter { it.scheme.equals("Digest", true) }
        digests.firstOrNull { (it.params["algorithm"] ?: "MD5").uppercase().startsWith("SHA-256") }?.let { return Pick.DIGEST_SHA256 to it }
        digests.firstOrNull { (it.params["algorithm"] ?: "MD5").uppercase().startsWith("MD5") }?.let { return Pick.DIGEST_MD5 to it }
        challenges.firstOrNull { it.scheme.equals("Basic", true) }?.let { if (secureChannel || allowBasicInClear) return Pick.BASIC to it }
        return Pick.UNSUPPORTED to challenges.first()
    }

    /** A-0286 Basic auth without a password: "user:" is sent (RFC 7617 allows an empty password). */
    fun basic(user: String, password: String?, charset: java.nio.charset.Charset = Charsets.UTF_8): String =
        "Basic " + java.util.Base64.getEncoder().encodeToString("$user:${password ?: ""}".toByteArray(charset))

    private fun hex(algorithm: String, s: String): String {
        val d = MessageDigest.getInstance(algorithm).digest(s.toByteArray(Charsets.UTF_8))
        val sb = StringBuilder()
        for (b in d) sb.append("0123456789abcdef"[(b.toInt() shr 4) and 15]).append("0123456789abcdef"[b.toInt() and 15])
        return sb.toString()
    }

    /** RFC 7616 Digest answer (qop=auth or legacy without qop). [nc] starts at 1 per nonce. */
    fun digest(ch: Challenge, user: String, password: String, method: String, uri: String, cnonce: String, nc: Int = 1): String {
        val algoName = (ch.params["algorithm"] ?: "MD5")
        val jca = if (algoName.uppercase().startsWith("SHA-256")) "SHA-256" else "MD5"
        val sess = algoName.lowercase().endsWith("-sess")
        val realm = ch.params["realm"] ?: ""
        val nonce = ch.params["nonce"] ?: ""
        val qop = ch.params["qop"]?.split(',')?.map { it.trim() }?.firstOrNull { it == "auth" }
        var ha1 = hex(jca, "$user:$realm:$password")
        if (sess) ha1 = hex(jca, "$ha1:$nonce:$cnonce")
        val ha2 = hex(jca, "$method:$uri")
        val ncs = "%08x".format(nc)
        val response = if (qop != null) hex(jca, "$ha1:$nonce:$ncs:$cnonce:$qop:$ha2") else hex(jca, "$ha1:$nonce:$ha2")
        return buildString {
            append("Digest username=\"").append(user.replace("\"", "\\\"")).append("\", realm=\"").append(realm).append("\", nonce=\"").append(nonce)
            append("\", uri=\"").append(uri).append("\", response=\"").append(response).append("\"")
            append(", algorithm=").append(algoName)
            ch.params["opaque"]?.let { append(", opaque=\"").append(it).append("\"") }
            if (qop != null) append(", qop=").append(qop).append(", nc=").append(ncs).append(", cnonce=\"").append(cnonce).append("\"")
        }
    }

    /**
     * A-0274: credentials are sent only after the server asked (401/407), unless the user chose pre-emptive Basic
     * for this host over TLS. Returns true when the first request may already carry Authorization.
     */
    fun preemptive(userOptIn: Boolean, secureChannel: Boolean): Boolean = userOptIn && secureChannel

    /** A-0290 auth detection: what a 401/403/407 means for the task. */
    enum class Need { NONE, ORIGIN_CREDENTIALS, PROXY_CREDENTIALS, WRONG_CREDENTIALS, FORBIDDEN_NO_AUTH, SITE_LOGIN }

    fun detect(code: Int, challenges: List<Challenge>, credentialsWereSent: Boolean, htmlBody: Boolean = false): Need = when (code) {
        407 -> if (credentialsWereSent) Need.WRONG_CREDENTIALS else Need.PROXY_CREDENTIALS
        401 -> when {
            credentialsWereSent -> Need.WRONG_CREDENTIALS
            challenges.isEmpty() && htmlBody -> Need.SITE_LOGIN
            else -> Need.ORIGIN_CREDENTIALS
        }
        403 -> if (htmlBody) Need.SITE_LOGIN else Need.FORBIDDEN_NO_AUTH
        else -> Need.NONE
    }
}
