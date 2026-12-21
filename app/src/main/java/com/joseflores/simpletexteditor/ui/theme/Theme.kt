package com.joseflores.simpletexteditor.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Palette of the app. Kept as plain ARGB values so the contrast of every pair
 * used on screen can be checked by an automated test.
 */
object Palette {
    const val LIGHT_BACKGROUND: Long = 0xFFFFFBFE
    const val LIGHT_SURFACE: Long = 0xFFFFFBFE
    const val LIGHT_ON_SURFACE: Long = 0xFF1A1C1E
    const val LIGHT_SURFACE_VARIANT: Long = 0xFFDCE5E2
    const val LIGHT_ON_SURFACE_VARIANT: Long = 0xFF1A1C1E
    const val LIGHT_PRIMARY: Long = 0xFF00695C
    const val LIGHT_ON_PRIMARY: Long = 0xFFFFFFFF
    const val LIGHT_PRIMARY_CONTAINER: Long = 0xFF9FF2E4
    const val LIGHT_ON_PRIMARY_CONTAINER: Long = 0xFF00201C
    const val LIGHT_ERROR: Long = 0xFFB3261E
    const val LIGHT_ON_ERROR: Long = 0xFFFFFFFF
    const val LIGHT_OUTLINE: Long = 0xFF6F7A78

    const val DARK_BACKGROUND: Long = 0xFF0F1416
    const val DARK_SURFACE: Long = 0xFF0F1416
    const val DARK_ON_SURFACE: Long = 0xFFE2E4E5
    const val DARK_SURFACE_VARIANT: Long = 0xFF1E2A2C
    const val DARK_ON_SURFACE_VARIANT: Long = 0xFFD5E3E0
    const val DARK_PRIMARY: Long = 0xFF4FD1C5
    const val DARK_ON_PRIMARY: Long = 0xFF00332E
    const val DARK_PRIMARY_CONTAINER: Long = 0xFF005046
    const val DARK_ON_PRIMARY_CONTAINER: Long = 0xFF9FF2E4
    const val DARK_ERROR: Long = 0xFFFFB4AB
    const val DARK_ON_ERROR: Long = 0xFF690005
    const val DARK_OUTLINE: Long = 0xFF8A9694
}

private val LightColors = lightColorScheme(
    primary = Color(Palette.LIGHT_PRIMARY),
    onPrimary = Color(Palette.LIGHT_ON_PRIMARY),
    primaryContainer = Color(Palette.LIGHT_PRIMARY_CONTAINER),
    onPrimaryContainer = Color(Palette.LIGHT_ON_PRIMARY_CONTAINER),
    secondary = Color(Palette.LIGHT_PRIMARY),
    onSecondary = Color(Palette.LIGHT_ON_PRIMARY),
    secondaryContainer = Color(Palette.LIGHT_PRIMARY_CONTAINER),
    onSecondaryContainer = Color(Palette.LIGHT_ON_PRIMARY_CONTAINER),
    background = Color(Palette.LIGHT_BACKGROUND),
    onBackground = Color(Palette.LIGHT_ON_SURFACE),
    surface = Color(Palette.LIGHT_SURFACE),
    onSurface = Color(Palette.LIGHT_ON_SURFACE),
    surfaceVariant = Color(Palette.LIGHT_SURFACE_VARIANT),
    onSurfaceVariant = Color(Palette.LIGHT_ON_SURFACE_VARIANT),
    error = Color(Palette.LIGHT_ERROR),
    onError = Color(Palette.LIGHT_ON_ERROR),
    outline = Color(Palette.LIGHT_OUTLINE),
)

private val DarkColors = darkColorScheme(
    primary = Color(Palette.DARK_PRIMARY),
    onPrimary = Color(Palette.DARK_ON_PRIMARY),
    primaryContainer = Color(Palette.DARK_PRIMARY_CONTAINER),
    onPrimaryContainer = Color(Palette.DARK_ON_PRIMARY_CONTAINER),
    secondary = Color(Palette.DARK_PRIMARY),
    onSecondary = Color(Palette.DARK_ON_PRIMARY),
    secondaryContainer = Color(Palette.DARK_PRIMARY_CONTAINER),
    onSecondaryContainer = Color(Palette.DARK_ON_PRIMARY_CONTAINER),
    background = Color(Palette.DARK_BACKGROUND),
    onBackground = Color(Palette.DARK_ON_SURFACE),
    surface = Color(Palette.DARK_SURFACE),
    onSurface = Color(Palette.DARK_ON_SURFACE),
    surfaceVariant = Color(Palette.DARK_SURFACE_VARIANT),
    onSurfaceVariant = Color(Palette.DARK_ON_SURFACE_VARIANT),
    error = Color(Palette.DARK_ERROR),
    onError = Color(Palette.DARK_ON_ERROR),
    outline = Color(Palette.DARK_OUTLINE),
)

@Composable
fun SimpleTextEditorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
