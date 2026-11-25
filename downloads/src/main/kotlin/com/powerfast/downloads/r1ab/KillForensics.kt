package com.powerfast.downloads.r1ab

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import com.powerfast.core.r1ab.ExitReasons
import com.powerfast.model.ForensicLine

/**
 * N-008 kill forensics: on Android 11+ the system records why each process of the app ended; the report lists the
 * last ones (newest first) with a stable code the UI explains. A survival self-test writes a mark; if the process
 * dies before the mark's end time, the next report says so and names the recorded reason.
 */
internal class KillForensics(private val context: Context, private val store: ExtrasStore) {
    fun report(max: Int = 10): List<ForensicLine> {
        val out = ArrayList<ForensicLine>()
        val testStart = store.getLong(KEY_TEST_START, 0)
        val testEnd = store.getLong(KEY_TEST_END, 0)
        val exits = exits(max)
        if (testStart > 0) {
            val died = exits.firstOrNull { it.atMillis in testStart..testEnd }
            val now = System.currentTimeMillis()
            out += when {
                died != null -> ForensicLine("SELF_TEST_FAILED", died.code, died.atMillis)
                now >= testEnd -> ForensicLine("SELF_TEST_PASSED", "${(testEnd - testStart) / 1000}s", testEnd)
                else -> ForensicLine("SELF_TEST_RUNNING", "${(testEnd - now) / 1000}s", testStart)
            }
        }
        if (Build.VERSION.SDK_INT < 30) out += ForensicLine("NOT_AVAILABLE", "Android ${Build.VERSION.RELEASE}")
        out += exits
        return out
    }

    private fun exits(max: Int): List<ForensicLine> {
        if (Build.VERSION.SDK_INT < 30) return emptyList()
        return try {
            val am = context.getSystemService(ActivityManager::class.java) ?: return emptyList()
            am.getHistoricalProcessExitReasons(context.packageName, 0, max).map { e ->
                val kind = when {
                    ExitReasons.killedBySystem(e.reason) -> "KILLED_BY_SYSTEM"
                    ExitReasons.stoppedByUser(e.reason) -> "STOPPED_BY_USER"
                    else -> "ENDED"
                }
                // The description is system text (no user data); the process name tells main from ":browser".
                ForensicLine(kind, "${ExitReasons.code(e.reason)} ${e.processName.substringAfter(':', "main")} importance=${e.importance} ${e.description.orEmpty()}".trim(), e.timestamp)
            }
        } catch (e: RuntimeException) {
            emptyList()
        }
    }

    fun startSelfTest(seconds: Int): ForensicLine {
        val now = System.currentTimeMillis()
        val end = now + seconds.coerceIn(30, 3600) * 1000L
        store.putLong(KEY_TEST_START, now)
        store.putLong(KEY_TEST_END, end)
        return ForensicLine("SELF_TEST_RUNNING", "${(end - now) / 1000}s", now)
    }

    companion object {
        private const val KEY_TEST_START = "selftest_start"
        private const val KEY_TEST_END = "selftest_end"
    }
}
