package com.github.pploszczyca.expensetrackerv2.features.main.features.list

import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseSummary
import com.github.pploszczyca.expensetrackerv2.domain.Price
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class ExpenseListViewStateMapperTest : FunSpec({

    val fixedToday = LocalDate.of(2026, 12, 11)
    val mapper = ExpenseListViewStateMapper(todayLocalDateProvider = { fixedToday })

    fun summaryForDate(
        date: LocalDate,
        income: String = "0.00",
        outgo: String = "10.00",
    ): ExpenseSummary {
        val expenses = buildList {
            if (outgo != "0.00") {
                add(
                    Expense.new(
                        title = "Coffee",
                        price = Price.of(outgo),
                        date = ExpenseDate.of(date),
                        description = null,
                        place = null,
                        type = Expense.Type.Outgo,
                        category = null,
                    )
                )
            }
            if (income != "0.00") {
                add(
                    Expense.new(
                        title = "Salary",
                        price = Price.of(income),
                        date = ExpenseDate.of(date),
                        description = null,
                        place = null,
                        type = Expense.Type.Income,
                        category = null,
                    )
                )
            }
        }
        return ExpenseSummary(
            yearlyExpenses = listOf(
                ExpenseSummary.YearlyExpense(
                    year = date.year,
                    monthlyExpenses = listOf(
                        ExpenseSummary.YearlyExpense.MonthlyExpense(
                            month = date.monthValue,
                            dailyExpenses = listOf(
                                ExpenseSummary.YearlyExpense.MonthlyExpense.DailyExpense(
                                    day = date.dayOfMonth,
                                    expenses = expenses,
                                )
                            ),
                        )
                    ),
                )
            )
        )
    }

    test("formats today as Today") {
        val result = mapper.toDailyExpenses(summaryForDate(fixedToday))

        result.single().date shouldBe "Today"
    }

    test("formats yesterday as Yesterday") {
        val result = mapper.toDailyExpenses(summaryForDate(fixedToday.minusDays(1)))

        result.single().date shouldBe "Yesterday"
    }

    test("formats same-year older date with weekday and short month") {
        val date = LocalDate.of(2026, 12, 8)
        val result = mapper.toDailyExpenses(summaryForDate(date))

        result.single().date shouldBe "Tue, 8 Dec"
    }

    test("formats different-year date including year") {
        val date = LocalDate.of(2025, 1, 15)
        val result = mapper.toDailyExpenses(summaryForDate(date))

        result.single().date shouldBe "15 Jan 2025"
    }

    test("tracks non-zero income and outgo flags and Price totals on DailyExpense") {
        val outgoOnly = mapper.toDailyExpenses(summaryForDate(fixedToday, income = "0.00", outgo = "12.50")).single()
        outgoOnly.hasOutgo shouldBe true
        outgoOnly.hasIncome shouldBe false
        outgoOnly.totalOutgo shouldBe Price.of("12.50")
        outgoOnly.totalIncome shouldBe Price.ZERO

        val incomeOnly = mapper.toDailyExpenses(summaryForDate(fixedToday, income = "100.00", outgo = "0.00")).single()
        incomeOnly.hasOutgo shouldBe false
        incomeOnly.hasIncome shouldBe true
        incomeOnly.totalOutgo shouldBe Price.ZERO
        incomeOnly.totalIncome shouldBe Price.of("100.00")

        val both = mapper.toDailyExpenses(summaryForDate(fixedToday, income = "100.00", outgo = "12.50")).single()
        both.hasOutgo shouldBe true
        both.hasIncome shouldBe true
        both.totalOutgo shouldBe Price.of("12.50")
        both.totalIncome shouldBe Price.of("100.00")

        val neither = mapper.toDailyExpenses(summaryForDate(fixedToday, income = "0.00", outgo = "0.00")).single()
        neither.hasOutgo shouldBe false
        neither.hasIncome shouldBe false
        neither.totalOutgo shouldBe Price.of("0")
        neither.totalIncome shouldBe Price.ZERO
    }
})
