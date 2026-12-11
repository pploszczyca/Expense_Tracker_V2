package com.github.pploszczyca.expensetrackerv2.common_ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

val LocalExpenseTrackerSemanticColors = staticCompositionLocalOf { WarmPaperLightSemanticColors }

object ExpenseTrackerTheme {
    val colors: ExpenseTrackerSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExpenseTrackerSemanticColors.current
}

@Composable
fun ExpenseTrackerV2Theme(
    themeConfig: ThemeConfig = ThemeConfig(),
    darkTheme: Boolean = when (themeConfig.mode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    },
    content: @Composable () -> Unit,
) {
    val colorScheme = when (themeConfig.palette) {
        AppColorPalette.WARM_PAPER ->
            if (darkTheme) WarmPaperDarkColorScheme else WarmPaperLightColorScheme

        AppColorPalette.FINTECH_SLATE ->
            if (darkTheme) FintechSlateDarkColorScheme else FintechSlateLightColorScheme

        AppColorPalette.DYNAMIC ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkTheme) FintechSlateDarkColorScheme else FintechSlateLightColorScheme
            }
    }

    val semanticColors = when (themeConfig.palette) {
        AppColorPalette.WARM_PAPER ->
            if (darkTheme) WarmPaperDarkSemanticColors else WarmPaperLightSemanticColors

        AppColorPalette.FINTECH_SLATE,
        AppColorPalette.DYNAMIC,
        ->
            if (darkTheme) FintechSlateDarkSemanticColors else FintechSlateLightSemanticColors
    }

    CompositionLocalProvider(LocalExpenseTrackerSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = Shapes(),
            content = content,
        )
    }
}
