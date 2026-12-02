package com.ruler.kids.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ruler.kids.data.FirebaseRepo
import com.ruler.kids.service.MonitoringService

/**
 * First-run flow on the child device:
 *  1. Enter the 6-digit pairing code shown in the parent's Ruler app
 *  2. Sign in anonymously (or with a code-derived custom token — see note below)
 *  3. Resolve the family document, join it as a child
 *  4. Walk through each permission request one at a time, explaining what it's for
 *  5. Start MonitoringService, which puts up the persistent notification
 *
 * Every permission below triggers a real system dialog. None are silently granted.
 */
class PairingActivity : AppCompatActivity() {

    private val requiredPermissions = buildList {
        add(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.all { it }) {
            requestBackgroundLocationThenSpecialPermissions()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // UI: pairing code input field + "Pair" button.
        // On submit -> onPairingCodeEntered(code)
    }

    private fun onPairingCodeEntered(code: String) {
        FirebaseAuth.getInstance().signInAnonymously().addOnSuccessListener {
            FirebaseFirestore.getInstance().collection("families")
                .whereEqualTo("pairingCode", code)
                .get()
                .addOnSuccessListener { snap ->
                    val familyDoc = snap.documents.firstOrNull() ?: return@addOnSuccessListener
                    FirebaseRepo.init(familyDoc.id)
                    requestInitialPermissions()
                }
        }
    }

    private fun requestInitialPermissions() {
        val missing = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            requestBackgroundLocationThenSpecialPermissions()
        } else {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    private fun requestBackgroundLocationThenSpecialPermissions() {
        // Background location must be requested in a separate step on Android 11+.
        // Then prompt the user to the system screens for:
        //  - Usage Access (Settings.ACTION_USAGE_ACCESS_SETTINGS)
        //  - Accessibility Service (Settings.ACTION_ACCESSIBILITY_SETTINGS)
        //  - Device Admin (DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
        // Each screen explicitly names "Ruler Kids" and what it's requesting.
        startMonitoring()
    }

    private fun startMonitoring() {
        startForegroundService(Intent(this, MonitoringService::class.java))
        finish()
    }
}
