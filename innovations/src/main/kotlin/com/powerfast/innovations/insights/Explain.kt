package com.powerfast.innovations.insights

/**
 * N-087 / FR-320 — decision trace: a "why?" on everything. Every task state and every automatic decision maps
 * to a reason code with the rule that caused it and its effect; the UI renders the code with Arabic and English
 * texts. [ALL_STATES] must be covered 100% (tested).
 */
object DecisionTrace {
    /** Mirrors com.powerfast.model.DownloadState (kept as text so :innovations has no project dependency). */
    val ALL_STATES = listOf("QUEUED", "PROBING", "RUNNING", "PAUSED", "WAITING_NETWORK", "WAITING_WIFI", "SCHEDULED", "RETRYING", "VERIFYING", "COMPLETED", "FAILED", "CANCELLED")

    enum class Code {
        QUEUE_POSITION, HOST_LIMIT, PARALLEL_LIMIT, PROBING_SIZE, RUNNING_NORMAL, RUNNING_FEWER_CONNECTIONS_HOST_RULE, RUNNING_FEWER_CONNECTIONS_FIX_MEMORY, RUNNING_SPEED_CAPPED_RULE, RUNNING_SPEED_CAPPED_POLITE,
        PAUSED_BY_USER, PAUSED_LOW_SPACE, PAUSED_ROUTE_DOWN, PAUSED_BUNDLE_HARD_LIMIT, PAUSED_BATTERY_RESERVE, PAUSED_THERMAL,
        WAITING_NO_NETWORK, WAITING_CAPTIVE_PORTAL, WAITING_WIFI_RULE, WAITING_NETWORK_LABEL,
        SCHEDULED_TIME, SCHEDULED_DAILY_WINDOW, SCHEDULED_TARIFF_WINDOW, SCHEDULED_DEADLINE_PLAN, SCHEDULED_EXPIRY_ORDER,
        RETRYING_BACKOFF, VERIFYING_HASH, COMPLETED_VERIFIED, COMPLETED_NOT_CHECKED, FAILED_WITH_REASON, CANCELLED_BY_USER, HELD_FOR_APPROVAL, HELD_IN_INBOX, STOPPED_EXPECTATION_MISMATCH,
    }
    /** [rule] names the setting or rule; [effect] is a measured consequence (e.g. saved micro-currency, seconds until start). */
    data class Why(val code: Code, val rule: String?, val args: Map<String, String> = emptyMap())

    data class Facts(val state: String, val waitReason: String? = null, val pausedBy: String? = null, val connections: Int? = null, val defaultConnections: Int? = null, val hostRuleConnections: Int? = null,
        val fixMemoryConnections: Int? = null, val speedCap: Long? = null, val politeCap: Long? = null, val queuePosition: Int? = null, val windowName: String? = null, val windowOpensInMinutes: Int? = null,
        val savingMicro: Long? = null, val scheduledAtMs: Long? = null, val deadlinePlan: Boolean = false, val expiryOrdered: Boolean = false, val retryInSeconds: Long? = null, val failure: String? = null,
        val checksumVerified: Boolean? = null, val networkLabel: String? = null)

    /** Every state returns at least one explanation; RUNNING also explains each automatic limit in force. */
    fun explain(f: Facts): List<Why> {
        val out = ArrayList<Why>()
        when (f.state) {
            "QUEUED" -> out += when (f.waitReason) { "HOST_LIMIT" -> Why(Code.HOST_LIMIT, "maxDownloadsPerHost"); "APPROVAL" -> Why(Code.HELD_FOR_APPROVAL, "familyProfile"); "INBOX" -> Why(Code.HELD_IN_INBOX, "linkInbox")
                "EXPIRY_ORDER" -> Why(Code.SCHEDULED_EXPIRY_ORDER, "expiryAwareQueue"); else -> if (f.queuePosition != null && f.queuePosition > 0) Why(Code.QUEUE_POSITION, "queue", mapOf("position" to f.queuePosition.toString())) else Why(Code.PARALLEL_LIMIT, "maxParallelDownloads") }
            "PROBING" -> out += Why(Code.PROBING_SIZE, null)
            "RUNNING" -> {
                if (f.fixMemoryConnections != null && f.connections == f.fixMemoryConnections) out += Why(Code.RUNNING_FEWER_CONNECTIONS_FIX_MEMORY, "fixMemory", mapOf("connections" to f.connections.toString()))
                else if (f.hostRuleConnections != null && f.connections != null && f.connections <= f.hostRuleConnections && f.connections < (f.defaultConnections ?: Int.MAX_VALUE)) out += Why(Code.RUNNING_FEWER_CONNECTIONS_HOST_RULE, "hostRules", mapOf("connections" to f.connections.toString()))
                if (f.politeCap != null) out += Why(Code.RUNNING_SPEED_CAPPED_POLITE, "politeMode", mapOf("cap" to f.politeCap.toString()))
                if (f.speedCap != null) out += Why(Code.RUNNING_SPEED_CAPPED_RULE, "speedLimit", mapOf("cap" to f.speedCap.toString()))
                if (out.isEmpty()) out += Why(Code.RUNNING_NORMAL, null) }
            "PAUSED" -> out += when (f.waitReason ?: f.pausedBy) { "LOW_SPACE" -> Why(Code.PAUSED_LOW_SPACE, "lowSpaceThreshold"); "ROUTE_DOWN" -> Why(Code.PAUSED_ROUTE_DOWN, "routePolicy"); "BUNDLE_LIMIT" -> Why(Code.PAUSED_BUNDLE_HARD_LIMIT, "bundleHardLimit")
                "BATTERY" -> Why(Code.PAUSED_BATTERY_RESERVE, "batteryReserve"); "THERMAL" -> Why(Code.PAUSED_THERMAL, "thermalBackOff"); "MISMATCH" -> Why(Code.STOPPED_EXPECTATION_MISMATCH, "expectationAlarm"); else -> Why(Code.PAUSED_BY_USER, null) }
            "WAITING_NETWORK" -> out += when (f.waitReason) { "CAPTIVE_PORTAL" -> Why(Code.WAITING_CAPTIVE_PORTAL, null); "NETWORK_LABEL" -> Why(Code.WAITING_NETWORK_LABEL, "networkLabels", mapOf("label" to (f.networkLabel ?: ""))); else -> Why(Code.WAITING_NO_NETWORK, null) }
            "WAITING_WIFI" -> out += Why(Code.WAITING_WIFI_RULE, "networkRule")
            "SCHEDULED" -> out += when {
                f.windowName != null -> Why(Code.SCHEDULED_TARIFF_WINDOW, "tariffWindow", buildMap { put("window", f.windowName); f.windowOpensInMinutes?.let { put("minutes", it.toString()) }; f.savingMicro?.let { put("saving_micro", it.toString()) } })
                f.deadlinePlan -> Why(Code.SCHEDULED_DEADLINE_PLAN, "deadlinePlanner")
                f.waitReason == "OUTSIDE_WINDOW" -> Why(Code.SCHEDULED_DAILY_WINDOW, "dailyWindow")
                else -> Why(Code.SCHEDULED_TIME, "schedule", f.scheduledAtMs?.let { mapOf("at_ms" to it.toString()) } ?: emptyMap()) }
            "RETRYING" -> out += Why(Code.RETRYING_BACKOFF, "autoRetry", f.retryInSeconds?.let { mapOf("seconds" to it.toString()) } ?: emptyMap())
            "VERIFYING" -> out += Why(Code.VERIFYING_HASH, null)
            "COMPLETED" -> out += Why(if (f.checksumVerified == true) Code.COMPLETED_VERIFIED else Code.COMPLETED_NOT_CHECKED, null)
            "FAILED" -> out += Why(Code.FAILED_WITH_REASON, null, mapOf("failure" to (f.failure ?: "UNKNOWN")))
            "CANCELLED" -> out += Why(Code.CANCELLED_BY_USER, null)
            else -> out += Why(Code.FAILED_WITH_REASON, null, mapOf("failure" to "UNKNOWN_STATE"))
        }
        return out
    }

    /** One sentence per setting on its effect on data and battery (keys = Settings fields); the UI maps codes to ar/en text. */
    val SETTING_EFFECTS: Map<String, Pair<String, String>> = mapOf(
        "defaultConnections" to ("data_same" to "battery_more_with_more_connections"), "maxParallelDownloads" to ("data_same" to "battery_more"), "networkRule" to ("data_saved_on_mobile" to "battery_same"),
        "globalSpeedLimitBytesPerSecond" to ("data_same" to "battery_longer_radio_time"), "autoRetry" to ("data_may_repeat_small" to "battery_more_on_bad_lines"), "dailyWindow" to ("data_cheaper_in_window" to "battery_same"),
        "lowSpaceThresholdBytes" to ("data_protected_from_waste" to "battery_same"), "proxy" to ("data_same" to "battery_slightly_more"), "exactAlarms" to ("data_same" to "battery_negligible"))
}

/**
 * N-038 / FR-376 — fix memory per host: remember which fix worked for a host and apply it next time, telling the user.
 * No fix ever weakens TLS, bypasses a login or changes identity to evade a block; the list is closed.
 */
class FixMemory {
    enum class Fix { FEWER_CONNECTIONS, SINGLE_CONNECTION, REFRESH_LINK, SEND_REFERER, WAIT_AND_RETRY, BROWSER_USER_AGENT, SLOWER_REQUESTS }
    data class Record(val fix: Fix, val successes: Int, val failures: Int, val lastUsedMs: Long)
    private val byHost = HashMap<String, MutableMap<String, MutableMap<Fix, Record>>>() // host -> error -> fix -> record

    /** Ordered suggestions for an error kind (FailureKind name or "HTTP_<code>"). */
    fun candidates(error: String): List<Fix> = when (error) {
        "HTTP_429", "HTTP_503" -> listOf(Fix.FEWER_CONNECTIONS, Fix.SLOWER_REQUESTS, Fix.WAIT_AND_RETRY, Fix.SINGLE_CONNECTION)
        "HTTP_403" -> listOf(Fix.REFRESH_LINK, Fix.SEND_REFERER, Fix.BROWSER_USER_AGENT, Fix.FEWER_CONNECTIONS)
        "HTTP_410", "HTTP_401", "LINK_EXPIRED" -> listOf(Fix.REFRESH_LINK)
        "HTTP_416", "SIZE_CHANGED" -> listOf(Fix.REFRESH_LINK, Fix.SINGLE_CONNECTION)
        "NETWORK" -> listOf(Fix.WAIT_AND_RETRY, Fix.FEWER_CONNECTIONS, Fix.SINGLE_CONNECTION)
        else -> listOf(Fix.WAIT_AND_RETRY)
    }
    fun onResult(host: String, error: String, fix: Fix, worked: Boolean, nowMs: Long) {
        val m = byHost.getOrPut(host.lowercase()) { HashMap() }.getOrPut(error) { HashMap() }; val r = m[fix] ?: Record(fix, 0, 0, nowMs)
        m[fix] = if (worked) r.copy(successes = r.successes + 1, lastUsedMs = nowMs) else r.copy(failures = r.failures + 1, lastUsedMs = nowMs)
    }
    data class Suggestion(val fix: Fix, val remembered: Boolean, val successes: Int)
    /** The remembered fix (most successes, more successes than failures) first; then the untried candidates. */
    fun suggest(host: String, error: String): List<Suggestion> {
        val known = byHost[host.lowercase()]?.get(error) ?: emptyMap()
        val good = known.values.filter { it.successes > it.failures }.sortedWith(compareByDescending<Record> { it.successes }.thenByDescending { it.lastUsedMs }).map { Suggestion(it.fix, true, it.successes) }
        val bad = known.values.filter { it.successes <= it.failures && it.failures >= 2 }.map { it.fix }.toSet()
        return good + candidates(error).filter { c -> good.none { it.fix == c } && c !in bad }.map { Suggestion(it, false, 0) }
    }
    /** Applied silently-but-announced on the next task for this host: the proactive fix, if one is well proven (≥2 successes). */
    fun proactive(host: String): Suggestion? = byHost[host.lowercase()]?.values?.flatMap { it.values }?.filter { it.successes >= 2 && it.successes > it.failures && it.fix in setOf(Fix.FEWER_CONNECTIONS, Fix.SINGLE_CONNECTION, Fix.SEND_REFERER, Fix.SLOWER_REQUESTS) }
        ?.maxByOrNull { it.successes }?.let { Suggestion(it.fix, true, it.successes) }
    fun export(): List<List<String>> = byHost.flatMap { (h, m) -> m.flatMap { (e, f) -> f.values.map { listOf(h, e, it.fix.name, it.successes.toString(), it.failures.toString(), it.lastUsedMs.toString()) } } }
    fun import(rows: List<List<String>>) { for (r in rows) runCatching { byHost.getOrPut(r[0]) { HashMap() }.getOrPut(r[1]) { HashMap() }[Fix.valueOf(r[2])] = Record(Fix.valueOf(r[2]), r[3].toInt(), r[4].toInt(), r[5].toLong()) } }
    fun forget(host: String) { byHost.remove(host.lowercase()) }
}

/** N-041 — "why is it slow?" bottleneck explainer. Names ONE bottleneck from measurable facts and one plain step. */
object SlowExplainer {
    enum class Bottleneck { OWN_RULE, THERMAL, WIFI_SIGNAL, SERVER_LIMIT, HOME_LINE, SHARED_LINE, NOT_SLOW, UNKNOWN }
    data class Facts(val taskBps: Long, val connections: Int, val perConnectionBps: List<Long>, val speedLimitBps: Long?, val politeCapBps: Long?, val thermalThrottled: Boolean,
        val wifiRssiDbm: Int?, val linkDownstreamBps: Long?, val otherTasksBps: Long, val recentBestBpsOnNetwork: Long?, val latencyMs: Long?, val baselineLatencyMs: Long?, val serverSentRetryAfterOr429: Boolean = false)
    data class Answer(val bottleneck: Bottleneck, val stepCode: String)

    fun explain(f: Facts): Answer {
        val total = f.taskBps + f.otherTasksBps
        val cap = listOfNotNull(f.speedLimitBps, f.politeCapBps).minOrNull()
        if (cap != null && f.taskBps >= cap * 85 / 100) return Answer(Bottleneck.OWN_RULE, if (f.politeCapBps == cap) "polite_mode_is_on" else "raise_speed_limit")
        if (f.thermalThrottled) return Answer(Bottleneck.THERMAL, "let_phone_cool")
        if (f.wifiRssiDbm != null && f.wifiRssiDbm <= -78) return Answer(Bottleneck.WIFI_SIGNAL, "move_closer_to_router")
        if (f.linkDownstreamBps != null && total >= f.linkDownstreamBps * 80 / 100) return Answer(Bottleneck.HOME_LINE, "line_is_full")
        if (f.latencyMs != null && f.baselineLatencyMs != null && f.latencyMs >= f.baselineLatencyMs + 100) return Answer(Bottleneck.SHARED_LINE, "others_use_the_line")
        if (f.serverSentRetryAfterOr429) return Answer(Bottleneck.SERVER_LIMIT, "fewer_connections")
        val best = f.recentBestBpsOnNetwork
        if (best != null && total < best / 2) {
            // The line carried more recently: the server is the limit when every connection sits at a similar low rate.
            val pc = f.perConnectionBps.filter { it > 0 }
            if (pc.size >= 2) { val avg = pc.average(); if (pc.all { Math.abs(it - avg) <= avg * 0.25 }) return Answer(Bottleneck.SERVER_LIMIT, "server_limits_each_connection") }
            return Answer(Bottleneck.SERVER_LIMIT, "try_mirror_or_later")
        }
        if (best != null && total >= best * 80 / 100) return Answer(Bottleneck.NOT_SLOW, "this_is_the_usual_speed")
        return Answer(Bottleneck.UNKNOWN, "run_connection_test")
    }
}

/** N-037 — failure-risk forecast from the phone's own history. A smoothed frequency model: transparent and tiny. */
class RiskForecast {
    data class Outcome(val host: String, val hour: Int, val network: String, val sizeBucket: Int, val completed: Boolean)
    private val stats = HashMap<String, IntArray>() // key -> [ok, failed]
    private fun bump(k: String, ok: Boolean) { val a = stats.getOrPut(k) { IntArray(2) }; if (ok) a[0]++ else a[1]++ }
    fun sizeBucket(bytes: Long?): Int = when { bytes == null -> 0; bytes < 10_000_000 -> 1; bytes < 100_000_000 -> 2; bytes < 1_000_000_000 -> 3; else -> 4 }
    fun record(o: Outcome) { bump("h:" + o.host, o.completed); bump("t:" + o.hour, o.completed); bump("n:" + o.network, o.completed); bump("s:" + o.sizeBucket, o.completed); bump("*", o.completed) }

    data class Forecast(val failureRisk: Double, val samples: Int, val worstFactor: String?, val alternatives: List<String>)
    /**
     * Risk = weighted mean of per-factor failure rates (Laplace-smoothed towards the overall rate). Also raises the
     * risk to 1.0 when the task cannot physically finish before the link/bundle/power window ends ([secondsNeeded] > [secondsAvailable]).
     */
    fun forecast(host: String, hour: Int, network: String, bytes: Long?, secondsNeeded: Long? = null, secondsAvailable: Long? = null, hasMirror: Boolean = false, hasSmallerVariant: Boolean = false): Forecast {
        val all = stats["*"] ?: IntArray(2); val n = all[0] + all[1]; val base = if (n == 0) 0.2 else all[1].toDouble() / n
        var sum = 0.0; var wsum = 0.0; var worst: String? = null; var worstRate = -1.0
        for ((k, w) in listOf("h:$host" to 3.0, "t:$hour" to 1.0, "n:$network" to 2.0, "s:${sizeBucket(bytes)}" to 1.0)) { val a = stats[k] ?: continue
            val m = a[0] + a[1]; val rate = (a[1] + 2 * base) / (m + 2); val weight = w * minOf(1.0, m / 5.0); sum += rate * weight; wsum += weight
            if (m >= 3 && rate > worstRate) { worstRate = rate; worst = k.substringBefore(':') } }
        var risk = if (wsum == 0.0) base else sum / wsum
        val wontFit = secondsNeeded != null && secondsAvailable != null && secondsNeeded > secondsAvailable
        if (wontFit) { risk = 1.0; worst = "window" }
        val alts = ArrayList<String>()
        if (risk >= 0.7) { if (wontFit || worst == "t") alts += "another_window"; if (hasMirror) alts += "mirror"; if (hasSmallerVariant) alts += "smaller_variant"; if (worst == "n") alts += "another_network"; if (alts.isEmpty()) alts += "another_window" }
        return Forecast(risk, n, if (risk >= 0.5) worst else null, alts)
    }
}
