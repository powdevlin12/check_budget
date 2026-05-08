package com.dttrn.moneyflow.domain.model

data class FixedExpense(
    val id: Long = 0,
    val name: String,
    val categoryId: Long,
    val amount: Long,
    val paymentDay: Int, // 1-31
    val isRecurring: Boolean = true,
    val notifyDaysBefore: Int = 3,
    val walletId: Long? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
