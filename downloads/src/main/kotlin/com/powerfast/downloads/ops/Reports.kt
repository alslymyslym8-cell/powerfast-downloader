package com.powerfast.downloads.ops

import com.powerfast.core.ops.ExportFormat
import com.powerfast.core.util.Json
import com.powerfast.core.util.Redactor
import com.powerfast.core.util.UrlKey
import com.powerfast.downloads.Mapping
import com.powerfast.downloads.db.EventEntity
import com.powerfast.downloads.db.SourceEntity
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.model.Settings

/**
 * AR-08 export and AR-09 diagnostic report. Neither ever contains a secret: Cookie / Authorization headers stay
 * out (no password-encrypted export in this increment, Database_Design CR-1), proxy specs lose their user:password.
 * The diagnostic report also shortens URLs to scheme://host/… and file names to their extension.
 */
internal object Reports {
    fun settingsMap(s: Settings): Map<String, Any?> = linkedMapOf(
        "defaultConnections" to s.defaultConnections,
        "maxParallelDownloads" to s.maxParallelDownloads,
        "mobileParallelLimit" to s.mobileParallelLimit,
        "requireCharging" to s.requireCharging,
        "lowBatteryPercent" to s.lowBatteryPercent,
        "wifiAboveBytes" to s.wifiAboveBytes,
        "networkRule" to s.networkRule.name,
        "globalSpeedLimitBytesPerSecond" to s.globalSpeedLimitBytesPerSecond,
        "autoRetry" to s.autoRetry,
        "retryBudgetMinutes" to s.retryBudgetMinutes,
        "clipboardOnOpen" to s.clipboardOnOpen,
        "language" to s.language,
        "theme" to s.theme,
        "dynamicColor" to s.dynamicColor,
        "proxy" to Redactor.proxy(s.proxy),
        "proxies" to s.proxies.map { mapOf("name" to it.name, "spec" to Redactor.proxy(it.spec)) },
        "destinationLabel" to s.destinationLabel,
        "duplicatePolicy" to s.duplicatePolicy.name,
        "fileExistsPolicy" to s.fileExistsPolicy.name,
        "maxDownloadsPerHost" to s.maxDownloadsPerHost,
        "hostRules" to s.hostRules.map { mapOf("pattern" to it.pattern, "maxConnections" to it.maxConnections) },
        "lowSpaceThresholdBytes" to s.lowSpaceThresholdBytes,
        "exactAlarms" to s.exactAlarms,
        "dailyWindow" to s.dailyWindow,
    )

    fun exportJson(now: Long, appVersion: String, schemaVersion: Int, s: Settings, tasks: List<TaskEntity>, sources: List<SourceEntity>): String {
        val byTask = sources.groupBy { it.taskId }
        val list = tasks.map { t ->
            linkedMapOf(
                "url" to t.url,
                "fileName" to t.displayName,
                "state" to t.state,
                "totalBytes" to t.totalBytes,
                "checksum" to t.expectedHash,
                "networkRule" to t.networkPolicy,
                "connections" to t.maxConnections,
                "speedLimitBytesPerSecond" to t.speedLimit,
                "scheduledAt" to t.scheduledAt,
                "proxyName" to t.proxyName,
                "headers" to Mapping.fromJson(t.headersJson).filterKeys { !Mapping.isSecretHeader(it) },
                "hadSecretHeaders" to (t.secretHeaders != null),
                "mirrors" to byTask[t.id].orEmpty().filter { it.url != t.url }.sortedBy { it.mirrorRank }.map { it.url },
                "createdAt" to t.createdAt,
                "completedAt" to t.completedAt,
            )
        }
        return ExportFormat.build(now, appVersion, schemaVersion, settingsMap(s), list)
    }

    fun linksText(tasks: List<TaskEntity>): String = tasks.joinToString("\n", postfix = if (tasks.isEmpty()) "" else "\n") { it.url }

    fun diagnostic(
        now: Long,
        app: Map<String, Any?>,
        device: Map<String, Any?>,
        state: Map<String, Any?>,
        s: Settings,
        tasks: List<TaskEntity>,
        events: List<EventEntity>,
    ): String = Json.stringify(
        linkedMapOf(
            "format" to "powerfast-diagnostics",
            "version" to 1,
            "createdAt" to now,
            "secretsIncluded" to false,
            "app" to app,
            "device" to device,
            "state" to state,
            "settings" to settingsMap(s).mapValues { (k, v) -> if (k == "destinationLabel") null else v },
            "tasks" to tasks.map { t ->
                linkedMapOf(
                    "id" to t.id,
                    "state" to t.state,
                    "reason" to t.stateReason,
                    "waitReason" to t.waitReason,
                    "detail" to Redactor.forExport(t.errorDetail),
                    "host" to UrlKey.host(t.url),
                    "file" to Redactor.fileName(t.displayName),
                    "mime" to t.mimeType,
                    "totalBytes" to t.totalBytes,
                    "doneBytes" to t.doneBytes,
                    "resumable" to t.resumable,
                    "connections" to t.maxConnections,
                    "retryCount" to t.retryCount,
                    "proxy" to (t.proxyName != null),
                )
            },
            "events" to events.map { e ->
                linkedMapOf("time" to e.time, "level" to e.level, "code" to e.code, "taskId" to e.taskId, "message" to Redactor.forExport(e.message))
            },
        ),
    )
}
