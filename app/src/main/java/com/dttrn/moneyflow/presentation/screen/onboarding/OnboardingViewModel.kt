package com.dttrn.moneyflow.presentation.screen.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.domain.model.*
import com.dttrn.moneyflow.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ============================
//  Step 1 – Income data
// ============================
data class IncomeEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String = "",
    val amount: String = "",  // user-entered text
    val type: IncomeType = IncomeType.SALARY
) {
    val amountLong: Long get() = amount.replace(".", "").replace(",", "").toLongOrNull() ?: 0L
    val isValid: Boolean get() = name.isNotBlank() && amountLong > 0L
}

// ============================
//  Step 2 – Fixed expense data
// ============================
data class FixedExpenseEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String = "",
    val amount: String = "",
    val paymentDay: Int = 1
) {
    val amountLong: Long get() = amount.replace(".", "").replace(",", "").toLongOrNull() ?: 0L
    val isValid: Boolean get() = name.isNotBlank() && amountLong > 0L
}

// ============================
//  Step 3 – Fund allocation data
// ============================
data class FundEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val icon: String,
    val color: String,
    val percentage: String,  // user-entered text
    val sortOrder: Int = 0
) {
    val percentageDouble: Double get() = percentage.toDoubleOrNull() ?: 0.0
    val isValid: Boolean get() = name.isNotBlank() && percentageDouble > 0.0
}

enum class FundPreset { RULE_50_30_20, BALANCED, CUSTOM }

// ============================
//  UI State
// ============================
data class OnboardingUiState(
    val currentStep: Int = 0,           // 0, 1, 2
    // Step 1
    val incomeEntries: List<IncomeEntry> = listOf(IncomeEntry(name = "Lương chính", type = IncomeType.SALARY)),
    // Step 2
    val fixedExpenses: List<FixedExpenseEntry> = emptyList(),
    // Step 3
    val selectedPreset: FundPreset = FundPreset.RULE_50_30_20,
    val fundEntries: List<FundEntry> = buildPreset50_30_20(),
    // Derived
    val totalIncome: Long = 0L,
    val totalFixedExpenses: Long = 0L,
    val totalPercentage: Double = 100.0,
    // Warnings
    val fixedExpenseWarning: String? = null,
    val fundPercentageError: String? = null,
    // Save state
    val isSaving: Boolean = false,
    val saveComplete: Boolean = false,
    val saveError: String? = null
) {
    val availableAmount: Long get() = totalIncome - totalFixedExpenses
    val isStep1Valid: Boolean get() = incomeEntries.any { it.isValid }
    val isStep2Valid: Boolean get() = totalIncome > 0L && totalFixedExpenses <= totalIncome
    val isStep3Valid: Boolean get() = kotlin.math.abs(totalPercentage - 100.0) < 0.01 && fundEntries.all { it.isValid }
}

fun buildPreset50_30_20() = listOf(
    FundEntry(name = "Thiết yếu", icon = "🏠", color = "#42A5F5", percentage = "50", sortOrder = 0),
    FundEntry(name = "Muốn có", icon = "🎯", color = "#AB47BC", percentage = "30", sortOrder = 1),
    FundEntry(name = "Tiết kiệm", icon = "💰", color = "#4CAF50", percentage = "20", sortOrder = 2),
)

fun buildPresetBalanced() = listOf(
    FundEntry(name = "Ăn uống", icon = "🍜", color = "#FF7043", percentage = "40", sortOrder = 0),
    FundEntry(name = "Tiết kiệm", icon = "💰", color = "#4CAF50", percentage = "20", sortOrder = 1),
    FundEntry(name = "Giải trí", icon = "🎮", color = "#AB47BC", percentage = "20", sortOrder = 2),
    FundEntry(name = "Đầu tư", icon = "📈", color = "#26A69A", percentage = "10", sortOrder = 3),
    FundEntry(name = "Dự phòng", icon = "🛡️", color = "#78909C", percentage = "10", sortOrder = 4),
)

// ============================
//  ViewModel
// ============================
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val incomeRepository: IIncomeRepository,
    private val expenseRepository: IExpenseRepository,
    private val fundRepository: IFundRepository,
    private val settingsRepository: ISettingsRepository,
    private val walletRepository: IWalletRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    // ============ Navigation ============
    fun goToNextStep() {
        _uiState.update { it.copy(currentStep = (it.currentStep + 1).coerceAtMost(2)) }
    }

    fun goToPreviousStep() {
        _uiState.update { it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0)) }
    }

    // ============ Step 1 – Income ============
    fun updateIncomeEntry(id: String, name: String? = null, amount: String? = null, type: IncomeType? = null) {
        _uiState.update { state ->
            val updated = state.incomeEntries.map { entry ->
                if (entry.id == id) entry.copy(
                    name = name ?: entry.name,
                    amount = amount ?: entry.amount,
                    type = type ?: entry.type
                ) else entry
            }
            val total = updated.sumOf { it.amountLong }
            state.copy(incomeEntries = updated, totalIncome = total)
        }
    }

    fun addIncomeEntry() {
        _uiState.update { state ->
            val newEntry = IncomeEntry(name = "Thu nhập phụ", type = IncomeType.SIDE_JOB)
            state.copy(incomeEntries = state.incomeEntries + newEntry)
        }
    }

    fun removeIncomeEntry(id: String) {
        _uiState.update { state ->
            val updated = state.incomeEntries.filter { it.id != id }
            val total = updated.sumOf { it.amountLong }
            state.copy(incomeEntries = updated, totalIncome = total)
        }
    }

    // ============ Step 2 – Fixed Expenses ============
    fun updateFixedExpense(id: String, name: String? = null, amount: String? = null, paymentDay: Int? = null) {
        _uiState.update { state ->
            val updated = state.fixedExpenses.map { entry ->
                if (entry.id == id) entry.copy(
                    name = name ?: entry.name,
                    amount = amount ?: entry.amount,
                    paymentDay = paymentDay ?: entry.paymentDay
                ) else entry
            }
            val total = updated.sumOf { it.amountLong }
            val warning = buildExpenseWarning(total, state.totalIncome)
            state.copy(fixedExpenses = updated, totalFixedExpenses = total, fixedExpenseWarning = warning)
        }
    }

    fun addFixedExpense(name: String = "", amount: String = "", paymentDay: Int = 1) {
        _uiState.update { state ->
            val newEntry = FixedExpenseEntry(name = name, amount = amount, paymentDay = paymentDay)
            state.copy(fixedExpenses = state.fixedExpenses + newEntry)
        }
    }

    fun addSuggestedExpense(name: String, paymentDay: Int = 1) {
        addFixedExpense(name = name, paymentDay = paymentDay)
    }

    fun removeFixedExpense(id: String) {
        _uiState.update { state ->
            val updated = state.fixedExpenses.filter { it.id != id }
            val total = updated.sumOf { it.amountLong }
            val warning = buildExpenseWarning(total, state.totalIncome)
            state.copy(fixedExpenses = updated, totalFixedExpenses = total, fixedExpenseWarning = warning)
        }
    }

    private fun buildExpenseWarning(fixedTotal: Long, income: Long): String? {
        if (income == 0L) return null
        val ratio = fixedTotal.toDouble() / income.toDouble()
        return when {
            fixedTotal > income -> "⚠️ Chi cố định vượt quá thu nhập!"
            ratio > 0.8 -> "⚠️ Chi cố định chiếm ${(ratio * 100).toInt()}% thu nhập – quá cao!"
            else -> null
        }
    }

    // ============ Step 3 – Fund Allocation ============
    fun selectPreset(preset: FundPreset) {
        val funds = when (preset) {
            FundPreset.RULE_50_30_20 -> buildPreset50_30_20()
            FundPreset.BALANCED -> buildPresetBalanced()
            FundPreset.CUSTOM -> _uiState.value.fundEntries
        }
        _uiState.update { state ->
            state.copy(
                selectedPreset = preset,
                fundEntries = funds,
                totalPercentage = funds.sumOf { it.percentageDouble },
                fundPercentageError = null
            )
        }
    }

    fun updateFundEntry(id: String, name: String? = null, percentage: String? = null, icon: String? = null) {
        _uiState.update { state ->
            val updated = state.fundEntries.map { entry ->
                if (entry.id == id) entry.copy(
                    name = name ?: entry.name,
                    percentage = percentage ?: entry.percentage,
                    icon = icon ?: entry.icon
                ) else entry
            }
            val total = updated.sumOf { it.percentageDouble }
            val error = if (kotlin.math.abs(total - 100.0) > 0.01) {
                "Tổng % phải bằng 100% (hiện: ${total.toInt()}%)"
            } else null
            state.copy(
                fundEntries = updated,
                totalPercentage = total,
                selectedPreset = FundPreset.CUSTOM,
                fundPercentageError = error
            )
        }
    }

    fun addCustomFund() {
        _uiState.update { state ->
            val newFund = FundEntry(name = "Quỹ mới", icon = "📦", color = "#78909C", percentage = "0", sortOrder = state.fundEntries.size)
            state.copy(
                fundEntries = state.fundEntries + newFund,
                selectedPreset = FundPreset.CUSTOM
            )
        }
    }

    fun removeCustomFund(id: String) {
        _uiState.update { state ->
            val updated = state.fundEntries.filter { it.id != id }
            val total = updated.sumOf { it.percentageDouble }
            state.copy(
                fundEntries = updated,
                totalPercentage = total,
                selectedPreset = FundPreset.CUSTOM
            )
        }
    }

    // ============ Save & Complete Onboarding ============
    fun completeOnboarding() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = null) }
            try {
                val state = _uiState.value
                val currentMonth = getCurrentYearMonth()

                // 1. Save income sources
                state.incomeEntries.filter { it.isValid }.forEach { entry ->
                    incomeRepository.addIncomeSource(
                        IncomeSource(
                            name = entry.name,
                            type = entry.type,
                            amount = entry.amountLong
                        )
                    )
                }

                // 2. Save fixed expenses
                state.fixedExpenses.filter { it.isValid }.forEach { entry ->
                    expenseRepository.addFixedExpense(
                        FixedExpense(
                            name = entry.name,
                            categoryId = 0L,
                            amount = entry.amountLong,
                            paymentDay = entry.paymentDay
                        )
                    )
                }

                // 3. Save budget funds (with allocated amounts for current month)
                val available = state.totalIncome - state.totalFixedExpenses
                state.fundEntries.filter { it.isValid }.forEach { entry ->
                    val allocated = (available * entry.percentageDouble / 100.0).toLong()
                    fundRepository.addFund(
                        BudgetFund(
                            name = entry.name,
                            icon = entry.icon,
                            color = entry.color,
                            percentage = entry.percentageDouble,
                            allocatedAmount = allocated,
                            month = currentMonth,
                            sortOrder = entry.sortOrder
                        )
                    )
                }

                // 4. Mark onboarding done
                settingsRepository.setOnboardingDone()

                _uiState.update { it.copy(isSaving = false, saveComplete = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, saveError = e.message ?: "Đã có lỗi xảy ra") }
            }
        }
    }

    private fun getCurrentYearMonth(): Int {
        val cal = java.util.Calendar.getInstance()
        return cal.get(java.util.Calendar.YEAR) * 100 + (cal.get(java.util.Calendar.MONTH) + 1)
    }
}
