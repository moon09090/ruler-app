package com.ruler.parent.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ruler.parent.data.ParentRepo
import kotlinx.coroutines.launch

/**
 * Per-child screen: live location on a map, location-history trail, SOS alert log,
 * and quick actions (lock device, open AppControlActivity, open GeofenceEditorActivity).
 */
class ChildDetailActivity : AppCompatActivity() {

    private lateinit var childId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        childId = intent.getStringExtra("childId") ?: return finish()

        ParentRepo.listenForLocationHistory(childId) { points ->
            // Draw trail on map.
        }
        ParentRepo.listenForSos(childId) { alert ->
            // Push a high-priority local notification + show banner.
        }
    }

    private fun onLockClicked() {
        lifecycleScope.launch { ParentRepo.lockChildDevice(childId) }
    }
}
