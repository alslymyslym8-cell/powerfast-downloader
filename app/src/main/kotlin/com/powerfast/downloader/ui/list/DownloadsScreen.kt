package com.powerfast.downloader.ui.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.States
import com.powerfast.downloader.ui.common.DeleteConfirmDialog
import com.powerfast.downloader.ui.common.speedText
import com.powerfast.downloader.ui.inc3.FilterSortSheet
import com.powerfast.downloader.ui.inc3.ListDialog
import com.powerfast.downloader.ui.inc3.ListDialogHost
import com.powerfast.downloader.ui.inc3.ListLogic
import com.powerfast.downloader.ui.inc3.ListPrefs
import com.powerfast.downloader.ui.inc3.ListPrefsStore
import com.powerfast.downloader.ui.inc3.QuickOptionsSheet
import com.powerfast.downloader.ui.inc3.RowMenuLogic
import com.powerfast.downloader.ui.inc3.RowMenuSheet
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import com.powerfast.downloader.ui.streams.StreamTransferRow
import com.powerfast.downloader.ui.torrent.TorrentRow
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import kotlinx.coroutines.launch

private fun matches(item: DownloadItem, filter: StatusFilter) = when (filter) {
    StatusFilter.ALL -> true
    StatusFilter.ACTIVE -> item.state in States.ACTIVE
    StatusFilter.STOPPED -> item.state in States.STOPPED
    StatusFilter.FAILED -> item.state in States.FAILED
}

/** Main.dc.html / ListEnglish.dc.html: the downloads list (S-01). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(
    vm: DownloadsViewModel,
    snackbarHostState: SnackbarHostState,
    onDetails: (Long) -> Unit,
    onAdd: () -> Unit,
    onOpen: (DownloadItem) -> Unit,
    onTorrentDetails: (String) -> Unit,
) {
    val context0 = LocalContext.current
    val itemsOrNull by vm.items.collectAsStateWithLifecycle()
    val items = itemsOrNull ?: emptyList()
    val query by vm.query.collectAsStateWithLifecycle()
    val selection by vm.selection.collectAsStateWithLifecycle()
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var filter by rememberSaveable { mutableStateOf(StatusFilter.ALL) }
    var deleteIds by remember { mutableStateOf<List<Long>?>(null) }
    // R1a increment 3: list preferences, row menu, filter/sort, quick options, dialogs.
    LaunchedEffect(Unit) { ListPrefsStore.load(context0) }
    val prefs by ListPrefsStore.prefs.collectAsStateWithLifecycle()
    val missing by vm.missing.collectAsStateWithLifecycle()
    var menuFor by remember { mutableStateOf<Long?>(null) }
    var dialog by remember { mutableStateOf<ListDialog?>(null) }
    var filterOpen by rememberSaveable { mutableStateOf(false) }
    var quickOpen by rememberSaveable { mutableStateOf(false) }
    var duplicatesOpen by remember { mutableStateOf(false) }
    var mainMenu by remember { mutableStateOf(false) }
    val tabs = ListTab.entries
    val pager = rememberPagerState(initialPage = 0) { tabs.size }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val torrents by AppGraph.torrents.torrents.collectAsStateWithLifecycle(initialValue = emptyList())
    val streams by AppGraph.streams.entries.collectAsStateWithLifecycle()
    val hosted = remember(torrents, streams) {
        buildList<HostedTransfer> {
            torrents.forEach { add(HostedTransfer.Torrent(it, size)) }
            streams.forEach { add(HostedTransfer.Stream(it, size)) }
        }.associateBy { it.item.id }
    }
    // Selection and destructive batch actions are scoped to the direct-download engine.
    val selectionMode = selection.isNotEmpty()
    val transfers = if (selectionMode) items else items + hosted.values.map { it.item }
    val key = Fmt.searchKey(query.trim())
    val searched = if (key.isBlank()) transfers else transfers.filter { Fmt.searchKey(it.fileName).contains(key) || it.url.lowercase().contains(key) }
    fun visibleFor(tab: ListTab): List<DownloadItem> {
        val inTab = searched.filter { DownloadsViewModel.inTab(it, tab) }
        val byStatus = if (tab == ListTab.FINISHED) inTab else inTab.filter { matches(it, filter) }
        return ListLogic.apply(byStatus, prefs.query, System.currentTimeMillis(), java.time.ZoneId.systemDefault())
    }
    val currentVisible = visibleFor(tabs[pager.currentPage])
    BackHandler(enabled = selectionMode) { vm.clearSelection() }
    BackHandler(enabled = searchOpen && !selectionMode) { searchOpen = false; vm.setQuery("") }

    val bar: @Composable () -> Unit = {
            when {
                selectionMode -> SelectionBar(
                    count = selection.size,
                    onExit = vm::clearSelection,
                    onSelectAll = { vm.selectAll(currentVisible.filterNot { it.id in hosted }.map { it.id }) },
                    onInvert = { vm.invertSelection(currentVisible.filterNot { it.id in hosted }.map { it.id }) },
                    onPause = vm::pauseSelected,
                    onResume = vm::resumeSelected,
                    onDelete = { deleteIds = selection.toList() },
                    onChangeAll = { dialog = ListDialog.ChangeAll(selection.toList()) },
                )
                searchOpen -> SearchBar(query = query, onQuery = vm::setQuery, onClose = { searchOpen = false; vm.setQuery("") })
                else -> TopAppBar(
                    colors = com.powerfast.downloader.r1ac.r1acTopBarColors(), // R1a Team C: toolbar colour (C-0219)
                    title = {
                        val title = if (tabs[pager.currentPage] == ListTab.FINISHED) R.string.transfer_library else R.string.list_title
                        Text(stringResource(title), modifier = Modifier.semantics { heading() })
                    },
                    actions = {
                        if (!prefs.showFab) {
                            IconButton(onClick = onAdd) { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_add_download)) }
                        }
                        IconButton(onClick = { searchOpen = true }) {
                            Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.action_search))
                        }
                        IconButton(onClick = { com.powerfast.downloader.vault.PrivateNav.open = true }) {
                            Icon(Icons.Filled.Lock, contentDescription = stringResource(R.string.private_title))
                        }
                        val filterLabel = stringResource(R.string.r1a_filter_title)
                        IconButton(onClick = { filterOpen = true }) {
                            BadgedBox(badge = { if (!prefs.query.isDefault) Badge { Text(Fmt.num(prefs.query.filterCount.coerceAtLeast(1))) } }) {
                                Icon(Icons.Filled.FilterList, contentDescription = filterLabel)
                            }
                        }
                        IconButton(onClick = { mainMenu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.action_more)) }
                        DropdownMenu(expanded = mainMenu, onDismissRequest = { mainMenu = false }) {
                            if (tabs[pager.currentPage] != ListTab.FINISHED) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.transfer_library)) },
                                    onClick = {
                                        mainMenu = false
                                        scope.launch { pager.animateScrollToPage(tabs.indexOf(ListTab.FINISHED)) }
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.transfer_duplicates)) },
                                enabled = itemsOrNull != null,
                                onClick = { mainMenu = false; duplicatesOpen = true },
                            )
                            DropdownMenuItem(text = { Text(stringResource(R.string.transfer_start_direct)) }, onClick = { mainMenu = false; vm.resumeAll() })
                            DropdownMenuItem(text = { Text(stringResource(R.string.transfer_stop_direct)) }, onClick = { mainMenu = false; vm.pauseAll() })
                            DropdownMenuItem(text = { Text(stringResource(R.string.transfer_clear_finished_direct)) }, onClick = { mainMenu = false; dialog = ListDialog.ClearFinished })
                            DropdownMenuItem(text = { Text(stringResource(R.string.transfer_delete_direct)) }, onClick = { mainMenu = false; dialog = ListDialog.DeleteAll })
                            DropdownMenuItem(text = { Text(stringResource(R.string.r1a_quick_title)) }, onClick = { mainMenu = false; quickOpen = true })
                        }
                    },
                )
            }
    }

    Scaffold(
        topBar = { if (!prefs.barAtBottom) bar() },
        // C-0126: the bar at the bottom must not reserve the status-bar inset.
        bottomBar = { if (prefs.barAtBottom) Box(Modifier.consumeWindowInsets(WindowInsets.statusBars)) { bar() } },
        floatingActionButton = {
            if (!selectionMode && prefs.showFab) {
                FloatingActionButton(onClick = onAdd) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_add_download))
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .then(if (prefs.barAtBottom) Modifier.statusBarsPadding() else Modifier)
                .fillMaxSize(),
        ) {
            if (AppGraph.isDemo) DemoBanner()
            SummaryHeader(transfers, onStartAll = vm::resumeAll, onStopAll = vm::pauseAll, showButtons = prefs.showHeaderButtons)
            PrimaryTabRow(selectedTabIndex = pager.currentPage) {
                tabs.forEachIndexed { index, tab ->
                    val count = searched.count { DownloadsViewModel.inTab(it, tab) }
                    val label = stringResource(
                        when (tab) {
                            ListTab.QUEUE -> R.string.tab_queue
                            ListTab.FINISHED -> R.string.transfer_library
                            ListTab.ALL -> R.string.tab_all
                        },
                    )
                    Tab(
                        selected = pager.currentPage == index,
                        onClick = { scope.launch { pager.animateScrollToPage(index) } },
                        text = { Text(stringResource(R.string.tab_with_count, label, Fmt.num(count)), maxLines = 2, textAlign = TextAlign.Center) },
                    )
                }
            }
            HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
                val tab = tabs[page]
                val tabItems = searched.filter { DownloadsViewModel.inTab(it, tab) }
                val visible = visibleFor(tab)
                Column(Modifier.fillMaxSize()) {
                    if (tab != ListTab.FINISHED && tabItems.isNotEmpty()) {
                        FilterChips(filter, tabItems) { filter = it }
                    }
                    when {
                        itemsOrNull == null -> Spacer(Modifier.weight(1f))
                        transfers.isEmpty() -> EmptyState(stringResource(R.string.empty_title), stringResource(R.string.empty_body), onAdd)
                        visible.isEmpty() && query.isNotBlank() -> EmptyState(stringResource(R.string.empty_search, Fmt.isolate(query.trim())), null, null)
                        visible.isEmpty() -> EmptyState(stringResource(R.string.empty_filtered), null, null)
                        else -> LazyColumn(
                            contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(visible, key = { hosted[it.id]?.key ?: "http:" + it.id }) { item ->
                                when (val transfer = hosted[item.id]) {
                                    is HostedTransfer.Stream -> StreamTransferRow(transfer.entry)
                                    is HostedTransfer.Torrent -> {
                                        val torrent = transfer.torrent
                                        TorrentRow(
                                            torrent,
                                            onClick = { onTorrentDetails(torrent.id) },
                                            onPause = { scope.launch { runCatching { AppGraph.torrents.pause(torrent.id) } } },
                                            onResume = { scope.launch { runCatching { AppGraph.torrents.resume(torrent.id) } } },
                                        )
                                    }
                                    null -> DownloadRow(
                                        item = item,
                                        selected = item.id in selection,
                                        selectionMode = selectionMode,
                                        onClick = { if (selectionMode) vm.toggleSelection(item.id) else onDetails(item.id) },
                                        onLongClick = { if (prefs.longPressMenu && !selectionMode) menuFor = item.id else vm.toggleSelection(item.id) },
                                        onAction = { action ->
                                            when (action) {
                                                // C-0124: a queued download asks "stop or start now?".
                                                RowAction.PAUSE -> if (item.state == DownloadState.QUEUED) {
                                                    dialog = ListDialog.StopOrForce(item.id)
                                                } else {
                                                    vm.pause(item.id); Platform.toast(context, context.getString(R.string.announce_paused))
                                                }
                                                RowAction.RESUME -> vm.resume(item.id)
                                                RowAction.RETRY -> vm.retry(item.id)
                                                // C-0123: a finished download whose file is gone asks "open or download again?".
                                                RowAction.OPEN -> if (item.id in missing) dialog = ListDialog.OpenOrAgain(item.id) else onOpen(item)
                                            }
                                        },
                                        prefs = prefs,
                                        fileMissing = item.id in missing,
                                        onMenu = { menuFor = item.id },
                                        onWhy = { onDetails(item.id) },
                                        onDelete = { deleteIds = listOf(item.id) },
                                        modifier = Modifier.animateItem(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            StorageFooter(transfers.size)
        }
    }

    menuFor?.let { id ->
        val item = items.firstOrNull { it.id == id }
        if (item == null) {
            LaunchedEffect(id) { menuFor = null }
        } else {
            RowMenuSheet(
                item = item,
                actions = RowMenuLogic.actionsFor(item, vm.queueIds(), fileMissing = id in missing),
                onDismiss = { menuFor = null },
                onAction = { a ->
                    com.powerfast.downloader.ui.inc3.performMenuAction(
                        a, item, vm, context, scope,
                        onOpenWith = onOpen,
                        onDialog = { dialog = it },
                        onProperties = onDetails,
                        onDelete = { deleteIds = listOf(it) },
                    )
                },
            )
        }
    }

    if (duplicatesOpen) DuplicatesDialog(items, vm, onDetails, onDismiss = { duplicatesOpen = false })

    if (filterOpen) {
        FilterSortSheet(
            query = prefs.query,
            onChange = { q -> ListPrefsStore.update(context, { it.copy(query = q) }) },
            onApplyToQueue = {
                val q = prefs.query
                vm.applySortToQueue(q) {
                    ListPrefsStore.update(context, { it.copy(query = q.copy(sort = com.powerfast.downloader.ui.inc3.SortKey.QUEUE, descending = false)) })
                    Platform.toast(context, context.getString(R.string.r1a_sort_applied))
                }
            },
            onDismiss = { filterOpen = false },
        )
    }

    if (quickOpen) QuickOptionsSheet(vm, prefs, onDismiss = { quickOpen = false })

    ListDialogHost(
        dialog = dialog,
        items = items,
        vm = vm,
        onOpen = onOpen,
        onDeleteAll = { ids -> deleteIds = ids },
        onDismiss = { dialog = null },
    )

    deleteIds?.let { ids ->
        DeleteConfirmDialog(
            count = ids.size,
            onConfirm = { withFile -> vm.delete(ids, withFile) },
            onDismiss = { deleteIds = null },
        )
    }
}

@Composable
private fun DemoBanner() {
    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.demo_banner), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
    }
}

/** Header from Main.dc.html: total speed, active count, Start all / Stop all (C-0069, ADM places). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SummaryHeader(items: List<DownloadItem>, onStartAll: () -> Unit, onStopAll: () -> Unit, showButtons: Boolean = true) {
    val running = items.filter { it.state == DownloadState.RUNNING }
    val speed = running.sumOf { it.bytesPerSecond }
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            Modifier
                .weight(1f)
                // Audit UI-7: no live region here; the total speed changes every second and TalkBack read it out
                // continuously over whatever the user was doing.
                .align(Alignment.CenterVertically),
        ) {
            Text(stringResource(R.string.list_total_speed), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                speedText(speed) + " · " + stringResource(R.string.list_active_count, Fmt.num(running.size)),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (showButtons) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = onStartAll) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(stringResource(R.string.transfer_start_direct))
            }
            OutlinedButton(onClick = onStopAll) {
                Icon(Icons.Filled.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(stringResource(R.string.transfer_stop_direct))
            }
        }
    }
}

@Composable
private fun FilterChips(selected: StatusFilter, items: List<DownloadItem>, onSelect: (StatusFilter) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatusFilter.entries.forEach { f ->
            val count = items.count { matches(it, f) }
            val label = stringResource(
                when (f) {
                    StatusFilter.ALL -> R.string.filter_all
                    StatusFilter.ACTIVE -> R.string.filter_active
                    StatusFilter.STOPPED -> R.string.filter_paused
                    StatusFilter.FAILED -> R.string.filter_failed
                },
            )
            FilterChip(
                selected = selected == f,
                onClick = { onSelect(f) },
                label = { Text(stringResource(R.string.tab_with_count, label, Fmt.num(count))) },
            )
        }
    }
}

@Composable
private fun EmptyState(title: String, body: String?, onAdd: (() -> Unit)?) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        if (body != null) {
            Spacer(Modifier.height(4.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        if (onAdd != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(stringResource(R.string.action_add_download))
            }
        }
    }
}

@Composable
private fun StorageFooter(trigger: Int) {
    val context = LocalContext.current
    var free by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(trigger) { free = Platform.freeBytes(context) }
    val value = free ?: return
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Storage, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.size(6.dp))
        Text(stringResource(R.string.storage_free, Fmt.bytes(value)), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectionBar(
    count: Int,
    onExit: () -> Unit,
    onSelectAll: () -> Unit,
    onInvert: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onDelete: () -> Unit,
    onChangeAll: () -> Unit = {},
) {
    var menu by remember { mutableStateOf(false) }
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        navigationIcon = {
            IconButton(onClick = onExit) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_exit_selection)) }
        },
        title = { Text(stringResource(R.string.selected_count, Fmt.num(count)), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) },
        actions = {
            IconButton(onClick = onPause) { Icon(Icons.Filled.Pause, contentDescription = stringResource(R.string.action_pause)) }
            IconButton(onClick = onResume) { Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.action_resume)) }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete)) }
            IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.action_more)) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(stringResource(R.string.action_select_all)) }, onClick = { menu = false; onSelectAll() })
                DropdownMenuItem(text = { Text(stringResource(R.string.action_invert_selection)) }, onClick = { menu = false; onInvert() })
                DropdownMenuItem(text = { Text(stringResource(R.string.r1a_change_all)) }, onClick = { menu = false; onChangeAll() })
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(query: String, onQuery: (String) -> Unit, onClose: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close)) }
        },
        title = {
            TextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                placeholder = { Text(stringResource(R.string.search_hint)) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus),
            )
        },
        actions = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQuery("") }) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_clear_search)) }
            }
        },
    )
}
