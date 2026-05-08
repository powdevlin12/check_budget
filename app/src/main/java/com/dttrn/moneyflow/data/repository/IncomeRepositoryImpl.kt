package com.dttrn.moneyflow.data.repository

import com.dttrn.moneyflow.data.local.dao.IncomeSourceDao
import com.dttrn.moneyflow.data.local.entity.IncomeSourceEntity
import com.dttrn.moneyflow.domain.model.IncomeSource
import com.dttrn.moneyflow.domain.model.IncomeType
import com.dttrn.moneyflow.domain.repository.IIncomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IncomeRepositoryImpl @Inject constructor(
    private val dao: IncomeSourceDao
) : IIncomeRepository {

    override fun getActiveIncomeSources(): Flow<List<IncomeSource>> =
        dao.getActiveIncomeSources().map { list -> list.map { it.toDomain() } }

    override fun getTotalMonthlyIncome(): Flow<Long> = dao.getTotalMonthlyIncome()

    override suspend fun addIncomeSource(source: IncomeSource): Long =
        dao.insert(source.toEntity())

    override suspend fun updateIncomeSource(source: IncomeSource) =
        dao.update(source.toEntity())

    override suspend fun deleteIncomeSource(id: Long) = dao.softDelete(id)

    // Mappers
    private fun IncomeSourceEntity.toDomain() = IncomeSource(
        id = id,
        name = name,
        type = IncomeType.valueOf(type),
        amount = amount,
        currency = currency,
        isActive = isActive == 1,
        createdAt = createdAt
    )

    private fun IncomeSource.toEntity() = IncomeSourceEntity(
        id = id,
        name = name,
        type = type.name,
        amount = amount,
        currency = currency,
        isActive = if (isActive) 1 else 0,
        createdAt = createdAt
    )
}
