package com.example.thedairy.model

import androidx.compose.runtime.Immutable
import java.util.Date

@Immutable
data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val productPrice: Double = 0.0,
    val quantity: Int = 1,
    val totalPrice: Double = productPrice * quantity
)

@Immutable
data class Order(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val items: List<OrderItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val status: OrderStatus = OrderStatus.PENDING,
    val orderDate: Long = Date().time,
    val deliveryAddress: String = "",
    val paymentMethod: String = "Cash on Delivery",
    val notes: String = ""
) {
    val itemCount: Int
        get() = items.sumOf { it.quantity }
}

enum class OrderStatus(val displayName: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    PREPARING("Preparing"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled")
}

@Immutable
data class OrderState(
    val isLoading: Boolean = false,
    val orders: List<Order> = emptyList(),
    val error: String? = null
) {
    val pendingOrders: List<Order>
        get() = orders.filter { it.status == OrderStatus.PENDING }
    
    val activeOrders: List<Order>
        get() = orders.filter { 
            it.status != OrderStatus.DELIVERED && it.status != OrderStatus.CANCELLED 
        }
    
    val completedOrders: List<Order>
        get() = orders.filter { it.status == OrderStatus.DELIVERED }
} 