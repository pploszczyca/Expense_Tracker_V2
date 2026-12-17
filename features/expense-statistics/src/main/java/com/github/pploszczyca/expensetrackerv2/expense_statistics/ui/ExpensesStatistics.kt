package com.github.pploszczyca.expensetrackerv2.expense_statistics.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.pploszczyca.expensetrackerv2.common_ui.bar.TopAppBarWithBack
import com.github.pploszczyca.expensetrackerv2.common_ui.calendar_field.CalendarDialogField
import com.github.pploszczyca.expensetrackerv2.common_ui.icons.AppIcons
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerTheme
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.domain.sumOf
import com.github.pploszczyca.expensetrackerv2.domain.total
import com.github.pploszczyca.expensetrackerv2.domain.totalIncome
import com.github.pploszczyca.expensetrackerv2.domain.totalOutgo
import com.github.pploszczyca.expensetrackerv2.expense_statistics.view_model.DateRangePreset
import com.github.pploszczyca.expensetrackerv2.expense_statistics.view_model.ExpensesStatisticsViewModel
import com.github.pploszczyca.expensetrackerv2.features.expense_statistics.R
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ExpensesStatistics(
    viewModel: ExpensesStatisticsViewModel,
) {
    val fromDate by viewModel.fromDate
    val toDate by viewModel.toDate
    val fromLocalDate by viewModel.fromLocalDate
    val toLocalDate by viewModel.toLocalDate
    val selectedPreset by viewModel.selectedPreset
    val allExpenses by viewModel.expensesWithItsType.collectAsState(emptyList())

    val filteredExpenses = when (selectedPreset) {
        DateRangePreset.ALL_TIME -> allExpenses
        else -> allExpenses.filter { expense ->
            !expense.date.date.isBefore(fromLocalDate) && !expense.date.date.isAfter(toLocalDate)
        }
    }

    val uncategorizedLabel = stringResource(id = R.string.uncategorized)
    val totalOutgoPrice = filteredExpenses.totalOutgo
    val totalIncomePrice = filteredExpenses.totalIncome
    val netTotal = filteredExpenses.total
    val categoryBreakdown = filteredExpenses
        .filter { it.type == Expense.Type.Outgo }
        .groupBy { it.category?.name ?: uncategorizedLabel }
        .map { (categoryName, expenses) ->
            val categorySum = expenses.sumOf { it.price }
            val fraction = if (totalOutgoPrice.amount > BigDecimal.ZERO) {
                categorySum.amount.divide(totalOutgoPrice.amount, 4, RoundingMode.HALF_UP).toFloat()
            } else {
                0f
            }
            CategoryStatItem(
                name = categoryName,
                amount = categorySum,
                fraction = fraction.coerceIn(0f, 1f),
            )
        }
        .sortedByDescending { it.amount.amount }

    val semanticColors = ExpenseTrackerTheme.colors
    val netBalanceColor = when (netTotal.amount.signum()) {
        -1 -> semanticColors.expense
        1 -> semanticColors.income
        else -> MaterialTheme.colorScheme.onSurface
    }

    Scaffold(
        topBar = {
            TopAppBarWithBack(
                title = stringResource(id = R.string.expense_statistics_app_bar_title),
                onBackClicked = viewModel::onBackButtonClicked,
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedPreset == DateRangePreset.THIS_MONTH,
                        onClick = { viewModel.onPresetSelected(DateRangePreset.THIS_MONTH) },
                        label = { Text(stringResource(id = R.string.preset_this_month)) },
                    )
                    FilterChip(
                        selected = selectedPreset == DateRangePreset.LAST_7_DAYS,
                        onClick = { viewModel.onPresetSelected(DateRangePreset.LAST_7_DAYS) },
                        label = { Text(stringResource(id = R.string.preset_last_7_days)) },
                    )
                    FilterChip(
                        selected = selectedPreset == DateRangePreset.THIS_YEAR,
                        onClick = { viewModel.onPresetSelected(DateRangePreset.THIS_YEAR) },
                        label = { Text(stringResource(id = R.string.preset_this_year)) },
                    )
                    FilterChip(
                        selected = selectedPreset == DateRangePreset.ALL_TIME,
                        onClick = { viewModel.onPresetSelected(DateRangePreset.ALL_TIME) },
                        label = { Text(stringResource(id = R.string.preset_all_time)) },
                    )
                    FilterChip(
                        selected = selectedPreset == DateRangePreset.CUSTOM,
                        onClick = { viewModel.onPresetSelected(DateRangePreset.CUSTOM) },
                        modifier = Modifier.testTag(TestTags.STATS_PRESET_CUSTOM),
                        label = { Text(stringResource(id = R.string.preset_custom)) },
                    )
                }

                if (selectedPreset != DateRangePreset.ALL_TIME && selectedPreset != DateRangePreset.CUSTOM) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.onPresetSelected(DateRangePreset.CUSTOM) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = AppIcons.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatDateRangeCaption(fromLocalDate, toLocalDate),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                AnimatedVisibility(visible = selectedPreset == DateRangePreset.CUSTOM) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CalendarDialogField(
                            date = fromDate,
                            label = stringResource(id = R.string.from_date),
                            modifier = Modifier.weight(1f),
                            onDatePickerPick = viewModel::onFromDateChange,
                        )

                        CalendarDialogField(
                            date = toDate,
                            label = stringResource(id = R.string.to_date),
                            modifier = Modifier.weight(1f),
                            onDatePickerPick = viewModel::onToDateChange,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                StatisticsCard(
                    title = stringResource(id = R.string.stats_net_balance),
                    number = netTotal.toString(),
                    color = netBalanceColor,
                    modifier = Modifier.testTag(TestTags.STATS_TOTAL_CARD),
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    StatisticsCard(
                        title = stringResource(id = R.string.total_expenses),
                        number = totalOutgoPrice.toString(),
                        color = semanticColors.expense,
                        modifier = Modifier
                            .weight(1f)
                            .testTag(TestTags.STATS_OUTGO_CARD),
                    )

                    StatisticsCard(
                        title = stringResource(id = R.string.total_incomes),
                        number = totalIncomePrice.toString(),
                        color = semanticColors.income,
                        modifier = Modifier
                            .weight(1f)
                            .testTag(TestTags.STATS_INCOME_CARD),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(id = R.string.spending_by_category),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                )

                if (categoryBreakdown.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(id = R.string.no_expenses_in_period),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                    ) {
                        Column {
                            categoryBreakdown.forEachIndexed { index, item ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    )
                                }
                                CategoryBreakdownRow(item = item)
                            }
                        }
                    }
                }
            }
        },
    )
}

private fun formatDateRangeCaption(from: LocalDate, to: LocalDate): String {
    val shortFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
    val yearFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
    return if (from.year == to.year && from.year == LocalDate.now().year) {
        "${shortFormatter.format(from)} – ${shortFormatter.format(to)}"
    } else {
        "${yearFormatter.format(from)} – ${yearFormatter.format(to)}"
    }
}

private data class CategoryStatItem(
    val name: String,
    val amount: Price,
    val fraction: Float,
)

@Composable
private fun CategoryBreakdownRow(item: CategoryStatItem) {
    val percentage = (item.fraction * 100).roundToInt()
    val expenseColor = ExpenseTrackerTheme.colors.expense
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = "${item.amount} ($percentage%)",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = expenseColor,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { item.fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = expenseColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            drawStopIndicator = {},
        )
    }
}
