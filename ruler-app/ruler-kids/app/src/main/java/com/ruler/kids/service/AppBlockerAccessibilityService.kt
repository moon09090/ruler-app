package com.ruler.kids.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.ruler.kids.ui.BlockedAppActivity

/**
 * Watches which app comes to the foreground (via window-state-changed events only —
 * it does NOT read screen content, see accessibility_service_config.xml) and shows a
 * blocking screen if that package is on the current block list.
 *
 * The block list is populated by commands from the parent app (see MonitoringService).
 */
class AppBlockerAccessibilityService : AccessibilityService() {

    companion object {
        val blockedPackages = mutableSetOf<String>()
        val timeLimitedPackages = mutableMapOf<String, Int>() // package -> minutes/day
        val usedMinutesToday = mutableMapOf<String, Int>()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return

        if (pkg in blockedPackages) {
            showBlockScreen(pkg)
            return
        }

        val limit = timeLimitedPackages[pkg]
        if (limit != null && (usedMinutesToday[pkg] ?: 0) >= limit) {
            showBlockScreen(pkg)
        }
    }

    private fun showBlockScreen(pkg: String) {
        val intent = Intent(this, BlockedAppActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("blockedPackage", pkg)
        }
        startActivity(intent)
    }

    override fun onInterrupt() {}
}
