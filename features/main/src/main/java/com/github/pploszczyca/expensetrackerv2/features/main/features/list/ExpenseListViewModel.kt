package com.github.pploszczyca.expensetrackerv2.features.main.features.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.common_kotlin.extensions.updateTransform
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.totalIncome
import com.github.pploszczyca.expensetrackerv2.domain.totalOutgo
import com.github.pploszczyca.expensetrackerv2.features.main.MainViewModel
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val navigationRouter: NavigationRouter,
    private val viewStateMapper: ExpenseListViewStateMapper,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _viewState: MutableStateFlow<ViewState> = MutableStateFlow(ViewState())
    val viewState: StateFlow<ViewState> get() = _viewState

    private val initMutex = Mutex()
    private var observedMainViewState: Flow<MainViewModel.ViewState>? = null
    private var observationJob: Job? = null

    fun onEvent(event: ExpensesListEvent) {
        viewModelScope.launch(dispatcherProvider.default) {
            when (event) {
                is ExpensesListEvent.OnInit ->
                    onInit(mainViewState = event.mainViewState)

                is ExpensesListEvent.OnEditExpenseButtonClicked ->
                    navigationRouter.goToExpenseForm(expenseId = event.expense.id)
            }
        }
    }

    private suspend fun onInit(mainViewState: Flow<MainViewModel.ViewState>) {
        initMutex.withLock {
            if (observedMainViewState === mainViewState && observationJob?.isActive == true) {
                return@withLock
            }
            observationJob?.cancel()
            observedMainViewState = mainViewState
            observationJob = viewModelScope.launch(dispatcherProvider.default) {
                launch { observeSearchedTitleChanged(mainViewState = mainViewState) }
                launch { observeExpenseSummaryChange(mainViewState = mainViewState) }
            }
        }
    }

    private suspend fun observeSearchedTitleChanged(mainViewState: Flow<MainViewModel.ViewState>) {
        mainViewState
            .map { it.searchedTitle }
            .distinctUntilChanged()
            .collect { searchedTitle ->
                _viewState.updateTransform {
                    withSearchedTitle(searchedTitle = searchedTitle)
                }
            }
    }

    private suspend fun observeExpenseSummaryChange(mainViewState: Flow<MainViewModel.ViewState>) {
        mainViewState
            .map { it.expenseSummary }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { expenseSummary ->
                _viewState.updateTransform {
                    withDailyExpenses(
                        dailyExpenses = viewStateMapper.toDailyExpenses(expenseSummary = expenseSummary),
                    )
                }
            }
    }

    data class ViewState(
        private val dailyExpenses: List<DailyExpense> = emptyList(),
        private val searchedTitle: String = "",
        val filteredDailyExpenses: List<DailyExpense> = filterDailyExpenses(dailyExpenses, searchedTitle),
    ) {
        fun withSearchedTitle(searchedTitle: String): ViewState = copy(
            searchedTitle = searchedTitle,
            filteredDailyExpenses = filterDailyExpenses(dailyExpenses, searchedTitle),
        )

        fun withDailyExpenses(dailyExpenses: List<DailyExpense>): ViewState = copy(
            dailyExpenses = dailyExpenses,
            filteredDailyExpenses = filterDailyExpenses(dailyExpenses, searchedTitle),
        )

        data class DailyExpense(
            val date: String,
            val expenses: List<Expense>,
            val totalIncome: String,
            val totalOutgo: String,
        ) {
            val hasIncome: Boolean
                get() = totalIncome.toBigDecimalOrNull()?.signum()?.let { it > 0 } ?: false

            val hasOutgo: Boolean
                get() = totalOutgo.toBigDecimalOrNull()?.signum()?.let { it > 0 } ?: false
        }

        private companion object {
            fun filterDailyExpenses(
                dailyExpenses: List<DailyExpense>,
                searchedTitle: String,
            ): List<DailyExpense> {
                if (searchedTitle.isBlank()) return dailyExpenses
                return dailyExpenses.mapNotNull { dailyExpense ->
                    val filteredExpenses = dailyExpense.expenses.filter { expense ->
                        expense.title.contains(searchedTitle, ignoreCase = true)
                    }
                    if (filteredExpenses.isEmpty()) {
                        null
                    } else {
                        dailyExpense.copy(
                            expenses = filteredExpenses,
                            totalIncome = filteredExpenses.totalIncome.toString(),
                            totalOutgo = filteredExpenses.totalOutgo.toString(),
                        )
                    }
                }
            }
        }
    }
}
