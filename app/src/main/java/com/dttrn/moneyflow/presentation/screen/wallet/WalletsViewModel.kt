package com.dttrn.moneyflow.presentation.screen.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dttrn.moneyflow.domain.model.Wallet
import com.dttrn.moneyflow.domain.model.WalletType
import com.dttrn.moneyflow.domain.repository.IWalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WalletsUiState(
    val wallets: List<Wallet> = emptyList(),
    val totalBalance: Long = 0L,
    val isLoading: Boolean = true,
    val showAddDialog: Boolean = false,
    val error: String? = null
)

data class AddWalletFormState(
    val name: String = "",
    val icon: String = "💵",
    val color: String = "#4CAF50",
    val type: WalletType = WalletType.CASH,
    val initialBalance: String = ""
) {
    val isValid: Boolean get() = name.isNotBlank()
    val balanceLong: Long get() = initialBalance.replace(".", "").replace(",", "").toLongOrNull() ?: 0L
}

@HiltViewModel
class WalletsViewModel @Inject constructor(
    private val walletRepository: IWalletRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalletsUiState())
    val uiState: StateFlow<WalletsUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(AddWalletFormState())
    val formState: StateFlow<AddWalletFormState> = _formState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                walletRepository.getActiveWallets(),
                walletRepository.getTotalBalance()
            ) { wallets, total -> Pair(wallets, total) }
                .collect { (wallets, total) ->
                    _uiState.update { it.copy(wallets = wallets, totalBalance = total, isLoading = false) }
                }
        }
    }

    fun showAddDialog() = _uiState.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() {
        _uiState.update { it.copy(showAddDialog = false) }
        _formState.value = AddWalletFormState()
    }

    fun updateName(v: String) = _formState.update { it.copy(name = v) }
    fun updateIcon(v: String) = _formState.update { it.copy(icon = v) }
    fun updateType(v: WalletType) = _formState.update { it.copy(type = v) }
    fun updateBalance(v: String) = _formState.update { it.copy(initialBalance = v) }

    fun saveWallet() {
        viewModelScope.launch {
            val form = _formState.value
            if (!form.isValid) return@launch
            walletRepository.addWallet(
                Wallet(
                    name = form.name,
                    type = form.type,
                    icon = form.icon,
                    color = form.color,
                    balance = form.balanceLong
                )
            )
            hideAddDialog()
        }
    }

    fun deleteWallet(id: Long) {
        viewModelScope.launch { walletRepository.deleteWallet(id) }
    }
}
