package com.dttrn.moneyflow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "financial_goals",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("walletId")]
)
data class FinancialGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String,
    val targetAmount: Long,
    val currentAmount: Long = 0,
    val deadline: Long? = null,
    val monthlySaving: Long = 0,
    val walletId: Long? = null,
    val isCompleted: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
