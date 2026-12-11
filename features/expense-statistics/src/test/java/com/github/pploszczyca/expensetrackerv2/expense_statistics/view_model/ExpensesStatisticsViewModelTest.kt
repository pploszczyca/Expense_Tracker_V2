package com.github.pploszczyca.expensetrackerv2.expense_statistics.view_model

import com.github.pploszczyca.expensetrackerv2.common_test.UnconfinedDispatcherProvider
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetAllExpenses
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

class ExpensesStatisticsViewModelTest : FunSpec({

    val fixedToday = LocalDate.of(2026, 3, 15)

    fun createSubject(
        navigationRouter: NavigationRouter = mockk(relaxed = true),
        expenses: List<Expense> = emptyList(),
        todayProvider: () -> LocalDate = { fixedToday },
    ): Pair<ExpensesStatisticsViewModel, NavigationRouter> {
        val getAllExpenses = mockk<GetAllExpenses> {
            every { this@mockk.invoke() } returns flowOf(expenses)
        }
        val viewModel = ExpensesStatisticsViewModel(
            getAllExpenses = getAllExpenses,
            navigationRouter = navigationRouter,
            dispatcherProvider = UnconfinedDispatcherProvider,
            todayProvider = todayProvider,
        )
        return viewModel to navigationRouter
    }

    test("defaults to THIS_MONTH preset starting on first day of month") {
        val (viewModel, _) = createSubject()

        viewModel.selectedPreset.value shouldBe DateRangePreset.THIS_MONTH
        viewModel.fromLocalDate.value shouldBe fixedToday.withDayOfMonth(1)
        viewModel.toLocalDate.value shouldBe fixedToday
        viewModel.fromDate.value shouldBe ExpenseDate.of(fixedToday.withDayOfMonth(1)).toString()
        viewModel.toDate.value shouldBe ExpenseDate.of(fixedToday).toString()
    }

    test("selecting LAST_7_DAYS sets 7-day inclusive date range") {
        val (viewModel, _) = createSubject()

        viewModel.onPresetSelected(DateRangePreset.LAST_7_DAYS)

        viewModel.selectedPreset.value shouldBe DateRangePreset.LAST_7_DAYS
        viewModel.fromLocalDate.value shouldBe fixedToday.minusDays(6)
        viewModel.toLocalDate.value shouldBe fixedToday
        viewModel.fromDate.value shouldBe ExpenseDate.of(fixedToday.minusDays(6)).toString()
        viewModel.toDate.value shouldBe ExpenseDate.of(fixedToday).toString()
    }

    test("selecting THIS_YEAR sets Jan 1 to today using todayProvider") {
        val customToday = LocalDate.of(2025, 11, 20)
        val (viewModel, _) = createSubject(todayProvider = { customToday })
        viewModel.onFromDateChange(LocalDate.of(2024, 5, 1))

        viewModel.onPresetSelected(DateRangePreset.THIS_YEAR)

        viewModel.selectedPreset.value shouldBe DateRangePreset.THIS_YEAR
        viewModel.fromLocalDate.value shouldBe LocalDate.of(2025, 1, 1)
        viewModel.toLocalDate.value shouldBe customToday
        viewModel.fromDate.value shouldBe ExpenseDate.of(LocalDate.of(2025, 1, 1)).toString()
        viewModel.toDate.value shouldBe ExpenseDate.of(customToday).toString()
    }

    test("selecting ALL_TIME keeps existing date bounds and updates preset") {
        val (viewModel, _) = createSubject()
        val expectedFrom = viewModel.fromLocalDate.value
        val expectedTo = viewModel.toLocalDate.value

        viewModel.onPresetSelected(DateRangePreset.ALL_TIME)

        viewModel.selectedPreset.value shouldBe DateRangePreset.ALL_TIME
        viewModel.fromLocalDate.value shouldBe expectedFrom
        viewModel.toLocalDate.value shouldBe expectedTo
        viewModel.fromDate.value shouldBe ExpenseDate.of(expectedFrom).toString()
        viewModel.toDate.value shouldBe ExpenseDate.of(expectedTo).toString()
    }

    test("selecting CUSTOM keeps existing dates active and updates preset") {
        val (viewModel, _) = createSubject()
        val expectedFrom = viewModel.fromLocalDate.value
        val expectedTo = viewModel.toLocalDate.value

        viewModel.onPresetSelected(DateRangePreset.CUSTOM)

        viewModel.selectedPreset.value shouldBe DateRangePreset.CUSTOM
        viewModel.fromLocalDate.value shouldBe expectedFrom
        viewModel.toLocalDate.value shouldBe expectedTo
    }

    test("changing from or to date manually switches preset to CUSTOM and formats dates") {
        val (viewModel, _) = createSubject()
        val customFrom = LocalDate.of(2026, 1, 10)
        val customTo = LocalDate.of(2026, 2, 20)

        viewModel.onFromDateChange(customFrom)
        viewModel.selectedPreset.value shouldBe DateRangePreset.CUSTOM
        viewModel.fromLocalDate.value shouldBe customFrom
        viewModel.fromDate.value shouldBe ExpenseDate.of(customFrom).toString()

        viewModel.onPresetSelected(DateRangePreset.ALL_TIME)
        viewModel.onToDateChange(customTo)
        viewModel.selectedPreset.value shouldBe DateRangePreset.CUSTOM
        viewModel.toLocalDate.value shouldBe customTo
        viewModel.toDate.value shouldBe ExpenseDate.of(customTo).toString()
    }

    test("onFromDateChange clamps toLocalDate and toDate when date is after current toLocalDate") {
        val (viewModel, _) = createSubject()
        val dateAfterTo = fixedToday.plusDays(5)

        viewModel.onFromDateChange(dateAfterTo)

        viewModel.selectedPreset.value shouldBe DateRangePreset.CUSTOM
        viewModel.fromLocalDate.value shouldBe dateAfterTo
        viewModel.toLocalDate.value shouldBe dateAfterTo
        viewModel.fromDate.value shouldBe ExpenseDate.of(dateAfterTo).toString()
        viewModel.toDate.value shouldBe ExpenseDate.of(dateAfterTo).toString()
    }

    test("onToDateChange clamps fromLocalDate and fromDate when date is before current fromLocalDate") {
        val (viewModel, _) = createSubject()
        val dateBeforeFrom = fixedToday.withDayOfMonth(1).minusDays(3)

        viewModel.onToDateChange(dateBeforeFrom)

        viewModel.selectedPreset.value shouldBe DateRangePreset.CUSTOM
        viewModel.fromLocalDate.value shouldBe dateBeforeFrom
        viewModel.toLocalDate.value shouldBe dateBeforeFrom
        viewModel.fromDate.value shouldBe ExpenseDate.of(dateBeforeFrom).toString()
        viewModel.toDate.value shouldBe ExpenseDate.of(dateBeforeFrom).toString()
    }

    test("expensesWithItsType emits flow values from GetAllExpenses") {
        val expectedExpenses = listOf(
            Expense.new(
                title = "Coffee",
                price = Price.of("12.50"),
                date = ExpenseDate.of(fixedToday),
                description = null,
                place = "Cafe",
                type = Expense.Type.Outgo,
                category = null,
            ),
        )
        val (viewModel, _) = createSubject(expenses = expectedExpenses)

        viewModel.expensesWithItsType.first() shouldBe expectedExpenses
    }

    test("back button delegates to NavigationRouter.goBack") {
        val (viewModel, navigationRouter) = createSubject()

        viewModel.onBackButtonClicked()

        coVerify(exactly = 1) { navigationRouter.goBack() }
    }
})
