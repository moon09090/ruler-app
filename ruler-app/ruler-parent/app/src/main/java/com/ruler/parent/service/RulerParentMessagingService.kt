package com.ruler.parent.service

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/** Delivers SOS/geofence push alerts to the parent even when the app is backgrounded. */
class RulerParentMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        // Show a high-priority local notification using message.data (e.g. "SOS from <child>").
    }
}
