package com.powerfast.downloader.ui.common

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R

const val PUBLIC_DOWNLOAD_FOLDER = "Download/PowerFast"

fun folderLabel(value: String): String = if (value.startsWith("content://")) {
    runCatching { DocumentsContract.getTreeDocumentId(Uri.parse(value)) }.getOrNull() ?: value
} else value

@Composable
fun DestinationChooser(current: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("folder_favorites", Context.MODE_PRIVATE) }
    var favorites by remember { mutableStateOf(prefs.getStringSet("trees", emptySet())?.toSet().orEmpty()) }
    val folders = remember(context) {
        context.contentResolver.persistedUriPermissions
            .filter { it.isReadPermission && it.isWritePermission && DocumentsContract.isTreeUri(it.uri) }
            .sortedByDescending { it.persistedTime }
            .map { it.uri.toString() }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                onSelect(uri.toString())
            } catch (e: SecurityException) {
                Toast.makeText(context, R.string.folder_grant_failed, Toast.LENGTH_LONG).show()
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_destination)) },
        text = {
            Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                TextButton(onClick = { onSelect(PUBLIC_DOWNLOAD_FOLDER) }) { Text(PUBLIC_DOWNLOAD_FOLDER) }
                for (folder in folders.sortedByDescending { it in favorites }) {
                    Row {
                        TextButton(modifier = Modifier.weight(1f), onClick = { onSelect(folder) }) { Text(folderLabel(folder)) }
                        TextButton(onClick = {
                            favorites = if (folder in favorites) favorites - folder else favorites + folder
                            prefs.edit().putStringSet("trees", favorites).apply()
                        }) { Text(stringResource(if (folder in favorites) R.string.folder_unfavorite else R.string.folder_favorite)) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { picker.launch(current.takeIf { it.startsWith("content://") }?.let(Uri::parse)) }) { Text(stringResource(R.string.folder_browse)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) } },
    )
}
