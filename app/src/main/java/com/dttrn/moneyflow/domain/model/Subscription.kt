package com.dttrn.moneyflow.domain.model

data class Subscription(
    val id: Long = 0,
    val name: String,
    val icon: String,
    val amount: Long,
    val billingCycle: BillingCycle,
    val nextBilling: Long,
    val categoryId: Long? = null,
    val walletId: Long? = null,
    val notifyDaysBefore: Int = 3,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    val monthlyEquivalent: Long
        get() = when (billingCycle) {
            BillingCycle.WEEKLY -> amount * 4
            BillingCycle.MONTHLY -> amount
            BillingCycle.YEARLY -> amount / 12
        }
    val yearlyEquivalent: Long
        get() = when (billingCycle) {
            BillingCycle.WEEKLY -> amount * 52
            BillingCycle.MONTHLY -> amount * 12
            BillingCycle.YEARLY -> amount
        }
}

enum class BillingCycle {
    WEEKLY, MONTHLY, YEARLY
}
