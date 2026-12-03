package com.kraft.calculator.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.kraft.calculator.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kraft.ui.tokens.KraftTypeScale
import androidx.compose.ui.unit.dp

/**
 * Inter — an open, SF Pro-adjacent UI face. Bundled so the app keeps its typography offline and
 * does not fall back to Roboto, which reads as stock Android rather than first-party.
 */
val KalcFontFamily = FontFamily(Font(R.font.inter))

val KraftTypography = Typography(
    displayLarge = TextStyle(fontSize = KraftTypeScale.LargeTitle, fontWeight = FontWeight.Normal, fontFamily = KalcFontFamily),
    displayMedium = TextStyle(fontSize = KraftTypeScale.Title1, fontWeight = FontWeight.Normal, fontFamily = KalcFontFamily),
    displaySmall = TextStyle(fontSize = KraftTypeScale.Title2, fontWeight = FontWeight.Normal, fontFamily = KalcFontFamily),
    headlineLarge = TextStyle(fontSize = KraftTypeScale.Title3, fontWeight = FontWeight.SemiBold, fontFamily = KalcFontFamily),
    headlineMedium = TextStyle(fontSize = KraftTypeScale.Headline, fontWeight = FontWeight.SemiBold, fontFamily = KalcFontFamily),
    headlineSmall = TextStyle(fontSize = KraftTypeScale.Headline, fontWeight = FontWeight.Normal, fontFamily = KalcFontFamily),
    titleLarge = TextStyle(fontSize = KraftTypeScale.Title3, fontWeight = FontWeight.SemiBold, fontFamily = KalcFontFamily),
    titleMedium = TextStyle(fontSize = KraftTypeScale.Callout, fontWeight = FontWeight.Medium, fontFamily = KalcFontFamily),
    titleSmall = TextStyle(fontSize = KraftTypeScale.Subheadline, fontWeight = FontWeight.Medium, fontFamily = KalcFontFamily),
    bodyLarge = TextStyle(fontSize = KraftTypeScale.Body, fontWeight = FontWeight.Normal, fontFamily = KalcFontFamily),
    bodyMedium = TextStyle(fontSize = KraftTypeScale.Subheadline, fontWeight = FontWeight.Normal, fontFamily = KalcFontFamily),
    bodySmall = TextStyle(fontSize = KraftTypeScale.Footnote, fontWeight = FontWeight.Normal, fontFamily = KalcFontFamily),
    labelLarge = TextStyle(fontSize = KraftTypeScale.Footnote, fontWeight = FontWeight.SemiBold, fontFamily = KalcFontFamily),
    labelMedium = TextStyle(fontSize = KraftTypeScale.Caption1, fontWeight = FontWeight.SemiBold, fontFamily = KalcFontFamily),
    labelSmall = TextStyle(fontSize = KraftTypeScale.Caption2, fontWeight = FontWeight.SemiBold, fontFamily = KalcFontFamily),
)
// ─── Display font sizes ──────────────────────────────────────────────────────
// Calculator-display-specific type scale.
// The hero result is intentionally larger than the standard KraftTypography scale — it is the
// primary read-out element and must occupy the display zone, not sit as small text in a void.
// Expression sizes are adaptive: shorter expressions render larger for visual weight.
object DisplayFontSizes {
    val heroResult = 104.sp
    val heroStep88 = 88.sp
    val heroStep60 = 60.sp
    val heroStep48 = 48.sp
    val heroStep40 = 40.sp
    val expressionShort = 24.sp
    val expressionMedium = 21.sp
    val expressionLong = 18.sp
    val expressionVeryLong = 14.sp
    val badge = KraftTypeScale.Badge

  /**
   * Secondary money readouts — converter results, EMI and GST figures. Bold monospace at
   * 36sp: the same tabular figures as the 57sp hero, one step down because these screens
   * show several figures at once and five heroes would compete rather than reinforce.
   */
  val resultReadout = 36.sp

  /**
   * Past results in history — 24sp Bold monospace. Smaller than the live readouts because a
   * history card shows several entries and five 36sp figures would compete; larger than body
   * because the result is what the eye lands on. Same tabular figures, one step down.
   */
  val historyResult = 24.sp

  /**
   * Compact scientific-mode status (angle mode, SHIFT/ALPHA/HYP...). Shown only when the
   * scientific keypad is active, as plain muted text — never as a bar of coloured badges.
   */
  val status = KraftTypeScale.Caption1
}

/** Weights for the calculator readout. Regular keeps long numbers calm and legible. */
object DisplayWeight {
  val hero = FontWeight.Normal
  val expression = FontWeight.Normal
}

/**
 * The history rationale line — the longest text on a history card, and the one the app
 * exists to preserve. 14sp with 20sp leading: 13 crowds stacked marks in the scripts this
 * app renders, 15 pushes the card past one screen on small phones, and the leading is what
 * keeps multi-line entries readable rather than the size.
 */
val HistoryRationale = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)

/**
 * Fixed readout-zone height shared by Basic and Scientific. Scientific's DEG status line used to
 * steal layout space, so a fixed height keeps the display identical in both modes. This is a
 * component metric, not spacing, and sits on the 8px rhythm.
 */
object DisplayZone {
    val height = 240.dp
}

/** Minimum height for the display column. Ensures the display area never collapses. */
object DisplayMinHeight {
  val minHeight = 112.dp
}

/**
 * Calculator-specific type scale for buttons.
 *
 * Sizes are chosen for calculator usability (large targets, clear hierarchy)
 * and do not map 1:1 to the standard KraftTypography body scale.
 * The standard KraftTypography scale is used for labels, headers, and sheet content;
 * this scale is for the keypad only.
 */
object CalculatorFontSizes {
    /** Primary number keys (large layout). */
    val numberLarge = 36.sp
    /** Primary number keys (standard layout). */
    val number = 30.sp
    /** Operator and equals keys (large layout). */
    val operatorLarge = KraftTypeScale.LargeTitle
    /** Operator and equals keys (standard layout). */
    val operator = 26.sp
    /** Utility keys (large layout). */
    val utilityLarge = 30.sp
    /** Utility keys (standard layout). */
    val utility = KraftTypeScale.Title2
    /** Scientific and shift-sci keys. */
    val scientific = KraftTypeScale.Title3
    /** Memory, toggle, and alpha keys (small labels). */
    val label = KraftTypeScale.Footnote
}
