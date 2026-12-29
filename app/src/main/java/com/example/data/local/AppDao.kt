package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Profiles
    @Query("SELECT * FROM account_profiles ORDER BY sortOrder ASC, id ASC")
    fun observeProfiles(): Flow<List<AccountProfileEntity>>

    @Query("SELECT COUNT(*) FROM account_profiles")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: AccountProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfiles(profiles: List<AccountProfileEntity>)

    @Update
    suspend fun updateProfile(profile: AccountProfileEntity)

    @Delete
    suspend fun deleteProfile(profile: AccountProfileEntity)

    // TG Monitors
    @Query("SELECT * FROM tg_monitors ORDER BY createdAt DESC")
    fun observeMonitors(): Flow<List<TgMonitorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonitor(monitor: TgMonitorEntity): Long

    @Update
    suspend fun updateMonitor(monitor: TgMonitorEntity)

    @Delete
    suspend fun deleteMonitor(monitor: TgMonitorEntity)

    // Code History
    @Query("SELECT * FROM code_history ORDER BY timestamp DESC LIMIT 50")
    fun observeHistory(): Flow<List<CodeHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: CodeHistoryEntity): Long

    @Query("DELETE FROM code_history")
    suspend fun clearHistory()

    @Query("DELETE FROM code_history WHERE id = :id")
    suspend fun deleteHistoryItem(id: Long)
}
