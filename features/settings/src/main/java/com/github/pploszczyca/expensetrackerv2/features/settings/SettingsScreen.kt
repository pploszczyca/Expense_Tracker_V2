package com.github.pploszczyca.expensetrackerv2.features.settings

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.pploszczyca.expensetrackerv2.common_ui.bar.TopAppBarWithBack
import com.github.pploszczyca.expensetrackerv2.common_ui.icons.AppIcons
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppColorPalette
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppThemeMode
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerV2Theme
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.PalettePreviewColors
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ThemeConfig
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.dynamicPalettePreviewColors
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.palettePreviewColors

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
) {
    val themeConfig by viewModel.themeConfig.collectAsState()

    SettingsContent(
        themeConfig = themeConfig,
        isDynamicColorAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
        onThemeModeSelected = viewModel::onThemeModeSelected,
        onColorPaletteSelected = viewModel::onColorPaletteSelected,
        onCategoriesClicked = viewModel::onCategoriesClicked,
        onBackClicked = viewModel::onBackClicked,
    )
}

@Composable
internal fun SettingsContent(
    themeConfig: ThemeConfig,
    isDynamicColorAvailable: Boolean,
    onThemeModeSelected: (AppThemeMode) -> Unit,
    onColorPaletteSelected: (AppColorPalette) -> Unit,
    onCategoriesClicked: () -> Unit,
    onBackClicked: () -> Unit,
) {
    val isDarkPreview = when (themeConfig.mode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    Scaffold(
        topBar = {
            TopAppBarWithBack(
                title = stringResource(id = R.string.settings_title),
                onBackClicked = onBackClicked,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            SectionBlock(title = stringResource(id = R.string.settings_section_general)) {
                Surface(
                    onClick = onCategoriesClicked,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestTags.SETTINGS_CATEGORIES_ITEM),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = AppIcons.Category,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.settings_categories_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = stringResource(id = R.string.settings_categories_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            SectionBlock(title = stringResource(id = R.string.settings_section_appearance)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(id = R.string.settings_theme_mode_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    val modes = AppThemeMode.entries
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        modes.forEachIndexed { index, mode ->
                            val selected = themeConfig.mode == mode
                            SegmentedButton(
                                selected = selected,
                                onClick = { onThemeModeSelected(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = modes.size,
                                ),
                                modifier = Modifier.testTag(TestTags.settingsThemeMode(mode.name)),
                            ) {
                                Text(text = stringResource(id = mode.labelRes()))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(id = R.string.settings_palette_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    val availablePalettes = buildList {
                        add(AppColorPalette.WARM_PAPER)
                        add(AppColorPalette.FINTECH_SLATE)
                        if (isDynamicColorAvailable) {
                            add(AppColorPalette.DYNAMIC)
                        }
                    }

                    val context = LocalContext.current
                    availablePalettes.forEach { palette ->
                        val preview = if (
                            palette == AppColorPalette.DYNAMIC &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                        ) {
                            val dynamicScheme = if (isDarkPreview) {
                                dynamicDarkColorScheme(context)
                            } else {
                                dynamicLightColorScheme(context)
                            }
                            dynamicPalettePreviewColors(
                                primary = dynamicScheme.primary,
                                darkTheme = isDarkPreview,
                            )
                        } else {
                            palettePreviewColors(palette, isDarkPreview)
                        }

                        PaletteOptionCard(
                            palette = palette,
                            preview = preview,
                            isSelected = themeConfig.palette == palette,
                            onClick = { onColorPaletteSelected(palette) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionBlock(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
        content()
    }
}

@Composable
private fun PaletteOptionCard(
    palette: AppColorPalette,
    preview: PalettePreviewColors,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { selected = isSelected }
            .testTag(TestTags.settingsPalette(palette.name)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SwatchDot(color = preview.primary)
                SwatchDot(color = preview.income)
                SwatchDot(color = preview.expense)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = palette.titleRes()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(id = palette.subtitleRes()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun SwatchDot(color: Color) {
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(color),
    )
}

private fun AppThemeMode.labelRes(): Int = when (this) {
    AppThemeMode.SYSTEM -> R.string.settings_theme_mode_system
    AppThemeMode.LIGHT -> R.string.settings_theme_mode_light
    AppThemeMode.DARK -> R.string.settings_theme_mode_dark
}

private fun AppColorPalette.titleRes(): Int = when (this) {
    AppColorPalette.WARM_PAPER -> R.string.settings_palette_warm_paper_title
    AppColorPalette.FINTECH_SLATE -> R.string.settings_palette_fintech_slate_title
    AppColorPalette.DYNAMIC -> R.string.settings_palette_dynamic_title
}

private fun AppColorPalette.subtitleRes(): Int = when (this) {
    AppColorPalette.WARM_PAPER -> R.string.settings_palette_warm_paper_subtitle
    AppColorPalette.FINTECH_SLATE -> R.string.settings_palette_fintech_slate_subtitle
    AppColorPalette.DYNAMIC -> R.string.settings_palette_dynamic_subtitle
}

@Preview
@Composable
private fun SettingsContentPreview() {
    ExpenseTrackerV2Theme {
        SettingsContent(
            themeConfig = ThemeConfig(),
            isDynamicColorAvailable = true,
            onThemeModeSelected = {},
            onColorPaletteSelected = {},
            onCategoriesClicked = {},
            onBackClicked = {},
        )
    }
}
