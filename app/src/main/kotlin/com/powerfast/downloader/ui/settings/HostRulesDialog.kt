package com.powerfast.downloader.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.powerfast.downloader.R
import com.powerfast.model.HostRule
import com.powerfast.model.MAX_DOWNLOAD_CONNECTIONS
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun HostRulesDialog(rules: List<HostRule>, vm: SettingsViewModel, onDismiss: () -> Unit) {
    var editing by remember { mutableStateOf<HostRule?>(null) }
    val rule = editing
    if (rule != null) {
        EditHostRule(rule, vm, onClose = { editing = null })
        return
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.more_host_rules)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                rules.forEach { profile ->
                    TextButton(onClick = { editing = profile }) { Text(profile.pattern) }
                }
                TextButton(onClick = { editing = HostRule("", 4) }) { Text(stringResource(R.string.host_new)) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_back)) } },
    )
}

@Composable
private fun EditHostRule(rule: HostRule, vm: SettingsViewModel, onClose: () -> Unit) {
    var host by remember(rule) { mutableStateOf(rule.pattern) }
    var connections by remember(rule) { mutableStateOf(rule.maxConnections.toString()) }
    var speed by remember(rule) { mutableStateOf(rule.speedBytesPerSecond?.toString().orEmpty()) }
    var agent by remember(rule) { mutableStateOf(rule.userAgent.orEmpty()) }
    var user by remember(rule) { mutableStateOf("") }
    var password by remember(rule) { mutableStateOf("") }
    var clear by remember(rule) { mutableStateOf(false) }
    var failed by remember(rule) { mutableStateOf(false) }
    var saving by remember(rule) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val cap = speed.toLongOrNull()
    val count = connections.toIntOrNull()
    val valid = host.isNotBlank() && count != null && count in 1..MAX_DOWNLOAD_CONNECTIONS &&
        (speed.isBlank() || (cap != null && cap > 0)) && ':' !in user && (user.isNotEmpty() || password.isEmpty())
    AlertDialog(
        onDismissRequest = { if (!saving) onClose() },
        title = { Text(stringResource(R.string.more_host_rules)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                HostField(host, { host = it }, R.string.host_domain, enabled = rule.pattern.isEmpty())
                HostField(connections, { connections = it }, R.string.settings_connections)
                HostField(speed, { speed = it }, R.string.host_speed)
                HostField(agent, { agent = it }, R.string.add_user_agent)
                HostField(user, { user = it; clear = false }, R.string.host_username)
                OutlinedTextField(
                    value = password, onValueChange = { password = it; clear = false },
                    label = { Text(stringResource(R.string.host_password)) }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(),
                )
                if (rule.credentialCipher != null && !clear) {
                    TextButton(onClick = { clear = true; user = ""; password = "" }) { Text(stringResource(R.string.host_forget)) }
                }
                if (rule.pattern.isNotEmpty()) {
                    TextButton(enabled = !saving, onClick = {
                        vm.update { it.copy(hostRules = it.hostRules.filterNot { existing -> existing.pattern == rule.pattern }) }
                        onClose()
                    }) { Text(stringResource(R.string.action_delete)) }
                }
                if (failed) Text(stringResource(R.string.host_save_error))
            }
        },
        confirmButton = {
            TextButton(enabled = valid && !saving, onClick = {
                val profile = HostRule(host.trim(), count ?: return@TextButton, cap, agent.ifBlank { null })
                saving = true
                scope.launch {
                    try {
                        vm.saveHostRule(profile, user.takeIf { it.isNotEmpty() }, password, clear)
                        onClose()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        failed = true
                    } finally {
                        saving = false
                    }
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(enabled = !saving, onClick = onClose) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun HostField(value: String, onChange: (String) -> Unit, label: Int, enabled: Boolean = true) {
    OutlinedTextField(value = value, onValueChange = onChange, enabled = enabled, singleLine = true,
        modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(label)) })
}
