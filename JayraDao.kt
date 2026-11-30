package com.jayra.app.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface JayraDao {
    // Daily Activity
    @Query("SELECT * FROM daily_activity_summary WHERE dateIso = :dateIso LIMIT 1")
    fun observeDailyActivity(dateIso: String): Flow<DailyActivityEntity?>

    @Query("SELECT * FROM daily_activity_summary WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getDailyActivitySync(dateIso: String): DailyActivityEntity?

    @Query("SELECT * FROM daily_activity_summary ORDER BY dateIso DESC LIMIT :limit")
    fun observeRecentDailyActivities(limit: Int = 30): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity_summary ORDER BY dateIso DESC")
    suspend fun getAllDailyActivitiesSync(): List<DailyActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(entity: DailyActivityEntity)

    // Activity & GPS Sessions
    @Query("SELECT * FROM activity_sessions ORDER BY startTimeMs DESC")
    fun observeActivitySessions(): Flow<List<ActivitySessionEntity>>

    @Query("SELECT * FROM activity_sessions ORDER BY startTimeMs DESC")
    suspend fun getAllActivitySessionsSync(): List<ActivitySessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivitySession(session: ActivitySessionEntity): Long

    // Sleep Logs
    @Query("SELECT * FROM sleep_logs ORDER BY id DESC")
    fun observeSleepLogs(): Flow<List<SleepLogEntity>>

    @Query("SELECT * FROM sleep_logs ORDER BY id DESC")
    suspend fun getAllSleepLogsSync(): List<SleepLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleepLog(log: SleepLogEntity): Long

    // Habits & Tasks
    @Query("SELECT * FROM habits_and_tasks ORDER BY id DESC")
    fun observeHabitsTasks(): Flow<List<HabitTaskEntity>>

    @Query("SELECT * FROM habits_and_tasks ORDER BY id DESC")
    suspend fun getAllHabitsTasksSync(): List<HabitTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabitTask(item: HabitTaskEntity): Long

    @Delete
    suspend fun deleteHabitTask(item: HabitTaskEntity)

    // Places Visited
    @Query("SELECT * FROM places_visited ORDER BY timestampMs DESC")
    fun observePlacesVisited(): Flow<List<PlaceVisitedEntity>>

    @Query("SELECT * FROM places_visited ORDER BY timestampMs DESC")
    suspend fun getAllPlacesVisitedSync(): List<PlaceVisitedEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaceVisited(place: PlaceVisitedEntity): Long

    // Weight & BMI
    @Query("SELECT * FROM weight_bmi_logs ORDER BY timestampMs DESC")
    fun observeWeightBmi(): Flow<List<WeightBmiEntity>>

    @Query("SELECT * FROM weight_bmi_logs ORDER BY timestampMs DESC")
    suspend fun getAllWeightBmiSync(): List<WeightBmiEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightBmi(entry: WeightBmiEntity): Long

    // Focus Sessions
    @Query("SELECT * FROM focus_sessions ORDER BY startTimeMs DESC")
    fun observeFocusSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY startTimeMs DESC")
    suspend fun getAllFocusSessionsSync(): List<FocusSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSessionEntity): Long

    // App Usage History
    @Query("SELECT * FROM app_usage_history WHERE dateIso = :dateIso ORDER BY usageMinutes DESC")
    fun observeAppUsageForDate(dateIso: String): Flow<List<AppUsageHistoryEntity>>

    @Query("SELECT * FROM app_usage_history ORDER BY id DESC LIMIT 200")
    fun observeAppUsageHistory(): Flow<List<AppUsageHistoryEntity>>

    @Query("SELECT * FROM app_usage_history ORDER BY id DESC")
    suspend fun getAllAppUsageSync(): List<AppUsageHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppUsageBatch(items: List<AppUsageHistoryEntity>)

    @Query("DELETE FROM app_usage_history WHERE dateIso = :dateIso")
    suspend fun clearAppUsageForDate(dateIso: String)

    // Charging Sessions
    @Query("SELECT * FROM charging_sessions ORDER BY startTimeMs DESC LIMIT 50")
    fun observeChargingSessions(): Flow<List<ChargingSessionEntity>>

    @Query("SELECT * FROM charging_sessions ORDER BY startTimeMs DESC")
    suspend fun getAllChargingSessionsSync(): List<ChargingSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChargingSession(session: ChargingSessionEntity): Long

    // Delete All Local Data
    @Transaction
    suspend fun deleteAllData() {
        clearDaily()
        clearSessions()
        clearSleep()
        clearHabits()
        clearPlaces()
        clearWeight()
        clearFocus()
        clearAppUsage()
        clearCharging()
    }

    @Query("DELETE FROM daily_activity_summary") suspend fun clearDaily()
    @Query("DELETE FROM activity_sessions") suspend fun clearSessions()
    @Query("DELETE FROM sleep_logs") suspend fun clearSleep()
    @Query("DELETE FROM habits_and_tasks") suspend fun clearHabits()
    @Query("DELETE FROM places_visited") suspend fun clearPlaces()
    @Query("DELETE FROM weight_bmi_logs") suspend fun clearWeight()
    @Query("DELETE FROM focus_sessions") suspend fun clearFocus()
    @Query("DELETE FROM app_usage_history") suspend fun clearAppUsage()
    @Query("DELETE FROM charging_sessions") suspend fun clearCharging()
}
