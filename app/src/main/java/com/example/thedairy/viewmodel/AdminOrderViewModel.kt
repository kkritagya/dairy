package com.example.thedairy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.thedairy.model.Order
import com.example.thedairy.model.OrderStatus
import com.example.thedairy.services.FirebaseService
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log

data class AdminOrderState(
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val totalOrders: Int get() = orders.size
    val pendingOrders: Int get() = orders.count { it.status == OrderStatus.PENDING }
    val processingOrders: Int get() = orders.count { it.status == OrderStatus.PREPARING }
    val deliveredOrders: Int get() = orders.count { it.status == OrderStatus.DELIVERED }
    val cancelledOrders: Int get() = orders.count { it.status == OrderStatus.CANCELLED }
    val totalRevenue: Double get() = orders.sumOf { it.totalAmount }
}

class AdminOrderViewModel : ViewModel() {
    private val _orderState = MutableStateFlow(AdminOrderState())
    val orderState: StateFlow<AdminOrderState> = _orderState.asStateFlow()
    
    private val firebaseService = FirebaseService()
    private var orderListener: ValueEventListener? = null
    
    init {
        setupOrderListener()
    }
    
    private fun setupOrderListener() {
        Log.d("AdminOrderViewModel", "Setting up order listener for all orders")
        val databaseRef = firebaseService.getDatabaseReference("orders")
        
        orderListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("AdminOrderViewModel", "Order data changed")
                val orders = mutableListOf<Order>()
                
                for (orderSnapshot in snapshot.children) {
                    try {
                        val order = orderSnapshot.getValue(Order::class.java)
                        order?.let {
                            orders.add(it)
                            Log.d("AdminOrderViewModel", "Order: ${it.id} - ${it.userName} - ₹${it.totalAmount}")
                        }
                    } catch (e: Exception) {
                        Log.e("AdminOrderViewModel", "Error parsing order: ${e.message}")
                    }
                }
                
                _orderState.value = _orderState.value.copy(
                    orders = orders,
                    isLoading = false,
                    error = null
                )
                
                Log.d("AdminOrderViewModel", "Orders updated: ${orders.size} orders")
            }
            
            override fun onCancelled(error: DatabaseError) {
                Log.e("AdminOrderViewModel", "Order listener cancelled: ${error.message}")
                _orderState.value = _orderState.value.copy(
                    isLoading = false,
                    error = "Failed to load orders: ${error.message}"
                )
            }
        }
        
        databaseRef.addValueEventListener(orderListener!!)
    }
    
    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        viewModelScope.launch {
            try {
                Log.d("AdminOrderViewModel", "Updating order $orderId status to $newStatus")
                val databaseRef = firebaseService.getDatabaseReference("orders").child(orderId)
                databaseRef.child("status").setValue(newStatus.name)
                Log.d("AdminOrderViewModel", "Order status updated successfully")
            } catch (e: Exception) {
                Log.e("AdminOrderViewModel", "Error updating order status: ${e.message}")
                _orderState.value = _orderState.value.copy(
                    error = "Failed to update order status: ${e.message}"
                )
            }
        }
    }
    
    fun getRecentOrders(limit: Int = 5): List<Order> {
        return orderState.value.orders
            .sortedByDescending { it.orderDate }
            .take(limit)
    }
    
    override fun onCleared() {
        super.onCleared()
        orderListener?.let { listener ->
            firebaseService.getDatabaseReference("orders").removeEventListener(listener)
        }
    }
} 