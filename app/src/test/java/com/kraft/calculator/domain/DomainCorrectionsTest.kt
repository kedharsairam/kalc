package com.kraft.calculator.domain

import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

/** Regression tests for arithmetic edge cases in trigonometry, finance, and formatting. */
class DomainCorrectionsTest {
    private fun eval(expression: String): Double =
        CalculatorEngine.evaluate(expression).replace("−", "-").toDouble()

    private fun evalBd(expression: String, precision: Int = 10): BigDecimal =
        BigDecimal(CalculatorEngine.evaluate(expression, precision = precision).replace("−", "-"))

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

    @Test fun arbitraryPrecisionExtremesAreFinite() {
        // Double would report Infinity/Overflow here; BigDecimal keeps a finite value.
        val exp1000 = CalculatorEngine.evaluate("exp(1000)")
        assertFalse(exp1000.contains("Overflow"))
        assertFalse(exp1000.contains("Infinity"))
        assertFalse(exp1000.contains("e")) // large integers print full digits, not capped scientific
        assertTrue(evalBd("exp(1000)") > BigDecimal.ZERO)

        val twoTo200 = evalBd("2^200")
        assertEquals(60, twoTo200.precision() - 1 - twoTo200.scale())
        assertTrue(twoTo200 > BigDecimal.ZERO)
        assertEquals(-2.0, eval("∛(−8)"), 1e-9)

        // Engineering notation must also handle arbitrarily large values.
        val eng = CalculatorEngine.evaluate("2^200", isEngMode = true, precision = 100)
        assertFalse(eng.contains("Overflow"))
        assertTrue(eng.contains("e"))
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

    @Test fun asinAtOneIgnoresScale() {
        assertEquals(90.0, eval("asin(1.000)"), 1e-9)
        assertEquals(0.0, eval("acos(1.000)"), 1e-9)
    }

    @Test(expected = CalculatorException::class)
    fun zeroToNegativePowerIsAnError() { eval("0^(-0.5)") }
}
