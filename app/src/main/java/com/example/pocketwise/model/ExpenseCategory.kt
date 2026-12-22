package com.example.pocketwise.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Categories available for classifying expenses in PocketWise.
 * Each category carries a human-readable Arabic label, Material icon, and distinct accent color.
 */
enum class ExpenseCategory(
    val displayName: String,
    val icon: ImageVector,
    val color: Color
) {
    FOOD(
        displayName = "طعام",
        icon = Icons.Rounded.Restaurant,
        color = Color(0xFFF97316)
    ),
    TRANSPORT(
        displayName = "مواصلات",
        icon = Icons.Rounded.DirectionsCar,
        color = Color(0xFF3B82F6)
    ),
    BILLS(
        displayName = "فواتير",
        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
        color = Color(0xFFEF4444)
    ),
    STUDY(
        displayName = "دراسة",
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        color = Color(0xFF8B5CF6)
    ),
    SHOPPING(
        displayName = "تسوق",
        icon = Icons.Rounded.ShoppingBag,
        color = Color(0xFFEC4899)
    ),
    ENTERTAINMENT(
        displayName = "ترفيه",
        icon = Icons.Rounded.Movie,
        color = Color(0xFF14B8A6)
    ),
    OTHER(
        displayName = "أخرى",
        icon = Icons.Rounded.Category,
        color = Color(0xFF64748B)
    );

    companion object {
        fun fromName(name: String): ExpenseCategory =
            entries.find { it.name.equals(name, ignoreCase = true) } ?: OTHER
    }
}
