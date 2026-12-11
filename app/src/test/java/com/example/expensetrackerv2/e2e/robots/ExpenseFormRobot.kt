package com.example.expensetrackerv2.e2e.robots

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import org.junit.Assert.assertTrue

fun ComposeTestRule.expenseForm(block: ExpenseFormRobot.() -> Unit): ExpenseFormRobot =
    ExpenseFormRobot(this).apply(block)

/** Robot for interacting with and asserting on the Expense Form screen. */
class ExpenseFormRobot(composeRule: ComposeTestRule) : ComposeRobot(composeRule) {

    companion object {
        const val VALIDATION_SNACKBAR_MESSAGE = "Please fill in Title and Price greater than 0"
        const val TITLE_REQUIRED_ERROR = "Title is required"
        const val PRICE_REQUIRED_ERROR = "Enter an amount greater than 0.00"
        private const val SNACKBAR_DISMISS_ADVANCE_MS = 5_000L
    }

    fun waitUntilVisible() {
        waitForTag(TestTags.FORM_PRICE_INPUT)
    }

    fun waitUntilEditModeReady() {
        waitForTag(TestTags.FORM_DELETE_BUTTON)
    }

    fun selectIncome() {
        selectExpenseType(TestTags.FORM_TYPE_INCOME)
    }

    fun selectOutgo() {
        selectExpenseType(TestTags.FORM_TYPE_OUTGO)
    }

    fun enterPrice(price: String) {
        enterFieldText(TestTags.FORM_PRICE_INPUT, price)
    }

    fun enterTitle(title: String) {
        enterFieldText(TestTags.FORM_TITLE_INPUT, title)
    }

    fun focusAndTypeTitle(query: String) {
        waitForTag(TestTags.FORM_TITLE_INPUT)
        composeRule.onNodeWithTag(TestTags.FORM_TITLE_INPUT)
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag(TestTags.FORM_TITLE_INPUT)
            .performTextReplacement(query)
    }

    fun enterPlace(place: String) {
        enterFieldText(TestTags.FORM_PLACE_INPUT, place)
    }

    fun selectCategory(name: String) {
        val chipTag = TestTags.formCategoryChip(name)
        waitForTag(chipTag)
        composeRule.onNodeWithTag(chipTag)
            .performScrollTo()
            .performClick()
    }

    fun selectTitleSuggestion(text: String) {
        val suggestionTag = TestTags.autoCompleteSuggestion(text)
        waitForTag(suggestionTag)
        composeRule.onNodeWithTag(suggestionTag).performClick()
    }

    fun submit() {
        waitForTag(TestTags.FORM_SUBMIT_BUTTON)
        composeRule.onNodeWithTag(TestTags.FORM_SUBMIT_BUTTON).performClick()
    }

    fun deleteAndConfirm() {
        waitForTag(TestTags.FORM_DELETE_BUTTON)
        composeRule.onNodeWithTag(TestTags.FORM_DELETE_BUTTON).performClick()
        confirmDialog()
    }

    fun dismissValidationSnackbar(message: String = VALIDATION_SNACKBAR_MESSAGE) {
        waitForText(message)
        composeRule.mainClock.advanceTimeBy(SNACKBAR_DISMISS_ADVANCE_MS)
        waitForTextToDisappear(message)
    }

    fun assertStillOnForm() {
        composeRule.onNodeWithTag(TestTags.FORM_SUBMIT_BUTTON).assertIsDisplayed()
    }

    fun assertValidationErrorDisplayed(message: String) {
        composeRule.onNodeWithText(message).assertIsDisplayed()
    }

    fun assertTitleRequiredError() {
        assertValidationErrorDisplayed(TITLE_REQUIRED_ERROR)
    }

    fun assertPriceGreaterThanZeroError() {
        assertValidationErrorDisplayed(PRICE_REQUIRED_ERROR)
    }

    fun assertSuggestionAppearsAbove(first: String, second: String) {
        val firstTag = TestTags.autoCompleteSuggestion(first)
        val secondTag = TestTags.autoCompleteSuggestion(second)
        waitForTag(firstTag)
        waitForTag(secondTag)
        val firstBounds = composeRule.onNodeWithTag(firstTag).getBoundsInRoot()
        val secondBounds = composeRule.onNodeWithTag(secondTag).getBoundsInRoot()
        assertTrue(
            "Expected $first ($firstBounds) to appear above $second ($secondBounds)",
            firstBounds.top < secondBounds.top,
        )
    }

    private fun selectExpenseType(tag: String) {
        waitForTag(tag)
        // Invoke OnClick semantics action directly after scrolling for reliable segmented-button selection.
        composeRule.onNodeWithTag(tag)
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(tag).assertIsSelected()
    }

    private fun enterFieldText(tag: String, value: String) {
        waitForTag(tag)
        composeRule.onNodeWithTag(tag)
            .performScrollTo()
            .performTextReplacement(value)
    }
}
