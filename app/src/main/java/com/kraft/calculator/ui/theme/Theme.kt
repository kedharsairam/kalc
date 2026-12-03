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
 * Material colour scheme for the few stock components we still use (switches,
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

/**
 * Maps a persisted [AppTheme] to system-following colours.
 *
 * The in-app theme picker is gone, so [theme] is intentionally ignored: the
 * parameter stays only for source/data compatibility with stored settings.
 */
@Suppress("UNUSED_PARAMETER")
fun ThemeColors.fromTheme(theme: AppTheme, systemIsDark: Boolean): ThemeColors {
    return if (systemIsDark) KraftThemeColors.dark else KraftThemeColors.light
}

/** Active colours for the current tree, always light or dark (never a custom scheme). */
val LocalThemeColors = compositionLocalOf { KraftThemeColors.light }

@Composable
fun KraftTheme(
    colors: ThemeColors = KraftThemeColors.light,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (colors == KraftThemeColors.dark || colors == KraftThemeColors.amoledGrey)
        DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalThemeColors provides colors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KraftTypography,
            shapes = KraftShapes,
            content = content,
        )
    }
}
