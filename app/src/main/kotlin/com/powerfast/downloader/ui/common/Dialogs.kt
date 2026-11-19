package com.powerfast.downloader.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState

/** DeleteConfirm.dc.html: list only, or also delete the file. */
@Composable
fun DeleteConfirmDialog(count: Int, onConfirm: (deleteFile: Boolean) -> Unit, onDismiss: () -> Unit) {
    var withFile by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(pluralStringResource(R.plurals.delete_title, count, Fmt.num(count)), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.selectableGroup()) {
                RadioRow(stringResource(R.string.delete_list_only), selected = !withFile) { withFile = false }
                RadioRow(stringResource(R.string.delete_with_file), selected = withFile) { withFile = true }
                if (withFile) {
                    Text(
                        stringResource(R.string.delete_talkback_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(withFile); onDismiss() },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text(stringResource(R.string.action_delete)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 12.dp))
    }
}

enum class DuplicateChoice { OPEN_EXISTING, NEW_NAME, REPLACE, ADD_ANYWAY }

/** DuplicateDialog.dc.html. */
@Composable
fun DuplicateDialog(existing: DownloadItem, onChoice: (DuplicateChoice) -> Unit, onDismiss: () -> Unit) {
    val locale = currentLocale()
    val completedAt = existing.completedAtMillis
    val subtitle = if (existing.state == DownloadState.COMPLETED && completedAt != null) {
        stringResource(R.string.dup_downloaded_on, Fmt.isolate(existing.fileName), Fmt.dateTime(completedAt, locale))
    } else {
        stringResource(R.string.dup_in_list, Fmt.isolate(existing.fileName), stateLabel(existing))
    }
    val choices = buildList {
        if (existing.state == DownloadState.COMPLETED) add(DuplicateChoice.OPEN_EXISTING to R.string.dup_open_existing)
        add(DuplicateChoice.NEW_NAME to R.string.dup_new_name)
        add(DuplicateChoice.REPLACE to R.string.dup_replace)
        add(DuplicateChoice.ADD_ANYWAY to R.string.dup_add_anyway)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dup_title), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.dup_body), style = MaterialTheme.typography.bodyLarge)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text(stringResource(R.string.dup_question), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                choices.forEach { (choice, label) ->
                    TextButton(
                        onClick = { onChoice(choice); onDismiss() },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) { Text(stringResource(label), modifier = Modifier.fillMaxWidth()) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** Permissions.dc.html: rationale shown before the system notification prompt (Android 13+). */
@Composable
fun NotificationRationaleDialog(onContinue: () -> Unit, onNotNow: () -> Unit) {
    AlertDialog(
        onDismissRequest = onNotNow,
        icon = { Icon(Icons.Filled.Notifications, contentDescription = null, tint = com.powerfast.downloader.ui.theme.menuIconColor()) },
        title = { Text(stringResource(R.string.perm_title), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.perm_notifications), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.perm_notifications_body), style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = { TextButton(onClick = onContinue) { Text(stringResource(R.string.action_continue)) } },
        dismissButton = { TextButton(onClick = onNotNow) { Text(stringResource(R.string.action_not_now)) } },
    )
}
