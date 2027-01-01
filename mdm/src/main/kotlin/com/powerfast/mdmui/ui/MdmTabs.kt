package com.powerfast.mdmui.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.mdm.MdmQueue
import com.powerfast.mdmui.MdmEngineHost
import com.powerfast.mdmui.MdmExport
import com.powerfast.mdmui.MdmFormat
import com.powerfast.mdmui.MdmLinks
import com.powerfast.mdmui.MdmRow
import com.powerfast.mdmui.MdmRows
import com.powerfast.mdmui.R
import com.powerfast.mdmui.android.Mdm
import com.powerfast.model.DownloadState

@Composable
private fun stateLabel(s: DownloadState): String = stringResource(
    when (s) {
        DownloadState.RUNNING -> R.string.mdm_item_running
        DownloadState.PAUSED -> R.string.mdm_item_paused
        DownloadState.COMPLETED -> R.string.mdm_item_done
        DownloadState.FAILED -> R.string.mdm_item_failed
        else -> R.string.mdm_item_queued
    },
)

@Composable
private fun etaText(seconds: Long, digits: (String) -> String): String {
    val e = MdmFormat.eta(seconds)
    val a = digits(e.a.toString())
    val b = digits(e.b.toString())
    return when (e.unit) {
        MdmFormat.EtaUnit.SECONDS -> stringResource(R.string.mdm_eta_s, a)
        MdmFormat.EtaUnit.MINUTES -> stringResource(R.string.mdm_eta_m, a)
        MdmFormat.EtaUnit.HOURS -> stringResource(R.string.mdm_eta_h, a, b)
        MdmFormat.EtaUnit.DAYS -> stringResource(R.string.mdm_eta_d, a, b)
    }
}

@Composable
private fun queueName(q: MdmQueue): String = q.name.ifBlank { stringResource(R.string.mdm_queue_main) }

private val NO_EXPORTS = kotlinx.coroutines.flow.MutableStateFlow<Map<Long, MdmExport>>(emptyMap())
private val NO_FAILURES = kotlinx.coroutines.flow.MutableStateFlow<Set<Long>>(emptySet())

/** What a confirmed delete applies to. */
private data class DeleteAsk(val ids: List<Long>, val name: String?)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DownloadsTab(vm: MdmViewModel, host: MdmEngineHost, digits: (String) -> String, modifier: Modifier) {
    // Collected only while the screen is started: the host polls once a second for as long as this runs.
    val snapshot by host.snapshot.collectAsStateWithLifecycle()
    val rows = remember(snapshot) { MdmRows.rows(snapshot) }
    val exports by (Mdm.exports?.exported ?: NO_EXPORTS).collectAsStateWithLifecycle()
    val exportFailed by (Mdm.exports?.failed ?: NO_FAILURES).collectAsStateWithLifecycle()
    var deleteAsk by remember { mutableStateOf<DeleteAsk?>(null) }
    val present = remember(rows) { rows.map { it.id }.toSet() }
    val selected = vm.selected.filter { it in present }

    LazyColumn(modifier.padding(horizontal = 16.dp)) {
        item(key = "head") {
            Column(Modifier.fillMaxWidth()) {
                val s = snapshot
                if (s == null) {
                    Text(stringResource(R.string.mdm_loading), modifier = Modifier.padding(vertical = 12.dp))
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 12.dp)) {
                        Text(
                            stringResource(R.string.mdm_total_speed, isolate(stringResource(R.string.mdm_speed, digits(MdmFormat.bytes(s.bytesPerSecond))))),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.testTag("mdm_total_speed"),
                        )
                        s.freeBytes?.let { Text(stringResource(R.string.mdm_free_space, isolate(digits(MdmFormat.bytes(it)))), style = MaterialTheme.typography.bodyMedium) }
                    }
                    if (s.queues.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            s.queues.forEach { q ->
                                val label = isolate(queueName(q))
                                FilterChip(
                                    selected = q.running,
                                    enabled = !vm.busy,
                                    onClick = { vm.engine { if (q.running) it.stopQueue(q.name.ifBlank { null }) else it.startQueue(q.name.ifBlank { null }) } },
                                    label = { Text(stringResource(if (q.running) R.string.mdm_queue_stop else R.string.mdm_queue_start, label)) },
                                )
                            }
                        }
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { vm.addOpen = !vm.addOpen }, modifier = Modifier.testTag("mdm_add_open")) { Text(stringResource(R.string.mdm_add)) }
                    OutlinedButton(onClick = { vm.engine { it.clearFinished() } }, enabled = !vm.busy && MdmRows.hasFinished(snapshot)) {
                        Text(stringResource(R.string.mdm_clear_finished))
                    }
                }
                if (vm.addOpen) AddForm(vm, snapshot?.categories.orEmpty(), snapshot?.queues.orEmpty())
                if (selected.isNotEmpty()) {
                    Text(stringResource(R.string.mdm_selected, digits(selected.size.toString())), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { vm.engine { it.pause(selected) } }, enabled = !vm.busy) { Text(stringResource(R.string.mdm_pause)) }
                        TextButton(onClick = { vm.engine { it.start(selected) } }, enabled = !vm.busy) { Text(stringResource(R.string.mdm_resume)) }
                        TextButton(onClick = { vm.selected = emptySet(); vm.takeOff(selected, files = false) }, enabled = !vm.busy) { Text(stringResource(R.string.mdm_remove)) }
                        TextButton(onClick = { deleteAsk = DeleteAsk(selected, null) }, enabled = !vm.busy) { Text(stringResource(R.string.mdm_delete)) }
                        TextButton(onClick = { vm.selected = emptySet() }) { Text(stringResource(R.string.mdm_sel_clear)) }
                    }
                }
                HorizontalDivider(Modifier.padding(top = 8.dp))
                if (snapshot != null && rows.isEmpty()) Text(stringResource(R.string.mdm_empty), modifier = Modifier.padding(vertical = 16.dp).testTag("mdm_empty"))
            }
        }
        items(rows, key = { it.id }) { row ->
            DownloadRow(row, exports, exportFailed, vm, digits, checked = row.id in vm.selected, onDelete = { deleteAsk = DeleteAsk(listOf(row.id), row.name) })
            HorizontalDivider()
        }
        item(key = "foot") { Column(Modifier.padding(bottom = 24.dp)) {} }
    }

    deleteAsk?.let { ask ->
        AlertDialog(
            onDismissRequest = { deleteAsk = null },
            title = { Text(stringResource(R.string.mdm_delete_title), modifier = Modifier.semantics { heading() }) },
            text = {
                Text(
                    if (ask.name != null) stringResource(R.string.mdm_delete_body, isolate(ask.name))
                    else stringResource(R.string.mdm_delete_many_body, digits(ask.ids.size.toString())),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    deleteAsk = null
                    vm.selected = vm.selected - ask.ids.toSet()
                    vm.takeOff(ask.ids, files = true)
                }) { Text(stringResource(R.string.mdm_delete_confirm)) }
            },
            dismissButton = { TextButton(onClick = { deleteAsk = null }) { Text(stringResource(R.string.mdm_cancel)) } },
        )
    }
}

@Composable
private fun DownloadRow(row: MdmRow, exports: Map<Long, MdmExport>, exportFailed: Set<Long>, vm: MdmViewModel, digits: (String) -> String, checked: Boolean, onDelete: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val selectLabel = stringResource(R.string.mdm_select, isolate(row.name))
            Checkbox(checked = checked, onCheckedChange = { vm.toggle(row.id) }, modifier = Modifier.semantics { contentDescription = selectLabel })
            Column(Modifier.weight(1f)) {
                Text(isolate(row.name), style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val parts = buildList {
                    add(stateLabel(row.state))
                    add(isolate(digits(MdmFormat.progress(row))))
                    row.percent?.let { add(isolate(digits("$it%"))) }
                    if (row.bytesPerSecond > 0) add(isolate(stringResource(R.string.mdm_speed, digits(MdmFormat.bytes(row.bytesPerSecond)))))
                    row.etaSeconds?.let { add(etaText(it, digits)) }
                }
                Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        val fraction = row.fraction
        when {
            row.state == DownloadState.COMPLETED -> Unit
            fraction != null -> LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            row.state == DownloadState.RUNNING -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
        }
        row.error?.let {
            Text(isolate(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp).testTag("mdm_row_error"))
        }
        val export = exports[row.id]?.takeIf { row.state == DownloadState.COMPLETED && it.addresses.isNotEmpty() }
        if (export != null) {
            Text(stringResource(R.string.mdm_saved_public), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else if (row.id in exportFailed && row.state == DownloadState.COMPLETED) {
            Text(stringResource(R.string.mdm_saved_failed), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        Row {
            val one = listOf(row.id)
            val context = androidx.compose.ui.platform.LocalContext.current
            if (export != null) IconButton(onClick = { Mdm.opener?.invoke(context, export.addresses.first()) }) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = stringResource(R.string.mdm_open))
            }
            if (row.canPause) IconButton(onClick = { vm.engine { it.pause(one) } }, enabled = !vm.busy) { Icon(Icons.Filled.Pause, contentDescription = stringResource(R.string.mdm_pause)) }
            if (row.canStart) IconButton(onClick = { vm.engine { it.start(one) } }, enabled = !vm.busy) { Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.mdm_resume)) }
            if (row.canRedownload) IconButton(onClick = { vm.engine { it.redownload(row.id) } }, enabled = !vm.busy) { Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.mdm_redownload)) }
            IconButton(onClick = { vm.selected = vm.selected - row.id; vm.takeOff(one, files = false) }, enabled = !vm.busy) {
                Icon(Icons.Filled.RemoveCircleOutline, contentDescription = stringResource(R.string.mdm_remove))
            }
            IconButton(onClick = onDelete, enabled = !vm.busy) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.mdm_delete)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddForm(vm: MdmViewModel, categories: List<String>, queues: List<MdmQueue>) {
    val ltr = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr)
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val urlBad = vm.url.isNotBlank() && vm.urlKind == null
        OutlinedTextField(
            value = vm.url,
            onValueChange = { vm.url = it },
            label = { Text(stringResource(R.string.mdm_add_url)) },
            isError = urlBad,
            supportingText = if (urlBad) ({ Text(stringResource(R.string.mdm_add_url_bad)) }) else null,
            singleLine = true,
            textStyle = ltr,
            modifier = Modifier.fillMaxWidth().testTag("mdm_add_url"),
        )
        OutlinedTextField(
            value = vm.name,
            onValueChange = { vm.name = it },
            label = { Text(stringResource(R.string.mdm_add_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        val sumBad = vm.checksumParsed == MdmLinks.Checksum.Invalid
        OutlinedTextField(
            value = vm.checksum,
            onValueChange = { vm.checksum = it },
            label = { Text(stringResource(R.string.mdm_add_checksum)) },
            isError = sumBad,
            supportingText = if (sumBad) ({ Text(stringResource(R.string.mdm_add_checksum_bad)) }) else null,
            singleLine = true,
            textStyle = ltr,
            modifier = Modifier.fillMaxWidth(),
        )
        if (categories.isNotEmpty()) {
            Text(stringResource(R.string.mdm_add_category), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = vm.category == null, onClick = { vm.category = null }, label = { Text(stringResource(R.string.mdm_choice_default)) })
                categories.forEach { c -> FilterChip(selected = vm.category == c, onClick = { vm.category = c }, label = { Text(isolate(c)) }) }
            }
        }
        val named = queues.filter { it.name.isNotBlank() }
        if (named.isNotEmpty()) {
            Text(stringResource(R.string.mdm_add_queue), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = vm.queue == null, onClick = { vm.queue = null }, label = { Text(stringResource(R.string.mdm_choice_default)) })
                named.forEach { q -> FilterChip(selected = vm.queue == q.name, onClick = { vm.queue = q.name }, label = { Text(isolate(q.name)) }) }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(value = vm.addPaused, role = Role.Checkbox, onValueChange = { vm.addPaused = it }),
        ) {
            Checkbox(checked = vm.addPaused, onCheckedChange = null)
            Text(stringResource(R.string.mdm_add_paused), modifier = Modifier.padding(start = 8.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.add() }, enabled = vm.canAdd, modifier = Modifier.testTag("mdm_add_confirm")) { Text(stringResource(R.string.mdm_add_confirm)) }
            TextButton(onClick = { vm.addOpen = false }) { Text(stringResource(R.string.mdm_cancel)) }
        }
    }
}

@Composable
internal fun VideoTab(vm: MdmViewModel, digits: (String) -> String, modifier: Modifier) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.mdm_video_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp))
        OutlinedTextField(
            value = vm.pageUrl,
            onValueChange = { vm.pageUrl = it },
            label = { Text(stringResource(R.string.mdm_video_url)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
            modifier = Modifier.fillMaxWidth().testTag("mdm_video_url"),
        )
        val working = vm.video == VideoUi.Checking || vm.video == VideoUi.Looking
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { vm.lookUpVideo() }, enabled = vm.canLookUp) { Text(stringResource(R.string.mdm_video_look)) }
            if (working) {
                TextButton(onClick = { vm.cancelVideo() }) { Text(stringResource(R.string.mdm_cancel)) }
                CircularProgressIndicator(Modifier.padding(start = 8.dp).heightIn(max = 24.dp))
            }
        }
        val error = MaterialTheme.colorScheme.error
        when (val v = vm.video) {
            VideoUi.Idle -> Unit
            VideoUi.Checking -> Text(stringResource(R.string.mdm_video_checking))
            VideoUi.Looking -> Text(stringResource(R.string.mdm_video_looking))
            VideoUi.NoHelper -> Text(stringResource(R.string.mdm_video_no_helper), color = error, modifier = Modifier.testTag("mdm_video_no_helper"))
            VideoUi.NoChoices -> Text(stringResource(R.string.mdm_video_no_choices), color = error)
            VideoUi.Playlist -> Text(stringResource(R.string.mdm_video_playlist), color = error)
            VideoUi.Busy -> Text(stringResource(R.string.mdm_video_busy), color = error)
            VideoUi.TimedOut -> Text(stringResource(R.string.mdm_video_timeout), color = error)
            VideoUi.ProxySet -> Text(stringResource(R.string.mdm_video_proxy), color = error, modifier = Modifier.testTag("mdm_video_proxy"))
            VideoUi.Unchecked -> Text(stringResource(R.string.mdm_n_unchecked), color = error, modifier = Modifier.testTag("mdm_video_unchecked"))
            is VideoUi.Protected -> Text(v.message ?: stringResource(R.string.mdm_protected_default), color = error, modifier = Modifier.testTag("mdm_video_protected"))
            is VideoUi.Failed -> Text(
                v.message?.let { stringResource(R.string.mdm_video_failed, isolate(it)) } ?: stringResource(R.string.mdm_video_failed_plain),
                color = error,
            )
            is VideoUi.Ready -> VideoChoices(vm, v, digits)
        }
    }
}

@Composable
private fun VideoChoices(vm: MdmViewModel, ready: VideoUi.Ready, digits: (String) -> String) {
    val video = ready.video
    video.title?.takeIf { it.isNotBlank() }?.let { Text(isolate(it), style = MaterialTheme.typography.titleMedium) }
    SectionHeading(stringResource(R.string.mdm_video_quality))
    video.choices.forEachIndexed { i, c ->
        RadioRow(selected = vm.choice == i, onClick = { vm.choice = i }) {
            val extra = buildList {
                if (c.audioOnly) add(stringResource(R.string.mdm_video_audio_only))
                c.sizeBytes?.let { size ->
                    val text = isolate(digits(MdmFormat.bytes(size)))
                    add(if (c.approximate) stringResource(R.string.mdm_video_size_approx, text) else text)
                }
            }
            Text(isolate(c.label) + if (extra.isEmpty()) "" else " · " + extra.joinToString(" · "))
        }
    }
    if (video.subtitles.isNotEmpty()) {
        var open by rememberSaveable { mutableStateOf(false) }
        SectionHeading(stringResource(R.string.mdm_video_subtitle))
        RadioRow(selected = vm.subtitle == null, onClick = { vm.subtitle = null }) { Text(stringResource(R.string.mdm_none)) }
        // A page can list a hundred languages: the first few, then the rest on request.
        val shown = if (open) video.subtitles else video.subtitles.take(6)
        shown.forEach { s ->
            RadioRow(selected = vm.subtitle == s.code, onClick = { vm.subtitle = s.code }) {
                Text(isolate(s.label.ifBlank { s.code }) + if (s.automatic) " · " + stringResource(R.string.mdm_video_sub_auto) else "")
            }
        }
        if (!open && video.subtitles.size > shown.size) TextButton(onClick = { open = true }) { Text(stringResource(R.string.mdm_video_sub_more, digits((video.subtitles.size - shown.size).toString()))) }
    }
    Button(onClick = { vm.pickVideo() }, enabled = !vm.busy, modifier = Modifier.padding(top = 8.dp)) { Text(stringResource(R.string.mdm_video_download)) }
}

@Composable
private fun RadioRow(selected: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.padding(start = 8.dp)) { content() }
    }
}
