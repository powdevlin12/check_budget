package com.dttrn.moneyflow.data.repository

import com.dttrn.moneyflow.data.local.dao.TransactionDao
import com.dttrn.moneyflow.data.local.entity.TransactionEntity
import com.dttrn.moneyflow.domain.model.Transaction
import com.dttrn.moneyflow.domain.model.TransactionType
import com.dttrn.moneyflow.domain.repository.ITransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao
) : ITransactionRepository {

    override fun getTransactionsByMonth(yearMonth: Int): Flow<List<Transaction>> =
        dao.getTransactionsByMonth(yearMonth.toString())
            .map { list -> list.map { it.toDomain() } }

    override fun getTransactionsByFund(fundId: Long, yearMonth: Int): Flow<List<Transaction>> =
        dao.getTransactionsByFund(fundId, yearMonth.toString())
            .map { list -> list.map { it.toDomain() } }

    override fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>> =
        dao.getTransactionsByDateRange(startDate, endDate)
            .map { list -> list.map { it.toDomain() } }

    override fun getTotalSpentByMonth(yearMonth: Int, type: TransactionType): Flow<Long> =
        dao.getTotalByTypeAndMonth(type.name, yearMonth.toString())

    override fun getTodaySpent(): Flow<Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
        val startOfDay = cal.timeInMillis
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59); cal.set(Calendar.SECOND, 59)
        val endOfDay = cal.timeInMillis
        return dao.getTodaySpent(startOfDay, endOfDay)
    }

    override fun getWeekSpent(): Flow<Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
        val startOfWeek = cal.timeInMillis
        val endOfWeek = startOfWeek + 7 * 24 * 60 * 60 * 1000L
        return dao.getWeekSpent(startOfWeek, endOfWeek)
    }

    override suspend fun addTransaction(transaction: Transaction): Long =
        dao.insert(transaction.toEntity())

    override suspend fun deleteTransaction(id: Long) = dao.delete(id)

    override suspend fun getMonthlySummary(type: TransactionType, monthsBack: Int): List<Pair<Int, Long>> {
        val results = mutableListOf<Pair<Int, Long>>()
        val cal = Calendar.getInstance()
        repeat(monthsBack) {
            val ym = cal.get(Calendar.YEAR) * 100 + (cal.get(Calendar.MONTH) + 1)
            val ymStr = ym.toString()
            val total = dao.getTotalByTypeAndMonthOnce(type.name, ymStr)
            results.add(0, Pair(ym, total)) // prepend so oldest first
            cal.add(Calendar.MONTH, -1)
        }
        return results
    }

    override suspend fun getCategoryBreakdown(yearMonth: Int, type: TransactionType): List<Pair<Long?, Long>> =
        dao.getCategoryBreakdown(type.name, yearMonth.toString())
            .map { Pair(it.categoryId, it.total) }


    private fun TransactionEntity.toDomain() = Transaction(
        id = id,
        amount = amount,
        type = TransactionType.valueOf(type),
        categoryId = categoryId,
        fundId = fundId,
        fromWalletId = fromWalletId,
        toWalletId = toWalletId,
        note = note,
        date = date,
        isRecurring = isRecurring == 1,
        recurringId = recurringId,
        createdAt = createdAt
    )

    private fun Transaction.toEntity() = TransactionEntity(
        id = id,
        amount = amount,
        type = type.name,
        categoryId = categoryId,
        fundId = fundId,
        fromWalletId = fromWalletId,
        toWalletId = toWalletId,
        note = note,
        date = date,
        isRecurring = if (isRecurring) 1 else 0,
        recurringId = recurringId,
        createdAt = createdAt
    )
}
