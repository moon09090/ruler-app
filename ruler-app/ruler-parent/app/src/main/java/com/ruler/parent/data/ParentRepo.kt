package com.ruler.parent.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

object ParentRepo {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var familyId: String? = null
        private set

    suspend fun createFamily(name: String): String {
        val code = (100000..999999).random().toString()
        val doc = db.collection("families").document()
        doc.set(
            mapOf(
                "name" to name,
                "memberUids" to listOf(auth.currentUser!!.uid),
                "pairingCode" to code,
                "createdAt" to Timestamp.now()
            )
        ).await()
        familyId = doc.id
        return code
    }

    fun listenForChildren(onChange: (List<Map<String, Any?>>) -> Unit): ListenerRegistration {
        return db.collection("families").document(familyId!!)
            .collection("children")
            .addSnapshotListener { snap, _ ->
                onChange(snap?.documents?.map { it.data ?: emptyMap() + ("id" to it.id) } ?: emptyList())
            }
    }

    fun listenForLocationHistory(
        childId: String,
        onChange: (List<Map<String, Any?>>) -> Unit
    ): ListenerRegistration {
        return childDoc(childId).collection("locations")
            .orderBy("timestamp")
            .limitToLast(200)
            .addSnapshotListener { snap, _ ->
                onChange(snap?.documents?.map { it.data ?: emptyMap() } ?: emptyList())
            }
    }

    fun listenForSos(childId: String, onAlert: (Map<String, Any?>) -> Unit): ListenerRegistration {
        return childDoc(childId).collection("sos")
            .orderBy("timestamp")
            .addSnapshotListener { snap, _ ->
                snap?.documentChanges?.forEach { if (it.type.name == "ADDED") onAlert(it.document.data) }
            }
    }

    suspend fun setGeofence(
        childId: String, name: String, lat: Double, lng: Double,
        radiusMeters: Double, alertOnEnter: Boolean, alertOnExit: Boolean
    ) {
        childDoc(childId).collection("geofences").add(
            mapOf(
                "name" to name, "lat" to lat, "lng" to lng,
                "radiusMeters" to radiusMeters,
                "alertOnEnter" to alertOnEnter, "alertOnExit" to alertOnExit
            )
        ).await()
    }

    suspend fun sendCommand(childId: String, type: String, payload: Map<String, Any?>) {
        childDoc(childId).collection("commands").add(
            mapOf(
                "type" to type, "payload" to payload,
                "issuedAt" to Timestamp.now(), "acknowledgedAt" to null
            )
        ).await()
    }

    suspend fun lockChildDevice(childId: String) = sendCommand(childId, "LOCK", emptyMap())
    suspend fun blockApp(childId: String, packageName: String) =
        sendCommand(childId, "BLOCK_APP", mapOf("packageName" to packageName))
    suspend fun unblockApp(childId: String, packageName: String) =
        sendCommand(childId, "UNBLOCK_APP", mapOf("packageName" to packageName))
    suspend fun setAppTimeLimit(childId: String, packageName: String, minutesPerDay: Int) =
        sendCommand(childId, "SET_TIME_LIMIT", mapOf("packageName" to packageName, "minutesPerDay" to minutesPerDay))
    suspend fun setWebFilter(childId: String, blockedDomains: List<String>) =
        sendCommand(childId, "SET_WEB_FILTER", mapOf("blockedDomains" to blockedDomains))

    private fun childDoc(childId: String) =
        db.collection("families").document(familyId!!).collection("children").document(childId)
}
