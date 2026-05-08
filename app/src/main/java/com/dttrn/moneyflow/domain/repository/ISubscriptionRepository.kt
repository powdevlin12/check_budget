package com.dttrn.moneyflow.domain.repository

import com.dttrn.moneyflow.domain.model.Subscription
import kotlinx.coroutines.flow.Flow

interface ISubscriptionRepository {
    fun getActiveSubscriptions(): Flow<List<Subscription>>
    fun getUpcomingRenewals(daysAhead: Int): Flow<List<Subscription>>
    fun getTotalMonthlyCost(): Flow<Long>
    suspend fun addSubscription(subscription: Subscription): Long
    suspend fun updateSubscription(subscription: Subscription)
    suspend fun deleteSubscription(id: Long)
}
