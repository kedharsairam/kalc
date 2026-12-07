package com.kraft.calculator.domain

import org.junit.Assert.*
import org.junit.Test

/** Serialization round-trip for the on-device history record. */
class CalculationEntryTest {
    @Test fun jsonRoundTripPreservesAllFields() {
        val entry = CalculationEntry(expression = "12+30", result = "42", timestamp = 1700000000000L)
        val json = entry.toJson()
        val back = CalculationEntry.fromJson(json)
        assertEquals("12+30", back.expression)
        assertEquals("42", back.result)
        assertEquals(1700000000000L, back.timestamp)
    }
}
