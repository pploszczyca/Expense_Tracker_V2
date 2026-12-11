package com.example.expensetrackerv2.e2e.robots

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags

fun ComposeTestRule.mainScreen(block: MainScreenRobot.() -> Unit): MainScreenRobot =
    MainScreenRobot(this).apply(block)

/** Robot for interacting with and asserting on the Main screen. */
class MainScreenRobot(composeRule: ComposeTestRule) : ComposeRobot(composeRule) {

    fun waitUntilVisible() {
        waitForTag(TestTags.MAIN_ADD_EXPENSE_FAB)
    }

    fun tapAddExpense() {
        waitForTag(TestTags.MAIN_ADD_EXPENSE_FAB)
        composeRule.onNodeWithTag(TestTags.MAIN_ADD_EXPENSE_FAB).performClick()
    }

    fun tapExpense(title: String) {
        val cardTag = TestTags.expenseCard(title)
        waitForTag(cardTag)
        composeRule.onNodeWithTag(cardTag).performClick()
    }

    fun addExpense(
        title: String,
        price: String,
        isIncome: Boolean = false,
        categoryName: String? = null,
        place: String? = null,
    ) {
        waitForTag(TestTags.MAIN_ADD_EXPENSE_FAB)
        val cardTag = TestTags.expenseCard(title)
        val existingCount = composeRule.onAllNodesWithTag(cardTag).fetchSemanticsNodes().size
        tapAddExpense()
        composeRule.expenseForm {
            waitUntilVisible()
            if (isIncome) selectIncome()
            enterPrice(price)
            enterTitle(title)
            if (categoryName != null) selectCategory(categoryName)
            if (place != null) enterPlace(place)
            submit()
        }
        waitForTag(TestTags.MAIN_ADD_EXPENSE_FAB)
        waitForNodeCount(cardTag) { it >= existingCount + 1 }
    }

    fun openSearch() {
        waitForTag(TestTags.MAIN_SEARCH_BUTTON)
        composeRule.onNodeWithTag(TestTags.MAIN_SEARCH_BUTTON).performClick()
        waitForTag(TestTags.MAIN_SEARCH_INPUT)
    }

    fun search(query: String) {
        if (composeRule.onAllNodesWithTag(TestTags.MAIN_SEARCH_INPUT).fetchSemanticsNodes().isEmpty()) {
            openSearch()
        }
        composeRule.onNodeWithTag(TestTags.MAIN_SEARCH_INPUT).performTextReplacement(query)
    }

    fun closeSearch() {
        waitForTag(TestTags.MAIN_SEARCH_CLOSE_BUTTON)
        composeRule.onNodeWithTag(TestTags.MAIN_SEARCH_CLOSE_BUTTON).performClick()
    }

    fun openCategories() {
        openDrawerAndClick(TestTags.MAIN_DRAWER_CATEGORIES)
    }

    fun openStatistics() {
        openDrawerAndClick(TestTags.MAIN_DRAWER_STATISTICS)
    }

    fun assertEmptyStateVisible() {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(TestTags.MAIN_EMPTY_STATE).assertIsDisplayed()
        }
    }

    fun assertWalletBalance(expected: String) {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(TestTags.MAIN_WALLET_AMOUNT).assertTextEquals(expected)
        }
    }

    fun assertExpenseVisible(title: String) {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(TestTags.expenseCard(title)).assertIsDisplayed()
        }
    }

    fun assertExpenseNotPresent(title: String) {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(TestTags.expenseCard(title)).assertDoesNotExist()
        }
    }

    fun assertExpenseCount(title: String, expectedCount: Int) {
        waitUntilAssertionPasses {
            composeRule.onAllNodesWithTag(TestTags.expenseCard(title))
                .assertCountEquals(expectedCount)
        }
    }

    fun assertExpenseHasCategory(title: String, categoryName: String) {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(TestTags.expenseCard(title))
                .assert(hasText(categoryName, substring = true))
        }
    }

    private fun openDrawerAndClick(drawerItemTag: String) {
        waitForTag(TestTags.MAIN_MENU_BUTTON)
        composeRule.onNodeWithTag(TestTags.MAIN_MENU_BUTTON).performClick()
        // Wait until the drawer slide-in animation moves the item onto the viewport before clicking.
        composeRule.waitUntil(DEFAULT_TIMEOUT_MS) {
            composeRule.onAllNodesWithTag(drawerItemTag)
                .fetchSemanticsNodes()
                .firstOrNull()
                ?.let { it.positionInRoot.x >= 0f } == true
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(drawerItemTag).performSemanticsAction(SemanticsActions.OnClick)
    }
}
