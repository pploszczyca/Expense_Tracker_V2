package com.github.pploszczyca.expensetrackerv2.common_ui.theme

import kotlinx.coroutines.flow.StateFlow

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class AppColorPalette {
    WARM_PAPER,
    FINTECH_SLATE,
    DYNAMIC,
}

data class ThemeConfig(
    val mode: AppThemeMode = AppThemeMode.SYSTEM,
    val palette: AppColorPalette = AppColorPalette.WARM_PAPER,
)

interface ThemePreferencesRepository {
    val themeConfig: StateFlow<ThemeConfig>

    fun setThemeMode(mode: AppThemeMode)

    fun setColorPalette(palette: AppColorPalette)
}
