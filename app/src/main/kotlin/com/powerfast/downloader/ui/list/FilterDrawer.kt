package com.powerfast.downloader.ui.list

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.labelRes
import com.powerfast.model.DownloadState
import java.time.LocalDate

@Composable
private fun <T> Picker(label: String, value: T, options: List<Pair<T,String>>, onChange: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        TextButton(onClick = { open = true }) { Text(label + " · " + options.first { it.first == value }.second) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { (key, title) ->
                DropdownMenuItem(text = { Text(title) }, onClick = { onChange(key); open = false })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilterDrawer(
    drawer: DrawerState, sort: SortKey, descending: Boolean, group: String?, state: DownloadState?,
    start: Long?, end: Long?, onSort: (SortKey) -> Unit, onReverse: (Boolean) -> Unit,
    onCategory: (String?) -> Unit, onState: (DownloadState?) -> Unit, onDays: (Long?, Long?) -> Unit,
    onApplyOrder: () -> Unit, onPurge: (PurgeGroup) -> Unit, content: @Composable () -> Unit,
) {
    val direction = LocalLayoutDirection.current
    val context = LocalContext.current
    val all = stringResource(R.string.filter_all)
    val categories = listOf(null to all) + listOf("video" to R.string.group_video, "audio" to R.string.group_audio,
        "image" to R.string.group_image, "text" to R.string.group_text, "archive" to R.string.group_archive,
        "app" to R.string.group_app, "other" to R.string.group_other).map { it.first to stringResource(it.second) }
    val sortOptions = listOf(SortKey.ORDER to R.string.sort_order, SortKey.NAME to R.string.sort_name,
        SortKey.SIZE to R.string.sort_size, SortKey.TIME to R.string.sort_time, SortKey.CATEGORY to R.string.sort_category)
        .map { it.first to stringResource(it.second) }
    fun pickDay(day: Long?, apply: (Long) -> Unit) {
        val initial = day?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now()
        DatePickerDialog(context, { _, y, m, d -> apply(LocalDate.of(y, m + 1, d).toEpochDay()) },
            initial.year, initial.monthValue - 1, initial.dayOfMonth).show()
    }

    // The controls open from the right in both interface languages.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(drawerState = drawer, gesturesEnabled = drawer.isOpen, drawerContent = {
            ModalDrawerSheet {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
                        Text(stringResource(R.string.filters_title), style = MaterialTheme.typography.titleLarge)
                        Picker(stringResource(R.string.sort_title), sort, sortOptions, onSort)
                        SwitchRow(stringResource(R.string.sort_reverse), descending, onChange = onReverse)
                        TextButton(onClick = onApplyOrder) { Text(stringResource(R.string.sort_apply)) }
                        HorizontalDivider()
                        Picker(stringResource(R.string.sort_category), group, categories, onCategory)
                        Picker(stringResource(R.string.filters_status), state,
                            listOf(null to all) + DownloadState.entries.map { it to stringResource(it.labelRes()) }, onState)
                        TextButton(onClick = { val day = LocalDate.now().toEpochDay(); onDays(day, day) }) { Text(stringResource(R.string.filters_today)) }
                        TextButton(onClick = { val day = LocalDate.now().toEpochDay(); onDays(day - 6, day) }) { Text(stringResource(R.string.filters_week)) }
                        TextButton(onClick = { pickDay(start) { onDays(it, end?.coerceAtLeast(it)) } }) {
                            Text(stringResource(R.string.filters_from) + " · " + (start?.let { LocalDate.ofEpochDay(it).toString() } ?: all))
                        }
                        TextButton(onClick = { pickDay(end) { onDays(start?.coerceAtMost(it), it) } }) {
                            Text(stringResource(R.string.filters_until) + " · " + (end?.let { LocalDate.ofEpochDay(it).toString() } ?: all))
                        }
                        TextButton(onClick = { onDays(null, null); onState(null); onCategory(null) }) { Text(stringResource(R.string.filters_reset)) }
                        HorizontalDivider()
                        TextButton(onClick = { onPurge(PurgeGroup.FINISHED) }) { Text(stringResource(R.string.clear_completed)) }
                        TextButton(onClick = { onPurge(PurgeGroup.FAILED) }) { Text(stringResource(R.string.clear_failed)) }
                        TextButton(onClick = { onPurge(PurgeGroup.ALL) }) { Text(stringResource(R.string.clear_all_downloads)) }
                    }
                }
            }
        }) {
            CompositionLocalProvider(LocalLayoutDirection provides direction) { content() }
        }
    }
}
