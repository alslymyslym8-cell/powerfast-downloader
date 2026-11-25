package com.powerfast.plugins.rules

import com.powerfast.discovery.util.Json

/**
 * Declarative event rules: the product's answer to "event scripts" (FR-369, FR-370; B-0660…B-0666).
 * A rule is data — trigger, conditions, actions. Nothing here evaluates JavaScript or starts a
 * program: downloaded files are never executed and a rule cannot name a command to run.
 */
enum class EventType(val wire: String) {
    DOWNLOAD_ADDED("download.added"), DOWNLOAD_STARTED("download.started"), DOWNLOAD_PAUSED("download.paused"),
    DOWNLOAD_COMPLETED("download.completed"), DOWNLOAD_FAILED("download.failed"), DOWNLOAD_REMOVED("download.removed"),
    PACKAGE_COMPLETED("package.completed"), QUEUE_EMPTY("queue.empty"),
    EXTRACTION_FINISHED("extraction.finished"), EXTRACTION_FAILED("extraction.failed"), CRAWL_FINISHED("crawler.finished"),
    NETWORK_RECONNECTED("network.reconnected"), CAPTCHA_REQUIRED("captcha.required"),
    TIMER("timer"), API_CALL("api.call"), CUSTOM_BUTTON("button"),
}

enum class Op { EQ, NE, CONTAINS, STARTS_WITH, ENDS_WITH, GLOB, GT, LT, IN, EXISTS }

data class Condition(val field: String, val op: Op, val value: String)

enum class ActionType(val wire: String) {
    WEBHOOK("webhook"), NOTIFY("notify"), ADD_TAG("addTag"), MOVE_TO_FOLDER("moveToFolder"), SET_PRIORITY("setPriority"),
    PAUSE_QUEUE("pauseQueue"), RESUME_QUEUE("resumeQueue"), RETRY("retry"), VERIFY_CHECKSUM("verifyChecksum"),
    REMOVE_FROM_LIST("removeFromList"), OFFER_OPEN("offerOpen"),
}

data class Action(val type: ActionType, val params: Map<String, String>)

data class Rule(
    val id: String,
    val name: String,
    val enabled: Boolean,
    val trigger: EventType,
    /** For [EventType.TIMER]: minutes between runs; for [EventType.CUSTOM_BUTTON]: the button id. */
    val triggerArg: String?,
    val conditions: List<Condition>,
    val actions: List<Action>,
)

/** An event as rules see it: flat string fields. The host fills it from redacted task data. */
data class Event(val type: EventType, val fields: Map<String, String>, val arg: String? = null)

/** An action with its templates filled in, for the host to carry out. */
data class ActionRequest(val ruleId: String, val type: ActionType, val params: Map<String, String>)

class RuleException(message: String) : Exception(message)

object RuleParser {
    const val MAX_RULES = 200
    private val ID = Regex("^[A-Za-z0-9_.-]{1,64}$")
    private val FIELD = Regex("^[a-zA-Z][a-zA-Z0-9_.]{0,39}$")

    fun parse(json: String): List<Rule> {
        val root = try { Json.parse(json) } catch (e: Exception) { throw RuleException("rules are not valid JSON") }
        val list = (root as? Map<*, *>)?.get("rules") as? List<*> ?: root as? List<*> ?: throw RuleException("expected a list of rules")
        if (list.size > MAX_RULES) throw RuleException("more than $MAX_RULES rules")
        val seen = HashSet<String>()
        return list.map { r ->
            val m = r as? Map<*, *> ?: throw RuleException("a rule must be an object")
            val id = (m["id"] as? String)?.takeIf { ID.matches(it) } ?: throw RuleException("rule without a valid id")
            if (!seen.add(id)) throw RuleException("rule id '$id' is used twice")
            val trigger = EventType.entries.firstOrNull { it.wire == m["on"] } ?: throw RuleException("rule '$id': unknown event '${m["on"]}'")
            val arg = m["arg"]?.toString()
            if (trigger == EventType.TIMER && (arg?.toIntOrNull() ?: 0) !in 1..10080) throw RuleException("rule '$id': timer needs minutes 1..10080")
            val conditions = (m["if"] as? List<*>).orEmpty().map { c ->
                val cm = c as? Map<*, *> ?: throw RuleException("rule '$id': bad condition")
                val field = (cm["field"] as? String)?.takeIf { FIELD.matches(it) } ?: throw RuleException("rule '$id': bad condition field")
                val op = Op.entries.firstOrNull { it.name.equals((cm["op"] as? String)?.replace("-", "_"), ignoreCase = true) }
                    ?: throw RuleException("rule '$id': unknown operator '${cm["op"]}'")
                Condition(field, op, cm["value"]?.toString() ?: "")
            }
            val actions = (m["do"] as? List<*>).orEmpty().map { a ->
                val am = a as? Map<*, *> ?: throw RuleException("rule '$id': bad action")
                val type = ActionType.entries.firstOrNull { it.wire == am["action"] }
                    ?: throw RuleException("rule '$id': unknown action '${am["action"]}' (rules cannot run programs or scripts)")
                Action(type, am.entries.filter { it.key != "action" && it.key is String }.associate { it.key as String to it.value.toString() })
            }
            if (actions.isEmpty() || actions.size > 10) throw RuleException("rule '$id' needs 1..10 actions")
            Rule(id, m["name"] as? String ?: id, m["enabled"] != false, trigger, arg, conditions, actions)
        }
    }
}

object RuleEngine {
    fun matches(c: Condition, fields: Map<String, String>): Boolean {
        val v = fields[c.field]
        if (c.op == Op.EXISTS) return (v != null) == (c.value != "false")
        if (v == null) return c.op == Op.NE
        return when (c.op) {
            Op.EQ -> v.equals(c.value, ignoreCase = true)
            Op.NE -> !v.equals(c.value, ignoreCase = true)
            Op.CONTAINS -> v.contains(c.value, ignoreCase = true)
            Op.STARTS_WITH -> v.startsWith(c.value, ignoreCase = true)
            Op.ENDS_WITH -> v.endsWith(c.value, ignoreCase = true)
            Op.GLOB -> glob(c.value.lowercase(), v.lowercase())
            Op.GT -> (v.toDoubleOrNull() ?: return false) > (c.value.toDoubleOrNull() ?: return false)
            Op.LT -> (v.toDoubleOrNull() ?: return false) < (c.value.toDoubleOrNull() ?: return false)
            Op.IN -> c.value.split(',').any { it.trim().equals(v, ignoreCase = true) }
            Op.EXISTS -> true
        }
    }

    /** Linear-time glob with * and ? (no regular expressions from untrusted rules: no ReDoS). */
    fun glob(pattern: String, text: String): Boolean {
        var p = 0; var t = 0; var star = -1; var mark = 0
        while (t < text.length) {
            if (p < pattern.length && (pattern[p] == '?' || pattern[p] == text[t])) { p++; t++ }
            else if (p < pattern.length && pattern[p] == '*') { star = p++; mark = t }
            else if (star >= 0) { p = star + 1; t = ++mark }
            else return false
        }
        while (p < pattern.length && pattern[p] == '*') p++
        return p == pattern.length
    }

    /** Fills {field} placeholders. Unknown fields become empty; no expression evaluation. */
    fun template(text: String, fields: Map<String, String>, escape: (String) -> String = { it }): String =
        Regex("\\{([a-zA-Z][a-zA-Z0-9_.]{0,39})\\}").replace(text) { escape(fields[it.groupValues[1]] ?: "") }

    fun evaluate(rules: List<Rule>, event: Event): List<ActionRequest> = rules
        .filter { it.enabled && it.trigger == event.type }
        .filter { it.trigger != EventType.CUSTOM_BUTTON || it.triggerArg == event.arg }
        .filter { r -> r.conditions.all { matches(it, event.fields) } }
        .flatMap { r -> r.actions.map { a -> ActionRequest(r.id, a.type, a.params.mapValues { (k, v) -> if (k == "url" || k == "secretRef") v else template(v, event.fields) }) } }

    /** Timer rules that are due, given when each last ran (epoch minutes). */
    fun dueTimers(rules: List<Rule>, lastRunMinute: Map<String, Long>, nowMinute: Long): List<Rule> = rules.filter { r ->
        r.enabled && r.trigger == EventType.TIMER && nowMinute - (lastRunMinute[r.id] ?: Long.MIN_VALUE / 2) >= (r.triggerArg?.toLongOrNull() ?: Long.MAX_VALUE)
    }
}
