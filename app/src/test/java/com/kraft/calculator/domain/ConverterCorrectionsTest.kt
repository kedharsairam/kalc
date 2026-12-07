package com.kraft.calculator.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the converter data corrections so a swapped factor cannot regress silently. */
class ConverterCorrectionsTest {

    private val converter = UnitConverter

    @Test fun currencyRatesAreApplied() {
        val units = converter.unitsFor(ConverterCategory.CURRENCY)
        val usd = units.first { it.id == "urrency_usd" }
        val inr = units.first { it.id == "urrency_inr" }
        val rates = mapOf("usd" to 1.0, "inr" to 83.0)
        assertEquals(8300.0, converter.convertCurrency(100.0, usd, inr, rates)!!, 1e-6)
    }

    @Test fun flowRateDirection() {
        val units = converter.unitsFor(ConverterCategory.FLOW_RATE)
        val m3s = units.first { it.id == "cubic_meter_per_second" }
        val ls = units.first { it.id == "liter_per_second" }
        assertEquals(1000.0, converter.convert(1.0, m3s, ls), 1e-6)
    }

    @Test fun megaAndGigaJouleAreNotSwapped() {
        val units = converter.unitsFor(ConverterCategory.ENERGY)
        val j = units.first { it.id == "joule" }
        val mj = units.first { it.id == "megajoule" }
        val gj = units.first { it.id == "gigajoule" }
        assertEquals(1e6, converter.convert(1.0, mj, j), 1e-3)
        assertEquals(1e9, converter.convert(1.0, gj, j), 1e-3)
    }

    @Test fun numberBaseUsesRadixFromSymbol() {
        val units = converter.unitsFor(ConverterCategory.NUMBER_BASE)
        val binary = units.first { it.symbol == "base2" }
        val decimal = units.first { it.symbol == "base10" }
        assertEquals("2", converter.convertNumberBase("10", binary, decimal))
    }

    @Test fun reciprocalFuelConsumption() {
        val units = converter.unitsFor(ConverterCategory.FUEL_CONSUMPTION)
        val kmL = units.first { it.id == "kilometer_per_liter" }
        val l100 = units.first { it.id == "liter_per_100_kilometer" }
        assertEquals(20.0, converter.convert(5.0, kmL, l100), 1e-6)
    }

    @Test fun fuelConsumptionMilesPerGallonToLitersPer100Km() {
        val units = converter.unitsFor(ConverterCategory.FUEL_CONSUMPTION)
        val mpg = units.first { it.id == "mile_per_gallon_us" }
        val l100 = units.first { it.id == "liter_per_100_kilometer" }
        assertEquals(7.8405, converter.convert(30.0, mpg, l100), 1e-3)
    }

    @Test fun fuelConsumptionLitersPer100KmToLitersPerKm() {
        val units = converter.unitsFor(ConverterCategory.FUEL_CONSUMPTION)
        val l100 = units.first { it.id == "liter_per_100_kilometer" }
        val lkm = units.first { it.id == "liter_per_kilometer" }
        assertEquals(0.2, converter.convert(20.0, l100, lkm), 1e-9)
    }

    @Test fun missingCurrencyRateFailsClosed() {
        val units = converter.unitsFor(ConverterCategory.CURRENCY)
        val usd = units.first { it.id == "urrency_usd" }
        val eur = units.first { it.id == "urrency_eur" }
        assertEquals(null, converter.convertCurrency(100.0, usd, eur, mapOf("usd" to 1.0)))
    }

    @Test fun nonFiniteInputIsNotConverted() {
        val units = converter.unitsFor(ConverterCategory.LENGTH)
        val a = units.first()
        assertTrue(converter.convert(Double.NaN, a, a).isNaN())
        assertTrue(converter.convert(Double.POSITIVE_INFINITY, a, a).isInfinite())
    }
}
