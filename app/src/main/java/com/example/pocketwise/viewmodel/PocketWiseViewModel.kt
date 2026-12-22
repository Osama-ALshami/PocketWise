package com.example.pocketwise.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketwise.data.ExpenseDataStore
import com.example.pocketwise.model.AppUiState
import com.example.pocketwise.model.Expense
import com.example.pocketwise.model.ExpenseCategory
import com.example.pocketwise.model.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Main ViewModel for PocketWise managing expense CRUD operations, filtering,
 * monthly budget configuration, theme preference, and shareable summary text.
 */
class PocketWiseViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = ExpenseDataStore(application.applicationContext)

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            dataStore.seedInitialDataIfNeeded()
            dataStore.preferencesFlow.collect { stored ->
                _uiState.update { current ->
                    current.copy(
                        expenses = stored.expenses,
                        monthlyBudget = stored.monthlyBudget,
                        isDarkMode = stored.isDarkMode,
                        isLoaded = true
                    )
                }
            }
        }
    }

    fun addExpense(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        dateMillis: Long,
        note: String
    ) {
        val newExpense = Expense(
            title = title.trim(),
            amount = amount,
            category = category,
            dateMillis = dateMillis,
            note = note.trim()
        )
        val updatedList = _uiState.value.expenses + newExpense
        persistExpenses(updatedList)
    }

    fun updateExpense(updated: Expense) {
        val cleaned = updated.copy(
            title = updated.title.trim(),
            note = updated.note.trim()
        )
        val updatedList = _uiState.value.expenses.map { existing ->
            if (existing.id == cleaned.id) cleaned else existing
        }
        persistExpenses(updatedList)
    }

    fun deleteExpense(expenseId: String) {
        val updatedList = _uiState.value.expenses.filterNot { it.id == expenseId }
        persistExpenses(updatedList)
    }

    fun getExpenseById(expenseId: String): Expense? {
        return _uiState.value.expenses.find { it.id == expenseId }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategoryFilter(category: ExpenseCategory?) {
        _uiState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun clearFilters() {
        _uiState.update { it.copy(searchQuery = "", selectedCategoryFilter = null) }
    }

    fun updateMonthlyBudget(newBudget: Double) {
        if (newBudget <= 0.0) return
        _uiState.update { it.copy(monthlyBudget = newBudget) }
        viewModelScope.launch {
            dataStore.saveMonthlyBudget(newBudget)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        _uiState.update { it.copy(isDarkMode = enabled) }
        viewModelScope.launch {
            dataStore.saveDarkMode(enabled)
        }
    }

    fun clearAllExpenses() {
        _uiState.update {
            it.copy(
                expenses = emptyList(),
                searchQuery = "",
                selectedCategoryFilter = null
            )
        }
        viewModelScope.launch {
            dataStore.clearAllExpenses()
        }
    }

    fun resetDemoData() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategoryFilter = null
            )
        }
        viewModelScope.launch {
            dataStore.resetDemoData()
        }
    }

    /**
     * Builds a formatted Arabic plain-text summary suitable for Android's ACTION_SEND share intent.
     */
    fun buildMonthlySummaryText(): String {
        val state = _uiState.value
        val monthLabel = FormatUtils.formatMonthYear()
        val usagePercent = String.format(Locale.US, "%.1f%%", state.rawBudgetRatio * 100f)

        return buildString {
            appendLine("ملخص مصروفات PocketWise ($monthLabel)")
            appendLine("----------------------------------------")
            appendLine("الميزانية الشهرية: ${FormatUtils.formatCurrency(state.monthlyBudget)}")
            appendLine("إجمالي الإنفاق: ${FormatUtils.formatCurrency(state.totalSpent)} ($usagePercent)")
            if (state.isOverBudget) {
                appendLine("تجاوز الميزانية بمقدار: ${FormatUtils.formatCurrency(-state.remainingBudget)}")
            } else {
                appendLine("المتبقي: ${FormatUtils.formatCurrency(state.remainingBudget)}")
            }
            appendLine("عدد المعاملات: ${String.format(Locale.US, "%d", state.expenses.size)}")
            appendLine()
            if (state.categoryBreakdown.isEmpty()) {
                appendLine("لا توجد مصروفات مسجلة حتى الآن.")
            } else {
                appendLine("توزيع الفئات:")
                state.categoryBreakdown.forEach { item ->
                    val pct = String.format(Locale.US, "%.1f%%", item.percentage * 100f)
                    appendLine(
                        "- ${item.category.displayName}: ${FormatUtils.formatCurrency(item.totalAmount)} ($pct • ${FormatUtils.formatExpenseCount(item.count)})"
                    )
                }
                state.highestSpendingCategory?.let { top ->
                    appendLine()
                    appendLine(
                        "أعلى فئة إنفاق: ${top.category.displayName} (${FormatUtils.formatCurrency(top.totalAmount)})"
                    )
                }
            }
            appendLine()
            append("تم التتبع محليًا عبر PocketWise")
        }
    }

    private fun persistExpenses(updatedList: List<Expense>) {
        _uiState.update { it.copy(expenses = updatedList) }
        viewModelScope.launch {
            dataStore.saveExpenses(updatedList)
        }
    }
}
