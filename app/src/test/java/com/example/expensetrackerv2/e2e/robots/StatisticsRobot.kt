package com.example.expensetrackerv2.e2e.robots

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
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

    fun selectCustomPreset() {
        scrollToTop()
        waitForTag(TestTags.STATS_PRESET_CUSTOM)
        composeRule.onNodeWithTag(TestTags.STATS_PRESET_CUSTOM).performScrollTo().performClick()
    }

    fun selectAllTimePreset() {
        scrollToTop()
        waitForText("All Time")
        composeRule.onNodeWithText("All Time").performScrollTo().performClick()
    }

    private fun scrollToTop() {
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
            .performTouchInput { swipeDown() }
    }

    fun assertCustomDatePickersVisible() {
        waitForText("From")
        waitForText("To")
        waitUntilAssertionPasses {
            composeRule.onNodeWithText("From").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("To").performScrollTo().assertIsDisplayed()
        }
    }

    fun assertCustomDatePickersHidden() {
        waitUntilAssertionPasses {
            composeRule.onNodeWithText("From").assertDoesNotExist()
            composeRule.onNodeWithText("To").assertDoesNotExist()
        }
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
