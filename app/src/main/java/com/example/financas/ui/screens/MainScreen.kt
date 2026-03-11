package com.example.financas.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.financas.ui.FinanceViewModel
import com.example.financas.ui.components.AddFixedExpenseBottomSheet
import com.example.financas.ui.components.AddIncomeBottomSheet
import com.example.financas.ui.components.AddVariableExpenseBottomSheet

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Home", Icons.Default.Home)
    object FixedExpenses : Screen("fixed", "Fixed", Icons.Default.AccountBalance)
    object VariableExpenses : Screen("variable", "Daily", Icons.Default.ShoppingBag)
    object Incomes : Screen("incomes", "Incomes", Icons.Default.Payments)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: FinanceViewModel) {
    val navController = rememberNavController()
    
    var showIncomeSheet by remember { mutableStateOf(false) }
    var showFixedSheet by remember { mutableStateOf(false) }
    var showVariableSheet by remember { mutableStateOf(false) }
    var showFabMenu by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        },
        floatingActionButton = {
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                AnimatedVisibility(
                    visible = showFabMenu,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                        ExtendedFabItem(label = "Income", onClick = { showIncomeSheet = true; showFabMenu = false }, icon = Icons.Default.Add)
                        ExtendedFabItem(label = "Fixed Exp.", onClick = { showFixedSheet = true; showFabMenu = false }, icon = Icons.Default.Add)
                        ExtendedFabItem(label = "Variable Exp.", onClick = { showVariableSheet = true; showFabMenu = false }, icon = Icons.Default.Add)
                    }
                }
                FloatingActionButton(
                    onClick = { showFabMenu = !showFabMenu },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(if (showFabMenu) Icons.Filled.Close else Icons.Filled.Add, contentDescription = "Add Entry")
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            NavigationHost(navController = navController, viewModel = viewModel)
        }

        val state by viewModel.state.collectAsState()

        if (showIncomeSheet) {
            AddIncomeBottomSheet(
                selectedMonth = state.currentMonth,
                selectedYear = state.currentYear,
                onDismiss = { showIncomeSheet = false },
                onSave = { viewModel.addIncome(it) }
            )
        }
        if (showFixedSheet) {
            AddFixedExpenseBottomSheet(
                selectedMonth = state.currentMonth,
                selectedYear = state.currentYear,
                onDismiss = { showFixedSheet = false },
                onSave = { viewModel.addFixedExpense(it) }
            )
        }
        if (showVariableSheet) {
            AddVariableExpenseBottomSheet(
                selectedMonth = state.currentMonth,
                selectedYear = state.currentYear,
                onDismiss = { showVariableSheet = false },
                onSave = { viewModel.addVariableExpense(it) }
            )
        }
    }
}

@Composable
fun ExtendedFabItem(label: String, onClick: () -> Unit, icon: ImageVector) {
    SmallFloatingActionButton(
        onClick = onClick,
        modifier = Modifier.padding(bottom = 12.dp),
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun NavigationHost(navController: NavHostController, viewModel: FinanceViewModel) {
    NavHost(navController = navController, startDestination = Screen.Dashboard.route) {
        composable(Screen.Dashboard.route) { DashboardScreen(viewModel) }
        composable(Screen.FixedExpenses.route) { FixedExpensesScreen(viewModel) }
        composable(Screen.VariableExpenses.route) { VariableExpensesScreen(viewModel) }
        composable(Screen.Incomes.route) { IncomesScreen(viewModel) }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        Screen.Dashboard,
        Screen.FixedExpenses,
        Screen.VariableExpenses,
        Screen.Incomes
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = currentRoute == screen.route,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                ),
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
