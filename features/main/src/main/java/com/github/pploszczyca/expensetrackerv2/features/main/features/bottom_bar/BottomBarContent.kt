package com.github.pploszczyca.expensetrackerv2.features.main.features.bottom_bar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.github.pploszczyca.expensetrackerv2.common_ui.icons.AppIcons
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.features.main.R

@Composable
fun BottomBarContent(
    onSearchClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    floatingActionButton: @Composable (() -> Unit)? = null,
) {
    BottomAppBar(
        actions = {
            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.testTag(TestTags.MAIN_SEARCH_BUTTON),
            ) {
                Icon(
                    Icons.Filled.Search,
                    contentDescription = stringResource(id = R.string.search_icon),
                )
            }

            IconButton(
                onClick = onStatisticsClick,
                modifier = Modifier.testTag(TestTags.MAIN_STATISTICS_BUTTON),
            ) {
                Icon(
                    AppIcons.BarChart,
                    contentDescription = stringResource(id = R.string.expense_statistics_app_bar_title),
                )
            }

            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag(TestTags.MAIN_SETTINGS_BUTTON),
            ) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = stringResource(id = R.string.settings_icon),
                )
            }
        },
        floatingActionButton = floatingActionButton,
    )
}
