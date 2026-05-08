package com.dttrn.moneyflow.domain.repository

import com.dttrn.moneyflow.domain.model.FinancialGoal
import kotlinx.coroutines.flow.Flow

interface IGoalRepository {
    fun getActiveGoals(): Flow<List<FinancialGoal>>
    fun getCompletedGoals(): Flow<List<FinancialGoal>>
    fun getGoalById(id: Long): Flow<FinancialGoal?>
    suspend fun addGoal(goal: FinancialGoal): Long
    suspend fun updateGoal(goal: FinancialGoal)
    suspend fun contributeToGoal(goalId: Long, amount: Long)
    suspend fun markGoalCompleted(id: Long)
    suspend fun deleteGoal(id: Long)
}
