package com.powerfast.core.r1ab

import com.powerfast.core.engine.DailyWindow
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

// R1a team B: pure decision rules for the engine, the network and the queue. No Android, no I/O.

/** A-0514: the cap of simultaneous downloads that applies on the current network. */
object ParallelCap {
    fun effective(maxParallel: Int, mobileCap: Int, onMobileData: Boolean): Int {
        val max = maxParallel.coerceAtLeast(1)
        return if (onMobileData && mobileCap > 0) minOf(max, mobileCap) else max
    }
}

/** A-0518: forced downloads run above the limit, up to the extra slots, and do not count against it. */
object ForceSlots {
    /** Forced waiting ids (already in queue order) that may start now. */
    fun select(forcedWaiting: List<Long>, forcedRunning: Int, extraSlots: Int): List<Long> {
        val free = (extraSlots.coerceAtLeast(0) - forcedRunning.coerceAtLeast(0)).coerceAtLeast(0)
        return forcedWaiting.take(free)
    }

    /** Running downloads that count against the normal limit. */
    fun countedRunning(running: Collection<Long>, forced: Set<Long>): Int = running.count { it !in forced }
}

/** A-0065: an exact retry count. [maxRetries] < 0 = no count limit (the time budget decides). */
object RetryCount {
    /** [failures] = failures in a row without progress, this one included. True = give up now. */
    fun exhausted(maxRetries: Int, failures: Int): Boolean = maxRetries >= 0 && failures > maxRetries
}

/** A-0091: FAT32 cannot hold a file of 4 GiB or more. */
object Fat32 {
    const val MAX_FILE_BYTES = (4L shl 30) - 1
    private val FAT_TYPES = setOf("vfat", "msdos", "fat", "fat32", "sdfat")

    fun isFat(fsType: String?): Boolean = fsType?.lowercase() in FAT_TYPES

    fun refuses(totalBytes: Long?, fsType: String?): Boolean = totalBytes != null && totalBytes > MAX_FILE_BYTES && isFat(fsType)

    /**
     * File-system type of the mount that holds [path], from the text of /proc/mounts (longest mount point that is
     * a prefix of the path); null if unknown.
     */
    fun fsTypeFor(path: String, mountsText: String): String? {
        var best: Pair<String, String>? = null
        for (line in mountsText.lineSequence()) {
            val f = line.trim().split(' ', '\t').filter { it.isNotEmpty() }
            if (f.size < 3) continue
            val mount = f[1].replace("\\040", " ")
            val under = path == mount || path.startsWith(if (mount.endsWith("/")) mount else "$mount/")
            if (under && (best == null || mount.length > best.first.length)) best = mount to f[2]
        }
        return best?.second
    }
}

/** A-0129 and A-0223: what a file of a known size does on mobile data. */
object MobileSizeRule {
    enum class Decision { START, WAIT_FOR_WIFI, REFUSE }

    fun decide(totalBytes: Long?, onMobileData: Boolean, refuseAboveBytes: Long, wifiAboveBytes: Long): Decision {
        if (!onMobileData || totalBytes == null || totalBytes <= 0) return Decision.START
        if (refuseAboveBytes > 0 && totalBytes > refuseAboveBytes) return Decision.REFUSE
        if (wifiAboveBytes > 0 && totalBytes > wifiAboveBytes) return Decision.WAIT_FOR_WIFI
        return Decision.START
    }
}

/**
 * B-0595: the daily window limited to chosen weekdays (ISO 1 = Monday … 7 = Sunday; empty = every day). A window
 * that wraps midnight belongs to the day it opened on. Without a window the chosen days are open all day.
 */
object WeeklyWindow {
    fun isOpen(window: DailyWindow?, days: Set<Int>, atMillis: Long, zone: ZoneId): Boolean {
        val now = ZonedDateTime.ofInstant(Instant.ofEpochMilli(atMillis), zone)
        if (window != null && !window.isOpen(atMillis, zone)) return false
        if (days.isEmpty()) return true
        var day: DayOfWeek = now.dayOfWeek
        if (window != null && window.startMinute > window.endMinute) {
            val minute = now.hour * 60 + now.minute
            if (minute < window.endMinute) day = day.minus(1)
        }
        return day.value in days
    }

    /** Next instant after [atMillis] at which [isOpen] may change (a window edge or midnight); null if never. */
    fun nextChange(window: DailyWindow?, days: Set<Int>, atMillis: Long, zone: ZoneId): Long? {
        val edge = window?.nextChange(atMillis, zone)
        if (days.isEmpty() || days.size >= 7) return edge
        val now = ZonedDateTime.ofInstant(Instant.ofEpochMilli(atMillis), zone)
        val midnight = now.toLocalDate().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return listOfNotNull(edge, midnight).minOrNull()
    }
}

/** B-0620 / B-0621. [levelPercent] < 0 = unknown (never holds for the battery level). */
object PowerRule {
    enum class Hold { NONE, BATTERY_LOW, NOT_CHARGING }

    fun hold(levelPercent: Int, charging: Boolean, pauseBelowPercent: Int, onlyWhenCharging: Boolean): Hold = when {
        charging -> Hold.NONE
        onlyWhenCharging -> Hold.NOT_CHARGING
        pauseBelowPercent > 0 && levelPercent in 0 until pauseBelowPercent -> Hold.BATTERY_LOW
        else -> Hold.NONE
    }
}

/**
 * N-006 trickle profile: one connection, the stall watchdog off (a slow link is not a stall), progress saved after
 * every small piece. AUTO switches on when the last measured speed of the task was under the threshold.
 */
object Trickle {
    const val THRESHOLD_BYTES_PER_SEC = 16L * 1024
    const val CHECKPOINT_BYTES = 256L * 1024
    const val CHECKPOINT_MS = 1_000L
    const val SEGMENT_RETRIES = 60

    /** [mode]: "OFF", "AUTO" or "ON". [lastSpeed] = average of the previous run, null if it has not run yet. */
    fun active(mode: String, lastSpeedBytesPerSec: Long?, alreadyTrickle: Boolean): Boolean = when (mode) {
        "ON" -> true
        "AUTO" -> alreadyTrickle || (lastSpeedBytesPerSec != null && lastSpeedBytesPerSec in 1 until THRESHOLD_BYTES_PER_SEC)
        else -> false
    }

    /** Average speed of a run that moved [bytes] in [millis]; null when the run was too short to judge. */
    fun measured(bytes: Long, millis: Long): Long? = if (millis < 20_000 || bytes <= 0) null else bytes * 1000 / millis
}

/** A-0261: TLS versions offered for a minimum of "1.2" or "1.3" (1.0 and 1.1 are never offered). */
object TlsChoice {
    fun versions(min: String?): List<String> = if (min?.trim() == "1.3") listOf("TLSv1.3") else listOf("TLSv1.3", "TLSv1.2")
    fun normalize(min: String?): String = if (min?.trim() == "1.3") "1.3" else "1.2"
}

/** A-0268, A-0269, A-0271: standard User-Agent strings (no client is impersonated beyond a plain browser string). */
object UserAgents {
    data class Preset(val id: String, val value: String)

    const val PREFIX = "preset:"
    val PRESETS = listOf(
        Preset("mobile", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Mobile Safari/537.36"),
        Preset("desktop", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36"),
        Preset("firefox", "Mozilla/5.0 (X11; Linux x86_64; rv:132.0) Gecko/20100101 Firefox/132.0"),
        Preset("safari", "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_6) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.6 Safari/605.1.15"),
        Preset("curl", "curl/8.10.1"),
        Preset("wget", "Wget/1.24.5"),
    )

    /** The header value for [option] (null/blank = [appDefault]; "preset:id"; else the custom text, one line). */
    fun resolve(option: String?, appDefault: String): String {
        val o = option?.trim().orEmpty()
        if (o.isEmpty()) return appDefault
        if (o.startsWith(PREFIX)) return PRESETS.firstOrNull { it.id == o.removePrefix(PREFIX) }?.value ?: appDefault
        return o.filter { it != '\r' && it != '\n' && it.code >= 0x20 }.ifEmpty { appDefault }
    }
}

/** A-0027: the per-host profile for a URL's host (first matching pattern wins). */
object HostMatch {
    fun matches(pattern: String, host: String): Boolean {
        val p = pattern.trim().lowercase()
        val h = host.lowercase()
        if (p.isEmpty()) return false
        if (p.startsWith("*.")) return h == p.substring(2) || h.endsWith(p.substring(1))
        return h == p || h.endsWith(".$p")
    }

    fun hostOf(url: String): String? {
        val rest = url.substringAfter("://", "").substringBefore('/').substringBefore('?').substringBefore('#')
        val noUser = rest.substringAfterLast('@')
        val host = if (noUser.startsWith("[")) noUser.substringBefore(']') + "]" else noUser.substringBefore(':')
        return host.lowercase().takeIf { it.isNotEmpty() }
    }

    fun <T> first(url: String, profiles: List<T>, pattern: (T) -> String): T? {
        val host = hostOf(url) ?: return null
        return profiles.firstOrNull { matches(pattern(it), host) }
    }

    /** RFC 7617 Basic credentials. */
    fun basic(username: String, password: String): String =
        "Basic " + java.util.Base64.getEncoder().encodeToString("$username:$password".toByteArray(Charsets.UTF_8))
}

/** B-0640…B-0654: a file is opened automatically only when it cannot run code (never auto-execute a download). */
object SafeOpen {
    private val NEVER = setOf(
        "apk", "apks", "xapk", "apkm", "exe", "msi", "bat", "cmd", "com", "scr", "ps1", "vbs", "js", "jar", "sh", "bin", "run",
        "dmg", "pkg", "deb", "rpm", "appimage", "html", "htm", "xhtml", "svg", "hta", "lnk", "dex", "so", "py", "pl", "rb", "php",
    )

    fun autoOpenAllowed(fileName: String, mimeType: String?): Boolean {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        if (ext.isEmpty() || ext in NEVER) return false
        val m = mimeType?.substringBefore(';')?.trim()?.lowercase() ?: return true
        return m != "application/vnd.android.package-archive" && m != "text/html" && !m.startsWith("application/x-ms") &&
            m != "application/x-executable" && m != "application/x-sh" && m != "application/java-archive"
    }

    fun isApk(fileName: String, mimeType: String?): Boolean =
        fileName.lowercase().endsWith(".apk") || mimeType?.substringBefore(';')?.trim()?.lowercase() == "application/vnd.android.package-archive"
}

/** N-008: plain codes for ApplicationExitInfo reasons (Android 11+), used by the kill-forensics report. */
object ExitReasons {
    fun code(reason: Int): String = when (reason) {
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
        else -> "UNKNOWN"
    }

    /** True when the system (not the user, not a crash of ours) ended the process: the battery / memory advice applies. */
    fun killedBySystem(reason: Int): Boolean = reason in setOf(2, 3, 9, 13, 14)

    /** True when the user's own action ended it (swipe from recents on some brands, "force stop"). */
    fun stoppedByUser(reason: Int): Boolean = reason == 10 || reason == 11
}
