package com.dttrn.moneyflow.domain.model

data class BudgetFund(
    val id: Long = 0,
    val name: String,
    val icon: String,
    val color: String,
    val percentage: Double, // % of available after fixed expenses
    val allocatedAmount: Long = 0,
    val spentAmount: Long = 0,
    val month: Int, // YYYYMM
    val isCustom: Boolean = false,
    val sortOrder: Int = 0
) {
    val remainingAmount: Long get() = allocatedAmount - spentAmount
    val usagePercentage: Float
        get() = if (allocatedAmount == 0L) 0f else spentAmount.toFloat() / allocatedAmount.toFloat()
    val status: FundStatus
        get() = when {
            usagePercentage > 1f -> FundStatus.EXCEEDED
            usagePercentage >= 0.9f -> FundStatus.DANGER
            usagePercentage >= 0.7f -> FundStatus.WARNING
            else -> FundStatus.OK
        }
}

enum class FundStatus { OK, WARNING, DANGER, EXCEEDED }
