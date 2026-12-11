package com.github.pploszczyca.expensetrackerv2.features.main.features.list

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.pploszczyca.expensetrackerv2.common_ui.testing.TestTags
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerTheme
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ExpenseTrackerV2Theme
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import java.time.LocalDate

@Composable
fun ExpenseCard(
    expense: Expense,
    modifier: Modifier = Modifier,
    onEditExpenseButtonClicked: (Expense) -> Unit = {},
) {
    val semanticColors = ExpenseTrackerTheme.colors
    val amountColor = if (expense.type == Expense.Type.Outgo) {
        semanticColors.expense
    } else {
        semanticColors.income
    }
    val formattedPrice = when (expense.type) {
        Expense.Type.Income -> "+${expense.price}"
        Expense.Type.Outgo -> "${expense.signedPrice}"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onEditExpenseButtonClicked(expense) }
            .testTag(TestTags.expenseCard(expense.title))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(amountColor.copy(alpha = 0.8f)),
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                text = expense.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            ExpenseMetadataLine(
                categoryName = expense.category?.name,
                place = expense.place,
            )

            if (!expense.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = expense.description.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Text(
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            text = formattedPrice,
            color = amountColor,
        )
    }
}

@Composable
private fun ExpenseMetadataLine(
    categoryName: String?,
    place: String?,
) {
    val cleanCategory = categoryName?.takeIf { it.isNotBlank() }
    val cleanPlace = place?.takeIf { it.isNotBlank() }
    if (cleanCategory == null && cleanPlace == null) return

    Spacer(modifier = Modifier.height(2.dp))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (cleanCategory != null) {
            Text(
                text = cleanCategory,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (cleanCategory != null && cleanPlace != null) {
            Text(
                text = "  •  ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (cleanPlace != null) {
            Text(
                text = cleanPlace,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "Light Mode", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ExpenseCardPreview() {
    val category = Category(
        id = Id.new(),
        name = "Category name",
    )
    val expense = Expense.new(
        title = "Expense title",
        price = Price.of(50.toBigDecimal()),
        date = ExpenseDate.of(LocalDate.now()),
        description = "Some description",
        place = "Place",
        type = Expense.Type.Outgo,
        category = category,
    )

    ExpenseTrackerV2Theme {
        Surface {
            ExpenseCard(expense = expense)
        }
    }
}
