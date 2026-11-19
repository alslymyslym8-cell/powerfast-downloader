package com.powerfast.browser.logic

/**
 * Hosts-list ad blocking, R1 (ADR-018 option A, FR-108 B-0223 hosts part). Pure Kotlin; JVM-tested.
 * Accepts the common list formats: "0.0.0.0 host", "127.0.0.1 host host2", "::1 host", plain "host",
 * and DNS-style "||host^". Comments (#, !) and loopback names are ignored.
 */
object HostsParser {
    private val SINK = setOf("0.0.0.0", "127.0.0.1", "::1", "::", "0", "255.255.255.255", "fe80::1%lo0", "ff00::0", "ff02::1", "ff02::2")
    private val IGNORED = setOf("localhost", "localhost.localdomain", "local", "broadcasthost", "ip6-localhost", "ip6-loopback", "ip6-localnet", "ip6-mcastprefix", "ip6-allnodes", "ip6-allrouters", "0.0.0.0")
    private val HOST = Regex("^[a-z0-9_]([a-z0-9_-]*[a-z0-9_])?(\\.[a-z0-9_]([a-z0-9_-]*[a-z0-9_])?)+$")
    private val IP = Regex("^[0-9.]+$|^[0-9a-f:%]+$")

    fun parseLine(line: String): List<String> {
        var s = line.substringBefore('#').trim()
        if (s.isEmpty() || s.startsWith("!") || s.startsWith("[")) return emptyList()
        if (s.startsWith("||")) {
            s = s.removePrefix("||").substringBefore('^').substringBefore('$')
            return listOfNotNull(normalize(s))
        }
        val tokens = s.split(Regex("\\s+"))
        val hosts = if (tokens.size >= 2 && (tokens[0] in SINK || IP.matches(tokens[0]))) tokens.drop(1) else if (tokens.size == 1) tokens else emptyList()
        return hosts.mapNotNull { normalize(it) }
    }

    fun normalize(raw: String): String? {
        val h = raw.trim().lowercase().trimEnd('.')
        if (h.isEmpty() || h in IGNORED || IP.matches(h) || h.length > 253 || !HOST.matches(h)) return null
        return h
    }

    fun parse(lines: Sequence<String>, into: MutableSet<String> = HashSet()): MutableSet<String> {
        for (line in lines) for (h in parseLine(line)) into.add(h)
        return into
    }
}

/**
 * Immutable matcher; build a new one when lists change and swap the reference (matching runs on WebView's
 * request threads, never on the UI thread; ADR-018 decision 4).
 * [matchSubdomains]: "ads.example" also blocks "x.ads.example" (the usual hosts-blocker behaviour for
 * browsers; a listed host never blocks its parent or siblings).
 */
class HostsMatcher(private val hosts: Set<String>, private val matchSubdomains: Boolean = true) {
    val size: Int get() = hosts.size

    fun isListed(host: String?): Boolean {
        if (host.isNullOrEmpty() || hosts.isEmpty()) return false
        var h = host.lowercase().trimEnd('.').removePrefix("[").removeSuffix("]")
        if (h in hosts) return true
        if (!matchSubdomains) return false
        while (true) {
            val dot = h.indexOf('.')
            if (dot < 0) return false
            h = h.substring(dot + 1)
            if (!h.contains('.')) return false // never match a bare TLD
            if (h in hosts) return true
        }
    }

    companion object {
        val EMPTY = HostsMatcher(emptySet())
    }
}

/** Per-request decision, including the per-site switch (FR-116 per-site disable is offered in R1b as a toggle). */
object AdBlockPolicy {
    fun shouldBlock(
        enabled: Boolean,
        siteEnabled: Boolean,
        isMainFrame: Boolean,
        requestHost: String?,
        pageHost: String?,
        matcher: HostsMatcher,
    ): Boolean {
        if (!enabled || !siteEnabled) return false
        if (isMainFrame) return false // a page the user opens is never replaced by a blank answer
        if (requestHost == null) return false
        if (pageHost != null && requestHost.equals(pageHost, ignoreCase = true)) return false
        return matcher.isListed(requestHost)
    }
}

/** "Ad blocker is outdated" (ADM-0396) and auto-update due checks (B-0224). */
object AdBlockSchedule {
    const val DAY_MS = 24L * 60 * 60 * 1000

    fun isOutdated(lastSuccessMillis: Long?, intervalDays: Int, nowMillis: Long): Boolean =
        lastSuccessMillis == null || nowMillis - lastSuccessMillis > intervalDays.coerceAtLeast(1) * DAY_MS

    fun isDue(lastSuccessMillis: Long?, lastAttemptMillis: Long?, intervalDays: Int, nowMillis: Long, retryAfterMillis: Long = 6 * 60 * 60 * 1000L): Boolean {
        if (!isOutdated(lastSuccessMillis, intervalDays, nowMillis)) return false
        // After a failed attempt wait a few hours before trying again (a failed update keeps the old list).
        return lastAttemptMillis == null || nowMillis - lastAttemptMillis > retryAfterMillis
    }

    fun ageDays(lastSuccessMillis: Long?, nowMillis: Long): Int? =
        lastSuccessMillis?.let { ((nowMillis - it) / DAY_MS).toInt().coerceAtLeast(0) }
}
