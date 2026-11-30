package com.jayra.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_activity_summary")
data class DailyActivityEntity(
    @PrimaryKey val dateIso: String, // YYYY-MM-DD
    val steps: Int = 0,
    val distanceKm: Double = 0.0,
    val activeMinutes: Int = 0,
    val estimatedCalories: Double = 0.0,
    val waterMl: Int = 0,
    val workingMinutes: Int = 0,
    val exerciseMinutes: Int = 0,
    val readingMinutes: Int = 0,
    val restingMinutes: Int = 0,
    val phoneUnlocks: Int = 0,
    val screenOnCount: Int = 0,
    val screenTimeMinutes: Int = 0,
    val notificationCount: Int = 0
)

@Entity(tableName = "activity_sessions")
data class ActivitySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val type: String, // WALKING, RUNNING, CYCLING, JOURNEY
    val startTimeMs: Long,
    val endTimeMs: Long,
    val durationSec: Long,
    val distanceKm: Double,
    val avgSpeedKmh: Double,
    val maxSpeedKmh: Double,
    val avgPaceMinPerKm: Double,
    val caloriesBurned: Double,
    val routeJson: String = "[]", // JSON array of [lat, lon, timestamp]
    val placeLabel: String = ""
)

@Entity(tableName = "sleep_logs")
data class SleepLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val sleepStartTime: String, // HH:mm
    val wakeUpTime: String,     // HH:mm
    val totalSleepMinutes: Int,
    val restNapMinutes: Int = 0,
    val qualityRating: Int = 4, // 1..5
    val notes: String = ""
)

@Entity(tableName = "habits_and_tasks")
data class HabitTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // HABIT, GOAL, TASK
    val isCompletedToday: Boolean = false,
    val streakDays: Int = 0,
    val targetValue: String = "",
    val updatedDateIso: String
)

@Entity(tableName = "places_visited")
data class PlaceVisitedEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestampMs: Long,
    val placeName: String,
    val latitude: Double?,
    val longitude: Double?,
    val notes: String = ""
)

@Entity(tableName = "weight_bmi_logs")
data class WeightBmiEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestampMs: Long,
    val weightKg: Double,
    val heightCm: Double,
    val bmi: Double
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val startTimeMs: Long,
    val durationMinutes: Int,
    val mode: String, // DEEP_WORK, STUDY, READING
    val distractionsCount: Int = 0,
    val completed: Boolean = true
)

@Entity(tableName = "app_usage_history")
data class AppUsageHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val packageName: String,
    val appLabel: String,
    val usageMinutes: Int
)

@Entity(tableName = "charging_sessions")
data class ChargingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val startLevel: Int,
    val endLevel: Int,
    val peakTempC: Float
)
