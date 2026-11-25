package com.powerfast.parity.notify

/**
 * Notification preferences and the decisions made from them (C-0149, C-0150, C-0152, C-0153, C-0154, C-0156,
 * C-0158, C-0163, C-0167, C-0168, C-0183, C-0187, TDM-0058, S-0003). Android channels remain the user's master
 * switch; these are the app's own finer rules.
 */
enum class NotifyEvent { PROGRESS, PENDING, COMPLETED, FAILED, QUEUE_STARTED, QUEUE_STOPPED, ACTION_REQUIRED, POST_PROCESS_FAILED, READY_TO_PLAY }
enum class NotifyStyle { VISUAL_AND_SOUND, VISUAL_ONLY, SOUND_ONLY }
enum class TapAction { OPEN_APP, OPEN_DETAILS, OPEN_FILE, OPEN_FOLDER, NOTHING }

data class NotifyPrefs(
    val enabled: Set<NotifyEvent> = setOf(NotifyEvent.PROGRESS, NotifyEvent.COMPLETED, NotifyEvent.FAILED, NotifyEvent.ACTION_REQUIRED, NotifyEvent.POST_PROCESS_FAILED),
    val style: NotifyStyle = NotifyStyle.VISUAL_AND_SOUND,
    val sounds: Map<NotifyEvent, String> = emptyMap(),     // event -> sound URI; missing = default sound
    val vibrate: Boolean = true,
    val hideProgressWhenScreenOff: Boolean = false,
    val updateIntervalMillis: Long = 1000,
    val launcherBadge: Boolean = true,
    val tapAction: TapAction = TapAction.OPEN_APP,
    val completionDialog: Boolean = false,
    val confirmBeforeDownload: Boolean = true,
    val thumbnails: Boolean = true,
    val shareActionOnCompletion: Boolean = true,
) {
    companion object {
        const val MIN_INTERVAL = 500L
        const val MAX_INTERVAL = 10_000L
        val soundEvents = listOf(NotifyEvent.COMPLETED, NotifyEvent.FAILED, NotifyEvent.QUEUE_STARTED, NotifyEvent.QUEUE_STOPPED)

        fun decode(text: String?): NotifyPrefs {
            val m = text?.lines()?.mapNotNull { l -> l.indexOf('=').takeIf { it > 0 }?.let { l.substring(0, it) to l.substring(it + 1) } }?.toMap() ?: return NotifyPrefs()
            val d = NotifyPrefs()
            fun b(k: String, def: Boolean) = m[k]?.let { it == "1" } ?: def
            return NotifyPrefs(
                enabled = m["enabled"]?.split(',')?.mapNotNull { runCatching { NotifyEvent.valueOf(it) }.getOrNull() }?.toSet() ?: d.enabled,
                style = m["style"]?.let { runCatching { NotifyStyle.valueOf(it) }.getOrNull() } ?: d.style,
                sounds = m.filterKeys { it.startsWith("sound.") }.mapNotNull { (k, v) -> runCatching { NotifyEvent.valueOf(k.removePrefix("sound.")) }.getOrNull()?.let { it to v } }.toMap(),
                vibrate = b("vibrate", d.vibrate), hideProgressWhenScreenOff = b("hideScreenOff", d.hideProgressWhenScreenOff),
                updateIntervalMillis = (m["interval"]?.toLongOrNull() ?: d.updateIntervalMillis).coerceIn(MIN_INTERVAL, MAX_INTERVAL),
                launcherBadge = b("badge", d.launcherBadge),
                tapAction = m["tap"]?.let { runCatching { TapAction.valueOf(it) }.getOrNull() } ?: d.tapAction,
                completionDialog = b("completionDialog", d.completionDialog), confirmBeforeDownload = b("confirm", d.confirmBeforeDownload),
                thumbnails = b("thumbnails", d.thumbnails), shareActionOnCompletion = b("share", d.shareActionOnCompletion),
            )
        }
    }

    fun encode(): String = buildString {
        fun b(v: Boolean) = if (v) "1" else "0"
        append("enabled=").append(enabled.joinToString(",") { it.name }).append('\n')
        append("style=").append(style.name).append('\n')
        for ((e, u) in sounds) append("sound.").append(e.name).append('=').append(u.replace('\n', ' ')).append('\n')
        append("vibrate=").append(b(vibrate)).append('\n').append("hideScreenOff=").append(b(hideProgressWhenScreenOff)).append('\n')
        append("interval=").append(updateIntervalMillis).append('\n').append("badge=").append(b(launcherBadge)).append('\n')
        append("tap=").append(tapAction.name).append('\n').append("completionDialog=").append(b(completionDialog)).append('\n')
        append("confirm=").append(b(confirmBeforeDownload)).append('\n').append("thumbnails=").append(b(thumbnails)).append('\n').append("share=").append(b(shareActionOnCompletion))
    }
}

object NotifyRules {
    data class Decision(val show: Boolean, val sound: Boolean, val vibrate: Boolean, val soundUri: String?)

    /** PROGRESS never makes a sound. ACTION_REQUIRED is always shown: the user must be able to see why downloads stopped. */
    fun decide(p: NotifyPrefs, event: NotifyEvent, screenOn: Boolean = true): Decision {
        val wanted = event in p.enabled || event == NotifyEvent.ACTION_REQUIRED
        if (!wanted) return Decision(false, false, false, null)
        if (event == NotifyEvent.PROGRESS) return Decision(!(p.hideProgressWhenScreenOff && !screenOn), false, false, null)
        val visual = p.style != NotifyStyle.SOUND_ONLY || event == NotifyEvent.ACTION_REQUIRED
        val sound = p.style != NotifyStyle.VISUAL_ONLY && event != NotifyEvent.PENDING
        return Decision(visual, sound, sound && p.vibrate, if (sound) p.sounds[event] else null)
    }

    /** Progress updates are throttled to the chosen interval (C-0154); a state change always passes. */
    fun shouldUpdate(p: NotifyPrefs, lastUpdateMillis: Long, nowMillis: Long, stateChanged: Boolean): Boolean =
        stateChanged || nowMillis - lastUpdateMillis >= p.updateIntervalMillis.coerceIn(NotifyPrefs.MIN_INTERVAL, NotifyPrefs.MAX_INTERVAL)

    /** Tap target (TDM-0058); a file that is not finished falls back to its details. */
    fun tapTarget(p: NotifyPrefs, completed: Boolean): TapAction = when (p.tapAction) {
        TapAction.OPEN_FILE, TapAction.OPEN_FOLDER -> if (completed) p.tapAction else TapAction.OPEN_DETAILS
        else -> p.tapAction
    }

    /** Sound picker search (C-0163): filters titles by words, any order, case-insensitive. */
    fun searchSounds(titles: List<Pair<String, String>>, query: String): List<Pair<String, String>> {
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return if (words.isEmpty()) titles else titles.filter { t -> words.all { t.first.lowercase().contains(it) } }
    }

    /** Post-download failure kinds that get their own notification (S-0003). */
    enum class PostFailure { MOVE_FAILED, CHECKSUM_MISMATCH, EXTRACTION_FAILED, CONVERSION_FAILED, RENAME_FAILED }
}

/** Large-file alert (B-0631) and the system's recommended mobile-data size as an advisory default (R-0108). */
object LargeFileAlert {
    enum class Advice { NONE, LARGE_FILE, LARGE_ON_MOBILE, NOT_ENOUGH_SPACE }
    fun advise(sizeBytes: Long?, thresholdBytes: Long?, onMetered: Boolean, mobileRecommendedBytes: Long?, freeBytes: Long?): Advice {
        if (sizeBytes == null) return Advice.NONE
        if (freeBytes != null && sizeBytes > freeBytes) return Advice.NOT_ENOUGH_SPACE
        if (onMetered && mobileRecommendedBytes != null && mobileRecommendedBytes > 0 && sizeBytes > mobileRecommendedBytes) return Advice.LARGE_ON_MOBILE
        if (thresholdBytes != null && thresholdBytes > 0 && sizeBytes >= thresholdBytes) return if (onMetered) Advice.LARGE_ON_MOBILE else Advice.LARGE_FILE
        return Advice.NONE
    }
}
