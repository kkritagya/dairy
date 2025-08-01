package com.example.thedairy.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.thedairy.model.CartItem
import com.example.thedairy.model.Order
import com.example.thedairy.model.OrderItem
import com.example.thedairy.model.OrderState
import com.example.thedairy.model.OrderStatus
import com.example.thedairy.services.FirebaseService
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class OrderViewModel : ViewModel() {
    private val _orderState = MutableStateFlow(OrderState())
    val orderState: StateFlow<OrderState> = _orderState.asStateFlow()
    
    private val firebaseService = FirebaseService()
    private val database = firebaseService.getDatabaseReference("")
    private val auth = firebaseService.getAuthInstance()
    
    init {
        setupOrderListener()
    }
    
    private fun setupOrderListener() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Log.e("OrderViewModel", "User not authenticated")
            return
        }
        
        val ordersRef = database.child("orders")
        Log.d("OrderViewModel", "Setting up order listener for user: $userId")
        
        ordersRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("OrderViewModel", "Order data changed")
                val orders = mutableListOf<Order>()
                
                for (child in snapshot.children) {
                    val order = child.getValue(Order::class.java)
                    if (order != null) {
                        val orderWithId = order.copy(id = child.key ?: "")
                        Log.d("OrderViewModel", "Order: $orderWithId")
                        
                        // Filter orders for current user (for regular users)
                        // Admins can see all orders
                        if (orderWithId.userId == userId || isAdmin()) {
                            orders.add(orderWithId)
                        }
                    }
                }
                
                // Sort by order date (newest first)
                val sortedOrders = orders.sortedByDescending { it.orderDate }
                
                Log.d("OrderViewModel", "Orders updated: ${sortedOrders.size} orders")
                _orderState.value = OrderState(
                    isLoading = false,
                    orders = sortedOrders
                )
            }
            
            override fun onCancelled(error: DatabaseError) {
                Log.e("OrderViewModel", "Order listener cancelled: ${error.message}")
                _orderState.value = _orderState.value.copy(
                    error = error.message ?: "Database error"
                )
            }
        })
    }
    
    private fun isAdmin(): Boolean {
        // This should be implemented based on your role system
        // For now, we'll check if the user has admin role in the database
        return false // Placeholder
    }
    
    fun placeOrder(
        cartItems: List<CartItem>,
        deliveryAddress: String,
        paymentMethod: String = "Cash on Delivery",
        notes: String = ""
    ) {
        val userId = auth.currentUser?.uid
        val user = auth.currentUser
        if (userId == null || user == null) {
            Log.e("OrderViewModel", "User not authenticated")
            return
        }
        
        viewModelScope.launch {
            try {
                _orderState.value = _orderState.value.copy(isLoading = true)
                
                val ordersRef = database.child("orders")
                
                // Convert cart items to order items
                val orderItems = cartItems.map { cartItem ->
                    OrderItem(
                        productId = cartItem.productId,
                        productName = cartItem.productName,
                        productPrice = cartItem.productPrice,
                        quantity = cartItem.quantity,
                        totalPrice = cartItem.totalPrice
                    )
                }
                
                val totalAmount = cartItems.sumOf { it.totalPrice }
                
                val order = Order(
                    userId = userId,
                    userName = user.displayName ?: "User",
                    userEmail = user.email ?: "",
                    userPhone = "", // You might want to get this from user profile
                    items = orderItems,
                    totalAmount = totalAmount,
                    deliveryAddress = deliveryAddress,
                    paymentMethod = paymentMethod,
                    notes = notes
                )
                
                val newOrderRef = ordersRef.push()
                newOrderRef.setValue(order)
                
                Log.d("OrderViewModel", "Order placed successfully: ${newOrderRef.key}")
                
                // Clear the cart after successful order
                clearCart()
                
                _orderState.value = _orderState.value.copy(isLoading = false)
            } catch (e: Exception) {
                Log.e("OrderViewModel", "Error placing order: ${e.message}")
                _orderState.value = _orderState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to place order"
                )
            }
        }
    }
    
    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        viewModelScope.launch {
            try {
                val orderRef = database.child("orders").child(orderId)
                orderRef.child("status").setValue(newStatus.name)
                Log.d("OrderViewModel", "Order status updated: $orderId -> ${newStatus.displayName}")
            } catch (e: Exception) {
                Log.e("OrderViewModel", "Error updating order status: ${e.message}")
                _orderState.value = _orderState.value.copy(
                    error = e.message ?: "Failed to update order status"
                )
            }
        }
    }
    
    fun cancelOrder(orderId: String) {
        updateOrderStatus(orderId, OrderStatus.CANCELLED)
    }
    
    private fun clearCart() {
        val userId = auth.currentUser?.uid
        if (userId == null) return
        
        viewModelScope.launch {
            try {
                val cartRef = database.child("carts").child(userId)
                cartRef.removeValue()
                Log.d("OrderViewModel", "Cart cleared after order placement")
            } catch (e: Exception) {
                Log.e("OrderViewModel", "Error clearing cart: ${e.message}")
            }
        }
    }
    
    fun getOrderById(orderId: String): Order? {
        return _orderState.value.orders.find { it.id == orderId }
    }
    
    fun clearError() {
        _orderState.value = _orderState.value.copy(error = null)
    }
} 