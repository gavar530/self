package com.jayra.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.jayra.app.JayraApplication
import com.jayra.app.data.db.ChargingSessionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class ScreenEventReceiver : BroadcastReceiver() {
    companion object {
        private var chargeStartMs: Long? = null
        private var chargeStartLevel: Int = 0
    }

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? JayraApplication ?: return
        val scope = CoroutineScope(Dispatchers.IO)
        when (intent.action) {
            Intent.ACTION_USER_PRESENT -> scope.launch { app.repository.incrementPhoneUnlock() }
            Intent.ACTION_SCREEN_ON -> scope.launch { app.repository.incrementScreenOn() }
            Intent.ACTION_POWER_CONNECTED -> {
                val bat = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                chargeStartMs = System.currentTimeMillis()
                chargeStartLevel = bat?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
            }
            Intent.ACTION_POWER_DISCONNECTED -> {
                val start = chargeStartMs ?: return
                val bat = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val endLevel = bat?.getIntExtra(BatteryManager.EXTRA_LEVEL, chargeStartLevel) ?: chargeStartLevel
                val tempC = (bat?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) ?: 300) / 10f
                chargeStartMs = null
                scope.launch {
                    app.repository.logChargingSession(
                        ChargingSessionEntity(
                            dateIso = LocalDate.now().toString(),
                            startTimeMs = start,
                            endTimeMs = System.currentTimeMillis(),
                            startLevel = chargeStartLevel,
                            endLevel = endLevel,
                            peakTempC = tempC
                        )
                    )
                }
            }
        }
    }
}
