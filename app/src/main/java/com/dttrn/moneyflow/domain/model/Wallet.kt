package com.dttrn.moneyflow.domain.model

data class Wallet(
    val id: Long = 0,
    val name: String,
    val type: WalletType,
    val icon: String,
    val color: String,
    val balance: Long = 0,
    val currency: String = "VND",
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

enum class WalletType {
    CASH, BANK, E_WALLET, SAVINGS, INVESTMENT
}
