package com.kraft.calculator.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class GroupingTest {
    @Test fun indianGroupsLakhsAndCrores() {
        assertEquals("1,23,456", formatWithGrouping("123456", groupingSeparator = "IN"))
        assertEquals("12,34,56,789", formatWithGrouping("123456789", groupingSeparator = "IN"))
        assertEquals("1,23,456.78", formatWithGrouping("123456.78", groupingSeparator = "IN"))
    }

    @Test fun westernKeepsThreeDigitGroups() {
        assertEquals("1,234,567", formatWithGrouping("1234567"))
        assertEquals("1 234 567", formatWithGrouping("1234567", groupingSeparator = " "))
        assertEquals("1,234", formatWithGrouping("1234", groupingSeparator = "IN"))
    }

    @Test fun negativeAndExpressionsSurvive() {
        assertEquals("−12,34,567", formatWithGrouping("−1234567", groupingSeparator = "IN"))
        assertEquals("2+3", formatWithGrouping("2+3", groupingSeparator = "IN"))
    }
}
