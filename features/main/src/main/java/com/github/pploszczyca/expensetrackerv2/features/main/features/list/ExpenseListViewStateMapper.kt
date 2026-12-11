package com.github.pploszczyca.expensetrackerv2.features.main.features.list

import com.github.pploszczyca.expensetrackerv2.domain.ExpenseSummary
import dagger.hilt.android.scopes.ViewModelScoped
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@ViewModelScoped
class ExpenseListViewStateMapper internal constructor(
    private val todayLocalDateProvider: () -> LocalDate,
) {
    @Inject
    constructor() : this(LocalDate::now)

    private val currentYearFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)
    private val otherYearFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    fun toDailyExpenses(expenseSummary: ExpenseSummary): List<ExpenseListViewModel.ViewState.DailyExpense> =
        expenseSummary.yearlyExpenses.flatMap { yearlyExpenses ->
            yearlyExpenses.monthlyExpenses.flatMap { monthlyExpenses ->
                monthlyExpenses.dailyExpenses.map { dailyExpenses ->
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = toStringDateFormat(
                            year = yearlyExpenses.year,
                            month = monthlyExpenses.month,
                            day = dailyExpenses.day,
                        ),
                        expenses = dailyExpenses.expenses,
                        totalIncome = dailyExpenses.totalIncome.toString(),
                        totalOutgo = dailyExpenses.totalOutgo.toString(),
                    )
                }
            }
        }

    private fun toStringDateFormat(
        year: Int,
        month: Int,
        day: Int,
    ): String {
        val today = todayLocalDateProvider()
        val date = LocalDate.of(year, month, day)
        return when {
            date == today -> "Today"
            date == today.minusDays(1) -> "Yesterday"
            date.year == today.year -> currentYearFormatter.format(date)
            else -> otherYearFormatter.format(date)
        }
    }
}
