package com.powerfast.downloader.ui.inc3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.AddViewModel
import com.powerfast.downloader.ui.add.ChecksumAlgo
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.labelRes
import com.powerfast.downloader.ui.list.DownloadsViewModel
import com.powerfast.model.DownloadItem
import com.powerfast.model.EditRequest
import com.powerfast.model.NetworkRule
import kotlinx.coroutines.launch

/** Dialogs opened from the row menu, the details screen and the main menu. Not saved across process death. */
sealed interface ListDialog {
    data class Edit(val id: Long) : ListDialog
    data class RefreshLink(val id: Long) : ListDialog
    data class AddMirror(val id: Long) : ListDialog
    data class Hash(val id: Long) : ListDialog
    data class OpenOrAgain(val id: Long) : ListDialog
    data class StopOrForce(val id: Long) : ListDialog
    data class ChangeAll(val ids: List<Long>) : ListDialog
    data object ClearFinished : ListDialog
    data object DeleteAll : ListDialog
}

/** Hosts whichever [dialog] is open. [onOpen] opens a finished file; [onDeleteAll] gets every id in the list. */
@Composable
fun ListDialogHost(
    dialog: ListDialog?,
    items: List<DownloadItem>,
    vm: DownloadsViewModel,
    onOpen: (DownloadItem) -> Unit,
    onDeleteAll: (List<Long>) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    fun item(id: Long) = items.firstOrNull { it.id == id }
    when (dialog) {
        null -> Unit
        is ListDialog.Edit -> item(dialog.id)?.let { EditDownloadDialog(it, vm, onDismiss) } ?: LaunchedEffect(dialog) { onDismiss() }
        is ListDialog.RefreshLink -> item(dialog.id)?.let { LinkDialog(it, vm, mirror = false, onDismiss = onDismiss) } ?: LaunchedEffect(dialog) { onDismiss() }
        is ListDialog.AddMirror -> item(dialog.id)?.let { LinkDialog(it, vm, mirror = true, onDismiss = onDismiss) } ?: LaunchedEffect(dialog) { onDismiss() }
        is ListDialog.Hash -> item(dialog.id)?.let { HashDialog(it, vm, onDismiss) } ?: LaunchedEffect(dialog) { onDismiss() }
        is ListDialog.OpenOrAgain -> item(dialog.id)?.let { i ->
            ChoiceAlert(
                title = stringResource(R.string.r1a_open_or_again_title),
                body = stringResource(R.string.r1a_open_or_again_body, Fmt.isolate(i.fileName)),
                firstLabel = stringResource(R.string.action_open), onFirst = { onOpen(i) },
                secondLabel = stringResource(R.string.r1a_menu_redownload), onSecond = { vm.redownload(i.id) },
                onDismiss = onDismiss,
            )
        } ?: LaunchedEffect(dialog) { onDismiss() }
        is ListDialog.StopOrForce -> item(dialog.id)?.let { i ->
            ChoiceAlert(
                title = stringResource(R.string.r1a_stop_or_force_title),
                body = stringResource(R.string.r1a_stop_or_force_body, Fmt.isolate(i.fileName)),
                firstLabel = stringResource(R.string.r1a_menu_force_start), onFirst = { vm.forceStart(i.id) },
                secondLabel = stringResource(R.string.action_pause), onSecond = { vm.pause(i.id) },
                onDismiss = onDismiss,
            )
        } ?: LaunchedEffect(dialog) { onDismiss() }
        is ListDialog.ChangeAll -> ChangeAllDialog(dialog.ids, vm, onDismiss)
        ListDialog.ClearFinished -> ChoiceAlert(
            title = stringResource(R.string.r1a_clear_finished_title),
            body = stringResource(R.string.r1a_clear_finished_body),
            firstLabel = stringResource(R.string.r1a_clear_finished_confirm),
            onFirst = { vm.clearFinished { n -> Platform.toast(context, context.getString(R.string.r1a_clear_finished_done, Fmt.num(n))) } },
            onDismiss = onDismiss,
        )
        ListDialog.DeleteAll -> ChoiceAlert(
            title = stringResource(R.string.r1a_delete_all_title),
            body = stringResource(R.string.r1a_delete_all_body, Fmt.num(items.size)),
            firstLabel = stringResource(R.string.r1a_delete_all_confirm),
            onFirst = { onDeleteAll(items.map { it.id }) },
            onDismiss = onDismiss,
        )
    }
}

/** A question with one or two answers and Cancel (C-0123, C-0124, C-0054, C-0060). */
@Composable
private fun ChoiceAlert(
    title: String,
    body: String,
    firstLabel: String,
    onFirst: () -> Unit,
    onDismiss: () -> Unit,
    secondLabel: String? = null,
    onSecond: () -> Unit = {},
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = { TextButton(onClick = { onDismiss(); onFirst() }) { Text(firstLabel) } },
        dismissButton = {
            Row {
                if (secondLabel != null) TextButton(onClick = { onDismiss(); onSecond() }) { Text(secondLabel) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

@Composable
private fun LtrInput(value: String, onChange: (String) -> Unit, label: String, lines: Int = 1, number: Boolean = false, error: String? = null) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = lines == 1,
        minLines = lines,
        maxLines = if (lines == 1) 1 else 6,
        isError = error != null,
        supportingText = if (error != null) ({ Text(error) }) else null,
        textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
        keyboardOptions = if (number) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions(keyboardType = KeyboardType.Uri),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** EditDownload.dc.html (C-0088): name, connections, speed limit, network rule, checksum, request headers. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditDownloadDialog(item: DownloadItem, vm: DownloadsViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf(item.fileName) }
    var connections by rememberSaveable { mutableStateOf(item.connections.toString()) }
    var speedKb by rememberSaveable { mutableStateOf(item.speedLimitBytesPerSecond?.let { (it / 1024).toString() } ?: "") }
    var rule by rememberSaveable { mutableStateOf(item.networkRule) }
    var checksum by rememberSaveable { mutableStateOf(item.checksum ?: "") }
    var headers by rememberSaveable { mutableStateOf(ListLogic.headerLines(item.headers)) }
    var busy by remember { mutableStateOf(false) }
    val parsed = remember(headers) { ListLogic.parseHeaderLines(headers) }
    val connectionsValue = connections.trim().toIntOrNull()
    val connectionsOk = connectionsValue != null && connectionsValue in 1..16
    val speedOk = speedKb.isBlank() || (speedKb.trim().toLongOrNull()?.let { it >= 0 } == true)
    val checksumOk = checksum.isBlank() || checksumLooksValid(checksum)
    val valid = name.isNotBlank() && connectionsOk && speedOk && checksumOk && parsed.second.isEmpty()

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(stringResource(R.string.r1a_edit_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.add_name_label)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                LtrInput(
                    connections, { connections = it }, stringResource(R.string.r1a_edit_connections), number = true,
                    error = if (connectionsOk) null else stringResource(R.string.r1a_edit_connections_invalid),
                )
                LtrInput(
                    speedKb, { speedKb = it }, stringResource(R.string.r1a_edit_speed), number = true,
                    error = if (speedOk) null else stringResource(R.string.add_speed_limit_hint),
                )
                Text(stringResource(R.string.add_network_rule), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NetworkRule.entries.forEach { r ->
                        FilterChip(selected = rule == r, onClick = { rule = r }, label = { Text(stringResource(r.labelRes())) })
                    }
                }
                LtrInput(
                    checksum, { checksum = it }, stringResource(R.string.r1a_edit_checksum),
                    error = if (checksumOk) null else stringResource(R.string.add_checksum_invalid),
                )
                LtrInput(
                    headers, { headers = it }, stringResource(R.string.r1a_edit_headers), lines = 3,
                    error = if (parsed.second.isEmpty()) null else stringResource(R.string.r1a_edit_headers_invalid, Fmt.isolate(parsed.second.first())),
                )
                Text(stringResource(R.string.r1a_edit_headers_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid && !busy,
                onClick = {
                    busy = true
                    val change = EditRequest(
                        fileName = name.trim().takeIf { it != item.fileName },
                        connections = connectionsValue?.takeIf { it != item.connections },
                        speedLimitBytesPerSecond = (speedKb.trim().toLongOrNull() ?: 0L).times(1024).takeIf { it != (item.speedLimitBytesPerSecond ?: 0L) },
                        networkRule = rule.takeIf { it != item.networkRule },
                        checksum = checksum.trim().lowercase().takeIf { it != (item.checksum ?: "") },
                        headers = parsed.first.takeIf { it != item.headers },
                    )
                    vm.edit(item.id, change) { error ->
                        busy = false
                        if (error == null) onDismiss() else Platform.toast(context, context.getString(R.string.r1a_action_failed, error))
                    }
                },
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** "<algo>:<hex>" with a known algorithm and the right length. */
internal fun checksumLooksValid(text: String): Boolean {
    val t = text.trim().lowercase()
    val colon = t.indexOf(':')
    if (colon <= 0) return false
    val algo = ChecksumAlgo.entries.firstOrNull { it.prefix == t.substring(0, colon) } ?: return false
    val hex = t.substring(colon + 1)
    return hex.length == algo.hexLength && hex.all { it in '0'..'9' || it in 'a'..'f' }
}

/**
 * ExpiredLink.dc.html: a new link for the same file (A-0142, A-0143), or one more mirror. The service checks
 * that the new link serves the same file; a different file is refused and nothing changes.
 */
@Composable
fun LinkDialog(item: DownloadItem, vm: DownloadsViewModel, mirror: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var url by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val valid = AddViewModel.isHttpUrl(url) && url.trim() != item.url
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(stringResource(if (mirror) R.string.r1a_menu_add_mirror else R.string.r1a_menu_refresh_link)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(if (mirror) R.string.r1a_mirror_body else R.string.r1a_refresh_body), style = MaterialTheme.typography.bodyMedium)
                LtrInput(url, { url = it; error = null }, stringResource(R.string.add_url_label), lines = 2)
                TextButton(onClick = { Platform.clipboardUrl(context)?.let { url = it; error = null } }) { Text(stringResource(R.string.add_paste)) }
                if (mirror && item.mirrors.isNotEmpty()) {
                    Text(stringResource(R.string.r1a_mirror_list), style = MaterialTheme.typography.labelLarge)
                    item.mirrors.forEach { m ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                m, maxLines = 2, modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                            )
                            IconButton(onClick = { vm.removeMirror(item.id, m) }) {
                                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.r1a_mirror_remove))
                            }
                        }
                    }
                }
                if (busy) Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.padding(end = 12.dp))
                    Text(stringResource(R.string.r1a_refresh_checking))
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid && !busy,
                onClick = {
                    busy = true
                    val done: (String?) -> Unit = { e ->
                        busy = false
                        if (e == null) {
                            Platform.toast(context, context.getString(if (mirror) R.string.r1a_mirror_added else R.string.r1a_refresh_done))
                            onDismiss()
                        } else {
                            error = context.getString(R.string.r1a_action_failed, e)
                        }
                    }
                    if (mirror) vm.addMirror(item.id, url.trim(), done) else vm.refreshLink(item.id, url.trim(), done)
                },
            ) { Text(stringResource(if (mirror) R.string.r1a_mirror_confirm else R.string.r1a_refresh_confirm)) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** ChecksumVerify.dc.html: hash of a finished file on demand, with a compare against the clipboard (B-0502, C-0096). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HashDialog(item: DownloadItem, vm: DownloadsViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var algorithm by rememberSaveable { mutableStateOf("SHA-256") }
    var result by remember { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf<String?>(null) }
    var compare by remember { mutableStateOf<Boolean?>(null) }
    var compared by remember { mutableStateOf(false) }
    LaunchedEffect(algorithm) {
        result = null; failed = null; compare = null; compared = false
        val target = runCatching { vm.openTarget(item.id) }.getOrNull()
        if (target == null) {
            failed = context.getString(R.string.open_unavailable)
        } else {
            runCatching { ListPlatform.hash(context, target, algorithm) }
                .onSuccess { result = it }
                .onFailure { failed = it.message ?: it.javaClass.simpleName }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.r1a_menu_hash)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("MD5", "SHA-1", "SHA-256").forEach { a ->
                        FilterChip(selected = algorithm == a, onClick = { algorithm = a }, label = { Text(a) })
                    }
                }
                val hex = result
                when {
                    failed != null -> Text(stringResource(R.string.r1a_action_failed, failed ?: ""), color = MaterialTheme.colorScheme.error)
                    hex == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.padding(end = 12.dp))
                        Text(stringResource(R.string.r1a_hash_working))
                    }
                    else -> {
                        Text(
                            hex,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, textDirection = TextDirection.Ltr),
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { Platform.copyText(context, algorithm, hex) }) { Text(stringResource(R.string.r1a_hash_copy)) }
                            TextButton(onClick = {
                                scope.launch {
                                    compare = ListLogic.hashMatches(hex, ListPlatform.clipboardText(context))
                                    compared = true
                                }
                            }) { Text(stringResource(R.string.r1a_hash_compare)) }
                        }
                        if (compared) {
                            val (text, color) = when (compare) {
                                true -> stringResource(R.string.r1a_hash_match) to MaterialTheme.colorScheme.primary
                                false -> stringResource(R.string.r1a_hash_mismatch) to MaterialTheme.colorScheme.error
                                null -> stringResource(R.string.r1a_hash_no_clip) to MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Text(text, color = color, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
}

/** C-0058 "Change all": one change applied to every selected unfinished download. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChangeAllDialog(ids: List<Long>, vm: DownloadsViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var connections by rememberSaveable { mutableStateOf("") }
    var speedKb by rememberSaveable { mutableStateOf("") }
    var rule by rememberSaveable { mutableStateOf<NetworkRule?>(null) }
    var busy by remember { mutableStateOf(false) }
    val connectionsValue = connections.trim().toIntOrNull()
    val connectionsOk = connections.isBlank() || (connectionsValue != null && connectionsValue in 1..16)
    val speedOk = speedKb.isBlank() || (speedKb.trim().toLongOrNull()?.let { it >= 0 } == true)
    val anything = connections.isNotBlank() || speedKb.isNotBlank() || rule != null
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(stringResource(R.string.r1a_change_all_title, Fmt.num(ids.size))) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.r1a_change_all_body), style = MaterialTheme.typography.bodyMedium)
                LtrInput(
                    connections, { connections = it }, stringResource(R.string.r1a_edit_connections), number = true,
                    error = if (connectionsOk) null else stringResource(R.string.r1a_edit_connections_invalid),
                )
                LtrInput(
                    speedKb, { speedKb = it }, stringResource(R.string.r1a_edit_speed), number = true,
                    error = if (speedOk) null else stringResource(R.string.add_speed_limit_hint),
                )
                Text(stringResource(R.string.add_network_rule), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NetworkRule.entries.forEach { r ->
                        FilterChip(selected = rule == r, onClick = { rule = if (rule == r) null else r }, label = { Text(stringResource(r.labelRes())) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = anything && connectionsOk && speedOk && !busy,
                onClick = {
                    busy = true
                    val change = EditRequest(
                        connections = connectionsValue,
                        speedLimitBytesPerSecond = speedKb.trim().toLongOrNull()?.times(1024),
                        networkRule = rule,
                    )
                    vm.editMany(ids, change) { error ->
                        busy = false
                        if (error != null) Platform.toast(context, context.getString(R.string.r1a_action_failed, error))
                        onDismiss()
                    }
                },
            ) { Text(stringResource(R.string.r1a_change_all_confirm)) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(R.string.action_cancel)) } },
    )
}
