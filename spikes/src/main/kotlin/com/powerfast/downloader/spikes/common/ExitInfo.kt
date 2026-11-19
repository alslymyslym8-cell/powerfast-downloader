package com.powerfast.downloader.spikes.common

import android.app.ActivityManager
import android.content.Context
import android.os.Build

/** Reasons for the app's recent process deaths (Android 11+), used by S7 and S8. */
object ExitInfo {
    fun recent(c: Context, max: Int = 10): List<Map<String, Any?>> {
        if (Build.VERSION.SDK_INT < 30) return emptyList()
        val am = c.getSystemService(ActivityManager::class.java)
        return am.getHistoricalProcessExitReasons(c.packageName, 0, max).map {
            linkedMapOf(
                "timestamp" to it.timestamp,
                "process" to it.processName,
                "reason" to reasonName(it.reason),
                "status" to it.status,
                "importance" to it.importance,
                "description" to it.description,
            )
        }
    }

    fun reasonName(r: Int): String = when (r) {
        0 -> "UNKNOWN"
        1 -> "EXIT_SELF"
        2 -> "SIGNALED"
        3 -> "LOW_MEMORY"
        4 -> "CRASH"
        5 -> "CRASH_NATIVE"
        6 -> "ANR"
        7 -> "INITIALIZATION_FAILURE"
        8 -> "PERMISSION_CHANGE"
        9 -> "EXCESSIVE_RESOURCE_USAGE"
        10 -> "USER_REQUESTED"
        11 -> "USER_STOPPED"
        12 -> "DEPENDENCY_DIED"
        13 -> "OTHER"
        14 -> "FREEZER"
        15 -> "PACKAGE_STATE_CHANGE"
        16 -> "PACKAGE_UPDATED"
        else -> "REASON_$r"
    }
}
