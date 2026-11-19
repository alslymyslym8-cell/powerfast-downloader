package com.powerfast.downloads

import com.powerfast.downloads.db.SettingsEntity
import com.powerfast.model.NetworkRule
import com.powerfast.model.Settings
import org.json.JSONObject

internal object Mapping {
    fun settingsFrom(e: SettingsEntity?, proxyPlain: String?): Settings {
        if (e == null) return Settings()
        return Settings(
            defaultConnections = e.defaultConnections,
            maxParallelDownloads = e.maxParallelDownloads,
            networkRule = enumOr(e.networkRule, NetworkRule.ANY),
            globalSpeedLimitBytesPerSecond = e.globalSpeedLimit,
            autoRetry = e.autoRetry,
            retryBudgetMinutes = e.retryBudgetMinutes,
            clipboardOnOpen = e.clipboardOnOpen,
            language = e.language,
            theme = e.theme,
            dynamicColor = e.dynamicColor,
            proxy = proxyPlain,
            destinationLabel = e.destinationLabel,
        )
    }

    fun entityFrom(s: Settings, proxyCipher: String?) = SettingsEntity(
        defaultConnections = s.defaultConnections,
        maxParallelDownloads = s.maxParallelDownloads,
        networkRule = s.networkRule.name,
        globalSpeedLimit = s.globalSpeedLimitBytesPerSecond,
        autoRetry = s.autoRetry,
        retryBudgetMinutes = s.retryBudgetMinutes,
        clipboardOnOpen = s.clipboardOnOpen,
        language = s.language,
        theme = s.theme,
        dynamicColor = s.dynamicColor,
        proxyCipher = proxyCipher,
        destinationLabel = s.destinationLabel,
    )

    /** Keeps settings inside safe bounds (S1: ≤ 8 writers on FUSE is the default; 16 is the ceiling). */
    fun clamp(s: Settings): Settings = s.copy(
        defaultConnections = s.defaultConnections.coerceIn(1, MAX_CONNECTIONS),
        maxParallelDownloads = s.maxParallelDownloads.coerceIn(1, 10),
        globalSpeedLimitBytesPerSecond = s.globalSpeedLimitBytesPerSecond?.takeIf { it > 0 },
        retryBudgetMinutes = s.retryBudgetMinutes.coerceIn(1, 24 * 60),
        proxy = s.proxy?.trim()?.takeIf { it.isNotEmpty() },
    )

    const val MAX_CONNECTIONS = 16

    inline fun <reified E : Enum<E>> enumOr(code: String?, fallback: E): E =
        code?.let { c -> enumValues<E>().firstOrNull { it.name == c } } ?: fallback

    private val SECRET_HEADERS = setOf("cookie", "authorization", "proxy-authorization")

    fun isSecretHeader(name: String) = name.trim().lowercase() in SECRET_HEADERS

    /** RFC 9110 token for names; values must not carry CR/LF (header injection). */
    fun validHeader(name: String, value: String): Boolean {
        if (name.isEmpty() || name.any { it.code <= 0x20 || it.code >= 0x7F || it in "()<>@,;:\\\"/[]?={}" }) return false
        return value.none { it == '\r' || it == '\n' || it == '\u0000' }
    }

    fun toJson(map: Map<String, String>): String? =
        if (map.isEmpty()) null else JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

    fun fromJson(json: String?): Map<String, String> {
        if (json.isNullOrEmpty()) return emptyMap()
        return try {
            val o = JSONObject(json)
            o.keys().asSequence().associateWith { o.optString(it) }
        } catch (e: Exception) {
            emptyMap()
        }
    }
}
