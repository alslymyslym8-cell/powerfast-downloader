package com.powerfast.downloader.r1ac

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.ChoiceDialog
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloads.r1ac.Contrast
import com.powerfast.downloads.r1ac.R1acStore

/** The Team C preferences; reading [R1acLive.tick] makes the caller recompose when any of them changes. */
@Composable
fun r1acPrefs(): SharedPreferences {
    R1acLive.tick
    return R1acStore.prefs(LocalContext.current)
}

fun Context.r1ac(): SharedPreferences = R1acStore.prefs(this)

/** A screen of the Team C settings: title, back arrow, scrolling column limited to a readable width on tablets. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun R1acPage(title: String, onBack: (() -> Unit)?, actions: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, modifier = Modifier.semantics { heading() }) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
                    }
                },
                actions = { actions() },
                colors = R1acAppearance.topBarColors(),
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                content = content,
            )
        }
    }
}

/** A row that opens something or shows a value. At least 56 dp high (48 dp touch target). */
@Composable
fun NavRow(title: String, value: String? = null, note: String? = null, icon: ImageVector? = null, iconTint: Color? = null, ltrValue: Boolean = false, onClick: (() -> Unit)?) {
    val base = Modifier.fillMaxWidth().heightIn(min = 56.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = (if (onClick != null) base.clickable(role = Role.Button, onClick = onClick) else base.semantics(mergeDescendants = true) {}).padding(vertical = 8.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = iconTint ?: MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 16.dp).size(24.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (value != null) {
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = if (ltrValue) TextDirection.Ltr else TextDirection.Content),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun PrefSwitch(key: String, default: Boolean, title: String, note: String? = null, enabled: Boolean = true, onChanged: (Boolean) -> Unit = {}) {
    val p = r1acPrefs()
    SwitchRow(label = title, checked = p.getBoolean(key, default), enabled = enabled, supporting = note) { on ->
        p.edit().putBoolean(key, on).apply()
        onChanged(on)
    }
}

/** One-of-N preference stored as a string. */
@Composable
fun PrefChoice(key: String, default: String, title: String, options: List<Pair<String, String>>, note: String? = null, onChanged: (String) -> Unit = {}) {
    val p = r1acPrefs()
    val current = p.getString(key, default) ?: default
    var open by rememberSaveable(key) { mutableStateOf(false) }
    NavRow(title, value = options.firstOrNull { it.first == current }?.second ?: current, note = note) { open = true }
    if (open) {
        ChoiceDialog(title = title, options = options, selected = current, onSelect = { v -> p.edit().putString(key, v).apply(); onChanged(v) }, onDismiss = { open = false })
    }
}

/** One-of-N preference stored as an int. */
@Composable
fun PrefIntChoice(key: String, default: Int, title: String, options: List<Pair<Int, String>>, note: String? = null, onChanged: (Int) -> Unit = {}) {
    val p = r1acPrefs()
    val current = p.getInt(key, default)
    var open by rememberSaveable(key) { mutableStateOf(false) }
    NavRow(title, value = options.firstOrNull { it.first == current }?.second ?: Fmt.num(current), note = note) { open = true }
    if (open) {
        ChoiceDialog(title = title, options = options, selected = current, onSelect = { v -> p.edit().putInt(key, v).apply(); onChanged(v) }, onDismiss = { open = false })
    }
}

@Composable
fun StepRow(title: String, value: Int, range: IntRange, step: Int = 1, valueText: String = Fmt.num(value), note: String? = null, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 4.dp)) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = { onChange((value - step).coerceIn(range)) }, enabled = value > range.first) {
            Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.action_decrease) + " " + title)
        }
        Text(valueText, style = MaterialTheme.typography.titleMedium, modifier = Modifier.widthIn(min = 40.dp).semantics { contentDescription = "$title $valueText" })
        IconButton(onClick = { onChange((value + step).coerceIn(range)) }, enabled = value < range.last) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_increase) + " " + title)
        }
    }
}

@Composable
fun PrefStep(key: String, default: Int, title: String, range: IntRange, step: Int = 1, note: String? = null, format: (Int) -> String = { Fmt.num(it) }, onChanged: (Int) -> Unit = {}) {
    val p = r1acPrefs()
    val v = p.getInt(key, default).coerceIn(range)
    StepRow(title, v, range, step, format(v), note) { n -> p.edit().putInt(key, n).apply(); onChanged(n) }
}

@Composable
fun BodyNote(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
}

/**
 * C-0205: a confirmation with "Don't ask again". When the user ticked it before, [onConfirm] runs at once.
 * [id] names this dialog only; Settings › Behaviour restores every confirmation.
 */
@Composable
fun ConfirmDialog(id: String?, title: String, text: String, confirmLabel: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val skip = id != null && context.r1ac().getBoolean(K.dontAsk(id), false)
    if (skip) {
        LaunchedEffect(id) { onConfirm(); onDismiss() }
        return
    }
    var dontAsk by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, modifier = Modifier.semantics { heading() }) },
        text = {
            Column {
                Text(text)
                if (id != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(value = dontAsk, role = Role.Checkbox, onValueChange = { dontAsk = it }),
                    ) {
                        Checkbox(checked = dontAsk, onCheckedChange = null)
                        Text(stringResource(R.string.r1ac_dont_ask_again), modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (id != null && dontAsk) context.r1ac().edit().putBoolean(K.dontAsk(id), true).apply()
                onConfirm()
                onDismiss()
            }) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

fun resetConfirmations(context: Context) {
    val p = context.r1ac()
    val e = p.edit()
    for (k in p.all.keys) if (k.startsWith("d.")) e.remove(k)
    e.apply()
}

/** A simple information dialog with one button. */
@Composable
fun InfoDialog(title: String, text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, modifier = Modifier.semantics { heading() }) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) { Text(text) } },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_ok)) } },
    )
}

/** Tick-list dialog (several of N), with an optional maximum. */
@Composable
fun <T> MultiChoiceDialog(title: String, options: List<Pair<T, String>>, selected: List<T>, max: Int = Int.MAX_VALUE, note: String? = null, onConfirm: (List<T>) -> Unit, onDismiss: () -> Unit) {
    var picked by remember { mutableStateOf(selected) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                options.forEach { (value, label) ->
                    val on = value in picked
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(
                            value = on, enabled = on || picked.size < max, role = Role.Checkbox,
                            onValueChange = { now -> picked = if (now) picked + value else picked - value },
                        ),
                    ) {
                        Checkbox(checked = on, onCheckedChange = null, enabled = on || picked.size < max)
                        Text(label, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(picked); onDismiss() }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

private val PRESETS = listOf(
    0xFF0B5F86, 0xFF1565C0, 0xFF283593, 0xFF6A1B9A, 0xFFAD1457, 0xFFB3261E,
    0xFFB25600, 0xFF8A6D00, 0xFF2E7D32, 0xFF00695C, 0xFF37474F, 0xFF15202B,
    0xFFFFFFFF, 0xFFF8FAFB, 0xFFE3E8EC, 0xFF0F1418, 0xFF000000, 0xFF8DCDF1,
).map { it.toInt() }

/**
 * C-0220: colour picker with ready colours, a palette (red / green / blue sliders or a hex value) and
 * transparency. [against] is the colour this one is read on or behind; under 4.5:1 a warning shows (FR-233).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPickerDialog(title: String, initial: Int, against: Int?, foreground: Boolean, allowAlpha: Boolean, onPick: (Int?) -> Unit, onDismiss: () -> Unit) {
    var argb by rememberSaveable { mutableStateOf(initial) }
    var hex by rememberSaveable { mutableStateOf(Contrast.toHex(initial)) }
    fun set(v: Int) { argb = v; hex = Contrast.toHex(v) }
    val a = (argb ushr 24) and 0xFF
    val r = (argb shr 16) and 0xFF
    val g = (argb shr 8) and 0xFF
    val b = argb and 0xFF
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.r1ac_color_presets), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PRESETS.forEach { c ->
                        val name = Contrast.toHex(c)
                        Box(
                            Modifier
                                .size(48.dp)
                                .padding(4.dp)
                                .background(Color(c), CircleShape)
                                .border(if ((argb or (0xFF shl 24)) == c) 3.dp else 1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable(role = Role.RadioButton) { set((c and 0x00FFFFFF) or (a shl 24)) }
                                .semantics { contentDescription = name },
                        )
                    }
                }
                Text(stringResource(R.string.r1ac_color_palette), style = MaterialTheme.typography.labelLarge)
                ChannelSlider(stringResource(R.string.r1ac_color_red), r) { set((argb and 0xFF00FFFF.toInt()) or (it shl 16)) }
                ChannelSlider(stringResource(R.string.r1ac_color_green), g) { set((argb and 0xFFFF00FF.toInt()) or (it shl 8)) }
                ChannelSlider(stringResource(R.string.r1ac_color_blue), b) { set((argb and 0xFFFFFF00.toInt()) or it) }
                if (allowAlpha) ChannelSlider(stringResource(R.string.r1ac_color_alpha), a) { set((argb and 0x00FFFFFF) or (it shl 24)) }
                OutlinedTextField(
                    value = hex,
                    onValueChange = { t -> hex = t.take(9); Contrast.parseHex(t)?.let { argb = if (allowAlpha) it else it or (0xFF shl 24) } },
                    label = { Text(stringResource(R.string.r1ac_color_hex)) },
                    singleLine = true,
                    isError = Contrast.parseHex(hex) == null,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth(),
                )
                val base = against ?: 0xFFFFFFFF.toInt()
                val shown = Contrast.over(argb, base)
                val fg = if (foreground) shown else (against ?: Contrast.onColor(shown))
                val bg = if (foreground) base else shown
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).background(Color(bg), RoundedCornerShape(8.dp)).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) { Text(stringResource(R.string.r1ac_color_preview), color = Color(fg)) }
                if (against != null && !Contrast.readable(fg, bg)) {
                    Text(
                        stringResource(R.string.r1ac_color_low_contrast, String.format(java.util.Locale.US, "%.1f", Contrast.ratio(fg, bg))),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = { onPick(argb); onDismiss() }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                TextButton(onClick = { onPick(null); onDismiss() }) { Text(stringResource(R.string.r1ac_color_default)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

@Composable
private fun ChannelSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    var local by remember(value) { mutableFloatStateOf(value.toFloat()) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.widthIn(min = 64.dp))
        Slider(
            value = local,
            onValueChange = { local = it; onChange(it.toInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f).semantics { contentDescription = label; stateDescription = value.toString() },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun r1acTopBarColors(): TopAppBarColors = R1acAppearance.topBarColors()
