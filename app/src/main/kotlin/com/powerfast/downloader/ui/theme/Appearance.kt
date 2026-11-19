package com.powerfast.downloader.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

internal data class Appearance(
    val accent: Int? = null,
    val toolbar: Int? = null,
    val surface: Int? = null,
    val coloredIcons: Boolean = false,
    val hideSideMenu: Boolean = false,
    val showBrowser: Boolean = true,
    val showTorrents: Boolean = true,
    val easternDigits: Boolean = false,
)

internal val LocalAppearance = staticCompositionLocalOf { Appearance() }

private fun SharedPreferences.customColor(key: String) = if (contains(key)) getInt(key, 0) else null

internal fun SharedPreferences.appearance() = Appearance(
    customColor("accent"), customColor("toolbar"), customColor("surface"),
    getBoolean("colored_icons", false), getBoolean("hide_side_menu", false),
    getBoolean("show_browser", true), getBoolean("show_torrents", true), getBoolean("eastern_digits", false),
)

internal fun Context.appearancePreferences(): SharedPreferences =
    getSharedPreferences("appearance", Context.MODE_PRIVATE)

@Composable
internal fun rememberAppearance(): Appearance {
    val prefs = LocalContext.current.appearancePreferences()
    var appearance by remember(prefs) { mutableStateOf(prefs.appearance()) }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> appearance = prefs.appearance() }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        appearance = prefs.appearance()
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return appearance
}

internal fun contrast(foreground: Color, background: Color): Float {
    val fg = foreground.compositeOver(background).luminance()
    val bg = background.luminance()
    return (maxOf(fg, bg) + 0.05f) / (minOf(fg, bg) + 0.05f)
}

@Composable
internal fun menuIconColor(): Color =
    if (LocalAppearance.current.coloredIcons) MaterialTheme.colorScheme.primary else LocalContentColor.current

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun appearanceToolbarColors() = TopAppBarDefaults.topAppBarColors(
    containerColor = LocalAppearance.current.toolbar?.let { Color(it).compositeOver(MaterialTheme.colorScheme.surface) }
        ?: Color.Unspecified,
)
