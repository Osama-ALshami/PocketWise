package com.example.pocketwise.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.pocketwise.model.AppUiState
import com.example.pocketwise.model.Expense
import com.example.pocketwise.model.ExpenseCategory
import com.example.pocketwise.model.FormatUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.pocketWiseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pocketwise_preferences"
)

/**
 * Snapshot of persisted PocketWise preferences emitted by [ExpenseDataStore].
 */
data class StoredPreferences(
    val expenses: List<Expense>,
    val monthlyBudget: Double,
    val isDarkMode: Boolean,
    val hasSeeded: Boolean
)

/**
 * Offline-first persistence layer built on Jetpack Preferences DataStore and Android's
 * built-in `org.json` APIs (zero extra serialization plugins or database processors).
 */
class ExpenseDataStore(private val context: Context) {

    private object Keys {
        val EXPENSES_JSON = stringPreferencesKey("expenses_json")
        val MONTHLY_BUDGET = doublePreferencesKey("monthly_budget")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val HAS_SEEDED = booleanPreferencesKey("has_seeded")
    }

    val preferencesFlow: Flow<StoredPreferences> = context.pocketWiseDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val expensesJson = prefs[Keys.EXPENSES_JSON]
            val expenses = if (expensesJson.isNullOrBlank()) {
                emptyList()
            } else {
                decodeExpenses(expensesJson)
            }
            StoredPreferences(
                expenses = expenses,
                monthlyBudget = prefs[Keys.MONTHLY_BUDGET] ?: AppUiState.DEFAULT_MONTHLY_BUDGET,
                isDarkMode = prefs[Keys.DARK_MODE] ?: false,
                hasSeeded = prefs[Keys.HAS_SEEDED] ?: false
            )
        }

    /**
     * Pre-seeds 7 realistic sample expenses ONLY on the very first app launch,
     * tracked via the persisted `has_seeded` boolean flag.
     */
    suspend fun seedInitialDataIfNeeded() {
        context.pocketWiseDataStore.edit { prefs ->
            val alreadySeeded = prefs[Keys.HAS_SEEDED] ?: false
            if (!alreadySeeded) {
                prefs[Keys.EXPENSES_JSON] = encodeExpenses(createSampleExpenses())
                if (prefs[Keys.MONTHLY_BUDGET] == null) {
                    prefs[Keys.MONTHLY_BUDGET] = AppUiState.DEFAULT_MONTHLY_BUDGET
                }
                prefs[Keys.HAS_SEEDED] = true
            }
        }
    }

    suspend fun saveExpenses(expenses: List<Expense>) {
        context.pocketWiseDataStore.edit { prefs ->
            prefs[Keys.EXPENSES_JSON] = encodeExpenses(expenses)
        }
    }

    suspend fun saveMonthlyBudget(budget: Double) {
        context.pocketWiseDataStore.edit { prefs ->
            prefs[Keys.MONTHLY_BUDGET] = budget
        }
    }

    suspend fun saveDarkMode(enabled: Boolean) {
        context.pocketWiseDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun clearAllExpenses() {
        context.pocketWiseDataStore.edit { prefs ->
            prefs[Keys.EXPENSES_JSON] = "[]"
            prefs[Keys.HAS_SEEDED] = true
        }
    }

    suspend fun resetDemoData() {
        context.pocketWiseDataStore.edit { prefs ->
            prefs[Keys.EXPENSES_JSON] = encodeExpenses(createSampleExpenses())
            prefs[Keys.HAS_SEEDED] = true
        }
    }

    private fun encodeExpenses(expenses: List<Expense>): String {
        val jsonArray = JSONArray()
        for (expense in expenses) {
            val obj = JSONObject().apply {
                put("id", expense.id)
                put("title", expense.title)
                put("amount", expense.amount)
                put("category", expense.category.name)
                put("dateMillis", expense.dateMillis)
                put("note", expense.note)
            }
            jsonArray.put(obj)
        }
        return jsonArray.toString()
    }

    private fun decodeExpenses(json: String): List<Expense> {
        return try {
            val jsonArray = JSONArray(json)
            val result = ArrayList<Expense>(jsonArray.length())
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.optJSONObject(i) ?: continue
                val id = obj.optString("id", "").ifBlank { continue }
                val title = obj.optString("title", "").ifBlank { continue }
                val amount = obj.optDouble("amount", -1.0)
                if (amount.isNaN() || amount <= 0.0) continue
                val categoryName = obj.optString("category", ExpenseCategory.OTHER.name)
                val dateMillis = obj.optLong("dateMillis", System.currentTimeMillis())
                val note = obj.optString("note", "")
                result.add(
                    Expense(
                        id = id,
                        title = title,
                        amount = amount,
                        category = ExpenseCategory.fromName(categoryName),
                        dateMillis = dateMillis,
                        note = note
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        fun createSampleExpenses(): List<Expense> {
            val today = FormatUtils.startOfDayMillis(0)
            val yesterday = FormatUtils.startOfDayMillis(-1)
            val twoDaysAgo = FormatUtils.startOfDayMillis(-2)
            val threeDaysAgo = FormatUtils.startOfDayMillis(-3)
            val fourDaysAgo = FormatUtils.startOfDayMillis(-4)
            val sixDaysAgo = FormatUtils.startOfDayMillis(-6)

            return listOf(
                Expense(
                    id = "seed-1",
                    title = "قهوة صباحية وكرواسون",
                    amount = 85.00,
                    category = ExpenseCategory.FOOD,
                    dateMillis = today + 3_600_000L,
                    note = "من المقهى قبل المحاضرات"
                ),
                Expense(
                    id = "seed-2",
                    title = "شحن كارت المترو والمواصلات",
                    amount = 220.00,
                    category = ExpenseCategory.TRANSPORT,
                    dateMillis = today,
                    note = "تذاكر المترو والمواصلات للأسبوع"
                ),
                Expense(
                    id = "seed-3",
                    title = "فاتورة الكهرباء والإنترنت",
                    amount = 680.00,
                    category = ExpenseCategory.BILLS,
                    dateMillis = yesterday,
                    note = "الاشتراك الشهري للإنترنت والكهرباء"
                ),
                Expense(
                    id = "seed-4",
                    title = "كتب ومذكرات دراسية",
                    amount = 310.00,
                    category = ExpenseCategory.STUDY,
                    dateMillis = twoDaysAgo,
                    note = "مراجع برمجة أندرويد وطباعة محاضرات"
                ),
                Expense(
                    id = "seed-5",
                    title = "مشتريات السوبرماركت",
                    amount = 645.00,
                    category = ExpenseCategory.FOOD,
                    dateMillis = threeDaysAgo,
                    note = "خضروات وفاكهة وألبان للأسبوع"
                ),
                Expense(
                    id = "seed-6",
                    title = "مصباح مكتب للقراءة",
                    amount = 255.00,
                    category = ExpenseCategory.SHOPPING,
                    dateMillis = fourDaysAgo,
                    note = "إضاءة هادئة لمكتب الدراسة"
                ),
                Expense(
                    id = "seed-7",
                    title = "تذاكر سينما مع الأصدقاء",
                    amount = 180.00,
                    category = ExpenseCategory.ENTERTAINMENT,
                    dateMillis = sixDaysAgo,
                    note = "عرض مسائي في عطلة نهاية الأسبوع"
                )
            )
        }
    }
}
