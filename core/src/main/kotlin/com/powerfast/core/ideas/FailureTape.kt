package com.powerfast.core.ideas

import com.powerfast.core.unique.Assistant
import com.powerfast.core.unique.SitePlugin
import java.io.IOException

/**
 * Idea 19: a recording of a download that failed, so that a repair can be tried again and again without the site.
 * Before anything is kept or shown to an assistant, all that could belong to the user is replaced by marks. What the
 * marks stand for stays in memory only, and is needed once, for the final try on the real site.
 */
class FailureTape private constructor(val url: String, val problem: String, val page: String, private val real: Map<String, String>) {
    val marks: Int get() = real.size

    /** Tries [steps] on the recording. Gives the real address they lead to, or says what is wrong. */
    fun play(steps: List<String>): Result<String> {
        val recipe = recipe(steps) ?: return Result.failure(IOException("these are not steps of a recipe"))
        return try {
            val f = recipe.resolve(url) { u -> if (same(u, url)) page else throw IOException("the recording has only the first page") }
            if (same(f.url, url)) Result.failure(IOException("the steps lead back to the same page"))
            // An address that is nowhere on the page was made up.
            else if (!onPage(f.url)) Result.failure(IOException("this address is not on the page"))
            else Result.success(unmask(f.url))
        } catch (e: IOException) { Result.failure(e) }
    }

    private fun onPage(u: String): Boolean {
        val path = u.substringBefore('?').substringAfterLast('/')
        return path.length >= 3 && (page.contains(path) || page.contains(java.net.URLDecoder.decode(path, "UTF-8")))
    }

    fun recipe(steps: List<String>): SitePlugin? {
        val host = runCatching { java.net.URI(url).host }.getOrNull() ?: return null
        val ok = SitePlugin.parseSteps(com.powerfast.core.util.Json.stringify(mapOf("steps" to steps))) ?: return null
        return SitePlugin(host, "^https?://" + Regex.escape(host) + "/", ok, SitePlugin.Check(url))
    }

    /** The recipe to keep: for the real address, tested against it every time. */
    fun final(steps: List<String>, name: String?, size: Long?): SitePlugin? = recipe(steps)?.let { it.copy(test = SitePlugin.Check(unmask(url), name, size)) }

    private fun unmask(s: String) = MARK.replace(s) { real[it.value] ?: it.value }
    private fun same(a: String, b: String) = a.substringBefore('#').trimEnd('/') == b.substringBefore('#').trimEnd('/')

    fun question(before: List<Pair<List<String>, String>>): List<Assistant.Message> {
        val base = SitePlugin(runCatching { java.net.URI(url).host }.getOrNull().orEmpty(), ".", listOf("get {url}"), SitePlugin.Check(url)).repairQuestion(problem, page)
        return base + before.takeLast(3).flatMap { (s, why) -> listOf(Assistant.Message("assistant", com.powerfast.core.util.Json.stringify(mapOf("steps" to s))), Assistant.Message("user", "Tried on the recording: $why. Answer with other steps.")) }
    }

    /** Asks up to [tries] times; every answer is tried on the recording first. Null = no repair found. */
    fun repair(tries: Int, ask: (List<Assistant.Message>) -> String): Pair<List<String>, String>? {
        val before = ArrayList<Pair<List<String>, String>>()
        repeat(tries) {
            val steps = SitePlugin.parseSteps(ask(question(before)))
            if (steps == null) before += emptyList<String>() to "this was not the asked form"
            else play(steps).fold({ return steps to it }, { before += steps to it.message.orEmpty() })
        }
        return null
    }

    companion object {
        private val MARK = Regex("PFMARK\\d{1,5}X")
        private val SCRIPT = Regex("<(style|svg|noscript)\\b[^>]*>.*?</\\1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        private val PRIVATE = listOf(
            Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"),
            Regex("eyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{5,}\\.?[A-Za-z0-9_-]*"),
            Regex("(?<=[?&;](?:token|sig|signature|key|auth|session|sid|user|uid|email|hash|access_token|policy|expires)=)[^&\"'<>\\s]+", RegexOption.IGNORE_CASE),
            Regex("(?<=\\bvalue=[\"'])[^\"']{12,}(?=[\"'])"),
            Regex("(?<![A-Za-z0-9])(?=[A-Za-z0-9_-]*\\d)(?=[A-Za-z0-9_-]*[A-Za-z])[A-Za-z0-9_-]{24,}(?![A-Za-z0-9])"),
            Regex("(?<!\\d)\\+?\\d{9,15}(?!\\d)"),
        )

        fun record(url: String, problem: String, html: String): FailureTape {
            val real = LinkedHashMap<String, String>(); val marks = HashMap<String, String>()
            // The same secret gets the same mark everywhere, so links still fit together.
            fun mask(s: String): String {
                var t = s
                for (r in PRIVATE) t = r.replace(t) { m -> if (MARK.containsMatchIn(m.value)) m.value else marks.getOrPut(m.value) { "PFMARK${marks.size}X".also { k -> real[k] = m.value } } }
                return t
            }
            val u = mask(url)
            return FailureTape(u, com.powerfast.core.util.Redactor.redact(mask(problem)), mask(SCRIPT.replace(html, "").take(600_000)), real)
        }
    }
}
