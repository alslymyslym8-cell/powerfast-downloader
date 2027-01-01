package com.powerfast.media.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.powerfast.media.ExistsPolicy
import com.powerfast.media.R
import com.powerfast.media.core.MediaInfo
import com.powerfast.media.core.plan.MediaOperation
import com.powerfast.media.core.plan.MediaPlanner
import com.powerfast.media.core.plan.OperationPlan
import com.powerfast.media.core.plan.PlanAction
import com.powerfast.media.core.plan.PlanReason
import com.powerfast.media.core.plan.TranscodeTarget

/** What the user chose in [ConvertDialog]; the caller passes it to the matching [com.powerfast.media.MediaApi] function. */
data class ConvertRequest(
    val operation: MediaOperation,
    val plan: OperationPlan,
    val audioTrackIndex: Int? = null,
    val startMs: Long = 0,
    val endMs: Long = 0,
    val transcode: TranscodeTarget? = null,
    val existsPolicy: ExistsPolicy = ExistsPolicy.RENAME,
)

@Composable
internal fun reasonText(reason: PlanReason): String = stringResource(
    when (reason) {
        PlanReason.OK -> R.string.pf_media_selected
        PlanReason.PROTECTED -> R.string.pf_media_reason_protected
        PlanReason.SOURCE_NOT_READABLE -> R.string.pf_media_reason_not_readable
        PlanReason.NO_SUITABLE_TRACK -> R.string.pf_media_reason_no_track
        PlanReason.NO_DEVICE_MUXER -> R.string.pf_media_reason_no_muxer
        PlanReason.TRANSCODE_NOT_REQUESTED -> R.string.pf_media_reason_transcode_not_requested
        PlanReason.NO_DEVICE_CODEC -> R.string.pf_media_reason_no_codec
        PlanReason.INVALID_RANGE -> R.string.pf_media_reason_invalid_range
    },
)

/** Second line of an option: what it will write, or why it cannot run, with the Directive §22 status. */
@Composable
private fun planText(plan: OperationPlan): String {
    val container = plan.container
    if (plan.possible && container != null) {
        val out = ltr(".${container.extension}")
        val first = stringResource(if (plan.action == PlanAction.TRANSCODE) R.string.pf_media_plan_transcode else R.string.pf_media_plan_copy, out)
        return if (plan.droppedTracks.isEmpty()) first else first + "\n" + stringResource(R.string.pf_media_plan_dropped, plan.droppedTracks.size)
    }
    return reasonText(plan.reason) + "\n" + stringResource(R.string.pf_media_status, ltr("«${plan.status.label}»"))
}

private fun seconds(text: String): Long? = text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0 }?.let { (it * 1000).toLong() }

/**
 * "Convert / Extract" dialog (ConvertDialog artboard: B-0526 remux, B-0527 transcode, FDM-0152
 * destination-exists policy). Every option shows beforehand what it would write; an option that
 * cannot run is disabled and says why. Transcoding stays disabled until the user ticks the
 * explicit request.
 */
@Composable
fun ConvertDialog(info: MediaInfo, planner: MediaPlanner, onStart: (ConvertRequest) -> Unit, onDismiss: () -> Unit, transcodeTarget: TranscodeTarget = TranscodeTarget(), showExistsPolicy: Boolean = true) {
    var operation by remember { mutableStateOf(MediaOperation.REMUX) }
    var audioTrack by remember { mutableStateOf(info.audio.firstOrNull { it.isDefault != false }?.index ?: info.audio.firstOrNull()?.index) }
    var startText by remember { mutableStateOf("0") }
    var endText by remember { mutableStateOf(((info.durationMs ?: 0) / 1000).toString()) }
    var transcodeAsked by remember { mutableStateOf(false) }
    var exists by remember { mutableStateOf(ExistsPolicy.RENAME) }

    val startMs = seconds(startText) ?: -1
    val endMs = seconds(endText) ?: -1
    val plans: Map<MediaOperation, OperationPlan> = mapOf(
        MediaOperation.REMUX to planner.remux(info),
        MediaOperation.EXTRACT_AUDIO to planner.extractAudio(info, audioTrack),
        MediaOperation.EXTRACT_VIDEO to planner.extractVideo(info),
        MediaOperation.TRIM to planner.trim(info, startMs, endMs),
        MediaOperation.TRANSCODE to planner.transcode(info, transcodeTarget, userRequested = transcodeAsked),
    )
    val labels = mapOf(
        MediaOperation.REMUX to R.string.pf_media_op_remux, MediaOperation.EXTRACT_AUDIO to R.string.pf_media_op_extract_audio,
        MediaOperation.EXTRACT_VIDEO to R.string.pf_media_op_extract_video, MediaOperation.TRIM to R.string.pf_media_op_trim, MediaOperation.TRANSCODE to R.string.pf_media_op_transcode,
    )
    val chosen = plans.getValue(operation)
    val selectedText = stringResource(R.string.pf_media_selected)
    val unavailableText = stringResource(R.string.pf_media_not_available)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pf_media_convert_title), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.pf_media_convert_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Column(Modifier.selectableGroup()) {
                    for ((op, plan) in plans) {
                        // Transcode and trim stay selectable while "not possible", so the user can tick the request or fix the range.
                        val enabled = plan.possible || (op == MediaOperation.TRANSCODE && plan.reason == PlanReason.TRANSCODE_NOT_REQUESTED) || (op == MediaOperation.TRIM && plan.reason == PlanReason.INVALID_RANGE)
                        Row(
                            Modifier.fillMaxWidth()
                                .selectable(selected = operation == op, enabled = enabled, role = Role.RadioButton, onClick = { operation = op })
                                .semantics { stateDescription = if (!enabled) unavailableText else if (operation == op) selectedText else "" }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = operation == op, onClick = null, enabled = enabled)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(stringResource(labels.getValue(op)), style = MaterialTheme.typography.bodyLarge, color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(planText(plan), style = MaterialTheme.typography.bodySmall, color = if (plan.possible) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                if (operation == MediaOperation.EXTRACT_AUDIO && info.audio.size > 1) {
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.pf_media_audio_track), style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
                    Column(Modifier.selectableGroup()) {
                        info.audio.forEachIndexed { i, t ->
                            Row(Modifier.fillMaxWidth().selectable(selected = audioTrack == t.index, role = Role.RadioButton, onClick = { audioTrack = t.index }).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = audioTrack == t.index, onClick = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.pf_media_track_n, i + 1) + " · " + ltr(listOfNotNull(t.codec, t.language).joinToString(" ")), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                if (operation == MediaOperation.TRIM) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(startText, { startText = it }, Modifier.weight(1f), label = { Text(stringResource(R.string.pf_media_trim_start)) }, singleLine = true,
                            isError = seconds(startText) == null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        OutlinedTextField(endText, { endText = it }, Modifier.weight(1f), label = { Text(stringResource(R.string.pf_media_trim_end)) }, singleLine = true,
                            isError = seconds(endText) == null || chosen.reason == PlanReason.INVALID_RANGE, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    }
                    Text(stringResource(R.string.pf_media_trim_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (operation == MediaOperation.TRANSCODE) {
                    Row(Modifier.fillMaxWidth().toggleable(value = transcodeAsked, role = Role.Checkbox, onValueChange = { transcodeAsked = it }).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = transcodeAsked, onCheckedChange = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.pf_media_transcode_confirm), style = MaterialTheme.typography.bodyMedium)
                    }
                }

                if (showExistsPolicy) {
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.pf_media_exists_label), style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
                    Column(Modifier.selectableGroup()) {
                        for ((policy, label) in listOf(ExistsPolicy.RENAME to R.string.pf_media_exists_rename, ExistsPolicy.OVERWRITE to R.string.pf_media_exists_overwrite, ExistsPolicy.SKIP to R.string.pf_media_exists_skip)) {
                            Row(Modifier.fillMaxWidth().selectable(selected = exists == policy, role = Role.RadioButton, onClick = { exists = policy }).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = exists == policy, onClick = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(label), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = chosen.possible,
                onClick = {
                    onStart(ConvertRequest(operation, chosen, audioTrack.takeIf { operation == MediaOperation.EXTRACT_AUDIO }, startMs.coerceAtLeast(0), endMs.coerceAtLeast(0),
                        transcodeTarget.takeIf { operation == MediaOperation.TRANSCODE }, exists))
                },
            ) { Text(stringResource(R.string.pf_media_action_start)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.pf_media_action_cancel)) } },
    )
}

/** "Convert failed" dialog (FDM-0153): the files that could not be converted, each with its reason. */
@Composable
fun ConvertFailedDialog(failures: List<Pair<String, String>>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pf_media_failed_title), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.pf_media_failed_intro), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                for ((name, reason) in failures) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).semantics(mergeDescendants = true) {}) {
                        Text(ltr(name), style = MaterialTheme.typography.bodyMedium)
                        Text(reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.pf_media_action_ok)) } },
    )
}

/** Localised sentence for a refused plan, for the caller's own messages and for [ConvertFailedDialog]. */
@Composable
fun refusalText(plan: OperationPlan): String = reasonText(plan.reason)
