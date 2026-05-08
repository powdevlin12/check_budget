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
    suspend fun addTransaction(transaction: Transaction): Long
    suspend fun deleteTransaction(id: Long)
}
