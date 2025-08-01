package com.example.thedairy.model

import androidx.compose.runtime.Immutable

@Immutable
data class CartItem(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val productPrice: Double = 0.0,
    val productImageUrl: String = "",
    val quantity: Int = 1,
    val userId: String = ""
) {
    val totalPrice: Double
        get() = productPrice * quantity
}

@Immutable
data class CartState(
    val isLoading: Boolean = false,
    val items: List<CartItem> = emptyList(),
    val error: String? = null
) {
    val totalItems: Int
        get() = items.sumOf { it.quantity }
    
    val totalPrice: Double
        get() = items.sumOf { it.totalPrice }
    
    val isEmpty: Boolean
        get() = items.isEmpty()
} 