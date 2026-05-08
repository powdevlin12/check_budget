package com.dttrn.moneyflow.domain.model

data class SmartAlert(
    val id: String,
    val type: AlertType,
    val title: String,
    val message: String,
    val fundId: Long? = null,
    val severity: AlertSeverity = AlertSeverity.INFO
)

enum class AlertType {
    FUND_WARNING,        // 85%
    FUND_EXCEEDED,       // > 100%
    WEEKLY_SPEND_HIGH,   // chi tuần cao hơn tuần trước 30%
    MONTH_END_SURPLUS,   // còn dư cuối tháng
    SUBSCRIPTION_DUE,    // subscription sắp hạn
    FIXED_EXPENSE_DUE    // chi cố định sắp đến hạn
}

enum class AlertSeverity {
    INFO, WARNING, DANGER
}
