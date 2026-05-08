package com.dttrn.moneyflow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "subscriptions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("categoryId"), Index("walletId")]
)
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String,
    val amount: Long,
    val billingCycle: String, // MONTHLY | YEARLY | WEEKLY
    val nextBilling: Long,
    val categoryId: Long? = null,
    val walletId: Long? = null,
    val notifyDaysBefore: Int = 3,
    val isActive: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)
