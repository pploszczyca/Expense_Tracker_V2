package com.github.pploszczyca.expensetrackerv2.features.main.features.list

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerTheme
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerV2Theme
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.features.main.R
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpensesList(
    viewState: ExpenseListViewModel.ViewState,
    onEditExpenseButtonClicked: (Expense) -> Unit,
) {
    if (viewState.filteredDailyExpenses.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .testTag(TestTags.MAIN_EMPTY_STATE),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(id = R.string.empty_expenses_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.empty_expenses_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier.testTag(TestTags.MAIN_EXPENSE_LIST),
    ) {
        viewState.filteredDailyExpenses.forEach { dailyExpense ->
            stickyHeader(key = "header_${dailyExpense.date}") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = dailyExpense.date,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    val semanticColors = ExpenseTrackerTheme.colors
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (dailyExpense.hasOutgo) {
                            Text(
                                text = "-${dailyExpense.totalOutgo}",
                                style = MaterialTheme.typography.labelLarge,
                                color = semanticColors.expense,
                            )
                        }
                        if (dailyExpense.hasIncome) {
                            Text(
                                text = "+${dailyExpense.totalIncome}",
                                style = MaterialTheme.typography.labelLarge,
                                color = semanticColors.income,
                            )
                        }
                    }
                }
            }

            item(key = "day_${dailyExpense.date}") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                ) {
                    Column {
                        dailyExpense.expenses.forEachIndexed { index, expense ->
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                )
                            }
                            ExpenseCard(
                                expense = expense,
                                onEditExpenseButtonClicked = onEditExpenseButtonClicked,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Preview(name = "Light Mode", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ExpensesListPreview() {
    ExpenseTrackerV2Theme {
        ExpensesList(
            viewState = ExpenseListViewModel.ViewState(
                dailyExpenses = listOf(
                    ExpenseListViewModel.ViewState.DailyExpense(
                        date = "Today",
                        expenses = listOf(
                            Expense.new(
                                title = "Expense title",
                                price = Price.of(50.toBigDecimal()),
                                date = ExpenseDate.of(LocalDate.now()),
                                description = "Some description",
                                place = "Place",
                                type = Expense.Type.Outgo,
                                category = Category.new(
                                    name = "Category name",
                                ),
                            ),
                            Expense.new(
                                title = "Expense title",
                                price = Price.of(50.toBigDecimal()),
                                date = ExpenseDate.of(LocalDate.now()),
                                description = "Some description",
                                place = "Place",
                                type = Expense.Type.Income,
                                category = Category.new(
                                    name = "Category name",
                                ),
                            ),
                        ),
                        totalIncome = Price.of("50.00"),
                        totalOutgo = Price.of("50.00"),
                    ),
                ),
            ),
            onEditExpenseButtonClicked = {},
        )
    }
}
