package com.kraft.calculator.domain

import org.junit.Assert.*
import org.junit.Test

/** Regression tests for arithmetic defects found in the 2026-12 Kalc audit. */
class DomainCorrectionsTest {
    private fun eval(expression: String): Double =
        CalculatorEngine.evaluate(expression).replace("−", "-").toDouble()

    @Test fun unaryMinusBindsBelowPowerAndPostfix() {
        assertEquals(-25.0, eval("−5²"), 1e-9)
        assertEquals(-4.0, eval("−2^2"), 1e-9)
        assertEquals(-120.0, eval("−5!"), 1e-9)
        assertEquals(0.25, eval("2^−2"), 1e-9)
        assertEquals(-2.0, eval("−5+3"), 1e-9)
    }

    @Test fun percentIsPostfixAndNeverCrashes() {
        assertEquals(0.1, eval("10%"), 1e-9)
        assertEquals(1.0, eval("2×50%"), 1e-9)
        expectError("2++3", "Syntax Error")
        expectError("1÷÷2", "Syntax Error")
    }

    @Test fun singularitiesAndExtremesAreDefined() {
        expectError("tan(−90)", "Domain Error")
        expectError("tan(270)", "Domain Error")
        assertEquals(1.0, eval("tanh(400)"), 1e-9)
        assertTrue(eval("sinh⁻¹(−1e10)").isFinite())
        assertTrue(eval("cosh⁻¹(1e200)").isFinite())
        assertTrue(CalculatorEngine.evaluate("1÷3000000000").contains("e"))
    }

    @Test fun normaliseRejectsUnmatchedCloseParen() {
        assertEquals("2+3", CalculatorEngine.normalize("2+3)"))
        assertEquals("", CalculatorEngine.normalize(")"))
    }

    @Test fun emiHandlesExtremesWithoutInfinityOrNaN() {
        val normal = FinanceCalculators.emi(100_000.0, 8.5, 240)
        assertEquals(867.8232333655341, normal.emi, 1e-6)
        val zero = FinanceCalculators.emi(1200.0, 0.0, 12)
        assertEquals(100.0, zero.emi, 1e-9)
        val tiny = FinanceCalculators.emi(1200.0, 1e-14, 12)
        assertTrue(tiny.emi.isFinite())
        val huge = FinanceCalculators.emi(1200.0, 1e6, 240)
        assertTrue(huge.emi.isFinite())
    }

    @Test fun usCustomaryVolumeIsInternallyConsistent() {
        val units = UnitConverter.unitsFor(ConverterCategory.VOLUME)
        fun v(symbol: String) = units.first { it.symbol == symbol }
        val gallon = UnitConverter.convert(1.0, v("gal"), v("L"))
        assertEquals(gallon, UnitConverter.convert(4.0, v("qt"), v("L")), 1e-9)
        assertEquals(gallon, UnitConverter.convert(8.0, v("pt"), v("L")), 1e-9)
        assertEquals(gallon, UnitConverter.convert(16.0, v("cup"), v("L")), 1e-9)
        assertEquals(gallon, UnitConverter.convert(128.0, v("fl oz"), v("L")), 1e-9)
    }

    private fun expectError(expression: String, expected: String) {
        try {
            CalculatorEngine.evaluate(expression)
            fail("Expected $expected for $expression")
        } catch (e: CalculatorException) {
            assertEquals(expected, e.message)
        }
    }
}
