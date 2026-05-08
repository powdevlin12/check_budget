package com.dttrn.moneyflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey
    val key: String,
    val value: String
)

// Settings keys
object SettingsKeys {
    const val CURRENCY = "currency"
    const val BUDGET_RESET_DAY = "budget_reset_day"
    const val DEFAULT_WALLET_ID = "default_wallet_id"
    const val THEME = "theme"
    const val ONBOARDING_DONE = "onboarding_done"
    const val LANGUAGE = "language"
}
