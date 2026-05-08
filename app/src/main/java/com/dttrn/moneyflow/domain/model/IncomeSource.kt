package com.dttrn.moneyflow.domain.model

data class IncomeSource(
    val id: Long = 0,
    val name: String,
    val type: IncomeType,
    val amount: Long, // stored as Long (VND, no decimals)
    val currency: String = "VND",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

enum class IncomeType {
    SALARY, SIDE_JOB, BONUS, OTHER
}
