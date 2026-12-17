package com.github.pploszczyca.expensetrackerv2.usecases.expense

import com.github.pploszczyca.expensetrackerv2.domain.ExpenseAutoFillSuggestion
import com.github.pploszczyca.expensetrackerv2.usecases.repositories.ExpenseRepository

class GetAutoFillSuggestion(
    private val repository: ExpenseRepository,
) {
    suspend fun byTitle(title: String): ExpenseAutoFillSuggestion? =
        title
            .takeIf { it.isNotBlank() }
            ?.trim()
            ?.let { repository.findLatestAutoFillByTitle(it) }

    suspend fun byPlace(place: String): ExpenseAutoFillSuggestion? =
        place
            .takeIf { it.isNotBlank() }
            ?.trim()
            ?.let { repository.findLatestAutoFillByPlace(it) }
}
