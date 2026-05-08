package com.dttrn.moneyflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "income_sources")
data class IncomeSourceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: String, // SALARY | SIDE_JOB | BONUS | OTHER
    val amount: Long,
    val currency: String = "VND",
    val isActive: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)
