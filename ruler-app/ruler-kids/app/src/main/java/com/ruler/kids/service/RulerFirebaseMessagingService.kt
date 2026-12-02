package com.ruler.kids.service

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Wakes the app via FCM push when the parent issues a command, so changes apply
 * promptly even if the OS has put the app in Doze. The actual command is still
 * read from and acknowledged in Firestore (see FirebaseRepo) — this push is just
 * a wake-up nudge, not a command transport itself.
 */
class RulerFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        // No-op: MonitoringService's Firestore listener picks up the actual change.
        // This exists so FCM delivers a high-priority wakeup even if the listener's
        // socket connection was suspended.
    }

    override fun onNewToken(token: String) {
        // Store token on the child's Firestore doc so the parent app / a Cloud Function
        // (if added later) can target pushes to this specific device.
    }
}
