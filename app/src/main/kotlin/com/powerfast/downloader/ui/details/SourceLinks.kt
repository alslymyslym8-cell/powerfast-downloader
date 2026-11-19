package com.powerfast.downloader.ui.details

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.model.DownloadItem
import java.net.URI
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private fun origin(url: String): Triple<String, String, Int>? = runCatching {
    val uri = URI(url)
    val scheme = uri.scheme?.lowercase()
    if (scheme != "https" && scheme != "http") return null
    if (uri.userInfo != null) return null
    val host = uri.host?.lowercase() ?: return null
    Triple(scheme, host, if (uri.port >= 0) uri.port else if (scheme == "https") 443 else 80)
}.getOrNull()

@Composable
internal fun SourceLinks(item: DownloadItem) {
    var expanded by remember(item.id) { mutableStateOf(false) }
    var link by remember(item.id) { mutableStateOf("") }
    var busy by remember(item.id) { mutableStateOf(false) }
    var message by remember(item.id) { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()
    fun submit(action: suspend () -> Unit) {
        busy = true
        message = null
        scope.launch {
            try {
                action()
                message = R.string.source_link_saved
                link = ""
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                message = R.string.source_link_failed
            } finally {
                busy = false
            }
        }
    }
    Column {
        TextButton(onClick = { expanded = !expanded }) { Text(stringResource(R.string.source_link_manage)) }
        if (expanded) {
            val candidate = link.trim()
            val candidateOrigin = origin(candidate)
            val originalOrigin = origin(item.url)
            val eligible = candidateOrigin != null && candidateOrigin == originalOrigin && !busy
            OutlinedTextField(value = link, onValueChange = { link = it; message = null }, singleLine = true,
                label = { Text(stringResource(R.string.source_link_address)) })
            TextButton(enabled = eligible && candidate != item.url, onClick = {
                submit { AppGraph.api.refreshLink(item.id, candidate) }
            }) { Text(stringResource(R.string.source_link_refresh)) }
            TextButton(enabled = eligible && candidate != item.url && candidate !in item.mirrors, onClick = {
                submit { AppGraph.api.addMirror(item.id, candidate) }
            }) { Text(stringResource(R.string.source_link_mirror)) }
            item.mirrors.forEach { url ->
                Text(url)
                TextButton(enabled = !busy, onClick = { submit { AppGraph.api.removeMirror(item.id, url) } }) {
                    Text(stringResource(R.string.source_link_remove))
                }
            }
            message?.let { Text(stringResource(it)) }
        }
    }
}
