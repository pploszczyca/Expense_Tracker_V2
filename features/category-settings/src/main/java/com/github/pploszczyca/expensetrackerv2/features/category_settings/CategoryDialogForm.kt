package com.github.pploszczyca.expensetrackerv2.features.category_settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.github.pploszczyca.expensetrackerv2.common.common_ui.R as CommonUiR
import com.github.pploszczyca.expensetrackerv2.common_ui.dialog.Dialog
import com.github.pploszczyca.expensetrackerv2.common_ui.expense_form_text_field.ExpenseFormTextField
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags

@Composable
fun CategoryDialogForm(
    isDialogVisible: Boolean,
    title: String,
    categoryName: String,
    confirmButtonText: String,
    isNameError: Boolean = false,
    onNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(
        isDialogVisible = isDialogVisible,
        title = title,
        text = {
            ExpenseFormTextField(
                value = categoryName,
                modifier = Modifier.testTag(TestTags.CATEGORY_NAME_INPUT),
                onValueChange = onNameChange,
                label = stringResource(id = R.string.name),
                focusOnLoad = isDialogVisible,
                isError = isNameError,
                supportingText = if (isNameError) {
                    stringResource(id = R.string.category_name_error)
                } else {
                    null
                },
            )
        },
        confirmButtonText = confirmButtonText,
        dismissButtonText = stringResource(id = CommonUiR.string.cancel),
        onDismiss = onDismiss,
        onConfirm = onConfirm,
    )
}
