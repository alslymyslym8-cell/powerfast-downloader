package com.powerfast.downloads

import com.powerfast.model.MAX_DOWNLOAD_CONNECTIONS
import com.powerfast.downloads.db.SettingsEntity
import com.powerfast.model.NetworkRule
import com.powerfast.model.Settings
import com.powerfast.core.engine.DailyWindow
import com.powerfast.core.util.Json
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.HostRule
import com.powerfast.model.NamedProxy
import org.json.JSONObject

internal object Mapping {
    fun settingsFrom(e: SettingsEntity?, proxyPlain: String?, proxiesPlain: String? = null): Settings {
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
            duplicatePolicy = enumOr(e.duplicatePolicy, ConflictPolicy.ASK),
            fileExistsPolicy = enumOr(e.fileExistsPolicy, ConflictPolicy.RENAME),
            maxDownloadsPerHost = e.maxPerHost,
            hostRules = hostRulesFrom(e.hostRulesJson),
            proxies = proxiesFrom(proxiesPlain),
            lowSpaceThresholdBytes = e.lowSpaceBytes,
            exactAlarms = e.exactAlarms,
            dailyWindow = e.dailyWindow,
            checkpointSeconds = e.checkpointSeconds,
            maxRetries = e.maxRetries,
            wifiAboveBytes = e.wifiAboveBytes,
        )
    }

    fun hostRulesFrom(json: String?): List<HostRule> = if (json == null) emptyList() else try {
        (Json.parse(json) as? List<*>).orEmpty().mapNotNull { m ->
            val o = m as? Map<*, *> ?: return@mapNotNull null
            val p = o["pattern"] as? String ?: return@mapNotNull null
            val n = (o["max"] as? Number)?.toInt() ?: return@mapNotNull null
            HostRule(p, n, (o["speed"] as? Number)?.toLong(), o["ua"] as? String, o["credentialCipher"] as? String)
        }
    } catch (e: Json.ParseException) {
        emptyList()
    }

    fun hostRulesJson(rules: List<HostRule>): String? =
        if (rules.isEmpty()) null else Json.stringify(rules.map { mapOf(
            "pattern" to it.pattern, "max" to it.maxConnections, "speed" to it.speedBytesPerSecond,
            "ua" to it.userAgent, "credentialCipher" to it.credentialCipher,
        ) })

    fun proxiesFrom(json: String?): List<NamedProxy> = if (json == null) emptyList() else try {
        (Json.parse(json) as? List<*>).orEmpty().mapNotNull { m ->
            val o = m as? Map<*, *> ?: return@mapNotNull null
            NamedProxy(o["name"] as? String ?: return@mapNotNull null, o["spec"] as? String ?: return@mapNotNull null)
        }
    } catch (e: Json.ParseException) {
        emptyList()
    }

    fun proxiesJson(list: List<NamedProxy>): String? =
        if (list.isEmpty()) null else Json.stringify(list.map { mapOf("name" to it.name, "spec" to it.spec) })

    fun entityFrom(s: Settings, proxyCipher: String?, proxiesCipher: String? = null) = SettingsEntity(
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
        duplicatePolicy = s.duplicatePolicy.name,
        fileExistsPolicy = s.fileExistsPolicy.name,
        maxPerHost = s.maxDownloadsPerHost,
        hostRulesJson = hostRulesJson(s.hostRules),
        proxiesCipher = proxiesCipher,
        lowSpaceBytes = s.lowSpaceThresholdBytes,
        exactAlarms = s.exactAlarms,
        dailyWindow = s.dailyWindow,
        checkpointSeconds = s.checkpointSeconds,
        maxRetries = s.maxRetries,
        wifiAboveBytes = s.wifiAboveBytes,
    )

    /** Keeps settings inside safe bounds (S1: ≤ 8 writers on FUSE is the default; 32 is the ceiling). */
    fun clamp(s: Settings): Settings = s.copy(
        defaultConnections = s.defaultConnections.coerceIn(1, MAX_CONNECTIONS),
        maxParallelDownloads = s.maxParallelDownloads.coerceIn(1, 10),
        globalSpeedLimitBytesPerSecond = s.globalSpeedLimitBytesPerSecond?.takeIf { it > 0 },
        retryBudgetMinutes = s.retryBudgetMinutes.coerceIn(1, 24 * 60),
        checkpointSeconds = s.checkpointSeconds.coerceIn(1, 5),
        maxRetries = s.maxRetries?.coerceIn(0, 128),
        wifiAboveBytes = s.wifiAboveBytes?.takeIf { it > 0 },
        proxy = s.proxy?.trim()?.takeIf { it.isNotEmpty() },
        maxDownloadsPerHost = s.maxDownloadsPerHost.coerceIn(0, 10),
        lowSpaceThresholdBytes = s.lowSpaceThresholdBytes.coerceIn(0L, 64L shl 30),
        dailyWindow = s.dailyWindow?.let { DailyWindow.parse(it)?.format() },
        hostRules = s.hostRules.map { it.copy(pattern = it.pattern.trim().lowercase(), maxConnections = it.maxConnections.coerceIn(1, MAX_CONNECTIONS),
            speedBytesPerSecond = it.speedBytesPerSecond?.takeIf { cap -> cap > 0 },
            userAgent = it.userAgent?.trim()?.takeIf { ua -> ua.isNotEmpty() && validHeader("User-Agent", ua) }) }
            .filter { it.pattern.isNotEmpty() }.distinctBy { it.pattern },
        proxies = s.proxies.map { NamedProxy(it.name.trim(), it.spec.trim()) }
            .filter { p ->
                p.name.isNotEmpty() && !p.name.equals(com.powerfast.core.net.ProxyChooser.DIRECT, ignoreCase = true) &&
                    runCatching { com.powerfast.core.net.ProxySpec.parse(p.spec) }.isSuccess
            }
            .distinctBy { it.name.lowercase() },
    )

    const val MAX_CONNECTIONS = MAX_DOWNLOAD_CONNECTIONS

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
