package com.powerfast.grabber

/** robots.txt (RFC 9309): groups by user-agent, Allow / Disallow with `*` and `$`, longest match wins, Crawl-delay. */
class Robots private constructor(private val rules: List<Rule>, val crawlDelayMillis: Long?, val sitemaps: List<String>) {
    private class Rule(val allow: Boolean, val pattern: String, val regex: Regex)

    fun allows(pathAndQuery: String): Boolean {
        val p = pathAndQuery.ifEmpty { "/" }
        var best: Rule? = null
        for (r in rules) {
            if (r.regex.containsMatchIn(p)) {
                if (best == null || r.pattern.length > best.pattern.length || (r.pattern.length == best.pattern.length && r.allow)) best = r
            }
        }
        return best?.allow ?: true
    }

    companion object {
        val ALLOW_ALL = Robots(emptyList(), null, emptyList())
        const val MAX_BYTES = 500 * 1024

        private fun compile(pattern: String): Regex {
            val sb = StringBuilder("^")
            val anchored = pattern.endsWith("$")
            val body = if (anchored) pattern.dropLast(1) else pattern
            for (c in body) if (c == '*') sb.append(".*") else sb.append(Regex.escape(c.toString()))
            if (anchored) sb.append('$')
            return Regex(sb.toString())
        }

        /** [agent] is the product token of our user agent; the `*` group applies when no group names it. */
        fun parse(text: String, agent: String = "PowerFast"): Robots {
            class Group(val agents: MutableList<String> = ArrayList(), val rules: MutableList<Rule> = ArrayList(), var delay: Long? = null)
            val groups = ArrayList<Group>()
            val sitemaps = ArrayList<String>()
            var cur: Group? = null
            var lastWasAgent = false
            for (raw in text.take(MAX_BYTES).lineSequence()) {
                val line = raw.substringBefore('#').trim()
                if (line.isEmpty() || !line.contains(':')) continue
                val key = line.substringBefore(':').trim().lowercase()
                val value = line.substringAfter(':').trim()
                when (key) {
                    "user-agent" -> {
                        if (!lastWasAgent || cur == null) { cur = Group(); groups += cur }
                        cur.agents += value.lowercase(); lastWasAgent = true
                    }
                    "allow", "disallow" -> {
                        lastWasAgent = false
                        if (value.isNotEmpty() && value.length <= 2000) cur?.rules?.add(Rule(key == "allow", value, compile(value)))
                    }
                    "crawl-delay" -> { lastWasAgent = false; value.toDoubleOrNull()?.let { cur?.delay = (it * 1000).toLong().coerceIn(0, 120_000) } }
                    "sitemap" -> sitemaps += value
                    else -> lastWasAgent = false
                }
            }
            val a = agent.lowercase()
            val mine = groups.filter { g -> g.agents.any { it != "*" && a.contains(it) } }.ifEmpty { groups.filter { "*" in it.agents } }
            return Robots(mine.flatMap { it.rules }, mine.mapNotNull { it.delay }.maxOrNull(), sitemaps)
        }
    }
}
