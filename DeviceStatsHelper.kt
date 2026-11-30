package com.jayra.app.service

import android.app.usage.NetworkStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import java.time.LocalDate
import java.time.ZoneId

data class DeviceStatsSnapshot(
    val batteryLevelPct: Int,
    val isCharging: Boolean,
    val batteryHealthLabel: String,
    val temperatureC: Float,
    val storageUsedGb: Double,
    val storageTotalGb: Double,
    val networkTodayMb: Double
)

object DeviceStatsHelper {
    fun readSnapshot(context: Context): DeviceStatsSnapshot {
        val bat = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = bat?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = bat?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val status = bat?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val health = when (bat?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }
        val tempC = (bat?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalBytes = statFs.blockCountLong * statFs.blockSizeLong
        val availBytes = statFs.availableBlocksLong * statFs.blockSizeLong
        val usedGb = (totalBytes - availBytes) / (1024.0 * 1024.0 * 1024.0)
        val totalGb = totalBytes / (1024.0 * 1024.0 * 1024.0)

        var networkMb = 0.0
        if (UsageStatsHelper.hasUsageStatsPermission(context)) {
            runCatching {
                val nsm = context.getSystemService(Context.NETWORK_STATS_SERVICE) as NetworkStatsManager
                val startMs = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                val endMs = System.currentTimeMillis()
                @Suppress("DEPRECATION")
                val wifiBucket = nsm.querySummaryForDevice(ConnectivityManager.TYPE_WIFI, "", startMs, endMs)
                networkMb = (wifiBucket.rxBytes + wifiBucket.txBytes) / (1024.0 * 1024.0)
            }
        }

        return DeviceStatsSnapshot(
            batteryLevelPct = pct,
            isCharging = isCharging,
            batteryHealthLabel = health,
            temperatureC = tempC,
            storageUsedGb = usedGb,
            storageTotalGb = totalGb,
            networkTodayMb = networkMb
        )
    }
}
