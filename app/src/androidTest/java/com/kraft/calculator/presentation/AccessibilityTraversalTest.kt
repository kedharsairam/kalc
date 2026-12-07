package com.kraft.calculator.presentation

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kraft.calculator.MainActivity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Every control that carries a Role must also carry a name for screen readers. */
@RunWith(AndroidJUnit4::class)
class AccessibilityTraversalTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun assertLabelled(screen: String) {
        val root = rule.onRoot().fetchSemanticsNode()
        val unnamed = mutableListOf<String>()
        fun walk(node: androidx.compose.ui.semantics.SemanticsNode) {
            val role = node.config.getOrNull(SemanticsProperties.Role)
            val hasDesc = node.config.getOrNull(SemanticsProperties.ContentDescription)?.isNotEmpty() == true
            val hasText = node.config.getOrNull(SemanticsProperties.Text)?.isNotEmpty() == true
            if (role != null && !hasDesc && !hasText) unnamed += role.toString()
            node.children.forEach { walk(it) }
        }
        walk(root)
        assertTrue("$screen has unnamed controls: $unnamed", unnamed.isEmpty())
    }

    @Test fun calculatorControlsAreLabelled() {
        assertLabelled("calculator")
    }

    @Test fun settingsScreensAreLabelled() {
        rule.onNodeWithContentDescription("Settings").performClick()
        rule.waitForIdle()
        assertLabelled("settings root")
    }
}
