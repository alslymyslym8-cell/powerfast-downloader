package com.powerfast.downloads.r1ac

import com.powerfast.core.util.Json
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.HostRule
import com.powerfast.model.NetworkRule
import com.powerfast.model.Settings

/**
 * Settings export / import (C-0345, C-0357): every setting and site profile, field by field. Credentials are
 * never written: the proxy and the proxy list may hold passwords and are left out (NFR-SAF-01); an import keeps
 * the proxies already on the device.
 */
object SettingsCodec {
    const val FORMAT = "powerfast-settings"
    const val VERSION = 1

    fun toMap(s: Settings): Map<String, Any?> = linkedMapOf(
        "defaultConnections" to s.defaultConnections,
        "maxParallelDownloads" to s.maxParallelDownloads,
        "networkRule" to s.networkRule.name,
        "globalSpeedLimitBytesPerSecond" to s.globalSpeedLimitBytesPerSecond,
        "autoRetry" to s.autoRetry,
        "retryBudgetMinutes" to s.retryBudgetMinutes,
        "clipboardOnOpen" to s.clipboardOnOpen,
        "language" to s.language,
        "theme" to s.theme,
        "dynamicColor" to s.dynamicColor,
        "destinationLabel" to s.destinationLabel,
        "duplicatePolicy" to s.duplicatePolicy.name,
        "fileExistsPolicy" to s.fileExistsPolicy.name,
        "maxDownloadsPerHost" to s.maxDownloadsPerHost,
        "hostRules" to s.hostRules.map { mapOf("pattern" to it.pattern, "maxConnections" to it.maxConnections) },
        "lowSpaceThresholdBytes" to s.lowSpaceThresholdBytes,
        "exactAlarms" to s.exactAlarms,
        "dailyWindow" to s.dailyWindow,
    )

    /** [map] over [base]; values out of range are clamped, unknown or malformed ones keep the base value. */
    fun fromMap(map: Map<String, Any?>, base: Settings): Settings {
        fun int(k: String, d: Int, range: IntRange) = (map[k] as? Number)?.toInt()?.coerceIn(range) ?: d
        fun bool(k: String, d: Boolean) = map[k] as? Boolean ?: d
        fun <T : Enum<T>> enumOf(k: String, d: T, values: Array<T>): T = (map[k] as? String)?.let { n -> values.firstOrNull { it.name == n } } ?: d
        val rules = (map["hostRules"] as? List<*>)?.mapNotNull { r ->
            val m = r as? Map<*, *> ?: return@mapNotNull null
            val pattern = (m["pattern"] as? String)?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            HostRule(pattern, (m["maxConnections"] as? Number)?.toInt()?.coerceIn(1, 16) ?: return@mapNotNull null)
        }
        return base.copy(
            defaultConnections = int("defaultConnections", base.defaultConnections, 1..16),
            maxParallelDownloads = int("maxParallelDownloads", base.maxParallelDownloads, 1..10),
            networkRule = enumOf("networkRule", base.networkRule, NetworkRule.values()),
            globalSpeedLimitBytesPerSecond = if (map.containsKey("globalSpeedLimitBytesPerSecond")) (map["globalSpeedLimitBytesPerSecond"] as? Number)?.toLong()?.takeIf { it > 0 } else base.globalSpeedLimitBytesPerSecond,
            autoRetry = bool("autoRetry", base.autoRetry),
            retryBudgetMinutes = int("retryBudgetMinutes", base.retryBudgetMinutes, 1..1440),
            clipboardOnOpen = bool("clipboardOnOpen", base.clipboardOnOpen),
            language = (map["language"] as? String)?.takeIf { it in setOf("system", "ar", "en") } ?: base.language,
            theme = (map["theme"] as? String)?.takeIf { it in setOf("system", "light", "dark") } ?: base.theme,
            dynamicColor = bool("dynamicColor", base.dynamicColor),
            destinationLabel = (map["destinationLabel"] as? String)?.takeIf { it.isNotBlank() } ?: base.destinationLabel,
            duplicatePolicy = enumOf("duplicatePolicy", base.duplicatePolicy, ConflictPolicy.values()),
            fileExistsPolicy = enumOf("fileExistsPolicy", base.fileExistsPolicy, ConflictPolicy.values()),
            maxDownloadsPerHost = int("maxDownloadsPerHost", base.maxDownloadsPerHost, 0..10),
            hostRules = rules ?: base.hostRules,
            lowSpaceThresholdBytes = (map["lowSpaceThresholdBytes"] as? Number)?.toLong()?.coerceAtLeast(0) ?: base.lowSpaceThresholdBytes,
            exactAlarms = bool("exactAlarms", base.exactAlarms),
            dailyWindow = if (map.containsKey("dailyWindow")) (map["dailyWindow"] as? String)?.takeIf { TimeWindow.valid(it) } else base.dailyWindow,
        )
    }

    /** The settings file: general settings, the Team C preferences ([extra]) and, for a full backup, the queue export. */
    fun encode(settings: Settings, extra: Map<String, Any?>, queueExport: String?, createdAtMillis: Long, appVersion: String): String =
        Json.stringify(
            linkedMapOf(
                "format" to FORMAT,
                "version" to VERSION,
                "createdAt" to createdAtMillis,
                "app" to appVersion,
                "settings" to toMap(settings),
                "preferences" to extra,
                "queue" to queueExport,
            ),
        )

    class Decoded(val settings: Map<String, Any?>, val preferences: Map<String, Any?>, val queueExport: String?)

    /** Null when [text] is not a PowerFast settings file. */
    fun decode(text: String): Decoded? {
        val root = try {
            Json.parseObject(text)
        } catch (e: Exception) {
            return null
        }
        if (root["format"] != FORMAT) return null
        @Suppress("UNCHECKED_CAST")
        val settings = root["settings"] as? Map<String, Any?> ?: return null
        @Suppress("UNCHECKED_CAST")
        val prefs = root["preferences"] as? Map<String, Any?> ?: emptyMap()
        return Decoded(settings, prefs, root["queue"] as? String)
    }
}
