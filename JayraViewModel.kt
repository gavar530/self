package com.jayra.app.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jayra.app.JayraApplication
import com.jayra.app.data.db.*
import com.jayra.app.service.ActivityTrackingService
import com.jayra.app.service.AppUsageSummary
import com.jayra.app.service.DeviceStatsSnapshot
import com.jayra.app.service.UsageStatsHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FocusTimerState(
    val isRunning: Boolean = false,
    val mode: String = "DEEP_WORK", // DEEP_WORK, STUDY, READING
    val targetMinutes: Int = 25,
    val remainingSec: Int = 25 * 60,
    val distractions: Int = 0
)

class JayraViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as JayraApplication
    private val repo = app.repository
    val lockManager = app.appLockManager

    val todayActivity: StateFlow<DailyActivityEntity> = repo.observeTodayActivity()
        .map { it ?: DailyActivityEntity(dateIso = repo.todayIso()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyActivityEntity(repo.todayIso()))

    val recentDailyActivities = repo.observeRecentDailyActivities(30)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activitySessions = repo.observeActivitySessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sleepLogs = repo.observeSleepLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitsTasks = repo.observeHabitsTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val placesVisited = repo.observePlacesVisited()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weightBmiLogs = repo.observeWeightBmi()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val focusSessions = repo.observeFocusSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appUsageHistory = repo.observeAppUsageHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chargingSessions = repo.observeChargingSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val liveSession = ActivityTrackingService.liveState

    private val _usageSummary = MutableStateFlow(AppUsageSummary(0, 0, 0, 0, 0, emptyList()))
    val usageSummary: StateFlow<AppUsageSummary> = _usageSummary

    private val _deviceStats = MutableStateFlow(repo.readDeviceStats())
    val deviceStats: StateFlow<DeviceStatsSnapshot> = _deviceStats

    private val _focusTimer = MutableStateFlow(FocusTimerState())
    val focusTimer: StateFlow<FocusTimerState> = _focusTimer

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner

    val hasUsagePermission: Boolean
        get() = UsageStatsHelper.hasUsageStatsPermission(app)

    init {
        refreshSystemStats()
    }

    fun refreshSystemStats() {
        viewModelScope.launch {
            _deviceStats.value = repo.readDeviceStats()
            _usageSummary.value = repo.refreshDigitalWellbeing()
        }
    }

    fun clearBanner() { _statusBanner.value = null }

    fun addWater(ml: Int = 250) = viewModelScope.launch { repo.addWater(ml) }
    fun addSteps(steps: Int = 500) = viewModelScope.launch { repo.addManualSteps(steps) }
    fun logRoutine(workMin: Int = 0, exerciseMin: Int = 0, readingMin: Int = 0) =
        viewModelScope.launch { repo.logRoutineMinutes(workMin, exerciseMin, readingMin) }

    fun logSleep(start: String, wake: String, totalMin: Int, napMin: Int, quality: Int) =
        viewModelScope.launch { repo.logSleep(start, wake, totalMin, napMin, quality) }

    fun addHabitTask(title: String, category: String) =
        viewModelScope.launch { if (title.isNotBlank()) repo.addHabitTask(title.trim(), category) }

    fun toggleHabitTask(item: HabitTaskEntity) = viewModelScope.launch { repo.toggleHabitTask(item) }
    fun deleteHabitTask(item: HabitTaskEntity) = viewModelScope.launch { repo.deleteHabitTask(item) }

    fun addPlaceVisited(name: String, notes: String) =
        viewModelScope.launch { if (name.isNotBlank()) repo.addPlaceVisited(name.trim(), null, null, notes.trim()) }

    fun saveWeightBmi(weightKg: Double, heightCm: Double) =
        viewModelScope.launch { repo.saveWeightBmi(weightKg, heightCm) }

    fun startActivitySession(type: String, useGps: Boolean) {
        val intent = Intent(app, ActivityTrackingService::class.java).apply {
            action = ActivityTrackingService.ACTION_START_SESSION
            putExtra(ActivityTrackingService.EXTRA_TYPE, type)
            putExtra(ActivityTrackingService.EXTRA_USE_GPS, useGps)
        }
        ContextCompat.startForegroundService(app, intent)
    }

    fun stopActivitySession() {
        val intent = Intent(app, ActivityTrackingService::class.java).apply {
            action = ActivityTrackingService.ACTION_STOP_SESSION
        }
        app.startService(intent)
    }

    fun selectFocusMode(mode: String, targetMin: Int = _focusTimer.value.targetMinutes) {
        if (!_focusTimer.value.isRunning) {
            _focusTimer.value = FocusTimerState(
                isRunning = false,
                mode = mode,
                targetMinutes = targetMin,
                remainingSec = targetMin * 60
            )
        }
    }

    fun toggleFocusTimer() {
        val cur = _focusTimer.value
        if (cur.isRunning) {
            val elapsedMin = ((cur.targetMinutes * 60 - cur.remainingSec) / 60).coerceAtLeast(1)
            _focusTimer.value = cur.copy(isRunning = false, remainingSec = cur.targetMinutes * 60, distractions = 0)
            viewModelScope.launch { repo.saveFocusSession(cur.mode, elapsedMin, cur.distractions) }
        } else {
            _focusTimer.value = cur.copy(isRunning = true)
            viewModelScope.launch {
                while (_focusTimer.value.isRunning && _focusTimer.value.remainingSec > 0) {
                    delay(1000L)
                    val s = _focusTimer.value
                    if (s.isRunning) _focusTimer.value = s.copy(remainingSec = s.remainingSec - 1)
                }
                val finalState = _focusTimer.value
                if (finalState.isRunning && finalState.remainingSec == 0) {
                    repo.saveFocusSession(finalState.mode, finalState.targetMinutes, finalState.distractions)
                    _focusTimer.value = finalState.copy(isRunning = false, remainingSec = finalState.targetMinutes * 60, distractions = 0)
                }
            }
        }
    }

    fun logDistraction() {
        val cur = _focusTimer.value
        _focusTimer.value = cur.copy(distractions = cur.distractions + 1)
    }

    fun exportJson(uri: Uri) = viewModelScope.launch {
        repo.exportJson(uri)
            .onSuccess { _statusBanner.value = "JSON backup exported offline." }
            .onFailure { _statusBanner.value = "Export failed: ${it.message}" }
    }

    fun exportCsv(uri: Uri) = viewModelScope.launch {
        repo.exportCsv(uri)
            .onSuccess { _statusBanner.value = "CSV report exported offline." }
            .onFailure { _statusBanner.value = "CSV export failed: ${it.message}" }
    }

    fun restoreJson(uri: Uri) = viewModelScope.launch {
        repo.restoreJson(uri)
            .onSuccess { count -> _statusBanner.value = "Restored $count records from backup." }
            .onFailure { _statusBanner.value = "Restore failed: ${it.message}" }
    }

    fun deleteAllLocalData() = viewModelScope.launch {
        repo.deleteAllData()
        _statusBanner.value = "All local encrypted data deleted."
    }

    fun computeWellnessScore(today: DailyActivityEntity, sleep: List<SleepLogEntity>, focus: List<FocusSessionEntity>): Int {
        val stepPts = (today.steps / 8000.0).coerceAtMost(1.0) * 30.0
        val waterPts = (today.waterMl / 2500.0).coerceAtMost(1.0) * 20.0
        val sleepMin = sleep.firstOrNull()?.totalSleepMinutes ?: 0
        val sleepPts = (sleepMin / 450.0).coerceAtMost(1.0) * 25.0
        val focusMin = focus.filter { it.dateIso == today.dateIso }.sumOf { it.durationMinutes }
        val focusPts = (focusMin / 90.0).coerceAtMost(1.0) * 25.0
        return (stepPts + waterPts + sleepPts + focusPts).toInt().coerceIn(0, 100)
    }
}
