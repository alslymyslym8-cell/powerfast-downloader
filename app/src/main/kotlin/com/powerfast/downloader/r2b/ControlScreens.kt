package com.powerfast.downloader.r2b

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.ChoiceDialog
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.parity.capture.IntentSpec
import com.powerfast.parity.naming.NameContext
import com.powerfast.parity.naming.NameOptions
import com.powerfast.parity.naming.NameTemplate
import com.powerfast.parity.schedule.ScheduleRule
import com.powerfast.parity.schedule.ScheduledAction
import com.powerfast.parity.schedule.Scheduler
import com.powerfast.parity.stats.TransferStats
import com.powerfast.parity.tools.PasswordGenerator
import com.powerfast.parity.tools.SpeedModes
import com.powerfast.parity.tools.TrafficValidation
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.TextStyle

/** B-0545 / C-0284 name templates with a live preview; B-0544 ASCII-only names. Used by the R2b add screens. */
@Composable
internal fun NamingScreen(onBack: () -> Unit) {
    val store = R2b.store
    var template by rememberSaveable { mutableStateOf(store.nameTemplate) }
    var ascii by rememberSaveable { mutableStateOf(store.asciiNames) }
    val sample = remember { NameContext("تقرير 2026.pdf", url = "https://files.example.com/docs/report.pdf", pageTitle = "Annual report", index = 7, epochMillis = System.currentTimeMillis(), zone = ZoneId.systemDefault()) }
    val unknown = NameTemplate.unknownPlaceholders(template)
    R2bScreen(title = stringResource(R.string.r2b_naming_title), onBack = { store.nameTemplate = template.ifBlank { NameTemplate.DEFAULT }; store.asciiNames = ascii; onBack() }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            OutlinedTextField(value = template, onValueChange = { template = it }, label = { Text(stringResource(R.string.r2b_naming_template)) }, singleLine = true, isError = unknown.isNotEmpty(),
                textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
            if (unknown.isNotEmpty()) R2bNote(stringResource(R.string.r2b_naming_unknown, unknown.joinToString(", ")))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (p in listOf("name", "ext", "title", "site", "date", "index:3", "type")) FilterChip(selected = false, onClick = { template += "{$p}" }, label = { Text("{$p}") })
            }
            SectionTitle(stringResource(R.string.r2b_naming_preview))
            Text(NameTemplate.fileName(template, sample, NameOptions(asciiOnly = ascii)))
            SwitchRow(label = stringResource(R.string.r2b_naming_ascii), checked = ascii, supporting = stringResource(R.string.r2b_naming_ascii_note)) { ascii = it }
            TextButton(onClick = { template = NameTemplate.DEFAULT }) { Text(stringResource(R.string.r2b_reset)) }
            R2bNote(stringResource(R.string.r2b_naming_scope))
        }
    }
}

/** B-0594 weekday rules, B-0606 scheduled start / stop, B-0597 Wi-Fi only, B-0600 switch the scheduler off. */
@Composable
internal fun ScheduleScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = R2b.store
    var rules by remember { mutableStateOf(store.scheduler.rules) }
    var disabled by remember { mutableStateOf(store.scheduleDisabled) }
    var editing by remember { mutableStateOf(false) }
    fun save(list: List<ScheduleRule>) {
        rules = list; store.scheduleText = Scheduler(list).encode(); store.scheduleLastCheck = System.currentTimeMillis()
        runCatching { ScheduleAlarm.arm(context.applicationContext, store) }
    }
    val locale = java.util.Locale.getDefault()
    R2bScreen(title = stringResource(R.string.r2b_schedule_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            SwitchRow(label = stringResource(R.string.r2b_schedule_enabled), checked = !disabled) { on -> disabled = !on; store.scheduleDisabled = !on; runCatching { ScheduleAlarm.arm(context.applicationContext, store) } }
            if (rules.isEmpty()) R2bNote(stringResource(R.string.r2b_schedule_empty))
            for (r in rules) {
                HorizontalDivider()
                val days = r.days.sortedBy { it.value }.joinToString("، ") { it.getDisplayName(TextStyle.SHORT, locale) }
                SwitchRow(
                    label = actionLabel(r.action) + " · " + "%02d:%02d".format(java.util.Locale.ROOT, r.time.hour, r.time.minute),
                    checked = r.enabled, supporting = days + if (r.wifiOnly) " · " + stringResource(R.string.rule_wifi) else "",
                ) { on -> save(rules.map { if (it.id == r.id) it.copy(enabled = on) else it }) }
                TextButton(onClick = { save(rules.filter { it.id != r.id }) }) { Text(stringResource(R.string.action_delete)) }
            }
            val next = Scheduler(rules, disabled).next(System.currentTimeMillis(), ZoneId.systemDefault())
            if (next != null) R2bNote(stringResource(R.string.r2b_schedule_next, Fmt.dateTime(next.atMillis, locale)))
            Button(onClick = { editing = true }, modifier = Modifier.padding(top = 12.dp)) { Text(stringResource(R.string.r2b_schedule_add)) }
            R2bNote(stringResource(R.string.r2b_schedule_note))
        }
    }
    if (editing) RuleDialog(onDismiss = { editing = false }) { r -> save(rules + r); editing = false }
}

@Composable
private fun actionLabel(a: ScheduledAction): String = stringResource(when (a) {
    ScheduledAction.START, ScheduledAction.UNPAUSE -> R.string.r2b_schedule_start
    ScheduledAction.STOP, ScheduledAction.PAUSE -> R.string.r2b_schedule_stop })

@Composable
private fun RuleDialog(onDismiss: () -> Unit, onAdd: (ScheduleRule) -> Unit) {
    var days by remember { mutableStateOf(DayOfWeek.entries.toSet()) }
    var hour by remember { mutableStateOf("01") }
    var minute by remember { mutableStateOf("00") }
    var action by remember { mutableStateOf(ScheduledAction.START) }
    var wifi by remember { mutableStateOf(false) }
    val h = hour.toIntOrNull()?.takeIf { it in 0..23 }; val m = minute.toIntOrNull()?.takeIf { it in 0..59 }
    val locale = java.util.Locale.getDefault()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.r2b_schedule_add)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = action == ScheduledAction.START, onClick = { action = ScheduledAction.START }, label = { Text(stringResource(R.string.r2b_schedule_start)) })
                    FilterChip(selected = action == ScheduledAction.STOP, onClick = { action = ScheduledAction.STOP }, label = { Text(stringResource(R.string.r2b_schedule_stop)) })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = hour, onValueChange = { hour = it.filter(Char::isDigit).take(2) }, label = { Text(stringResource(R.string.r2b_schedule_hour)) }, isError = h == null, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.width(96.dp))
                    OutlinedTextField(value = minute, onValueChange = { minute = it.filter(Char::isDigit).take(2) }, label = { Text(stringResource(R.string.r2b_schedule_minute)) }, isError = m == null, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.width(96.dp))
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (d in DayOfWeek.entries) FilterChip(selected = d in days, onClick = { days = if (d in days) days - d else days + d }, label = { Text(d.getDisplayName(TextStyle.SHORT, locale)) })
                }
                SwitchRow(label = stringResource(R.string.rule_wifi), checked = wifi) { wifi = it }
            }
        },
        confirmButton = {
            TextButton(enabled = h != null && m != null && days.isNotEmpty(), onClick = {
                onAdd(ScheduleRule(java.util.UUID.randomUUID().toString().take(8), true, days, LocalTime.of(h ?: 0, m ?: 0), action, wifiOnly = wifi))
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** C-0342 speed mode presets, C-0344 limiter switch, FDM-0238 slow ("snail") mode, FDM-0183 validation. */
@Composable
internal fun SpeedScreen(onBack: () -> Unit) {
    var modes by remember { mutableStateOf(R2b.store.speedModes) }
    var low by rememberSaveable { mutableStateOf(modes.lowKb.toString()) }
    var medium by rememberSaveable { mutableStateOf(modes.mediumKb.toString()) }
    val lowParsed = TrafficValidation.parseLimitKb(low); val mediumParsed = TrafficValidation.parseLimitKb(medium)
    val order = TrafficValidation.checkPresets(lowParsed.first, mediumParsed.first, null)
    fun apply(m: SpeedModes) { modes = m; R2b.applySpeedModes(m) }
    R2bScreen(title = stringResource(R.string.r2b_speed_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            SwitchRow(label = stringResource(R.string.r2b_speed_limiter), checked = modes.limiterOn, supporting = stringResource(R.string.r2b_speed_limiter_note)) { apply(modes.copy(limiterOn = it)) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                FilterChip(selected = modes.mode == SpeedModes.Mode.LOW, onClick = { apply(modes.copy(mode = SpeedModes.Mode.LOW)) }, label = { Text(stringResource(R.string.r2b_speed_low)) })
                FilterChip(selected = modes.mode == SpeedModes.Mode.MEDIUM, onClick = { apply(modes.copy(mode = SpeedModes.Mode.MEDIUM)) }, label = { Text(stringResource(R.string.r2b_speed_medium)) })
                FilterChip(selected = modes.mode == SpeedModes.Mode.HIGH, onClick = { apply(modes.copy(mode = SpeedModes.Mode.HIGH)) }, label = { Text(stringResource(R.string.r2b_speed_high)) })
            }
            val now = modes.effectiveBytesPerSecond
            Text(if (now == null) stringResource(R.string.settings_speed_unlimited) else stringResource(R.string.settings_speed_value, Fmt.num(now / 1024)), style = MaterialTheme.typography.titleMedium)
            SectionTitle(stringResource(R.string.r2b_speed_values))
            OutlinedTextField(value = low, onValueChange = { low = it }, label = { Text(stringResource(R.string.r2b_speed_low_kb)) }, singleLine = true, isError = lowParsed.second != null || lowParsed.first == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = medium, onValueChange = { medium = it }, label = { Text(stringResource(R.string.r2b_speed_medium_kb)) }, singleLine = true, isError = mediumParsed.second != null || mediumParsed.first == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            val problem = lowParsed.second ?: mediumParsed.second ?: order
            if (problem != null) R2bNote(stringResource(when (problem) {
                TrafficValidation.Problem.TOO_SMALL -> R.string.r2b_speed_too_small
                TrafficValidation.Problem.TOO_LARGE -> R.string.r2b_speed_too_large
                TrafficValidation.Problem.LOW_ABOVE_HIGH -> R.string.r2b_speed_order
                else -> R.string.r2b_speed_not_number }))
            Button(enabled = problem == null && lowParsed.first != null && mediumParsed.first != null, onClick = { apply(modes.copy(lowKb = lowParsed.first ?: modes.lowKb, mediumKb = mediumParsed.first ?: modes.mediumKb)) },
                modifier = Modifier.padding(top = 12.dp)) { Text(stringResource(R.string.action_save)) }
        }
    }
}

/** C-0413 global transfer statistics with a per-day chart; N-022 metered share. */
@Composable
internal fun StatsScreen(onBack: () -> Unit) {
    var stats by remember { mutableStateOf(R2b.store.stats) }
    var days by rememberSaveable { mutableStateOf(7) }
    val now = System.currentTimeMillis()
    val summary = stats.summary(if (days == 0) null else days, now)
    val series = stats.series(if (days == 0) 30 else days, now)
    val bars = TransferStats.normalise(series.map { it.downloadedBytes })
    R2bScreen(title = stringResource(R.string.r2b_stats_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                FilterChip(selected = days == 7, onClick = { days = 7 }, label = { Text(stringResource(R.string.r2b_stats_days, 7)) })
                FilterChip(selected = days == 30, onClick = { days = 30 }, label = { Text(stringResource(R.string.r2b_stats_days, 30)) })
                FilterChip(selected = days == 0, onClick = { days = 0 }, label = { Text(stringResource(R.string.filter_all)) })
            }
            val chartText = stringResource(R.string.r2b_stats_chart, series.size, Fmt.bytes(series.sumOf { it.downloadedBytes }))
            Row(Modifier.fillMaxWidth().height(120.dp).padding(vertical = 8.dp).semantics { contentDescription = chartText }, horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom) {
                for (b in bars) Box(Modifier.weight(1f).fillMaxHeight(b.coerceIn(0.02f, 1f)).background(MaterialTheme.colorScheme.primary))
            }
            R2bKeyValue(stringResource(R.string.r2b_stats_downloaded), Fmt.bytes(summary.downloadedBytes))
            R2bKeyValue(stringResource(R.string.r2b_stats_metered), Fmt.bytes(summary.meteredBytes))
            R2bKeyValue(stringResource(R.string.r2b_stats_completed), Fmt.num(summary.completed))
            R2bKeyValue(stringResource(R.string.r2b_stats_failed), Fmt.num(summary.failed))
            R2bKeyValue(stringResource(R.string.r2b_stats_average), stringResource(R.string.speed_per_second, Fmt.bytes(summary.averageBytesPerSecond)))
            R2bNote(stringResource(R.string.r2b_stats_note))
            TextButton(onClick = { R2b.store.stats = TransferStats(); stats = TransferStats() }) { Text(stringResource(R.string.r2b_reset)) }
        }
    }
}

/** C-0378 password generator. Nothing is stored; the password is shown and copied only on the user's tap. */
@Composable
internal fun PasswordScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var options by remember { mutableStateOf(PasswordGenerator.Options()) }
    var password by remember { mutableStateOf(PasswordGenerator.generate(options)) }
    fun set(o: PasswordGenerator.Options) { options = o; password = PasswordGenerator.generate(o) }
    R2bScreen(title = stringResource(R.string.r2b_password_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            LtrText(password, Modifier.padding(vertical = 16.dp))
            R2bNote(stringResource(R.string.r2b_password_bits, PasswordGenerator.entropyBits(options).toInt()))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { password = PasswordGenerator.generate(options) }) { Text(stringResource(R.string.r2b_password_new)) }
                OutlinedButton(onClick = { Platform.copyText(context, "password", password) }) { Text(stringResource(R.string.r2b_copy)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
                for (n in listOf(12, 16, 20, 32)) FilterChip(selected = options.length == n, onClick = { set(options.copy(length = n)) }, label = { Text(Fmt.num(n)) })
            }
            SwitchRow(label = stringResource(R.string.r2b_password_upper), checked = options.upper) { set(options.copy(upper = it)) }
            SwitchRow(label = stringResource(R.string.r2b_password_digits), checked = options.digits) { set(options.copy(digits = it)) }
            SwitchRow(label = stringResource(R.string.r2b_password_symbols), checked = options.symbols) { set(options.copy(symbols = it)) }
            SwitchRow(label = stringResource(R.string.r2b_password_ambiguous), checked = options.avoidAmbiguous) { set(options.copy(avoidAmbiguous = it)) }
        }
    }
}

/** ODM-1351 state broadcasts, C-0461 silent adds from automation apps, B-0644 automatic removal of finished entries. */
@Composable
internal fun AutomationScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = R2b.store
    var silent by remember { mutableStateOf(R2bPrefs.allowSilentAdds(context)) }
    var broadcasts by remember { mutableStateOf(store.stateBroadcasts) }
    var remove by remember { mutableStateOf(store.autoRemoveMinutes) }
    var choosing by remember { mutableStateOf(false) }
    val options = listOf(-1 to stringResource(R.string.r2b_auto_never), 0 to stringResource(R.string.r2b_auto_at_once), 60 to stringResource(R.string.r2b_auto_hour), 1440 to stringResource(R.string.r2b_auto_day))
    R2bScreen(title = stringResource(R.string.r2b_automation_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            R2bRow(stringResource(R.string.r2b_auto_remove), stringResource(R.string.r2b_auto_remove_note), options.firstOrNull { it.first == remove }?.second) { choosing = true }
            SwitchRow(label = stringResource(R.string.r2b_auto_silent), checked = silent, supporting = stringResource(R.string.r2b_auto_silent_note)) { silent = it; R2bPrefs.setAllowSilentAdds(context, it) }
            SwitchRow(label = stringResource(R.string.r2b_auto_broadcasts), checked = broadcasts, supporting = stringResource(R.string.r2b_auto_broadcasts_note)) { broadcasts = it; store.stateBroadcasts = it }
            HorizontalDivider()
            SectionTitle(stringResource(R.string.r2b_auto_api))
            R2bNote(stringResource(R.string.r2b_auto_api_note))
            LtrText("action: " + IntentSpec.ACTION_ADD + "\nextras: url, urls[], name, names[], referer, cookies, user_agent, headers, checksum, connections, wifi_only, start_paused, background, force_editor, secure_uri\nlink: " + IntentSpec.SCHEME + "://add?url=…&name=…\nbroadcast: " + R2b.ACTION_STATE + " (id, state, downloaded_bytes, total_bytes)", small = true)
        }
    }
    if (choosing) ChoiceDialog(title = stringResource(R.string.r2b_auto_remove), options = options, selected = remove, onSelect = { remove = it; store.autoRemoveMinutes = it }, onDismiss = { choosing = false })
}
