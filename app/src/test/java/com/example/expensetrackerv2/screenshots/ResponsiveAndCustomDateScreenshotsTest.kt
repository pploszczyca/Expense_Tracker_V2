package com.example.expensetrackerv2.screenshots

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import com.example.expensetrackerv2.e2e.robots.expenseForm
import com.example.expensetrackerv2.e2e.robots.statistics
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.common_kotlin.currencyFormatter.CurrencyFormatter
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppColorPalette
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppThemeMode
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerV2Theme
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ThemeConfig
import com.github.pploszczyca.expensetrackerv2.database.di.DatabaseDI
import com.github.pploszczyca.expensetrackerv2.database.di.DatabaseHandle
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDraft
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.expense_form.ui.ExpenseFormEntry
import com.github.pploszczyca.expensetrackerv2.expense_form.view_model.ExpenseFormViewModelImpl
import com.github.pploszczyca.expensetrackerv2.expense_statistics.ui.ExpensesStatistics
import com.github.pploszczyca.expensetrackerv2.expense_statistics.view_model.ExpensesStatisticsViewModel
import com.github.pploszczyca.expensetrackerv2.navigation.contract.InMemoryExpenseDraftStore
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.usecases.category.GetCategories
import com.github.pploszczyca.expensetrackerv2.usecases.expense.DeleteExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetAllExpenses
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetAutoFillSuggestion
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpensesPlaces
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpensesTitles
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetQuickExpensePresets
import com.github.pploszczyca.expensetrackerv2.usecases.expense.InsertExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.UpdateExpense
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class ResponsiveAndCustomDateScreenshotsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val verifier = ScreenshotVerifier()

    private val noOpRouter = object : NavigationRouter {
        override suspend fun goBack() = Unit
        override suspend fun goToMain() = Unit
        override suspend fun goToExpenseForm(expenseId: Id) = Unit
        override suspend fun goToExpenseForm() = Unit
        override suspend fun goToExpenseForm(draft: ExpenseDraft) = Unit
        override suspend fun goToExpenseStatistics() = Unit
        override suspend fun goToCategorySettings() = Unit
        override suspend fun goToSettings() = Unit
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun statistics_custom_dark() {
        val context: Context = ApplicationProvider.getApplicationContext()
        DatabaseDI.createInMemory(context).use { handle ->
            runBlocking {
                val food = Category.new("Food").also { handle.categoryRepository.insert(it) }
                val transport = Category.new("Transport").also { handle.categoryRepository.insert(it) }
                val march10 = ExpenseDate.of(LocalDate.of(2026, 3, 10))
                val march12 = ExpenseDate.of(LocalDate.of(2026, 3, 12))
                handle.expenseRepository.insert(
                    Expense.new(
                        title = "Lunch",
                        price = Price.of("80.00"),
                        date = march10,
                        description = null,
                        place = null,
                        type = Expense.Type.Outgo,
                        category = food,
                    ),
                )
                handle.expenseRepository.insert(
                    Expense.new(
                        title = "Train",
                        price = Price.of("20.00"),
                        date = march12,
                        description = null,
                        place = null,
                        type = Expense.Type.Outgo,
                        category = transport,
                    ),
                )
            }

            val viewModel = ExpensesStatisticsViewModel(
                getAllExpenses = GetAllExpenses(handle.expenseRepository),
                navigationRouter = noOpRouter,
                dispatcherProvider = DispatcherProvider(),
                todayProvider = { LocalDate.of(2026, 3, 15) },
            )

            composeRule.setContent {
                ExpenseTrackerV2Theme(
                    themeConfig = ThemeConfig(AppThemeMode.DARK, AppColorPalette.FINTECH_SLATE),
                    darkTheme = true,
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        ExpensesStatistics(viewModel = viewModel)
                    }
                }
            }

            composeRule.statistics {
                waitUntilVisible()
                selectCustomPreset()
                assertCustomDatePickersVisible()
                assertOutgoContains("100.00")
            }

            verifier.assertMatchesSnapshot(
                name = "statistics_custom_dark",
                bitmap = composeRule.captureRootBitmap(),
            )
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp-xxhdpi")
    fun expense_form_add_compact_large_font_light() {
        val context: Context = ApplicationProvider.getApplicationContext()
        DatabaseDI.createInMemory(context).use { handle ->
            runBlocking {
                val food = Category.new("Food").also { handle.categoryRepository.insert(it) }
                Category.new("Transport").also { handle.categoryRepository.insert(it) }
                Category.new("Entertainment").also { handle.categoryRepository.insert(it) }
                handle.expenseRepository.insert(
                    Expense.new(
                        title = "Coffee",
                        price = Price.of("15.50"),
                        date = ExpenseDate.of(LocalDate.of(2026, 3, 14)),
                        description = null,
                        place = "Cafe",
                        type = Expense.Type.Outgo,
                        category = food,
                    ),
                )
                handle.expenseRepository.insert(
                    Expense.new(
                        title = "Bus",
                        price = Price.of("5.00"),
                        date = ExpenseDate.of(LocalDate.of(2026, 3, 15)),
                        description = null,
                        place = null,
                        type = Expense.Type.Outgo,
                        category = null,
                    ),
                )
            }

            val viewModel = createExpenseFormViewModel(handle)

            composeRule.setContent {
                val baseDensity = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density = baseDensity.density, fontScale = 1.3f),
                ) {
                    ExpenseTrackerV2Theme(
                        themeConfig = ThemeConfig(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER),
                        darkTheme = false,
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background,
                        ) {
                            ExpenseFormEntry(viewModel = viewModel)
                        }
                    }
                }
            }

            composeRule.expenseForm {
                waitUntilVisible()
            }

            verifier.assertMatchesSnapshot(
                name = "expense_form_add_compact_large_font_light",
                bitmap = composeRule.captureRootBitmap(),
            )
        }
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun expense_form_details_validation_light() {
        val context: Context = ApplicationProvider.getApplicationContext()
        DatabaseDI.createInMemory(context).use { handle ->
            runBlocking {
                Category.new("Food").also { handle.categoryRepository.insert(it) }
                Category.new("Transport").also { handle.categoryRepository.insert(it) }
            }

            val draftStore = InMemoryExpenseDraftStore().apply {
                set(
                    ExpenseDraft(
                        date = ExpenseDate.of(LocalDate.of(2026, 3, 15)),
                        place = "Biedronka",
                    ),
                )
            }

            val viewModel = createExpenseFormViewModel(handle, draftStore)

            composeRule.setContent {
                ExpenseTrackerV2Theme(
                    themeConfig = ThemeConfig(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER),
                    darkTheme = false,
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        ExpenseFormEntry(viewModel = viewModel)
                    }
                }
            }

            composeRule.expenseForm {
                waitUntilVisible()
                assertDetailsExpanded()
                submit()
                assertTitleRequiredError()
                assertPriceGreaterThanZeroError()
            }

            verifier.assertMatchesSnapshot(
                name = "expense_form_details_validation_light",
                bitmap = composeRule.captureRootBitmap(),
            )
        }
    }

    private fun createExpenseFormViewModel(
        handle: DatabaseHandle,
        draftStore: InMemoryExpenseDraftStore = InMemoryExpenseDraftStore(),
    ): ExpenseFormViewModelImpl = ExpenseFormViewModelImpl(
        savedStateHandle = SavedStateHandle(),
        getExpensesTitles = GetExpensesTitles(handle.expenseRepository),
        getExpensesPlaces = GetExpensesPlaces(handle.expenseRepository),
        getCategories = GetCategories(handle.categoryRepository),
        getExpense = GetExpense(handle.expenseRepository),
        insertExpense = InsertExpense(handle.expenseRepository),
        updateExpense = UpdateExpense(handle.expenseRepository),
        dispatcherProvider = DispatcherProvider(),
        navigationRouter = noOpRouter,
        currencyFormatter = CurrencyFormatter(),
        deleteExpense = DeleteExpense(handle.expenseRepository),
        getAutoFillSuggestion = GetAutoFillSuggestion(handle.expenseRepository),
        getQuickExpensePresets = GetQuickExpensePresets(handle.expenseRepository),
        expenseDraftStore = draftStore,
    )
}
