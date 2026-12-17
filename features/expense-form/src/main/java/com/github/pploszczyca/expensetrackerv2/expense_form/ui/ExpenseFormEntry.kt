package com.github.pploszczyca.expensetrackerv2.expense_form.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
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
                            contentDescription = stringResource(id = R.string.delete_expense_content_description),
                            onActionClicked = viewModel::onDeleteButtonClicked,
                            modifier = Modifier.testTag(TestTags.FORM_DELETE_BUTTON),
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) {
        Box(
            modifier = Modifier
                .padding(it)
                .consumeWindowInsets(it),
        ) {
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
                        onToggleType = viewModel::onToggleType,
                        onPresetSelected = viewModel::onPresetSelected,
                        onSaveAndAddAnotherClicked = viewModel::onSaveAndAddAnotherClicked,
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
    val validationErrorMessage = stringResource(id = R.string.expense_form_data_incorrect)
    val saveErrorMessage = stringResource(id = R.string.expense_form_save_error)
    val addedConfirmationMessage = stringResource(id = R.string.expense_form_added_confirmation)
    LaunchedEffect(
        routeAction,
        snackBarHostState,
        validationErrorMessage,
        saveErrorMessage,
        addedConfirmationMessage,
    ) {
        routeAction
            .collectLatest {
                when (it) {
                    ExpenseFormViewModel.RouteAction.ShowSnackBar ->
                        snackBarHostState.showSnackbar(validationErrorMessage)

                    ExpenseFormViewModel.RouteAction.ShowSaveError ->
                        snackBarHostState.showSnackbar(saveErrorMessage)

                    ExpenseFormViewModel.RouteAction.ShowAddedConfirmation ->
                        snackBarHostState.showSnackbar(addedConfirmationMessage)
                }
            }
    }
}
