package com.kraft.calculator.presentation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.kraft.calculator.ui.theme.DisplayFontSizes
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.DisplayMinHeight
import com.kraft.calculator.ui.theme.DisplayWeight
import com.kraft.calculator.ui.theme.KraftThemeColors
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * The calculator readout: expression and result only.
 *
 * No ticker tape, no preview bar, no status badges — the display stays calm and
 * right-aligned. Scientific-mode state lives in a compact line above the display
 * in [CalculatorScreen]. Long-press still copies, and every value keeps its TalkBack
 * description. Sizing still uses the measured [fittedFontSize] ladder, including at 2x font scale.
 *
 * The historical extra state parameters remain in the signature for caller compatibility;
 * they are intentionally not painted on the main calculator surface.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
@Suppress("UNUSED_PARAMETER")
fun CalculatorDisplay(
    expression: String,
    result: String,
    error: String? = null,
    mode: com.kraft.calculator.domain.CalculatorMode = com.kraft.calculator.domain.CalculatorMode.BASIC,
    history: List<com.kraft.calculator.domain.CalculationEntry> = emptyList(),
    lastResult: Double? = null,
    variables: Map<String, Double> = emptyMap(),
    isSecondMode: Boolean = false,
    isAlphaMode: Boolean = false,
    isEngMode: Boolean = false,
    isSDMode: Boolean = false,
    isDCMode: Boolean = false,
    isHypMode: Boolean = false,
    memory: Double = 0.0,
    angleMode: com.kraft.calculator.domain.AngleMode = com.kraft.calculator.domain.AngleMode.DEGREE,
    modifier: Modifier = Modifier,
    colors: ThemeColors = if (isSystemInDarkTheme()) KraftThemeColors.dark else KraftThemeColors.light,
    snackbarHostState: SnackbarHostState? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    /** Copies [text] to the clipboard and confirms with a snackbar. */
    fun copyText(text: String, label: String) {
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        scope.launch {
            snackbarHostState?.showSnackbar("Copied $label")
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = DisplayMinHeight.minHeight)
            .padding(
                start = KraftSpacing.Spacing20,
                end = KraftSpacing.Spacing16,
                top = KraftSpacing.Spacing8,
                bottom = KraftSpacing.Spacing8,
            ),
    ) {
        val availableWidth = maxWidth
        val heroCandidates = listOf(
            DisplayFontSizes.heroResult, DisplayFontSizes.heroStep60,
            DisplayFontSizes.heroStep48, DisplayFontSizes.heroStep40,
            KraftTypeScale.LargeTitle, KraftTypeScale.Title1, DisplayFontSizes.expressionShort,
        )
        val expressionCandidates = listOf(
            DisplayFontSizes.expressionShort, DisplayFontSizes.expressionMedium,
            DisplayFontSizes.expressionLong, DisplayFontSizes.expressionVeryLong,
            KraftTypeScale.Caption1,
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Expression sits at the top of the readout area, the current value at the bottom.
            // That distributes the tall portrait display instead of leaving one large void.

            val isSingleNumber = remember(expression, result) {
                if (expression.isEmpty()) true
                else {
                    val cleanExpr = expression.replace(",", "").replace("−", "-")
                    val cleanResult = result.replace(",", "").replace("−", "-")
                    val exprNum = cleanExpr.toDoubleOrNull()
                    val resNum = cleanResult.toDoubleOrNull()
                    exprNum != null && resNum != null &&
                        kotlin.math.abs(exprNum - resNum) <= 1e-12
                }
            }

            if (error != null) {
                Spacer(Modifier)
                // Error reads as ordinary primary text: destructive red stays reserved for history.
                Text(
                    text = error,
                    fontSize = KraftTypeScale.Title1,
                    fontWeight = DisplayWeight.expression,
                    color = colors.textPrimary,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Error $error" },
                )
            } else if (isSingleNumber) {
                Spacer(Modifier)
                // Typing/empty: one large right-aligned value, scrollable and copyable.
                val displayValue = if (expression.isNotEmpty()) expression else result
                val largeScroll = rememberScrollState()
                LaunchedEffect(displayValue) {
                    largeScroll.scrollTo(largeScroll.maxValue)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(largeScroll)
                        .combinedClickable(
                            onClick = {},
                            onLongClick = { if (displayValue.isNotEmpty()) copyText(displayValue, "value") },
                        ),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val formatted = remember(displayValue) { formatWithGrouping(displayValue) }
                    val style = TextStyle(fontSize = DisplayFontSizes.heroResult, fontWeight = DisplayWeight.hero, fontFamily = KalcFontFamily, fontFeatureSettings = "tnum")
                    val fitted = fittedFontSize(formatted, style, heroCandidates, availableWidth)
                    AnimatedContent(
                        targetState = formatted,
                        transitionSpec = {
                            if (reduceMotion) fadeIn() togetherWith fadeOut()
                            else (fadeIn() + slideInVertically { it / 6 }) togetherWith
                                (fadeOut() + slideOutVertically { -it / 6 })
                        },
                        label = "valueChange",
                    ) { shown ->
                    Text(
                        text = shown,
                        style = style.copy(fontSize = fitted),
                        color = colors.textPrimary,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { contentDescription = "Value $formatted" },
                    )
                    }
                }
            } else {
                // Full expression: small muted line and the hero result beneath it.
                val heroScroll = rememberScrollState()
                LaunchedEffect(expression) {
                    heroScroll.scrollTo(heroScroll.maxValue)
                }
                val exprStyle = TextStyle(fontSize = DisplayFontSizes.expressionShort, fontWeight = DisplayWeight.expression)
                val exprSize = fittedFontSize(expression, exprStyle, expressionCandidates, availableWidth)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(heroScroll)
                        .combinedClickable(
                            onClick = {},
                            onLongClick = { if (expression.isNotEmpty()) copyText(expression, "expression") },
                        ),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = expression,
                        fontSize = exprSize,
                        fontWeight = DisplayWeight.expression,
                        color = colors.textSecondary,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { contentDescription = "Expression $expression" },
                    )
                }
                val resultText = remember(result) { formatWithGrouping(result) }
                val resultStyle = TextStyle(
                    fontSize = DisplayFontSizes.heroResult,
                    fontWeight = DisplayWeight.hero,
                    fontFamily = KalcFontFamily,
                    fontFeatureSettings = "tnum",
                )
                val resultSize = fittedFontSize(resultText, resultStyle, heroCandidates, availableWidth)
                Text(
                    text = resultText,
                    style = resultStyle.copy(fontSize = resultSize),
                    color = colors.textPrimary,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = KraftSpacing.Spacing6)
                        .semantics { contentDescription = "Result $resultText" }
                        .combinedClickable(
                            onClick = {},
                            onLongClick = { copyText(result, "result") },
                        ),
                )
            }
        }
    }
}

/**
 * Adds thousand separators to a numeric string for display.
 *
 * Only formats pure numbers (not expressions). Engine output stays clean for parsing;
 * this is display-layer only.
 */
fun formatWithGrouping(value: String): String {
    if (!value.matches(Regex("""^−?\d+(\.\d+)?$"""))) return value
    try {
        val isNegative = value.startsWith("−")
        val abs = if (isNegative) value.drop(1) else value
        val parts = abs.split(".")
        val intPart = parts[0].toLongOrNull() ?: return value
        if (intPart < 1000) return value
        val symbols = DecimalFormatSymbols(Locale.getDefault())
        val df = DecimalFormat("#,###", symbols)
        df.isGroupingUsed = true
        val grouped = df.format(intPart)
        val result = if (parts.size > 1) "$grouped.${parts[1]}" else grouped
        return if (isNegative) "−$result" else result
    } catch (_: Exception) {
        return value
    }
}
