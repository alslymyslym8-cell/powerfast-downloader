package com.powerfast.rules

import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpRequest
import com.powerfast.r3.common.Json
import com.powerfast.r3.common.Urls

enum class EventType { ADDED, STARTED, COMPLETED, FAILED, QUEUE_FINISHED, EXTRACTED, LINK_CAPTURED, FEED_ITEM }

data class DownloadEvent(
    val type: EventType,
    val fileName: String = "",
    val url: String = "",
    val sizeBytes: Long? = null,
    val folder: String = "",
    val category: String? = null,
    val tags: List<String> = emptyList(),
    val failure: String? = null,
    /** The user stopped the task by hand: completion hooks are skipped (B-0652). */
    val stoppedByUser: Boolean = false,
    val atMillis: Long = 0,
)

/**
 * What a hook may do. The list is closed on purpose: there is no "run a program" and no "open the file
 * automatically" — a downloaded file is never executed (B-0651 is offered only as a notification action the
 * user taps). Webhooks cover push services (B-0656: ntfy, Gotify, generic JSON), user HTTP endpoints (S-0070)
 * and third-party notification relays (C-0192).
 */
enum class HookAction { NOTIFY, WEBHOOK_JSON, WEBHOOK_NTFY, WEBHOOK_GOTIFY, MOVE_TO_FOLDER, COPY_TO_FOLDER, ADD_TAG, PLAY_SOUND, OFFER_OPEN }

data class Hook(
    val name: String,
    val on: Set<EventType>,
    val action: HookAction,
    /** Webhook URL (https; http only for private addresses), folder, tag or sound name, by [action]. */
    val target: String = "",
    val conditions: List<Condition> = emptyList(),
    val enabled: Boolean = true,
    /** Sent as the Authorization header of a webhook; kept encrypted by the app and never logged. */
    val secret: String? = null,
    /** Include the full download URL in webhook payloads. Off by default: URLs can carry tokens. */
    val includeFullUrl: Boolean = false,
) {
    override fun toString(): String = "Hook($name, $on, $action, target=${if (action.name.startsWith("WEBHOOK")) Urls.redact(target) else target})"
}

sealed class HookEffect {
    data class Notify(val title: String, val text: String) : HookEffect()
    data class Move(val folder: String, val copy: Boolean) : HookEffect()
    data class Tag(val tag: String) : HookEffect()
    data class Sound(val name: String) : HookEffect()
    /** A notification button "Open"; never opened by the app itself, and not offered for program files. */
    data class OfferOpen(val fileName: String) : HookEffect()
    data class Webhook(val request: HttpRequest) : HookEffect() { override fun toString(): String = "Webhook(${Urls.redact(request.url)})" }
    data class Refused(val hook: String, val reason: String) : HookEffect()
}

object Hooks {
    /** Webhook targets: https anywhere; plain http only to loopback / private ranges (a home server). */
    fun webhookTargetProblem(url: String): String? {
        val u = Urls.parse(url) ?: return "not a valid address"
        val host = u.host?.lowercase() ?: return "not a valid address"
        return when (u.scheme.lowercase()) {
            "https" -> null
            "http" -> if (isPrivateHost(host)) null else "plain http is only allowed for addresses on the local network"
            else -> "only http(s) addresses can be called"
        }
    }

    fun isPrivateHost(host: String): Boolean {
        if (host == "localhost" || host.endsWith(".local") || host.endsWith(".lan") || host == "::1" || host == "[::1]") return true
        val p = host.split('.').map { it.toIntOrNull() ?: return false }
        if (p.size != 4) return false
        return p[0] == 10 || p[0] == 127 || (p[0] == 192 && p[1] == 168) || (p[0] == 172 && p[1] in 16..31) || (p[0] == 169 && p[1] == 254)
    }

    fun payload(e: DownloadEvent, includeFullUrl: Boolean): Map<String, Any?> = linkedMapOf(
        "event" to e.type.name, "fileName" to e.fileName, "url" to if (includeFullUrl) e.url else Urls.redact(e.url).takeIf { e.url.isNotEmpty() }, "sizeBytes" to e.sizeBytes,
        "folder" to e.folder, "category" to e.category, "tags" to e.tags, "failure" to e.failure, "time" to e.atMillis, "app" to "PowerFast")

    private fun title(e: DownloadEvent): String = when (e.type) {
        EventType.COMPLETED -> "Download finished"; EventType.FAILED -> "Download failed"; EventType.QUEUE_FINISHED -> "All downloads finished"; EventType.ADDED -> "Download added"
        EventType.STARTED -> "Download started"; EventType.EXTRACTED -> "Archive unpacked"; EventType.LINK_CAPTURED -> "Link captured"; EventType.FEED_ITEM -> "New feed item"
    }

    /** Pure planning: which effects the event causes. The caller performs them ([send] for webhooks). */
    fun plan(hooks: List<Hook>, e: DownloadEvent): List<HookEffect> {
        val facts = LinkFacts(e.url, e.fileName, e.sizeBytes, category = e.category, tags = e.tags.toSet(), addedAtMillis = e.atMillis)
        val out = ArrayList<HookEffect>()
        for (h in hooks) {
            if (!h.enabled || e.type !in h.on) continue
            if (e.stoppedByUser && e.type in setOf(EventType.COMPLETED, EventType.QUEUE_FINISHED, EventType.FAILED)) continue
            if (h.conditions.any { it.match(facts) == null }) continue
            out += when (h.action) {
                HookAction.NOTIFY -> HookEffect.Notify(title(e), e.fileName.ifEmpty { e.failure ?: "" })
                HookAction.MOVE_TO_FOLDER, HookAction.COPY_TO_FOLDER -> {
                    val folder = Templates.expand(h.target, facts, asPath = true)
                    if (folder.isEmpty()) HookEffect.Refused(h.name, "no folder") else HookEffect.Move(folder, h.action == HookAction.COPY_TO_FOLDER)
                }
                HookAction.ADD_TAG -> HookEffect.Tag(Tags.normalize(h.target))
                HookAction.PLAY_SOUND -> HookEffect.Sound(h.target)
                HookAction.OFFER_OPEN -> if (DangerousTypes.assess(e.fileName).level == DangerousTypes.Level.PROGRAM) HookEffect.Refused(h.name, "program files are not offered for opening") else HookEffect.OfferOpen(e.fileName)
                HookAction.WEBHOOK_JSON, HookAction.WEBHOOK_NTFY, HookAction.WEBHOOK_GOTIFY -> {
                    val problem = webhookTargetProblem(h.target)
                    if (problem != null) HookEffect.Refused(h.name, problem) else {
                        val headers = LinkedHashMap<String, String>()
                        h.secret?.takeIf { it.isNotEmpty() }?.let { headers["Authorization"] = if (it.contains(' ')) it else "Bearer $it" }
                        val text = listOf(e.fileName, e.failure).filter { !it.isNullOrEmpty() }.joinToString(" — ")
                        val body = when (h.action) {
                            HookAction.WEBHOOK_NTFY -> { headers["Title"] = title(e); headers["Content-Type"] = "text/plain; charset=utf-8"; headers["Tags"] = if (e.type == EventType.FAILED) "warning" else "white_check_mark"; text.ifEmpty { title(e) } }
                            HookAction.WEBHOOK_GOTIFY -> { headers["Content-Type"] = "application/json"; Json.stringify(mapOf("title" to title(e), "message" to text.ifEmpty { title(e) }, "priority" to if (e.type == EventType.FAILED) 7 else 4)) }
                            else -> { headers["Content-Type"] = "application/json"; Json.stringify(payload(e, h.includeFullUrl)) }
                        }
                        HookEffect.Webhook(HttpRequest(h.target, "POST", headers, body.toByteArray(Charsets.UTF_8)))
                    }
                }
            }
        }
        return out
    }

    /** Sends one webhook; returns the HTTP status or null on a network error. Never throws, never retries on its own. */
    fun send(effect: HookEffect.Webhook, http: HttpClient): Int? = try { http.execute(effect.request).use { it.code } } catch (_: java.io.IOException) { null }
}

/** Dangerous file-type warning (C-0401): shown before a file is opened; nothing is ever opened automatically. */
object DangerousTypes {
    enum class Level { NONE, CAUTION, PROGRAM }
    data class Assessment(val level: Level, val reasons: List<String>)

    private val PROGRAMS = setOf("apk", "apks", "xapk", "apkm", "exe", "msi", "bat", "cmd", "com", "scr", "pif", "ps1", "vbs", "vbe", "js", "jse", "wsf", "wsh", "hta", "jar", "sh", "bash", "run", "bin",
        "deb", "rpm", "dmg", "pkg", "app", "appimage", "lnk", "reg", "cpl", "dll", "so", "dex", "elf", "command", "gadget", "msp", "mst", "scf", "inf")
    private val CAUTION = setOf("docm", "xlsm", "pptm", "dotm", "xlam", "iso", "img", "vhd", "html", "htm", "svg", "chm", "url", "torrent", "zip", "rar", "7z")
    private val BIDI = setOf('‪', '‫', '‭', '‮', '⁦', '⁧', '⁨', '‏', '‎')

    fun assess(fileName: String, mimeType: String? = null): Assessment {
        val reasons = ArrayList<String>()
        val clean = fileName.filter { it !in BIDI }
        if (clean.length != fileName.length && fileName.any { it == '‮' || it == '‭' || it == '⁦' || it == '⁧' }) reasons += "hidden_direction_marks"
        val trimmed = clean.trimEnd(' ', '.')
        if (trimmed.length != clean.length) reasons += "trailing_dots_or_spaces"
        val parts = trimmed.lowercase().split('.')
        val ext = if (parts.size > 1) parts.last() else ""
        var level = when { ext in PROGRAMS -> Level.PROGRAM; ext in CAUTION -> Level.CAUTION; else -> Level.NONE }
        if (level == Level.PROGRAM) reasons += "program_file"
        if (parts.size > 2 && ext in PROGRAMS && parts[parts.size - 2] in setOf("pdf", "doc", "docx", "jpg", "jpeg", "png", "mp4", "mp3", "txt", "zip", "mkv", "xls", "xlsx")) reasons += "double_extension"
        if (Regex("\\s{6,}").containsMatchIn(trimmed) && level == Level.PROGRAM) reasons += "padded_name"
        val m = mimeType?.lowercase() ?: ""
        if (level != Level.PROGRAM && (m == "application/vnd.android.package-archive" || m == "application/x-msdownload" || m == "application/x-dosexec" || m == "application/x-executable" || m == "application/x-sh")) {
            level = Level.PROGRAM; reasons += "type_says_program"
        }
        if ("hidden_direction_marks" in reasons && level == Level.NONE) level = Level.CAUTION
        return Assessment(level, reasons)
    }
}
