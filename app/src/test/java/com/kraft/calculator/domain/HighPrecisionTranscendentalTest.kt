package com.kraft.calculator.domain

import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

/** Verifies that transcendentals are computed in BigDecimal, not Double. */
class HighPrecisionTranscendentalTest {

    private val engine = CalculatorEngine
    private val ctx = java.math.MathContext(60)

    private fun eval(expression: String): BigDecimal =
        BigDecimal(engine.evaluate(expression, AngleMode.RADIAN, null, false, 50, emptyMap()))

    @Test fun sineIsAccurateBeyondDouble() {
        val expected = BigDecimal(
            "0.479425538604203000273287935215571388081803367940600675188616"
        )
        assertTrue(eval("sin(0.5)").subtract(expected, ctx).abs() < BigDecimal("1e-48"))
    }

    @Test fun naturalLogIsAccurateBeyondDouble() {
        val expected = BigDecimal(
            "0.693147180559945309417232121458176568075500134360255254120680"
        )
        assertTrue(eval("ln(2)").subtract(expected, ctx).abs() < BigDecimal("1e-48"))
    }

    @Test fun exponentialIsAccurateBeyondDouble() {
        val expected = BigDecimal(
            "2.718281828459045235360287471352662497757247093699959574966968"
        )
        assertTrue(eval("exp(1)").subtract(expected, ctx).abs() < BigDecimal("1e-48"))
    }
}
