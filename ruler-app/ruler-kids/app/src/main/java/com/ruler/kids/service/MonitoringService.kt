package com.ruler.kids.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.ruler.kids.R
import com.ruler.kids.data.FirebaseRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Foreground service that:
 *  - keeps a persistent, non-dismissible notification visible the entire time it runs
 *    (this is the thing that makes monitoring visible to the device holder — do not remove it)
 *  - pushes periodic location updates to Firestore
 *  - listens for parent commands (lock, block app, set geofence) and applies them
 *
 * Started after pairing completes, and re-started on boot by BootReceiver.
 */
class MonitoringService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val scope = CoroutineScope(Dispatchers.IO)

    companion object {
        const val CHANNEL_ID = "ruler_kids_monitoring"
        const val NOTIFICATION_ID = 1001
    }

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        startLocationUpdates()
        listenForCommands()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY // restart if the OS kills it
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.monitoring_notification_title))
            .setContentText(getString(R.string.monitoring_notification_text))
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true) // cannot be swiped away — this is intentional
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Ruler Kids monitoring status",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY, 60_000L // every 60s; tune as needed
        ).build()

        fusedLocationClient.requestLocationUpdates(
            request,
            object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val loc = result.lastLocation ?: return
                    scope.launch {
                        FirebaseRepo.pushLocation(loc.latitude, loc.longitude, loc.accuracy)
                    }
                }
            },
            mainLooper
        )
    }

    private fun listenForCommands() {
        FirebaseRepo.listenForCommands { type, payload, cmdId ->
            when (type) {
                "LOCK" -> RemoteLockReceiver.lockDevice(this)
                "BLOCK_APP" -> {
                    val pkg = payload["packageName"] as? String
                    if (pkg != null) AppBlockerAccessibilityService.blockedPackages.add(pkg)
                }
                "UNBLOCK_APP" -> {
                    val pkg = payload["packageName"] as? String
                    if (pkg != null) AppBlockerAccessibilityService.blockedPackages.remove(pkg)
                }
                // SET_WEB_FILTER, SET_TIME_LIMIT etc. handled similarly
            }
            scope.launch { FirebaseRepo.acknowledgeCommand(cmdId) }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
