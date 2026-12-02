package com.ruler.kids.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.ruler.kids.data.FirebaseRepo
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return

        val entered = event.geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER
        val exited = event.geofenceTransition == Geofence.GEOFENCE_TRANSITION_EXIT
        if (!entered && !exited) return

        event.triggeringGeofences?.forEach { fence ->
            GlobalScope.launch {
                // Write a geofence-event document the parent app listens for.
                // (Mirrors the pattern in FirebaseRepo.pushLocation — add a
                // pushGeofenceEvent(fenceId, entered) method there.)
            }
        }
    }
}
