package com.github.pploszczyca.expensetrackerv2.expense_form.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.pploszczyca.expensetrackerv2.common_ui.auto_complite_text_field.AutoCompleteOutlinedTextField
import com.github.pploszczyca.expensetrackerv2.common_ui.calendar_field.CalendarDialogField
import com.github.pploszczyca.expensetrackerv2.common_ui.expense_form_text_field.ExpenseFormTextField
import com.github.pploszczyca.expensetrackerv2.common_ui.icons.AppIcons
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerTheme
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerV2Theme
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.ExpensePreset
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.expense_form.view_model.ExpenseFormViewModel
import com.github.pploszczyca.expensetrackerv2.features.expense_form.R
import java.math.BigDecimal
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExpenseForm(
    viewState: ExpenseFormViewModel.ViewState,
    onTitleChanged: (title: String) -> Unit = {},
    onPriceChanged: (price: String) -> Unit = {},
    onCategoryChanged: (categoryId: Id) -> Unit = {},
    onDateChanged: (date: ExpenseDate) -> Unit = {},
    onPlaceNameChanged: (placeName: String) -> Unit = {},
    onDescriptionChanged: (description: String) -> Unit = {},
    onSubmitButtonClicked: () -> Unit = {},
    onToggleType: () -> Unit = {},
    onPresetSelected: (ExpensePreset) -> Unit = {},
    onSaveAndAddAnotherClicked: () -> Unit = {},
) {
    var hasAttemptedSubmit by rememberSaveable { mutableStateOf(false) }
    val isTitleInvalid = hasAttemptedSubmit && viewState.title.isBlank() && viewState.chosenCategoryId == null
    val isPriceInvalid = hasAttemptedSubmit && viewState.price.amount <= BigDecimal.ZERO

    val priceFocusRequester = remember { FocusRequester() }
    val titleFocusRequester = remember { FocusRequester() }
    val descriptionFocusRequester = remember { FocusRequester() }
    val submitAction = {
        hasAttemptedSubmit = true
        onSubmitButtonClicked()
    }
    val saveAndAddAnotherAction = {
        hasAttemptedSubmit = true
        onSaveAndAddAnotherClicked()
    }

    val todayDate = ExpenseDate.now()
    val yesterdayDate = ExpenseDate.of(LocalDate.now().minusDays(1))
    val hasDetailsContent = viewState.placeName != null ||
        viewState.description != null ||
        (viewState.date != todayDate && viewState.date != yesterdayDate)
    var isDetailsExpanded by rememberSaveable { mutableStateOf(hasDetailsContent) }
    LaunchedEffect(hasDetailsContent) {
        if (hasDetailsContent) {
            isDetailsExpanded = true
        }
    }
    var handledResetCount by rememberSaveable { mutableIntStateOf(viewState.formResetCount) }
    LaunchedEffect(viewState.formResetCount) {
        if (viewState.formResetCount > handledResetCount) {
            handledResetCount = viewState.formResetCount
            hasAttemptedSubmit = false
            isDetailsExpanded = false
            priceFocusRequester.requestFocus()
        }
    }
    val semanticColors = ExpenseTrackerTheme.colors
    val amountColor = if (viewState.type == Expense.Type.Outgo) semanticColors.expense else semanticColors.income

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!viewState.shouldShowDeleteButton && viewState.quickPresets.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(id = R.string.expense_form_quick_presets),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(TestTags.FORM_PRESETS_ROW),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = viewState.quickPresets,
                            key = { "${it.title}_${it.type}" },
                        ) { preset ->
                            AssistChip(
                                modifier = Modifier.testTag(TestTags.formPresetChip(preset.title)),
                                onClick = { onPresetSelected(preset) },
                                label = { Text("${preset.title} · ${preset.price}") },
                            )
                        }
                    }
                }
            }

            // 1. Quick Entry Card: Amount + Type Toggle Pill + Title + Category Chips
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(id = R.string.expense_form_type),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val isIncome = viewState.type == Expense.Type.Income
                        FilterChip(
                            selected = isIncome,
                            onClick = onToggleType,
                            modifier = Modifier.testTag(TestTags.FORM_TYPE_TOGGLE),
                            label = {
                                Text(
                                    text = stringResource(
                                        id = if (isIncome) R.string.expense_type_income else R.string.expense_type_outgo
                                    ),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = semanticColors.expenseContainer,
                                labelColor = semanticColors.onExpenseContainer,
                                selectedContainerColor = semanticColors.incomeContainer,
                                selectedLabelColor = semanticColors.onIncomeContainer,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isIncome,
                                borderColor = semanticColors.expense.copy(alpha = 0.45f),
                                selectedBorderColor = semanticColors.income.copy(alpha = 0.65f),
                            ),
                        )
                    }

                    ExpenseFormTextField(
                        value = viewState.priceInput,
                        placeholder = "0.00",
                        focusOnLoad = viewState.shouldOpenKeyboard,
                        focusRequester = priceFocusRequester,
                        modifier = Modifier.testTag(TestTags.FORM_PRICE_INPUT),
                        onValueChange = onPriceChanged,
                        icon = AppIcons.Payments,
                        label = stringResource(id = R.string.expense_form_price),
                        isError = isPriceInvalid,
                        supportingText = if (isPriceInvalid) stringResource(id = R.string.expense_form_price_error) else null,
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = amountColor,
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { titleFocusRequester.requestFocus() }
                        ),
                    )

                    AutoCompleteOutlinedTextField(
                        value = viewState.title,
                        onValueChange = onTitleChanged,
                        icon = AppIcons.Title,
                        label = stringResource(
                            id = if (viewState.chosenCategoryId != null) {
                                R.string.expense_form_title_optional
                            } else {
                                R.string.expense_form_title
                            }
                        ),
                        suggestionsInput = viewState.previousTitles,
                        focusRequester = titleFocusRequester,
                        focusOnLoad = false,
                        isError = isTitleInvalid,
                        supportingText = if (isTitleInvalid) stringResource(id = R.string.expense_form_title_error) else null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done,
                            capitalization = KeyboardCapitalization.Words,
                            autoCorrectEnabled = true,
                            showKeyboardOnFocus = true,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { submitAction() }
                        ),
                        textFieldModifier = Modifier.testTag(TestTags.FORM_TITLE_INPUT),
                    )

                    if (viewState.categories.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(id = R.string.expense_form_category),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
                        )
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            viewState.categories.forEach { category ->
                                FilterChip(
                                    selected = category.isSelected,
                                    onClick = { onCategoryChanged(category.id) },
                                    modifier = Modifier.testTag(TestTags.formCategoryChip(category.name)),
                                    label = { Text(text = category.name) },
                                    leadingIcon = if (category.isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(FilterChipDefaults.IconSize)
                                            )
                                        }
                                    } else null,
                                )
                            }
                        }
                    }
                }
            }

            // 2. Quick Date Chips + Collapsible Details
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = { isDetailsExpanded = !isDetailsExpanded },
                            modifier = Modifier.testTag(TestTags.FORM_DETAILS_TOGGLE),
                        ) {
                            Text(
                                text = stringResource(id = R.string.expense_form_more_details),
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (isDetailsExpanded) {
                                    Icons.Default.KeyboardArrowUp
                                } else {
                                    Icons.Default.KeyboardArrowDown
                                },
                                contentDescription = null,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = viewState.date == todayDate,
                                onClick = { onDateChanged(todayDate) },
                                modifier = Modifier.testTag(TestTags.FORM_DATE_TODAY),
                                label = {
                                    Text(
                                        text = stringResource(id = R.string.date_today),
                                        maxLines = 1,
                                    )
                                },
                            )
                            FilterChip(
                                selected = viewState.date == yesterdayDate,
                                onClick = { onDateChanged(yesterdayDate) },
                                modifier = Modifier.testTag(TestTags.FORM_DATE_YESTERDAY),
                                label = {
                                    Text(
                                        text = stringResource(id = R.string.date_yesterday),
                                        maxLines = 1,
                                    )
                                },
                            )
                        }
                    }

                    AnimatedVisibility(visible = isDetailsExpanded) {
                        Column {
                            CalendarDialogField(
                                date = viewState.date.toString(),
                                label = stringResource(id = R.string.expense_form_date),
                                onDatePickerPick = {
                                    onDateChanged(ExpenseDate.of(it))
                                }
                            )

                            AutoCompleteOutlinedTextField(
                                value = viewState.placeName.orEmpty(),
                                onValueChange = onPlaceNameChanged,
                                icon = Icons.Default.Place,
                                label = stringResource(id = R.string.expense_form_place),
                                suggestionsInput = viewState.previousPlaceNames,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next,
                                    capitalization = KeyboardCapitalization.Words,
                                    autoCorrectEnabled = true,
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { descriptionFocusRequester.requestFocus() }
                                ),
                                textFieldModifier = Modifier.testTag(TestTags.FORM_PLACE_INPUT),
                            )

                            ExpenseFormTextField(
                                value = viewState.description.orEmpty(),
                                modifier = Modifier.testTag(TestTags.FORM_DESCRIPTION_INPUT),
                                onValueChange = onDescriptionChanged,
                                icon = AppIcons.Message,
                                label = stringResource(id = R.string.expense_form_description),
                                singleLine = false,
                                minLines = 2,
                                focusRequester = descriptionFocusRequester,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Done,
                                    autoCorrectEnabled = true,
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { submitAction() }
                                ),
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider()
        Surface(tonalElevation = 3.dp) {
            if (!viewState.shouldShowDeleteButton) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = saveAndAddAnotherAction,
                        enabled = !viewState.isSaving,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag(TestTags.FORM_SAVE_AND_ADD_ANOTHER_BUTTON),
                    ) {
                        Text(
                            text = stringResource(id = R.string.save_and_add_another),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Button(
                        onClick = submitAction,
                        enabled = !viewState.isSaving,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag(TestTags.FORM_SUBMIT_BUTTON),
                    ) {
                        SubmitButtonContent(viewState = viewState)
                    }
                }
            } else {
                Button(
                    onClick = submitAction,
                    enabled = !viewState.isSaving,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(54.dp)
                        .testTag(TestTags.FORM_SUBMIT_BUTTON),
                ) {
                    SubmitButtonContent(viewState = viewState)
                }
            }
        }
    }
}

@Composable
private fun SubmitButtonContent(viewState: ExpenseFormViewModel.ViewState) {
    if (viewState.isSaving) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
        )
    } else {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(id = viewState.submitButtonText),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseFormPreview() {
    val categories = listOf(
        ExpenseFormViewModel.ViewState.Category(id = Id.NO_ID, name = "Some Category"),
        ExpenseFormViewModel.ViewState.Category(id = Id.NO_ID, name = "Shopping"),
    )

    val viewState = ExpenseFormViewModel.ViewState(
        title = "Example title",
        price = Price.of("123.45"),
        priceInput = "123.45",
        chosenCategoryId = null,
        date = ExpenseDate.now(),
        placeName = "Biedronka",
        description = "Some description",
        previousTitles = emptyList(),
        previousPlaceNames = listOf("My Biedronka", "Super Biedronka"),
        categories = categories,
        submitButtonText = R.string.add
    )

    ExpenseTrackerV2Theme {
        ExpenseForm(
            viewState = viewState,
        )
    }
}
