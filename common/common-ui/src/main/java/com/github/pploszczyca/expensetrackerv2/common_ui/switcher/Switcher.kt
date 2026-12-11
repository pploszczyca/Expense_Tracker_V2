package com.github.pploszczyca.expensetrackerv2.common_ui.switcher

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerTheme
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerV2Theme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Switcher(
    value: SwitchValue,
    onText: String,
    offText: String,
    title: String? = null,
    offTestTag: String? = null,
    onTestTag: String? = null,
    onValueChange: (SwitchValue) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        title?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        val semanticColors = ExpenseTrackerTheme.colors
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            SegmentedButton(
                selected = value == SwitchValue.Off,
                onClick = { onValueChange(SwitchValue.Off) },
                modifier = offTestTag?.let { Modifier.testTag(it) } ?: Modifier,
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = semanticColors.expenseContainer,
                    activeContentColor = semanticColors.onExpenseContainer,
                    activeBorderColor = semanticColors.expense,
                ),
            ) {
                Text(text = offText, style = MaterialTheme.typography.titleSmall)
            }
            SegmentedButton(
                selected = value == SwitchValue.On,
                onClick = { onValueChange(SwitchValue.On) },
                modifier = onTestTag?.let { Modifier.testTag(it) } ?: Modifier,
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = semanticColors.incomeContainer,
                    activeContentColor = semanticColors.onIncomeContainer,
                    activeBorderColor = semanticColors.income,
                ),
            ) {
                Text(text = onText, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}


sealed interface SwitchValue {
    data object On : SwitchValue
    data object Off : SwitchValue
}

@Preview(name = "Light Mode", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SwitcherOnPreview() {
    ExpenseTrackerV2Theme {
        Switcher(
            value = SwitchValue.On,
            onText = "On",
            offText = "Off",
            onValueChange = {}
        )
    }
}

@Preview(name = "Light Mode", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SwitcherOffPreview() {
    ExpenseTrackerV2Theme {
        Switcher(
            value = SwitchValue.Off,
            onText = "On",
            offText = "Off",
            onValueChange = {}
        )
    }
}

