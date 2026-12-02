package com.ruler.kids.service

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast

/**
 * Applies a remote lock command from the parent. This uses the standard Device Admin API —
 * the child device must have explicitly activated Ruler Kids as a device administrator during
 * setup (another on-screen, user-approved step), and locking always shows the normal Android
 * lock screen immediately, same as pressing the power button. There is no silent variant.
 */
object RemoteLockReceiver {

    fun lockDevice(context: Context) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = ComponentName(context, RulerDeviceAdminReceiver::class.java)

        if (dpm.isAdminActive(adminComponent)) {
            dpm.lockNow()
        } else {
            Toast.makeText(
                context,
                "Ruler Kids needs Device Admin permission to lock this device. Open the app to enable it.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
