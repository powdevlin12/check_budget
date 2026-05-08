package com.dttrn.moneyflow.data.repository

import com.dttrn.moneyflow.data.local.dao.FixedExpenseDao
import com.dttrn.moneyflow.data.local.entity.FixedExpenseEntity
import com.dttrn.moneyflow.domain.model.FixedExpense
import com.dttrn.moneyflow.domain.repository.IExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val dao: FixedExpenseDao
) : IExpenseRepository {

    override fun getActiveFixedExpenses(): Flow<List<FixedExpense>> =
        dao.getActiveFixedExpenses().map { list -> list.map { it.toDomain() } }

    override fun getTotalFixedExpenses(): Flow<Long> = dao.getTotalFixedExpenses()

    override fun getUpcomingFixedExpenses(daysAhead: Int): Flow<List<FixedExpense>> {
        val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        return dao.getUpcomingFixedExpenses(currentDay, daysAhead)
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addFixedExpense(expense: FixedExpense): Long =
        dao.insert(expense.toEntity())

    override suspend fun updateFixedExpense(expense: FixedExpense) =
        dao.update(expense.toEntity())

    override suspend fun deleteFixedExpense(id: Long) = dao.delete(id)

    private fun FixedExpenseEntity.toDomain() = FixedExpense(
        id = id,
        name = name,
        categoryId = categoryId ?: 0L,
        amount = amount,
        paymentDay = paymentDay,
        isRecurring = isRecurring == 1,
        notifyDaysBefore = notifyDaysBefore,
        walletId = walletId,
        isActive = isActive == 1,
        createdAt = createdAt
    )

    private fun FixedExpense.toEntity() = FixedExpenseEntity(
        id = id,
        name = name,
        categoryId = if (categoryId == 0L) null else categoryId,
        amount = amount,
        paymentDay = paymentDay,
        isRecurring = if (isRecurring) 1 else 0,
        notifyDaysBefore = notifyDaysBefore,
        walletId = walletId,
        isActive = if (isActive) 1 else 0,
        createdAt = createdAt
    )
}
