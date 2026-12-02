package com.ruler.parent.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ruler.parent.data.ParentRepo
import kotlinx.coroutines.launch

/**
 * Lists apps reported by the child device (from its usage collection), lets the
 * parent block/unblock each one, set a daily time limit, or manage the web filter
 * domain list.
 */
class AppControlActivity : AppCompatActivity() {

    private lateinit var childId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        childId = intent.getStringExtra("childId") ?: return finish()
    }

    private fun onBlockToggled(packageName: String, block: Boolean) {
        lifecycleScope.launch {
            if (block) ParentRepo.blockApp(childId, packageName)
            else ParentRepo.unblockApp(childId, packageName)
        }
    }

    private fun onTimeLimitSet(packageName: String, minutes: Int) {
        lifecycleScope.launch { ParentRepo.setAppTimeLimit(childId, packageName, minutes) }
    }

    private fun onWebFilterSaved(domains: List<String>) {
        lifecycleScope.launch { ParentRepo.setWebFilter(childId, domains) }
    }
}
