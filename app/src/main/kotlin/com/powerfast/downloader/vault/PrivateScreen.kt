package com.powerfast.downloader.vault

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.downloader.R
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.ui.common.FileNameText
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.States
import com.powerfast.downloader.ui.common.currentLocale
import com.powerfast.downloader.ui.common.fileTypeIcon
import com.powerfast.downloader.ui.common.stateLabel
import com.powerfast.downloader.ui.streams.StreamTransferRow
import com.powerfast.downloads.vault.PrivateFile
import com.powerfast.downloads.vault.PrivateFolder
import com.powerfast.downloads.vault.VaultLock
import com.powerfast.model.DownloadItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

/** The private folder: locked until the password (or the fingerprint) opens it, and again when the app is left. */
@Composable
fun PrivateFolderScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val folder = remember { PrivateFolder.get(context) }
    val unlocked by folder.unlocked.collectAsStateWithLifecycle()
    // No screenshots, and no picture of it in the list of recent apps.
    DisposableEffect(Unit) {
        val window = context.activity()?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }
    if (unlocked) OpenFolder(folder, onBack) else LockedFolder(folder, onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Bar(onBack: () -> Unit, actions: @Composable () -> Unit = {}) = TopAppBar(
    title = { Text(stringResource(R.string.private_title), Modifier.semantics { heading() }) },
    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) } },
    actions = { actions() },
)

@Composable
private fun LockedFolder(folder: PrivateFolder, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hasPassword by remember { mutableStateOf(folder.hasPassword) }
    var create by remember { mutableStateOf(false) }
    var forgot by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var wait by remember { mutableLongStateOf(folder.waitSeconds()) }
    LaunchedEffect(wait > 0) {
        while (wait > 0) {
            delay(1_000)
            wait = folder.waitSeconds()
        }
    }
    val finger = hasPassword && folder.fingerprint && remember { Fingerprint.available(context) }
    val askFinger = { Fingerprint.ask(context) { scope.launch { folder.unlockWithFingerprint() } } }
    DisposableEffect(finger) {
        val cancel = if (finger) askFinger() else null
        onDispose { cancel?.cancel() }
    }

    Scaffold(topBar = { Bar(onBack) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
            if (!hasPassword) {
                Text(stringResource(R.string.private_intro), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.private_warning), style = MaterialTheme.typography.bodyMedium)
                Button(onClick = { create = true }) { Text(stringResource(R.string.private_create)) }
            } else {
                val error = when {
                    wait > 0 -> stringResource(R.string.private_wait, Fmt.num(wait))
                    wrong -> stringResource(R.string.private_wrong)
                    else -> null
                }
                PasswordField(password, R.string.private_password, { password = it; wrong = false }, error)
                Button(
                    enabled = password.isNotEmpty() && !busy && wait == 0L,
                    onClick = {
                        busy = true
                        scope.launch {
                            val r = folder.unlock(password)
                            busy = false
                            wrong = r != VaultLock.Result.Ok
                            if (r is VaultLock.Result.Wait) wait = r.seconds
                            password = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.private_unlock)) }
                if (finger) OutlinedButton(onClick = { askFinger() }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.private_fingerprint)) }
                TextButton(onClick = { forgot = true }) { Text(stringResource(R.string.private_forgot)) }
            }
        }
    }
    if (create) NewPasswordDialog(onDone = { create = false; hasPassword = true }, onDismiss = { create = false })
    if (forgot) {
        Confirm(R.string.private_forgot, stringResource(R.string.private_forgot_note), R.string.private_erase, { forgot = false }) {
            hasPassword = false
            PrivateActions.eraseEverything(context)
        }
    }
}

@Composable
private fun Confirm(title: Int, text: String, yes: Int, onDismiss: () -> Unit, onYes: () -> Unit) = AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(title), Modifier.semantics { heading() }) },
    text = { Text(text) },
    confirmButton = { TextButton(onClick = { onDismiss(); onYes() }) { Text(stringResource(yes), color = MaterialTheme.colorScheme.error) } },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
)

@Composable
private fun OpenFolder(folder: PrivateFolder, onBack: () -> Unit) {
    val context = LocalContext.current
    val files by folder.items.collectAsStateWithLifecycle()
    val running by remember { AppGraph.api.privateDownloads }.collectAsStateWithLifecycle(emptyList())
    val streams by AppGraph.streams.privateEntries.collectAsStateWithLifecycle()
    var viewing by remember { mutableStateOf<PrivateFile?>(null) }
    var deleting by remember { mutableStateOf<PrivateFile?>(null) }
    var menu by remember { mutableStateOf(false) }
    var change by remember { mutableStateOf(false) }
    var finger by remember { mutableStateOf(folder.fingerprint) }
    val fingerAvailable = remember { Fingerprint.available(context) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) PrivateActions.addFiles(context, uris)
    }

    viewing?.let { f ->
        BackHandler { viewing = null }
        PrivateViewer(f, folder.fileOf(f), onClose = { viewing = null }, onElsewhere = { viewing = null; PrivateActions.openElsewhere(context, f) })
        return
    }
    Scaffold(
        topBar = {
            Bar(onBack) {
                IconButton(onClick = { folder.lock() }) { Icon(Icons.Filled.Lock, contentDescription = stringResource(R.string.private_lock_now)) }
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.private_options)) }
                    DropdownMenu(menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.private_change)) }, onClick = { menu = false; change = true })
                        if (fingerAvailable) {
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(stringResource(if (finger) R.string.private_fingerprint_off else R.string.private_fingerprint_on))
                                        if (!finger) Text(stringResource(R.string.private_fingerprint_note), style = MaterialTheme.typography.bodySmall)
                                    }
                                },
                                onClick = { menu = false; finger = !finger; folder.fingerprint = finger },
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    try {
                        picker.launch(arrayOf("*/*"))
                        folder.expectReturn()
                    } catch (e: ActivityNotFoundException) {
                        Platform.toast(context, context.getString(R.string.no_app_to_open))
                    }
                },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.private_add)) },
            )
        },
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
            if (PrivateActions.busy > 0) item("busy") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            items(running, key = { "d${it.id}" }) { RunningRow(it) }
            items(streams, key = { "s${it.job.id}" }) { StreamTransferRow(it) }
            items(files, key = { it.id }) { f ->
                FileRow(
                    f,
                    onOpen = { if (PrivateViewer.shows(f)) viewing = f else PrivateActions.openElsewhere(context, f) },
                    onMoveOut = { PrivateActions.moveOut(context, f) },
                    onDelete = { deleting = f },
                )
            }
            if (files.isEmpty() && running.isEmpty() && streams.isEmpty()) {
                item("empty") { Text(stringResource(R.string.private_empty), Modifier.padding(24.dp), style = MaterialTheme.typography.bodyLarge) }
            }
            item("note") {
                Text(
                    stringResource(R.string.private_uninstall_note), Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    deleting?.let { f ->
        Confirm(R.string.action_delete, stringResource(R.string.private_delete_note, Fmt.isolate(f.name)), R.string.action_delete, { deleting = null }) { PrivateActions.delete(context, f) }
    }
    if (change) NewPasswordDialog(onDone = { change = false }, onDismiss = { change = false }, change = true)
}

@Composable
private fun FileRow(f: PrivateFile, onOpen: () -> Unit, onMoveOut: () -> Unit, onDelete: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(fileTypeIcon(f.mime, f.name), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            FileNameText(f.name)
            Text(
                "${Fmt.isolate(Fmt.bytes(f.size))} · ${Fmt.dateTime(f.addedAtMillis, currentLocale())}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box {
            IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.private_options)) }
            DropdownMenu(menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(stringResource(R.string.action_open)) }, onClick = { menu = false; onOpen() })
                DropdownMenuItem(text = { Text(stringResource(R.string.private_move_out)) }, onClick = { menu = false; onMoveOut() })
                DropdownMenuItem(text = { Text(stringResource(R.string.action_delete)) }, onClick = { menu = false; onDelete() })
            }
        }
    }
}

@Composable
private fun RunningRow(d: DownloadItem) {
    val scope = rememberCoroutineScope()
    fun run(block: suspend () -> Unit) { scope.launch { runCatching { block() } } }
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FileNameText(d.fileName)
            val part = Fmt.fraction(d)
            if (part != null) LinearProgressIndicator(progress = { part }, modifier = Modifier.fillMaxWidth())
            Text(stateLabel(d), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        when {
            States.canPause(d.state) -> IconButton(onClick = { run { AppGraph.api.pause(d.id) } }) { Icon(Icons.Filled.Pause, contentDescription = stringResource(R.string.action_pause)) }
            States.canResume(d.state) -> IconButton(onClick = { run { AppGraph.api.resume(d.id) } }) { Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.action_resume)) }
            States.canRetry(d.state) -> IconButton(onClick = { run { AppGraph.api.retry(d.id) } }) { Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.action_retry)) }
        }
        IconButton(onClick = { run { AppGraph.api.delete(d.id, deleteFile = true) } }) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_cancel)) }
    }
}
