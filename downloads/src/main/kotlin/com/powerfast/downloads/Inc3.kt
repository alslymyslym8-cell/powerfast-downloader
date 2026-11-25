package com.powerfast.downloads

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import com.powerfast.core.inc3.Categories
import com.powerfast.core.inc3.DataLedger
import com.powerfast.core.inc3.Destinations
import com.powerfast.core.inc3.Numerals
import com.powerfast.core.util.Json
import com.powerfast.model.DataUsage
import com.powerfast.model.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

/**
 * Settings added in R1a increment 3. They live in a preference file as one JSON object, not in the Room
 * settings row, so the database schema stays at version 2. Pure mapping; tested on the JVM.
 */
internal object ExtraCodec {
    fun toMap(s: Settings): Map<String, Any?> = linkedMapOf(
        "notifyProgress" to s.notifyProgress,
        "notifyFinished" to s.notifyFinished,
        "notifyFailed" to s.notifyFailed,
        "wifiAboveBytes" to s.wifiAboveBytes,
        "maxParallelOnMetered" to s.maxParallelOnMetered,
        "meteredPromptBytes" to s.meteredPromptBytes,
        "pauseBelowBatteryPercent" to s.pauseBelowBatteryPercent,
        "chargingOnly" to s.chargingOnly,
        "userAgent" to s.userAgent,
        "catalogByType" to s.catalogByType,
        "customCategories" to s.customCategories,
        "addToTop" to s.addToTop,
        "autoStart" to s.autoStart,
        "clearFinishedAfterDays" to s.clearFinishedAfterDays,
        "numerals" to s.numerals,
        "expertMode" to s.expertMode,
        "recentFolders" to s.recentFolders,
        "beautifyNames" to s.beautifyNames,
        "keepScreenOn" to s.keepScreenOn,
        "resumeOnBoot" to s.resumeOnBoot,
    )

    /** Missing or wrongly typed keys keep the value of [base] (the defaults for a new install). */
    fun fromMap(base: Settings, m: Map<String, Any?>): Settings {
        fun b(k: String, d: Boolean) = m[k] as? Boolean ?: d
        fun i(k: String, d: Int) = (m[k] as? Number)?.toInt() ?: d
        fun l(k: String, d: Long) = (m[k] as? Number)?.toLong() ?: d
        return clamp(
            base.copy(
                notifyProgress = b("notifyProgress", base.notifyProgress),
                notifyFinished = b("notifyFinished", base.notifyFinished),
                notifyFailed = b("notifyFailed", base.notifyFailed),
                wifiAboveBytes = if (m.containsKey("wifiAboveBytes")) (m["wifiAboveBytes"] as? Number)?.toLong() else base.wifiAboveBytes,
                maxParallelOnMetered = i("maxParallelOnMetered", base.maxParallelOnMetered),
                meteredPromptBytes = l("meteredPromptBytes", base.meteredPromptBytes),
                pauseBelowBatteryPercent = i("pauseBelowBatteryPercent", base.pauseBelowBatteryPercent),
                chargingOnly = b("chargingOnly", base.chargingOnly),
                userAgent = if (m.containsKey("userAgent")) m["userAgent"] as? String else base.userAgent,
                catalogByType = b("catalogByType", base.catalogByType),
                customCategories = m["customCategories"] as? String ?: base.customCategories,
                addToTop = b("addToTop", base.addToTop),
                autoStart = b("autoStart", base.autoStart),
                clearFinishedAfterDays = i("clearFinishedAfterDays", base.clearFinishedAfterDays),
                numerals = m["numerals"] as? String ?: base.numerals,
                expertMode = b("expertMode", base.expertMode),
                recentFolders = (m["recentFolders"] as? List<*>)?.filterIsInstance<String>() ?: base.recentFolders,
                beautifyNames = b("beautifyNames", base.beautifyNames),
                keepScreenOn = b("keepScreenOn", base.keepScreenOn),
                resumeOnBoot = b("resumeOnBoot", base.resumeOnBoot),
            ),
        )
    }

    /** Safe bounds for the increment-3 settings. */
    fun clamp(s: Settings): Settings = s.copy(
        wifiAboveBytes = s.wifiAboveBytes?.takeIf { it > 0 },
        maxParallelOnMetered = s.maxParallelOnMetered.coerceIn(0, 10),
        meteredPromptBytes = s.meteredPromptBytes.coerceIn(0L, 64L shl 30),
        pauseBelowBatteryPercent = s.pauseBelowBatteryPercent.coerceIn(0, 90),
        userAgent = s.userAgent?.trim()?.takeIf { ua -> ua.isNotEmpty() && ua.length <= 400 && ua.none { it == '\r' || it == '\n' || it.code == 0 } },
        customCategories = Categories.formatCustom(Categories.parseCustom(s.customCategories).take(30)),
        clearFinishedAfterDays = s.clearFinishedAfterDays.coerceIn(0, 365),
        numerals = if (s.numerals == Numerals.ARABIC) Numerals.ARABIC else Numerals.WESTERN,
        recentFolders = s.recentFolders.filter { it.isNotBlank() && it.length <= 600 }.distinct().take(6),
        destinationLabel = canonicalDestination(s.destinationLabel),
    )

    /** A public folder is normalised (never outside Download/); a picked tree URI is kept as it is. */
    fun canonicalDestination(label: String?): String = when (val t = Destinations.parse(label)) {
        is Destinations.Target.Public -> Destinations.label(t)
        is Destinations.Target.Tree -> t.uri
    }

    fun encode(s: Settings): String = Json.stringify(toMap(s))

    fun decode(base: Settings, json: String?): Settings {
        if (json.isNullOrBlank()) return clamp(base)
        val m = try {
            Json.parseObject(json)
        } catch (e: Exception) {
            return clamp(base)
        }
        return fromMap(base, m)
    }
}

internal class ExtraSettings(context: Context) {
    private val prefs = context.getSharedPreferences("pf_settings_extra", Context.MODE_PRIVATE)

    /** Bumped on every save so the settings flow re-emits. */
    val version = MutableStateFlow(0L)

    fun apply(base: Settings): Settings = ExtraCodec.decode(base, prefs.getString(KEY, null))

    fun save(s: Settings) {
        val next = ExtraCodec.encode(s)
        if (next == prefs.getString(KEY, null)) return
        prefs.edit().putString(KEY, next).apply()
        version.value = version.value + 1
    }

    private companion object {
        const val KEY = "json"
    }
}

/** Tasks the user started with "start now": the daily window and battery rules do not apply until they stop. */
internal class OverrideStore(context: Context) {
    private val prefs = context.getSharedPreferences("pf_start_now", Context.MODE_PRIVATE)
    private val ids: MutableSet<Long> = ConcurrentHashMap.newKeySet<Long>().apply {
        prefs.getString(KEY, "").orEmpty().split(',').mapNotNullTo(this) { it.toLongOrNull() }
    }
    val version = MutableStateFlow(0L)

    operator fun contains(id: Long): Boolean = id in ids

    fun add(id: Long) {
        if (ids.add(id)) persist()
    }

    fun remove(id: Long) {
        if (ids.remove(id)) persist()
    }

    /** Drops overrides of tasks that are no longer waiting or running. */
    fun retain(alive: Set<Long>) {
        if (ids.retainAll(alive)) persist()
    }

    private fun persist() {
        prefs.edit().putString(KEY, ids.joinToString(",")).apply()
        version.value = version.value + 1
    }

    private companion object {
        const val KEY = "ids"
    }
}

/** Battery level and charging state (B-0620, B-0621). Plug and low/okay events wake the queue. */
internal class PowerMonitor(private val context: Context, private val onChange: () -> Unit) {
    data class State(val percent: Int, val charging: Boolean)

    fun start() {
        val f = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_BATTERY_LOW)
            addAction(Intent.ACTION_BATTERY_OKAY)
        }
        runCatching {
            ContextCompat.registerReceiver(
                context,
                object : BroadcastReceiver() {
                    override fun onReceive(c: Context, i: Intent) = onChange()
                },
                f,
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }
    }

    /** Percent -1 when the system gives no value. */
    fun state(): State = try {
        val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val plugged = (i?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        State(if (level >= 0 && scale > 0) level * 100 / scale else -1, plugged)
    } catch (e: Exception) {
        State(-1, true)
    }
}

/** OD-1 byte accounting: bytes received by HTTP downloads and streams, per day, metered / unmetered. */
internal class UsageStore(context: Context) {
    private val prefs = context.getSharedPreferences("pf_data_usage", Context.MODE_PRIVATE)
    private val ledger = DataLedger.decode(prefs.getString(KEY, null))
    private var dirty = false
    val flow = MutableStateFlow(snapshot())

    private fun today(): LocalDate = LocalDate.now(ZoneId.systemDefault())

    private fun snapshot(): DataUsage {
        val d = today()
        val day = ledger.day(d.toEpochDay())
        val month = ledger.range(d.withDayOfMonth(1).toEpochDay(), d.toEpochDay())
        return DataUsage(day.metered, day.unmetered, month.metered, month.unmetered)
    }

    @Synchronized
    fun add(bytes: Long, metered: Boolean) {
        if (bytes <= 0) return
        ledger.add(today().toEpochDay(), metered, bytes)
        dirty = true
        flow.value = snapshot()
    }

    @Synchronized
    fun flush() {
        if (!dirty) return
        ledger.prune(today().toEpochDay())
        prefs.edit().putString(KEY, ledger.encode()).apply()
        dirty = false
    }

    @Synchronized
    fun reset() {
        ledger.clear()
        prefs.edit().remove(KEY).apply()
        dirty = false
        flow.value = snapshot()
    }

    private companion object {
        const val KEY = "ledger"
    }
}
