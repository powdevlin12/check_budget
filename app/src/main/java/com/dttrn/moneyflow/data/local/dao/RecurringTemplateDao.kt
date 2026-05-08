package com.dttrn.moneyflow.data.local.dao

import androidx.room.*
import com.dttrn.moneyflow.data.local.entity.RecurringTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringTemplateDao {
    @Query("SELECT * FROM recurring_templates WHERE isActive = 1 ORDER BY startDate ASC")
    fun getActiveTemplates(): Flow<List<RecurringTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RecurringTemplateEntity): Long

    @Update
    suspend fun update(entity: RecurringTemplateEntity)

    @Query("UPDATE recurring_templates SET isActive = 0 WHERE id = :id")
    suspend fun deactivate(id: Long)

    @Query("DELETE FROM recurring_templates WHERE id = :id")
    suspend fun delete(id: Long)
}
