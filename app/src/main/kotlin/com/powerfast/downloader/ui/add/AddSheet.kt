package com.powerfast.downloader.ui.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.DuplicateChoice
import com.powerfast.downloader.ui.common.DuplicateDialog
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.currentLocale
import com.powerfast.downloader.ui.common.labelRes
import com.powerfast.downloader.ui.theme.LocalExtraColors
import com.powerfast.model.DownloadItem
import com.powerfast.model.NetworkRule
import com.powerfast.model.Settings
import java.util.Calendar
import kotlin.math.roundToInt

/** AddSheet.dc.html (decision card) with the AddExpert.dc.html options folded in (S-04). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddSheet(
    vm: AddViewModel,
    existing: List<DownloadItem>,
    settings: Settings,
    onDismiss: () -> Unit,
    onAdded: (String) -> Unit,
    onOpenExisting: (DownloadItem) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    val free = remember { Platform.freeBytes(context) }
    val onError: (String) -> Unit = { Platform.toast(context, context.getString(R.string.add_failed, it)) }
    val added: (String) -> Unit = { onAdded(it); onDismiss() }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.add_title), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            if (vm.fromShare) {
                Text(stringResource(R.string.add_from_share), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // Link (C-0097, C-0103)
            val urlError = vm.url.isNotBlank() && !vm.urlValid
            OutlinedTextField(
                value = vm.url,
                onValueChange = vm::onUrlChange,
                label = { Text(stringResource(R.string.add_url_label)) },
                placeholder = { Text(stringResource(R.string.add_url_hint)) },
                isError = urlError,
                supportingText = if (urlError) ({ Text(stringResource(R.string.add_url_invalid)) }) else null,
                textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                maxLines = 3,
                trailingIcon = {
                    IconButton(onClick = { Platform.clipboardUrl(context)?.let(vm::onUrlChange) }) {
                        Icon(Icons.Filled.ContentPaste, contentDescription = stringResource(R.string.add_paste))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            // R25: a release page offers the file that fits this phone.
            com.powerfast.downloader.r1ab.ReleaseFinder(vm.url, vm::onUrlChange)
            // R26 and X20: model pages and the user's own site recipes.
            com.powerfast.downloader.lab.AddressHelpers(vm.url, vm::onUrlChange)
            // R23: the description of a zoomable picture.
            com.powerfast.downloader.r1ab.PictureJoiner(vm.url)

            // Name (B-0096)
            OutlinedTextField(
                value = vm.name,
                onValueChange = vm::onNameChange,
                label = { Text(stringResource(R.string.add_name_label)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Content),
                modifier = Modifier.fillMaxWidth(),
            )
            val probed = (vm.probe as? ProbeUi.Done)?.result
            if (probed != null && vm.name.trim() != probed.fileName) {
                TextButton(onClick = vm::keepOriginalName) { Text(stringResource(R.string.add_keep_original)) }
            }

            // Original ideas (docs/ORIGINAL_IDEAS.md) 2, 6, 7, 8, 9, 18, 22.
            if (!vm.privateFolder) com.powerfast.downloader.ideas.IdeaAddHelpers(vm.url, probed) { vm.checksumAlgo = com.powerfast.downloader.ui.add.ChecksumAlgo.SHA256; vm.checksumValue = it; vm.advancedOpen = true }

            com.powerfast.downloader.vault.SaveChoice(vm.privateFolder) { vm.privateFolder = it }

            // Folder (C-0100; picker comes with the storage increment)
            if (!vm.privateFolder) Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.size(8.dp))
                Column {
                    Text(stringResource(R.string.add_folder_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(settings.destinationLabel, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
                }
            }

            BeforeItStarts(vm, free)

            // Network rule for this download (A-0222)
            Text(stringResource(R.string.add_network_rule), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NetworkRule.entries.forEach { rule ->
                    FilterChip(selected = vm.networkRule == rule, onClick = { vm.networkRule = rule }, label = { Text(stringResource(rule.labelRes())) })
                }
            }

            SwitchRow(stringResource(R.string.add_start_paused), vm.startPaused) { vm.startPaused = it }
            // R1a Team C: save location and per-download cataloguing (FolderPicker.dc.html).
            if (!vm.privateFolder) com.powerfast.downloader.r1ac.R1acAddExtras()

            // Advanced (AddExpert.dc.html)
            TextButton(onClick = { vm.advancedOpen = !vm.advancedOpen }) {
                Icon(if (vm.advancedOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                Spacer(Modifier.size(4.dp))
                Text(stringResource(R.string.add_advanced))
            }
            if (vm.advancedOpen) {
                AdvancedOptions(vm, onPickTime = { showTimePicker = true })
                // C-0133
                SwitchRow(stringResource(R.string.r1a_add_remember), vm.rememberSettings, supporting = stringResource(R.string.r1a_add_remember_note)) { vm.rememberSettings = it }
            }

            // R1a team B. B-0022: a link that answers with a web page opens in the built-in browser instead of being saved.
            if (probed != null && (probed.conflicts.any { it.startsWith("HTML_INSTEAD_OF_FILE") } || probed.mimeType.equals("text/html", ignoreCase = true))) {
                Text(stringResource(R.string.r1ab_html_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = { com.powerfast.downloader.r1ab.R1ab.openInBrowser(context, vm.url.trim()); onDismiss() }) {
                    Text(stringResource(R.string.r1ab_open_in_browser))
                }
            }
            // B-0063 / B-0069 / B-0093: several links, folder and category, proxy, headers, action after completion.
            TextButton(onClick = {
                com.powerfast.downloader.r1ab.R1ab.open(context, com.powerfast.downloader.r1ab.R1ab.batchIntent(context, vm.url.trim().ifEmpty { null }, vm.referer.trim().ifEmpty { null }))
                onDismiss()
            }) { Text(stringResource(R.string.r1ab_entry_more_links)) }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)) {
                OutlinedButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                Button(
                    onClick = { vm.submit(existing, onAdded = added, onError = onError, policy = settings.duplicatePolicy) },
                    enabled = vm.canSubmit,
                ) { Text(stringResource(if (vm.startPaused) R.string.add_confirm_paused else R.string.add_confirm)) }
            }
        }
    }

    vm.duplicate?.let { dup ->
        DuplicateDialog(
            existing = dup,
            onChoice = { choice ->
                when (choice) {
                    DuplicateChoice.OPEN_EXISTING -> { vm.dismissDuplicate(); onOpenExisting(dup); onDismiss() }
                    DuplicateChoice.NEW_NAME -> { vm.useUniqueName(existing); vm.submit(existing, force = true, onAdded = added, onError = onError) }
                    DuplicateChoice.REPLACE -> vm.replace(dup, existing, onAdded = added, onError = onError)
                    DuplicateChoice.ADD_ANYWAY -> vm.addAnyway(existing, onAdded = added, onError = onError)
                }
            },
            onDismiss = vm::dismissDuplicate,
        )
    }

    if (showTimePicker) {
        val now = remember { Calendar.getInstance() }
        val state = rememberTimePickerState(
            initialHour = (now.get(Calendar.HOUR_OF_DAY) + 1) % 24,
            initialMinute = 0,
            is24Hour = android.text.format.DateFormat.is24HourFormat(context),
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.add_pick_time)) },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    vm.scheduledAtMillis = nextOccurrence(state.hour, state.minute)
                    showTimePicker = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

private fun nextOccurrence(hour: Int, minute: Int): Long {
    val c = Calendar.getInstance()
    val now = c.timeInMillis
    c.set(Calendar.HOUR_OF_DAY, hour)
    c.set(Calendar.MINUTE, minute)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    if (c.timeInMillis <= now) c.add(Calendar.DAY_OF_YEAR, 1)
    return c.timeInMillis
}

/** "Before it starts" card: size, resumable, free space (A-0035, C-0102, B-0088). */
@Composable
private fun BeforeItStarts(vm: AddViewModel, free: Long?) {
    val extra = LocalExtraColors.current
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.add_before_start), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
            when (val p = vm.probe) {
                ProbeUi.Idle -> Unit
                ProbeUi.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(R.string.add_probing), style = MaterialTheme.typography.bodyMedium)
                }
                is ProbeUi.Failed -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.add_probe_failed, p.message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = vm::reprobe) { Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.action_retry)) }
                }
                is ProbeUi.Done -> {
                    val size = p.result.totalBytes
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.add_size), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(if (size != null) Fmt.bytes(size) else stringResource(R.string.value_unknown), style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        stringResource(if (size != null) R.string.add_size_verified else R.string.add_size_unknown),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (p.result.resumable) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = extra.onSuccessContainer, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(stringResource(R.string.add_resumable_yes), style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = extra.onWarningContainer, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(stringResource(R.string.add_resume_warning), style = MaterialTheme.typography.bodyMedium, color = extra.onWarningContainer)
                        }
                    }
                    // bug-discovery 0.3.0: what the content is (Detected: <type> (<confidence>)), conflicts, warnings, refusal.
                    com.powerfast.downloader.ui.discovery.IdentificationLines(p.result.identification, p.result.detectedType)
                }
            }
            if (free != null) {
                Text(stringResource(R.string.add_free_space, Fmt.bytes(free)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdvancedOptions(vm: AddViewModel, onPickTime: () -> Unit) {
    val locale = currentLocale()
    val resumable = (vm.probe as? ProbeUi.Done)?.result?.resumable ?: true
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.add_connections, Fmt.num(vm.connections)))
        Slider(
            value = vm.connections.toFloat(),
            onValueChange = { vm.connections = it.roundToInt().coerceIn(1, 16) },
            valueRange = 1f..16f,
            steps = 14,
            enabled = resumable,
        )
        Text(stringResource(R.string.add_connections_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        OutlinedTextField(
            value = vm.speedLimitKb,
            onValueChange = { v -> vm.speedLimitKb = v.filter { it.isDigit() }.take(7) },
            label = { Text(stringResource(R.string.add_speed_limit)) },
            placeholder = { Text(stringResource(R.string.add_speed_limit_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )

        SectionTitle(stringResource(R.string.add_headers))
        Text(stringResource(R.string.add_headers_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LtrField(vm.referer, { vm.referer = it }, stringResource(R.string.add_referer))
        LtrField(vm.cookie, { vm.cookie = it }, stringResource(R.string.add_cookie))
        LtrField(vm.userAgent, { vm.userAgent = it }, stringResource(R.string.add_user_agent), placeholder = stringResource(R.string.add_user_agent_hint))
        // C-0105: any other request header.
        OutlinedTextField(
            value = vm.extraHeaders,
            onValueChange = { vm.extraHeaders = it },
            label = { Text(stringResource(R.string.r1a_edit_headers)) },
            minLines = 2,
            maxLines = 5,
            isError = !vm.extraHeadersValid,
            supportingText = { Text(stringResource(R.string.r1a_edit_headers_note)) },
            textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
            modifier = Modifier.fillMaxWidth(),
        )

        SectionTitle(stringResource(R.string.add_checksum))
        Text(stringResource(R.string.add_checksum_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.add_checksum_algo), style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChecksumAlgo.entries.forEach { algo ->
                FilterChip(selected = vm.checksumAlgo == algo, onClick = { vm.checksumAlgo = algo }, label = { Text(algo.label) })
            }
        }
        OutlinedTextField(
            value = vm.checksumValue,
            onValueChange = { vm.checksumValue = it.trim() },
            label = { Text(stringResource(R.string.add_checksum_value)) },
            singleLine = true,
            isError = !vm.checksumValid,
            supportingText = if (!vm.checksumValid) ({ Text(stringResource(R.string.add_checksum_invalid)) }) else null,
            textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
            modifier = Modifier.fillMaxWidth(),
        )

        SectionTitle(stringResource(R.string.add_start))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = vm.scheduledAtMillis == null, onClick = { vm.scheduledAtMillis = null }, label = { Text(stringResource(R.string.add_start_now)) })
            FilterChip(
                selected = vm.scheduledAtMillis != null,
                onClick = onPickTime,
                leadingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
                label = { Text(stringResource(R.string.add_schedule)) },
            )
        }
        vm.scheduledAtMillis?.let {
            Text(stringResource(R.string.add_scheduled_at, Fmt.dateTime(it, locale)), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LtrField(value: String, onChange: (String) -> Unit, label: String, placeholder: String? = null) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun SwitchRow(label: String, checked: Boolean, enabled: Boolean = true, supporting: String? = null, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}
