package com.powerfast.downloader.ui.settings

import android.content.ComponentName
import android.content.pm.PackageManager
import com.powerfast.model.MAX_DOWNLOAD_CONNECTIONS
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import com.powerfast.downloader.ui.theme.appearanceToolbarColors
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.downloader.BuildConfig
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.ChoiceDialog
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.downloader.ui.common.labelRes
import com.powerfast.model.NetworkRule

private enum class SettingDialog { SPEED, NETWORK, PROXY, DESTINATION, LANGUAGE, THEME }

/** Settings.dc.html (simple mode groups) for the R1a settings rows of category C5. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: SettingsViewModel, onLicences: () -> Unit, onTorrentSettings: () -> Unit = {}) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var dialog by rememberSaveable { mutableStateOf<SettingDialog?>(null) }
    var notificationsOn by remember { mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notificationsOn = NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsOn = granted
        if (!granted) Platform.openNotificationSettings(context)
    }
    val language = SettingsViewModel.currentLanguage()

    Scaffold(
        topBar = { TopAppBar(colors = appearanceToolbarColors(), title = { Text(stringResource(R.string.settings_title), modifier = Modifier.semantics { heading() }) }) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            SectionTitle(stringResource(R.string.settings_group_downloading))
            StepperRow(
                title = stringResource(R.string.settings_parallel),
                value = stringResource(R.string.settings_parallel_value, Fmt.num(s.maxParallelDownloads)),
                canDecrease = s.maxParallelDownloads > 1,
                canIncrease = s.maxParallelDownloads < 10,
                onDecrease = { vm.update { it.copy(maxParallelDownloads = (it.maxParallelDownloads - 1).coerceAtLeast(1)) } },
                onIncrease = { vm.update { it.copy(maxParallelDownloads = (it.maxParallelDownloads + 1).coerceAtMost(10)) } },
            )
            StepperRow(
                title = stringResource(R.string.settings_connections),
                value = Fmt.num(s.defaultConnections),
                supporting = stringResource(R.string.settings_connections_note),
                canDecrease = s.defaultConnections > 1,
                canIncrease = s.defaultConnections < MAX_DOWNLOAD_CONNECTIONS,
                onDecrease = { vm.update { it.copy(defaultConnections = (it.defaultConnections - 1).coerceAtLeast(1)) } },
                onIncrease = { vm.update { it.copy(defaultConnections = (it.defaultConnections + 1).coerceAtMost(MAX_DOWNLOAD_CONNECTIONS)) } },
            )
            val limit = s.globalSpeedLimitBytesPerSecond
            ValueRow(
                title = stringResource(R.string.settings_speed_limit),
                value = if (limit == null) stringResource(R.string.settings_speed_unlimited) else stringResource(R.string.settings_speed_value, Fmt.num(limit / 1024)),
            ) { dialog = SettingDialog.SPEED }
            SwitchRow(
                label = stringResource(R.string.settings_auto_retry),
                checked = s.autoRetry,
                supporting = stringResource(R.string.settings_auto_retry_note, Fmt.num(s.retryBudgetMinutes)),
            ) { on -> vm.update { it.copy(autoRetry = on) } }
            val maxRetries = s.maxRetries
            StepperRow(
                title = stringResource(R.string.settings_retry_limit),
                value = maxRetries?.let { Fmt.num(it) } ?: stringResource(R.string.settings_retry_default),
                canDecrease = maxRetries != null,
                canIncrease = maxRetries == null || maxRetries < 128,
                onDecrease = { vm.update { it.copy(maxRetries = it.maxRetries?.minus(1)?.takeIf { n -> n >= 0 }) } },
                onIncrease = { vm.update { it.copy(maxRetries = ((it.maxRetries ?: -1) + 1).coerceAtMost(128)) } },
            )
            StepperRow(
                title = stringResource(R.string.settings_checkpoint_seconds),
                value = Fmt.num(s.checkpointSeconds),
                canDecrease = s.checkpointSeconds > 1,
                canIncrease = s.checkpointSeconds < 5,
                onDecrease = { vm.update { it.copy(checkpointSeconds = (it.checkpointSeconds - 1).coerceAtLeast(1)) } },
                onIncrease = { vm.update { it.copy(checkpointSeconds = (it.checkpointSeconds + 1).coerceAtMost(5)) } },
            )
            val linkHandler = remember(context) { ComponentName(context, "com.powerfast.downloader.capture.HttpLinkHandler") }
            var handlesLinks by remember(linkHandler) {
                mutableStateOf(context.packageManager.getComponentEnabledSetting(linkHandler) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
            }
            SwitchRow(label = stringResource(R.string.capture_links_setting), checked = handlesLinks) { enabled ->
                context.packageManager.setComponentEnabledSetting(
                    linkHandler,
                    if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
                handlesLinks = enabled
            }
            SwitchRow(label = stringResource(R.string.settings_clipboard), checked = s.clipboardOnOpen) { on -> vm.update { it.copy(clipboardOnOpen = on) } }
            HorizontalDivider()

            SectionTitle(stringResource(R.string.settings_group_network))
            ValueRow(stringResource(R.string.settings_network_rule), stringResource(s.networkRule.labelRes())) { dialog = SettingDialog.NETWORK }
            ValueRow(
                stringResource(R.string.settings_proxy),
                s.proxy ?: stringResource(R.string.settings_proxy_none),
                supporting = stringResource(R.string.settings_proxy_note),
                ltrValue = s.proxy != null,
            ) { dialog = SettingDialog.PROXY }
            HorizontalDivider()

            SectionTitle(stringResource(R.string.settings_group_storage))
            ValueRow(stringResource(R.string.settings_destination), com.powerfast.downloader.ui.common.folderLabel(s.destinationLabel), ltrValue = true) { dialog = SettingDialog.DESTINATION }
            HorizontalDivider()

            SectionTitle(stringResource(R.string.settings_group_notifications))
            ValueRow(
                stringResource(R.string.settings_group_notifications),
                stringResource(if (notificationsOn) R.string.settings_notifications_on else R.string.settings_notifications_off),
            ) {
                if (!notificationsOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    Platform.openNotificationSettings(context)
                }
            }
            HorizontalDivider()

            SectionTitle(stringResource(R.string.settings_group_r1b))
            ValueRow(stringResource(R.string.settings_torrent), stringResource(R.string.settings_torrent_note), onClick = onTorrentSettings)
            ValueRow(stringResource(R.string.settings_browser), stringResource(R.string.settings_browser_note)) {
                runCatching { context.startActivity(com.powerfast.browser.BrowserDeps.openIntent(context)) }
            }
            ValueRow(stringResource(R.string.settings_overlay), stringResource(R.string.settings_overlay_note)) {
                runCatching { context.startActivity(android.content.Intent(context, com.powerfast.browser.overlay.OverlaySettingsActivity::class.java)) }
            }
            HorizontalDivider()

            SectionTitle(stringResource(R.string.settings_group_interface))
            com.powerfast.downloader.ui.theme.AppearanceSettings()
            ValueRow(stringResource(R.string.settings_language), stringResource(languageLabel(language))) { dialog = SettingDialog.LANGUAGE }
            ValueRow(stringResource(R.string.settings_theme), stringResource(themeLabel(s.theme))) { dialog = SettingDialog.THEME }
            val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            SwitchRow(
                label = stringResource(R.string.settings_dynamic_color),
                checked = s.dynamicColor && dynamicAvailable,
                enabled = dynamicAvailable,
                supporting = if (dynamicAvailable) null else stringResource(R.string.settings_dynamic_color_unavailable),
            ) { on -> vm.update { it.copy(dynamicColor = on) } }
            HorizontalDivider()

            MoreSettingsSection(s, vm)
            HorizontalDivider()

            SectionTitle(stringResource(R.string.settings_group_about))
            ValueRow(stringResource(R.string.settings_version), BuildConfig.VERSION_NAME, ltrValue = true, onClick = null)
            ValueRow(stringResource(R.string.pf_updates), null) {
                context.startActivity(android.content.Intent(context, com.powerfast.downloader.update.UpdateActivity::class.java))
            }
            ValueRow(stringResource(R.string.settings_licences), null, onClick = onLicences)
        }
    }

    when (dialog) {
        SettingDialog.SPEED -> TextInputDialog(
            title = stringResource(R.string.settings_speed_limit),
            initial = s.globalSpeedLimitBytesPerSecond?.let { Fmt.num(it / 1024) } ?: "",
            label = "KB/s",
            hint = stringResource(R.string.add_speed_limit_hint),
            keyboardNumber = true,
            validate = { v -> if (v.isBlank() || v.trim().toLongOrNull()?.let { it > 0 } == true) null else stringResource0(context, R.string.add_speed_limit_hint) },
            onConfirm = { v -> vm.update { it.copy(globalSpeedLimitBytesPerSecond = v.toLongOrNull()?.takeIf { n -> n > 0 }?.times(1024)) } },
            onDismiss = { dialog = null },
        )
        SettingDialog.NETWORK -> ChoiceDialog(
            title = stringResource(R.string.settings_network_rule),
            options = NetworkRule.entries.map { it to stringResource(it.labelRes()) },
            selected = s.networkRule,
            onSelect = { rule -> vm.update { it.copy(networkRule = rule) } },
            onDismiss = { dialog = null },
        )
        SettingDialog.PROXY -> TextInputDialog(
            title = stringResource(R.string.settings_proxy),
            initial = s.proxy ?: "",
            label = stringResource(R.string.settings_proxy),
            hint = stringResource(R.string.settings_proxy_hint),
            note = stringResource(R.string.settings_proxy_note),
            ltr = true,
            validate = { v -> if (SettingsViewModel.proxyValid(v)) null else stringResource0(context, R.string.settings_proxy_invalid) },
            onConfirm = { v -> vm.update { it.copy(proxy = v.ifBlank { null }) } },
            onDismiss = { dialog = null },
        )
        SettingDialog.DESTINATION -> com.powerfast.downloader.ui.common.DestinationChooser(
            current = s.destinationLabel,
            onSelect = { folder ->
                vm.update { it.copy(destinationLabel = folder) }
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        SettingDialog.LANGUAGE -> ChoiceDialog(
            title = stringResource(R.string.settings_language),
            options = listOf("system", "ar", "en").map { it to stringResource(languageLabel(it)) },
            selected = language,
            onSelect = { vm.setLanguage(it) },
            onDismiss = { dialog = null },
        )
        SettingDialog.THEME -> ChoiceDialog(
            title = stringResource(R.string.settings_theme),
            options = listOf("system", "light", "dark").map { it to stringResource(themeLabel(it)) },
            selected = s.theme,
            onSelect = { t -> vm.update { it.copy(theme = t) } },
            onDismiss = { dialog = null },
        )
        null -> Unit
    }
}

private fun stringResource0(context: android.content.Context, id: Int): String = context.getString(id)

private fun languageLabel(code: String): Int = when (code) {
    "ar" -> R.string.lang_ar
    "en" -> R.string.lang_en
    else -> R.string.lang_system
}

private fun themeLabel(code: String): Int = when (code) {
    "light" -> R.string.theme_light
    "dark" -> R.string.theme_dark
    else -> R.string.theme_system
}

@Composable
private fun ValueRow(title: String, value: String?, supporting: String? = null, ltrValue: Boolean = false, onClick: (() -> Unit)?) {
    val base = Modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
    Column(
        (if (onClick != null) base.clickable(onClick = onClick) else base.semantics(mergeDescendants = true) {})
            .padding(vertical = 10.dp),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        if (value != null) {
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = if (ltrValue) TextDirection.Ltr else TextDirection.Content),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StepperRow(
    title: String,
    value: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    supporting: String? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(vertical = 4.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onDecrease, enabled = canDecrease) {
            Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.action_decrease) + " " + title)
        }
        Text(value, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.widthIn(min = 32.dp))
        IconButton(onClick = onIncrease, enabled = canIncrease) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_increase) + " " + title)
        }
    }
}
