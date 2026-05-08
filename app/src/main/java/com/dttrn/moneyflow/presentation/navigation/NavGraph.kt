package com.dttrn.moneyflow.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

// Placeholder screens – will be implemented in Sprint 2 & 3
@androidx.compose.runtime.Composable
private fun PlaceholderScreen(name: String) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier,
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.material3.Text(text = name)
    }
}

@Composable
fun MoneyFlowNavHost(
    isOnboardingDone: Boolean,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val startDestination = if (isOnboardingDone) Screen.Home.route else Screen.OnboardingIncome.route

    val bottomNavItems = listOf(
        BottomNavItem(Screen.Home, "Trang chủ", Icons.Outlined.Home, Icons.Filled.Home),
        BottomNavItem(Screen.Funds, "Quỹ", Icons.Outlined.AccountBalanceWallet, Icons.Filled.AccountBalanceWallet),
        BottomNavItem(Screen.Reports, "Báo cáo", Icons.Outlined.BarChart, Icons.Filled.BarChart),
        BottomNavItem(Screen.Goals, "Mục tiêu", Icons.Outlined.Flag, Icons.Filled.Flag),
        BottomNavItem(Screen.More, "Thêm", Icons.Outlined.MoreHoriz, Icons.Filled.MoreHoriz),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = bottomNavItems.any { item ->
        currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy
                            ?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.iconFilled else item.iconOutlined,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
        ) {
            // Onboarding
            composable(Screen.OnboardingIncome.route) {
                PlaceholderScreen("Onboarding – Thu nhập") // Sprint 2
            }
            composable(Screen.OnboardingFixedExpense.route) {
                PlaceholderScreen("Onboarding – Chi cố định") // Sprint 2
            }
            composable(Screen.OnboardingFunds.route) {
                PlaceholderScreen("Onboarding – Quỹ") // Sprint 2
            }

            // Main screens
            composable(Screen.Home.route) {
                PlaceholderScreen("🏠 Home") // Sprint 3
            }
            composable(Screen.Funds.route) {
                PlaceholderScreen("💰 Quỹ ngân sách") // Sprint 3
            }
            composable(Screen.Reports.route) {
                PlaceholderScreen("📊 Báo cáo") // Sprint 5
            }
            composable(Screen.Goals.route) {
                PlaceholderScreen("🎯 Mục tiêu") // Sprint 4
            }
            composable(Screen.More.route) {
                PlaceholderScreen("⋯ Thêm") // Sprint 4
            }

            // Nested
            composable(Screen.AddTransaction.route) {
                PlaceholderScreen("➕ Thêm giao dịch") // Sprint 3
            }
            composable(Screen.FundDetail.route) { backStackEntry ->
                val fundId = backStackEntry.arguments?.getString("fundId")?.toLongOrNull() ?: return@composable
                PlaceholderScreen("Quỹ chi tiết #$fundId") // Sprint 3
            }
            composable(Screen.Wallets.route) { PlaceholderScreen("Ví") }
            composable(Screen.Subscriptions.route) { PlaceholderScreen("Subscriptions") }
            composable(Screen.Calendar.route) { PlaceholderScreen("Lịch") }
            composable(Screen.Settings.route) { PlaceholderScreen("Cài đặt") }
        }
    }
}
