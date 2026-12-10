package com.github.pploszczyca.expensetrackerv2.database.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.LocalDate

@Entity(
    tableName = "expense",
    indices = [
        Index(value = ["date"], name = "index_expense_date"),
        Index(value = ["category_id"], name = "index_expense_category_id"),
        Index(value = ["title"], name = "index_expense_title"),
        Index(value = ["place"], name = "index_expense_place"),
    ],
)
internal data class ExpenseEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val price: BigDecimal,
    val date: LocalDate,
    val description: String?,
    val place: String?,
    val type: Type,
    @ColumnInfo(name = "category_id")
    val categoryId: String?,
) {
    enum class Type {
        INCOME,
        OUTGO,
    }
}