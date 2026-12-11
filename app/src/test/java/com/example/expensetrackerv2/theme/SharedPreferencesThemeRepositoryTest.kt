package com.example.expensetrackerv2.theme

import android.content.Context
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppColorPalette
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppThemeMode
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ThemeConfig
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SharedPreferencesThemeRepositoryTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit(commit = true) { clear() }
    }

    @Test
    fun defaultConfig_isSystemAndWarmPaper() {
        val repository = SharedPreferencesThemeRepository(context)

        assertEquals(
            ThemeConfig(
                mode = AppThemeMode.SYSTEM,
                palette = AppColorPalette.WARM_PAPER,
            ),
            repository.themeConfig.value,
        )
    }

    @Test
    fun setThemeModeAndPalette_updatesStateAndPersistsAcrossInstances() {
        val repository = SharedPreferencesThemeRepository(context)

        repository.setThemeMode(AppThemeMode.DARK)
        repository.setColorPalette(AppColorPalette.FINTECH_SLATE)

        val expected = ThemeConfig(
            mode = AppThemeMode.DARK,
            palette = AppColorPalette.FINTECH_SLATE,
        )
        assertEquals(expected, repository.themeConfig.value)

        val reloadedRepository = SharedPreferencesThemeRepository(context)
        assertEquals(expected, reloadedRepository.themeConfig.value)
    }

    @Test
    fun corruptOrUnknownPreferences_fallBackToDefaults() {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit(commit = true) {
                putString(KEY_THEME_MODE, "UNKNOWN_MODE")
                putString(KEY_COLOR_PALETTE, "CORRUPT_PALETTE")
            }

        val repository = SharedPreferencesThemeRepository(context)

        assertEquals(
            ThemeConfig(
                mode = AppThemeMode.SYSTEM,
                palette = AppColorPalette.WARM_PAPER,
            ),
            repository.themeConfig.value,
        )
    }

    private companion object {
        const val PREFS_NAME = "expense_tracker_theme_prefs"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_COLOR_PALETTE = "color_palette"
    }
}
