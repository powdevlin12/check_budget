package com.dttrn.moneyflow.domain.repository

import com.dttrn.moneyflow.domain.model.FixedExpense
import kotlinx.coroutines.flow.Flow

interface IExpenseRepository {
    fun getActiveFixedExpenses(): Flow<List<FixedExpense>>
    fun getTotalFixedExpenses(): Flow<Long>
    fun getUpcomingFixedExpenses(daysAhead: Int): Flow<List<FixedExpense>>
    suspend fun addFixedExpense(expense: FixedExpense): Long
    suspend fun updateFixedExpense(expense: FixedExpense)
    suspend fun deleteFixedExpense(id: Long)
}
