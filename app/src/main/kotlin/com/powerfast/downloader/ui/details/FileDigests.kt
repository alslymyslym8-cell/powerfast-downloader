package com.powerfast.downloader.ui.details

import android.content.ClipboardManager
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.powerfast.downloader.R
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun FileDigests(id: Long, openTarget: suspend (Long) -> String?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember(id) { mutableStateOf(false) }
    var failed by remember(id) { mutableStateOf(false) }
    var result by remember(id) { mutableStateOf("") }

    var comparison by remember(id) { mutableStateOf<Int?>(null) }

    Column {
        OutlinedButton(enabled = !busy, onClick = {
            busy = true
            failed = false
            result = ""
            comparison = null
            scope.launch {
                try {
                    result = withContext(Dispatchers.IO) {
                        val target = openTarget(id) ?: throw IOException("No published file")
                        val uri = Uri.parse(target)
                        val stream = when (uri.scheme) {
                            "content", "file" -> context.contentResolver.openInputStream(uri)
                            null -> File(target).inputStream()
                            else -> null
                        } ?: throw IOException("Cannot read published file")
                        stream.use { input ->
                            val digests = listOf("MD5", "SHA-1", "SHA-256").map { MessageDigest.getInstance(it) }
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val count = input.read(buffer)
                                if (count < 0) break
                                digests.forEach { it.update(buffer, 0, count) }
                            }
                            digests.joinToString("\n") { digest ->
                                val hex = digest.digest().joinToString("") { "%02x".format(it) }
                                "${digest.algorithm}  $hex"
                            }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    failed = true
                } finally {
                    busy = false
                }
            }
        }) {
            Text(stringResource(if (busy) R.string.file_digests_busy else R.string.file_digests_action))
        }
        if (failed) Text(stringResource(R.string.file_digests_unavailable))
        if (result.isNotEmpty()) {
            SelectionContainer { Text(result) }
            OutlinedButton(onClick = {
                val clipboard = context.getSystemService(ClipboardManager::class.java)
                val clip = clipboard?.primaryClip
                val expected = if (clip != null && clip.itemCount > 0) {
                    clip.getItemAt(0).text?.toString()?.trim()
                } else null
                comparison = when {
                    expected == null || expected.length !in setOf(32, 40, 64) ||
                        !expected.matches(Regex("[0-9a-fA-F]+")) -> R.string.file_digests_invalid
                    result.lineSequence().any { it.substringAfterLast(' ').equals(expected, true) } ->
                        R.string.file_digests_match
                    else -> R.string.file_digests_mismatch
                }
            }) { Text(stringResource(R.string.file_digests_compare)) }
            comparison?.let { Text(stringResource(it)) }
        }
    }
}
