package com.dttrn.moneyflow.domain.model

data class FinancialGoal(
    val id: Long = 0,
    val name: String,
    val icon: String,
    val targetAmount: Long,
    val currentAmount: Long = 0,
    val deadline: Long? = null,
    val monthlySaving: Long = 0,
    val walletId: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progressPercentage: Float
        get() = if (targetAmount == 0L) 0f else currentAmount.toFloat() / targetAmount.toFloat()
    val remainingAmount: Long get() = targetAmount - currentAmount
}
