package com.kraft.calculator.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Apple-like system palette.
 *
 * The keypad speaks with exactly one accent — orange — on neutral system surfaces.
 * Every other accent colour from the old scheme has been retired: destructive red is
 * reserved for clearing history, and blue/green/purple no longer carry keypad meaning.
 */

// -- Backgrounds & surfaces (iOS systemGrouped / secondaryGrouped / tertiaryGrouped) --
val BackgroundLight = Color(0xFFF2F2F7)
val BackgroundDark = Color(0xFF000000)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF1C1C1E)
val SurfaceSecondaryLight = Color(0xFFF2F2F7)
val SurfaceSecondaryDark = Color(0xFF2C2C2E)
val SurfaceTertiaryLight = Color(0xFFE5E5EA)
val SurfaceTertiaryDark = Color(0xFF3A3A3C)

/**
 * Apple Calculator's three key tiers. Number keys stay graphite in both appearances — Apple's
 * calculator is graphite regardless of system light/dark — while utility keys are the light gray
 * tier with dark ink. Operators are orange with *white* glyphs, as in Apple's Calculator.
 */
val NumberKeySurface = Color(0xFF333333)
val UtilitySurfaceLight = Color(0xFFD1D1D6)
val UtilitySurfaceDark = Color(0xFFA5A5A5)
val OnUtilityKey = Color(0xFF000000)
/** White glyphs on orange — the first-party calculator's operator/equals treatment. */
val OnAccent = Color(0xFFFFFFFF)
/** Labels on the graphite tier: white for digits, soft white for secondary functions. */
val OnGraphite = Color(0xFFFFFFFF)
val OnGraphiteSecondary = Color(0xFFEBEBF5)

// AMOLED grey variant retained for persisted AppTheme values; never selected by the UI.
val BackgroundDarkGrey = Color(0xFF121212)
val SurfaceDarkGrey = Color(0xFF1E1E1E)
val SurfaceSecondaryDarkGrey = Color(0xFF2A2A2A)
val SurfaceTertiaryDarkGrey = Color(0xFF3A3A3A)

// -- Text --
val TextPrimaryLight = Color(0xFF000000)
val TextPrimaryDark = Color(0xFFFFFFFF)
val TextSecondaryLight = Color(0xFF3A3A3C)
val TextSecondaryDark = Color(0xFFEBEBF5)
val TextTertiaryLight = Color(0xFF8E8E93)
val TextTertiaryDark = Color(0xFF98989F)

// -- Separators --
val SeparatorLight = Color(0xFFC6C6C8)
val SeparatorDark = Color(0xFF38383A)

// -- The one keypad accent: system orange --
val AccentOrange = Color(0xFFFF9500)
val AccentOrangeDark = Color(0xFFFF9F0A)
/** Accessible orange for small labels on light grouped backgrounds. */
val AccentOrangeLight = Color(0xFF9A4B00)
/** Dark ink on orange fills — contrast-safe for operators and equals. */
val DarkOnAccent = Color(0xFF1C1C1E)

// -- Destructive red (history clear only) --
val AccentRed = Color(0xFFFF453A)
/** Accessible red for small "Clear" labels on light grouped backgrounds. */
val AccentRedLight = Color(0xFFC62828)

// -- Neutral control fill -----------------------------------------------------
// Legacy `accentBlue` field name is kept for source compatibility with the tools
// screen, but its value is now a neutral gray: selected controls read as system
// chrome, never as a bright brand accent.
val ControlFillLight = Color(0xFF3A3A3C)
val ControlFillDark = Color(0xFF636366)

// -- Segmented control (Apple-style: white thumb in light, gray thumb in dark) --
val SegmentSelectedLight = Color(0xFFFFFFFF)
val SegmentSelectedDark = Color(0xFF636366)
val OnSegmentSelectedLight = Color(0xFF000000)
val OnSegmentSelectedDark = Color(0xFFFFFFFF)

@Immutable
data class ThemeColors(
    val background: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val surfaceTertiary: Color,
    /** Graphite number-key fill, identical in light and dark like Apple's Calculator. */
    val numberSurface: Color,
    /** Light-gray utility tier; paired with [onUtility] for dark ink. */
    val utilitySurface: Color,
    val onUtility: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val separator: Color,
    /** Neutral selected-control fill. Legacy name retained for compatibility. */
    val accentBlue: Color,
    /** Destructive action only (history clear). */
    val accentRed: Color,
    /** Neutral legacy alias — no keypad meaning. */
    val accentGreen: Color,
    /** The keypad accent: orange. */
    val accentOrange: Color,
    /** Neutral legacy alias — no keypad meaning. */
    val accentYellow: Color,
    /** Neutral legacy alias — no keypad meaning. */
    val accentPurple: Color,
    /** Orange equals fill, paired with dark ink. */
    val accentEquals: Color,
    val segmentSelected: Color,
    val onSegmentSelected: Color,
)

object KraftThemeColors {
    val light = ThemeColors(
        background = BackgroundLight,
        surface = SurfaceLight,
        surfaceSecondary = SurfaceSecondaryLight,
        surfaceTertiary = SurfaceTertiaryLight,
        numberSurface = NumberKeySurface,
        utilitySurface = UtilitySurfaceLight,
        onUtility = OnUtilityKey,
        onAccent = OnAccent,
        textPrimary = TextPrimaryLight,
        textSecondary = TextSecondaryLight,
        textTertiary = TextTertiaryLight,
        separator = SeparatorLight,
        accentBlue = ControlFillLight,
        accentRed = AccentRedLight,
        accentGreen = TextSecondaryLight,
        accentOrange = AccentOrange,
        accentYellow = TextSecondaryLight,
        accentPurple = TextSecondaryLight,
        accentEquals = AccentOrange,
        segmentSelected = SegmentSelectedLight,
        onSegmentSelected = OnSegmentSelectedLight,
    )

    val dark = ThemeColors(
        background = BackgroundDark,
        surface = SurfaceDark,
        surfaceSecondary = SurfaceSecondaryDark,
        surfaceTertiary = SurfaceTertiaryDark,
        numberSurface = NumberKeySurface,
        utilitySurface = UtilitySurfaceDark,
        onUtility = OnUtilityKey,
        onAccent = OnAccent,
        textPrimary = TextPrimaryDark,
        textSecondary = TextSecondaryDark,
        textTertiary = TextTertiaryDark,
        separator = SeparatorDark,
        accentBlue = ControlFillDark,
        accentRed = AccentRed,
        accentGreen = TextSecondaryDark,
        accentOrange = AccentOrangeDark,
        accentYellow = TextSecondaryDark,
        accentPurple = TextSecondaryDark,
        accentEquals = AccentOrangeDark,
        segmentSelected = SegmentSelectedDark,
        onSegmentSelected = OnSegmentSelectedDark,
    )

    /** Dark-grey variant kept only so persisted AppTheme.AMOLED still resolves. */
    val amoledGrey = ThemeColors(
        background = BackgroundDarkGrey,
        surface = SurfaceDarkGrey,
        surfaceSecondary = SurfaceSecondaryDarkGrey,
        surfaceTertiary = SurfaceTertiaryDarkGrey,
        numberSurface = NumberKeySurface,
        utilitySurface = UtilitySurfaceDark,
        onUtility = OnUtilityKey,
        onAccent = OnAccent,
        textPrimary = TextPrimaryDark,
        textSecondary = TextSecondaryDark,
        textTertiary = TextTertiaryDark,
        separator = SeparatorDark,
        accentBlue = ControlFillDark,
        accentRed = AccentRed,
        accentGreen = TextSecondaryDark,
        accentOrange = AccentOrangeDark,
        accentYellow = TextSecondaryDark,
        accentPurple = TextSecondaryDark,
        accentEquals = AccentOrangeDark,
        segmentSelected = SegmentSelectedDark,
        onSegmentSelected = OnSegmentSelectedDark,
    )
}

// Widget palette: one action color and its contrast-safe ink, declared once with a reason.
// Day orange mirrors the app keypad; night uses the shared Aurora orange. The ink is Apple's
// near-black label color so it stays legible on both.
val WidgetOrangeDay = Color(0xFFFF9500)
val WidgetOnOrange = Color(0xFF1C1C1E)
