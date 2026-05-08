package com.dttrn.moneyflow.domain.repository

import com.dttrn.moneyflow.domain.model.Wallet
import kotlinx.coroutines.flow.Flow

interface IWalletRepository {
    fun getActiveWallets(): Flow<List<Wallet>>
    fun getWalletById(id: Long): Flow<Wallet?>
    fun getTotalBalance(): Flow<Long>
    suspend fun addWallet(wallet: Wallet): Long
    suspend fun updateWallet(wallet: Wallet)
    suspend fun updateBalance(walletId: Long, newBalance: Long)
    suspend fun deleteWallet(id: Long)
}
