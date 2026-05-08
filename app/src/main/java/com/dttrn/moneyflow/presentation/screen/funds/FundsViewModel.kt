package com.dttrn.moneyflow.presentation.screen.funds

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.domain.model.BudgetFund
import com.dttrn.moneyflow.domain.repository.IFundRepository
import com.dttrn.moneyflow.presentation.screen.home.FundProgress
import com.dttrn.moneyflow.presentation.screen.home.FundStatusColor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class FundsUiState(
    val funds: List<FundProgress> = emptyList(),
    val totalAllocated: Long = 0L,
    val totalSpent: Long = 0L,
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val totalRemaining: Long get() = totalAllocated - totalSpent
}

@HiltViewModel
class FundsViewModel @Inject constructor(
    private val fundRepository: IFundRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FundsUiState())
    val uiState: StateFlow<FundsUiState> = _uiState.asStateFlow()

    private val currentYearMonth = getCurrentYearMonth()

    init {
        loadFunds()
    }

    private fun loadFunds() {
        viewModelScope.launch {
            fundRepository.getFundsByMonth(currentYearMonth)
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { funds ->
                    val progresses = funds.map { fund ->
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
                    }
                    _uiState.update {
                        it.copy(
                            funds = progresses,
                            totalAllocated = funds.sumOf { f -> f.allocatedAmount },
                            totalSpent = funds.sumOf { f -> f.spentAmount },
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun deleteFund(fundId: Long) {
        viewModelScope.launch { fundRepository.deleteFund(fundId) }
    }

    private fun getCurrentYearMonth(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.YEAR) * 100 + (c.get(Calendar.MONTH) + 1)
    }
}
