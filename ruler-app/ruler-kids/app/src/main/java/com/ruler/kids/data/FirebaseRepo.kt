package com.ruler.kids.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

/**
 * Thin wrapper around Firestore for the child-side app.
 * familyId/childId are set once during pairing (see PairingActivity) and cached locally.
 */
object FirebaseRepo {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var familyId: String? = null
    var childId: String? = null
        private set

    fun init(familyId: String) {
        this.familyId = familyId
        this.childId = auth.currentUser?.uid
    }

    private fun childDoc() =
        db.collection("families").document(familyId!!)
            .collection("children").document(childId!!)

    suspend fun pushLocation(lat: Double, lng: Double, accuracy: Float) {
        val doc = mapOf(
            "lat" to lat, "lng" to lng, "accuracy" to accuracy,
            "timestamp" to com.google.firebase.Timestamp.now()
        )
        childDoc().collection("locations").add(doc).await()
        childDoc().update(
            mapOf(
                "lastSeen" to com.google.firebase.Timestamp.now()
            )
        ).await()
    }

    suspend fun pushSos(lat: Double, lng: Double, note: String?) {
        val doc = mapOf(
            "lat" to lat, "lng" to lng, "note" to note,
            "timestamp" to com.google.firebase.Timestamp.now()
        )
        childDoc().collection("sos").add(doc).await()
    }

    suspend fun pushUsageReport(packageName: String, minutesToday: Int) {
        childDoc().collection("usage").document(packageName)
            .set(mapOf("minutesToday" to minutesToday, "date" to com.google.firebase.Timestamp.now()))
            .await()
    }

    fun listenForCommands(onCommand: (String, Map<String, Any?>, String) -> Unit): ListenerRegistration {
        return childDoc().collection("commands")
            .whereEqualTo("acknowledgedAt", null)
            .addSnapshotListener { snap, _ ->
                snap?.documentChanges?.forEach { change ->
                    val data = change.document.data
                    val type = data["type"] as? String ?: return@forEach
                    @Suppress("UNCHECKED_CAST")
                    val payload = (data["payload"] as? Map<String, Any?>) ?: emptyMap()
                    onCommand(type, payload, change.document.id)
                }
            }
    }

    suspend fun acknowledgeCommand(cmdId: String) {
        childDoc().collection("commands").document(cmdId)
            .update("acknowledgedAt", com.google.firebase.Timestamp.now()).await()
    }

    fun listenForGeofences(onChange: (List<Map<String, Any?>>) -> Unit): ListenerRegistration {
        return childDoc().collection("geofences").addSnapshotListener { snap, _ ->
            onChange(snap?.documents?.map { it.data ?: emptyMap() } ?: emptyList())
        }
    }
}
