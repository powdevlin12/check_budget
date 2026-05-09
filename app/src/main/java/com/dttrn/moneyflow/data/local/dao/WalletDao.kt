package com.dttrn.moneyflow.data.local.dao

import androidx.room.*
import com.dttrn.moneyflow.data.local.entity.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT COUNT(*) FROM wallets")
    suspend fun getCount(): Int

    @Query("SELECT * FROM wallets WHERE isActive = 1 ORDER BY sortOrder ASC")
    fun getActiveWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets WHERE id = :id")
    fun getWalletById(id: Long): Flow<WalletEntity?>

    @Query("SELECT COALESCE(SUM(balance), 0) FROM wallets WHERE isActive = 1")
    fun getTotalBalance(): Flow<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WalletEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<WalletEntity>)

    @Update
    suspend fun update(entity: WalletEntity)

    @Query("UPDATE wallets SET balance = :newBalance WHERE id = :walletId")
    suspend fun updateBalance(walletId: Long, newBalance: Long)

    @Query("UPDATE wallets SET isActive = 0 WHERE id = :id")
    suspend fun softDelete(id: Long)
}
