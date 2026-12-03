package com.kraft.calculator.presentation

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kraft.ui.tokens.KraftSpacing

/** One shared height budget for both keypads, so switching modes never moves the display. */
data class KeypadMetrics(
    val basicRowHeight: Dp,
    val functionRowHeight: Dp,
    val numberRowHeight: Dp,
)

object KeypadSizing {
    private const val BASIC_COLS = 4
    private const val BASIC_ROWS = 5
    private const val BASIC_GAP = 6
    private const val SCI_COLS = 5
    private const val SCI_GAP = 6
    private const val SCI_SECTION_GAP = 8
    private const val SCI_BOTTOM_GAP = 4
    private const val SCI_FUNCTION_ROWS = 5
    private const val SCI_NUMBER_ROWS = 4

    /** Gap used by both keypads — keep the two grid builders in sync with this value. */
    val GridGap: Dp = SCI_GAP.dp

    private fun scientificGaps(): Dp =
        SCI_GAP.dp * ((SCI_FUNCTION_ROWS - 1) + (SCI_NUMBER_ROWS - 1)) +
            (SCI_SECTION_GAP - SCI_GAP).dp + SCI_BOTTOM_GAP.dp

    /** Natural height at a given width, before any height constraint. */
    fun scientificTotalHeight(availableWidth: Dp): Dp {
        val btnW = (availableWidth - SCI_GAP.dp * (SCI_COLS + 1)) / SCI_COLS
        if (btnW <= 0.dp) return 0.dp
        val func = maxOf(btnW * 0.5f, KraftSpacing.TouchTarget)
        val num = maxOf(btnW * 0.8f, KraftSpacing.Spacing48)
        return func * SCI_FUNCTION_ROWS + num * SCI_NUMBER_ROWS + scientificGaps()
    }

    /**
     * Row heights that fill [availableHeight] exactly while keeping both modes identical.
     *
     * The old version only ever scaled down, so on tall screens the keypad stopped short and
     * the display absorbed the slack — that was the empty band above the readout. Rows now
     * grow as well as shrink, so the grid owns the space it is given.
     */
    fun metrics(availableWidth: Dp, availableHeight: Dp): KeypadMetrics {
        val btnW = (availableWidth - SCI_GAP.dp * (SCI_COLS + 1)) / SCI_COLS
        var func = if (btnW > 0.dp) maxOf(btnW * 0.5f, KraftSpacing.TouchTarget) else KraftSpacing.TouchTarget
        var num = if (btnW > 0.dp) maxOf(btnW * 0.8f, KraftSpacing.Spacing48) else KraftSpacing.Spacing48
        val targetContent = (availableHeight - scientificGaps()).coerceAtLeast(KraftSpacing.Spacing2)
        val naturalContent = func * SCI_FUNCTION_ROWS + num * SCI_NUMBER_ROWS
        if (naturalContent > 0.dp) {
            val scale = targetContent / naturalContent
            func *= scale
            num *= scale
        }
        // Basic rows are derived from the *actual* scientific height after floors, so both modes
        // occupy exactly the same vertical space even when row floors prevent full scaling.
        val actualSciHeight = func * SCI_FUNCTION_ROWS + num * SCI_NUMBER_ROWS + scientificGaps()
        val basicGaps = BASIC_GAP.dp * (BASIC_ROWS - 1) + BASIC_GAP.dp
        val basicRow = ((actualSciHeight - basicGaps) / BASIC_ROWS).coerceAtLeast(KraftSpacing.Spacing2)
        return KeypadMetrics(basicRow, func, num)
    }
}
