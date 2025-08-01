package com.example.thedairy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.thedairy.viewmodel.ProductViewModel
import com.example.thedairy.viewmodel.AdminOrderViewModel
import com.example.thedairy.viewmodel.AdminUserViewModel
import com.example.thedairy.viewmodel.ProductState
import com.example.thedairy.viewmodel.AdminOrderState
import com.example.thedairy.viewmodel.AdminUserState
import com.example.thedairy.viewmodel.AdminUser
import com.example.thedairy.model.Order
import com.example.thedairy.model.OrderStatus
import android.util.Log
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(navController: NavController) {
    var selectedTab by remember { mutableStateOf(0) }
    
    val productViewModel: ProductViewModel = viewModel()
    val productState by productViewModel.productState.collectAsState()
    
    val adminOrderViewModel: AdminOrderViewModel = viewModel()
    val adminOrderState by adminOrderViewModel.orderState.collectAsState()
    
    val adminUserViewModel: AdminUserViewModel = viewModel()
    val adminUserState by adminUserViewModel.userState.collectAsState()
    
    // Debug logging
    LaunchedEffect(productState) {
        Log.d("AdminDashboard", "Product state updated: ${productState.products.size} products")
        Log.d("AdminDashboard", "Loading: ${productState.isLoading}")
        Log.d("AdminDashboard", "Error: ${productState.error}")
    }
    
    LaunchedEffect(adminOrderState) {
        Log.d("AdminDashboard", "Order state updated: ${adminOrderState.orders.size} orders")
        Log.d("AdminDashboard", "Total revenue: ₹${adminOrderState.totalRevenue}")
    }
    
    LaunchedEffect(adminUserState) {
        Log.d("AdminDashboard", "User state updated: ${adminUserState.users.size} users")
        Log.d("AdminDashboard", "Active users: ${adminUserState.activeUsers}")
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Admin Dashboard",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E88E5)
                ),
                actions = {
                    IconButton(onClick = { /* TODO: Settings */ }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { 
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Logout",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = Color(0xFF1E88E5)
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Dashboard, "Dashboard") },
                    label = { Text("Dashboard") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Inventory, "Products") },
                    label = { Text("Products") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.ShoppingCart, "Orders") },
                    label = { Text("Orders") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.People, "Users") },
                    label = { Text("Users") },
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 }
                )
            }
        }
    ) { paddingValues ->
        when (selectedTab) {
            0 -> DashboardOverview(paddingValues, adminOrderState, adminUserState, productState)
            1 -> ProductManagement(paddingValues, productViewModel)
            2 -> OrderManagement(paddingValues, adminOrderViewModel, adminOrderState)
            3 -> UserManagement(paddingValues, adminUserViewModel, adminUserState)
        }
    }
}

@Composable
fun DashboardOverview(
    paddingValues: PaddingValues,
    adminOrderState: AdminOrderState,
    adminUserState: AdminUserState,
    productState: ProductState
) {
    val adminOrderViewModel: AdminOrderViewModel = viewModel()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "Dashboard Overview",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        // Statistics Cards
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    StatCard(
                        title = "Total Orders",
                        value = "${adminOrderState.totalOrders}",
                        icon = Icons.Default.ShoppingCart,
                        color = Color(0xFF4CAF50)
                    )
                }
                item {
                    StatCard(
                        title = "Total Revenue",
                        value = "₹${String.format("%.0f", adminOrderState.totalRevenue)}",
                        icon = Icons.Default.AttachMoney,
                        color = Color(0xFF2196F3)
                    )
                }
                item {
                    StatCard(
                        title = "Active Users",
                        value = "${adminUserState.activeUsers}",
                        icon = Icons.Default.People,
                        color = Color(0xFFFF9800)
                    )
                }
                item {
                    StatCard(
                        title = "Products",
                        value = "${productState.products.size}",
                        icon = Icons.Default.Inventory,
                        color = Color(0xFF9C27B0)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        // Recent Orders
        item {
            Text(
                text = "Recent Orders",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        items(adminOrderViewModel.getRecentOrders(5)) { order ->
            AdminOrderCard(order = order, adminOrderViewModel = adminOrderViewModel)
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        // Quick Actions
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Quick Actions",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickActionButton(
                    icon = Icons.Default.Add,
                    text = "Add Product",
                    onClick = { /* TODO: Navigate to add product */ }
                )
                QuickActionButton(
                    icon = Icons.Default.Assignment,
                    text = "View Reports",
                    onClick = { /* TODO: Navigate to reports */ }
                )
            }
        }
    }
}

@Composable
fun ProductManagement(paddingValues: PaddingValues, productViewModel: ProductViewModel) {
    var showAddProductDialog by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<com.example.thedairy.viewmodel.Product?>(null) }
    var showSuccessMessage by remember { mutableStateOf(false) }
    
    val productState by productViewModel.productState.collectAsState()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Post & Manage Products",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Button(
                    onClick = { showAddProductDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E88E5)
                    )
                ) {
                    Icon(Icons.Default.Add, "Add Product")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Post New Product")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        // Product Statistics
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column {
                    // Real-time indicator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Live Updates",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        color = Color(0xFF4CAF50),
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Real-time",
                                fontSize = 12.sp,
                                color = Color(0xFF4CAF50)
                            )
                        }
                    }
                    
                    Divider(color = Color(0xFFF0F0F0))
                    
                    // Statistics
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${productState.products.size}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E88E5)
                            )
                            Text(
                                text = "Total Products",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val inStock = productState.products.count { it.stock > 10 }
                            Text(
                                text = "$inStock",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50)
                            )
                            Text(
                                text = "In Stock",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val lowStock = productState.products.count { it.stock <= 10 && it.stock > 0 }
                            Text(
                                text = "$lowStock",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF9800)
                            )
                            Text(
                                text = "Low Stock",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Products List
        if (productState.isLoading) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF1E88E5))
                }
            }
        } else if (productState.products.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inventory,
                            contentDescription = "No Products",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Products Yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Text(
                            text = "Add your first product to get started",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(productState.products) { product ->
                AdminProductCard(
                    product = product,
                    onEdit = { selectedProduct = product },
                    onDelete = { 
                        productViewModel.deleteProduct(
                            productId = product.id,
                            onSuccess = { /* Product deleted */ },
                            onError = { error -> /* Handle error */ }
                        )
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
    
    // Add Product Dialog
    if (showAddProductDialog) {
        AddProductDialog(
            onDismiss = { showAddProductDialog = false },
            onProductAdded = { 
                showAddProductDialog = false
                showSuccessMessage = true
            },
            productViewModel = productViewModel
        )
    }
    
    // Success Message
    if (showSuccessMessage) {
        AlertDialog(
            onDismissRequest = { showSuccessMessage = false },
            title = {
                Text(
                    text = "Success!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
            },
            text = {
                Text(
                    text = "Product has been added successfully and is now visible to users!",
                    fontSize = 16.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { showSuccessMessage = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("OK")
                }
            }
        )
    }
    
    // Edit Product Dialog
    selectedProduct?.let { product ->
        EditProductDialog(
            product = product,
            onDismiss = { selectedProduct = null },
            onProductUpdated = { 
                selectedProduct = null
            },
            productViewModel = productViewModel
        )
    }
}

@Composable
fun OrderManagement(
    paddingValues: PaddingValues,
    adminOrderViewModel: AdminOrderViewModel,
    adminOrderState: AdminOrderState
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "Order Management",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        items(adminOrderState.orders) { order ->
            AdminOrderCard(order = order, adminOrderViewModel = adminOrderViewModel)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun UserManagement(
    paddingValues: PaddingValues,
    adminUserViewModel: AdminUserViewModel,
    adminUserState: AdminUserState
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "User Management",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        items(adminUserState.users) { user ->
            AdminUserCard(user = user, adminUserViewModel = adminUserViewModel)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Card(
        modifier = Modifier.width(160.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = title,
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun QuickActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(150.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = Color(0xFF1E88E5),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}



@Composable
fun AdminProductCard(
    product: com.example.thedairy.viewmodel.Product,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Product Image Placeholder
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF0F0F0)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🥛",
                    fontSize = 24.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "₹${product.price}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF4CAF50)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Stock: ${product.stock}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AssistChip(
                        onClick = { },
                        label = { 
                            Text(
                                if (product.stock > 10) "In Stock" 
                                else if (product.stock > 0) "Low Stock" 
                                else "Out of Stock",
                                fontSize = 10.sp
                            ) 
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = when {
                                product.stock > 10 -> Color(0xFF4CAF50)
                                product.stock > 0 -> Color(0xFFFF9800)
                                else -> Color(0xFFF44336)
                            }
                        )
                    )
                }
            }
            Column {
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit, 
                        "Edit",
                        tint = Color(0xFF1E88E5)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete, 
                        "Delete",
                        tint = Color.Red
                    )
                }
            }
        }
    }
}



// Data classes and sample data


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductDialog(
    onDismiss: () -> Unit,
    onProductAdded: () -> Unit,
    productViewModel: ProductViewModel
) {
    var productName by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("") }
    var productStock by remember { mutableStateOf("") }
    var productDescription by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Milk") }
    var isAdding by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val categories = listOf("Milk", "Curd", "Butter", "Cheese", "Paneer", "Ghee", "Other")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Post New Product",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = { Text("Product Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E88E5)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = productPrice,
                    onValueChange = { productPrice = it },
                    label = { Text("Price (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E88E5)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = productStock,
                    onValueChange = { productStock = it },
                    label = { Text("Stock Quantity") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E88E5)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = productDescription,
                    onValueChange = { productDescription = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E88E5)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Category",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        AssistChip(
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (selectedCategory == category) 
                                    Color(0xFF1E88E5) else Color(0xFFF0F0F0)
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (productName.isNotEmpty() && productPrice.isNotEmpty() && productStock.isNotEmpty()) {
                        isAdding = true
                        errorMessage = null
                        
                        val product = com.example.thedairy.viewmodel.Product(
                            name = productName,
                            price = productPrice,
                            stock = productStock.toIntOrNull() ?: 0,
                            description = productDescription,
                            category = selectedCategory
                        )
                        
                        Log.d("AdminDashboard", "Adding product: $product")
                        
                        productViewModel.addProduct(
                            product = product,
                            onSuccess = { 
                                Log.d("AdminDashboard", "Product added successfully")
                                isAdding = false
                                onProductAdded() 
                            },
                            onError = { error -> 
                                Log.e("AdminDashboard", "Error adding product: $error")
                                isAdding = false
                                errorMessage = error
                            }
                        )
                    }
                },
                enabled = productName.isNotEmpty() && productPrice.isNotEmpty() && productStock.isNotEmpty() && !isAdding,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E88E5)
                )
            ) {
                if (isAdding) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Adding...")
                } else {
                    Text("Post Product")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProductDialog(
    product: com.example.thedairy.viewmodel.Product,
    onDismiss: () -> Unit,
    onProductUpdated: () -> Unit,
    productViewModel: ProductViewModel
) {
    var productName by remember { mutableStateOf(product.name) }
    var productPrice by remember { mutableStateOf(product.price) }
    var productStock by remember { mutableStateOf(product.stock.toString()) }
    var productDescription by remember { mutableStateOf("Fresh dairy product") }
    var selectedCategory by remember { mutableStateOf("Milk") }
    
    val categories = listOf("Milk", "Curd", "Butter", "Cheese", "Paneer", "Ghee", "Other")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Product",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = { Text("Product Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E88E5)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = productPrice,
                    onValueChange = { productPrice = it },
                    label = { Text("Price (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E88E5)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = productStock,
                    onValueChange = { productStock = it },
                    label = { Text("Stock Quantity") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E88E5)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = productDescription,
                    onValueChange = { productDescription = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E88E5)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Category",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        AssistChip(
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (selectedCategory == category) 
                                    Color(0xFF1E88E5) else Color(0xFFF0F0F0)
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (productName.isNotEmpty() && productPrice.isNotEmpty() && productStock.isNotEmpty()) {
                        val updatedProduct = product.copy(
                            name = productName,
                            price = productPrice,
                            stock = productStock.toIntOrNull() ?: 0,
                            description = productDescription,
                            category = selectedCategory
                        )
                        
                        productViewModel.updateProduct(
                            product = updatedProduct,
                            onSuccess = { onProductUpdated() },
                            onError = { error -> /* Handle error */ }
                        )
                    }
                },
                enabled = productName.isNotEmpty() && productPrice.isNotEmpty() && productStock.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E88E5)
                )
            ) {
                Text("Update Product")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AdminOrderCard(
    order: Order,
    adminOrderViewModel: AdminOrderViewModel
) {
    var showStatusDialog by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Order #${order.id.takeLast(8)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = order.userName,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = order.userEmail,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "₹${String.format("%.0f", order.totalAmount)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                    AssistChip(
                        onClick = { showStatusDialog = true },
                        label = { Text(order.status.name) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = when (order.status) {
                                OrderStatus.PENDING -> Color(0xFFFF9800)
                                OrderStatus.CONFIRMED -> Color(0xFF2196F3)
                                OrderStatus.PREPARING -> Color(0xFF2196F3)
                                OrderStatus.OUT_FOR_DELIVERY -> Color(0xFF2196F3)
                                OrderStatus.DELIVERED -> Color(0xFF4CAF50)
                                OrderStatus.CANCELLED -> Color(0xFFF44336)
                            }
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "${order.items.size} items",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
    
    if (showStatusDialog) {
        AlertDialog(
            onDismissRequest = { showStatusDialog = false },
            title = { Text("Update Order Status") },
            text = {
                Column {
                    OrderStatus.values().forEach { status ->
                        TextButton(
                            onClick = {
                                adminOrderViewModel.updateOrderStatus(order.id, status)
                                showStatusDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(status.name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStatusDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AdminUserCard(
    user: AdminUser,
    adminUserViewModel: AdminUserViewModel
) {
    var showActionDialog by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = user.fullName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = user.email,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = user.phone,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    AssistChip(
                        onClick = { showActionDialog = true },
                        label = { Text(user.role.uppercase()) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (user.role == "admin") Color(0xFF9C27B0) else Color(0xFF2196F3)
                        )
                    )
                    AssistChip(
                        onClick = { 
                            adminUserViewModel.updateUserStatus(user.id, !user.isActive)
                        },
                        label = { Text(if (user.isActive) "ACTIVE" else "INACTIVE") },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (user.isActive) Color(0xFF4CAF50) else Color(0xFFF44336)
                        )
                    )
                }
            }
        }
    }
    
    if (showActionDialog) {
        AlertDialog(
            onDismissRequest = { showActionDialog = false },
            title = { Text("Update User Role") },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            adminUserViewModel.updateUserRole(user.id, "user")
                            showActionDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Make Regular User")
                    }
                    TextButton(
                        onClick = {
                            adminUserViewModel.updateUserRole(user.id, "admin")
                            showActionDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Make Admin")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showActionDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
} 