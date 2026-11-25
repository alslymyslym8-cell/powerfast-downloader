package com.powerfast.links

import com.powerfast.r3.common.Html
import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpRequest
import com.powerfast.r3.common.Json
import com.powerfast.r3.common.SafeRegex
import com.powerfast.r3.common.bool
import com.powerfast.r3.common.int
import com.powerfast.r3.common.str

/**
 * LinkCrawler rules in JDownloader's JSON shape (B-0141, five types). REWRITE, DIRECTHTTP, FOLLOWREDIRECT and
 * DEEPDECRYPT are applied. SUBMITFORM is parsed but never run: submitting a site's form for the user is a
 * state-changing action the app does not take on its own. Rules never carry or run script.
 */
data class CrawlerRule(
    val type: Type,
    val name: String,
    val pattern: Regex,
    val enabled: Boolean = true,
    val rewriteReplaceWith: String? = null,
    val deepPattern: Regex? = null,
    val packageNamePattern: Regex? = null,
    val maxDecryptDepth: Int = 1,
) {
    enum class Type { DEEPDECRYPT, REWRITE, DIRECTHTTP, FOLLOWREDIRECT, SUBMITFORM }
}

object CrawlerRules {
    data class Parsed(val rules: List<CrawlerRule>, val errors: List<String>)

    fun parse(json: String): Parsed {
        val rules = ArrayList<CrawlerRule>()
        val errors = ArrayList<String>()
        val list = try { Json.parse(json) as? List<*> ?: listOf(Json.parse(json)) } catch (e: Json.ParseException) { return Parsed(emptyList(), listOf("not valid JSON")) }
        for ((i, raw) in list.withIndex()) {
            @Suppress("UNCHECKED_CAST")
            val m = raw as? Map<String, Any?> ?: run { errors += "rule ${i + 1}: not an object"; null } ?: continue
            val type = try { CrawlerRule.Type.valueOf((m.str("rule") ?: "").uppercase()) } catch (_: Exception) { errors += "rule ${i + 1}: unknown type"; continue }
            val pattern = SafeRegex.compile(m.str("pattern") ?: "", ignoreCase = false) ?: run { errors += "rule ${i + 1}: bad pattern"; null } ?: continue
            if (type == CrawlerRule.Type.REWRITE && m.str("rewriteReplaceWith") == null) { errors += "rule ${i + 1}: rewriteReplaceWith missing"; continue }
            rules += CrawlerRule(type, m.str("name") ?: "rule ${i + 1}", pattern, m.bool("enabled") ?: true, m.str("rewriteReplaceWith"),
                m.str("deepPattern")?.let { SafeRegex.compile(it, ignoreCase = false) }, m.str("packageNamePattern")?.let { SafeRegex.compile(it, ignoreCase = false) }, (m.int("maxDecryptDepth") ?: 1).coerceIn(0, 3))
        }
        return Parsed(rules, errors)
    }

    data class Outcome(val links: List<String>, val direct: Boolean = false, val packageName: String? = null, val ruleName: String? = null, val note: String? = null)

    /** Applies the first enabled rule whose pattern matches the whole URL. Without a match the URL is returned unchanged. */
    fun apply(url: String, rules: List<CrawlerRule>, http: HttpClient? = null, maxPageBytes: Int = 2 shl 20): Outcome {
        val rule = rules.firstOrNull { it.enabled && it.pattern.matches(url) } ?: return Outcome(listOf(url))
        return when (rule.type) {
            CrawlerRule.Type.REWRITE -> Outcome(listOf(rule.pattern.replace(url, rule.rewriteReplaceWith!!)), ruleName = rule.name)
            CrawlerRule.Type.DIRECTHTTP -> Outcome(listOf(url), direct = true, ruleName = rule.name)
            CrawlerRule.Type.SUBMITFORM -> Outcome(listOf(url), ruleName = rule.name, note = "form rules are not run automatically")
            CrawlerRule.Type.FOLLOWREDIRECT -> {
                val client = http ?: return Outcome(listOf(url), ruleName = rule.name, note = "no network")
                try { client.execute(HttpRequest(url, "HEAD")).use { Outcome(listOf(it.finalUrl), ruleName = rule.name) } } catch (_: java.io.IOException) { Outcome(listOf(url), ruleName = rule.name, note = "redirect not followed") }
            }
            CrawlerRule.Type.DEEPDECRYPT -> {
                val client = http ?: return Outcome(emptyList(), ruleName = rule.name, note = "no network")
                try {
                    client.execute(HttpRequest(url)).use { r ->
                        if (r.code !in 200..299) return Outcome(emptyList(), ruleName = rule.name, note = "HTTP ${r.code}")
                        val page = r.text(maxPageBytes)
                        val found = if (rule.deepPattern != null) {
                            rule.deepPattern.findAll(page).map { m -> (if (m.groupValues.size > 1) m.groupValues[1] else m.value) }.mapNotNull { Html.resolve(r.finalUrl, Html.decodeEntities(it)) }.distinct().take(5000).toList()
                        } else Html.links(page, r.finalUrl).filter { it.kind == "a" || it.kind == "media" }.map { it.url }
                        val pkg = rule.packageNamePattern?.find(page)?.let { m -> Html.text(if (m.groupValues.size > 1) m.groupValues[1] else m.value) } ?: Html.title(page)
                        Outcome(found, packageName = pkg, ruleName = rule.name)
                    }
                } catch (_: java.io.IOException) { Outcome(emptyList(), ruleName = rule.name, note = "page not read") }
            }
        }
    }
}

/**
 * API call recipe (R-0036): an address that answers with JSON holding the real download URL, e.g. a release
 * API. GET only, the user's own headers; the value is read by a dotted path such as `assets.0.browser_download_url`.
 */
data class ApiRecipe(val requestUrl: String, val jsonPath: String, val headers: Map<String, String> = emptyMap(), val fileNamePath: String? = null) {
    data class Resolved(val url: String, val fileName: String?)

    fun resolve(http: HttpClient, maxBytes: Int = 1 shl 20): Resolved? = http.execute(HttpRequest(requestUrl, "GET", headers + ("Accept" to "application/json"))).use { r ->
        if (r.code !in 200..299) return null
        val root = try { Json.parse(r.text(maxBytes)) } catch (_: Json.ParseException) { return null }
        val url = (walk(root, jsonPath) as? String)?.let { Html.resolve(r.finalUrl, it) } ?: return null
        if (!ForeignLists.acceptable(url)) return null
        Resolved(url, fileNamePath?.let { walk(root, it) as? String })
    }

    companion object {
        fun walk(root: Any?, path: String): Any? {
            var cur = root
            for (key in path.split('.').filter { it.isNotEmpty() }) {
                cur = when (cur) {
                    is Map<*, *> -> cur[key]
                    is List<*> -> key.toIntOrNull()?.let { i -> cur.let { l -> (l as List<*>).getOrNull(if (i < 0) l.size + i else i) } }
                    else -> return null
                }
            }
            return cur
        }
    }
}
