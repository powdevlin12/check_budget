package com.dttrn.moneyflow.data.local.dao

import androidx.room.*
import com.dttrn.moneyflow.data.local.entity.BudgetFundEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetFundDao {
    @Query("SELECT * FROM budget_funds WHERE month = :month ORDER BY sortOrder ASC")
    fun getFundsByMonth(month: Int): Flow<List<BudgetFundEntity>>

    @Query("SELECT * FROM budget_funds WHERE id = :id")
    suspend fun getFundById(id: Long): BudgetFundEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BudgetFundEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<BudgetFundEntity>)

    @Update
    suspend fun update(entity: BudgetFundEntity)

    @Query("UPDATE budget_funds SET spentAmount = spentAmount + :amount WHERE id = :fundId")
    suspend fun addSpentAmount(fundId: Long, amount: Long)

    @Query("UPDATE budget_funds SET spentAmount = spentAmount - :amount WHERE id = :fundId AND spentAmount >= :amount")
    suspend fun subtractSpentAmount(fundId: Long, amount: Long)

    @Query("DELETE FROM budget_funds WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM budget_funds WHERE month = :month ORDER BY sortOrder ASC")
    suspend fun getFundsByMonthOnce(month: Int): List<BudgetFundEntity>
}
