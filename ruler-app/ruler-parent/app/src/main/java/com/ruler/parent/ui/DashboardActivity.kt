package com.ruler.parent.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ruler.parent.data.ParentRepo
import kotlinx.coroutines.launch

/**
 * Shows:
 *  - Pairing code (if the family has fewer children than desired) with a "generate new code" button
 *  - A card per paired child: name, last-seen time, battery, mini-map of last location, SOS banner
 * Tapping a child opens ChildDetailActivity (full map, history, controls).
 */
class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ParentRepo.listenForChildren { children ->
            // Bind `children` list to RecyclerView.
        }

        // Listen for SOS across all children and surface an urgent, non-dismissible banner.
    }

    private fun onCreateFamilyClicked(familyName: String) {
        lifecycleScope.launch {
            val code = ParentRepo.createFamily(familyName)
            // Show `code` prominently for the parent to enter on the child's device.
        }
    }
}
