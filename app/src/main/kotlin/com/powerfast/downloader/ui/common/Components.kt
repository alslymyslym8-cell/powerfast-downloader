package com.powerfast.downloader.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.theme.LocalExtraColors
import com.powerfast.model.DownloadItem
import com.powerfast.model.SegmentView

/** State chip: icon + text + colour (colour is never the only signal, NFR-A11Y-04). */
@Composable
fun StateChip(item: DownloadItem, modifier: Modifier = Modifier) {
    val (container, content) = toneColors(item.state.tone())
    Surface(color = container, contentColor = content, shape = RoundedCornerShape(8.dp), modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Icon(item.state.icon(), contentDescription = null, modifier = Modifier.size(16.dp))
            Text(stateLabel(item), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun toneColors(tone: Tone): Pair<Color, Color> {
    val c = MaterialTheme.colorScheme
    val x = LocalExtraColors.current
    return when (tone) {
        Tone.ACTIVE -> c.primaryContainer to c.onPrimaryContainer
        Tone.DONE -> x.successContainer to x.onSuccessContainer
        Tone.ERROR -> c.errorContainer to c.onErrorContainer
        Tone.WAIT -> x.warningContainer to x.onWarningContainer
        Tone.NEUTRAL -> c.surfaceVariant to c.onSurfaceVariant
    }
}

/** Small neutral badge (network rule, resumable…). */
@Composable
fun Badge(text: String, icon: ImageVector? = null) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurfaceVariant, shape = RoundedCornerShape(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp))
            Text(text, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun isRtlText(text: String): Boolean {
    for (ch in text) {
        when (Character.getDirectionality(ch)) {
            Character.DIRECTIONALITY_RIGHT_TO_LEFT, Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC -> return true
            Character.DIRECTIONALITY_LEFT_TO_RIGHT -> return false
        }
    }
    return false
}

/**
 * File name with the extension always visible: long names are cut in the middle, not at the end
 * (UI spec §6 rule 5). Direction follows the name itself, not the UI language.
 */
@Composable
fun FileNameText(name: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.titleSmall, singleLine: Boolean = true) {
    val dot = name.lastIndexOf('.')
    val hasExt = singleLine && dot > 0 && name.length - dot in 2..9
    val direction = if (isRtlText(name)) LayoutDirection.Rtl else LayoutDirection.Ltr
    if (!hasExt) {
        Text(
            name, style = style.copy(textDirection = TextDirection.Content), modifier = modifier,
            maxLines = if (singleLine) 1 else Int.MAX_VALUE, overflow = TextOverflow.Ellipsis,
        )
        return
    }
    val outer = LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Row(modifier = modifier.clearAndSetSemantics { contentDescription = name }) {
            CompositionLocalProvider(LocalLayoutDirection provides outer) {
                Text(
                    name.substring(0, dot), style = style.copy(textDirection = TextDirection.Content),
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false),
                )
                Text(name.substring(dot), style = style.copy(textDirection = TextDirection.Content), maxLines = 1)
            }
        }
    }
}

fun fileTypeIcon(mime: String?, name: String): ImageVector {
    val ext = name.substringAfterLast('.', "").lowercase()
    return when {
        mime?.startsWith("video/") == true || ext in setOf("mp4", "mkv", "webm", "avi", "mov", "ts") -> Icons.Filled.Movie
        mime?.startsWith("audio/") == true || ext in setOf("mp3", "aac", "m4a", "ogg", "flac", "wav", "opus") -> Icons.Filled.MusicNote
        mime?.startsWith("image/") == true -> Icons.Filled.Image
        ext == "pdf" -> Icons.Filled.PictureAsPdf
        ext == "apk" -> Icons.Filled.Android
        ext in setOf("iso", "img", "dmg") -> Icons.Filled.Album
        ext in setOf("zip", "rar", "7z", "gz", "tar", "xz", "bz2", "tgz") -> Icons.Filled.Archive
        mime?.startsWith("text/") == true || ext in setOf("txt", "csv", "doc", "docx", "odt", "epub") -> Icons.Filled.Description
        else -> Icons.AutoMirrored.Filled.InsertDriveFile
    }
}

/** Thin per-segment bar under a row: one slice per part, filled by its committed bytes. Mirrors in RTL. */
@Composable
fun SegmentMiniBar(item: DownloadItem, modifier: Modifier = Modifier) {
    val total = item.totalBytes ?: return
    if (item.segments.size < 2 || total <= 0) return
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val fill = MaterialTheme.colorScheme.primary
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val segments = item.segments
    Canvas(modifier.fillMaxWidth().height(4.dp)) {
        val gap = 1.dp.toPx()
        segments.forEach { seg ->
            val len = (seg.end - seg.start + 1).coerceAtLeast(1)
            val x0 = size.width * seg.start / total
            val w = (size.width * len / total - gap).coerceAtLeast(1f)
            val f = (seg.committed.toFloat() / len).coerceIn(0f, 1f)
            val left = if (rtl) size.width - x0 - w else x0
            drawRect(track, topLeft = Offset(left, 0f), size = Size(w, size.height))
            val fw = w * f
            val fillLeft = if (rtl) left + w - fw else left
            if (fw > 0f) drawRect(fill, topLeft = Offset(fillLeft, 0f), size = Size(fw, size.height))
        }
    }
}

/** Details segment map: one labelled cell per part (ADM-style thread view). */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun SegmentMap(segments: List<SegmentView>) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        segments.forEach { seg ->
            val len = (seg.end - seg.start + 1).coerceAtLeast(1)
            val f = (seg.committed.toFloat() / len).coerceIn(0f, 1f)
            val pct = (f * 100).toInt()
            val label = stringResource(R.string.details_segment_row, Fmt.num(seg.index + 1), Fmt.num(pct))
            val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            Box(
                modifier = Modifier
                    .widthIn(min = 56.dp)
                    .heightIn(min = 32.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(6.dp))
                    .drawBehind {
                        val w = size.width * f
                        drawRoundRect(
                            fillColor,
                            topLeft = Offset(if (rtl) size.width - w else 0f, 0f),
                            size = Size(w, size.height),
                            cornerRadius = CornerRadius(6.dp.toPx()),
                        )
                    }
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "${seg.index + 1} · $pct%",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(top = 16.dp, bottom = 4.dp).semantics { heading() },
    )
}

/** Radio-list dialog for one-of-N settings. */
@Composable
fun <T> ChoiceDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.selectableGroup().verticalScroll(rememberScrollState())) {
                options.forEach { (value, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(selected = value == selected, role = Role.RadioButton, onClick = { onSelect(value); onDismiss() }),
                    ) {
                        RadioButton(selected = value == selected, onClick = null)
                        Text(label, modifier = Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** One text field dialog; [validate] returns an error text or null. */
@Composable
fun TextInputDialog(
    title: String,
    initial: String,
    label: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    hint: String? = null,
    note: String? = null,
    ltr: Boolean = false,
    keyboardNumber: Boolean = false,
    validate: (String) -> String? = { null },
    singleLine: Boolean = true,
) {
    var value by rememberSaveable { mutableStateOf(initial) }
    val error = remember(value) { validate(value) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, modifier = Modifier.semantics { heading() }) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text(label) },
                    placeholder = hint?.let { { Text(it) } },
                    singleLine = singleLine,
                    minLines = if (singleLine) 1 else 3,
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } },
                    textStyle = if (ltr) MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr) else MaterialTheme.typography.bodyLarge,
                    keyboardOptions = if (keyboardNumber) {
                        androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    } else androidx.compose.foundation.text.KeyboardOptions.Default,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(value.trim()); onDismiss() }, enabled = error == null) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
