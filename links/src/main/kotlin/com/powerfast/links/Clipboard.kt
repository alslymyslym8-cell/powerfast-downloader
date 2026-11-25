package com.powerfast.links

import com.powerfast.r3.common.Urls

/** Clipboard monitor rules (B-0033, B-0034, B-0035, B-0038, B-0051, B-0052). Pure decisions on copied text. */
data class ClipboardRules(
    val enabled: Boolean = true,
    /** Only links with these extensions are offered (B-0035); empty = any link. */
    val extensions: Set<String> = emptySet(),
    /** Sites never captured (B-0051): host patterns ("example.com", "*.example.org"). */
    val excludedSites: List<String> = emptyList(),
    /** Address exceptions (B-0052): wildcards on the whole URL that are never captured. */
    val excludedAddresses: List<String> = emptyList(),
    /** Add at once without showing the editor (B-0033); only applies when no credentials were found. */
    val skipEditor: Boolean = false,
    val maxLinks: Int = 500,
)

data class ClipboardFinding(
    val links: List<String>,
    /** Links that had `user:password@` (B-0034): the user is asked before these credentials are used; [links] hold the stripped form. */
    val linksWithCredentials: List<String> = emptyList(),
    val archivePasswords: List<String> = emptyList(),
    val ignored: Int = 0,
    val addWithoutEditor: Boolean = false,
)

object ClipboardScanner {
    private val URL = Regex("(?i)\\b((?:https?|ftps?|sftp)://[^\\s<>\"'`]+|magnet:\\?[^\\s<>\"'`]+|(?:thunder|flashget|qqdl|ed2k|motrix)://[^\\s<>\"'`]+)")
    private val PASSWORD = Regex("(?im)^\\s*(?:archive\\s+|rar\\s+|zip\\s+|unzip\\s+)?(?:password|passwort|pass|pwd|pw|mot de passe|contraseña|كلمة السر|كلمة المرور|الباسورد|密码|解压密码)\\s*[:：=]\\s*(\\S.{0,127}?)\\s*$")

    fun extractUrls(text: String, max: Int = 500): List<String> =
        URL.findAll(text.take(1 shl 20)).map { it.value.trimEnd('.', ',', ';', ')', ']', '!', '?', '»', '،') }.distinct().take(max).toList()

    /** Pre-parser (B-0038): archive passwords written next to links ("Password: abc"). Values are never logged. */
    fun extractPasswords(text: String): List<String> = PASSWORD.findAll(text.take(1 shl 20)).map { it.groupValues[1].trim().trim('"', '\'', '«', '»') }.filter { it.isNotEmpty() }.distinct().take(20).toList()

    fun stripCredentials(url: String): Pair<String, Boolean> {
        val u = Urls.parse(url) ?: return url to false
        if (u.rawUserInfo == null) return url to false
        val port = if (u.port > 0) ":${u.port}" else ""
        return "${u.scheme}://${u.host}$port${u.rawPath ?: ""}${u.rawQuery?.let { "?$it" } ?: ""}${u.rawFragment?.let { "#$it" } ?: ""}" to true
    }

    fun scan(text: String, rules: ClipboardRules = ClipboardRules()): ClipboardFinding {
        if (!rules.enabled) return ClipboardFinding(emptyList())
        val kept = ArrayList<String>()
        val withCreds = ArrayList<String>()
        var ignored = 0
        val address = rules.excludedAddresses.map { com.powerfast.r3.common.Glob.toRegex(it) }
        for (raw in extractUrls(text, rules.maxLinks)) {
            val (url, hadCreds) = stripCredentials(raw)
            val host = Urls.host(url)
            val ext = Urls.extension(url)
            val isSpecial = url.startsWith("magnet:", true) || SchemeLinks.handles(url)
            val skip = (host != null && rules.excludedSites.any { Urls.hostMatches(it, host) }) || address.any { it.matches(url) } ||
                (rules.extensions.isNotEmpty() && !isSpecial && ext !in rules.extensions.map { it.lowercase().trimStart('.') })
            if (skip) { ignored++; continue }
            kept += url
            if (hadCreds) withCreds += url
        }
        return ClipboardFinding(kept, withCreds, extractPasswords(text), ignored, rules.skipEditor && withCreds.isEmpty() && kept.isNotEmpty())
    }
}
