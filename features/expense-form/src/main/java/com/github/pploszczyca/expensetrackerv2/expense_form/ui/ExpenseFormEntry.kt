package com.github.pploszczyca.expensetrackerv2.expense_form.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.github.pploszczyca.expensetrackerv2.common_ui.bar.TopAppBarAction
import com.github.pploszczyca.expensetrackerv2.common_ui.bar.TopAppBarWithBack
import com.github.pploszczyca.expensetrackerv2.common_ui.progress_indicator.ProgressIndicator
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.expense_form.view_model.ExpenseFormViewModel
import com.github.pploszczyca.expensetrackerv2.features.expense_form.R
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ExpenseFormEntry(
    viewModel: ExpenseFormViewModel,
) {
    val viewState by viewModel.viewState.collectAsState()
    val snackBarHostState = remember(::SnackbarHostState)

    HandleRouteActions(
        routeAction = viewModel.routeActions,
        snackBarHostState = snackBarHostState,
    )

    Scaffold(
        topBar = {
            TopAppBarWithBack(
                title = stringResource(
                    id = if (viewState.shouldShowDeleteButton) R.string.edit_expense_form else R.string.expense_form
                ),
                onBackClicked = viewModel::onBackClicked,
                actions = {
                    if (viewState.shouldShowDeleteButton) {
                        TopAppBarAction(
                            iconImage = Icons.Default.Delete,
                            contentDescription = "Delete Expense",
                            onActionClicked = viewModel::onDeleteButtonClicked,
                            modifier = Modifier.testTag(TestTags.FORM_DELETE_BUTTON),
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) {
        Box(modifier = Modifier.padding(it)) {
            when (viewState.isLoading) {
                true -> ProgressIndicator()
                false -> {
                    DeleteExpenseDialog(
                        viewState = viewState,
                        onDismissDeleteDialog = viewModel::onDismissDeleteDialog,
                        onConfirmDeleteDialog = viewModel::onDeleteConfirmed,
                    )
                    ExpenseForm(
                        viewState = viewState,
                        onTitleChanged = viewModel::onTitleChanged,
                        onPriceChanged = viewModel::onPriceChanged,
                        onCategoryChanged = viewModel::onCategoryChanged,
                        onDateChanged = viewModel::onDateChanged,
                        onPlaceNameChanged = viewModel::onPlaceNameChanged,
                        onDescriptionChanged = viewModel::onDescriptionChanged,
                        onSubmitButtonClicked = viewModel::onSubmitButtonClicked,
                        onIncomeValueChanged = viewModel::onIncomeValueChanged,
                        onOutgoValueChanged = viewModel::onOutgoValueChanged,
                    )
                }
            }
        }
    }
}

@Composable
private fun HandleRouteActions(
    routeAction: SharedFlow<ExpenseFormViewModel.RouteAction>,
    snackBarHostState: SnackbarHostState,
) {
    val errorMessage = stringResource(id = R.string.expense_form_data_incorrect)
    LaunchedEffect(Unit) {
        routeAction
            .collectLatest {
                when (it) {
                    ExpenseFormViewModel.RouteAction.ShowSnackBar ->
                        snackBarHostState.showSnackbar(errorMessage)
                }
            }
    }
}
