package com.powerfast.core.net

/** The resolved route attached to every connection request (ADR-019 rule 1). */
sealed class ProxyRoute {
    data object Direct : ProxyRoute()

    data class Http(val host: String, val port: Int, val user: String? = null, val password: String? = null) : ProxyRoute()

    /** Own SOCKS5 handshake (RFC 1928 / RFC 1929) with remote name resolution. */
    data class Socks5(val host: String, val port: Int, val user: String? = null, val password: String? = null) : ProxyRoute()

    /** SOCKS4/4a arrive in R2 (FR-037). Until then the transport refuses this route (fail closed). */
    data class Socks4(val host: String, val port: Int) : ProxyRoute()
}
