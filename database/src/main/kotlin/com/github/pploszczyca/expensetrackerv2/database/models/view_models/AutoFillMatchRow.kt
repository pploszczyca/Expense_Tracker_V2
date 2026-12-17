package com.github.pploszczyca.expensetrackerv2.database.models.view_models

import com.github.pploszczyca.expensetrackerv2.database.models.ExpenseEntity

internal data class AutoFillMatchRow(
    val categoryId: String?,
    val place: String?,
    val type: ExpenseEntity.Type,
)
