package com.powerfast.downloader.r1ab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.core.r1ab.HeaderLines
import com.powerfast.core.r1ab.LinkLines
import com.powerfast.core.r1ab.Numerals
import com.powerfast.core.r1ab.SafeOpen
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.ChoiceDialog
import com.powerfast.downloader.ui.common.FileNameText
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.model.CompletionAction
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.LinkMismatchException
import com.powerfast.model.NetworkRule
import com.powerfast.model.Settings
import com.powerfast.model.TaskEdit
import com.powerfast.model.TaskExtras
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Tools for one download: queue order and force start (A-0543, A-0544, A-0518), link refresh (A-0142, A-0143),
 * its own options (A-0028, A-0246, A-0272, B-0653), hash on demand (B-0502) and APK install (B-0587).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskToolsScreen(id: Long, onBack: () -> Unit) {
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val main = AppGraph.api
    val items: List<DownloadItem>? by main.downloads.collectAsStateWithLifecycle(initialValue = null)
    val settings by main.settings.collectAsStateWithLifecycle(initialValue = Settings())
    val o by api.options.collectAsStateWithLifecycle()
    val item: DownloadItem? = items?.firstOrNull { it.id == id }
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableIntStateOf(0) }
    var extras by remember { mutableStateOf<TaskExtras?>(null) }
    LaunchedEffect(id, refresh, item?.state) { extras = runCatching { api.extras(id) }.getOrNull() }
    var message by remember { mutableStateOf<String?>(null) }
    val failed = stringResource(R.string.r1ab_action_failed)
    val done = stringResource(R.string.r1ab_action_done)
    fun act(block: suspend () -> Unit) {
        scope.launch {
            message = runCatching { block() }.fold({ done }, { e -> "$failed: ${e.message ?: e.javaClass.simpleName}" })
            refresh++
        }
    }

    R1abScaffold(title = stringResource(R.string.r1ab_tools_title), onBack = onBack) {
        if (item == null) {
            if (items != null) Text(stringResource(R.string.details_not_found), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 24.dp))
            return@R1abScaffold
        }
        val ex = extras
        val finished = item.state == DownloadState.COMPLETED
        FileNameText(item.fileName, style = MaterialTheme.typography.titleMedium, singleLine = false)
        Text(item.destinationLabel, style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr), color = MaterialTheme.colorScheme.onSurfaceVariant)
        message?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp).semantics { liveRegion = LiveRegionMode.Polite }) }

        if (!finished) {
            // ---- queue ----
            SectionTitle(stringResource(R.string.r1ab_tools_queue))
            Note(stringResource(R.string.r1ab_tools_queue_position, Numerals.localize((item.queuePosition + 1).toString(), o.numerals == "arabic")))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(onClick = { act { api.moveToTop(id) } }) { Text(stringResource(R.string.r1ab_move_top)) }
                OutlinedButton(onClick = { act { api.moveBy(id, -1) } }) { Text(stringResource(R.string.r1ab_move_up)) }
                OutlinedButton(onClick = { act { api.moveBy(id, 1) } }) { Text(stringResource(R.string.r1ab_move_down)) }
                OutlinedButton(onClick = { act { api.moveToBottom(id) } }) { Text(stringResource(R.string.r1ab_move_bottom)) }
            }
            Button(onClick = { act { api.forceStart(id) } }, enabled = ex?.forced != true, modifier = Modifier.padding(top = 4.dp)) {
                Text(stringResource(if (ex?.forced == true) R.string.r1ab_forced else R.string.r1ab_force))
            }
            Note(stringResource(R.string.r1ab_force_note))

            // ---- link ----
            SectionTitle(stringResource(R.string.r1ab_tools_link))
            var replaceOpen by remember { mutableStateOf(false) }
            val mismatch = stringResource(R.string.r1ab_link_mismatch)
            fun replace(url: String) {
                scope.launch {
                    message = try {
                        main.refreshLink(id, url)
                        done
                    } catch (e: LinkMismatchException) {
                        mismatch
                    } catch (e: Exception) {
                        "$failed: ${e.message ?: e.javaClass.simpleName}"
                    }
                }
            }
            Note(stringResource(R.string.r1ab_link_note))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(onClick = { replaceOpen = true }) { Text(stringResource(R.string.r1ab_link_replace)) }
                // A-0142: get a fresh link on the page it came from, copy it there, then "Use the copied link".
                OutlinedButton(onClick = { R1ab.openInBrowser(context, ex?.pageUrl ?: item.url.substringBefore('?').substringBeforeLast('/') + "/") }) {
                    Text(stringResource(R.string.r1ab_link_browser))
                }
                OutlinedButton(onClick = {
                    val clip = Platform.clipboardUrl(context)
                    if (clip == null || clip == item.url) message = context.getString(R.string.r1ab_link_no_clip) else replace(clip)
                }) { Text(stringResource(R.string.r1ab_link_use_copied)) }
            }
            if (replaceOpen) {
                TextInputDialog(
                    title = stringResource(R.string.r1ab_link_replace),
                    initial = "",
                    label = stringResource(R.string.add_url_label),
                    ltr = true,
                    note = stringResource(R.string.r1ab_link_note),
                    validate = { v -> if (LinkLines.validHttp(v.trim())) null else "" },
                    onConfirm = { v -> replace(v) },
                    onDismiss = { replaceOpen = false },
                )
            }

            // ---- this download's options (A-0028) ----
            SectionTitle(stringResource(R.string.r1ab_tools_options))
            EditOptions(item = item, extras = ex, settings = settings, onSave = { edit -> act { api.edit(id, edit) } })
        } else {
            // ---- finished file ----
            SectionTitle(stringResource(R.string.r1ab_tools_file))
            if (SafeOpen.isApk(item.fileName, item.mimeType)) {
                val uriFailed = stringResource(R.string.open_unavailable)
                Note(stringResource(R.string.r1ab_install_note))
                Button(onClick = {
                    scope.launch {
                        val target = runCatching { main.openTarget(id) }.getOrNull()
                        when {
                            target == null -> message = uriFailed
                            !R1ab.canInstallPackages(context) -> {
                                message = context.getString(R.string.r1ab_install_permission)
                                R1ab.openInstallPermission(context)
                            }
                            !R1ab.installApk(context, target) -> message = uriFailed
                        }
                    }
                }) { Text(stringResource(R.string.r1ab_install)) }
            }
            HashSection(id = id, extras = ex, onDone = { refresh++ })
        }

        // B-0098
        val page = ex?.pageUrl ?: ex?.headers?.entries?.firstOrNull { it.key.equals("Referer", ignoreCase = true) }?.value
        if (page != null && LinkLines.validHttp(page)) {
            SectionTitle(stringResource(R.string.r1ab_page_url))
            Text(page, style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr), maxLines = 2)
            OutlinedButton(onClick = { R1ab.openInBrowser(context, page) }) { Text(stringResource(R.string.r1ab_open_page)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditOptions(item: DownloadItem, extras: TaskExtras?, settings: Settings, onSave: (TaskEdit) -> Unit) {
    var name by rememberSaveable(item.id) { mutableStateOf(item.fileName) }
    var connections by rememberSaveable(item.id) { mutableStateOf(item.connections.toString()) }
    var limitKb by rememberSaveable(item.id, extras?.speedLimitBytesPerSecond) { mutableStateOf(extras?.speedLimitBytesPerSecond?.let { (it / 1024).toString() }.orEmpty()) }
    var rule by rememberSaveable(item.id) { mutableStateOf(item.networkRule.name) }
    var proxy by rememberSaveable(item.id) { mutableStateOf(item.proxyName.orEmpty()) }
    val shownHeaders = extras?.headers.orEmpty()
    var headersText by rememberSaveable(item.id, shownHeaders.keys.toString()) { mutableStateOf(HeaderLines.format(shownHeaders)) }
    var folder by rememberSaveable(item.id, extras?.folder) { mutableStateOf(extras?.folder.orEmpty()) }
    var onComplete by rememberSaveable(item.id, extras?.onComplete) { mutableStateOf(extras?.onComplete?.name.orEmpty()) }
    var proxyOpen by remember { mutableStateOf(false) }
    var completeOpen by remember { mutableStateOf(false) }
    val parsed = remember(headersText) { HeaderLines.parse(headersText) }

    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.add_name_label)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(
        value = connections, onValueChange = { connections = it }, label = { Text(stringResource(R.string.settings_connections)) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = limitKb, onValueChange = { limitKb = it }, label = { Text(stringResource(R.string.r1ab_edit_limit)) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(),
    )
    Text(stringResource(R.string.add_network_rule), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NetworkRule.entries.forEach { r ->
            FilterChip(selected = rule == r.name, onClick = { rule = r.name }, label = { Text(stringResource(networkRuleLabel(r))) })
        }
    }
    val proxyDefault = stringResource(R.string.r1ab_proxy_default)
    val proxyDirect = stringResource(R.string.r1ab_proxy_direct)
    ClickRow(stringResource(R.string.r1ab_proxy_title), when (proxy) { "" -> proxyDefault; "direct" -> proxyDirect; else -> proxy }, stringResource(R.string.r1ab_proxy_note)) { proxyOpen = true }
    OutlinedTextField(
        value = headersText,
        onValueChange = { headersText = it },
        label = { Text(stringResource(R.string.r1ab_headers)) },
        supportingText = {
            Text(if (parsed.rejected.isEmpty()) stringResource(R.string.r1ab_headers_edit_note) else stringResource(R.string.r1ab_headers_bad, parsed.rejected.first().take(40)))
        },
        isError = parsed.rejected.isNotEmpty(),
        textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
        minLines = 2,
        maxLines = 6,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = folder, onValueChange = { folder = it }, label = { Text(stringResource(R.string.r1ab_folder_label)) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
    )
    val completeDefault = stringResource(R.string.r1ab_complete_default)
    ClickRow(stringResource(R.string.r1ab_on_complete), CompletionAction.entries.firstOrNull { it.name == onComplete }?.let { completionLabel(it) } ?: completeDefault) { completeOpen = true }

    val conn = Numerals.toLatin(connections.trim()).toIntOrNull()
    val limit = if (limitKb.isBlank()) 0L else Numerals.toLatin(limitKb.trim()).toLongOrNull()
    // Hidden values ("•••") stand for stored secrets: the headers are sent back only when the user changed them.
    val headersChanged = headersText != HeaderLines.format(shownHeaders)
    val headersUsable = parsed.rejected.isEmpty() && (!headersChanged || parsed.headers.values.none { it == "•••" })
    Button(
        enabled = name.isNotBlank() && conn != null && conn in 1..16 && limit != null && headersUsable,
        modifier = Modifier.padding(top = 8.dp),
        onClick = {
            onSave(
                TaskEdit(
                    fileName = name.trim().takeIf { it != item.fileName },
                    connections = conn?.takeIf { it != item.connections },
                    speedLimitBytesPerSecond = limit?.times(1024)?.takeIf { it != (extras?.speedLimitBytesPerSecond ?: 0L) },
                    networkRule = NetworkRule.entries.firstOrNull { it.name == rule }?.takeIf { it != item.networkRule },
                    proxyName = proxy.takeIf { it != item.proxyName.orEmpty() },
                    headers = if (headersChanged) parsed.headers else null,
                    folder = folder.trim().takeIf { it != extras?.folder.orEmpty() },
                    onComplete = CompletionAction.entries.firstOrNull { it.name == onComplete }?.takeIf { it != extras?.onComplete },
                ),
            )
        },
    ) { Text(stringResource(R.string.action_save)) }
    if (!headersUsable && parsed.rejected.isEmpty()) Note(stringResource(R.string.r1ab_headers_hidden))

    if (proxyOpen) {
        ChoiceDialog(
            title = stringResource(R.string.r1ab_proxy_title),
            options = listOf("" to proxyDefault, "direct" to proxyDirect) + settings.proxies.map { it.name to it.name },
            selected = proxy,
            onSelect = { proxy = it },
            onDismiss = { proxyOpen = false },
        )
    }
    if (completeOpen) {
        ChoiceDialog(
            title = stringResource(R.string.r1ab_on_complete),
            options = listOf("" to completeDefault) + CompletionAction.entries.map { it.name to completionLabel(it) },
            selected = onComplete,
            onSelect = { onComplete = it },
            onDismiss = { completeOpen = false },
        )
    }
}

private fun networkRuleLabel(r: NetworkRule): Int = when (r) {
    NetworkRule.ANY -> R.string.r1ab_rule_any
    NetworkRule.WIFI_ONLY -> R.string.r1ab_rule_wifi
    NetworkRule.UNMETERED_ONLY -> R.string.r1ab_rule_unmetered
}

/** B-0502: hash on demand with progress and cancel; A-0094: hashes already computed at completion are listed. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HashSection(id: Long, extras: TaskExtras?, onDone: () -> Unit) {
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val scope = rememberCoroutineScope()
    var algo by rememberSaveable { mutableStateOf("sha256") }
    var job by remember { mutableStateOf<Job?>(null) }
    var progress by remember { mutableStateOf<Float?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val labels = listOf("md5" to "MD5", "sha1" to "SHA-1", "sha256" to "SHA-256")
    val failed = stringResource(R.string.r1ab_action_failed)

    SectionTitle(stringResource(R.string.r1ab_hash_title))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.forEach { (key, label) -> FilterChip(selected = algo == key, onClick = { algo = key }, label = { Text(label) }) }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            enabled = job == null,
            onClick = {
                error = null
                progress = 0f
                job = scope.launch {
                    try {
                        api.hash(id, algo) { doneBytes, total -> progress = if (total > 0) (doneBytes.toFloat() / total).coerceIn(0f, 1f) else null }
                        onDone()
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        error = "$failed: ${e.message ?: e.javaClass.simpleName}"
                    } finally {
                        job = null
                        progress = null
                    }
                }
            },
        ) { Text(stringResource(R.string.r1ab_hash_calculate)) }
        OutlinedButton(enabled = job != null, onClick = { job?.cancel() }) { Text(stringResource(R.string.action_cancel)) }
    }
    if (job != null) {
        val p = progress
        if (p != null) LinearProgressIndicator(progress = { p }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
        else LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
    }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    extras?.hashes.orEmpty().forEach { (key, hex) ->
        val label = labels.firstOrNull { it.first == key }?.second ?: key
        // Hashes are never shown with localized digits: they must compare character by character.
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
        Text(hex, style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr))
        OutlinedButton(onClick = { Platform.copyText(context, label, hex) }) { Text(stringResource(R.string.r1ab_hash_copy, label)) }
    }
}
