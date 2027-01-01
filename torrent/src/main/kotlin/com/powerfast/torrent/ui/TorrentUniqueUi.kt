package com.powerfast.torrent.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.powerfast.torrent.IndexedTorrent
import com.powerfast.torrent.R
import com.powerfast.torrent.TorrentApi
import com.powerfast.torrent.TorrentSettings
import com.powerfast.torrent.logic.PeerRules
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** One torrent: a web address as extra source (R34) and the files of another torrent app (X04). */
@Composable
internal fun ToolsTab(api: TorrentApi, id: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var url by rememberSaveable(id) { mutableStateOf("") }
    var message by remember(id) { mutableStateOf<String?>(null) }
    var busy by remember(id) { mutableStateOf(false) }
    val added = stringResource(R.string.pft_uq_web_added)
    val none = stringResource(R.string.pft_uq_adopt_none)
    fun run(block: suspend () -> String) {
        busy = true
        message = null
        scope.launch {
            message = try { block() } catch (e: CancellationException) { throw e } catch (e: Exception) { e.message ?: e.javaClass.simpleName }
            busy = false
        }
    }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree: Uri? ->
        if (tree != null) run { api.adoptFiles(id, tree.toString()).let { n -> if (n == 0) none else context.getString(R.string.pft_uq_adopt_done, n) } }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(stringResource(R.string.pft_uq_web_note), style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(url, { url = it }, label = { Text(stringResource(R.string.pft_uq_web_label)) }, textStyle = LtrText, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedButton(enabled = !busy && url.isNotBlank(), onClick = { run { api.addWebSource(id, url); url = ""; added } }) { Text(stringResource(R.string.pft_uq_web_add)) }
        HorizontalDivider(Modifier.padding(vertical = 12.dp))
        Text(stringResource(R.string.pft_uq_adopt_note), style = MaterialTheme.typography.bodyMedium)
        OutlinedButton(enabled = !busy, onClick = { pick.launch(null) }) { Text(stringResource(R.string.pft_uq_adopt_button)) }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
        message?.let { Text(it, Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.primary) }
    }
}

/** Settings: shared pieces (X01), peer rules (X23), two networks (R35), own search index (R21). */
@Composable
internal fun UniqueSettings(api: TorrentApi, s: TorrentSettings, update: ((TorrentSettings) -> TorrentSettings) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    SwitchRow(stringResource(R.string.pft_uq_merge), s.mergeSwarms, { v -> update { it.copy(mergeSwarms = v) } }, stringResource(R.string.pft_uq_merge_sub))
    SwitchRow(stringResource(R.string.pft_uq_both), s.bothNetworks, { v -> update { it.copy(bothNetworks = v) } }, stringResource(R.string.pft_uq_both_sub))
    SwitchRow(stringResource(R.string.pft_uq_i2p), s.i2pPort > 0, { v -> update { it.copy(i2pPort = if (v) 7656 else 0) } }, stringResource(R.string.pft_uq_i2p_sub))
    if (s.i2pPort > 0) NumberField(R.string.pft_uq_i2p_port, s.i2pPort.toString()) { t -> t.toIntOrNull()?.takeIf { it in 1..65535 }?.let { v -> update { it.copy(i2pPort = v) } } }

    SwitchRow(stringResource(R.string.pft_uq_rules), s.peerRulesOn, { v -> update { it.copy(peerRulesOn = v) } }, stringResource(R.string.pft_uq_rules_sub))
    if (s.peerRulesOn) {
        var text by remember(s.peerRules) { mutableStateOf(s.peerRules) }
        val bad = remember(text) { runCatching { PeerRules.parse(text) }.exceptionOrNull() as? PeerRules.BadRule }
        var blocked by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
        LaunchedEffect(Unit) { blocked = runCatching { api.blockedPeers() }.getOrDefault(emptyMap()) }
        Column(Modifier.padding(horizontal = 16.dp)) {
            OutlinedTextField(
                text, { text = it }, label = { Text(stringResource(R.string.pft_uq_rules_label)) }, textStyle = LtrText, minLines = 4, isError = bad != null,
                supportingText = { Text(bad?.let { stringResource(R.string.pft_uq_rules_bad, it.line, it.message.orEmpty()) } ?: stringResource(R.string.pft_uq_rules_words)) },
                modifier = Modifier.fillMaxWidth(),
            )
            Row {
                TextButton(enabled = bad == null && text != s.peerRules, onClick = { update { it.copy(peerRules = text) } }) { Text(stringResource(android.R.string.ok)) }
                TextButton(onClick = { text = PeerRules.DEFAULT }) { Text(stringResource(R.string.pft_uq_rules_reset)) }
                if (blocked.isNotEmpty()) TextButton(onClick = { scope.launch { api.unblockPeers(); blocked = emptyMap() } }) { Text(stringResource(R.string.pft_uq_unblock, blocked.size)) }
            }
        }
    }

    SwitchRow(stringResource(R.string.pft_uq_index), s.dhtIndex, { v -> update { it.copy(dhtIndex = v) } }, stringResource(R.string.pft_uq_index_sub))
    var count by remember { mutableStateOf(0L) }
    LaunchedEffect(s.dhtIndex) { count = runCatching { api.indexSize() }.getOrDefault(0) }
    if (s.dhtIndex || count > 0) Column(Modifier.padding(horizontal = 16.dp)) {
        var query by rememberSaveable { mutableStateOf("") }
        var found by remember { mutableStateOf<List<IndexedTorrent>?>(null) }
        Text(stringResource(R.string.pft_uq_index_count, count), style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(query, { query = it }, label = { Text(stringResource(R.string.pft_uq_index_search)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row {
            TextButton(enabled = query.isNotBlank(), onClick = { scope.launch { found = runCatching { api.searchIndex(query, 50) }.getOrDefault(emptyList()) } }) { Text(stringResource(R.string.pft_uq_index_go)) }
            TextButton(onClick = { scope.launch { runCatching { api.clearIndex() }; found = null; count = 0 } }) { Text(stringResource(R.string.pft_uq_index_clear)) }
        }
        if (found?.isEmpty() == true) Text(stringResource(R.string.pft_uq_index_none))
        found?.forEach { t ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(t.name, style = MaterialTheme.typography.bodyMedium)
                    Text(android.text.format.Formatter.formatShortFileSize(context, t.size), style = MaterialTheme.typography.bodySmall)
                }
                // The normal add window of this app opens, so nothing starts without a confirmation.
                TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(t.magnet)).setPackage(context.packageName)) } }) { Text(stringResource(R.string.pft_uq_index_add)) }
            }
        }
    }
}
