package com.powerfast.downloader.ui.list

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun DuplicatesDialog(
    items: List<DownloadItem>,
    vm: DownloadsViewModel,
    onDetails: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val resolver = LocalContext.current.contentResolver
    var report by remember { mutableStateOf<DuplicateReport?>(null) }
    var progress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    // Take a snapshot only once per user request, independent of ongoing queue progress.
    LaunchedEffect(Unit) {
        report = withContext(Dispatchers.IO) {
            val finished = items.filter { it.state == DownloadState.COMPLETED }.map {
                LibraryFile(it.id, it.fileName, it.totalBytes ?: it.downloadedBytes)
            }
            findDuplicates(finished, vm::openTarget, progress = { index, total -> progress = index to total }) { target ->
                val uri = if (target.startsWith('/')) Uri.fromFile(File(target)) else Uri.parse(target)
                require(uri.scheme == "content" || uri.scheme == "file")
                resolver.openInputStream(uri)
            }
        }
    }
    val result = report
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.transfer_duplicates)) },
        text = {
            Column {
                if (result == null) {
                    Text(stringResource(R.string.transfer_comparing))
                    progress?.let { (index, total) ->
                        Text(stringResource(R.string.transfer_comparing_file, Fmt.num(index), Fmt.num(total)))
                    }
                    LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 12.dp))
                } else {
                    if (result.groups.isEmpty()) Text(stringResource(R.string.transfer_no_duplicates))
                    if (result.groups.isNotEmpty()) {
                        Text(stringResource(R.string.transfer_extra_bytes, Fmt.bytes(result.extraBytes)))
                    }
                    if (result.skipped > 0) Text(stringResource(R.string.transfer_skipped, Fmt.num(result.skipped)))
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        result.groups.forEach { group ->
                            item {
                                Text(
                                    stringResource(R.string.transfer_match_count, Fmt.num(group.size), Fmt.bytes(group.first().bytes)),
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(top = 12.dp),
                                )
                            }
                            items(group, key = { it.id }) { file ->
                                TextButton(onClick = { onDismiss(); onDetails(file.id) }) {
                                    Text(Fmt.isolate(file.name) + " · #" + Fmt.num(file.id))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(if (result == null) R.string.action_cancel else R.string.action_close))
            }
        },
    )
}
