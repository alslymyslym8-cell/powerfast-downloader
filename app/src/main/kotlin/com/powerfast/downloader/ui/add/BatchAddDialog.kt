package com.powerfast.downloader.ui.add

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.model.ImportResult
import kotlinx.coroutines.launch

class BatchAddViewModel : ViewModel() {
    var running by mutableStateOf(false)
        private set
    var result by mutableStateOf<ImportResult?>(null)
        private set

    fun enqueue(links: List<String>) {
        if (running || links.isEmpty()) return
        running = true
        viewModelScope.launch {
            try {
                // Quote each link as a CSV field so commas in the URL stay part of the URL.
                val csv = links.joinToString("\n") { "\"" + it.replace("\"", "\"\"") + "\"" }
                result = AppGraph.api.importLinks(csv)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                result = ImportResult(0, 0, 0, listOf(e.message ?: e.javaClass.simpleName))
            } finally {
                running = false
            }
        }
    }

    fun clearResult() { result = null }
}

@Composable
fun BatchAddDialog(onDismiss: () -> Unit) {
    val vm: BatchAddViewModel = viewModel()
    var pattern by rememberSaveable { mutableStateOf("") }
    var range by rememberSaveable { mutableStateOf("") }
    val urls = remember(pattern, range) { BatchPattern.expand(pattern, range) }
    val result = vm.result
    fun close() {
        if (!vm.running) {
            vm.clearResult()
            onDismiss()
        }
    }

    AlertDialog(
        onDismissRequest = ::close,
        title = { Text(stringResource(R.string.batch_title)) },
        text = {
            Column {
                if (result != null) {
                    Text(stringResource(R.string.more_import_done, result.added, result.duplicatesSkipped, result.rejectedLines))
                    if (result.errors.isNotEmpty()) Text(result.errors.joinToString("\n"))
                } else {
                    OutlinedTextField(
                        value = pattern, onValueChange = { pattern = it }, enabled = !vm.running,
                        label = { Text(stringResource(R.string.batch_pattern)) },
                        placeholder = { Text("https://example.org/file[001-120].jpg") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    if ('*' in pattern || range.isNotBlank()) {
                        OutlinedTextField(
                            value = range, onValueChange = { range = it }, enabled = !vm.running,
                            label = { Text(stringResource(R.string.batch_range)) }, singleLine = true,
                        )
                    }
                    if (urls != null) {
                        Text(stringResource(R.string.batch_count, urls.size))
                        LazyColumn(Modifier.heightIn(max = 180.dp)) {
                            items(urls) { Text(it) }
                        }
                    } else if (pattern.isNotBlank()) {
                        Text(stringResource(R.string.batch_invalid))
                    }
                }
            }
        },
        confirmButton = {
            if (result == null) {
                TextButton(onClick = { urls?.let(vm::enqueue) }, enabled = urls != null && !vm.running) {
                    Text(stringResource(R.string.action_add_download))
                }
            } else {
                TextButton(onClick = ::close) { Text(stringResource(android.R.string.ok)) }
            }
        },
        dismissButton = {
            if (result == null) TextButton(onClick = ::close, enabled = !vm.running) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
