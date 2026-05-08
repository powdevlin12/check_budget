package com.dttrn.moneyflow.presentation.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.domain.model.BudgetFund
import com.dttrn.moneyflow.domain.model.FixedExpense
import com.dttrn.moneyflow.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class FundProgress(
    val fund: BudgetFund,
    val progressRatio: Float,   // spentAmount / allocatedAmount
    val statusColor: FundStatusColor
)

enum class FundStatusColor { GREEN, YELLOW, RED, EXCEEDED }

data class UpcomingPayment(
    val name: String,
    val amount: Long,
    val paymentDay: Int,
    val daysUntilDue: Int
)

data class HomeUiState(
    val currentMonth: String = "",
    val spendableAmount: Long = 0L,
    val totalIncome: Long = 0L,
    val totalFixedExpenses: Long = 0L,
    val totalSpentInFunds: Long = 0L,
    val todaySpent: Long = 0L,
    val weekSpent: Long = 0L,
    val funds: List<FundProgress> = emptyList(),
    val upcomingPayments: List<UpcomingPayment> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val incomeRepository: IIncomeRepository,
    private val expenseRepository: IExpenseRepository,
    private val fundRepository: IFundRepository,
    private val transactionRepository: ITransactionRepository,
    private val settingsRepository: ISettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val currentYearMonth = getCurrentYearMonth()
    private val cal = Calendar.getInstance()
    private val currentDay = cal.get(Calendar.DAY_OF_MONTH)
    private val currentMonthStr = buildMonthLabel(cal)

    init {
        observeDashboard()
    }

    private fun observeDashboard() {
        viewModelScope.launch {
            combine(
                incomeRepository.getTotalMonthlyIncome(),
                expenseRepository.getTotalFixedExpenses(),
                fundRepository.getFundsByMonth(currentYearMonth),
                transactionRepository.getTodaySpent(),
                transactionRepository.getWeekSpent()
            ) { income, fixedExp, funds, todaySpent, weekSpent ->

                val spentInFunds = funds.sumOf { it.spentAmount }
                val spendable = income - fixedExp - spentInFunds

                val fundProgresses = funds.map { fund ->
                    val ratio = if (fund.allocatedAmount > 0L)
                        fund.spentAmount.toFloat() / fund.allocatedAmount.toFloat()
                    else 0f
                    val status = when {
                        ratio > 1.0f -> FundStatusColor.EXCEEDED
                        ratio > 0.9f -> FundStatusColor.RED
                        ratio > 0.7f -> FundStatusColor.YELLOW
                        else -> FundStatusColor.GREEN
                    }
                    FundProgress(fund, ratio, status)
                }.sortedByDescending { it.progressRatio }

                HomeUiState(
                    currentMonth = currentMonthStr,
                    spendableAmount = spendable,
                    totalIncome = income,
                    totalFixedExpenses = fixedExp,
                    totalSpentInFunds = spentInFunds,
                    todaySpent = todaySpent,
                    weekSpent = weekSpent,
                    funds = fundProgresses,
                    isLoading = false
                )
            }.catch { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }.collect { state ->
                // Merge upcoming payments separately (suspend call)
                _uiState.value = state
            }
        }

        // Upcoming fixed expenses (next 7 days)
        viewModelScope.launch {
            expenseRepository.getUpcomingFixedExpenses(daysAhead = 7)
                .collect { expenses ->
                    val upcoming = expenses.map { exp ->
                        val daysUntil = if (exp.paymentDay >= currentDay)
                            exp.paymentDay - currentDay
                        else
                            (cal.getActualMaximum(Calendar.DAY_OF_MONTH) - currentDay) + exp.paymentDay
                        UpcomingPayment(
                            name = exp.name,
                            amount = exp.amount,
                            paymentDay = exp.paymentDay,
                            daysUntilDue = daysUntil
                        )
                    }.sortedBy { it.daysUntilDue }
                    _uiState.update { it.copy(upcomingPayments = upcoming) }
                }
        }
    }

    fun refresh() {
        observeDashboard()
    }

    private fun getCurrentYearMonth(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.YEAR) * 100 + (c.get(Calendar.MONTH) + 1)
    }

    private fun buildMonthLabel(cal: Calendar): String {
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)
        return "Tháng $month/$year"
    }
}
