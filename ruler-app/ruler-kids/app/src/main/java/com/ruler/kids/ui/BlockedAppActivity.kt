package com.ruler.kids.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Full-screen interstitial shown over a blocked/time-limited app.
 * Visible to the device holder — tells them plainly why they were redirected here
 * and which app triggered it, with a button to return home.
 */
class BlockedAppActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent.getStringExtra("blockedPackage")
        // UI: "This app is blocked by your family's Ruler settings." + package name + Home button.
    }
}
