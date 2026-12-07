package com.kraft.calculator.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kraft.calculator.ui.theme.KraftThemeColors
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.tokens.KraftSpacing

/**
 * The basic keypad: four columns of circular keys.
 *
 * A circle needs equal width and height, so each key is a square centred inside its row cell.
 * The shared height budget keeps the row height close to the cell width; when there is extra
 * height the keys stay round and the remaining space becomes breathing room instead of stretching
 * the circles into ellipses.
 */
@Composable
fun BasicKeypad(
    onButtonPressed: (String) -> Unit,
    keypadHeight: Dp,
    modifier: Modifier = Modifier,
    acLabel: String = "AC",
    colors: ThemeColors = if (isSystemInDarkTheme()) KraftThemeColors.dark else KraftThemeColors.light,
) {
    val gap = KeypadSizing.GridGap

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val width = maxWidth
        val rowHeight = KeypadSizing.metrics(width, keypadHeight).basicRowHeight
        val cellWidth = (width - gap * 5) / 4
        val keySize = if (cellWidth < rowHeight) cellWidth else rowHeight
        if (keySize <= 0.dp) return@BoxWithConstraints

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = gap),
        ) {
            val rows = listOf(
                listOf("⌫", acLabel, "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "−"),
                listOf("1", "2", "3", "+"),
                listOf("±", "0", ".", "="),
            )
            rows.forEachIndexed { index, row ->
                KeyRow(row, rowHeight, keySize, gap, onButtonPressed, colors, index == rows.lastIndex)
                if (index < rows.lastIndex) Spacer(Modifier.height(gap))
            }
        }
    }
}

@Composable
private fun KeyRow(
    labels: List<String>,
    rowHeight: Dp,
    keySize: Dp,
    gap: Dp,
    onButtonPressed: (String) -> Unit,
    colors: ThemeColors,
    lastRow: Boolean = false,
) {
    fun style(label: String) = when (label) {
        "⌫", "AC", "C", "%", "±" -> CalculatorButtonStyle.UTILITY
        "÷", "×", "−", "+" -> CalculatorButtonStyle.OPERATOR
        "=" -> CalculatorButtonStyle.EQUALS
        else -> CalculatorButtonStyle.NUMBER
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(gap))
        for (label in labels) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = if (lastRow) Alignment.BottomCenter else Alignment.Center,
            ) {
                CalculatorButton(
                    label = label,
                    style = style(label),
                    onClick = { onButtonPressed(label) },
                    largeFont = true,
                    colors = colors,
                    modifier = Modifier.size(keySize),
                )
            }
            Spacer(Modifier.width(gap))
        }
    }
}
