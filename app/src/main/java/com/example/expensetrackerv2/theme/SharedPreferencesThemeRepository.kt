package com.example.expensetrackerv2.theme

import android.content.Context
import androidx.core.content.edit
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppColorPalette
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppThemeMode
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ThemeConfig
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ThemePreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedPreferencesThemeRepository @Inject constructor(
    @ApplicationContext context: Context,
) : ThemePreferencesRepository {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeConfig = MutableStateFlow(readInitialConfig())
    override val themeConfig: StateFlow<ThemeConfig> = _themeConfig.asStateFlow()

    override fun setThemeMode(mode: AppThemeMode) {
        prefs.edit { putString(KEY_THEME_MODE, mode.name) }
        _themeConfig.update { it.copy(mode = mode) }
    }

    override fun setColorPalette(palette: AppColorPalette) {
        prefs.edit { putString(KEY_COLOR_PALETTE, palette.name) }
        _themeConfig.update { it.copy(palette = palette) }
    }

    private fun readInitialConfig(): ThemeConfig {
        val savedMode = prefs.getString(KEY_THEME_MODE, null)
        val savedPalette = prefs.getString(KEY_COLOR_PALETTE, null)
        return ThemeConfig(
            mode = AppThemeMode.entries.firstOrNull { it.name == savedMode } ?: AppThemeMode.SYSTEM,
            palette = AppColorPalette.entries.firstOrNull { it.name == savedPalette } ?: AppColorPalette.WARM_PAPER,
        )
    }

    private companion object {
        const val PREFS_NAME = "expense_tracker_theme_prefs"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_COLOR_PALETTE = "color_palette"
    }
}
