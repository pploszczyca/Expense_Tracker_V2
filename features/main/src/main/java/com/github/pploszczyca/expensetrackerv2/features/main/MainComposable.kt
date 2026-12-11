package com.github.pploszczyca.expensetrackerv2.features.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.github.pploszczyca.expensetrackerv2.common_ui.bar.SearchTopAppBar
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.features.main.features.bottom_bar.BottomBarContent

@Composable
fun MainComposable(
    viewModel: MainViewModel,
) {
    val mainViewState by viewModel.viewState.collectAsState()

    Scaffold(
        topBar = {
            AnimatedVisibility(visible = mainViewState.topBarVisible) {
                SearchTopAppBar(
                    searchedValue = mainViewState.searchedTitle,
                    onTrailingIconClick = { viewModel.onEvent(MainEvent.OnTopBarTrailingIconClick) },
                    onValueChange = { viewModel.onEvent(MainEvent.SearchedTitleChange(it)) },
                )
            }
        },
        bottomBar = {
            BottomBarContent(
                onSearchClick = { viewModel.onEvent(MainEvent.OnSearchButtonClicked) },
                onStatisticsClick = { viewModel.onEvent(MainEvent.OnStatisticsItemClicked) },
                onSettingsClick = { viewModel.onEvent(MainEvent.OnSettingsItemClicked) },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = { viewModel.onEvent(MainEvent.OnAddNewExpenseButtonClicked) },
                        modifier = Modifier.testTag(TestTags.MAIN_ADD_EXPENSE_FAB),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = stringResource(id = R.string.add_icon),
                        )
                    }
                },
            )
        },
        floatingActionButtonPosition = FabPosition.End,
        content = { innerPadding ->
            MainContent(
                innerPadding = innerPadding,
                mainViewStateFlow = viewModel.viewState,
                onBalanceCardClick = { viewModel.onEvent(MainEvent.OnStatisticsItemClicked) },
            )
        },
    )
}
