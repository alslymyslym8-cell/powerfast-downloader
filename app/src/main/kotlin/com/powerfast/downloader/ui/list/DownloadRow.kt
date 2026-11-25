package com.powerfast.downloader.ui.list

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Badge
import com.powerfast.downloader.ui.common.FileNameText
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.SegmentMiniBar
import com.powerfast.downloader.ui.common.StateChip
import com.powerfast.downloader.ui.common.States
import com.powerfast.downloader.ui.common.Tone
import com.powerfast.downloader.ui.common.durationText
import com.powerfast.downloader.ui.common.fileTypeIcon
import com.powerfast.downloader.ui.common.info
import com.powerfast.downloader.ui.common.labelRes
import com.powerfast.downloader.ui.common.speedText
import com.powerfast.downloader.ui.common.stateLabel
import com.powerfast.downloader.ui.common.tone
import com.powerfast.downloader.ui.common.toneColors
import androidx.compose.material.icons.filled.MoreVert
import com.powerfast.downloader.ui.common.currentLocale
import com.powerfast.downloader.ui.inc3.ListLogic
import com.powerfast.downloader.ui.inc3.ListPrefs
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule

enum class RowAction { PAUSE, RESUME, RETRY, OPEN }

fun primaryAction(item: DownloadItem): RowAction? = when {
    item.state == DownloadState.COMPLETED -> RowAction.OPEN
    States.canResume(item.state) -> RowAction.RESUME
    States.canRetry(item.state) -> RowAction.RETRY
    States.canPause(item.state) -> RowAction.PAUSE
    else -> null
}

private fun RowAction.icon(): ImageVector = when (this) {
    RowAction.PAUSE -> Icons.Filled.Pause
    RowAction.RESUME -> Icons.Filled.PlayArrow
    RowAction.RETRY -> Icons.Filled.Refresh
    RowAction.OPEN -> Icons.AutoMirrored.Filled.OpenInNew
}

private fun RowAction.labelRes(): Int = when (this) {
    RowAction.PAUSE -> R.string.action_pause
    RowAction.RESUME -> R.string.action_resume
    RowAction.RETRY -> R.string.action_retry
    RowAction.OPEN -> R.string.action_open
}

/** The second line under the name: "412 MB of 980 MB · 1.6 MB/s · 6 min left" (C-0013). */
@Composable
fun progressLine(item: DownloadItem, prefs: ListPrefs = ListPrefs()): String {
    val total = item.totalBytes
    val done = Fmt.bytes(item.downloadedBytes)
    val parts = mutableListOf<String>()
    when {
        item.state == DownloadState.COMPLETED -> parts += Fmt.bytes(total ?: item.downloadedBytes)
        item.state == DownloadState.FAILED && total != null -> parts += stringResource(R.string.row_stopped_at, done, Fmt.bytes(total))
        total != null -> parts += stringResource(R.string.row_progress_of, done, Fmt.bytes(total))
        else -> {
            parts += done
            parts += stringResource(R.string.row_unknown_size)
        }
    }
    if (item.state == DownloadState.RUNNING) {
        if (prefs.showSpeed) {
            // C-0019: average since the start instead of the current speed, when chosen and known.
            val average = if (prefs.averageSpeed) ListLogic.averageSpeed(item, System.currentTimeMillis()) else null
            parts += if (average != null) stringResource(R.string.r1a_row_average, speedText(average)) else speedText(item.bytesPerSecond)
        }
        val eta = item.etaSeconds
        if (eta != null && prefs.showEta) parts += stringResource(R.string.row_eta, durationText(eta))
    }
    return parts.joinToString(" · ")
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun DownloadRow(
    item: DownloadItem,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAction: (RowAction) -> Unit,
    onWhy: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    prefs: ListPrefs = ListPrefs(),
    fileMissing: Boolean = false,
    onMenu: (() -> Unit)? = null,
) {
    val action = primaryAction(item)
    val line = progressLine(item, prefs)
    val missingLabel = stringResource(R.string.r1a_row_missing)
    val menuLabel = stringResource(R.string.r1a_row_menu)
    val stats = if (prefs.showStats) {
        val locale = currentLocale()
        buildList {
            add(stringResource(R.string.r1a_row_connections, Fmt.num(item.connections)))
            ListLogic.averageSpeed(item, System.currentTimeMillis())?.let { add(stringResource(R.string.r1a_row_average, speedText(it))) }
            add(Fmt.dateTime(item.createdAtMillis, locale))
        }.joinToString(" · ")
    } else {
        null
    }
    val state = stateLabel(item)
    val fraction = Fmt.fraction(item)
    val tone = item.state.tone()
    val failure = if (item.state == DownloadState.FAILED || item.state == DownloadState.RETRYING) item.failure.info() else null
    val failureTitle = failure?.let { stringResource(it.title) }
    val waiting = States.canStartNow(item.state)

    val detailsLabel = stringResource(R.string.action_details)
    val selectLabel = stringResource(R.string.row_selected)
    val actionLabel = action?.let { stringResource(it.labelRes()) }
    val whyLabel = stringResource(if (failure != null) R.string.row_what_to_do else R.string.row_why)
    val deleteLabel = stringResource(R.string.action_delete)
    val description = buildList {
        add(item.fileName)
        add(state)
        add(line)
        if (failureTitle != null) add(failureTitle)
        if (fileMissing) add(missingLabel)
        if (stats != null) add(stats)
        if (selected) add(selectLabel)
    }.joinToString(", ")

    val container = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
    Surface(
        color = container,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .clearAndSetSemantics {
                contentDescription = description
                if (selectionMode) this.selected = selected
                onClick(label = if (selectionMode) selectLabel else detailsLabel) { onClick(); true }
                onLongClick(label = selectLabel) { onLongClick(); true }
                customActions = buildList {
                    if (action != null && actionLabel != null) add(CustomAccessibilityAction(actionLabel) { onAction(action); true })
                    if (failure != null || waiting) add(CustomAccessibilityAction(whyLabel) { onWhy(); true })
                    if (onMenu != null) add(CustomAccessibilityAction(menuLabel) { onMenu(); true })
                    add(CustomAccessibilityAction(deleteLabel) { onDelete(); true })
                }
            },
    ) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.Top) {
            TypeIcon(item, selected)
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FileNameText(item.fileName)
                if (item.state != DownloadState.COMPLETED) {
                    val barColor = if (tone == Tone.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    if (fraction != null) {
                        LinearProgressIndicator(progress = { fraction }, color = barColor, modifier = Modifier.fillMaxWidth())
                    } else if (item.state == DownloadState.RUNNING) {
                        LinearProgressIndicator(color = barColor, modifier = Modifier.fillMaxWidth())
                    }
                }
                if (prefs.showSegments && (item.state == DownloadState.RUNNING || item.state == DownloadState.PAUSED)) SegmentMiniBar(item)
                Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (stats != null) Text(stats, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StateChip(item)
                    // C-0122: the finished file is no longer where it was saved.
                    if (fileMissing) Badge(missingLabel, Icons.Filled.WarningAmber)
                    if (prefs.showBadges) {
                        if (item.networkRule != NetworkRule.ANY && item.state != DownloadState.COMPLETED) {
                            Badge(stringResource(item.networkRule.labelRes()), Icons.Filled.Wifi)
                        }
                        if (!item.resumable && item.state != DownloadState.COMPLETED) {
                            Badge(stringResource(R.string.row_not_resumable), Icons.Filled.WarningAmber)
                        }
                        if (item.state == DownloadState.COMPLETED && item.checksumVerified == true) {
                            Badge(stringResource(R.string.row_checksum_ok), Icons.Filled.Check)
                        }
                    }
                }
                if (failureTitle != null) {
                    val prefix = if (item.state == DownloadState.RETRYING) stringResource(R.string.wait_reason_retrying, failureTitle) else failureTitle
                    Text(prefix, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                if ((failure != null && item.state == DownloadState.FAILED) || waiting) {
                    TextButton(onClick = onWhy, enabled = !selectionMode) { Text(whyLabel) }
                }
            }
            if (!selectionMode) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (action != null) {
                        IconButton(onClick = { onAction(action) }) {
                            Icon(action.icon(), contentDescription = actionLabel)
                        }
                    }
                    if (onMenu != null) {
                        IconButton(onClick = onMenu) {
                            Icon(Icons.Filled.MoreVert, contentDescription = menuLabel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypeIcon(item: DownloadItem, selected: Boolean) {
    val (bg, fg) = if (selected) MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary else toneColors(item.state.tone())
    Surface(color = bg, contentColor = fg, shape = CircleShape, modifier = Modifier.size(40.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(if (selected) Icons.Filled.Check else fileTypeIcon(item.mimeType, item.fileName), contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}
