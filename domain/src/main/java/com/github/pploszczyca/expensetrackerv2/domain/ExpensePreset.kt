package com.github.pploszczyca.expensetrackerv2.domain

data class ExpensePreset(
    val title: String,
    val price: Price,
    val type: Expense.Type,
    val categoryId: Id?,
    val place: String?,
    val usageCount: Int,
)
