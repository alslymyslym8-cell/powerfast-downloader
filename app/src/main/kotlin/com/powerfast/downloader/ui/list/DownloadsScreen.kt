package com.powerfast.downloader.ui.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.PlaylistAdd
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
import com.powerfast.downloader.ui.theme.appearanceToolbarColors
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
    /** R1b: the Streams section (HLS / DASH jobs) above the tabs. */
    header: @Composable () -> Unit = {},
) {
    val itemsOrNull by vm.items.collectAsStateWithLifecycle()
    val items = itemsOrNull ?: emptyList()
    val query by vm.query.collectAsStateWithLifecycle()
    val selection by vm.selection.collectAsStateWithLifecycle()
    var batchOpen by rememberSaveable { mutableStateOf(false) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var filter by rememberSaveable { mutableStateOf(StatusFilter.ALL) }
    var deleteIds by remember { mutableStateOf<List<Long>?>(null) }
    val tabs = ListTab.entries
    val pager = rememberPagerState(initialPage = 0) { tabs.size }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val drawer = androidx.compose.material3.rememberDrawerState(androidx.compose.material3.DrawerValue.Closed)
    var sort by rememberSaveable { mutableStateOf(SortKey.ORDER) }
    var descending by rememberSaveable { mutableStateOf(false) }
    var group by rememberSaveable { mutableStateOf<String?>(null) }
    var state by rememberSaveable { mutableStateOf<DownloadState?>(null) }
    var startDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var endDay by rememberSaveable { mutableStateOf<Long?>(null) }
    val ordered = remember(items, sort, descending) { sortItems(items, sort, descending) }
    val filtered = remember(ordered, group, state, startDay, endDay) { filterItems(ordered, group, state, startDay, endDay) }
    val key = Fmt.searchKey(query.trim())
    val searched = if (key.isBlank()) filtered else filtered.filter { Fmt.searchKey(it.fileName).contains(key) || it.url.lowercase().contains(key) }
    fun visibleFor(tab: ListTab): List<DownloadItem> {
        val inTab = searched.filter { DownloadsViewModel.inTab(it, tab) }
        return if (tab == ListTab.FINISHED) inTab else inTab.filter { matches(it, filter) }
    }
    val currentVisible = visibleFor(tabs[pager.currentPage])
    val selectionMode = selection.isNotEmpty()

    BackHandler(enabled = selectionMode) { vm.clearSelection() }
    BackHandler(enabled = searchOpen && !selectionMode) { searchOpen = false; vm.setQuery("") }

    FilterDrawer(drawer, sort, descending, group, state, startDay, endDay,
        onSort = { sort = it }, onReverse = { descending = it },
        onCategory = { group = it }, onState = { state = it; filter = StatusFilter.ALL },
        onDays = { start, end -> startDay = start; endDay = end },
        onApplyOrder = {
            vm.applyOrder(ordered.map { it.id })
            scope.launch { drawer.close() }
        }, onPurge = { kind ->
            val ids = purgeIds(items, kind)
            scope.launch { drawer.close(); if (ids.isNotEmpty()) deleteIds = ids }
        },
    ) {
        Scaffold(
            topBar = {
                when {
                    selectionMode -> SelectionBar(
                        count = selection.size,
                        onExit = vm::clearSelection,
                        onSelectAll = { vm.selectAll(currentVisible.map { it.id }) },
                        onInvert = { vm.invertSelection(currentVisible.map { it.id }) },
                        onPause = vm::pauseSelected,
                        onResume = vm::resumeSelected,
                        onDelete = { deleteIds = selection.toList() },
                    )
                    searchOpen -> SearchBar(query = query, onQuery = vm::setQuery, onClose = { searchOpen = false; vm.setQuery("") })
                    else -> TopAppBar(
                        colors = appearanceToolbarColors(),
                        title = { Text(stringResource(R.string.list_title), modifier = Modifier.semantics { heading() }) },
                        actions = {
                            IconButton(onClick = { scope.launch { drawer.open() } }) {
                                Icon(Icons.Filled.Tune, contentDescription = stringResource(R.string.filters_title))
                            }
                            IconButton(onClick = { batchOpen = true }) {
                                Icon(Icons.Filled.PlaylistAdd, contentDescription = stringResource(R.string.batch_title))
                            }
                            IconButton(onClick = { searchOpen = true }) {
                                Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.action_search))
                            }
                        },
                    )
                }
            },
            floatingActionButton = {
                if (!selectionMode) {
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
                    .fillMaxSize(),
            ) {
                if (AppGraph.isDemo) DemoBanner()
                SummaryHeader(items, onStartAll = vm::resumeAll, onStopAll = vm::pauseAll)
                header()
                PrimaryTabRow(selectedTabIndex = pager.currentPage) {
                    tabs.forEachIndexed { index, tab ->
                        val count = searched.count { DownloadsViewModel.inTab(it, tab) }
                        val label = stringResource(
                            when (tab) {
                                ListTab.QUEUE -> R.string.tab_queue
                                ListTab.FINISHED -> R.string.tab_finished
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
                            items.isEmpty() -> EmptyState(stringResource(R.string.empty_title), stringResource(R.string.empty_body), onAdd)
                            visible.isEmpty() && query.isNotBlank() -> EmptyState(stringResource(R.string.empty_search, Fmt.isolate(query.trim())), null, null)
                            visible.isEmpty() -> EmptyState(stringResource(R.string.empty_filtered), null, null)
                            else -> LazyColumn(
                                contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(visible, key = { it.id }) { item ->
                                    DownloadRow(
                                        item = item,
                                        selected = item.id in selection,
                                        selectionMode = selectionMode,
                                        onClick = { if (selectionMode) vm.toggleSelection(item.id) else onDetails(item.id) },
                                        onLongClick = { vm.toggleSelection(item.id) },
                                        onAction = { action ->
                                            when (action) {
                                                RowAction.PAUSE -> { vm.pause(item.id); Platform.toast(context, context.getString(R.string.announce_paused)) }
                                                RowAction.RESUME -> vm.resume(item.id)
                                                RowAction.RETRY -> vm.retry(item.id)
                                                RowAction.OPEN -> onOpen(item)
                                            }
                                        },
                                        onWhy = { onDetails(item.id) },
                                        onDelete = { deleteIds = listOf(item.id) },
                                        modifier = Modifier.animateItem(),
                                    )
                                }
                            }
                        }
                    }
                }
                StorageFooter(items.size)
            }
        }
    }

    if (batchOpen) com.powerfast.downloader.ui.add.BatchAddDialog(onDismiss = { batchOpen = false })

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
private fun SummaryHeader(items: List<DownloadItem>, onStartAll: () -> Unit, onStopAll: () -> Unit) {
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
                .align(Alignment.CenterVertically)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Text(stringResource(R.string.list_total_speed), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                speedText(speed) + " · " + stringResource(R.string.list_active_count, Fmt.num(running.size)),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = onStartAll) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(stringResource(R.string.action_start_all))
            }
            OutlinedButton(onClick = onStopAll) {
                Icon(Icons.Filled.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(stringResource(R.string.action_stop_all))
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
        colors = appearanceToolbarColors(),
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
