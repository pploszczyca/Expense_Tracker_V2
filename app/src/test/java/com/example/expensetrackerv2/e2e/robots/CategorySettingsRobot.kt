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
        waitForCategoryDialogSaved(name)
    }

    fun renameCategory(oldName: String, newName: String) {
        val editTag = TestTags.categoryEditButton(oldName)
        waitForTag(editTag)
        composeRule.onNodeWithTag(editTag).performClick()
        waitForTag(TestTags.CATEGORY_NAME_INPUT)
        composeRule.onNodeWithText("Save").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.CATEGORY_NAME_INPUT).performTextReplacement(newName)
        confirmDialog()
        waitForCategoryDialogSaved(newName)
    }

    fun submitBlankCategoryAndAssertError() {
        waitForTag(TestTags.CATEGORY_ADD_FAB)
        composeRule.onNodeWithTag(TestTags.CATEGORY_ADD_FAB).performClick()
        waitForTag(TestTags.CATEGORY_NAME_INPUT)
        composeRule.onNodeWithTag(TestTags.CATEGORY_NAME_INPUT).performTextReplacement("   ")
        confirmDialog()
        waitUntilAssertionPasses {
            composeRule.onNodeWithText("Category name is required").assertIsDisplayed()
        }
        dismissDialog()
        waitForTagToDisappear(TestTags.CATEGORY_NAME_INPUT)
    }

    fun deleteCategory(name: String) {
        val deleteTag = TestTags.categoryDeleteButton(name)
        waitForTag(deleteTag)
        composeRule.onNodeWithTag(deleteTag).performClick()
        confirmDialog()
        waitForTextToDisappear(name)
    }

    fun navigateBack() {
        tapBack()
    }

    fun assertEmptyStateVisible() {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(TestTags.CATEGORY_EMPTY_STATE).assertIsDisplayed()
        }
    }

    fun assertCategoryVisible(name: String) {
        waitForTag(TestTags.categoryEditButton(name))
        waitUntilAssertionPasses {
            composeRule.onNodeWithText(name).assertIsDisplayed()
        }
    }

    fun assertCategoryNotPresent(name: String) {
        waitUntilAssertionPasses {
            composeRule.onNodeWithText(name).assertDoesNotExist()
        }
    }

    private fun waitForCategoryDialogSaved(name: String) {
        waitForTagToDisappear(TestTags.CATEGORY_NAME_INPUT)
        waitForTag(TestTags.categoryEditButton(name))
    }
}
