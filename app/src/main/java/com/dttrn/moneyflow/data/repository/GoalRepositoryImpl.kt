package com.dttrn.moneyflow.data.repository

import com.dttrn.moneyflow.data.local.dao.FinancialGoalDao
import com.dttrn.moneyflow.data.local.entity.FinancialGoalEntity
import com.dttrn.moneyflow.domain.model.FinancialGoal
import com.dttrn.moneyflow.domain.repository.IGoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoalRepositoryImpl @Inject constructor(
    private val dao: FinancialGoalDao
) : IGoalRepository {

    override fun getActiveGoals(): Flow<List<FinancialGoal>> =
        dao.getActiveGoals().map { list -> list.map { it.toDomain() } }

    override fun getCompletedGoals(): Flow<List<FinancialGoal>> =
        dao.getCompletedGoals().map { list -> list.map { it.toDomain() } }

    override fun getGoalById(id: Long): Flow<FinancialGoal?> =
        dao.getGoalById(id).map { it?.toDomain() }

    override suspend fun addGoal(goal: FinancialGoal): Long = dao.insert(goal.toEntity())

    override suspend fun updateGoal(goal: FinancialGoal) = dao.update(goal.toEntity())

    override suspend fun contributeToGoal(goalId: Long, amount: Long) =
        dao.addContribution(goalId, amount)

    override suspend fun markGoalCompleted(id: Long) = dao.markCompleted(id)

    override suspend fun deleteGoal(id: Long) = dao.delete(id)

    private fun FinancialGoalEntity.toDomain() = FinancialGoal(
        id = id,
        name = name,
        icon = icon,
        targetAmount = targetAmount,
        currentAmount = currentAmount,
        deadline = deadline,
        monthlySaving = monthlySaving,
        walletId = walletId,
        isCompleted = isCompleted == 1,
        createdAt = createdAt
    )

    private fun FinancialGoal.toEntity() = FinancialGoalEntity(
        id = id,
        name = name,
        icon = icon,
        targetAmount = targetAmount,
        currentAmount = currentAmount,
        deadline = deadline,
        monthlySaving = monthlySaving,
        walletId = walletId,
        isCompleted = if (isCompleted) 1 else 0,
        createdAt = createdAt
    )
}
