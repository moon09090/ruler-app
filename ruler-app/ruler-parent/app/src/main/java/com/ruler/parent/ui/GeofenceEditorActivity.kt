package com.ruler.parent.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ruler.parent.data.ParentRepo
import kotlinx.coroutines.launch

/** Parent drops a pin + radius on a map (e.g. "School", "Home") and sets enter/exit alerts. */
class GeofenceEditorActivity : AppCompatActivity() {

    private lateinit var childId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        childId = intent.getStringExtra("childId") ?: return finish()
    }

    private fun onSaveClicked(
        name: String, lat: Double, lng: Double, radius: Double,
        alertEnter: Boolean, alertExit: Boolean
    ) {
        lifecycleScope.launch {
            ParentRepo.setGeofence(childId, name, lat, lng, radius, alertEnter, alertExit)
            finish()
        }
    }
}
