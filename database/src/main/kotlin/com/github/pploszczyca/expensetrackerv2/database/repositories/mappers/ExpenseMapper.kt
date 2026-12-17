package com.github.pploszczyca.expensetrackerv2.database.repositories.mappers

import com.github.pploszczyca.expensetrackerv2.database.models.ExpenseEntity
import com.github.pploszczyca.expensetrackerv2.database.models.view_models.AutoFillMatchRow
import com.github.pploszczyca.expensetrackerv2.database.models.view_models.ExpensePresetRow
import com.github.pploszczyca.expensetrackerv2.database.models.view_models.ExpenseWithCategory
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseAutoFillSuggestion
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.ExpensePreset
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price

internal class ExpenseMapper {
    fun toDomainModel(
        expenseWithCategory: ExpenseWithCategory,
    ): Expense =
        Expense(
            id = expenseWithCategory.id.let(Id::from),
            title = expenseWithCategory.title,
            price = expenseWithCategory.price.let(Price::of),
            date = expenseWithCategory.date.let(ExpenseDate::of),
            description = expenseWithCategory.description,
            place = expenseWithCategory.place,
            type = expenseWithCategory.type.toDomainType(),
            category = getCategory(expenseWithCategory = expenseWithCategory),
        )

    fun toDomainModel(
        row: AutoFillMatchRow,
    ): ExpenseAutoFillSuggestion =
        ExpenseAutoFillSuggestion(
            categoryId = row.categoryId?.let(Id::from),
            place = row.place?.takeIf { it.isNotBlank() },
            type = row.type.toDomainType(),
        )

    fun toDomainModel(
        row: ExpensePresetRow,
    ): ExpensePreset =
        ExpensePreset(
            title = row.title,
            price = Price.of(row.price),
            type = row.type.toDomainType(),
            categoryId = row.categoryId?.let(Id::from),
            place = row.place?.takeIf { it.isNotBlank() },
            usageCount = row.usageCount,
        )

    private fun ExpenseEntity.Type.toDomainType(): Expense.Type =
        when (this) {
            ExpenseEntity.Type.INCOME -> Expense.Type.Income
            ExpenseEntity.Type.OUTGO -> Expense.Type.Outgo
        }

    private fun getCategory(
        expenseWithCategory: ExpenseWithCategory,
    ): Category? {
        val categoryId = expenseWithCategory.categoryId ?: return null
        val categoryName = expenseWithCategory.categoryName ?: return null

        return Category(
            id = Id.from(categoryId),
            name = categoryName,
        )
    }

    fun toDatabaseModel(
        expense: Expense,
    ): ExpenseEntity =
        ExpenseEntity(
            id = expense.id.toString(),
            title = expense.title,
            price = expense.price.amount,
            date = expense.date.date,
            description = expense.description,
            place = expense.place,
            type = when (expense.type) {
                Expense.Type.Income -> ExpenseEntity.Type.INCOME
                Expense.Type.Outgo -> ExpenseEntity.Type.OUTGO
            },
            categoryId = expense.category?.id?.toString(),
        )
}