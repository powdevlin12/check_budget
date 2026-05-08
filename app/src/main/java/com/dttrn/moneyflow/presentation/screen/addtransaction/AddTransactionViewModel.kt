package com.dttrn.moneyflow.presentation.screen.addtransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.domain.model.*
import com.dttrn.moneyflow.domain.repository.*
import com.dttrn.moneyflow.domain.usecase.transaction.SuggestCategoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class AddTransactionUiState(
    val amountText: String = "",                // raw digit string
    val note: String = "",
    val selectedType: TransactionType = TransactionType.EXPENSE,
    val selectedCategory: Category? = null,
    val suggestedCategory: Category? = null,   // rule-based suggestion
    val selectedFund: BudgetFund? = null,
    val selectedWallet: Wallet? = null,
    val selectedDate: Long = System.currentTimeMillis(),
    val categories: List<Category> = emptyList(),
    val funds: List<BudgetFund> = emptyList(),
    val wallets: List<Wallet> = emptyList(),
    val isSaving: Boolean = false,
    val saveComplete: Boolean = false,
    val error: String? = null
) {
    val amount: Long get() = amountText.toLongOrNull() ?: 0L
    val canSave: Boolean get() = amount > 0L &&
            (selectedCategory != null || selectedType == TransactionType.TRANSFER) &&
            (selectedType != TransactionType.EXPENSE || selectedFund != null || selectedWallet != null)
}

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val transactionRepository: ITransactionRepository,
    private val categoryRepository: ICategoryRepository,
    private val fundRepository: IFundRepository,
    private val walletRepository: IWalletRepository,
    private val suggestCategory: SuggestCategoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    private var suggestJob: Job? = null

    init {
        // Load categories, funds, wallets in parallel
        viewModelScope.launch {
            launch {
                categoryRepository.getAllCategories().collect { cats ->
                    _uiState.update { it.copy(categories = cats) }
                }
            }
            launch {
                val month = getCurrentYearMonth()
                fundRepository.getFundsByMonth(month).collect { funds ->
                    _uiState.update { state ->
                        state.copy(
                            funds = funds,
                            selectedFund = state.selectedFund ?: funds.firstOrNull()
                        )
                    }
                }
            }
            launch {
                walletRepository.getActiveWallets().collect { wallets ->
                    _uiState.update { state ->
                        state.copy(
                            wallets = wallets,
                            selectedWallet = state.selectedWallet ?: wallets.firstOrNull()
                        )
                    }
                }
            }
        }
    }

    // ── Numpad input ──
    fun appendDigit(digit: String) {
        _uiState.update { state ->
            val current = state.amountText
            // Prevent leading zeros
            val newText = if (current == "0" || current.isEmpty()) digit else current + digit
            state.copy(amountText = newText.take(12))
        }
    }

    fun deleteDigit() {
        _uiState.update { state ->
            val newText = state.amountText.dropLast(1)
            state.copy(amountText = newText)
        }
    }

    fun clearAmount() {
        _uiState.update { it.copy(amountText = "") }
    }

    // ── Note & auto-suggest ──
    fun updateNote(note: String) {
        _uiState.update { it.copy(note = note) }
        suggestJob?.cancel()
        suggestJob = viewModelScope.launch {
            delay(300L) // debounce
            val suggestion = suggestCategory(note)
            _uiState.update { it.copy(suggestedCategory = suggestion) }
        }
    }

    fun acceptSuggestion() {
        _uiState.update { state ->
            state.copy(
                selectedCategory = state.suggestedCategory,
                suggestedCategory = null
            )
        }
    }

    // ── Transaction type ──
    fun selectType(type: TransactionType) {
        _uiState.update { it.copy(selectedType = type, selectedCategory = null, suggestedCategory = null) }
    }

    // ── Category ──
    fun selectCategory(category: Category) {
        _uiState.update { it.copy(selectedCategory = category, suggestedCategory = null) }
    }

    // ── Fund ──
    fun selectFund(fund: BudgetFund) {
        _uiState.update { it.copy(selectedFund = fund) }
    }

    // ── Wallet ──
    fun selectWallet(wallet: Wallet) {
        _uiState.update { it.copy(selectedWallet = wallet) }
    }

    // ── Date ──
    fun selectDate(dateMs: Long) {
        _uiState.update { it.copy(selectedDate = dateMs) }
    }

    // ── Save ──
    fun saveTransaction() {
        viewModelScope.launch {
            val state = _uiState.value
            if (!state.canSave) return@launch

            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                val transaction = Transaction(
                    amount = state.amount,
                    type = state.selectedType,
                    categoryId = state.selectedCategory?.id,
                    fundId = state.selectedFund?.id,
                    fromWalletId = state.selectedWallet?.id,
                    toWalletId = null,
                    note = state.note.ifBlank { null },
                    date = state.selectedDate
                )
                transactionRepository.addTransaction(transaction)

                // Update fund spent amount
                if (state.selectedType == TransactionType.EXPENSE && state.selectedFund != null) {
                    fundRepository.updateSpentAmount(state.selectedFund.id, state.amount)
                }

                // Update wallet balance
                if (state.selectedWallet != null) {
                    val delta = when (state.selectedType) {
                        TransactionType.EXPENSE -> -state.amount
                        TransactionType.INCOME -> state.amount
                        TransactionType.TRANSFER -> 0L
                    }
                    val newBalance = state.selectedWallet.balance + delta
                    walletRepository.updateBalance(state.selectedWallet.id, newBalance)
                }

                _uiState.update { it.copy(isSaving = false, saveComplete = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = e.message ?: "Lỗi không xác định") }
            }
        }
    }

    private fun getCurrentYearMonth(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.YEAR) * 100 + (c.get(Calendar.MONTH) + 1)
    }
}
