package com.github.pploszczyca.expensetrackerv2.features.main

import com.github.pploszczyca.expensetrackerv2.common_test.UnconfinedDispatcherProvider
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseSummary
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.usecases.expense.expenseSummary.GetExpenseSummary
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate

class MainViewModelTest : FunSpec({

    fun createExpense(
        title: String,
        price: String,
        type: Expense.Type,
    ): Expense = Expense.new(
        title = title,
        price = Price.of(price),
        date = ExpenseDate.of(LocalDate.of(2026, 12, 11)),
        description = null,
        place = null,
        type = type,
        category = null,
    )

    fun createSummary(vararg expenses: Expense): ExpenseSummary = ExpenseSummary(
        yearlyExpenses = listOf(
            ExpenseSummary.YearlyExpense(
                year = 2026,
                monthlyExpenses = listOf(
                    ExpenseSummary.YearlyExpense.MonthlyExpense(
                        month = 12,
                        dailyExpenses = listOf(
                            ExpenseSummary.YearlyExpense.MonthlyExpense.DailyExpense(
                                day = 11,
                                expenses = expenses.toList(),
                            )
                        ),
                    )
                ),
            )
        )
    )

    fun createSubject(
        summaryFlow: MutableStateFlow<ExpenseSummary> = MutableStateFlow(ExpenseSummary(emptyList())),
        navigationRouter: NavigationRouter = mockk(relaxed = true),
    ): Triple<MainViewModel, MutableStateFlow<ExpenseSummary>, NavigationRouter> {
        val getExpenseSummary: GetExpenseSummary = mockk {
            every { this@mockk.invoke() } returns summaryFlow
        }
        val viewModel = MainViewModel(
            getExpenseSummary = getExpenseSummary,
            navigationRouter = navigationRouter,
            dispatcherProvider = UnconfinedDispatcherProvider,
        )
        return Triple(viewModel, summaryFlow, navigationRouter)
    }

    test("updates moneyInWalletAmount, totalIncome, and totalOutgo from getExpenseSummary emissions") {
        val initialSummary = createSummary(
            createExpense(title = "Salary", price = "100.00", type = Expense.Type.Income),
            createExpense(title = "Coffee", price = "12.50", type = Expense.Type.Outgo),
        )
        val (viewModel, summaryFlow, _) = createSubject(MutableStateFlow(initialSummary))

        viewModel.viewState.value.expenseSummary shouldBe initialSummary
        viewModel.viewState.value.totalIncome shouldBe Price.of("100.00")
        viewModel.viewState.value.totalOutgo shouldBe Price.of("12.50")
        viewModel.viewState.value.moneyInWalletAmount shouldBe Price.of("87.50")

        val updatedSummary = createSummary(
            createExpense(title = "Salary", price = "100.00", type = Expense.Type.Income),
            createExpense(title = "Rent", price = "150.00", type = Expense.Type.Outgo),
        )
        summaryFlow.value = updatedSummary

        viewModel.viewState.value.expenseSummary shouldBe updatedSummary
        viewModel.viewState.value.totalIncome shouldBe Price.of("100.00")
        viewModel.viewState.value.totalOutgo shouldBe Price.of("150.00")
        viewModel.viewState.value.moneyInWalletAmount shouldBe Price.of("-50.00")
    }

    test("toggles topBarVisible and mainExpenseInformationVisible and clears searchedTitle on search bar events") {
        val (viewModel, _, _) = createSubject()

        viewModel.viewState.value.topBarVisible shouldBe false
        viewModel.viewState.value.mainExpenseInformationVisible shouldBe true

        viewModel.onEvent(MainEvent.OnSearchButtonClicked)

        viewModel.viewState.value.topBarVisible shouldBe true
        viewModel.viewState.value.mainExpenseInformationVisible shouldBe false

        viewModel.onEvent(MainEvent.SearchedTitleChange("coffee"))
        viewModel.viewState.value.searchedTitle shouldBe "coffee"

        viewModel.onEvent(MainEvent.OnTopBarTrailingIconClick)

        viewModel.viewState.value.topBarVisible shouldBe false
        viewModel.viewState.value.mainExpenseInformationVisible shouldBe true
        viewModel.viewState.value.searchedTitle shouldBe ""
    }

    test("updates searchedTitle when SearchedTitleChange is dispatched") {
        val (viewModel, _, _) = createSubject()

        viewModel.onEvent(MainEvent.SearchedTitleChange("groceries"))
        viewModel.viewState.value.searchedTitle shouldBe "groceries"

        viewModel.onEvent(MainEvent.SearchedTitleChange(""))
        viewModel.viewState.value.searchedTitle shouldBe ""
    }

    test("navigates to expense form on OnAddNewExpenseButtonClicked") {
        val (viewModel, _, navigationRouter) = createSubject()

        viewModel.onEvent(MainEvent.OnAddNewExpenseButtonClicked)

        coVerify(exactly = 1) { navigationRouter.goToExpenseForm() }
    }

    test("navigates to expense statistics on OnStatisticsItemClicked") {
        val (viewModel, _, navigationRouter) = createSubject()

        viewModel.onEvent(MainEvent.OnStatisticsItemClicked)

        coVerify(exactly = 1) { navigationRouter.goToExpenseStatistics() }
    }

    test("navigates to settings on OnSettingsItemClicked") {
        val (viewModel, _, navigationRouter) = createSubject()

        viewModel.onEvent(MainEvent.OnSettingsItemClicked)

        coVerify(exactly = 1) { navigationRouter.goToSettings() }
    }
})
