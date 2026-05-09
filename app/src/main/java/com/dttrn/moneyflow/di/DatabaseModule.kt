package com.dttrn.moneyflow.di

import android.content.Context
import androidx.room.Room
import com.dttrn.moneyflow.data.local.AppDatabase
import com.dttrn.moneyflow.data.local.DefaultSeedData
import com.dttrn.moneyflow.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addCallback(AppDatabase.createCallback())
            .build()
            .also { db ->
                // Seed default data on first launch
                CoroutineScope(Dispatchers.IO).launch {
                    // Chỉ insert nếu chưa có data
                    if (db.categoryDao().getCount() == 0) {
                        db.categoryDao().insertAll(DefaultSeedData.defaultCategories)
                    }
                    if (db.walletDao().getCount() == 0) {
                        db.walletDao().insertAll(DefaultSeedData.defaultWallets)
                    }
                    if (db.userSettingsDao().getCount() == 0) {
                        db.userSettingsDao().insertDefaults(DefaultSeedData.defaultSettings)
                    }
                }
            }
    }

    @Provides fun provideIncomeSourceDao(db: AppDatabase): IncomeSourceDao = db.incomeSourceDao()
    @Provides fun provideFixedExpenseDao(db: AppDatabase): FixedExpenseDao = db.fixedExpenseDao()
    @Provides fun provideBudgetFundDao(db: AppDatabase): BudgetFundDao = db.budgetFundDao()
    @Provides fun provideWalletDao(db: AppDatabase): WalletDao = db.walletDao()
    @Provides fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()
    @Provides fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()
    @Provides fun provideFinancialGoalDao(db: AppDatabase): FinancialGoalDao = db.financialGoalDao()
    @Provides fun provideSubscriptionDao(db: AppDatabase): SubscriptionDao = db.subscriptionDao()
    @Provides fun provideRecurringTemplateDao(db: AppDatabase): RecurringTemplateDao = db.recurringTemplateDao()
    @Provides fun provideUserSettingsDao(db: AppDatabase): UserSettingsDao = db.userSettingsDao()
}
