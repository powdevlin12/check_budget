package com.dttrn.moneyflow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dttrn.moneyflow.data.local.dao.*
import com.dttrn.moneyflow.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        IncomeSourceEntity::class,
        FixedExpenseEntity::class,
        BudgetFundEntity::class,
        WalletEntity::class,
        TransactionEntity::class,
        CategoryEntity::class,
        FinancialGoalEntity::class,
        SubscriptionEntity::class,
        RecurringTemplateEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incomeSourceDao(): IncomeSourceDao
    abstract fun fixedExpenseDao(): FixedExpenseDao
    abstract fun budgetFundDao(): BudgetFundDao
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun financialGoalDao(): FinancialGoalDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun recurringTemplateDao(): RecurringTemplateDao
    abstract fun userSettingsDao(): UserSettingsDao

    companion object {
        const val DATABASE_NAME = "moneyflow.db"

        fun createCallback(): Callback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
            }
        }
    }
}

// Default seed data – injected via DatabaseModule after DB creation
object DefaultSeedData {
    val defaultCategories = listOf(
        CategoryEntity(name = "Ăn uống", icon = "🍜", color = "#FF7043", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Cafe", icon = "☕", color = "#8D6E63", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Di chuyển", icon = "🚗", color = "#42A5F5", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Mua sắm", icon = "🛍", color = "#EC407A", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Giải trí", icon = "🎮", color = "#AB47BC", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Sức khỏe", icon = "💊", color = "#26A69A", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Giáo dục", icon = "📚", color = "#5C6BC0", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Du lịch", icon = "✈️", color = "#29B6F6", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Gia đình", icon = "👨‍👩‍👧", color = "#66BB6A", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Tiện ích", icon = "💡", color = "#FFA726", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Khác", icon = "📦", color = "#78909C", type = "EXPENSE", isDefault = 1),
        CategoryEntity(name = "Lương", icon = "💰", color = "#4CAF50", type = "INCOME", isDefault = 1),
        CategoryEntity(name = "Freelance", icon = "💻", color = "#2196F3", type = "INCOME", isDefault = 1),
        CategoryEntity(name = "Thưởng", icon = "🎁", color = "#FF9800", type = "INCOME", isDefault = 1),
        CategoryEntity(name = "Thu nhập khác", icon = "💵", color = "#9C27B0", type = "INCOME", isDefault = 1),
    )

    val defaultWallets = listOf(
        WalletEntity(
            name = "Tiền mặt",
            type = "CASH",
            icon = "💵",
            color = "#4CAF50",
            balance = 0,
            sortOrder = 0
        )
    )

    val defaultSettings = listOf(
        UserSettingsEntity(key = SettingsKeys.CURRENCY, value = "VND"),
        UserSettingsEntity(key = SettingsKeys.BUDGET_RESET_DAY, value = "1"),
        UserSettingsEntity(key = SettingsKeys.THEME, value = "system"),
        UserSettingsEntity(key = SettingsKeys.ONBOARDING_DONE, value = "false"),
        UserSettingsEntity(key = SettingsKeys.LANGUAGE, value = "vi"),
    )
}
