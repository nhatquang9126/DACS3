package com.example.ecommerceapp.domain.repository

import com.example.ecommerceapp.domain.model.*
import kotlinx.coroutines.flow.Flow

interface AdminRepository {
    // Statistics
    suspend fun getDashboardStats(): Result<AdminStats>
    
    // Product Management
    fun getAllProducts(): Flow<List<Product>>
    suspend fun deleteProduct(productId: String): Result<Unit>
    
    // Order Management
    fun getAllOrders(): Flow<List<Order>>
    suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit>
    
    // User Management
    fun getAllUsers(): Flow<List<User>>
    suspend fun updateUserStatus(userId: String, isActive: Boolean): Result<Unit>
    suspend fun updateUserRole(userId: String, role: String): Result<Unit>
    
    // Category Management
    fun getAllCategories(): Flow<List<Category>>
    suspend fun addCategory(category: Category): Result<Unit>
    suspend fun deleteCategory(categoryId: String): Result<Unit>
}

data class AdminStats(
    val totalProducts: Int = 0,
    val totalOrders: Int = 0,
    val totalUsers: Int = 0,
    val totalRevenue: Long = 0,
    val pendingOrders: Int = 0,
    val todayRevenue: Long = 0
)

data class Category(
    val id: String = "",
    val name: String = "",
    val imageUrl: String = ""
)
