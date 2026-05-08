package com.dttrn.moneyflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budget_funds")
data class BudgetFundEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String,
    val color: String,
    val percentage: Double,
    val allocatedAmount: Long = 0,
    val spentAmount: Long = 0,
    val month: Int, // YYYYMM
    val isCustom: Int = 0,
    val sortOrder: Int = 0
)
