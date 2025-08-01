package com.example.thedairy.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.thedairy.model.CartItem
import com.example.thedairy.model.CartState
import com.example.thedairy.viewmodel.Product
import com.example.thedairy.services.FirebaseService
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class CartViewModel : ViewModel() {
    private val _cartState = MutableStateFlow(CartState())
    val cartState: StateFlow<CartState> = _cartState.asStateFlow()
    
    private val firebaseService = FirebaseService()
    private val database = firebaseService.getDatabaseReference("")
    private val auth = firebaseService.getAuthInstance()
    
    init {
        setupCartListener()
    }
    
    private fun setupCartListener() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Log.e("CartViewModel", "User not authenticated")
            return
        }
        
        val cartRef = database.child("carts").child(userId)
        Log.d("CartViewModel", "Setting up cart listener for user: $userId")
        
        cartRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("CartViewModel", "Cart data changed")
                val items = mutableListOf<CartItem>()
                
                for (child in snapshot.children) {
                    val cartItem = child.getValue(CartItem::class.java)
                    if (cartItem != null) {
                        val itemWithId = cartItem.copy(id = child.key ?: "")
                        Log.d("CartViewModel", "Cart item: $itemWithId")
                        items.add(itemWithId)
                    }
                }
                
                Log.d("CartViewModel", "Cart updated: ${items.size} items")
                _cartState.value = CartState(
                    isLoading = false,
                    items = items
                )
            }
            
            override fun onCancelled(error: DatabaseError) {
                Log.e("CartViewModel", "Cart listener cancelled: ${error.message}")
                _cartState.value = _cartState.value.copy(
                    error = error.message ?: "Database error"
                )
            }
        })
    }
    
    fun addToCart(product: Product, quantity: Int = 1) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Log.e("CartViewModel", "User not authenticated")
            return
        }
        
        viewModelScope.launch {
            try {
                _cartState.value = _cartState.value.copy(isLoading = true)
                
                val cartRef = database.child("carts").child(userId)
                
                // Check if product already exists in cart
                val existingItem = _cartState.value.items.find { it.productId == product.id }
                
                if (existingItem != null) {
                    // Update quantity
                    val newQuantity = existingItem.quantity + quantity
                    cartRef.child(existingItem.id).child("quantity").setValue(newQuantity)
                    Log.d("CartViewModel", "Updated quantity for product: ${product.name}")
                } else {
                    // Add new item
                    val cartItem = CartItem(
                        productId = product.id,
                        productName = product.name,
                        productPrice = product.price.toDouble(),
                        productImageUrl = product.imageUrl,
                        quantity = quantity,
                        userId = userId
                    )
                    
                    val newItemRef = cartRef.push()
                    newItemRef.setValue(cartItem)
                    Log.d("CartViewModel", "Added new item to cart: ${product.name}")
                }
                
                _cartState.value = _cartState.value.copy(isLoading = false)
            } catch (e: Exception) {
                Log.e("CartViewModel", "Error adding to cart: ${e.message}")
                _cartState.value = _cartState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to add to cart"
                )
            }
        }
    }
    
    fun updateQuantity(cartItemId: String, newQuantity: Int) {
        val userId = auth.currentUser?.uid
        if (userId == null) return
        
        viewModelScope.launch {
            try {
                if (newQuantity <= 0) {
                    removeFromCart(cartItemId)
                } else {
                    val cartRef = database.child("carts").child(userId).child(cartItemId)
                    cartRef.child("quantity").setValue(newQuantity)
                    Log.d("CartViewModel", "Updated quantity for item: $cartItemId")
                }
            } catch (e: Exception) {
                Log.e("CartViewModel", "Error updating quantity: ${e.message}")
                _cartState.value = _cartState.value.copy(
                    error = e.message ?: "Failed to update quantity"
                )
            }
        }
    }
    
    fun removeFromCart(cartItemId: String) {
        val userId = auth.currentUser?.uid
        if (userId == null) return
        
        viewModelScope.launch {
            try {
                val cartRef = database.child("carts").child(userId).child(cartItemId)
                cartRef.removeValue()
                Log.d("CartViewModel", "Removed item from cart: $cartItemId")
            } catch (e: Exception) {
                Log.e("CartViewModel", "Error removing from cart: ${e.message}")
                _cartState.value = _cartState.value.copy(
                    error = e.message ?: "Failed to remove from cart"
                )
            }
        }
    }
    
    fun clearCart() {
        val userId = auth.currentUser?.uid
        if (userId == null) return
        
        viewModelScope.launch {
            try {
                val cartRef = database.child("carts").child(userId)
                cartRef.removeValue()
                Log.d("CartViewModel", "Cart cleared for user: $userId")
            } catch (e: Exception) {
                Log.e("CartViewModel", "Error clearing cart: ${e.message}")
                _cartState.value = _cartState.value.copy(
                    error = e.message ?: "Failed to clear cart"
                )
            }
        }
    }
    
    fun clearError() {
        _cartState.value = _cartState.value.copy(error = null)
    }
} 