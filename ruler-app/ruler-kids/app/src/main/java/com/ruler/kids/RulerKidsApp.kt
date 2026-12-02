package com.ruler.kids

import android.app.Application
import com.google.firebase.FirebaseApp

class RulerKidsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
