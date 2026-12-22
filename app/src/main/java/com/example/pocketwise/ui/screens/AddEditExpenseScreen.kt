package com.example.pocketwise.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.pocketwise.model.Expense
import com.example.pocketwise.model.ExpenseCategory
import com.example.pocketwise.model.FormatUtils
import com.example.pocketwise.ui.components.CategoryChip
import com.example.pocketwise.ui.components.ExpenseCategoryChip
import java.util.Calendar
import java.util.Locale

private val VALID_AMOUNT_REGEX = Regex("^\\d+(\\.\\d{1,2})?$")
private val VALID_TITLE_REGEX = Regex("^[\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N}\\s&'\\-.,،/()+:]*$")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditExpenseScreen(
    existingExpense: Expense?,
    onNavigateBack: () -> Unit,
    onSaveExpense: (title: String, amount: Double, category: ExpenseCategory, dateMillis: Long, note: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEditing = existingExpense != null

    var amountInput by remember(existingExpense?.id) {
        mutableStateOf(
            existingExpense?.let { String.format(Locale.US, "%.2f", it.amount) } ?: ""
        )
    }
    var titleInput by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.title ?: "")
    }
    var selectedCategory by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.category ?: ExpenseCategory.FOOD)
    }
    var selectedDateMillis by remember(existingExpense?.id) {
        mutableLongStateOf(existingExpense?.dateMillis ?: FormatUtils.startOfDayMillis(0))
    }
    var noteInput by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.note ?: "")
    }

    var amountError by remember { mutableStateOf<String?>(null) }
    var titleError by remember { mutableStateOf<String?>(null) }

    val todayMillis = remember { FormatUtils.startOfDayMillis(0) }
    val yesterdayMillis = remember { FormatUtils.startOfDayMillis(-1) }
    val isTodaySelected = FormatUtils.isSameDay(selectedDateMillis, todayMillis)
    val isYesterdaySelected = FormatUtils.isSameDay(selectedDateMillis, yesterdayMillis)
    val isCustomDateSelected = !isTodaySelected && !isYesterdaySelected

    fun openDatePicker() {
        val calendar = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                selectedDateMillis = picked.timeInMillis
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun validateAndSubmit() {
        var hasError = false

        val cleanAmount = FormatUtils.normalizeWesternDigits(amountInput.trim())
        val parsedAmount = cleanAmount.toDoubleOrNull()
        amountError = when {
            cleanAmount.isEmpty() -> {
                hasError = true
                "يرجى إدخال مبلغ المصروف."
            }
            cleanAmount.startsWith("-") -> {
                hasError = true
                "لا يمكن أن يكون المبلغ سالبًا."
            }
            !VALID_AMOUNT_REGEX.matches(cleanAmount) -> {
                hasError = true
                "أدخل رقمًا صحيحًا (مثال: 14.50 بحد أقصى خانتين عشريتين)."
            }
            parsedAmount == null || parsedAmount <= 0.0 -> {
                hasError = true
                "يجب أن يكون المبلغ أكبر من صفر."
            }
            parsedAmount > 1_000_000.0 -> {
                hasError = true
                "المبلغ يتجاوز الحد الأقصى المسموح به."
            }
            else -> null
        }

        val cleanTitle = titleInput.trim()
        titleError = when {
            cleanTitle.isEmpty() -> {
                hasError = true
                "يرجى إدخال عنوان للمصروف."
            }
            cleanTitle.length < 2 -> {
                hasError = true
                "يجب أن يتكون العنوان من حرفين على الأقل."
            }
            cleanTitle.length > 60 -> {
                hasError = true
                "يجب ألا يتجاوز العنوان 60 حرفًا."
            }
            !VALID_TITLE_REGEX.matches(cleanTitle) -> {
                hasError = true
                "يجب أن يبدأ العنوان بحرف أو رقم دون رموز غير صالحة."
            }
            else -> null
        }

        if (!hasError && parsedAmount != null) {
            onSaveExpense(
                cleanTitle,
                parsedAmount,
                selectedCategory,
                selectedDateMillis,
                noteInput.trim().take(200)
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Clean non-experimental RTL-aware header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "رجوع",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = if (isEditing) "تعديل مصروف" else "إضافة مصروف",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isEditing) "تحديث تفاصيل المعاملة" else "تسجيل مصروف يومي جديد",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Amount & Title Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "تفاصيل المصروف",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Numeric input wrapped in LTR so decimal points and digits never flip
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = {
                                amountInput = FormatUtils.normalizeWesternDigits(it)
                                if (amountError != null) amountError = null
                            },
                            label = {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text("المبلغ")
                                }
                            },
                            placeholder = { Text("0.00") },
                            suffix = {
                                Text(
                                    text = FormatUtils.CURRENCY_SYMBOL,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            },
                            singleLine = true,
                            isError = amountError != null,
                            supportingText = amountError?.let { errorText ->
                                {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = errorText,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = {
                            titleInput = it
                            if (titleError != null) titleError = null
                        },
                        label = { Text("العنوان") },
                        placeholder = { Text("مثال: قهوة، سوبرماركت، مواصلات") },
                        singleLine = true,
                        isError = titleError != null,
                        supportingText = titleError?.let { errorText ->
                            { Text(text = errorText, color = MaterialTheme.colorScheme.error) }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Category Selector Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "الفئة",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ExpenseCategory.entries.forEach { category ->
                            ExpenseCategoryChip(
                                category = category,
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category }
                            )
                        }
                    }
                }
            }

            // Date Selector Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "التاريخ",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Event,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = FormatUtils.formatFullDate(selectedDateMillis),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CategoryChip(
                            label = "اليوم",
                            selected = isTodaySelected,
                            onClick = { selectedDateMillis = todayMillis }
                        )
                        CategoryChip(
                            label = "أمس",
                            selected = isYesterdaySelected,
                            onClick = { selectedDateMillis = yesterdayMillis }
                        )
                        CategoryChip(
                            label = "اختر تاريخًا",
                            selected = isCustomDateSelected,
                            onClick = { openDatePicker() },
                            icon = Icons.Rounded.CalendarToday
                        )
                    }
                }
            }

            // Optional Note Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ملاحظة اختيارية",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { if (it.length <= 200) noteInput = it },
                        placeholder = { Text("أضف تفاصيل إضافية أو اسم المتجر...") },
                        minLines = 2,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Save Button
            Button(
                onClick = { validateAndSubmit() },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEditing) "تحديث المصروف" else "حفظ المصروف",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
