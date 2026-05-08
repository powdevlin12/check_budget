package com.dttrn.moneyflow.data.local.dao

import androidx.room.*
import com.dttrn.moneyflow.data.local.entity.IncomeSourceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeSourceDao {
    @Query("SELECT * FROM income_sources WHERE isActive = 1 ORDER BY createdAt ASC")
    fun getActiveIncomeSources(): Flow<List<IncomeSourceEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM income_sources WHERE isActive = 1")
    fun getTotalMonthlyIncome(): Flow<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: IncomeSourceEntity): Long

    @Update
    suspend fun update(entity: IncomeSourceEntity)

    @Query("UPDATE income_sources SET isActive = 0 WHERE id = :id")
    suspend fun softDelete(id: Long)

    @Query("DELETE FROM income_sources WHERE id = :id")
    suspend fun delete(id: Long)
}
