package com.powerfast.downloader.ui.inc3

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.FileNameText
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.speedText
import com.powerfast.downloader.ui.list.DownloadsViewModel
import com.powerfast.model.DownloadItem

internal fun MenuAction.labelRes(): Int = when (this) {
    MenuAction.OPEN -> R.string.action_open
    MenuAction.OPEN_WITH -> R.string.r1a_menu_open_with
    MenuAction.OPEN_FOLDER -> R.string.r1a_menu_open_folder
    MenuAction.SHARE_FILE -> R.string.r1a_menu_share_file
    MenuAction.PAUSE -> R.string.action_pause
    MenuAction.RESUME -> R.string.action_resume
    MenuAction.RETRY -> R.string.action_retry
    MenuAction.START_NOW -> R.string.action_start_now
    MenuAction.FORCE_START -> R.string.r1a_menu_force_start
    MenuAction.REDOWNLOAD -> R.string.r1a_menu_redownload
    MenuAction.EDIT -> R.string.r1a_menu_edit
    MenuAction.REFRESH_LINK -> R.string.r1a_menu_refresh_link
    MenuAction.ADD_MIRROR -> R.string.r1a_menu_add_mirror
    MenuAction.MOVE_PRIVATE -> R.string.private_move_in
    MenuAction.HASH -> R.string.r1a_menu_hash
    MenuAction.COPY_LINK -> R.string.action_copy_link
    MenuAction.SHARE_LINK -> R.string.action_share_link
    MenuAction.MOVE_TOP -> R.string.r1a_menu_move_top
    MenuAction.MOVE_UP -> R.string.r1a_menu_move_up
    MenuAction.MOVE_DOWN -> R.string.r1a_menu_move_down
    MenuAction.MOVE_BOTTOM -> R.string.r1a_menu_move_bottom
    MenuAction.SELECT -> R.string.r1a_menu_select
    MenuAction.PROPERTIES -> R.string.action_details
    MenuAction.DELETE -> R.string.action_delete
}

private fun MenuAction.icon(): ImageVector = when (this) {
    MenuAction.OPEN, MenuAction.OPEN_WITH -> Icons.AutoMirrored.Filled.OpenInNew
    MenuAction.OPEN_FOLDER -> Icons.Filled.Folder
    MenuAction.SHARE_FILE, MenuAction.SHARE_LINK -> Icons.Filled.Share
    MenuAction.PAUSE -> Icons.Filled.Pause
    MenuAction.RESUME, MenuAction.START_NOW -> Icons.Filled.PlayArrow
    MenuAction.RETRY -> Icons.Filled.Refresh
    MenuAction.FORCE_START -> Icons.Filled.FlashOn
    MenuAction.REDOWNLOAD -> Icons.Filled.RestartAlt
    MenuAction.EDIT -> Icons.Filled.Edit
    MenuAction.REFRESH_LINK -> Icons.Filled.Link
    MenuAction.ADD_MIRROR -> Icons.Filled.Add
    MenuAction.MOVE_PRIVATE -> Icons.Filled.Lock
    MenuAction.HASH -> Icons.Filled.Tag
    MenuAction.COPY_LINK -> Icons.Filled.ContentCopy
    MenuAction.MOVE_TOP -> Icons.Filled.VerticalAlignTop
    MenuAction.MOVE_UP -> Icons.Filled.ArrowUpward
    MenuAction.MOVE_DOWN -> Icons.Filled.ArrowDownward
    MenuAction.MOVE_BOTTOM -> Icons.Filled.VerticalAlignBottom
    MenuAction.SELECT -> Icons.Filled.CheckBox
    MenuAction.PROPERTIES -> Icons.Filled.Info
    MenuAction.DELETE -> Icons.Filled.Delete
}

/** One 56 dp row of a sheet: icon + label, one TalkBack node with the button role. */
@Composable
private fun SheetRow(icon: ImageVector, label: String, danger: Boolean = false, onClick: () -> Unit) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (danger) color else MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = color)
    }
}

/** RowMenu.dc.html: the context menu of one download (C-0081, ADM-0042). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RowMenuSheet(item: DownloadItem, actions: List<MenuAction>, onAction: (MenuAction) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            FileNameText(
                item.fileName,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp).semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
            HorizontalDivider()
            actions.forEach { a ->
                SheetRow(a.icon(), stringResource(a.labelRes()), danger = a == MenuAction.DELETE) { onDismiss(); onAction(a) }
            }
        }
    }
}

internal fun SortKey.labelRes(): Int = when (this) {
    SortKey.QUEUE -> R.string.r1a_sort_queue
    SortKey.NAME -> R.string.r1a_sort_name
    SortKey.SIZE -> R.string.r1a_sort_size
    SortKey.ADDED -> R.string.r1a_sort_added
    SortKey.PROGRESS -> R.string.r1a_sort_progress
    SortKey.TYPE -> R.string.r1a_sort_type
}

internal fun FileKind.labelRes(): Int = when (this) {
    FileKind.VIDEO -> R.string.r1a_kind_video
    FileKind.AUDIO -> R.string.r1a_kind_audio
    FileKind.IMAGE -> R.string.r1a_kind_image
    FileKind.DOCUMENT -> R.string.r1a_kind_document
    FileKind.ARCHIVE -> R.string.r1a_kind_archive
    FileKind.APP -> R.string.r1a_kind_app
    FileKind.OTHER -> R.string.r1a_kind_other
}

private fun DateFilter.labelRes(): Int = when (this) {
    DateFilter.ANY -> R.string.r1a_date_any
    DateFilter.TODAY -> R.string.r1a_date_today
    DateFilter.WEEK -> R.string.r1a_date_week
    DateFilter.MONTH -> R.string.r1a_date_month
}

/** FilterSort.dc.html: sort key and direction, filter by file type and by date added (C-0026, C-0032, C-0033, C-0036). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSortSheet(query: ListQuery, onChange: (ListQuery) -> Unit, onApplyToQueue: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.r1a_filter_title), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })

            Text(stringResource(R.string.r1a_sort_by), style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SortKey.entries.forEach { k ->
                    FilterChip(selected = query.sort == k, onClick = { onChange(query.copy(sort = k)) }, label = { Text(stringResource(k.labelRes())) })
                }
            }
            SwitchRow(stringResource(R.string.r1a_sort_descending), query.descending) { onChange(query.copy(descending = it)) }

            Text(stringResource(R.string.r1a_filter_type), style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FileKind.entries.forEach { k ->
                    FilterChip(
                        selected = k in query.kinds,
                        onClick = { onChange(query.copy(kinds = if (k in query.kinds) query.kinds - k else query.kinds + k)) },
                        label = { Text(stringResource(k.labelRes())) },
                    )
                }
            }

            Text(stringResource(R.string.r1a_filter_date), style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DateFilter.entries.forEach { d ->
                    FilterChip(selected = query.date == d, onClick = { onChange(query.copy(date = d)) }, label = { Text(stringResource(d.labelRes())) })
                }
            }

            if (query.sort != SortKey.QUEUE) {
                Text(stringResource(R.string.r1a_sort_apply_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = { onApplyToQueue(); onDismiss() }) { Text(stringResource(R.string.r1a_sort_apply)) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)) {
                TextButton(onClick = { onChange(ListQuery()) }, enabled = !query.isDefault) { Text(stringResource(R.string.r1a_filter_reset)) }
                Button(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
            }
        }
    }
}

/** Live graph of the total speed over the last minute (C-0068). The numbers are read out; the drawing is decorative. */
@Composable
fun SpeedGraph(vm: DownloadsViewModel, modifier: Modifier = Modifier) {
    val tick by vm.speedTick.collectAsStateWithLifecycle()
    val samples = remember(tick) { vm.speedHistory.samples() }
    val peak = samples.maxOrNull() ?: 0L
    val now = samples.lastOrNull() ?: 0L
    val line = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val description = stringResource(R.string.r1a_graph_a11y, Fmt.isolate(speedText(now)), Fmt.isolate(speedText(peak)))
    Column(modifier.clearAndSetSemantics { contentDescription = description }) {
        Canvas(Modifier.fillMaxWidth().height(72.dp)) {
            drawLine(grid, Offset(0f, size.height - 1f), Offset(size.width, size.height - 1f), strokeWidth = 1.dp.toPx())
            if (samples.size >= 2 && peak > 0) {
                val stepX = size.width / 59f
                val startX = size.width - stepX * (samples.size - 1)
                val path = Path()
                samples.forEachIndexed { i, v ->
                    val x = startX + stepX * i
                    val y = size.height - (v.toFloat() / peak.toFloat()) * (size.height - 4.dp.toPx()) - 2.dp.toPx()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, line, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        Text(
            stringResource(R.string.r1a_graph_caption, Fmt.isolate(speedText(now)), Fmt.isolate(speedText(peak))),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * QuickOptions.dc.html: the quick options of the list (ADM-0066…ADM-0069, C-0067) as a sheet, with the live
 * speed graph (C-0068), the card information switches (C-0015, C-0121), unit styles (C-0019…C-0021) and the
 * bar options (C-0070, C-0071, C-0126).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickOptionsSheet(vm: DownloadsViewModel, prefs: ListPrefs, onDismiss: () -> Unit) {
    val context = LocalContext.current
    fun set(f: (ListPrefs) -> ListPrefs) = ListPrefsStore.update(context, f)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(stringResource(R.string.r1a_quick_title), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            SpeedGraph(vm, Modifier.fillMaxWidth())

            Text(stringResource(R.string.r1a_quick_card), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp).semantics { heading() })
            SwitchRow(stringResource(R.string.r1a_card_speed), prefs.showSpeed) { on -> set { it.copy(showSpeed = on) } }
            SwitchRow(stringResource(R.string.r1a_card_eta), prefs.showEta) { on -> set { it.copy(showEta = on) } }
            SwitchRow(stringResource(R.string.r1a_card_badges), prefs.showBadges) { on -> set { it.copy(showBadges = on) } }
            SwitchRow(stringResource(R.string.r1a_card_segments), prefs.showSegments) { on -> set { it.copy(showSegments = on) } }
            SwitchRow(stringResource(R.string.r1a_card_stats), prefs.showStats, supporting = stringResource(R.string.r1a_card_stats_note)) { on -> set { it.copy(showStats = on) } }

            Text(stringResource(R.string.r1a_quick_units), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp).semantics { heading() })
            SwitchRow(stringResource(R.string.r1a_units_average), prefs.averageSpeed, supporting = stringResource(R.string.r1a_units_average_note)) { on -> set { it.copy(averageSpeed = on) } }
            SwitchRow(stringResource(R.string.r1a_units_bits), prefs.speedInBits) { on -> set { it.copy(speedInBits = on) } }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ListPrefs.SIZE_UNITS.forEach { u ->
                    val label = when (u) {
                        "iec" -> "KiB · MiB · GiB"
                        "decimal" -> "kB · MB · GB (1000)"
                        else -> "KB · MB · GB (1024)"
                    }
                    FilterChip(selected = prefs.sizeUnits == u, onClick = { set { it.copy(sizeUnits = u) } }, label = { Text(label) })
                }
            }

            Text(stringResource(R.string.r1a_quick_bars), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp).semantics { heading() })
            SwitchRow(stringResource(R.string.r1a_bars_fab), prefs.showFab, supporting = stringResource(R.string.r1a_bars_fab_note)) { on -> set { it.copy(showFab = on) } }
            SwitchRow(stringResource(R.string.r1a_bars_buttons), prefs.showHeaderButtons, supporting = stringResource(R.string.r1a_bars_buttons_note)) { on -> set { it.copy(showHeaderButtons = on) } }
            SwitchRow(stringResource(R.string.r1a_bars_bottom), prefs.barAtBottom) { on -> set { it.copy(barAtBottom = on) } }
            SwitchRow(stringResource(R.string.r1a_long_press_menu), prefs.longPressMenu, supporting = stringResource(R.string.r1a_long_press_menu_note)) { on -> set { it.copy(longPressMenu = on) } }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
            }
        }
    }
}
