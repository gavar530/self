package com.jayra.app.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.jayra.app.JayraApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Counts incoming notifications locally without ever reading notification titles or message text.
 */
class JayraNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || sbn.isOngoing) return
        val app = applicationContext as? JayraApplication ?: return
        CoroutineScope(Dispatchers.IO).launch {
            app.repository.incrementNotificationCount()
        }
    }
}
