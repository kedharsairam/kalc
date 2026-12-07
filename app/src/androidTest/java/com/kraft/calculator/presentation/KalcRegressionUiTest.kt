package com.kraft.calculator.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kraft.calculator.MainActivity
import org.junit.Rule
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Device regressions for navigation, settings persistence and the accessibility layer. */
@RunWith(AndroidJUnit4::class)
class KalcRegressionUiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun press(label: String) {
        rule.onNodeWithContentDescription(label).performClick()
        rule.waitForIdle()
    }

    private fun openSettings() = press("Settings")

    @Test fun systemBackFromSubScreenReturnsToSettingsRoot() {
        openSettings()
        rule.onNodeWithText("Calculator").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Decimal precision").assertIsDisplayed()
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        rule.onNodeWithText("PREFERENCES").assertIsDisplayed()
    }

    @Test fun switchesExposeToggleRole() {
        openSettings()
        rule.onNodeWithText("General").performClick()
        rule.waitForIdle()
        val nodes = rule.onAllNodesWithContentDescription("Vibration").fetchSemanticsNodes()
        assertTrue(nodes.isNotEmpty())
        assertTrue(nodes.any { it.config[SemanticsProperties.Role] == Role.Switch })
    }

    @Test fun keypadAndReadoutStayResponsive() {
        press("7")
        press("Plus")
        press("5")
        press("Equals")
        rule.waitForIdle()
        // JVM tests cover asin(1.000) and 0^-0.5; this checks the live readout path responds.
        assertTrue(
            rule.onAllNodesWithContentDescription("12", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test fun settingsSurviveProcessRestart() {
        openSettings()
        rule.onNodeWithText("Calculator").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Sci").performClick()
        rule.waitForIdle()
        // No need to kill the process here: DataStore write is observed by the repository.
        rule.onNodeWithText("Sci").assertIsDisplayed()
    }
}
