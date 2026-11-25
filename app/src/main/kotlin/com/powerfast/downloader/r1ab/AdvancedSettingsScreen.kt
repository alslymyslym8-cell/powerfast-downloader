package com.powerfast.downloader.r1ab

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.core.r1ab.Numerals
import com.powerfast.core.r1ab.UserAgents
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.ChoiceDialog
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.downloader.ui.common.currentLocale
import com.powerfast.model.CompletionAction
import com.powerfast.model.EngineOptions
import com.powerfast.model.HostProfile
import com.powerfast.model.SplitMode
import com.powerfast.model.TrickleMode
import java.time.DayOfWeek
import java.time.format.TextStyle
import kotlinx.coroutines.launch

/** A number asked in a dialog; [onValue] gets the parsed number (Arabic-Indic digits accepted). */
private class NumberAsk(val title: String, val initial: Long, val note: String?, val range: LongRange, val onValue: (Long) -> Unit)

private class ChoiceAsk<T>(val title: String, val options: List<Pair<T, String>>, val selected: T, val onSelect: (T) -> Unit)

private class TextAsk(val title: String, val initial: String, val note: String?, val singleLine: Boolean, val validate: (String) -> String?, val onValue: (String) -> Unit)

@Composable
internal fun completionLabel(a: CompletionAction): String = stringResource(
    when (a) {
        CompletionAction.NONE -> R.string.r1ab_complete_none
        CompletionAction.OPEN_FILE -> R.string.r1ab_complete_open_file
        CompletionAction.OPEN_FOLDER -> R.string.r1ab_complete_open_folder
        CompletionAction.REMOVE_FROM_LIST -> R.string.r1ab_complete_remove
    },
)

/** "example.com | 500 | preset:mobile | user | password" — one host per line; "•••" keeps the stored password. */
internal object HostProfileText {
    const val KEEP = "•••"

    fun format(list: List<HostProfile>): String = list.joinToString("\n") { p ->
        listOf(
            p.pattern,
            p.speedLimitBytesPerSecond?.let { (it / 1024).toString() }.orEmpty(),
            p.userAgent.orEmpty(),
            p.username.orEmpty(),
            if (p.password != null) KEEP else "",
        ).joinToString(" | ").trimEnd(' ', '|')
    }

    /** Null when a line has no host. */
    fun parse(text: String, old: List<HostProfile>): List<HostProfile>? {
        val out = ArrayList<HostProfile>()
        for (raw in text.lineSequence()) {
            if (raw.isBlank()) continue
            val f = raw.split('|').map { it.trim() }
            val pattern = f[0].lowercase()
            if (pattern.isEmpty() || pattern.any { it.isWhitespace() || it == '/' }) return null
            val speed = f.getOrNull(1)?.let { Numerals.toLatin(it).toLongOrNull() }?.takeIf { it > 0 }?.times(1024)
            val pass = f.getOrNull(4).orEmpty()
            out += HostProfile(
                pattern = pattern,
                speedLimitBytesPerSecond = speed,
                userAgent = f.getOrNull(2)?.takeIf { it.isNotEmpty() },
                username = f.getOrNull(3)?.takeIf { it.isNotEmpty() },
                password = if (pass == KEEP) old.firstOrNull { it.pattern == pattern }?.password else pass.takeIf { it.isNotEmpty() },
            )
        }
        return out
    }
}

/** Advanced downloading settings (team B rows). Simple mode shows the everyday choices; expert mode shows all. */
@Composable
fun AdvancedSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val o by api.options.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    fun update(f: (EngineOptions) -> EngineOptions) { scope.launch { api.updateOptions(f) } }

    var number by remember { mutableStateOf<NumberAsk?>(null) }
    var choice by remember { mutableStateOf<ChoiceAsk<String>?>(null) }
    var text by remember { mutableStateOf<TextAsk?>(null) }
    var days by remember { mutableStateOf(false) }
    val off = stringResource(R.string.r1ab_off)
    val arabic = o.numerals == "arabic"
    fun n(v: Long): String = Numerals.localize(v.toString(), arabic)
    fun mb(bytes: Long): String = if (bytes <= 0) off else context.getString(R.string.r1ab_value_mb, n(bytes shr 20))

    R1abScaffold(title = stringResource(R.string.r1ab_settings_title), onBack = onBack) {
        SwitchRow(stringResource(R.string.r1ab_expert_mode), o.expertMode, supporting = stringResource(R.string.r1ab_expert_mode_note)) { v -> update { it.copy(expertMode = v) } }
        ClickRow(stringResource(R.string.r1ab_help_title), supporting = stringResource(R.string.r1ab_help_note)) { R1ab.open(context, R1ab.helpIntent(context)) }
        ClickRow(stringResource(R.string.r1ab_forensics_title), supporting = stringResource(R.string.r1ab_forensics_note)) {
            R1ab.open(context, R1ab.screenIntent(context, R1ab.ROUTE_FORENSICS))
        }

        // ---- adding links (B1) ----
        SectionTitle(stringResource(R.string.r1ab_group_capture))
        ClickRow(stringResource(R.string.r1ab_batch_title), supporting = stringResource(R.string.r1ab_batch_note)) { R1ab.open(context, R1ab.batchIntent(context)) }
        SwitchRow(stringResource(R.string.r1ab_quick_add), o.quickAdd, supporting = stringResource(R.string.r1ab_quick_add_note)) { v -> update { it.copy(quickAdd = v, autoAddIntercepted = v) } }
        SwitchRow(stringResource(R.string.r1ab_clipboard), o.clipboardWatch, supporting = stringResource(R.string.r1ab_clipboard_note)) { v -> update { it.copy(clipboardWatch = v) } }
        SwitchRow(stringResource(R.string.r1ab_link_handler), o.linkHandlerEnabled, supporting = stringResource(R.string.r1ab_link_handler_note)) { v -> update { it.copy(linkHandlerEnabled = v) } }

        // ---- network (A3) ----
        SectionTitle(stringResource(R.string.r1ab_group_network))
        val wifiTitle = stringResource(R.string.r1ab_wifi_above)
        val sizeNote = stringResource(R.string.r1ab_size_note)
        ClickRow(wifiTitle, mb(o.wifiAboveBytes), stringResource(R.string.r1ab_wifi_above_note)) {
            number = NumberAsk(wifiTitle, o.wifiAboveBytes shr 20, sizeNote, 0L..1_000_000L) { v -> update { it.copy(wifiAboveBytes = v shl 20) } }
        }
        val mobileSizeTitle = stringResource(R.string.r1ab_mobile_max)
        ClickRow(mobileSizeTitle, mb(o.maxSizeOnMobileBytes), stringResource(R.string.r1ab_mobile_max_note)) {
            number = NumberAsk(mobileSizeTitle, o.maxSizeOnMobileBytes shr 20, sizeNote, 0L..1_000_000L) { v -> update { it.copy(maxSizeOnMobileBytes = v shl 20) } }
        }
        val mobileCapTitle = stringResource(R.string.r1ab_mobile_cap)
        ClickRow(mobileCapTitle, if (o.maxParallelOnMobile == 0) stringResource(R.string.r1ab_same_as_wifi) else n(o.maxParallelOnMobile.toLong()), stringResource(R.string.r1ab_mobile_cap_note)) {
            number = NumberAsk(mobileCapTitle, o.maxParallelOnMobile.toLong(), null, 0L..10L) { v -> update { it.copy(maxParallelOnMobile = v.toInt()) } }
        }
        val uaTitle = stringResource(R.string.r1ab_user_agent)
        val uaDefault = stringResource(R.string.r1ab_ua_default)
        val uaCustom = stringResource(R.string.r1ab_ua_custom)
        val uaLabels = mapOf(
            "mobile" to stringResource(R.string.r1ab_ua_mobile), "desktop" to stringResource(R.string.r1ab_ua_desktop),
            "firefox" to "Firefox", "safari" to "Safari", "curl" to "curl", "wget" to "Wget",
        )
        val uaNow = o.userAgent
        val uaValue = when {
            uaNow == null -> uaDefault
            uaNow.startsWith(UserAgents.PREFIX) -> uaLabels[uaNow.removePrefix(UserAgents.PREFIX)] ?: uaDefault
            else -> uaNow
        }
        ClickRow(uaTitle, uaValue, stringResource(R.string.r1ab_user_agent_note), ltrValue = uaNow != null && !uaNow.startsWith(UserAgents.PREFIX)) {
            val options = listOf("" to uaDefault) + UserAgents.PRESETS.map { (UserAgents.PREFIX + it.id) to (uaLabels[it.id] ?: it.id) } + listOf("custom" to uaCustom)
            choice = ChoiceAsk(uaTitle, options, uaNow ?: "") { v ->
                when (v) {
                    "" -> update { it.copy(userAgent = null) }
                    "custom" -> {
                        text = TextAsk(uaTitle, uaNow?.takeIf { !it.startsWith(UserAgents.PREFIX) }.orEmpty(), null, true, { null }) { t -> update { it.copy(userAgent = t.ifBlank { null }) } }
                    }
                    else -> update { it.copy(userAgent = v) }
                }
            }
        }

        // ---- power and schedule (B6) ----
        SectionTitle(stringResource(R.string.r1ab_group_power))
        SwitchRow(stringResource(R.string.r1ab_only_charging), o.onlyWhenCharging, supporting = stringResource(R.string.r1ab_only_charging_note)) { v -> update { it.copy(onlyWhenCharging = v) } }
        val batteryTitle = stringResource(R.string.r1ab_battery_stop)
        ClickRow(batteryTitle, if (o.pauseBelowBatteryPercent == 0) off else context.getString(R.string.r1ab_value_percent, n(o.pauseBelowBatteryPercent.toLong())), stringResource(R.string.r1ab_battery_stop_note)) {
            number = NumberAsk(batteryTitle, o.pauseBelowBatteryPercent.toLong(), null, 0L..90L) { v -> update { it.copy(pauseBelowBatteryPercent = v.toInt()) } }
        }
        val locale = currentLocale()
        val daysValue = if (o.windowDays.isEmpty()) stringResource(R.string.r1ab_days_all) else o.windowDays.sorted().joinToString("، ") { DayOfWeek.of(it).getDisplayName(TextStyle.SHORT, locale) }
        ClickRow(stringResource(R.string.r1ab_window_days), daysValue, stringResource(R.string.r1ab_window_days_note)) { days = true }
        SwitchRow(stringResource(R.string.r1ab_close_after_stop), o.closeAfterScheduledStop, supporting = stringResource(R.string.r1ab_close_after_stop_note)) { v -> update { it.copy(closeAfterScheduledStop = v) } }

        // ---- after completion (B6) ----
        SectionTitle(stringResource(R.string.r1ab_group_complete))
        val completeTitle = stringResource(R.string.r1ab_on_complete)
        val completeOptions = CompletionAction.entries.map { it.name to completionLabel(it) }
        ClickRow(completeTitle, completionLabel(o.onComplete), stringResource(R.string.r1ab_on_complete_note)) {
            choice = ChoiceAsk(completeTitle, completeOptions, o.onComplete.name) { v -> update { it.copy(onComplete = CompletionAction.valueOf(v)) } }
        }
        SwitchRow(stringResource(R.string.r1ab_sound), o.soundOnComplete) { v -> update { it.copy(soundOnComplete = v) } }
        SwitchRow(stringResource(R.string.r1ab_exit_done), o.exitWhenAllDone, supporting = stringResource(R.string.r1ab_exit_done_note)) { v -> update { it.copy(exitWhenAllDone = v) } }

        // ---- files (B5) ----
        SectionTitle(stringResource(R.string.r1ab_group_files))
        SwitchRow(stringResource(R.string.r1ab_catalog), o.catalogByType, supporting = stringResource(R.string.r1ab_catalog_note)) { v -> update { it.copy(catalogByType = v) } }
        SwitchRow(stringResource(R.string.r1ab_beautify), o.beautifyNames, supporting = stringResource(R.string.r1ab_beautify_note)) { v -> update { it.copy(beautifyNames = v) } }
        val folderTitle = stringResource(R.string.r1ab_default_folder)
        ClickRow(folderTitle, "Download/PowerFast" + if (o.defaultFolder.isEmpty()) "" else "/${o.defaultFolder}", stringResource(R.string.r1ab_default_folder_note), ltrValue = true) {
            text = TextAsk(folderTitle, o.defaultFolder, null, true, { null }) { t -> update { it.copy(defaultFolder = t) } }
        }
        val hashTitle = stringResource(R.string.r1ab_auto_hash)
        ClickRow(hashTitle, when (o.autoHash) { "md5" -> "MD5"; "sha1" -> "SHA-1"; "sha256" -> "SHA-256"; else -> off }, stringResource(R.string.r1ab_auto_hash_note)) {
            choice = ChoiceAsk(hashTitle, listOf("" to off, "md5" to "MD5", "sha1" to "SHA-1", "sha256" to "SHA-256"), o.autoHash ?: "") { v -> update { it.copy(autoHash = v.ifEmpty { null }) } }
        }

        // ---- interface (N-084) ----
        SectionTitle(stringResource(R.string.r1ab_group_interface))
        val numeralsTitle = stringResource(R.string.r1ab_numerals)
        ClickRow(numeralsTitle, if (arabic) "١٢٣" else "123") {
            choice = ChoiceAsk(numeralsTitle, listOf("latin" to "123", "arabic" to "١٢٣"), o.numerals) { v -> update { it.copy(numerals = v) } }
        }

        if (o.expertMode) {
            // ---- engine (A1) ----
            SectionTitle(stringResource(R.string.r1ab_group_engine))
            val splitTitle = stringResource(R.string.r1ab_split_mode)
            val smart = stringResource(R.string.r1ab_split_smart)
            val classic = stringResource(R.string.r1ab_split_classic)
            ClickRow(splitTitle, if (o.splitMode == SplitMode.SMART) smart else classic, stringResource(R.string.r1ab_split_note)) {
                choice = ChoiceAsk(splitTitle, listOf("SMART" to smart, "CLASSIC" to classic), o.splitMode.name) { v -> update { it.copy(splitMode = SplitMode.valueOf(v)) } }
            }
            val retriesTitle = stringResource(R.string.r1ab_max_retries)
            SwitchRow(stringResource(R.string.r1ab_retries_exact), o.maxRetries >= 0, supporting = stringResource(R.string.r1ab_retries_budget)) { v -> update { it.copy(maxRetries = if (v) 5 else -1) } }
            if (o.maxRetries >= 0) {
                ClickRow(retriesTitle, n(o.maxRetries.toLong()), stringResource(R.string.r1ab_max_retries_note)) {
                    number = NumberAsk(retriesTitle, o.maxRetries.toLong(), null, 0L..1000L) { v -> update { it.copy(maxRetries = v.toInt()) } }
                }
            }
            SwitchRow(stringResource(R.string.r1ab_prealloc), o.preallocate, supporting = stringResource(R.string.r1ab_prealloc_note)) { v -> update { it.copy(preallocate = v) } }
            val checkpointTitle = stringResource(R.string.r1ab_checkpoint)
            ClickRow(checkpointTitle, context.getString(R.string.r1ab_value_seconds, n(o.checkpointSeconds.toLong())), stringResource(R.string.r1ab_checkpoint_note)) {
                number = NumberAsk(checkpointTitle, o.checkpointSeconds.toLong(), null, 1L..30L) { v -> update { it.copy(checkpointSeconds = v.toInt()) } }
            }
            val floorTitle = stringResource(R.string.r1ab_speed_floor)
            ClickRow(floorTitle, if (o.speedFloorBytesPerSecond == 0L) off else context.getString(R.string.r1ab_value_kbps, n(o.speedFloorBytesPerSecond / 1024)), stringResource(R.string.r1ab_speed_floor_note)) {
                number = NumberAsk(floorTitle, o.speedFloorBytesPerSecond / 1024, null, 0L..1024L) { v -> update { it.copy(speedFloorBytesPerSecond = v * 1024) } }
            }
            val floorWindowTitle = stringResource(R.string.r1ab_speed_floor_window)
            ClickRow(floorWindowTitle, context.getString(R.string.r1ab_value_seconds, n(o.speedFloorWindowSeconds.toLong()))) {
                number = NumberAsk(floorWindowTitle, o.speedFloorWindowSeconds.toLong(), null, 3L..120L) { v -> update { it.copy(speedFloorWindowSeconds = v.toInt()) } }
            }
            val trickleTitle = stringResource(R.string.r1ab_trickle)
            val trickleLabels = mapOf("OFF" to off, "AUTO" to stringResource(R.string.r1ab_trickle_auto), "ON" to stringResource(R.string.r1ab_trickle_on))
            ClickRow(trickleTitle, trickleLabels[o.trickle.name], stringResource(R.string.r1ab_trickle_note)) {
                choice = ChoiceAsk(trickleTitle, trickleLabels.toList(), o.trickle.name) { v -> update { it.copy(trickle = TrickleMode.valueOf(v)) } }
            }
            val forceTitle = stringResource(R.string.r1ab_force_slots)
            ClickRow(forceTitle, n(o.forceExtraSlots.toLong()), stringResource(R.string.r1ab_force_slots_note)) {
                number = NumberAsk(forceTitle, o.forceExtraSlots.toLong(), null, 1L..5L) { v -> update { it.copy(forceExtraSlots = v.toInt()) } }
            }
            val tlsTitle = stringResource(R.string.r1ab_min_tls)
            ClickRow(tlsTitle, "TLS ${o.minTls}", stringResource(R.string.r1ab_min_tls_note), ltrValue = true) {
                choice = ChoiceAsk(tlsTitle, listOf("1.2" to "TLS 1.2", "1.3" to "TLS 1.3"), o.minTls) { v -> update { it.copy(minTls = v) } }
            }
            val hostsTitle = stringResource(R.string.r1ab_host_profiles)
            val hostsError = stringResource(R.string.r1ab_host_profiles_error)
            ClickRow(hostsTitle, if (o.hostProfiles.isEmpty()) off else n(o.hostProfiles.size.toLong()), stringResource(R.string.r1ab_host_profiles_note)) {
                text = TextAsk(
                    hostsTitle, HostProfileText.format(o.hostProfiles), context.getString(R.string.r1ab_host_profiles_hint), false,
                    { t -> if (HostProfileText.parse(t, o.hostProfiles) == null) hostsError else null },
                ) { t -> HostProfileText.parse(t, o.hostProfiles)?.let { list -> update { it.copy(hostProfiles = list) } } }
            }
        } else {
            Note(stringResource(R.string.r1ab_simple_note))
        }
    }

    number?.let { ask ->
        TextInputDialog(
            title = ask.title,
            initial = ask.initial.toString(),
            label = ask.title,
            note = ask.note,
            ltr = true,
            keyboardNumber = true,
            validate = { v -> if (Numerals.toLatin(v.trim()).toLongOrNull()?.let { it in ask.range } == true) null else "${ask.range.first} – ${ask.range.last}" },
            onConfirm = { v -> Numerals.toLatin(v.trim()).toLongOrNull()?.let(ask.onValue) },
            onDismiss = { number = null },
        )
    }
    choice?.let { ask ->
        ChoiceDialog(title = ask.title, options = ask.options, selected = ask.selected, onSelect = ask.onSelect, onDismiss = { choice = null })
    }
    text?.let { ask ->
        TextInputDialog(
            title = ask.title, initial = ask.initial, label = ask.title, note = ask.note, ltr = true,
            singleLine = ask.singleLine, validate = ask.validate, onConfirm = ask.onValue, onDismiss = { text = null },
        )
    }
    if (days) {
        WeekDaysDialog(selected = o.windowDays, onConfirm = { set -> update { it.copy(windowDays = set) } }, onDismiss = { days = false })
    }
}

@Composable
private fun WeekDaysDialog(selected: Set<Int>, onConfirm: (Set<Int>) -> Unit, onDismiss: () -> Unit) {
    var picked by remember { mutableStateOf(selected) }
    val locale = currentLocale()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.r1ab_window_days), modifier = Modifier.semantics { heading() }) },
        text = {
            Column {
                Text(stringResource(R.string.r1ab_window_days_note), style = MaterialTheme.typography.bodySmall)
                // Saturday first: the usual week order in the region.
                listOf(6, 7, 1, 2, 3, 4, 5).forEach { d ->
                    val on = d in picked
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .toggleable(value = on, role = Role.Checkbox, onValueChange = { v -> picked = if (v) picked + d else picked - d }),
                    ) {
                        Checkbox(checked = on, onCheckedChange = null)
                        Text(DayOfWeek.of(d).getDisplayName(TextStyle.FULL, locale), modifier = Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(if (picked.size == 7) emptySet() else picked); onDismiss() }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
