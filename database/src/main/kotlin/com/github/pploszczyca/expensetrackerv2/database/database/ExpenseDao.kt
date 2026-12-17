package com.github.pploszczyca.expensetrackerv2.database.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.github.pploszczyca.expensetrackerv2.database.models.CategoryEntity
import com.github.pploszczyca.expensetrackerv2.database.models.ExpenseEntity
import com.github.pploszczyca.expensetrackerv2.database.models.view_models.AutoFillMatchRow
import com.github.pploszczyca.expensetrackerv2.database.models.view_models.ExpensePresetRow
import com.github.pploszczyca.expensetrackerv2.database.models.view_models.ExpenseWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class ExpenseDao {
    //QUERIES
    @Query("SELECT * FROM expense ORDER BY date DESC")
    abstract fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM category")
    abstract fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM category")
    abstract suspend fun getCategories(): List<CategoryEntity>

    @Query("SELECT * FROM ExpenseWithCategory ORDER BY date DESC")
    abstract fun observeExpenseWithCategory(): Flow<List<ExpenseWithCategory>>

    @Query("SELECT * FROM ExpenseWithCategory ORDER BY date DESC")
    abstract suspend fun getExpensesWithCategory(): List<ExpenseWithCategory>

    @Query("SELECT * FROM expense WHERE id = :expenseID")
    abstract fun getExpense(expenseID: String): Flow<ExpenseEntity>

    @Query("SELECT * FROM ExpenseWithCategory WHERE id = :expenseID")
    abstract suspend fun getExpenseWithCategory(expenseID: String): ExpenseWithCategory

    @Query(
        """
        SELECT title FROM expense
        WHERE TRIM(title) != ''
        GROUP BY title
        ORDER BY COUNT(*) DESC, MAX(date) DESC
        """
    )
    abstract suspend fun getDistinctTitles(): List<String>

    @Query(
        """
        SELECT place FROM expense
        WHERE place IS NOT NULL AND TRIM(place) != ''
        GROUP BY place
        ORDER BY COUNT(*) DESC, MAX(date) DESC
        """
    )
    abstract suspend fun getDistinctPlaces(): List<String>

    @Query(
        """
        SELECT c.id AS categoryId, e.place AS place, e.type AS type
        FROM expense e
        LEFT JOIN category c ON e.category_id = c.id
        WHERE LOWER(TRIM(e.title)) = LOWER(TRIM(:title))
        ORDER BY e.date DESC, e.rowid DESC
        LIMIT 1
        """
    )
    abstract suspend fun getLatestMatchByTitle(title: String): AutoFillMatchRow?

    @Query(
        """
        SELECT c.id AS categoryId, e.place AS place, e.type AS type
        FROM expense e
        LEFT JOIN category c ON e.category_id = c.id
        WHERE e.place IS NOT NULL AND TRIM(e.place) != '' AND LOWER(TRIM(e.place)) = LOWER(TRIM(:place))
        ORDER BY e.date DESC, e.rowid DESC
        LIMIT 1
        """
    )
    abstract suspend fun getLatestMatchByPlace(place: String): AutoFillMatchRow?

    @Query(
        """
        SELECT
            e.title AS title,
            e.price AS price,
            e.type AS type,
            c.id AS categoryId,
            e.place AS place,
            stats.usageCount AS usageCount
        FROM expense e
        LEFT JOIN category c ON e.category_id = c.id
        INNER JOIN (
            SELECT
                LOWER(TRIM(title)) AS normTitle,
                type AS normType,
                COUNT(*) AS usageCount,
                MAX(date) AS maxDate
            FROM expense
            WHERE TRIM(title) != ''
            GROUP BY LOWER(TRIM(title)), type
        ) stats
            ON LOWER(TRIM(e.title)) = stats.normTitle
            AND e.type = stats.normType
            AND e.rowid = (
                SELECT e2.rowid
                FROM expense e2
                WHERE LOWER(TRIM(e2.title)) = stats.normTitle
                  AND e2.type = stats.normType
                ORDER BY e2.date DESC, e2.rowid DESC
                LIMIT 1
            )
        ORDER BY stats.usageCount DESC, stats.maxDate DESC, e.rowid DESC
        LIMIT :limit
        """
    )
    abstract suspend fun getTopExpensePresets(limit: Int): List<ExpensePresetRow>

    // INSERTS
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAllExpenses(vararg expenses: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAllCategories(vararg expenses: CategoryEntity)

    // UPDATE
    @Update
    abstract suspend fun updateExpense(expense: ExpenseEntity)

    @Update
    abstract suspend fun updateTypeOfExpense(categoryEntity: CategoryEntity)

    // DELETES
    @Query("DELETE FROM Expense WHERE id = :id")
    abstract suspend fun deleteExpenseByID(id: String)

    @Query("DELETE FROM EXPENSE")
    abstract suspend fun deleteAllExpenses()

    @Delete
    abstract suspend fun deleteExpense(expense: ExpenseEntity)

    suspend fun deleteExpense(expenseWithCategory: ExpenseWithCategory) =
        deleteExpenseByID(expenseWithCategory.id.toString())

    @Delete
    abstract suspend fun deleteTypeOfExpense(vararg categoryEntity: CategoryEntity)
}