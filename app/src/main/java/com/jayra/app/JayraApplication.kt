package com.jayra.app

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import com.jayra.app.data.db.JayraDatabase
import com.jayra.app.data.repository.JayraRepository
import com.jayra.app.security.AppLockManager
import com.jayra.app.service.ScreenEventReceiver

class JayraApplication : Application() {

    lateinit var database: JayraDatabase
        private set
    lateinit var repository: JayraRepository
        private set
    lateinit var appLockManager: AppLockManager
        private set

    private val screenEventReceiver = ScreenEventReceiver()

    override fun onCreate() {
        super.onCreate()
        database = JayraDatabase.getInstance(this)
        repository = JayraRepository(this, database.jayraDao())
        appLockManager = AppLockManager(this)

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        registerReceiver(screenEventReceiver, filter)
    }
}
