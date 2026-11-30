package com.jayra.app.service

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.jayra.app.JayraApplication
import com.jayra.app.R
import com.jayra.app.data.db.ActivitySessionEntity
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import kotlin.math.max

data class LiveSessionState(
    val isTracking: Boolean = false,
    val activityType: String = "WALKING",
    val useGps: Boolean = false,
    val startTimeMs: Long = 0L,
    val elapsedSec: Long = 0L,
    val distanceKm: Double = 0.0,
    val currentSpeedKmh: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val avgPaceMinPerKm: Double = 0.0,
    val caloriesBurned: Double = 0.0,
    val sessionSteps: Int = 0,
    val routePoints: List<List<Double>> = emptyList()
)

class ActivityTrackingService : Service(), SensorEventListener, LocationListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var sensorManager: SensorManager
    private lateinit var locationManager: LocationManager

    private var baselineSteps: Float? = null
    private var lastLocation: Location? = null
    private var timerJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_SESSION -> {
                val type = intent.getStringExtra(EXTRA_TYPE) ?: "WALKING"
                val useGps = intent.getBooleanExtra(EXTRA_USE_GPS, false)
                startForeground(NOTIF_ID, buildNotification(type))
                beginTracking(type, useGps)
            }
            ACTION_STOP_SESSION -> {
                stopAndPersistSession()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun beginTracking(type: String, useGps: Boolean) {
        baselineSteps = null
        lastLocation = null
        val startMs = System.currentTimeMillis()
        _liveState.value = LiveSessionState(
            isTracking = true,
            activityType = type,
            useGps = useGps,
            startTimeMs = startMs
        )

        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)?.let { stepSensor ->
            sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI)
        }

        if (useGps && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            runCatching {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2500L, 3f, this)
            }
        }

        timerJob?.cancel()
        timerJob = scope.launch {
            while (isActive && _liveState.value.isTracking) {
                delay(1000L)
                val cur = _liveState.value
                val elapsed = (System.currentTimeMillis() - cur.startTimeMs) / 1000L
                val pace = if (cur.distanceKm > 0.01) (elapsed / 60.0) / cur.distanceKm else 0.0
                val met = when (cur.activityType) {
                    "RUNNING" -> 9.8
                    "CYCLING" -> 7.5
                    "JOURNEY" -> 2.0
                    else -> 3.8
                }
                val kcal = met * 70.0 * (elapsed / 3600.0)
                _liveState.value = cur.copy(
                    elapsedSec = elapsed,
                    avgPaceMinPerKm = pace,
                    caloriesBurned = kcal
                )
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val total = event.values.firstOrNull() ?: return
            if (baselineSteps == null) baselineSteps = total
            val delta = max(0, (total - (baselineSteps ?: total)).toInt())
            val cur = _liveState.value
            val estDistKm = if (!cur.useGps) delta * 0.00076 else cur.distanceKm
            _liveState.value = cur.copy(sessionSteps = delta, distanceKm = estDistKm)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onLocationChanged(location: Location) {
        val cur = _liveState.value
        if (!cur.isTracking) return
        val addedKm = lastLocation?.let { it.distanceTo(location) / 1000.0 } ?: 0.0
        lastLocation = location
        val speedKmh = (location.speed * 3.6).toDouble().coerceAtLeast(0.0)
        val updatedPoints = cur.routePoints + listOf(listOf(location.latitude, location.longitude))
        _liveState.value = cur.copy(
            distanceKm = cur.distanceKm + addedKm,
            currentSpeedKmh = speedKmh,
            maxSpeedKmh = max(cur.maxSpeedKmh, speedKmh),
            routePoints = updatedPoints
        )
    }

    private fun stopAndPersistSession() {
        timerJob?.cancel()
        sensorManager.unregisterListener(this)
        runCatching { locationManager.removeUpdates(this) }

        val snapshot = _liveState.value
        _liveState.value = LiveSessionState(isTracking = false)
        if (!snapshot.isTracking || snapshot.elapsedSec < 2) return

        val app = application as JayraApplication
        val avgSpeed = if (snapshot.elapsedSec > 0) snapshot.distanceKm / (snapshot.elapsedSec / 3600.0) else 0.0
        val session = ActivitySessionEntity(
            dateIso = LocalDate.now().toString(),
            type = snapshot.activityType,
            startTimeMs = snapshot.startTimeMs,
            endTimeMs = System.currentTimeMillis(),
            durationSec = snapshot.elapsedSec,
            distanceKm = snapshot.distanceKm,
            avgSpeedKmh = avgSpeed,
            maxSpeedKmh = snapshot.maxSpeedKmh,
            avgPaceMinPerKm = snapshot.avgPaceMinPerKm,
            caloriesBurned = snapshot.caloriesBurned,
            routeJson = Gson().toJson(snapshot.routePoints)
        )
        scope.launch {
            app.repository.saveCompletedActivitySession(session, snapshot.sessionSteps)
        }
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Jayra Activity Tracking",
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(type: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Tracking $type session offline")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    companion object {
        const val CHANNEL_ID = "jayra_activity_channel"
        const val NOTIF_ID = 1001
        const val ACTION_START_SESSION = "com.jayra.app.START_SESSION"
        const val ACTION_STOP_SESSION = "com.jayra.app.STOP_SESSION"
        const val EXTRA_TYPE = "extra_type"
        const val EXTRA_USE_GPS = "extra_use_gps"

        private val _liveState = MutableStateFlow(LiveSessionState())
        val liveState: StateFlow<LiveSessionState> = _liveState
    }
}
