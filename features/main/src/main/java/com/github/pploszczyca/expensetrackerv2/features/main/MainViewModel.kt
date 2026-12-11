package com.github.pploszczyca.expensetrackerv2.features.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.common_kotlin.extensions.updateTransform
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseSummary
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.domain.orZero
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.usecases.expense.expenseSummary.GetExpenseSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getExpenseSummary: GetExpenseSummary,
    private val navigationRouter: NavigationRouter,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _viewState: MutableStateFlow<ViewState> = MutableStateFlow(ViewState())
    val viewState: StateFlow<ViewState> get() = _viewState

    init {
        viewModelScope.launch(dispatcherProvider.default) {
            getExpenseSummary()
                .collect { expenseSummary ->
                    _viewState.updateTransform {
                        copy(expenseSummary = expenseSummary)
                    }
                }
        }
    }

    fun onEvent(event: MainEvent) {
        viewModelScope.launch(dispatcherProvider.default) {
            Timber.d("MainEvent: $event")
            when (event) {
                is MainEvent.SearchedTitleChange ->
                    _viewState.updateTransform {
                        copy(searchedTitle = event.value)
                    }

                MainEvent.OnTopBarTrailingIconClick -> _viewState.updateTransform {
                    copy(
                        topBarVisible = false,
                        searchedTitle = "",
                    )
                }

                MainEvent.OnSearchButtonClicked -> _viewState.updateTransform {
                    copy(topBarVisible = true)
                }

                MainEvent.OnAddNewExpenseButtonClicked -> navigationRouter.goToExpenseForm()
                MainEvent.OnStatisticsItemClicked -> navigationRouter.goToExpenseStatistics()
                MainEvent.OnSettingsItemClicked -> navigationRouter.goToSettings()
            }
        }
    }

    data class ViewState(
        val searchedTitle: String = "",
        val expenseSummary: ExpenseSummary? = null,
        val topBarVisible: Boolean = false,
    ) {
        val mainExpenseInformationVisible: Boolean get() = topBarVisible.not()

        val moneyInWalletAmount: Price
            get() = expenseSummary?.total.orZero()

        val totalIncome: Price
            get() = expenseSummary?.totalIncome.orZero()

        val totalOutgo: Price
            get() = expenseSummary?.totalOutgo.orZero()
    }
}
