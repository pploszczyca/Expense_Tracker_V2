package com.github.pploszczyca.expensetrackerv2.expense_statistics.view_model

import androidx.annotation.VisibleForTesting
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetAllExpenses
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class DateRangePreset {
    THIS_MONTH,
    LAST_7_DAYS,
    THIS_YEAR,
    ALL_TIME,
    CUSTOM,
}

@HiltViewModel
class ExpensesStatisticsViewModel @VisibleForTesting constructor(
    getAllExpenses: GetAllExpenses,
    private val navigationRouter: NavigationRouter,
    private val dispatcherProvider: DispatcherProvider,
    private val todayProvider: () -> LocalDate,
) : ViewModel() {

    @Inject
    constructor(
        getAllExpenses: GetAllExpenses,
        navigationRouter: NavigationRouter,
        dispatcherProvider: DispatcherProvider,
    ) : this(
        getAllExpenses = getAllExpenses,
        navigationRouter = navigationRouter,
        dispatcherProvider = dispatcherProvider,
        todayProvider = LocalDate::now,
    )

    private val _fromLocalDate = mutableStateOf(LocalDate.MIN)
    val fromLocalDate: State<LocalDate> = _fromLocalDate

    private val _toLocalDate = mutableStateOf(LocalDate.MIN)
    val toLocalDate: State<LocalDate> = _toLocalDate

    private val _fromDate = mutableStateOf("")
    val fromDate: State<String> = _fromDate

    private val _toDate = mutableStateOf("")
    val toDate: State<String> = _toDate

    private val _selectedPreset = mutableStateOf(DateRangePreset.THIS_MONTH)
    val selectedPreset: State<DateRangePreset> = _selectedPreset

    val expensesWithItsType: Flow<List<Expense>> =
        getAllExpenses()

    init {
        val today = todayProvider()
        updateDates(today.withDayOfMonth(1), today)
    }

    fun onPresetSelected(preset: DateRangePreset) {
        val today = todayProvider()
        _selectedPreset.value = preset
        when (preset) {
            DateRangePreset.THIS_MONTH -> {
                updateDates(today.withDayOfMonth(1), today)
            }
            DateRangePreset.LAST_7_DAYS -> {
                updateDates(today.minusDays(6), today)
            }
            DateRangePreset.THIS_YEAR -> {
                updateDates(today.withDayOfYear(1), today)
            }
            DateRangePreset.ALL_TIME, DateRangePreset.CUSTOM -> Unit
        }
    }

    private fun updateDates(from: LocalDate, to: LocalDate) {
        _fromLocalDate.value = from
        _toLocalDate.value = to
        _fromDate.value = ExpenseDate.of(from).toString()
        _toDate.value = ExpenseDate.of(to).toString()
    }

    fun onFromDateChange(localDate: LocalDate) {
        _selectedPreset.value = DateRangePreset.CUSTOM
        updateDates(localDate, maxOf(localDate, _toLocalDate.value))
    }

    fun onToDateChange(localDate: LocalDate) {
        _selectedPreset.value = DateRangePreset.CUSTOM
        updateDates(minOf(_fromLocalDate.value, localDate), localDate)
    }

    fun onBackButtonClicked() {
        viewModelScope.launch(dispatcherProvider.default) {
            navigationRouter.goBack()
        }
    }
}