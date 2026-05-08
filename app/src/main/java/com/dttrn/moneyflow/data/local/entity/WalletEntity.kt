package com.dttrn.moneyflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: String, // CASH | BANK | E_WALLET | SAVINGS | INVESTMENT
    val icon: String,
    val color: String,
    val balance: Long = 0,
    val currency: String = "VND",
    val isActive: Int = 1,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
