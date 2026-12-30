package com.liferpg.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "character_profile")
data class CharacterProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val gender: String, // "MALE" | "FEMALE"
    val level: Int = 1,
    val exp: Int = 0,
    val freePoints: Int = 0,
    val str: Int,
    val cha: Int,
    val intStat: Int,
    val strSubExp: Int = 0,
    val chaSubExp: Int = 0,
    val intSubExp: Int = 0,
    val totalStreak: Int = 0,
    val walkStreak: Int = 0,
    val sleepStreak: Int = 0,
    val mealStreak: Int = 0,
    val freezeCards: Int = 0,
    val moodTired: Boolean = false,
    val dayCount: Int = 1,
    val lastActiveDateKey: String
)

@Entity(tableName = "daily_log")
data class DailyLogEntity(
    @PrimaryKey val dateKey: String,
    val steps: Int = 0,
    val sensorBaseline: Float = -1f,
    val hit2k: Boolean = false,
    val hit5k: Boolean = false,
    val hit8k: Boolean = false,
    val hit10k: Boolean = false,
    val sleepBed: Boolean = false,
    val sleepWake: Boolean = false,
    val sleepBonusClaimed: Boolean = false,
    val mealBreakfast: Boolean = false,
    val mealLunch: Boolean = false,
    val mealDinner: Boolean = false,
    val mealBonusClaimed: Boolean = false,
    val intExpToday: Int = 0,
    val focusSessionsToday: Int = 0
)
