package com.github.pploszczyca.expensetrackerv2.expense_statistics.view_model

import com.github.pploszczyca.expensetrackerv2.common_test.UnconfinedDispatcherProvider
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetAllExpenses
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

class ExpensesStatisticsViewModelTest : FunSpec({

    fun createSubject(
        navigationRouter: NavigationRouter = mockk(relaxed = true),
    ): Pair<ExpensesStatisticsViewModel, NavigationRouter> {
        val getAllExpenses = mockk<GetAllExpenses> {
            every { this@mockk.invoke() } returns flowOf(emptyList())
        }
        val viewModel = ExpensesStatisticsViewModel(
            getAllExpenses = getAllExpenses,
            navigationRouter = navigationRouter,
            dispatcherProvider = UnconfinedDispatcherProvider,
        )
        return viewModel to navigationRouter
    }

    test("defaults to THIS_MONTH preset starting on first day of month") {
        val (viewModel, _) = createSubject()
        val today = LocalDate.now()

        viewModel.selectedPreset.value shouldBe DateRangePreset.THIS_MONTH
        viewModel.fromLocalDate.value shouldBe today.withDayOfMonth(1)
        viewModel.toLocalDate.value shouldBe today
    }

    test("selecting LAST_7_DAYS sets 7-day inclusive date range") {
        val (viewModel, _) = createSubject()
        val today = LocalDate.now()

        viewModel.onPresetSelected(DateRangePreset.LAST_7_DAYS)

        viewModel.selectedPreset.value shouldBe DateRangePreset.LAST_7_DAYS
        viewModel.fromLocalDate.value shouldBe today.minusDays(6)
        viewModel.toLocalDate.value shouldBe today
    }

    test("selecting CUSTOM keeps existing dates active and updates preset") {
        val (viewModel, _) = createSubject()

        viewModel.onPresetSelected(DateRangePreset.CUSTOM)

        viewModel.selectedPreset.value shouldBe DateRangePreset.CUSTOM
    }

    test("changing from or to date manually switches preset to CUSTOM") {
        val (viewModel, _) = createSubject()
        val customFrom = LocalDate.of(2026, 1, 10)
        val customTo = LocalDate.of(2026, 2, 20)

        viewModel.onFromDateChange(customFrom)
        viewModel.selectedPreset.value shouldBe DateRangePreset.CUSTOM
        viewModel.fromLocalDate.value shouldBe customFrom

        viewModel.onPresetSelected(DateRangePreset.ALL_TIME)
        viewModel.onToDateChange(customTo)
        viewModel.selectedPreset.value shouldBe DateRangePreset.CUSTOM
        viewModel.toLocalDate.value shouldBe customTo
    }

    test("back button delegates to NavigationRouter.goBack") {
        val (viewModel, navigationRouter) = createSubject()

        viewModel.onBackButtonClicked()

        coVerify(exactly = 1) { navigationRouter.goBack() }
    }
})
