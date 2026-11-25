package com.powerfast.grabber

import com.powerfast.r3.common.Glob
import com.powerfast.r3.common.SafeRegex
import com.powerfast.r3.common.Urls

/** Why a link was left out; shown in the grabber statistics (B-0456). */
enum class SkipReason { SCHEME, HOST, PARENT, DIRECTORY, PAGE_FILTER, LOGOUT, ROBOTS, DEPTH, TYPE, REGEX, SIZE, LIMIT, DUPLICATE }

/** Crawl scope decisions (R-0004, R-0005, B-0444…B-0452). Pure; one instance per project run. */
class Scope(private val p: GrabberProject) {
    private val startHosts = p.startUrls.mapNotNull { Urls.host(it) }.toSet()
    private val startDomains = startHosts.map { registrable(it) }.toSet()
    private val startDirs = p.startUrls.mapNotNull { u -> Urls.parse(u)?.let { (it.host?.lowercase() ?: "") to dirOf(it.rawPath ?: "/") } }
    private val pageInclude = p.pageInclude.map { Glob.toRegex(it) }
    private val pageExclude = p.pageExclude.map { Glob.toRegex(it) }
    private val logout = p.logoutPatterns.map { Glob.toRegex(it) }
    private val accept = p.acceptRegex?.let { SafeRegex.compile(it) }
    private val reject = p.rejectRegex?.let { SafeRegex.compile(it) }

    companion object {
        private val TWO_LEVEL = setOf("co", "com", "net", "org", "gov", "edu", "ac", "mil", "or", "ne", "go")
        private val PAGE_EXT = setOf("", "html", "htm", "xhtml", "php", "asp", "aspx", "jsp", "jspx", "cfm", "shtml", "do", "action", "phtml")

        /** Approximation of the registrable domain without a suffix list: handles "example.co.uk"-style names. */
        fun registrable(host: String): String {
            val parts = host.lowercase().trimEnd('.').split('.')
            if (parts.size <= 2 || parts.all { it.all { c -> c.isDigit() } }) return host.lowercase()
            val n = if (parts[parts.size - 1].length == 2 && parts[parts.size - 2] in TWO_LEVEL) 3 else 2
            return parts.takeLast(n).joinToString(".")
        }

        fun dirOf(path: String): String = if (path.endsWith("/")) path else path.substringBeforeLast('/', "") + "/"

        fun looksLikePage(url: String): Boolean = Urls.extension(url) in PAGE_EXT
    }

    /** Host / parent / directory / logout rules that apply to pages and files alike. Null = allowed. */
    fun whyOutOfScope(url: String): SkipReason? {
        val u = Urls.parse(url) ?: return SkipReason.SCHEME
        val scheme = u.scheme.lowercase()
        if (scheme != "http" && scheme != "https") return SkipReason.SCHEME
        val host = u.host?.lowercase() ?: return SkipReason.SCHEME
        if (p.excludedDomains.any { Urls.hostMatches(it, host) }) return SkipReason.HOST
        val hostOk = when (p.hostScope) {
            HostScope.SAME_HOST -> host in startHosts
            HostScope.MAIN_DOMAIN -> registrable(host) in startDomains
            HostScope.SPAN_HOSTS -> host in startHosts || p.allowedDomains.isEmpty() || p.allowedDomains.any { Urls.hostMatches(it, host) }
        }
        if (!hostOk) return SkipReason.HOST
        val path = u.rawPath?.ifEmpty { "/" } ?: "/"
        if (p.noParent && host in startHosts && startDirs.none { (h, d) -> h == host && path.startsWith(d) }) return SkipReason.PARENT
        if (p.excludeDirs.any { path.startsWith(norm(it)) }) return SkipReason.DIRECTORY
        if (p.includeDirs.isNotEmpty() && p.includeDirs.none { path.startsWith(norm(it)) }) return SkipReason.DIRECTORY
        if (logout.any { it.matches(url) }) return SkipReason.LOGOUT
        return null
    }

    private fun norm(dir: String): String = "/" + dir.trim().trim('/') + if (dir.trim().trim('/').isEmpty()) "" else "/"

    /** May this page be opened to look for more links? */
    fun whyNotExplore(url: String, depth: Int): SkipReason? {
        whyOutOfScope(url)?.let { return it }
        if (p.depth >= 0 && depth > p.depth) return SkipReason.DEPTH
        if (pageExclude.any { it.matches(url) }) return SkipReason.PAGE_FILTER
        if (pageInclude.isNotEmpty() && depth > 0 && pageInclude.none { it.matches(url) }) return SkipReason.PAGE_FILTER
        return null
    }

    /** Is this file wanted, by name? (Size is checked once known, see [whyNotBySize].) */
    fun whyNotCollect(url: String): SkipReason? {
        val ext = Urls.extension(url)
        if (ext in p.rejectExtensions) return SkipReason.TYPE
        if (p.acceptExtensions.isNotEmpty() && ext !in p.acceptExtensions) return SkipReason.TYPE
        if (reject != null && SafeRegex.contains(reject, url)) return SkipReason.REGEX
        if (accept != null && !SafeRegex.contains(accept, url)) return SkipReason.REGEX
        return null
    }

    fun whyNotBySize(size: Long?): SkipReason? {
        if (size == null) return null
        if (p.minBytes != null && size < p.minBytes) return SkipReason.SIZE
        if (p.maxBytes != null && size > p.maxBytes) return SkipReason.SIZE
        return null
    }
}
