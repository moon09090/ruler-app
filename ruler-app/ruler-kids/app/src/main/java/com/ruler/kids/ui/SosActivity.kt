package com.ruler.kids.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.location.LocationServices
import com.ruler.kids.data.FirebaseRepo
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope

/**
 * Child-initiated SOS. The child presses this explicitly (e.g. from a home-screen
 * widget or persistent-notification action) — it is never triggered remotely.
 * Immediately shares current location + an alert with the parent.
 */
class SosActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // UI: big "Send SOS" button + optional short note field.
        // On tap:
        val fused = LocationServices.getFusedLocationProviderClient(this)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                lifecycleScope.launch {
                    FirebaseRepo.pushSos(loc.latitude, loc.longitude, note = null)
                }
            }
        }
    }
}
