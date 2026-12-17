package com.example.expensetrackerv2.screenshots

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.example.expensetrackerv2.MainActivity
import com.example.expensetrackerv2.e2e.TestDatabaseRule
import com.example.expensetrackerv2.e2e.TestRepositoriesModule
import com.example.expensetrackerv2.e2e.robots.categorySettings
import com.example.expensetrackerv2.e2e.robots.expenseForm
import com.example.expensetrackerv2.e2e.robots.mainScreen
import com.example.expensetrackerv2.e2e.robots.settings
import com.example.expensetrackerv2.e2e.robots.statistics
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppColorPalette
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppThemeMode
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.Price
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = HiltTestApplication::class, sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class AppScreenshotsTest {

    @get:Rule(order = 0)
    val databaseRule = TestDatabaseRule()

    @get:Rule(order = 1)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val verifier = ScreenshotVerifier()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun main_empty_light() {
        applyTheme(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER)
        composeRule.mainScreen {
            waitUntilVisible()
            assertEmptyStateVisible()
        }
        assertSnapshot("main_empty_light")
    }

    @Test
    fun main_populated_light() {
        seedSampleData()
        applyTheme(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER)
        composeRule.mainScreen {
            waitUntilVisible()
            assertExpenseCount("Morning Coffee", 2)
            assertExpenseVisible("Groceries")
        }
        assertSnapshot("main_populated_light")
    }

    @Test
    fun main_populated_dark() {
        seedSampleData()
        applyTheme(AppThemeMode.DARK, AppColorPalette.FINTECH_SLATE)
        composeRule.mainScreen {
            waitUntilVisible()
            assertExpenseCount("Morning Coffee", 2)
            assertExpenseVisible("Groceries")
        }
        assertSnapshot("main_populated_dark")
    }

    @Test
    fun main_search_active_light() {
        seedSampleData()
        applyTheme(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER)
        composeRule.mainScreen {
            waitUntilVisible()
            openSearch()
            search("coffee")
            assertExpenseCount("Morning Coffee", 2)
            assertExpenseNotPresent("Groceries")
        }
        assertSnapshot("main_search_active_light")
    }

    @Test
    fun expense_form_add_light() {
        seedSampleData()
        applyTheme(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER)
        composeRule.mainScreen {
            waitUntilVisible()
            tapAddExpense()
        }
        composeRule.expenseForm {
            waitUntilVisible()
        }
        assertSnapshot("expense_form_add_light")
    }

    @Test
    fun expense_form_add_dark() {
        seedSampleData()
        applyTheme(AppThemeMode.DARK, AppColorPalette.FINTECH_SLATE)
        composeRule.mainScreen {
            waitUntilVisible()
            tapAddExpense()
        }
        composeRule.expenseForm {
            waitUntilVisible()
        }
        assertSnapshot("expense_form_add_dark")
    }

    @Test
    fun expense_form_edit_light() {
        val food = seedCategories("Food", "Transport").first()
        runBlocking {
            TestRepositoriesModule.databaseHandle().expenseRepository.insert(
                Expense.new(
                    title = "Weekly Groceries",
                    price = Price.of("124.50"),
                    date = ExpenseDate.of(FIXED_DATE),
                    description = "Milk, bread, and fresh vegetables",
                    place = "Biedronka",
                    type = Expense.Type.Outgo,
                    category = food,
                ),
            )
        }
        applyTheme(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER)
        composeRule.mainScreen {
            waitUntilVisible()
            tapExpense("Weekly Groceries")
        }
        composeRule.expenseForm {
            waitUntilEditModeReady()
            assertDetailsExpanded()
        }
        assertSnapshot("expense_form_edit_light")
    }

    @Test
    fun statistics_all_time_light() {
        seedSampleData()
        applyTheme(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER)
        composeRule.mainScreen {
            waitUntilVisible()
            openStatistics()
        }
        composeRule.statistics {
            waitUntilVisible()
            selectAllTimePreset()
            assertCategoryBreakdown(categoryName = "Food", amountWithPercentage = "155.50 (86%)")
        }
        assertSnapshot("statistics_all_time_light")
    }

    @Test
    fun categories_empty_light() {
        applyTheme(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER)
        composeRule.mainScreen {
            waitUntilVisible()
            openSettings()
        }
        composeRule.settings {
            waitUntilVisible()
            openCategories()
        }
        composeRule.categorySettings {
            waitUntilVisible()
            assertEmptyStateVisible()
        }
        assertSnapshot("categories_empty_light")
    }

    @Test
    fun categories_populated_light() {
        seedCategories("Food", "Transport", "Subscriptions")
        applyTheme(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER)
        composeRule.mainScreen {
            waitUntilVisible()
            openSettings()
        }
        composeRule.settings {
            waitUntilVisible()
            openCategories()
        }
        composeRule.categorySettings {
            waitUntilVisible()
            assertCategoryVisible("Food")
            assertCategoryVisible("Subscriptions")
        }
        assertSnapshot("categories_populated_light")
    }

    @Test
    fun settings_light() {
        applyTheme(AppThemeMode.LIGHT, AppColorPalette.WARM_PAPER)
        composeRule.mainScreen {
            waitUntilVisible()
            openSettings()
        }
        composeRule.settings {
            waitUntilVisible()
        }
        assertSnapshot("settings_light")
    }

    @Test
    fun settings_dark() {
        applyTheme(AppThemeMode.DARK, AppColorPalette.FINTECH_SLATE)
        composeRule.mainScreen {
            waitUntilVisible()
            openSettings()
        }
        composeRule.settings {
            waitUntilVisible()
        }
        assertSnapshot("settings_dark")
    }

    private fun applyTheme(mode: AppThemeMode, palette: AppColorPalette) {
        composeRule.activity.themePreferencesRepository.apply {
            setThemeMode(mode)
            setColorPalette(palette)
        }
        composeRule.waitForIdle()
    }

    private fun assertSnapshot(name: String) {
        verifier.assertMatchesSnapshot(name = name, bitmap = composeRule.captureRootBitmap())
    }

    private fun seedCategories(vararg names: String): List<Category> = runBlocking {
        val categoryRepo = TestRepositoriesModule.databaseHandle().categoryRepository
        names.map { name ->
            Category.new(name = name).also { categoryRepo.insert(it) }
        }
    }

    private fun seedSampleData() = runBlocking {
        val handle = TestRepositoriesModule.databaseHandle()
        val food = Category.new("Food").also { handle.categoryRepository.insert(it) }
        val transport = Category.new("Transport").also { handle.categoryRepository.insert(it) }
        val salary = Category.new("Salary").also { handle.categoryRepository.insert(it) }

        val today = ExpenseDate.now()
        val yesterday = ExpenseDate.of(LocalDate.now().minusDays(1))

        listOf(
            Expense.new(
                title = "Morning Coffee",
                price = Price.of("15.50"),
                date = today,
                description = null,
                place = "Cafe Nero",
                type = Expense.Type.Outgo,
                category = food,
            ),
            Expense.new(
                title = "Morning Coffee",
                price = Price.of("15.50"),
                date = today,
                description = null,
                place = "Cafe Nero",
                type = Expense.Type.Outgo,
                category = food,
            ),
            Expense.new(
                title = "Monthly Salary",
                price = Price.of("3200.00"),
                date = today,
                description = null,
                place = null,
                type = Expense.Type.Income,
                category = salary,
            ),
            Expense.new(
                title = "Groceries",
                price = Price.of("124.50"),
                date = yesterday,
                description = null,
                place = "Biedronka",
                type = Expense.Type.Outgo,
                category = food,
            ),
            Expense.new(
                title = "City Train Ticket",
                price = Price.of("24.80"),
                date = yesterday,
                description = null,
                place = null,
                type = Expense.Type.Outgo,
                category = transport,
            ),
        ).forEach { handle.expenseRepository.insert(it) }
    }

    private companion object {
        val FIXED_DATE: LocalDate = LocalDate.of(2026, 3, 15)
    }
}
