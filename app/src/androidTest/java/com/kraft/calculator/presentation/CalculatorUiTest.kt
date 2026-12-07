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
import org.junit.Before
import org.junit.runner.RunWith

/** Real UI transitions on device: keypad, navigation, destructive confirmation and long readout. */
@RunWith(AndroidJUnit4::class)
class CalculatorUiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Before fun resetState() {
        rule.activityRule.scenario.onActivity { activity ->
            activity.getSharedPreferences("calculator_history", 0).edit().clear().commit()
        }
    }

    private fun press(label: String) {
        rule.onNodeWithContentDescription(label).performClick()
    }

    /** Units, History and Settings are direct buttons in the top row. */
    private fun openScreen(label: String) {
        press(label)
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
        openScreen("Settings")
        rule.onNodeWithText("Settings").assertIsDisplayed()
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        rule.onNodeWithContentDescription("All clear").assertIsDisplayed()
    }

    @Test fun clearHistoryAsksForConfirmation() {
        press("2"); press("Plus"); press("2"); press("Equals")
        rule.waitForIdle()
        openScreen("History")
        rule.onNodeWithText("Clear all").performClick()
        rule.onNodeWithText("Clear all history?").assertIsDisplayed()
    }

    @Test fun longInputDoesNotCrashAndKeepsResultSemantics() {
        for (digit in "12345678901234567890") press(digit.toString())
        rule.waitForIdle()
        // Full digits are shown now (no scientific notation cap on integer results).
        assertTrue(
            rule.onAllNodesWithContentDescription("12345678901234567890", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test fun unitsOpensAndCloses() {
        openScreen("Units")
        rule.onNodeWithText("Unit converter").assertIsDisplayed()
        rule.onNodeWithText("Length").assertIsDisplayed()
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        rule.onNodeWithContentDescription("All clear").assertIsDisplayed()
    }
}
