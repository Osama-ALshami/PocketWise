package com.example.pocketwise.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pocketwise.ui.screens.AddEditExpenseScreen
import com.example.pocketwise.ui.screens.AnalyticsScreen
import com.example.pocketwise.ui.screens.HistoryScreen
import com.example.pocketwise.ui.screens.HomeScreen
import com.example.pocketwise.ui.screens.SettingsScreen
import com.example.pocketwise.viewmodel.PocketWiseViewModel
import kotlinx.coroutines.launch

object PocketWiseRoutes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val ANALYTICS = "analytics"
    const val SETTINGS = "settings"
    const val ADD_EXPENSE = "add_expense"
    const val EDIT_EXPENSE_ARG = "expenseId"
    const val EDIT_EXPENSE = "edit_expense/{$EDIT_EXPENSE_ARG}"

    fun editExpenseRoute(expenseId: String): String = "edit_expense/$expenseId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavTabs = listOf(
    BottomNavTab(
        route = PocketWiseRoutes.HOME,
        label = "الرئيسية",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavTab(
        route = PocketWiseRoutes.HISTORY,
        label = "السجل",
        selectedIcon = Icons.AutoMirrored.Rounded.ReceiptLong,
        unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong
    ),
    BottomNavTab(
        route = PocketWiseRoutes.ANALYTICS,
        label = "التحليلات",
        selectedIcon = Icons.Rounded.PieChart,
        unselectedIcon = Icons.Outlined.PieChart
    ),
    BottomNavTab(
        route = PocketWiseRoutes.SETTINGS,
        label = "الإعدادات",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

@Composable
fun AppNavigation(
    viewModel: PocketWiseViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    fun showMessage(message: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isMainTabRoute = currentRoute in setOf(
        PocketWiseRoutes.HOME,
        PocketWiseRoutes.HISTORY,
        PocketWiseRoutes.ANALYTICS,
        PocketWiseRoutes.SETTINGS
    )

    val showAddFab = currentRoute == PocketWiseRoutes.HOME || currentRoute == PocketWiseRoutes.HISTORY

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (isMainTabRoute) {
                androidx.compose.foundation.layout.Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        bottomNavTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (showAddFab) {
                FloatingActionButton(
                    onClick = { navController.navigate(PocketWiseRoutes.ADD_EXPENSE) },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "إضافة مصروف"
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = PocketWiseRoutes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(PocketWiseRoutes.HOME) {
                HomeScreen(
                    uiState = uiState,
                    onAddExpenseClick = {
                        navController.navigate(PocketWiseRoutes.ADD_EXPENSE)
                    },
                    onExpenseClick = { expenseId ->
                        navController.navigate(PocketWiseRoutes.editExpenseRoute(expenseId))
                    },
                    onViewAllHistoryClick = {
                        navigateToTab(PocketWiseRoutes.HISTORY)
                    },
                    onViewAnalyticsClick = {
                        navigateToTab(PocketWiseRoutes.ANALYTICS)
                    },
                    onUpdateBudget = { newBudget ->
                        viewModel.updateMonthlyBudget(newBudget)
                        showMessage("تم تحديث الميزانية الشهرية")
                    }
                )
            }

            composable(PocketWiseRoutes.HISTORY) {
                HistoryScreen(
                    uiState = uiState,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onCategoryFilterSelect = viewModel::selectCategoryFilter,
                    onClearFilters = viewModel::clearFilters,
                    onExpenseClick = { expenseId ->
                        navController.navigate(PocketWiseRoutes.editExpenseRoute(expenseId))
                    },
                    onDeleteExpense = { expense ->
                        viewModel.deleteExpense(expense.id)
                        showMessage("تم حذف \"${expense.title}\"")
                    }
                )
            }

            composable(PocketWiseRoutes.ANALYTICS) {
                AnalyticsScreen(
                    uiState = uiState,
                    buildSummaryText = viewModel::buildMonthlySummaryText
                )
            }

            composable(PocketWiseRoutes.SETTINGS) {
                SettingsScreen(
                    uiState = uiState,
                    onToggleDarkMode = viewModel::setDarkMode,
                    onUpdateMonthlyBudget = { newBudget ->
                        viewModel.updateMonthlyBudget(newBudget)
                        showMessage("تم تحديث الميزانية الشهرية")
                    },
                    onResetDemoData = {
                        viewModel.resetDemoData()
                        showMessage("تمت استعادة البيانات التجريبية (7 مصروفات)")
                    },
                    onClearAllExpenses = {
                        viewModel.clearAllExpenses()
                        showMessage("تم مسح جميع المصروفات")
                    }
                )
            }

            composable(PocketWiseRoutes.ADD_EXPENSE) {
                AddEditExpenseScreen(
                    existingExpense = null,
                    onNavigateBack = { navController.popBackStack() },
                    onSaveExpense = { title, amount, category, dateMillis, note ->
                        viewModel.addExpense(
                            title = title,
                            amount = amount,
                            category = category,
                            dateMillis = dateMillis,
                            note = note
                        )
                        navController.popBackStack()
                        showMessage("تمت إضافة المصروف")
                    }
                )
            }

            composable(
                route = PocketWiseRoutes.EDIT_EXPENSE,
                arguments = listOf(
                    navArgument(PocketWiseRoutes.EDIT_EXPENSE_ARG) {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val expenseId = backStackEntry.arguments?.getString(PocketWiseRoutes.EDIT_EXPENSE_ARG)
                val existing = expenseId?.let { viewModel.getExpenseById(it) }

                AddEditExpenseScreen(
                    existingExpense = existing,
                    onNavigateBack = { navController.popBackStack() },
                    onSaveExpense = { title, amount, category, dateMillis, note ->
                        if (existing != null) {
                            viewModel.updateExpense(
                                existing.copy(
                                    title = title,
                                    amount = amount,
                                    category = category,
                                    dateMillis = dateMillis,
                                    note = note
                                )
                            )
                            showMessage("تم تحديث المصروف")
                        } else {
                            viewModel.addExpense(
                                title = title,
                                amount = amount,
                                category = category,
                                dateMillis = dateMillis,
                                note = note
                            )
                            showMessage("تمت إضافة المصروف")
                        }
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
