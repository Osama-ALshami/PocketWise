package com.example.pocketwise.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.pocketwise.model.AppUiState
import com.example.pocketwise.model.Expense
import com.example.pocketwise.model.ExpenseCategory
import com.example.pocketwise.model.FormatUtils
import com.example.pocketwise.ui.components.CategoryChip
import com.example.pocketwise.ui.components.DeleteExpenseDialog
import com.example.pocketwise.ui.components.EmptyStateView
import com.example.pocketwise.ui.components.ExpenseCategoryChip
import com.example.pocketwise.ui.components.ExpenseItemCard

@Composable
fun HistoryScreen(
    uiState: AppUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategoryFilterSelect: (ExpenseCategory?) -> Unit,
    onClearFilters: () -> Unit,
    onExpenseClick: (String) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    var expensePendingDelete by remember { mutableStateOf<Expense?>(null) }

    expensePendingDelete?.let { target ->
        DeleteExpenseDialog(
            expense = target,
            onConfirm = {
                onDeleteExpense(target)
                expensePendingDelete = null
            },
            onDismiss = { expensePendingDelete = null }
        )
    }

    val filteredExpenses = uiState.filteredExpenses
    val filteredTotal = filteredExpenses.sumOf { it.amount }
    val hasActiveFilter = uiState.searchQuery.isNotBlank() || uiState.selectedCategoryFilter != null

    Column(modifier = modifier.fillMaxSize()) {
        // Screen Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
        ) {
            Text(
                text = "سجل المصروفات",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = FormatUtils.formatTransactionCount(filteredExpenses.size),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = FormatUtils.formatCurrency(filteredTotal),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Live Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("ابحث في المصروفات أو الملاحظات أو الفئات...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "بحث",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "مسح البحث",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Horizontal Category Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "filter_all") {
                CategoryChip(
                    label = "الكل",
                    selected = uiState.selectedCategoryFilter == null,
                    onClick = { onCategoryFilterSelect(null) },
                    icon = Icons.Rounded.Apps
                )
            }
            items(
                items = ExpenseCategory.entries,
                key = { it.name }
            ) { category ->
                ExpenseCategoryChip(
                    category = category,
                    selected = uiState.selectedCategoryFilter == category,
                    onClick = {
                        if (uiState.selectedCategoryFilter == category) {
                            onCategoryFilterSelect(null)
                        } else {
                            onCategoryFilterSelect(category)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Full Expense List or Empty State
        if (filteredExpenses.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                EmptyStateView(
                    icon = Icons.Rounded.SearchOff,
                    title = if (hasActiveFilter) "لا توجد نتائج مطابقة" else "لا توجد مصروفات مسجلة",
                    subtitle = if (hasActiveFilter) {
                        "جرّب تعديل كلمات البحث أو اختيار فئة أخرى."
                    } else {
                        "ستظهر المصروفات التي تضيفها هنا لسهولة البحث والتعديل."
                    },
                    actionLabel = if (hasActiveFilter) "مسح الفلاتر" else null,
                    onActionClick = if (hasActiveFilter) onClearFilters else null
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = filteredExpenses,
                    key = { it.id }
                ) { expense ->
                    ExpenseItemCard(
                        expense = expense,
                        onClick = { onExpenseClick(expense.id) },
                        onDeleteClick = { expensePendingDelete = expense }
                    )
                }
            }
        }
    }
}
