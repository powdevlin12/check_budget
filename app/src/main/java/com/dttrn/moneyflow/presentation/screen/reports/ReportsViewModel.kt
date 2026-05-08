package com.dttrn.moneyflow.presentation.screen.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.domain.model.Category
import com.dttrn.moneyflow.domain.model.TransactionType
import com.dttrn.moneyflow.domain.repository.ICategoryRepository
import com.dttrn.moneyflow.domain.repository.ITransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

// ── UI models ──

data class CategoryShare(
    val category: Category?,
    val amount: Long,
    val percentage: Float,
    val colorIndex: Int
)

data class MonthlyBar(
    val yearMonth: Int,
    val label: String,      // e.g. "T1", "T2"
    val income: Long,
    val expense: Long
)

data class ReportsUiState(
    val selectedTab: Int = 0,                         // 0–3
    val currentYearMonth: Int = currentYm(),
    // Tab 0 – Overview
    val monthlyIncome: Long = 0L,
    val monthlyExpense: Long = 0L,
    // Tab 1 – Category breakdown
    val categoryShares: List<CategoryShare> = emptyList(),
    // Tab 2 – Trends (6 months)
    val trendBars: List<MonthlyBar> = emptyList(),
    // Tab 3 – Compare (this vs last month)
    val compareThisMonth: MonthlyBar? = null,
    val compareLastMonth: MonthlyBar? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

fun currentYm(): Int {
    val c = Calendar.getInstance()
    return c.get(Calendar.YEAR) * 100 + (c.get(Calendar.MONTH) + 1)
}

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val transactionRepository: ITransactionRepository,
    private val categoryRepository: ICategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    private val categories = mutableMapOf<Long, Category>()

    init {
        viewModelScope.launch {
            // Pre-load all categories into map for fast lookup
            categoryRepository.getAllCategories().first().forEach {
                categories[it.id] = it
            }
            loadAllTabs()
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    private fun loadAllTabs() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val ym = _uiState.value.currentYearMonth
                val lastYm = prevMonth(ym)

                // ── Tab 0: Overview ──────────────────
                val overviewIncome = async {
                    transactionRepository.getMonthlySummary(TransactionType.INCOME, 1).firstOrNull()?.second ?: 0L
                }
                val overviewExpense = async {
                    transactionRepository.getMonthlySummary(TransactionType.EXPENSE, 1).firstOrNull()?.second ?: 0L
                }

                // ── Tab 1: Category breakdown ─────────
                val catBreakdown = async {
                    transactionRepository.getCategoryBreakdown(ym, TransactionType.EXPENSE)
                }

                // ── Tab 2: Trends 6 months ────────────
                val trendIncome = async { transactionRepository.getMonthlySummary(TransactionType.INCOME, 6) }
                val trendExpense = async { transactionRepository.getMonthlySummary(TransactionType.EXPENSE, 6) }

                // ── Tab 3: Compare ────────────────────
                val thisIncome = async { transactionRepository.getTotalSpentByMonth(ym, TransactionType.INCOME).first() }
                val thisExpense = async { transactionRepository.getTotalSpentByMonth(ym, TransactionType.EXPENSE).first() }
                val lastIncome = async { transactionRepository.getTotalSpentByMonth(lastYm, TransactionType.INCOME).first() }
                val lastExpense = async { transactionRepository.getTotalSpentByMonth(lastYm, TransactionType.EXPENSE).first() }

                // ── Build category shares ─────────────
                val breakdown = catBreakdown.await()
                val totalExpense = breakdown.sumOf { it.second }.coerceAtLeast(1L)
                val shares = breakdown.mapIndexed { index, (catId, amount) ->
                    CategoryShare(
                        category = catId?.let { categories[it] },
                        amount = amount,
                        percentage = amount.toFloat() / totalExpense.toFloat() * 100f,
                        colorIndex = index % CHART_COLORS.size
                    )
                }

                // ── Build trend bars ──────────────────
                val incomes = trendIncome.await()
                val expenses = trendExpense.await()
                val trendBars = incomes.mapIndexed { i, (ym2, inc) ->
                    MonthlyBar(
                        yearMonth = ym2,
                        label = monthLabel(ym2),
                        income = inc,
                        expense = expenses.getOrNull(i)?.second ?: 0L
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        monthlyIncome = overviewIncome.await(),
                        monthlyExpense = overviewExpense.await(),
                        categoryShares = shares,
                        trendBars = trendBars,
                        compareThisMonth = MonthlyBar(ym, "Tháng này", thisIncome.await(), thisExpense.await()),
                        compareLastMonth = MonthlyBar(lastYm, "Tháng trước", lastIncome.await(), lastExpense.await()),
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun prevMonth(ym: Int): Int {
        val year = ym / 100
        val month = ym % 100
        return if (month == 1) (year - 1) * 100 + 12
        else year * 100 + (month - 1)
    }

    private fun monthLabel(ym: Int): String = "T${ym % 100}"

    companion object {
        // Material 3 chart color palette indices (rendered as colors in Vico)
        val CHART_COLORS = listOf(
            0xFF6750A4, 0xFF625B71, 0xFF7D5260, 0xFF006874, 0xFF3F6212,
            0xFF92400E, 0xFF1D4ED8, 0xFF065F46, 0xFF831843, 0xFF78350F
        )
    }
}
