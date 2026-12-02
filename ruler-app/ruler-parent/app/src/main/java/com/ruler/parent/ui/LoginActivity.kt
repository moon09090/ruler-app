package com.ruler.parent.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // UI: email/password sign-in or sign-up form.
        // On success -> go to DashboardActivity (which prompts to create a family
        // and shows the pairing code if none exists yet).
    }

    private fun onSignedIn() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }
}
