package com.github.pploszczyca.expensetrackerv2.features.main.features.list

import app.cash.turbine.test
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.common_test.UnconfinedDispatcherProvider
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseSummary
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.features.main.MainViewModel
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.time.LocalDate

class ExpenseListViewModelTest : BehaviorSpec({

    fun createExpense(
        title: String,
        price: String,
        type: Expense.Type = Expense.Type.Outgo,
    ): Expense = Expense(
        id = Id.new(),
        title = title,
        price = Price.of(price),
        date = ExpenseDate.of(LocalDate.of(2025, 1, 15)),
        description = null,
        place = null,
        type = type,
        category = null,
    )

    fun createSummary(vararg expenses: Expense): ExpenseSummary =
        ExpenseSummary(
            yearlyExpenses = listOf(
                ExpenseSummary.YearlyExpense(
                    year = 2025,
                    monthlyExpenses = listOf(
                        ExpenseSummary.YearlyExpense.MonthlyExpense(
                            month = 1,
                            dailyExpenses = listOf(
                                ExpenseSummary.YearlyExpense.MonthlyExpense.DailyExpense(
                                    day = 15,
                                    expenses = expenses.toList(),
                                )
                            )
                        )
                    )
                )
            )
        )

    Given("an ExpenseListViewModel") {
        val navigationRouter: NavigationRouter = mockk(relaxed = true)
        val viewStateMapper: ExpenseListViewStateMapper = mockk()

        fun createViewModel(): ExpenseListViewModel = ExpenseListViewModel(
            navigationRouter = navigationRouter,
            viewStateMapper = viewStateMapper,
            dispatcherProvider = UnconfinedDispatcherProvider,
        )

        When("OnInit is dispatched multiple times with the same StateFlow") {
            Then("viewStateMapper.toDailyExpenses is called only once per expenseSummary emission") {
                val viewModel = createViewModel()
                val summary = createSummary(createExpense(title = "Coffee", price = "12.50"))
                val mappedDailyExpenses = listOf(
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = "15 January",
                        expenses = listOf(createExpense(title = "Coffee", price = "12.50")),
                        totalIncome = Price.ZERO,
                        totalOutgo = Price.of("12.50"),
                    )
                )
                every { viewStateMapper.toDailyExpenses(summary) } returns mappedDailyExpenses

                val mainViewStateFlow = MutableStateFlow(MainViewModel.ViewState(expenseSummary = summary))

                viewModel.onEvent(ExpensesListEvent.OnInit(mainViewStateFlow))
                viewModel.onEvent(ExpensesListEvent.OnInit(mainViewStateFlow))
                viewModel.onEvent(ExpensesListEvent.OnInit(mainViewStateFlow))

                verify(exactly = 1) { viewStateMapper.toDailyExpenses(summary) }
            }
        }

        When("OnInit is dispatched concurrently on Dispatchers.Default with the same StateFlow") {
            Then("viewStateMapper.toDailyExpenses is still called only once per expenseSummary emission") {
                val defaultDispatcherProvider = object : DispatcherProvider {
                    override val main: CoroutineDispatcher get() = Dispatchers.Default
                    override val io: CoroutineDispatcher get() = Dispatchers.Default
                    override val default: CoroutineDispatcher get() = Dispatchers.Default
                    override val unconfined: CoroutineDispatcher get() = Dispatchers.Unconfined
                }

                withContext(Dispatchers.Default) {
                    repeat(50) {
                        val iterationMapper: ExpenseListViewStateMapper = mockk()
                        val viewModel = ExpenseListViewModel(
                            navigationRouter = navigationRouter,
                            viewStateMapper = iterationMapper,
                            dispatcherProvider = defaultDispatcherProvider,
                        )
                        val initialSummary = createSummary(createExpense(title = "Coffee", price = "12.50"))
                        val updatedSummary = createSummary(createExpense(title = "Tea", price = "8.00"))
                        val initialDailyExpenses = listOf(
                            ExpenseListViewModel.ViewState.DailyExpense(
                                date = "15 January",
                                expenses = listOf(createExpense(title = "Coffee", price = "12.50")),
                                totalIncome = Price.ZERO,
                                totalOutgo = Price.of("12.50"),
                            )
                        )
                        val updatedDailyExpenses = listOf(
                            ExpenseListViewModel.ViewState.DailyExpense(
                                date = "15 January",
                                expenses = listOf(createExpense(title = "Tea", price = "8.00")),
                                totalIncome = Price.ZERO,
                                totalOutgo = Price.of("8.00"),
                            )
                        )
                        every { iterationMapper.toDailyExpenses(initialSummary) } returns initialDailyExpenses
                        every { iterationMapper.toDailyExpenses(updatedSummary) } returns updatedDailyExpenses

                        val mainViewStateFlow = MutableStateFlow(MainViewModel.ViewState(expenseSummary = initialSummary))
                        val startGate = CompletableDeferred<Unit>()

                        coroutineScope {
                            repeat(8) {
                                launch(Dispatchers.Default) {
                                    startGate.await()
                                    viewModel.onEvent(ExpensesListEvent.OnInit(mainViewStateFlow))
                                }
                            }
                            startGate.complete(Unit)
                        }

                        withTimeout(5_000) {
                            viewModel.viewState.first { it.filteredDailyExpenses == initialDailyExpenses }
                        }
                        delay(10)

                        mainViewStateFlow.value = MainViewModel.ViewState(expenseSummary = updatedSummary)
                        withTimeout(5_000) {
                            viewModel.viewState.first { it.filteredDailyExpenses == updatedDailyExpenses }
                        }
                        delay(10)

                        verify(exactly = 1) { iterationMapper.toDailyExpenses(initialSummary) }
                        verify(exactly = 1) { iterationMapper.toDailyExpenses(updatedSummary) }
                    }
                }
            }
        }

        When("OnInit is dispatched with a new StateFlow instance") {
            Then("the previous StateFlow collection is cancelled") {
                val viewModel = createViewModel()
                val firstSummary = createSummary(createExpense(title = "Coffee", price = "12.50"))
                val updatedFirstSummary = createSummary(createExpense(title = "Tea", price = "8.00"))
                val secondSummary = createSummary(createExpense(title = "Lunch", price = "30.00"))

                val firstDailyExpenses = listOf(
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = "15 January",
                        expenses = listOf(createExpense(title = "Coffee", price = "12.50")),
                        totalIncome = Price.ZERO,
                        totalOutgo = Price.of("12.50"),
                    )
                )
                val secondDailyExpenses = listOf(
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = "15 January",
                        expenses = listOf(createExpense(title = "Lunch", price = "30.00")),
                        totalIncome = Price.ZERO,
                        totalOutgo = Price.of("30.00"),
                    )
                )
                every { viewStateMapper.toDailyExpenses(firstSummary) } returns firstDailyExpenses
                every { viewStateMapper.toDailyExpenses(secondSummary) } returns secondDailyExpenses

                val firstFlow = MutableStateFlow(MainViewModel.ViewState(expenseSummary = firstSummary))
                val secondFlow = MutableStateFlow(MainViewModel.ViewState(expenseSummary = secondSummary))

                viewModel.onEvent(ExpensesListEvent.OnInit(firstFlow))
                viewModel.onEvent(ExpensesListEvent.OnInit(secondFlow))

                firstFlow.value = MainViewModel.ViewState(expenseSummary = updatedFirstSummary)

                verify(exactly = 0) { viewStateMapper.toDailyExpenses(updatedFirstSummary) }
                viewModel.viewState.value.filteredDailyExpenses shouldBeSameInstanceAs secondDailyExpenses
            }
        }

        When("searchedTitle is blank") {
            Then("filteredDailyExpenses preserves the original dailyExpenses instance without recomputing") {
                val viewModel = createViewModel()
                val coffee = createExpense(title = "Coffee", price = "10.00", type = Expense.Type.Outgo)
                val salary = createExpense(title = "Salary", price = "100.00", type = Expense.Type.Income)
                val summary = createSummary(coffee, salary)
                val mappedDailyExpenses = listOf(
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = "15 January",
                        expenses = listOf(coffee, salary),
                        totalIncome = Price.of("100.00"),
                        totalOutgo = Price.of("10.00"),
                    )
                )
                every { viewStateMapper.toDailyExpenses(summary) } returns mappedDailyExpenses

                val mainViewStateFlow = MutableStateFlow(
                    MainViewModel.ViewState(
                        searchedTitle = "   ",
                        expenseSummary = summary,
                    )
                )

                viewModel.onEvent(ExpensesListEvent.OnInit(mainViewStateFlow))

                viewModel.viewState.value.filteredDailyExpenses shouldBeSameInstanceAs mappedDailyExpenses
                viewModel.viewState.value.filteredDailyExpenses shouldBe mappedDailyExpenses
                viewModel.viewState.value.filteredDailyExpenses.first().hasIncome shouldBe true
                viewModel.viewState.value.filteredDailyExpenses.first().hasOutgo shouldBe true
                viewModel.viewState.value.filteredDailyExpenses.first().totalIncome shouldBe Price.of("100.00")
                viewModel.viewState.value.filteredDailyExpenses.first().totalOutgo shouldBe Price.of("10.00")
            }
        }

        When("searchedTitle is non-blank and then cleared") {
            Then("it filters case-insensitively, updates per-day totals, drops empty days, and restores full list when cleared") {
                val viewModel = createViewModel()
                val coffee = createExpense(title = "Morning Coffee", price = "15.00", type = Expense.Type.Outgo)
                val bonus = createExpense(title = "Coffee Refund", price = "5.00", type = Expense.Type.Income)
                val groceries = createExpense(title = "Groceries", price = "40.00", type = Expense.Type.Outgo)
                val rent = createExpense(title = "Rent", price = "500.00", type = Expense.Type.Outgo)
                val summary = createSummary(coffee, bonus, groceries)
                val mappedDailyExpenses = listOf(
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = "15 January",
                        expenses = listOf(coffee, bonus, groceries),
                        totalIncome = Price.of("5.00"),
                        totalOutgo = Price.of("55.00"),
                    ),
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = "14 January",
                        expenses = listOf(rent),
                        totalIncome = Price.ZERO,
                        totalOutgo = Price.of("500.00"),
                    ),
                )
                every { viewStateMapper.toDailyExpenses(summary) } returns mappedDailyExpenses

                val mainViewStateFlow = MutableStateFlow(
                    MainViewModel.ViewState(
                        searchedTitle = "",
                        expenseSummary = summary,
                    )
                )

                viewModel.viewState.test {
                    awaitItem().filteredDailyExpenses.shouldBeEmpty()

                    viewModel.onEvent(ExpensesListEvent.OnInit(mainViewStateFlow))
                    awaitItem().filteredDailyExpenses shouldBeSameInstanceAs mappedDailyExpenses

                    mainViewStateFlow.value = mainViewStateFlow.value.copy(searchedTitle = "coffee")
                    val filtered = awaitItem().filteredDailyExpenses
                    filtered shouldHaveSize 1
                    filtered.first().date shouldBe "15 January"
                    filtered.first().expenses shouldBe listOf(coffee, bonus)
                    filtered.first().totalIncome shouldBe Price.of("5.00")
                    filtered.first().totalOutgo shouldBe Price.of("15.00")
                    filtered.first().hasIncome shouldBe true
                    filtered.first().hasOutgo shouldBe true

                    mainViewStateFlow.value = mainViewStateFlow.value.copy(searchedTitle = "nonexistent")
                    awaitItem().filteredDailyExpenses.shouldBeEmpty()

                    mainViewStateFlow.value = mainViewStateFlow.value.copy(searchedTitle = "")
                    awaitItem().filteredDailyExpenses shouldBeSameInstanceAs mappedDailyExpenses
                }
            }
        }

        When("a new expenseSummary is emitted while searchedTitle is non-blank") {
            Then("filteredDailyExpenses reflects the updated expenses filtered by searchedTitle") {
                val viewModel = createViewModel()
                val coffee = createExpense(title = "Coffee", price = "10.00", type = Expense.Type.Outgo)
                val tea = createExpense(title = "Tea", price = "8.00", type = Expense.Type.Outgo)
                val initialSummary = createSummary(coffee)
                val updatedSummary = createSummary(coffee, tea)

                every { viewStateMapper.toDailyExpenses(initialSummary) } returns listOf(
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = "15 January",
                        expenses = listOf(coffee),
                        totalIncome = Price.ZERO,
                        totalOutgo = Price.of("10.00"),
                    )
                )
                every { viewStateMapper.toDailyExpenses(updatedSummary) } returns listOf(
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = "15 January",
                        expenses = listOf(coffee, tea),
                        totalIncome = Price.ZERO,
                        totalOutgo = Price.of("18.00"),
                    )
                )

                val mainViewStateFlow = MutableStateFlow(
                    MainViewModel.ViewState(
                        searchedTitle = "tea",
                        expenseSummary = initialSummary,
                    )
                )

                viewModel.onEvent(ExpensesListEvent.OnInit(mainViewStateFlow))
                viewModel.viewState.value.filteredDailyExpenses.shouldBeEmpty()

                mainViewStateFlow.value = mainViewStateFlow.value.copy(expenseSummary = updatedSummary)
                val filtered = viewModel.viewState.value.filteredDailyExpenses
                filtered shouldHaveSize 1
                filtered.first().expenses shouldBe listOf(tea)
                filtered.first().totalOutgo shouldBe Price.of("8.00")
            }
        }

        When("DailyExpense has zero totals") {
            Then("hasIncome and hasOutgo are both false") {
                val dailyExpense = ExpenseListViewModel.ViewState.DailyExpense(
                    date = "15 January",
                    expenses = emptyList(),
                    totalIncome = Price.ZERO,
                    totalOutgo = Price.of("0"),
                )

                dailyExpense.hasIncome shouldBe false
                dailyExpense.hasOutgo shouldBe false
            }
        }

        When("search filtering excludes a day's only income item") {
            Then("hasIncome flips to false and totalIncome becomes Price.ZERO") {
                val viewModel = createViewModel()
                val coffee = createExpense(title = "Morning Coffee", price = "15.00", type = Expense.Type.Outgo)
                val salary = createExpense(title = "Salary", price = "100.00", type = Expense.Type.Income)
                val summary = createSummary(coffee, salary)
                val mappedDailyExpenses = listOf(
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = "15 January",
                        expenses = listOf(coffee, salary),
                        totalIncome = Price.of("100.00"),
                        totalOutgo = Price.of("15.00"),
                    )
                )
                every { viewStateMapper.toDailyExpenses(summary) } returns mappedDailyExpenses

                val mainViewStateFlow = MutableStateFlow(
                    MainViewModel.ViewState(
                        searchedTitle = "",
                        expenseSummary = summary,
                    )
                )

                viewModel.onEvent(ExpensesListEvent.OnInit(mainViewStateFlow))
                viewModel.viewState.value.filteredDailyExpenses.first().hasIncome shouldBe true
                viewModel.viewState.value.filteredDailyExpenses.first().hasOutgo shouldBe true

                mainViewStateFlow.value = mainViewStateFlow.value.copy(searchedTitle = "coffee")
                val filtered = viewModel.viewState.value.filteredDailyExpenses
                filtered shouldHaveSize 1
                filtered.first().hasIncome shouldBe false
                filtered.first().hasOutgo shouldBe true
                filtered.first().totalIncome shouldBe Price.ZERO
                filtered.first().totalOutgo shouldBe Price.of("15.00")
            }
        }

        When("OnEditExpenseButtonClicked is dispatched") {
            Then("navigationRouter.goToExpenseForm is called with expense id") {
                val viewModel = createViewModel()
                val expense = createExpense(title = "Lunch", price = "25.00")

                viewModel.onEvent(ExpensesListEvent.OnEditExpenseButtonClicked(expense))

                coVerify(exactly = 1) { navigationRouter.goToExpenseForm(expense.id) }
            }
        }
    }
})
