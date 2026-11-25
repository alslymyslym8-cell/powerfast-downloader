package com.powerfast.innovations.ux

import com.powerfast.innovations.datacost.TariffWindow

/** N-088 / FR-379 — life-situation setup presets: ≤6 questions about circumstances, not settings. */
object SituationPresets {
    enum class Power { GRID_STABLE, SOLAR, GENERATOR, FREQUENT_CUTS }
    data class Answers(val hasNightBundle: Boolean, val nightStartMinute: Int = 0, val nightEndMinute: Int = 6 * 60, val usesVoucherWifi: Boolean, val power: Power, val lineSharedWithFamily: Boolean,
        val mostlyMobileData: Boolean, val lowStoragePhone: Boolean)
    val QUESTIONS = listOf("night_bundle", "voucher_wifi", "power_source", "shared_line", "mostly_mobile", "low_storage") // ≤ 6

    /** Plain values the app writes into Settings / R5 stores; every choice carries the reason shown on the summary page. */
    data class Setup(val networkRule: String, val defaultConnections: Int, val maxParallelDownloads: Int, val windows: List<TariffWindow>, val politeMode: Boolean, val checkpointIntervalMs: Long,
        val visitModePrompt: Boolean, val captivePortalGuard: Boolean, val bundleLedger: Boolean, val linkInbox: Boolean, val streamingExtraction: Boolean, val lowSpaceThresholdBytes: Long, val heavyWorkOnlyWhenCharging: Boolean, val reasons: Map<String, String>)

    fun setup(a: Answers): Setup {
        val why = LinkedHashMap<String, String>(); val windows = ArrayList<TariffWindow>()
        if (a.hasNightBundle) { windows += TariffWindow("night", "night", a.nightStartMinute, a.nightEndMinute, 0); why["windows"] = "night_bundle" }
        val cuts = a.power != Power.GRID_STABLE
        if (cuts) why["checkpointIntervalMs"] = "power_" + a.power.name.lowercase()
        if (a.lineSharedWithFamily) why["politeMode"] = "shared_line"
        if (a.mostlyMobileData) { why["bundleLedger"] = "mostly_mobile"; why["linkInbox"] = "mostly_mobile" }
        if (a.usesVoucherWifi) { why["visitModePrompt"] = "voucher_wifi"; why["captivePortalGuard"] = "voucher_wifi" }
        if (a.lowStoragePhone) why["streamingExtraction"] = "low_storage"
        return Setup(networkRule = if (a.mostlyMobileData) "ANY" else "WIFI_ONLY".also { why["networkRule"] = "wifi_is_main_connection" }, defaultConnections = if (a.lineSharedWithFamily) 4 else 8,
            maxParallelDownloads = if (a.lineSharedWithFamily || a.mostlyMobileData) 1 else 3, windows = windows, politeMode = a.lineSharedWithFamily, checkpointIntervalMs = if (cuts) 1000 else 2000,
            visitModePrompt = a.usesVoucherWifi, captivePortalGuard = a.usesVoucherWifi, bundleLedger = a.mostlyMobileData || a.hasNightBundle, linkInbox = a.mostlyMobileData, streamingExtraction = a.lowStoragePhone,
            lowSpaceThresholdBytes = if (a.lowStoragePhone) 500L shl 20 else 200L shl 20, heavyWorkOnlyWhenCharging = a.power == Power.SOLAR || a.power == Power.GENERATOR || a.power == Power.FREQUENT_CUTS, reasons = why)
    }
}

/** N-089 — anchored time estimates: "finishes before the night bundle ends" instead of "7 h 12 min left". */
object AnchoredEstimates {
    /** A user-set anchor at a minute of the day (prayer times for a manually chosen city are entered the same way; no location permission). */
    data class Anchor(val id: String, val name: String, val minuteOfDay: Int)
    enum class Relation { BEFORE, AFTER }
    data class Phrase(val relation: Relation, val anchor: Anchor, val minutesApart: Int, val daysAhead: Int)

    /** Nearest anchor to the finish time: BEFORE the next anchor when it is within [nearMinutes], otherwise AFTER the previous one. */
    fun phrase(nowMinuteOfDay: Int, etaMinutes: Long, anchors: List<Anchor>, nearMinutes: Int = 180): Phrase? {
        if (anchors.isEmpty()) return null
        val finish = nowMinuteOfDay + etaMinutes; val day = (finish / 1440).toInt(); val m = (finish % 1440).toInt()
        val next = anchors.map { it to (((it.minuteOfDay - m) % 1440 + 1440) % 1440) }.minByOrNull { it.second }!!
        val prev = anchors.map { it to (((m - it.minuteOfDay) % 1440 + 1440) % 1440) }.minByOrNull { it.second }!!
        return if (next.second <= nearMinutes && next.second <= prev.second * 3 || next.second <= prev.second) Phrase(Relation.BEFORE, next.first, next.second, if (m + next.second >= 1440) day + 1 else day)
        else Phrase(Relation.AFTER, prev.first, prev.second, day)
    }
    /** Will the task finish before [anchor] next occurs? (the correctness check of the GIP criterion). */
    fun finishesBefore(nowMinuteOfDay: Int, etaMinutes: Long, anchor: Anchor): Boolean = etaMinutes <= ((anchor.minuteOfDay - nowMinuteOfDay) % 1440 + 1440) % 1440
}

/** N-092 — one-hand layout independent of text direction. */
object OneHandLayout {
    enum class Hand { RIGHT, LEFT, AUTO }
    enum class Side { START, END }
    /** Physical side of primary actions follows the hand, not the language: maps the hand to the layout-relative side under [rtl]. */
    fun primarySide(hand: Hand, rtl: Boolean): Side = when (hand) { Hand.AUTO -> Side.END; Hand.RIGHT -> if (rtl) Side.START else Side.END; Hand.LEFT -> if (rtl) Side.END else Side.START }
    /** Primary actions must sit in the bottom third: is a control whose centre is at [centerY] of [screenHeight] reachable? */
    fun inThumbZone(centerY: Float, screenHeight: Float): Boolean = centerY >= screenHeight * 2f / 3f
    /** Top-bar actions are moved to a bottom bar in one-hand mode; returns the bottom-bar order from the thumb side outward. */
    fun <T> bottomOrder(actionsByPriority: List<T>, hand: Hand, rtl: Boolean): List<T> = if (primarySide(hand, rtl) == Side.END) actionsByPriority.reversed() else actionsByPriority
}

/** N-093 / FR-379 — adaptive low-end profile with resource labels. */
object LowEndProfile {
    data class Device(val ramMb: Int, val lowRamFlag: Boolean, val cores: Int, val freeStorageMb: Long)
    data class Limits(val lowEnd: Boolean, val historyPageSize: Int, val maxConnections: Int, val maxParallel: Int, val bufferBytes: Int, val thumbnails: Boolean, val animations: Boolean, val maxSegmentsShown: Int)
    fun limits(d: Device): Limits { val low = d.lowRamFlag || d.ramMb <= 2048
        return if (low) Limits(true, 50, 4, 2, 64 * 1024, false, false, 8) else if (d.ramMb <= 4096) Limits(false, 100, 8, 3, 256 * 1024, true, true, 16) else Limits(false, 200, 16, 4, 512 * 1024, true, true, 32) }

    /** Cost label shown next to each optional feature BEFORE it is enabled. Values are estimates and say so. */
    data class Cost(val feature: String, val memoryMb: Int, val batteryImpact: String /* none | low | medium | high */, val storageMb: Int, val estimate: Boolean = true)
    val FEATURE_COSTS = listOf(Cost("browser", 120, "medium", 0), Cost("torrent", 60, "high", 12), Cost("streams", 40, "medium", 3), Cost("offline_share", 8, "medium", 0), Cost("household_page", 8, "medium", 0),
        Cost("library_text_search", 25, "low", 20), Cost("archive_scrub", 10, "medium", 0), Cost("speed_map", 1, "none", 1), Cost("spoken_status", 15, "low", 0))
    fun cost(feature: String) = FEATURE_COSTS.firstOrNull { it.feature == feature }
    /** On a low-end phone heavy features are off by default and warn when their memory cost exceeds the headroom. */
    fun warn(d: Device, feature: String): Boolean { val c = cost(feature) ?: return false; return limits(d).lowEnd && c.memoryMb >= 40 }
    /** Pages a history of [total] items: only [Limits.historyPageSize] are held in memory. */
    fun page(total: Int, page: Int, l: Limits): IntRange { val from = (page * l.historyPageSize).coerceAtMost(total); return from until minOf(total, from + l.historyPageSize) }
}

/** N-094 — zero-data practice mode: a simulated queue that never opens a socket. */
class PracticeMode(seed: Long = 7) {
    data class SimTask(val id: Int, val name: String, val bytes: Long, var done: Long = 0, var state: String = "QUEUED", val window: String? = null)
    private val tasks = ArrayList<SimTask>(); private var clockMs = 0L
    /** Network bytes used by practice mode: constant 0 — nothing here can reach the network (no I/O in this class). */
    val networkBytesUsed: Long get() = 0
    private val rnd = java.util.Random(seed)
    var simulatedSpentBytes = 0L; private set
    var simulatedWastedBytes = 0L; private set

    fun add(name: String, bytes: Long, window: String? = null): SimTask = SimTask(tasks.size + 1, name, bytes, window = window).also { tasks += it }
    fun tasks(): List<SimTask> = tasks.toList()
    fun pause(id: Int) { tasks.firstOrNull { it.id == id && it.state == "RUNNING" }?.state = "PAUSED" }
    fun resume(id: Int) { tasks.firstOrNull { it.id == id && it.state == "PAUSED" }?.state = "QUEUED" }

    /** Advances the simulation. [openWindow] = the window open now; [powerCut] drops unsaved progress (what a checkpoint protects). */
    fun tick(ms: Long, bytesPerSecond: Long, maxParallel: Int = 1, openWindow: String? = null, powerCut: Boolean = false, checkpointBytes: Long = 16L shl 20) {
        clockMs += ms
        for (t in tasks) if (t.state == "RUNNING" && t.window != null && t.window != openWindow) t.state = "SCHEDULED"
        for (t in tasks) if (t.state == "SCHEDULED" && t.window == openWindow) t.state = "QUEUED"
        for (t in tasks) if (t.state == "QUEUED" && t.window != null && t.window != openWindow) t.state = "SCHEDULED"
        var running = tasks.count { it.state == "RUNNING" }
        for (t in tasks) if (t.state == "QUEUED" && running < maxParallel) { t.state = "RUNNING"; running++ }
        val active = tasks.filter { it.state == "RUNNING" }; if (active.isEmpty()) return
        val each = bytesPerSecond * ms / 1000 / active.size
        for (t in active) { val got = minOf(each, t.bytes - t.done); t.done += got; simulatedSpentBytes += got
            if (powerCut && t.done < t.bytes) { val lost = t.done % checkpointBytes; t.done -= lost; simulatedWastedBytes += lost; t.state = "QUEUED" }
            else if (t.done >= t.bytes) t.state = "COMPLETED" }
        if (rnd.nextInt(1000) < 0) Unit
    }
    data class Lesson(val completed: Int, val spentBytes: Long, val wastedBytes: Long, val elapsedMs: Long)
    fun lesson() = Lesson(tasks.count { it.state == "COMPLETED" }, simulatedSpentBytes, simulatedWastedBytes, clockMs)
}

/** N-090 / N-091 — audio-guided mode and spoken status: the text to speak; the platform voice lives in :nearby (Android). */
object SpokenStatus {
    data class Counts(val running: Int, val waiting: Int, val failed: Int, val completedToday: Int, val etaMinutes: Long?)
    /** One short sentence per fact, digits kept as numbers so the system voice reads them in its language. */
    fun sentence(c: Counts, arabic: Boolean): String = if (arabic) buildString {
        append(if (c.running == 0) "لا توجد تنزيلات جارية." else "التنزيلات الجارية: ${c.running}."); if (c.waiting > 0) append(" في الانتظار: ${c.waiting}."); if (c.failed > 0) append(" فشل: ${c.failed}.")
        if (c.completedToday > 0) append(" اكتمل اليوم: ${c.completedToday}."); c.etaMinutes?.let { append(" الوقت المتبقي تقريباً ${it} دقيقة.") } }
    else buildString { append(if (c.running == 0) "No downloads are running." else "Running downloads: ${c.running}."); if (c.waiting > 0) append(" Waiting: ${c.waiting}."); if (c.failed > 0) append(" Failed: ${c.failed}.")
        if (c.completedToday > 0) append(" Completed today: ${c.completedToday}."); c.etaMinutes?.let { append(" About $it minutes left.") } }

    enum class Command { STATUS, PAUSE_ALL, RESUME_ALL, ADD_FROM_CLIPBOARD, UNKNOWN }
    /** Dictated command → action. Only safe, reversible commands; nothing is deleted by voice. */
    fun command(heard: String): Command { val h = com.powerfast.innovations.insights.ArabicText.normalize(heard)
        return when { Regex("(pause|stop|اوقف|توقف|ايقاف)").containsMatchIn(h) -> Command.PAUSE_ALL; Regex("(resume|continue|start|اكمل|استمر|استانف|شغل|ابدا)").containsMatchIn(h) -> Command.RESUME_ALL
            Regex("(status|queue|progress|الحاله|حاله|الطابور|التقدم|كم باقي)").containsMatchIn(h) -> Command.STATUS; Regex("(add|paste|اضف|الصق|نزل الرابط)").containsMatchIn(h) -> Command.ADD_FROM_CLIPBOARD; else -> Command.UNKNOWN } }

    /** Audio-guide pack manifest entry (N-090): step id → clip file inside an "audio-guide" data pack. */
    data class GuideStep(val step: String, val pictogram: String, val clip: String)
    val GUIDE_STEPS = listOf("add_link", "choose_folder", "start", "pause", "resume", "open_file", "share_offline").map { GuideStep(it, "ic_guide_$it", "$it.ogg") }
}
