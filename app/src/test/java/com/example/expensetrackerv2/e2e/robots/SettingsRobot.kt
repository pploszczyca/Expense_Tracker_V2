package com.example.expensetrackerv2.e2e.robots

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppColorPalette
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppThemeMode

fun ComposeTestRule.settings(block: SettingsRobot.() -> Unit): SettingsRobot =
    SettingsRobot(this).apply(block)

/** Robot for interacting with and asserting on the Settings screen. */
class SettingsRobot(composeRule: ComposeTestRule) : ComposeRobot(composeRule) {

    fun waitUntilVisible() {
        waitForTag(TestTags.SETTINGS_CATEGORIES_ITEM)
    }

    fun openCategories() {
        waitForTag(TestTags.SETTINGS_CATEGORIES_ITEM)
        composeRule.onNodeWithTag(TestTags.SETTINGS_CATEGORIES_ITEM).performClick()
    }

    fun selectThemeMode(mode: AppThemeMode) {
        val tag = TestTags.settingsThemeMode(mode.name)
        waitForTag(tag)
        composeRule.onNodeWithTag(tag).performClick()
    }

    fun selectPalette(palette: AppColorPalette) {
        val tag = TestTags.settingsPalette(palette.name)
        waitForTag(tag)
        composeRule.onNodeWithTag(tag).performScrollTo().performClick()
    }

    fun assertThemeModeSelected(mode: AppThemeMode) {
        val tag = TestTags.settingsThemeMode(mode.name)
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(tag).assertIsSelected()
        }
    }

    fun assertPaletteSelected(palette: AppColorPalette) {
        val tag = TestTags.settingsPalette(palette.name)
        waitUntilAssertionPasses {
            composeRule.onNodeWithTag(tag).assertIsSelected()
        }
    }

    fun navigateBack() {
        tapBack()
    }
}
