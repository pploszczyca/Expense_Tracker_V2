package com.github.pploszczyca.expensetrackerv2.database.di

import android.content.Context
import androidx.room.Room
import com.github.pploszczyca.expensetrackerv2.database.database.AppDatabase
import com.github.pploszczyca.expensetrackerv2.database.database.ExpenseDao
import com.github.pploszczyca.expensetrackerv2.database.repositories.CategoryDatabaseRepository
import com.github.pploszczyca.expensetrackerv2.database.repositories.ExpenseDatabaseRepository
import com.github.pploszczyca.expensetrackerv2.usecases.repositories.CategoryRepository
import com.github.pploszczyca.expensetrackerv2.usecases.repositories.ExpenseRepository

interface DatabaseHandle : AutoCloseable {
    val categoryRepository: CategoryRepository
    val expenseRepository: ExpenseRepository
}

object DatabaseDI {
    private const val DATABASE_NAME = "expense-tracker-db"

    @Volatile
    private var appDatabaseField: AppDatabase? = null

    private fun appDatabase(appContext: Context): AppDatabase =
        appDatabaseField ?: synchronized(this) {
            appDatabaseField ?: Room.databaseBuilder(
                appContext,
                AppDatabase::class.java,
                DATABASE_NAME,
            )
                .addMigrations(AppDatabase.MIGRATION_1_2)
                .build()
                .also { appDatabaseField = it }
        }

    private fun expenseDao(appContext: Context): ExpenseDao =
        appDatabase(appContext = appContext).expenseDao()

    fun categoryRepository(appContext: Context): CategoryRepository =
        CategoryDatabaseRepository(
            expenseDao = expenseDao(appContext)
        )

    fun expenseRepository(appContext: Context): ExpenseRepository =
        ExpenseDatabaseRepository(
            dao = expenseDao(appContext)
        )

    fun createInMemory(appContext: Context): DatabaseHandle {
        val database = Room.inMemoryDatabaseBuilder(
            appContext,
            AppDatabase::class.java,
        )
            .allowMainThreadQueries()
            .build()
        val dao = database.expenseDao()
        return object : DatabaseHandle {
            override val categoryRepository: CategoryRepository =
                CategoryDatabaseRepository(expenseDao = dao)
            override val expenseRepository: ExpenseRepository =
                ExpenseDatabaseRepository(dao = dao)
            override fun close() {
                database.close()
            }
        }
    }
}