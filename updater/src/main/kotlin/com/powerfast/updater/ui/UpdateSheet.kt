package com.powerfast.updater.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.powerfast.updater.NoUpdateReason
import com.powerfast.updater.R
import com.powerfast.updater.UpdateApi
import com.powerfast.updater.UpdateError
import com.powerfast.updater.UpdateRelease
import com.powerfast.updater.UpdateState
import com.powerfast.updater.android.Updater

/** What the sheet can ask for. The default wiring ([UpdateSheet]) forwards to [Updater]. */
class UpdateSheetActions(
    val checkNow: () -> Unit,
    val download: (allowMetered: Boolean) -> Unit,
    val cancelDownload: () -> Unit,
    val install: () -> Unit,
    val skip: () -> Unit,
    val close: () -> Unit,
)

/**
 * Update sheet: available version with change list and size, metered warning, progress, verification,
 * install, and the refused-install fallback (ADR-015 item 9). Layout mirrors in RTL; every state change is
 * announced to TalkBack through a polite live region, errors assertively.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSheet(api: UpdateApi, onClose: () -> Unit) {
    val state by api.state.collectAsState()
    val close = {
        api.dismiss()
        onClose()
    }
    ModalBottomSheet(
        onDismissRequest = close,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        UpdateSheetContent(
            state = state,
            downloadPageUrl = api.downloadPageUrl,
            actions = UpdateSheetActions(
                checkNow = { Updater.checkNow() },
                download = { Updater.startDownload(it) },
                cancelDownload = { Updater.cancelDownload() },
                install = { Updater.install() },
                skip = { api.skipAvailableVersion(); onClose() },
                close = close,
            ),
        )
    }
}

/** Stateless content, usable in a sheet, a dialog or a full screen (Settings → About). */
@Composable
fun UpdateSheetContent(state: UpdateState, downloadPageUrl: String?, actions: UpdateSheetActions, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(if (state is UpdateState.Available) R.string.upd_available else R.string.upd_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        when (state) {
            UpdateState.Idle -> {
                Status(stringResource(R.string.upd_idle))
                Buttons { Button(onClick = actions.checkNow) { Text(stringResource(R.string.upd_check_now)) } }
            }
            UpdateState.Checking -> {
                Status(stringResource(R.string.upd_checking))
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            is UpdateState.UpToDate -> {
                Status(stringResource(noUpdateText(state.reason)))
                Buttons {
                    Button(onClick = actions.close) { Text(stringResource(R.string.upd_close)) }
                    TextButton(onClick = actions.checkNow) { Text(stringResource(R.string.upd_check_now)) }
                }
            }
            is UpdateState.Available -> {
                val size = Formatter.formatFileSize(context, state.release.apk.sizeBytes)
                val remaining = Formatter.formatFileSize(context, (state.release.apk.sizeBytes - state.partialBytes).coerceAtLeast(0))
                Text(stringResource(R.string.upd_version, state.release.versionName), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.upd_size, size))
                if (state.partialBytes > 0) {
                    Text(stringResource(R.string.upd_partial, Formatter.formatFileSize(context, state.partialBytes)))
                }
                if (state.metered) {
                    Text(
                        stringResource(R.string.upd_metered_warning, remaining),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                Changelog(state.release)
                Buttons {
                    Button(onClick = { actions.download(state.metered) }) {
                        Text(
                            when {
                                state.metered -> stringResource(R.string.upd_download_metered, remaining)
                                state.partialBytes > 0 -> stringResource(R.string.upd_resume)
                                else -> stringResource(R.string.upd_download)
                            },
                        )
                    }
                    OutlinedButton(onClick = actions.close) { Text(stringResource(R.string.upd_later)) }
                }
                TextButton(onClick = actions.skip) { Text(stringResource(R.string.upd_skip)) }
            }
            is UpdateState.Downloading -> {
                val percent = (state.fraction * 100).toInt()
                Status(stringResource(R.string.upd_downloading))
                val a11y = stringResource(R.string.upd_progress_a11y, percent)
                LinearProgressIndicator(
                    progress = { state.fraction },
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = a11y },
                )
                Text(
                    stringResource(
                        R.string.upd_progress,
                        Formatter.formatFileSize(context, state.downloadedBytes),
                        Formatter.formatFileSize(context, state.totalBytes),
                        percent,
                    ),
                )
                Buttons { OutlinedButton(onClick = actions.cancelDownload) { Text(stringResource(R.string.upd_cancel)) } }
            }
            is UpdateState.Verifying -> {
                Status(stringResource(R.string.upd_verifying))
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            is UpdateState.ReadyToInstall -> {
                Text(stringResource(R.string.upd_version, state.release.versionName), style = MaterialTheme.typography.titleMedium)
                Status(stringResource(R.string.upd_ready))
                Changelog(state.release)
                Buttons {
                    Button(onClick = actions.install) { Text(stringResource(R.string.upd_install)) }
                    OutlinedButton(onClick = actions.close) { Text(stringResource(R.string.upd_later)) }
                }
            }
            is UpdateState.NeedsInstallPermission -> {
                Status(stringResource(R.string.upd_permission_text))
                Buttons {
                    Button(onClick = { openInstallPermissionSettings(context) }) { Text(stringResource(R.string.upd_open_settings)) }
                    OutlinedButton(onClick = actions.install) { Text(stringResource(R.string.upd_install)) }
                }
            }
            is UpdateState.Installing -> {
                Status(stringResource(if (state.awaitingUser) R.string.upd_confirm_system else R.string.upd_installing))
                if (state.awaitingUser) {
                    Buttons {
                        Button(onClick = {
                            Updater.pendingUserAction?.let { start(context, Intent(it)) }
                        }) { Text(stringResource(R.string.upd_show_system_dialog)) }
                    }
                } else {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            }
            is UpdateState.Installed -> {
                Status(stringResource(R.string.upd_installed))
                Buttons { Button(onClick = actions.close) { Text(stringResource(R.string.upd_close)) } }
            }
            is UpdateState.Failed -> Failure(state, downloadPageUrl, actions, context)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Failure(state: UpdateState.Failed, downloadPageUrl: String?, actions: UpdateSheetActions, context: Context) {
    Text(
        stringResource(errorText(state.error)),
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
    )
    Text(stringResource(R.string.upd_kept_working))
    Text(stringResource(R.string.upd_reason_code, state.error.name), style = MaterialTheme.typography.bodySmall)
    val keptApk = state.release != null && state.apkPath != null
    val showFallback = state.error.isInstallRefusal || state.error == UpdateError.SOURCE_UNREACHABLE
    Buttons {
        when {
            keptApk -> Button(onClick = actions.install) { Text(stringResource(R.string.upd_retry_install)) }
            state.release != null && !state.error.discardsFile -> Button(onClick = { actions.download(false) }) { Text(stringResource(R.string.upd_retry)) }
            else -> Button(onClick = actions.checkNow) { Text(stringResource(R.string.upd_retry)) }
        }
        OutlinedButton(onClick = actions.close) { Text(stringResource(R.string.upd_close)) }
    }
    if (showFallback && downloadPageUrl != null) {
        OutlinedButton(onClick = { start(context, Intent(Intent.ACTION_VIEW, Uri.parse(downloadPageUrl))) }) {
            Text(stringResource(R.string.upd_open_download_page))
        }
    }
    if (state.error.isInstallRefusal) {
        Text(stringResource(R.string.upd_help_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        Text(stringResource(R.string.upd_help_advanced))
        Text(stringResource(R.string.upd_help_adb))
    }
}

@Composable
private fun Changelog(release: UpdateRelease) {
    val language = LocalConfiguration.current.locales[0].language
    val text = release.changelogFor(language)
    Text(stringResource(R.string.upd_changelog), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
    Text(if (text.isBlank()) stringResource(R.string.upd_changelog_empty) else text)
}

/** State line announced by TalkBack when it changes. */
@Composable
private fun Status(text: String) {
    Text(text, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}

@Composable
private fun Buttons(content: @Composable () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) { content() }
}

/** Two switches for Settings: automatic check (off by default, FR-294) and Wi-Fi only. */
@Composable
fun UpdateSettingsRows(api: UpdateApi, modifier: Modifier = Modifier, horizontalPadding: Dp = 16.dp) {
    val context = LocalContext.current
    var auto by remember { mutableStateOf(api.settings.autoCheckEnabled) }
    var wifi by remember { mutableStateOf(api.settings.wifiOnly) }
    Column(modifier.fillMaxWidth()) {
        SwitchRow(stringResource(R.string.upd_set_auto), stringResource(R.string.upd_set_auto_sub), auto, true, horizontalPadding) {
            auto = it
            api.settings.autoCheckEnabled = it
            Updater.syncSchedule(context)
        }
        SwitchRow(stringResource(R.string.upd_set_wifi), stringResource(R.string.upd_set_wifi_sub), wifi, auto, horizontalPadding) {
            wifi = it
            api.settings.wifiOnly = it
            Updater.syncSchedule(context)
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, enabled: Boolean, horizontalPadding: Dp, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = horizontalPadding, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
        }
        // The row is the single TalkBack target; the switch itself takes no clicks.
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

private fun noUpdateText(reason: NoUpdateReason): Int = when (reason) {
    NoUpdateReason.UP_TO_DATE -> R.string.upd_up_to_date
    NoUpdateReason.HALTED -> R.string.upd_none_halted
    NoUpdateReason.NOT_IN_ROLLOUT -> R.string.upd_none_rollout
    NoUpdateReason.DEVICE_TOO_OLD -> R.string.upd_none_too_old
    NoUpdateReason.WRONG_PACKAGE -> R.string.upd_none_wrong_package
    NoUpdateReason.SKIPPED_BY_USER -> R.string.upd_none_skipped
}

private fun errorText(error: UpdateError): Int = when (error) {
    UpdateError.SOURCE_UNREACHABLE -> R.string.upd_err_source
    UpdateError.MANIFEST_INVALID -> R.string.upd_err_manifest
    UpdateError.DOWNLOAD_FAILED -> R.string.upd_err_download
    UpdateError.NO_SPACE -> R.string.upd_err_space
    UpdateError.SIZE_MISMATCH, UpdateError.HASH_MISMATCH -> R.string.upd_err_hash
    UpdateError.APK_UNREADABLE, UpdateError.WRONG_PACKAGE, UpdateError.VERSION_MISMATCH -> R.string.upd_err_bad_apk
    UpdateError.DOWNGRADE -> R.string.upd_err_downgrade
    UpdateError.CERT_MISMATCH -> R.string.upd_err_cert
    UpdateError.INSTALL_BLOCKED -> R.string.upd_err_blocked
    UpdateError.INSTALL_ABORTED -> R.string.upd_err_aborted
    UpdateError.INSTALL_CONFLICT -> R.string.upd_err_conflict
    UpdateError.INSTALL_INCOMPATIBLE, UpdateError.INSTALL_INVALID -> R.string.upd_err_incompatible
    UpdateError.INSTALL_STORAGE -> R.string.upd_err_storage
    UpdateError.INSTALL_FAILED -> R.string.upd_err_install
}

private fun openInstallPermissionSettings(context: Context) {
    start(context, Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + context.packageName)))
}

private fun start(context: Context, intent: Intent) {
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        // No app can open it; the message on screen already names the step.
    } catch (e: SecurityException) {
    }
}
