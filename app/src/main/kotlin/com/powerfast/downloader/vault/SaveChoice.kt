package com.powerfast.downloader.vault

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloads.vault.PrivateFolder
import com.powerfast.downloads.vault.VaultLock
import kotlinx.coroutines.launch

/** "Where should it be saved?": shown in every sheet that starts a download. */
@Composable
fun SaveChoice(private: Boolean, onChange: (Boolean) -> Unit) {
    val folder = PrivateFolder.get(LocalContext.current)
    var setup by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.private_where), style = MaterialTheme.typography.titleSmall)
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Option(Icons.Filled.Folder, R.string.private_public, R.string.private_public_note, !private, Modifier.weight(1f)) { onChange(false) }
            Option(Icons.Filled.Lock, R.string.private_title, R.string.private_private_note, private, Modifier.weight(1f)) {
                if (folder.hasPassword) onChange(true) else setup = true
            }
        }
    }
    if (setup) NewPasswordDialog(onDone = { setup = false; onChange(true) }, onDismiss = { setup = false })
}

@Composable
private fun Option(icon: ImageVector, title: Int, note: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxHeight().selectable(selected, role = Role.RadioButton, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) c.secondaryContainer else c.surface,
        contentColor = if (selected) c.onSecondaryContainer else c.onSurface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) c.primary else c.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null)
            Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(note), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun PasswordField(value: String, label: Int, onChange: (String) -> Unit, error: String? = null, enabled: Boolean = true) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        singleLine = true,
        enabled = enabled,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Sets the first password, or with [change] replaces it after asking for the old one. */
@Composable
internal fun NewPasswordDialog(onDone: () -> Unit, onDismiss: () -> Unit, change: Boolean = false) {
    val context = LocalContext.current
    val folder = PrivateFolder.get(context)
    val scope = rememberCoroutineScope()
    var old by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    var oldError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val short = new.isNotEmpty() && !VaultLock.valid(new)
    val differs = again.isNotEmpty() && again != new
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(stringResource(if (change) R.string.private_change else R.string.private_create), Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (change) PasswordField(old, R.string.private_old_password, { old = it; oldError = null }, oldError)
                PasswordField(new, R.string.private_password, { new = it }, if (short) stringResource(R.string.private_too_short, Fmt.num(VaultLock.MIN_LENGTH)) else null)
                PasswordField(again, R.string.private_password_again, { again = it }, if (differs) stringResource(R.string.private_differs) else null)
                if (!change) Text(stringResource(R.string.private_warning), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && VaultLock.valid(new) && new == again && (!change || old.isNotEmpty()),
                onClick = {
                    busy = true
                    scope.launch {
                        val r = if (change) folder.changePassword(old, new) else { folder.createPassword(new); VaultLock.Result.Ok }
                        busy = false
                        if (r == VaultLock.Result.Ok) onDone() else oldError = lockText(context, r)
                    }
                },
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(R.string.action_cancel)) } },
    )
}

internal fun lockText(context: android.content.Context, r: VaultLock.Result): String = when (r) {
    is VaultLock.Result.Wait -> context.getString(R.string.private_wait, Fmt.num(r.seconds))
    else -> context.getString(R.string.private_wrong)
}
