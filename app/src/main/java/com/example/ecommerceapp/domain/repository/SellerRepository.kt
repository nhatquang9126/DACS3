package com.example.ecommerceapp.domain.repository

import android.net.Uri
import com.example.ecommerceapp.domain.model.*
import kotlinx.coroutines.flow.Flow

interface SellerRepository {
    // Shop Management
    suspend fun registerShop(shop: Shop): Result<Unit>
    fun getShopInfo(ownerId: String): Flow<Shop?>
    suspend fun updateShopInfo(shop: Shop): Result<Unit>

    // Product Management
    fun getSellerProducts(shopId: String): Flow<List<Product>>
    fun getAllProducts(): Flow<List<Product>> // Cho Admin
    suspend fun addProduct(product: Product, images: List<Uri>): Result<Unit>
    suspend fun updateProduct(product: Product, newImages: List<Uri>): Result<Unit>
    suspend fun deleteProduct(productId: String): Result<Unit>

    // Order Management
    fun getSellerOrders(shopId: String): Flow<List<Order>>
    suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit>

    // Analytics
    suspend fun getSellerAnalytics(shopId: String): Result<SellerAnalytics>
}

data class SellerAnalytics(
    val totalRevenue: Long = 0,
    val totalOrders: Int = 0,
    val totalProducts: Int = 0,
    val todayOrders: Int = 0,
    val revenueByDate: Map<String, Long> = emptyMap()
)
