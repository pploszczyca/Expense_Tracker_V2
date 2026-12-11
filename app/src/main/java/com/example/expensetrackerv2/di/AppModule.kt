package com.example.expensetrackerv2.di

import android.content.ContentResolver
import android.content.Context
import com.example.expensetrackerv2.theme.SharedPreferencesThemeRepository
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.common_kotlin.currencyFormatter.CurrencyFormatter
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ThemePreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    fun provideContentResolver(@ApplicationContext appContext: Context): ContentResolver =
        appContext.contentResolver

    @Provides
    fun defaultDispatcher(): CoroutineDispatcher =
        Dispatchers.Default

    @Provides
    fun dispatcherProvider(): DispatcherProvider = DispatcherProvider()

    @Provides
    fun currencyFormatter(): CurrencyFormatter = CurrencyFormatter()

    @Provides
    @Singleton
    fun provideThemePreferencesRepository(
        impl: SharedPreferencesThemeRepository,
    ): ThemePreferencesRepository = impl
}