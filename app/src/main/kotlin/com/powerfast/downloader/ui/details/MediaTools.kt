package com.powerfast.downloader.ui.details

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloads.DownloadsShared
import com.powerfast.downloads.PublishedFile
import com.powerfast.media.Media
import com.powerfast.media.MediaApi
import com.powerfast.media.MediaResult
import com.powerfast.media.OutputTarget
import com.powerfast.media.core.MediaInfo
import com.powerfast.media.core.plan.MediaOperation
import com.powerfast.media.core.plan.OperationPlan
import com.powerfast.media.ui.refusalText
import com.powerfast.media.ui.ConvertDialog
import com.powerfast.media.ui.ConvertRequest
import com.powerfast.media.ui.MediaInfoSheet
import com.powerfast.streams.android.service.ForegroundMergeHost
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

private sealed interface MediaStep {
    data object Inspect : MediaStep
    data class Info(val uri: Uri, val info: MediaInfo) : MediaStep
    data class Options(val source: Info) : MediaStep
    data class CheckAudio(val source: Info, val audio: Uri) : MediaStep
    data class Merge(val source: Info, val audio: Uri, val plan: OperationPlan, val durationMismatch: Boolean) : MediaStep
    data class Export(val uri: Uri, val request: ConvertRequest, val audio: Uri? = null) : MediaStep
    data class Saved(val output: PublishedFile) : MediaStep
    data class Failed(val message: Int) : MediaStep
}

/** Resolve the currently published URI on demand; never download the original URL again. */
@Composable
internal fun MediaTools(fileName: String, target: suspend () -> String?) {
    val context = LocalContext.current
    var step by remember { mutableStateOf<MediaStep?>(null) }
    TextButton(enabled = step == null, onClick = { step = MediaStep.Inspect }) {
        Text(stringResource(com.powerfast.media.R.string.pf_media_info_title))
    }
    val current = step ?: return
    val api = remember { Media.api(context) }
    val close = { step = null }
    when (current) {
        MediaStep.Inspect, is MediaStep.CheckAudio, is MediaStep.Export -> {
            var publishing by remember(current) { mutableStateOf(false) }
            LaunchedEffect(current) {
                try {
                    step = if (current is MediaStep.Export) {
                        val output = exportCopy(context.applicationContext, api, current, fileName) { publishing = true }
                        MediaStep.Saved(output)
                    } else if (current is MediaStep.CheckAudio) {
                        val video = current.source.info
                        val audio = api.inspect(current.audio)
                        val plan = api.planner.merge(video, audio)
                        val videoMs = video.durationMs
                        val audioMs = audio.durationMs
                        val mismatch = videoMs != null && audioMs != null &&
                            kotlin.math.abs(videoMs - audioMs) > maxOf(2000.0, maxOf(videoMs, audioMs) * 0.05)
                        MediaStep.Merge(current.source, current.audio, plan, mismatch)
                    } else {
                        val value = requireNotNull(target())
                        val uri = if (value.startsWith('/')) Uri.fromFile(File(value)) else Uri.parse(value)
                        require(uri.scheme == "content" || uri.scheme == "file")
                        MediaStep.Info(uri, api.inspect(uri))
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    step = MediaStep.Failed(if (current is MediaStep.Export) R.string.media_tools_failure else R.string.open_unavailable)
                }
            }
            val label = when {
                publishing -> R.string.media_tools_publish
                current is MediaStep.Export -> R.string.media_tools_convert
                else -> R.string.media_tools_inspect
            }
            AlertDialog(
                onDismissRequest = { if (!publishing) close() },
                text = { Column { Text(stringResource(label)); LinearProgressIndicator() } },
                confirmButton = {
                    if (!publishing) TextButton(onClick = close) { Text(stringResource(R.string.action_cancel)) }
                },
            )
        }
        is MediaStep.Info -> {
            val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null && step == current) step = MediaStep.CheckAudio(current, uri)
            }
            MediaInfoSheet(
                current.info, fileName, close,
                onConvert = { step = MediaStep.Options(current) },
                onMerge = {
                    try {
                        picker.launch(arrayOf("audio/*"))
                    } catch (_: android.content.ActivityNotFoundException) {
                        Platform.toast(context, context.getString(R.string.no_app_to_open))
                    }
                },
            )
        }
        is MediaStep.Merge -> AlertDialog(
            onDismissRequest = { step = current.source },
            text = {
                Column {
                    if (current.plan.possible) {
                        Text(stringResource(R.string.media_tools_merge, current.plan.container?.extension.orEmpty()))
                        if (current.durationMismatch) Text(stringResource(R.string.media_tools_duration_mismatch))
                    } else {
                        Text(refusalText(current.plan))
                    }
                }
            },
            confirmButton = {
                if (current.plan.possible) TextButton(onClick = {
                    val request = ConvertRequest(MediaOperation.MERGE, current.plan)
                    step = MediaStep.Export(current.source.uri, request, current.audio)
                }) { Text(stringResource(com.powerfast.media.R.string.pf_media_action_start)) }
            },
            dismissButton = {
                TextButton(onClick = { step = current.source }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
        is MediaStep.Options -> ConvertDialog(
            current.source.info, api.planner,
            onStart = { step = MediaStep.Export(current.source.uri, it) },
            onDismiss = { step = current.source },
            showExistsPolicy = false, // The shared publisher always writes a new copy, renaming collisions.
        )
        is MediaStep.Saved -> AlertDialog(
            onDismissRequest = close,
            text = { Text(stringResource(R.string.media_tools_saved, current.output.name)) },
            confirmButton = {
                TextButton(onClick = {
                    close()
                    Platform.openFile(context, current.output.uri, null)
                }) { Text(stringResource(R.string.action_open)) }
            },
            dismissButton = { TextButton(onClick = close) { Text(stringResource(R.string.action_close)) } },
        )
        is MediaStep.Failed -> AlertDialog(
            onDismissRequest = close,
            text = { Text(stringResource(current.message)) },
            confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.action_close)) } },
        )
    }
}

private suspend fun exportCopy(
    context: Context,
    api: MediaApi,
    export: MediaStep.Export,
    name: String,
    onPublishing: () -> Unit,
): PublishedFile = ForegroundMergeHost(context).run(name) {
    withContext(Dispatchers.IO) {
        val directory = Files.createTempDirectory(context.cacheDir.toPath(), "media-").toFile()
        try {
            fun stage(uri: Uri, fileName: String): File {
                val file = File(directory, fileName)
                requireNotNull(context.contentResolver.openInputStream(uri)).use { source ->
                    file.outputStream().use { out ->
                        val buffer = ByteArray(128 * 1024)
                        while (true) {
                            ensureActive()
                            val count = source.read(buffer)
                            if (count < 0) break
                            out.write(buffer, 0, count)
                        }
                    }
                }
                return file
            }
            val input = stage(export.uri, "source")
            val target = OutputTarget(directory, name.substringBeforeLast('.') + "-export")
            val request = export.request
            val result = when (request.operation) {
                MediaOperation.REMUX -> api.remux(input, target)
                MediaOperation.EXTRACT_AUDIO -> api.extractAudio(input, target, request.audioTrackIndex)
                MediaOperation.EXTRACT_VIDEO -> api.extractVideo(input, target)
                MediaOperation.TRIM -> api.trim(input, request.startMs, request.endMs, target)
                MediaOperation.TRANSCODE -> api.transcode(input, target, requireNotNull(request.transcode), userRequested = true)
                MediaOperation.MERGE -> api.merge(input, stage(requireNotNull(export.audio), "audio"), target)
            }
            check(result is MediaResult.Done)
            withContext(Dispatchers.Main.immediate) { onPublishing() }
            DownloadsShared.publish(context, result.file, result.file.name, result.plan.container?.mime)
        } finally {
            directory.deleteRecursively()
        }
    }
}
