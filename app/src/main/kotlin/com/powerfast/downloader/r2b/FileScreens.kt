package com.powerfast.downloader.r2b

import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.model.DownloadState
import com.powerfast.parity.backup.BackupCrypto
import com.powerfast.parity.backup.BackupSchedule
import com.powerfast.parity.backup.BackupSections
import com.powerfast.parity.naming.NameTemplate
import com.powerfast.parity.storage.FileBrowser
import com.powerfast.parity.storage.HiddenFolder
import com.powerfast.parity.storage.StorageInfo
import com.powerfast.parity.storage.TempFiles
import com.powerfast.parity.tools.ChecksumTool
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private fun displayName(context: Context, uri: Uri): String =
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
    }.getOrNull() ?: uri.lastPathSegment ?: "file"

/** B-0503 / FDM-0155: hashes of several picked files, compared with a pasted hash or a checksum list. */
@Composable
internal fun ChecksumScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var files by remember { mutableStateOf(listOf<Uri>()) }
    var expected by rememberSaveable { mutableStateOf("") }
    var results by remember { mutableStateOf(listOf<ChecksumTool.Result>()) }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris -> files = uris; results = emptyList() }
    R2bScreen(title = stringResource(R.string.r2b_checksum_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            OutlinedButton(onClick = { picker.launch(arrayOf("*/*")) }, modifier = Modifier.padding(top = 12.dp)) { Text(stringResource(R.string.r2b_checksum_pick)) }
            Text(stringResource(R.string.r2b_checksum_files, files.size))
            OutlinedTextField(value = expected, onValueChange = { expected = it }, label = { Text(stringResource(R.string.r2b_checksum_expected)) }, minLines = 2,
                textStyle = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            R2bNote(stringResource(R.string.r2b_checksum_expected_note))
            if (busy) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text(progress) }
            Button(
                enabled = files.isNotEmpty() && !busy,
                onClick = {
                    busy = true; results = emptyList()
                    scope.launch {
                        val sums = ChecksumTool.parseSumFile(expected)
                        val single = if (sums.isEmpty()) expected.trim().ifEmpty { null } else null
                        val out = ArrayList<ChecksumTool.Result>()
                        withContext(Dispatchers.IO) {
                            for (u in files) {
                                val name = displayName(context, u)
                                progress = name
                                runCatching { context.contentResolver.openInputStream(u)?.use { ChecksumTool.check(name, it, sums[name] ?: single) } }.getOrNull()?.let { out += it }
                            }
                        }
                        results = out; busy = false
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            ) { Text(stringResource(R.string.r2b_checksum_run)) }
            for (r in results) {
                HorizontalDivider()
                Text(r.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                val verdict = when (r.verdict) {
                    ChecksumTool.Verdict.MATCH -> stringResource(R.string.r2b_checksum_match, r.matchedAlgo?.name ?: "")
                    ChecksumTool.Verdict.MISMATCH -> stringResource(R.string.r2b_checksum_mismatch, r.matchedAlgo?.name ?: "")
                    ChecksumTool.Verdict.UNKNOWN_FORMAT -> stringResource(R.string.r2b_checksum_unknown)
                    ChecksumTool.Verdict.NO_EXPECTED -> stringResource(R.string.r2b_checksum_none)
                }
                Text(verdict + " · " + Fmt.bytes(r.bytes), color = if (r.verdict == ChecksumTool.Verdict.MISMATCH) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                for ((algo, hex) in r.hashes) {
                    Text(algo.name, style = MaterialTheme.typography.labelSmall)
                    LtrText(hex, small = true, modifier = Modifier.clickable { Platform.copyText(context, algo.name, hex) })
                }
            }
            if (results.isNotEmpty()) TextButton(onClick = { Platform.shareText(context, ChecksumTool.report(results)) }) { Text(stringResource(R.string.r2b_checksum_share)) }
        }
    }
}

private fun fileRoots(context: Context): List<Pair<Int, File>> = listOfNotNull(
    R.string.r2b_files_root_downloads to File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "PowerFast"),
    context.getExternalFilesDir(null)?.let { R.string.r2b_files_root_app to it },
)

private fun openFile(context: Context, file: File) {
    MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), null) { _, uri ->
        val target = uri ?: runCatching { androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".powerfast.downloads", file) }.getOrNull()
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            if (target == null) Platform.toast(context, context.getString(R.string.open_failed))
            else Platform.openFile(context, target.toString(), context.contentResolver.getType(target))
        }
    }
}

/** C-0310 built-in file manager over the app's own folders; FLD-0013 hidden files; C-0311 hidden folder; FDM-0047 delete failures. */
@Composable
internal fun FilesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = R2b.store
    val roots = remember { fileRoots(context) }
    var root by remember { mutableStateOf(roots.first().second) }
    var dir by remember { mutableStateOf(roots.first().second) }
    var showHidden by remember { mutableStateOf(store.showHiddenFiles) }
    var sort by rememberSaveable { mutableStateOf(FileBrowser.Sort.NAME) }
    var query by rememberSaveable { mutableStateOf("") }
    var version by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var renaming by remember { mutableStateOf<File?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val entries = remember(dir, showHidden, sort, query, version) { FileBrowser.list(dir, showHidden, sort, sort == FileBrowser.Sort.NAME || sort == FileBrowser.Sort.TYPE, query) }
    val up: () -> Unit = { if (dir.absolutePath == root.absolutePath) onBack() else { dir = dir.parentFile?.takeIf { FileBrowser.isInside(root, it) } ?: root; selected = emptySet() } }
    androidx.activity.compose.BackHandler(onBack = up)
    R2bScreen(title = stringResource(R.string.r2b_files_title), onBack = up) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((label, f) in roots) FilterChip(selected = root.absolutePath == f.absolutePath, onClick = { root = f; dir = f; selected = emptySet() }, label = { Text(stringResource(label)) })
                for (s in FileBrowser.Sort.entries) FilterChip(selected = sort == s, onClick = { sort = s }, label = { Text(stringResource(when (s) {
                    FileBrowser.Sort.NAME -> R.string.r2b_sort_name; FileBrowser.Sort.SIZE -> R.string.r2b_sort_size; FileBrowser.Sort.DATE -> R.string.r2b_sort_date; FileBrowser.Sort.TYPE -> R.string.r2b_sort_type })) })
            }
            LtrText(dir.absolutePath.removePrefix(root.parentFile?.absolutePath ?: ""), small = true, maxLines = 1)
            OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text(stringResource(R.string.action_search)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            SwitchRow(label = stringResource(R.string.r2b_files_show_hidden), checked = showHidden) { showHidden = it; store.showHiddenFiles = it }
            SwitchRow(label = stringResource(R.string.r2b_files_hide_folder), checked = remember(dir, version) { HiddenFolder.isHidden(dir) }, supporting = stringResource(R.string.r2b_files_hide_folder_note)) {
                HiddenFolder.setHidden(dir, it); version++
            }
            if (!dir.isDirectory) R2bNote(stringResource(R.string.r2b_files_missing))
            else if (entries.isEmpty()) R2bNote(stringResource(R.string.r2b_files_empty))
            LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                items(entries, key = { e -> e.file.absolutePath }) { it ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                        Checkbox(checked = it.file.absolutePath in selected, onCheckedChange = { on -> selected = if (on) selected + it.file.absolutePath else selected - it.file.absolutePath })
                        Column(Modifier.weight(1f).clickable { if (it.isDirectory) { dir = it.file; selected = emptySet() } else openFile(context, it.file) }.padding(vertical = 8.dp)) {
                            Text((if (it.isDirectory) "📁 " else "") + it.name, maxLines = 1)
                            Text(
                                if (it.isDirectory) stringResource(R.string.r2b_files_children, it.childCount ?: 0) else Fmt.bytes(it.sizeBytes) + " · " + Fmt.dateTime(it.modifiedMillis, java.util.Locale.getDefault()),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            if (selected.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                Button(onClick = { confirmDelete = true }) { Text(stringResource(R.string.r2b_files_delete, selected.size)) }
                if (selected.size == 1) OutlinedButton(onClick = { renaming = File(selected.first()) }) { Text(stringResource(R.string.r2b_files_rename)) }
            }
        }
    }
    renaming?.let { f ->
        TextInputDialog(title = stringResource(R.string.r2b_files_rename), initial = f.name, label = stringResource(R.string.add_name_label),
            onConfirm = { n -> if (FileBrowser.rename(root, f, n) == null) Platform.toast(context, context.getString(R.string.r2b_files_rename_failed)); selected = emptySet(); version++ },
            onDismiss = { renaming = null }, validate = { if (FileBrowser.validName(it.trim())) null else context.getString(R.string.r2b_files_bad_name) })
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text(stringResource(R.string.r2b_files_delete, selected.size)) },
        text = { Text(stringResource(R.string.delete_talkback_note)) },
        confirmButton = { TextButton(onClick = {
            val res = FileBrowser.delete(root, selected.map { File(it) })
            confirmDelete = false; selected = emptySet(); version++
            if (res.failed.isNotEmpty()) Platform.toast(context, context.getString(R.string.r2b_files_delete_failed, res.failed.size))
        }) { Text(stringResource(R.string.action_delete)) } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) } },
    )
}

private fun volumes(context: Context): List<StorageInfo.Volume> {
    val out = ArrayList<StorageInfo.Volume>()
    fun add(id: String, dir: File?, removable: Boolean) {
        dir ?: return
        runCatching { val s = StatFs(dir.path); out += StorageInfo.Volume(id, id, s.totalBytes, s.availableBytes, removable, dir.canWrite()) }
    }
    add("internal", context.filesDir, false)
    context.getExternalFilesDirs(null).forEachIndexed { i, d -> if (d != null && i > 0) add("external-$i", d, runCatching { Environment.isExternalStorageRemovable(d) }.getOrDefault(true)) }
    return out
}

/** C-0277 storage info, C-0293 / C-0294 temporary files, FDM-0234 removable volumes. */
@Composable
internal fun StorageScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var version by remember { mutableStateOf(0) }
    val vols = remember(version) { volumes(context) }
    var temp by remember { mutableStateOf<TempFiles.Summary?>(null) }
    var unfinished by remember { mutableStateOf(-1) }
    var breakdown by remember { mutableStateOf(listOf<Pair<String, Long>>()) }
    var threshold by remember { mutableStateOf(200L shl 20) }
    LaunchedEffect(version) {
        val list = runCatching { AppGraph.api.downloads.first() }.getOrDefault(emptyList())
        unfinished = list.count { it.state != DownloadState.COMPLETED && it.state != DownloadState.CANCELLED }
        threshold = runCatching { AppGraph.api.settings.first().lowSpaceThresholdBytes }.getOrDefault(threshold)
        withContext(Dispatchers.IO) {
            val dirs = listOfNotNull(context.getExternalFilesDir("partial"), File(context.filesDir, "partial")).filter { it.isDirectory }
            // Part files are named by an internal id, so "in use" cannot be told per file: they count as in use while anything is unfinished.
            val names = if (unfinished == 0) emptySet() else dirs.flatMap { it.list()?.toList() ?: emptyList() }.toSet()
            temp = TempFiles.scan(dirs, setOf(".part"), names)
            breakdown = StorageInfo.breakdown(File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "PowerFast"), typeOf = { n -> NameTemplate.typeOf(n.substringAfterLast('.', ""), null) })
        }
    }
    R2bScreen(title = stringResource(R.string.r2b_storage_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            for (v in vols) {
                SectionTitle(stringResource(if (v.removable) R.string.r2b_storage_removable else if (v.id == "internal") R.string.r2b_storage_internal else R.string.r2b_storage_shared))
                LinearProgressIndicator(progress = { v.usedFraction }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                Text(stringResource(R.string.r2b_storage_free, Fmt.bytes(v.freeBytes), Fmt.bytes(v.totalBytes)))
                when (StorageInfo.level(v, threshold)) {
                    StorageInfo.Level.CRITICAL -> Text(stringResource(R.string.r2b_storage_critical), color = MaterialTheme.colorScheme.error)
                    StorageInfo.Level.LOW -> Text(stringResource(R.string.r2b_storage_low), color = MaterialTheme.colorScheme.error)
                    StorageInfo.Level.OK -> {}
                }
                if (!v.writable) R2bNote(stringResource(R.string.r2b_storage_readonly))
            }
            HorizontalDivider(Modifier.padding(top = 12.dp))
            SectionTitle(stringResource(R.string.r2b_storage_downloads))
            if (breakdown.isEmpty()) R2bNote(stringResource(R.string.r2b_files_empty))
            for ((type, bytes) in breakdown) R2bKeyValue(type, Fmt.bytes(bytes))
            HorizontalDivider(Modifier.padding(top = 12.dp))
            SectionTitle(stringResource(R.string.r2b_storage_temp))
            val t = temp
            if (t != null) {
                Text(stringResource(R.string.r2b_storage_temp_total, t.items.size, Fmt.bytes(t.totalBytes)))
                if (unfinished > 0) R2bNote(stringResource(R.string.r2b_storage_temp_in_use, unfinished))
                Button(enabled = t.clearableBytes > 0, onClick = {
                    val freed = TempFiles.clear(t); version++
                    Platform.toast(context, context.getString(R.string.r2b_storage_temp_cleared, Fmt.bytes(freed)))
                }, modifier = Modifier.padding(top = 8.dp)) { Text(stringResource(R.string.r2b_storage_temp_clear, Fmt.bytes(t.clearableBytes))) }
            }
            TextButton(onClick = { Platform.openStorageSettings(context) }) { Text(stringResource(R.string.err_action_storage)) }
        }
    }
}

private fun readLimited(context: Context, uri: Uri, max: Int = 32 * 1024 * 1024): ByteArray? = runCatching {
    context.contentResolver.openInputStream(uri)?.use { input ->
        val out = java.io.ByteArrayOutputStream(); val buf = ByteArray(64 * 1024)
        while (out.size() <= max) { val n = input.read(buf); if (n < 0) break; out.write(buf, 0, n) }
        if (out.size() > max) null else out.toByteArray()
    }
}.getOrNull()

@Composable
private fun sectionLabel(id: String): String = stringResource(when (id) {
        BackupSections.DOWNLOADS -> R.string.r2b_backup_s_downloads; BackupSections.CATEGORIES -> R.string.r2b_backup_s_categories; BackupSections.NAMING -> R.string.r2b_backup_s_naming
    BackupSections.CAPTURE -> R.string.r2b_backup_s_capture; BackupSections.SCHEDULE -> R.string.r2b_backup_s_schedule; else -> R.string.r2b_backup_s_saved })

/** C-0346 selective export, C-0348 password protection, C-0349 selective restore, C-0352 backup to the clipboard. */
@Composable
internal fun BackupScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = R2b.store
    val ids = listOf(BackupSections.DOWNLOADS, BackupSections.CATEGORIES, BackupSections.NAMING, BackupSections.CAPTURE, BackupSections.SCHEDULE, BackupSections.SAVED_LINKS)
    var chosen by remember { mutableStateOf(ids.toSet()) }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<ByteArray?>(null) }
    var restored by remember { mutableStateOf<BackupSections.Unpacked?>(null) }
    var restoreChosen by remember { mutableStateOf(setOf<String>()) }
    val passwordOk = password.isEmpty() || password.length >= BackupCrypto.MIN_PASSWORD

    suspend fun build(): ByteArray = withContext(Dispatchers.Default) {
        val sections = LinkedHashMap<String, String>()
        for (id in ids) if (id in chosen) {
            val text = if (id == BackupSections.DOWNLOADS) runCatching { AppGraph.api.exportJson() }.getOrNull() else store.exportSection(id)
            if (text != null) sections[id] = text
        }
        val packed = BackupSections.pack(sections, System.currentTimeMillis())
        if (password.isEmpty()) packed else BackupCrypto.encrypt(packed, password.toCharArray())
    }

    fun open(data: ByteArray) {
        try {
            val plain = if (BackupCrypto.isEncrypted(data)) {
                if (password.isEmpty()) { message = context.getString(R.string.r2b_backup_need_password); return }
                BackupCrypto.decrypt(data, password.toCharArray())
            } else data
            val u = BackupSections.unpack(plain)
            restored = u; restoreChosen = u.sections.keys; message = null
        } catch (e: Exception) { message = context.getString(R.string.r2b_backup_bad) }
    }

    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val data = pending; pending = null
        if (uri != null && data != null) {
            val ok = runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(data) } != null }.getOrDefault(false)
            if (ok) store.lastBackupMillis = System.currentTimeMillis()
            message = context.getString(if (ok) R.string.r2b_backup_saved else R.string.r2b_backup_failed)
        }
    }
    val opener = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) { val data = readLimited(context, uri); if (data == null) message = context.getString(R.string.r2b_backup_bad) else open(data) }
    }

    R2bScreen(title = stringResource(R.string.r2b_backup_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            SectionTitle(stringResource(R.string.r2b_backup_what))
            for (id in ids) Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .toggleable(value = id in chosen, role = Role.Checkbox, onValueChange = { on -> chosen = if (on) chosen + id else chosen - id })) {
                Checkbox(checked = id in chosen, onCheckedChange = null); Text(sectionLabel(id), modifier = Modifier.padding(start = 8.dp))
            }
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text(stringResource(R.string.r2b_backup_password)) }, singleLine = true, isError = !passwordOk,
                visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            R2bNote(stringResource(R.string.r2b_backup_password_note, BackupCrypto.MIN_PASSWORD))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = chosen.isNotEmpty() && passwordOk, onClick = {
                    scope.launch { pending = build(); saver.launch(BackupSchedule().fileName(System.currentTimeMillis(), password.isNotEmpty())) }
                }) { Text(stringResource(R.string.r2b_backup_export)) }
                OutlinedButton(enabled = chosen.isNotEmpty() && passwordOk, onClick = {
                    scope.launch { Platform.copyText(context, "backup", BackupCrypto.armor(build())); message = context.getString(R.string.r2b_backup_copied) }
                }) { Text(stringResource(R.string.r2b_backup_clipboard)) }
            }
            R2bNote(stringResource(R.string.r2b_backup_no_secrets))
            HorizontalDivider(Modifier.padding(top = 12.dp))
            SectionTitle(stringResource(R.string.r2b_backup_restore))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { opener.launch(arrayOf("*/*")) }) { Text(stringResource(R.string.r2b_backup_open)) }
                OutlinedButton(onClick = {
                    val cm = context.getSystemService(android.content.ClipboardManager::class.java)
                    val text = runCatching { cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString() }.getOrNull()
                    val data = text?.let { BackupCrypto.dearmor(it) }
                    if (data == null) message = context.getString(R.string.r2b_backup_bad) else open(data)
                }) { Text(stringResource(R.string.r2b_backup_from_clipboard)) }
            }
            message?.let { Text(it, modifier = Modifier.padding(top = 8.dp)) }
            val u = restored
            if (u != null) {
                Text(stringResource(R.string.r2b_backup_made, Fmt.dateTime(u.createdAtMillis, java.util.Locale.getDefault())), modifier = Modifier.padding(top = 8.dp))
                for (id in u.sections.keys) Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(value = id in restoreChosen, role = Role.Checkbox, onValueChange = { on -> restoreChosen = if (on) restoreChosen + id else restoreChosen - id })) {
                    Checkbox(checked = id in restoreChosen, onCheckedChange = null); Text(if (id in ids) sectionLabel(id) else id, modifier = Modifier.padding(start = 8.dp))
                }
                Button(enabled = restoreChosen.isNotEmpty(), onClick = {
                    scope.launch {
                        var note = ""
                        for ((id, text) in BackupSections.select(u, restoreChosen)) {
                            if (id == BackupSections.DOWNLOADS) runCatching { AppGraph.api.importLinks(text) }.onSuccess { note = context.getString(R.string.more_import_done, it.added, it.duplicatesSkipped, it.rejectedLines) }
                            else runCatching { store.importSection(id, text) }
                        }
                        runCatching { ScheduleAlarm.arm(context.applicationContext, store) }
                        restored = null; message = context.getString(R.string.r2b_backup_restored) + " " + note
                    }
                }, modifier = Modifier.padding(top = 8.dp)) { Text(stringResource(R.string.r2b_backup_restore_now)) }
            }
        }
    }
}
