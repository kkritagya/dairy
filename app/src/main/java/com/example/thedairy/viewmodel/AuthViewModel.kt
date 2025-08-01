package com.example.thedairy.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.thedairy.services.FirebaseService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class User(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "user" // "admin" or "user"
)

data class AuthState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val signUpSuccess: Boolean = false
)

class AuthViewModel : ViewModel() {
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val firebaseService = FirebaseService()
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val usersRef = database.getReference("users")
    
    init {
        // Check if user is already logged in
        checkCurrentUser()
    }

    fun login(email: String, password: String, onSuccess: (String) -> Unit) {
        Log.d("AuthViewModel", "Login attempt for email: $email")
        _authState.value = _authState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            try {
                Log.d("AuthViewModel", "Starting Firebase authentication...")
                
                // Firebase Authentication
                val result = auth.signInWithEmailAndPassword(email, password).await()
                val firebaseUser = result.user
                
                Log.d("AuthViewModel", "Firebase auth result: ${firebaseUser?.uid}")
                
                if (firebaseUser != null) {
                    // Get user data from Realtime Database
                    val userData = getUserDataFromDatabase(firebaseUser.uid)
                    Log.d("AuthViewModel", "User data from database: $userData")
                    
                    val user = User(
                        id = firebaseUser.uid,
                        fullName = userData["fullName"] ?: "User",
                        email = firebaseUser.email ?: email,
                        phone = userData["phone"] ?: "",
                        role = userData["role"] ?: "user"
                    )
                    
                    _authState.value = AuthState(
                        isLoading = false,
                        isAuthenticated = true,
                        user = user
                    )
                    
                    // Navigate based on role from database
                    val route = if (user.role == "admin") "admin_dashboard" else "user_dashboard"
                    Log.d("AuthViewModel", "Navigating to: $route")
                    onSuccess(route)
                } else {
                    Log.e("AuthViewModel", "Firebase user is null")
                    _authState.value = AuthState(
                        isLoading = false,
                        error = "Authentication failed"
                    )
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Login error: ${e.message}", e)
                _authState.value = AuthState(
                    isLoading = false,
                    error = e.message ?: "Login failed"
                )
            }
        }
    }

    fun signUp(fullName: String, email: String, phone: String, password: String, onSuccess: (String) -> Unit) {
        Log.d("AuthViewModel", "Sign up attempt for email: $email")
        _authState.value = _authState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            try {
                Log.d("AuthViewModel", "Starting Firebase sign up...")
                
                // Firebase Authentication sign up
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val firebaseUser = result.user
                
                Log.d("AuthViewModel", "Firebase sign up result: ${firebaseUser?.uid}")
                
                if (firebaseUser != null) {
                    // Update display name
                    val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                        .setDisplayName(fullName)
                        .build()
                    firebaseUser.updateProfile(profileUpdates).await()
                    
                    // Save user data to Realtime Database with "user" role
                    val userData = mapOf(
                        "id" to firebaseUser.uid,
                        "fullName" to fullName,
                        "email" to email,
                        "phone" to phone,
                        "role" to "user" // New signups are always regular users
                    )
                    
                    Log.d("AuthViewModel", "Saving user data to database: $userData")
                    usersRef.child(firebaseUser.uid).setValue(userData).await()
                    
                    val user = User(
                        id = firebaseUser.uid,
                        fullName = fullName,
                        email = email,
                        phone = phone,
                        role = "user"
                    )
                    
                    _authState.value = AuthState(
                        isLoading = false,
                        isAuthenticated = false,
                        user = null,
                        signUpSuccess = true
                    )
                    
                    // New signups go to login screen
                    Log.d("AuthViewModel", "Sign up successful, navigating to login")
                    onSuccess("login")
                } else {
                    Log.e("AuthViewModel", "Firebase user is null after sign up")
                    _authState.value = AuthState(
                        isLoading = false,
                        error = "Sign up failed"
                    )
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Sign up error: ${e.message}", e)
                _authState.value = AuthState(
                    isLoading = false,
                    error = e.message ?: "Sign up failed"
                )
            }
        }
    }

    private suspend fun getUserDataFromDatabase(userId: String): Map<String, String> {
        return try {
            Log.d("AuthViewModel", "Getting user data for ID: $userId")
            val snapshot = usersRef.child(userId).get().await()
            if (snapshot.exists()) {
                val userData = mapOf(
                    "fullName" to (snapshot.child("fullName").getValue(String::class.java) ?: "User"),
                    "email" to (snapshot.child("email").getValue(String::class.java) ?: ""),
                    "phone" to (snapshot.child("phone").getValue(String::class.java) ?: ""),
                    "role" to (snapshot.child("role").getValue(String::class.java) ?: "user")
                )
                Log.d("AuthViewModel", "Found user data: $userData")
                userData
            } else {
                Log.d("AuthViewModel", "User not found in database, using defaults")
                mapOf(
                    "fullName" to "User",
                    "email" to "",
                    "phone" to "",
                    "role" to "user"
                )
            }
        } catch (e: Exception) {
            Log.e("AuthViewModel", "Error getting user data: ${e.message}", e)
            mapOf(
                "fullName" to "User",
                "email" to "",
                "phone" to "",
                "role" to "user"
            )
        }
    }

    private fun checkCurrentUser() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            Log.d("AuthViewModel", "User already logged in: ${currentUser.uid}")
            viewModelScope.launch {
                try {
                    val userData = getUserDataFromDatabase(currentUser.uid)
                    val user = User(
                        id = currentUser.uid,
                        fullName = userData["fullName"] ?: "User",
                        email = currentUser.email ?: "",
                        phone = userData["phone"] ?: "",
                        role = userData["role"] ?: "user"
                    )
                    
                    _authState.value = AuthState(
                        isLoading = false,
                        isAuthenticated = true,
                        user = user
                    )
                    Log.d("AuthViewModel", "Current user loaded: ${user.fullName}")
                } catch (e: Exception) {
                    Log.e("AuthViewModel", "Error loading current user: ${e.message}", e)
                }
            }
        } else {
            Log.d("AuthViewModel", "No user currently logged in")
        }
    }
    
    fun logout() {
        Log.d("AuthViewModel", "Logging out user")
        auth.signOut()
        _authState.value = AuthState()
    }

    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }
    
    fun clearSignUpSuccess() {
        _authState.value = _authState.value.copy(signUpSuccess = false)
    }

    fun isAdminEmail(email: String): Boolean {
        // This function is now deprecated since we check roles from database
        // But keeping it for backward compatibility
        return false
    }
    
    // Check if current user is admin
    fun isCurrentUserAdmin(): Boolean {
        return _authState.value.user?.role == "admin"
    }
} 