package com.dtechsaurabh.notly.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * User-selectable theme preference (Settings ▸ Appearance).
 */
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

private val LightColorScheme = lightColorScheme(
    primary = NotlyColors.royalBlue,
    onPrimary = NotlyColors.surfaceWhite,
    primaryContainer = NotlyColors.softBlue,
    onPrimaryContainer = NotlyColors.deepNavy,
    secondary = NotlyColors.accentAmber,
    onSecondary = NotlyColors.deepShadow,
    secondaryContainer = NotlyColors.paleGold,
    onSecondaryContainer = NotlyColors.bellShadow,
    tertiary = NotlyColors.cyanHighlight,
    onTertiary = NotlyColors.deepShadow,
    background = NotlyColors.surfaceIceBlue,
    onBackground = NotlyColors.primaryText,
    surface = NotlyColors.surfaceWhite,
    onSurface = NotlyColors.primaryText,
    surfaceVariant = NotlyColors.surfaceOffWhite,
    onSurfaceVariant = NotlyColors.secondaryText,
    outline = NotlyColors.borderColor,
    outlineVariant = NotlyColors.softBlue,
    error = Color(0xFFDC2626),
    onError = NotlyColors.surfaceWhite,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    scrim = Color(0xFF000000),
    inverseSurface = NotlyColors.deepNavy,
    inverseOnSurface = NotlyColors.surfaceIceBlue,
    inversePrimary = NotlyColors.lightWave
)

private val DarkColorScheme = darkColorScheme(
    primary = NotlyColors.lightWave,
    onPrimary = NotlyColors.deepShadow,
    primaryContainer = NotlyColors.deepWaveMid,
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = NotlyColors.accentGold,
    onSecondary = NotlyColors.deepShadow,
    secondaryContainer = Color(0xFF4A3406),
    onSecondaryContainer = NotlyColors.paleGold,
    tertiary = NotlyColors.cyanHighlight,
    onTertiary = NotlyColors.deepShadow,
    background = NotlyColors.darkBackground,
    onBackground = NotlyColors.darkOnSurface,
    surface = NotlyColors.darkSurface,
    onSurface = NotlyColors.darkOnSurface,
    surfaceVariant = NotlyColors.darkSurfaceVariant,
    onSurfaceVariant = NotlyColors.darkOnSurfaceVariant,
    outline = NotlyColors.darkOutline,
    outlineVariant = Color(0xFF1D3560),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
    inverseSurface = NotlyColors.darkOnSurface,
    inverseOnSurface = NotlyColors.darkSurface,
    inversePrimary = NotlyColors.royalBlue
)

/**
 * Central Notly theme. Dynamic color is intentionally disabled so the brand
 * palette stays identical on every device.
 */
@Composable
fun NotlyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = NotlyTypography,
        shapes = NotlyShapes,
        content = content
    )
}
