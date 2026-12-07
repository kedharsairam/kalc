package com.kraft.calculator.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.kraft.calculator.data.AppTheme
import com.kraft.ui.tokens.KraftRadius

/**
 * Material colour scheme for the stock components still in use (switches,
 * sliders, dialogs, sheets). Kept neutral on purpose: the keypad's orange lives
 * in [ThemeColors] and is never promoted to a global Material accent.
 */
private val LightColorScheme = lightColorScheme(
    primary = ControlFillLight,
    onPrimary = Color.White,
    secondary = ControlFillLight,
    onSecondary = Color.White,
    error = AccentRedLight,
    onError = Color.White,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceSecondaryLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = SeparatorLight,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = ControlFillDark,
    onPrimary = OnSegmentSelectedDark,
    secondary = ControlFillDark,
    onSecondary = OnSegmentSelectedDark,
    error = AccentRed,
    onError = OnSegmentSelectedDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceSecondaryDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = SeparatorDark,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
)

val KraftShapes = Shapes(
    small = RoundedCornerShape(KraftRadius.Small),
    medium = RoundedCornerShape(KraftRadius.Standard),
    large = RoundedCornerShape(KraftRadius.Medium),
    extraLarge = RoundedCornerShape(KraftRadius.Hero),
)

/** Maps a persisted [AppTheme] to the active palette. */
fun ThemeColors.fromTheme(theme: AppTheme, systemIsDark: Boolean): ThemeColors = when (theme) {
    AppTheme.SYSTEM -> if (systemIsDark) KraftThemeColors.dark else KraftThemeColors.light
    AppTheme.LIGHT -> KraftThemeColors.light
    AppTheme.DARK -> KraftThemeColors.dark
    AppTheme.AMOLED -> KraftThemeColors.amoledGrey
}

/** Active colours for the current tree, always light or dark (never a custom scheme). */
val LocalThemeColors = compositionLocalOf { KraftThemeColors.light }

@Composable
fun KraftTheme(
    colors: ThemeColors = KraftThemeColors.light,
    content: @Composable () -> Unit,
) {
    // Derive the scheme from the actual background so a copy() with dynamic accents
    // still resolves dark. Identity comparison failed once colours were copied.
    val bg = colors.background
    val luminance = 0.2126f * bg.red + 0.7152f * bg.green + 0.0722f * bg.blue
    val colorScheme = if (luminance < 0.5f) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalThemeColors provides colors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KraftTypography,
            shapes = KraftShapes,
            content = content,
        )
    }
}
