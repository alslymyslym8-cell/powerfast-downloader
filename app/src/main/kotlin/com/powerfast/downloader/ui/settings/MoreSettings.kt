package com.powerfast.downloader.ui.settings

import com.powerfast.model.MAX_DOWNLOAD_CONNECTIONS
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.ChoiceDialog
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.HostRule
import com.powerfast.model.NamedProxy
import com.powerfast.model.Settings

private enum class MoreDialog { DUPLICATE, FILE_EXISTS, WINDOW, PROXIES, HOST_RULES, LOW_SPACE, WIFI_ABOVE, MOBILE_LIMIT, BATTERY }

/**
 * R1a increment 2 settings rows (duplicate / file-exists policy, per-host limits, daily window, exact alarms,
 * proxy manager, low-space pause) and the data entries: import links, export queue + settings, export links,
 * diagnostic report (AR-08, AR-09).
 */
@Composable
fun MoreSettingsSection(s: Settings, vm: SettingsViewModel) {
    val context = LocalContext.current
    var dialog by rememberSaveable { mutableStateOf<MoreDialog?>(null) }
    var exactAllowed by remember { mutableStateOf(exactAlarmsAllowed(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { exactAllowed = exactAlarmsAllowed(context) }
    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
    val failed: (String) -> Unit = { toast(context.getString(R.string.more_failed, it)) }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importLinks(context, uri, { r -> toast(context.getString(R.string.more_import_done, r.added, r.duplicatesSkipped, r.rejectedLines)) }, failed)
    }
    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.export(context, uri, SettingsViewModel.ExportKind.QUEUE_JSON, { toast(context.getString(R.string.more_export_done)) }, failed)
    }
    val exportLinksLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) vm.export(context, uri, SettingsViewModel.ExportKind.LINKS, { toast(context.getString(R.string.more_export_done)) }, failed)
    }
    val diagLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.export(context, uri, SettingsViewModel.ExportKind.DIAGNOSTICS, { toast(context.getString(R.string.more_export_done)) }, failed)
    }

    SectionTitle(stringResource(R.string.more_group_rules))
    Row2(stringResource(R.string.more_duplicate), stringResource(policyLabel(s.duplicatePolicy))) { dialog = MoreDialog.DUPLICATE }
    Row2(stringResource(R.string.more_file_exists), stringResource(policyLabel(s.fileExistsPolicy)), stringResource(R.string.more_file_exists_note)) { dialog = MoreDialog.FILE_EXISTS }
    Stepper(
        title = stringResource(R.string.more_per_host),
        value = if (s.maxDownloadsPerHost == 0) stringResource(R.string.more_no_limit) else Fmt.num(s.maxDownloadsPerHost),
        canDecrease = s.maxDownloadsPerHost > 0,
        canIncrease = s.maxDownloadsPerHost < 10,
        onDecrease = { vm.update { it.copy(maxDownloadsPerHost = (it.maxDownloadsPerHost - 1).coerceAtLeast(0)) } },
        onIncrease = { vm.update { it.copy(maxDownloadsPerHost = (it.maxDownloadsPerHost + 1).coerceAtMost(10)) } },
    )
    Row2(
        stringResource(R.string.more_host_rules),
        if (s.hostRules.isEmpty()) stringResource(R.string.more_none) else s.hostRules.joinToString(", ") { "${it.pattern}: ${it.maxConnections}" },
        stringResource(R.string.more_host_rules_note),
    ) { dialog = MoreDialog.HOST_RULES }
    Row2(
        stringResource(R.string.more_wifi_above),
        s.wifiAboveBytes?.let { stringResource(R.string.more_mb, Fmt.num(it shr 20)) } ?: stringResource(R.string.more_none),
    ) { dialog = MoreDialog.WIFI_ABOVE }
    Row2(stringResource(R.string.more_low_space), stringResource(R.string.more_mb, Fmt.num(s.lowSpaceThresholdBytes shr 20)), stringResource(R.string.more_low_space_note)) {
        dialog = MoreDialog.LOW_SPACE
    }
    HorizontalDivider()

    SectionTitle(stringResource(R.string.more_group_schedule))
    SwitchRow(label = stringResource(R.string.only_charging), checked = s.requireCharging) { value ->
        vm.update { it.copy(requireCharging = value) }
    }
    Row2(stringResource(R.string.low_battery), if (s.lowBatteryPercent == 0) stringResource(R.string.more_none) else stringResource(R.string.battery_percent_value, Fmt.num(s.lowBatteryPercent))) {
        dialog = MoreDialog.BATTERY
    }
    Row2(stringResource(R.string.mobile_parallel), s.mobileParallelLimit?.let { Fmt.num(it) } ?: stringResource(R.string.more_none)) {
        dialog = MoreDialog.MOBILE_LIMIT
    }
    Row2(stringResource(R.string.more_window), s.dailyWindow ?: stringResource(R.string.more_window_off), stringResource(R.string.more_window_note)) { dialog = MoreDialog.WINDOW }
    SwitchRow(
        label = stringResource(R.string.more_exact),
        checked = s.exactAlarms,
        supporting = stringResource(if (exactAllowed) R.string.more_exact_allowed else R.string.more_exact_denied),
    ) { on -> vm.update { it.copy(exactAlarms = on) } }
    if (!exactAllowed && Build.VERSION.SDK_INT >= 31) {
        Row2(stringResource(R.string.more_exact_grant), null) {
            runCatching {
                context.startActivity(Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + context.packageName)))
            }
        }
    }
    HorizontalDivider()

    SectionTitle(stringResource(R.string.more_group_proxies))
    Row2(
        stringResource(R.string.more_proxies),
        if (s.proxies.isEmpty()) stringResource(R.string.more_none) else s.proxies.joinToString(", ") { it.name },
        stringResource(R.string.more_proxies_note),
    ) { dialog = MoreDialog.PROXIES }
    HorizontalDivider()

    SectionTitle(stringResource(R.string.more_group_data))
    Row2(stringResource(R.string.more_import), stringResource(R.string.more_import_note)) { importLauncher.launch(arrayOf("text/*", "application/json", "*/*")) }
    Row2(stringResource(R.string.more_export_json), stringResource(R.string.more_export_json_note)) { exportJsonLauncher.launch("powerfast-export.json") }
    Row2(stringResource(R.string.more_export_links), null) { exportLinksLauncher.launch("powerfast-links.txt") }
    Row2(stringResource(R.string.more_diagnostics), stringResource(R.string.more_diagnostics_note)) { diagLauncher.launch("powerfast-diagnostics.json") }

    val policies = ConflictPolicy.entries.map { it to stringResource(policyLabel(it)) }
    when (dialog) {
        MoreDialog.DUPLICATE -> ChoiceDialog(
            title = stringResource(R.string.more_duplicate), options = policies, selected = s.duplicatePolicy,
            onSelect = { p -> vm.update { it.copy(duplicatePolicy = p) } }, onDismiss = { dialog = null },
        )
        MoreDialog.FILE_EXISTS -> ChoiceDialog(
            title = stringResource(R.string.more_file_exists), options = policies, selected = s.fileExistsPolicy,
            onSelect = { p -> vm.update { it.copy(fileExistsPolicy = p) } }, onDismiss = { dialog = null },
        )
        MoreDialog.BATTERY -> ChoiceDialog(
            title = stringResource(R.string.low_battery),
            options = listOf(0 to stringResource(R.string.more_none)) + listOf(5, 10, 15, 20, 25, 30, 50).map {
                it to stringResource(R.string.battery_percent_value, Fmt.num(it))
            },
            selected = s.lowBatteryPercent,
            onSelect = { percent -> vm.update { it.copy(lowBatteryPercent = percent) } },
            onDismiss = { dialog = null },
        )
        MoreDialog.MOBILE_LIMIT -> ChoiceDialog(
            title = stringResource(R.string.mobile_parallel),
            options = listOf(0 to stringResource(R.string.more_none)) + (1..10).map { it to Fmt.num(it) },
            selected = s.mobileParallelLimit ?: 0,
            onSelect = { limit -> vm.update { it.copy(mobileParallelLimit = limit.takeIf { n -> n > 0 }) } },
            onDismiss = { dialog = null },
        )
        MoreDialog.WIFI_ABOVE -> ChoiceDialog(
            title = stringResource(R.string.more_wifi_above),
            options = listOf(0L to stringResource(R.string.more_none)) +
                listOf(10L, 50L, 100L, 250L, 500L, 1024L).map { (it shl 20) to stringResource(R.string.more_mb, Fmt.num(it)) },
            selected = s.wifiAboveBytes ?: 0L,
            onSelect = { bytes -> vm.update { it.copy(wifiAboveBytes = bytes.takeIf { n -> n > 0 }) } },
            onDismiss = { dialog = null },
        )
        MoreDialog.LOW_SPACE -> ChoiceDialog(
            title = stringResource(R.string.more_low_space),
            options = listOf(100L, 200L, 500L, 1024L, 2048L).map { (it shl 20) to stringResource(R.string.more_mb, Fmt.num(it)) },
            selected = s.lowSpaceThresholdBytes,
            onSelect = { v -> vm.update { it.copy(lowSpaceThresholdBytes = v) } }, onDismiss = { dialog = null },
        )
        MoreDialog.WINDOW -> TextInputDialog(
            title = stringResource(R.string.more_window),
            initial = s.dailyWindow ?: "",
            label = stringResource(R.string.more_window),
            hint = "01:00-07:00",
            note = stringResource(R.string.more_window_note),
            ltr = true,
            validate = { v -> if (v.isBlank() || WINDOW.matches(v.trim())) null else context.getString(R.string.more_window_invalid) },
            onConfirm = { v -> vm.update { it.copy(dailyWindow = v.trim().ifBlank { null }) } },
            onDismiss = { dialog = null },
        )
        MoreDialog.PROXIES -> TextInputDialog(
            title = stringResource(R.string.more_proxies),
            initial = s.proxies.joinToString("\n") { "${it.name} = ${it.spec}" },
            label = stringResource(R.string.more_proxies),
            hint = "work = socks5://host:1080",
            note = stringResource(R.string.more_proxies_note),
            ltr = true,
            singleLine = false,
            validate = { v -> if (parseProxies(v) != null) null else context.getString(R.string.more_proxies_invalid) },
            onConfirm = { v -> parseProxies(v)?.let { list -> vm.update { it.copy(proxies = list) } } },
            onDismiss = { dialog = null },
        )
        MoreDialog.HOST_RULES -> TextInputDialog(
            title = stringResource(R.string.more_host_rules),
            initial = s.hostRules.joinToString("\n") { "${it.pattern} = ${it.maxConnections}" },
            label = stringResource(R.string.more_host_rules),
            hint = "example.com = 2",
            note = stringResource(R.string.more_host_rules_note),
            ltr = true,
            singleLine = false,
            validate = { v -> if (parseHostRules(v) != null) null else context.getString(R.string.more_host_rules_invalid) },
            onConfirm = { v -> parseHostRules(v)?.let { list -> vm.update { it.copy(hostRules = list) } } },
            onDismiss = { dialog = null },
        )
        null -> Unit
    }
}

private val WINDOW = Regex("^\\d{1,2}:\\d{2}\\s*[-–]\\s*\\d{1,2}:\\d{2}$")
private val PROXY = Regex("^(socks5|http)://([^\\s/@]+@)?[^\\s:/@]+:\\d{1,5}$", RegexOption.IGNORE_CASE)

/** "name = spec" per line; null if any line is wrong (the engine checks again, fail closed). */
internal fun parseProxies(text: String): List<NamedProxy>? {
    val out = ArrayList<NamedProxy>()
    for (raw in text.lines()) {
        val line = raw.trim()
        if (line.isEmpty()) continue
        val name = line.substringBefore('=', "").trim()
        val spec = line.substringAfter('=', "").trim()
        if (name.isEmpty() || name.equals("direct", true) || !PROXY.matches(spec) || out.any { it.name.equals(name, true) }) return null
        out += NamedProxy(name, spec)
    }
    return out
}

internal fun parseHostRules(text: String): List<HostRule>? {
    val out = ArrayList<HostRule>()
    for (raw in text.lines()) {
        val line = raw.trim()
        if (line.isEmpty()) continue
        val host = line.substringBefore('=', "").trim()
        val n = line.substringAfter('=', "").trim().toIntOrNull()
        if (host.isEmpty() || host.contains(' ') || n == null || n !in 1..MAX_DOWNLOAD_CONNECTIONS) return null
        out += HostRule(host, n)
    }
    return out
}

private fun policyLabel(p: ConflictPolicy): Int = when (p) {
    ConflictPolicy.ASK -> R.string.more_policy_ask
    ConflictPolicy.RENAME -> R.string.more_policy_rename
    ConflictPolicy.OVERWRITE -> R.string.more_policy_overwrite
    ConflictPolicy.SKIP -> R.string.more_policy_skip
}

private fun exactAlarmsAllowed(context: android.content.Context): Boolean =
    Build.VERSION.SDK_INT < 31 || runCatching { context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms() }.getOrDefault(false)

@Composable
private fun Row2(title: String, value: String?, supporting: String? = null, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        if (value != null) Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Stepper(title: String, value: String, canDecrease: Boolean, canIncrease: Boolean, onDecrease: () -> Unit, onIncrease: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 4.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        IconButton(onClick = onDecrease, enabled = canDecrease) {
            Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.action_decrease) + " " + title)
        }
        Text(value, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.widthIn(min = 32.dp))
        IconButton(onClick = onIncrease, enabled = canIncrease) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_increase) + " " + title)
        }
    }
}
