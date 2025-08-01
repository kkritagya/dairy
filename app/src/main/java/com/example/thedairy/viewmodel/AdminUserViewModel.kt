package com.example.thedairy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.thedairy.services.FirebaseService
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log

data class AdminUser(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "user",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class AdminUserState(
    val users: List<AdminUser> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val totalUsers: Int get() = users.size
    val activeUsers: Int get() = users.count { it.isActive }
    val adminUsers: Int get() = users.count { it.role == "admin" }
    val regularUsers: Int get() = users.count { it.role == "user" }
}

class AdminUserViewModel : ViewModel() {
    private val _userState = MutableStateFlow(AdminUserState())
    val userState: StateFlow<AdminUserState> = _userState.asStateFlow()
    
    private val firebaseService = FirebaseService()
    private var userListener: ValueEventListener? = null
    
    init {
        setupUserListener()
    }
    
    private fun setupUserListener() {
        Log.d("AdminUserViewModel", "Setting up user listener for all users")
        val databaseRef = firebaseService.getDatabaseReference("users")
        
        userListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("AdminUserViewModel", "User data changed")
                val users = mutableListOf<AdminUser>()
                
                for (userSnapshot in snapshot.children) {
                    try {
                        val userId = userSnapshot.key ?: continue
                        val userData = userSnapshot.getValue(AdminUser::class.java)
                        userData?.let {
                            val user = it.copy(id = userId)
                            users.add(user)
                            Log.d("AdminUserViewModel", "User: ${user.id} - ${user.fullName} - ${user.role}")
                        }
                    } catch (e: Exception) {
                        Log.e("AdminUserViewModel", "Error parsing user: ${e.message}")
                    }
                }
                
                _userState.value = _userState.value.copy(
                    users = users,
                    isLoading = false,
                    error = null
                )
                
                Log.d("AdminUserViewModel", "Users updated: ${users.size} users")
            }
            
            override fun onCancelled(error: DatabaseError) {
                Log.e("AdminUserViewModel", "User listener cancelled: ${error.message}")
                _userState.value = _userState.value.copy(
                    isLoading = false,
                    error = "Failed to load users: ${error.message}"
                )
            }
        }
        
        databaseRef.addValueEventListener(userListener!!)
    }
    
    fun updateUserStatus(userId: String, isActive: Boolean) {
        viewModelScope.launch {
            try {
                Log.d("AdminUserViewModel", "Updating user $userId active status to $isActive")
                val databaseRef = firebaseService.getDatabaseReference("users").child(userId)
                databaseRef.child("isActive").setValue(isActive)
                Log.d("AdminUserViewModel", "User status updated successfully")
            } catch (e: Exception) {
                Log.e("AdminUserViewModel", "Error updating user status: ${e.message}")
                _userState.value = _userState.value.copy(
                    error = "Failed to update user status: ${e.message}"
                )
            }
        }
    }
    
    fun updateUserRole(userId: String, newRole: String) {
        viewModelScope.launch {
            try {
                Log.d("AdminUserViewModel", "Updating user $userId role to $newRole")
                val databaseRef = firebaseService.getDatabaseReference("users").child(userId)
                databaseRef.child("role").setValue(newRole)
                Log.d("AdminUserViewModel", "User role updated successfully")
            } catch (e: Exception) {
                Log.e("AdminUserViewModel", "Error updating user role: ${e.message}")
                _userState.value = _userState.value.copy(
                    error = "Failed to update user role: ${e.message}"
                )
            }
        }
    }
    
    fun getRecentUsers(limit: Int = 5): List<AdminUser> {
        return userState.value.users
            .sortedByDescending { it.createdAt }
            .take(limit)
    }
    
    override fun onCleared() {
        super.onCleared()
        userListener?.let { listener ->
            firebaseService.getDatabaseReference("users").removeEventListener(listener)
        }
    }
} 