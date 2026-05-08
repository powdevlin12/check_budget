package com.dttrn.moneyflow.data.repository

import com.dttrn.moneyflow.data.local.dao.UserSettingsDao
import com.dttrn.moneyflow.data.local.entity.SettingsKeys
import com.dttrn.moneyflow.data.local.entity.UserSettingsEntity
import com.dttrn.moneyflow.domain.repository.ISettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dao: UserSettingsDao
) : ISettingsRepository {

    override fun getSetting(key: String): Flow<String?> =
        dao.getSetting(key).map { it?.value }

    override fun getSettingOrDefault(key: String, default: String): Flow<String> =
        dao.getSetting(key).map { it?.value ?: default }

    override suspend fun setSetting(key: String, value: String) =
        dao.upsert(UserSettingsEntity(key = key, value = value))

    override suspend fun isOnboardingDone(): Boolean =
        dao.getSettingValue(SettingsKeys.ONBOARDING_DONE) == "true"

    override suspend fun setOnboardingDone() =
        dao.upsert(UserSettingsEntity(key = SettingsKeys.ONBOARDING_DONE, value = "true"))

    override suspend fun getBudgetResetDay(): Int =
        dao.getSettingValue(SettingsKeys.BUDGET_RESET_DAY)?.toIntOrNull() ?: 1

    override suspend fun getDefaultWalletId(): Long? =
        dao.getSettingValue(SettingsKeys.DEFAULT_WALLET_ID)?.toLongOrNull()
}
