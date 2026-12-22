package com.example.pocketwise.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.pocketwise.model.AppUiState
import com.example.pocketwise.model.CategorySpending
import com.example.pocketwise.model.FormatUtils
import com.example.pocketwise.ui.components.BudgetSummaryCard
import com.example.pocketwise.ui.components.EditBudgetDialog
import com.example.pocketwise.ui.components.EmptyStateView
import com.example.pocketwise.ui.components.ExpenseItemCard
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: AppUiState,
    onAddExpenseClick: () -> Unit,
    onExpenseClick: (String) -> Unit,
    onViewAllHistoryClick: () -> Unit,
    onViewAnalyticsClick: () -> Unit,
    onUpdateBudget: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditBudgetDialog by remember { mutableStateOf(false) }

    if (showEditBudgetDialog) {
        EditBudgetDialog(
            currentBudget = uiState.monthlyBudget,
            onSave = { newBudget ->
                onUpdateBudget(newBudget)
                showEditBudgetDialog = false
            },
            onDismiss = { showEditBudgetDialog = false }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Greeting Header
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = FormatUtils.greetingForCurrentHour(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "PocketWise",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = FormatUtils.formatMonthYear(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Monthly Budget Summary Card
        item(key = "budget_summary") {
            BudgetSummaryCard(
                monthlyBudget = uiState.monthlyBudget,
                totalSpent = uiState.totalSpent,
                remainingBudget = uiState.remainingBudget,
                progress = uiState.budgetProgress,
                rawRatio = uiState.rawBudgetRatio,
                isOverWarningThreshold = uiState.isOverWarningThreshold,
                isOverBudget = uiState.isOverBudget,
                isDarkMode = uiState.isDarkMode,
                onEditBudgetClick = { showEditBudgetDialog = true }
            )
        }

        // Mini Category Highlights
        if (uiState.categoryBreakdown.isNotEmpty()) {
            item(key = "category_highlights_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "أعلى الفئات",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = onViewAnalyticsClick) {
                        Text(
                            text = "التحليلات",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            item(key = "category_highlights_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.categoryBreakdown.take(4),
                        key = { it.category.name }
                    ) { item ->
                        MiniCategoryCard(
                            spending = item,
                            onClick = onViewAnalyticsClick
                        )
                    }
                }
            }
        }

        // Recent Expenses Section Header
        item(key = "recent_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "أحدث المصروفات",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (uiState.expenses.isNotEmpty()) {
                    TextButton(onClick = onViewAllHistoryClick) {
                        Text(
                            text = "عرض الكل",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Recent Expenses List (last 5 items) or Empty State
        if (uiState.recentExpenses.isEmpty()) {
            item(key = "empty_recent") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    EmptyStateView(
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        title = "لا توجد مصروفات بعد",
                        subtitle = "اضغط على زر + بالأسفل لتسجيل أول مصروف يومي.",
                        actionLabel = "إضافة مصروف",
                        onActionClick = onAddExpenseClick
                    )
                }
            }
        } else {
            items(
                items = uiState.recentExpenses,
                key = { it.id }
            ) { expense ->
                ExpenseItemCard(
                    expense = expense,
                    onClick = { onExpenseClick(expense.id) }
                )
            }
        }
    }
}

@Composable
private fun MiniCategoryCard(
    spending: CategorySpending,
    onClick: () -> Unit
) {
    val pctText = String.format(Locale.US, "%.0f%%", spending.percentage * 100f)

    Card(
        modifier = Modifier
            .width(154.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(spending.category.color.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = spending.category.icon,
                        contentDescription = spending.category.displayName,
                        tint = spending.category.color,
                        modifier = Modifier.size(18.dp)
                    )
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = pctText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = spending.category.color
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = spending.category.displayName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = FormatUtils.formatCurrency(spending.totalAmount),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
