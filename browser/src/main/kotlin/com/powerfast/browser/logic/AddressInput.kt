package com.powerfast.browser.logic

import java.net.URI
import java.net.URLEncoder

/** Search engines offered in Settings > Browser (B-0257). `%s` is replaced by the URL-encoded query. */
enum class SearchEngine(val id: String, val label: String, val template: String) {
    DUCKDUCKGO("duckduckgo", "DuckDuckGo", "https://duckduckgo.com/?q=%s"),
    GOOGLE("google", "Google", "https://www.google.com/search?q=%s"),
    BING("bing", "Bing", "https://www.bing.com/search?q=%s"),
    BRAVE("brave", "Brave Search", "https://search.brave.com/search?q=%s"),
    STARTPAGE("startpage", "Startpage", "https://www.startpage.com/do/search?query=%s"),
    ECOSIA("ecosia", "Ecosia", "https://www.ecosia.org/search?q=%s"),
    CUSTOM("custom", "Custom", "");

    companion object {
        fun byId(id: String?): SearchEngine = entries.firstOrNull { it.id == id } ?: GOOGLE

        fun fromPreferences(id: String?, legacy: Boolean): SearchEngine {
            // Previous builds saved the default alongside unrelated settings changes.
            return if (legacy && id == DUCKDUCKGO.id) GOOGLE else byId(id)
        }
    }
}

/** What the address bar should do with the typed text (ADM-0374, FR-103 criterion 1). */
sealed interface AddressResult {
    data class Load(val url: String) : AddressResult
    data class Search(val url: String, val query: String) : AddressResult
    /** A scheme for another app (mailto:, tel:, magnet:, market:); the UI asks before handing it over. */
    data class External(val uri: String) : AddressResult
    data class Rejected(val reason: Reason) : AddressResult
    enum class Reason { EMPTY, UNSAFE_SCHEME, BAD_SEARCH_TEMPLATE }
}

/**
 * Address-bar parsing. Pure Kotlin (JVM tests). Rules:
 * - http/https URLs load as typed; host-like input ("example.com/x", "localhost:8080", "10.0.0.2") gets a scheme
 *   (https for names, http for local addresses and IP literals);
 * - javascript:, file:, content:, data:, blob:, intent: and similar are refused (ADR-008: no file or content access;
 *   no script from the address bar);
 * - anything else is a search through the chosen engine.
 */
object AddressInput {
    private val UNSAFE = setOf("javascript", "vbscript", "file", "content", "data", "blob", "intent", "chrome", "android-app", "filesystem", "jar", "view-source")
    private val EXTERNAL = setOf("mailto", "tel", "sms", "magnet", "market", "geo")
    private val SCHEME = Regex("^([a-zA-Z][a-zA-Z0-9+.-]*):(.*)$", RegexOption.DOT_MATCHES_ALL)
    private val IPV4 = Regex("^(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)(\\.(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)){3}$")
    private val LABEL = Regex("^[\\p{L}\\p{N}_]([\\p{L}\\p{N}_-]*[\\p{L}\\p{N}_])?$")
    private val TLD = Regex("^(\\p{L}{2,63}|xn--[a-z0-9-]{1,59})$")

    fun parse(raw: String, engine: SearchEngine, customTemplate: String? = null): AddressResult {
        val text = raw.trim()
        if (text.isEmpty()) return AddressResult.Rejected(AddressResult.Reason.EMPTY)
        val hasSpace = text.any { it.isWhitespace() }

        val m = SCHEME.find(text)
        if (m != null && !hasSpace) {
            val scheme = m.groupValues[1].lowercase()
            val rest = m.groupValues[2]
            val looksLikePort = rest.takeWhile { it.isDigit() }.let { it.isNotEmpty() && (rest.length == it.length || rest[it.length] in "/?#") }
            if (!looksLikePort) {
                when {
                    scheme == "http" || scheme == "https" -> return if (validHttpUrl(text)) AddressResult.Load(text) else search(text, engine, customTemplate)
                    scheme == "about" -> return if (rest.equals("blank", ignoreCase = true)) AddressResult.Load("about:blank") else AddressResult.Rejected(AddressResult.Reason.UNSAFE_SCHEME)
                    scheme in UNSAFE -> return AddressResult.Rejected(AddressResult.Reason.UNSAFE_SCHEME)
                    scheme in EXTERNAL -> return AddressResult.External(text)
                }
                // Unknown "word:word" input is treated as a search below unless it is host-like.
            }
        }
        if (!hasSpace) {
            val host = hostPart(text)
            if (host != null) {
                val local = host == "localhost" || IPV4.matches(host) || host.startsWith("[")
                if (local || isDomainName(host)) {
                    val url = (if (local) "http://" else "https://") + text
                    if (validHttpUrl(url)) return AddressResult.Load(url)
                }
            }
        }
        return search(text, engine, customTemplate)
    }

    private fun search(query: String, engine: SearchEngine, customTemplate: String?): AddressResult {
        val template = if (engine == SearchEngine.CUSTOM) customTemplate.orEmpty() else engine.template
        if (!validTemplate(template)) return AddressResult.Rejected(AddressResult.Reason.BAD_SEARCH_TEMPLATE)
        val encoded = URLEncoder.encode(query, "UTF-8")
        return AddressResult.Search(template.replace("%s", encoded), query)
    }

    /** A custom search template must be an https (or http) URL with exactly one %s. */
    fun validTemplate(template: String): Boolean {
        if (template.split("%s").size != 2) return false
        return validHttpUrl(template.replace("%s", "q"))
    }

    fun validHttpUrl(url: String): Boolean {
        val strict = try {
            val u = URI(url)
            (u.scheme.equals("http", true) || u.scheme.equals("https", true)) && !u.host.isNullOrEmpty()
        } catch (e: Exception) {
            false
        }
        if (strict) return true
        // URI does not accept some hosts browsers accept (internationalised names); accept those when the
        // authority part is still well-formed.
        val m = Regex("^(?i)https?://([^/?#\\s]+)").find(url) ?: return false
        val host = hostPart(m.groupValues[1]) ?: return false
        return isDomainName(host) || host == "localhost" || IPV4.matches(host)
    }

    /** Host of host-like input ("example.com:8080/path" -> "example.com"); null when there is none. */
    fun hostPart(text: String): String? {
        var authority = text.substringBefore('/').substringBefore('?').substringBefore('#')
        if (authority.contains('@')) return null // userinfo in typed text is a phishing pattern; search instead
        if (authority.startsWith("[")) {
            val end = authority.indexOf(']')
            return if (end > 1) authority.substring(0, end + 1).lowercase() else null
        }
        val colon = authority.lastIndexOf(':')
        if (colon >= 0) {
            val port = authority.substring(colon + 1)
            if (port.isEmpty() || !port.all { it.isDigit() } || port.length > 5) return null
            authority = authority.substring(0, colon)
        }
        return authority.lowercase().trimEnd('.').ifEmpty { null }
    }

    fun isDomainName(host: String): Boolean {
        if (host.length > 253 || !host.contains('.')) return false
        val labels = host.split('.')
        if (labels.any { it.isEmpty() || it.length > 63 || !LABEL.matches(it) }) return false
        return TLD.matches(labels.last())
    }
}
