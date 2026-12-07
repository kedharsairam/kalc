package com.kraft.calculator.presentation

import android.content.ClipData
import android.content.ClipboardManager
import android.view.inputmethod.InputMethodManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import com.kraft.calculator.presentation.fittedFontSizeInBox
import com.kraft.calculator.domain.SmartFix
import com.kraft.calculator.domain.CalculatorEngine
import com.kraft.calculator.ui.theme.DisplayFontSizes
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcMetrics
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.DisplayMinHeight
import com.kraft.calculator.ui.theme.DisplayWeight
import com.kraft.calculator.ui.theme.KraftThemeColors
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale
import java.math.BigDecimal
import java.math.MathContext
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * The calculator readout: expression and result only.
 *
 * Casio-style readout: the expression sits at the top-left and the answer at the bottom-right.
 * Opposite corners keep the two lines independent, a longer expression grows away from the
 * answer, and a larger answer grows away from the expression. The geometry is shared by Basic
 * and Scientific, so switching modes never moves either line. Long-press still copies, and
 * every value keeps its TalkBack description. Sizing uses the measured [fittedFontSize] ladder.
 *
 * The extra state parameters remain in the signature for caller compatibility;
 * they are intentionally not painted on the main calculator surface.
 */
/**
 * Oversized results switch to compact scientific notation so the answer stays one hero line.
 * The expression above still shows the full equation, and long-press copies the exact value.
 */
private fun scientificResult(value: String, precision: Int = 9): String {
    val clean = value.replace(",", "").replace("−", "-")
    val number = runCatching { BigDecimal(clean) }.getOrNull() ?: return value
    if (number.compareTo(BigDecimal.ZERO) == 0) return value
    return number.round(MathContext(precision.coerceIn(2, 15))).stripTrailingZeros().toString()
        .replace("E+", "e").replace("E", "e")
}

private val ToolTypeCaption = TextStyle(fontSize = KraftTypeScale.Caption1)

@Composable
private fun SmartAction(label: String, colors: ThemeColors, accent: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(KalcDesign.Control)
            .background(if (accent) colors.accentOrange.copy(alpha = 0.16f) else colors.surfaceTertiary)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing6),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = ToolTypeCaption,
            color = if (accent) colors.accentOrange else colors.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
@Suppress("UNUSED_PARAMETER")
@OptIn(ExperimentalFoundationApi::class)
fun CalculatorDisplay(
    expression: String,
    result: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    status: String = "",
    fix: SmartFix? = null,
    onApplyFix: () -> Unit = {},
    precision: Int = 10,
    grouping: Boolean = true,
    decimalSeparator: String = ".",
    groupingSeparator: String = ",",
    middleZero: Boolean = true,
    fractionalOutput: Boolean = false,
    outputFormat: String = "NORMAL",
    onConvert: (String) -> Unit = {},
    onPaste: (String) -> Unit = {},
    onReplace: (String) -> Unit = {},
    onResultAction: (String) -> Unit = {},
    cursor: Int = 0,
    onCursorChange: (Int) -> Unit = {},
    mode: com.kraft.calculator.domain.CalculatorMode = com.kraft.calculator.domain.CalculatorMode.BASIC,
    history: List<com.kraft.calculator.domain.CalculationEntry> = emptyList(),
    lastResult: BigDecimal? = null,
    variables: Map<String, BigDecimal> = emptyMap(),
    isSecondMode: Boolean = false,
    isAlphaMode: Boolean = false,
    isEngMode: Boolean = false,
    isSDMode: Boolean = false,
    isDCMode: Boolean = false,
    isHypMode: Boolean = false,
    memory: BigDecimal = BigDecimal.ZERO,
    angleMode: com.kraft.calculator.domain.AngleMode = com.kraft.calculator.domain.AngleMode.DEGREE,
    colors: ThemeColors = if (isSystemInDarkTheme()) KraftThemeColors.dark else KraftThemeColors.light,
    snackbarHostState: SnackbarHostState? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val view = LocalView.current
    val imm = context.getSystemService(InputMethodManager::class.java)
    var fieldFocused by remember { mutableStateOf(false) }
    LaunchedEffect(fieldFocused) {
        if (fieldFocused) {
            delay(120)
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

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
                start = KraftSpacing.Spacing16,
                end = KraftSpacing.Spacing16,
                top = KraftSpacing.Spacing8,
                bottom = KraftSpacing.Spacing8,
            ),
    ) {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        // A fixed ceiling keeps long results legible instead of letting them grow to fill the
        // zone and crowd the keypad. The band and figure are centered together in the zone, so
        // the space stays balanced whether the value is short or long.
        val heroCandidates = listOf(
            DisplayFontSizes.heroResult, DisplayFontSizes.heroStep88,
            DisplayFontSizes.heroStep60, DisplayFontSizes.heroStep48, DisplayFontSizes.heroStep40,
            KraftTypeScale.LargeTitle, KraftTypeScale.Title1, DisplayFontSizes.expressionShort,
        )
        val expressionCandidates = listOf(
            DisplayFontSizes.expressionShort, DisplayFontSizes.expressionMedium,
            DisplayFontSizes.expressionLong, DisplayFontSizes.expressionVeryLong,
            KraftTypeScale.Caption1,
        )

        // 70/30 by default; when a result or a correction appears the answer zone grows to 40%
        // so the smart actions have real breathing room. The weights animate, so the divider
        // slides once, critically damped, and the keypad never moves.
        // Actions appear as soon as there is a valid equation, no need to wait for `=`.
        // An invalid equation swaps them for the one-tap correction instead.
        val showActions = expression.isNotEmpty() && error == null && fix == null
        val actionsVisible = showActions || fix != null
        val exprScroll = rememberScrollState()
        LaunchedEffect(expression.length) {
            if (cursor >= expression.length) exprScroll.scrollTo(exprScroll.maxValue)
        }
        val topWeight by animateFloatAsState(
            targetValue = if (actionsVisible) 0.6f else 0.7f,
            animationSpec = if (reduceMotion) snap() else spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
            label = "display zone split",
        )
        Column(modifier = Modifier.fillMaxSize()) {
            // Status keeps its own thin strip so it never sits on top of the equation. Basic
            // leaves it empty; the strip is only 24dp, so little space is lost.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(KraftSpacing.Spacing24),
                contentAlignment = Alignment.CenterEnd,
            ) {
                if (status.isNotEmpty()) {
                    Text(
                        status,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = DisplayFontSizes.status),
                        color = colors.textTertiary,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = KraftSpacing.Spacing16)
                            .semantics { contentDescription = "Calculator status: $status" },
                    )
                }
            }
            Box(modifier = Modifier.fillMaxWidth().weight(topWeight)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .verticalScroll(exprScroll),
                    contentAlignment = Alignment.TopStart,
                ) {
                    run {
                    val exprStyle = TextStyle(
                        fontSize = when {
                            expression.length <= 8 -> KalcMetrics.ExpressionFit1
                            expression.length <= 16 -> KalcMetrics.ExpressionFit2
                            expression.length <= 32 -> KalcMetrics.ExpressionFit3
                            expression.length <= 64 -> KalcMetrics.ExpressionFit4
                            else -> KalcMetrics.ExpressionFit5
                        },
                        fontWeight = DisplayWeight.expression,
                        fontFamily = KalcFontFamily,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Start,
                    )
                    BasicTextField(
                        value = TextFieldValue(
                            text = expression,
                            selection = TextRange(cursor.coerceIn(0, expression.length)),
                        ),
                        onValueChange = { value ->
                            if (value.text != expression) onReplace(value.text)
                            else onCursorChange(value.selection.start.coerceIn(0, expression.length))
                        },
                        textStyle = exprStyle,
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(colors.accentOrange),
                        maxLines = 16,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusEvent { state -> fieldFocused = state.isFocused }
                            .semantics { contentDescription = "Expression $expression" },
                    )
                }
                // Soft top edge: glyphs that reach the boundary dissolve into the background
                // instead of being clipped on a hard line. The status strip sits above this,
                // so the fade never touches DEG/SHIFT.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(KraftSpacing.Spacing16)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(listOf(colors.background, Color.Transparent)),
                        ),
                )
            }
            }

            HorizontalDivider(
                thickness = KraftSpacing.BorderWidth,
                color = colors.separator.copy(alpha = 0.5f),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f - topWeight),
                contentAlignment = Alignment.BottomEnd,
            ) {
                if (actionsVisible) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(top = KraftSpacing.Spacing8),
                        horizontalArrangement = if (fix != null) Arrangement.SpaceBetween else Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (fix != null) {
                            SmartAction(fix.label, colors, accent = true, onClick = onApplyFix)
                        }
                        if (showActions) {
                            Row(horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8)) {
                                SmartAction("Convert", colors) { onConvert(result) }
                                SmartAction("% of", colors) { onResultAction("PERCENT") }
                                SmartAction("×10ⁿ", colors) { onResultAction("EXPONENT") }
                            }
                        }
                    }
                }
                if (error != null) {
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
                } else {
                    val grouped = remember(result, grouping, decimalSeparator, groupingSeparator, outputFormat, fractionalOutput, precision) {
                        val base = if (outputFormat != "NORMAL") {
                            CalculatorEngine.formatOutput(result, outputFormat, precision)
                        } else if (grouping) {
                            formatWithGrouping(result, decimalSeparator, groupingSeparator)
                        } else result
                        val fraction = if (fractionalOutput && outputFormat == "NORMAL") {
                            runCatching { CalculatorEngine.formatAsFraction(BigDecimal(base.replace("−", "-"))) }.getOrNull()
                        } else null
                        val withFraction = fraction ?: base
                        if (!middleZero && withFraction.startsWith("0$decimalSeparator")) withFraction.drop(2) else withFraction
                    }
                    val formatted = remember(grouped) {
                        if (grouped.length > 12 || grouped.contains('e', ignoreCase = true)) {
                            scientificResult(grouped, precision)
                        } else grouped
                    }
                    val style = TextStyle(
                        fontSize = DisplayFontSizes.heroResult,
                        fontWeight = DisplayWeight.hero,
                        fontFamily = KalcFontFamily,
                        fontFeatureSettings = "tnum",
                    )
                    val candidates = listOf(
                        DisplayFontSizes.heroStep48, DisplayFontSizes.heroStep40,
                        KraftTypeScale.LargeTitle, KraftTypeScale.Title1,
                        DisplayFontSizes.expressionShort,
                    )
                    val fitted = fittedFontSize(formatted, style, candidates, availableWidth)
                    AnimatedContent(
                        targetState = formatted,
                        transitionSpec = {
                            if (reduceMotion) fadeIn() togetherWith fadeOut()
                            else (fadeIn() + slideInVertically { it / 6 }) togetherWith
                                (fadeOut() + slideOutVertically { -it / 6 })
                        },
                        label = "valueChange",
                    ) { shown ->
                        SelectionContainer {
                            Text(
                                text = shown,
                                style = style.copy(fontSize = fitted),
                                color = colors.textPrimary,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.semantics {
                                    contentDescription = "Value $formatted. Result $result"
                                },
                            )
                        }
                    }
                }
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
fun formatWithGrouping(
    value: String,
    decimalSeparator: String = ".",
    groupingSeparator: String = ",",
): String {
    if (!value.matches(Regex("""^−?\d+(\.\d+)?$"""))) return value
    try {
        val isNegative = value.startsWith("−")
        val abs = if (isNegative) value.drop(1) else value
        val parts = abs.split(".")
        val digits = parts[0]
        val grouped = if (groupingSeparator == "IN") {
            // Indian system: 1,23,456.78 then 12,34,56,789. First group is 3 digits,
            // every group after that is 2.
            when {
                digits.length <= 3 -> digits
                else -> {
                    val head = digits.take(digits.length - 3)
                    val tail = digits.takeLast(3)
                    head.reversed().chunked(2).joinToString(",").reversed() + "," + tail
                }
            }
        } else {
            if (digits.length <= 3) digits
            else digits.reversed().chunked(3).joinToString(groupingSeparator).reversed()
        }
        if (grouped == digits) return value
        val result = if (parts.size > 1) "$grouped$decimalSeparator${parts[1]}" else grouped
        return if (isNegative) "−$result" else result
    } catch (_: Exception) {
        return value
    }
}
