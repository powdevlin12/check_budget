package com.dttrn.moneyflow.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = BudgetFundEntity::class,
            parentColumns = ["id"],
            childColumns = ["fundId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["fromWalletId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["toWalletId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("categoryId"),
        Index("fundId"),
        Index("fromWalletId"),
        Index("toWalletId"),
        Index("date")
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Long,
    val type: String, // EXPENSE | INCOME | TRANSFER
    val categoryId: Long? = null,
    val fundId: Long? = null,
    val fromWalletId: Long? = null,
    val toWalletId: Long? = null,
    val note: String? = null,
    val date: Long,
    val isRecurring: Int = 0,
    val recurringId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
