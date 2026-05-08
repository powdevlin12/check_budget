package com.dttrn.moneyflow.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class AppSettings(
    val currency: String = "VND",
    val language: String = "vi",
    val useDarkTheme: Boolean = false,
    val notifyDaysBefore: Int = 3,
    val monthlyResetDay: Int = 1
)

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("moneyflow_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load() = AppSettings(
        currency = prefs.getString("currency", "VND") ?: "VND",
        language = prefs.getString("language", "vi") ?: "vi",
        useDarkTheme = prefs.getBoolean("dark_theme", false),
        notifyDaysBefore = prefs.getInt("notify_days_before", 3),
        monthlyResetDay = prefs.getInt("monthly_reset_day", 1)
    )

    fun updateCurrency(currency: String) {
        prefs.edit().putString("currency", currency).apply()
        _settings.value = _settings.value.copy(currency = currency)
    }

    fun updateDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean("dark_theme", enabled).apply()
        _settings.value = _settings.value.copy(useDarkTheme = enabled)
    }

    fun updateNotifyDays(days: Int) {
        prefs.edit().putInt("notify_days_before", days).apply()
        _settings.value = _settings.value.copy(notifyDaysBefore = days)
    }

    fun updateMonthlyResetDay(day: Int) {
        prefs.edit().putInt("monthly_reset_day", day).apply()
        _settings.value = _settings.value.copy(monthlyResetDay = day)
    }
}
