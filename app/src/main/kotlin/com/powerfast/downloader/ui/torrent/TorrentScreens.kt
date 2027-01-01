package com.powerfast.downloader.ui.torrent

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.FileNameText
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.torrent.EngineState
import com.powerfast.torrent.EngineStatus
import com.powerfast.torrent.TorrentItem
import com.powerfast.torrent.TorrentSource
import com.powerfast.torrent.TorrentState
import com.powerfast.torrent.ui.TorrentDetailsScreen
import com.powerfast.torrent.ui.TorrentSettingsSection
import kotlinx.coroutines.launch
import com.powerfast.torrent.ui.Fmt as TFmt

/** True for a text that looks like a magnet link (BEP 9). */
fun isMagnet(text: String): Boolean = text.trim().startsWith("magnet:?", ignoreCase = true)

/** Torrents tab: the list of [TorrentItem]s, add a magnet link or open a .torrent file. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TorrentsScreen(onDetails: (String) -> Unit, onAdd: (TorrentSource) -> Unit, onSettings: (() -> Unit)? = null) {
    val api = AppGraph.torrents
    val items by api.torrents.collectAsState(initial = emptyList())
    val status by api.status.collectAsState()
    val scope = rememberCoroutineScope()
    var magnetOpen by rememberSaveable { mutableStateOf(false) }
    // r1b: A-0387 list filter and A-0389 quick options.
    var filterName by rememberSaveable { mutableStateOf(com.powerfast.torrent.logic.TorrentFilter.ALL.name) }
    val filter = com.powerfast.torrent.logic.TorrentFilters.byName(filterName)
    val shown = androidx.compose.runtime.remember(items, filter) { com.powerfast.torrent.logic.TorrentFilters.apply(filter, items) }
    var quickOpen by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) onAdd(TorrentSource.ContentUri(uri.toString()))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.torrents_title), modifier = Modifier.semantics { heading() }) },
                actions = {
                    IconButton(onClick = { quickOpen = true }) {
                        Icon(androidx.compose.material.icons.Icons.Filled.Tune, contentDescription = stringResource(R.string.r1b_torrent_quick_options))
                    }
                    IconButton(onClick = { runCatching { pickFile.launch(arrayOf("application/x-bittorrent", "application/octet-stream")) } }) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = stringResource(R.string.torrent_open_file))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { magnetOpen = true }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.torrent_add_magnet))
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            EngineBanner(status)
            if (items.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(stringResource(R.string.torrents_empty), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.torrents_empty_body), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                com.powerfast.torrent.ui.TorrentFilterChips(items, filter, onSelect = { filterName = it.name })
                if (shown.isEmpty()) {
                    Text(
                        stringResource(com.powerfast.torrent.R.string.pft_filter_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                    )
                }
                LazyColumn(contentPadding = PaddingValues(bottom = 96.dp)) {
                    items(shown, key = { it.id }) { t ->
                        TorrentRow(
                            t,
                            onClick = { onDetails(t.id) },
                            onPause = { scope.launch { runCatching { api.pause(t.id) } } },
                            onResume = { scope.launch { runCatching { api.resume(t.id) } } },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (quickOpen) {
        androidx.compose.material3.ModalBottomSheet(onDismissRequest = { quickOpen = false }) {
            com.powerfast.torrent.ui.TorrentQuickOptions(api, onOpenSettings = onSettings, onDone = { quickOpen = false })
        }
    }

    if (magnetOpen) {
        TextInputDialog(
            title = stringResource(R.string.torrent_add_magnet),
            initial = "",
            label = stringResource(R.string.torrent_magnet_label),
            hint = "magnet:?xt=urn:btih:…",
            ltr = true,
            validate = { v -> if (v.isBlank() || isMagnet(v)) null else context.getString(R.string.torrent_magnet_invalid) },
            onConfirm = { v -> if (isMagnet(v)) onAdd(TorrentSource.Magnet(v.trim())) },
            onDismiss = { magnetOpen = false },
        )
    }
}

@Composable
private fun EngineBanner(status: EngineStatus) {
    val err = status.error ?: return
    if (status.state == EngineState.RUNNING || status.state == EngineState.STARTING || status.state == EngineState.STOPPED && err.kind == com.powerfast.torrent.TorrentErrorKind.NOT_STARTED) return
    Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
        Text(
            stringResource(TFmt.error(err.kind)),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
internal fun TorrentRow(t: TorrentItem, onClick: () -> Unit, onPause: () -> Unit, onResume: () -> Unit) {
    val state = stringResource(TFmt.state(t.state))
    val percent = TFmt.percent(t.progress)
    val speeds = stringResource(R.string.torrent_speeds, TFmt.rate(t.downloadRate), TFmt.rate(t.uploadRate))
    val description = stringResource(R.string.torrent_row_description, t.name, state, percent)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FileNameText(t.name)
            LinearProgressIndicator(progress = { t.progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            Text(
                "$state · ${Fmt.isolate(percent)} · ${Fmt.isolate(TFmt.bytes(t.totalWanted))}" +
                    if (t.state == TorrentState.DOWNLOADING || t.state == TorrentState.SEEDING) " · ${Fmt.isolate(speeds)}" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val running = t.state in setOf(TorrentState.DOWNLOADING, TorrentState.SEEDING, TorrentState.FETCHING_METADATA, TorrentState.CHECKING, TorrentState.QUEUED)
        if (running) {
            IconButton(onClick = onPause) { Icon(Icons.Filled.Pause, contentDescription = stringResource(R.string.action_pause)) }
        } else if (t.state == TorrentState.PAUSED || t.state == TorrentState.ERROR || t.state == TorrentState.WAITING_NETWORK) {
            IconButton(onClick = onResume) { Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.action_resume)) }
        }
    }
}

/** TorrentDetailsScreen (Info, Files, Peers, Trackers, Pieces) under a top bar with Back. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TorrentDetailsRoute(id: String, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.torrent_details_title), modifier = Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
                },
            )
        },
    ) { padding ->
        TorrentDetailsScreen(AppGraph.torrents, id, onRemoved = onBack, modifier = Modifier.padding(padding))
    }
}

/** Settings > Torrent, with the watch-folder picker (ACTION_OPEN_DOCUMENT_TREE + persistable permission). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TorrentSettingsRoute(onBack: () -> Unit) {
    val context = LocalContext.current
    // The section hands us a callback; it lives only while this screen is shown (not across process death).
    val holder = androidx.compose.runtime.remember { arrayOfNulls<(String) -> Unit>(1) }
    val pickTree = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }
                .recoverCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            holder[0]?.invoke(uri.toString())
        }
        holder[0] = null
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_torrent), modifier = Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
                },
            )
        },
    ) { padding ->
        TorrentSettingsSection(
            AppGraph.torrents,
            onPickWatchFolder = { done ->
                holder[0] = done
                runCatching { pickTree.launch(null) }.onFailure { holder[0] = null }
            },
            modifier = Modifier.padding(padding).fillMaxSize(),
        )
    }
}
