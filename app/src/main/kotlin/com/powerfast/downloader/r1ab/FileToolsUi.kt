package com.powerfast.downloader.r1ab

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.core.r1ab.Numerals
import com.powerfast.core.unique.Clock
import com.powerfast.core.unique.DeepZoom
import com.powerfast.core.unique.ReleasePicker
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.FileJob
import com.powerfast.model.FileJobKind
import com.powerfast.model.ReleaseFile
import com.powerfast.model.RemoteFile
import kotlinx.coroutines.launch

@Composable
private fun Said(text: String) = Text(
    text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
)

@Composable
private fun jobText(j: FileJob): String {
    j.error?.let { return if (it == "stopped") stringResource(R.string.uq_job_stopped) else "${stringResource(R.string.r1ab_action_failed)}: $it" }
    val p = j.result.orEmpty().split('/').map { it.toLongOrNull() ?: 0 }
    return when (j.kind) {
        FileJobKind.PICK -> stringResource(R.string.uq_pick_done, Fmt.num(p[0]))
        FileJobKind.REPAIR ->
            if (p[0] == 0L) stringResource(R.string.uq_repair_clean, Fmt.num(p.getOrElse(1) { 0 }))
            else stringResource(R.string.uq_repair_done, Fmt.num(p[0]), Fmt.bytes(p.getOrElse(2) { 0 }))
        FileJobKind.UPDATE -> stringResource(R.string.uq_update_done, Fmt.bytes(p[0]), Fmt.bytes(p.getOrElse(1) { 0 }))
        FileJobKind.CLIP -> stringResource(R.string.uq_clip_done, j.result.orEmpty())
        FileJobKind.UNPACK -> stringResource(R.string.uq_pick_done, Fmt.num(p[0]))
        FileJobKind.JOIN -> stringResource(R.string.uq_join_done, j.result.orEmpty())
    }
}

/** Pick from a remote ZIP (R29), repair (R01), small update (R03) and video clip (X08) for one download. */
@Composable
internal fun FilePartTools(item: DownloadItem, onChanged: () -> Unit) {
    val name = item.fileName.lowercase()
    val zip = item.mimeType == "application/zip" || ZIP_ENDS.any { name.endsWith(it) }
    val video = item.mimeType == "video/mp4" || item.mimeType == "video/quicktime" || MP4_ENDS.any { name.endsWith(it) }
    val tar = TAR_ENDS.any { name.endsWith(it) }
    val done = item.state == DownloadState.COMPLETED
    if (!zip && !video && !tar && !done) return
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val scope = rememberCoroutineScope()
    val job by api.fileJob.collectAsStateWithLifecycle()
    val failed = stringResource(R.string.r1ab_action_failed)
    var busy by remember(item.id) { mutableStateOf(false) }
    var message by remember(item.id) { mutableStateOf<String?>(null) }
    var files by remember(item.id) { mutableStateOf<List<RemoteFile>?>(null) }
    var duration by remember(item.id) { mutableStateOf<Long?>(null) }
    val running = job?.finished == false
    fun run(block: suspend () -> Unit) {
        busy = true
        message = null
        scope.launch {
            try {
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                message = "$failed: ${e.message ?: e.javaClass.simpleName}"
            } finally {
                busy = false
                onChanged()
            }
        }
    }
    val free = !busy && !running

    SectionTitle(stringResource(R.string.uq_parts_title))
    job?.takeIf { it.taskId == item.id }?.let { j ->
        if (j.finished) {
            Said(jobText(j))
        } else {
            Column(Modifier.fillMaxWidth()) {
                if (j.total > 0) LinearProgressIndicator(progress = { (j.done.toFloat() / j.total).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                else LinearProgressIndicator(Modifier.fillMaxWidth())
                TextButton(onClick = { api.cancelFileJob() }) { Text(stringResource(R.string.uq_job_stop)) }
            }
        }
    }
    if (running && job?.taskId != item.id) Note(stringResource(R.string.uq_job_other))
    message?.let { Said(it) }

    if (zip) {
        Note(stringResource(R.string.uq_pick_note))
        OutlinedButton(enabled = free, onClick = { run { files = api.remoteFiles(item.id) } }) { Text(stringResource(R.string.uq_pick_button)) }
        if (done) {
            Note(stringResource(R.string.uq_repair_note))
            OutlinedButton(enabled = free, onClick = { run { api.startRepair(item.id) } }) { Text(stringResource(R.string.uq_repair_button)) }
            Note(stringResource(R.string.uq_update_note))
            OutlinedButton(enabled = free, onClick = { run { api.startUpdate(item.id) } }) { Text(stringResource(R.string.uq_update_button)) }
        }
    }
    if (!zip && done) {
        Note(stringResource(R.string.uq_zsync_note))
        OutlinedButton(enabled = free, onClick = { run { api.startUpdate(item.id) } }) { Text(stringResource(R.string.uq_update_button)) }
    }
    if ((zip || tar) && !done) {
        Note(stringResource(R.string.uq_unpack_note))
        OutlinedButton(enabled = free, onClick = { run { api.startUnpack(item.id) } }) { Text(stringResource(R.string.uq_unpack_button)) }
    }
    if (done) ProofTool(item, free)
    if (video) {
        Note(stringResource(R.string.uq_clip_note))
        OutlinedButton(enabled = free, onClick = { run { duration = api.videoDurationMs(item.id) } }) { Text(stringResource(R.string.uq_clip_button)) }
    }
    files?.let { list ->
        PickDialog(list, onDismiss = { files = null }) { chosen -> files = null; run { api.startPick(item.id, chosen) } }
    }
    duration?.let { d ->
        ClipDialog(d, onDismiss = { duration = null }) { a, b -> duration = null; run { api.startClip(item.id, a, b) } }
    }
}

/** R12. */
@Composable
private fun ProofTool(item: DownloadItem, free: Boolean) {
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val scope = rememberCoroutineScope()
    val failed = stringResource(R.string.r1ab_action_failed)
    var state by remember(item.id) { mutableStateOf<com.powerfast.model.TimeProofState?>(null) }
    var error by remember(item.id) { mutableStateOf<String?>(null) }
    var busy by remember(item.id) { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(item.id) { state = runCatching { api.timeProof(item.id, false) }.getOrNull() }
    Note(stringResource(R.string.uq_proof_note))
    state?.let { s ->
        Said(if (s.blocks.isNotEmpty()) stringResource(R.string.uq_proof_done, Fmt.num(s.blocks.min())) else stringResource(R.string.uq_proof_waiting))
    }
    error?.let { Said(it) }
    if (state?.blocks.isNullOrEmpty()) OutlinedButton(enabled = free && !busy, onClick = {
        busy = true
        error = null
        scope.launch {
            try {
                state = api.timeProof(item.id, true)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                error = "$failed: ${e.message ?: e.javaClass.simpleName}"
            } finally {
                busy = false
            }
        }
    }) { Text(stringResource(if (state == null) R.string.uq_proof_button else R.string.uq_proof_complete)) }
}

/** R23: shown in the add sheet when the link describes a zoomable picture. */
@Composable
fun PictureJoiner(url: String) {
    if (!DeepZoom.isDescription(url.trim())) return
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val scope = rememberCoroutineScope()
    val job by api.fileJob.collectAsStateWithLifecycle()
    val failed = stringResource(R.string.r1ab_action_failed)
    var error by remember(url) { mutableStateOf<String?>(null) }
    Note(stringResource(R.string.uq_join_note))
    OutlinedButton(enabled = job?.finished != false, onClick = {
        error = null
        scope.launch { runCatching { api.startJoin(url.trim()) }.onFailure { error = "$failed: ${it.message}" } }
    }) { Text(stringResource(R.string.uq_join_button)) }
    error?.let { Said(it) }
    job?.takeIf { it.kind == FileJobKind.JOIN }?.let { j ->
        if (j.finished) Said(jobText(j))
        else {
            LinearProgressIndicator(progress = { if (j.total > 0) j.done.toFloat() / j.total else 0f }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = { api.cancelFileJob() }) { Text(stringResource(R.string.uq_job_stop)) }
        }
    }
}

@Composable
private fun PickDialog(list: List<RemoteFile>, onDismiss: () -> Unit, onPick: (Set<Int>) -> Unit) {
    var chosen by rememberSaveable { mutableStateOf(emptyList<Int>()) }
    var filter by rememberSaveable { mutableStateOf("") }
    val shown = remember(list, filter) { list.filter { filter.isBlank() || it.name.contains(filter.trim(), ignoreCase = true) } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.uq_pick_title)) },
        text = {
            Column {
                OutlinedTextField(filter, { filter = it }, label = { Text(stringResource(R.string.uq_pick_filter)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(shown, key = { it.index }) { f ->
                        val on = f.index in chosen
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(enabled = f.usable, role = Role.Checkbox) { chosen = if (on) chosen - f.index else chosen + f.index },
                        ) {
                            Checkbox(checked = on, onCheckedChange = null, enabled = f.usable, modifier = Modifier.padding(end = 8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(f.name, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
                                Text(if (f.usable) Fmt.bytes(f.size) else stringResource(R.string.uq_pick_locked), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val total = list.filter { it.index in chosen }.sumOf { it.packedSize }
            TextButton(enabled = chosen.isNotEmpty(), onClick = { onPick(chosen.toSet()) }) { Text(stringResource(R.string.uq_pick_get, Fmt.bytes(total))) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun ClipDialog(durationMs: Long, onDismiss: () -> Unit, onClip: (Long, Long) -> Unit) {
    var from by rememberSaveable { mutableStateOf("0:00") }
    var to by rememberSaveable { mutableStateOf(Clock.format(minOf(durationMs, 60_000))) }
    val a = Clock.parse(Numerals.toLatin(from))
    val b = Clock.parse(Numerals.toLatin(to))
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.uq_clip_button)) },
        text = {
            Column {
                Text(stringResource(R.string.uq_clip_length, Clock.format(durationMs)), style = MaterialTheme.typography.bodyMedium)
                val ltr = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr)
                OutlinedTextField(from, { from = it }, label = { Text(stringResource(R.string.uq_clip_from)) }, isError = a == null, singleLine = true, textStyle = ltr, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(to, { to = it }, label = { Text(stringResource(R.string.uq_clip_to)) }, isError = b == null, singleLine = true, textStyle = ltr, modifier = Modifier.fillMaxWidth())
                Note(stringResource(R.string.uq_clip_key))
            }
        },
        confirmButton = {
            TextButton(enabled = a != null && b != null && a < b && a < durationMs, onClick = { if (a != null && b != null) onClip(a, b) }) { Text(stringResource(R.string.uq_clip_get)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** R25: shown in the add sheet when the link is a release page; the chosen file replaces the link. */
@Composable
fun ReleaseFinder(url: String, onPick: (String) -> Unit) {
    if (ReleasePicker.apiUrl(url.trim()) == null) return
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val scope = rememberCoroutineScope()
    val failed = stringResource(R.string.r1ab_action_failed)
    val none = stringResource(R.string.uq_release_none)
    var busy by remember(url) { mutableStateOf(false) }
    var error by remember(url) { mutableStateOf<String?>(null) }
    var found by remember(url) { mutableStateOf<List<ReleaseFile>>(emptyList()) }
    Note(stringResource(R.string.uq_release_note))
    OutlinedButton(enabled = !busy, onClick = {
        busy = true
        error = null
        scope.launch {
            try {
                found = api.releaseFiles(url.trim(), Build.SUPPORTED_ABIS.toList())
                if (found.isEmpty()) error = none
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                error = "$failed: ${e.message ?: e.javaClass.simpleName}"
            } finally {
                busy = false
            }
        }
    }) { Text(stringResource(R.string.uq_release_button)) }
    error?.let { Said(it) }
    found.take(4).forEachIndexed { i, f ->
        val label = "${f.name} · ${Fmt.bytes(f.size)}"
        if (i == 0) Button(onClick = { onPick(f.url) }) { Text(stringResource(R.string.uq_release_best, label)) } else OutlinedButton(onClick = { onPick(f.url) }) { Text(label) }
    }
}

private val ZIP_ENDS = listOf(".zip", ".apk", ".apks", ".xapk", ".apkm", ".jar", ".cbz", ".epub", ".docx", ".xlsx", ".pptx", ".aar", ".obb")
private val TAR_ENDS = listOf(".tar", ".tar.gz", ".tgz")
private val MP4_ENDS = listOf(".mp4", ".m4v", ".mov", ".m4a")
