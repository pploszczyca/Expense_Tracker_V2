package com.github.pploszczyca.expensetrackerv2.database.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.github.pploszczyca.expensetrackerv2.database.di.DatabaseDI
import com.github.pploszczyca.expensetrackerv2.database.models.ExpenseEntity
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseAutoFillSuggestion
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.ExpensePreset
import com.github.pploszczyca.expensetrackerv2.domain.Price
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    @Test
    fun findLatestAutoFillByTitle_returnsMostRecentCaseInsensitiveMatchAndNullCategoryIfDeleted() = runBlocking {
        DatabaseDI.createInMemory(context).use { handle ->
            val categoryRepo = handle.categoryRepository
            val expenseRepo = handle.expenseRepository

            val coffeeCategory = Category.new("Coffee")
            val deletedCategory = Category.new("Deleted")
            categoryRepo.insert(coffeeCategory)
            categoryRepo.insert(deletedCategory)

            expenseRepo.insert(
                expense(
                    title = "Coffee",
                    date = LocalDate.of(2026, 3, 1),
                    place = "Old Cafe",
                    type = Expense.Type.Outgo,
                    category = deletedCategory,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "  cOfFeE ",
                    date = LocalDate.of(2026, 3, 5),
                    place = "Roastery",
                    type = Expense.Type.Outgo,
                    category = coffeeCategory,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Ghost",
                    date = LocalDate.of(2026, 3, 6),
                    place = "   ",
                    type = Expense.Type.Income,
                    category = deletedCategory,
                ),
            )

            categoryRepo.delete(deletedCategory)

            assertEquals(
                ExpenseAutoFillSuggestion(
                    categoryId = coffeeCategory.id,
                    place = "Roastery",
                    type = Expense.Type.Outgo,
                ),
                expenseRepo.findLatestAutoFillByTitle("COFFEE"),
            )
            assertEquals(
                ExpenseAutoFillSuggestion(
                    categoryId = null,
                    place = null,
                    type = Expense.Type.Income,
                ),
                expenseRepo.findLatestAutoFillByTitle("ghost"),
            )
            assertNull(expenseRepo.findLatestAutoFillByTitle("NonExistent"))
        }
    }

    @Test
    fun findLatestAutoFillByPlace_returnsMostRecentCaseInsensitiveMatchAndNullCategoryIfDeleted() = runBlocking {
        DatabaseDI.createInMemory(context).use { handle ->
            val categoryRepo = handle.categoryRepository
            val expenseRepo = handle.expenseRepository

            val groceriesCategory = Category.new("Groceries")
            val deletedCategory = Category.new("Deleted")
            categoryRepo.insert(groceriesCategory)
            categoryRepo.insert(deletedCategory)

            expenseRepo.insert(
                expense(
                    title = "Old Groceries",
                    date = LocalDate.of(2026, 3, 1),
                    place = "Biedronka",
                    type = Expense.Type.Outgo,
                    category = deletedCategory,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Fresh Groceries",
                    date = LocalDate.of(2026, 3, 7),
                    place = "  BIEDRONKA ",
                    type = Expense.Type.Outgo,
                    category = groceriesCategory,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Refund",
                    date = LocalDate.of(2026, 3, 8),
                    place = "Lidl",
                    type = Expense.Type.Income,
                    category = deletedCategory,
                ),
            )

            categoryRepo.delete(deletedCategory)

            assertEquals(
                ExpenseAutoFillSuggestion(
                    categoryId = groceriesCategory.id,
                    place = "  BIEDRONKA ",
                    type = Expense.Type.Outgo,
                ),
                expenseRepo.findLatestAutoFillByPlace("biedronka"),
            )
            assertEquals(
                ExpenseAutoFillSuggestion(
                    categoryId = null,
                    place = "Lidl",
                    type = Expense.Type.Income,
                ),
                expenseRepo.findLatestAutoFillByPlace("LIDL"),
            )
            assertNull(expenseRepo.findLatestAutoFillByPlace("Unknown"))
        }
    }

    @Test
    fun getTopPresets_ranksByFrequencyThenRecencyDeduplicatesTitleAndTypeAndRespectsLimit() = runBlocking {
        DatabaseDI.createInMemory(context).use { handle ->
            val categoryRepo = handle.categoryRepository
            val expenseRepo = handle.expenseRepository

            val cafeCategory = Category.new("Cafe")
            val foodCategory = Category.new("Food")
            categoryRepo.insert(cafeCategory)
            categoryRepo.insert(foodCategory)

            // Coffee (Outgo) x3 — latest entry sets title casing, price, place, category
            expenseRepo.insert(
                expense(
                    title = "coffee",
                    price = "10.00",
                    date = LocalDate.of(2026, 3, 1),
                    place = "Old Place",
                    type = Expense.Type.Outgo,
                    category = null,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Coffee",
                    price = "12.00",
                    date = LocalDate.of(2026, 3, 2),
                    place = "Mid Place",
                    type = Expense.Type.Outgo,
                    category = foodCategory,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Coffee",
                    price = "15.50",
                    date = LocalDate.of(2026, 3, 5),
                    place = "Roastery",
                    type = Expense.Type.Outgo,
                    category = cafeCategory,
                ),
            )

            // Lunch (Outgo) x2 — more recent than Bus
            expenseRepo.insert(
                expense(
                    title = "Lunch",
                    price = "25.00",
                    date = LocalDate.of(2026, 3, 3),
                    place = "Bistro",
                    type = Expense.Type.Outgo,
                    category = foodCategory,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "lunch",
                    price = "30.00",
                    date = LocalDate.of(2026, 3, 9),
                    place = "  ",
                    type = Expense.Type.Outgo,
                    category = foodCategory,
                ),
            )

            // Bus (Outgo) x2 — older max date than Lunch
            expenseRepo.insert(
                expense(
                    title = "Bus",
                    price = "4.00",
                    date = LocalDate.of(2026, 3, 1),
                    type = Expense.Type.Outgo,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Bus",
                    price = "4.50",
                    date = LocalDate.of(2026, 3, 4),
                    type = Expense.Type.Outgo,
                ),
            )

            // Bonus (Income) vs Bonus (Outgo) — same title, distinct types, each x1
            expenseRepo.insert(
                expense(
                    title = "Bonus",
                    price = "500.00",
                    date = LocalDate.of(2026, 3, 10),
                    type = Expense.Type.Income,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Bonus",
                    price = "50.00",
                    date = LocalDate.of(2026, 3, 8),
                    type = Expense.Type.Outgo,
                ),
            )

            // Extra 1x entry with older date to verify limit = 5 cuts off 6th preset
            expenseRepo.insert(
                expense(
                    title = "Snack",
                    price = "6.00",
                    date = LocalDate.of(2026, 3, 2),
                    type = Expense.Type.Outgo,
                ),
            )

            // Blank titles must be excluded even if frequent
            repeat(5) {
                expenseRepo.insert(
                    expense(
                        title = "   ",
                        price = "99.00",
                        date = LocalDate.of(2026, 3, 15),
                        type = Expense.Type.Outgo,
                    ),
                )
            }

            val top5 = expenseRepo.getTopPresets(limit = 5)
            assertEquals(
                listOf(
                    ExpensePreset(
                        title = "Coffee",
                        price = Price.of("15.50"),
                        type = Expense.Type.Outgo,
                        categoryId = cafeCategory.id,
                        place = "Roastery",
                        usageCount = 3,
                    ),
                    ExpensePreset(
                        title = "lunch",
                        price = Price.of("30.00"),
                        type = Expense.Type.Outgo,
                        categoryId = foodCategory.id,
                        place = null,
                        usageCount = 2,
                    ),
                    ExpensePreset(
                        title = "Bus",
                        price = Price.of("4.50"),
                        type = Expense.Type.Outgo,
                        categoryId = null,
                        place = null,
                        usageCount = 2,
                    ),
                    ExpensePreset(
                        title = "Bonus",
                        price = Price.of("500.00"),
                        type = Expense.Type.Income,
                        categoryId = null,
                        place = null,
                        usageCount = 1,
                    ),
                    ExpensePreset(
                        title = "Bonus",
                        price = Price.of("50.00"),
                        type = Expense.Type.Outgo,
                        categoryId = null,
                        place = null,
                        usageCount = 1,
                    ),
                ),
                top5,
            )

            assertEquals(2, expenseRepo.getTopPresets(limit = 2).size)
        }
    }

    @Test
    fun getTopPresets_displaysLatestDateOverLaterOlderInsertAndTieBreaksByDisplayedRowId() = runBlocking {
        DatabaseDI.createInMemory(context).use { handle ->
            val expenseRepo = handle.expenseRepository

            // Same-date entries: later insert (rowid 2) must win displayed values
            expenseRepo.insert(
                expense(
                    title = "Gamma",
                    price = "11.00",
                    date = LocalDate.of(2026, 3, 12),
                    place = "First Same Day",
                    type = Expense.Type.Outgo,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Gamma",
                    price = "22.00",
                    date = LocalDate.of(2026, 3, 12),
                    place = "Second Same Day",
                    type = Expense.Type.Outgo,
                ),
            )

            // Alpha's latest-dated entry is inserted BEFORE Beta's latest-dated entry,
            // while Alpha receives an older-dated entry AFTER Beta.
            expenseRepo.insert(
                expense(
                    title = "Alpha",
                    price = "20.00",
                    date = LocalDate.of(2026, 3, 10),
                    place = "Alpha Latest",
                    type = Expense.Type.Outgo,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Beta",
                    price = "10.00",
                    date = LocalDate.of(2026, 3, 5),
                    place = "Beta Old",
                    type = Expense.Type.Outgo,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Beta",
                    price = "30.00",
                    date = LocalDate.of(2026, 3, 10),
                    place = "Beta Latest",
                    type = Expense.Type.Outgo,
                ),
            )
            expenseRepo.insert(
                expense(
                    title = "Alpha",
                    price = "5.00",
                    date = LocalDate.of(2026, 3, 1),
                    place = "Alpha Old",
                    type = Expense.Type.Outgo,
                ),
            )

            assertEquals(
                listOf(
                    ExpensePreset(
                        title = "Gamma",
                        price = Price.of("22.00"),
                        type = Expense.Type.Outgo,
                        categoryId = null,
                        place = "Second Same Day",
                        usageCount = 2,
                    ),
                    ExpensePreset(
                        title = "Beta",
                        price = Price.of("30.00"),
                        type = Expense.Type.Outgo,
                        categoryId = null,
                        place = "Beta Latest",
                        usageCount = 2,
                    ),
                    ExpensePreset(
                        title = "Alpha",
                        price = Price.of("20.00"),
                        type = Expense.Type.Outgo,
                        categoryId = null,
                        place = "Alpha Latest",
                        usageCount = 2,
                    ),
                ),
                expenseRepo.getTopPresets(limit = 5),
            )
        }
    }

    private fun expense(
        title: String,
        date: LocalDate,
        place: String? = null,
        price: String = "10.00",
        type: Expense.Type = Expense.Type.Outgo,
        category: Category? = null,
    ): Expense = Expense.new(
        title = title,
        price = Price.of(price),
        date = ExpenseDate.of(date),
        description = null,
        place = place,
        type = type,
        category = category,
    )
}
