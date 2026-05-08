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
import com.dttrn.moneyflow.presentation.screen.funds.FundDetailScreen
import com.dttrn.moneyflow.presentation.screen.funds.FundsScreen
import com.dttrn.moneyflow.presentation.screen.home.HomeScreen
import com.dttrn.moneyflow.presentation.screen.onboarding.OnboardingScreen

@Composable
private fun PlaceholderScreen(name: String) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier,
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Text(text = name)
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
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
        ) {
            // ── Onboarding ──
            composable(Screen.OnboardingIncome.route) {
                OnboardingScreen(
                    onOnboardingComplete = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.OnboardingIncome.route) { inclusive = true }
                        }
                    }
                )
            }

            // ── Home ──
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToFunds = {
                        navController.navigate(Screen.Funds.route)
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    }
                )
            }

            // ── Funds ──
            composable(Screen.Funds.route) {
                FundsScreen(
                    onFundClick = { fundId ->
                        navController.navigate(Screen.FundDetail.createRoute(fundId))
                    }
                )
            }

            composable(Screen.FundDetail.route) { _ ->
                FundDetailScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            // ── Reports (Sprint 5) ──
            composable(Screen.Reports.route) {
                PlaceholderScreen("📊 Báo cáo – Sprint 5")
            }

            // ── Goals (Sprint 4) ──
            composable(Screen.Goals.route) {
                PlaceholderScreen("🎯 Mục tiêu – Sprint 4")
            }

            // ── More (Sprint 4) ──
            composable(Screen.More.route) {
                PlaceholderScreen("⋯ Thêm – Sprint 4")
            }

            // ── Other detail screens ──
            composable(Screen.AddTransaction.route) {
                PlaceholderScreen("➕ Thêm giao dịch")
            }
            composable(Screen.Wallets.route) { PlaceholderScreen("🏦 Ví – Sprint 4") }
            composable(Screen.Subscriptions.route) { PlaceholderScreen("🔔 Subscriptions – Sprint 5") }
            composable(Screen.Calendar.route) { PlaceholderScreen("📅 Lịch – Sprint 6") }
            composable(Screen.Settings.route) { PlaceholderScreen("⚙️ Cài đặt – Sprint 6") }
        }
    }
}
