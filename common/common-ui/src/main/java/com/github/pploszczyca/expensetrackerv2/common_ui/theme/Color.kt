package com.github.pploszczyca.expensetrackerv2.common_ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class ExpenseTrackerSemanticColors(
    val expense: Color,
    val expenseContainer: Color,
    val onExpenseContainer: Color,
    val income: Color,
    val incomeContainer: Color,
    val onIncomeContainer: Color,
)

@Immutable
data class PalettePreviewColors(
    val primary: Color,
    val expense: Color,
    val income: Color,
)

val WarmPaperLightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF1E3A5F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E3F5),
    onPrimaryContainer = Color(0xFF0E2340),
    secondary = Color(0xFF4A615B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD8E7E2),
    onSecondaryContainer = Color(0xFF18302A),
    tertiary = Color(0xFF6B5344),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3E2D8),
    onTertiaryContainer = Color(0xFF281910),
    background = Color(0xFFF6F4EF),
    onBackground = Color(0xFF1B1D21),
    surface = Color(0xFFF6F4EF),
    onSurface = Color(0xFF1B1D21),
    surfaceVariant = Color(0xFFE7E4DC),
    onSurfaceVariant = Color(0xFF5A5E66),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCFBF8),
    surfaceContainer = Color(0xFFEEECE5),
    surfaceContainerHigh = Color(0xFFE6E3DA),
    surfaceContainerHighest = Color(0xFFDEDAD0),
    outline = Color(0xFFC9C5BA),
    outlineVariant = Color(0xFFDFDCD3),
    error = Color(0xFFB83227),
    onError = Color(0xFFFFFFFF),
)

val WarmPaperDarkColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF9AC0EE),
    onPrimary = Color(0xFF0E2642),
    primaryContainer = Color(0xFF233D5E),
    onPrimaryContainer = Color(0xFFDCE9FA),
    secondary = Color(0xFFA7C9BF),
    onSecondary = Color(0xFF133029),
    secondaryContainer = Color(0xFF2B433D),
    onSecondaryContainer = Color(0xFFD8ECE6),
    tertiary = Color(0xFFDABEA9),
    onTertiary = Color(0xFF39261B),
    tertiaryContainer = Color(0xFF523C2F),
    onTertiaryContainer = Color(0xFFF5E4D8),
    background = Color(0xFF141518),
    onBackground = Color(0xFFEDEAE2),
    surface = Color(0xFF141518),
    onSurface = Color(0xFFEDEAE2),
    surfaceVariant = Color(0xFF2A2D33),
    onSurfaceVariant = Color(0xFFA7A9B0),
    surfaceContainerLowest = Color(0xFF0E0F12),
    surfaceContainerLow = Color(0xFF1C1E22),
    surfaceContainer = Color(0xFF22252A),
    surfaceContainerHigh = Color(0xFF2C3037),
    surfaceContainerHighest = Color(0xFF363B43),
    outline = Color(0xFF4B4E56),
    outlineVariant = Color(0xFF33363D),
    error = Color(0xFFFF8375),
    onError = Color(0xFF5E120C),
)

val WarmPaperLightSemanticColors = ExpenseTrackerSemanticColors(
    expense = Color(0xFFC23B2B),
    expenseContainer = Color(0xFFFBE7E5),
    onExpenseContainer = Color(0xFF7D1F15),
    income = Color(0xFF216E4E),
    incomeContainer = Color(0xFFE2F3EB),
    onIncomeContainer = Color(0xFF11442F),
)

val WarmPaperDarkSemanticColors = ExpenseTrackerSemanticColors(
    expense = Color(0xFFFF8375),
    expenseContainer = Color(0xFF4A201C),
    onExpenseContainer = Color(0xFFFFD6D1),
    income = Color(0xFF6CD4A0),
    incomeContainer = Color(0xFF173D2B),
    onIncomeContainer = Color(0xFFC8F3DC),
)

val FintechSlateLightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF0D6E6E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCBECEB),
    onPrimaryContainer = Color(0xFF043737),
    secondary = Color(0xFF3E5C76),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E6F4),
    onSecondaryContainer = Color(0xFF142B3F),
    tertiary = Color(0xFF535D7E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDDE3F8),
    onTertiaryContainer = Color(0xFF17203C),
    background = Color(0xFFF3F6F9),
    onBackground = Color(0xFF101828),
    surface = Color(0xFFF3F6F9),
    onSurface = Color(0xFF101828),
    surfaceVariant = Color(0xFFE1E8EE),
    onSurfaceVariant = Color(0xFF526071),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFCFE),
    surfaceContainer = Color(0xFFE8EEF3),
    surfaceContainerHigh = Color(0xFFDDE5EC),
    surfaceContainerHighest = Color(0xFFD2DCE5),
    outline = Color(0xFFB8C4D0),
    outlineVariant = Color(0xFFD4DEE7),
    error = Color(0xFFC62828),
    onError = Color(0xFFFFFFFF),
)

val FintechSlateDarkColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF6BD4D1),
    onPrimary = Color(0xFF023636),
    primaryContainer = Color(0xFF124D4D),
    onPrimaryContainer = Color(0xFFCBECEB),
    secondary = Color(0xFF9FC1DF),
    onSecondary = Color(0xFF132D42),
    secondaryContainer = Color(0xFF253E54),
    onSecondaryContainer = Color(0xFFD7E6F4),
    tertiary = Color(0xFFB8C3EB),
    onTertiary = Color(0xFF222B4B),
    tertiaryContainer = Color(0xFF394364),
    onTertiaryContainer = Color(0xFFDDE3F8),
    background = Color(0xFF0F1419),
    onBackground = Color(0xFFE8EEF4),
    surface = Color(0xFF0F1419),
    onSurface = Color(0xFFE8EEF4),
    surfaceVariant = Color(0xFF242F3B),
    onSurfaceVariant = Color(0xFF9AA8B8),
    surfaceContainerLowest = Color(0xFF0A0E12),
    surfaceContainerLow = Color(0xFF171E26),
    surfaceContainer = Color(0xFF1E2731),
    surfaceContainerHigh = Color(0xFF27323F),
    surfaceContainerHighest = Color(0xFF313E4D),
    outline = Color(0xFF475666),
    outlineVariant = Color(0xFF2F3C4A),
    error = Color(0xFFFF7A85),
    onError = Color(0xFF640D16),
)

val FintechSlateLightSemanticColors = ExpenseTrackerSemanticColors(
    expense = Color(0xFFD12D3A),
    expenseContainer = Color(0xFFFCE6E8),
    onExpenseContainer = Color(0xFF821620),
    income = Color(0xFF0F7A53),
    incomeContainer = Color(0xFFDDF4EA),
    onIncomeContainer = Color(0xFF084B32),
)

val FintechSlateDarkSemanticColors = ExpenseTrackerSemanticColors(
    expense = Color(0xFFFF7A85),
    expenseContainer = Color(0xFF4A1B21),
    onExpenseContainer = Color(0xFFFFD5D8),
    income = Color(0xFF56D8A4),
    incomeContainer = Color(0xFF113F2E),
    onIncomeContainer = Color(0xFFC5F4DF),
)

fun palettePreviewColors(
    palette: AppColorPalette,
    darkTheme: Boolean,
): PalettePreviewColors = when (palette) {
    AppColorPalette.WARM_PAPER -> {
        val scheme = if (darkTheme) WarmPaperDarkColorScheme else WarmPaperLightColorScheme
        val semantic = if (darkTheme) WarmPaperDarkSemanticColors else WarmPaperLightSemanticColors
        PalettePreviewColors(
            primary = scheme.primary,
            expense = semantic.expense,
            income = semantic.income,
        )
    }

    AppColorPalette.FINTECH_SLATE,
    AppColorPalette.DYNAMIC,
    -> {
        val scheme = if (darkTheme) FintechSlateDarkColorScheme else FintechSlateLightColorScheme
        dynamicPalettePreviewColors(
            primary = scheme.primary,
            darkTheme = darkTheme,
        )
    }
}

fun dynamicPalettePreviewColors(
    primary: Color,
    darkTheme: Boolean,
): PalettePreviewColors {
    val semantic = if (darkTheme) FintechSlateDarkSemanticColors else FintechSlateLightSemanticColors
    return PalettePreviewColors(
        primary = primary,
        expense = semantic.expense,
        income = semantic.income,
    )
}
