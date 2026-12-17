package com.example.expensetrackerv2.di

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.navigation.NavHostController
import com.example.expensetrackerv2.navigation.NavigationRouterImpl
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.navigation.contract.ExpenseDraftStore
import com.github.pploszczyca.expensetrackerv2.navigation.contract.InMemoryExpenseDraftStore
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NavigationModule {

    @Provides
    @Singleton
    fun provideNavHostController(): MutableState<NavHostController?> =
        mutableStateOf(null)

    @Provides
    @Singleton
    fun provideExpenseDraftStore(): ExpenseDraftStore =
        InMemoryExpenseDraftStore()

    @Provides
    fun provideNavigationRouter(
        navHostController: MutableState<NavHostController?>,
        dispatcherProvider: DispatcherProvider,
        expenseDraftStore: ExpenseDraftStore,
    ): NavigationRouter =
        navHostController.value
            .let(::requireNotNull)
            .let {
                NavigationRouterImpl(
                    navController = it,
                    dispatcherProvider = dispatcherProvider,
                    expenseDraftStore = expenseDraftStore,
                )
            }
}

