package com.liferpg.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CharacterProfileEntity::class, DailyLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LifeRpgDatabase : RoomDatabase() {
    abstract fun dao(): LifeRpgDao

    companion object {
        @Volatile
        private var INSTANCE: LifeRpgDatabase? = null

        fun getInstance(context: Context): LifeRpgDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LifeRpgDatabase::class.java,
                    "liferpg_v1.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
