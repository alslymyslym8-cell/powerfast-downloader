package com.powerfast.downloader.r1ab

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.FileNameText
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.model.DownloadItem
import kotlinx.coroutines.launch

/** R16: groups of downloaded pictures and videos that look the same. Nothing is deleted without a question. */
@Composable
fun LookAlikeScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val main = AppGraph.api
    val items by main.downloads.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var groups by remember { mutableStateOf<List<List<Long>>?>(null) }
    var busy by remember { mutableStateOf(false) }
    var asked by remember { mutableStateOf<DownloadItem?>(null) }
    R1abScaffold(title = stringResource(R.string.uq_look_title), onBack = onBack) {
        Note(stringResource(R.string.uq_look_note))
        Button(enabled = !busy, onClick = {
            busy = true
            scope.launch {
                try { groups = api.lookAlikes() } finally { busy = false }
            }
        }) { Text(stringResource(R.string.uq_look_button)) }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 8.dp))
        val shown = groups?.map { g -> g.mapNotNull { id -> items.firstOrNull { it.id == id } } }?.filter { it.size > 1 }
        if (shown != null && shown.isEmpty() && !busy) Text(stringResource(R.string.uq_look_none), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 16.dp))
        shown?.forEach { g ->
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            // The largest copy is usually the best one, so it comes first.
            g.sortedByDescending { it.totalBytes ?: 0 }.forEach { d ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                        FileNameText(d.fileName, style = MaterialTheme.typography.bodyLarge, singleLine = false)
                        Text(Fmt.bytes(d.totalBytes ?: 0), style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { asked = d }) { Text(stringResource(R.string.uq_look_delete)) }
                }
            }
        }
    }
    asked?.let { d ->
        AlertDialog(
            onDismissRequest = { asked = null },
            title = { Text(stringResource(R.string.uq_look_ask)) },
            text = { Text(d.fileName) },
            confirmButton = { TextButton(onClick = { asked = null; scope.launch { runCatching { main.delete(d.id, true) } } }) { Text(stringResource(R.string.uq_look_delete)) } },
            dismissButton = { TextButton(onClick = { asked = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}
