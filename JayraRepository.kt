package com.jayra.app.data.repository

import android.content.Context
import android.net.Uri
import com.jayra.app.data.db.*
import com.jayra.app.security.BackupExportManager
import com.jayra.app.service.AppUsageSummary
import com.jayra.app.service.DeviceStatsHelper
import com.jayra.app.service.DeviceStatsSnapshot
import com.jayra.app.service.UsageStatsHelper
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class JayraRepository(
    private val context: Context,
    private val dao: JayraDao
) {
    private val backupManager = BackupExportManager(context, dao)

    fun todayIso(): String = LocalDate.now().toString()

    fun observeTodayActivity(): Flow<DailyActivityEntity?> = dao.observeDailyActivity(todayIso())
    fun observeRecentDailyActivities(days: Int = 30) = dao.observeRecentDailyActivities(days)
    fun observeActivitySessions() = dao.observeActivitySessions()
    fun observeSleepLogs() = dao.observeSleepLogs()
    fun observeHabitsTasks() = dao.observeHabitsTasks()
    fun observePlacesVisited() = dao.observePlacesVisited()
    fun observeWeightBmi() = dao.observeWeightBmi()
    fun observeFocusSessions() = dao.observeFocusSessions()
    fun observeAppUsageHistory() = dao.observeAppUsageHistory()
    fun observeChargingSessions() = dao.observeChargingSessions()

    private suspend fun ensureToday(): DailyActivityEntity {
        val iso = todayIso()
        return dao.getDailyActivitySync(iso) ?: DailyActivityEntity(dateIso = iso).also {
            dao.upsertDailyActivity(it)
        }
    }

    suspend fun addWater(ml: Int) {
        val cur = ensureToday()
        dao.upsertDailyActivity(cur.copy(waterMl = cur.waterMl + ml))
    }

    suspend fun addManualSteps(stepsDelta: Int) {
        val cur = ensureToday()
        val newSteps = cur.steps + stepsDelta
        dao.upsertDailyActivity(
            cur.copy(
                steps = newSteps,
                distanceKm = cur.distanceKm + (stepsDelta * 0.00076),
                estimatedCalories = cur.estimatedCalories + (stepsDelta * 0.04)
            )
        )
    }

    suspend fun logRoutineMinutes(workMin: Int = 0, exerciseMin: Int = 0, readingMin: Int = 0, restingMin: Int = 0) {
        val cur = ensureToday()
        dao.upsertDailyActivity(
            cur.copy(
                workingMinutes = cur.workingMinutes + workMin,
                exerciseMinutes = cur.exerciseMinutes + exerciseMin,
                readingMinutes = cur.readingMinutes + readingMin,
                restingMinutes = cur.restingMinutes + restingMin,
                activeMinutes = cur.activeMinutes + exerciseMin
            )
        )
    }

    suspend fun incrementPhoneUnlock() {
        val cur = ensureToday()
        dao.upsertDailyActivity(cur.copy(phoneUnlocks = cur.phoneUnlocks + 1))
    }

    suspend fun incrementScreenOn() {
        val cur = ensureToday()
        dao.upsertDailyActivity(cur.copy(screenOnCount = cur.screenOnCount + 1))
    }

    suspend fun incrementNotificationCount() {
        val cur = ensureToday()
        dao.upsertDailyActivity(cur.copy(notificationCount = cur.notificationCount + 1))
    }

    suspend fun saveCompletedActivitySession(session: ActivitySessionEntity, sessionSteps: Int) {
        dao.insertActivitySession(session)
        val cur = ensureToday()
        val addedMin = (session.durationSec / 60).toInt().coerceAtLeast(1)
        dao.upsertDailyActivity(
            cur.copy(
                steps = cur.steps + sessionSteps,
                distanceKm = cur.distanceKm + session.distanceKm,
                activeMinutes = cur.activeMinutes + addedMin,
                exerciseMinutes = cur.exerciseMinutes + addedMin,
                estimatedCalories = cur.estimatedCalories + session.caloriesBurned
            )
        )
    }

    suspend fun logSleep(start: String, wake: String, totalMin: Int, napMin: Int, quality: Int) {
        dao.insertSleepLog(
            SleepLogEntity(
                dateIso = todayIso(),
                sleepStartTime = start,
                wakeUpTime = wake,
                totalSleepMinutes = totalMin,
                restNapMinutes = napMin,
                qualityRating = quality
            )
        )
        val cur = ensureToday()
        dao.upsertDailyActivity(cur.copy(restingMinutes = cur.restingMinutes + napMin))
    }

    suspend fun addHabitTask(title: String, category: String) {
        dao.upsertHabitTask(
            HabitTaskEntity(
                title = title,
                category = category,
                isCompletedToday = false,
                streakDays = 0,
                updatedDateIso = todayIso()
            )
        )
    }

    suspend fun toggleHabitTask(item: HabitTaskEntity) {
        val nowDone = !item.isCompletedToday
        val streak = if (nowDone) item.streakDays + 1 else (item.streakDays - 1).coerceAtLeast(0)
        dao.upsertHabitTask(
            item.copy(isCompletedToday = nowDone, streakDays = streak, updatedDateIso = todayIso())
        )
    }

    suspend fun deleteHabitTask(item: HabitTaskEntity) = dao.deleteHabitTask(item)

    suspend fun addPlaceVisited(name: String, lat: Double?, lon: Double?, notes: String) {
        dao.insertPlaceVisited(
            PlaceVisitedEntity(
                dateIso = todayIso(),
                timestampMs = System.currentTimeMillis(),
                placeName = name,
                latitude = lat,
                longitude = lon,
                notes = notes
            )
        )
    }

    suspend fun saveWeightBmi(weightKg: Double, heightCm: Double) {
        val hM = (heightCm / 100.0).coerceAtLeast(0.5)
        val bmi = weightKg / (hM * hM)
        dao.insertWeightBmi(
            WeightBmiEntity(
                dateIso = todayIso(),
                timestampMs = System.currentTimeMillis(),
                weightKg = weightKg,
                heightCm = heightCm,
                bmi = bmi
            )
        )
    }

    suspend fun saveFocusSession(mode: String, minutes: Int, distractions: Int) {
        dao.insertFocusSession(
            FocusSessionEntity(
                dateIso = todayIso(),
                startTimeMs = System.currentTimeMillis(),
                durationMinutes = minutes,
                mode = mode,
                distractionsCount = distractions,
                completed = true
            )
        )
        if (mode == "READING") logRoutineMinutes(readingMin = minutes)
        else if (mode == "DEEP_WORK") logRoutineMinutes(workMin = minutes)
    }

    suspend fun refreshDigitalWellbeing(): AppUsageSummary {
        val summary = UsageStatsHelper.queryTodayUsage(context)
        val cur = ensureToday()
        dao.upsertDailyActivity(cur.copy(screenTimeMinutes = summary.totalScreenMinutes))
        if (summary.topApps.isNotEmpty()) {
            dao.clearAppUsageForDate(todayIso())
            dao.insertAppUsageBatch(summary.topApps)
        }
        return summary
    }

    fun readDeviceStats(): DeviceStatsSnapshot = DeviceStatsHelper.readSnapshot(context)

    suspend fun logChargingSession(session: ChargingSessionEntity) = dao.insertChargingSession(session)

    suspend fun exportJson(uri: Uri) = backupManager.exportJsonToUri(uri)
    suspend fun exportCsv(uri: Uri) = backupManager.exportCsvToUri(uri)
    suspend fun restoreJson(uri: Uri) = backupManager.restoreJsonFromUri(uri)
    suspend fun deleteAllData() = dao.deleteAllData()
}
