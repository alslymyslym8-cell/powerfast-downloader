package com.powerfast.downloader.ui.common

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Downloading
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.powerfast.downloader.R
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.FailureKind
import com.powerfast.model.NetworkRule

enum class Tone { ACTIVE, DONE, ERROR, WAIT, NEUTRAL }

object States {
    val ACTIVE = setOf(DownloadState.RUNNING, DownloadState.PROBING, DownloadState.VERIFYING, DownloadState.RETRYING, DownloadState.QUEUED)
    val STOPPED = setOf(DownloadState.PAUSED, DownloadState.WAITING_NETWORK, DownloadState.WAITING_WIFI, DownloadState.SCHEDULED)
    val FAILED = setOf(DownloadState.FAILED, DownloadState.CANCELLED)
    val WAITING = setOf(DownloadState.WAITING_NETWORK, DownloadState.WAITING_WIFI, DownloadState.SCHEDULED, DownloadState.QUEUED, DownloadState.RETRYING)

    fun canPause(s: DownloadState) = s in setOf(
        DownloadState.QUEUED, DownloadState.PROBING, DownloadState.RUNNING, DownloadState.WAITING_NETWORK,
        DownloadState.WAITING_WIFI, DownloadState.SCHEDULED, DownloadState.RETRYING,
    )
    fun canResume(s: DownloadState) = s == DownloadState.PAUSED
    fun canStartNow(s: DownloadState) = s in setOf(DownloadState.WAITING_NETWORK, DownloadState.WAITING_WIFI, DownloadState.SCHEDULED)
    fun canRetry(s: DownloadState) = s in FAILED
}

fun DownloadState.tone(): Tone = when (this) {
    DownloadState.RUNNING, DownloadState.PROBING, DownloadState.VERIFYING -> Tone.ACTIVE
    DownloadState.COMPLETED -> Tone.DONE
    DownloadState.FAILED, DownloadState.CANCELLED -> Tone.ERROR
    DownloadState.QUEUED, DownloadState.WAITING_NETWORK, DownloadState.WAITING_WIFI, DownloadState.SCHEDULED, DownloadState.RETRYING -> Tone.WAIT
    DownloadState.PAUSED -> Tone.NEUTRAL
}

fun DownloadState.icon(): ImageVector = when (this) {
    DownloadState.QUEUED -> Icons.Filled.HourglassEmpty
    DownloadState.PROBING -> Icons.Filled.Sync
    DownloadState.RUNNING -> Icons.Filled.Downloading
    DownloadState.PAUSED -> Icons.Filled.Pause
    DownloadState.WAITING_NETWORK -> Icons.Filled.SignalWifiOff
    DownloadState.WAITING_WIFI -> Icons.Filled.Wifi
    DownloadState.SCHEDULED -> Icons.Filled.Schedule
    DownloadState.RETRYING -> Icons.Filled.Refresh
    DownloadState.VERIFYING -> Icons.Filled.VerifiedUser
    DownloadState.COMPLETED -> Icons.Filled.CheckCircle
    DownloadState.FAILED -> Icons.Filled.Error
    DownloadState.CANCELLED -> Icons.Filled.Block
}

@StringRes
fun DownloadState.labelRes(): Int = when (this) {
    DownloadState.QUEUED -> R.string.state_queued
    DownloadState.PROBING -> R.string.state_probing
    DownloadState.RUNNING -> R.string.state_running
    DownloadState.PAUSED -> R.string.state_paused
    DownloadState.WAITING_NETWORK -> R.string.state_waiting_network
    DownloadState.WAITING_WIFI -> R.string.state_waiting_wifi
    DownloadState.SCHEDULED -> R.string.state_scheduled
    DownloadState.RETRYING -> R.string.state_retrying
    DownloadState.VERIFYING -> R.string.state_verifying
    DownloadState.COMPLETED -> R.string.state_completed
    DownloadState.FAILED -> R.string.state_failed
    DownloadState.CANCELLED -> R.string.state_cancelled
}

@Composable
fun stateLabel(item: DownloadItem): String {
    val percent = Fmt.percent(item)
    return if (item.state == DownloadState.RUNNING && percent != null) {
        stringResource(R.string.state_running_percent, Fmt.num(percent))
    } else stringResource(item.state.labelRes())
}

@StringRes
fun NetworkRule.labelRes(): Int = when (this) {
    NetworkRule.ANY -> R.string.rule_any
    NetworkRule.WIFI_ONLY -> R.string.rule_wifi
    NetworkRule.UNMETERED_ONLY -> R.string.rule_unmetered
}

/** What the error explainer can offer as the next step. */
enum class ErrorAction { RETRY, OPEN_PAGE, STORAGE_SETTINGS, APP_SETTINGS, REDOWNLOAD, DELETE }

data class FailureInfo(@param:StringRes val title: Int, @param:StringRes val body: Int, val actions: List<ErrorAction>)

fun FailureKind?.info(): FailureInfo = when (this) {
    FailureKind.NETWORK -> FailureInfo(R.string.err_network_title, R.string.err_network_body, listOf(ErrorAction.RETRY))
    FailureKind.HTTP -> FailureInfo(R.string.err_http_title, R.string.err_http_body, listOf(ErrorAction.RETRY, ErrorAction.OPEN_PAGE))
    FailureKind.LINK_EXPIRED -> FailureInfo(R.string.err_expired_title, R.string.err_expired_body, listOf(ErrorAction.OPEN_PAGE, ErrorAction.RETRY))
    FailureKind.NO_SPACE -> FailureInfo(R.string.err_space_title, R.string.err_space_body, listOf(ErrorAction.STORAGE_SETTINGS, ErrorAction.RETRY))
    FailureKind.STORAGE_DENIED -> FailureInfo(R.string.err_storage_title, R.string.err_storage_body, listOf(ErrorAction.APP_SETTINGS, ErrorAction.RETRY))
    FailureKind.CHECKSUM_MISMATCH -> FailureInfo(R.string.err_checksum_title, R.string.err_checksum_body, listOf(ErrorAction.REDOWNLOAD, ErrorAction.DELETE))
    FailureKind.SIZE_CHANGED -> FailureInfo(R.string.err_size_title, R.string.err_size_body, listOf(ErrorAction.REDOWNLOAD))
    FailureKind.PROXY_FAILED_CLOSED -> FailureInfo(R.string.err_proxy_title, R.string.err_proxy_body, listOf(ErrorAction.APP_SETTINGS, ErrorAction.RETRY))
    FailureKind.CANCELLED_BY_USER -> FailureInfo(R.string.err_cancelled_title, R.string.err_cancelled_body, listOf(ErrorAction.REDOWNLOAD))
    FailureKind.CAPTIVE_PORTAL -> FailureInfo(R.string.err_portal_title, R.string.err_portal_body, listOf(ErrorAction.OPEN_PAGE, ErrorAction.RETRY))
    // R1a increment 3: discovery verdicts. Nothing to retry: the app has no engine for it, or it is protected.
    FailureKind.UNSUPPORTED_RESOURCE -> FailureInfo(R.string.r1a_err_unsupported_title, R.string.r1a_err_unsupported_body, listOf(ErrorAction.OPEN_PAGE, ErrorAction.DELETE))
    FailureKind.PROTECTED -> FailureInfo(R.string.r1a_err_protected_title, R.string.r1a_err_protected_body, listOf(ErrorAction.OPEN_PAGE, ErrorAction.DELETE))
    FailureKind.UNKNOWN, null -> FailureInfo(R.string.err_unknown_title, R.string.err_unknown_body, listOf(ErrorAction.RETRY))
}

@StringRes
fun ErrorAction.labelRes(): Int = when (this) {
    ErrorAction.RETRY -> R.string.action_retry
    ErrorAction.OPEN_PAGE -> R.string.err_action_open_page
    ErrorAction.STORAGE_SETTINGS -> R.string.err_action_storage
    ErrorAction.APP_SETTINGS -> R.string.err_action_settings
    ErrorAction.REDOWNLOAD -> R.string.err_action_redownload
    ErrorAction.DELETE -> R.string.action_delete
}
