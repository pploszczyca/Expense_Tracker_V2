package com.example.expensetrackerv2.e2e.robots

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags

fun ComposeTestRule.statistics(block: StatisticsRobot.() -> Unit): StatisticsRobot =
    StatisticsRobot(this).apply(block)

/** Robot for interacting with and asserting on the Statistics screen. */
class StatisticsRobot(composeRule: ComposeTestRule) : ComposeRobot(composeRule) {

    fun waitUntilVisible() {
        waitForTag(TestTags.STATS_OUTGO_CARD)
    }

    fun navigateBack() {
        tapBack()
    }

    fun assertOutgoContains(amountText: String) {
        assertCardContainsText(TestTags.STATS_OUTGO_CARD, amountText)
    }

    fun assertIncomeContains(amountText: String) {
        assertCardContainsText(TestTags.STATS_INCOME_CARD, amountText)
    }

    fun assertTotalContains(amountText: String) {
        assertCardContainsText(TestTags.STATS_TOTAL_CARD, amountText)
    }

    fun assertCategoryBreakdown(categoryName: String, amountWithPercentage: String) {
        assertScrollableTextDisplayed(categoryName)
        assertScrollableTextDisplayed(amountWithPercentage)
    }

    private fun assertCardContainsText(cardTag: String, expectedText: String) {
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(cardTag).assert(
                hasAnyDescendant(hasText(expectedText, substring = true)),
            )
        }
    }

    private fun assertScrollableTextDisplayed(text: String) {
        waitForText(text)
        composeRule.onNodeWithText(text).performScrollTo().assertIsDisplayed()
    }
}
