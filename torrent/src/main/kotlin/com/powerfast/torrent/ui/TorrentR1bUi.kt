package com.powerfast.torrent.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.powerfast.model.NetworkRule
import com.powerfast.torrent.EngineState
import com.powerfast.torrent.R
import com.powerfast.torrent.TorrentApi
import com.powerfast.torrent.TorrentItem
import com.powerfast.torrent.TorrentSettings
import com.powerfast.torrent.logic.SiteProfiles
import com.powerfast.torrent.logic.TorrentFilter
import com.powerfast.torrent.logic.TorrentFilters
import com.powerfast.torrent.logic.TorrentSiteProfile
import kotlinx.coroutines.launch

/** A-0387: filter chips over the torrent list, each with its count. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TorrentFilterChips(items: List<TorrentItem>, selected: TorrentFilter, onSelect: (TorrentFilter) -> Unit, modifier: Modifier = Modifier) {
    val counts = remember(items) { TorrentFilters.counts(items) }
    val all = listOf(
        TorrentFilter.ALL to R.string.pft_filter_all,
        TorrentFilter.DOWNLOADING to R.string.pft_filter_downloading,
        TorrentFilter.SEEDING to R.string.pft_filter_seeding,
        TorrentFilter.COMPLETED to R.string.pft_filter_completed,
        TorrentFilter.PAUSED to R.string.pft_filter_paused,
        TorrentFilter.ERRORS to R.string.pft_filter_errors,
    )
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(all) { (filter, label) ->
            FilterChip(
                selected = selected == filter,
                onClick = { onSelect(filter) },
                label = { Text(stringResource(R.string.pft_filter_chip, stringResource(label), counts[filter] ?: 0)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
}

/** ADM-0226: what the listening socket does right now (open on a port, failed, or off). */
@Composable
fun ListeningStatusRow(api: TorrentApi, modifier: Modifier = Modifier) {
    val status by api.status.collectAsState()
    val port = status.listenPort
    val error = status.listenError
    val text = when {
        status.state != EngineState.RUNNING -> stringResource(R.string.pft_listen_not_running)
        !status.incomingWanted -> stringResource(R.string.pft_listen_off)
        port != null -> stringResource(R.string.pft_listen_open, port)
        error != null -> stringResource(R.string.pft_listen_failed)
        else -> stringResource(R.string.pft_listen_opening)
    }
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(stringResource(R.string.pft_listen_title), style = MaterialTheme.typography.bodyLarge)
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = if (error != null && port == null && status.incomingWanted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * A-0389: quick torrent options (ADM keeps them in the left menu; here they are the content of a sheet on the
 * Torrents tab). Every switch writes [TorrentSettings]; the engine applies it to the running session at once.
 */
@Composable
fun TorrentQuickOptions(api: TorrentApi, onOpenSettings: (() -> Unit)?, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val s by api.settings.collectAsState(initial = TorrentSettings())
    val status by api.status.collectAsState()
    val scope = rememberCoroutineScope()
    fun update(f: (TorrentSettings) -> TorrentSettings) { scope.launch { runCatching { api.updateSettings(f) } } }
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
        Text(
            stringResource(R.string.pft_quick_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).semantics { heading() },
        )
        Text(
            stringResource(R.string.pft_quick_rates, Fmt.rate(status.downloadRate), Fmt.rate(status.uploadRate)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { scope.launch { runCatching { api.pauseAll() } }; onDone() }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.pft_quick_pause_all))
            }
            TextButton(onClick = { scope.launch { runCatching { api.resumeAll() } }; onDone() }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.pft_quick_resume_all))
            }
        }
        HorizontalDivider()
        SwitchRow(stringResource(R.string.pft_set_enabled), s.enabled, { v -> update { it.copy(enabled = v) } })
        SwitchRow(stringResource(R.string.pft_set_seed), s.seedingEnabled, { v -> update { it.copy(seedingEnabled = v) } })
        SwitchRow(stringResource(R.string.pft_set_sequential), s.sequentialByDefault, { v -> update { it.copy(sequentialByDefault = v) } })
        SwitchRow(
            stringResource(R.string.pft_set_wifi_only), s.networkRule == NetworkRule.WIFI_ONLY,
            { v -> update { it.copy(networkRule = if (v) NetworkRule.WIFI_ONLY else NetworkRule.ANY) } },
        )
        SwitchRow(stringResource(R.string.pft_set_incoming), s.incomingConnections, { v -> update { it.copy(incomingConnections = v) } })
        QuickLimit(R.string.pft_set_down_limit, s.downloadLimit) { v -> update { it.copy(downloadLimit = v) } }
        QuickLimit(R.string.pft_set_up_limit, s.uploadLimit) { v -> update { it.copy(uploadLimit = v) } }
        if (onOpenSettings != null) {
            TextButton(onClick = { onDone(); onOpenSettings() }, modifier = Modifier.padding(horizontal = 8.dp).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.pft_quick_all_settings))
            }
        }
    }
}

/** A limit in KiB/s; empty = no limit. */
@Composable
private fun QuickLimit(label: Int, value: Long?, onCommit: (Long?) -> Unit) {
    val shown = value?.let { (it / 1024).toString() } ?: ""
    var text by remember(shown) { mutableStateOf(shown) }
    OutlinedTextField(
        value = text,
        onValueChange = { t ->
            text = t.filter { it.isDigit() }.take(9)
            onCommit(text.toLongOrNull()?.takeIf { it > 0 }?.let { it * 1024 })
        },
        label = { Text(stringResource(label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
    )
}

/** A-0391: site profiles for torrents — list, add, edit, delete. */
@Composable
fun SiteProfilesSection(api: TorrentApi, modifier: Modifier = Modifier) {
    val profiles by api.siteProfiles.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<Int?>(null) } // index, or -1 for a new profile
    fun save(list: List<TorrentSiteProfile>) { scope.launch { runCatching { api.setSiteProfiles(list) } } }
    Column(modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.pft_sites_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp).semantics { heading() },
        )
        Text(
            stringResource(R.string.pft_sites_sub),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        profiles.forEachIndexed { i, p ->
            Column(
                Modifier.fillMaxWidth().clickable { editing = i }.heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(p.name, style = MaterialTheme.typography.bodyLarge)
                Text(p.hostPattern, style = LtrText, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        TextButton(onClick = { editing = -1 }, modifier = Modifier.padding(horizontal = 8.dp).heightIn(min = 48.dp)) {
            Text(stringResource(R.string.pft_sites_add))
        }
    }
    val index = editing
    if (index != null) {
        SiteProfileDialog(
            initial = profiles.getOrNull(index),
            onDismiss = { editing = null },
            onSave = { p ->
                save(if (index in profiles.indices) profiles.toMutableList().also { it[index] = p } else profiles + p)
                editing = null
            },
            onDelete = if (index in profiles.indices) {
                { save(profiles.filterIndexed { i, _ -> i != index }); editing = null }
            } else {
                null
            },
        )
    }
}

@Composable
private fun SiteProfileDialog(
    initial: TorrentSiteProfile?,
    onDismiss: () -> Unit,
    onSave: (TorrentSiteProfile) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var host by remember { mutableStateOf(initial?.hostPattern ?: "") }
    var down by remember { mutableStateOf(initial?.downloadLimit?.let { (it / 1024).toString() } ?: "") }
    var up by remember { mutableStateOf(initial?.uploadLimit?.let { (it / 1024).toString() } ?: "") }
    var ratio by remember { mutableStateOf(initial?.ratioLimit?.toString() ?: "") }
    var time by remember { mutableStateOf(initial?.timeLimitMinutes?.toString() ?: "") }
    var noSeed by remember { mutableStateOf(initial?.seed == false) }
    var sequential by remember { mutableStateOf(initial?.sequential == true) }
    val cleanHost = SiteProfiles.normalisePattern(host)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.pft_sites_add else R.string.pft_sites_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(name, { name = it.take(60) }, label = { Text(stringResource(R.string.pft_sites_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    host, { host = it.take(120) },
                    label = { Text(stringResource(R.string.pft_sites_host)) },
                    supportingText = { Text(stringResource(R.string.pft_sites_host_hint)) },
                    isError = host.isNotBlank() && cleanHost.isEmpty(),
                    singleLine = true, textStyle = LtrText,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(down, { v -> down = v.filter { it.isDigit() }.take(9) }, label = { Text(stringResource(R.string.pft_set_down_limit)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(up, { v -> up = v.filter { it.isDigit() }.take(9) }, label = { Text(stringResource(R.string.pft_set_up_limit)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(ratio, { v -> ratio = v.filter { it.isDigit() || it == '.' }.take(8) }, label = { Text(stringResource(R.string.pft_set_ratio)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(time, { v -> time = v.filter { it.isDigit() }.take(6) }, label = { Text(stringResource(R.string.pft_set_time)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                SwitchRow(stringResource(R.string.pft_sites_no_seed), noSeed, { noSeed = it })
                SwitchRow(stringResource(R.string.pft_set_sequential), sequential, { sequential = it })
            }
        },
        confirmButton = {
            TextButton(
                enabled = cleanHost.isNotEmpty(),
                onClick = {
                    onSave(
                        TorrentSiteProfile(
                            name = name.trim().ifBlank { cleanHost },
                            hostPattern = cleanHost,
                            downloadLimit = down.toLongOrNull()?.takeIf { it > 0 }?.let { it * 1024 },
                            uploadLimit = up.toLongOrNull()?.takeIf { it > 0 }?.let { it * 1024 },
                            seed = if (noSeed) false else null,
                            ratioLimit = ratio.toDoubleOrNull(),
                            timeLimitMinutes = time.toIntOrNull(),
                            sequential = if (sequential) true else null,
                        ),
                    )
                },
            ) { Text(stringResource(android.R.string.ok)) }
        },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = onDelete) { Text(stringResource(R.string.pft_sites_delete)) }
                TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
            }
        },
    )
}
