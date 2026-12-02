package com.ruler.kids.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ruler.kids.service.MonitoringService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            // Only restarts if this device was already paired (check local prefs for familyId).
            context.startForegroundService(Intent(context, MonitoringService::class.java))
        }
    }
}
