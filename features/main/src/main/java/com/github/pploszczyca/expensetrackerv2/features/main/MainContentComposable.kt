package com.github.pploszczyca.expensetrackerv2.features.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerTheme
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.features.main.features.list.ExpenseListViewModel
import com.github.pploszczyca.expensetrackerv2.features.main.features.list.ExpensesList
import com.github.pploszczyca.expensetrackerv2.features.main.features.list.ExpensesListEvent
import kotlinx.coroutines.flow.StateFlow

@Composable
fun MainContent(
    innerPadding: PaddingValues,
    mainViewStateFlow: StateFlow<MainViewModel.ViewState>,
    onBalanceCardClick: () -> Unit = {},
) {
    val mainViewState by mainViewStateFlow.collectAsState()

    Box(modifier = Modifier.padding(innerPadding)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            AnimatedVisibility(visible = mainViewState.mainExpenseInformationVisible) {
                MainExpensesInformation(
                    moneyInWalletAmount = mainViewState.moneyInWalletAmount,
                    totalIncome = mainViewState.totalIncome,
                    totalOutgo = mainViewState.totalOutgo,
                    onClick = onBalanceCardClick,
                )
            }
            val expensesListViewModel: ExpenseListViewModel = hiltViewModel()
            LaunchedEffect(mainViewStateFlow) {
                expensesListViewModel.onEvent(ExpensesListEvent.OnInit(mainViewStateFlow))
            }

            val expensesListViewState by expensesListViewModel.viewState.collectAsState()

            ExpensesList(
                viewState = expensesListViewState,
                onEditExpenseButtonClicked = { expense ->
                    expense
                        .let(ExpensesListEvent::OnEditExpenseButtonClicked)
                        .let(expensesListViewModel::onEvent)
                },
            )
        }
    }
}

@Composable
private fun MainExpensesInformation(
    moneyInWalletAmount: Price,
    totalIncome: Price,
    totalOutgo: Price,
    onClick: () -> Unit,
) {
    val semanticColors = ExpenseTrackerTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.in_wallet),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = moneyInWalletAmount.toString(),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag(TestTags.MAIN_WALLET_AMOUNT),
            )

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SummaryStatColumn(
                    label = stringResource(id = R.string.summary_income),
                    amountText = "+$totalIncome",
                    amountColor = semanticColors.income,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatColumn(
                    label = stringResource(id = R.string.summary_expenses),
                    amountText = "-$totalOutgo",
                    amountColor = semanticColors.expense,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SummaryStatColumn(
    label: String,
    amountText: String,
    amountColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = amountText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = amountColor,
        )
    }
}
