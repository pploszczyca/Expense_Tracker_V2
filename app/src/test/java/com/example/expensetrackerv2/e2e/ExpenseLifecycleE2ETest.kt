package com.example.expensetrackerv2.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.expensetrackerv2.MainActivity
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class, sdk = [34], qualifiers = "w411dp-h915dp")
class ExpenseLifecycleE2ETest {

    @get:Rule(order = 0)
    val databaseRule = TestDatabaseRule()

    @get:Rule(order = 1)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun addingOutgoAndIncome_updatesExpenseListAndWalletBalance() {
        composeRule.waitForTag(TestTags.MAIN_EMPTY_STATE)
        composeRule.onNodeWithTag(TestTags.MAIN_WALLET_AMOUNT).assertTextEquals("0.00")

        composeRule.addExpense(title = "Coffee", price = "15.50")
        composeRule.onNodeWithTag(TestTags.MAIN_WALLET_AMOUNT).assertTextEquals("-15.50")

        composeRule.addExpense(title = "Salary", price = "100.00", isIncome = true)
        composeRule.onNodeWithTag(TestTags.MAIN_WALLET_AMOUNT).assertTextEquals("84.50")
    }

    @Test
    fun invalidSubmission_showsValidationErrorsAndBlocksSave_thenValidDataSucceeds() {
        composeRule.waitForTag(TestTags.MAIN_ADD_EXPENSE_FAB)
        composeRule.onNodeWithTag(TestTags.MAIN_ADD_EXPENSE_FAB).performClick()

        composeRule.waitForTag(TestTags.FORM_SUBMIT_BUTTON)
        composeRule.onNodeWithTag(TestTags.FORM_SUBMIT_BUTTON).performClick()

        composeRule.onNodeWithText("Title is required").assertIsDisplayed()
        composeRule.onNodeWithText("Enter an amount greater than 0.00").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.FORM_SUBMIT_BUTTON).assertIsDisplayed()

        // Wait for the validation snackbar, then advance clock to dismiss it if over the submit button.
        composeRule.waitForText("Please fill in Title and Price greater than 0")
        composeRule.mainClock.advanceTimeBy(5_000)
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Please fill in Title and Price greater than 0")
                .fetchSemanticsNodes()
                .isEmpty()
        }

        composeRule.onNodeWithTag(TestTags.FORM_TITLE_INPUT)
            .performScrollTo()
            .performTextReplacement("Tea")
        composeRule.onNodeWithTag(TestTags.FORM_PRICE_INPUT)
            .performScrollTo()
            .performTextReplacement("8.00")
        composeRule.onNodeWithTag(TestTags.FORM_SUBMIT_BUTTON).performClick()

        composeRule.waitForTag(TestTags.expenseCard("Tea"))
    }

    @Test
    fun editingAndDeletingExpense_updatesListAndWalletBalance() {
        composeRule.addExpense(title = "Lunch", price = "20.00")
        composeRule.onNodeWithTag(TestTags.expenseCard("Lunch")).performClick()

        composeRule.waitForTag(TestTags.FORM_DELETE_BUTTON)
        composeRule.onNodeWithTag(TestTags.FORM_TITLE_INPUT)
            .performScrollTo()
            .performTextReplacement("Dinner")
        composeRule.onNodeWithTag(TestTags.FORM_PRICE_INPUT)
            .performScrollTo()
            .performTextReplacement("35.00")
        composeRule.onNodeWithTag(TestTags.FORM_SUBMIT_BUTTON).performClick()

        composeRule.waitForTag(TestTags.expenseCard("Dinner"))
        composeRule.onNodeWithTag(TestTags.expenseCard("Lunch")).assertDoesNotExist()
        composeRule.onNodeWithTag(TestTags.MAIN_WALLET_AMOUNT).assertTextEquals("-35.00")

        composeRule.onNodeWithTag(TestTags.expenseCard("Dinner")).performClick()
        composeRule.waitForTag(TestTags.FORM_DELETE_BUTTON)
        composeRule.onNodeWithTag(TestTags.FORM_DELETE_BUTTON).performClick()
        composeRule.waitForTag(TestTags.DIALOG_CONFIRM_BUTTON)
        composeRule.onNodeWithTag(TestTags.DIALOG_CONFIRM_BUTTON).performClick()

        composeRule.waitForTag(TestTags.MAIN_EMPTY_STATE)
        composeRule.onNodeWithTag(TestTags.MAIN_WALLET_AMOUNT).assertTextEquals("0.00")
    }

    @Test
    fun searchFiltersExpenses_andClosingSearchRestoresFullList() {
        composeRule.addExpense(title = "Morning Coffee", price = "12.00")
        composeRule.addExpense(title = "Groceries", price = "50.00")

        composeRule.onNodeWithTag(TestTags.MAIN_SEARCH_BUTTON).performClick()
        composeRule.waitForTag(TestTags.MAIN_SEARCH_INPUT)
        composeRule.onNodeWithTag(TestTags.MAIN_SEARCH_INPUT).performTextReplacement("coffee")

        composeRule.waitForTagToDisappear(TestTags.expenseCard("Groceries"))
        composeRule.onNodeWithTag(TestTags.expenseCard("Morning Coffee")).assertIsDisplayed()

        composeRule.onNodeWithTag(TestTags.MAIN_SEARCH_CLOSE_BUTTON).performClick()
        composeRule.waitForTag(TestTags.expenseCard("Groceries"))
        composeRule.onNodeWithTag(TestTags.expenseCard("Morning Coffee")).assertIsDisplayed()
    }

    @Test
    fun autocompleteSuggestsPreviousTitlesFromRealDatabase_orderedAndSelectable() {
        composeRule.addExpense(title = "Coffee", price = "10.00")
        composeRule.addExpense(title = "Coffee", price = "12.00")
        composeRule.addExpense(title = "Cocoa", price = "8.00")

        composeRule.waitForTag(TestTags.MAIN_ADD_EXPENSE_FAB)
        composeRule.onNodeWithTag(TestTags.MAIN_ADD_EXPENSE_FAB).performClick()
        composeRule.waitForTag(TestTags.FORM_TITLE_INPUT)

        composeRule.onNodeWithTag(TestTags.FORM_TITLE_INPUT)
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag(TestTags.FORM_TITLE_INPUT)
            .performTextReplacement("co")

        composeRule.waitForTag(TestTags.autoCompleteSuggestion("Coffee"))
        composeRule.waitForTag(TestTags.autoCompleteSuggestion("Cocoa"))
        val coffeeBounds = composeRule.onNodeWithTag(TestTags.autoCompleteSuggestion("Coffee"))
            .getBoundsInRoot()
        val cocoaBounds = composeRule.onNodeWithTag(TestTags.autoCompleteSuggestion("Cocoa"))
            .getBoundsInRoot()
        assertTrue(
            "Expected Coffee ($coffeeBounds) to appear above Cocoa ($cocoaBounds)",
            coffeeBounds.top < cocoaBounds.top,
        )
        composeRule.onNodeWithTag(TestTags.autoCompleteSuggestion("Coffee")).performClick()

        composeRule.onNodeWithTag(TestTags.FORM_PRICE_INPUT)
            .performScrollTo()
            .performTextReplacement("14.00")
        composeRule.onNodeWithTag(TestTags.FORM_SUBMIT_BUTTON).performClick()

        composeRule.waitForTag(TestTags.MAIN_WALLET_AMOUNT)
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithTag(TestTags.MAIN_WALLET_AMOUNT).assertTextEquals("-44.00")
            }.isSuccess
        }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag(TestTags.expenseCard("Coffee"))
                .fetchSemanticsNodes()
                .size == 3
        }
    }
}
