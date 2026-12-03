package com.kraft.calculator.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kraft.calculator.MainActivity
import org.junit.Rule
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real UI transitions on device: keypad, navigation, destructive confirmation and long readout. */
@RunWith(AndroidJUnit4::class)
class CalculatorUiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun press(label: String) {
        rule.onNodeWithContentDescription(label).performClick()
    }

    /** Tools, History and Settings now live behind the single overflow menu. */
    private fun menuAction(label: String) {
        press("More options")
        rule.onNodeWithContentDescription(label).performClick()
        rule.waitForIdle()
    }

    @Test fun keypadCalculatesAndExposesResult() {
        press("7"); press("Multiply"); press("8"); press("Equals")
        rule.waitForIdle()
        assertTrue(
            rule.onAllNodesWithContentDescription("56", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test fun settingsBackReturnsToCalculator() {
        menuAction("Settings")
        rule.onNodeWithText("Settings").assertIsDisplayed()
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        rule.onNodeWithContentDescription("All clear").assertIsDisplayed()
    }

    @Test fun clearHistoryAsksForConfirmation() {
        press("2"); press("Plus"); press("2"); press("Equals")
        rule.waitForIdle()
        menuAction("History")
        rule.onNodeWithText("Clear all").performClick()
        rule.onNodeWithText("Clear all history?").assertIsDisplayed()
    }

    @Test fun longInputDoesNotCrashAndKeepsResultSemantics() {
        for (digit in "12345678901234567890") press(digit.toString())
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Result 1.23456789e19", substring = true).assertIsDisplayed()
    }

    @Test fun toolsSheetOpensAndCloses() {
        menuAction("Tools")
        rule.onNodeWithText("Units").assertIsDisplayed()
        rule.onNodeWithText("EMI").assertIsDisplayed()
        rule.onNodeWithText("GST").assertIsDisplayed()
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        rule.onNodeWithContentDescription("All clear").assertIsDisplayed()
    }
}
