package com.dttrn.moneyflow.domain.model

data class RecurringTemplate(
    val id: Long = 0,
    val name: String,
    val amount: Long,
    val type: TransactionType,
    val categoryId: Long? = null,
    val walletId: Long? = null,
    val frequency: RecurringFrequency,
    val startDate: Long,
    val endDate: Long? = null,
    val isActive: Boolean = true
)

enum class RecurringFrequency {
    DAILY, WEEKLY, MONTHLY, YEARLY
}
