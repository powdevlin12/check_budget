package com.dttrn.moneyflow.data.repository

import com.dttrn.moneyflow.data.local.dao.SubscriptionDao
import com.dttrn.moneyflow.data.local.entity.SubscriptionEntity
import com.dttrn.moneyflow.domain.model.BillingCycle
import com.dttrn.moneyflow.domain.model.Subscription
import com.dttrn.moneyflow.domain.repository.ISubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionRepositoryImpl @Inject constructor(
    private val dao: SubscriptionDao
) : ISubscriptionRepository {

    override fun getActiveSubscriptions(): Flow<List<Subscription>> =
        dao.getActiveSubscriptions().map { list -> list.map { it.toDomain() } }

    override fun getUpcomingRenewals(daysAhead: Int): Flow<List<Subscription>> {
        val deadlineMs = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(daysAhead.toLong())
        return dao.getUpcomingRenewals(deadlineMs).map { list -> list.map { it.toDomain() } }
    }

    override fun getTotalMonthlyCost(): Flow<Long> =
        dao.getActiveSubscriptions().map { list ->
            list.sumOf { it.toDomain().monthlyEquivalent }
        }

    override suspend fun addSubscription(subscription: Subscription): Long =
        dao.insert(subscription.toEntity())

    override suspend fun updateSubscription(subscription: Subscription) =
        dao.update(subscription.toEntity())

    override suspend fun deleteSubscription(id: Long) = dao.softDelete(id)

    private fun SubscriptionEntity.toDomain() = Subscription(
        id = id,
        name = name,
        icon = icon,
        amount = amount,
        billingCycle = BillingCycle.valueOf(billingCycle),
        nextBilling = nextBilling,
        categoryId = categoryId,
        walletId = walletId,
        notifyDaysBefore = notifyDaysBefore,
        isActive = isActive == 1,
        createdAt = createdAt
    )

    private fun Subscription.toEntity() = SubscriptionEntity(
        id = id,
        name = name,
        icon = icon,
        amount = amount,
        billingCycle = billingCycle.name,
        nextBilling = nextBilling,
        categoryId = categoryId,
        walletId = walletId,
        notifyDaysBefore = notifyDaysBefore,
        isActive = if (isActive) 1 else 0,
        createdAt = createdAt
    )
}
