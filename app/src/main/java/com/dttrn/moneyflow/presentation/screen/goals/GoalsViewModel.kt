package com.dttrn.moneyflow.presentation.screen.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.domain.model.FinancialGoal
import com.dttrn.moneyflow.domain.repository.IGoalRepository
import com.dttrn.moneyflow.domain.repository.IWalletRepository
import com.dttrn.moneyflow.domain.model.Wallet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class GoalProgress(
    val goal: FinancialGoal,
    val progressRatio: Float,          // currentAmount / targetAmount
    val monthsLeft: Long,
    val monthlySaving: Long,           // calculated required monthly saving
    val daysLeft: Long
)

data class GoalsUiState(
    val activeGoals: List<GoalProgress> = emptyList(),
    val completedGoals: List<FinancialGoal> = emptyList(),
    val isLoading: Boolean = true,
    val showAddDialog: Boolean = false,
    val error: String? = null
)

// Add Goal dialog state
data class AddGoalState(
    val name: String = "",
    val icon: String = "🎯",
    val targetAmount: String = "",
    val currentAmount: String = "",
    val deadline: Long = System.currentTimeMillis() + 180L * 24 * 60 * 60 * 1000, // 6 months default
    val walletId: Long? = null
) {
    val isValid: Boolean get() = name.isNotBlank() &&
            (targetAmount.toLongOrNull() ?: 0L) > 0L
    val targetLong: Long get() = targetAmount.replace(".", "").replace(",", "").toLongOrNull() ?: 0L
    val currentLong: Long get() = currentAmount.replace(".", "").replace(",", "").toLongOrNull() ?: 0L
}

@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val goalRepository: IGoalRepository,
    private val walletRepository: IWalletRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalsUiState())
    val uiState: StateFlow<GoalsUiState> = _uiState.asStateFlow()

    private val _addGoalState = MutableStateFlow(AddGoalState())
    val addGoalState: StateFlow<AddGoalState> = _addGoalState.asStateFlow()

    val wallets: StateFlow<List<Wallet>> = walletRepository.getActiveWallets()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        loadGoals()
    }

    private fun loadGoals() {
        viewModelScope.launch {
            combine(
                goalRepository.getActiveGoals(),
                goalRepository.getCompletedGoals()
            ) { active, completed -> Pair(active, completed) }
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { (active, completed) ->
                    val today = LocalDate.now()
                    val progresses = active.map { goal ->
                        val ratio = if (goal.targetAmount > 0L)
                            goal.currentAmount.toFloat() / goal.targetAmount.toFloat()
                        else 0f
                        val deadline = LocalDate.ofEpochDay((goal.deadline ?: System.currentTimeMillis()) / (24 * 60 * 60 * 1000))
                        val monthsLeft = ChronoUnit.MONTHS.between(today, deadline).coerceAtLeast(0)
                        val daysLeft = ChronoUnit.DAYS.between(today, deadline).coerceAtLeast(0)
                        val remaining = goal.targetAmount - goal.currentAmount
                        val monthlySaving = if (monthsLeft > 0) remaining / monthsLeft else remaining.coerceAtLeast(0)
                        GoalProgress(goal, ratio.coerceIn(0f, 1f), monthsLeft, monthlySaving, daysLeft)
                    }
                    _uiState.update { state ->
                        state.copy(
                            activeGoals = progresses,
                            completedGoals = completed,
                            isLoading = false
                        )
                    }
                }
        }
    }

    // ── Add dialog ──
    fun showAddDialog() = _uiState.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() {
        _uiState.update { it.copy(showAddDialog = false) }
        _addGoalState.value = AddGoalState()
    }

    fun updateAddGoalName(v: String) = _addGoalState.update { it.copy(name = v) }
    fun updateAddGoalIcon(v: String) = _addGoalState.update { it.copy(icon = v) }
    fun updateAddGoalTarget(v: String) = _addGoalState.update { it.copy(targetAmount = v) }
    fun updateAddGoalCurrent(v: String) = _addGoalState.update { it.copy(currentAmount = v) }
    fun updateAddGoalDeadline(v: Long) = _addGoalState.update { it.copy(deadline = v) }
    fun updateAddGoalWallet(v: Long?) = _addGoalState.update { it.copy(walletId = v) }

    fun saveGoal() {
        viewModelScope.launch {
            val form = _addGoalState.value
            if (!form.isValid) return@launch
            goalRepository.addGoal(
                FinancialGoal(
                    name = form.name,
                    icon = form.icon,
                    targetAmount = form.targetLong,
                    currentAmount = form.currentLong,
                    deadline = form.deadline,
                    monthlySaving = 0L,
                    walletId = form.walletId
                )
            )
            hideAddDialog()
        }
    }

    // ── Contribute ──
    fun contribute(goalId: Long, amount: Long) {
        viewModelScope.launch {
            goalRepository.contributeToGoal(goalId, amount)
            // Auto-complete if reached target
            val goal = _uiState.value.activeGoals.find { it.goal.id == goalId }?.goal
            if (goal != null && goal.currentAmount + amount >= goal.targetAmount) {
                goalRepository.markGoalCompleted(goalId)
            }
        }
    }

    fun deleteGoal(goalId: Long) {
        viewModelScope.launch { goalRepository.deleteGoal(goalId) }
    }
}
