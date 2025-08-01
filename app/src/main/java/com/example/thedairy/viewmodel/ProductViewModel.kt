package com.example.thedairy.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class Product(
    val id: String = "",
    val name: String = "",
    val price: String = "",
    val stock: Int = 0,
    val description: String = "",
    val category: String = "",
    val imageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

data class ProductState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val error: String? = null
)

class ProductViewModel : ViewModel() {
    private val _productState = MutableStateFlow(ProductState())
    val productState: StateFlow<ProductState> = _productState.asStateFlow()
    
    private val database = FirebaseDatabase.getInstance()
    private val productsRef = database.getReference("products")
    
    init {
        loadProducts()
        // Set up real-time listener for products
        setupRealtimeListener()
    }
    
    fun loadProducts() {
        viewModelScope.launch {
            _productState.value = _productState.value.copy(isLoading = true, error = null)
            
            try {
                Log.d("ProductViewModel", "Loading products from Firebase...")
                Log.d("ProductViewModel", "Database reference: $productsRef")
                
                val snapshot = productsRef.orderByChild("createdAt").get().await()
                Log.d("ProductViewModel", "Snapshot exists: ${snapshot.exists()}")
                Log.d("ProductViewModel", "Snapshot children count: ${snapshot.childrenCount}")
                
                val products = mutableListOf<Product>()
                for (child in snapshot.children) {
                    Log.d("ProductViewModel", "Processing child: ${child.key}")
                    val product = child.getValue(Product::class.java)
                    Log.d("ProductViewModel", "Product from Firebase: $product")
                    if (product != null && product.isActive) {
                        val productWithId = product.copy(id = child.key ?: "")
                        Log.d("ProductViewModel", "Adding product: $productWithId")
                        products.add(productWithId)
                    }
                }
                
                Log.d("ProductViewModel", "Loaded ${products.size} products")
                _productState.value = ProductState(
                    isLoading = false,
                    products = products.reversed() // Show newest first
                )
            } catch (e: Exception) {
                Log.e("ProductViewModel", "Error loading products: ${e.message}", e)
                _productState.value = ProductState(
                    isLoading = false,
                    error = e.message ?: "Failed to load products"
                )
            }
        }
    }
    
    fun addProduct(product: Product, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                Log.d("ProductViewModel", "Adding product: ${product.name}")
                Log.d("ProductViewModel", "Product details: $product")
                
                // Generate unique ID
                val productRef = productsRef.push()
                val productWithId = product.copy(id = productRef.key ?: "")
                
                Log.d("ProductViewModel", "Product with ID: $productWithId")
                Log.d("ProductViewModel", "Saving to Firebase at: ${productRef.key}")
                
                productRef.setValue(productWithId).await()
                
                Log.d("ProductViewModel", "Product added successfully to Firebase")
                onSuccess()
                
                // Reload products to update the list
                loadProducts()
            } catch (e: Exception) {
                Log.e("ProductViewModel", "Error adding product: ${e.message}", e)
                onError(e.message ?: "Failed to add product")
            }
        }
    }
    
    fun updateProduct(product: Product, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                Log.d("ProductViewModel", "Updating product: ${product.name}")
                
                productsRef.child(product.id).setValue(product).await()
                
                Log.d("ProductViewModel", "Product updated successfully")
                onSuccess()
                
                // Reload products to update the list
                loadProducts()
            } catch (e: Exception) {
                Log.e("ProductViewModel", "Error updating product: ${e.message}", e)
                onError(e.message ?: "Failed to update product")
            }
        }
    }
    
    fun deleteProduct(productId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                Log.d("ProductViewModel", "Deleting product: $productId")
                
                productsRef.child(productId).removeValue().await()
                
                Log.d("ProductViewModel", "Product deleted successfully")
                onSuccess()
                
                // Reload products to update the list
                loadProducts()
            } catch (e: Exception) {
                Log.e("ProductViewModel", "Error deleting product: ${e.message}", e)
                onError(e.message ?: "Failed to delete product")
            }
        }
    }
    
    fun getProductById(productId: String): Product? {
        return _productState.value.products.find { it.id == productId }
    }
    
    fun getProductsByCategory(category: String): List<Product> {
        return _productState.value.products.filter { it.category == category }
    }
    
    fun getFeaturedProducts(): List<Product> {
        return _productState.value.products.take(6) // Show first 6 products as featured
    }
    
    private fun setupRealtimeListener() {
        Log.d("ProductViewModel", "Setting up real-time listener for products")
        
        productsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("ProductViewModel", "Real-time data change detected")
                Log.d("ProductViewModel", "Snapshot children count: ${snapshot.childrenCount}")
                
                val products = mutableListOf<Product>()
                for (child in snapshot.children) {
                    Log.d("ProductViewModel", "Processing real-time child: ${child.key}")
                    val product = child.getValue(Product::class.java)
                    Log.d("ProductViewModel", "Real-time product: $product")
                    if (product != null && product.isActive) {
                        val productWithId = product.copy(id = child.key ?: "")
                        Log.d("ProductViewModel", "Adding real-time product: $productWithId")
                        products.add(productWithId)
                    }
                }
                
                Log.d("ProductViewModel", "Real-time update: ${products.size} products")
                _productState.value = ProductState(
                    isLoading = false,
                    products = products.reversed() // Show newest first
                )
            }
            
            override fun onCancelled(error: DatabaseError) {
                Log.e("ProductViewModel", "Real-time listener cancelled: ${error.message}")
                _productState.value = _productState.value.copy(
                    error = error.message ?: "Database error"
                )
            }
        })
    }
} 