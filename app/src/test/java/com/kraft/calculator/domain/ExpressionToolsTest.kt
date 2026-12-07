package com.kraft.calculator.domain

import org.junit.Assert.*
import org.junit.Test

/** Pure input-transcription and syntax checks, now testable without Android. */
class ExpressionToolsTest {
    @Test fun translatesCommonForms() {
        assertEquals("100", ExpressionTools.translate("1e2"))
        assertEquals("2^3", ExpressionTools.translate("2**3"))
        assertEquals("2×(3+4)", ExpressionTools.translate("2(3+4)"))
        assertEquals("8×9", ExpressionTools.translate("8x9"))
        assertEquals("2×(3)", ExpressionTools.suggestFix("2(3)")?.replacement)
    }

    @Test fun validationCatchesMalformedInput() {
        assertEquals("Missing operator", ExpressionTools.validate("2(3)"))
        assertEquals("Unmatched bracket", ExpressionTools.validate("2+3)"))
        assertEquals("Unclosed bracket", ExpressionTools.validate("(2+3"))
        assertEquals("Syntax error", ExpressionTools.validate("2++3"))
        assertNull(ExpressionTools.validate("2+3"))
    }

    @Test fun suggestionsCoverCommonMistakes() {
        assertEquals("2×(3)", ExpressionTools.suggestFix("2(3)")?.replacement)
        assertEquals("2+3", ExpressionTools.suggestFix("++2+3")?.replacement)
        assertEquals("(2+3)", ExpressionTools.suggestFix("(2+3")?.replacement)
    }
}
