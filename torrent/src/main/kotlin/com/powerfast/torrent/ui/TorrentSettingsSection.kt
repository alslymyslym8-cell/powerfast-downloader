package com.powerfast.torrent.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.powerfast.model.NetworkRule
import com.powerfast.torrent.EncryptionMode
import com.powerfast.torrent.R
import com.powerfast.torrent.SeedLimitAction
import com.powerfast.torrent.TorrentApi
import com.powerfast.torrent.TorrentSettings
import com.powerfast.torrent.logic.TrackerRules
import kotlinx.coroutines.launch

/**
 * Settings › Torrent (SettingsTorrent 1-3 artboards; FR-050 A-0388, FR-052, R1b rows only). Every control writes
 * through [TorrentApi.updateSettings]; the engine applies it to the running session at once (A-0389).
 * [onPickWatchFolder] opens ACTION_OPEN_DOCUMENT_TREE in the host and returns the granted tree URI.
 */
@Composable
fun TorrentSettingsSection(api: TorrentApi, onPickWatchFolder: (((String) -> Unit) -> Unit)? = null, modifier: Modifier = Modifier) {
    val s by api.settings.collectAsState(initial = TorrentSettings())
    val scope = rememberCoroutineScope()
    fun update(f: (TorrentSettings) -> TorrentSettings) { scope.launch { api.updateSettings(f) } }
    Column(modifier.verticalScroll(rememberScrollState())) {
        Section(R.string.pft_set_general)
        SwitchRow(stringResource(R.string.pft_set_enabled), s.enabled, { v -> update { it.copy(enabled = v) } }, stringResource(R.string.pft_set_enabled_sub))
        SwitchRow(stringResource(R.string.pft_set_sequential), s.sequentialByDefault, { v -> update { it.copy(sequentialByDefault = v) } })
        SwitchRow(stringResource(R.string.pft_set_default_trackers), s.addDefaultTrackers, { v -> update { it.copy(addDefaultTrackers = v) } })
        var trackers by remember(s.defaultTrackers) { mutableStateOf(s.defaultTrackers.joinToString("\n")) }
        OutlinedTextField(
            value = trackers, onValueChange = { trackers = it },
            label = { Text(stringResource(R.string.pft_set_default_trackers_list)) },
            textStyle = LtrText, minLines = 2,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        TextButton(onClick = { val list = TrackerRules.parseList(trackers); update { it.copy(defaultTrackers = list) } },
            modifier = Modifier.padding(horizontal = 8.dp)) { Text(stringResource(android.R.string.ok)) }
        SwitchRow(stringResource(R.string.pft_set_watch), s.watchFolderEnabled, { v -> update { it.copy(watchFolderEnabled = v) } },
            s.watchFolderUri ?: stringResource(R.string.pft_set_watch_sub))
        if (onPickWatchFolder != null) {
            TextButton(onClick = { onPickWatchFolder { uri -> update { it.copy(watchFolderUri = uri, watchFolderEnabled = true) } } },
                modifier = Modifier.padding(horizontal = 8.dp)) { Text(stringResource(R.string.pft_set_watch_pick)) }
        }
        SwitchRow(stringResource(R.string.pft_set_remove_added), s.removeAddedTorrentFiles, { v -> update { it.copy(removeAddedTorrentFiles = v) } })

        Section(R.string.pft_set_seeding)
        SwitchRow(stringResource(R.string.pft_set_seed), s.seedingEnabled, { v -> update { it.copy(seedingEnabled = v) } }, stringResource(R.string.pft_set_seed_sub))
        SwitchRow(stringResource(R.string.pft_set_seed_metered), s.stopSeedingOnMeteredNetwork, { v -> update { it.copy(stopSeedingOnMeteredNetwork = v) } })
        NumberField(R.string.pft_set_active_seeds, s.maxActiveSeeds.toString()) { t -> t.toIntOrNull()?.let { v -> update { it.copy(maxActiveSeeds = v) } } }
        NumberField(R.string.pft_set_ratio, s.seedRatioLimit?.toString() ?: "", decimal = true) { t -> update { it.copy(seedRatioLimit = t.toDoubleOrNull()) } }
        NumberField(R.string.pft_set_time, s.seedTimeLimitMinutes?.toString() ?: "") { t -> update { it.copy(seedTimeLimitMinutes = t.toIntOrNull()) } }
        Text(stringResource(R.string.pft_set_action), Modifier.padding(horizontal = 16.dp, vertical = 4.dp), style = MaterialTheme.typography.bodyLarge)
        Choice(listOf(SeedLimitAction.STOP to R.string.pft_action_stop, SeedLimitAction.REMOVE to R.string.pft_action_remove,
            SeedLimitAction.REMOVE_WITH_DATA to R.string.pft_action_remove_data), s.seedLimitAction) { v -> update { it.copy(seedLimitAction = v) } }

        Section(R.string.pft_set_limits)
        NumberField(R.string.pft_set_down_limit, kb(s.downloadLimit)) { t -> update { it.copy(downloadLimit = bytes(t)) } }
        NumberField(R.string.pft_set_up_limit, kb(s.uploadLimit)) { t -> update { it.copy(uploadLimit = bytes(t)) } }
        NumberField(R.string.pft_set_seed_up_limit, kb(s.seedingUploadLimit)) { t -> update { it.copy(seedingUploadLimit = bytes(t)) } }
        NumberField(R.string.pft_set_max_conn, s.maxConnections.toString()) { t -> t.toIntOrNull()?.let { v -> update { it.copy(maxConnections = v) } } }
        NumberField(R.string.pft_set_max_conn_torrent, s.maxConnectionsPerTorrent.toString()) { t -> t.toIntOrNull()?.let { v -> update { it.copy(maxConnectionsPerTorrent = v) } } }
        NumberField(R.string.pft_set_slots, s.uploadSlotsPerTorrent.toString()) { t -> t.toIntOrNull()?.let { v -> update { it.copy(uploadSlotsPerTorrent = v) } } }
        NumberField(R.string.pft_set_active_downloads, s.maxActiveDownloads.toString()) { t -> t.toIntOrNull()?.let { v -> update { it.copy(maxActiveDownloads = v) } } }

        Section(R.string.pft_set_network)
        SwitchRow(stringResource(R.string.pft_set_wifi_only), s.networkRule == NetworkRule.WIFI_ONLY,
            { v -> update { it.copy(networkRule = if (v) NetworkRule.WIFI_ONLY else NetworkRule.ANY) } })
        SwitchRow(stringResource(R.string.pft_set_bind), s.bindToNetwork, { v -> update { it.copy(bindToNetwork = v) } }, stringResource(R.string.pft_set_bind_sub))
        SwitchRow(stringResource(R.string.pft_set_dht), s.dht, { v -> update { it.copy(dht = v) } })
        SwitchRow(stringResource(R.string.pft_set_lsd), s.lsd, { v -> update { it.copy(lsd = v) } })
        SwitchRow(stringResource(R.string.pft_set_pex), s.pex, { v -> update { it.copy(pex = v) } })
        SwitchRow(stringResource(R.string.pft_set_utp), s.utp, { v -> update { it.copy(utp = v) } })
        SwitchRow(stringResource(R.string.pft_set_upnp), s.portMapping, { v -> update { it.copy(portMapping = v) } })
        SwitchRow(stringResource(R.string.pft_set_incoming), s.incomingConnections, { v -> update { it.copy(incomingConnections = v) } })
        ListeningStatusRow(api)
        SwitchRow(stringResource(R.string.pft_set_random_port), s.randomPort, { v -> update { it.copy(randomPort = v) } })
        if (!s.randomPort) NumberField(R.string.pft_set_port, s.listenPort.toString()) { t -> t.toIntOrNull()?.takeIf { it in 1024..65535 }?.let { v -> update { it.copy(listenPort = v) } } }
        Text(stringResource(R.string.pft_set_proxy_note), Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)

        Section(R.string.pft_uq_section)
        UniqueSettings(api, s, ::update)

        Section(R.string.pft_set_privacy)
        SwitchRow(stringResource(R.string.pft_set_anonymous), s.anonymousMode, { v -> update { it.copy(anonymousMode = v) } }, stringResource(R.string.pft_set_anonymous_sub))
        Text(stringResource(R.string.pft_set_encryption), Modifier.padding(horizontal = 16.dp, vertical = 4.dp), style = MaterialTheme.typography.bodyLarge)
        Choice(listOf(EncryptionMode.PREFER to R.string.pft_enc_prefer, EncryptionMode.REQUIRE to R.string.pft_enc_require,
            EncryptionMode.DISABLE to R.string.pft_enc_disable), s.encryption) { v -> update { it.copy(encryption = v) } }
        Text(stringResource(R.string.pft_set_ip_note), Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
        SiteProfilesSection(api)
    }
}

private fun kb(b: Long?) = b?.let { (it / 1024).toString() } ?: ""
private fun bytes(t: String) = t.trim().toLongOrNull()?.takeIf { it > 0 }?.let { it * 1024 }

@Composable
private fun Section(title: Int) {
    Text(stringResource(title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp))
}

@Composable
internal fun NumberField(label: Int, value: String, decimal: Boolean = false, onCommit: (String) -> Unit) {
    // Audit UI-6: remember(value) reset the field on every commit ("1." became "1.0", so typing 1.5 gave 1.05).
    // Keep the typed text; take the stored value only when it means a different number.
    var text by remember { mutableStateOf(value) }
    androidx.compose.runtime.LaunchedEffect(value) {
        if (text.toDoubleOrNull() != value.toDoubleOrNull()) text = value
    }
    OutlinedTextField(
        value = text,
        onValueChange = { t ->
            text = t.filter { it.isDigit() || (decimal && it == '.') }
            onCommit(text)
        },
        label = { Text(stringResource(label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
    )
}

@Composable
private fun <T> Choice(options: List<Pair<T, Int>>, selected: T, onSelect: (T) -> Unit) {
    Column(Modifier.padding(horizontal = 8.dp)) {
        options.forEach { (v, label) ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected = v == selected, role = Role.RadioButton, onClick = { onSelect(v) }).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = v == selected, onClick = null)
                Text(stringResource(label), Modifier.padding(start = 8.dp))
            }
        }
    }
}
