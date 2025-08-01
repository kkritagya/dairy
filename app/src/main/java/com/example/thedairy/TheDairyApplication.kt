package com.example.thedairy

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

class TheDairyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        try {
            // Initialize Firebase
            FirebaseApp.initializeApp(this)
            Log.d("TheDairyApplication", "Firebase initialized successfully")
        } catch (e: Exception) {
            Log.e("TheDairyApplication", "Failed to initialize Firebase: ${e.message}", e)
        }
    }
} 