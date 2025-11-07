package com.example.foundit

import android.app.Application
import com.google.firebase.FirebaseApp

class FoundItApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}