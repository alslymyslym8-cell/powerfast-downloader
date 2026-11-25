package com.powerfast.core.r2.auth

import java.net.URI
import java.net.URLDecoder

/**
 * A-0277 load / save cookie files (Netscape "cookies.txt", as written by curl, wget and browser exporters).
 * Cookie values are secrets: they are never logged, and [toString] of a cookie hides the value.
 */
object CookieFile {
    data class Cookie(
        val domain: String,
        val includeSubdomains: Boolean,
        val path: String,
        val secure: Boolean,
        /** Seconds since the epoch; 0 = session cookie. */
        val expiresAtSeconds: Long,
        val name: String,
        val value: String,
        val httpOnly: Boolean = false,
    ) {
        override fun toString(): String = "Cookie($name for $domain$path)"
    }

    data class Parsed(val cookies: List<Cookie>, val badLines: Int)

    fun parse(text: String): Parsed {
        val out = ArrayList<Cookie>()
        var bad = 0
        for (raw in text.lineSequence()) {
            var line = raw.trimEnd('\r')
            if (line.isBlank()) continue
            var httpOnly = false
            if (line.startsWith("#HttpOnly_")) {
                httpOnly = true
                line = line.removePrefix("#HttpOnly_")
            } else if (line.startsWith("#")) {
                continue
            }
            val f = line.split('\t')
            if (f.size < 6) {
                bad++
                continue
            }
            val exp = f[4].trim().toLongOrNull()
            if (exp == null || f[0].isBlank() || f[5].isEmpty()) {
                bad++
                continue
            }
            out += Cookie(f[0].trim().lowercase(), f[1].trim().equals("TRUE", true), f[2].ifEmpty { "/" }, f[3].trim().equals("TRUE", true), exp, f[5], f.getOrElse(6) { "" }, httpOnly)
        }
        return Parsed(out, bad)
    }

    fun write(cookies: List<Cookie>): String = buildString {
        append("# Netscape HTTP Cookie File\n")
        for (c in cookies) {
            if (c.name.any { it == '\t' || it == '\n' || it == '\r' } || c.value.any { it == '\t' || it == '\n' || it == '\r' }) continue
            if (c.httpOnly) append("#HttpOnly_")
            append(c.domain).append('\t').append(if (c.includeSubdomains) "TRUE" else "FALSE").append('\t').append(c.path).append('\t')
            append(if (c.secure) "TRUE" else "FALSE").append('\t').append(c.expiresAtSeconds).append('\t').append(c.name).append('\t').append(c.value).append('\n')
        }
    }

    /** RFC 6265 matching: domain, path, secure flag and expiry. */
    fun matching(cookies: List<Cookie>, url: String, nowSeconds: Long): List<Cookie> {
        val u = try {
            URI(url.trim())
        } catch (_: Exception) {
            return emptyList()
        }
        val host = u.host?.lowercase() ?: return emptyList()
        val https = u.scheme.equals("https", true)
        val path = u.rawPath?.ifEmpty { "/" } ?: "/"
        return cookies.filter { c ->
            val d = c.domain.trimStart('.')
            val domainOk = host == d || ((c.includeSubdomains || c.domain.startsWith(".")) && host.endsWith(".$d"))
            val cp = c.path.ifEmpty { "/" }
            val pathOk = path == cp || (path.startsWith(cp) && (cp.endsWith("/") || path.getOrNull(cp.length) == '/'))
            domainOk && pathOk && (!c.secure || https) && (c.expiresAtSeconds == 0L || c.expiresAtSeconds > nowSeconds)
        }.sortedWith(compareByDescending<Cookie> { it.path.length }.thenBy { it.name })
    }

    /** The Cookie header for [url]; null when no cookie matches. */
    fun header(cookies: List<Cookie>, url: String, nowSeconds: Long): String? =
        matching(cookies, url, nowSeconds).takeIf { it.isNotEmpty() }?.joinToString("; ") { "${it.name}=${it.value}" }
}

/** A-0288 netrc credentials file (`machine … login … password …`, `default`, quoted values, `macdef` skipped). */
object Netrc {
    data class Entry(val machine: String?, val login: String?, val password: String?) {
        override fun toString(): String = "Entry(machine=$machine, login=$login, password=${if (password == null) "none" else "***"})"
    }

    fun parse(text: String): List<Entry> {
        val tokens = tokenize(text)
        val out = ArrayList<Entry>()
        var machine: String? = null
        var login: String? = null
        var password: String? = null
        var open = false
        fun flush() {
            if (open) out += Entry(machine, login, password)
            machine = null; login = null; password = null; open = false
        }
        var i = 0
        while (i < tokens.size) {
            when (tokens[i]) {
                "machine" -> {
                    flush(); open = true
                    machine = tokens.getOrNull(i + 1)?.lowercase(); i += 2
                }
                "default" -> {
                    flush(); open = true; i += 1
                }
                "login" -> {
                    login = tokens.getOrNull(i + 1); i += 2
                }
                "password" -> {
                    password = tokens.getOrNull(i + 1); i += 2
                }
                "account" -> i += 2
                else -> i += 1
            }
        }
        flush()
        return out
    }

    private fun tokenize(text: String): List<String> {
        val out = ArrayList<String>()
        val lines = text.lines()
        var li = 0
        while (li < lines.size) {
            val line = lines[li]
            var i = 0
            var sawMacdef = false
            while (i < line.length) {
                val c = line[i]
                if (c.isWhitespace()) {
                    i++
                    continue
                }
                if (c == '#') break
                val sb = StringBuilder()
                if (c == '"') {
                    i++
                    while (i < line.length && line[i] != '"') {
                        if (line[i] == '\\' && i + 1 < line.length) i++
                        sb.append(line[i]); i++
                    }
                    i++
                } else {
                    while (i < line.length && !line[i].isWhitespace()) {
                        if (line[i] == '\\' && i + 1 < line.length) i++
                        sb.append(line[i]); i++
                    }
                }
                val tok = sb.toString()
                if (tok == "macdef") {
                    sawMacdef = true
                    break
                }
                out += tok
            }
            li++
            if (sawMacdef) {
                // a macro runs to the next empty line
                while (li < lines.size && lines[li].isNotBlank()) li++
            }
        }
        return out
    }

    /** The entry for [host]: an exact machine match, else the `default` entry. */
    fun find(entries: List<Entry>, host: String): Entry? =
        entries.firstOrNull { it.machine == host.lowercase() } ?: entries.firstOrNull { it.machine == null }
}

/**
 * Where credentials for a request come from: A-0284 per-download, A-0287 URI userinfo and global default,
 * A-0283 saved site logins, A-0288 netrc. The first source that has a user wins.
 */
object CredentialSources {
    data class Credential(val user: String, val password: String?, val source: Source) {
        override fun toString(): String = "Credential(user=$user, password=${if (password == null) "none" else "***"}, source=$source)"
    }

    enum class Source { DOWNLOAD, URI, SAVED_LOGIN, NETRC, GLOBAL }

    data class SavedLogin(val hostPattern: String, val user: String, val password: String?, val pathPrefix: String = "/") {
        override fun toString(): String = "SavedLogin($hostPattern, user=$user)"
    }

    /** Splits `scheme://user:pass@host/…` into a clean URL and its credentials (percent-decoded). */
    fun fromUri(url: String): Pair<String, Credential?> {
        val u = try {
            URI(url.trim())
        } catch (_: Exception) {
            return url to null
        }
        val info = u.rawUserInfo ?: return url to null
        val user = dec(info.substringBefore(':'))
        val pass = if (info.contains(':')) dec(info.substringAfter(':')) else null
        val clean = url.trim().replaceFirst("${info}@", "")
        return clean to if (user.isEmpty()) null else Credential(user, pass, Source.URI)
    }

    private fun dec(s: String): String = try {
        URLDecoder.decode(s.replace("+", "%2B"), "UTF-8")
    } catch (_: Exception) {
        s
    }

    fun hostMatches(pattern: String, host: String): Boolean {
        val p = pattern.trim().lowercase().trimEnd('.')
        val h = host.lowercase().trimEnd('.')
        return if (p.startsWith("*.")) h.endsWith(p.substring(1)) else h == p
    }

    /** Most specific saved login: exact host before wildcard, longer path prefix first. */
    fun savedFor(logins: List<SavedLogin>, host: String, path: String): SavedLogin? =
        logins.filter { hostMatches(it.hostPattern, host) && (path.ifEmpty { "/" }).startsWith(it.pathPrefix.ifEmpty { "/" }) }
            .sortedWith(compareBy<SavedLogin>({ it.hostPattern.startsWith("*.") }, { -it.pathPrefix.length }))
            .firstOrNull()

    fun resolve(
        url: String,
        perDownload: Pair<String, String?>? = null,
        saved: List<SavedLogin> = emptyList(),
        netrc: List<Netrc.Entry> = emptyList(),
        global: Pair<String, String?>? = null,
    ): Credential? {
        perDownload?.takeIf { it.first.isNotEmpty() }?.let { return Credential(it.first, it.second, Source.DOWNLOAD) }
        val (clean, uriCred) = fromUri(url)
        uriCred?.let { return it }
        val u = try {
            URI(clean)
        } catch (_: Exception) {
            null
        }
        val host = u?.host?.lowercase()
        if (host != null) {
            savedFor(saved, host, u.rawPath ?: "/")?.let { return Credential(it.user, it.password, Source.SAVED_LOGIN) }
            Netrc.find(netrc, host)?.let { e -> e.login?.let { return Credential(it, e.password, Source.NETRC) } }
        }
        global?.takeIf { it.first.isNotEmpty() }?.let { return Credential(it.first, it.second, Source.GLOBAL) }
        return null
    }

    /** Credentials follow a redirect only to the same host (and never from https down to http). */
    fun keepOnRedirect(fromUrl: String, toUrl: String): Boolean {
        val a = runCatching { URI(fromUrl) }.getOrNull() ?: return false
        val b = runCatching { URI(toUrl) }.getOrNull() ?: return false
        if (a.host == null || !a.host.equals(b.host, true)) return false
        return !(a.scheme.equals("https", true) && !b.scheme.equals("https", true))
    }
}
