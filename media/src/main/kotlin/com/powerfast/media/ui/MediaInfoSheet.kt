package com.powerfast.media.ui

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.powerfast.media.R
import com.powerfast.media.core.IntegrityCode
import com.powerfast.media.core.MediaInfo
import com.powerfast.media.core.ProtectionStatus
import com.powerfast.media.core.TrackInfo
import com.powerfast.media.core.TrackType
import java.util.Locale

/** Unicode isolate so codec names, sizes and times keep their order inside Arabic text (RTL). */
internal fun ltr(s: String) = "⁦$s⁩"

internal fun clock(ms: Long): String {
    val s = ms / 1000
    return if (s >= 3600) String.format(Locale.US, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) else String.format(Locale.US, "%d:%02d", s / 60, s % 60)
}

@Composable
internal fun integrityText(code: IntegrityCode): String = stringResource(
    when (code) {
        IntegrityCode.TRUNCATED -> R.string.pf_media_warn_truncated
        IntegrityCode.MOOV_MISSING -> R.string.pf_media_warn_moov_missing
        IntegrityCode.DURATION_MISMATCH -> R.string.pf_media_warn_duration_mismatch
        IntegrityCode.DURATION_UNKNOWN -> R.string.pf_media_warn_duration_unknown
        IntegrityCode.MALFORMED -> R.string.pf_media_warn_malformed
        IntegrityCode.NO_TRACKS -> R.string.pf_media_warn_no_tracks
        IntegrityCode.NO_END_MARKER -> R.string.pf_media_warn_no_end_marker
        IntegrityCode.INDEX_MISSING -> R.string.pf_media_warn_index_missing
        IntegrityCode.SIZE_UNKNOWN -> R.string.pf_media_warn_size_unknown
    },
)

@Composable
internal fun protectionText(info: MediaInfo): String {
    val what = ltr((info.protection.drmSystems + info.protection.schemes).joinToString(", ").ifEmpty { "—" })
    return when (info.protection.status) {
        ProtectionStatus.NONE_DETECTED -> stringResource(R.string.pf_media_protection_none)
        ProtectionStatus.ENCRYPTED -> stringResource(R.string.pf_media_protection_encrypted, what)
        ProtectionStatus.DRM_SIGNALLED -> stringResource(R.string.pf_media_protection_drm, what)
    }
}

/** "Media info" bottom sheet. [onConvert] null hides the convert button (for example for protected files). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaInfoSheet(info: MediaInfo, fileName: String, onDismiss: () -> Unit, onConvert: (() -> Unit)? = null, onMerge: (() -> Unit)? = null) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        MediaInfoContent(info, fileName, onDismiss, onConvert, onMerge)
    }
}

@Composable
private fun Section(title: String) {
    Spacer(Modifier.height(12.dp))
    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.semantics { heading() })
    Spacer(Modifier.height(4.dp))
}

/** One label/value line, read by TalkBack as a single phrase. */
@Composable
private fun Fact(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp).semantics(mergeDescendants = true) { contentDescription = "$label: $value" }, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.padding(horizontal = 8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun trackSummary(t: TrackInfo): String {
    val parts = ArrayList<String>()
    parts += ltr(listOfNotNull(t.codec.takeIf { it != "unknown" } ?: t.codecTag, t.profile).joinToString(" "))
    if (t.width != null && t.height != null) parts += ltr("${t.width}×${t.height}")
    t.frameRate?.let { parts += stringResource(R.string.pf_media_fps, ltr(String.format(Locale.US, "%.3f", it).trimEnd('0').trimEnd('.'))) }
    t.channels?.let { parts += when (it) { 1 -> stringResource(R.string.pf_media_channels_mono); 2 -> stringResource(R.string.pf_media_channels_stereo); else -> stringResource(R.string.pf_media_channels_n, it) } }
    t.sampleRate?.let { parts += stringResource(R.string.pf_media_hz, it) }
    t.bitDepth?.let { parts += stringResource(R.string.pf_media_bits, it) }
    t.bitrate?.let { parts += stringResource(R.string.pf_media_kbps, (it / 1000).toInt()) }
    t.language?.let { parts += stringResource(R.string.pf_media_language, ltr(Locale.forLanguageTag(it).displayLanguage.ifEmpty { it })) }
    if (t.isDefault == true && t.type != TrackType.VIDEO) parts += stringResource(R.string.pf_media_default)
    if (t.isForced == true) parts += stringResource(R.string.pf_media_forced)
    if (t.encrypted) parts += stringResource(R.string.pf_media_encrypted)
    t.title?.let { parts += it }
    return parts.joinToString(" · ")
}

@Composable
private fun Tracks(title: String, tracks: List<TrackInfo>) {
    if (tracks.isEmpty()) return
    Section(title)
    tracks.forEachIndexed { i, t ->
        val label = stringResource(R.string.pf_media_track_n, i + 1)
        val summary = trackSummary(t)
        Column(Modifier.fillMaxWidth().padding(vertical = 3.dp).semantics(mergeDescendants = true) { contentDescription = "$label: $summary" }) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(summary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun MediaInfoContent(info: MediaInfo, fileName: String, onDismiss: () -> Unit, onConvert: (() -> Unit)? = null, onMerge: (() -> Unit)? = null) {
    val context = LocalContext.current
    val unknown = stringResource(R.string.pf_media_unknown)
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Text(stringResource(R.string.pf_media_info_title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Text(ltr(fileName), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))

        val container = buildString {
            append(ltr(info.container.label))
            if (info.fragmented) append(" · ").append(stringResource(R.string.pf_media_fragmented))
        }
        Fact(stringResource(R.string.pf_media_container), if (info.container.formatId == null) unknown else container)
        val duration = info.durationMs?.let { ltr(clock(it)) }
        Fact(stringResource(R.string.pf_media_duration), when {
            duration == null -> unknown
            info.durationEstimated -> stringResource(R.string.pf_media_duration_estimated, duration)
            else -> duration
        })
        info.sizeBytes?.let { Fact(stringResource(R.string.pf_media_size), ltr(Formatter.formatShortFileSize(context, it))) }
        info.bitrate?.let { Fact(stringResource(R.string.pf_media_bitrate), stringResource(R.string.pf_media_kbps, (it / 1000).toInt())) }

        Tracks(stringResource(R.string.pf_media_tracks_video), info.video)
        Tracks(stringResource(R.string.pf_media_tracks_audio), info.audio)
        Tracks(stringResource(R.string.pf_media_tracks_subtitle), info.subtitles)
        Tracks(stringResource(R.string.pf_media_tracks_other), info.tracks.filter { it.type == TrackType.OTHER })

        if (info.tags.isNotEmpty()) {
            Section(stringResource(R.string.pf_media_tags))
            info.tags.entries.take(20).forEach { (k, v) -> Fact(ltr(k), v.take(200)) }
        }
        if (info.chapters.isNotEmpty()) {
            Section(stringResource(R.string.pf_media_chapters))
            info.chapters.take(100).forEachIndexed { i, c -> Fact(c.title ?: stringResource(R.string.pf_media_chapter_untitled, i + 1), ltr(clock(c.startMs))) }
        }

        Section(stringResource(R.string.pf_media_protection))
        Text(protectionText(info), style = MaterialTheme.typography.bodyMedium, color = if (info.protection.isProtected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)

        Section(stringResource(R.string.pf_media_integrity))
        if (info.warnings.isEmpty()) Text(stringResource(R.string.pf_media_integrity_ok), style = MaterialTheme.typography.bodyMedium)
        info.warnings.map { it.code }.distinct().forEach { code ->
            Text("• " + integrityText(code), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 2.dp))
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        if (onMerge != null && !info.protection.isProtected && info.video.isNotEmpty()) {
            OutlinedButton(onClick = onMerge, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.pf_media_choose_audio))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, androidx.compose.ui.Alignment.End)) {
            OutlinedButton(onClick = onDismiss) { Text(stringResource(R.string.pf_media_action_close)) }
            if (onConvert != null && !info.protection.isProtected) Button(onClick = onConvert) { Text(stringResource(R.string.pf_media_action_convert)) }
        }
    }
}
