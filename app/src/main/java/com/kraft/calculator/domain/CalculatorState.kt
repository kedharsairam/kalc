package com.kraft.calculator.domain

import java.math.BigDecimal

/** One-tap correction offered when the expression is malformed. */
data class SmartFix(val label: String, val replacement: String)

enum class CalculatorMode { BASIC, SCIENTIFIC }

enum class AngleMode { DEGREE, RADIAN, GRAD }

data class CalculatorState(
    val expression: String = "",
    /** The equation shown top-left; separate from [expression], which the engine rewrites. */
    val displayExpression: String = "",
    /** Caret position inside [expression]; the keypad inserts here, not always at the end. */
    val cursor: Int = 0,
    val fix: SmartFix? = null,
    val result: String = "0",
    val mode: CalculatorMode = CalculatorMode.BASIC,
    val angleMode: AngleMode = AngleMode.DEGREE,
    val isSecondMode: Boolean = false,
    val isAlphaMode: Boolean = false,
    val isEngMode: Boolean = false,
    val isSDMode: Boolean = false,
    val isDCMode: Boolean = false,
    val isHypMode: Boolean = false,
    val memory: BigDecimal = BigDecimal.ZERO,
    val variables: Map<String, BigDecimal> = emptyMap(),
    val lastResult: BigDecimal? = null,
    val lastOperator: String? = null,
    val lastOperand: BigDecimal? = null,
    val history: List<CalculationEntry> = emptyList(),
    val error: String? = null,
    val clearOnNextInput: Boolean = false,
) {
    val isDegreeMode: Boolean get() = angleMode == AngleMode.DEGREE

    val angleLabel: String get() = when (angleMode) {
        AngleMode.DEGREE -> "DEG"
        AngleMode.RADIAN -> "RAD"
        AngleMode.GRAD -> "GRAD"
    }
}
