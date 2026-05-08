package com.dttrn.moneyflow.data.local.dao

import androidx.room.*
import com.dttrn.moneyflow.data.local.entity.FixedExpenseEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

@Dao
interface FixedExpenseDao {
    @Query("SELECT * FROM fixed_expenses WHERE isActive = 1 ORDER BY paymentDay ASC")
    fun getActiveFixedExpenses(): Flow<List<FixedExpenseEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM fixed_expenses WHERE isActive = 1 AND isRecurring = 1")
    fun getTotalFixedExpenses(): Flow<Long>

    @Query("""
        SELECT * FROM fixed_expenses 
        WHERE isActive = 1 
        AND paymentDay BETWEEN :currentDay AND :currentDay + :daysAhead
        ORDER BY paymentDay ASC
    """)
    fun getUpcomingFixedExpenses(currentDay: Int, daysAhead: Int): Flow<List<FixedExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FixedExpenseEntity): Long

    @Update
    suspend fun update(entity: FixedExpenseEntity)

    @Query("DELETE FROM fixed_expenses WHERE id = :id")
    suspend fun delete(id: Long)
}
