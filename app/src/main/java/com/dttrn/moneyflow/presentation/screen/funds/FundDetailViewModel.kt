package com.dttrn.moneyflow.presentation.screen.funds

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.domain.model.Category
import com.dttrn.moneyflow.domain.model.Transaction
import com.dttrn.moneyflow.domain.model.BudgetFund
import com.dttrn.moneyflow.domain.repository.ICategoryRepository
import com.dttrn.moneyflow.domain.repository.IFundRepository
import com.dttrn.moneyflow.domain.repository.ITransactionRepository
import com.dttrn.moneyflow.presentation.screen.home.FundProgress
import com.dttrn.moneyflow.presentation.screen.home.FundStatusColor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class FundDetailUiState(
    val fundProgress: FundProgress? = null,
    val transactions: List<Transaction> = emptyList(),
    val categoryMap: Map<Long, Category> = emptyMap(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class FundDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val fundRepository: IFundRepository,
    private val transactionRepository: ITransactionRepository,
    private val categoryRepository: ICategoryRepository
) : ViewModel() {

    private val fundId: Long = checkNotNull(savedStateHandle.get<String>("fundId")).toLong()

    private val _uiState = MutableStateFlow(FundDetailUiState())
    val uiState: StateFlow<FundDetailUiState> = _uiState.asStateFlow()

    private val currentYearMonth = getCurrentYearMonth()

    init {
        loadFundDetail()
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getAllCategories().collect { categories ->
                _uiState.update { state ->
                    state.copy(categoryMap = categories.associateBy { it.id })
                }
            }
        }
    }

    private fun loadFundDetail() {
        viewModelScope.launch {
            combine(
                fundRepository.getFundsByMonth(currentYearMonth).map { funds ->
                    funds.find { it.id == fundId }
                },
                transactionRepository.getTransactionsByFund(fundId, currentYearMonth)
            ) { fund, transactions ->
                Pair(fund, transactions)
            }.collect { (fund, transactions) ->
                val fp = fund?.let {
                    val ratio = if (it.allocatedAmount > 0L)
                        it.spentAmount.toFloat() / it.allocatedAmount.toFloat()
                    else 0f
                    val status = when {
                        ratio > 1.0f -> FundStatusColor.EXCEEDED
                        ratio > 0.9f -> FundStatusColor.RED
                        ratio > 0.7f -> FundStatusColor.YELLOW
                        else -> FundStatusColor.GREEN
                    }
                    FundProgress(it, ratio, status)
                }
                _uiState.update { state ->
                    state.copy(fundProgress = fp, transactions = transactions, isLoading = false)
                }
            }
        }
    }

    fun deleteTransaction(transactionId: Long, amount: Long) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transactionId)
            fundRepository.updateSpentAmount(fundId, -amount)
        }
    }

    private fun getCurrentYearMonth(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.YEAR) * 100 + (c.get(Calendar.MONTH) + 1)
    }
}
