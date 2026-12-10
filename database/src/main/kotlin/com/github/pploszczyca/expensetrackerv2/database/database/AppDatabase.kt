package com.github.pploszczyca.expensetrackerv2.database.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.github.pploszczyca.expensetrackerv2.database.models.CategoryEntity
import com.github.pploszczyca.expensetrackerv2.database.models.ExpenseEntity
import com.github.pploszczyca.expensetrackerv2.database.models.view_models.ExpenseWithCategory

@Database(
    entities = [ExpenseEntity::class, CategoryEntity::class],
    views = [ExpenseWithCategory::class],
    version = 2,
    exportSchema = false,
)
@TypeConverters(Converters::class)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_date` ON `expense` (`date`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_category_id` ON `expense` (`category_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_title` ON `expense` (`title`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_place` ON `expense` (`place`)")
            }
        }
    }
}