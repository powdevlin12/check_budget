package com.dttrn.moneyflow.presentation.navigation

sealed class Screen(val route: String) {
    // Onboarding
    data object OnboardingIncome : Screen("onboarding_income")
    data object OnboardingFixedExpense : Screen("onboarding_fixed_expense")
    data object OnboardingFunds : Screen("onboarding_funds")

    // Main Bottom Nav
    data object Home : Screen("home")
    data object Funds : Screen("funds")
    data object Reports : Screen("reports")
    data object Goals : Screen("goals")
    data object More : Screen("more")

    // Home nested
    data object AddTransaction : Screen("add_transaction")

    // Funds nested
    data object FundDetail : Screen("fund_detail/{fundId}") {
        fun createRoute(fundId: Long) = "fund_detail/$fundId"
    }

    // Reports nested
    data object TransactionList : Screen("transaction_list/{yearMonth}") {
        fun createRoute(yearMonth: Int) = "transaction_list/$yearMonth"
    }

    // Goals nested
    data object GoalDetail : Screen("goal_detail/{goalId}") {
        fun createRoute(goalId: Long) = "goal_detail/$goalId"
    }

    // More → sub screens
    data object Wallets : Screen("wallets")
    data object Subscriptions : Screen("subscriptions")
    data object Calendar : Screen("calendar")
    data object RecurringTransactions : Screen("recurring_transactions")
    data object Categories : Screen("categories")
    data object Settings : Screen("settings")
}

// Bottom nav items
data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val iconOutlined: androidx.compose.ui.graphics.vector.ImageVector,
    val iconFilled: androidx.compose.ui.graphics.vector.ImageVector
)
