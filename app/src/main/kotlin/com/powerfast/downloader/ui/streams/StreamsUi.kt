package com.powerfast.downloader.ui.streams

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.integration.StreamEntry
import com.powerfast.downloader.integration.StreamGate
import com.powerfast.downloader.integration.StreamsHost
import com.powerfast.downloader.ui.common.FileNameText
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.speedText
import com.powerfast.streams.android.StreamJobState
import com.powerfast.streams.android.StreamProbe
import com.powerfast.streams.android.ui.QualityPickerSheet
import com.powerfast.streams.android.ui.refusalText
import com.powerfast.streams.model.Refusal
import com.powerfast.streams.model.RefusalReason
import kotlinx.coroutines.launch

/** A stream link waiting for the quality picker: from the add sheet or the browser (headers in memory only). */
data class StreamPick(val url: String, val headers: Map<String, String>, val fileName: String? = null, val nonce: Long = System.nanoTime(), val privateFolder: Boolean = false)

@Composable
internal fun StreamTransferRow(e: StreamEntry) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    StreamRow(
        e,
        onPause = { scope.launch { runCatching { AppGraph.streams.pause(e.job.id) } } },
        onResume = { scope.launch { runCatching { AppGraph.streams.resume(e.job.id) } } },
        onCancel = { scope.launch { runCatching { AppGraph.streams.cancel(e.job.id) } } },
        onOpen = { Platform.openFile(context, e.publishedUris.firstOrNull(), null) },
        onDismiss = { AppGraph.streams.dismiss(e.job.id) },
    )
}

@Composable
private fun stateText(e: StreamEntry): String = stringResource(
    when {
        e.waitsFor == StreamGate.NETWORK_RULE -> R.string.stream_state_wait_wifi
        e.waitsFor == StreamGate.OFFLINE -> R.string.stream_state_wait_network
        e.waitsFor == StreamGate.LOW_SPACE -> R.string.stream_state_wait_space
        e.restoreFailed -> R.string.stream_restore_failed
        else -> when (e.job.state) {
            StreamJobState.QUEUED -> R.string.stream_state_queued
            StreamJobState.RESOLVING -> R.string.stream_state_resolving
            StreamJobState.DOWNLOADING -> R.string.stream_state_downloading
            StreamJobState.PAUSED -> R.string.stream_state_paused
            StreamJobState.MERGING -> R.string.stream_state_merging
            StreamJobState.COMPLETED -> if (e.publishFailed) R.string.stream_publish_failed else R.string.stream_state_completed
            StreamJobState.FAILED -> R.string.stream_state_failed
            StreamJobState.CANCELLED -> R.string.stream_state_cancelled
        }
    },
)

@Composable
private fun StreamRow(e: StreamEntry, onPause: () -> Unit, onResume: () -> Unit, onCancel: () -> Unit, onOpen: () -> Unit, onDismiss: () -> Unit) {
    val j = e.job
    val state = stateText(e)
    val parts = if (j.partsTotal > 0) stringResource(R.string.stream_parts, Fmt.num(j.partsDone), Fmt.num(j.partsTotal)) else null
    // Engine failure codes are RefusalReason names or StreamFailure names (NETWORK, HTTP, KEY, STORAGE …);
    // an unmapped code still shows the engine's message, never a bare "Failed" (bug-streams 0.3.0).
    val reason = j.failureCode?.let { code -> runCatching { RefusalReason.valueOf(code) }.getOrNull() }
    val failure = reason?.let { refusalText(it) } ?: j.failure?.takeIf { it.isNotBlank() }?.let { Fmt.isolate(it.take(200)) }
    val description = listOfNotNull(j.fileName, j.qualityLabel, state, parts).joinToString(", ")
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).semantics { contentDescription = description }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FileNameText(j.fileName)
            if (j.recordingInterrupted) {
                Text(stringResource(com.powerfast.streams.android.R.string.pf_record_interrupted))
            }
            if (j.recording && j.state == StreamJobState.DOWNLOADING) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (j.state == StreamJobState.DOWNLOADING || j.state == StreamJobState.PAUSED || j.state == StreamJobState.QUEUED) {
                LinearProgressIndicator(progress = { j.fraction.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            } else if (j.state == StreamJobState.RESOLVING || j.state == StreamJobState.MERGING) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            val line = listOfNotNull(
                Fmt.isolate(j.qualityLabel),
                state,
                parts?.let { Fmt.isolate(it) },
                Fmt.isolate(Fmt.bytes(j.bytes)).takeIf { j.bytes > 0 },
                if (j.state == StreamJobState.DOWNLOADING && j.bytesPerSecond > 0) Fmt.isolate(speedText(j.bytesPerSecond)) else null,
            ).joinToString(" · ")
            Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (j.state == StreamJobState.COMPLETED && !e.publishFailed && e.publishedUris.isNotEmpty()) {
                com.powerfast.downloader.ui.details.MediaTools(j.fileName) { e.publishedUris.firstOrNull() }
            }
            if (e.linkRefreshed && j.state != StreamJobState.COMPLETED) {
                Text(stringResource(R.string.r1b_stream_link_refreshed), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (failure != null && j.state == StreamJobState.FAILED) {
                Text(failure, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
        }
        when {
            j.recording && j.state == StreamJobState.DOWNLOADING ->
                TextButton(onClick = onPause) {
                    Text(stringResource(com.powerfast.streams.android.R.string.pf_record_stop))
                }
            j.recording && j.state != StreamJobState.COMPLETED -> Unit
            j.state in StreamsHost.ACTIVE && j.state != StreamJobState.MERGING ->
                IconButton(onClick = onPause) { Icon(Icons.Filled.Pause, contentDescription = stringResource(R.string.action_pause)) }
            j.state == StreamJobState.PAUSED || j.state == StreamJobState.FAILED ->
                IconButton(onClick = onResume) { Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.action_resume)) }
            j.state == StreamJobState.COMPLETED && e.publishedUris.isNotEmpty() ->
                IconButton(onClick = onOpen) { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = stringResource(R.string.action_open)) }
        }
        if (j.state == StreamJobState.COMPLETED || j.state == StreamJobState.CANCELLED) {
            IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_remove_from_list)) }
        } else if (j.state != StreamJobState.MERGING) {
            IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_cancel)) }
        }
    }
}

/**
 * Probes [pick] with :streams and shows QualityPickerSheet (MediaChoice artboard). Refused streams (the seven
 * protection classes of D-105 §7.5 and the other refusal reasons) are shown with their reason; nothing starts
 * without the user's tap on Download.
 */
@Composable
fun StreamPickerHost(pick: StreamPick, onDismiss: () -> Unit, onStarted: (String, Boolean) -> Unit) {
    var probe by remember(pick) { mutableStateOf<StreamProbe?>(null) }
    var attempt by remember(pick) { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    LaunchedEffect(pick, attempt) {
        probe = null
        probe = runCatching { AppGraph.streams.probe(pick.url, pick.headers) }
            .getOrElse { StreamProbe(null, Refusal(RefusalReason.MALFORMED, it.message ?: it.javaClass.simpleName)) }
    }
    val p = probe
    if (p == null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.stream_reading), modifier = Modifier.semantics { heading() }) },
            text = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } },
            confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
        )
        return
    }
    val liveSource = remember(p, pick) { p.manifest?.liveSourcePage(pick.headers) }
    var preparingClip by remember(pick) { mutableStateOf(false) }
    var private by remember(pick) { mutableStateOf(pick.privateFolder) }
    QualityPickerSheet(
        saveChoice = { com.powerfast.downloader.vault.SaveChoice(private) { private = it } },
        preparingClip = preparingClip,
        onSaveLiveClip = p.manifest?.let { manifest ->
            { maxSeconds ->
                if (!preparingClip) {
                    preparingClip = true
                    scope.launch {
                        val name = (if (maxSeconds == null) "live-" else "clip-") + System.currentTimeMillis()
                        try {
                            AppGraph.streams.engine.startLiveClip(manifest, if (private) StreamsHost.PRIVATE_PREFIX + name else name, maxSeconds)
                            onStarted(name, private)
                            onDismiss()
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            Platform.toast(context, context.getString(com.powerfast.streams.android.R.string.pf_streams_clip_failed))
                        } finally {
                            preparingClip = false
                        }
                    }
                }
            }
        },
        liveSourceHost = liveSource?.host,
        onOpenLivePage = liveSource?.let { page ->
            {
                val intent = com.powerfast.browser.BrowserDeps.openIntent(context, page.toString())
                context.startActivity(intent)
                onDismiss()
            }
        },
        manifest = p.manifest,
        refusal = p.refusal,
        onDownload = { choice ->
            val name = pick.fileName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() } ?: StreamsHost.defaultName(pick.url)
            scope.launch {
                runCatching { AppGraph.streams.start(pick.url, pick.headers, choice.variant, choice.audio, choice.subtitles, name, private) }
                    .onSuccess { onStarted(name, private) }
                    .onFailure { Platform.toast(context, context.getString(R.string.add_failed, it.message ?: it.javaClass.simpleName)) }
                onDismiss()
            }
        },
        onDismiss = onDismiss,
        onRetry = { attempt++ },
        more = {
            // docs/ORIGINAL_IDEAS.md 3
            if (!private && (p.manifest?.variants?.size ?: 0) > 1) androidx.compose.material3.OutlinedButton(onClick = {
                com.powerfast.downloader.ideas.openSharp(context, pick.url, pick.headers)
                onDismiss()
            }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.id_sharp)) }
        },
    )
}
