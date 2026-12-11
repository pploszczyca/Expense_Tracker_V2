package com.example.expensetrackerv2.e2e.robots

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags

fun ComposeTestRule.categorySettings(block: CategorySettingsRobot.() -> Unit): CategorySettingsRobot =
    CategorySettingsRobot(this).apply(block)

/** Robot for interacting with and asserting on the Category Settings screen. */
class CategorySettingsRobot(composeRule: ComposeTestRule) : ComposeRobot(composeRule) {

    fun waitUntilVisible() {
        waitForTag(TestTags.CATEGORY_ADD_FAB)
    }

    fun addCategory(name: String) {
        waitForTag(TestTags.CATEGORY_ADD_FAB)
        composeRule.onNodeWithTag(TestTags.CATEGORY_ADD_FAB).performClick()
        waitForTag(TestTags.CATEGORY_NAME_INPUT)
        composeRule.onNodeWithTag(TestTags.CATEGORY_NAME_INPUT).performTextReplacement(name)
        confirmDialog()
        waitForText(name)
    }

    fun navigateBack() {
        tapBack()
    }

    fun assertCategoryVisible(name: String) {
        waitUntilAssertionPasses {
            composeRule.onNodeWithText(name).assertIsDisplayed()
        }
    }
}
