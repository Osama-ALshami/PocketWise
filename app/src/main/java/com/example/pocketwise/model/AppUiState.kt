package com.example.pocketwise.model

/**
 * Aggregated spending statistics for a single expense category.
 */
data class CategorySpending(
    val category: ExpenseCategory,
    val totalAmount: Double,
    val percentage: Float,
    val count: Int
)

/**
 * Single immutable UI state holder exposed by [com.example.pocketwise.viewmodel.PocketWiseViewModel].
 */
data class AppUiState(
    val expenses: List<Expense> = emptyList(),
    val monthlyBudget: Double = DEFAULT_MONTHLY_BUDGET,
    val isDarkMode: Boolean = false,
    val searchQuery: String = "",
    val selectedCategoryFilter: ExpenseCategory? = null,
    val isLoaded: Boolean = false
) {
    val totalSpent: Double
        get() = expenses.sumOf { it.amount }

    val remainingBudget: Double
        get() = monthlyBudget - totalSpent

    val rawBudgetRatio: Float
        get() = if (monthlyBudget > 0.0) (totalSpent / monthlyBudget).toFloat() else 0f

    val budgetProgress: Float
        get() = rawBudgetRatio.coerceIn(0f, 1f)

    val isOverWarningThreshold: Boolean
        get() = rawBudgetRatio >= 0.85f

    val isOverBudget: Boolean
        get() = totalSpent > monthlyBudget

    val sortedExpenses: List<Expense>
        get() = expenses.sortedByDescending { it.dateMillis }

    val recentExpenses: List<Expense>
        get() = sortedExpenses.take(5)

    val filteredExpenses: List<Expense>
        get() {
            val query = searchQuery.trim()
            return sortedExpenses.filter { expense ->
                val matchesCategory = selectedCategoryFilter == null ||
                    expense.category == selectedCategoryFilter
                val matchesQuery = query.isEmpty() ||
                    expense.title.contains(query, ignoreCase = true) ||
                    expense.note.contains(query, ignoreCase = true) ||
                    expense.category.displayName.contains(query, ignoreCase = true)
                matchesCategory && matchesQuery
            }
        }

    val categoryBreakdown: List<CategorySpending>
        get() {
            val total = totalSpent
            if (total <= 0.0) return emptyList()
            return expenses
                .groupBy { it.category }
                .map { (category, items) ->
                    val sum = items.sumOf { it.amount }
                    CategorySpending(
                        category = category,
                        totalAmount = sum,
                        percentage = (sum / total).toFloat(),
                        count = items.size
                    )
                }
                .sortedByDescending { it.totalAmount }
        }

    val highestSpendingCategory: CategorySpending?
        get() = categoryBreakdown.firstOrNull()

    companion object {
        const val DEFAULT_MONTHLY_BUDGET = 5000.0
    }
}
