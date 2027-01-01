package com.powerfast.streams.android.ui

import android.text.format.Formatter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.powerfast.streams.android.R
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.ProtectionClass
import com.powerfast.streams.model.Refusal
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamManifest
import com.powerfast.streams.model.StreamRendition
import com.powerfast.streams.model.StreamVariant
import com.powerfast.streams.plan.QualityPreference
import com.powerfast.streams.plan.QualitySelector
import java.net.URI
import java.util.Locale

/** What the user picked (FR-143 ADM-0097: only the selected streams are downloaded). */
data class QualityChoice(val variant: StreamVariant, val audio: StreamRendition?, val subtitles: List<StreamRendition>)

/** Wraps [QualityPickerContent] in a Material 3 modal bottom sheet (MediaChoice artboard). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QualityPickerSheet(
    manifest: StreamManifest?,
    refusal: Refusal?,
    onDownload: (QualityChoice) -> Unit,
    onDismiss: () -> Unit,
    showSubtitles: Boolean = true,
    preferredLanguages: List<String> = listOf(Locale.getDefault().language),
    /** Shown as "Try again" on a refusal that may pass on a second read (network, expired link, unreadable playlist). */
    onRetry: (() -> Unit)? = null,
    liveSourceHost: String? = null,
    onOpenLivePage: (() -> Unit)? = null,
    onSaveLiveClip: ((Int?) -> Unit)? = null,
    preparingClip: Boolean = false,
    /** More ways to get this stream, above the download button. */
    more: @Composable () -> Unit = {},
    /** Shown above the download button: where the file goes. */
    saveChoice: @Composable () -> Unit = {},
) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        QualityPickerContent(
            manifest, refusal, onDownload, onDismiss, showSubtitles, preferredLanguages, onRetry,
            liveSourceHost, onOpenLivePage, onSaveLiveClip, preparingClip, more, saveChoice,
        )
    }
}

/** Test tags for the emulator end-to-end tests (branch e2e-media). */
object QualityPickerTags {
    const val PICKER = "pf_quality_picker"
    const val REFUSAL = "pf_stream_refusal"
    const val REFUSAL_DETAIL = "pf_stream_refusal_detail"
    const val DOWNLOAD = "pf_stream_download"
}

/** Unicode isolate so codec and size strings keep their order inside Arabic text (RTL). */
private fun ltr(s: String) = "⁦$s⁩"

@Composable
fun refusalText(reason: RefusalReason): String = stringResource(
    when (reason) {
        RefusalReason.DRM_PROTECTED -> R.string.pf_streams_refused_drm
        RefusalReason.ENCRYPTION_NOT_ALLOWED -> R.string.pf_streams_refused_encryption
        RefusalReason.LIVE_NOT_SUPPORTED -> R.string.pf_streams_refused_live
        RefusalReason.UNSUPPORTED -> R.string.pf_streams_refused_unsupported
        RefusalReason.NOT_A_STREAM -> R.string.pf_streams_refused_not_stream
        RefusalReason.MALFORMED -> R.string.pf_streams_refused_malformed
        RefusalReason.AUTHENTICATION_REQUIRED -> R.string.pf_streams_refused_auth
        RefusalReason.LINK_EXPIRED -> R.string.pf_streams_refused_expired
        RefusalReason.DETECTED_ONLY -> R.string.pf_streams_refused_detected_only
        RefusalReason.NETWORK -> R.string.pf_streams_refused_network
    },
)

@Composable
fun protectionClassText(c: ProtectionClass): String = stringResource(
    when (c) {
        ProtectionClass.UNENCRYPTED -> R.string.pf_streams_class_unencrypted
        ProtectionClass.ENCRYPTED_AUTHORIZED_KEY -> R.string.pf_streams_class_authorized_key
        ProtectionClass.DRM_PROTECTED -> R.string.pf_streams_class_drm
        ProtectionClass.REQUIRES_LICENSE -> R.string.pf_streams_class_license
        ProtectionClass.AUTHENTICATION_REQUIRED -> R.string.pf_streams_class_auth
        ProtectionClass.UNSUPPORTED_ENCRYPTION -> R.string.pf_streams_class_unsupported
        ProtectionClass.UNKNOWN_PROTECTION -> R.string.pf_streams_class_unknown
    },
)

private fun durationText(sec: Double): String {
    val s = sec.toLong()
    return if (s >= 3600) String.format(Locale.getDefault(), "%d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60)
    else String.format(Locale.getDefault(), "%d:%02d", s / 60, s % 60)
}

@Composable
fun QualityPickerContent(
    manifest: StreamManifest?,
    refusal: Refusal?,
    onDownload: (QualityChoice) -> Unit,
    onDismiss: () -> Unit,
    showSubtitles: Boolean = true,
    preferredLanguages: List<String> = listOf(Locale.getDefault().language),
    onRetry: (() -> Unit)? = null,
    liveSourceHost: String? = null,
    onOpenLivePage: (() -> Unit)? = null,
    onSaveLiveClip: ((Int?) -> Unit)? = null,
    preparingClip: Boolean = false,
    /** More ways to get this stream, above the download button. */
    more: @Composable () -> Unit = {},
    /** Shown above the download button: where the file goes. */
    saveChoice: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxWidth().testTag(QualityPickerTags.PICKER).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Audit UI-9: a manifest without variants would crash on variants.first(); show it as malformed instead.
        val blocked = refusal ?: manifest?.refusal
            ?: if (manifest != null && manifest.variants.isEmpty()) Refusal(RefusalReason.MALFORMED, "no variants") else null
        if (manifest == null || blocked != null) {
            val live = blocked?.reason == RefusalReason.LIVE_NOT_SUPPORTED && manifest?.live == true
            if (live && manifest != null) {
                Text(
                    stringResource(R.string.pf_streams_live, manifest.protocol.name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() },
                )
                manifest.dvrWindowSec?.takeIf { it.isFinite() && it > 0 }?.let { seconds ->
                    Text(stringResource(R.string.pf_streams_live_window, ltr(durationText(seconds))))
                }
            } else {
                Text(stringResource(R.string.pf_streams_refused_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
            }
            if (live && manifest?.clipVariant != null && onSaveLiveClip != null) {
                Text(stringResource(R.string.pf_streams_clip_note), modifier = Modifier.testTag(QualityPickerTags.REFUSAL))
                var maxSeconds by remember(manifest) { mutableStateOf(60) }
                Column(Modifier.selectableGroup()) {
                    for (limit in listOf(15, 30, 60, 300)) {
                        ChoiceRow(ltr(durationText(limit.toDouble())), null, null, maxSeconds == limit) {
                            if (!preparingClip) maxSeconds = limit
                        }
                    }
                }
                saveChoice()
                Button(onClick = { onSaveLiveClip(maxSeconds) }, enabled = !preparingClip, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(stringResource(if (preparingClip) R.string.pf_streams_clip_preparing else R.string.pf_streams_clip_save))
                }
                OutlinedButton(onClick = { onSaveLiveClip(null) }, enabled = !preparingClip, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.pf_record_start))
                }
            } else if (blocked != null) Text(refusalText(blocked.reason), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.testTag(QualityPickerTags.REFUSAL))
            // The technical cause (HTTP status, DNS / TLS / proxy error, parser finding): never a bare "could not be read".
            val detail = blocked?.takeUnless { live }?.let { r -> r.message.takeIf { it.isNotBlank() && it != r.reason.name } }
            detail?.let { msg ->
                Text(
                    stringResource(R.string.pf_streams_refusal_detail, ltr(msg.take(300))),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag(QualityPickerTags.REFUSAL_DETAIL),
                )
            }
            (blocked?.protection ?: manifest?.protection)?.takeIf { it.cls != ProtectionClass.UNENCRYPTED }?.let {
                Text(protectionClassText(it.cls) + (it.system?.let { s -> " · " + ltr(s) } ?: ""), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (live && onOpenLivePage != null && !liveSourceHost.isNullOrBlank()) {
                Button(onClick = onOpenLivePage, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.pf_streams_open_source, ltr(liveSourceHost)))
                }
            }
            val retryable = blocked == null || blocked.reason in RETRYABLE
            if (onRetry != null && retryable) {
                Button(onClick = onRetry, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.pf_streams_retry)) }
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.pf_streams_close)) }
            return@Column
        }

        val auto = remember(manifest) { QualitySelector.selectVariant(manifest.variants.filter { it.kind != MediaKind.AUDIO }, QualityPreference.Auto) }
        var selected by remember(manifest) { mutableStateOf(auto ?: manifest.variants.first()) }
        var audio by remember(manifest, selected) { mutableStateOf(QualitySelector.selectAudio(manifest, selected, preferredLanguages)) }
        val subtitleOptions = if (showSubtitles) manifest.subtitlesFor(selected).filter { it.language != null || it.name != null } else emptyList()
        var subs by remember(manifest, selected) { mutableStateOf(QualitySelector.selectSubtitles(manifest, selected, preferredLanguages).toSet()) }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.pf_streams_pick_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
            val host = runCatching { URI(manifest.sourceUrl).host }.getOrNull()
            val line = listOfNotNull(
                host?.let { stringResource(R.string.pf_streams_from, ltr(it)) },
                manifest.durationSec?.let { stringResource(R.string.pf_streams_duration, ltr(durationText(it))) },
            ).joinToString(" · ")
            if (line.isNotEmpty()) Text(line, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        fun sizeOf(v: StreamVariant): String? = v.estimatedBytes?.let { Formatter.formatShortFileSize(context, it) }

        val video = manifest.variants.filter { it.kind != MediaKind.AUDIO }
        val audioOnly = manifest.variants.filter { it.kind == MediaKind.AUDIO }
        val recommended = stringResource(R.string.pf_streams_recommended)
        val unknownSize = stringResource(R.string.pf_streams_size_unknown)

        if (video.isNotEmpty()) {
            Group(stringResource(R.string.pf_streams_group_video)) {
                video.forEach { v ->
                    ChoiceRow(
                        title = v.qualityLabel + if (v == auto) " · $recommended" else "",
                        detail = listOfNotNull(v.codecs?.let { ltr(it) }, v.frameRate?.let { ltr(String.format(Locale.ROOT, "%.0f fps", it)) }).joinToString(" · ").ifEmpty { null },
                        trailing = sizeOf(v)?.let { ltr(it) } ?: unknownSize,
                        selected = v == selected,
                        onClick = { selected = v },
                    )
                }
            }
        }
        if (audioOnly.isNotEmpty()) {
            Group(stringResource(R.string.pf_streams_group_audio_only)) {
                audioOnly.forEach { v ->
                    ChoiceRow(
                        title = ltr(v.codecs ?: v.qualityLabel),
                        detail = v.bandwidth?.let { ltr("${it / 1000} kbps") },
                        trailing = sizeOf(v)?.let { ltr(it) } ?: unknownSize,
                        selected = v == selected,
                        onClick = { selected = v },
                    )
                }
            }
        }
        val audioOptions = QualitySelectorAudioOptions(manifest, selected)
        if (audioOptions.size > 1) {
            val unknownLang = stringResource(R.string.pf_streams_language_unknown)
            Group(stringResource(R.string.pf_streams_group_audio_track)) {
                audioOptions.forEach { a ->
                    ChoiceRow(
                        title = a.name ?: a.language?.let { Locale.forLanguageTag(it).displayLanguage } ?: unknownLang,
                        detail = listOfNotNull(a.codecs?.let { ltr(it) }, a.channels?.let { ltr("$it ch") }).joinToString(" · ").ifEmpty { null },
                        trailing = null,
                        selected = a == audio,
                        onClick = { audio = a },
                    )
                }
            }
        }
        subtitleOptions.forEach { s ->
            val label = s.name ?: Locale.forLanguageTag(s.language ?: "").displayLanguage
            val checked = s in subs
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(value = checked, role = Role.Checkbox, onValueChange = { subs = if (it) subs + s else subs - s }),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = checked, onCheckedChange = null)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.pf_streams_subtitle_side_file, label), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text(stringResource(R.string.pf_streams_drm_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        saveChoice()
        val size = sizeOf(selected)
        more()
        Button(
            onClick = { onDownload(QualityChoice(selected, audio, subs.toList())) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(QualityPickerTags.DOWNLOAD),
        ) {
            Text(if (size != null) stringResource(R.string.pf_streams_download_size, ltr(size)) else stringResource(R.string.pf_streams_download))
        }
        OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.pf_streams_cancel)) }
    }
}

private val RETRYABLE = setOf(RefusalReason.NETWORK, RefusalReason.LINK_EXPIRED, RefusalReason.MALFORMED, RefusalReason.AUTHENTICATION_REQUIRED)

/** Audio renditions that are separate playlists (HLS) or representations (DASH) for [v]. */
private fun QualitySelectorAudioOptions(m: StreamManifest, v: StreamVariant): List<StreamRendition> =
    m.audioFor(v).filter { m.protocol == com.powerfast.streams.model.StreamProtocol.DASH || it.uri != null }

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        content()
    }
}

@Composable
private fun ChoiceRow(title: String, detail: String?, trailing: String?, selected: Boolean, onClick: () -> Unit) {
    val state = stringResource(if (selected) R.string.pf_streams_selected else R.string.pf_streams_not_selected)
    Surface(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = listOfNotNull(title, detail, trailing, state).joinToString(", ")
            },
    ) {
        Row(Modifier.heightIn(min = 56.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                if (detail != null) Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (trailing != null) Text(trailing, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
