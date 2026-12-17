package com.example.expensetrackerv2.e2e.robots

import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags

@DslMarker
annotation class RobotDsl

/** Base class for E2E Compose screen robots providing shared wait, assertion, and common UI helpers. */
@RobotDsl
abstract class ComposeRobot(protected val composeRule: ComposeTestRule) {

    companion object {
        const val DEFAULT_TIMEOUT_MS = 5_000L
    }

    /**
     * Waits until [condition] returns true, sleeping briefly between unsatisfied polls so real
     * background Room IO and coroutine threads make progress alongside virtual Compose frame time.
     */
    protected fun waitUntilRealTime(
        timeoutMillis: Long = DEFAULT_TIMEOUT_MS,
        condition: () -> Boolean,
    ) {
        composeRule.waitUntil(timeoutMillis) {
            condition().also { satisfied ->
                if (!satisfied) {
                    Thread.sleep(5)
                }
            }
        }
    }

    protected fun waitForTag(
        tag: String,
        timeoutMillis: Long = DEFAULT_TIMEOUT_MS,
        useUnmergedTree: Boolean = false,
    ) {
        waitUntilRealTime(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = useUnmergedTree)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    protected fun waitForTagToDisappear(
        tag: String,
        timeoutMillis: Long = DEFAULT_TIMEOUT_MS,
        useUnmergedTree: Boolean = false,
    ) {
        waitUntilRealTime(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = useUnmergedTree)
                .fetchSemanticsNodes()
                .isEmpty()
        }
    }

    protected fun waitForText(
        text: String,
        substring: Boolean = false,
        timeoutMillis: Long = DEFAULT_TIMEOUT_MS,
    ) {
        waitUntilRealTime(timeoutMillis) {
            composeRule.onAllNodesWithText(text, substring = substring)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    protected fun waitForTextToDisappear(
        text: String,
        substring: Boolean = false,
        timeoutMillis: Long = DEFAULT_TIMEOUT_MS,
    ) {
        waitUntilRealTime(timeoutMillis) {
            composeRule.onAllNodesWithText(text, substring = substring)
                .fetchSemanticsNodes()
                .isEmpty()
        }
    }

    protected fun waitForNodeCount(
        tag: String,
        timeoutMillis: Long = DEFAULT_TIMEOUT_MS,
        predicate: (Int) -> Boolean,
    ) {
        waitUntilRealTime(timeoutMillis) {
            predicate(
                composeRule.onAllNodesWithTag(tag)
                    .fetchSemanticsNodes()
                    .size,
            )
        }
    }

    /**
     * Retries [assertion] until [timeoutMillis] elapses, then runs it once outside `waitUntil`
     * so failures report descriptive JUnit/Compose diffs rather than a generic timeout message.
     */
    protected fun waitUntilAssertionPasses(
        timeoutMillis: Long = DEFAULT_TIMEOUT_MS,
        assertion: () -> Unit,
    ) {
        try {
            waitUntilRealTime(timeoutMillis) {
                runCatching(assertion).isSuccess
            }
        } catch (_: ComposeTimeoutException) {
            // Re-run outside waitUntil below to surface the underlying assertion diff.
        }
        assertion()
    }

    protected fun tapBack() {
        waitForTag(TestTags.TOP_BAR_BACK_BUTTON)
        composeRule.onNodeWithTag(TestTags.TOP_BAR_BACK_BUTTON).performClick()
    }

    protected fun confirmDialog() {
        waitForTag(TestTags.DIALOG_CONFIRM_BUTTON)
        composeRule.onNodeWithTag(TestTags.DIALOG_CONFIRM_BUTTON).performClick()
    }

    protected fun dismissDialog() {
        waitForTag(TestTags.DIALOG_DISMISS_BUTTON)
        composeRule.onNodeWithTag(TestTags.DIALOG_DISMISS_BUTTON).performClick()
    }
}
