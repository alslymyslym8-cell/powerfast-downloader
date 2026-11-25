package com.powerfast.downloader.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.downloader.R
import com.powerfast.downloader.integration.AppUpdater
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.updater.android.Updater
import com.powerfast.updater.ui.UpdateSettingsRows
import com.powerfast.updater.ui.UpdateSheet

/** Shows the update sheet over any screen while [AppUpdater.showSheet] is set. */
@Composable
fun UpdateSheetHost() {
    val show by AppUpdater.showSheet.collectAsStateWithLifecycle()
    val api = Updater.peek() ?: return
    if (show) UpdateSheet(api) { AppUpdater.showSheet.value = false }
}

/** Settings → About: check now, automatic check and Wi-Fi switches (FR-294), update source address. */
@Composable
fun UpdaterSettingsSection() {
    val api = Updater.peek() ?: return
    val context = LocalContext.current
    var source by remember { mutableStateOf(AppUpdater.sourceUrl(context)) }
    var editing by rememberSaveable { mutableStateOf(false) }

    Row2(stringResource(R.string.updater_check), stringResource(R.string.updater_check_note), null, false) { AppUpdater.open(context) }
    UpdateSettingsRows(api, horizontalPadding = 0.dp)
    Row2(
        title = stringResource(R.string.updater_source),
        supporting = stringResource(R.string.updater_source_note),
        value = source.ifEmpty { stringResource(R.string.updater_source_unset) },
        ltrValue = source.isNotEmpty(),
    ) { editing = true }

    if (editing) {
        val invalid = stringResource(R.string.updater_source_invalid)
        TextInputDialog(
            title = stringResource(R.string.updater_source),
            initial = source,
            label = stringResource(R.string.updater_source),
            hint = stringResource(R.string.updater_source_hint),
            note = stringResource(R.string.updater_source_note),
            ltr = true,
            validate = { v -> if (AppUpdater.sourceUrlValid(v)) null else invalid },
            onConfirm = { v ->
                AppUpdater.setSourceUrl(context, v)
                source = AppUpdater.sourceUrl(context)
            },
            onDismiss = { editing = false },
        )
    }
}

/** About screen: one button that opens the update sheet. */
@Composable
fun UpdateCheckRow() {
    if (Updater.peek() == null) return
    val context = LocalContext.current
    OutlinedButton(onClick = { AppUpdater.open(context) }, modifier = Modifier.padding(top = 12.dp)) {
        Text(stringResource(R.string.updater_check))
    }
}

@Composable
private fun Row2(title: String, supporting: String?, value: String?, ltrValue: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        if (value != null) {
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = if (ltrValue) TextDirection.Ltr else TextDirection.Content),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
