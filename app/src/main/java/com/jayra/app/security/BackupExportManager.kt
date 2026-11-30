package com.jayra.app.security

import android.content.Context
import android.net.Uri
import com.google.gson.GsonBuilder
import com.jayra.app.data.db.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class JayraBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMs: Long = System.currentTimeMillis(),
    val dailyActivities: List<DailyActivityEntity>,
    val activitySessions: List<ActivitySessionEntity>,
    val sleepLogs: List<SleepLogEntity>,
    val habitsTasks: List<HabitTaskEntity>,
    val placesVisited: List<PlaceVisitedEntity>,
    val weightBmiLogs: List<WeightBmiEntity>,
    val focusSessions: List<FocusSessionEntity>,
    val appUsageHistory: List<AppUsageHistoryEntity>,
    val chargingSessions: List<ChargingSessionEntity>
)

class BackupExportManager(
    private val context: Context,
    private val dao: JayraDao
) {
    private val gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun exportJsonToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JayraBackupPayload(
                dailyActivities = dao.getAllDailyActivitiesSync(),
                activitySessions = dao.getAllActivitySessionsSync(),
                sleepLogs = dao.getAllSleepLogsSync(),
                habitsTasks = dao.getAllHabitsTasksSync(),
                placesVisited = dao.getAllPlacesVisitedSync(),
                weightBmiLogs = dao.getAllWeightBmiSync(),
                focusSessions = dao.getAllFocusSessionsSync(),
                appUsageHistory = dao.getAllAppUsageSync(),
                chargingSessions = dao.getAllChargingSessionsSync()
            )
            val json = gson.toJson(payload)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open destination file")
        }
    }

    suspend fun exportCsvToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val daily = dao.getAllDailyActivitiesSync()
            val sb = StringBuilder()
            sb.appendLine("date,steps,distance_km,active_min,calories,water_ml,work_min,exercise_min,reading_min,screen_min,unlocks,notifications")
            for (d in daily) {
                sb.appendLine(
                    "${d.dateIso},${d.steps},${"%.2f".format(d.distanceKm)},${d.activeMinutes}," +
                    "${"%.1f".format(d.estimatedCalories)},${d.waterMl},${d.workingMinutes}," +
                    "${d.exerciseMinutes},${d.readingMinutes},${d.screenTimeMinutes},${d.phoneUnlocks},${d.notificationCount}"
                )
            }
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open CSV destination")
        }
    }

    suspend fun restoreJsonFromUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Unable to read backup file")
            val payload = gson.fromJson(json, JayraBackupPayload::class.java)
            var count = 0
            payload.dailyActivities.forEach { dao.upsertDailyActivity(it); count++ }
            payload.activitySessions.forEach { dao.insertActivitySession(it.copy(id = 0)); count++ }
            payload.sleepLogs.forEach { dao.insertSleepLog(it.copy(id = 0)); count++ }
            payload.habitsTasks.forEach { dao.upsertHabitTask(it.copy(id = 0)); count++ }
            payload.placesVisited.forEach { dao.insertPlaceVisited(it.copy(id = 0)); count++ }
            payload.weightBmiLogs.forEach { dao.insertWeightBmi(it.copy(id = 0)); count++ }
            payload.focusSessions.forEach { dao.insertFocusSession(it.copy(id = 0)); count++ }
            if (payload.appUsageHistory.isNotEmpty()) {
                dao.insertAppUsageBatch(payload.appUsageHistory.map { it.copy(id = 0) })
                count += payload.appUsageHistory.size
            }
            payload.chargingSessions.forEach { dao.insertChargingSession(it.copy(id = 0)); count++ }
            count
        }
    }
}
