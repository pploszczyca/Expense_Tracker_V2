package com.github.pploszczyca.expensetrackerv2.usecases.expense

import com.github.pploszczyca.expensetrackerv2.domain.ExpensePreset
import com.github.pploszczyca.expensetrackerv2.usecases.repositories.ExpenseRepository

class GetQuickExpensePresets(
    private val repository: ExpenseRepository,
) {
    suspend operator fun invoke(limit: Int = DEFAULT_LIMIT): List<ExpensePreset> =
        if (limit <= 0) emptyList() else repository.getTopPresets(limit)

    companion object {
        const val DEFAULT_LIMIT = 5
    }
}
