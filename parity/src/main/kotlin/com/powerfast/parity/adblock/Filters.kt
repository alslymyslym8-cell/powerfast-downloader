package com.powerfast.parity.adblock

import com.powerfast.parity.capture.Hosts

/**
 * R2 ad-block filter engine (ADR-018, FR-116; B-0225, B-0226, B-0228, B-0229, TDM-0220): Adblock-Plus style
 * network filters ("||ads.example.com^", "/banner/" with wildcards, "@@" exceptions, options $third-party, $domain=,
 * $script, $image…) and element-hiding filters ("example.com##.ad"). Written from the public filter syntax;
 * no filter-list code or data is bundled. Unsupported filters are counted and skipped, never guessed.
 */
enum class ResourceType { DOCUMENT, SUBDOCUMENT, SCRIPT, IMAGE, STYLESHEET, MEDIA, FONT, XHR, WEBSOCKET, OTHER }

data class Request(val url: String, val pageHost: String?, val type: ResourceType = ResourceType.OTHER) {
    val host: String? = Hosts.of(url)
    val thirdParty: Boolean get() = pageHost != null && host != null && site(host) != site(pageHost)
    companion object {
        /** Registrable-domain approximation (last two labels, three for common second-level suffixes). */
        fun site(host: String): String {
            val p = host.lowercase().split('.'); if (p.size <= 2) return host.lowercase()
            val second = setOf("co", "com", "org", "net", "gov", "edu", "ac")
            return if (p[p.size - 2] in second && p.last().length == 2) p.takeLast(3).joinToString(".") else p.takeLast(2).joinToString(".")
        }
    }
}

class NetworkFilter(val raw: String, val exception: Boolean, private val regex: Regex, val hostAnchor: String?,
                    val types: Set<ResourceType>?, val notTypes: Set<ResourceType>, val thirdParty: Boolean?,
                    val domains: Set<String>, val notDomains: Set<String>, val important: Boolean) {
    fun matches(r: Request): Boolean {
        if (thirdParty != null && r.thirdParty != thirdParty) return false
        if (types != null && r.type !in types) return false
        if (r.type in notTypes) return false
        if (types == null && r.type == ResourceType.DOCUMENT && !exception) return false   // a plain filter never blocks the page itself
        val page = r.pageHost
        if (domains.isNotEmpty() && (page == null || domains.none { page == it || page.endsWith(".$it") })) return false
        if (page != null && notDomains.any { page == it || page.endsWith(".$it") }) return false
        if (hostAnchor != null) { val h = r.host ?: return false; if (h != hostAnchor && !h.endsWith(".$hostAnchor")) return false }
        return regex.containsMatchIn(r.url)
    }
}

data class CosmeticFilter(val selector: String, val domains: Set<String>, val notDomains: Set<String>, val exception: Boolean)

object FilterParser {
    private val typeNames = mapOf("script" to ResourceType.SCRIPT, "image" to ResourceType.IMAGE, "stylesheet" to ResourceType.STYLESHEET, "css" to ResourceType.STYLESHEET,
        "media" to ResourceType.MEDIA, "font" to ResourceType.FONT, "xmlhttprequest" to ResourceType.XHR, "xhr" to ResourceType.XHR, "websocket" to ResourceType.WEBSOCKET,
        "subdocument" to ResourceType.SUBDOCUMENT, "frame" to ResourceType.SUBDOCUMENT, "document" to ResourceType.DOCUMENT, "doc" to ResourceType.DOCUMENT, "other" to ResourceType.OTHER)
    private val unsupportedOptions = setOf("redirect", "redirect-rule", "csp", "removeparam", "rewrite", "replace", "header", "denyallow", "popup", "generichide", "elemhide", "genericblock", "badfilter", "cname", "inline-script", "ping")

    sealed interface Parsed { data class Net(val f: NetworkFilter) : Parsed; data class Cosmetic(val f: CosmeticFilter) : Parsed; data object Comment : Parsed; data class Unsupported(val why: String) : Parsed }

    fun parse(line0: String): Parsed {
        val line = line0.trim()
        if (line.isEmpty() || line.startsWith("!") || line.startsWith("[") || line.startsWith("# ") || line == "#") return Parsed.Comment
        if (line.length > 2000) return Parsed.Unsupported("too long")
        // element hiding: domains##selector, #@# = exception; scriptlets and procedural filters are not supported
        Regex("""^([^#\s]*)(##|#@#|#\?#|#\$#|#%#)(.+)$""").find(line)?.let { m ->
            val (doms, sep, sel) = m.destructured
            if (sep != "##" && sep != "#@#") return Parsed.Unsupported("procedural cosmetic")
            if (sel.startsWith("+js") || sel.contains(":has-text(") || sel.contains(":xpath(") || sel.contains(":matches-") || sel.contains(":upward(") || sel.contains(":remove(") || sel.contains(":style(") || sel.contains("{")) return Parsed.Unsupported("procedural cosmetic")
            if (sel.contains('<') || sel.contains("</")) return Parsed.Unsupported("bad selector")
            val (inc, exc) = doms.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.partition { !it.startsWith("~") }
            return Parsed.Cosmetic(CosmeticFilter(sel.trim(), inc.toSet(), exc.map { it.drop(1) }.toSet(), sep == "#@#"))
        }
        var s = line
        val exception = s.startsWith("@@"); if (exception) s = s.drop(2)
        var types: MutableSet<ResourceType>? = null; val notTypes = HashSet<ResourceType>(); var third: Boolean? = null
        val domains = HashSet<String>(); val notDomains = HashSet<String>(); var important = false; var matchCase = false
        val dollar = s.lastIndexOf('$')
        if (dollar >= 0 && !(s.startsWith("/") && s.endsWith("/") && s.length > 1) && dollar < s.length - 1 && !s.substring(dollar + 1).contains('/')) {
            for (opt0 in s.substring(dollar + 1).split(',')) {
                val opt = opt0.trim().lowercase(); val neg = opt.startsWith("~"); val name = opt.removePrefix("~").substringBefore('=')
                when {
                    name == "third-party" || name == "3p" -> third = !neg
                    name == "first-party" || name == "1p" -> third = neg
                    name == "domain" || name == "from" -> for (d in opt.substringAfter('=', "").split('|')) { if (d.startsWith("~")) notDomains += d.drop(1) else if (d.isNotEmpty()) domains += d }
                    name == "important" -> important = true
                    name == "match-case" -> matchCase = true
                    name == "all" -> {}
                    name in typeNames -> if (neg) notTypes += typeNames.getValue(name) else { if (types == null) types = HashSet(); types!! += typeNames.getValue(name) }
                    name in unsupportedOptions -> return Parsed.Unsupported("option $name")
                    else -> return Parsed.Unsupported("option $name")
                }
            }
            s = s.substring(0, dollar)
        }
        if (s.isEmpty() || s == "*" || s == "||" || s == "|") return if (domains.isNotEmpty() || types != null) net(line, exception, Regex(".*"), null, types, notTypes, third, domains, notDomains, important) else Parsed.Unsupported("matches everything")
        if (s.length > 1 && s.startsWith("/") && s.endsWith("/")) {
            val body = s.substring(1, s.length - 1)
            if (body.length > 300 || body.contains("(?")) return Parsed.Unsupported("regex filter")
            val rx = runCatching { Regex(body, if (matchCase) emptySet() else setOf(RegexOption.IGNORE_CASE)) }.getOrNull() ?: return Parsed.Unsupported("bad regex")
            return net(line, exception, rx, null, types, notTypes, third, domains, notDomains, important)
        }
        var hostAnchor: String? = null
        val sb = StringBuilder()
        var body = s
        if (body.startsWith("||")) {
            body = body.drop(2)
            val h = body.takeWhile { it != '/' && it != '^' && it != '*' && it != '?' && it != ':' && it != '|' }.lowercase()
            if (h.isNotEmpty() && h.contains('.') && body.length >= h.length) hostAnchor = h.trimEnd('.')
            sb.append("^[a-z][a-z0-9+.-]*://([^/?#]*\\.)?")
        } else if (body.startsWith("|")) { body = body.drop(1); sb.append("^") }
        val endAnchor = body.endsWith("|"); if (endAnchor) body = body.dropLast(1)
        if (body.isEmpty()) return Parsed.Unsupported("empty pattern")
        for (c in body) when (c) {
            '*' -> sb.append(".*")
            '^' -> sb.append("(?:[^A-Za-z0-9_.%-]|$)")
            else -> sb.append(Regex.escape(c.toString()))
        }
        if (endAnchor) sb.append("$")
        val rx = runCatching { Regex(sb.toString(), if (matchCase) emptySet() else setOf(RegexOption.IGNORE_CASE)) }.getOrNull() ?: return Parsed.Unsupported("bad pattern")
        return net(line, exception, rx, hostAnchor, types, notTypes, third, domains, notDomains, important)
    }

    private fun net(raw: String, ex: Boolean, rx: Regex, host: String?, types: Set<ResourceType>?, notTypes: Set<ResourceType>, third: Boolean?, d: Set<String>, nd: Set<String>, imp: Boolean) =
        Parsed.Net(NetworkFilter(raw, ex, rx, host, types, notTypes, third, d, nd, imp))
}

class FilterEngine private constructor(
    private val byHost: Map<String, List<NetworkFilter>>, private val generic: List<NetworkFilter>, private val exceptions: List<NetworkFilter>,
    private val cosmetics: List<CosmeticFilter>, val networkCount: Int, val cosmeticCount: Int, val unsupportedCount: Int, private val disabledSites: Set<String>,
) {
    data class Verdict(val block: Boolean, val filter: String?, val exceptionFilter: String?)

    fun isSiteDisabled(pageHost: String?): Boolean = pageHost != null && disabledSites.any { pageHost == it || pageHost.endsWith(".$it") }

    fun check(r: Request): Verdict {
        if (isSiteDisabled(r.pageHost)) return Verdict(false, null, null)
        var hit: NetworkFilter? = null
        val h = r.host
        if (h != null) {
            var cur: String = h
            while (hit == null) { hit = byHost[cur]?.firstOrNull { it.matches(r) }; val i = cur.indexOf('.'); if (i < 0) break; cur = cur.substring(i + 1) }
        }
        if (hit == null) hit = generic.firstOrNull { it.matches(r) }
        if (hit == null) return Verdict(false, null, null)
        if (hit.important) return Verdict(true, hit.raw, null)
        val ex = exceptions.firstOrNull { it.matches(r) }
        return Verdict(ex == null, hit.raw, ex?.raw)
    }

    fun shouldBlock(url: String, pageHost: String?, type: ResourceType = ResourceType.OTHER): Boolean = check(Request(url, pageHost, type)).block

    /** CSS selectors to hide on a page; exception filters (#@#) remove a selector for their domains. */
    fun selectorsFor(pageHost: String): List<String> {
        if (isSiteDisabled(pageHost)) return emptyList()
        fun on(d: Set<String>) = d.any { pageHost == it || pageHost.endsWith(".$it") }
        val removed = cosmetics.filter { it.exception && (it.domains.isEmpty() || on(it.domains)) }.map { it.selector }.toSet()
        return cosmetics.asSequence().filter { !it.exception && (it.domains.isEmpty() || on(it.domains)) && !on(it.notDomains) && it.selector !in removed }.map { it.selector }.distinct().toList()
    }

    /** One <style> body that hides the selectors (injected by the browser at document start). */
    fun hidingCss(pageHost: String, maxSelectors: Int = 4000): String =
        selectorsFor(pageHost).take(maxSelectors).chunked(50).joinToString("\n") { it.joinToString(",") + "{display:none!important}" }

    companion object {
        fun build(lists: List<String>, userFilters: List<String> = emptyList(), disabledSites: Set<String> = emptySet()): FilterEngine {
            val byHost = HashMap<String, MutableList<NetworkFilter>>(); val generic = ArrayList<NetworkFilter>(); val ex = ArrayList<NetworkFilter>(); val cos = ArrayList<CosmeticFilter>()
            var unsupported = 0; var net = 0
            for (line in lists.asSequence().flatMap { it.lineSequence() } + userFilters.asSequence()) when (val p = FilterParser.parse(line)) {
                is FilterParser.Parsed.Net -> { net++; if (p.f.exception) ex += p.f else if (p.f.hostAnchor != null) byHost.getOrPut(p.f.hostAnchor) { ArrayList() } += p.f else generic += p.f }
                is FilterParser.Parsed.Cosmetic -> cos += p.f
                is FilterParser.Parsed.Unsupported -> unsupported++
                FilterParser.Parsed.Comment -> {}
            }
            return FilterEngine(byHost, generic, ex, cos, net, cos.size, unsupported, disabledSites.map { it.lowercase() }.toSet())
        }
    }
}

/** Filter-list subscriptions and user filters (B-0225, B-0228, TDM-0220, B-0229). */
object FilterTools {
    data class Subscription(val title: String, val url: String)

    /** "abp:subscribe?location=…&title=…" and https://subscribe.adblockplus.org/?location=… links. https lists only. */
    fun subscribeLink(link: String): Subscription? {
        val l = link.trim()
        if (!l.startsWith("abp:subscribe", true) && !l.startsWith("https://subscribe.adblockplus.org", true) && !l.startsWith("ubo://subscribe", true)) return null
        val q = com.powerfast.parity.capture.Query.parse(l)
        val loc = q["location"]?.takeIf { it.startsWith("https://") && Hosts.of(it) != null } ?: return null
        return Subscription((q["title"] ?: Hosts.of(loc) ?: loc).take(80), loc)
    }

    enum class BlockKind { DOMAIN, LINK, IMAGE }

    /** The filter written when the user blocks something from the page (TDM-0220). */
    fun blockFilter(kind: BlockKind, url: String, pageHost: String?): String? {
        val host = Hosts.of(url) ?: return null
        return when (kind) {
            BlockKind.DOMAIN -> "||$host^"
            BlockKind.LINK -> "|" + url.substringBefore('#').substringBefore('?') + "|"
            BlockKind.IMAGE -> "|" + url.substringBefore('#') + "|\$image" + (pageHost?.let { ",domain=$it" } ?: "")
        }
    }

    /** Element-hiding filter from the element picker (B-0229): prefers #id, then tag.class. Returns null for unsafe input. */
    fun hideFilter(pageHost: String, tag: String, id: String?, classes: List<String>): String? {
        val ident = Regex("^[A-Za-z_][A-Za-z0-9_-]{0,80}$")
        val t = tag.lowercase().takeIf { it.matches(Regex("^[a-z][a-z0-9-]{0,20}$")) } ?: return null
        if (t == "html" || t == "body") return null
        val sel = when {
            id != null && ident.matches(id) -> "#$id"
            classes.any { ident.matches(it) } -> t + classes.filter { ident.matches(it) }.take(3).joinToString("") { ".$it" }
            else -> return null
        }
        return "$pageHost##$sel"
    }

    /** Checks one typed filter (the filter creation dialog, B-0228): null = fine, else the reason. */
    fun validate(line: String): String? = when (val p = FilterParser.parse(line)) {
        is FilterParser.Parsed.Unsupported -> p.why
        FilterParser.Parsed.Comment -> if (line.isBlank()) "empty" else null
        else -> null
    }
}
