package com.dttrn.moneyflow.domain.repository

import kotlinx.coroutines.flow.Flow

interface ISettingsRepository {
    fun getSetting(key: String): Flow<String?>
    fun getSettingOrDefault(key: String, default: String): Flow<String>
    suspend fun setSetting(key: String, value: String)
    suspend fun isOnboardingDone(): Boolean
    suspend fun setOnboardingDone()
    suspend fun getBudgetResetDay(): Int
    suspend fun getDefaultWalletId(): Long?
}
