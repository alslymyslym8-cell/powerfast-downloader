package com.powerfast.torrent.ui

import android.os.StatFs
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.powerfast.torrent.AddTorrentOptions
import com.powerfast.torrent.FilePriority
import com.powerfast.torrent.R
import com.powerfast.torrent.TorrentApi
import com.powerfast.torrent.TorrentErrorKind
import com.powerfast.torrent.TorrentException
import com.powerfast.torrent.TorrentMetadata
import com.powerfast.torrent.TorrentSource
import com.powerfast.torrent.logic.Check
import com.powerfast.torrent.logic.FileRow
import com.powerfast.torrent.logic.FileSort
import com.powerfast.torrent.logic.FileTree
import kotlinx.coroutines.launch

/**
 * Torrent add dialog (TorrentAdd artboard; A-0292, A-0293, A-0294, A-0343, A-0344, A-0347, ADM-0134, ADM-0148,
 * ADM-0164). Reads the .torrent or fetches the magnet's metadata, then lets the user pick files.
 */
@Composable
fun TorrentAddDialog(
    api: TorrentApi,
    source: TorrentSource,
    onDismiss: () -> Unit,
    onAdded: (String) -> Unit,
    sequentialDefault: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    var meta by remember { mutableStateOf<TorrentMetadata?>(null) }
    var error by remember { mutableStateOf<TorrentErrorKind?>(null) }
    var attempt by remember { mutableStateOf(0) }
    var priorities by remember { mutableStateOf(emptyMap<Int, FilePriority>()) }
    var sequential by remember { mutableStateOf(sequentialDefault) }
    var startPaused by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(source, attempt) {
        error = null
        meta = null
        try {
            meta = api.inspect(source)
        } catch (e: TorrentException) {
            error = e.error.kind
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            error = TorrentErrorKind.INVALID_TORRENT
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pft_add_title)) },
        text = {
            val m = meta
            when {
                error != null -> Text(stringResource(Fmt.error(error!!)))
                m == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.pft_fetching_metadata))
                }
                else -> AddBody(m, priorities, { priorities = it }, sequential, { sequential = it }, startPaused, { startPaused = it })
            }
        },
        confirmButton = {
            when {
                error != null && error != TorrentErrorKind.DUPLICATE && error != TorrentErrorKind.DISABLED ->
                    TextButton(onClick = { attempt++ }) { Text(stringResource(R.string.pft_retry)) }
                meta != null -> TextButton(
                    enabled = !busy && meta!!.files.any { (priorities[it.index] ?: FilePriority.NORMAL) != FilePriority.SKIP },
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                val id = api.add(source, AddTorrentOptions(priorities, sequential, startPaused))
                                onAdded(id)
                            } catch (e: TorrentException) {
                                error = e.error.kind
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                // Audit UI-2: an I/O or SecurityException (content URI permission gone, unreadable
                                // file, libtorrent load failure) must show an error, not crash the app.
                                error = TorrentErrorKind.ENGINE
                            } finally {
                                busy = false
                            }
                        }
                    },
                ) { Text(stringResource(R.string.pft_start)) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.pft_cancel)) } },
    )
}

@Composable
private fun AddBody(
    m: TorrentMetadata,
    priorities: Map<Int, FilePriority>,
    setPriorities: (Map<Int, FilePriority>) -> Unit,
    sequential: Boolean,
    setSequential: (Boolean) -> Unit,
    startPaused: Boolean,
    setStartPaused: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val free = remember { runCatching { StatFs((context.getExternalFilesDir(null) ?: context.filesDir).path).availableBytes }.getOrNull() }
    val selected = m.files.sumOf { if ((priorities[it.index] ?: FilePriority.NORMAL) == FilePriority.SKIP) 0L else it.size }
    Column {
        Text(m.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(
            stringResource(R.string.pft_size) + " " + Fmt.bytes(m.totalSize) + " · " + stringResource(R.string.pft_files_count, m.files.size) +
                " · " + stringResource(if (m.isHybrid) R.string.pft_hybrid else if (m.isV2) R.string.pft_v2 else R.string.pft_v1),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(stringResource(R.string.pft_info_hash) + " " + (m.infoHashV1 ?: m.infoHashV2 ?: ""), style = LtrText, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.padding(4.dp))
        FileList(m, priorities, setPriorities, editablePriority = false, modifier = Modifier.heightIn(max = 280.dp))
        HorizontalDivider()
        SwitchRow(stringResource(R.string.pft_sequential), sequential, setSequential)
        SwitchRow(stringResource(R.string.pft_start_paused), startPaused, setStartPaused)
        Text(
            stringResource(R.string.pft_selected, Fmt.bytes(selected)) + (free?.let { " · " + stringResource(R.string.pft_free_space, Fmt.bytes(it)) } ?: ""),
            style = MaterialTheme.typography.bodyMedium,
            color = if (free != null && selected > free) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** File tree with checkboxes, search and sort; shared by the add dialog and the Files tab. */
@Composable
fun FileList(
    m: TorrentMetadata,
    priorities: Map<Int, FilePriority>,
    setPriorities: (Map<Int, FilePriority>) -> Unit,
    editablePriority: Boolean,
    modifier: Modifier = Modifier,
    files: List<com.powerfast.torrent.TorrentFileInfo> = m.files,
) {
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(FileSort.DEFAULT) }
    var collapsed by remember { mutableStateOf(emptySet<String>()) }
    var sortMenu by remember { mutableStateOf(false) }
    val rows = remember(files, priorities, collapsed, query, sort) { FileTree.rows(files, priorities, collapsed, query, sort) }
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                label = { Text(stringResource(R.string.pft_search_files)) }, modifier = Modifier.weight(1f),
            )
            Box {
                TextButton(onClick = { sortMenu = true }) { Text(stringResource(R.string.pft_sort)) }
                DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                    listOf(
                        FileSort.NAME_ASC to R.string.pft_sort_name, FileSort.SIZE_DESC to R.string.pft_sort_size,
                        FileSort.PROGRESS_ASC to R.string.pft_sort_progress,
                    ).forEach { (s, label) ->
                        DropdownMenuItem(text = { Text(stringResource(label)) }, onClick = { sort = s; sortMenu = false })
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { setPriorities(FileTree.selectAll(files, true)) }) { Text(stringResource(R.string.pft_select_all)) }
            TextButton(onClick = { setPriorities(FileTree.selectAll(files, false)) }) { Text(stringResource(R.string.pft_select_none)) }
        }
        LazyColumn {
            items(rows, key = { it.key }) { row ->
                FileRowView(row, editablePriority,
                    onToggle = { setPriorities(FileTree.toggle(row, priorities)) },
                    onExpand = { collapsed = if (row.key in collapsed) collapsed - row.key else collapsed + row.key },
                    expanded = row.key !in collapsed,
                    onPriority = { p -> setPriorities(priorities + row.fileIndices.associateWith { p }) },
                )
            }
        }
    }
}

@Composable
private fun FileRowView(
    row: FileRow,
    editablePriority: Boolean,
    onToggle: () -> Unit,
    onExpand: () -> Unit,
    expanded: Boolean,
    onPriority: (FilePriority) -> Unit,
) {
    val state = when (row.check) { Check.ALL -> ToggleableState.On; Check.NONE -> ToggleableState.Off; Check.SOME -> ToggleableState.Indeterminate }
    val stateText = stringResource(when (row.check) { Check.ALL -> R.string.pft_checked; Check.NONE -> R.string.pft_unchecked; Check.SOME -> R.string.pft_partly })
    val cd = if (row.isFolder) stringResource(R.string.pft_folder_cd, row.name, Fmt.bytes(row.size))
    else stringResource(R.string.pft_file_cd, row.name, Fmt.bytes(row.size), Fmt.percent(if (row.size == 0L) 1f else row.doneBytes.toFloat() / row.size))
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .semantics(mergeDescendants = true) { contentDescription = cd; stateDescription = stateText }
            .padding(start = (row.depth * 16).dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TriStateCheckbox(state = state, onClick = null)
        Column(Modifier.weight(1f).padding(start = 4.dp)) {
            Text(row.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
            Text(Fmt.bytes(row.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (row.isFolder) {
            TextButton(onClick = onExpand) { Text(stringResource(if (expanded) R.string.pft_collapse else R.string.pft_expand)) }
        } else if (editablePriority && row.priority != null) {
            Box {
                TextButton(onClick = { menu = true }) { Text(stringResource(Fmt.priority(row.priority))) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    FilePriority.entries.forEach { p ->
                        DropdownMenuItem(text = { Text(stringResource(Fmt.priority(p))) }, onClick = { onPriority(p); menu = false })
                    }
                }
            }
        }
    }
}
