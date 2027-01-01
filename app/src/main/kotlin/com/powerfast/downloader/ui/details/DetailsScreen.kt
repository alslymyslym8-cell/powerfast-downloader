package com.powerfast.downloader.ui.details

import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.powerfast.downloader.ui.inc3.ExtraProperties
import com.powerfast.downloader.ui.inc3.ListDialog
import com.powerfast.downloader.ui.inc3.ListDialogHost
import com.powerfast.downloader.ui.inc3.MenuAction
import com.powerfast.downloader.ui.inc3.RowMenuLogic
import com.powerfast.downloader.ui.inc3.RowMenuSheet
import com.powerfast.downloader.ui.inc3.WhyCardInc3
import com.powerfast.downloader.ui.inc3.performMenuAction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.inc3.FileKind
import com.powerfast.downloader.ui.common.DeleteConfirmDialog
import com.powerfast.downloader.ui.common.ErrorAction
import com.powerfast.downloader.ui.common.FileNameText
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.SegmentMap
import com.powerfast.downloader.ui.common.StateChip
import com.powerfast.downloader.ui.common.States
import com.powerfast.downloader.ui.common.currentLocale
import com.powerfast.downloader.ui.common.durationText
import com.powerfast.downloader.ui.common.info
import com.powerfast.downloader.ui.common.labelRes
import com.powerfast.downloader.ui.common.speedText
import com.powerfast.downloader.ui.common.stateLabel
import com.powerfast.downloader.ui.list.DownloadsViewModel
import com.powerfast.downloader.ui.list.RowAction
import com.powerfast.downloader.ui.list.primaryAction
import com.powerfast.downloader.ui.theme.LocalExtraColors
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState

/** Details.dc.html (Overview + "Why?") with the ErrorExplainer.dc.html card for failures (S-03). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailsScreen(
    id: Long,
    vm: DownloadsViewModel,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpen: (DownloadItem) -> Unit,
    onRecover: (DownloadItem) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val items by vm.items.collectAsStateWithLifecycle()
    val item = items?.firstOrNull { it.id == id }
    val context = LocalContext.current
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    // R1a increment 3: the row menu and its dialogs are available here too.
    var menuOpen by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf<ListDialog?>(null) }
    val missing by vm.missing.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.details_title), modifier = Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
                },
                actions = {
                    if (item != null) {
                        com.powerfast.downloader.r1ac.R1acFileAction(item) // R1a Team C: rename / change folder (C-0297, C-0299)
                        IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete)) }
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.r1a_row_menu)) }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        if (item == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                if (items != null) Text(stringResource(R.string.details_not_found), style = MaterialTheme.typography.bodyLarge)
            }
            return@Scaffold
        }
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FileNameText(item.fileName, style = MaterialTheme.typography.titleLarge, singleLine = false)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StateChip(item)
                item.totalBytes?.let { Text(Fmt.bytes(it), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.align(Alignment.CenterVertically)) }
            }
            val fraction = Fmt.fraction(item)
            if (fraction != null && item.state != DownloadState.COMPLETED) {
                LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
            }

            if (item.state == DownloadState.FAILED || item.state == DownloadState.CANCELLED || item.state == DownloadState.RETRYING) {
                ErrorExplainer(
                    item = item,
                    onAction = { action ->
                        when (action) {
                            ErrorAction.RETRY, ErrorAction.REDOWNLOAD -> vm.retry(item.id)
                            ErrorAction.OPEN_PAGE -> Platform.openUrl(context, item.url)
                            ErrorAction.STORAGE_SETTINGS -> Platform.openStorageSettings(context)
                            ErrorAction.APP_SETTINGS -> onOpenSettings()
                            ErrorAction.DELETE -> confirmDelete = true
                        }
                    },
                )
            } else if (item.state in States.WAITING || item.waitReason != null) {
                WhyCardInc3(
                    item = item,
                    onStartNow = { if (item.state == DownloadState.SCHEDULED) vm.startNow(item.id) else vm.retry(item.id) },
                    onForceStart = { vm.forceStart(item.id) },
                    onResume = { vm.resume(item.id) },
                    onEdit = { dialog = ListDialog.Edit(item.id) },
                    onStorage = { Platform.openStorageSettings(context) },
                    onOpenPage = { Platform.openUrl(context, item.url) },
                )
            }
            if (item.id in missing) {
                Text(stringResource(R.string.r1a_row_missing), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            if (item.failure == com.powerfast.model.FailureKind.LINK_EXPIRED && item.state == DownloadState.FAILED) {
                OutlinedButton(onClick = { onRecover(item) }) {
                    Text(stringResource(R.string.recover_browser))
                }
                // ExpiredLink.dc.html: the saved part stays; a fresh link for the same file continues it.
                OutlinedButton(onClick = { dialog = ListDialog.RefreshLink(item.id) }) { Text(stringResource(R.string.r1a_menu_refresh_link)) }
            }

            ActionButtons(item, vm, onOpen)
            if (item.state == DownloadState.COMPLETED && item.id !in missing) {
                val kind = FileKind.of(item.fileName, item.mimeType)
                if (kind == FileKind.AUDIO || kind == FileKind.VIDEO) {
                    androidx.compose.runtime.key(item.id) {
                        MediaTools(item.fileName) { vm.openTarget(item.id) }
                    }
                }
            }

            SectionTitle(stringResource(R.string.details_segments))
            if (item.segments.isEmpty()) {
                Text(stringResource(R.string.details_no_segments), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                SegmentMap(item.segments)
            }

            SectionTitle(stringResource(R.string.details_overview))
            Properties(item)
            ExtraProperties(item)
            // bug-discovery 0.3.0: the recorded content identification (and "Choose quality" for a stream manifest).
            com.powerfast.downloader.ui.discovery.DetailsIdentification(item)
        }
    }

    if (menuOpen && item != null) {
        RowMenuSheet(
            item = item,
            actions = RowMenuLogic.actionsFor(item, vm.queueIds(), fileMissing = item.id in missing) - MenuAction.PROPERTIES - MenuAction.SELECT,
            onDismiss = { menuOpen = false },
            onAction = { a ->
                performMenuAction(
                    a, item, vm, context, scope,
                    onOpenWith = onOpen,
                    onDialog = { dialog = it },
                    onProperties = {},
                    onDelete = { confirmDelete = true },
                )
            },
        )
    }
    ListDialogHost(
        dialog = dialog,
        items = listOfNotNull(item),
        vm = vm,
        onOpen = onOpen,
        onDeleteAll = {},
        onDismiss = { dialog = null },
    )

    if (confirmDelete && item != null) {
        DeleteConfirmDialog(
            count = 1,
            onConfirm = { withFile -> vm.delete(listOf(item.id), withFile); onBack() },
            onDismiss = { confirmDelete = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActionButtons(item: DownloadItem, vm: DownloadsViewModel, onOpen: (DownloadItem) -> Unit) {
    val context = LocalContext.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (primaryAction(item)) {
            RowAction.PAUSE -> Button(onClick = { vm.pause(item.id) }) { Text(stringResource(R.string.action_pause)) }
            RowAction.RESUME -> Button(onClick = { vm.resume(item.id) }) { Text(stringResource(R.string.action_resume)) }
            RowAction.RETRY -> Button(onClick = { vm.retry(item.id) }) { Text(stringResource(R.string.action_retry)) }
            RowAction.OPEN -> Button(onClick = { onOpen(item) }) { Text(stringResource(R.string.action_open)) }
            null -> Unit
        }
        val label = stringResource(R.string.details_link)
        OutlinedButton(onClick = { Platform.copyText(context, label, item.url) }) {
            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.action_copy_link))
        }
        OutlinedButton(onClick = { Platform.shareText(context, item.url) }) {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.action_share_link))
        }
        // R1a team B: queue order, force start, link refresh, per-download options, hash, install.
        OutlinedButton(onClick = { com.powerfast.downloader.r1ab.R1ab.open(context, com.powerfast.downloader.r1ab.R1ab.toolsIntent(context, item.id)) }) {
            Text(stringResource(R.string.r1ab_entry_tools))
        }
    }
}

/** "Why?" for every waiting state (principle 4, N-087). */
@Composable
private fun WhyCard(item: DownloadItem, onStartNow: () -> Unit) {
    val extra = LocalExtraColors.current
    val reason = when (item.state) {
        DownloadState.WAITING_NETWORK -> stringResource(R.string.wait_reason_network)
        DownloadState.WAITING_WIFI -> stringResource(R.string.wait_reason_wifi)
        DownloadState.SCHEDULED -> stringResource(R.string.wait_reason_scheduled)
        DownloadState.RETRYING -> stringResource(R.string.wait_reason_retrying, stringResource(item.failure.info().title))
        else -> stringResource(R.string.wait_reason_queued)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = extra.warningContainer, contentColor = extra.onWarningContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.details_why), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            }
            Text(reason, style = MaterialTheme.typography.bodyMedium)
            if (States.canStartNow(item.state)) {
                Text(stringResource(R.string.wait_change_hint), style = MaterialTheme.typography.bodySmall)
                Button(onClick = onStartNow) { Text(stringResource(R.string.action_start_now)) }
            }
        }
    }
}

/** ErrorExplainer.dc.html: plain-language cause, what the app tried, next action, technical details. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ErrorExplainer(item: DownloadItem, onAction: (ErrorAction) -> Unit) {
    val info = item.failure.info()
    val context = LocalContext.current
    var techOpen by rememberSaveable { mutableStateOf(false) }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.err_title), style = MaterialTheme.typography.labelLarge, modifier = Modifier.semantics { heading() })
            Text(stringResource(info.title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            Text(stringResource(info.body), style = MaterialTheme.typography.bodyMedium)
            if (item.downloadedBytes > 0 && item.resumable && item.failure != com.powerfast.model.FailureKind.CHECKSUM_MISMATCH) {
                Text(stringResource(R.string.err_tried), style = MaterialTheme.typography.labelLarge)
                Text("• " + stringResource(R.string.err_tried_saved, Fmt.isolate(Fmt.bytes(item.downloadedBytes))), style = MaterialTheme.typography.bodySmall)
            }
            if (item.state != DownloadState.RETRYING) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    info.actions.forEachIndexed { index, action ->
                        if (index == 0) {
                            Button(onClick = { onAction(action) }) { Text(stringResource(action.labelRes())) }
                        } else {
                            OutlinedButton(onClick = { onAction(action) }) { Text(stringResource(action.labelRes())) }
                        }
                    }
                }
            }
            val detail = buildString {
                append("kind: ").append(item.failure?.name ?: "UNKNOWN")
                item.failureDetail?.let { append('\n').append(it) }
            }
            TextButton(onClick = { techOpen = !techOpen }) {
                Icon(if (techOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                Spacer(Modifier.size(4.dp))
                Text(stringResource(R.string.err_tech))
            }
            if (techOpen) {
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, textDirection = TextDirection.Ltr),
                )
                val label = stringResource(R.string.err_tech)
                TextButton(onClick = { Platform.copyText(context, label, detail) }) { Text(stringResource(R.string.action_copy_details)) }
            }
        }
    }
}

@Composable
private fun Properties(item: DownloadItem) {
    val locale = currentLocale()
    val none = stringResource(R.string.value_none)
    val total = item.totalBytes
    val percent = Fmt.percent(item)
    val eta = item.etaSeconds
    val completedAt = item.completedAtMillis
    val rows = buildList {
        add(R.string.details_status to stateLabel(item))
        add(R.string.details_name to item.fileName)
        add(R.string.details_path to "${item.destinationLabel}/${item.fileName}")
        add(R.string.details_link to item.url)
        add(R.string.details_percent to (percent?.let { "$it%" } ?: none))
        add(R.string.details_size to (total?.let { Fmt.bytes(it) } ?: stringResource(R.string.value_unknown)))
        add(R.string.details_downloaded to Fmt.bytes(item.downloadedBytes))
        add(R.string.details_remaining to (total?.let { Fmt.bytes((it - item.downloadedBytes).coerceAtLeast(0)) } ?: none))
        add(R.string.details_speed to (if (item.state == DownloadState.RUNNING) speedText(item.bytesPerSecond) else none))
        add(R.string.details_time_left to (eta?.let { durationText(it) } ?: none))
        if (completedAt != null) add(R.string.details_download_time to durationText((completedAt - item.createdAtMillis) / 1000))
        add(R.string.details_connections to Fmt.num(item.connections))
        add(R.string.details_network_rule to stringResource(item.networkRule.labelRes()))
        add(R.string.details_resumable to stringResource(if (item.resumable) R.string.value_yes else R.string.value_no))
        add(R.string.details_queue_position to Fmt.num(item.queuePosition))
        add(R.string.details_mime to (item.mimeType ?: none))
        add(R.string.details_added to Fmt.dateTime(item.createdAtMillis, locale))
        add(R.string.details_finished to (completedAt?.let { Fmt.dateTime(it, locale) } ?: none))
        add(R.string.details_checksum to checksumText(item))
    }
    val ltrKeys = setOf(R.string.details_path, R.string.details_link, R.string.details_mime)
    Column {
        rows.forEach { (label, value) ->
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp).semantics(mergeDescendants = true) {}) {
                Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = if (label in ltrKeys) TextDirection.Ltr else TextDirection.Content),
                )
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun checksumText(item: DownloadItem): String {
    val sum = item.checksum ?: return stringResource(R.string.details_checksum_none)
    val result = when (item.checksumVerified) {
        true -> stringResource(R.string.details_checksum_ok)
        false -> stringResource(R.string.details_checksum_bad)
        null -> stringResource(R.string.details_checksum_pending)
    }
    return "$result\n$sum"
}
