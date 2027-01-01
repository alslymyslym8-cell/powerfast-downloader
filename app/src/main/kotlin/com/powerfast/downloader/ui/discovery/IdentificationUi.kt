package com.powerfast.downloader.ui.discovery

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.MainActivity
import com.powerfast.downloader.R
import com.powerfast.downloader.integration.StreamHandoff
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.theme.LocalExtraColors
import com.powerfast.model.DownloadItem
import com.powerfast.model.Identification

/** Pure mapping of an [Identification] to what the UI shows (JVM-tested in IdentificationLogicTest). */
object IdentificationLogic {
    enum class Kind { VIDEO, AUDIO, IMAGE, DOCUMENT, ARCHIVE, APP, STREAM, OTHER }
    enum class Confidence { IDENTIFIED, PROBABLE, UNKNOWN }

    fun kind(i: Identification): Kind = when {
        i.streamManifest || i.category == "streaming-manifest" -> Kind.STREAM
        else -> when (i.category?.lowercase()) {
            "video" -> Kind.VIDEO
            "audio" -> Kind.AUDIO
            "image", "camera-raw" -> Kind.IMAGE
            "document", "ebook" -> Kind.DOCUMENT
            "archive", "disk-image" -> Kind.ARCHIVE
            "installer", "executable" -> Kind.APP
            else -> Kind.OTHER
        }
    }

    fun confidence(i: Identification): Confidence = when (i.verdict) {
        Identification.IDENTIFIED -> Confidence.IDENTIFIED
        Identification.PROBABLE -> Confidence.PROBABLE
        else -> Confidence.UNKNOWN
    }

    /** "<kind> · <name>", e.g. "Video · MPEG-4 Part 14 (mp4)"; null when the type is unknown. */
    fun typeLabel(kindLabel: String, i: Identification): String? {
        val name = i.typeName ?: return null
        return "$kindLabel · $name" + (i.formatId?.let { " ($it)" } ?: "")
    }

    /** True when the add sheet should not offer "Download" (DRM / protected / authorization required only). */
    fun blocks(i: Identification?): Boolean = i?.blockedReason != null

    fun kindRes(k: Kind): Int = when (k) {
        Kind.VIDEO -> R.string.discovery_kind_video
        Kind.AUDIO -> R.string.discovery_kind_audio
        Kind.IMAGE -> R.string.discovery_kind_image
        Kind.DOCUMENT -> R.string.discovery_kind_document
        Kind.ARCHIVE -> R.string.discovery_kind_archive
        Kind.APP -> R.string.discovery_kind_app
        Kind.STREAM -> R.string.discovery_kind_stream
        Kind.OTHER -> R.string.discovery_kind_other
    }

    /** Opens the stream quality picker for a manifest (same hand-off as the browser bridge; headers stay in memory). */
    fun openStreamPicker(context: Context, url: String, headers: Map<String, String>, fileName: String?) {
        val token = StreamHandoff.put(StreamHandoff.Pending(url, headers, fileName))
        context.startActivity(
            Intent(context, MainActivity::class.java)
                .setAction(MainActivity.ACTION_PICK_STREAM)
                .putExtra(MainActivity.EXTRA_STREAM_TOKEN, token)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

/**
 * "Detected: <type> (<confidence>)" with support status, conflicts (HTML instead of file …), warnings and the
 * refusal reason. Test tags: discovery_detected, discovery_warning, discovery_conflict, discovery_blocked.
 */
@Composable
fun IdentificationLines(ident: Identification?, fallbackDetectedType: String? = null) {
    val extra = LocalExtraColors.current
    val i = ident ?: if (fallbackDetectedType != null) Identification(typeName = fallbackDetectedType, verdict = Identification.PROBABLE) else return
    val kindLabel = stringResource(IdentificationLogic.kindRes(IdentificationLogic.kind(i)))
    val type = IdentificationLogic.typeLabel(kindLabel, i)
    val conf = when (IdentificationLogic.confidence(i)) {
        IdentificationLogic.Confidence.IDENTIFIED -> stringResource(R.string.discovery_conf_identified, i.confidencePercent)
        IdentificationLogic.Confidence.PROBABLE -> stringResource(R.string.discovery_conf_probable, i.confidencePercent)
        IdentificationLogic.Confidence.UNKNOWN -> stringResource(R.string.discovery_conf_unknown)
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            if (type != null) stringResource(R.string.discovery_detected, type, conf) else stringResource(R.string.discovery_detected_unknown),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.testTag("discovery_detected").semantics(mergeDescendants = true) {},
        )
        i.supportStatus?.let {
            Text(stringResource(R.string.discovery_status, it), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (i.blockedReason != null) {
            Line(Icons.Filled.Block, stringResource(R.string.discovery_blocked, i.blockedReason!!), MaterialTheme.colorScheme.error, "discovery_blocked")
        }
        if (i.streamManifest) Line(Icons.Filled.Info, stringResource(R.string.discovery_stream), MaterialTheme.colorScheme.primary, "discovery_stream")
        if (i.htmlInsteadOfFile) Line(Icons.Filled.WarningAmber, stringResource(R.string.discovery_html_instead), MaterialTheme.colorScheme.error, "discovery_conflict")
        if (i.typeName == null && i.blockedReason == null && !i.streamManifest) {
            Line(Icons.Filled.WarningAmber, stringResource(R.string.discovery_unknown_warning), extra.onWarningContainer, "discovery_warning")
        }
        i.warning?.let { Line(Icons.Filled.WarningAmber, stringResource(R.string.discovery_warning, it), extra.onWarningContainer, "discovery_warning") }
        if (i.conflicts.isNotEmpty()) {
            Text(stringResource(R.string.discovery_conflicts), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            i.conflicts.forEach { c ->
                Text(
                    "• $c",
                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                    color = extra.onWarningContainer,
                    modifier = Modifier.testTag("discovery_conflict"),
                )
            }
        }
    }
}

@Composable
private fun Line(icon: ImageVector, text: String, tint: Color, tag: String) {
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.testTag(tag).semantics(mergeDescendants = true) {}) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(6.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = tint)
    }
}

/** Details screen: the identification recorded when the task was probed, and "Choose quality" for a stream manifest. */
@Composable
fun DetailsIdentification(item: DownloadItem) {
    val context = LocalContext.current
    val ident by produceState<Identification?>(null, item.id, item.state) {
        value = runCatching { AppGraph.api.identification(item.id) }.getOrNull()
    }
    val i = ident ?: return
    SectionTitle(stringResource(R.string.discovery_section))
    IdentificationLines(i)
    if (i.streamManifest) {
        OutlinedButton(
            onClick = { IdentificationLogic.openStreamPicker(context, item.url, item.headers, item.fileName) },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("discovery_choose_quality"),
        ) { Text(stringResource(R.string.discovery_choose_quality)) }
    }
}
