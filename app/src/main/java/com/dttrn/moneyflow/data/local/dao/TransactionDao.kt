package com.dttrn.moneyflow.data.local.dao

import androidx.room.*
import com.dttrn.moneyflow.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE strftime('%Y%m', date/1000, 'unixepoch') = :yearMonth ORDER BY date DESC")
    fun getTransactionsByMonth(yearMonth: String): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE fundId = :fundId 
        AND strftime('%Y%m', date/1000, 'unixepoch') = :yearMonth 
        ORDER BY date DESC
    """)
    fun getTransactionsByFund(fundId: Long, yearMonth: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions 
        WHERE type = :type 
        AND strftime('%Y%m', date/1000, 'unixepoch') = :yearMonth
    """)
    fun getTotalByTypeAndMonth(type: String, yearMonth: String): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions 
        WHERE type = 'EXPENSE' 
        AND date BETWEEN :startOfDay AND :endOfDay
    """)
    fun getTodaySpent(startOfDay: Long, endOfDay: Long): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions 
        WHERE type = 'EXPENSE' 
        AND date BETWEEN :startOfWeek AND :endOfWeek
    """)
    fun getWeekSpent(startOfWeek: Long, endOfWeek: Long): Flow<Long>


    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions 
        WHERE type = :type 
        AND strftime('%Y%m', date/1000, 'unixepoch') = :yearMonth
    """)
    suspend fun getTotalByTypeAndMonthOnce(type: String, yearMonth: String): Long

    @Query("""
        SELECT categoryId, COALESCE(SUM(amount), 0) as total
        FROM transactions 
        WHERE type = :type 
        AND strftime('%Y%m', date/1000, 'unixepoch') = :yearMonth
        GROUP BY categoryId
        ORDER BY total DESC
    """)
    suspend fun getCategoryBreakdown(type: String, yearMonth: String): List<CategoryAmountRow>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TransactionEntity): Long

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate AND type = 'EXPENSE' ORDER BY date DESC")
    suspend fun getExpensesBetweenDates(startDate: Long, endDate: Long): List<TransactionEntity>
}
