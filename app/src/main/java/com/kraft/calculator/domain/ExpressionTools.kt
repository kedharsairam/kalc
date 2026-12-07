package com.kraft.calculator.domain

import java.math.BigDecimal
import kotlin.math.abs

/** Pure helpers for input transcription and live expression checking. No Android imports. */
object ExpressionTools {

    /** Translate text copied from elsewhere into the notation the engine speaks. */
    fun translate(raw: String): String {
        var text = raw.trim()
        // Scientific notation resolves before '-' is mapped to the engine's minus sign.
        val sci = Regex("""(\d+(?:\.\d+)?)[eE]([+-]?\d+)""")
        text = sci.replace(text) { m ->
            val exponent = m.groupValues[2].toIntOrNull()
            if (exponent == null || abs(exponent) > 10000) m.value
            else runCatching {
                BigDecimal(m.groupValues[1]).scaleByPowerOfTen(exponent).toPlainString()
            }.getOrDefault(m.value)
        }
        val replacements = listOf(
            "**" to "^", "sqrt" to "√", "cbrt" to "∛",
            "arcsin" to "asin", "arccos" to "acos", "arctan" to "atan",
            "−" to "−", "–" to "−", "—" to "−",
            "[" to "(", "]" to ")", "{" to "(", "}" to ")",
            "*" to "×", "/" to "÷", "-" to "−", "ran#" to "Ran#",
        )
        for ((from, to) in replacements) text = text.replace(from, to)
        // Thousands separators between digits are noise, not operators.
        text = text.replace(Regex("""(?<=\d),(?=\d)"""), "")
        // 2(3+4) -> 2×(3+4), but leave function calls like sin(30) alone.
        text = text.replace(Regex("""(?<=[\d\)])\s*(?=\()"""), "×")
        text = text.replace(Regex("""(?<=\d)x(?=\d)"""), "×")
        return text
            .filter { it.isDigit() || it.isLetter() || it in ".+−×÷^()%√∛⁻¹πτ= " }
            .replace(Regex("""\s+"""), "")
            .trim()
    }

    private fun isBinaryOperator(ch: Char) = ch in "+×÷^−"

    /** Live syntax check so a broken equation reports itself instead of a stale answer. */
    fun validate(expr: String): String? {
        if (expr.isEmpty()) return null
        var depth = 0
        var prev: Char? = null
        var numberHasDot = false
        for (ch in expr) {
            when (ch) {
                '(' -> {
                    val before = prev
                    if (before != null && (before.isDigit() || before == ')' || before == '.')) {
                        return "Missing operator"
                    }
                    depth++
                }
                ')' -> {
                    depth--
                    if (depth < 0) return "Unmatched bracket"
                    val before = prev
                    if (before == null || before == '(' || isBinaryOperator(before)) return "Empty bracket"
                    numberHasDot = false
                }
                '.' -> {
                    if (numberHasDot) return "Invalid number"
                    numberHasDot = true
                }
                in "+×÷^" -> {
                    val before = prev
                    if (before == null || isBinaryOperator(before)) return "Syntax error"
                    numberHasDot = false
                }
                '−' -> numberHasDot = false
            }
            prev = ch
        }
        if (depth > 0) return "Unclosed bracket"
        return null
    }

    /** The one-tap correction offered for the most common malformed forms. */
    fun suggestFix(expr: String): SmartFix? {
        val implicit = Regex("""([\d\.)])\(""").find(expr)
        if (implicit != null) {
            val at = implicit.range.last
            return SmartFix("Insert ×", expr.substring(0, at) + "×" + expr.substring(at))
        }
        val leading = Regex("^[+×÷^]{1,2}").find(expr)
        if (leading != null) return SmartFix("Remove leading ×", expr.removeRange(leading.range))
        val doubled = Regex("([+×÷^])([+×÷^])").find(expr)
        if (doubled != null) return SmartFix("Remove extra ×", expr.replaceRange(doubled.range, doubled.groupValues[2]))
        val open = expr.count { it == '(' }
        val close = expr.count { it == ')' }
        if (close > open) return SmartFix("Remove )", expr.replace(")", ""))
        if (open > close) return SmartFix("Add )", "$expr)")
        val doubleDot = Regex("(\\d+\\.\\d*)\\.(\\d*)").find(expr)
        if (doubleDot != null) {
            val at = doubleDot.range.first + doubleDot.groupValues[1].length
            return SmartFix("Remove extra .", expr.removeRange(at, at + 1))
        }
        return null
    }
}
