package com.github.pploszczyca.expensetrackerv2.database.models.view_models

import com.github.pploszczyca.expensetrackerv2.database.models.ExpenseEntity
import java.math.BigDecimal

internal data class ExpensePresetRow(
    val title: String,
    val price: BigDecimal,
    val type: ExpenseEntity.Type,
    val categoryId: String?,
    val place: String?,
    val usageCount: Int,
)
