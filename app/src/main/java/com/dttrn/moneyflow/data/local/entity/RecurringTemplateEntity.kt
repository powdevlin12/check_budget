package com.dttrn.moneyflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recurring_templates")
data class RecurringTemplateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val amount: Long,
    val type: String, // EXPENSE | INCOME | TRANSFER
    val categoryId: Long? = null,
    val walletId: Long? = null,
    val frequency: String, // DAILY | WEEKLY | MONTHLY | YEARLY
    val startDate: Long,
    val endDate: Long? = null,
    val isActive: Int = 1
)
