package com.powerfast.browser.overlay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.powerfast.browser.R
import com.powerfast.browser.logic.OverlayPrefs
import com.powerfast.browser.ui.SwitchRow

/** Settings > Notifications > Floating window (SettingsNotifications2 artboard; FR-221). Main process. */
class OverlaySettingsActivity : ComponentActivity() {
    private var permission by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                Surface(Modifier.fillMaxSize()) { Screen() }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        permission = OverlayControl.canDraw(this)
        OverlayControl.sync(this)
    }

    @Composable
    private fun Screen() {
        val s = OverlaySettings.get(this)
        val p by s.flow.collectAsState()
        fun set(t: (OverlayPrefs) -> OverlayPrefs) { s.update(t); OverlayControl.sync(this) }
        Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Text(stringResource(R.string.overlay_title), Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.overlay_intro), Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall)
            if (!permission) {
                Text(stringResource(R.string.overlay_permission_needed), Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
                Button(onClick = { startActivity(OverlayControl.permissionIntent(this@OverlaySettingsActivity)) }, Modifier.padding(horizontal = 16.dp)) { Text(stringResource(R.string.overlay_grant)) }
            }
            SwitchRow(stringResource(R.string.overlay_enabled), p.enabled && permission) { v -> set { it.copy(enabled = v) } }
            Text(stringResource(R.string.overlay_stats), Modifier.padding(start = 16.dp, top = 12.dp), style = MaterialTheme.typography.titleSmall)
            SwitchRow(stringResource(R.string.overlay_stat_percent), p.showPercent) { v -> set { it.copy(showPercent = v) } }
            SwitchRow(stringResource(R.string.overlay_stat_speed), p.showSpeed) { v -> set { it.copy(showSpeed = v) } }
            SwitchRow(stringResource(R.string.overlay_stat_eta), p.showEta) { v -> set { it.copy(showEta = v) } }
            SwitchRow(stringResource(R.string.overlay_stat_count), p.showCount) { v -> set { it.copy(showCount = v) } }
            SwitchRow(stringResource(R.string.overlay_stat_names), p.showNames) { v -> set { it.copy(showNames = v) } }
            ColorRow(stringResource(R.string.overlay_text_color), p.textColor) { c -> set { it.copy(textColor = c) } }
            ColorRow(stringResource(R.string.overlay_bg_color), p.backgroundColor) { c -> set { it.copy(backgroundColor = c) } }
            ColorRow(stringResource(R.string.overlay_bar_color), p.progressColor) { c -> set { it.copy(progressColor = c) } }
            SliderRow(stringResource(R.string.overlay_transparency), p.transparency, 10..100) { v -> set { it.copy(transparency = v) } }
            SliderRow(stringResource(R.string.overlay_width), p.widthDp, 120..600) { v -> set { it.copy(widthDp = v) } }
            SliderRow(stringResource(R.string.overlay_line_height), p.lineHeightDp, 16..80) { v -> set { it.copy(lineHeightDp = v) } }
            SliderRow(stringResource(R.string.overlay_text_size), p.textSizeSp, 6..24) { v -> set { it.copy(textSizeSp = v) } }
            Text(stringResource(R.string.overlay_alignment), Modifier.padding(start = 16.dp, top = 12.dp), style = MaterialTheme.typography.titleSmall)
            Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                for ((v, l) in listOf("TOP" to R.string.overlay_top, "CENTER" to R.string.overlay_center, "BOTTOM" to R.string.overlay_bottom)) {
                    RadioButton(p.vertical == v, { set { it.copy(vertical = v) } }); Text(stringResource(l))
                }
            }
            Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                for ((v, l) in listOf("START" to R.string.overlay_start, "CENTER" to R.string.overlay_center, "END" to R.string.overlay_end)) {
                    RadioButton(p.horizontal == v, { set { it.copy(horizontal = v) } }); Text(stringResource(l))
                }
            }
            SliderRow(stringResource(R.string.overlay_offset_x), p.offsetXDp, 0..300) { v -> set { it.copy(offsetXDp = v) } }
            SliderRow(stringResource(R.string.overlay_offset_y), p.offsetYDp, 0..600) { v -> set { it.copy(offsetYDp = v) } }
        }
    }

    @Composable
    private fun SliderRow(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
        var v by remember(value) { mutableStateOf(value.toFloat()) }
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text("$label: ${v.toInt()}")
            Slider(value = v, onValueChange = { v = it }, onValueChangeFinished = { onChange(v.toInt()) }, valueRange = range.first.toFloat()..range.last.toFloat())
        }
    }

    @Composable
    private fun ColorRow(label: String, value: Long, onChange: (Long) -> Unit) {
        val palette = listOf(0xFFFFFFFF, 0xFF000000, 0xFF2196F3, 0xFF4CAF50, 0xFFFFC107, 0xFFF44336, 0xFF9C27B0, 0xFF607D8B)
        val names = listOf(R.string.c_white, R.string.c_black, R.string.c_blue, R.string.c_green, R.string.c_amber, R.string.c_red, R.string.c_purple, R.string.c_grey)
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text(label)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                palette.forEachIndexed { i, c ->
                    val name = stringResource(names[i])
                    Box(Modifier.size(32.dp).background(Color(c.toInt())).border(if (c == value) 3.dp else 1.dp, MaterialTheme.colorScheme.outline)
                        .clickable { onChange(c) }.semantics { contentDescription = name })
                }
            }
        }
    }
}
