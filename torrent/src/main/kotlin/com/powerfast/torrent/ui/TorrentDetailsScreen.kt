package com.powerfast.torrent.ui

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.powerfast.torrent.FilePriority
import com.powerfast.torrent.PeerTransport
import com.powerfast.torrent.R
import com.powerfast.torrent.TorrentApi
import com.powerfast.torrent.TorrentItem
import com.powerfast.torrent.TorrentMetadata
import com.powerfast.torrent.TorrentState
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

/** Torrent details (TorrentDetails artboard): Info, Files, Peers, Trackers, Pieces; FR-050 A-0390, FR-051. */
@Composable
fun TorrentDetailsScreen(api: TorrentApi, id: String, onRemoved: () -> Unit, modifier: Modifier = Modifier) {
    val item by remember(id) { api.torrents.map { l -> l.firstOrNull { it.id == id } } }.collectAsState(initial = null)
    val meta by remember(id) { api.metadata(id) }.collectAsState(initial = null)
    var tab by rememberSaveable { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val tabs = listOf(R.string.pft_tab_info, R.string.pft_tab_files, R.string.pft_tab_peers, R.string.pft_tab_trackers, R.string.pft_tab_pieces, R.string.pft_uq_tab)
    Column(modifier.fillMaxSize()) {
        val it = item
        if (it != null) Header(it)
        if (it != null) Actions(it,
            onPause = { scope.launch { runCatching { api.pause(id) } } },
            onResume = { scope.launch { runCatching { api.resume(id) } } },
            onRecheck = { scope.launch { runCatching { api.forceRecheck(id) } } },
            onAnnounce = { scope.launch { runCatching { api.announce(id) } } },
            onRemove = { withData -> scope.launch { runCatching { api.remove(id, withData) }; onRemoved() } },
        )
        androidx.compose.material3.ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
            tabs.forEachIndexed { i, label -> Tab(selected = tab == i, onClick = { tab = i }, text = { Text(stringResource(label)) }) }
        }
        when (tab) {
            0 -> InfoTab(it, meta)
            1 -> FilesTab(api, id, meta)
            2 -> PeersTab(api, id)
            3 -> TrackersTab(api, id)
            4 -> PiecesTab(api, id)
            else -> ToolsTab(api, id)
        }
    }
}

@Composable
private fun Header(item: TorrentItem) {
    Column(Modifier.padding(16.dp)) {
        Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(
            stringResource(Fmt.state(item.state)) + " · " + Fmt.percent(item.progress) + " · ↓ " + Fmt.rate(item.downloadRate) +
                " · ↑ " + Fmt.rate(item.uploadRate) + " · " + stringResource(R.string.pft_ratio, Fmt.ratio(item.ratio)),
            style = MaterialTheme.typography.bodySmall,
        )
        LinearProgressIndicator(progress = { item.progress }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        item.error?.let { Text(stringResource(Fmt.error(it.kind)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Actions(
    item: TorrentItem,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRecheck: () -> Unit,
    onAnnounce: () -> Unit,
    onRemove: (Boolean) -> Unit,
) {
    FlowRow(Modifier.padding(horizontal = 12.dp)) {
        val paused = item.state == TorrentState.PAUSED || item.state == TorrentState.COMPLETED || item.state == TorrentState.ERROR
        if (paused) OutlinedButton(onClick = onResume) { Text(stringResource(R.string.pft_resume)) }
        else OutlinedButton(onClick = onPause) { Text(stringResource(R.string.pft_pause)) }
        TextButton(onClick = onRecheck) { Text(stringResource(R.string.pft_recheck)) }
        TextButton(onClick = onAnnounce) { Text(stringResource(R.string.pft_announce)) }
        // Audit UI-1: removing (and above all deleting the downloaded files) asks first; one tap must not lose data.
        var confirm by rememberSaveable { mutableStateOf<Boolean?>(null) }
        TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.pft_remove)) }
        TextButton(onClick = { confirm = true }) { Text(stringResource(R.string.pft_remove_with_data), color = MaterialTheme.colorScheme.error) }
        confirm?.let { withData ->
            AlertDialog(
                onDismissRequest = { confirm = null },
                title = { Text(stringResource(if (withData) R.string.pft_remove_with_data else R.string.pft_remove)) },
                text = { Text(stringResource(if (withData) R.string.pft_remove_data_confirm else R.string.pft_remove_confirm, item.name)) },
                confirmButton = {
                    TextButton(onClick = { confirm = null; onRemove(withData) }) {
                        Text(
                            stringResource(if (withData) R.string.pft_remove_with_data else R.string.pft_remove),
                            color = if (withData) MaterialTheme.colorScheme.error else androidx.compose.ui.graphics.Color.Unspecified,
                        )
                    }
                },
                dismissButton = { TextButton(onClick = { confirm = null }) { Text(stringResource(R.string.pft_cancel)) } },
            )
        }
    }
}

@Composable
private fun InfoTab(item: TorrentItem?, meta: TorrentMetadata?) {
    val df = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
        if (meta == null) Text(stringResource(R.string.pft_no_metadata), Modifier.padding(16.dp))
        val selectedFiles = meta?.files?.count { it.priority != FilePriority.SKIP }
        InfoRow(stringResource(R.string.pft_total_size), Fmt.bytes(meta?.totalSize))
        InfoRow(stringResource(R.string.pft_selected_files), if (meta == null) null else "$selectedFiles / ${meta.files.size}")
        InfoRow(stringResource(R.string.pft_uploaded), item?.let { Fmt.bytes(it.uploadedBytes) })
        InfoRow(stringResource(R.string.pft_upload_speed), item?.let { Fmt.rate(it.uploadRate) })
        InfoRow(stringResource(R.string.pft_download_speed), item?.let { Fmt.rate(it.downloadRate) })
        InfoRow(stringResource(R.string.pft_peers_seeds), item?.let { "${it.peers} / ${it.seeds}" })
        InfoRow(stringResource(R.string.pft_seeding_time), item?.let { Fmt.duration(it.seedingSeconds) })
        InfoRow(stringResource(R.string.pft_availability), item?.let { String.format(java.util.Locale.getDefault(), "%.2f", it.availability) })
        InfoRow(stringResource(R.string.pft_pieces), meta?.pieceCount?.toString())
        InfoRow(stringResource(R.string.pft_piece_size), meta?.let { Fmt.bytes(it.pieceLength.toLong()) })
        InfoRow(stringResource(R.string.pft_created_on), meta?.creationDateSeconds?.let { df.format(Date(it * 1000)) })
        InfoRow(stringResource(R.string.pft_hash_v1), meta?.infoHashV1, ltr = true)
        InfoRow(stringResource(R.string.pft_hash_v2), meta?.infoHashV2, ltr = true)
        InfoRow(stringResource(R.string.pft_comment), meta?.comment)
        InfoRow(stringResource(R.string.pft_created_by), meta?.createdBy)
        InfoRow(stringResource(R.string.pft_save_path), item?.destinationLabel, ltr = true)
        if (meta?.isPrivate == true) InfoRow(stringResource(R.string.pft_private), "✓")
        InfoRow(stringResource(R.string.pft_tab_trackers), meta?.trackers?.joinToString("\n")?.ifEmpty { null }, ltr = true)
        Text(stringResource(R.string.pft_set_ip_note), Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
    }
}

/** One property row; tapping copies the value (FR-051 "tapping a value copies it"). */
@Composable
private fun InfoRow(label: String, value: String?, ltr: Boolean = false) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val copied = stringResource(R.string.pft_copied)
    val shown = value ?: stringResource(R.string.pft_unknown)
    val cd = stringResource(R.string.pft_copy_cd, label, shown)
    Column(
        Modifier.fillMaxWidth()
            .clickable(enabled = value != null) {
                clipboard.setText(AnnotatedString(value ?: ""))
                Toast.makeText(context, copied, Toast.LENGTH_SHORT).show()
            }
            .semantics(mergeDescendants = true) { contentDescription = cd }
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(shown, style = if (ltr) LtrText else MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun FilesTab(api: TorrentApi, id: String, meta: TorrentMetadata?) {
    val files by remember(id) { api.files(id) }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    if (meta == null) {
        Text(stringResource(R.string.pft_no_metadata), Modifier.padding(16.dp))
        return
    }
    val current = files.associate { it.index to it.priority }
    FileList(
        m = meta, priorities = current, editablePriority = true, files = files, modifier = Modifier.padding(8.dp),
        setPriorities = { next ->
            val changed = next.filter { (k, v) -> current[k] != v }
            if (changed.isNotEmpty()) scope.launch { runCatching { api.setFilePriorities(id, changed) } }
        },
    )
}

@Composable
private fun PeersTab(api: TorrentApi, id: String) {
    val peers by remember(id) { api.peers(id) }.collectAsState(initial = emptyList())
    val enc = stringResource(R.string.pft_encrypted)
    Column(Modifier.padding(8.dp)) {
        Text(stringResource(R.string.pft_peers_connected, peers.size), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(8.dp))
        if (peers.isEmpty()) Text(stringResource(R.string.pft_no_peers), Modifier.padding(8.dp))
        LazyColumn {
            // Audit UI-8: no key; two peer entries can share an address and a duplicate key crashes LazyColumn.
            items(peers) { p ->
                val transport = when (p.transport) { PeerTransport.UTP -> "uTP"; PeerTransport.TCP -> "TCP"; PeerTransport.OTHER -> "" }
                val cd = stringResource(R.string.pft_peer_cd, p.address, p.client, Fmt.rate(p.downloadRate), Fmt.percent(p.progress))
                Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = cd }.padding(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(p.address, style = LtrText)
                        Text(p.client + " · " + transport + if (p.encrypted) " · $enc" else "", style = MaterialTheme.typography.bodySmall)
                    }
                    Column {
                        Text("↓ " + Fmt.rate(p.downloadRate), style = MaterialTheme.typography.bodySmall)
                        Text(Fmt.percent(p.progress), style = MaterialTheme.typography.bodySmall)
                    }
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun TrackersTab(api: TorrentApi, id: String) {
    val trackers by remember(id) { api.trackers(id) }.collectAsState(initial = emptyList())
    LazyColumn(Modifier.padding(8.dp)) {
        if (trackers.isEmpty()) item { Text(stringResource(R.string.pft_no_trackers), Modifier.padding(8.dp)) }
        items(trackers, key = { it.url }) { t ->
            val status = stringResource(when {
                t.updating -> R.string.pft_tracker_updating
                t.working -> R.string.pft_tracker_working
                else -> R.string.pft_tracker_failed
            })
            Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(8.dp)) {
                Text(t.url, style = LtrText)
                Text("#${t.tier + 1} · $status" + (t.message?.let { " · $it" } ?: ""), style = MaterialTheme.typography.bodySmall,
                    color = if (t.working || t.updating) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error)
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun PiecesTab(api: TorrentApi, id: String) {
    val pieces by remember(id) { api.pieces(id) }.collectAsState(initial = null)
    val p = pieces
    Column(Modifier.padding(16.dp)) {
        if (p == null) {
            Text(stringResource(R.string.pft_no_metadata))
            return@Column
        }
        Text(stringResource(R.string.pft_pieces_summary, p.havePieces, p.pieceCount, Fmt.bytes(p.pieceLength.toLong())))
        val done = MaterialTheme.colorScheme.primary
        val partly = MaterialTheme.colorScheme.primaryContainer
        val none = MaterialTheme.colorScheme.surfaceVariant
        val cd = stringResource(R.string.pft_pieces_cd, p.havePieces, p.pieceCount)
        val columns = 32
        val rowsCount = (p.cells.size + columns - 1) / columns
        Canvas(Modifier.fillMaxWidth().height((rowsCount * 10).dp.coerceAtLeast(10.dp)).padding(top = 8.dp).semantics { contentDescription = cd }) {
            val cw = size.width / columns
            val ch = cw.coerceAtMost(size.height / rowsCount.coerceAtLeast(1))
            p.cells.forEachIndexed { i, v ->
                val c: Color = when { v >= 1f -> done; v > 0f -> partly; else -> none }
                // Cells run in reading order: right-to-left in RTL layouts.
                val col = i % columns
                val x = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - (col + 1) * cw else col * cw
                drawRect(c, topLeft = Offset(x + 1f, (i / columns) * ch + 1f), size = Size(cw - 2f, ch - 2f))
            }
        }
        Text(stringResource(R.string.pft_pieces_legend), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
    }
}
