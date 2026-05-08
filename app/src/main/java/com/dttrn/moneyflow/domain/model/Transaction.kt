package com.dttrn.moneyflow.domain.model

data class Transaction(
    val id: Long = 0,
    val amount: Long,
    val type: TransactionType,
    val categoryId: Long? = null,
    val fundId: Long? = null,
    val fromWalletId: Long? = null,
    val toWalletId: Long? = null,
    val note: String? = null,
    val date: Long,
    val isRecurring: Boolean = false,
    val recurringId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class TransactionType {
    EXPENSE, INCOME, TRANSFER
}
