package com.powerfast.downloader.r1ac

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.storage.StorageManager
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.SdCard
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.downloads.r1ac.FolderRef
import com.powerfast.downloads.r1ac.Folders
import com.powerfast.downloads.r1ac.R1acFileOps
import com.powerfast.downloads.r1ac.R1acStore
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import kotlinx.coroutines.launch

object FolderUi {
    /** A folder picked with the system picker: keeps the grant across restarts and builds a readable label. */
    fun fromTree(context: Context, uri: Uri): FolderRef {
        runCatching {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        val id = runCatching { DocumentsContract.getTreeDocumentId(uri) }.getOrNull().orEmpty()
        val volume = id.substringBefore(':', "")
        val path = id.substringAfter(':', id)
        val root = when {
            volume.equals("primary", ignoreCase = true) -> context.getString(R.string.r1ac_folder_internal)
            volume.isNotEmpty() -> context.getString(R.string.r1ac_folder_sd)
            else -> context.getString(R.string.r1ac_folder_picked)
        }
        return FolderRef(FolderRef.KIND_TREE, uri.toString(), if (path.isEmpty()) root else "$root/$path")
    }

    /** Start folder of the picker on the SD card (Android 10+); null when there is no removable volume. */
    fun sdCardInitialUri(context: Context): Uri? {
        if (Build.VERSION.SDK_INT < 29) return null
        return runCatching {
            val sm = context.getSystemService(StorageManager::class.java)
            val volume = sm.storageVolumes.firstOrNull { it.isRemovable && it.state == android.os.Environment.MEDIA_MOUNTED } ?: return null
            volume.createOpenDocumentTreeIntent().getParcelableExtra<Uri>(DocumentsContract.EXTRA_INITIAL_URI)
        }.getOrNull()
    }

    fun hasSdCard(context: Context): Boolean = runCatching {
        context.getSystemService(StorageManager::class.java).storageVolumes.any { it.isRemovable && it.state == android.os.Environment.MEDIA_MOUNTED }
    }.getOrDefault(false)
}

/**
 * FolderPicker.dc.html (FR-242, FR-244): the current folder, internal storage (a folder under public Download),
 * the SD card, the system folder picker, "New folder", recent and favourite folders, and "Save as default".
 */
@Composable
fun FolderPickerDialog(initial: FolderRef?, showSaveAsDefault: Boolean, onPick: (folder: FolderRef, saveAsDefault: Boolean) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val prefs = r1acPrefs()
    var current by remember { mutableStateOf(initial ?: R1acStore.defaultFolder(context) ?: FolderRef.DEFAULT) }
    var asDefault by remember { mutableStateOf(false) }
    var newFolder by remember { mutableStateOf(false) }
    var internal by remember { mutableStateOf(false) }
    val tree = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) current = FolderUi.fromTree(context, uri)
    }
    val recent = remember(prefs, R1acLive.tick) { R1acStore.recentFolders(context) }
    val favourites = remember(prefs, R1acLive.tick) { R1acStore.favouriteFolders(context) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.r1ac_folder_title), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.r1ac_folder_current), style = MaterialTheme.typography.labelLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        Fmt.isolate(current.label),
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                        modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                    )
                    val fav = favourites.any { Folders.sameTarget(it, current) }
                    IconButton(onClick = { R1acStore.toggleFavourite(context, current) }) {
                        Icon(
                            if (fav) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = stringResource(if (fav) R.string.r1ac_folder_unfavourite else R.string.r1ac_folder_favourite),
                        )
                    }
                }
                SectionTitle(stringResource(R.string.r1ac_folder_place))
                NavRow(stringResource(R.string.r1ac_folder_internal), note = stringResource(R.string.r1ac_folder_internal_note), icon = Icons.Filled.Folder, iconTint = R1acAppearance.iconTint(0)) { internal = true }
                NavRow(stringResource(R.string.r1ac_folder_sd), note = stringResource(R.string.r1ac_folder_sd_note), icon = Icons.Filled.SdCard, iconTint = R1acAppearance.iconTint(1)) {
                    if (!FolderUi.hasSdCard(context)) Platform.toast(context, context.getString(R.string.r1ac_folder_no_sd))
                    runCatching { tree.launch(FolderUi.sdCardInitialUri(context)) }
                }
                NavRow(stringResource(R.string.r1ac_folder_saf), note = stringResource(R.string.r1ac_folder_saf_note), icon = Icons.Filled.FolderOpen, iconTint = R1acAppearance.iconTint(2)) {
                    runCatching { tree.launch(null) }
                }
                NavRow(stringResource(R.string.r1ac_folder_new), icon = Icons.Filled.CreateNewFolder, iconTint = R1acAppearance.iconTint(3)) { newFolder = true }
                if (favourites.isNotEmpty() || recent.isNotEmpty()) SectionTitle(stringResource(R.string.r1ac_folder_recent))
                (favourites + recent.filterNot { r -> favourites.any { Folders.sameTarget(it, r) } }).forEach { f ->
                    val fav = favourites.any { Folders.sameTarget(it, f) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) { current = f },
                    ) {
                        Icon(if (fav) Icons.Filled.Star else Icons.Filled.Folder, contentDescription = if (fav) stringResource(R.string.r1ac_folder_is_favourite) else null, modifier = Modifier.padding(end = 12.dp))
                        Text(Fmt.isolate(f.label), style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
                    }
                }
                if (showSaveAsDefault) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(value = asDefault, role = Role.Checkbox, onValueChange = { asDefault = it }),
                    ) {
                        Checkbox(checked = asDefault, onCheckedChange = null)
                        Text(stringResource(R.string.r1ac_folder_save_default), modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onPick(current, asDefault); onDismiss() }) { Text(stringResource(R.string.r1ac_folder_choose)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )

    if (internal) {
        TextInputDialog(
            title = stringResource(R.string.r1ac_folder_internal),
            initial = if (current.isTree) "PowerFast" else current.value,
            label = "Download/",
            note = stringResource(R.string.r1ac_folder_internal_note),
            ltr = true,
            validate = { v -> if (Folders.cleanPath(v).isNotEmpty()) null else context.getString(R.string.r1ac_folder_bad_name) },
            onConfirm = { v -> current = FolderRef.mediaStore(v) },
            onDismiss = { internal = false },
        )
    }
    if (newFolder) {
        TextInputDialog(
            title = stringResource(R.string.r1ac_folder_new),
            initial = "",
            label = stringResource(R.string.r1ac_folder_new_label),
            note = stringResource(R.string.r1ac_folder_new_note, Fmt.isolate(current.label)),
            validate = { v -> if (Folders.cleanSegment(v) != null) null else context.getString(R.string.r1ac_folder_bad_name) },
            onConfirm = { v -> current = current.child(v) },
            onDismiss = { newFolder = false },
        )
    }
}

/** The add sheet's save-location rows: folder (C-0247, C-0251) and the per-download cataloguing switch (ADM-0113). */
@Composable
fun R1acAddExtras() {
    val context = LocalContext.current
    val prefs = r1acPrefs()
    var picker by remember { mutableStateOf(false) }
    val default = R1acStore.defaultFolder(context) ?: FolderRef.DEFAULT
    val shown = R1acAddState.folder ?: default
    NavRow(stringResource(R.string.r1ac_add_folder), value = Fmt.isolate(shown.label), ltrValue = true) { picker = true }
    val globalCat = prefs.getBoolean(R1acStore.K_CATALOGUING, false)
    SwitchRow(
        label = stringResource(R.string.r1ac_add_cataloguing),
        checked = R1acAddState.cataloguing ?: globalCat,
        supporting = stringResource(R.string.r1ac_add_cataloguing_note),
    ) { on -> R1acAddState.cataloguing = if (on == globalCat) null else on }
    if (picker) {
        FolderPickerDialog(
            initial = shown,
            showSaveAsDefault = true,
            onPick = { f, asDefault -> R1acAddState.folder = f; R1acAddState.saveAsDefault = asDefault },
            onDismiss = { picker = false },
        )
    }
}

/** Toolbar button that opens [R1acRenameMoveDialog]; shows "file missing" in its label when the file is gone (C-0302). */
@Composable
fun R1acFileAction(item: DownloadItem) {
    var open by remember { mutableStateOf(false) }
    val missing = item.id in R1acMissing.ids
    IconButton(onClick = { open = true }) {
        Icon(
            Icons.Filled.FolderOpen,
            contentDescription = stringResource(R.string.r1ac_file_title) + if (missing) ", " + stringResource(R.string.r1ac_files_missing) else "",
        )
    }
    if (open) R1acRenameMoveDialog(item) { open = false }
}

/**
 * RenameMove.dc.html (C-0297, C-0299) for one download. Other screens open it with one line:
 * `R1acRenameMoveDialog(item, onDismiss)`.
 */
@Composable
fun R1acRenameMoveDialog(item: DownloadItem, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var rename by remember { mutableStateOf(false) }
    var move by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.r1ac_file_title), modifier = Modifier.semantics { heading() }) },
        text = {
            Column {
                Text(Fmt.isolate(item.fileName), style = MaterialTheme.typography.bodyMedium)
                NavRow(stringResource(R.string.r1ac_file_rename), note = stringResource(R.string.r1ac_file_rename_note)) { rename = true }
                NavRow(
                    stringResource(R.string.r1ac_file_move),
                    value = Fmt.isolate(item.destinationLabel),
                    note = stringResource(if (item.state == DownloadState.COMPLETED) R.string.r1ac_file_move_note_done else R.string.r1ac_file_move_note_running),
                    ltrValue = true,
                ) { move = true }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
    if (rename) {
        TextInputDialog(
            title = stringResource(R.string.r1ac_file_rename),
            initial = item.fileName,
            label = stringResource(R.string.r1ac_file_name),
            validate = { v -> if (v.isNotBlank() && !v.contains('/') && !v.contains('\\')) null else context.getString(R.string.r1ac_folder_bad_name) },
            onConfirm = { v ->
                scope.launch {
                    runCatching { R1acFileOps.rename(context.applicationContext, item.id, v) }
                        .onSuccess { name -> Platform.toast(context, context.getString(R.string.r1ac_file_renamed, Fmt.isolate(name))); onDismiss() }
                        .onFailure { e -> Platform.toast(context, context.getString(R.string.more_failed, e.message ?: "")) }
                }
            },
            onDismiss = { rename = false },
        )
    }
    if (move) {
        FolderPickerDialog(
            initial = null,
            showSaveAsDefault = false,
            onPick = { f, _ ->
                scope.launch {
                    runCatching { R1acFileOps.changeFolder(context.applicationContext, item.id, f) }
                        .onSuccess { label -> Platform.toast(context, context.getString(R.string.r1ac_file_moved, Fmt.isolate(label))); onDismiss() }
                        .onFailure { e -> Platform.toast(context, context.getString(R.string.more_failed, e.message ?: "")) }
                }
            },
            onDismiss = { move = false },
        )
    }
}
