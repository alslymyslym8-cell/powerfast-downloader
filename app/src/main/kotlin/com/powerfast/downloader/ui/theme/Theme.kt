package com.powerfast.downloader.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext

// Colours taken from the approved artboards (Main.dc.html, ListDark.dc.html):
// primary #0B5F86, text #15202B, secondary text #4A5560, error #8E2116, success #1E6B45, warning #8A4B0C.
private val LightColors = lightColorScheme(
    primary = Color(0xFF0B5F86),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCCE6F5),
    onPrimaryContainer = Color(0xFF00344D),
    secondary = Color(0xFF4A5560),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE4EA),
    onSecondaryContainer = Color(0xFF15202B),
    background = Color(0xFFF8FAFB),
    onBackground = Color(0xFF15202B),
    surface = Color(0xFFF8FAFB),
    onSurface = Color(0xFF15202B),
    surfaceVariant = Color(0xFFE3E8EC),
    onSurfaceVariant = Color(0xFF4A5560),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F5F7),
    surfaceContainer = Color(0xFFECF0F3),
    surfaceContainerHigh = Color(0xFFE6EBEE),
    surfaceContainerHighest = Color(0xFFE0E5E9),
    outline = Color(0xFF8A97A3),
    outlineVariant = Color(0xFFC6CED5),
    error = Color(0xFF8E2116),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD4),
    onErrorContainer = Color(0xFF410001),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8DCDF1),
    onPrimary = Color(0xFF00344D),
    primaryContainer = Color(0xFF004C6E),
    onPrimaryContainer = Color(0xFFCCE6F5),
    secondary = Color(0xFFBCC7D1),
    onSecondary = Color(0xFF26313B),
    secondaryContainer = Color(0xFF3C4752),
    onSecondaryContainer = Color(0xFFDCE4EA),
    background = Color(0xFF0F1418),
    onBackground = Color(0xFFE1E6EA),
    surface = Color(0xFF0F1418),
    onSurface = Color(0xFFE1E6EA),
    surfaceVariant = Color(0xFF3F4850),
    onSurfaceVariant = Color(0xFFBFC8D0),
    surfaceContainerLowest = Color(0xFF0A0F12),
    surfaceContainerLow = Color(0xFF171D21),
    surfaceContainer = Color(0xFF1B2125),
    surfaceContainerHigh = Color(0xFF252B30),
    surfaceContainerHighest = Color(0xFF30363B),
    outline = Color(0xFF89939C),
    outlineVariant = Color(0xFF3F4850),
    error = Color(0xFFFFB4A8),
    onError = Color(0xFF690002),
    errorContainer = Color(0xFF8E2116),
    onErrorContainer = Color(0xFFFFDAD4),
)

/** Success and warning tones that Material 3 does not define. State is never shown by colour alone. */
@Immutable
data class ExtraColors(
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
)

private val LightExtra = ExtraColors(Color(0xFFCFEBDB), Color(0xFF1E6B45), Color(0xFFFCE3C8), Color(0xFF8A4B0C))
private val DarkExtra = ExtraColors(Color(0xFF1E4D35), Color(0xFFB4E5C8), Color(0xFF5A3510), Color(0xFFFFD9B3))

val LocalExtraColors = staticCompositionLocalOf { LightExtra }

/** [theme] is the Settings value: "system" | "light" | "dark". */
@Composable
fun PowerFastTheme(theme: String, dynamicColor: Boolean, content: @Composable () -> Unit) {
    val dark = when (theme) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val scheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    val appearance = rememberAppearance()
    androidx.compose.runtime.SideEffect {
        com.powerfast.downloader.ui.common.Fmt.easternDigits = appearance.easternDigits
    }
    val custom = scheme.copy(
        primary = appearance.accent?.let { Color(it).compositeOver(scheme.surface) } ?: scheme.primary,
        surface = appearance.surface?.let { Color(it).compositeOver(scheme.surface) } ?: scheme.surface,
        background = appearance.surface?.let { Color(it).compositeOver(scheme.background) } ?: scheme.background,
    )
    CompositionLocalProvider(LocalAppearance provides appearance, LocalExtraColors provides if (dark) DarkExtra else LightExtra) {
        MaterialTheme(colorScheme = custom, content = content)
    }
}

@Composable
fun isDarkTheme(theme: String): Boolean = when (theme) {
    "light" -> false
    "dark" -> true
    else -> isSystemInDarkTheme()
}
