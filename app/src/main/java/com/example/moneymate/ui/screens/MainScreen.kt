package com.example.moneymate.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.moneymate.viewmodel.MoneyMateViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : Screen("home", "Trang chủ", Icons.Default.Home)
    object Category : Screen("category", "Danh mục", Icons.Default.List)
    object AiChat : Screen("aichat", "Trợ lý AI", Icons.Default.Star)
    object Statistics : Screen("statistics", "Thống kê", Icons.Default.DateRange)
    object Profile : Screen("profile", "Cá nhân", Icons.Default.Person)
    object Add : Screen("add", "Thêm", Icons.Default.Add)
    object Budget : Screen("budget", "Ngân sách", Icons.Default.List)
    object History : Screen("history", "Lịch sử", Icons.Default.DateRange)
}

@Composable
fun MainScreen(viewModel: MoneyMateViewModel = viewModel(), onLogout: () -> Unit = {}) {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Home,
        Screen.Category,
        Screen.AiChat,
        Screen.Statistics,
        Screen.Profile
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                enterTransition = { fadeIn(animationSpec = tween(300)) },
                exitTransition = { fadeOut(animationSpec = tween(300)) },
                popEnterTransition = { fadeIn(animationSpec = tween(300)) },
                popExitTransition = { fadeOut(animationSpec = tween(300)) }
            ) {
                composable(Screen.Home.route) { HomeScreen(viewModel, navController) }
                composable(Screen.Category.route) { CategoryScreen(viewModel) }
                composable(Screen.AiChat.route) { AiChatScreen(viewModel) }
                composable(Screen.Statistics.route) { StatisticsScreen(viewModel) }
                composable(Screen.Profile.route) { ProfileScreen(viewModel, navController, onLogout) }
                composable(Screen.Budget.route) { BudgetScreen(viewModel) }
                composable(Screen.History.route) { HistoryScreen(viewModel) }
                composable(Screen.Add.route) { AddTransactionScreen(viewModel, onBack = { navController.popBackStack() }) }
            }
        }
    }
}
