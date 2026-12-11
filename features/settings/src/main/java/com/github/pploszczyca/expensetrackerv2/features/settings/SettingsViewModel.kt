package com.github.pploszczyca.expensetrackerv2.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppColorPalette
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppThemeMode
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ThemeConfig
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ThemePreferencesRepository
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val themePreferencesRepository: ThemePreferencesRepository,
    private val navigationRouter: NavigationRouter,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    val themeConfig: StateFlow<ThemeConfig> = themePreferencesRepository.themeConfig

    fun onThemeModeSelected(mode: AppThemeMode) {
        themePreferencesRepository.setThemeMode(mode)
    }

    fun onColorPaletteSelected(palette: AppColorPalette) {
        themePreferencesRepository.setColorPalette(palette)
    }

    fun onCategoriesClicked() {
        viewModelScope.launch(dispatcherProvider.default) {
            navigationRouter.goToCategorySettings()
        }
    }

    fun onBackClicked() {
        viewModelScope.launch(dispatcherProvider.default) {
            navigationRouter.goBack()
        }
    }
}
