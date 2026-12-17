package com.example.expensetrackerv2.e2e

import android.content.Context
import com.example.expensetrackerv2.di.RepositoriesModule
import com.github.pploszczyca.expensetrackerv2.database.di.DatabaseDI
import com.github.pploszczyca.expensetrackerv2.database.di.DatabaseHandle
import com.github.pploszczyca.expensetrackerv2.usecases.repositories.CategoryRepository
import com.github.pploszczyca.expensetrackerv2.usecases.repositories.ExpenseRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.testing.TestInstallIn

@Module
@TestInstallIn(
    components = [ActivityRetainedComponent::class],
    replaces = [RepositoriesModule::class],
)
object TestRepositoriesModule {

    @Volatile
    private var currentHandle: DatabaseHandle? = null

    @Synchronized
    fun reset(appContext: Context): DatabaseHandle {
        currentHandle?.close()
        return DatabaseDI.createInMemory(appContext).also { currentHandle = it }
    }

    @Synchronized
    fun close() {
        currentHandle?.close()
        currentHandle = null
    }

    @Synchronized
    fun databaseHandle(): DatabaseHandle = requireNotNull(currentHandle) {
        "Test DatabaseHandle has not been initialized; ensure TestDatabaseRule is applied."
    }

    private fun handle(appContext: Context): DatabaseHandle =
        currentHandle ?: synchronized(this) {
            currentHandle ?: DatabaseDI.createInMemory(appContext).also { currentHandle = it }
        }

    @Provides
    fun provideCategoryRepository(@ApplicationContext appContext: Context): CategoryRepository =
        handle(appContext).categoryRepository

    @Provides
    fun provideExpenseRepository(@ApplicationContext appContext: Context): ExpenseRepository =
        handle(appContext).expenseRepository
}
