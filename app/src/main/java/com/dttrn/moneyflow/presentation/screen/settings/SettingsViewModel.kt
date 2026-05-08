package com.dttrn.moneyflow.presentation.screen.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.data.local.UserPreferences
import com.dttrn.moneyflow.domain.model.Transaction
import com.dttrn.moneyflow.domain.model.TransactionType
import com.dttrn.moneyflow.domain.repository.ITransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class SettingsUiState(
    val currency: String = "VND",
    val useDarkTheme: Boolean = false,
    val notifyDaysBefore: Int = 3,
    val monthlyResetDay: Int = 1,
    val exportSuccess: Boolean = false,
    val exportError: String? = null,
    val showResetDialog: Boolean = false,
    val snackbarMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val transactionRepository: ITransactionRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferences.settings.collect { s ->
                _uiState.update {
                    it.copy(
                        currency = s.currency,
                        useDarkTheme = s.useDarkTheme,
                        notifyDaysBefore = s.notifyDaysBefore,
                        monthlyResetDay = s.monthlyResetDay
                    )
                }
            }
        }
    }

    fun setCurrency(currency: String) = userPreferences.updateCurrency(currency)
    fun setDarkTheme(enabled: Boolean) = userPreferences.updateDarkTheme(enabled)
    fun setNotifyDays(days: Int) = userPreferences.updateNotifyDays(days)
    fun setResetDay(day: Int) = userPreferences.updateMonthlyResetDay(day)

    fun dismissSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }

    /** Export current month transactions to CSV at the given URI */
    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            try {
                val cal = Calendar.getInstance()
                val ym = cal.get(Calendar.YEAR) * 100 + (cal.get(Calendar.MONTH) + 1)
                val transactions = transactionRepository.getTransactionsByMonth(ym).first()
                val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    val writer = OutputStreamWriter(stream)
                    // CSV header
                    writer.write("Date,Type,Amount,Note\n")
                    transactions.forEach { tx ->
                        val date = dateFormatter.format(Date(tx.date))
                        val type = tx.type.name
                        val note = (tx.note ?: "").replace(",", ";")
                        writer.write("$date,$type,${tx.amount},$note\n")
                    }
                    writer.flush()
                }
                _uiState.update {
                    it.copy(snackbarMessage = "✅ Xuất ${transactions.size} giao dịch thành công!")
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(snackbarMessage = "❌ Lỗi xuất file: ${e.message}") }
            }
        }
    }
}
