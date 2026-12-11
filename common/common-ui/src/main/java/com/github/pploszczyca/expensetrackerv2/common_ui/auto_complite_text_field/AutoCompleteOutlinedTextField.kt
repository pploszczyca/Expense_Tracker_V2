package com.github.pploszczyca.expensetrackerv2.common_ui.auto_complite_text_field

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.github.pploszczyca.expensetrackerv2.common_ui.expense_form_text_field.ExpenseFormTextField
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags

internal const val DEFAULT_MAX_SUGGESTIONS = 6

internal fun filterAutoCompleteSuggestions(
    suggestionsInput: List<String>,
    query: String,
    isDropdownVisible: Boolean,
    maxSuggestions: Int = DEFAULT_MAX_SUGGESTIONS,
): List<String> {
    if (!isDropdownVisible || query.isBlank() || maxSuggestions <= 0) return emptyList()
    return suggestionsInput
        .asSequence()
        .filter { it.contains(query, ignoreCase = true) && !it.equals(query, ignoreCase = true) }
        .take(maxSuggestions)
        .toList()
}

@Composable
fun AutoCompleteOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    label: String = "",
    suggestionsInput: List<String> = emptyList(),
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
    focusOnLoad: Boolean = false,
    isError: Boolean = false,
    supportingText: String? = null,
    textFieldModifier: Modifier = Modifier,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester? = null,
) {
    var shouldShowDropdown by remember { mutableStateOf(false) }
    val suggestions = remember(value, shouldShowDropdown, suggestionsInput) {
        filterAutoCompleteSuggestions(suggestionsInput, value, shouldShowDropdown)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        ExpenseFormTextField(
            value = value,
            onValueChange = {
                shouldShowDropdown = true
                onValueChange(it)
            },
            icon = icon,
            label = label,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            focusOnLoad = focusOnLoad,
            focusRequester = focusRequester,
            isError = isError,
            supportingText = supportingText,
            modifier = textFieldModifier
                .onFocusChanged {
                    shouldShowDropdown = it.isFocused
                }
        )

        DropdownMenu(
            expanded = (shouldShowDropdown && value.isNotEmpty() && suggestions.isNotEmpty()),
            onDismissRequest = { shouldShowDropdown = false },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 200.dp),
            properties = PopupProperties(focusable = false)
        ) {
            suggestions.forEach { suggestedText ->
                DropdownMenuItem(
                    onClick = {
                        onValueChange(suggestedText)
                        shouldShowDropdown = false
                    },
                    text = { Text(text = suggestedText) },
                    modifier = Modifier.testTag(TestTags.autoCompleteSuggestion(suggestedText)),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AutoCompleteOutlinedTextFieldPreview() {
    AutoCompleteOutlinedTextField(
        value = "My Title",
        onValueChange = {},
        icon = Icons.Default.Title,
        label = "Title",
        suggestionsInput = listOf("Test")
    )
}