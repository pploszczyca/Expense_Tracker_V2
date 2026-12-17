package com.github.pploszczyca.expensetrackerv2.features.category_settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.pploszczyca.expensetrackerv2.common_ui.bar.TopAppBarWithBack
import com.github.pploszczyca.expensetrackerv2.common_ui.icons.AppIcons
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.domain.Category

@Composable
fun CategorySettings(viewModel: CategorySettingsViewModel) {
    val categories by viewModel.categories.collectAsState(initial = emptyList())

    val isDialogFormVisible by viewModel.isDialogFormVisible
    val isDeleteDialogFormVisible by viewModel.isDeleteDialogFormVisible

    Scaffold(
        topBar = {
            TopAppBarWithBack(
                title = stringResource(id = R.string.drawer_type_of_expense_settings),
                onBackClicked = {
                    viewModel.onEvent(CategorySettingsEvent.OnBackButtonClicked)
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(CategorySettingsEvent.OpenFormDialog()) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag(TestTags.CATEGORY_ADD_FAB),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(id = R.string.add_icon))
            }
        },
        content = { paddingValues ->
            if (categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(32.dp)
                        .testTag(TestTags.CATEGORY_EMPTY_STATE),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = AppIcons.Category,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(id = R.string.empty_categories_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(id = R.string.empty_categories_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    items(
                        items = categories,
                        key = { it.id.toString() },
                    ) { categoryItem: Category ->
                        CategoryCard(
                            category = categoryItem,
                            onUpdateButtonClick = {
                                it.let(CategorySettingsEvent::OpenFormDialog).let(viewModel::onEvent)
                            },
                            onDeleteButtonClick = {
                                it.let(CategorySettingsEvent::OpenDeleteDialog).let(viewModel::onEvent)
                            },
                        )
                    }
                }
            }

            val categoryName by viewModel.name
            val isNameError by viewModel.isNameError
            val isNewCategory = viewModel.isThisNewCategory()
            CategoryDialogForm(
                isDialogVisible = isDialogFormVisible,
                title = stringResource(
                    id = if (isNewCategory) R.string.type_of_expense_form_title else R.string.edit_category_form_title
                ),
                categoryName = categoryName,
                confirmButtonText = stringResource(
                    id = if (isNewCategory) R.string.add else R.string.save
                ),
                isNameError = isNameError,
                onNameChange = { viewModel.onEvent(CategorySettingsEvent.NameChange(it)) },
                onDismiss = { viewModel.onEvent(CategorySettingsEvent.CloseFormDialog) },
                onConfirm = { viewModel.onEvent(CategorySettingsEvent.DialogFormSubmit) },
            )

            CategoryDeleteDialog(
                isDialogVisible = isDeleteDialogFormVisible,
                onDismiss = { viewModel.onEvent(CategorySettingsEvent.CloseDeleteDialog) },
                onConfirm = { viewModel.onEvent(CategorySettingsEvent.DeleteDialogSubmit) },
            )
        },
    )
}
