package com.example.expensetrackerv2.e2e

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.example.expensetrackerv2.MainActivity
import com.example.expensetrackerv2.e2e.robots.categorySettings
import com.example.expensetrackerv2.e2e.robots.expenseForm
import com.example.expensetrackerv2.e2e.robots.mainScreen
import com.example.expensetrackerv2.e2e.robots.settings
import com.example.expensetrackerv2.e2e.robots.statistics
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppColorPalette
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppThemeMode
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
        composeRule.mainScreen {
            openSettings()
        }
        composeRule.settings {
            waitUntilVisible()
            openCategories()
        }
        composeRule.categorySettings {
            waitUntilVisible()
            assertEmptyStateVisible()
            addCategory("Food")
            assertCategoryVisible("Food")
            navigateBack()
        }
        composeRule.settings {
            waitUntilVisible()
            navigateBack()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            addExpense(
                title = "Lunch",
                price = "25.00",
                categoryName = "Food",
            )
            assertExpenseHasCategory(title = "Lunch", categoryName = "Food")
            openStatistics()
        }
        composeRule.statistics {
            waitUntilVisible()
            assertOutgoContains("25.00")
            assertTotalContains("-25.00")
            assertCategoryBreakdown(categoryName = "Food", amountWithPercentage = "25.00 (100%)")
            assertCustomDatePickersHidden()
            selectCustomPreset()
            assertCustomDatePickersVisible()
            selectAllTimePreset()
            assertCustomDatePickersHidden()
            assertOutgoContains("25.00")
            assertTotalContains("-25.00")
        }
    }

    @Test
    fun selectingCategoryWithBlankTitle_usesCategoryNameAsExpenseTitle() {
        composeRule.mainScreen {
            openSettings()
        }
        composeRule.settings {
            waitUntilVisible()
            openCategories()
        }
        composeRule.categorySettings {
            waitUntilVisible()
            addCategory("Food")
            navigateBack()
        }
        composeRule.settings {
            waitUntilVisible()
            navigateBack()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            tapAddExpense()
        }
        composeRule.expenseForm {
            waitUntilVisible()
            enterPrice("25,50")
            selectCategory("Food")
            submit()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            assertExpenseVisible("Food")
            assertExpenseHasCategory(title = "Food", categoryName = "Food")
            assertWalletBalance("-25.50")
            openStatistics()
        }
        composeRule.statistics {
            waitUntilVisible()
            assertOutgoContains("25.50")
            assertCategoryBreakdown(categoryName = "Food", amountWithPercentage = "25.50 (100%)")
        }
    }

    @Test
    fun changingThemeModeAndPaletteInSettings_persistsAcrossNavigation() {
        composeRule.mainScreen {
            openSettings()
        }
        composeRule.settings {
            waitUntilVisible()
            assertThemeModeSelected(AppThemeMode.SYSTEM)
            assertPaletteSelected(AppColorPalette.WARM_PAPER)

            selectThemeMode(AppThemeMode.DARK)
            selectPalette(AppColorPalette.FINTECH_SLATE)

            assertThemeModeSelected(AppThemeMode.DARK)
            assertPaletteSelected(AppColorPalette.FINTECH_SLATE)
            navigateBack()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            openSettings()
        }
        composeRule.settings {
            waitUntilVisible()
            assertThemeModeSelected(AppThemeMode.DARK)
            assertPaletteSelected(AppColorPalette.FINTECH_SLATE)
        }
    }

    @Test
    fun editingCategory_updatesCategoryNameInDatabase() {
        composeRule.mainScreen {
            openSettings()
        }
        composeRule.settings {
            waitUntilVisible()
            openCategories()
        }
        composeRule.categorySettings {
            waitUntilVisible()
            assertEmptyStateVisible()
            submitBlankCategoryAndAssertError()
            addCategory("Food")
            renameCategory(oldName = "Food", newName = "Dining")
            assertCategoryVisible("Dining")
            assertCategoryNotPresent("Food")
            navigateBack()
        }
        composeRule.settings {
            waitUntilVisible()
            openCategories()
        }
        composeRule.categorySettings {
            waitUntilVisible()
            assertCategoryVisible("Dining")
            deleteCategory("Dining")
            assertEmptyStateVisible()
        }
    }
}
