package com.powerfast.downloader.r1ac

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloads.r1ac.Contrast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Colours the user chose (FR-233): accent, toolbar, toolbar text and background, over the theme of the app. */
object R1acAppearance {
    private fun colour(context: Context, key: String): Int? {
        val p = context.r1ac()
        return if (p.getBoolean(K.INDIVIDUAL, false) && p.contains(key)) p.getInt(key, 0) else null
    }

    /** Called by PowerFastTheme: the scheme with the user's individual colours (C-0221, C-0244). */
    @Composable
    fun apply(scheme: ColorScheme): ColorScheme {
        R1acLive.tick
        val context = LocalContext.current
        var out = scheme
        colour(context, K.ACCENT)?.let { accent ->
            val a = accent or (0xFF shl 24)
            out = out.copy(
                primary = Color(a),
                onPrimary = Color(Contrast.onColor(a)),
                primaryContainer = Color(Contrast.over((a and 0x00FFFFFF) or (0x33 shl 24), out.surface.toArgb())),
                onPrimaryContainer = out.onSurface,
            )
        }
        colour(context, K.BACKGROUND)?.let { bg ->
            val b = bg or (0xFF shl 24)
            val on = Color(Contrast.onColor(b))
            out = out.copy(background = Color(b), surface = Color(b), onBackground = on, onSurface = on)
        }
        return out
    }

    /** Toolbar colours (C-0219). The transparency of the chosen colour is kept: the page shows through. */
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun topBarColors(): TopAppBarColors {
        R1acLive.tick
        val context = LocalContext.current
        val bar = colour(context, K.TOOLBAR) ?: return TopAppBarDefaults.topAppBarColors()
        val solid = Contrast.over(bar, MaterialTheme.colorScheme.surface.toArgb())
        val text = colour(context, K.TOOLBAR_TEXT)?.let { it or (0xFF shl 24) } ?: Contrast.onColor(solid)
        return TopAppBarDefaults.topAppBarColors(
            containerColor = Color(bar),
            scrolledContainerColor = Color(bar),
            titleContentColor = Color(text),
            navigationIconContentColor = Color(text),
            actionIconContentColor = Color(text),
        )
    }

    private val ICON_TINTS = listOf(0xFF1565C0, 0xFF2E7D32, 0xFFB25600, 0xFF6A1B9A, 0xFF00695C, 0xFFAD1457, 0xFF8A6D00, 0xFF37474F).map { it.toInt() }
    private val ICON_TINTS_DARK = listOf(0xFF90CAF9, 0xFFA5D6A7, 0xFFFFCC80, 0xFFCE93D8, 0xFF80CBC4, 0xFFF48FB1, 0xFFE6EE9C, 0xFFB0BEC5).map { it.toInt() }

    /**
     * C-0245: coloured icons in menus and dialogs. Colour is decoration only: every icon sits beside its text
     * label. When the switch is off, null lets the caller use the default icon colour.
     */
    @Composable
    fun iconTint(index: Int): Color? {
        if (!r1acPrefs().getBoolean(K.COLOURED_ICONS, true)) return null
        val dark = Contrast.luminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.3
        val list = if (dark) ICON_TINTS_DARK else ICON_TINTS
        return Color(list[index.mod(list.size)])
    }
}

/** C-0210: the quick dark-theme toggle. Stores "dark" or "light" in Settings.theme, which applies at once. */
@Composable
fun DarkToggle(dark: Boolean, tint: Color? = null) {
    IconButton(onClick = {
        CoroutineScope(Dispatchers.Default).launch { runCatching { AppGraph.api.updateSettings { it.copy(theme = if (dark) "light" else "dark") } } }
    }) {
        Icon(
            if (dark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = stringResource(if (dark) R.string.r1ac_theme_to_light else R.string.r1ac_theme_to_dark),
            tint = tint ?: androidx.compose.material3.LocalContentColor.current,
        )
    }
}

/** True on tablets and other wide windows (also a phone window made wide in split-screen or freeform). */
@Composable
fun isWideWindow(): Boolean = LocalConfiguration.current.screenWidthDp >= 840

const val HOME_DOWNLOADS = 0
const val HOME_TORRENTS = 1
const val HOME_MORE = 2
const val HOME_BROWSER = 3

/**
 * The home frame. Phones: the bottom bar. Tablets and wide windows (C-0239, C-0246): a permanent side menu,
 * unless "Hide the side menu" is on. Entries follow Settings › Interface › "Show in menu" (ADM-0347).
 */
@Composable
fun R1acAdaptiveHome(selected: Int, dark: Boolean, onSelect: (Int) -> Unit, content: @Composable () -> Unit) {
    val p = r1acPrefs()
    val showTorrents = p.getBoolean(K.MENU_TORRENTS, true)
    val showBrowser = p.getBoolean(K.MENU_BROWSER, true)
    val side = isWideWindow() && !p.getBoolean(K.HIDE_SIDE_MENU, false)
    if (side) {
        Row(Modifier.fillMaxSize()) {
            PermanentDrawerSheet(Modifier.width(260.dp).fillMaxHeight()) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(start = 12.dp, bottom = 8.dp)) {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f).semantics { heading() })
                        DarkToggle(dark)
                    }
                    NavigationDrawerItem(
                        selected = selected == HOME_DOWNLOADS, onClick = { onSelect(HOME_DOWNLOADS) },
                        icon = { Icon(Icons.Filled.Download, contentDescription = null) }, label = { Text(stringResource(R.string.nav_downloads)) },
                    )
                    if (showTorrents) {
                        NavigationDrawerItem(
                            selected = selected == HOME_TORRENTS, onClick = { onSelect(HOME_TORRENTS) },
                            icon = { Icon(Icons.Filled.Hub, contentDescription = null) }, label = { Text(stringResource(R.string.nav_torrents)) },
                        )
                    }
                    if (showBrowser) {
                        NavigationDrawerItem(
                            selected = selected == HOME_BROWSER, onClick = { onSelect(HOME_BROWSER) },
                            icon = { Icon(Icons.Filled.Public, contentDescription = null) }, label = { Text(stringResource(R.string.nav_browser)) },
                        )
                    }
                    NavigationDrawerItem(
                        selected = selected == HOME_MORE, onClick = { onSelect(HOME_MORE) },
                        icon = { Icon(Icons.Filled.MoreHoriz, contentDescription = null) }, label = { Text(stringResource(R.string.nav_more)) },
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
            VerticalDivider()
            Box(Modifier.weight(1f).fillMaxHeight()) { content() }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
            NavigationBar {
                NavigationBarItem(
                    selected = selected == HOME_DOWNLOADS, onClick = { onSelect(HOME_DOWNLOADS) },
                    icon = { Icon(Icons.Filled.Download, contentDescription = null) }, label = { Text(stringResource(R.string.nav_downloads)) },
                )
                if (showTorrents) {
                    NavigationBarItem(
                        selected = selected == HOME_TORRENTS, onClick = { onSelect(HOME_TORRENTS) },
                        icon = { Icon(Icons.Filled.Hub, contentDescription = null) }, label = { Text(stringResource(R.string.nav_torrents)) },
                    )
                }
                if (showBrowser) {
                    NavigationBarItem(
                        selected = selected == HOME_BROWSER, onClick = { onSelect(HOME_BROWSER) },
                        icon = { Icon(Icons.Filled.Public, contentDescription = null) }, label = { Text(stringResource(R.string.nav_browser)) },
                    )
                }
                NavigationBarItem(
                    selected = selected == HOME_MORE, onClick = { onSelect(HOME_MORE) },
                    icon = { Icon(Icons.Filled.MoreHoriz, contentDescription = null) }, label = { Text(stringResource(R.string.nav_more)) },
                )
            }
        }
    }
}

/** Tablet list + details (C-0239): the list stays on the start side while a download's details are open. */
@Composable
fun R1acTwoPane(list: @Composable () -> Unit, detail: @Composable () -> Unit) {
    if (isWideWindow()) {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(0.45f).fillMaxHeight()) { list() }
            VerticalDivider()
            Box(Modifier.weight(0.55f).fillMaxHeight()) { detail() }
        }
    } else {
        detail()
    }
}
