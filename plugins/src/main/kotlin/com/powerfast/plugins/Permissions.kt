package com.powerfast.plugins

import java.net.URI

/**
 * URL-scoped host permission (S-0023): scheme, host (optionally with a leading wildcard label for
 * subdomains) and a path prefix that ends with a star, for example https://example.org/media/ + star.
 * There is no "all sites" pattern: the host part must name a registrable domain.
 */
class HostPattern private constructor(val raw: String, val scheme: String, val host: String, val subdomains: Boolean, val pathPrefix: String) {
    sealed class Parsed {
        data class Ok(val pattern: HostPattern) : Parsed()
        data class Bad(val reason: String) : Parsed()
    }

    fun matches(url: String): Boolean {
        val u = try { URI(url) } catch (e: Exception) { return false }
        if (u.scheme?.lowercase() != scheme) return false
        if (u.userInfo != null) return false
        val h = u.host?.lowercase()?.trimEnd('.') ?: return false
        val hostOk = h == host || (subdomains && h.endsWith(".$host"))
        if (!hostOk) return false
        if (u.port != -1 && u.port != (if (scheme == "https") 443 else 80)) return false
        val path = (u.rawPath ?: "").ifEmpty { "/" }
        if (path.contains("/../") || path.endsWith("/..")) return false
        return path.startsWith(pathPrefix)
    }

    /** True when every URL this pattern matches is also matched by [other] (used to detect widened updates). */
    fun isCoveredBy(other: HostPattern): Boolean {
        if (scheme != other.scheme) return false
        val hostOk = if (other.subdomains) host == other.host || host.endsWith(".${other.host}") else host == other.host && !subdomains
        return hostOk && pathPrefix.startsWith(other.pathPrefix)
    }

    override fun equals(other: Any?): Boolean = other is HostPattern && other.raw == raw
    override fun hashCode(): Int = raw.hashCode()
    override fun toString(): String = raw

    companion object {
        private val RE = Regex("^(https?)://(\\*\\.)?([a-z0-9-]+(?:\\.[a-z0-9-]+)+)(/[^*?#\\s]*)?(\\*)?$")

        fun parse(raw: String, allowHttp: Boolean = false): Parsed {
            val m = RE.matchEntire(raw.trim().lowercase().let { if (it.count { c -> c == '/' } == 2) "$it/*" else it })
                ?: return Parsed.Bad("must look like https://example.org/* or https://*.example.org/path/*")
            val scheme = m.groupValues[1]
            if (scheme == "http" && !allowHttp) return Parsed.Bad("http is allowed only in developer mode")
            val host = m.groupValues[3]
            if (host.split('.').any { it.isEmpty() || it.startsWith("-") || it.endsWith("-") }) return Parsed.Bad("bad host name")
            if (m.groupValues[2].isNotEmpty() && host.count { it == '.' } == 0) return Parsed.Bad("wildcard needs a registrable domain")
            if (host.all { it.isDigit() || it == '.' }) return Parsed.Bad("IP addresses are not allowed")
            if (com.powerfast.plugins.net.UrlSafety.isLocalHostName(host) && !allowHttp) return Parsed.Bad("local hosts are not allowed")
            val path = m.groupValues[4].ifEmpty { "/" }
            if (m.groupValues[5].isEmpty() && path != "/") return Parsed.Bad("path must end with *")
            return Parsed.Ok(HostPattern(raw.trim(), scheme, host, m.groupValues[2].isNotEmpty(), path))
        }
    }
}

/** What the user granted to each plug-in. A plug-in can never use more than manifest ∩ grant. */
class GrantStore {
    private val grants = HashMap<String, MutableSet<String>>()
    private val capabilityGrants = HashMap<String, MutableSet<PluginCapability>>()

    @Synchronized fun grant(pluginId: String, hosts: Collection<HostPattern>, capabilities: Collection<PluginCapability>) {
        grants.getOrPut(pluginId) { LinkedHashSet() } += hosts.map { it.raw }
        capabilityGrants.getOrPut(pluginId) { LinkedHashSet() } += capabilities
    }
    @Synchronized fun revokeAll(pluginId: String) { grants.remove(pluginId); capabilityGrants.remove(pluginId) }
    @Synchronized fun revokeHost(pluginId: String, raw: String) { grants[pluginId]?.remove(raw) }
    @Synchronized fun grantedHosts(pluginId: String): Set<String> = grants[pluginId]?.toSet() ?: emptySet()
    @Synchronized fun grantedCapabilities(pluginId: String): Set<PluginCapability> = capabilityGrants[pluginId]?.toSet() ?: emptySet()

    fun isUrlAllowed(manifest: PluginManifest, url: String): Boolean {
        val granted = grantedHosts(manifest.id)
        return manifest.hostPermissions.any { it.raw in granted && it.matches(url) }
    }

    fun isCapabilityAllowed(manifest: PluginManifest, c: PluginCapability): Boolean =
        c in manifest.capabilities && c in grantedCapabilities(manifest.id)
}

/** Result of comparing an update's manifest with the installed one (B-0690 silent updates need no new consent). */
data class PermissionDelta(val newHosts: List<HostPattern>, val newCapabilities: List<PluginCapability>) {
    val widened: Boolean get() = newHosts.isNotEmpty() || newCapabilities.isNotEmpty()

    companion object {
        fun between(installed: PluginManifest, update: PluginManifest): PermissionDelta = PermissionDelta(
            update.hostPermissions.filter { n -> installed.hostPermissions.none { n.isCoveredBy(it) } },
            update.capabilities.filter { it !in installed.capabilities },
        )
    }
}
