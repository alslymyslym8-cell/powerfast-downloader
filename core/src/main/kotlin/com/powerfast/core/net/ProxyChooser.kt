package com.powerfast.core.net

/** One entry of the proxy manager (A-0248). [spec] is a [ProxySpec] value and may carry credentials. */
data class NamedProxy(val name: String, val spec: String)

/**
 * Per-download proxy choice (A-0246) over the proxy manager (A-0248), fail closed (ADR-019): a task that
 * names a proxy that no longer exists is refused ([MissingProxyException]); it never silently goes direct or
 * through another proxy. `null`/blank = the default proxy setting; [DIRECT] = an explicit per-task direct choice.
 */
object ProxyChooser {
    const val DIRECT = "direct"

    class MissingProxyException(name: String) : IllegalArgumentException("proxy \"$name\" is not in the proxy list")

    fun specFor(taskChoice: String?, defaultSpec: String?, named: List<NamedProxy>): String? {
        val c = taskChoice?.trim().orEmpty()
        if (c.isEmpty()) return defaultSpec?.trim()?.takeIf { it.isNotEmpty() }
        if (c.equals(DIRECT, ignoreCase = true)) return null
        val p = named.firstOrNull { it.name.equals(c, ignoreCase = true) } ?: throw MissingProxyException(c)
        return p.spec
    }

    fun route(taskChoice: String?, defaultSpec: String?, named: List<NamedProxy>): ProxyRoute =
        ProxySpec.parse(specFor(taskChoice, defaultSpec, named))

    /**
     * Proxy list in the settings text form: one "name = spec" per line. Lines that cannot be read are reported
     * by number and never dropped silently; names are unique (case-insensitive) and not "direct".
     */
    fun parseList(text: String): Pair<List<NamedProxy>, List<Int>> {
        val out = ArrayList<NamedProxy>()
        val bad = ArrayList<Int>()
        text.lines().forEachIndexed { i, raw ->
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#")) return@forEachIndexed
            val eq = line.indexOf('=')
            val name = if (eq > 0) line.substring(0, eq).trim() else ""
            val spec = if (eq > 0) line.substring(eq + 1).trim() else ""
            val ok = name.isNotEmpty() && !name.equals(DIRECT, ignoreCase = true) && spec.isNotEmpty() &&
                out.none { it.name.equals(name, ignoreCase = true) } && runCatching { ProxySpec.parse(spec) }.isSuccess
            if (ok) out += NamedProxy(name, spec) else bad += i + 1
        }
        return out to bad
    }

    fun formatList(list: List<NamedProxy>): String = list.joinToString("\n") { "${it.name} = ${it.spec}" }
}
