package com.github.pploszczyca.expensetrackerv2.domain

data class ExpenseDraft(
    val title: String? = null,
    val price: Price? = null,
    val type: Expense.Type? = null,
    val date: ExpenseDate? = null,
    val categoryId: Id? = null,
    val place: String? = null,
    val description: String? = null,
) {
    val hasDetails: Boolean
        get() = !place.isNullOrBlank() || !description.isNullOrBlank()
}
