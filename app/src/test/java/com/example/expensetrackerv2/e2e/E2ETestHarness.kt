package com.example.expensetrackerv2.e2e

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.telemetry.di.TelemetryDI
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.util.concurrent.atomic.AtomicBoolean

/** Initializes global OpenTelemetry once per JVM process for Robolectric tests. */
object TestTelemetryInitializer {
    private val initialized = AtomicBoolean(false)

    fun ensureInitialized() {
        if (initialized.compareAndSet(false, true)) {
            TelemetryDI.init(log = {})
        }
    }
}

/** Resets and closes the in-memory Room database around each E2E test. */
class TestDatabaseRule : TestWatcher() {
    override fun starting(description: Description) {
        TestTelemetryInitializer.ensureInitialized()
        TestRepositoriesModule.reset(ApplicationProvider.getApplicationContext())
    }

    override fun finished(description: Description) {
        TestRepositoriesModule.close()
    }
}

fun ComposeTestRule.waitForTag(
    tag: String,
    timeoutMillis: Long = 5_000,
    useUnmergedTree: Boolean = false,
) {
    waitUntil(timeoutMillis) {
        onAllNodesWithTag(tag, useUnmergedTree = useUnmergedTree)
            .fetchSemanticsNodes()
            .isNotEmpty()
    }
}

fun ComposeTestRule.waitForTagToDisappear(
    tag: String,
    timeoutMillis: Long = 5_000,
    useUnmergedTree: Boolean = false,
) {
    waitUntil(timeoutMillis) {
        onAllNodesWithTag(tag, useUnmergedTree = useUnmergedTree)
            .fetchSemanticsNodes()
            .isEmpty()
    }
}

fun ComposeTestRule.waitForText(
    text: String,
    substring: Boolean = false,
    timeoutMillis: Long = 5_000,
) {
    waitUntil(timeoutMillis) {
        onAllNodesWithText(text, substring = substring)
            .fetchSemanticsNodes()
            .isNotEmpty()
    }
}

fun ComposeTestRule.addExpense(
    title: String,
    price: String,
    isIncome: Boolean = false,
    categoryName: String? = null,
    place: String? = null,
) {
    waitForTag(TestTags.MAIN_ADD_EXPENSE_FAB)
    val existingCount = onAllNodesWithTag(TestTags.expenseCard(title))
        .fetchSemanticsNodes()
        .size
    onNodeWithTag(TestTags.MAIN_ADD_EXPENSE_FAB).performClick()
    waitForTag(TestTags.FORM_PRICE_INPUT)

    if (isIncome) {
        onNodeWithTag(TestTags.FORM_TYPE_INCOME)
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        onNodeWithTag(TestTags.FORM_TYPE_INCOME).assertIsSelected()
    }

    onNodeWithTag(TestTags.FORM_PRICE_INPUT)
        .performScrollTo()
        .performTextReplacement(price)

    onNodeWithTag(TestTags.FORM_TITLE_INPUT)
        .performScrollTo()
        .performTextReplacement(title)

    if (categoryName != null) {
        val categoryChipTag = TestTags.formCategoryChip(categoryName)
        waitForTag(categoryChipTag)
        onNodeWithTag(categoryChipTag)
            .performScrollTo()
            .performClick()
    }

    if (place != null) {
        onNodeWithTag(TestTags.FORM_PLACE_INPUT)
            .performScrollTo()
            .performTextReplacement(place)
    }

    onNodeWithTag(TestTags.FORM_SUBMIT_BUTTON).performClick()
    waitForTag(TestTags.MAIN_ADD_EXPENSE_FAB)
    waitUntil(5_000) {
        onAllNodesWithTag(TestTags.expenseCard(title))
            .fetchSemanticsNodes()
            .size >= existingCount + 1
    }
}

fun ComposeTestRule.openDrawerAndClick(tag: String) {
    waitForTag(TestTags.MAIN_MENU_BUTTON)
    onNodeWithTag(TestTags.MAIN_MENU_BUTTON).performClick()
    waitUntil(5_000) {
        onAllNodesWithTag(tag)
            .fetchSemanticsNodes()
            .firstOrNull()
            ?.let { it.positionInRoot.x >= 0f } == true
    }
    waitForIdle()
    onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
}
