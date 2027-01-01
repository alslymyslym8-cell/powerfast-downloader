package com.powerfast.mdmui.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.powerfast.mdmui.MdmEngineHost
import com.powerfast.mdmui.MdmEngineState
import com.powerfast.mdmui.MdmFailure
import com.powerfast.mdmui.MdmHold
import com.powerfast.mdmui.R
import com.powerfast.mdmui.android.Mdm

internal const val TAB_DOWNLOADS = 0
internal const val TAB_VIDEO = 1
internal const val TAB_DEVICES = 2
internal const val TAB_ENGINE = 3

/** Unicode first-strong isolate: keeps file names, addresses and sizes whole inside Arabic sentences. */
internal fun isolate(text: String): String = "\u2068$text\u2069"

/**
 * The MDM engine's own screen: Downloads, Video, Devices, Engine. Drawn inside the app's theme.
 * [digits] converts Western digits to the user's numeral style (the app's Appearance setting).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MdmScreen(
    onBack: () -> Unit,
    digits: (String) -> String = { it },
    topBarColors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    vm: MdmViewModel = viewModel(),
) {
    val host = vm.host
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mdm_title), modifier = Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.mdm_back)) }
                },
                colors = topBarColors,
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().imePadding()) {
            if (host == null) {
                Text(stringResource(R.string.mdm_state_not_included), modifier = Modifier.padding(16.dp))
                return@Column
            }
            LaunchedEffect(host) { host.checkIncluded() }
            val state by host.state.collectAsStateWithLifecycle()
            val hold by host.hold.collectAsStateWithLifecycle()
            val titles = listOf(R.string.mdm_tab_downloads, R.string.mdm_tab_video, R.string.mdm_tab_devices, R.string.mdm_tab_engine)
            ScrollableTabRow(selectedTabIndex = vm.tab, edgePadding = 0.dp) {
                titles.forEachIndexed { i, t -> Tab(selected = vm.tab == i, onClick = { vm.tab = i }, text = { Text(stringResource(t)) }) }
            }
            NoticeBar(vm, digits)
            val networkBlocked by host.networkBlocked.collectAsStateWithLifecycle()
            if (networkBlocked && state == MdmEngineState.Running) {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.fillMaxWidth().testTag("mdm_net_blocked")) {
                    Text(
                        stringResource(R.string.mdm_net_blocked),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val body = Modifier.widthIn(max = 720.dp).fillMaxWidth()
                val running = state == MdmEngineState.Running
                when {
                    vm.tab == TAB_ENGINE -> EngineTab(host, state, hold, body)
                    !running -> NotRunning(state, hold, body) { vm.tab = TAB_ENGINE }
                    vm.tab == TAB_VIDEO -> VideoTab(vm, digits, body)
                    vm.tab == TAB_DEVICES -> DevicesTab(vm, host, digits, body)
                    else -> DownloadsTab(vm, host, digits, body)
                }
            }
        }
    }
}

@Composable
private fun NoticeBar(vm: MdmViewModel, digits: (String) -> String) {
    val n = vm.notice ?: return
    val error = n is MdmNotice.Error || n is MdmNotice.Protected || n is MdmNotice.Unchecked
    val text = when (n) {
        MdmNotice.Added -> stringResource(R.string.mdm_n_added)
        MdmNotice.VideoAdded -> stringResource(R.string.mdm_n_video_added)
        MdmNotice.Sent -> stringResource(R.string.mdm_n_sent)
        MdmNotice.Paired -> stringResource(R.string.mdm_n_paired)
        MdmNotice.Unchecked -> stringResource(R.string.mdm_n_unchecked)
        is MdmNotice.Protected -> n.message
        is MdmNotice.Error -> n.detail?.let { stringResource(R.string.mdm_n_error, isolate(digits(it))) } ?: stringResource(R.string.mdm_n_error_plain)
    }
    Surface(
        color = if (error) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth().testTag("mdm_notice"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp)) {
            Text(
                text,
                color = if (error) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(vertical = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
            IconButton(onClick = { vm.notice = null }) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.mdm_dismiss)) }
        }
    }
}

@Composable
internal fun stateText(state: MdmEngineState): String = when (state) {
    MdmEngineState.NotIncluded -> stringResource(R.string.mdm_state_not_included)
    MdmEngineState.Stopped -> stringResource(R.string.mdm_state_stopped)
    MdmEngineState.Starting -> stringResource(R.string.mdm_state_starting)
    MdmEngineState.Running -> stringResource(R.string.mdm_state_running)
    is MdmEngineState.Failed -> stringResource(R.string.mdm_state_failed)
}

@Composable
private fun failureText(f: MdmEngineState.Failed): String = when (f.reason) {
    MdmFailure.FOLDERS -> stringResource(R.string.mdm_fail_folders, isolate(f.detail.orEmpty()))
    MdmFailure.NATIVE -> stringResource(R.string.mdm_fail_native)
    MdmFailure.START_CODE -> stringResource(R.string.mdm_fail_code, isolate(f.detail.orEmpty()))
    MdmFailure.TIMEOUT -> stringResource(R.string.mdm_fail_timeout)
    MdmFailure.API -> stringResource(R.string.mdm_fail_api)
}

@Composable
private fun holdText(hold: MdmHold): String? = when (hold) {
    MdmHold.NONE -> null
    MdmHold.DISABLED -> stringResource(R.string.mdm_hold_disabled)
    MdmHold.PROXY_UNKNOWN -> stringResource(R.string.mdm_hold_proxy_unknown)
    MdmHold.PROXY_SET -> stringResource(R.string.mdm_hold_proxy_set)
    MdmHold.PROXY_NOT_APPLIED -> stringResource(R.string.mdm_hold_proxy_not_applied)
}

/** Downloads, Video and Devices while the engine is not running: why, and the way to the Engine tab. */
@Composable
private fun NotRunning(state: MdmEngineState, hold: MdmHold, modifier: Modifier, onEngine: () -> Unit) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val text = when {
            state == MdmEngineState.NotIncluded -> stringResource(R.string.mdm_state_not_included)
            hold != MdmHold.NONE -> holdText(hold).orEmpty()
            state is MdmEngineState.Failed -> failureText(state)
            else -> stateText(state)
        }
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.testTag("mdm_not_running"))
        OutlinedButton(onClick = onEngine) { Text(stringResource(R.string.mdm_go_engine)) }
    }
}

@Composable
private fun EngineTab(host: MdmEngineHost, state: MdmEngineState, hold: MdmHold, modifier: Modifier) {
    val enabled by Mdm.enabled.collectAsStateWithLifecycle()
    val lastError by host.lastError.collectAsStateWithLifecycle()
    val settingsError by host.settingsError.collectAsStateWithLifecycle()
    val included = state != MdmEngineState.NotIncluded
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .toggleable(value = enabled, enabled = included || enabled, role = Role.Switch, onValueChange = { Mdm.setEnabled(it) })
                .padding(vertical = 8.dp),
        ) {
            Column(Modifier.weight(1f).padding(end = 16.dp)) {
                Text(stringResource(R.string.mdm_engine_switch), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.mdm_engine_switch_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = enabled, onCheckedChange = null, enabled = included || enabled)
        }
        HorizontalDivider()
        Info(stringResource(R.string.mdm_engine_state), stateText(state), tag = "mdm_engine_state")
        if (state is MdmEngineState.Failed) {
            Text(failureText(state), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            if (hold == MdmHold.NONE) TextButton(onClick = { host.retry() }) { Text(stringResource(R.string.mdm_retry)) }
        }
        if (included && enabled) holdText(hold)?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
        if (included && enabled && hold == MdmHold.PROXY_NOT_APPLIED) TextButton(onClick = { host.retry() }) { Text(stringResource(R.string.mdm_retry)) }
        HorizontalDivider(Modifier.padding(top = 8.dp))
        Info(stringResource(R.string.mdm_folder_downloads), host.folders.downloads.absolutePath, ltr = true)
        Info(stringResource(R.string.mdm_folder_data), host.folders.data.absolutePath, ltr = true)
        Info(stringResource(R.string.mdm_folder_cache), host.folders.cache.absolutePath, ltr = true)
        HorizontalDivider(Modifier.padding(top = 8.dp))
        Info(stringResource(R.string.mdm_last_error), lastError ?: stringResource(R.string.mdm_none), ltr = lastError != null)
        settingsError?.let { Info(stringResource(R.string.mdm_settings_error), it, ltr = true, tag = "mdm_settings_error") }
        Text(
            stringResource(R.string.mdm_engine_limits),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

@Composable
internal fun Info(title: String, value: String, ltr: Boolean = false, tag: String? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp).semantics(mergeDescendants = true) {}) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = if (ltr) TextDirection.Ltr else TextDirection.Content),
            modifier = if (tag != null) Modifier.testTag(tag) else Modifier,
        )
    }
}

@Composable
internal fun SectionHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp).semantics { heading() })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DevicesTab(vm: MdmViewModel, host: MdmEngineHost, digits: (String) -> String, modifier: Modifier) {
    val wanted by Mdm.remoteControl.collectAsStateWithLifecycle()
    val proxied by host.proxied.collectAsStateWithLifecycle()
    // The engine leaves its remote control off while a proxy is set, whatever the switch says.
    val on = wanted && !proxied
    LaunchedEffect(on) { if (on && vm.devices == null) vm.loadDevices() }
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Text(stringResource(R.string.mdm_dev_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .toggleable(value = on, enabled = !proxied && !vm.busy, role = Role.Switch, onValueChange = { vm.setRemoteControl(it) })
                .padding(vertical = 8.dp)
                .testTag("mdm_remote_switch"),
        ) {
            Column(Modifier.weight(1f).padding(end = 16.dp)) {
                Text(stringResource(R.string.mdm_dev_switch), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.mdm_dev_switch_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = on, onCheckedChange = null, enabled = !proxied && !vm.busy)
        }
        if (proxied) Text(stringResource(R.string.mdm_dev_switch_proxy), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        if (!on) {
            if (!proxied) Text(stringResource(R.string.mdm_dev_off), style = MaterialTheme.typography.bodyMedium)
            return@Column
        }
        HorizontalDivider()

        SectionHeading(stringResource(R.string.mdm_dev_this))
        OutlinedButton(onClick = { vm.newPairCode() }, enabled = !vm.busy) { Text(stringResource(R.string.mdm_dev_new_code)) }
        vm.pairCode?.let { code ->
            Text(stringResource(R.string.mdm_dev_code, isolate(code.code)), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp).testTag("mdm_pair_code"))
            Text(stringResource(R.string.mdm_dev_minutes, digits(code.minutes.toString())), style = MaterialTheme.typography.bodySmall)
            if (code.urls.isNotEmpty()) {
                Text(stringResource(R.string.mdm_dev_addresses), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
                code.urls.forEach { Text(it, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)) }
            }
        }

        SectionHeading(stringResource(R.string.mdm_dev_pair_title))
        OutlinedTextField(
            value = vm.pairAddress,
            onValueChange = { vm.pairAddress = it },
            label = { Text(stringResource(R.string.mdm_dev_address)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = vm.pairWithCode,
            onValueChange = { vm.pairWithCode = it },
            label = { Text(stringResource(R.string.mdm_dev_their_code)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        Button(onClick = { vm.pair() }, enabled = vm.canPair, modifier = Modifier.padding(top = 8.dp)) { Text(stringResource(R.string.mdm_dev_pair)) }

        val devices = vm.devices
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { SectionHeading(stringResource(R.string.mdm_dev_paired)) }
            TextButton(onClick = { vm.loadDevices() }, enabled = !vm.busy) { Text(stringResource(R.string.mdm_dev_refresh)) }
        }
        devices?.pairing?.takeIf { it.isNotBlank() }?.let { Text(stringResource(R.string.mdm_dev_pairing, isolate(it)), style = MaterialTheme.typography.bodySmall) }
        if ((devices?.sending ?: 0) > 0) Text(stringResource(R.string.mdm_dev_sending, digits(devices!!.sending.toString())), style = MaterialTheme.typography.bodySmall)
        if (devices?.paired.isNullOrEmpty()) Text(stringResource(R.string.mdm_none), style = MaterialTheme.typography.bodyMedium)
        if (vm.selected.isEmpty() && !devices?.paired.isNullOrEmpty()) {
            Text(stringResource(R.string.mdm_dev_send_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        devices?.paired?.forEach { d ->
            Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Text(isolate(d.name.ifBlank { d.id }), style = MaterialTheme.typography.bodyLarge)
                if (d.url.isNotBlank()) Text(d.url, style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr), color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { vm.sendTo(d.id) }, enabled = !vm.busy && vm.selected.isNotEmpty()) {
                        Text(stringResource(R.string.mdm_dev_send, digits(vm.selected.size.toString())))
                    }
                    OutlinedButton(onClick = { vm.forget(d.id) }, enabled = !vm.busy) { Text(stringResource(R.string.mdm_dev_unpair)) }
                }
            }
        }

        SectionHeading(stringResource(R.string.mdm_dev_found))
        if (devices?.found.isNullOrEmpty()) Text(stringResource(R.string.mdm_none), style = MaterialTheme.typography.bodyMedium)
        devices?.found?.forEach { d ->
            Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Text(isolate(d.name.ifBlank { d.id }), style = MaterialTheme.typography.bodyLarge)
                if (d.url.isNotBlank()) {
                    Text(d.url, style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { vm.pairAddress = d.url }) { Text(stringResource(R.string.mdm_dev_use)) }
                }
            }
        }
    }
}
