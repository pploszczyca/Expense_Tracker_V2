package com.example.expensetrackerv2.e2e

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class, sdk = [34])
class CategoriesAndStatisticsE2ETest {

    @get:Rule(order = 0)
    val databaseRule = TestDatabaseRule()

    @get:Rule(order = 1)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun createCategory_assignToExpense_andVerifyOnMainAndStatistics() {
        composeRule.openDrawerAndClick(TestTags.MAIN_DRAWER_CATEGORIES)

        composeRule.waitForTag(TestTags.CATEGORY_ADD_FAB)
        composeRule.onNodeWithTag(TestTags.CATEGORY_ADD_FAB).performClick()
        composeRule.waitForTag(TestTags.CATEGORY_NAME_INPUT)
        composeRule.onNodeWithTag(TestTags.CATEGORY_NAME_INPUT).performTextReplacement("Food")
        composeRule.onNodeWithTag(TestTags.DIALOG_CONFIRM_BUTTON).performClick()

        composeRule.waitForText("Food")
        composeRule.onNodeWithTag(TestTags.TOP_BAR_BACK_BUTTON).performClick()

        composeRule.waitForTag(TestTags.MAIN_ADD_EXPENSE_FAB)
        composeRule.addExpense(
            title = "Lunch",
            price = "25.00",
            categoryName = "Food",
        )

        composeRule.onNodeWithTag(TestTags.expenseCard("Lunch"))
            .assert(hasText("Food", substring = true))

        composeRule.openDrawerAndClick(TestTags.MAIN_DRAWER_STATISTICS)

        composeRule.waitForTag(TestTags.STATS_OUTGO_CARD)
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodes(
                hasTestTag(TestTags.STATS_OUTGO_CARD) and
                    hasAnyDescendant(hasText("25.00", substring = true)),
            ).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag(TestTags.STATS_OUTGO_CARD)
            .assert(hasAnyDescendant(hasText("25.00", substring = true)))
        composeRule.onNodeWithTag(TestTags.STATS_TOTAL_CARD)
            .assert(hasAnyDescendant(hasText("-25.00", substring = true)))
        composeRule.onNodeWithText("Food").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("25.00 (100%)").performScrollTo().assertIsDisplayed()
    }
}
