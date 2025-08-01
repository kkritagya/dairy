package com.example.thedairy.services

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class FirebaseService {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    
    init {
        Log.d("FirebaseService", "FirebaseService initialized")
        Log.d("FirebaseService", "Auth instance: $auth")
        Log.d("FirebaseService", "Database instance: $database")
    }
    
    // Test Firebase connection
    suspend fun testConnection(): Boolean {
        return try {
            Log.d("FirebaseService", "Testing Firebase connection...")
            // Try to read from database to test connection
            val testRef = database.getReference("test")
            testRef.setValue("connection_test").await()
            Log.d("FirebaseService", "Successfully wrote to database")
            testRef.removeValue().await()
            Log.d("FirebaseService", "Successfully removed from database")
            true
        } catch (e: Exception) {
            Log.e("FirebaseService", "Firebase connection test failed: ${e.message}", e)
            false
        }
    }
    
    // Get current user ID
    fun getCurrentUserId(): String? {
        val userId = auth.currentUser?.uid
        Log.d("FirebaseService", "Current user ID: $userId")
        return userId
    }
    
    // Check if user is logged in
    fun isUserLoggedIn(): Boolean {
        val isLoggedIn = auth.currentUser != null
        Log.d("FirebaseService", "User logged in: $isLoggedIn")
        return isLoggedIn
    }
    
    // Get database reference
    fun getDatabaseReference(path: String) = database.getReference(path)
    
    // Get auth instance
    fun getAuthInstance() = auth
} 