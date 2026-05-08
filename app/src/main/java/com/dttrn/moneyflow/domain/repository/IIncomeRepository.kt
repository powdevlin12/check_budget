package com.dttrn.moneyflow.domain.repository

import com.dttrn.moneyflow.domain.model.IncomeSource
import kotlinx.coroutines.flow.Flow

interface IIncomeRepository {
    fun getActiveIncomeSources(): Flow<List<IncomeSource>>
    fun getTotalMonthlyIncome(): Flow<Long>
    suspend fun addIncomeSource(source: IncomeSource): Long
    suspend fun updateIncomeSource(source: IncomeSource)
    suspend fun deleteIncomeSource(id: Long)
}
