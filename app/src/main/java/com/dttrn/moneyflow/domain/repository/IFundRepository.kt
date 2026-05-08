package com.dttrn.moneyflow.domain.repository

import com.dttrn.moneyflow.domain.model.BudgetFund
import kotlinx.coroutines.flow.Flow

interface IFundRepository {
    fun getFundsByMonth(month: Int): Flow<List<BudgetFund>>
    suspend fun addFund(fund: BudgetFund): Long
    suspend fun updateFund(fund: BudgetFund)
    suspend fun deleteFund(id: Long)
    suspend fun updateSpentAmount(fundId: Long, amount: Long)
    suspend fun createMonthlyFunds(fromMonth: Int, toMonth: Int)
}
