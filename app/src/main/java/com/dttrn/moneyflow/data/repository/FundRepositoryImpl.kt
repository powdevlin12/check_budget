package com.dttrn.moneyflow.data.repository

import com.dttrn.moneyflow.data.local.dao.BudgetFundDao
import com.dttrn.moneyflow.data.local.entity.BudgetFundEntity
import com.dttrn.moneyflow.domain.model.BudgetFund
import com.dttrn.moneyflow.domain.repository.IFundRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FundRepositoryImpl @Inject constructor(
    private val dao: BudgetFundDao
) : IFundRepository {

    override fun getFundsByMonth(month: Int): Flow<List<BudgetFund>> =
        dao.getFundsByMonth(month).map { list -> list.map { it.toDomain() } }

    override suspend fun addFund(fund: BudgetFund): Long = dao.insert(fund.toEntity())

    override suspend fun updateFund(fund: BudgetFund) = dao.update(fund.toEntity())

    override suspend fun deleteFund(id: Long) = dao.delete(id)

    override suspend fun updateSpentAmount(fundId: Long, amount: Long) {
        if (amount >= 0) dao.addSpentAmount(fundId, amount)
        else dao.subtractSpentAmount(fundId, -amount)
    }

    override suspend fun createMonthlyFunds(fromMonth: Int, toMonth: Int) {
        val existingFunds = dao.getFundsByMonthOnce(fromMonth)
        val newFunds = existingFunds.map { it.copy(id = 0, month = toMonth, spentAmount = 0) }
        dao.insertAll(newFunds)
    }

    private fun BudgetFundEntity.toDomain() = BudgetFund(
        id = id,
        name = name,
        icon = icon,
        color = color,
        percentage = percentage,
        allocatedAmount = allocatedAmount,
        spentAmount = spentAmount,
        month = month,
        isCustom = isCustom == 1,
        sortOrder = sortOrder
    )

    private fun BudgetFund.toEntity() = BudgetFundEntity(
        id = id,
        name = name,
        icon = icon,
        color = color,
        percentage = percentage,
        allocatedAmount = allocatedAmount,
        spentAmount = spentAmount,
        month = month,
        isCustom = if (isCustom) 1 else 0,
        sortOrder = sortOrder
    )
}
