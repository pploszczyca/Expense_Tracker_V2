package com.github.pploszczyca.expensetrackerv2.domain

data class ExpenseAutoFillSuggestion(
    val categoryId: Id?,
    val place: String?,
    val type: Expense.Type?,
)
