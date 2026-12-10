package com.github.pploszczyca.expensetrackerv2.database.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.github.pploszczyca.expensetrackerv2.database.di.DatabaseDI
import com.github.pploszczyca.expensetrackerv2.database.models.ExpenseEntity
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.Price
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExpenseDaoSqliteIntegrationTest {
    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun createInMemory_createsIsolatedDatabaseHandles() = runBlocking {
        DatabaseDI.createInMemory(context).use { handleA ->
            DatabaseDI.createInMemory(context).use { handleB ->
                handleA.expenseRepository.insert(
                    expense(
                        title = "Coffee",
                        date = LocalDate.of(2026, 3, 1),
                    ),
                )

                assertEquals(1, handleA.expenseRepository.getAll().size)
                assertTrue(handleB.expenseRepository.getAll().isEmpty())
            }
        }
    }

    @Test
    fun getDistinctTitlesAndPlaces_ordersByFrequencyThenLatestDateAndExcludesBlanks() = runBlocking {
        DatabaseDI.createInMemory(context).use { handle ->
            val repo = handle.expenseRepository
            val entries = listOf(
                expense(title = "Coffee", place = "Biedronka", date = LocalDate.of(2026, 3, 1)),
                expense(title = "Coffee", place = "Biedronka", date = LocalDate.of(2026, 3, 2)),
                expense(title = "Coffee", place = null, date = LocalDate.of(2026, 3, 3)),
                expense(title = "Lunch", place = "Lidl", date = LocalDate.of(2026, 3, 4)),
                expense(title = "Lunch", place = "  ", date = LocalDate.of(2026, 3, 5)),
                expense(title = "Tea", place = null, date = LocalDate.of(2026, 3, 10)),
                expense(title = "Bread", place = null, date = LocalDate.of(2026, 3, 6)),
                expense(title = "   ", place = null, date = LocalDate.of(2026, 3, 12)),
            )
            entries.forEach { repo.insert(it) }

            assertEquals(listOf("Coffee", "Lunch", "Tea", "Bread"), repo.getDistinctTitles())
            assertEquals(listOf("Biedronka", "Lidl"), repo.getDistinctPlaces())
        }
    }

    @Test
    fun migration1To2_addsIndicesAndPreservesExistingData() = runBlocking {
        val dbName = "migration-test-${UUID.randomUUID()}.db"
        val categoryId = UUID.randomUUID().toString()
        val expenseId = UUID.randomUUID().toString()

        var db: AppDatabase? = null
        var v1Helper: SQLiteOpenHelper? = null
        try {
            val helper = object : SQLiteOpenHelper(context, dbName, null, 1) {
                override fun onCreate(db: SQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `expense` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `price` TEXT NOT NULL, `date` TEXT NOT NULL, `description` TEXT, `place` TEXT, `type` TEXT NOT NULL, `category_id` TEXT, PRIMARY KEY(`id`))",
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `category` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, PRIMARY KEY(`id`))",
                    )
                    db.execSQL(
                        "CREATE VIEW `ExpenseWithCategory` AS SELECT e.id, e.title, e.price, e.date, e.description, e.place, c.id AS categoryId, c.name AS categoryName, e.type FROM Expense AS e LEFT JOIN Category AS c ON e.category_id = c.id",
                    )
                    db.execSQL(
                        "INSERT INTO `category` (`id`, `name`) VALUES (?, ?)",
                        arrayOf(categoryId, "Groceries"),
                    )
                    db.execSQL(
                        "INSERT INTO `expense` (`id`, `title`, `price`, `date`, `description`, `place`, `type`, `category_id`) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        arrayOf(expenseId, "Apples", "12.50", "2026-03-15", "Fresh", "Market", "OUTGO", categoryId),
                    )
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }
            v1Helper = helper
            try {
                helper.writableDatabase.close()
            } finally {
                helper.close()
            }

            val openedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
                .addMigrations(AppDatabase.MIGRATION_1_2)
                .allowMainThreadQueries()
                .build()
            db = openedDb

            val items = openedDb.expenseDao().getExpensesWithCategory()
            assertEquals(1, items.size)
            val item = items.single()
            assertEquals(expenseId, item.id)
            assertEquals("Apples", item.title)
            assertEquals(BigDecimal("12.50"), item.price)
            assertEquals(LocalDate.of(2026, 3, 15), item.date)
            assertEquals("Fresh", item.description)
            assertEquals("Market", item.place)
            assertEquals(categoryId, item.categoryId)
            assertEquals("Groceries", item.categoryName)
            assertEquals(ExpenseEntity.Type.OUTGO, item.type)

            val indexNames = openedDb.openHelper.readableDatabase
                .query("PRAGMA index_list('expense')")
                .use { cursor ->
                    val nameCol = cursor.getColumnIndexOrThrow("name")
                    buildSet {
                        while (cursor.moveToNext()) {
                            add(cursor.getString(nameCol))
                        }
                    }
                }
            val expectedIndices = listOf(
                "index_expense_date",
                "index_expense_category_id",
                "index_expense_title",
                "index_expense_place",
            )
            assertTrue(
                "Expected indices $expectedIndices, found $indexNames",
                indexNames.containsAll(expectedIndices),
            )
        } finally {
            runCatching { db?.close() }
            runCatching { v1Helper?.close() }
            context.deleteDatabase(dbName)
        }
    }

    private fun expense(
        title: String,
        date: LocalDate,
        place: String? = null,
    ): Expense = Expense.new(
        title = title,
        price = Price.of("10.00"),
        date = ExpenseDate.of(date),
        description = null,
        place = place,
        type = Expense.Type.Outgo,
        category = null,
    )
}
