package com.dttrn.moneyflow.data.local.dao

import androidx.room.*
import com.dttrn.moneyflow.data.local.entity.UserSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSettingsDao {
    @Query("SELECT COUNT(*) FROM user_settings")
    suspend fun getCount(): Int

    @Query("SELECT * FROM user_settings WHERE `key` = :key")
    fun getSetting(key: String): Flow<UserSettingsEntity?>

    @Query("SELECT value FROM user_settings WHERE `key` = :key")
    suspend fun getSettingValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: UserSettingsEntity)

    @Query("DELETE FROM user_settings WHERE `key` = :key")
    suspend fun delete(key: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaults(entities: List<UserSettingsEntity>)
}
