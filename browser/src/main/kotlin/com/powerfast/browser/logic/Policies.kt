package com.powerfast.browser.logic

/** Settings > Browser: "New tab" — Question / New tab / In background / Open (ADM-0359). */
enum class NewWindowAction { ASK, NEW_TAB, BACKGROUND_TAB, SAME_TAB;
    companion object { fun byName(n: String?) = entries.firstOrNull { it.name == n } ?: ASK }
}

enum class PopupDecision { BLOCK, ASK, NEW_TAB, BACKGROUND_TAB, SAME_TAB }

/** Pop-up blocker (B-0221) and new-window behaviour (ADM-0359). Pure Kotlin. */
object PopupPolicy {
    fun decide(isUserGesture: Boolean, popupBlocker: Boolean, siteAllowsPopups: Boolean?, action: NewWindowAction): PopupDecision {
        val allowed = siteAllowsPopups ?: !popupBlocker
        if (!isUserGesture && !allowed) return PopupDecision.BLOCK
        return when (action) {
            NewWindowAction.ASK -> PopupDecision.ASK
            NewWindowAction.NEW_TAB -> PopupDecision.NEW_TAB
            NewWindowAction.BACKGROUND_TAB -> PopupDecision.BACKGROUND_TAB
            NewWindowAction.SAME_TAB -> PopupDecision.SAME_TAB
        }
    }
}

enum class WebDarkMode { OFF, ON, SYSTEM;
    companion object { fun byName(n: String?) = entries.firstOrNull { it.name == n } ?: SYSTEM }
    fun darken(systemDark: Boolean): Boolean = this == ON || (this == SYSTEM && systemDark)
}

enum class UserAgentMode { DEFAULT, DESKTOP, CUSTOM;
    companion object { fun byName(n: String?) = entries.firstOrNull { it.name == n } ?: DEFAULT }
}

/** User-Agent handling (B-0207 custom UA, B-0208 desktop mode). */
object UserAgents {
    private val CHROME = Regex("Chrome/([0-9.]+)")

    /** A desktop Chrome UA with the same Chrome version as the WebView's default UA. */
    fun desktop(defaultUa: String?): String {
        val version = defaultUa?.let { CHROME.find(it)?.groupValues?.get(1) } ?: "130.0.0.0"
        val major = version.substringBefore('.')
        return "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$major.0.0.0 Safari/537.36"
    }

    /** null = WebView default. Desktop mode (per tab or per site) wins over a custom mobile UA. */
    fun effective(mode: UserAgentMode, custom: String?, desktopForPage: Boolean, defaultUa: String?): String? = when {
        desktopForPage -> desktop(defaultUa)
        mode == UserAgentMode.DESKTOP -> desktop(defaultUa)
        mode == UserAgentMode.CUSTOM && !custom.isNullOrBlank() && custom.none { it == '\r' || it == '\n' } -> custom.trim()
        else -> null
    }
}

/** Host and origin helpers that do not need android.net.Uri. */
object Urls {
    fun host(url: String?): String? {
        if (url == null) return null
        val afterScheme = url.substringAfter("://", "")
        if (afterScheme.isEmpty()) return null
        var auth = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#').substringAfterLast('@')
        if (auth.startsWith("[")) return auth.substringBefore(']').plus("]").lowercase()
        auth = auth.substringBefore(':')
        return auth.lowercase().trimEnd('.').ifEmpty { null }
    }

    fun isHttp(url: String?): Boolean = url != null && (url.startsWith("http://", true) || url.startsWith("https://", true))

    /** Site key for per-site settings: the host without a leading "www.". */
    fun siteKey(url: String?): String? = host(url)?.removePrefix("www.")
}
