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
 * Team-B tools for one download: per-download proxy, folder and completion action (A-0246, B-0069, B-0653), APK
 * install (B-0587) and the source page (B-0098). D-116: queue order, force start, link refresh, edit and hashes
 * (A-0028, A-0094, A-0142, A-0143, A-0272, A-0518, A-0543, A-0544, B-0502) are Team A's dialogs only.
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

        UniqueTaskTools(item = item, extras = ex, onChanged = { refresh++ })
        com.powerfast.downloader.ideas.IdeaTaskTools(item, ex?.hashes?.get("sha256"), onChanged = { refresh++ })
        FilePartTools(item = item, onChanged = { refresh++ })

        if (!finished) {
            // D-116 (integration R1): move up/down/top/bottom (A-0543, A-0544), force start (A-0518) and link refresh /
            // replacement (A-0142, A-0143) are Team A's list and details dialogs only; their engine calls stay.
            // ---- this download's team-B options: per-download proxy (A-0246), folder (B-0069), completion (B-0653) ----
            // Name, connections, speed, network rule and headers (A-0028, A-0272) are edited in Team A's edit dialog (D-116).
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
            // D-116: hashes (A-0094, B-0502) are shown and computed in Team A's hash dialog.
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
    var proxy by rememberSaveable(item.id) { mutableStateOf(item.proxyName.orEmpty()) }
    var folder by rememberSaveable(item.id, extras?.folder) { mutableStateOf(extras?.folder.orEmpty()) }
    var onComplete by rememberSaveable(item.id, extras?.onComplete) { mutableStateOf(extras?.onComplete?.name.orEmpty()) }
    var proxyOpen by remember { mutableStateOf(false) }
    var completeOpen by remember { mutableStateOf(false) }

    val proxyDefault = stringResource(R.string.r1ab_proxy_default)
    val proxyDirect = stringResource(R.string.r1ab_proxy_direct)
    ClickRow(stringResource(R.string.r1ab_proxy_title), when (proxy) { "" -> proxyDefault; "direct" -> proxyDirect; else -> proxy }, stringResource(R.string.r1ab_proxy_note)) { proxyOpen = true }
    OutlinedTextField(
        value = folder, onValueChange = { folder = it }, label = { Text(stringResource(R.string.r1ab_folder_label)) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
    )
    val completeDefault = stringResource(R.string.r1ab_complete_default)
    ClickRow(stringResource(R.string.r1ab_on_complete), CompletionAction.entries.firstOrNull { it.name == onComplete }?.let { completionLabel(it) } ?: completeDefault) { completeOpen = true }

    Button(
        modifier = Modifier.padding(top = 8.dp),
        onClick = {
            onSave(
                TaskEdit(
                    proxyName = proxy.takeIf { it != item.proxyName.orEmpty() },
                    folder = folder.trim().takeIf { it != extras?.folder.orEmpty() },
                    onComplete = CompletionAction.entries.firstOrNull { it.name == onComplete }?.takeIf { it != extras?.onComplete },
                ),
            )
        },
    ) { Text(stringResource(R.string.action_save)) }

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
