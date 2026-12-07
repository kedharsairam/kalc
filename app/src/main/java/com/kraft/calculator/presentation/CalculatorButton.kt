package com.kraft.calculator.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.kraft.calculator.ui.theme.CalculatorFontSizes
import com.kraft.calculator.ui.theme.DarkOnAccent
import com.kraft.calculator.ui.theme.OnGraphite
import com.kraft.calculator.ui.theme.OnGraphiteSecondary
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KraftThemeColors
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftSpacing

/** Styles a calculator button by its role in the UI. */
enum class CalculatorButtonStyle {
    /** Numeric input (0-9, decimal). Largest type, neutral surface. */
    NUMBER,
    /** Arithmetic operators (+, −, ×, ÷, ^). Orange with dark ink. */
    OPERATOR,
    /** Utility keys (AC, CE, %, √, ⋯). Gray surface, primary text. */
    UTILITY,
    /** Equals key. Same orange as operators, bolder weight. */
    EQUALS,
    /** Scientific functions (sin, cos, ln, log ⋯). Gray surface, secondary text. */
    SCIENTIFIC,
    /** Memory keys (MC, MR, M+, M−). Gray surface, secondary text. */
    MEMORY,
    /** Toggle keys (DEG/RAD/GRAD, ALPHA, 2nd). Orange when active. */
    TOGGLE,
    /** Variable keys. Gray surface, secondary text. */
    ALPHA,
    /** Shifted scientific functions. Gray surface, secondary text. */
    SHIFT_SCI,
}

/** Pair of background and foreground colors for a button. */
data class ButtonColors(val background: Color, val foreground: Color)

/**
 * Background/foreground pair for [style].
 *
 * One accent only, orange, used for operators, equals and active toggles, always
 * with dark ink. Numbers sit on neutral system surfaces; utilities, scientific,
 * memory and alpha keys are gray with secondary text. No blue/green/purple/red
 * key language remains; destructive red belongs to history clearing alone.
 */
fun buttonColors(style: CalculatorButtonStyle, isActive: Boolean, colors: ThemeColors): ButtonColors {
    return when (style) {
        CalculatorButtonStyle.NUMBER -> ButtonColors(
            background = colors.numberSurface,
            foreground = OnGraphite,
        )
        CalculatorButtonStyle.OPERATOR -> ButtonColors(
            background = colors.accentOrange,
            foreground = colors.onAccent,
        )
        CalculatorButtonStyle.UTILITY -> ButtonColors(
            background = colors.utilitySurface,
            foreground = colors.onUtility,
        )
        CalculatorButtonStyle.EQUALS -> ButtonColors(
            background = colors.accentEquals,
            foreground = colors.onAccent,
        )
        CalculatorButtonStyle.SCIENTIFIC -> ButtonColors(
            background = colors.numberSurface,
            foreground = OnGraphiteSecondary,
        )
        CalculatorButtonStyle.MEMORY -> ButtonColors(
            background = colors.numberSurface,
            foreground = OnGraphiteSecondary,
        )
        CalculatorButtonStyle.TOGGLE -> if (isActive) ButtonColors(
            background = colors.accentOrange,
            foreground = colors.onAccent,
        ) else ButtonColors(
            background = colors.utilitySurface,
            foreground = colors.onUtility,
        )
        CalculatorButtonStyle.ALPHA -> ButtonColors(
            background = colors.numberSurface,
            foreground = OnGraphiteSecondary,
        )
        CalculatorButtonStyle.SHIFT_SCI -> ButtonColors(
            background = colors.numberSurface,
            foreground = OnGraphiteSecondary,
        )
    }
}

/** Returns the font size for [style], using the calculator-specific scale. */
fun buttonFontSize(style: CalculatorButtonStyle, largeFont: Boolean = false): TextUnit {
    return when (style) {
        CalculatorButtonStyle.NUMBER -> if (largeFont) CalculatorFontSizes.numberLarge else CalculatorFontSizes.number
        CalculatorButtonStyle.OPERATOR, CalculatorButtonStyle.EQUALS -> if (largeFont) CalculatorFontSizes.operatorLarge else CalculatorFontSizes.operator
        CalculatorButtonStyle.UTILITY -> if (largeFont) CalculatorFontSizes.utilityLarge else CalculatorFontSizes.utility
        CalculatorButtonStyle.SCIENTIFIC, CalculatorButtonStyle.SHIFT_SCI -> CalculatorFontSizes.scientific
        CalculatorButtonStyle.MEMORY, CalculatorButtonStyle.TOGGLE, CalculatorButtonStyle.ALPHA -> CalculatorFontSizes.label
    }
}

/** Only EQUALS is semi-bold; all other keys stay medium or regular. */
fun buttonFontWeight(style: CalculatorButtonStyle): FontWeight {
    return when (style) {
        CalculatorButtonStyle.NUMBER -> FontWeight.Normal
        CalculatorButtonStyle.EQUALS -> FontWeight.SemiBold
        else -> FontWeight.Medium
    }
}

/**
 * Composition local controlling haptic feedback on button presses.
 * Set from settings via `LocalHapticsEnabled provides ...` in the screen.
 */
val LocalHapticsEnabled = staticCompositionLocalOf { true }

/**
 * Accessibility content description for [label]: symbolic keys are spoken as words
 * so TalkBack reads meaningful text instead of a glyph.
 */
fun buttonDescription(label: String): String = when (label) {
    "⌫", "DEL" -> "Delete"
    "±", "(−)" -> "Plus minus, toggle sign"
    "÷" -> "Divide"
    "×" -> "Multiply"
    "−" -> "Minus"
    "+" -> "Plus"
    "=" -> "Equals"
    "AC" -> "All clear"
    "CE" -> "Clear entry"
    "%" -> "Percent"
    "√" -> "Square root"
    "∛" -> "Cube root"
    "π" -> "Pi"
    "τ" -> "Tau"
    "²" -> "Squared"
    "³" -> "Cubed"
    "⁻¹" -> "Reciprocal"
    "!" -> "Factorial"
    "^", "xʸ" -> "Power"
    "S⇔D" -> "Toggle fraction decimal"
    "DRG▶" -> "Cycle angle mode, degrees radians gradians"
    "×10ˣ" -> "Scientific notation"
    "a b/c" -> "Fraction"
    "d/c" -> "Decimal to fraction"
    "STO" -> "Store to memory"
    "RCL" -> "Recall memory"
    "SHIFT", "2nd" -> "Second function"
    "HYP", "hyp" -> "Hyperbolic"
    "ENG" -> "Engineering notation"
    "Ans" -> "Last answer"
    "Ran#" -> "Random number"
    "→DMS" -> "Convert to degrees minutes seconds"
    "→Decimal" -> "Convert to decimal"
    "→Frac" -> "Convert to fraction"
    "x²" -> "Square"
    "x³" -> "Cube"
    "x⁻¹" -> "Reciprocal"
    "10^" -> "Ten to the power"
    "e^" -> "E to the power"
    "nCr" -> "Combinations"
    "nPr" -> "Permutations"
    "°′″" -> "Degrees minutes seconds"
    "sin⁻¹", "cos⁻¹", "tan⁻¹" -> "Inverse ${label.dropLast(2)}"
    "sinh⁻¹", "cosh⁻¹", "tanh⁻¹" -> "Inverse hyperbolic ${label.dropLast(2)}"
    else -> label
}

/**
 * A circular calculator key with a spring press response.
 *
 * The shape is a true circle from [KalcDesign.Key]. The key dips to
 * [KalcDesign.PressScale] while held and springs back on release, with a haptic tick on press;
 * both collapse under Reduce Motion. Callers give the key its size, a circle needs equal width
 * and height, and the 44dp touch-target floor is always enforced.
 */
@Composable
fun CalculatorButton(
    label: String,
    style: CalculatorButtonStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    largeFont: Boolean = false,
    colors: ThemeColors = KraftThemeColors.light,
    shape: Shape = KalcDesign.Key,
) {
    val (bg, fg) = buttonColors(style, isActive, colors)
    // Keys have a fixed size; compensate for system font scale so labels stay intact
    // at 2x text instead of clipping to "SHIF" / "ALP".
    val systemFontScale = LocalConfiguration.current.fontScale.coerceAtLeast(1f)
    val fontSize = buttonFontSize(style, largeFont) / systemFontScale
    val fontWeight = buttonFontWeight(style)
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val reduceMotion = rememberReduceMotion()

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) KalcDesign.PressScale else 1f,
        animationSpec = KalcDesign.press(reduceMotion),
        label = "keyPress",
    )

    Button(
        onClick = {
            if (hapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onClick()
        },
        modifier = modifier
            .defaultMinSize(minWidth = KraftSpacing.TouchTarget, minHeight = KraftSpacing.TouchTarget)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                contentDescription = buttonDescription(label)
                selected = isActive
            },
        shape = shape,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = fg,
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(
            text = label,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = TextAlign.Center,
            maxLines = 1,
            style = androidx.compose.ui.text.TextStyle(fontFamily = com.kraft.calculator.ui.theme.KalcFontFamily),
        )
    }
}
