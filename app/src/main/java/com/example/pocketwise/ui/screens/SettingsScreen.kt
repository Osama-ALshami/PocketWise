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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pocketwise.model.AppUiState
import com.example.pocketwise.model.FormatUtils
import com.example.pocketwise.ui.components.ClearAllExpensesDialog
import com.example.pocketwise.ui.components.EditBudgetDialog
import java.util.Locale

@Composable
fun SettingsScreen(
    uiState: AppUiState,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateMonthlyBudget: (Double) -> Unit,
    onResetDemoData: () -> Unit,
    onClearAllExpenses: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditBudgetDialog by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    if (showEditBudgetDialog) {
        EditBudgetDialog(
            currentBudget = uiState.monthlyBudget,
            onSave = { newBudget ->
                onUpdateMonthlyBudget(newBudget)
                showEditBudgetDialog = false
            },
            onDismiss = { showEditBudgetDialog = false }
        )
    }

    if (showClearAllDialog) {
        ClearAllExpensesDialog(
            expenseCount = uiState.expenses.size,
            onConfirm = {
                onClearAllExpenses()
                showClearAllDialog = false
            },
            onDismiss = { showClearAllDialog = false }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item(key = "settings_header") {
            Column {
                Text(
                    text = "الإعدادات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "التفضيلات، الميزانية الشهرية، والبيانات المحلية",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Appearance Section
        item(key = "appearance_section") {
            SectionLabel(text = "المظهر")
        }

        item(key = "dark_mode_card") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleDarkMode(!uiState.isDarkMode) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(
                        icon = Icons.Rounded.DarkMode,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "الوضع الداكن",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (uiState.isDarkMode) "السمة الداكنة مفعّلة" else "السمة الفاتحة مفعّلة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.isDarkMode,
                        onCheckedChange = onToggleDarkMode
                    )
                }
            }
        }

        // Budget Section
        item(key = "budget_section") {
            SectionLabel(text = "الميزانية")
        }

        item(key = "edit_budget_card") {
            SettingsActionCard(
                icon = Icons.Rounded.AccountBalanceWallet,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "تعديل الميزانية الشهرية",
                subtitle = "الحد الحالي: ${FormatUtils.formatCurrency(uiState.monthlyBudget)}",
                onClick = { showEditBudgetDialog = true }
            )
        }

        // Data Management Section
        item(key = "data_section") {
            SectionLabel(text = "البيانات المحلية")
        }

        item(key = "reset_demo_card") {
            SettingsActionCard(
                icon = Icons.Rounded.RestartAlt,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "استعادة البيانات التجريبية",
                subtitle = "استرجاع 7 مصروفات تجريبية واقعية",
                onClick = onResetDemoData
            )
        }

        item(key = "clear_all_card") {
            SettingsActionCard(
                icon = Icons.Rounded.DeleteSweep,
                iconTint = MaterialTheme.colorScheme.error,
                title = "مسح جميع المصروفات",
                subtitle = if (uiState.expenses.isEmpty()) {
                    "لا توجد مصروفات محفوظة حاليًا"
                } else {
                    String.format(
                        Locale.US,
                        "حذف جميع المصروفات المحفوظة (%d)",
                        uiState.expenses.size
                    )
                },
                titleColor = MaterialTheme.colorScheme.error,
                onClick = {
                    if (uiState.expenses.isNotEmpty()) {
                        showClearAllDialog = true
                    }
                }
            )
        }

        // App Info Section
        item(key = "about_section") {
            SectionLabel(text = "حول التطبيق")
        }

        item(key = "app_info_card") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    SettingsIconBadge(
                        icon = Icons.Rounded.Info,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "PocketWise v1.0 — متتبع مصروفات بدون إنترنت",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "تُحفظ جميع مصروفاتك وميزانيتك وإعدادات المظهر محليًا على جهازك باستخدام Preferences DataStore دون الحاجة إلى حساب سحابي.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsIconBadge(
    icon: ImageVector,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun SettingsActionCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    titleColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsIconBadge(icon = icon, tint = iconTint)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
