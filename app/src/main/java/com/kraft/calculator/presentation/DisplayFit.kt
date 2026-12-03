package com.kraft.calculator.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit

/**
 * Pick the largest size in [candidates] whose measured text fits [maxWidth].
 *
 * A calculator readout is content typography: it shrinks before it truncates, exactly as Apple's
 * Calculator does. Measurement is real text measurement, not a character-count guess, so it holds
 * at 1x/2x font scale and across screen widths.
 */
@Composable
fun fittedFontSize(
    text: String,
    style: TextStyle,
    candidates: List<TextUnit>,
    maxWidth: Dp,
): TextUnit {
    if (text.isEmpty() || candidates.isEmpty()) return candidates.firstOrNull() ?: style.fontSize
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val limitPx = with(density) { maxWidth.toPx() }
    return candidates.firstOrNull { size ->
        val measured = measurer.measure(text = text, style = style.copy(fontSize = size))
        measured.size.width <= limitPx
    } ?: candidates.last()
}
