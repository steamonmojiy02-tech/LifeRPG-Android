package com.liferpg.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeRpgDao {
    @Query("SELECT * FROM character_profile WHERE id = 1")
    fun observeProfile(): Flow<CharacterProfileEntity?>

    @Query("SELECT * FROM character_profile WHERE id = 1")
    suspend fun getProfile(): CharacterProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: CharacterProfileEntity)

    @Query("DELETE FROM character_profile")
    suspend fun clearProfile()

    @Query("SELECT * FROM daily_log WHERE dateKey = :dateKey")
    fun observeDailyLog(dateKey: String): Flow<DailyLogEntity?>

    @Query("SELECT * FROM daily_log WHERE dateKey = :dateKey")
    suspend fun getDailyLog(dateKey: String): DailyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDailyLog(log: DailyLogEntity)

    @Query("DELETE FROM daily_log")
    suspend fun clearDailyLogs()
}
