package com.dttrn.moneyflow.data.local.dao

import androidx.room.*
import com.dttrn.moneyflow.data.local.entity.SubscriptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions WHERE isActive = 1 ORDER BY nextBilling ASC")
    fun getActiveSubscriptions(): Flow<List<SubscriptionEntity>>

    @Query("""
        SELECT * FROM subscriptions 
        WHERE isActive = 1 
        AND nextBilling <= :deadlineMs
        ORDER BY nextBilling ASC
    """)
    fun getUpcomingRenewals(deadlineMs: Long): Flow<List<SubscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SubscriptionEntity): Long

    @Update
    suspend fun update(entity: SubscriptionEntity)

    @Query("UPDATE subscriptions SET isActive = 0 WHERE id = :id")
    suspend fun softDelete(id: Long)
}
