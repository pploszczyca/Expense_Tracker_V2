package com.example.expensetrackerv2.e2e

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.example.expensetrackerv2.MainActivity
import com.example.expensetrackerv2.e2e.robots.categorySettings
import com.example.expensetrackerv2.e2e.robots.expenseForm
import com.example.expensetrackerv2.e2e.robots.mainScreen
import com.example.expensetrackerv2.e2e.robots.settings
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
class ExpenseLifecycleE2ETest {

    @get:Rule(order = 0)
    val databaseRule = TestDatabaseRule()

    @get:Rule(order = 1)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun addingOutgoAndIncome_updatesExpenseListAndWalletBalance() {
        composeRule.mainScreen {
            assertEmptyStateVisible()
            assertWalletBalance("0.00")

            addExpense(title = "Coffee", price = "15.50")
            assertWalletBalance("-15.50")

            addExpense(title = "Salary", price = "100.00", isIncome = true)
            assertWalletBalance("84.50")
        }
    }

    @Test
    fun invalidSubmission_showsValidationErrorsAndBlocksSave_thenValidDataSucceeds() {
        composeRule.mainScreen {
            tapAddExpense()
        }
        composeRule.expenseForm {
            waitUntilVisible()
            submit()

            assertTitleRequiredError()
            assertPriceGreaterThanZeroError()
            assertStillOnForm()

            dismissValidationSnackbar()

            enterTitle("Tea")
            enterPrice("8.00")
            submit()
        }
        composeRule.mainScreen {
            assertExpenseVisible("Tea")
        }
    }

    @Test
    fun editingAndDeletingExpense_updatesListAndWalletBalance() {
        composeRule.mainScreen {
            addExpense(title = "Lunch", price = "20.00")
            tapExpense("Lunch")
        }
        composeRule.expenseForm {
            waitUntilEditModeReady()
            enterTitle("Dinner")
            enterPrice("35.00")
            submit()
        }
        composeRule.mainScreen {
            assertExpenseVisible("Dinner")
            assertExpenseNotPresent("Lunch")
            assertWalletBalance("-35.00")

            tapExpense("Dinner")
        }
        composeRule.expenseForm {
            waitUntilEditModeReady()
            deleteAndConfirm()
        }
        composeRule.mainScreen {
            assertEmptyStateVisible()
            assertWalletBalance("0.00")
        }
    }

    @Test
    fun searchFiltersExpenses_andClosingSearchRestoresFullList() {
        composeRule.mainScreen {
            addExpense(title = "Morning Coffee", price = "12.00")
            addExpense(title = "Groceries", price = "50.00")

            openSearch()
            search("coffee")

            assertExpenseNotPresent("Groceries")
            assertExpenseVisible("Morning Coffee")

            closeSearch()
            assertExpenseVisible("Groceries")
            assertExpenseVisible("Morning Coffee")
        }
    }

    @Test
    fun autocompleteSuggestsPreviousTitlesFromRealDatabase_orderedAndSelectable() {
        composeRule.mainScreen {
            addExpense(title = "Coffee", price = "10.00")
            addExpense(title = "Coffee", price = "12.00")
            addExpense(title = "Cocoa", price = "8.00")
            tapAddExpense()
        }
        composeRule.expenseForm {
            waitUntilVisible()
            focusAndTypeTitle("co")

            assertSuggestionAppearsAbove(first = "Coffee", second = "Cocoa")
            selectTitleSuggestion("Coffee")

            enterPrice("14.00")
            submit()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            assertWalletBalance("-44.00")
            assertExpenseCount(title = "Coffee", expectedCount = 3)
        }
    }

    @Test
    fun quickAddWithCommaDecimalAndKeyboardActions_savesExpenseWithoutTappingSubmit() {
        composeRule.mainScreen {
            tapAddExpense()
        }
        composeRule.expenseForm {
            waitUntilVisible()
            assertTypeIsOutgo()
            assertPriceFocused()
            assertDetailsCollapsed()
            enterPrice("15,50")
            pressNextOnPrice()
            assertTitleFocused()
            enterTitle("Espresso")
            pressDoneOnTitle()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            assertExpenseVisible("Espresso")
            assertWalletBalance("-15.50")
        }
    }

    @Test
    fun togglingTransactionTypeAndExpandingDetails_persistsIncomeAndPlace() {
        composeRule.mainScreen {
            tapAddExpense()
        }
        composeRule.expenseForm {
            waitUntilVisible()
            assertDetailsCollapsed()
            toggleType()
            assertTypeIsIncome()
            enterPrice("200,00")
            enterTitle("Bonus")
            expandDetails()
            assertDetailsExpanded()
            enterPlace("Office")
            submit()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            assertExpenseVisible("Bonus")
            assertWalletBalance("200.00")
            tapExpense("Bonus")
        }
        composeRule.expenseForm {
            waitUntilEditModeReady()
            assertTypeIsIncome()
            assertDetailsExpanded()
            enterPlace("")
            assertDetailsExpanded()
        }
    }

    @Test
    fun smartAutoFill_prefillsCategoryAndPlaceFromHistory_andRespectsManualOverride() {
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
            assertCategoryVisible("Food")
            addCategory("Transport")
            assertCategoryVisible("Transport")
            navigateBack()
        }
        composeRule.settings {
            waitUntilVisible()
            navigateBack()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            addExpense(
                title = "Morning Coffee",
                price = "12.00",
                categoryName = "Food",
                place = "Cafe",
            )
            tapAddExpense()
        }
        composeRule.expenseForm {
            waitUntilVisible()
            enterTitle("Morning Coffee")
            assertCategorySelected("Food")
            assertDetailsExpanded()
            assertPlaceText("Cafe")
            selectCategory("Transport")
            assertCategorySelected("Transport")
            enterTitle("Morning")
            enterTitle("Morning Coffee")
            enterPrice("14.00")
            submit()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            assertWalletBalance("-26.00")
            assertExpenseCount(title = "Morning Coffee", expectedCount = 2)
            assertAnyExpenseHasCategory(title = "Morning Coffee", categoryName = "Food")
            assertAnyExpenseHasCategory(title = "Morning Coffee", categoryName = "Transport")
        }
    }

    @Test
    fun quickPreset_populatesFieldsInOneTap_andSavesNewExpense() {
        composeRule.mainScreen {
            addExpense(title = "Espresso", price = "15.00")
            addExpense(title = "Espresso", price = "15.00")
            addExpense(title = "Bus", price = "5.00")
            tapAddExpense()
        }
        composeRule.expenseForm {
            waitUntilVisible()
            selectPreset("Espresso")
            assertTitleText("Espresso")
            assertPriceText("15.00")
            submit()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            assertExpenseCount(title = "Espresso", expectedCount = 3)
            assertWalletBalance("-50.00")
        }
    }

    @Test
    // Tall viewport so both Today and Yesterday sections stay visible without scrolling the list.
    @Config(qualifiers = "w411dp-h915dp")
    fun saveAndAddAnother_savesExpenseResetsFormToTodayAndAllowsSequentialEntry() {
        composeRule.mainScreen {
            tapAddExpense()
        }
        composeRule.expenseForm {
            waitUntilVisible()
            enterPrice("18.00")
            enterTitle("Sandwich")
            selectYesterday()
            saveAndAddAnother()
            assertAddedConfirmationDisplayed()
            assertStillOnForm()
            assertPriceText("")
            assertTitleText("")
            assertDateTodaySelected()
            assertPriceFocused()
            enterPrice("4.00")
            enterTitle("Water")
            submit()
        }
        composeRule.mainScreen {
            waitUntilVisible()
            assertExpenseVisible("Sandwich")
            assertExpenseVisible("Water")
            assertWalletBalance("-22.00")
        }
    }
}
