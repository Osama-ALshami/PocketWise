package com.example.pocketwise.model

import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

/**
 * Immutable domain model representing a single personal expense entry.
 */
data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val dateMillis: Long,
    val note: String = ""
)

/**
 * Formatting and calendar helpers used across screens and components.
 * Always formats digits using Western numerals (0-9) via [Locale.US] with EGP (ج.م) currency.
 */
object FormatUtils {

    const val CURRENCY_SYMBOL = "ج.م"

    private val ARABIC_MONTHS = listOf(
        "يناير",
        "فبراير",
        "مارس",
        "أبريل",
        "مايو",
        "يونيو",
        "يوليو",
        "أغسطس",
        "سبتمبر",
        "أكتوبر",
        "نوفمبر",
        "ديسمبر"
    )

    fun formatAmountNumber(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
            isGroupingUsed = true
        }
        return formatter.format(amount)
    }

    fun formatCurrency(amount: Double): String {
        return "${formatAmountNumber(amount)} $CURRENCY_SYMBOL"
    }

    fun formatNegativeCurrency(amount: Double): String {
        return "-${formatAmountNumber(amount)} $CURRENCY_SYMBOL"
    }

    fun formatFullDate(dateMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = ARABIC_MONTHS[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return String.format(Locale.US, "%d %s %d", day, month, year)
    }

    fun formatMonthYear(dateMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val month = ARABIC_MONTHS[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return String.format(Locale.US, "%s %d", month, year)
    }

    fun formatRelativeDate(dateMillis: Long): String {
        val today = startOfDayMillis(0)
        val yesterday = startOfDayMillis(-1)
        return when {
            isSameDay(dateMillis, today) -> "اليوم"
            isSameDay(dateMillis, yesterday) -> "أمس"
            else -> formatFullDate(dateMillis)
        }
    }

    fun startOfDayMillis(daysOffset: Int = 0): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun isSameDay(millisA: Long, millisB: Long): Boolean {
        val calA = Calendar.getInstance().apply { timeInMillis = millisA }
        val calB = Calendar.getInstance().apply { timeInMillis = millisB }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
            calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }

    fun greetingForCurrentHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "صباح الخير"
            in 12..16 -> "طاب يومك"
            else -> "مساء الخير"
        }
    }

    fun formatExpenseCount(count: Int): String = when (count) {
        0 -> "0 مصروفات"
        1 -> "مصروف واحد"
        2 -> "مصروفان"
        in 3..10 -> String.format(Locale.US, "%d مصروفات", count)
        else -> String.format(Locale.US, "%d مصروفًا", count)
    }

    fun formatTransactionCount(count: Int): String = when (count) {
        0 -> "0 معاملات"
        1 -> "معاملة واحدة"
        2 -> "معاملتان"
        in 3..10 -> String.format(Locale.US, "%d معاملات", count)
        else -> String.format(Locale.US, "%d معاملة", count)
    }

    fun formatCategoryCount(count: Int): String = when (count) {
        0 -> "0 فئات"
        1 -> "فئة واحدة"
        2 -> "فئتان"
        in 3..10 -> String.format(Locale.US, "%d فئات", count)
        else -> String.format(Locale.US, "%d فئة", count)
    }

    /**
     * Normalizes any Arabic-Indic numerals or decimal marks to Western digits (0-9) and '.'
     * so numeric validation and parsing remain safe regardless of keyboard locale.
     */
    fun normalizeWesternDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val mapped = when (ch) {
                in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
                in '۰'..'۹' -> ('0'.code + (ch.code - '۰'.code)).toChar()
                '٫', '،' -> '.'
                else -> ch
            }
            sb.append(mapped)
        }
        return sb.toString()
    }
}
