package com.dttrn.moneyflow.data.repository

import com.dttrn.moneyflow.data.local.dao.WalletDao
import com.dttrn.moneyflow.data.local.entity.WalletEntity
import com.dttrn.moneyflow.domain.model.Wallet
import com.dttrn.moneyflow.domain.model.WalletType
import com.dttrn.moneyflow.domain.repository.IWalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletRepositoryImpl @Inject constructor(
    private val dao: WalletDao
) : IWalletRepository {

    override fun getActiveWallets(): Flow<List<Wallet>> =
        dao.getActiveWallets().map { list -> list.map { it.toDomain() } }

    override fun getWalletById(id: Long): Flow<Wallet?> =
        dao.getWalletById(id).map { it?.toDomain() }

    override fun getTotalBalance(): Flow<Long> = dao.getTotalBalance()

    override suspend fun addWallet(wallet: Wallet): Long = dao.insert(wallet.toEntity())

    override suspend fun updateWallet(wallet: Wallet) = dao.update(wallet.toEntity())

    override suspend fun updateBalance(walletId: Long, newBalance: Long) =
        dao.updateBalance(walletId, newBalance)

    override suspend fun deleteWallet(id: Long) = dao.softDelete(id)

    private fun WalletEntity.toDomain() = Wallet(
        id = id,
        name = name,
        type = WalletType.valueOf(type),
        icon = icon,
        color = color,
        balance = balance,
        currency = currency,
        isActive = isActive == 1,
        sortOrder = sortOrder,
        createdAt = createdAt
    )

    private fun Wallet.toEntity() = WalletEntity(
        id = id,
        name = name,
        type = type.name,
        icon = icon,
        color = color,
        balance = balance,
        currency = currency,
        isActive = if (isActive) 1 else 0,
        sortOrder = sortOrder,
        createdAt = createdAt
    )
}
