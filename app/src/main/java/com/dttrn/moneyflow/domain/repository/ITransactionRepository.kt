package com.dttrn.moneyflow.domain.repository

import com.dttrn.moneyflow.domain.model.Transaction
import com.dttrn.moneyflow.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface ITransactionRepository {
    fun getTransactionsByMonth(yearMonth: Int): Flow<List<Transaction>>
    fun getTransactionsByFund(fundId: Long, yearMonth: Int): Flow<List<Transaction>>
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>>
    fun getTotalSpentByMonth(yearMonth: Int, type: TransactionType): Flow<Long>
    fun getTodaySpent(): Flow<Long>
    fun getWeekSpent(): Flow<Long>
    /** Returns list of (yearMonth, totalAmount) for last N months */
    suspend fun getMonthlySummary(type: TransactionType, monthsBack: Int): List<Pair<Int, Long>>
    /** Returns list of (categoryId, totalAmount) for a given month */
    suspend fun getCategoryBreakdown(yearMonth: Int, type: TransactionType): List<Pair<Long?, Long>>
    suspend fun addTransaction(transaction: Transaction): Long
    suspend fun deleteTransaction(id: Long)
}
