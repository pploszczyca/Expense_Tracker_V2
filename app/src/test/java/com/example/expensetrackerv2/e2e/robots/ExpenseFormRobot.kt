package com.example.expensetrackerv2.e2e.robots

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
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
        const val TYPE_OUTGO_LABEL = "Expense (-)"
        const val TYPE_INCOME_LABEL = "Income (+)"
        private const val SNACKBAR_DISMISS_ADVANCE_MS = 5_000L
    }

    fun waitUntilVisible() {
        waitForTag(TestTags.FORM_PRICE_INPUT)
    }

    fun waitUntilEditModeReady() {
        waitForTag(TestTags.FORM_DELETE_BUTTON)
    }

    fun toggleType() {
        waitForTag(TestTags.FORM_TYPE_TOGGLE)
        composeRule.onNodeWithTag(TestTags.FORM_TYPE_TOGGLE)
            .performScrollTo()
            .performClick()
    }

    fun selectIncome() {
        ensureTypeSelected(TYPE_INCOME_LABEL)
        assertTypeIsIncome()
    }

    fun selectOutgo() {
        ensureTypeSelected(TYPE_OUTGO_LABEL)
        assertTypeIsOutgo()
    }

    fun expandDetails() {
        if (composeRule.onAllNodesWithTag(TestTags.FORM_PLACE_INPUT).fetchSemanticsNodes().isEmpty()) {
            waitForTag(TestTags.FORM_DETAILS_TOGGLE)
            composeRule.onNodeWithTag(TestTags.FORM_DETAILS_TOGGLE)
                .performScrollTo()
                .performClick()
            waitForTag(TestTags.FORM_PLACE_INPUT)
        }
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

    fun pressNextOnPrice() {
        performFieldImeAction(TestTags.FORM_PRICE_INPUT)
    }

    fun pressDoneOnTitle() {
        performFieldImeAction(TestTags.FORM_TITLE_INPUT)
    }

    fun enterPlace(place: String) {
        expandDetails()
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
        waitUntilAssertionPasses {
            composeRule.onNodeWithText(message).assertIsDisplayed()
        }
    }

    fun assertCategorySelected(name: String) {
        val chipTag = TestTags.formCategoryChip(name)
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(chipTag)
                .performScrollTo()
                .assertIsSelected()
        }
    }

    fun assertTitleRequiredError() {
        assertValidationErrorDisplayed(TITLE_REQUIRED_ERROR)
    }

    fun assertPriceGreaterThanZeroError() {
        assertValidationErrorDisplayed(PRICE_REQUIRED_ERROR)
    }

    fun assertTypeIsOutgo() {
        assertTypeLabel(TYPE_OUTGO_LABEL)
    }

    fun assertTypeIsIncome() {
        assertTypeLabel(TYPE_INCOME_LABEL)
    }

    fun assertDetailsCollapsed() {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(TestTags.FORM_PLACE_INPUT).assertDoesNotExist()
            composeRule.onNodeWithTag(TestTags.FORM_DATE_TODAY).assertIsDisplayed()
            composeRule.onNodeWithTag(TestTags.FORM_DATE_YESTERDAY).assertIsDisplayed()
        }
    }

    fun assertDetailsExpanded() {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(TestTags.FORM_PLACE_INPUT).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag(TestTags.FORM_DESCRIPTION_INPUT).performScrollTo().assertIsDisplayed()
        }
    }

    fun assertPriceFocused() {
        assertFieldFocused(TestTags.FORM_PRICE_INPUT)
    }

    fun assertTitleFocused() {
        assertFieldFocused(TestTags.FORM_TITLE_INPUT)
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

    private fun ensureTypeSelected(label: String) {
        waitForTag(TestTags.FORM_TYPE_TOGGLE)
        if (composeRule.onAllNodes(hasTestTag(TestTags.FORM_TYPE_TOGGLE) and hasText(label))
                .fetchSemanticsNodes()
                .isEmpty()
        ) {
            composeRule.onNodeWithTag(TestTags.FORM_TYPE_TOGGLE)
                .performScrollTo()
                .performClick()
        }
    }

    private fun assertTypeLabel(label: String) {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(TestTags.FORM_TYPE_TOGGLE).assertTextContains(label)
        }
    }

    private fun assertFieldFocused(tag: String) {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(tag).assertIsFocused()
        }
    }

    private fun performFieldImeAction(tag: String) {
        waitForTag(tag)
        composeRule.onNodeWithTag(tag)
            .performScrollTo()
            .performImeAction()
    }

    private fun enterFieldText(tag: String, value: String) {
        waitForTag(tag)
        composeRule.onNodeWithTag(tag)
            .performScrollTo()
            .performTextReplacement(value)
    }
}
