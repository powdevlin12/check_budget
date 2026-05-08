package com.dttrn.moneyflow.presentation.screen.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.domain.model.Transaction
import com.dttrn.moneyflow.domain.model.TransactionType
import com.dttrn.moneyflow.domain.repository.ITransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class DayData(
    val day: Int,
    val totalExpense: Long,
    val transactions: List<Transaction>,
    val heatLevel: Int  // 0=none, 1=low(green), 2=medium(yellow), 3=high(red)
)

data class CalendarUiState(
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val month: Int = Calendar.getInstance().get(Calendar.MONTH), // 0-indexed
    val daysData: Map<Int, DayData> = emptyMap(),        // day → data
    val selectedDay: Int? = null,
    val selectedTransactions: List<Transaction> = emptyList(),
    val maxDailyExpense: Long = 0L,
    val isLoading: Boolean = true
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val transactionRepository: ITransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadMonth()
    }

    fun goToPrevMonth() {
        _uiState.update { state ->
            val cal = Calendar.getInstance()
            cal.set(state.year, state.month, 1)
            cal.add(Calendar.MONTH, -1)
            state.copy(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH),
                selectedDay = null,
                selectedTransactions = emptyList()
            )
        }
        loadMonth()
    }

    fun goToNextMonth() {
        _uiState.update { state ->
            val cal = Calendar.getInstance()
            cal.set(state.year, state.month, 1)
            cal.add(Calendar.MONTH, 1)
            state.copy(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH),
                selectedDay = null,
                selectedTransactions = emptyList()
            )
        }
        loadMonth()
    }

    fun selectDay(day: Int) {
        val dayData = _uiState.value.daysData[day]
        _uiState.update {
            it.copy(
                selectedDay = day,
                selectedTransactions = dayData?.transactions ?: emptyList()
            )
        }
    }

    private fun loadMonth() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = _uiState.value
            val cal = Calendar.getInstance()
            cal.set(state.year, state.month, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
            val startMs = cal.timeInMillis
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
            cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59); cal.set(Calendar.SECOND, 59)
            val endMs = cal.timeInMillis

            transactionRepository.getTransactionsByDateRange(startMs, endMs)
                .collect { transactions ->
                    // Group by day
                    val grouped = mutableMapOf<Int, MutableList<Transaction>>()
                    transactions.forEach { tx ->
                        val txCal = Calendar.getInstance().apply { timeInMillis = tx.date }
                        val day = txCal.get(Calendar.DAY_OF_MONTH)
                        grouped.getOrPut(day) { mutableListOf() }.add(tx)
                    }

                    // Calculate daily expense totals
                    val dailyExpenses = grouped.mapValues { (_, txList) ->
                        txList.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                    }
                    val maxExpense = dailyExpenses.values.maxOrNull() ?: 1L

                    // Compute heat level per day (1/3 of max = low, 2/3 = medium, else high)
                    val daysData = grouped.mapValues { (day, txList) ->
                        val expense = dailyExpenses[day] ?: 0L
                        val heatLevel = when {
                            expense == 0L -> 0
                            expense <= maxExpense / 3 -> 1
                            expense <= maxExpense * 2 / 3 -> 2
                            else -> 3
                        }
                        DayData(
                            day = day,
                            totalExpense = expense,
                            transactions = txList.sortedByDescending { it.date },
                            heatLevel = heatLevel
                        )
                    }

                    _uiState.update {
                        it.copy(
                            daysData = daysData,
                            maxDailyExpense = maxExpense,
                            isLoading = false
                        )
                    }
                }
        }
    }
}
