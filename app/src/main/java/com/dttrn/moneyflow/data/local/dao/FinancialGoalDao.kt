package com.dttrn.moneyflow.data.local.dao

import androidx.room.*
import com.dttrn.moneyflow.data.local.entity.FinancialGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinancialGoalDao {
    @Query("SELECT * FROM financial_goals WHERE isCompleted = 0 ORDER BY deadline ASC")
    fun getActiveGoals(): Flow<List<FinancialGoalEntity>>

    @Query("SELECT * FROM financial_goals WHERE isCompleted = 1 ORDER BY createdAt DESC")
    fun getCompletedGoals(): Flow<List<FinancialGoalEntity>>

    @Query("SELECT * FROM financial_goals WHERE id = :id")
    fun getGoalById(id: Long): Flow<FinancialGoalEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FinancialGoalEntity): Long

    @Update
    suspend fun update(entity: FinancialGoalEntity)

    @Query("UPDATE financial_goals SET currentAmount = currentAmount + :amount WHERE id = :goalId")
    suspend fun addContribution(goalId: Long, amount: Long)

    @Query("UPDATE financial_goals SET isCompleted = 1 WHERE id = :id")
    suspend fun markCompleted(id: Long)

    @Query("DELETE FROM financial_goals WHERE id = :id")
    suspend fun delete(id: Long)
}
