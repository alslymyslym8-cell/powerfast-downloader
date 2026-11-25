package com.powerfast.downloader.ui.inc3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.currentLocale
import com.powerfast.downloader.ui.common.info
import com.powerfast.downloader.ui.common.speedText
import com.powerfast.downloader.ui.theme.LocalExtraColors
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.WaitReason

/** What the "Why?" card says and offers for one waiting download. Pure, so the choice is tested on the JVM. */
enum class WhyKind { PORTAL, NO_NETWORK, WAIT_WIFI, LOW_SPACE, OUTSIDE_WINDOW, SCHEDULED, HOST_LIMIT, RETRYING, QUEUED, PAUSED_OTHER }

enum class WhyButton { START_NOW, FORCE_START, RESUME, CHANGE_RULE, STORAGE, OPEN_PAGE, RETRY_NOW }

object WhyLogic {
    fun kindOf(state: DownloadState, reason: WaitReason?): WhyKind = when {
        reason == WaitReason.CAPTIVE_PORTAL -> WhyKind.PORTAL
        reason == WaitReason.LOW_SPACE -> WhyKind.LOW_SPACE
        reason == WaitReason.OUTSIDE_WINDOW -> WhyKind.OUTSIDE_WINDOW
        reason == WaitReason.HOST_LIMIT && state == DownloadState.QUEUED -> WhyKind.HOST_LIMIT
        state == DownloadState.WAITING_NETWORK -> WhyKind.NO_NETWORK
        state == DownloadState.WAITING_WIFI -> WhyKind.WAIT_WIFI
        state == DownloadState.SCHEDULED -> WhyKind.SCHEDULED
        state == DownloadState.RETRYING -> WhyKind.RETRYING
        state == DownloadState.QUEUED -> WhyKind.QUEUED
        else -> WhyKind.PAUSED_OTHER
    }

    /** The first button is the main one. */
    fun buttonsFor(kind: WhyKind): List<WhyButton> = when (kind) {
        WhyKind.PORTAL -> listOf(WhyButton.OPEN_PAGE, WhyButton.RETRY_NOW)
        WhyKind.NO_NETWORK -> listOf(WhyButton.RETRY_NOW)
        WhyKind.WAIT_WIFI -> listOf(WhyButton.CHANGE_RULE)
        WhyKind.LOW_SPACE -> listOf(WhyButton.STORAGE, WhyButton.RESUME)
        WhyKind.OUTSIDE_WINDOW, WhyKind.SCHEDULED -> listOf(WhyButton.START_NOW)
        WhyKind.HOST_LIMIT, WhyKind.QUEUED -> listOf(WhyButton.FORCE_START)
        WhyKind.RETRYING -> listOf(WhyButton.RETRY_NOW)
        WhyKind.PAUSED_OTHER -> listOf(WhyButton.RESUME)
    }
}

/**
 * "Why?" for every waiting state (principle 4, N-087), with the wait reasons of increment 2: sign-in page,
 * low space, outside the daily window, per-host limit — and the action that gets the download moving.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WhyCardInc3(
    item: DownloadItem,
    onStartNow: () -> Unit,
    onForceStart: () -> Unit,
    onResume: () -> Unit,
    onEdit: () -> Unit,
    onStorage: () -> Unit,
    onOpenPage: () -> Unit,
) {
    val extra = LocalExtraColors.current
    val kind = WhyLogic.kindOf(item.state, item.waitReason)
    val locale = currentLocale()
    val scheduledAt = item.scheduledAtMillis
    val reason = when (kind) {
        WhyKind.PORTAL -> stringResource(R.string.r1a_wait_portal)
        WhyKind.NO_NETWORK -> stringResource(R.string.wait_reason_network)
        WhyKind.WAIT_WIFI -> stringResource(R.string.wait_reason_wifi)
        WhyKind.LOW_SPACE -> stringResource(R.string.r1a_wait_low_space)
        WhyKind.OUTSIDE_WINDOW -> stringResource(R.string.r1a_wait_window)
        WhyKind.SCHEDULED ->
            if (scheduledAt != null) stringResource(R.string.r1a_wait_scheduled_at, Fmt.isolate(Fmt.dateTime(scheduledAt, locale)))
            else stringResource(R.string.wait_reason_scheduled)
        WhyKind.HOST_LIMIT -> stringResource(R.string.r1a_wait_host_limit)
        WhyKind.RETRYING -> stringResource(R.string.wait_reason_retrying, stringResource(item.failure.info().title))
        WhyKind.QUEUED -> stringResource(R.string.wait_reason_queued)
        WhyKind.PAUSED_OTHER -> stringResource(R.string.r1a_wait_paused_engine)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = extra.warningContainer, contentColor = extra.onWarningContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.details_why), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            }
            Text(reason, style = MaterialTheme.typography.bodyMedium)
            if (item.startNowOverride) Text(stringResource(R.string.r1a_wait_override_on), style = MaterialTheme.typography.bodySmall)
            val detail = item.failureDetail
            if (detail != null && (kind == WhyKind.LOW_SPACE || kind == WhyKind.PORTAL)) {
                Text(detail, style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr))
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WhyLogic.buttonsFor(kind).forEachIndexed { index, b ->
                    val label = stringResource(
                        when (b) {
                            WhyButton.START_NOW -> R.string.action_start_now
                            WhyButton.FORCE_START -> R.string.r1a_menu_force_start
                            WhyButton.RESUME -> R.string.action_resume
                            WhyButton.CHANGE_RULE -> R.string.r1a_wait_change_rule
                            WhyButton.STORAGE -> R.string.err_action_storage
                            WhyButton.OPEN_PAGE -> R.string.err_action_open_page
                            WhyButton.RETRY_NOW -> R.string.r1a_wait_retry_now
                        },
                    )
                    val click: () -> Unit = when (b) {
                        WhyButton.START_NOW, WhyButton.RETRY_NOW -> onStartNow
                        WhyButton.FORCE_START -> onForceStart
                        WhyButton.RESUME -> onResume
                        WhyButton.CHANGE_RULE -> onEdit
                        WhyButton.STORAGE -> onStorage
                        WhyButton.OPEN_PAGE -> onOpenPage
                    }
                    if (index == 0) Button(onClick = click) { Text(label) } else OutlinedButton(onClick = click) { Text(label) }
                }
            }
            if (kind == WhyKind.OUTSIDE_WINDOW) Text(stringResource(R.string.r1a_wait_window_note), style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** More rows for the properties (ADM-0129, ADM-0152, ADM-0153, ADM-0156, ADM-0162, ADM-0167, ADM-0168). */
@Composable
fun ExtraProperties(item: DownloadItem) {
    val locale = currentLocale()
    val none = stringResource(R.string.value_none)
    val limit = item.speedLimitBytesPerSecond
    val started = item.startedAtMillis
    val scheduled = item.scheduledAtMillis
    val average = ListLogic.averageSpeed(item, System.currentTimeMillis())
    val rows: List<Triple<Int, String, Boolean>> = buildList {
        add(Triple(R.string.r1a_prop_category, stringResource(FileKind.of(item.fileName, item.mimeType).labelRes()), false))
        add(Triple(R.string.r1a_prop_speed_limit, if (limit != null) speedText(limit) else stringResource(R.string.settings_speed_unlimited), false))
        add(Triple(R.string.r1a_prop_average, if (average != null) speedText(average) else none, false))
        add(Triple(R.string.r1a_prop_upload, stringResource(R.string.r1a_prop_upload_none), false))
        add(Triple(R.string.r1a_prop_started, if (started != null) Fmt.dateTime(started, locale) else none, false))
        add(Triple(R.string.r1a_prop_scheduled, if (scheduled != null) Fmt.dateTime(scheduled, locale) else none, false))
        add(Triple(R.string.r1a_prop_user_agent, item.headers.entries.firstOrNull { it.key.equals("User-Agent", ignoreCase = true) }?.value ?: stringResource(R.string.r1a_prop_default), true))
        add(Triple(R.string.r1a_prop_proxy, item.proxyName ?: stringResource(R.string.r1a_prop_default), true))
        add(Triple(R.string.r1a_prop_mirrors, if (item.mirrors.isEmpty()) none else item.mirrors.joinToString("\n"), true))
    }
    Column {
        rows.forEach { (label, value, ltr) ->
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp).semantics(mergeDescendants = true) {}) {
                Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyMedium.copy(textDirection = if (ltr) TextDirection.Ltr else TextDirection.Content))
            }
            HorizontalDivider()
        }
    }
}
