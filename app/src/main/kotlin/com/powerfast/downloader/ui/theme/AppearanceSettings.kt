package com.powerfast.downloader.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow

private enum class Target(val key: String, val label: Int) {
    ACCENT("accent", R.string.ap_accent), TOOLBAR("toolbar", R.string.ap_toolbar), SURFACE("surface", R.string.ap_surface),
}

/** C-0219..C-0221, C-0244, C-0245. Each control previews locally and commits only on Apply. */
@Composable
internal fun AppearanceSettings() {
    val prefs = LocalContext.current.appearancePreferences()
    val settings = LocalAppearance.current
    var dialog by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { dialog = true }) { Text(stringResource(R.string.ap_title)) }
    if (!dialog) return
    var target by rememberSaveable { mutableStateOf(Target.ACCENT) }
    val scheme = MaterialTheme.colorScheme
    val current = when (target) {
        Target.ACCENT -> settings.accent ?: scheme.primary.toArgb()
        Target.TOOLBAR -> settings.toolbar ?: scheme.surface.toArgb()
        Target.SURFACE -> settings.surface ?: scheme.surface.toArgb()
    }
    var argb by rememberSaveable(target, current) { mutableIntStateOf(current) }
    val foreground = if (target == Target.ACCENT) scheme.onPrimary else scheme.onSurface
    AlertDialog(
        onDismissRequest = { dialog = false },
        title = { Text(stringResource(R.string.ap_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Target.entries.forEach { option ->
                    FilterChip(selected = target == option, onClick = { target = option },
                        label = { Text(stringResource(option.label)) })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0xff07547b.toInt(), 0xff6650a4.toInt(), 0xff286347.toInt(), 0xffa13632.toInt()).forEachIndexed { i, preset ->
                        val desc = stringResource(R.string.ap_preset, i + 1)
                        FilledIconButton(onClick = { argb = preset }, modifier = Modifier.size(44.dp).semantics { contentDescription = desc },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(preset))) {
                            if (argb == preset) Text("✓", color = Color.White)
                        }
                    }
                }
                val channels = listOf(16 to R.string.ap_red, 8 to R.string.ap_green, 0 to R.string.ap_blue, 24 to R.string.ap_opacity)
                for ((shift, label) in channels) {
                    val value = (argb ushr shift) and 255
                    val name = stringResource(label)
                    Text(stringResource(R.string.ap_value, name, value))
                    Slider(value = value.toFloat(), onValueChange = { selected ->
                        argb = (argb and (255 shl shift).inv()) or (selected.toInt() shl shift)
                    }, valueRange = 0f..255f, modifier = Modifier.semantics { contentDescription = name })
                }
                val background = Color(argb).compositeOver(scheme.background)
                Surface(color = background, contentColor = foreground) {
                    Text(stringResource(target.label), Modifier.padding(8.dp))
                }
                val lowContrast = contrast(foreground, background) < 4.5f ||
                    (target == Target.ACCENT && contrast(Color(argb), scheme.surface) < 4.5f)
                if (lowContrast) Text(stringResource(R.string.ap_contrast), color = scheme.error)
                SwitchRow(label = stringResource(R.string.ap_icons), checked = settings.coloredIcons) {
                    prefs.edit().putBoolean("colored_icons", it).apply()
                }
                SwitchRow(label = stringResource(R.string.ap_hide_side), checked = settings.hideSideMenu) {
                    prefs.edit().putBoolean("hide_side_menu", it).apply()
                }
                SwitchRow(label = stringResource(R.string.ap_show_browser), checked = settings.showBrowser) {
                    prefs.edit().putBoolean("show_browser", it).apply()
                }
                SwitchRow(label = stringResource(R.string.ap_show_torrents), checked = settings.showTorrents) {
                    prefs.edit().putBoolean("show_torrents", it).apply()
                }
                SwitchRow(label = stringResource(R.string.ap_eastern), checked = settings.easternDigits) {
                    prefs.edit().putBoolean("eastern_digits", it).apply()
                }
                TextButton(onClick = { prefs.edit().remove(target.key).apply(); dialog = false }) {
                    Text(stringResource(R.string.ap_reset))
                }
            }
        },
        confirmButton = { TextButton(onClick = { prefs.edit().putInt(target.key, argb).apply(); dialog = false }) {
            Text(stringResource(R.string.ap_apply))
        } },
        dismissButton = { TextButton(onClick = { dialog = false }) { Text(stringResource(R.string.action_cancel)) } },
    )
}
