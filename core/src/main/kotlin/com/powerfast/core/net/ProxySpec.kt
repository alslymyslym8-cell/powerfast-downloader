package com.powerfast.core.net

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/**
 * Parses the user's proxy setting ("socks5://user:pass@host:port", "http://host:port") into a [ProxyRoute].
 * Fail closed (ADR-019): a value that is set but cannot be understood is an error, never "go direct".
 */
object ProxySpec {
    class InvalidProxyException(message: String) : IllegalArgumentException(message)

    fun parse(spec: String?): ProxyRoute {
        val s = spec?.trim().orEmpty()
        if (s.isEmpty() || s.equals("direct", ignoreCase = true)) return ProxyRoute.Direct
        val uri = try {
            URI(s)
        } catch (e: Exception) {
            throw InvalidProxyException("proxy is not a valid URI")
        }
        val scheme = uri.scheme?.lowercase() ?: throw InvalidProxyException("proxy needs a scheme (socks5:// or http://)")
        val host = uri.host?.takeIf { it.isNotBlank() } ?: throw InvalidProxyException("proxy host missing")
        val port = uri.port
        val info = uri.rawUserInfo
        val user = info?.substringBefore(':')?.let { decode(it) }
        val pass = info?.takeIf { it.contains(':') }?.substringAfter(':')?.let { decode(it) }
        return when (scheme) {
            "socks5", "socks5h", "socks" -> ProxyRoute.Socks5(host, if (port > 0) port else 1080, user, pass)
            "http" -> ProxyRoute.Http(host, if (port > 0) port else 8080, user, pass)
            // TLS to the proxy itself is not supported by the transport: refuse rather than send in clear.
            "https" -> throw InvalidProxyException("HTTPS proxies are not supported yet; use http:// or socks5://")
            "socks4", "socks4a" -> ProxyRoute.Socks4(host, if (port > 0) port else 1080)
            else -> throw InvalidProxyException("unsupported proxy scheme '$scheme'")
        }
    }

    private fun decode(v: String): String = URLDecoder.decode(v.replace("+", "%2B"), StandardCharsets.UTF_8.name())
}
